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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.LEARNING_MEDIUMS
import com.example.data.REMINDER_SLOTS
import com.example.data.TARGET_EXAMS
import com.example.data.UserProfile
import kotlin.math.roundToInt

@Composable
fun EditProfileScreen(
    profile: UserProfile?,
    onBack: () -> Unit,
    onSave: (
        displayName: String,
        targetExam: String,
        dailyHours: Int,
        examDateLabel: String,
        city: String,
        education: String,
        medium: String,
        bio: String,
        negativeMarkingEnabled: Boolean,
        reminderSlot: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var displayName by remember(profile?.id) { mutableStateOf(profile?.displayName ?: "Aspirant") }
    var targetExam by remember(profile?.id) { mutableStateOf(profile?.targetExam ?: "UPSC CSE") }
    var dailyHours by remember(profile?.id) { mutableFloatStateOf((profile?.dailyHours ?: 5L).toFloat().coerceIn(1f, 12f)) }
    var examDateLabel by remember(profile?.id) { mutableStateOf(profile?.examDateLabel ?: "2027 Exam Cycle") }
    var city by remember(profile?.id) { mutableStateOf(profile?.city.orEmpty()) }
    var education by remember(profile?.id) { mutableStateOf(profile?.education.orEmpty()) }
    var medium by remember(profile?.id) { mutableStateOf(profile?.medium ?: "English") }
    var bio by remember(profile?.id) { mutableStateOf(profile?.bio.orEmpty()) }
    var negativeMarking by remember(profile?.id) { mutableStateOf(profile?.negativeMarkingEnabled == true) }
    var reminderSlot by remember(profile?.id) { mutableStateOf(profile?.reminderSlot ?: "Morning") }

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
                    modifier = Modifier.testTag("edit_profile_back")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to account")
                }
                Text(
                    text = "Edit Profile & Details",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text("Full Name / Display Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_profile_name_input")
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Target Exam", style = MaterialTheme.typography.titleSmall)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TARGET_EXAMS.forEach { exam ->
                                FilterChip(
                                    selected = targetExam == exam,
                                    onClick = { targetExam = exam },
                                    label = { Text(exam) }
                                )
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Daily Study Hours", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${dailyHours.roundToInt()} hrs/day",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Slider(
                            value = dailyHours,
                            onValueChange = { dailyHours = it },
                            valueRange = 1f..12f,
                            steps = 10
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = examDateLabel,
                        onValueChange = { examDateLabel = it },
                        label = { Text("Target Exam Cycle / Date") },
                        placeholder = { Text("e.g., 2027 Prelims, CGL Tier-1") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text("City / State") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = education,
                            onValueChange = { education = it },
                            label = { Text("Qualification") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Study Medium", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LEARNING_MEDIUMS.forEach { m ->
                                FilterChip(
                                    selected = medium == m,
                                    onClick = { medium = m },
                                    label = { Text(m) }
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        label = { Text("Study Goal / Bio") },
                        placeholder = { Text("e.g., Targeting Rank <100 with consistent PYQ revision") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Preferred Study Reminder Slot", style = MaterialTheme.typography.titleSmall)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            REMINDER_SLOTS.forEach { slot ->
                                FilterChip(
                                    selected = reminderSlot == slot,
                                    onClick = { reminderSlot = slot },
                                    label = { Text(slot) }
                                )
                            }
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text("Enable Negative Marking", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Applies realistic penalties on timed mocks",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = negativeMarking,
                                onCheckedChange = { negativeMarking = it }
                            )
                        }
                    }
                }

                item {
                    Button(
                        onClick = {
                            onSave(
                                displayName,
                                targetExam,
                                dailyHours.roundToInt(),
                                examDateLabel,
                                city,
                                education,
                                medium,
                                bio,
                                negativeMarking,
                                reminderSlot
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("edit_profile_save_button")
                    ) {
                        Text("Save Account Details")
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}
