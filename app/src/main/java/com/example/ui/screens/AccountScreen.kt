package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.REMINDER_SLOTS
import com.example.data.UserProfile
import com.example.ui.components.MetaBadge
import com.example.ui.theme.EmeraldMastery
import com.example.ui.theme.EmeraldMasteryContainer
import com.example.ui.theme.MidnightInk
import com.example.ui.theme.SaffronGoldBright

@Composable
fun AccountScreen(
    profile: UserProfile?,
    userEmail: String?,
    userUid: String,
    isEmailVerified: Boolean,
    enrolledCoursesCount: Int,
    savedBankCount: Int,
    notesCount: Int,
    onEditProfile: () -> Unit,
    onOpenToolkit: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenRealExamHall: () -> Unit,
    onOpenMentorChat: () -> Unit = {},
    onOpenVoiceMentor: () -> Unit = {},
    onOpenVisualStudio: () -> Unit = {},
    onOpenCourses: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenStudyPlan: () -> Unit,
    onOpenFlashcards: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenSavedBank: () -> Unit,
    onToggleNegativeMarking: (Boolean) -> Unit,
    onSelectReminderSlot: (String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayName = profile?.displayName?.ifBlank { "Aspirant" } ?: "Aspirant"
    val initials = displayName.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "SP" }
    val shortUid = userUid.take(8).uppercase()

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Account & Profile",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Profile Header Card (Udemy-style identity + Google account details)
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
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = userEmail ?: "Google Account Connected",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isEmailVerified) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = EmeraldMasteryContainer
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.VerifiedUser,
                                                    contentDescription = "Verified",
                                                    tint = EmeraldMastery,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = "Verified",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = EmeraldMastery
                                                )
                                            }
                                        }
                                    }
                                    MetaBadge(
                                        text = "ID $shortUid",
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (!profile?.bio.isNullOrBlank()) {
                            Text(
                                text = profile?.bio.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Metadata chips row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetaBadge(
                                text = profile?.targetExam ?: "UPSC CSE",
                                containerColor = SaffronGoldBright,
                                contentColor = MidnightInk
                            )
                            MetaBadge(
                                text = profile?.examDateLabel ?: "2027 Cycle",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            if (!profile?.city.isNullOrBlank()) {
                                InfoChipBadge(Icons.Rounded.LocationOn, profile?.city.orEmpty())
                            }
                            if (!profile?.education.isNullOrBlank()) {
                                InfoChipBadge(Icons.Rounded.School, profile?.education.orEmpty())
                            }
                            InfoChipBadge(Icons.Rounded.Translate, profile?.medium ?: "English")
                        }

                        // 4-Stat Strip
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                AccountStatItem("XP", "${profile?.totalXp ?: 0}")
                                AccountStatItem("Streak", "${profile?.streakDays ?: 1}d")
                                AccountStatItem("Courses", "$enrolledCoursesCount")
                                AccountStatItem("Saved", "$savedBankCount")
                            }
                        }

                        OutlinedButton(
                            onClick = onEditProfile,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("account_edit_profile_button")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit Profile & Exam Details")
                        }
                    }
                }
            }

            // Section 1: Learning Menu (Udemy-style)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "MY LEARNING",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            AccountMenuRow(
                                icon = Icons.Rounded.Campaign,
                                title = "Official Alerts & Direct Apply",
                                subtitle = "Live govt portals, eligibility checker & status tracker",
                                onClick = onOpenNotifications,
                                testTag = "account_menu_notifications"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            AccountMenuRow(
                                icon = Icons.Rounded.Assignment,
                                title = "Real Exam Hall Simulator",
                                subtitle = "Official exam timings & negative marking CBT mode",
                                onClick = onOpenRealExamHall,
                                testTag = "account_menu_exam_hall"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            AccountMenuRow(
                                icon = Icons.Rounded.AutoAwesome,
                                title = "AI Mentor Chat & Web Search",
                                subtitle = "Personas, deep reasoning & Google Search citations",
                                onClick = onOpenMentorChat,
                                testTag = "account_menu_mentor_chat"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            AccountMenuRow(
                                icon = Icons.Rounded.GraphicEq,
                                title = "Live Voice Mentor",
                                subtitle = "Real-time spoken mock interview & polity drills",
                                onClick = onOpenVoiceMentor,
                                testTag = "account_menu_voice_mentor"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            AccountMenuRow(
                                icon = Icons.Rounded.Image,
                                title = "AI Visual Studio",
                                subtitle = "Generate study diagrams & infographics",
                                onClick = onOpenVisualStudio,
                                testTag = "account_menu_visual_studio"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            AccountMenuRow(
                                icon = Icons.Rounded.GridView,
                                title = "Exam Clearing Toolkit (15 Tools)",
                                subtitle = "Syllabus, mistakes, speed math, timer, AI labs & cutoff",
                                onClick = onOpenToolkit,
                                testTag = "account_menu_toolkit"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            AccountMenuRow(
                                icon = Icons.Rounded.AutoStories,
                                title = "My Courses",
                                subtitle = "$enrolledCoursesCount enrolled exam tracks",
                                onClick = onOpenCourses,
                                testTag = "account_menu_courses"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            AccountMenuRow(
                                icon = Icons.Rounded.Insights,
                                title = "Performance Analytics",
                                subtitle = "Subject accuracy, era charts & weak topics",
                                onClick = onOpenAnalytics,
                                testTag = "account_menu_analytics"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            AccountMenuRow(
                                icon = Icons.Rounded.CalendarMonth,
                                title = "AI 7-Day Study Plan",
                                subtitle = "${profile?.dailyHours ?: 5} hrs/day personalized roadmap",
                                onClick = onOpenStudyPlan,
                                testTag = "account_menu_plan"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            AccountMenuRow(
                                icon = Icons.Rounded.Style,
                                title = "Flashcards Review",
                                subtitle = "Active recall deck from saved bank & lessons",
                                onClick = onOpenFlashcards,
                                testTag = "account_menu_flashcards"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            AccountMenuRow(
                                icon = Icons.Rounded.EditNote,
                                title = "Personal Revision Notes",
                                subtitle = "$notesCount synced notes with AI polish",
                                onClick = onOpenNotes,
                                testTag = "account_menu_notes"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            AccountMenuRow(
                                icon = Icons.Rounded.Bookmark,
                                title = "Saved Answer Bank",
                                subtitle = "$savedBankCount bookmarked PYQs & live news MCQs",
                                onClick = onOpenSavedBank,
                                testTag = "account_menu_saved"
                            )
                        }
                    }
                }
            }

            // Section 2: Exam & App Settings
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "EXAM & STUDY SETTINGS",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                    Text(
                                        text = "Negative Marking Mode",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Score timed mocks with authentic penalties (+2 / −0.50 SSC & RRB, −0.66 UPSC)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = profile?.negativeMarkingEnabled == true,
                                    onCheckedChange = onToggleNegativeMarking,
                                    modifier = Modifier.testTag("account_negative_marking_switch")
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsActive,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Preferred Study Slot",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val activeSlot = profile?.reminderSlot ?: "Morning"
                                    REMINDER_SLOTS.forEach { slot ->
                                        FilterChip(
                                            selected = activeSlot == slot,
                                            onClick = { onSelectReminderSlot(slot) },
                                            label = { Text(slot) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section 3: Sign out
            item {
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("account_sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign out of Google Account")
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun InfoChipBadge(icon: ImageVector, label: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(13.dp)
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
private fun AccountStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AccountMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = "Open",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
