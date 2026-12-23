package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiGeneratedQuizResult
import com.example.data.AiLabService
import com.example.data.AnalyticsCalculator
import com.example.data.AnalyticsSnapshot
import com.example.data.Course
import com.example.data.CourseLesson
import com.example.data.CourseProgress
import com.example.data.DailyHabitRecord
import com.example.data.EraStat
import com.example.data.ExamApplicationTracker
import com.example.data.ExamQuestion
import com.example.data.ExtractedNotification
import com.example.data.GeminiAiService
import com.example.data.ImageGenUiState
import com.example.data.LiveVoiceManager
import com.example.data.LiveVoiceStatus
import com.example.data.MainsPrompt
import com.example.data.MentorChatMessage
import com.example.data.MentorMode
import com.example.data.MentorPersona
import com.example.data.NewsArticle
import com.example.data.NewsRepository
import com.example.data.OfficialExamPortal
import com.example.data.PyqArchiveData
import com.example.data.QuizAttempt
import com.example.data.QuizSession
import com.example.data.SankalpRepository
import com.example.data.SavedQuestion
import com.example.data.StudyNote
import com.example.data.StudyPlanTask
import com.example.data.SubjectStat
import com.example.data.SyllabusProgress
import com.example.data.TopicStat
import com.example.data.TutorMessage
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VoiceMentorPersona
import com.example.data.VoiceTranscriptEntry
import com.example.data.WebSourceCitation
import com.google.firebase.ai.type.AspectRatio
import com.google.firebase.firestore.FirebaseFirestoreException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "SankalpViewModel"
private const val STOP_TIMEOUT_MS = 5000L

data class LessonDeepDiveState(
    val courseTitle: String = "",
    val lesson: CourseLesson? = null,
    val streamingText: String? = null,
    val isBusy: Boolean = false,
    val error: String? = null
)

