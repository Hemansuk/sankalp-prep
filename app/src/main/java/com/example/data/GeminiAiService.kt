package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiAiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

class GeminiAiService {

    private val newsQuizSchema = Schema.obj(
        properties = mapOf(
            "headlineSummary" to Schema.string(description = "Crisp 2-line exam-focused summary of the news item"),
            "staticLinkConcept" to Schema.string(description = "Static syllabus topic/Article/Act linked to this news"),
            "questions" to Schema.array(
                description = "3 exam-ready MCQs derived from the news and linked static concepts",
                items = Schema.obj(
                    properties = mapOf(
                        "questionText" to Schema.string(description = "Full competitive exam style question"),
                        "options" to Schema.array(items = Schema.string(), description = "Exactly 4 answer choices"),
                        "correctIndex" to Schema.integer(description = "Zero-based index 0 to 3 of the correct choice"),
                        "explanation" to Schema.string(description = "Detailed answer bank explanation covering facts, why distractors are wrong, and exam tip"),
                        "subject" to Schema.string(description = "One of: Polity & Constitution, History & Culture, Geography, Indian Economy, General Science, Current Affairs"),
                        "topic" to Schema.string(description = "Short syllabus topic tag"),
                        "difficulty" to Schema.string(description = "Easy, Medium, or Hard")
                    )
                )
            )
        )
    )

    private val studyPlanSchema = Schema.obj(
        properties = mapOf(
            "tasks" to Schema.array(
                description = "10 to 14 actionable study tasks spanning Day 1 to Day 7",
                items = Schema.obj(
                    properties = mapOf(
                        "dayLabel" to Schema.string(description = "Day 1 through Day 7"),
                        "title" to Schema.string(description = "Concise actionable task title"),
                        "subject" to Schema.string(description = "Subject name"),
                        "focusType" to Schema.enumeration(
                            values = listOf("REVISION", "PYQ_DRILL", "CURRENT_AFFAIRS", "MOCK_TEST", "WEAK_AREA"),
                            description = "Category of task"
                        ),
                        "durationMin" to Schema.integer(description = "Planned duration in minutes (20 to 120)"),
                        "priority" to Schema.enumeration(
                            values = listOf("HIGH", "MEDIUM", "LOW"),
                            description = "Task priority"
                        ),
                        "reason" to Schema.string(description = "Short reason grounded in aspirant analytics or target exam")
                    )
                )
            )
        )
    )

