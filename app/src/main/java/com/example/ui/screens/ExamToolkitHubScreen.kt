package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ExamToolkitData
import com.example.data.QuizAttempt
import com.example.ui.components.MetaBadge
import com.example.ui.theme.EmeraldMastery
import com.example.ui.theme.MidnightInk
import com.example.ui.theme.SaffronGoldBright
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class ExamToolRoute {
    OFFICIAL_NOTIFICATIONS,
    REAL_EXAM_HALL,
    AI_MENTOR_CHAT,
    LIVE_VOICE_MENTOR,
    AI_VISUAL_STUDIO,
    SYLLABUS_TRACKER,
    COUNTDOWN_CUTOFF,
    MISTAKE_VAULT,
    FOCUS_TIMER,
    CHEAT_SHEETS,
    SPEED_MATH,
    MOCK_BUILDER,
    DAILY_DIGEST,
    MAINS_PRACTICE,
    DAILY_HABITS,
    MNEMONIC_LAB,
    FLASHCARDS,
    STUDY_NOTES,
    STUDY_PLAN,
    SAVED_REVISION
}

@Composable
fun ExamToolkitHubScreen(
    totalXp: Long,
    attempts: List<QuizAttempt>,
    mistakesCount: Int,
    focusMinutesToday: Long,
    habitsDoneCount: Int,
    onBack: () -> Unit,
    onSelectTool: (ExamToolRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val (currentTier, nextTier) = remember(totalXp) { ExamToolkitData.currentRank(totalXp) }
    val tierProgress = if (nextTier == null) {
        1f
    } else {
        val span = (nextTier.minXp - currentTier.minXp).coerceAtLeast(1L).toFloat()
        ((totalXp - currentTier.minXp).coerceAtLeast(0L).toFloat() / span).coerceIn(0f, 1f)
    }

    // Weekly consistency counts from real synced attempts
    val weeklyBars = remember(attempts) {
        val dayFmt = SimpleDateFormat("EEE", Locale.US)
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val countsByDay = attempts.mapNotNull { att ->
            att.createdAt?.toDate()?.let { keyFmt.format(it) }
        }.groupingBy { it }.eachCount()

        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -6)
        (0..6).map {
            val k = keyFmt.format(cal.time)
            val label = dayFmt.format(cal.time).take(1)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            label to (countsByDay[k] ?: 0)
        }
    }
    val maxDayCount = weeklyBars.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1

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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("toolkit_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("Exam Clearing Toolkit", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "15 power tools built for UPSC, SSC, RRB & Banking",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Rank Ladder + Weekly Consistency Heatmap Card (#13)
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Column {
                                        Text(
                                            text = currentTier.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = "$totalXp XP • ${nextTier?.let { "${it.minXp - totalXp} XP to ${it.title}" } ?: "Max rank reached"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                                MetaBadge(
                                    text = currentTier.badgeLabel,
                                    containerColor = SaffronGoldBright,
                                    contentColor = MidnightInk
                                )
                            }
                            LinearProgressIndicator(
                                progress = { tierProgress },
                                modifier = Modifier.fillMaxWidth().height(7.dp),
                                color = EmeraldMastery,
                                trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)
                            )
                            Text(
                                text = "7-Day Study Consistency",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                            val activeBarColor = EmeraldMastery
                            val emptyBarColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                weeklyBars.forEach { (label, count) ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Canvas(modifier = Modifier.size(width = 22.dp, height = 38.dp)) {
                                            val frac = if (count == 0) 0.14f else (count.toFloat() / maxDayCount).coerceIn(0.24f, 1f)
                                            val h = size.height * frac
                                            drawRoundRect(
                                                color = if (count > 0) activeBarColor else emptyBarColor,
                                                topLeft = Offset(0f, size.height - h),
                                                size = Size(size.width, h),
                                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                                            )
                                        }
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Category 0: Official Portals & Real Exam Hall
                item { ToolGroupTitle("OFFICIAL PORTALS & REAL EXAM HALL") }
                item {
                    ToolRowPair(
                        first = ToolSpec(Icons.Rounded.Campaign, "Apply & Alerts", "Direct links & live feeds", "tool_official_alerts") {
                            onSelectTool(ExamToolRoute.OFFICIAL_NOTIFICATIONS)
                        },
                        second = ToolSpec(Icons.Rounded.Assignment, "Real Exam Hall", "Official timings CBT", "tool_real_exam_hall") {
                            onSelectTool(ExamToolRoute.REAL_EXAM_HALL)
                        }
                    )
                }

                // Category 1: Practice & Speed
                item { ToolGroupTitle("PRACTICE & EXAM SPEED") }
                item {
                    ToolRowPair(
                        first = ToolSpec(Icons.Rounded.Tune, "Mock Builder", "Custom exam simulator", "tool_mock_builder") {
                            onSelectTool(ExamToolRoute.MOCK_BUILDER)
                        },
                        second = ToolSpec(Icons.Rounded.Speed, "Speed Math", "SSC & RRB mental drills", "tool_speed_math") {
                            onSelectTool(ExamToolRoute.SPEED_MATH)
                        }
                    )
                }
                item {
                    ToolRowPair(
                        first = ToolSpec(Icons.Rounded.ErrorOutline, "Mistake Vault", "$mistakesCount wrong to fix", "tool_mistake_vault") {
                            onSelectTool(ExamToolRoute.MISTAKE_VAULT)
                        },
                        second = ToolSpec(Icons.Rounded.Bookmark, "Quick Revision", "Unmastered Answer Bank", "tool_quick_revision") {
                            onSelectTool(ExamToolRoute.SAVED_REVISION)
                        }
                    )
                }

                // Category 2: AI Power Labs
                item { ToolGroupTitle("AI EXAM LABS") }
                item {
                    ToolRowPair(
                        first = ToolSpec(Icons.Rounded.AutoAwesome, "AI Mentor Chat", "Search-grounded Q&A", "tool_ai_mentor_chat") {
                            onSelectTool(ExamToolRoute.AI_MENTOR_CHAT)
                        },
                        second = ToolSpec(Icons.Rounded.GraphicEq, "Live Voice Tutor", "Spoken Gemini Live", "tool_live_voice_mentor") {
                            onSelectTool(ExamToolRoute.LIVE_VOICE_MENTOR)
                        }
                    )
                }
                item {
                    ToolRowPair(
                        first = ToolSpec(Icons.Rounded.Image, "Visual Studio", "Study diagram art", "tool_ai_visual_studio") {
                            onSelectTool(ExamToolRoute.AI_VISUAL_STUDIO)
                        },
                        second = ToolSpec(Icons.Rounded.Newspaper, "Daily Digest", "AI news one-liners", "tool_daily_digest") {
                            onSelectTool(ExamToolRoute.DAILY_DIGEST)
                        }
                    )
                }
                item {
                    ToolRowPair(
                        first = ToolSpec(Icons.Rounded.RateReview, "Mains Grader", "Write & get /10 score", "tool_mains_grader") {
                            onSelectTool(ExamToolRoute.MAINS_PRACTICE)
                        },
                        second = ToolSpec(Icons.Rounded.Lightbulb, "Mnemonic Lab", "AI memory tricks", "tool_mnemonic_lab") {
                            onSelectTool(ExamToolRoute.MNEMONIC_LAB)
                        }
                    )
                }
                item {
                    ToolCard(
                        spec = ToolSpec(Icons.Rounded.Psychology, "AI 7-Day Plan", "Adaptive study roadmap powered by your live analytics", "tool_study_plan") {
                            onSelectTool(ExamToolRoute.STUDY_PLAN)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Category 3: Planning & Tracking
                item { ToolGroupTitle("PLANNING, TRACKING & FOCUS") }
                item {
                    ToolRowPair(
                        first = ToolSpec(Icons.Rounded.Checklist, "Syllabus Tracker", "Topic checklist synced", "tool_syllabus_tracker") {
                            onSelectTool(ExamToolRoute.SYLLABUS_TRACKER)
                        },
                        second = ToolSpec(Icons.Rounded.Timer, "Focus Timer", "${focusMinutesToday}m logged today", "tool_focus_timer") {
                            onSelectTool(ExamToolRoute.FOCUS_TIMER)
                        }
                    )
                }
                item {
                    ToolRowPair(
                        first = ToolSpec(Icons.Rounded.CheckCircle, "Daily Habits", "$habitsDoneCount/5 goals done", "tool_daily_habits") {
                            onSelectTool(ExamToolRoute.DAILY_HABITS)
                        },
                        second = ToolSpec(Icons.Rounded.CalendarMonth, "Countdown & Cutoff", "Dates + score estimator", "tool_countdown_cutoff") {
                            onSelectTool(ExamToolRoute.COUNTDOWN_CUTOFF)
                        }
                    )
                }

                // Category 4: Reference & Active Recall
                item { ToolGroupTitle("CHEAT SHEETS & ACTIVE RECALL") }
                item {
                    ToolRowPair(
                        first = ToolSpec(Icons.Rounded.Functions, "Cheat Sheets", "Articles, Formulas, GK", "tool_cheat_sheets") {
                            onSelectTool(ExamToolRoute.CHEAT_SHEETS)
                        },
                        second = ToolSpec(Icons.Rounded.Style, "Flashcards", "Tap-to-flip recall deck", "tool_flashcards") {
                            onSelectTool(ExamToolRoute.FLASHCARDS)
                        }
                    )
                }
                item {
                    ToolRowPair(
                        first = ToolSpec(Icons.Rounded.EditNote, "Study Notes", "Cloud notes + AI polish", "tool_study_notes") {
                            onSelectTool(ExamToolRoute.STUDY_NOTES)
                        },
                        second = ToolSpec(Icons.Rounded.Bolt, "Rank Ladder", "${currentTier.badgeLabel} • $totalXp XP", "tool_rank_info") {
                            onSelectTool(ExamToolRoute.COUNTDOWN_CUTOFF)
                        }
                    )
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun ToolGroupTitle(label: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.secondary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
    )
}

private data class ToolSpec(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
private fun ToolRowPair(first: ToolSpec, second: ToolSpec) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ToolCard(first, Modifier.weight(1f))
        ToolCard(second, Modifier.weight(1f))
    }
}

@Composable
private fun ToolCard(spec: ToolSpec, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier
            .clickable(onClick = spec.onClick)
            .testTag(spec.testTag)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = spec.icon,
                    contentDescription = spec.title,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = spec.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = spec.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
