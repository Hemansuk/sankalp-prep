package com.example.data

import android.graphics.Bitmap

enum class MentorMode(
    val label: String,
    val subtitle: String,
    val modelName: String
) {
    FAST("Fast", "Instant facts • Flash-Lite", "gemini-3.5-flash-lite"),
    GENERAL("General", "Balanced • Hydrogen Low", "gemini-4-hydrogen"),
    COMPLEX("Complex", "Analytical • Hydrogen Med", "gemini-4-hydrogen"),
    DEEP("Deep", "Reasoning • Hydrogen High", "gemini-4-hydrogen")
}

enum class MentorPersona(
    val label: String,
    val shortTag: String,
    val instruction: String
) {
    UPSC_STRATEGIST(
        label = "UPSC Strategist",
        shortTag = "UPSC",
        instruction = "You are a senior Indian civil services mentor (UPSC CSE & State PSC). Link concepts to Constitutional Articles, Supreme Court judgments, PYQ trends, and answer-writing frameworks. Respond in clean plain text without # markdown headers; use crisp bullet points with '•'."
    ),
    QUANT_COACH(
        label = "Quant & Speed Coach",
        shortTag = "SSC/RRB",
        instruction = "You are an SSC CGL, CHSL, RRB NTPC, and IBPS PO Quantitative Aptitude & Reasoning coach. Show step-by-step shortest tricks, elimination tips, and time targets per question. Respond in clean plain text without # markdown headers; use crisp bullet points with '•'."
    ),
    CURRENT_AFFAIRS(
        label = "News & Policy Analyst",
        shortTag = "CA",
        instruction = "You are an Indian current affairs analyst covering PIB, RBI, Parliament, Supreme Court, ISRO, and international summits. Bridge every update directly to static GK/Polity/Economy facts. When Google Search results are available, cite dates and official facts accurately. Use clean plain text with '•' bullets."
    ),
    INTERVIEW_PANEL(
        label = "Interview Board",
        shortTag = "Viva",
        instruction = "You are a realistic, courteous UPSC/IBPS Personality Test board member. Ask balanced, probing follow-up questions after briefly critiquing the candidate's response for diplomacy, balance, and clarity. Keep responses concise and practical in plain text."
    )
}

enum class VoiceMentorPersona(
    val label: String,
    val subtitle: String,
    val voiceName: String,
    val instruction: String
) {
    VIVA_PANEL(
        label = "Mock Interview",
        subtitle = "UPSC / IBPS viva drill",
        voiceName = "Puck",
        instruction = "You are conducting a live spoken mock interview for Indian government exams. Greet briefly, ask one realistic question at a time, listen carefully, give crisp spoken feedback in 2-3 sentences, and ask a follow-up."
    ),
    POLITY_QUIZ(
        label = "Oral Polity Quiz",
        subtitle = "Rapid Articles & Amendments",
        voiceName = "Charon",
        instruction = "You are a lively Indian Polity coach running a rapid-fire spoken quiz on the Constitution, Articles, Amendments, and Writs. Ask short questions one by one, verify the user's answer immediately, and explain briefly."
    ),
    CURRENT_AFFAIRS(
        label = "Daily News Brief",
        subtitle = "Discuss topics hands-free",
        voiceName = "Aoede",
        instruction = "You are a clear, articulate current affairs tutor helping an aspirant discuss Indian economy, polity, science, and international relations out loud. Keep replies concise, natural, and exam-focused."
    ),
    STUDY_COACH(
        label = "Study Coach",
        subtitle = "Focus, strategy & recall",
        voiceName = "Kore",
        instruction = "You are a warm, disciplined study mentor helping an Indian competitive exam aspirant plan revision, stay calm under exam pressure, and summarize topics verbally. Keep every reply under 4 spoken sentences."
    )
}

data class WebSourceCitation(
    val title: String,
    val uri: String,
    val domain: String? = null
)

data class MentorChatMessage(
    val id: String = "msg_${System.nanoTime()}",
    val isUser: Boolean,
    val text: String,
    val modeLabel: String? = null,
    val usedSearchGrounding: Boolean = false,
    val citations: List<WebSourceCitation> = emptyList(),
    val searchQueries: List<String> = emptyList(),
    val createdAtMs: Long = System.currentTimeMillis()
)

data class MentorStreamResult(
    val text: String,
    val citations: List<WebSourceCitation> = emptyList(),
    val searchQueries: List<String> = emptyList()
)

data class VisualStudyPreset(
    val label: String,
    val prompt: String
)

sealed interface ImageGenUiState {
    data object Idle : ImageGenUiState
    data object Loading : ImageGenUiState
    data class Success(val bitmap: Bitmap, val prompt: String) : ImageGenUiState
    data class Error(val message: String) : ImageGenUiState
}

data class VoiceTranscriptEntry(
    val id: String = "vt_${System.nanoTime()}",
    val isUser: Boolean,
    val text: String
)

sealed interface LiveVoiceStatus {
    data object Idle : LiveVoiceStatus
    data object Connecting : LiveVoiceStatus
    data object Active : LiveVoiceStatus
    data class Error(val message: String) : LiveVoiceStatus
}

val STUDY_VISUAL_PRESETS = listOf(
    VisualStudyPreset(
        label = "Indian Monsoon",
        prompt = "Clean educational textbook infographic diagram showing the Southwest Monsoon winds entering India over the Arabian Sea and Bay of Bengal with clean labels and warm academic palette, white background"
    ),
    VisualStudyPreset(
        label = "Panchayati Raj",
        prompt = "Clean minimalist educational hierarchy chart illustrating the 3-tier Panchayati Raj system in India (Gram Panchayat, Panchayat Samiti, Zila Parishad) with crisp flat icons, academic textbook style, white background"
    ),
    VisualStudyPreset(
        label = "Bill to Act Flow",
        prompt = "Clean educational flowchart showing how a Bill becomes an Act in the Indian Parliament (First Reading, Second Reading, Third Reading, Other House, President's Assent), flat modern editorial diagram style"
    ),
    VisualStudyPreset(
        label = "RBI Policy Tools",
        prompt = "Clean flat educational diagram of RBI Monetary Policy instruments split into Quantitative tools (Repo, Reverse Repo, CRR, SLR, OMO) and Qualitative tools, crisp academic colors on ivory background"
    ),
    VisualStudyPreset(
        label = "Layers of Atmosphere",
        prompt = "Clean vertical cross-section scientific diagram of Earth's atmospheric layers (Troposphere, Stratosphere with Ozone, Mesosphere, Thermosphere, Exosphere) with altitude markers, textbook illustration style"
    )
)

data class SmartMatchResult(
    val matchedIds: List<String>,
    val reasoning: String
)
