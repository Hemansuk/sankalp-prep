package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SankalpRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google first.")
        check(uid == expectedUserId) { "Signed-in account changed; refusing cross-user access." }
        return uid
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeAttempts(userId: String): Flow<List<QuizAttempt>> = flow {
        val path = "users/$userId/attempts"
        emitAll(
            db.collection("users").document(userId).collection("attempts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(200)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        QuizAttempt::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeSavedQuestions(userId: String): Flow<List<SavedQuestion>> = flow {
        val path = "users/$userId/saved_questions"
        emitAll(
            db.collection("users").document(userId).collection("saved_questions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(150)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavedQuestion::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeStudyPlan(userId: String): Flow<List<StudyPlanTask>> = flow {
        val path = "users/$userId/study_plans"
        emitAll(
            db.collection("users").document(userId).collection("study_plans")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudyPlanTask::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeCourseProgress(userId: String): Flow<List<CourseProgress>> = flow {
        val path = "users/$userId/course_progress"
        emitAll(
            db.collection("users").document(userId).collection("course_progress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CourseProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeNotes(userId: String): Flow<List<StudyNote>> = flow {
        val path = "users/$userId/notes"
        emitAll(
            db.collection("users").document(userId).collection("notes")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudyNote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeSyllabusProgress(userId: String): Flow<List<SyllabusProgress>> = flow {
        val path = "users/$userId/syllabus_progress"
        emitAll(
            db.collection("users").document(userId).collection("syllabus_progress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SyllabusProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeDailyHabit(userId: String, dateKey: String): Flow<DailyHabitRecord?> = flow {
        val safeKey = dateKey.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(20)
        val path = "users/$userId/daily_habits/$safeKey"
        emitAll(
            db.collection("users").document(userId).collection("daily_habits").document(safeKey)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        DailyHabitRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeExamApplications(userId: String): Flow<List<ExamApplicationTracker>> = flow {
        val path = "users/$userId/exam_applications"
        emitAll(
            db.collection("users").document(userId).collection("exam_applications")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ExamApplicationTracker::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun ensureProfile(
        userId: String,
        displayName: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = displayName.trim().ifBlank { "Aspirant" }.take(80)
                docRef.set(
                    mapOf(
                        "displayName" to safeName,
                        "targetExam" to "UPSC CSE",
                        "dailyHours" to 5L,
                        "examDateLabel" to "2027 Exam Cycle",
                        "streakDays" to 1L,
                        "totalXp" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        userId: String,
        targetExam: String,
        dailyHours: Long,
        examDateLabel: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).update(
                mapOf(
                    "targetExam" to targetExam.trim().take(40).ifBlank { "UPSC CSE" },
                    "dailyHours" to dailyHours.coerceIn(1L, 14L),
                    "examDateLabel" to examDateLabel.trim().take(60).ifBlank { "2027 Exam Cycle" },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAccountDetails(
        userId: String,
        displayName: String,
        targetExam: String,
        dailyHours: Long,
        examDateLabel: String,
        city: String,
        education: String,
        medium: String,
        bio: String,
        negativeMarkingEnabled: Boolean,
        reminderSlot: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val safeMedium = if (medium in listOf("English", "Hindi", "Bilingual")) medium else "English"
            val safeReminder = if (reminderSlot in listOf("Morning", "Afternoon", "Evening", "Night", "Off")) reminderSlot else "Morning"
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to displayName.trim().take(80).ifBlank { "Aspirant" },
                    "targetExam" to targetExam.trim().take(40).ifBlank { "UPSC CSE" },
                    "dailyHours" to dailyHours.coerceIn(1L, 14L),
                    "examDateLabel" to examDateLabel.trim().take(60).ifBlank { "2027 Exam Cycle" },
                    "city" to city.trim().take(80),
                    "education" to education.trim().take(80),
                    "medium" to safeMedium,
                    "bio" to bio.trim().take(240),
                    "negativeMarkingEnabled" to negativeMarkingEnabled,
                    "reminderSlot" to safeReminder,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCourseProgress(
        userId: String,
        course: Course,
        enrolled: Boolean,
        completedLessonIds: List<String>,
        lastLessonId: String
    ): Result<Unit> {
        val sanitizedCourseId = course.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val path = "users/$userId/course_progress/$sanitizedCourseId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
                .collection("course_progress").document(sanitizedCourseId)
            val snap = docRef.get().await()
            val safeCompleted = completedLessonIds.distinct().take(100)
            val safeLast = lastLessonId.take(128)
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "title" to course.title.take(160).ifBlank { "Course" },
                        "enrolled" to enrolled,
                        "completedLessonIds" to safeCompleted,
                        "lastLessonId" to safeLast,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "enrolled" to enrolled,
                        "completedLessonIds" to safeCompleted,
                        "lastLessonId" to safeLast,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveNote(
        userId: String,
        noteId: String?,
        title: String,
        content: String,
        subject: String,
        exam: String,
        pinned: Boolean
    ): Result<Unit> {
        val docId = noteId?.takeIf { it.isNotBlank() } ?: "note_${System.currentTimeMillis()}"
        val sanitizedId = docId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val path = "users/$userId/notes/$sanitizedId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid).collection("notes").document(sanitizedId)
            val snap = docRef.get().await()
            val safeTitle = title.trim().take(160).ifBlank { "Revision Note" }
            val safeContent = content.trim().take(6000).ifBlank { "Empty note" }
            val safeSubject = subject.trim().take(60).ifBlank { "Polity & Constitution" }
            val safeExam = exam.trim().take(40).ifBlank { "UPSC CSE" }
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "title" to safeTitle,
                        "content" to safeContent,
                        "subject" to safeSubject,
                        "exam" to safeExam,
                        "pinned" to pinned,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to safeTitle,
                        "content" to safeContent,
                        "subject" to safeSubject,
                        "exam" to safeExam,
                        "pinned" to pinned,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(userId: String, noteId: String): Result<Unit> {
        val path = "users/$userId/notes/$noteId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).collection("notes").document(noteId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSyllabusProgress(
        userId: String,
        exam: String,
        completedTopics: List<String>
    ): Result<Unit> {
        val examKey = exam.lowercase().replace(Regex("[^a-z0-9]"), "_").take(40).ifBlank { "upsc_cse" }
        val path = "users/$userId/syllabus_progress/$examKey"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
                .collection("syllabus_progress").document(examKey)
            val snap = docRef.get().await()
            val safeTopics = completedTopics.distinct().take(200)
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "exam" to exam.trim().take(40).ifBlank { "UPSC CSE" },
                        "completedTopics" to safeTopics,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "completedTopics" to safeTopics,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDailyHabit(
        userId: String,
        dateKey: String,
        completedIds: List<String>,
        focusMinutes: Long
    ): Result<Unit> {
        val safeKey = dateKey.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(20).ifBlank { "2026-12-23" }
        val path = "users/$userId/daily_habits/$safeKey"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
                .collection("daily_habits").document(safeKey)
            val snap = docRef.get().await()
            val safeCompleted = completedIds.distinct().take(30)
            val safeMinutes = focusMinutes.coerceIn(0L, 1440L)
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "dateKey" to safeKey,
                        "completedIds" to safeCompleted,
                        "focusMinutes" to safeMinutes,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "completedIds" to safeCompleted,
                        "focusMinutes" to safeMinutes,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertExamApplication(
        userId: String,
        examId: String,
        examName: String,
        status: String,
        note: String
    ): Result<Unit> {
        val sanitizedId = examId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "exam_${System.currentTimeMillis()}" }
        val path = "users/$userId/exam_applications/$sanitizedId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
                .collection("exam_applications").document(sanitizedId)
            val snap = docRef.get().await()
            val safeName = examName.trim().take(160).ifBlank { "Government Exam" }
            val safeStatus = when (status) {
                "WATCHLIST", "APPLIED", "ADMIT_CARD", "COMPLETED" -> status
                else -> "WATCHLIST"
            }
            val safeNote = note.trim().take(400)
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "examName" to safeName,
                        "status" to safeStatus,
                        "note" to safeNote,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "status" to safeStatus,
                        "note" to safeNote,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteExamApplication(userId: String, examId: String): Result<Unit> {
        val sanitizedId = examId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val path = "users/$userId/exam_applications/$sanitizedId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid)
                .collection("exam_applications").document(sanitizedId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun awardBonusXp(userId: String, xpDelta: Long): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).update(
                mapOf(
                    "totalXp" to FieldValue.increment(xpDelta.coerceIn(1L, 500L)),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordAttempt(
        userId: String,
        question: ExamQuestion,
        selectedIndex: Int,
        timeSpentSec: Int
    ): Result<Unit> {
        var path = "users/$userId/attempts"
        return try {
            val uid = requireUserId(userId)
            val attemptRef = db.collection("users").document(uid).collection("attempts").document()
            path = attemptRef.path
            val isCorrect = selectedIndex == question.correctIndex
            val safeSource = when (question.source) {
                "AI_NEWS" -> "AI_NEWS"
                "SAVED" -> "SAVED"
                else -> "PYQ"
            }
            attemptRef.set(
                mapOf(
                    "questionId" to question.id.take(128).ifBlank { "q_unknown" },
                    "exam" to question.exam.take(40).ifBlank { "UPSC CSE" },
                    "subject" to question.subject.take(60).ifBlank { "General Studies" },
                    "topic" to question.topic.take(100).ifBlank { "General" },
                    "year" to question.year.coerceIn(1990, 2035).toLong(),
                    "selectedIndex" to selectedIndex.coerceIn(0, 3).toLong(),
                    "correctIndex" to question.correctIndex.coerceIn(0, 3).toLong(),
                    "correct" to isCorrect,
                    "timeSpentSec" to timeSpentSec.coerceIn(0, 3600).toLong(),
                    "source" to safeSource,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val xpDelta = if (isCorrect) 15L else 5L
            db.collection("users").document(uid).update(
                mapOf(
                    "totalXp" to FieldValue.increment(xpDelta),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveQuestion(
        userId: String,
        question: ExamQuestion,
        origin: String = if (question.source == "AI_NEWS") "AI_NEWS" else "PYQ",
        sourceTitle: String? = null,
        sourceUrl: String? = question.sourceUrl
    ): Result<String> {
        var path = "users/$userId/saved_questions"
        return try {
            val uid = requireUserId(userId)
            val sanitizedId = question.id
                .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                .take(120)
                .ifBlank { "sq_${System.currentTimeMillis()}" }
            val docRef = db.collection("users").document(uid)
                .collection("saved_questions").document(sanitizedId)
            path = docRef.path

            val safeOptions = if (question.options.size == 4) {
                question.options
            } else {
                listOf("Option A", "Option B", "Option C", "Option D")
            }
            val safeOrigin = when (origin) {
                "AI_NEWS", "UPDATED_PYQ", "PYQ" -> origin
                else -> "PYQ"
            }
            val payload = mutableMapOf<String, Any?>(
                "questionText" to question.questionText.trim().take(2000),
                "options" to safeOptions,
                "correctIndex" to question.correctIndex.coerceIn(0, 3).toLong(),
                "explanation" to question.explanation.trim().ifBlank { "Detailed answer bank note." }.take(6000),
                "exam" to question.exam.trim().ifBlank { "UPSC CSE" }.take(40),
                "subject" to question.subject.trim().ifBlank { "General Studies" }.take(60),
                "topic" to question.topic.trim().ifBlank { "General" }.take(100),
                "year" to question.year.coerceIn(1990, 2035).toLong(),
                "sourceTitle" to sourceTitle?.trim()?.take(300)?.ifBlank { null },
                "sourceUrl" to sourceUrl?.trim()?.take(600)?.ifBlank { null },
                "origin" to safeOrigin,
                "mastered" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            docRef.set(payload).await()
            Result.success(sanitizedId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleQuestionMastered(
        userId: String,
        questionId: String,
        mastered: Boolean
    ): Result<Unit> {
        val path = "users/$userId/saved_questions/$questionId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid)
                .collection("saved_questions").document(questionId)
                .update(
                    mapOf(
                        "mastered" to mastered,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSavedQuestion(
        userId: String,
        questionId: String
    ): Result<Unit> {
        val path = "users/$userId/saved_questions/$questionId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid)
                .collection("saved_questions").document(questionId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun replaceStudyPlan(
        userId: String,
        drafts: List<AiStudyTaskDraft>
    ): Result<Unit> {
        val path = "users/$userId/study_plans"
        return try {
            val uid = requireUserId(userId)
            val col = db.collection("users").document(uid).collection("study_plans")
            val existingDocs = col.get().await()
            val batch = db.batch()
            existingDocs.documents.forEach { batch.delete(it.reference) }
            drafts.take(28).forEachIndexed { idx, draft ->
                val ref = col.document("plan_${System.currentTimeMillis()}_$idx")
                val safeFocus = when (draft.focusType) {
                    "REVISION", "PYQ_DRILL", "CURRENT_AFFAIRS", "MOCK_TEST", "WEAK_AREA" -> draft.focusType
                    else -> "PYQ_DRILL"
                }
                val safePriority = when (draft.priority) {
                    "HIGH", "MEDIUM", "LOW" -> draft.priority
                    else -> "MEDIUM"
                }
                batch.set(
                    ref,
                    mapOf(
                        "dayLabel" to draft.dayLabel.trim().take(40).ifBlank { "Day ${idx + 1}" },
                        "title" to draft.title.trim().take(180).ifBlank { "Study Task" },
                        "subject" to draft.subject.trim().take(60).ifBlank { "General Studies" },
                        "exam" to draft.exam.trim().take(40).ifBlank { "UPSC CSE" },
                        "focusType" to safeFocus,
                        "durationMin" to draft.durationMin.coerceIn(5, 480).toLong(),
                        "priority" to safePriority,
                        "reason" to draft.reason.trim().take(400).ifBlank { "Tailored to your prep analytics." },
                        "completed" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun togglePlanTaskCompleted(
        userId: String,
        planId: String,
        completed: Boolean
    ): Result<Unit> {
        val path = "users/$userId/study_plans/$planId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid)
                .collection("study_plans").document(planId)
                .update(
                    mapOf(
                        "completed" to completed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private fun logIfActiveUser(
        error: Throwable,
        expectedUserId: String,
        operationType: OperationType,
        path: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        if (auth.currentUser?.uid == expectedUserId) {
            handleFirestoreError(firestoreError ?: error, operationType, path)
        }
    }
}
