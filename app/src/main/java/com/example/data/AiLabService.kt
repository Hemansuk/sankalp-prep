package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AspectRatio
import com.google.firebase.ai.type.ImageConfig
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ImageSize
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiLabService"
private const val HYDROGEN_MODEL = "gemini-4-hydrogen"
private const val FLASH_LITE_MODEL = "gemini-3.5-flash-lite"
private const val IMAGE_MODEL = "gemini-nano-banana-2.1"
private const val CHAT_PRIMARY_TIMEOUT_MS = 35_000L
private const val CHAT_FALLBACK_TIMEOUT_MS = 40_000L
private const val IMAGE_TIMEOUT_MS = 60_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

class AiLabService {

    private val smartMatchSchema = Schema.obj(
        properties = mapOf(
            "matchedIds" to Schema.array(
                items = Schema.string(),
                description = "Ordered list of up to 8 most relevant question IDs from the provided catalog"
            ),
            "reasoning" to Schema.string(
                description = "Crisp 1-sentence summary explaining why these questions match the student's query"
            )
        )
    )

    private fun buildChatModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstructionText: String,
        useGoogleSearch: Boolean
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        tools = if (useGoogleSearch) listOf(Tool.googleSearch()) else null,
        systemInstruction = content { text(systemInstructionText) }
    )

    private fun levelForMode(mode: MentorMode): ThinkingLevel = when (mode) {
        MentorMode.FAST -> ThinkingLevel.MINIMAL
        MentorMode.GENERAL -> ThinkingLevel.LOW
        MentorMode.COMPLEX -> ThinkingLevel.MEDIUM
        MentorMode.DEEP -> ThinkingLevel.HIGH
    }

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

    suspend fun streamMentorReply(
        history: List<MentorChatMessage>,
        userPrompt: String,
        persona: MentorPersona,
        mode: MentorMode,
        useGoogleSearch: Boolean,
        targetExam: String,
        onUpdate: (partialText: String, citations: List<WebSourceCitation>, queries: List<String>) -> Unit
    ): MentorStreamResult {
        val sysPrompt = """
            ${persona.instruction}
            The aspirant's primary target exam is: $targetExam.
            Keep answers practical, structured, accurate, and easy to scan on a phone screen.
        """.trimIndent()

        val primaryModel = buildChatModel(
            modelName = mode.modelName,
            level = levelForMode(mode),
            systemInstructionText = sysPrompt,
            useGoogleSearch = useGoogleSearch
        )
        val fallbackModel = buildChatModel(
            modelName = FLASH_LITE_MODEL,
            level = ThinkingLevel.MINIMAL,
            systemInstructionText = sysPrompt,
            useGoogleSearch = useGoogleSearch
        )

        val chatHistory = history.takeLast(12).map { msg ->
            content(if (msg.isUser) "user" else "model") { text(msg.text) }
        }

        suspend fun execute(model: GenerativeModel): MentorStreamResult {
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            val citationMap = linkedMapOf<String, WebSourceCitation>()
            val querySet = linkedSetOf<String>()

            chat.sendMessageStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
                val meta = chunk.candidates.firstOrNull()?.groundingMetadata
                meta?.webSearchQueries?.forEach { q ->
                    if (q.isNotBlank()) querySet.add(q)
                }
                meta?.groundingChunks?.forEach { gChunk ->
                    val web = gChunk.web
                    val uri = web?.uri.orEmpty()
                    if (uri.isNotBlank() && uri !in citationMap) {
                        citationMap[uri] = WebSourceCitation(
                            title = web?.title?.ifBlank { web.domain ?: "Web Source" } ?: "Web Source",
                            uri = uri,
                            domain = web?.domain
                        )
                    }
                }
                onUpdate(buffer.toString(), citationMap.values.toList(), querySet.toList())
            }
            return MentorStreamResult(
                text = buffer.toString(),
                citations = citationMap.values.toList(),
                searchQueries = querySet.toList()
            )
        }

        if (mode == MentorMode.FAST) {
            return withTimeout(CHAT_FALLBACK_TIMEOUT_MS) { execute(primaryModel) }
        }

        try {
            return withTimeout(CHAT_PRIMARY_TIMEOUT_MS) { execute(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary mentor model timed out; falling back to $FLASH_LITE_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(TAG, "Primary mentor model transient error; falling back to $FLASH_LITE_MODEL", e)
        }
        return withTimeout(CHAT_FALLBACK_TIMEOUT_MS) { execute(fallbackModel) }
    }

    suspend fun smartMatchQuestions(
        query: String,
        candidates: List<ExamQuestion>,
        targetExam: String
    ): SmartMatchResult {
        val compactCatalog = candidates.take(60).joinToString("\n") { q ->
            "${q.id} | ${q.exam} ${q.year} | ${q.subject} | ${q.topic} | ${q.questionText.take(110)}"
        }
        val prompt = """
            You are a semantic search ranker for an Indian government exam PYQ archive ($targetExam).
            Student natural-language query: "$query"

            From the candidate list below, return the IDs of up to 8 questions that BEST match the concept, intent, syllabus topic, or synonym behind the query (even if exact words don't match).
            Only return IDs that appear verbatim in the list.

            CANDIDATES:
            $compactCatalog
        """.trimIndent()

        val model = Firebase.ai.generativeModel(
            modelName = FLASH_LITE_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = smartMatchSchema
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
        val raw = withTimeout(25_000L) {
            model.generateContent(prompt).text.orEmpty()
        }
        require(raw.isNotBlank()) { "AI Smart Match returned an empty response." }
        val json = JSONObject(raw)
        val arr = json.optJSONArray("matchedIds")
        val validIds = candidates.map { it.id }.toSet()
        val ids = buildList {
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val id = arr.optString(i)
                    if (id in validIds && id !in this) add(id)
                }
            }
        }
        return SmartMatchResult(
            matchedIds = ids,
            reasoning = json.optString("reasoning", "Ranked by conceptual relevance.")
        )
    }

    suspend fun generateStudyVisual(
        prompt: String,
        aspectRatio: AspectRatio = AspectRatio.LANDSCAPE_16x9
    ): Bitmap {
        val model = Firebase.ai.generativeModel(
            modelName = IMAGE_MODEL,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
                imageConfig = ImageConfig.builder()
                    .setAspectRatio(aspectRatio)
                    .setImageSize(ImageSize.SIZE_1K)
                    .build()
            }
        )
        val response = withTimeout(IMAGE_TIMEOUT_MS) {
            model.generateContent(prompt)
        }
        val imagePart = response.candidates.firstOrNull()
            ?.content?.parts
            ?.filterIsInstance<ImagePart>()
            ?.firstOrNull()
        return imagePart?.image
            ?: throw IllegalStateException("No image was returned by the model. Confirm Firebase Blaze billing and image model quota.")
    }
}