    private fun textModel(level: ThinkingLevel): GenerativeModel = Firebase.ai.generativeModel(
        modelName = if (level == ThinkingLevel.MINIMAL) FALLBACK_MODEL else PRIMARY_MODEL,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    private fun jsonModel(schema: Schema, level: ThinkingLevel): GenerativeModel = Firebase.ai.generativeModel(
        modelName = if (level == ThinkingLevel.MINIMAL) FALLBACK_MODEL else PRIMARY_MODEL,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = 8192
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    private val notificationSchema = Schema.obj(
        properties = mapOf(
            "examName" to Schema.string(description = "Official exam or recruitment name"),
            "conductingBody" to Schema.string(description = "Ministry, commission, or board conducting it"),
            "eligibility" to Schema.string(description = "Educational qualification & stream requirement, or note if not stated in headline"),
            "ageLimit" to Schema.string(description = "Age limit & category relaxations if stated, otherwise typical official norm clearly labeled"),
            "applicationFee" to Schema.string(description = "Application fee breakdown if stated, or 'Verify on official portal'"),
            "vacancies" to Schema.string(description = "Number of posts/vacancies mentioned, or 'Check official notification PDF'"),
            "importantDates" to Schema.string(description = "Key application window, exam date, or release date mentioned"),
            "applyProcess" to Schema.string(description = "Crisp step-by-step online application steps"),
            "officialPortal" to Schema.string(description = "Official .gov.in / .nic.in / .in portal domain for applying"),
            "examPattern" to Schema.string(description = "Brief stage/timing/marking pattern relevant to this exam"),
            "summary" to Schema.string(description = "Short 2-line aspirant action summary")
        )
    )

    private val primaryTextModel by lazy { textModel(ThinkingLevel.LOW) }
    private val fallbackTextModel by lazy { textModel(ThinkingLevel.MINIMAL) }

    private val primaryNewsModel by lazy { jsonModel(newsQuizSchema, ThinkingLevel.LOW) }
    private val fallbackNewsModel by lazy { jsonModel(newsQuizSchema, ThinkingLevel.MINIMAL) }

    private val primaryPlanModel by lazy { jsonModel(studyPlanSchema, ThinkingLevel.LOW) }
    private val fallbackPlanModel by lazy { jsonModel(studyPlanSchema, ThinkingLevel.MINIMAL) }

    private val primaryNotificationModel by lazy { jsonModel(notificationSchema, ThinkingLevel.LOW) }
    private val fallbackNotificationModel by lazy { jsonModel(notificationSchema, ThinkingLevel.MINIMAL) }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(TAG, "Primary model transient error; failing over to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateQuestionsFromNews(
        headline: String,
        summary: String,
        source: String,
        sourceUrl: String,
        targetExam: String
    ): AiGeneratedQuizResult {
        val prompt = """
            You are an expert Indian government competitive exam paper-setter specializing in $targetExam (also aware of UPSC CSE, SSC CGL, SSC CHSL, RRB NTPC, IBPS PO).
            Analyze this current Indian news update and bridge it to static syllabus knowledge from the past 30 years of exams.

            Source: $source
            Headline: $headline
            Details: $summary

            Generate exactly 3 high-yield, factually accurate MCQs tailored to $targetExam:
            - Make one question link directly to the static Constitutional/Geographical/Historical/Economic concept behind the news.
            - Each question must have exactly 4 distinct plausible options and a thorough answer-bank explanation explaining why the right answer is correct and what distractors confuse aspirants.
            - Do NOT mention "according to the article" in the question stem. Write authentic exam stems.
        """.trimIndent()

        val jsonText = runWithFallback(primaryNewsModel, fallbackNewsModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        require(jsonText.isNotBlank()) { "AI returned an empty response. Please retry." }
        val root = JSONObject(jsonText)
        val headlineSummary = root.optString("headlineSummary", headline)
        val staticLink = root.optString("staticLinkConcept", "Current Affairs Linkage")
        val qArr = root.getJSONArray("questions")
        val parsed = mutableListOf<ExamQuestion>()
        for (i in 0 until qArr.length()) {
            val obj = qArr.getJSONObject(i)
            val optsArr = obj.getJSONArray("options")
            val opts = (0 until optsArr.length()).map { optsArr.getString(it) }.take(4)
            if (opts.size == 4) {
                parsed.add(
                    ExamQuestion(
                        id = "ai_${System.currentTimeMillis()}_$i",
                        year = 2026,
                        exam = targetExam,
                        subject = obj.optString("subject", "Current Affairs"),
                        topic = obj.optString("topic", staticLink),
                        difficulty = obj.optString("difficulty", "High-Yield"),
                        questionText = obj.getString("questionText"),
                        options = opts,
                        correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, 3),
                        explanation = obj.optString("explanation", headlineSummary),
                        conceptTag = staticLink,
                        staticReference = "AI News Update • $source",
                        source = "AI_NEWS",
                        sourceUrl = sourceUrl.ifBlank { null }
                    )
                )
            }
        }
        require(parsed.isNotEmpty()) { "Could not parse generated questions. Please try again." }
        return AiGeneratedQuizResult(
            headlineSummary = headlineSummary,
            staticLinkConcept = staticLink,
            questions = parsed
        )
    }

    suspend fun updatePyqWithCurrentContext(
        pyq: ExamQuestion,
        targetExam: String
    ): ExamQuestion {
        val prompt = """
            You are an Indian competitive exam mentor. Take this historical ${pyq.year} ${pyq.exam} PYQ and create an UPDATED 2026 exam-ready question that tests the same core static concept with modern Indian policy/current affairs relevance for $targetExam.

            Original PYQ (${pyq.year}):
            ${pyq.questionText}
            Options: ${pyq.options.joinToString(" | ")}
            Static Concept: ${pyq.conceptTag}

            Generate 1 updated question in the questions array (ignore extra count instructions in schema description—return 1 sharp updated question) plus note in headlineSummary what changed from ${pyq.year} to modern exam patterns.
        """.trimIndent()

        val jsonText = runWithFallback(primaryNewsModel, fallbackNewsModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            buffer.toString()
        }

        val root = JSONObject(jsonText)
        val arr = root.getJSONArray("questions")
        val obj = arr.getJSONObject(0)
        val optsArr = obj.getJSONArray("options")
        val opts = (0 until optsArr.length()).map { optsArr.getString(it) }.take(4)
        require(opts.size == 4) { "Invalid options generated." }
        return ExamQuestion(
            id = "upd_${pyq.id}_${System.currentTimeMillis()}",
            year = 2026,
            exam = targetExam,
            subject = pyq.subject,
            topic = obj.optString("topic", pyq.topic),
            difficulty = obj.optString("difficulty", "High-Yield"),
            questionText = obj.getString("questionText"),
            options = opts,
            correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, 3),
            explanation = "${root.optString("headlineSummary")}\n\n${obj.optString("explanation")}".trim(),
            conceptTag = "Updated from ${pyq.year} PYQ",
            staticReference = "PYQ ${pyq.year} → 2026 AI Refresh",
            source = "AI_NEWS"
        )
    }

    suspend fun streamAnswerExplanation(
        question: ExamQuestion,
        selectedIndex: Int?,
        onChunk: (String) -> Unit
    ): String {
        val selectedText = selectedIndex?.let { question.options.getOrNull(it) } ?: "Not attempted yet"
        val correctText = question.options.getOrElse(question.correctIndex) { "" }
        val prompt = """
            You are a top Indian government exam faculty mentor (UPSC CSE, SSC CGL, Railways).
            Explain this question clearly in clean structured plain text (no markdown # headers, use short bold-free titled sections and crisp bullets with '•').

            Exam: ${question.exam} (${question.year}) • Subject: ${question.subject} • Topic: ${question.topic}
            Question: ${question.questionText}
            Options:
            A) ${question.options.getOrElse(0) { "" }}
            B) ${question.options.getOrElse(1) { "" }}
            C) ${question.options.getOrElse(2) { "" }}
            D) ${question.options.getOrElse(3) { "" }}
            Correct Answer: $correctText
            Aspirant Selected: $selectedText

            Include:
            1. WHY IT IS RIGHT (concise concept breakdown)
            2. WHY OTHER OPTIONS ARE WRONG (1 line each)
            3. MEMORY TRICK / SHORTCUT
            4. 30-YEAR PYQ & CURRENT AFFAIRS ANGLE (how SSC/UPSC/RRB twists this topic)
        """.trimIndent()

        return runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun streamTutorFollowUp(
        question: ExamQuestion,
        history: List<TutorMessage>,
        userQuestion: String,
        onChunk: (String) -> Unit
    ): String {
        val chatHistory = buildList {
            add(
                content("user") {
                    text("We are studying this ${question.exam} ${question.year} question: ${question.questionText}. Correct answer: ${question.options.getOrElse(question.correctIndex) { "" }}.")
                }
            )
            add(
                content("model") {
                    text("Understood. Ask me anything about this concept, related Articles, tricks, or exam variations.")
                }
            )
            history.takeLast(8).forEach { msg ->
                add(content(if (msg.isUser) "user" else "model") { text(msg.text) })
            }
        }

        return runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val chat = model.startChat(history = chatHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(userQuestion).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun generateStudyPlan(
        targetExam: String,
        dailyHours: Int,
        examDateLabel: String,
        analytics: AnalyticsSnapshot
    ): List<AiStudyTaskDraft> {
        val subjectBreakdown = if (analytics.subjectStats.isEmpty()) {
            "No attempts recorded yet — design a balanced high-yield foundation week."
        } else {
            analytics.subjectStats.joinToString("; ") {
                "${it.subject}: ${(it.accuracy * 100).toInt()}% (${it.correct}/${it.attempts})"
            }
        }
        val weakBreakdown = if (analytics.weakTopics.isEmpty()) {
            "None identified yet"
        } else {
            analytics.weakTopics.joinToString("; ") {
                "${it.topic} (${it.subject}) ${(it.accuracy * 100).toInt()}%"
            }
        }

        val prompt = """
            Build a personalized 7-day study plan for an Indian competitive exam aspirant.
            Target Exam: $targetExam
            Target Cycle: $examDateLabel
            Daily Study Budget: $dailyHours hours/day
            Overall Accuracy: ${(analytics.accuracy * 100).toInt()}% across ${analytics.totalAttempts} questions
            Subject Accuracy: $subjectBreakdown
            Weakest Topics: $weakBreakdown

            Return 12 concrete tasks spread evenly across "Day 1" through "Day 7" (mix of WEAK_AREA rescue, 30-year PYQ_DRILL, CURRENT_AFFAIRS, REVISION, and a Day 7 MOCK_TEST). Keep reasons short, specific, and encouraging.
        """.trimIndent()

        val jsonText = runWithFallback(primaryPlanModel, fallbackPlanModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            buffer.toString()
        }

        val root = JSONObject(jsonText)
        val arr = root.getJSONArray("tasks")
        val tasks = mutableListOf<AiStudyTaskDraft>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            tasks.add(
                AiStudyTaskDraft(
                    dayLabel = obj.optString("dayLabel", "Day ${(i % 7) + 1}"),
                    title = obj.getString("title"),
                    subject = obj.optString("subject", "General Studies"),
                    exam = targetExam,
                    focusType = obj.optString("focusType", "PYQ_DRILL"),
                    durationMin = obj.optInt("durationMin", 45).coerceIn(15, 180),
                    priority = obj.optString("priority", "MEDIUM"),
                    reason = obj.optString("reason", "High-yield priority for $targetExam.")
                )
            )
        }
        require(tasks.isNotEmpty()) { "AI did not return any study tasks. Please retry." }
        return tasks
    }

    suspend fun streamLessonDeepDive(
        courseTitle: String,
        lesson: CourseLesson,
        targetExam: String,
        onChunk: (String) -> Unit
    ): String {
        val prompt = """
            You are a senior Indian competitive exam faculty teaching "$courseTitle".
            Expand this lesson clearly for a $targetExam aspirant in clean plain text (no # markdown headers, use crisp bullets with '•').

            Lesson: ${lesson.title}
            Summary: ${lesson.summary}
            Core Content: ${lesson.content}

            Provide:
            1. CRYSTAL-CLEAR ANALOGY (1 short everyday Indian example)
            2. HIGH-YIELD REVISION BULLETS (5 razor-sharp facts)
            3. COMMON EXAM TRAPS (2 mistakes SSC/UPSC/RRB aspirants make)
            4. RAPID CHECK QUESTION (1 mini question with hidden/separated answer line)
        """.trimIndent()

        return runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun polishStudyNote(
        title: String,
        rawContent: String,
        subject: String,
        targetExam: String
    ): String {
        val prompt = """
            Turn these rough revision notes for $targetExam ($subject) into clean, high-yield structured study notes with plain text bullets ('•'), key dates/Articles/formulas highlighted clearly, and one 1-line mnemonic at the end. Keep it concise under 250 words.

            Title: $title
            Notes:
            $rawContent
        """.trimIndent()

        return runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                }
            }
            accumulated.toString()
        }
    }

    suspend fun generateDailyDigest(
        articles: List<NewsArticle>,
        targetExam: String,
        onChunk: (String) -> Unit
    ): String {
        val headlinesBlock = articles.take(10).mapIndexed { i, a ->
            "${i + 1}. [${a.source} | ${a.category}] ${a.title} — ${a.summary}"
        }.joinToString("\n")
        val prompt = """
            You are an Indian competitive exam editor creating today's Daily Current Affairs Digest for $targetExam aspirants.
            Synthesize these live Indian news headlines into a crisp plain-text revision bulletin (no # markdown headers, use '•' bullets):

            $headlinesBlock

            Structure:
            1. TOP 5 EXAM-READY ONE-LINERS (factual, crisp, date/institution focused)
            2. POLITY & ECONOMY LINKS (connect 2 headlines to Constitutional Articles, Acts, or RBI tools)
            3. RAPID 3-POINT STATIC REVISION (terms/bodies likely to appear in Prelims/Tier-1)
            4. PREDICTED EXAM QUESTION (1 sharp headline-inspired question + answer key at bottom)
        """.trimIndent()

        return runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun evaluateMainsAnswer(
        promptItem: MainsPrompt,
        answerText: String,
        onChunk: (String) -> Unit
    ): String {
        val prompt = """
            You are a senior ${promptItem.exam} examiner evaluating a student's descriptive answer (${promptItem.paper}, word limit ${promptItem.wordLimit}).
            Grade strictly yet constructively in clean plain text (no # markdown headers, use '•' bullets):

            QUESTION: ${promptItem.prompt}
            EXPECTED ANGLES: ${promptItem.keyAngles}
            STUDENT ANSWER:
            $answerText

            Provide:
            1. ESTIMATED SCORE: X / 10 (justify briefly)
            2. STRENGTHS (2 crisp bullets)
            3. MISSING FACTS / ARTICLES / EXAMPLES (3 specific upgrades)
            4. STRUCTURE & PRESENTATION ADVICE (Intro → Body → Conclusion)
            5. HIGH-SCORING SAMPLE CONCLUSION (2 strong sentences)
        """.trimIndent()

        return runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun generateMnemonics(
        topicOrList: String,
        targetExam: String,
        onChunk: (String) -> Unit
    ): String {
        val prompt = """
            Create unforgettable memory tricks and mnemonics for an Indian $targetExam aspirant studying:
            "$topicOrList"

            Return clean plain text (no # markdown headers, use '•' bullets):
            1. CATCHY MNEMONIC (acronym or Hinglish/English phrase that sticks instantly)
            2. DECODED MAPPING (map every letter/word clearly to the fact)
            3. STORY VISUALIZATION (2 sentences linking it vividly)
            4. QUICK RECALL TEST (1 fill-in-the-blank check)
        """.trimIndent()

        return runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun analyzeMistakeRootCause(
        subject: String,
        topic: String,
        wrongCount: Int,
        targetExam: String
    ): String {
        val prompt = """
            An aspirant preparing for $targetExam got $wrongCount question(s) wrong in "$topic" ($subject).
            In clean concise plain text (no # headers, under 180 words):
            1. Explain the #1 conceptual trap examiners lay on this topic.
            2. Give 3 must-remember facts/formulas to never miss it again.
            3. Suggest a 15-minute fix drill.
        """.trimIndent()

        return runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) accumulated.append(delta)
            }
            accumulated.toString()
        }
    }

    suspend fun extractExamNotificationDetails(article: NewsArticle): ExtractedNotification {
        val prompt = """
            You are an Indian government recruitment & exam notification analyst.
            Read this live official/education update and extract structured details to help a student decide whether to apply and how to apply.
            CRITICAL: Never invent exact vacancy numbers or exact deadlines that are NOT in the text. Where a field is missing from the snippet, explicitly write "Check official portal PDF" or state clearly that it is the typical standard rule.

            Source: ${article.source} (${article.category})
            Published: ${article.publishedAt}
            Headline: ${article.title}
            Summary: ${article.summary}
            Source URL: ${article.link}

            Fill every schema field cleanly, concisely, and practically for Indian competitive exam aspirants.
        """.trimIndent()

        val jsonText = runWithFallback(primaryNotificationModel, fallbackNotificationModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            buffer.toString()
        }

        require(jsonText.isNotBlank()) { "AI returned an empty notification breakdown." }
        val root = JSONObject(jsonText)
        return ExtractedNotification(
            examName = root.optString("examName", article.title),
            conductingBody = root.optString("conductingBody", article.source),
            eligibility = root.optString("eligibility", "Check official notification PDF for exact qualification."),
            ageLimit = root.optString("ageLimit", "Check official notification PDF for age limit & relaxations."),
            applicationFee = root.optString("applicationFee", "Verify on official portal."),
            vacancies = root.optString("vacancies", "Refer to official advertisement."),
            importantDates = root.optString("importantDates", article.publishedAt),
            applyProcess = root.optString("applyProcess", "Visit the official portal, register (OTR), upload photo/signature, pay fee, and save confirmation PDF."),
            officialPortal = root.optString("officialPortal", article.link.ifBlank { "https://www.pib.gov.in/" }),
            examPattern = root.optString("examPattern", "Verify stages and marking scheme on official notice."),
            summary = root.optString("summary", article.summary)
        )
    }

    suspend fun checkStudentEligibility(
        portal: OfficialExamPortal,
        profile: UserProfile?,
        userDetails: String,
        onChunk: (String) -> Unit
    ): String {
        val profileInfo = if (profile != null) {
            "Saved profile — Target: ${profile.targetExam}, Education: ${profile.education ?: "Not set"}, Medium: ${profile.medium ?: "English"}"
        } else {
            "No saved profile details yet."
        }
        val prompt = """
            You are an Indian government exam eligibility counselor.
            Check whether this student likely qualifies for "${portal.name}" (${portal.conductingBody}) based on official rules.
            Be accurate, cautious, and always advise double-checking the final official notification PDF before paying the fee.

            OFFICIAL SNAPSHOT:
            - Eligibility: ${portal.eligibility}
            - Age Limit: ${portal.ageLimit}
            - Fee: ${portal.applicationFee}
            - Stages: ${portal.selectionStages}
            - Apply Portal: ${portal.applyUrl}

            STUDENT INFO:
            $profileInfo
            Student entered: $userDetails

            Respond in clean plain text (no # markdown headers, use '•' bullets):
            1. VERDICT (Likely Eligible / Conditional / Needs Review / Not Yet Eligible)
            2. AGE & RELAXATION CHECK
            3. QUALIFICATION & STREAM CHECK
            4. DOCUMENTS TO KEEP READY BEFORE APPLYING
            5. NEXT STEP (actionable 1-line tip)
        """.trimIndent()

        return runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }
}