class SankalpViewModel(
    private val repository: SankalpRepository,
    private val newsRepository: NewsRepository,
    private val aiService: GeminiAiService,
    val currentUserId: String,
    private val initialDisplayName: String,
    private val aiLabService: AiLabService = AiLabService(),
    private val liveVoiceManager: LiveVoiceManager = LiveVoiceManager()
) : ViewModel() {

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Failed to load profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val attemptsState: StateFlow<UiState<List<QuizAttempt>>> = repository.observeAttempts(currentUserId)
        .map<List<QuizAttempt>, UiState<List<QuizAttempt>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Failed to load attempts"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val savedQuestionsState: StateFlow<UiState<List<SavedQuestion>>> = repository.observeSavedQuestions(currentUserId)
        .map<List<SavedQuestion>, UiState<List<SavedQuestion>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Failed to load saved bank"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val studyPlanState: StateFlow<UiState<List<StudyPlanTask>>> = repository.observeStudyPlan(currentUserId)
        .map<List<StudyPlanTask>, UiState<List<StudyPlanTask>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Failed to load study plan"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val courseProgressState: StateFlow<UiState<List<CourseProgress>>> = repository.observeCourseProgress(currentUserId)
        .map<List<CourseProgress>, UiState<List<CourseProgress>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Failed to load course progress"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val notesState: StateFlow<UiState<List<StudyNote>>> = repository.observeNotes(currentUserId)
        .map<List<StudyNote>, UiState<List<StudyNote>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Failed to load study notes"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val todayDateKey: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    val syllabusProgressState: StateFlow<UiState<List<SyllabusProgress>>> = repository.observeSyllabusProgress(currentUserId)
        .map<List<SyllabusProgress>, UiState<List<SyllabusProgress>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Failed to load syllabus progress"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val dailyHabitState: StateFlow<UiState<DailyHabitRecord?>> = repository.observeDailyHabit(currentUserId, todayDateKey)
        .map<DailyHabitRecord?, UiState<DailyHabitRecord?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Failed to load daily habits"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val examApplicationsState: StateFlow<UiState<List<ExamApplicationTracker>>> =
        repository.observeExamApplications(currentUserId)
            .map<List<ExamApplicationTracker>, UiState<List<ExamApplicationTracker>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(UiState.Error((firestoreError ?: error).message ?: "Failed to load applications"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val analytics: StateFlow<AnalyticsSnapshot> = attemptsState
        .map { state ->
            val list = (state as? UiState.Success)?.data.orEmpty()
            computeAnalytics(list)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AnalyticsSnapshot())

    // News feed state
    private val _newsState = MutableStateFlow<UiState<List<NewsArticle>>>(UiState.Loading)
    val newsState: StateFlow<UiState<List<NewsArticle>>> = _newsState.asStateFlow()

    // AI news-to-question generation state
    private val _newsQuizState = MutableStateFlow<UiState<AiGeneratedQuizResult>?>(null)
    val newsQuizState: StateFlow<UiState<AiGeneratedQuizResult>?> = _newsQuizState.asStateFlow()
    private val _activeNewsArticle = MutableStateFlow<NewsArticle?>(null)
    val activeNewsArticle: StateFlow<NewsArticle?> = _activeNewsArticle.asStateFlow()

    // AI study plan generation state
    private val _isGeneratingPlan = MutableStateFlow(false)
    val isGeneratingPlan: StateFlow<Boolean> = _isGeneratingPlan.asStateFlow()

    // AI answer bank streaming tutor state
    private val _tutorQuestion = MutableStateFlow<ExamQuestion?>(null)
    val tutorQuestion: StateFlow<ExamQuestion?> = _tutorQuestion.asStateFlow()
    private val _tutorMessages = MutableStateFlow<List<TutorMessage>>(emptyList())
    val tutorMessages: StateFlow<List<TutorMessage>> = _tutorMessages.asStateFlow()
    private val _tutorStreamingText = MutableStateFlow<String?>(null)
    val tutorStreamingText: StateFlow<String?> = _tutorStreamingText.asStateFlow()
    private val _tutorError = MutableStateFlow<String?>(null)
    val tutorError: StateFlow<String?> = _tutorError.asStateFlow()
    private val _isTutorBusy = MutableStateFlow(false)
    val isTutorBusy: StateFlow<Boolean> = _isTutorBusy.asStateFlow()

    // AI PYQ refresher state
    private val _isUpdatingPyq = MutableStateFlow(false)
    val isUpdatingPyq: StateFlow<Boolean> = _isUpdatingPyq.asStateFlow()

    // AI lesson deep dive state
    private val _lessonDeepDiveState = MutableStateFlow<LessonDeepDiveState?>(null)
    val lessonDeepDiveState: StateFlow<LessonDeepDiveState?> = _lessonDeepDiveState.asStateFlow()

    // AI note polish state
    private val _isPolishingNote = MutableStateFlow(false)
    val isPolishingNote: StateFlow<Boolean> = _isPolishingNote.asStateFlow()

    // AI Daily Digest state
    private val _digestText = MutableStateFlow<String?>(null)
    val digestText: StateFlow<String?> = _digestText.asStateFlow()
    private val _isGeneratingDigest = MutableStateFlow(false)
    val isGeneratingDigest: StateFlow<Boolean> = _isGeneratingDigest.asStateFlow()
    private val _digestError = MutableStateFlow<String?>(null)
    val digestError: StateFlow<String?> = _digestError.asStateFlow()

    // AI Mains Answer Evaluator state
    private val _mainsEvalText = MutableStateFlow<String?>(null)
    val mainsEvalText: StateFlow<String?> = _mainsEvalText.asStateFlow()
    private val _isEvaluatingMains = MutableStateFlow(false)
    val isEvaluatingMains: StateFlow<Boolean> = _isEvaluatingMains.asStateFlow()
    private val _mainsEvalError = MutableStateFlow<String?>(null)
    val mainsEvalError: StateFlow<String?> = _mainsEvalError.asStateFlow()

    // AI Mnemonic Generator state
    private val _mnemonicText = MutableStateFlow<String?>(null)
    val mnemonicText: StateFlow<String?> = _mnemonicText.asStateFlow()
    private val _isGeneratingMnemonic = MutableStateFlow(false)
    val isGeneratingMnemonic: StateFlow<Boolean> = _isGeneratingMnemonic.asStateFlow()
    private val _mnemonicError = MutableStateFlow<String?>(null)
    val mnemonicError: StateFlow<String?> = _mnemonicError.asStateFlow()

    // Live Govt Exam Notifications & Recruitment RSS state
    private val _govtUpdatesState = MutableStateFlow<UiState<List<NewsArticle>>>(UiState.Loading)
    val govtUpdatesState: StateFlow<UiState<List<NewsArticle>>> = _govtUpdatesState.asStateFlow()

    private val _extractedNotificationState = MutableStateFlow<UiState<ExtractedNotification>?>(null)
    val extractedNotificationState: StateFlow<UiState<ExtractedNotification>?> = _extractedNotificationState.asStateFlow()
    private val _activeGovtArticle = MutableStateFlow<NewsArticle?>(null)
    val activeGovtArticle: StateFlow<NewsArticle?> = _activeGovtArticle.asStateFlow()

    // Personal AI Eligibility Checker state
    private val _eligibilityText = MutableStateFlow<String?>(null)
    val eligibilityText: StateFlow<String?> = _eligibilityText.asStateFlow()
    private val _isCheckingEligibility = MutableStateFlow(false)
    val isCheckingEligibility: StateFlow<Boolean> = _isCheckingEligibility.asStateFlow()
    private val _eligibilityError = MutableStateFlow<String?>(null)
    val eligibilityError: StateFlow<String?> = _eligibilityError.asStateFlow()

    // Mistake root cause state
    private val _mistakeInsight = MutableStateFlow<Pair<String, String>?>(null)
    val mistakeInsight: StateFlow<Pair<String, String>?> = _mistakeInsight.asStateFlow()
    private val _isAnalyzingMistake = MutableStateFlow(false)
    val isAnalyzingMistake: StateFlow<Boolean> = _isAnalyzingMistake.asStateFlow()

    // AI Mentor Chat + Google Search Grounding state
    private val _mentorMessages = MutableStateFlow<List<MentorChatMessage>>(emptyList())
    val mentorMessages: StateFlow<List<MentorChatMessage>> = _mentorMessages.asStateFlow()
    private val _mentorStreamingText = MutableStateFlow<String?>(null)
    val mentorStreamingText: StateFlow<String?> = _mentorStreamingText.asStateFlow()
    private val _mentorStreamingCitations = MutableStateFlow<List<WebSourceCitation>>(emptyList())
    val mentorStreamingCitations: StateFlow<List<WebSourceCitation>> = _mentorStreamingCitations.asStateFlow()
    private val _mentorStreamingQueries = MutableStateFlow<List<String>>(emptyList())
    val mentorStreamingQueries: StateFlow<List<String>> = _mentorStreamingQueries.asStateFlow()
    private val _isMentorBusy = MutableStateFlow(false)
    val isMentorBusy: StateFlow<Boolean> = _isMentorBusy.asStateFlow()
    private val _mentorError = MutableStateFlow<String?>(null)
    val mentorError: StateFlow<String?> = _mentorError.asStateFlow()
    private val _mentorPersona = MutableStateFlow(MentorPersona.UPSC_STRATEGIST)
    val mentorPersona: StateFlow<MentorPersona> = _mentorPersona.asStateFlow()
    private val _mentorMode = MutableStateFlow(MentorMode.GENERAL)
    val mentorMode: StateFlow<MentorMode> = _mentorMode.asStateFlow()
    private val _useGoogleSearch = MutableStateFlow(true)
    val useGoogleSearch: StateFlow<Boolean> = _useGoogleSearch.asStateFlow()

    // Gemini Live Voice Mentor state
    private val _liveVoiceStatus = MutableStateFlow<LiveVoiceStatus>(LiveVoiceStatus.Idle)
    val liveVoiceStatus: StateFlow<LiveVoiceStatus> = _liveVoiceStatus.asStateFlow()
    private val _voicePersona = MutableStateFlow(VoiceMentorPersona.VIVA_PANEL)
    val voicePersona: StateFlow<VoiceMentorPersona> = _voicePersona.asStateFlow()
    private val _voiceTranscripts = MutableStateFlow<List<VoiceTranscriptEntry>>(emptyList())
    val voiceTranscripts: StateFlow<List<VoiceTranscriptEntry>> = _voiceTranscripts.asStateFlow()
    private var liveVoiceJob: Job? = null

    // AI Visual Studio state
    private val _visualGenState = MutableStateFlow<ImageGenUiState>(ImageGenUiState.Idle)
    val visualGenState: StateFlow<ImageGenUiState> = _visualGenState.asStateFlow()

    // Question Bank AI Smart Match state
    private val _smartMatchIds = MutableStateFlow<List<String>?>(null)
    val smartMatchIds: StateFlow<List<String>?> = _smartMatchIds.asStateFlow()
    private val _smartMatchReason = MutableStateFlow<String?>(null)
    val smartMatchReason: StateFlow<String?> = _smartMatchReason.asStateFlow()
    private val _isSmartMatching = MutableStateFlow(false)
    val isSmartMatching: StateFlow<Boolean> = _isSmartMatching.asStateFlow()

    // Filter state for Bank
    private val _selectedExamFilter = MutableStateFlow("All")
    val selectedExamFilter: StateFlow<String> = _selectedExamFilter.asStateFlow()
    private val _selectedSubjectFilter = MutableStateFlow("All")
    val selectedSubjectFilter: StateFlow<String> = _selectedSubjectFilter.asStateFlow()
    private val _selectedEraFilter = MutableStateFlow("All Years")
    val selectedEraFilter: StateFlow<String> = _selectedEraFilter.asStateFlow()
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Active quiz session
    private val _quizSession = MutableStateFlow<QuizSession?>(null)
    val quizSession: StateFlow<QuizSession?> = _quizSession.asStateFlow()
    private val _remainingTimerSec = MutableStateFlow(0)
    val remainingTimerSec: StateFlow<Int> = _remainingTimerSec.asStateFlow()
    private var timerJob: Job? = null
    private var questionOpenedMs: Long = System.currentTimeMillis()

    // Transient feedback snackbar message
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureProfile(currentUserId, initialDisplayName)
        }
        refreshNews()
        refreshGovtUpdates()
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun setExamFilter(exam: String) {
        _selectedExamFilter.value = exam
    }

    fun setSubjectFilter(subject: String) {
        _selectedSubjectFilter.value = subject
    }

    fun setEraFilter(era: String) {
        _selectedEraFilter.value = era
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateProfile(targetExam: String, dailyHours: Int, examDateLabel: String) {
        viewModelScope.launch {
            val result = repository.updateProfilePreferences(
                userId = currentUserId,
                targetExam = targetExam,
                dailyHours = dailyHours.toLong(),
                examDateLabel = examDateLabel
            )
            _snackbarMessage.value = if (result.isSuccess) {
                "Target exam updated to $targetExam ($dailyHours hrs/day)"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Failed to update preferences."
            }
        }
    }

    fun updateAccountDetails(
        displayName: String,
        targetExam: String,
        dailyHours: Int,
        examDateLabel: String,
        city: String,
        education: String,
        medium: String,
        bio: String,
        negativeMarkingEnabled: Boolean,
        reminderSlot: String,
        onComplete: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            val result = repository.updateAccountDetails(
                userId = currentUserId,
                displayName = displayName,
                targetExam = targetExam,
                dailyHours = dailyHours.toLong(),
                examDateLabel = examDateLabel,
                city = city,
                education = education,
                medium = medium,
                bio = bio,
                negativeMarkingEnabled = negativeMarkingEnabled,
                reminderSlot = reminderSlot
            )
            if (result.isSuccess) {
                _snackbarMessage.value = "Account details saved"
                onComplete?.invoke()
            } else {
                _snackbarMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Failed to save account details."
            }
        }
    }

    fun toggleNegativeMarkingSetting(enabled: Boolean) {
        val current = (profileState.value as? UiState.Success)?.data ?: return
        updateAccountDetails(
            displayName = current.displayName,
            targetExam = current.targetExam,
            dailyHours = current.dailyHours.toInt(),
            examDateLabel = current.examDateLabel,
            city = current.city.orEmpty(),
            education = current.education.orEmpty(),
            medium = current.medium ?: "English",
            bio = current.bio.orEmpty(),
            negativeMarkingEnabled = enabled,
            reminderSlot = current.reminderSlot ?: "Morning"
        )
    }

    fun updateReminderSlotSetting(slot: String) {
        val current = (profileState.value as? UiState.Success)?.data ?: return
        updateAccountDetails(
            displayName = current.displayName,
            targetExam = current.targetExam,
            dailyHours = current.dailyHours.toInt(),
            examDateLabel = current.examDateLabel,
            city = current.city.orEmpty(),
            education = current.education.orEmpty(),
            medium = current.medium ?: "English",
            bio = current.bio.orEmpty(),
            negativeMarkingEnabled = current.negativeMarkingEnabled,
            reminderSlot = slot
        )
    }

    // Udemy-style Course Controls
    fun enrollInCourse(course: Course) {
        val current = (courseProgressState.value as? UiState.Success)?.data
            ?.firstOrNull { it.id == course.id }
        val completed = current?.completedLessonIds.orEmpty()
        val lastId = current?.lastLessonId?.ifBlank { null } ?: course.allLessons.firstOrNull()?.id.orEmpty()
        viewModelScope.launch {
            val res = repository.updateCourseProgress(
                userId = currentUserId,
                course = course,
                enrolled = true,
                completedLessonIds = completed,
                lastLessonId = lastId
            )
            _snackbarMessage.value = if (res.isSuccess) {
                "Enrolled in ${course.title}"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Could not enroll right now."
            }
        }
    }

    fun setLessonCompleted(course: Course, lessonId: String, completed: Boolean) {
        val current = (courseProgressState.value as? UiState.Success)?.data
            ?.firstOrNull { it.id == course.id }
        val updatedSet = current?.completedLessonIds?.toMutableSet() ?: mutableSetOf()
        if (completed) {
            updatedSet.add(lessonId)
        } else {
            updatedSet.remove(lessonId)
        }
        viewModelScope.launch {
            val res = repository.updateCourseProgress(
                userId = currentUserId,
                course = course,
                enrolled = true,
                completedLessonIds = updatedSet.toList(),
                lastLessonId = lessonId
            )
            if (res.isFailure) {
                _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to update progress."
            }
        }
    }

    fun toggleLessonCompleted(course: Course, lessonId: String) {
        val current = (courseProgressState.value as? UiState.Success)?.data
            ?.firstOrNull { it.id == course.id }
        val alreadyDone = current?.completedLessonIds?.contains(lessonId) == true
        setLessonCompleted(course, lessonId, !alreadyDone)
    }

    fun openLessonDeepDive(course: Course, lesson: CourseLesson) {
        val targetExam = (profileState.value as? UiState.Success)?.data?.targetExam ?: course.exam
        _lessonDeepDiveState.value = LessonDeepDiveState(
            courseTitle = course.title,
            lesson = lesson,
            streamingText = "",
            isBusy = true,
            error = null
        )
        viewModelScope.launch {
            try {
                val full = aiService.streamLessonDeepDive(course.title, lesson, targetExam) { partial ->
                    _lessonDeepDiveState.value = _lessonDeepDiveState.value?.copy(streamingText = partial)
                }
                if (full.isNotBlank()) {
                    _lessonDeepDiveState.value = _lessonDeepDiveState.value?.copy(
                        streamingText = full,
                        isBusy = false
                    )
                } else {
                    _lessonDeepDiveState.value = _lessonDeepDiveState.value?.copy(
                        isBusy = false,
                        error = "AI returned an empty lesson deep dive."
                    )
                }
            } catch (e: TimeoutCancellationException) {
                _lessonDeepDiveState.value = _lessonDeepDiveState.value?.copy(
                    isBusy = false,
                    error = "Deep dive timed out. Please retry."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI lesson deep dive failed", e)
                _lessonDeepDiveState.value = _lessonDeepDiveState.value?.copy(
                    isBusy = false,
                    error = e.localizedMessage ?: "Failed to generate lesson deep dive."
                )
            }
        }
    }

    fun closeLessonDeepDive() {
        _lessonDeepDiveState.value = null
    }

    // Personal Study Notes Controls
    fun saveStudyNote(
        noteId: String?,
        title: String,
        content: String,
        subject: String,
        exam: String,
        pinned: Boolean,
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            val res = repository.saveNote(
                userId = currentUserId,
                noteId = noteId,
                title = title,
                content = content,
                subject = subject,
                exam = exam,
                pinned = pinned
            )
            if (res.isSuccess) {
                _snackbarMessage.value = if (noteId == null) "Note saved" else "Note updated"
                onSuccess?.invoke()
            } else {
                _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save note."
            }
        }
    }

    fun toggleNotePinned(note: StudyNote) {
        viewModelScope.launch {
            val res = repository.saveNote(
                userId = currentUserId,
                noteId = note.id,
                title = note.title,
                content = note.content,
                subject = note.subject,
                exam = note.exam,
                pinned = !note.pinned
            )
            if (res.isFailure) {
                _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Could not update pin."
            }
        }
    }

    fun deleteStudyNote(noteId: String) {
        viewModelScope.launch {
            val res = repository.deleteNote(currentUserId, noteId)
            _snackbarMessage.value = if (res.isSuccess) {
                "Note deleted"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to delete note."
            }
        }
    }

    fun polishNoteWithAi(
        title: String,
        rawContent: String,
        subject: String,
        exam: String,
        onPolished: (String) -> Unit
    ) {
        if (rawContent.isBlank() || _isPolishingNote.value) return
        viewModelScope.launch {
            _isPolishingNote.value = true
            try {
                val polished = aiService.polishStudyNote(title, rawContent, subject, exam)
                if (polished.isNotBlank()) {
                    onPolished(polished)
                    _snackbarMessage.value = "Note polished for exam revision"
                } else {
                    _snackbarMessage.value = "AI returned an empty note."
                }
            } catch (e: TimeoutCancellationException) {
                _snackbarMessage.value = "AI polish timed out. Please retry."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI note polish failed", e)
                _snackbarMessage.value = e.localizedMessage ?: "Failed to polish note."
            } finally {
                _isPolishingNote.value = false
            }
        }
    }

    fun startTopicQuiz(topic: String, subjectFallback: String? = null) {
        val exact = PyqArchiveData.allQuestions.filter {
            it.topic.contains(topic, ignoreCase = true) ||
                topic.contains(it.topic, ignoreCase = true)
        }
        val pool = if (exact.isNotEmpty()) {
            exact
        } else if (!subjectFallback.isNullOrBlank()) {
            PyqArchiveData.allQuestions.filter { it.subject.equals(subjectFallback, ignoreCase = true) }
        } else {
            emptyList()
        }
        val quizQuestions = pool.ifEmpty { PyqArchiveData.allQuestions.shuffled().take(5) }.take(8)
        startQuiz("Practice: $topic", quizQuestions)
    }

    // 15-Feature Exam Toolkit Actions
    fun toggleSyllabusTopic(exam: String, topic: String) {
        val examKey = exam.lowercase().replace(Regex("[^a-z0-9]"), "_").take(40)
        val currentList = (syllabusProgressState.value as? UiState.Success)?.data
            ?.firstOrNull { it.id == examKey || it.exam.equals(exam, ignoreCase = true) }
            ?.completedTopics.orEmpty()
        val updated = if (currentList.contains(topic)) currentList - topic else currentList + topic
        viewModelScope.launch {
            val res = repository.updateSyllabusProgress(currentUserId, exam, updated)
            if (res.isFailure) {
                _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save syllabus progress."
            }
        }
    }

    fun toggleDailyHabit(habitId: String) {
        val current = (dailyHabitState.value as? UiState.Success)?.data
        val currentIds = current?.completedIds.orEmpty()
        val updated = if (currentIds.contains(habitId)) currentIds - habitId else currentIds + habitId
        val focusMins = current?.focusMinutes ?: 0L
        viewModelScope.launch {
            val res = repository.updateDailyHabit(currentUserId, todayDateKey, updated, focusMins)
            if (res.isFailure) {
                _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to update daily habit."
            } else if (!currentIds.contains(habitId)) {
                repository.awardBonusXp(currentUserId, 10L)
            }
        }
    }

    fun logFocusMinutes(minutes: Int) {
        val current = (dailyHabitState.value as? UiState.Success)?.data
        val updatedMinutes = (current?.focusMinutes ?: 0L) + minutes.coerceAtLeast(1).toLong()
        viewModelScope.launch {
            val res = repository.updateDailyHabit(
                userId = currentUserId,
                dateKey = todayDateKey,
                completedIds = current?.completedIds.orEmpty(),
                focusMinutes = updatedMinutes
            )
            if (res.isSuccess) {
                val xpEarned = (minutes.coerceAtLeast(5) / 5L) * 5L
                repository.awardBonusXp(currentUserId, xpEarned)
                _snackbarMessage.value = "Focus session logged (+${minutes}m • +$xpEarned XP)"
            }
        }
    }

    fun recordSpeedMathXp(correctCount: Int) {
        val xp = (correctCount * 3L).coerceIn(5L, 60L)
        viewModelScope.launch {
            repository.awardBonusXp(currentUserId, xp)
            _snackbarMessage.value = "Speed drill saved! +$xp XP earned"
        }
    }

    fun generateDailyDigest(targetExam: String) {
        val articles = (newsState.value as? UiState.Success)?.data.orEmpty()
        if (articles.isEmpty()) {
            _digestError.value = "Refresh Live Indian News first so AI can build today's digest."
            return
        }
        viewModelScope.launch {
            _isGeneratingDigest.value = true
            _digestError.value = null
            _digestText.value = ""
            try {
                val full = aiService.generateDailyDigest(articles, targetExam) { partial ->
                    _digestText.value = partial
                }
                _digestText.value = full.ifBlank { null }
                if (full.isBlank()) _digestError.value = "AI returned an empty digest."
            } catch (e: TimeoutCancellationException) {
                _digestError.value = "Digest timed out. Please retry."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Digest failed", e)
                _digestError.value = e.localizedMessage ?: "Failed to generate digest."
            } finally {
                _isGeneratingDigest.value = false
            }
        }
    }

    fun evaluateMainsAnswer(promptItem: MainsPrompt, answerText: String) {
        if (answerText.trim().length < 25) {
            _mainsEvalError.value = "Write at least a few sentences (25+ characters) before evaluating."
            return
        }
        viewModelScope.launch {
            _isEvaluatingMains.value = true
            _mainsEvalError.value = null
            _mainsEvalText.value = ""
            try {
                val full = aiService.evaluateMainsAnswer(promptItem, answerText) { partial ->
                    _mainsEvalText.value = partial
                }
                _mainsEvalText.value = full.ifBlank { null }
                if (full.isBlank()) _mainsEvalError.value = "AI returned an empty evaluation."
            } catch (e: TimeoutCancellationException) {
                _mainsEvalError.value = "Evaluation timed out. Please retry."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Mains evaluation failed", e)
                _mainsEvalError.value = e.localizedMessage ?: "Failed to evaluate answer."
            } finally {
                _isEvaluatingMains.value = false
            }
        }
    }

    fun generateMnemonics(topicOrList: String, targetExam: String) {
        if (topicOrList.trim().length < 3) {
            _mnemonicError.value = "Enter a topic or list (e.g., Tropic of Cancer states)."
            return
        }
        viewModelScope.launch {
            _isGeneratingMnemonic.value = true
            _mnemonicError.value = null
            _mnemonicText.value = ""
            try {
                val full = aiService.generateMnemonics(topicOrList.trim(), targetExam) { partial ->
                    _mnemonicText.value = partial
                }
                _mnemonicText.value = full.ifBlank { null }
                if (full.isBlank()) _mnemonicError.value = "AI returned an empty mnemonic."
            } catch (e: TimeoutCancellationException) {
                _mnemonicError.value = "Mnemonic generation timed out."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Mnemonic failed", e)
                _mnemonicError.value = e.localizedMessage ?: "Failed to generate mnemonic."
            } finally {
                _isGeneratingMnemonic.value = false
            }
        }
    }

    fun analyzeMistakePattern(subject: String, topic: String, wrongCount: Int, targetExam: String) {
        viewModelScope.launch {
            _isAnalyzingMistake.value = true
            try {
                val analysis = aiService.analyzeMistakeRootCause(subject, topic, wrongCount, targetExam)
                _mistakeInsight.value = "$topic ($subject)" to analysis
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _snackbarMessage.value = e.localizedMessage ?: "Could not analyze mistake pattern."
            } finally {
                _isAnalyzingMistake.value = false
            }
        }
    }

    fun clearMistakeInsight() {
        _mistakeInsight.value = null
    }

    fun refreshNews() {
        viewModelScope.launch {
            _newsState.value = UiState.Loading
            val res = newsRepository.fetchLiveIndianNews()
            _newsState.value = if (res.isSuccess) {
                UiState.Success(res.getOrDefault(emptyList()))
            } else {
                UiState.Error(res.exceptionOrNull()?.message ?: "Could not load Indian news feeds.")
            }
        }
    }

    fun refreshGovtUpdates() {
        viewModelScope.launch {
            _govtUpdatesState.value = UiState.Loading
            val res = newsRepository.fetchLiveGovtUpdates()
            _govtUpdatesState.value = if (res.isSuccess) {
                UiState.Success(res.getOrDefault(emptyList()))
            } else {
                UiState.Error(res.exceptionOrNull()?.message ?: "Could not load live government feeds.")
            }
        }
    }

    fun extractNotification(article: NewsArticle) {
        viewModelScope.launch {
            _activeGovtArticle.value = article
            _extractedNotificationState.value = UiState.Loading
            try {
                val extracted = aiService.extractExamNotificationDetails(article)
                _extractedNotificationState.value = UiState.Success(extracted)
            } catch (e: TimeoutCancellationException) {
                _extractedNotificationState.value = UiState.Error("Extraction timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI notification extraction failed", e)
                _extractedNotificationState.value = UiState.Error(
                    e.localizedMessage ?: "Failed to extract details from this update."
                )
            }
        }
    }

    fun clearExtractedNotification() {
        _extractedNotificationState.value = null
        _activeGovtArticle.value = null
    }

    fun checkEligibility(portal: OfficialExamPortal, details: String) {
        if (details.trim().length < 5) {
            _eligibilityError.value = "Enter your age, degree/qualification, and category (e.g., 24 yrs, B.Tech, UR)."
            return
        }
        val profile = (profileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            _isCheckingEligibility.value = true
            _eligibilityError.value = null
            _eligibilityText.value = ""
            try {
                val full = aiService.checkStudentEligibility(portal, profile, details.trim()) { partial ->
                    _eligibilityText.value = partial
                }
                _eligibilityText.value = full.ifBlank { null }
                if (full.isBlank()) _eligibilityError.value = "AI returned an empty eligibility report."
            } catch (e: TimeoutCancellationException) {
                _eligibilityError.value = "Eligibility check timed out. Please retry."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Eligibility check failed", e)
                _eligibilityError.value = e.localizedMessage ?: "Could not check eligibility right now."
            } finally {
                _isCheckingEligibility.value = false
            }
        }
    }

    fun clearEligibility() {
        _eligibilityText.value = null
        _eligibilityError.value = null
    }

    fun setExamApplicationStatus(portalId: String, examName: String, status: String, note: String = "") {
        viewModelScope.launch {
            val res = repository.upsertExamApplication(
                userId = currentUserId,
                examId = portalId,
                examName = examName,
                status = status,
                note = note
            )
            _snackbarMessage.value = if (res.isSuccess) {
                val label = when (status) {
                    "WATCHLIST" -> "Watchlist"
                    "APPLIED" -> "Applied"
                    "ADMIT_CARD" -> "Admit Card"
                    "COMPLETED" -> "Completed"
                    else -> status
                }
                "$examName marked as $label"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Could not update application tracker."
            }
        }
    }

    fun removeExamApplication(examId: String) {
        viewModelScope.launch {
            val res = repository.deleteExamApplication(currentUserId, examId)
            _snackbarMessage.value = if (res.isSuccess) {
                "Removed from your exam tracker"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Could not remove exam tracker."
            }
        }
    }

    fun generateQuestionsFromArticle(article: NewsArticle, targetExam: String) {
        viewModelScope.launch {
            _activeNewsArticle.value = article
            _newsQuizState.value = UiState.Loading
            try {
                val result = aiService.generateQuestionsFromNews(
                    headline = article.title,
                    summary = article.summary,
                    source = article.source,
                    sourceUrl = article.link,
                    targetExam = targetExam
                )
                _newsQuizState.value = UiState.Success(result)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI news question generation timed out", e)
                _newsQuizState.value = UiState.Error("Generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI news question generation failed", e)
                _newsQuizState.value = UiState.Error(e.localizedMessage ?: "Failed to generate questions.")
            }
        }
    }

    fun clearNewsQuizSheet() {
        _newsQuizState.value = null
        _activeNewsArticle.value = null
    }

    fun saveQuestionToBank(
        question: ExamQuestion,
        origin: String = if (question.source == "AI_NEWS") "AI_NEWS" else "PYQ",
        sourceTitle: String? = question.conceptTag
    ) {
        viewModelScope.launch {
            val res = repository.saveQuestion(
                userId = currentUserId,
                question = question,
                origin = origin,
                sourceTitle = sourceTitle,
                sourceUrl = question.sourceUrl
            )
            _snackbarMessage.value = if (res.isSuccess) {
                "Saved to your Answer Bank"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Could not save question."
            }
        }
    }

    fun toggleSavedMastered(question: SavedQuestion) {
        viewModelScope.launch {
            val res = repository.toggleQuestionMastered(currentUserId, question.id, !question.mastered)
            if (res.isFailure) {
                _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Could not update status."
            }
        }
    }

    fun deleteSavedQuestion(questionId: String) {
        viewModelScope.launch {
            val res = repository.deleteSavedQuestion(currentUserId, questionId)
            _snackbarMessage.value = if (res.isSuccess) {
                "Removed from Answer Bank"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Could not delete question."
            }
        }
    }

    fun generatePersonalizedPlan(targetExam: String, dailyHours: Int, examDateLabel: String) {
        viewModelScope.launch {
            _isGeneratingPlan.value = true
            try {
                val drafts = aiService.generateStudyPlan(
                    targetExam = targetExam,
                    dailyHours = dailyHours,
                    examDateLabel = examDateLabel,
                    analytics = analytics.value
                )
                val saveRes = repository.replaceStudyPlan(currentUserId, drafts)
                _snackbarMessage.value = if (saveRes.isSuccess) {
                    "New AI 7-day plan created for $targetExam!"
                } else {
                    saveRes.exceptionOrNull()?.localizedMessage ?: "Generated plan, but failed saving."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Study plan generation timed out", e)
                _snackbarMessage.value = "Plan generation timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Study plan generation failed", e)
                _snackbarMessage.value = e.localizedMessage ?: "Failed to build AI study plan."
            } finally {
                _isGeneratingPlan.value = false
            }
        }
    }

    fun togglePlanTask(task: StudyPlanTask) {
        viewModelScope.launch {
            val res = repository.togglePlanTaskCompleted(currentUserId, task.id, !task.completed)
            if (res.isFailure) {
                _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to update task."
            }
        }
    }

    // Quiz Session Controls
    fun startQuiz(
        title: String,
        questions: List<ExamQuestion>,
        isTimedMock: Boolean = false,
        negativeMarkingEnabled: Boolean = (profileState.value as? UiState.Success)?.data?.negativeMarkingEnabled ?: false
    ) {
        if (questions.isEmpty()) {
            _snackbarMessage.value = "No matching questions found for this drill."
            return
        }
        timerJob?.cancel()
        val timeBudget = if (isTimedMock) questions.size * 60 else 0
        _quizSession.value = QuizSession(
            title = title,
            questions = questions,
            isTimedMock = isTimedMock,
            negativeMarkingEnabled = negativeMarkingEnabled,
            totalTimeSec = timeBudget
        )
        _remainingTimerSec.value = timeBudget
        questionOpenedMs = System.currentTimeMillis()
        if (isTimedMock) {
            timerJob = viewModelScope.launch {
                while (_remainingTimerSec.value > 0 && _quizSession.value?.isFinished == false) {
                    delay(1000L)
                    _remainingTimerSec.value -= 1
                }
                if (_remainingTimerSec.value == 0 && _quizSession.value?.isFinished == false) {
                    finishQuiz()
                }
            }
        }
    }

    fun startRealExamHall(
        portal: OfficialExamPortal,
        questions: List<ExamQuestion>,
        fullOfficialTimer: Boolean
    ) {
        if (questions.isEmpty()) {
            _snackbarMessage.value = "No matching questions found for this exam hall."
            return
        }
        timerJob?.cancel()
        val timeBudget = if (fullOfficialTimer) portal.officialDurationMin * 60 else questions.size * 60
        _quizSession.value = QuizSession(
            title = "Exam Hall • ${portal.name.substringBefore(" (")}",
            questions = questions,
            isTimedMock = true,
            negativeMarkingEnabled = true,
            totalTimeSec = timeBudget,
            positiveMarks = portal.positiveMarks,
            negativeMarks = portal.negativeMarks,
            isRealExamHall = true
        )
        _remainingTimerSec.value = timeBudget
        questionOpenedMs = System.currentTimeMillis()
        timerJob = viewModelScope.launch {
            while (_remainingTimerSec.value > 0 && _quizSession.value?.isFinished == false) {
                delay(1000L)
                _remainingTimerSec.value -= 1
            }
            if (_remainingTimerSec.value == 0 && _quizSession.value?.isFinished == false) {
                finishQuiz()
            }
        }
    }

    fun startWeakTopicDrill(subject: String, topic: String) {
        val exact = PyqArchiveData.allQuestions.filter {
            it.topic.equals(topic, ignoreCase = true) || it.subject.equals(subject, ignoreCase = true)
        }
        val drillList = exact.ifEmpty { PyqArchiveData.allQuestions.shuffled().take(5) }
        startQuiz("Rescue Drill: $topic", drillList.take(8))
    }

    fun selectAnswer(optionIndex: Int) {
        val session = _quizSession.value ?: return
        if (session.isFinished) return
        val qIdx = session.currentIndex
        val q = session.questions.getOrNull(qIdx) ?: return
        val alreadyAnswered = session.selectedAnswers.containsKey(qIdx)
        val newSelected = session.selectedAnswers + (qIdx to optionIndex)
        val newRevealed = if (!session.isTimedMock) session.revealedIndices + qIdx else session.revealedIndices
        _quizSession.value = session.copy(
            selectedAnswers = newSelected,
            revealedIndices = newRevealed
        )
        if (!alreadyAnswered && !session.isTimedMock) {
            val spent = ((System.currentTimeMillis() - questionOpenedMs) / 1000L).toInt().coerceIn(1, 600)
            viewModelScope.launch {
                repository.recordAttempt(currentUserId, q, optionIndex, spent)
            }
        }
    }

    fun goToQuestion(index: Int) {
        val session = _quizSession.value ?: return
        if (index in session.questions.indices) {
            _quizSession.value = session.copy(currentIndex = index)
            questionOpenedMs = System.currentTimeMillis()
        }
    }

    fun toggleFlagCurrentQuestion() {
        val session = _quizSession.value ?: return
        if (session.isFinished) return
        val idx = session.currentIndex
        val nextFlags = if (session.flaggedIndices.contains(idx)) {
            session.flaggedIndices - idx
        } else {
            session.flaggedIndices + idx
        }
        _quizSession.value = session.copy(flaggedIndices = nextFlags)
    }

    fun finishQuiz() {
        val session = _quizSession.value ?: return
        timerJob?.cancel()
        if (session.isTimedMock && !session.isFinished) {
            val avgSpent = if (session.selectedAnswers.isNotEmpty()) {
                val elapsed = ((System.currentTimeMillis() - session.startedAtMs) / 1000L).toInt()
                (elapsed / session.selectedAnswers.size).coerceIn(5, 300)
            } else {
                0
            }
            viewModelScope.launch {
                session.selectedAnswers.forEach { (idx, sel) ->
                    session.questions.getOrNull(idx)?.let { q ->
                        repository.recordAttempt(currentUserId, q, sel, avgSpent)
                    }
                }
            }
        }
        _quizSession.value = session.copy(
            isFinished = true,
            revealedIndices = session.questions.indices.toSet()
        )
    }

    fun exitQuiz() {
        timerJob?.cancel()
        _quizSession.value = null
    }

    fun updateCurrentPyqWithLiveContext(pyq: ExamQuestion, targetExam: String) {
        viewModelScope.launch {
            _isUpdatingPyq.value = true
            try {
                val updated = aiService.updatePyqWithCurrentContext(pyq, targetExam)
                repository.saveQuestion(
                    userId = currentUserId,
                    question = updated,
                    origin = "UPDATED_PYQ",
                    sourceTitle = "Updated from ${pyq.exam} ${pyq.year}"
                )
                _snackbarMessage.value = "Updated 2026 version saved to your Answer Bank!"
                startQuiz("2026 AI Refresh • ${pyq.topic}", listOf(updated))
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "PYQ update timed out", e)
                _snackbarMessage.value = "AI update timed out. Please retry."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "PYQ update failed", e)
                _snackbarMessage.value = e.localizedMessage ?: "Failed to update PYQ."
            } finally {
                _isUpdatingPyq.value = false
            }
        }
    }

    // AI Answer Bank Tutor Sheet
    fun openAiTutor(question: ExamQuestion, selectedIndex: Int? = null) {
        _tutorQuestion.value = question
        _tutorMessages.value = emptyList()
        _tutorError.value = null
        _tutorStreamingText.value = ""
        _isTutorBusy.value = true

        viewModelScope.launch {
            try {
                val full = aiService.streamAnswerExplanation(question, selectedIndex) { partial ->
                    _tutorStreamingText.value = partial
                }
                if (full.isNotBlank()) {
                    _tutorMessages.value = listOf(TutorMessage(isUser = false, text = full))
                    _tutorStreamingText.value = null
                } else {
                    _tutorError.value = "AI returned an empty explanation."
                }
            } catch (e: TimeoutCancellationException) {
                _tutorError.value = "Tutor timed out. Please tap Retry."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI tutor explain failed", e)
                _tutorError.value = e.localizedMessage ?: "Failed to load AI explanation."
            } finally {
                _isTutorBusy.value = false
            }
        }
    }

    fun sendTutorFollowUp(userText: String) {
        val question = _tutorQuestion.value ?: return
        val trimmed = userText.trim()
        if (trimmed.isEmpty() || _isTutorBusy.value) return

        val currentHistory = _tutorMessages.value
        _tutorMessages.value = currentHistory + TutorMessage(isUser = true, text = trimmed)
        _tutorError.value = null
        _tutorStreamingText.value = ""
        _isTutorBusy.value = true

        viewModelScope.launch {
            try {
                val reply = aiService.streamTutorFollowUp(question, currentHistory, trimmed) { partial ->
                    _tutorStreamingText.value = partial
                }
                if (reply.isNotBlank()) {
                    _tutorMessages.value = _tutorMessages.value + TutorMessage(isUser = false, text = reply)
                    _tutorStreamingText.value = null
                } else {
                    _tutorError.value = "AI returned an empty reply."
                }
            } catch (e: TimeoutCancellationException) {
                _tutorError.value = "Reply timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI tutor follow-up failed", e)
                _tutorError.value = e.localizedMessage ?: "Could not reach AI Tutor."
            } finally {
                _isTutorBusy.value = false
            }
        }
    }

    fun closeAiTutor() {
        _tutorQuestion.value = null
        _tutorMessages.value = emptyList()
        _tutorStreamingText.value = null
        _tutorError.value = null
    }

    // AI Mentor Chat + Google Search Grounding Controls
    fun selectMentorPersona(persona: MentorPersona) {
        _mentorPersona.value = persona
    }

    fun selectMentorMode(mode: MentorMode) {
        _mentorMode.value = mode
    }

    fun toggleMentorGoogleSearch(enabled: Boolean) {
        _useGoogleSearch.value = enabled
    }

    fun clearMentorChat() {
        _mentorMessages.value = emptyList()
        _mentorStreamingText.value = null
        _mentorStreamingCitations.value = emptyList()
        _mentorStreamingQueries.value = emptyList()
        _mentorError.value = null
    }

    fun sendMentorMessage(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty() || _isMentorBusy.value) return
        val targetExam = (profileState.value as? UiState.Success)?.data?.targetExam ?: "UPSC CSE"
        val historySnapshot = _mentorMessages.value
        val mode = _mentorMode.value
        val persona = _mentorPersona.value
        val useSearch = _useGoogleSearch.value

        _mentorMessages.value = historySnapshot + MentorChatMessage(isUser = true, text = trimmed)
        _mentorStreamingText.value = ""
        _mentorStreamingCitations.value = emptyList()
        _mentorStreamingQueries.value = emptyList()
        _mentorError.value = null
        _isMentorBusy.value = true

        viewModelScope.launch {
            try {
                val result = aiLabService.streamMentorReply(
                    history = historySnapshot,
                    userPrompt = trimmed,
                    persona = persona,
                    mode = mode,
                    useGoogleSearch = useSearch,
                    targetExam = targetExam
                ) { partial, cites, queries ->
                    _mentorStreamingText.value = partial
                    _mentorStreamingCitations.value = cites
                    _mentorStreamingQueries.value = queries
                }
                if (result.text.isNotBlank()) {
                    _mentorMessages.value = _mentorMessages.value + MentorChatMessage(
                        isUser = false,
                        text = result.text,
                        modeLabel = "${persona.shortTag} • ${mode.label}",
                        usedSearchGrounding = useSearch,
                        citations = result.citations,
                        searchQueries = result.searchQueries
                    )
                } else {
                    _mentorError.value = "AI returned an empty response. Please retry."
                }
                _mentorStreamingText.value = null
                _mentorStreamingCitations.value = emptyList()
                _mentorStreamingQueries.value = emptyList()
            } catch (e: TimeoutCancellationException) {
                _mentorError.value = "Request timed out. Try Fast mode or retry."
                _mentorStreamingText.value = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Mentor chat failed", e)
                _mentorError.value = e.localizedMessage ?: "Failed to reach AI Mentor."
                _mentorStreamingText.value = null
            } finally {
                _isMentorBusy.value = false
            }
        }
    }

    // Gemini Live Voice Mentor Controls
    fun selectVoicePersona(persona: VoiceMentorPersona) {
        _voicePersona.value = persona
    }

    fun startLiveVoiceSession() {
        if (_liveVoiceStatus.value is LiveVoiceStatus.Connecting || _liveVoiceStatus.value is LiveVoiceStatus.Active) return
        val targetExam = (profileState.value as? UiState.Success)?.data?.targetExam ?: "UPSC CSE"
        val persona = _voicePersona.value
        _voiceTranscripts.value = emptyList()
        _liveVoiceStatus.value = LiveVoiceStatus.Connecting

        liveVoiceJob?.cancel()
        liveVoiceJob = viewModelScope.launch {
            try {
                _liveVoiceStatus.value = LiveVoiceStatus.Active
                liveVoiceManager.startConversation(
                    persona = persona,
                    targetExam = targetExam,
                    onTranscript = { userText, modelText ->
                        val updated = _voiceTranscripts.value.toMutableList()
                        if (!userText.isNullOrBlank()) {
                            updated.add(VoiceTranscriptEntry(isUser = true, text = userText.trim()))
                        }
                        if (!modelText.isNullOrBlank()) {
                            updated.add(VoiceTranscriptEntry(isUser = false, text = modelText.trim()))
                        }
                        _voiceTranscripts.value = updated.takeLast(40)
                    },
                    onGoAway = { notice ->
                        _snackbarMessage.value = notice
                    }
                )
            } catch (e: CancellationException) {
                _liveVoiceStatus.value = LiveVoiceStatus.Idle
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Live voice session failed", e)
                _liveVoiceStatus.value = LiveVoiceStatus.Error(
                    e.localizedMessage ?: "Live Voice API failed to connect. Verify project model access and microphone."
                )
            }
        }
    }

    fun stopLiveVoiceSession() {
        liveVoiceJob?.cancel()
        liveVoiceJob = null
        liveVoiceManager.stopConversation()
        viewModelScope.launch {
            liveVoiceManager.closeSession()
        }
        if (_liveVoiceStatus.value !is LiveVoiceStatus.Error) {
            _liveVoiceStatus.value = LiveVoiceStatus.Idle
        }
    }

    // AI Visual Studio Controls
    fun generateStudyVisual(prompt: String, aspectRatio: AspectRatio) {
        val trimmed = prompt.trim()
        if (trimmed.length < 8 || _visualGenState.value is ImageGenUiState.Loading) return
        viewModelScope.launch {
            _visualGenState.value = ImageGenUiState.Loading
            try {
                val bitmap = aiLabService.generateStudyVisual(trimmed, aspectRatio)
                _visualGenState.value = ImageGenUiState.Success(bitmap = bitmap, prompt = trimmed)
            } catch (e: TimeoutCancellationException) {
                _visualGenState.value = ImageGenUiState.Error("Image generation timed out after 60 seconds.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Study visual generation failed", e)
                _visualGenState.value = ImageGenUiState.Error(
                    e.localizedMessage ?: "Image generation failed. Verify Firebase Blaze plan and model access."
                )
            }
        }
    }

    fun clearStudyVisual() {
        _visualGenState.value = ImageGenUiState.Idle
    }

    // Question Bank AI Smart Match Controls
    fun runSmartMatchSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.length < 3 || _isSmartMatching.value) return
        val targetExam = (profileState.value as? UiState.Success)?.data?.targetExam ?: "UPSC CSE"
        viewModelScope.launch {
            _isSmartMatching.value = true
            try {
                val result = aiLabService.smartMatchQuestions(
                    query = trimmed,
                    candidates = PyqArchiveData.allQuestions,
                    targetExam = targetExam
                )
                _smartMatchIds.value = result.matchedIds
                _smartMatchReason.value = result.reasoning
                if (result.matchedIds.isEmpty()) {
                    _snackbarMessage.value = "No close conceptual matches found for \"$trimmed\"."
                }
            } catch (e: TimeoutCancellationException) {
                _snackbarMessage.value = "Smart Match timed out. Please retry."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Smart Match failed", e)
                _snackbarMessage.value = e.localizedMessage ?: "Smart Match failed."
            } finally {
                _isSmartMatching.value = false
            }
        }
    }

    fun clearSmartMatch() {
        _smartMatchIds.value = null
        _smartMatchReason.value = null
    }

    private fun computeAnalytics(attempts: List<QuizAttempt>): AnalyticsSnapshot =
        AnalyticsCalculator.compute(attempts)

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        liveVoiceJob?.cancel()
        liveVoiceManager.stopConversation()
    }
}
