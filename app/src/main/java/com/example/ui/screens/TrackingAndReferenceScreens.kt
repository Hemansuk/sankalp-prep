package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DailyHabitRecord
import com.example.data.ExamToolkitData
import com.example.data.QuizAttempt
import com.example.data.SyllabusProgress
import com.example.data.TARGET_EXAMS
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetaBadge
import com.example.ui.theme.CrimsonWeak
import com.example.ui.theme.CrimsonWeakContainer
import com.example.ui.theme.EmeraldMastery
import com.example.ui.theme.EmeraldMasteryContainer
import com.example.ui.theme.OnSaffronContainer
import com.example.ui.theme.SaffronContainer
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

// Feature #1: Interactive Syllabus Completion Tracker (Firestore-synced)
@Composable
fun SyllabusTrackerScreen(
    defaultExam: String,
    progressList: List<SyllabusProgress>,
    onBack: () -> Unit,
    onToggleTopic: (exam: String, topic: String) -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedExam by remember { mutableStateOf(if (ExamToolkitData.syllabusByExam.containsKey(defaultExam)) defaultExam else "UPSC CSE") }
    val sections = ExamToolkitData.syllabusByExam[selectedExam].orEmpty()
    val allTopics = remember(sections) { sections.flatMap { it.topics } }
    val examKey = selectedExam.lowercase().replace(Regex("[^a-z0-9]"), "_")
    val completedSet = remember(progressList, examKey, selectedExam) {
        progressList.firstOrNull { it.id == examKey || it.exam.equals(selectedExam, ignoreCase = true) }
            ?.completedTopics?.toSet().orEmpty()
    }
    val doneCount = allTopics.count { completedSet.contains(it) }
    val pct = if (allTopics.isEmpty()) 0f else doneCount.toFloat() / allTopics.size.toFloat()

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SimpleSubTopBar("Syllabus Tracker", "Check off topics as you master them", onBack)
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().widthIn(max = 720.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TARGET_EXAMS.forEach { exam ->
                        FilterChip(selected = selectedExam == exam, onClick = { selectedExam = exam }, label = { Text(exam) })
                    }
                }
            }
            item {
                Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("$selectedExam Completion", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("$doneCount / ${allTopics.size} (${(pct * 100).toInt()}%)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        LinearProgressIndicator(progress = { pct }, modifier = Modifier.fillMaxWidth().height(8.dp), color = EmeraldMastery)
                    }
                }
            }
            sections.forEach { section ->
                item(key = "syl_${selectedExam}_${section.subject}") {
                    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            val secDone = section.topics.count { completedSet.contains(it) }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(section.subject, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("$secDone/${section.topics.size}", style = MaterialTheme.typography.labelMedium, color = EmeraldMastery)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            section.topics.forEachIndexed { idx, topic ->
                                val isDone = completedSet.contains(topic)
                                if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onToggleTopic(selectedExam, topic) }
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = if (isDone) "Completed" else "Pending",
                                        tint = if (isDone) EmeraldMastery else MaterialTheme.colorScheme.outline
                                    )
                                    Text(
                                        text = topic,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

// Feature #3: Mistake Vault / Auto Error Notebook
@Composable
fun MistakeVaultScreen(
    attempts: List<QuizAttempt>,
    targetExam: String,
    mistakeInsight: Pair<String, String>?,
    isAnalyzing: Boolean,
    onBack: () -> Unit,
    onDrillMistakeTopic: (subject: String, topic: String) -> Unit,
    onAnalyzeMistake: (subject: String, topic: String, wrongCount: Int) -> Unit,
    onDismissInsight: () -> Unit
) {
    BackHandler(onBack = onBack)
    val grouped = remember(attempts) {
        attempts.filter { !it.correct }
            .groupBy { it.subject to it.topic }
            .map { (key, list) -> Triple(key.first, key.second, list.size) }
            .sortedByDescending { it.third }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SimpleSubTopBar("Mistake Vault", "Every wrong answer auto-logged for rescue", onBack)
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().widthIn(max = 720.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (grouped.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.CheckCircle,
                        title = "Zero mistakes logged yet",
                        subtitle = "Complete a PYQ sprint or mock test. Every incorrect response automatically lands here with AI root-cause coaching."
                    )
                }
            } else {
                items(grouped, key = { "${it.first}_${it.second}" }) { (subject, topic, count) ->
                    Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = CrimsonWeak)
                                    Column {
                                        Text(topic, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(subject, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                MetaBadge("$count missed", CrimsonWeakContainer, CrimsonWeak)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onDrillMistakeTopic(subject, topic) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Re-Attempt")
                                }
                                OutlinedButton(
                                    onClick = { onAnalyzeMistake(subject, topic, count) },
                                    enabled = !isAnalyzing,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (isAnalyzing) {
                                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Why Wrong?")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (mistakeInsight != null) {
        AlertDialog(
            onDismissRequest = onDismissInsight,
            title = { Text("AI Root-Cause • ${mistakeInsight.first}", style = MaterialTheme.typography.titleMedium) },
            text = { Text(mistakeInsight.second, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = { TextButton(onClick = onDismissInsight) { Text("Got it ($targetExam)") } }
        )
    }
}

// Feature #5: High-Yield Formula, Articles & Static GK Cheat Sheets
@Composable
fun CheatSheetsScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    var query by remember { mutableStateOf("") }
    var activeCatId by remember { mutableStateOf(ExamToolkitData.cheatSheets.first().id) }
    val activeCategory = ExamToolkitData.cheatSheets.firstOrNull { it.id == activeCatId } ?: ExamToolkitData.cheatSheets.first()
    val filteredEntries = remember(activeCategory, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) activeCategory.entries else activeCategory.entries.filter {
            it.first.lowercase().contains(q) || it.second.lowercase().contains(q)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SimpleSubTopBar("Revision Cheat Sheets", "Formulas, Articles, Timeline & Static GK", onBack)
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().widthIn(max = 720.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search formula, Article, river, year...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("cheat_sheet_search")
                )
            }
            item {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExamToolkitData.cheatSheets.forEach { cat ->
                        FilterChip(
                            selected = activeCatId == cat.id,
                            onClick = { activeCatId = cat.id },
                            label = { Text(cat.title.substringBefore(" ")) }
                        )
                    }
                }
            }
            item {
                MetaBadge(activeCategory.examTag, SaffronContainer, OnSaffronContainer)
            }
            items(filteredEntries) { (term, detail) ->
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(term, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

// Features #2, #10 & #11: Exam Countdowns + Daily Study Habits + Cutoff & Safe Score Calculator
@Composable
fun CountdownCutoffScreen(
    defaultExam: String,
    dailyHabit: DailyHabitRecord?,
    onBack: () -> Unit,
    onToggleHabit: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedExam by remember { mutableStateOf(defaultExam) }
    var category by remember { mutableStateOf("UR") }
    var accuracySlider by remember { mutableFloatStateOf(72f) }
    var attemptedSlider by remember { mutableFloatStateOf(80f) }

    val band = ExamToolkitData.cutoffBands.firstOrNull { it.exam == selectedExam } ?: ExamToolkitData.cutoffBands.first()
    val correctEst = (attemptedSlider * (accuracySlider / 100f)).roundToInt()
    val wrongEst = (attemptedSlider.roundToInt() - correctEst).coerceAtLeast(0)
    val marksPerQ = band.maxMarks / 100.0
    val projectedScore = (correctEst * marksPerQ) - (wrongEst * band.penaltyPerWrong)
    val targetCutoff = when (category) {
        "OBC" -> band.obcCutoff
        "EWS" -> band.ewsCutoff
        "SC" -> band.scCutoff
        "ST" -> band.stCutoff
        else -> band.urCutoff
    }
    val isSafe = projectedScore >= targetCutoff
    val completedHabits = dailyHabit?.completedIds?.toSet().orEmpty()

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SimpleSubTopBar("Countdown, Habits & Cutoff", "Plan timelines & estimate your safe score", onBack)
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().widthIn(max = 720.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Daily Study Habits (#10)
            item {
                Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Today's Non-Negotiables", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            MetaBadge("${completedHabits.size}/${ExamToolkitData.dailyHabits.size}", EmeraldMasteryContainer, EmeraldMastery)
                        }
                        ExamToolkitData.dailyHabits.forEachIndexed { idx, habit ->
                            val done = completedHabits.contains(habit.id)
                            if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { onToggleHabit(habit.id) }.padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = if (done) "Done" else "Mark done",
                                    tint = if (done) EmeraldMastery else MaterialTheme.colorScheme.outline
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(habit.title, style = MaterialTheme.typography.titleSmall)
                                    Text(habit.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(habit.durationLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }

            // Cutoff Calculator (#11)
            item {
                Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Safe-Score & Cutoff Estimator", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ExamToolkitData.cutoffBands.forEach { b ->
                                FilterChip(selected = selectedExam == b.exam, onClick = { selectedExam = b.exam }, label = { Text(b.exam) })
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("UR", "OBC", "EWS", "SC", "ST").forEach { cat ->
                                FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                            }
                        }
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Questions Attempted (out of 100)", style = MaterialTheme.typography.bodySmall)
                                Text("${attemptedSlider.roundToInt()} Qs", style = MaterialTheme.typography.labelLarge)
                            }
                            Slider(value = attemptedSlider, onValueChange = { attemptedSlider = it }, valueRange = 40f..100f)
                        }
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Expected Accuracy", style = MaterialTheme.typography.bodySmall)
                                Text("${accuracySlider.roundToInt()}%", style = MaterialTheme.typography.labelLarge)
                            }
                            Slider(value = accuracySlider, onValueChange = { accuracySlider = it }, valueRange = 30f..98f)
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSafe) EmeraldMasteryContainer else CrimsonWeakContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Projected: %.1f / %d  (Target %s Cutoff: %.0f)".format(projectedScore, band.maxMarks, category, targetCutoff),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSafe) Color(0xFF065F46) else CrimsonWeak
                                )
                                Text(
                                    text = if (isSafe) {
                                        "On track to clear $selectedExam! Keep accuracy stable in timed mocks."
                                    } else {
                                        "Need +%.1f more marks. Focus on reducing negative marks (-%.2f each).".format(targetCutoff - projectedScore, band.penaltyPerWrong)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSafe) Color(0xFF064E3B) else CrimsonWeak
                                )
                            }
                        }
                    }
                }
            }

            // Exam Countdowns (#2)
            item {
                Text("Target Exam Countdowns", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(ExamToolkitData.examCountdowns) { item ->
                val daysLeft = remember(item) {
                    val now = Calendar.getInstance().timeInMillis
                    val target = Calendar.getInstance().apply {
                        set(item.year, item.month - 1, item.day, 9, 0, 0)
                    }.timeInMillis
                    TimeUnit.MILLISECONDS.toDays(target - now).coerceAtLeast(0L)
                }
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${item.exam} • ${item.stage}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(item.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$daysLeft", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Text("days", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
