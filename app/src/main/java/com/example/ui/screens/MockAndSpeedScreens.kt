package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.EXAM_SUBJECTS
import com.example.data.ExamQuestion
import com.example.data.PyqArchiveData
import com.example.data.SUPPORTED_EXAMS
import com.example.ui.components.MetaBadge
import com.example.ui.theme.CrimsonWeak
import com.example.ui.theme.EmeraldMastery
import kotlinx.coroutines.delay
import kotlin.random.Random

// Feature #7: Full-Length Smart Mock Test Builder
@Composable
fun MockBuilderScreen(
    defaultExam: String,
    defaultNegativeMarking: Boolean,
    onBack: () -> Unit,
    onLaunchMock: (title: String, questions: List<ExamQuestion>, timed: Boolean, negativeMarking: Boolean) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedExam by remember { mutableStateOf(defaultExam) }
    var selectedSubject by remember { mutableStateOf("All") }
    var selectedCount by remember { mutableIntStateOf(10) }
    var timed by remember { mutableStateOf(true) }
    var negativeMarking by remember { mutableStateOf(defaultNegativeMarking) }

    val matchingCount = remember(selectedExam, selectedSubject) {
        PyqArchiveData.filterQuestions(exam = selectedExam, subject = selectedSubject).size
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SimpleSubTopBar("Smart Mock Builder", "Customize your exam-like test", onBack)
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().widthIn(max = 720.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Exam Pattern", style = MaterialTheme.typography.titleSmall)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SUPPORTED_EXAMS.forEach { exam ->
                            FilterChip(selected = selectedExam == exam, onClick = { selectedExam = exam }, label = { Text(exam) })
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Subject Mix", style = MaterialTheme.typography.titleSmall)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        EXAM_SUBJECTS.forEach { subj ->
                            FilterChip(selected = selectedSubject == subj, onClick = { selectedSubject = subj }, label = { Text(subj.substringBefore(" ")) })
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Question Count", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 10, 15, 20).forEach { count ->
                            FilterChip(selected = selectedCount == count, onClick = { selectedCount = count }, label = { Text("$count Qs") })
                        }
                    }
                }
            }
            item {
                Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Exam Timer", style = MaterialTheme.typography.titleSmall)
                                Text("1 min per question countdown", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = timed, onCheckedChange = { timed = it })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Negative Marking", style = MaterialTheme.typography.titleSmall)
                                Text("Applies exam penalty on wrong options", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = negativeMarking, onCheckedChange = { negativeMarking = it })
                        }
                    }
                }
            }
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "$matchingCount matching PYQs available. If fewer than $selectedCount match directly, we pad from the full 30-year bank so your test is complete.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
            item {
                Button(
                    onClick = {
                        val primary = PyqArchiveData.filterQuestions(exam = selectedExam, subject = selectedSubject).shuffled()
                        val remaining = PyqArchiveData.allQuestions.filter { q -> primary.none { it.id == q.id } }.shuffled()
                        val pool = (primary + remaining).take(selectedCount)
                        val title = if (selectedExam == "All") "Custom Mock ($selectedCount Qs)" else "$selectedExam Mock ($selectedCount Qs)"
                        onLaunchMock(title, pool, timed, negativeMarking)
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("launch_custom_mock_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Start Custom Mock Test")
                }
            }
        }
    }
}

// Feature #6: Speed Math & Mental Calculation Trainer
private data class SpeedProblem(val expression: String, val answer: Int, val choices: List<Int>, val mode: String)

private fun nextSpeedProblem(mode: String): SpeedProblem {
    val activeMode = if (mode == "Mix") listOf("Squares", "Tables", "Percent", "BODMAS").random() else mode
    val (expr, ans) = when (activeMode) {
        "Squares" -> {
            val n = Random.nextInt(11, 32)
            "$n² = ?" to (n * n)
        }
        "Tables" -> {
            val a = Random.nextInt(12, 24)
            val b = Random.nextInt(6, 13)
            "$a × $b = ?" to (a * b)
        }
        "Percent" -> {
            val pcts = listOf(10, 15, 20, 25, 30, 40, 50, 75)
            val p = pcts.random()
            val base = Random.nextInt(2, 20) * 20
            "$p% of $base = ?" to ((p * base) / 100)
        }
        else -> {
            val a = Random.nextInt(6, 18)
            val b = Random.nextInt(3, 12)
            val c = Random.nextInt(4, 25)
            "($a × $b) + $c = ?" to (a * b + c)
        }
    }
    val distractors = mutableSetOf<Int>()
    while (distractors.size < 3) {
        val delta = listOf(-20, -12, -10, -4, -2, 2, 4, 10, 12, 20).random()
        val candidate = (ans + delta).coerceAtLeast(1)
        if (candidate != ans) distractors.add(candidate)
    }
    val options = (distractors + ans).shuffled()
    return SpeedProblem(expr, ans, options, activeMode)
}

