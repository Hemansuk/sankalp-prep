package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ExamToolkitData
import com.example.data.MainsPrompt
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.MetaBadge

// Feature #8: AI Daily Current Affairs Digest
@Composable
fun DailyDigestScreen(
    targetExam: String,
    digestText: String?,
    isBusy: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onGenerateDigest: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SimpleSubTopBar("Daily Current Affairs Digest", "AI bulletin from live Indian news", onBack)
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().widthIn(max = 720.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.tertiaryContainer, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Newspaper, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                            Text("Today's $targetExam Bulletin", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiaryContainer)
                        }
                        Text(
                            "Synthesizes live headlines from The Hindu, Indian Express & Livemint into exam-ready one-liners, Polity/Economy links & a predicted question.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                        )
                        Button(
                            onClick = onGenerateDigest,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("generate_digest_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Synthesizing Bulletin...")
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (digestText.isNullOrBlank()) "Generate Today's Digest" else "Refresh Digest")
                            }
                        }
                    }
                }
            }

            if (errorMessage != null) {
                item { ErrorBannerCard(message = errorMessage, onRetry = onGenerateDigest) }
            }

            if (!digestText.isNullOrBlank()) {
                item {
                    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = digestText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            }
        }
    }
}

// Feature #9: Mains / Descriptive Answer Writing & AI Evaluator
@Composable
fun MainsPracticeScreen(
    evalText: String?,
    isBusy: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onEvaluate: (MainsPrompt, String) -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedPrompt by remember { mutableStateOf(ExamToolkitData.mainsPrompts.first()) }
    var answerText by remember { mutableStateOf("") }
    val wordCount = remember(answerText) {
        answerText.trim().split(Regex("\\s+")).count { it.isNotBlank() }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SimpleSubTopBar("Mains & Essay Evaluator", "Write descriptive answers, get AI rubric score", onBack)
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().widthIn(max = 720.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExamToolkitData.mainsPrompts.forEach { p ->
                        FilterChip(
                            selected = selectedPrompt.id == p.id,
                            onClick = { selectedPrompt = p },
                            label = { Text("${p.exam} • ${p.paper.substringBefore(" ")}") }
                        )
                    }
                }
            }
            item {
                Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetaBadge(selectedPrompt.exam, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                            MetaBadge("${selectedPrompt.wordLimit} words", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                        Text(selectedPrompt.prompt, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Key angles: ${selectedPrompt.keyAngles}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = answerText,
                    onValueChange = { answerText = it },
                    label = { Text("Draft your answer ($wordCount / ${selectedPrompt.wordLimit} words)") },
                    minLines = 6,
                    maxLines = 12,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("mains_answer_input")
                )
            }
            item {
                Button(
                    onClick = { onEvaluate(selectedPrompt, answerText) },
                    enabled = !isBusy && answerText.trim().length >= 25,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("mains_evaluate_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Evaluating Rubric...")
                    } else {
                        Icon(Icons.Rounded.RateReview, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Evaluate Answer with AI")
                    }
                }
            }
            if (errorMessage != null) {
                item { ErrorBannerCard(message = errorMessage, onRetry = { onEvaluate(selectedPrompt, answerText) }) }
            }
            if (!evalText.isNullOrBlank()) {
                item {
                    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("EXAMINER FEEDBACK", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            Text(evalText, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

// Feature #12: AI Memory Trick & Mnemonic Generator
@Composable
fun MnemonicLabScreen(
    targetExam: String,
    mnemonicText: String?,
    isBusy: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onGenerate: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    var input by remember { mutableStateOf("") }
    val presets = listOf(
        "Tropic of Cancer 8 states",
        "Five Constitutional Writs",
        "Buddhist Councils chronology",
        "Permanent UNSC members",
        "G7 member countries",
        "Articles 14 to 21"
    )

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SimpleSubTopBar("AI Mnemonic Lab", "Turn tough lists into instant memory hooks", onBack)
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().widthIn(max = 720.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("Enter any topic or list to memorize") },
                    placeholder = { Text("e.g., Schedules 1 to 12 of Constitution") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("mnemonic_input")
                )
            }
            item {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.forEach { p ->
                        FilterChip(selected = input == p, onClick = { input = p }, label = { Text(p) })
                    }
                }
            }
            item {
                Button(
                    onClick = { onGenerate(input) },
                    enabled = !isBusy && input.trim().length >= 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("mnemonic_generate_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Crafting Trick...")
                    } else {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Generate $targetExam Mnemonic")
                    }
                }
            }
            if (errorMessage != null) {
                item { ErrorBannerCard(message = errorMessage, onRetry = { onGenerate(input) }) }
            }
            if (!mnemonicText.isNullOrBlank()) {
                item {
                    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                        Text(mnemonicText, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(18.dp))
                    }
                }
            }
        }
    }
}
