package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AudioTranscriptionConfig
import com.google.firebase.ai.type.LiveSession
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.liveGenerationConfig
import kotlinx.coroutines.CancellationException

private const val TAG = "LiveVoiceManager"
private const val LIVE_MODEL_NAME = "gemini-3.8-live"

@OptIn(PublicPreviewAPI::class)
class LiveVoiceManager {
    private var activeSession: LiveSession? = null

    suspend fun startConversation(
        persona: VoiceMentorPersona,
        targetExam: String,
        onTranscript: (userText: String?, modelText: String?) -> Unit,
        onGoAway: (String) -> Unit
    ) {
        stopConversation()

        val systemPrompt = content {
            text(
                "${persona.instruction}\n" +
                    "The aspirant is preparing for $targetExam. Keep spoken responses clear, accurate, and concise."
            )
        }

        val liveModel = Firebase.ai.liveModel(
            modelName = LIVE_MODEL_NAME,
            generationConfig = liveGenerationConfig {
                responseModality = ResponseModality.AUDIO
                speechConfig = SpeechConfig(voice = Voice(persona.voiceName))
                inputAudioTranscription = AudioTranscriptionConfig()
                outputAudioTranscription = AudioTranscriptionConfig()
            },
            systemInstruction = systemPrompt
        )

        val session = liveModel.connect()
        activeSession = session
        try {
            session.startAudioConversation(
                functionCallHandler = null,
                transcriptHandler = { inputTranscription, outputTranscription ->
                    onTranscript(inputTranscription?.text, outputTranscription?.text)
                },
                goAwayHandler = { goAway ->
                    onGoAway("Live session wrapping up (${goAway.timeLeft}). Reconnect to continue.")
                },
                enableInterruptions = true
            )
        } catch (e: CancellationException) {
            stopConversation()
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed starting Live audio conversation", e)
            stopConversation()
            throw e
        }
    }

    fun stopConversation() {
        val session = activeSession ?: return
        activeSession = null
        try {
            if (session.isAudioConversationActive()) {
                session.stopAudioConversation()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error stopping audio conversation", e)
        }
    }

    suspend fun closeSession() {
        val session = activeSession ?: return
        activeSession = null
        try {
            if (session.isAudioConversationActive()) {
                session.stopAudioConversation()
            }
            if (!session.isClosed()) {
                session.close()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error closing Live session", e)
        }
    }
}
