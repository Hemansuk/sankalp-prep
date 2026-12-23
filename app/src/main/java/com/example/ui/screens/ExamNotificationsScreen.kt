package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ExamApplicationTracker
import com.example.data.ExtractedNotification
import com.example.data.NewsArticle
import com.example.data.OfficialExamPortal
import com.example.data.OfficialExamPortals
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.MetaBadge
import com.example.ui.theme.CrimsonWeak
import com.example.ui.theme.EmeraldMastery
import com.example.ui.theme.EmeraldMasteryContainer
import com.example.ui.theme.MidnightInk
import com.example.ui.theme.SaffronGoldBright

private fun openExternalUrl(context: Context, rawUrl: String) {
    val cleanUrl = rawUrl.trim()
    val fullUrl = when {
        cleanUrl.startsWith("http://") || cleanUrl.startsWith("https://") -> cleanUrl
        cleanUrl.contains(".") && !cleanUrl.contains(" ") -> "https://$cleanUrl"
        else -> {
            Toast.makeText(context, "No valid official link available.", Toast.LENGTH_SHORT).show()
            return
        }
    }
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(fullUrl))
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, "Could not open browser for $fullUrl", Toast.LENGTH_SHORT).show()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamNotificationsScreen(
    profile: UserProfile?,
    applications: List<ExamApplicationTracker>,
    govtUpdatesState: UiState<List<NewsArticle>>,
    extractedNotificationState: UiState<ExtractedNotification>?,
    activeGovtArticle: NewsArticle?,
    eligibilityText: String?,
    isCheckingEligibility: Boolean,
    eligibilityError: String?,
    onBack: () -> Unit,
    onRefreshGovtUpdates: () -> Unit,
    onExtractNotification: (NewsArticle) -> Unit,
    onDismissExtracted: () -> Unit,
    onCheckEligibility: (OfficialExamPortal, String) -> Unit,
    onClearEligibility: () -> Unit,
    onSetApplicationStatus: (String, String, String) -> Unit,
    onRemoveApplication: (String) -> Unit,
    onOpenExamSimulator: (OfficialExamPortal) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var selectedSegment by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf("All") }
    var eligibilityPortal by remember { mutableStateOf<OfficialExamPortal?>(null) }
    var eligibilityInput by remember {
        mutableStateOf(
            buildString {
                val edu = profile?.education?.takeIf { it.isNotBlank() }
                if (edu != null) append("$edu, ")
                append("24 yrs, UR category")
            }
        )
    }

    val trackerMap = remember(applications) { applications.associateBy { it.id } }
    val filteredPortals = remember(selectedCategory) {
        if (selectedCategory == "All") OfficialExamPortals.allPortals
        else OfficialExamPortals.allPortals.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("notifications_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Official Alerts & Apply",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Direct govt links, eligibility & daily official feeds",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (selectedSegment == 1) {
                        IconButton(
                            onClick = onRefreshGovtUpdates,
                            modifier = Modifier.testTag("govt_updates_refresh_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh government feeds")
                        }
                    }
                }

                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    val tabs = listOf("Apply Links", "Daily Govt Updates")
                    tabs.forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = selectedSegment == idx,
                            onClick = { selectedSegment = idx },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
                            modifier = Modifier.testTag("notifications_tab_$idx")
                        ) {
                            Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (selectedSegment == 0) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                        .align(Alignment.TopCenter),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Tracked Summary Strip
                    if (applications.isNotEmpty()) {
                        item {
                            val appliedCount = applications.count { it.status == "APPLIED" || it.status == "ADMIT_CARD" }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = EmeraldMasteryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EmeraldMastery)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Application Tracker Synced",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF064E3B)
                                        )
                                        Text(
                                            text = "${applications.size} exam(s) tracked • $appliedCount applied/admit card",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF065F46)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Category chips
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OfficialExamPortals.categories.forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat) },
                                    modifier = Modifier.testTag("portal_cat_${cat.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }

                    items(filteredPortals, key = { it.id }) { portal ->
                        OfficialPortalCard(
                            portal = portal,
                            tracker = trackerMap[portal.id],
                            onApplyDirect = { openExternalUrl(context, portal.applyUrl) },
                            onOpenNotification = { openExternalUrl(context, portal.notificationUrl) },
                            onCheckEligibility = {
                                onClearEligibility()
                                eligibilityPortal = portal
                            },
                            onPracticePattern = { onOpenExamSimulator(portal) },
                            onSelectStatus = { status ->
                                val current = trackerMap[portal.id]?.status
                                if (current == status) {
                                    onRemoveApplication(portal.id)
                                } else {
                                    onSetApplicationStatus(portal.id, portal.name, status)
                                }
                            }
                        )
                    }

                    item {
                        Text(
                            text = "Note: Always verify final dates, fees, and vacancy counts on the official .gov.in / .nic.in notification PDF before submitting an application.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            } else {
                DailyGovtUpdatesPane(
                    govtUpdatesState = govtUpdatesState,
                    onRefresh = onRefreshGovtUpdates,
                    onOpenSource = { url -> openExternalUrl(context, url) },
                    onExtractDetails = onExtractNotification
                )
            }
        }
    }

    // AI Extracted Notification Bottom Sheet
    val extState = extractedNotificationState
    if (extState != null && activeGovtArticle != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismissExtracted,
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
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
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Text("AI Notification Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = onDismissExtracted) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
                Text(
                    text = activeGovtArticle.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                when (extState) {
                    UiState.Loading -> {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator()
                            Text("Reading official update & extracting eligibility, fee & apply steps...")
                        }
                    }

                    is UiState.Error -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(extState.message, color = MaterialTheme.colorScheme.onErrorContainer)
                                Button(onClick = { onExtractNotification(activeGovtArticle) }) {
                                    Text("Retry Extraction")
                                }
                            }
                        }
                    }

                    is UiState.Success -> {
                        val info = extState.data
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(info.examName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Text(info.conductingBody, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f))
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(info.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                        DetailRow(Icons.Rounded.School, "Eligibility", info.eligibility)
                        DetailRow(Icons.Rounded.Groups, "Age Limit", info.ageLimit)
                        DetailRow(Icons.Rounded.Payments, "Application Fee", info.applicationFee)
                        DetailRow(Icons.Rounded.Description, "Vacancies", info.vacancies)
                        DetailRow(Icons.Rounded.CalendarMonth, "Important Dates", info.importantDates)
                        DetailRow(Icons.Rounded.Timer, "Exam Pattern", info.examPattern)
                        DetailRow(Icons.Rounded.FactCheck, "How to Apply", info.applyProcess)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { openExternalUrl(context, info.officialPortal) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Official Portal")
                            }
                            if (activeGovtArticle.link.isNotBlank()) {
                                OutlinedButton(
                                    onClick = { openExternalUrl(context, activeGovtArticle.link) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Read Release")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // AI Personal Eligibility Checker Dialog
    val activeEligPortal = eligibilityPortal
    if (activeEligPortal != null) {
        AlertDialog(
            onDismissRequest = {
                eligibilityPortal = null
                onClearEligibility()
            },
            title = {
                Text(
                    text = "Check Eligibility • ${activeEligPortal.name.substringBefore(" (")}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Enter your age, degree/qualification, and reservation category (e.g. \"25 yrs, B.Sc, OBC\").",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = eligibilityInput,
                        onValueChange = { eligibilityInput = it },
                        label = { Text("Your Details") },
                        singleLine = false,
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("eligibility_details_input")
                    )
                    if (!eligibilityError.isNullOrBlank()) {
                        Text(
                            text = eligibilityError,
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonWeak
                        )
                    }
                    if (isCheckingEligibility && eligibilityText.isNullOrBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text("Evaluating against official rules...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (!eligibilityText.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = eligibilityText,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { onCheckEligibility(activeEligPortal, eligibilityInput) },
                    enabled = !isCheckingEligibility,
                    modifier = Modifier.testTag("eligibility_run_button")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isCheckingEligibility) "Checking..." else "Check Now")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        eligibilityPortal = null
                        onClearEligibility()
                    }
                ) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun OfficialPortalCard(
    portal: OfficialExamPortal,
    tracker: ExamApplicationTracker?,
    onApplyDirect: () -> Unit,
    onOpenNotification: () -> Unit,
    onCheckEligibility: () -> Unit,
    onPracticePattern: () -> Unit,
    onSelectStatus: (String) -> Unit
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
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                    text = portal.category,
                    containerColor = SaffronGoldBright,
                    contentColor = MidnightInk
                )
            }

            // Key Official Details
            DetailRow(Icons.Rounded.School, "Eligibility", portal.eligibility)
            DetailRow(Icons.Rounded.Groups, "Age Limit", portal.ageLimit)
            DetailRow(Icons.Rounded.Payments, "Fee", portal.applicationFee)
            DetailRow(Icons.Rounded.Timer, "Exam Pattern", portal.examTimingLabel)
            DetailRow(Icons.Rounded.CalendarMonth, "Typical Cycle", portal.typicalCycle)

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // Primary Direct Apply & Notification Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onApplyDirect,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("apply_direct_${portal.id}")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Apply Direct", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onOpenNotification,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("notify_link_${portal.id}")
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Notices", maxLines = 1)
                }
            }

            // Eligibility Check + Exam Hall Launch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCheckEligibility,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Am I Eligible?", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (portal.category != "Govt Portal") {
                    Button(
                        onClick = onPracticePattern,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Exam Hall", maxLines = 1)
                    }
                }
            }

            // Cloud-synced Application Tracker Chips
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "MY STATUS (CLOUD SYNCED)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val statuses = listOf(
                        "WATCHLIST" to "Watchlist",
                        "APPLIED" to "Applied",
                        "ADMIT_CARD" to "Admit Card",
                        "COMPLETED" to "Done"
                    )
                    statuses.forEach { (code, label) ->
                        val selected = tracker?.status == code
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectStatus(code) },
                            label = { Text(label) },
                            leadingIcon = if (selected) {
                                { Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyGovtUpdatesPane(
    govtUpdatesState: UiState<List<NewsArticle>>,
    onRefresh: () -> Unit,
    onOpenSource: (String) -> Unit,
    onExtractDetails: (NewsArticle) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        when (govtUpdatesState) {
            UiState.Loading -> {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = "Reading daily updates from PIB, Indian Express Jobs & The Hindu Education...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            is UiState.Error -> {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = govtUpdatesState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = onRefresh) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Retry Feeds")
                    }
                }
            }

            is UiState.Success -> {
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
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                                Text(
                                    text = "Live daily RSS feed from PIB Official, Indian Express Govt Jobs & The Hindu Education. Tap Extract Details to let AI pull eligibility, fees & apply steps.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }

                    items(govtUpdatesState.data, key = { it.id }) { article ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onExtractDetails(article) }
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MetaBadge(
                                        text = "${article.source} • ${article.category}",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = article.publishedAt,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = article.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = article.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onExtractDetails(article) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Extract Details (AI)", maxLines = 1)
                                    }
                                    if (article.link.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = { onOpenSource(article.link) },
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open source", modifier = Modifier.size(16.dp))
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
    }
}

@Composable
private fun DetailRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(top = 2.dp).size(16.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
