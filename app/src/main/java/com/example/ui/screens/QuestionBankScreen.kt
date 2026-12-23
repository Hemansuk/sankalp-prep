package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.EXAM_ERAS
import com.example.data.EXAM_SUBJECTS
import com.example.data.ExamQuestion
import com.example.data.PyqArchiveData
import com.example.data.SUPPORTED_EXAMS
import com.example.data.SavedQuestion
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetaBadge
import com.example.ui.theme.EmeraldMastery
import com.example.ui.theme.EmeraldMasteryContainer

@Composable
fun QuestionBankScreen(
    targetExam: String,
    savedQuestions: List<SavedQuestion>,
    selectedExam: String,
    selectedSubject: String,
    selectedEra: String,
    searchQuery: String,
    isUpdatingPyq: Boolean,
    onExamChange: (String) -> Unit,
    onSubjectChange: (String) -> Unit,
    onEraChange: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onStartQuiz: (String, List<ExamQuestion>) -> Unit,
    onSaveQuestion: (ExamQuestion) -> Unit,
    onToggleMastered: (SavedQuestion) -> Unit,
    onDeleteSaved: (String) -> Unit,
    onOpenTutor: (ExamQuestion) -> Unit,
    onUpdatePyqWithAi: (ExamQuestion) -> Unit,
    onOpenFlashcards: () -> Unit = {},
    smartMatchIds: List<String>? = null,
    smartMatchReason: String? = null,
    isSmartMatching: Boolean = false,
    onRunSmartMatch: (String) -> Unit = {},
    onClearSmartMatch: () -> Unit = {},
    initialSegment: Int = 0,
    modifier: Modifier = Modifier
) {
    var segmentIndex by remember { mutableIntStateOf(initialSegment) } // 0 = 30-Yr Archive, 1 = AI & Saved Bank
    var savedFilter by remember { mutableStateOf("All") }
    LaunchedEffect(initialSegment) {
        segmentIndex = initialSegment
    }

    val filteredPyqs = remember(selectedExam, selectedSubject, selectedEra, searchQuery, smartMatchIds) {
        if (smartMatchIds != null) {
            val lookup = PyqArchiveData.allQuestions.associateBy { it.id }
            smartMatchIds.mapNotNull { lookup[it] }
        } else {
            PyqArchiveData.filterQuestions(
                source = PyqArchiveData.allQuestions,
                exam = selectedExam,
                subject = selectedSubject,
                era = selectedEra,
                query = searchQuery
            )
        }
    }

    val savedIds = remember(savedQuestions) { savedQuestions.map { it.id }.toSet() }

    val filteredSaved = remember(savedQuestions, searchQuery, savedFilter) {
        val q = searchQuery.trim().lowercase()
        savedQuestions.filter { item ->
            val matchesOrigin = when (savedFilter) {
                "Unmastered" -> !item.mastered
                "PYQ" -> item.origin == "PYQ"
                "Live News AI" -> item.origin == "AI_NEWS" || item.origin == "UPDATED_PYQ"
                else -> true
            }
            val matchesQuery = q.isEmpty() ||
                item.questionText.lowercase().contains(q) ||
                item.topic.lowercase().contains(q) ||
                item.subject.lowercase().contains(q) ||
                item.exam.lowercase().contains(q)
            matchesOrigin && matchesQuery
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Question & Answer Bank",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Browse 1995–2025 PYQs or review your AI-updated answer bank",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = segmentIndex == 0,
                        onClick = { segmentIndex = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("bank_tab_pyq")
                    ) {
                        Text("30-Yr PYQs (${PyqArchiveData.allQuestions.size})")
                    }
                    SegmentedButton(
                        selected = segmentIndex == 1,
                        onClick = { segmentIndex = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("bank_tab_saved")
                    ) {
                        Text("AI & Saved (${savedQuestions.size})")
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            onSearchChange(it)
                            if (smartMatchIds != null && it.isBlank()) onClearSmartMatch()
                        },
                        placeholder = { Text("Search topic, year, Article, or concept...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = {
                                    onSearchChange("")
                                    onClearSmartMatch()
                                }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bank_search_input")
                    )
                    if (segmentIndex == 0 && searchQuery.trim().length >= 3) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { onRunSmartMatch(searchQuery.trim()) },
                                enabled = !isSmartMatching,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("bank_ai_smart_match")
                            ) {
                                if (isSmartMatching) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isSmartMatching) "Matching concepts..." else "AI Smart Match")
                            }
                            if (smartMatchIds != null) {
                                FilterChip(
                                    selected = true,
                                    onClick = onClearSmartMatch,
                                    label = { Text("Clear Match (${smartMatchIds.size})") },
                                    trailingIcon = { Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
                                )
                            }
                        }
                    }
                    if (segmentIndex == 0 && smartMatchIds != null && !smartMatchReason.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldMasteryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "AI Match: $smartMatchReason",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldMastery,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            if (segmentIndex == 0) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SUPPORTED_EXAMS.forEach { exam ->
                                FilterChip(
                                    selected = selectedExam == exam,
                                    onClick = { onExamChange(exam) },
                                    label = { Text(exam) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EXAM_ERAS.forEach { era ->
                                FilterChip(
                                    selected = selectedEra == era,
                                    onClick = { onEraChange(era) },
                                    label = { Text(era) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EXAM_SUBJECTS.forEach { subject ->
                                FilterChip(
                                    selected = selectedSubject == subject,
                                    onClick = { onSubjectChange(subject) },
                                    label = { Text(subject) }
                                )
                            }
                        }
                    }
                }

                if (filteredPyqs.isNotEmpty()) {
                    item {
                        Button(
                            onClick = {
                                val title = if (selectedExam == "All") "30-Year Mixed Drill" else "$selectedExam Drill"
                                onStartQuiz(title, filteredPyqs.take(12))
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bank_practice_filtered_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Practice ${filteredPyqs.size} Matching Questions")
                        }
                    }
                }

                if (filteredPyqs.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.LibraryBooks,
                            title = "No PYQs match these filters",
                            subtitle = "Reset exam, year era, or subject filters to explore the 30-year bank.",
                            actionLabel = "Clear Filters",
                            onAction = {
                                onExamChange("All")
                                onSubjectChange("All")
                                onEraChange("All Years")
                                onSearchChange("")
                            }
                        )
                    }
                } else {
                    items(filteredPyqs, key = { it.id }) { q ->
                        val isSaved = savedIds.contains(q.id)
                        PyqArchiveCard(
                            question = q,
                            isSaved = isSaved,
                            isUpdatingPyq = isUpdatingPyq,
                            targetExam = targetExam,
                            onSolve = { onStartQuiz("${q.exam} ${q.year}", listOf(q)) },
                            onSave = { onSaveQuestion(q) },
                            onExplain = { onOpenTutor(q) },
                            onUpdateWithAi = { onUpdatePyqWithAi(q) }
                        )
                    }
                }
            } else {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", "Unmastered", "PYQ", "Live News AI").forEach { filter ->
                            FilterChip(
                                selected = savedFilter == filter,
                                onClick = { savedFilter = filter },
                                label = { Text(filter) }
                            )
                        }
                    }
                }
                if (filteredSaved.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.BookmarkBorder,
                            title = "Your Answer Bank is empty",
                            subtitle = "Bookmark tricky 30-year PYQs or generate fresh MCQs from Live Indian News AI to build your personal revision bank."
                        )
                    }
                } else {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onStartQuiz(
                                        "Saved Answer Bank Quiz",
                                        filteredSaved.map { it.toExamQuestion() }.take(15)
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1.2f)
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Quiz Saved (${filteredSaved.size})")
                            }
                            OutlinedButton(
                                onClick = onOpenFlashcards,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("bank_open_flashcards_button")
                            ) {
                                Icon(Icons.Rounded.Style, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Flashcards")
                            }
                        }
                    }
                    items(filteredSaved, key = { it.id }) { sq ->
                        SavedQuestionCard(
                            saved = sq,
                            onSolve = { onStartQuiz("Revision • ${sq.topic}", listOf(sq.toExamQuestion())) },
                            onExplain = { onOpenTutor(sq.toExamQuestion()) },
                            onToggleMastered = { onToggleMastered(sq) },
                            onDelete = { onDeleteSaved(sq.id) }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun PyqArchiveCard(
    question: ExamQuestion,
    isSaved: Boolean,
    isUpdatingPyq: Boolean,
    targetExam: String,
    onSolve: () -> Unit,
    onSave: () -> Unit,
    onExplain: () -> Unit,
    onUpdateWithAi: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    MetaBadge(
                        text = "${question.exam} ${question.year}",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    MetaBadge(
                        text = question.subject.substringBefore(" "),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                IconButton(onClick = onSave) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (isSaved) "Saved" else "Save to answer bank",
                        tint = if (isSaved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = question.questionText,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Topic: ${question.topic} • ${question.conceptTag}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onSolve,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Attempt")
                }
                OutlinedButton(
                    onClick = onExplain,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Explain")
                }
                OutlinedButton(
                    onClick = onUpdateWithAi,
                    enabled = !isUpdatingPyq,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isUpdatingPyq) {
                        CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.Update, contentDescription = "Update to 2026 for $targetExam", modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("2026 AI")
                }
            }
        }
    }
}

@Composable
private fun SavedQuestionCard(
    saved: SavedQuestion,
    onSolve: () -> Unit,
    onExplain: () -> Unit,
    onToggleMastered: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    MetaBadge(
                        text = when (saved.origin) {
                            "AI_NEWS" -> "LIVE NEWS AI"
                            "UPDATED_PYQ" -> "2026 UPDATED"
                            else -> "PYQ ${saved.year}"
                        },
                        containerColor = if (saved.origin == "PYQ") {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.tertiaryContainer
                        },
                        contentColor = if (saved.origin == "PYQ") {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        }
                    )
                    if (saved.mastered) {
                        MetaBadge(
                            text = "MASTERED",
                            containerColor = EmeraldMasteryContainer,
                            contentColor = EmeraldMastery
                        )
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete saved question",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = saved.questionText,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = saved.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onSolve,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Practice")
                }
                OutlinedButton(
                    onClick = onExplain,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("AI Tutor")
                }
                IconButton(onClick = onToggleMastered) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Toggle mastered",
                        tint = if (saved.mastered) EmeraldMastery else MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}