@Composable
fun SpeedMathScreen(
    onBack: () -> Unit,
    onSaveDrillXp: (correctCount: Int) -> Unit
) {
    BackHandler(onBack = onBack)

    var mode by remember { mutableStateOf("Mix") }
    var problem by remember { mutableStateOf(nextSpeedProblem("Mix")) }
    var solved by remember { mutableIntStateOf(0) }
    var correct by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SimpleSubTopBar("Speed Math Trainer", "Build SSC CGL / RRB / IBPS calculation speed", onBack)
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().widthIn(max = 600.dp).align(Alignment.CenterHorizontally).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Mix", "Squares", "Tables", "Percent", "BODMAS").forEach { m ->
                    FilterChip(
                        selected = mode == m,
                        onClick = {
                            mode = m
                            problem = nextSpeedProblem(m)
                            feedback = null
                        },
                        label = { Text(m) }
                    )
                }
            }

            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    MiniStat("Solved", "$solved")
                    MiniStat("Correct", "$correct")
                    MiniStat("Streak", "${streak}🔥")
                }
            }

            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 36.dp, horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetaBadge(problem.mode, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                    Text(
                        text = problem.expression,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    feedback?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (it.startsWith("Correct")) EmeraldMastery else CrimsonWeak
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                problem.choices.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { choice ->
                            Button(
                                onClick = {
                                    solved += 1
                                    if (choice == problem.answer) {
                                        correct += 1
                                        streak += 1
                                        feedback = "Correct! (${problem.answer})"
                                    } else {
                                        streak = 0
                                        feedback = "Missed — answer was ${problem.answer}"
                                    }
                                    problem = nextSpeedProblem(mode)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(58.dp).testTag("speed_opt_$choice")
                            ) {
                                Text("$choice", style = MaterialTheme.typography.titleLarge)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            OutlinedButton(
                onClick = {
                    if (correct > 0) onSaveDrillXp(correct)
                    solved = 0
                    correct = 0
                    streak = 0
                    feedback = null
                },
                enabled = correct > 0,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Rounded.Speed, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Claim XP ($correct correct)")
            }
        }
    }
}

// Feature #4: Pomodoro Focus Study Timer
@Composable
fun FocusTimerScreen(
    focusMinutesToday: Long,
    onBack: () -> Unit,
    onSessionComplete: (minutes: Int) -> Unit
) {
    BackHandler(onBack = onBack)

    var presetMinutes by remember { mutableIntStateOf(25) }
    var remainingSec by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(running, presetMinutes) {
        while (running && remainingSec > 0) {
            delay(1000L)
            remainingSec -= 1
        }
        if (running && remainingSec == 0) {
            running = false
            onSessionComplete(presetMinutes)
            remainingSec = presetMinutes * 60
        }
    }

    val progress = 1f - (remainingSec.toFloat() / (presetMinutes * 60).coerceAtLeast(1).toFloat())
    val mins = remainingSec / 60
    val secs = remainingSec % 60
    val activeColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SimpleSubTopBar("Pomodoro Focus Timer", "Deep work timer synced to daily goal", onBack)
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().widthIn(max = 600.dp).align(Alignment.CenterHorizontally).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(25 to "25m Focus", 50 to "50m Deep", 60 to "60m Mock").forEach { (m, label) ->
                    FilterChip(
                        selected = presetMinutes == m,
                        onClick = {
                            running = false
                            presetMinutes = m
                            remainingSec = m * 60
                        },
                        label = { Text(label) }
                    )
                }
            }

            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(240.dp)) {
                Canvas(modifier = Modifier.size(240.dp)) {
                    val stroke = 16.dp.toPx()
                    val inset = stroke / 2f
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(trackColor, -90f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
                    drawArc(activeColor, -90f, progress * 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "%02d:%02d".format(mins, secs),
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (running) "Stay focused" else "Ready to begin",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Today's Focus Logged", style = MaterialTheme.typography.titleSmall)
                    Text("$focusMinutesToday min", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldMastery)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = {
                            running = false
                            remainingSec = presetMinutes * 60
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(52.dp)
                    ) {
                        Icon(Icons.Rounded.Replay, contentDescription = "Reset")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset")
                    }
                    Button(
                        onClick = { running = !running },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.4f).height(52.dp).testTag("focus_timer_toggle")
                    ) {
                        Icon(if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (running) "Pause" else "Start Focus")
                    }
                }
                Button(
                    onClick = {
                        running = false
                        val elapsed = ((presetMinutes * 60 - remainingSec) / 60).coerceAtLeast(5)
                        onSessionComplete(elapsed)
                        remainingSec = presetMinutes * 60
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldMastery, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Log Completed Session Now")
                }
            }
        }
    }
}

@Composable
internal fun SimpleSubTopBar(title: String, subtitle: String, onBack: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
