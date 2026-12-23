package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Rule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ExamQuestion
import com.example.data.OfficialExamPortal
import com.example.data.OfficialExamPortals
import com.example.data.PyqArchiveData
import com.example.ui.components.MetaBadge
import com.example.ui.theme.CrimsonWeak
import com.example.ui.theme.EmeraldMastery
import com.example.ui.theme.MidnightInk
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SaffronGoldBright

@Composable
fun RealExamSimulatorScreen(
    initialPortalId: String? = null,
    onBack: () -> Unit,
    onStartRealExam: (OfficialExamPortal, List<ExamQuestion>, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val simulatorPortals = remember {
        OfficialExamPortals.allPortals.filter { it.category != "Govt Portal" }
    }
    var selectedPortal by remember(initialPortalId) {
        mutableStateOf(
            if (initialPortalId != null) simulatorPortals.firstOrNull { it.id == initialPortalId }
            else null
        )
    }
    var useFullOfficialTimer by remember { mutableStateOf(true) }
    var agreedToInstructions by remember { mutableStateOf(false) }

    BackHandler {
        if (selectedPortal != null) {
            selectedPortal = null
            agreedToInstructions = false
        } else {
            onBack()
        }
    }

    val activePortal = selectedPortal
    if (activePortal != null) {
        val matchingQuestions = remember(activePortal) {
            val matchKey = when {
                activePortal.id.contains("upsc") -> "UPSC"
                activePortal.id.contains("ssc_cgl") -> "SSC CGL"
                activePortal.id.contains("ssc_chsl") -> "SSC CHSL"
                activePortal.id.contains("rrb_ntpc") -> "RRB NTPC"
                activePortal.id.contains("rrb_group") -> "RRB Group D"
                activePortal.id.contains("ibps") || activePortal.id.contains("sbi") -> "IBPS PO"
                else -> ""
            }
            val direct = if (matchKey.isNotBlank()) {
                PyqArchiveData.allQuestions.filter { it.exam.contains(matchKey, ignoreCase = true) }
            } else emptyList()
            val fill = PyqArchiveData.allQuestions.filterNot { it in direct }.shuffled()
            (direct.shuffled() + fill).take(minOf(30, PyqArchiveData.allQuestions.size))
        }

        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            selectedPortal = null
                            agreedToInstructions = false
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to exam list",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "EXAM HALL INSTRUCTIONS",
                            style = MaterialTheme.typography.labelSmall,
                            color = SaffronGoldBright
                        )
                        Text(
                            text = activePortal.name.substringBefore(" ("),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Official Spec Summary
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Official Exam Pattern",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            SpecBadge("Duration", "${activePortal.officialDurationMin} min")
                            SpecBadge("Correct", "+%.2f".format(activePortal.positiveMarks))
                            SpecBadge("Wrong", "−%.2f".format(activePortal.negativeMarks))
                            SpecBadge("Questions", "${matchingQuestions.size} PYQs")
                        }
                        Text(
                            text = "Sections covered: ${activePortal.sectionsLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Timer Mode Toggle
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Select Clock Mode",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = useFullOfficialTimer,
                                onClick = { useFullOfficialTimer = true },
                                label = { Text("Official ${activePortal.officialDurationMin}m Hall") },
                                modifier = Modifier.testTag("exam_hall_full_timer")
                            )
                            FilterChip(
                                selected = !useFullOfficialTimer,
                                onClick = { useFullOfficialTimer = false },
                                label = { Text("Sprint (${matchingQuestions.size}m)") },
                                modifier = Modifier.testTag("exam_hall_sprint_timer")
                            )
                        }
                        Text(
                            text = if (useFullOfficialTimer) {
                                "Runs the exact ${activePortal.officialDurationMin}-minute countdown used in the real ${activePortal.name.substringBefore(" (")} exam hall."
                            } else {
                                "Scaled 1-minute-per-question sprint with the exact same marking scheme (+%.2f / −%.2f).".format(activePortal.positiveMarks, activePortal.negativeMarks)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // General Instructions (TCS iON / UPSC style)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Rule, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Read Instructions Carefully",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        InstructionLine("1. The countdown clock starts immediately after you tap Start Exam. The paper auto-submits when time reaches 0:00.")
                        InstructionLine("2. Answers and explanations remain hidden until final submission — just like a real CBT / OMR examination hall.")
                        InstructionLine("3. Marking scheme: +%.2f marks for every correct response and −%.2f penalty for every wrong response. Unattempted questions carry 0 marks.".format(activePortal.positiveMarks, activePortal.negativeMarks))
                        InstructionLine("4. Use the Flag icon on any question to Mark for Review and revisit it quickly via the top question palette.")
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Text(
                            text = "Question Palette Legend",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PaletteLegendItem(MaterialTheme.colorScheme.secondaryContainer, "Answered")
                            PaletteLegendItem(SaffronContainer, "Marked")
                            PaletteLegendItem(MaterialTheme.colorScheme.surfaceContainerHigh, "Not Visited")
                        }
                    }
                }

                // Warning Strip
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Sit in a quiet space. Avoid switching apps during the mock to build real exam stamina.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            // Bottom Declaration + Start Button
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { agreedToInstructions = !agreedToInstructions },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = agreedToInstructions,
                            onCheckedChange = { agreedToInstructions = it },
                            modifier = Modifier.testTag("exam_hall_agree_checkbox")
                        )
                        Text(
                            text = "I have read and understood all instructions and am ready to begin.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = {
                            onStartRealExam(activePortal, matchingQuestions, useFullOfficialTimer)
                        },
                        enabled = agreedToInstructions && matchingQuestions.isNotEmpty(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldMastery,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("exam_hall_start_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (useFullOfficialTimer) {
                                "Begin ${activePortal.officialDurationMin}-Min Exam Hall"
                            } else {
                                "Begin ${matchingQuestions.size}-Min Sprint Exam"
                            }
                        )
                    }
                }
            }
        }
        return
    }

    // Exam Selector List View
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
                    modifier = Modifier.testTag("simulator_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("Real Exam Hall Simulator", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Official timings, negative marking & CBT instruction flow",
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Assignment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "Choose your exam below to enter a real CBT-style hall with exact official duration, marking penalty, palette counters & hidden answers until submission.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                items(simulatorPortals, key = { it.id }) { portal ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedPortal = portal
                                agreedToInstructions = false
                            }
                            .testTag("sim_card_${portal.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = portal.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = portal.conductingBody,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                MetaBadge(
                                    text = "${portal.officialDurationMin} MIN",
                                    containerColor = SaffronGoldBright,
                                    contentColor = MidnightInk
                                )
                            }
                            Text(
                                text = portal.examTimingLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = portal.sectionsLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp), tint = EmeraldMastery)
                                    Text(
                                        text = "+%.2f / −%.2f marking".format(portal.positiveMarks, portal.negativeMarks),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldMastery
                                    )
                                }
                                Button(
                                    onClick = {
                                        selectedPortal = portal
                                        agreedToInstructions = false
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Enter Hall")
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun SpecBadge(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun InstructionLine(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun PaletteLegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
