package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AnalyticsCalculator
import com.example.data.AnalyticsSnapshot
import com.example.data.QuizAttempt
import com.example.ui.components.AccuracyRingCanvas
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetaBadge
import com.example.ui.components.ScoreTrendLineChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpeedAccuracyScatterChart
import com.example.ui.components.SpeedDistributionChart
import com.example.ui.components.SubjectAccuracySpeedBars
import com.example.ui.theme.AmberProgress
import com.example.ui.theme.CrimsonWeak
import com.example.ui.theme.CrimsonWeakContainer
import com.example.ui.theme.EmeraldMastery
import com.example.ui.theme.EmeraldMasteryContainer

@Composable
fun AnalyticsScreen(
    analytics: AnalyticsSnapshot,
    recentAttempts: List<QuizAttempt>,
    onStartFirstQuiz: () -> Unit,
    onDrillWeakTopic: (subject: String, topic: String) -> Unit,
    onOpenPlanTab: () -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    val availableExams = remember(recentAttempts) {
        listOf("All") + recentAttempts.map { it.exam }.filter { it.isNotBlank() }.distinct().sorted()
    }
    var selectedExam by remember { mutableStateOf("All") }
    val activeExam = if (selectedExam in availableExams) selectedExam else "All"

    val scopedAnalytics = remember(recentAttempts, activeExam, analytics) {
        if (recentAttempts.isEmpty()) analytics
        else AnalyticsCalculator.compute(recentAttempts, activeExam)
    }
    val scopedAttempts = remember(recentAttempts, activeExam) {
        if (activeExam == "All") recentAttempts
        else recentAttempts.filter { it.exam.equals(activeExam, ignoreCase = true) }
    }

    // Chart mode controls
    var trendGrouping by remember { mutableIntStateOf(0) } // 0 = By Session, 1 = By Day
    var showNetScore by remember { mutableStateOf(false) }
    var subjectViewMode by remember { mutableIntStateOf(0) } // 0 = Accuracy, 1 = Speed, 2 = Matrix

    val activeTrendPoints = if (trendGrouping == 0) {
        scopedAnalytics.sessionTrends
    } else {
        scopedAnalytics.dailyTrends
    }

    val bestPaceBucket = remember(scopedAnalytics.speedBuckets) {
        scopedAnalytics.speedBuckets.filter { it.count > 0 }.maxByOrNull { it.accuracy }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("analytics_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Performance Analytics",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Subject accuracy, pace metrics & mock score trends",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Exam Scope Filter Chips
            if (availableExams.size > 1) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableExams.forEach { exam ->
                            FilterChip(
                                selected = activeExam == exam,
                                onClick = { selectedExam = exam },
                                label = { Text(exam) },
                                modifier = Modifier.testTag("analytics_exam_filter_${exam.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }
            }

            if (scopedAnalytics.totalAttempts == 0) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Insights,
                        title = "Unlock your exam analytics",
                        subtitle = "Solve a 30-year PYQ sprint, Real Exam Hall test, or AI news quiz to reveal subject accuracy charts, speed distribution, and historical score trends.",
                        actionLabel = "Start First PYQ Sprint",
                        onAction = onStartFirstQuiz
                    )
                }
            } else {
                // Hero Readiness & Momentum Card
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                AccuracyRingCanvas(
                                    accuracy = scopedAnalytics.accuracy,
                                    sizeDp = 104.dp,
                                    strokeDp = 11.dp,
                                    activeColor = when {
                                        scopedAnalytics.accuracy >= 0.75f -> EmeraldMastery
                                        scopedAnalytics.accuracy >= 0.50f -> AmberProgress
                                        else -> CrimsonWeak
                                    },
                                    label = "Accuracy"
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        MiniKpiCell(
                                            label = "Solved",
                                            value = "${scopedAnalytics.totalCorrect}/${scopedAnalytics.totalAttempts}",
                                            modifier = Modifier.weight(1f)
                                        )
                                        MiniKpiCell(
                                            label = "Best Score",
                                            value = "${scopedAnalytics.bestSessionPct}%",
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        MiniKpiCell(
                                            label = "Avg Pace",
                                            value = "${scopedAnalytics.avgTimeSec}s/q",
                                            accent = if (scopedAnalytics.avgTimeSec <= scopedAnalytics.targetPaceSec) EmeraldMastery else AmberProgress,
                                            modifier = Modifier.weight(1f)
                                        )
                                        val delta = scopedAnalytics.scoreDeltaPct
                                        MiniKpiCell(
                                            label = "Trend",
                                            value = if (delta >= 0) "+$delta%" else "$delta%",
                                            accent = when {
                                                delta > 0 -> EmeraldMastery
                                                delta < 0 -> CrimsonWeak
                                                else -> MaterialTheme.colorScheme.onSurface
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                            // Momentum callout
                            val delta = scopedAnalytics.scoreDeltaPct
                            val (bannerBg, bannerFg, trendIcon, trendMsg) = when {
                                delta > 0 -> Quad(
                                    EmeraldMasteryContainer,
                                    Color(0xFF064E3B),
                                    Icons.AutoMirrored.Rounded.TrendingUp,
                                    "Upward momentum (+$delta%) across recent sessions. Keep matching the ${scopedAnalytics.targetPaceSec}s/q target pace."
                                )
                                delta < 0 -> Quad(
                                    CrimsonWeakContainer,
                                    CrimsonWeak,
                                    Icons.AutoMirrored.Rounded.TrendingDown,
                                    "Recent scores dipped $delta%. Review Weak Topics below before your next timed mock."
                                )
                                else -> Quad(
                                    MaterialTheme.colorScheme.surfaceContainerLow,
                                    MaterialTheme.colorScheme.onSurfaceVariant,
                                    Icons.Rounded.Timer,
                                    "Steady baseline • ${scopedAnalytics.aiNewsAttempts} Live News AI questions solved • Target pace: ${scopedAnalytics.targetPaceSec}s/q."
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = bannerBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(trendIcon, contentDescription = null, tint = bannerFg, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = trendMsg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = bannerFg
                                    )
                                }
                            }
                        }
                    }
                }

                // Historical Mock Test Score Trend Chart Card
                if (activeTrendPoints.isNotEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                SectionHeader(
                                    title = "Score Trends",
                                    subtitle = "Tap any point to inspect session score & pace"
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1f)) {
                                        val opts = listOf("Sessions", "Daily")
                                        opts.forEachIndexed { idx, label ->
                                            SegmentedButton(
                                                selected = trendGrouping == idx,
                                                onClick = { trendGrouping = idx },
                                                shape = SegmentedButtonDefaults.itemShape(idx, opts.size),
                                                modifier = Modifier.testTag("trend_group_$idx")
                                            ) {
                                                Text(label, maxLines = 1)
                                            }
                                        }
                                    }
                                    FilterChip(
                                        selected = showNetScore,
                                        onClick = { showNetScore = !showNetScore },
                                        label = { Text("Net (−ve)") },
                                        modifier = Modifier.testTag("trend_net_toggle")
                                    )
                                }
                                ScoreTrendLineChart(
                                    points = activeTrendPoints,
                                    showNetScore = showNetScore
                                )
                            }
                        }
                    }
                }

                // Subject-Wise Accuracy, Speed & 4-Quadrant Matrix Card
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SectionHeader(
                                title = "Subject Breakdown",
                                subtitle = "Accuracy, pace & speed-vs-accuracy matrix"
                            )
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                val views = listOf("Accuracy", "Speed", "Matrix")
                                views.forEachIndexed { idx, label ->
                                    SegmentedButton(
                                        selected = subjectViewMode == idx,
                                        onClick = { subjectViewMode = idx },
                                        shape = SegmentedButtonDefaults.itemShape(idx, views.size),
                                        modifier = Modifier.testTag("subject_chart_mode_$idx")
                                    ) {
                                        Text(label, maxLines = 1)
                                    }
                                }
                            }
                            when (subjectViewMode) {
                                0 -> SubjectAccuracySpeedBars(
                                    stats = scopedAnalytics.subjectStats,
                                    showSpeedMode = false,
                                    targetPaceSec = scopedAnalytics.targetPaceSec
                                )
                                1 -> SubjectAccuracySpeedBars(
                                    stats = scopedAnalytics.subjectStats,
                                    showSpeedMode = true,
                                    targetPaceSec = scopedAnalytics.targetPaceSec
                                )
                                else -> SpeedAccuracyScatterChart(
                                    stats = scopedAnalytics.subjectStats,
                                    targetPaceSec = scopedAnalytics.targetPaceSec
                                )
                            }
                        }
                    }
                }

                // Speed Metrics & Pace Distribution Card
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Column {
                                    Text("Speed Metrics & Pace Distribution", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "Volume and accuracy % by time taken per question",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MiniKpiCell("Fastest", "${scopedAnalytics.fastestTimeSec}s", EmeraldMastery, Modifier.weight(1f))
                                MiniKpiCell("Median", "${scopedAnalytics.medianTimeSec}s", modifier = Modifier.weight(1f))
                                MiniKpiCell("Average", "${scopedAnalytics.avgTimeSec}s", modifier = Modifier.weight(1f))
                                MiniKpiCell("Slowest", "${scopedAnalytics.slowestTimeSec}s", AmberProgress, Modifier.weight(1f))
                            }
                            SpeedDistributionChart(buckets = scopedAnalytics.speedBuckets)
                            if (bestPaceBucket != null) {
                                Text(
                                    text = "Insight: Your accuracy peaks in the ${bestPaceBucket.label} (${bestPaceBucket.rangeHint}) zone at ${(bestPaceBucket.accuracy * 100).toInt()}% across ${bestPaceBucket.count} question(s).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // 30-Year Era Breakdown
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = "Era-Wise Accuracy",
                            subtitle = "How you perform across 3 decades + live news"
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            scopedAnalytics.eraStats.take(2).forEach { era ->
                                EraStatTile(
                                    label = era.eraLabel,
                                    attempts = era.attempts,
                                    accuracy = era.accuracy,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            scopedAnalytics.eraStats.drop(2).forEach { era ->
                                EraStatTile(
                                    label = era.eraLabel,
                                    attempts = era.attempts,
                                    accuracy = era.accuracy,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Weak Topics Rescue
                if (scopedAnalytics.weakTopics.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Weak Topics Rescue",
                            subtitle = "Topics below 75% accuracy — drill now",
                            actionLabel = "AI Plan",
                            onActionClick = onOpenPlanTab
                        )
                    }
                    items(scopedAnalytics.weakTopics, key = { "${it.subject}_${it.topic}" }) { topic ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = CrimsonWeak,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = topic.topic,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${topic.subject} • ${(topic.accuracy * 100).toInt()}% (${topic.correct}/${topic.attempts}) • ${topic.avgTimeSec}s/q",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Button(
                                    onClick = { onDrillWeakTopic(topic.subject, topic.topic) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("Drill")
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = "Strong balance! No topics are below 75% accuracy yet. Keep pushing speed in the Real Exam Hall simulator.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }

                // Recent Activity Log
                item {
                    SectionHeader(
                        title = "Recent Attempts",
                        subtitle = "Last ${scopedAttempts.take(8).size} synced responses"
                    )
                }
                items(scopedAttempts.take(8), key = { it.id.ifBlank { "${it.questionId}_${it.createdAt?.nanoseconds}" } }) { att ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (att.correct) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                contentDescription = if (att.correct) "Correct" else "Incorrect",
                                tint = if (att.correct) EmeraldMastery else CrimsonWeak,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = att.topic,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${att.exam} ${att.year} • ${att.subject} • ${att.timeSpentSec}s",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (att.source == "AI_NEWS") {
                                MetaBadge(
                                    text = "AI NEWS",
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            } else if (!att.correct) {
                                MetaBadge(
                                    text = "REVIEW",
                                    containerColor = CrimsonWeakContainer,
                                    contentColor = CrimsonWeak
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun MiniKpiCell(
    label: String,
    value: String,
    accent: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun EraStatTile(
    label: String,
    attempts: Int,
    accuracy: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (attempts == 0) "—" else "${(accuracy * 100).toInt()}%",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$attempts solved",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
