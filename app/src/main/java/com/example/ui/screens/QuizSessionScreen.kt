package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.OutlinedFlag
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ExamQuestion
import com.example.data.QuizSession
import com.example.ui.components.AccuracyRingCanvas
import com.example.ui.components.MetaBadge
import com.example.ui.theme.AmberProgress
import com.example.ui.theme.CrimsonWeak
import com.example.ui.theme.CrimsonWeakContainer
import com.example.ui.theme.EmeraldMastery
import com.example.ui.theme.EmeraldMasteryContainer
import com.example.ui.theme.OnSaffronContainer
import com.example.ui.theme.SaffronContainer

@Composable
fun QuizSessionScreen(
    session: QuizSession,
    remainingTimerSec: Int,
    targetExam: String,
    isUpdatingPyq: Boolean,
    onSelectAnswer: (Int) -> Unit,
    onNavigateQuestion: (Int) -> Unit,
    onToggleFlag: () -> Unit,
    onFinishQuiz: () -> Unit,
    onExitQuiz: () -> Unit,
    onSaveQuestion: (ExamQuestion) -> Unit,
    onOpenTutor: (ExamQuestion, Int?) -> Unit,
    onUpdatePyqWithAi: (ExamQuestion) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onExitQuiz() }

    val question = session.questions.getOrNull(session.currentIndex) ?: return
    val selectedOption = session.selectedAnswers[session.currentIndex]
    val isRevealed = session.revealedIndices.contains(session.currentIndex)
    val isFlagged = session.flaggedIndices.contains(session.currentIndex)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Top Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onExitQuiz,
                        modifier = Modifier.testTag("quiz_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Exit quiz")
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = session.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Question ${session.currentIndex + 1} of ${session.questions.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (session.isTimedMock && !session.isFinished) {
                        val mins = remainingTimerSec / 60
                        val secs = remainingTimerSec % 60
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (remainingTimerSec < 60) CrimsonWeakContainer else MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = if (remainingTimerSec < 60) CrimsonWeak else MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "%d:%02d".format(mins, secs),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (remainingTimerSec < 60) CrimsonWeak else MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    } else {
                        IconButton(onClick = { onSaveQuestion(question) }) {
                            Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save to answer bank")
                        }
                    }
                }
                LinearProgressIndicator(
                    progress = { (session.currentIndex + 1).toFloat() / session.questions.size.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                )
                if (session.isRealExamHall && !session.isFinished) {
                    val attempted = session.selectedAnswers.size
                    val flagged = session.flaggedIndices.size
                    val unattempted = (session.questions.size - attempted).coerceAtLeast(0)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Answered: $attempted",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldMastery,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Left: $unattempted",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Marked: $flagged",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberProgress,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "+%.1f / −%.2f".format(session.positiveMarks, session.negativeMarks),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        if (session.isFinished) {
            QuizSummaryContent(
                session = session,
                targetExam = targetExam,
                onReviewQuestion = { idx -> onNavigateQuestion(idx) },
                onOpenTutor = onOpenTutor,
                onExitQuiz = onExitQuiz
            )
            return
        }

        // Scrollable Question Body
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Palette strip
                if (session.questions.size > 1) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            session.questions.indices.forEach { idx ->
                                val answered = session.selectedAnswers[idx]
                                val isCurrent = idx == session.currentIndex
                                val qFlagged = session.flaggedIndices.contains(idx)
                                val bg = when {
                                    isCurrent -> MaterialTheme.colorScheme.primary
                                    answered != null && session.revealedIndices.contains(idx) -> {
                                        if (answered == session.questions[idx].correctIndex) EmeraldMastery else CrimsonWeak
                                    }
                                    qFlagged -> SaffronContainer
                                    answered != null -> MaterialTheme.colorScheme.secondaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                }
                                val fg = when {
                                    isCurrent || (answered != null && session.revealedIndices.contains(idx)) -> Color.White
                                    qFlagged -> OnSaffronContainer
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { onNavigateQuestion(idx) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(bg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${idx + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (qFlagged) FontWeight.Bold else FontWeight.Normal,
                                            color = fg
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Meta badges + Mark for Review flag button
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            MetaBadge(
                                text = "${question.exam} • ${question.year}",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            MetaBadge(
                                text = if (question.source == "AI_NEWS") "LIVE NEWS AI" else question.subject.substringBefore(" "),
                                containerColor = if (question.source == "AI_NEWS") {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                },
                                contentColor = if (question.source == "AI_NEWS") {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                }
                            )
                        }
                        IconButton(
                            onClick = onToggleFlag,
                            modifier = Modifier.testTag("quiz_flag_button")
                        ) {
                            Icon(
                                imageVector = if (isFlagged) Icons.Rounded.Flag else Icons.Rounded.OutlinedFlag,
                                contentDescription = if (isFlagged) "Remove review flag" else "Mark for review",
                                tint = if (isFlagged) AmberProgress else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Question text
                item {
                    Text(
                        text = question.questionText,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                // Options A-D
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val letters = listOf("A", "B", "C", "D")
                        question.options.forEachIndexed { idx, opt ->
                            val isSelected = selectedOption == idx
                            val isCorrectOption = idx == question.correctIndex

                            val borderColor = when {
                                isRevealed && isCorrectOption -> EmeraldMastery
                                isRevealed && isSelected && !isCorrectOption -> CrimsonWeak
                                isSelected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                            val containerColor = when {
                                isRevealed && isCorrectOption -> EmeraldMasteryContainer
                                isRevealed && isSelected && !isCorrectOption -> CrimsonWeakContainer
                                isSelected -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surface
                            }
                            val textColor = when {
                                isRevealed && isCorrectOption -> Color(0xFF064E3B)
                                isRevealed && isSelected && !isCorrectOption -> Color(0xFF881337)
                                isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                                else -> MaterialTheme.colorScheme.onSurface
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = containerColor,
                                border = BorderStroke(if (isSelected || (isRevealed && isCorrectOption)) 2.dp else 1.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectAnswer(idx) }
                                    .testTag("quiz_option_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(borderColor.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = letters.getOrElse(idx) { "" },
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = textColor
                                        )
                                    }
                                    Text(
                                        text = opt,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = textColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isRevealed && isCorrectOption) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct", tint = EmeraldMastery)
                                    } else if (isRevealed && isSelected && !isCorrectOption) {
                                        Icon(Icons.Rounded.Cancel, contentDescription = "Incorrect", tint = CrimsonWeak)
                                    }
                                }
                            }
                        }
                    }
                }

                // Answer Bank Explanation (when revealed)
                if (isRevealed) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "ANSWER BANK EXPLANATION",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = question.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Ref: ${question.staticReference}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onOpenTutor(question, selectedOption) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("quiz_ai_tutor_button")
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Ask AI Tutor")
                                    }
                                    if (question.year < 2026) {
                                        OutlinedButton(
                                            onClick = { onUpdatePyqWithAi(question) },
                                            enabled = !isUpdatingPyq,
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            if (isUpdatingPyq) {
                                                CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                                            } else {
                                                Icon(Icons.Rounded.Update, contentDescription = "Refresh for $targetExam", modifier = Modifier.size(16.dp))
                                            }
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("2026")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Controls
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { onNavigateQuestion(session.currentIndex - 1) },
                    enabled = session.currentIndex > 0,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Prev")
                }

                if (session.currentIndex < session.questions.lastIndex) {
                    Button(
                        onClick = { onNavigateQuestion(session.currentIndex + 1) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("quiz_next_button")
                    ) {
                        Text("Next")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                } else {
                    Button(
                        onClick = onFinishQuiz,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldMastery,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("quiz_finish_button")
                    ) {
                        Text(if (session.isTimedMock) "Submit Mock" else "View Score")
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizSummaryContent(
    session: QuizSession,
    targetExam: String,
    onReviewQuestion: (Int) -> Unit,
    onOpenTutor: (ExamQuestion, Int?) -> Unit,
    onExitQuiz: () -> Unit
) {
    val correctCount = session.questions.indices.count { idx ->
        session.selectedAnswers[idx] == session.questions[idx].correctIndex
    }
    val wrongCount = session.selectedAnswers.count { (idx, sel) ->
        sel != session.questions[idx].correctIndex
    }
    val skippedCount = (session.questions.size - session.selectedAnswers.size).coerceAtLeast(0)
    val total = session.questions.size
    val accuracy = if (total == 0) 0f else correctCount.toFloat() / total.toFloat()
    val posMark = if (session.isRealExamHall) session.positiveMarks else 2.0
    val penaltyPerWrong = if (session.isRealExamHall) {
        session.negativeMarks
    } else if (targetExam.contains("UPSC", ignoreCase = true)) {
        0.66
    } else {
        0.50
    }
    val netScore = (correctCount * posMark) - (wrongCount * penaltyPerWrong)
    val maxScore = total * posMark

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Session Complete",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    AccuracyRingCanvas(
                        accuracy = accuracy,
                        sizeDp = 120.dp,
                        strokeDp = 12.dp,
                        activeColor = if (accuracy >= 0.7f) EmeraldMastery else MaterialTheme.colorScheme.secondary,
                        label = "$correctCount / $total"
                    )
                    if (session.negativeMarkingEnabled && session.isTimedMock) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (session.isRealExamHall) {
                                        "OFFICIAL MARKING SCORE (+%.2f / −%.2f)".format(posMark, penaltyPerWrong)
                                    } else {
                                        "NEGATIVE MARKING SCORE ($targetExam)"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = "%.2f / %.0f marks".format(netScore, maxScore),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (netScore >= maxScore * 0.6) EmeraldMastery else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "+%.2f (%d correct)  •  −%.2f (%d wrong)  •  %d skipped".format(
                                        correctCount * posMark,
                                        correctCount,
                                        wrongCount * penaltyPerWrong,
                                        wrongCount,
                                        skippedCount
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Text(
                        text = when {
                            accuracy >= 0.8f -> "Cutoff-ready performance! Keep pushing your timed mocks."
                            accuracy >= 0.5f -> "Solid base — review the explanations below with AI Tutor."
                            else -> "Great diagnostic run! Use AI Study Plan to target weak areas."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onExitQuiz,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Back to Prep Hub")
                    }
                }
            }
        }

        session.questions.forEachIndexed { idx, q ->
            item(key = "sum_${q.id}") {
                val chosen = session.selectedAnswers[idx]
                val isCorrect = chosen == q.correctIndex
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                contentDescription = null,
                                tint = if (isCorrect) EmeraldMastery else CrimsonWeak,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Q${idx + 1} • ${q.exam} ${q.year}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = q.questionText,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Correct: ${q.options.getOrElse(q.correctIndex) { "" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldMastery
                        )
                        Text(
                            text = q.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onOpenTutor(q, chosen) },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("AI Deep Dive")
                            }
                            OutlinedButton(
                                onClick = { onReviewQuestion(idx) },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Inspect")
                            }
                        }
                    }
                }
            }
        }
    }
}
