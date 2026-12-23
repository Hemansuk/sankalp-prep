package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FlipToBack
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CoursesData
import com.example.data.FlashcardItem
import com.example.data.SavedQuestion
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetaBadge
import com.example.ui.theme.AmberProgress
import com.example.ui.theme.EmeraldMastery

@Composable
fun FlashcardsScreen(
    savedQuestions: List<SavedQuestion>,
    onBack: () -> Unit,
    onMarkQuestionMastered: (SavedQuestion, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val deck = remember(savedQuestions) {
        val fromSaved = savedQuestions.map { sq ->
            val ans = sq.options.getOrElse(sq.correctIndex.toInt().coerceIn(0, 3)) { "" }
            FlashcardItem(
                id = "sq_${sq.id}",
                front = sq.questionText,
                back = "Answer: $ans\n\n${sq.explanation}",
                tag = "${sq.exam} • ${sq.topic}",
                savedQuestion = sq
            )
        }
        val fromCourses = CoursesData.allCourses.flatMap { course ->
            course.allLessons.flatMapIndexed { lIdx, lesson ->
                lesson.keyFacts.take(2).mapIndexed { fIdx, fact ->
                    FlashcardItem(
                        id = "cf_${course.id}_${lIdx}_$fIdx",
                        front = "Recall key exam fact from:\n\"${lesson.title}\"\n(${course.exam})",
                        back = "$fact\n\nTip: ${lesson.examTip}",
                        tag = course.subject
                    )
                }
            }
        }
        fromSaved + fromCourses
    }

    var currentIndex by remember(deck.size) { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }

    val card = deck.getOrNull(currentIndex)
    val progressFrac = if (deck.isEmpty()) 0f else (currentIndex + 1).toFloat() / deck.size.toFloat()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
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
                        onClick = onBack,
                        modifier = Modifier.testTag("flashcards_back")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Flashcards Review", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (deck.isEmpty()) "0 cards" else "Card ${currentIndex + 1} of ${deck.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            currentIndex = 0
                            isFlipped = false
                        }
                    ) {
                        Icon(Icons.Rounded.Replay, contentDescription = "Restart deck")
                    }
                }
                LinearProgressIndicator(
                    progress = { progressFrac },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                )
            }
        }

        if (card == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    icon = Icons.Rounded.Style,
                    title = "No flashcards ready",
                    subtitle = "Save questions to your Answer Bank to turn them into active recall flashcards."
                )
            }
            return
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .align(Alignment.TopCenter)
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MetaBadge(
                    text = card.tag,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )

                // Interactive Flip Card
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = if (isFlipped) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 20.dp)
                        .clickable { isFlipped = !isFlipped }
                        .testTag("flashcard_surface")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(26.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isFlipped) "ANSWER & INSIGHT" else "QUESTION PROMPT",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isFlipped) {
                                MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            } else {
                                MaterialTheme.colorScheme.secondary
                            }
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = if (isFlipped) card.back else card.front,
                            style = if (isFlipped) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.headlineSmall,
                            color = if (isFlipped) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FlipToBack,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isFlipped) "Tap card to see prompt" else "Tap card to reveal answer",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Bottom recall actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            card.savedQuestion?.let { onMarkQuestionMastered(it, false) }
                            isFlipped = false
                            currentIndex = (currentIndex + 1) % deck.size
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("flashcard_needs_review")
                    ) {
                        Text("Needs Review", color = AmberProgress)
                    }
                    Button(
                        onClick = {
                            card.savedQuestion?.let { onMarkQuestionMastered(it, true) }
                            isFlipped = false
                            currentIndex = (currentIndex + 1) % deck.size
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldMastery,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("flashcard_mastered")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Mastered")
                    }
                }
            }
        }
    }
}
