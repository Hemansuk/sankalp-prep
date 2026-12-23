package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val displayName: String = "Aspirant",
    val targetExam: String = "UPSC CSE",
    val dailyHours: Long = 5L,
    val examDateLabel: String = "2027 Cycle",
    val streakDays: Long = 1L,
    val totalXp: Long = 0L,
    val city: String? = null,
    val education: String? = null,
    val medium: String? = "English",
    val bio: String? = null,
    val negativeMarkingEnabled: Boolean = false,
    val reminderSlot: String? = "Morning",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CourseProgress(
    @DocumentId val id: String = "",
    val title: String = "",
    val enrolled: Boolean = false,
    val completedLessonIds: List<String> = emptyList(),
    val lastLessonId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyNote(
    @DocumentId val id: String = "",
    val title: String = "",
    val content: String = "",
    val subject: String = "Polity & Constitution",
    val exam: String = "UPSC CSE",
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SyllabusProgress(
    @DocumentId val id: String = "",
    val exam: String = "UPSC CSE",
    val completedTopics: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyHabitRecord(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val completedIds: List<String> = emptyList(),
    val focusMinutes: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamApplicationTracker(
    @DocumentId val id: String = "",
    val examName: String = "",
    val status: String = "WATCHLIST",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class OfficialExamPortal(
    val id: String,
    val name: String,
    val conductingBody: String,
    val category: String,
    val applyUrl: String,
    val notificationUrl: String,
    val eligibility: String,
    val ageLimit: String,
    val applicationFee: String,
    val selectionStages: String,
    val typicalCycle: String,
    val examTimingLabel: String,
    val officialDurationMin: Int,
    val positiveMarks: Double,
    val negativeMarks: Double,
    val totalQuestionsPattern: Int,
    val sectionsLabel: String
)

data class ExtractedNotification(
    val examName: String,
    val conductingBody: String,
    val eligibility: String,
    val ageLimit: String,
    val applicationFee: String,
    val vacancies: String,
    val importantDates: String,
    val applyProcess: String,
    val officialPortal: String,
    val examPattern: String,
    val summary: String
)

data class SyllabusSection(
    val subject: String,
    val topics: List<String>
)

data class CheatSheetCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val examTag: String,
    val entries: List<Pair<String, String>>
)

data class MainsPrompt(
    val id: String,
    val exam: String,
    val paper: String,
    val prompt: String,
    val wordLimit: Int,
    val keyAngles: String
)

data class DailyHabitDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val durationLabel: String
)

data class ExamCountdownItem(
    val exam: String,
    val stage: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val note: String
)

data class ExamCutoffBand(
    val exam: String,
    val maxMarks: Int,
    val penaltyPerWrong: Double,
    val urCutoff: Double,
    val obcCutoff: Double,
    val ewsCutoff: Double,
    val scCutoff: Double,
    val stCutoff: Double
)

data class RankTier(
    val title: String,
    val minXp: Long,
    val badgeLabel: String
)

data class CourseLesson(
    val id: String,
    val title: String,
    val durationMin: Int,
    val summary: String,
    val content: String,
    val keyFacts: List<String>,
    val examTip: String,
    val quizTopic: String
)

data class CourseSection(
    val id: String,
    val title: String,
    val lessons: List<CourseLesson>
)

data class Course(
    val id: String,
    val title: String,
    val subtitle: String,
    val instructor: String,
    val exam: String,
    val subject: String,
    val level: String,
    val rating: Double,
    val learnersCount: String,
    val totalHours: String,
    val badge: String,
    val sections: List<CourseSection>
) {
    val allLessons: List<CourseLesson>
        get() = sections.flatMap { it.lessons }
}

data class FlashcardItem(
    val id: String,
    val front: String,
    val back: String,
    val tag: String,
    val savedQuestion: SavedQuestion? = null
)

@Keep
@IgnoreExtraProperties
data class QuizAttempt(
    @DocumentId val id: String = "",
    val questionId: String = "",
    val exam: String = "",
    val subject: String = "",
    val topic: String = "",
    val year: Long = 2024L,
    val selectedIndex: Long = 0L,
    val correctIndex: Long = 0L,
    val correct: Boolean = false,
    val timeSpentSec: Long = 0L,
    val source: String = "PYQ",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedQuestion(
    @DocumentId val id: String = "",
    val questionText: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val explanation: String = "",
    val exam: String = "",
    val subject: String = "",
    val topic: String = "",
    val year: Long = 2026L,
    val sourceTitle: String? = null,
    val sourceUrl: String? = null,
    val origin: String = "PYQ",
    val mastered: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toExamQuestion(): ExamQuestion = ExamQuestion(
        id = id.ifBlank { "saved_${questionText.hashCode()}" },
        year = year.toInt(),
        exam = exam,
        subject = subject,
        topic = topic,
        difficulty = if (origin == "AI_NEWS" || origin == "UPDATED_PYQ") "High-Yield" else "Medium",
        questionText = questionText,
        options = if (options.size == 4) options else listOf("Option A", "Option B", "Option C", "Option D"),
        correctIndex = correctIndex.toInt().coerceIn(0, 3),
        explanation = explanation,
        conceptTag = sourceTitle ?: topic,
        staticReference = sourceTitle ?: "$exam $year",
        source = if (origin == "PYQ") "PYQ" else "AI_NEWS",
        sourceUrl = sourceUrl
    )
}

@Keep
@IgnoreExtraProperties
data class StudyPlanTask(
    @DocumentId val id: String = "",
    val dayLabel: String = "Day 1",
    val title: String = "",
    val subject: String = "",
    val exam: String = "",
    val focusType: String = "PYQ_DRILL",
    val durationMin: Long = 45L,
    val priority: String = "MEDIUM",
    val reason: String = "",
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class ExamQuestion(
    val id: String,
    val year: Int,
    val exam: String,
    val subject: String,
    val topic: String,
    val difficulty: String,
    val questionText: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val conceptTag: String,
    val staticReference: String,
    val source: String = "PYQ",
    val sourceUrl: String? = null
)

data class NewsArticle(
    val id: String,
    val title: String,
    val summary: String,
    val source: String,
    val category: String,
    val publishedAt: String,
    val link: String
)

data class SubjectStat(
    val subject: String,
    val attempts: Int,
    val correct: Int,
    val avgTimeSec: Int = 0
) {
    val accuracy: Float
        get() = if (attempts == 0) 0f else correct.toFloat() / attempts.toFloat()
}

data class EraStat(
    val eraLabel: String,
    val attempts: Int,
    val correct: Int
) {
    val accuracy: Float
        get() = if (attempts == 0) 0f else correct.toFloat() / attempts.toFloat()
}

data class TopicStat(
    val subject: String,
    val topic: String,
    val attempts: Int,
    val correct: Int,
    val avgTimeSec: Int = 0
) {
    val accuracy: Float
        get() = if (attempts == 0) 0f else correct.toFloat() / attempts.toFloat()
}

data class ScoreTrendPoint(
    val id: String,
    val label: String,
    val fullDateLabel: String,
    val scorePercent: Float,
    val netScorePercent: Float,
    val attempts: Int,
    val correct: Int,
    val wrong: Int,
    val avgTimeSec: Int,
    val examTag: String
)

data class SpeedBucket(
    val label: String,
    val rangeHint: String,
    val count: Int,
    val correct: Int
) {
    val accuracy: Float
        get() = if (count == 0) 0f else correct.toFloat() / count.toFloat()
}

data class AnalyticsSnapshot(
    val totalAttempts: Int = 0,
    val totalCorrect: Int = 0,
    val accuracy: Float = 0f,
    val avgTimeSec: Int = 0,
    val medianTimeSec: Int = 0,
    val fastestTimeSec: Int = 0,
    val slowestTimeSec: Int = 0,
    val targetPaceSec: Int = 45,
    val aiNewsAttempts: Int = 0,
    val bestSessionPct: Int = 0,
    val scoreDeltaPct: Int = 0,
    val subjectStats: List<SubjectStat> = emptyList(),
    val eraStats: List<EraStat> = emptyList(),
    val weakTopics: List<TopicStat> = emptyList(),
    val speedBuckets: List<SpeedBucket> = emptyList(),
    val sessionTrends: List<ScoreTrendPoint> = emptyList(),
    val dailyTrends: List<ScoreTrendPoint> = emptyList()
)

data class AiGeneratedQuizResult(
    val headlineSummary: String,
    val staticLinkConcept: String,
    val questions: List<ExamQuestion>
)

data class AiStudyTaskDraft(
    val dayLabel: String,
    val title: String,
    val subject: String,
    val exam: String,
    val focusType: String,
    val durationMin: Int,
    val priority: String,
    val reason: String
)

data class QuizSession(
    val title: String,
    val questions: List<ExamQuestion>,
    val isTimedMock: Boolean = false,
    val negativeMarkingEnabled: Boolean = false,
    val totalTimeSec: Int = 0,
    val positiveMarks: Double = 2.0,
    val negativeMarks: Double = 0.50,
    val isRealExamHall: Boolean = false,
    val currentIndex: Int = 0,
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val revealedIndices: Set<Int> = emptySet(),
    val flaggedIndices: Set<Int> = emptySet(),
    val isFinished: Boolean = false,
    val startedAtMs: Long = System.currentTimeMillis()
)

data class TutorMessage(
    val isUser: Boolean,
    val text: String
)

val SUPPORTED_EXAMS = listOf(
    "All",
    "UPSC CSE",
    "SSC CGL",
    "SSC CHSL",
    "RRB NTPC",
    "RRB Group D",
    "IBPS PO"
)

val TARGET_EXAMS = listOf(
    "UPSC CSE",
    "SSC CGL",
    "SSC CHSL",
    "RRB NTPC",
    "RRB Group D",
    "IBPS PO"
)

val EXAM_SUBJECTS = listOf(
    "All",
    "Polity & Constitution",
    "History & Culture",
    "Geography",
    "Indian Economy",
    "General Science",
    "Current Affairs",
    "Quant & Aptitude",
    "Reasoning"
)

val NOTE_SUBJECTS = EXAM_SUBJECTS.filter { it != "All" }

val EXAM_ERAS = listOf(
    "All Years",
    "1995–2004",
    "2005–2014",
    "2015–2025"
)

val LEARNING_MEDIUMS = listOf("English", "Hindi", "Bilingual")
val REMINDER_SLOTS = listOf("Morning", "Afternoon", "Evening", "Night", "Off")

