package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.CoursesData
import com.example.data.GeminiAiService
import com.example.data.NewsRepository
import com.example.data.PyqArchiveData
import com.example.data.SankalpRepository
import com.example.data.UiState
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.components.AiTutorBottomSheet
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AiMentorChatScreen
import com.example.ui.screens.AiVisualStudioScreen
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.CheatSheetsScreen
import com.example.ui.screens.CountdownCutoffScreen
import com.example.ui.screens.CourseDetailScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.DailyDigestScreen
import com.example.ui.screens.EditProfileScreen
import com.example.ui.screens.ExamNotificationsScreen
import com.example.ui.screens.ExamToolRoute
import com.example.ui.screens.ExamToolkitHubScreen
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.FocusTimerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LessonPlayerScreen
import com.example.ui.screens.LiveVoiceMentorScreen
import com.example.ui.screens.MainsPracticeScreen
import com.example.ui.screens.MistakeVaultScreen
import com.example.ui.screens.MnemonicLabScreen
import com.example.ui.screens.MockBuilderScreen
import com.example.ui.screens.NewsRadarScreen
import com.example.ui.screens.QuestionBankScreen
import com.example.ui.screens.QuizSessionScreen
import com.example.ui.screens.RealExamSimulatorScreen
import com.example.ui.screens.SpeedMathScreen
import com.example.ui.screens.StudyNotesScreen
import com.example.ui.screens.StudyPlanScreen
import com.example.ui.screens.SyllabusTrackerScreen
import com.example.ui.theme.SankalpPrepTheme
import com.example.ui.viewmodel.SankalpViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    LEARN("Learn", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories, "nav_learn"),
    BANK("Bank", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_bank"),
    NEWS("Live AI", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_news"),
    ACCOUNT("Account", Icons.Rounded.Person, Icons.Outlined.Person, "nav_account")
}

private sealed interface SubScreen {
    data class CourseDetail(val courseId: String) : SubScreen
    data class LessonPlayer(val courseId: String, val lessonId: String) : SubScreen
    data object EditProfile : SubScreen
    data object Analytics : SubScreen
    data object StudyPlan : SubScreen
    data object Flashcards : SubScreen
    data object StudyNotes : SubScreen
    data object ExamToolkit : SubScreen
    data object MockBuilder : SubScreen
    data object SpeedMath : SubScreen
    data object FocusTimer : SubScreen
    data object SyllabusTracker : SubScreen
    data object MistakeVault : SubScreen
    data object CheatSheets : SubScreen
    data object CountdownCutoff : SubScreen
    data object DailyDigest : SubScreen
    data object MainsPractice : SubScreen
    data object MnemonicLab : SubScreen
    data object ExamNotifications : SubScreen
    data class RealExamSimulator(val portalId: String? = null) : SubScreen
    data object AiMentorChat : SubScreen
    data object LiveVoiceMentor : SubScreen
    data object AiVisualStudio : SubScreen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Step 1: Configure Firebase App Check with launch intent before any UI or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            SankalpPrepTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SankalpAppRoot()
                }
            }
        }
    }
}

@Composable
private fun SankalpAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            val viewModel: SankalpViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        SankalpViewModel(
                            repository = SankalpRepository(db),
                            newsRepository = NewsRepository(),
                            aiService = GeminiAiService(),
                            currentUserId = user.uid,
                            initialDisplayName = user.displayName ?: "Aspirant"
                        )
                    }
                }
            )
            SankalpMainShell(
                viewModel = viewModel,
                userEmail = user.email,
                userUid = user.uid,
                isEmailVerified = user.isEmailVerified
            )
        }
    }
}

@Composable
private fun SankalpMainShell(
    viewModel: SankalpViewModel,
    userEmail: String?,
    userUid: String,
    isEmailVerified: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val attemptsState by viewModel.attemptsState.collectAsStateWithLifecycle()
    val savedState by viewModel.savedQuestionsState.collectAsStateWithLifecycle()
    val planState by viewModel.studyPlanState.collectAsStateWithLifecycle()
    val courseProgressState by viewModel.courseProgressState.collectAsStateWithLifecycle()
    val notesState by viewModel.notesState.collectAsStateWithLifecycle()
    val syllabusProgressState by viewModel.syllabusProgressState.collectAsStateWithLifecycle()
    val dailyHabitState by viewModel.dailyHabitState.collectAsStateWithLifecycle()
    val examApplicationsState by viewModel.examApplicationsState.collectAsStateWithLifecycle()
    val govtUpdatesState by viewModel.govtUpdatesState.collectAsStateWithLifecycle()
    val extractedNotificationState by viewModel.extractedNotificationState.collectAsStateWithLifecycle()
    val activeGovtArticle by viewModel.activeGovtArticle.collectAsStateWithLifecycle()
    val eligibilityText by viewModel.eligibilityText.collectAsStateWithLifecycle()
    val isCheckingEligibility by viewModel.isCheckingEligibility.collectAsStateWithLifecycle()
    val eligibilityError by viewModel.eligibilityError.collectAsStateWithLifecycle()
    val analytics by viewModel.analytics.collectAsStateWithLifecycle()
    val newsState by viewModel.newsState.collectAsStateWithLifecycle()
    val newsQuizState by viewModel.newsQuizState.collectAsStateWithLifecycle()
    val activeNewsArticle by viewModel.activeNewsArticle.collectAsStateWithLifecycle()
    val isGeneratingPlan by viewModel.isGeneratingPlan.collectAsStateWithLifecycle()
    val isUpdatingPyq by viewModel.isUpdatingPyq.collectAsStateWithLifecycle()
    val lessonDeepDiveState by viewModel.lessonDeepDiveState.collectAsStateWithLifecycle()
    val isPolishingNote by viewModel.isPolishingNote.collectAsStateWithLifecycle()
    val digestText by viewModel.digestText.collectAsStateWithLifecycle()
    val isGeneratingDigest by viewModel.isGeneratingDigest.collectAsStateWithLifecycle()
    val digestError by viewModel.digestError.collectAsStateWithLifecycle()
    val mainsEvalText by viewModel.mainsEvalText.collectAsStateWithLifecycle()
    val isEvaluatingMains by viewModel.isEvaluatingMains.collectAsStateWithLifecycle()
    val mainsEvalError by viewModel.mainsEvalError.collectAsStateWithLifecycle()
    val mnemonicText by viewModel.mnemonicText.collectAsStateWithLifecycle()
    val isGeneratingMnemonic by viewModel.isGeneratingMnemonic.collectAsStateWithLifecycle()
    val mnemonicError by viewModel.mnemonicError.collectAsStateWithLifecycle()
    val mistakeInsight by viewModel.mistakeInsight.collectAsStateWithLifecycle()
    val isAnalyzingMistake by viewModel.isAnalyzingMistake.collectAsStateWithLifecycle()
    val quizSession by viewModel.quizSession.collectAsStateWithLifecycle()
    val remainingTimerSec by viewModel.remainingTimerSec.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val selectedExamFilter by viewModel.selectedExamFilter.collectAsStateWithLifecycle()
    val selectedSubjectFilter by viewModel.selectedSubjectFilter.collectAsStateWithLifecycle()
    val selectedEraFilter by viewModel.selectedEraFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    val tutorQuestion by viewModel.tutorQuestion.collectAsStateWithLifecycle()
    val tutorMessages by viewModel.tutorMessages.collectAsStateWithLifecycle()
    val tutorStreamingText by viewModel.tutorStreamingText.collectAsStateWithLifecycle()
    val tutorError by viewModel.tutorError.collectAsStateWithLifecycle()
    val isTutorBusy by viewModel.isTutorBusy.collectAsStateWithLifecycle()

    val mentorMessages by viewModel.mentorMessages.collectAsStateWithLifecycle()
    val mentorStreamingText by viewModel.mentorStreamingText.collectAsStateWithLifecycle()
    val mentorStreamingCitations by viewModel.mentorStreamingCitations.collectAsStateWithLifecycle()
    val mentorStreamingQueries by viewModel.mentorStreamingQueries.collectAsStateWithLifecycle()
    val isMentorBusy by viewModel.isMentorBusy.collectAsStateWithLifecycle()
    val mentorError by viewModel.mentorError.collectAsStateWithLifecycle()
    val mentorPersona by viewModel.mentorPersona.collectAsStateWithLifecycle()
    val mentorMode by viewModel.mentorMode.collectAsStateWithLifecycle()
    val useGoogleSearch by viewModel.useGoogleSearch.collectAsStateWithLifecycle()

    val liveVoiceStatus by viewModel.liveVoiceStatus.collectAsStateWithLifecycle()
    val voicePersona by viewModel.voicePersona.collectAsStateWithLifecycle()
    val voiceTranscripts by viewModel.voiceTranscripts.collectAsStateWithLifecycle()

    val visualGenState by viewModel.visualGenState.collectAsStateWithLifecycle()
    val smartMatchIds by viewModel.smartMatchIds.collectAsStateWithLifecycle()
    val smartMatchReason by viewModel.smartMatchReason.collectAsStateWithLifecycle()
    val isSmartMatching by viewModel.isSmartMatching.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val attempts = (attemptsState as? UiState.Success)?.data.orEmpty()
    val savedQuestions = (savedState as? UiState.Success)?.data.orEmpty()
    val studyPlan = (planState as? UiState.Success)?.data.orEmpty()
    val courseProgressList = (courseProgressState as? UiState.Success)?.data.orEmpty()
    val notes = (notesState as? UiState.Success)?.data.orEmpty()
    val syllabusProgressList = (syllabusProgressState as? UiState.Success)?.data.orEmpty()
    val dailyHabit = (dailyHabitState as? UiState.Success)?.data
    val examApplications = (examApplicationsState as? UiState.Success)?.data.orEmpty()
    val targetExam = profile?.targetExam ?: "UPSC CSE"

    val enrolledCoursesCount = remember(courseProgressList) { courseProgressList.count { it.enrolled } }
    val flashcardsCount = remember(savedQuestions) {
        savedQuestions.size + CoursesData.allCourses.sumOf { c -> c.allLessons.sumOf { it.keyFacts.take(2).size } }
    }

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var subScreen by remember { mutableStateOf<SubScreen?>(null) }
    var bankInitialSegment by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val activeQuiz = quizSession
    if (activeQuiz != null) {
        QuizSessionScreen(
            session = activeQuiz,
            remainingTimerSec = remainingTimerSec,
            targetExam = targetExam,
            isUpdatingPyq = isUpdatingPyq,
            onSelectAnswer = viewModel::selectAnswer,
            onNavigateQuestion = viewModel::goToQuestion,
            onToggleFlag = viewModel::toggleFlagCurrentQuestion,
            onFinishQuiz = viewModel::finishQuiz,
            onExitQuiz = viewModel::exitQuiz,
            onSaveQuestion = { q -> viewModel.saveQuestionToBank(q) },
            onOpenTutor = viewModel::openAiTutor,
            onUpdatePyqWithAi = { q -> viewModel.updateCurrentPyqWithLiveContext(q, targetExam) }
        )
    } else {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 680.dp
            val showChrome = subScreen == null
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.statusBars,
                bottomBar = {
                    if (!useRail && showChrome) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        currentTab = tab
                                        subScreen = null
                                        if (tab == AppTab.BANK) bankInitialSegment = 0
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail && showChrome) {
                        NavigationRail(
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        currentTab = tab
                                        subScreen = null
                                        if (tab == AppTab.BANK) bankInitialSegment = 0
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .let {
                                if (!showChrome) it.windowInsetsPadding(WindowInsets.navigationBars) else it
                            }
                    ) {
                        val activeSub = subScreen
                        when (activeSub) {
                            is SubScreen.CourseDetail -> {
                                val course = CoursesData.findCourse(activeSub.courseId)
                                val prog = courseProgressList.firstOrNull { it.id == activeSub.courseId }
                                if (course != null) {
                                    CourseDetailScreen(
                                        course = course,
                                        progress = prog,
                                        onBack = { subScreen = null },
                                        onEnroll = { viewModel.enrollInCourse(course) },
                                        onOpenLesson = { lesson ->
                                            subScreen = SubScreen.LessonPlayer(course.id, lesson.id)
                                        },
                                        onToggleLessonComplete = { lesson ->
                                            viewModel.toggleLessonCompleted(course, lesson.id)
                                        },
                                        onTakeTopicQuiz = {
                                            viewModel.startTopicQuiz(course.subject, course.subject)
                                        }
                                    )
                                } else {
                                    subScreen = null
                                }
                            }

                            is SubScreen.LessonPlayer -> {
                                val found = CoursesData.findLesson(activeSub.courseId, activeSub.lessonId)
                                if (found != null) {
                                    val (course, lesson) = found
                                    val prog = courseProgressList.firstOrNull { it.id == course.id }
                                    val isDone = prog?.completedLessonIds?.contains(lesson.id) == true
                                    val allLessons = course.allLessons
                                    val nextIdx = allLessons.indexOfFirst { it.id == lesson.id } + 1
                                    LessonPlayerScreen(
                                        course = course,
                                        lesson = lesson,
                                        isCompleted = isDone,
                                        deepDiveState = lessonDeepDiveState,
                                        onBack = { subScreen = SubScreen.CourseDetail(course.id) },
                                        onMarkCompleteAndNext = {
                                            viewModel.setLessonCompleted(course, lesson.id, true)
                                            if (nextIdx in allLessons.indices) {
                                                subScreen = SubScreen.LessonPlayer(course.id, allLessons[nextIdx].id)
                                            } else {
                                                subScreen = SubScreen.CourseDetail(course.id)
                                            }
                                        },
                                        onOpenDeepDive = { viewModel.openLessonDeepDive(course, lesson) },
                                        onCloseDeepDive = viewModel::closeLessonDeepDive,
                                        onPracticeTopicQuiz = {
                                            viewModel.startTopicQuiz(lesson.quizTopic, course.subject)
                                        }
                                    )
                                } else {
                                    subScreen = null
                                }
                            }

                            SubScreen.EditProfile -> EditProfileScreen(
                                profile = profile,
                                onBack = { subScreen = null },
                                onSave = { name, exam, hours, cycle, city, edu, medium, bio, negMark, reminder ->
                                    viewModel.updateAccountDetails(
                                        displayName = name,
                                        targetExam = exam,
                                        dailyHours = hours,
                                        examDateLabel = cycle,
                                        city = city,
                                        education = edu,
                                        medium = medium,
                                        bio = bio,
                                        negativeMarkingEnabled = negMark,
                                        reminderSlot = reminder,
                                        onComplete = { subScreen = null }
                                    )
                                }
                            )

                            SubScreen.Analytics -> AnalyticsScreen(
                                analytics = analytics,
                                recentAttempts = attempts,
                                onStartFirstQuiz = {
                                    viewModel.startQuiz(
                                        "30-Yr Starter Sprint",
                                        PyqArchiveData.allQuestions.shuffled().take(8)
                                    )
                                },
                                onDrillWeakTopic = viewModel::startWeakTopicDrill,
                                onOpenPlanTab = { subScreen = SubScreen.StudyPlan },
                                onBack = { subScreen = null }
                            )

                            SubScreen.StudyPlan -> StudyPlanScreen(
                                profile = profile,
                                studyPlan = studyPlan,
                                isGeneratingPlan = isGeneratingPlan,
                                onSavePreferences = viewModel::updateProfile,
                                onGenerateAiPlan = viewModel::generatePersonalizedPlan,
                                onToggleTask = viewModel::togglePlanTask,
                                onSignOut = { signOutUser(credentialManager, scope) },
                                onBack = { subScreen = null }
                            )

                            SubScreen.Flashcards -> FlashcardsScreen(
                                savedQuestions = savedQuestions,
                                onBack = { subScreen = null },
                                onMarkQuestionMastered = { sq, mastered ->
                                    if (sq.mastered != mastered) {
                                        viewModel.toggleSavedMastered(sq)
                                    }
                                }
                            )

                            SubScreen.StudyNotes -> StudyNotesScreen(
                                notes = notes,
                                targetExam = targetExam,
                                isPolishingNote = isPolishingNote,
                                onBack = { subScreen = null },
                                onSaveNote = { id, title, content, subject, exam, pinned ->
                                    viewModel.saveStudyNote(id, title, content, subject, exam, pinned)
                                },
                                onTogglePin = viewModel::toggleNotePinned,
                                onDeleteNote = viewModel::deleteStudyNote,
                                onPolishNote = viewModel::polishNoteWithAi
                            )

                            SubScreen.ExamToolkit -> ExamToolkitHubScreen(
                                totalXp = profile?.totalXp ?: 0L,
                                attempts = attempts,
                                mistakesCount = attempts.count { !it.correct },
                                focusMinutesToday = dailyHabit?.focusMinutes ?: 0L,
                                habitsDoneCount = dailyHabit?.completedIds?.size ?: 0,
                                onBack = { subScreen = null },
                                onSelectTool = { route ->
                                    subScreen = when (route) {
                                        ExamToolRoute.OFFICIAL_NOTIFICATIONS -> SubScreen.ExamNotifications
                                        ExamToolRoute.REAL_EXAM_HALL -> SubScreen.RealExamSimulator()
                                        ExamToolRoute.AI_MENTOR_CHAT -> SubScreen.AiMentorChat
                                        ExamToolRoute.LIVE_VOICE_MENTOR -> SubScreen.LiveVoiceMentor
                                        ExamToolRoute.AI_VISUAL_STUDIO -> SubScreen.AiVisualStudio
                                        ExamToolRoute.SYLLABUS_TRACKER -> SubScreen.SyllabusTracker
                                        ExamToolRoute.COUNTDOWN_CUTOFF, ExamToolRoute.DAILY_HABITS -> SubScreen.CountdownCutoff
                                        ExamToolRoute.MISTAKE_VAULT -> SubScreen.MistakeVault
                                        ExamToolRoute.FOCUS_TIMER -> SubScreen.FocusTimer
                                        ExamToolRoute.CHEAT_SHEETS -> SubScreen.CheatSheets
                                        ExamToolRoute.SPEED_MATH -> SubScreen.SpeedMath
                                        ExamToolRoute.MOCK_BUILDER -> SubScreen.MockBuilder
                                        ExamToolRoute.DAILY_DIGEST -> SubScreen.DailyDigest
                                        ExamToolRoute.MAINS_PRACTICE -> SubScreen.MainsPractice
                                        ExamToolRoute.MNEMONIC_LAB -> SubScreen.MnemonicLab
                                        ExamToolRoute.FLASHCARDS -> SubScreen.Flashcards
                                        ExamToolRoute.STUDY_NOTES -> SubScreen.StudyNotes
                                        ExamToolRoute.STUDY_PLAN -> SubScreen.StudyPlan
                                        ExamToolRoute.SAVED_REVISION -> {
                                            bankInitialSegment = 1
                                            currentTab = AppTab.BANK
                                            null
                                        }
                                    }
                                }
                            )

                            SubScreen.MockBuilder -> MockBuilderScreen(
                                defaultExam = targetExam,
                                defaultNegativeMarking = profile?.negativeMarkingEnabled == true,
                                onBack = { subScreen = SubScreen.ExamToolkit },
                                onLaunchMock = { title, pool, timed, negMark ->
                                    viewModel.startQuiz(
                                        title = title,
                                        questions = pool,
                                        isTimedMock = timed,
                                        negativeMarkingEnabled = negMark
                                    )
                                }
                            )

                            SubScreen.SpeedMath -> SpeedMathScreen(
                                onBack = { subScreen = SubScreen.ExamToolkit },
                                onSaveDrillXp = viewModel::recordSpeedMathXp
                            )

                            SubScreen.FocusTimer -> FocusTimerScreen(
                                focusMinutesToday = dailyHabit?.focusMinutes ?: 0L,
                                onBack = { subScreen = SubScreen.ExamToolkit },
                                onSessionComplete = viewModel::logFocusMinutes
                            )

                            SubScreen.SyllabusTracker -> SyllabusTrackerScreen(
                                defaultExam = targetExam,
                                progressList = syllabusProgressList,
                                onBack = { subScreen = SubScreen.ExamToolkit },
                                onToggleTopic = viewModel::toggleSyllabusTopic
                            )

                            SubScreen.MistakeVault -> MistakeVaultScreen(
                                attempts = attempts,
                                targetExam = targetExam,
                                mistakeInsight = mistakeInsight,
                                isAnalyzing = isAnalyzingMistake,
                                onBack = { subScreen = SubScreen.ExamToolkit },
                                onDrillMistakeTopic = viewModel::startWeakTopicDrill,
                                onAnalyzeMistake = { subj, topic, cnt ->
                                    viewModel.analyzeMistakePattern(subj, topic, cnt, targetExam)
                                },
                                onDismissInsight = viewModel::clearMistakeInsight
                            )

                            SubScreen.CheatSheets -> CheatSheetsScreen(
                                onBack = { subScreen = SubScreen.ExamToolkit }
                            )

                            SubScreen.CountdownCutoff -> CountdownCutoffScreen(
                                defaultExam = targetExam,
                                dailyHabit = dailyHabit,
                                onBack = { subScreen = SubScreen.ExamToolkit },
                                onToggleHabit = viewModel::toggleDailyHabit
                            )

                            SubScreen.DailyDigest -> DailyDigestScreen(
                                targetExam = targetExam,
                                digestText = digestText,
                                isBusy = isGeneratingDigest,
                                errorMessage = digestError,
                                onBack = { subScreen = SubScreen.ExamToolkit },
                                onGenerateDigest = { viewModel.generateDailyDigest(targetExam) }
                            )

                            SubScreen.MainsPractice -> MainsPracticeScreen(
                                evalText = mainsEvalText,
                                isBusy = isEvaluatingMains,
                                errorMessage = mainsEvalError,
                                onBack = { subScreen = SubScreen.ExamToolkit },
                                onEvaluate = viewModel::evaluateMainsAnswer
                            )

                            SubScreen.MnemonicLab -> MnemonicLabScreen(
                                targetExam = targetExam,
                                mnemonicText = mnemonicText,
                                isBusy = isGeneratingMnemonic,
                                errorMessage = mnemonicError,
                                onBack = { subScreen = SubScreen.ExamToolkit },
                                onGenerate = { topic -> viewModel.generateMnemonics(topic, targetExam) }
                            )

                            SubScreen.ExamNotifications -> ExamNotificationsScreen(
                                profile = profile,
                                applications = examApplications,
                                govtUpdatesState = govtUpdatesState,
                                extractedNotificationState = extractedNotificationState,
                                activeGovtArticle = activeGovtArticle,
                                eligibilityText = eligibilityText,
                                isCheckingEligibility = isCheckingEligibility,
                                eligibilityError = eligibilityError,
                                onBack = { subScreen = null },
                                onRefreshGovtUpdates = viewModel::refreshGovtUpdates,
                                onExtractNotification = viewModel::extractNotification,
                                onDismissExtracted = viewModel::clearExtractedNotification,
                                onCheckEligibility = viewModel::checkEligibility,
                                onClearEligibility = viewModel::clearEligibility,
                                onSetApplicationStatus = { portalId, name, status ->
                                    viewModel.setExamApplicationStatus(portalId, name, status)
                                },
                                onRemoveApplication = viewModel::removeExamApplication,
                                onOpenExamSimulator = { portal ->
                                    subScreen = SubScreen.RealExamSimulator(portal.id)
                                }
                            )

                            is SubScreen.RealExamSimulator -> RealExamSimulatorScreen(
                                initialPortalId = activeSub.portalId,
                                onBack = { subScreen = null },
                                onStartRealExam = { portal, questions, fullOfficialTimer ->
                                    viewModel.startRealExamHall(portal, questions, fullOfficialTimer)
                                }
                            )

                            SubScreen.AiMentorChat -> AiMentorChatScreen(
                                targetExam = targetExam,
                                messages = mentorMessages,
                                streamingText = mentorStreamingText,
                                streamingCitations = mentorStreamingCitations,
                                streamingQueries = mentorStreamingQueries,
                                isBusy = isMentorBusy,
                                errorMessage = mentorError,
                                selectedPersona = mentorPersona,
                                selectedMode = mentorMode,
                                useGoogleSearch = useGoogleSearch,
                                onSelectPersona = viewModel::selectMentorPersona,
                                onSelectMode = viewModel::selectMentorMode,
                                onToggleGoogleSearch = viewModel::toggleMentorGoogleSearch,
                                onSendMessage = viewModel::sendMentorMessage,
                                onClearChat = viewModel::clearMentorChat,
                                onOpenVoiceMentor = { subScreen = SubScreen.LiveVoiceMentor },
                                onOpenVisualStudio = { subScreen = SubScreen.AiVisualStudio },
                                onBack = { subScreen = null }
                            )

                            SubScreen.LiveVoiceMentor -> LiveVoiceMentorScreen(
                                targetExam = targetExam,
                                status = liveVoiceStatus,
                                selectedPersona = voicePersona,
                                transcripts = voiceTranscripts,
                                onSelectPersona = viewModel::selectVoicePersona,
                                onStartVoiceSession = viewModel::startLiveVoiceSession,
                                onStopVoiceSession = viewModel::stopLiveVoiceSession,
                                onBack = { subScreen = null }
                            )

                            SubScreen.AiVisualStudio -> AiVisualStudioScreen(
                                uiState = visualGenState,
                                onGenerate = viewModel::generateStudyVisual,
                                onClear = viewModel::clearStudyVisual,
                                onBack = { subScreen = null }
                            )

                            null -> when (currentTab) {
                                AppTab.HOME -> HomeScreen(
                                    profile = profile,
                                    analytics = analytics,
                                    studyPlan = studyPlan,
                                    courseProgressList = courseProgressList,
                                    savedCount = savedQuestions.size,
                                    onSelectTargetExam = { exam ->
                                        viewModel.updateProfile(
                                            targetExam = exam,
                                            dailyHours = (profile?.dailyHours ?: 5L).toInt(),
                                            examDateLabel = profile?.examDateLabel ?: "2027 Exam Cycle"
                                        )
                                    },
                                    onStartPyqSprint = { exam ->
                                        val pool = PyqArchiveData.filterQuestions(exam = exam)
                                            .ifEmpty { PyqArchiveData.allQuestions }
                                        viewModel.startQuiz("30-Yr Sprint • $exam", pool.shuffled().take(10))
                                    },
                                    onStartTimedMock = { exam ->
                                        val pool = PyqArchiveData.allQuestions.shuffled().take(10)
                                        viewModel.startQuiz(
                                            title = "Timed Mock • $exam",
                                            questions = pool,
                                            isTimedMock = true
                                        )
                                    },
                                    onStartDailyQuestion = { q ->
                                        viewModel.startQuiz("Daily PYQ Spotlight", listOf(q))
                                    },
                                    onOpenNewsTab = { currentTab = AppTab.NEWS },
                                    onOpenLearnTab = { currentTab = AppTab.LEARN },
                                    onOpenCourse = { course -> subScreen = SubScreen.CourseDetail(course.id) },
                                    onOpenAccount = { currentTab = AppTab.ACCOUNT },
                                    onOpenToolkit = { subScreen = SubScreen.ExamToolkit },
                                    onOpenNotifications = { subScreen = SubScreen.ExamNotifications },
                                    onOpenRealExamHall = { subScreen = SubScreen.RealExamSimulator() },
                                    onOpenMentorChat = { subScreen = SubScreen.AiMentorChat },
                                    onOpenVoiceMentor = { subScreen = SubScreen.LiveVoiceMentor },
                                    onOpenVisualStudio = { subScreen = SubScreen.AiVisualStudio },
                                    onOpenPlanTab = { subScreen = SubScreen.StudyPlan },
                                    onOpenAnalyticsTab = { subScreen = SubScreen.Analytics },
                                    onTogglePlanTask = viewModel::togglePlanTask,
                                    onOpenTutorForDaily = { q -> viewModel.openAiTutor(q, null) }
                                )

                                AppTab.LEARN -> CoursesScreen(
                                    courseProgressList = courseProgressList,
                                    notesCount = notes.size,
                                    flashcardsCount = flashcardsCount,
                                    onOpenCourse = { course -> subScreen = SubScreen.CourseDetail(course.id) },
                                    onEnrollCourse = viewModel::enrollInCourse,
                                    onOpenFlashcards = { subScreen = SubScreen.Flashcards },
                                    onOpenNotes = { subScreen = SubScreen.StudyNotes }
                                )

                                AppTab.BANK -> QuestionBankScreen(
                                    targetExam = targetExam,
                                    savedQuestions = savedQuestions,
                                    selectedExam = selectedExamFilter,
                                    selectedSubject = selectedSubjectFilter,
                                    selectedEra = selectedEraFilter,
                                    searchQuery = searchQuery,
                                    isUpdatingPyq = isUpdatingPyq,
                                    onExamChange = viewModel::setExamFilter,
                                    onSubjectChange = viewModel::setSubjectFilter,
                                    onEraChange = viewModel::setEraFilter,
                                    onSearchChange = viewModel::setSearchQuery,
                                    onStartQuiz = { title, list -> viewModel.startQuiz(title, list) },
                                    onSaveQuestion = { q -> viewModel.saveQuestionToBank(q) },
                                    onToggleMastered = viewModel::toggleSavedMastered,
                                    onDeleteSaved = viewModel::deleteSavedQuestion,
                                    onOpenTutor = { q -> viewModel.openAiTutor(q, null) },
                                    onUpdatePyqWithAi = { q -> viewModel.updateCurrentPyqWithLiveContext(q, targetExam) },
                                    onOpenFlashcards = { subScreen = SubScreen.Flashcards },
                                    smartMatchIds = smartMatchIds,
                                    smartMatchReason = smartMatchReason,
                                    isSmartMatching = isSmartMatching,
                                    onRunSmartMatch = viewModel::runSmartMatchSearch,
                                    onClearSmartMatch = viewModel::clearSmartMatch,
                                    initialSegment = bankInitialSegment
                                )

                                AppTab.NEWS -> NewsRadarScreen(
                                    targetExam = targetExam,
                                    newsState = newsState,
                                    newsQuizState = newsQuizState,
                                    activeArticle = activeNewsArticle,
                                    onRefreshNews = viewModel::refreshNews,
                                    onGenerateFromArticle = { article ->
                                        viewModel.generateQuestionsFromArticle(article, targetExam)
                                    },
                                    onDismissQuizSheet = viewModel::clearNewsQuizSheet,
                                    onSaveQuestion = { q, sourceTitle ->
                                        viewModel.saveQuestionToBank(q, origin = "AI_NEWS", sourceTitle = sourceTitle)
                                    },
                                    onStartQuizFromGenerated = { title, list ->
                                        viewModel.startQuiz(title, list)
                                    }
                                )

                                AppTab.ACCOUNT -> AccountScreen(
                                    profile = profile,
                                    userEmail = userEmail,
                                    userUid = userUid,
                                    isEmailVerified = isEmailVerified,
                                    enrolledCoursesCount = enrolledCoursesCount,
                                    savedBankCount = savedQuestions.size,
                                    notesCount = notes.size,
                                    onEditProfile = { subScreen = SubScreen.EditProfile },
                                    onOpenToolkit = { subScreen = SubScreen.ExamToolkit },
                                    onOpenNotifications = { subScreen = SubScreen.ExamNotifications },
                                    onOpenRealExamHall = { subScreen = SubScreen.RealExamSimulator() },
                                    onOpenMentorChat = { subScreen = SubScreen.AiMentorChat },
                                    onOpenVoiceMentor = { subScreen = SubScreen.LiveVoiceMentor },
                                    onOpenVisualStudio = { subScreen = SubScreen.AiVisualStudio },
                                    onOpenCourses = { currentTab = AppTab.LEARN },
                                    onOpenAnalytics = { subScreen = SubScreen.Analytics },
                                    onOpenStudyPlan = { subScreen = SubScreen.StudyPlan },
                                    onOpenFlashcards = { subScreen = SubScreen.Flashcards },
                                    onOpenNotes = { subScreen = SubScreen.StudyNotes },
                                    onOpenSavedBank = {
                                        bankInitialSegment = 1
                                        currentTab = AppTab.BANK
                                    },
                                    onToggleNegativeMarking = viewModel::toggleNegativeMarkingSetting,
                                    onSelectReminderSlot = viewModel::updateReminderSlotSetting,
                                    onSignOut = { signOutUser(credentialManager, scope) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val activeTutorQuestion = tutorQuestion
    if (activeTutorQuestion != null) {
        AiTutorBottomSheet(
            question = activeTutorQuestion,
            messages = tutorMessages,
            streamingText = tutorStreamingText,
            isBusy = isTutorBusy,
            errorMessage = tutorError,
            onSendFollowUp = viewModel::sendTutorFollowUp,
            onRetryExplain = { viewModel.openAiTutor(activeTutorQuestion, null) },
            onDismiss = viewModel::closeAiTutor
        )
    }
}
