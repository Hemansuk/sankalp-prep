package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.NOTE_SUBJECTS
import com.example.data.StudyNote
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetaBadge
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.OnSaffronContainer

@Composable
fun StudyNotesScreen(
    notes: List<StudyNote>,
    targetExam: String,
    isPolishingNote: Boolean,
    onBack: () -> Unit,
    onSaveNote: (noteId: String?, title: String, content: String, subject: String, exam: String, pinned: Boolean) -> Unit,
    onTogglePin: (StudyNote) -> Unit,
    onDeleteNote: (String) -> Unit,
    onPolishNote: (title: String, content: String, subject: String, exam: String, onPolished: (String) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedSubject by remember { mutableStateOf("All") }
    var editingNote by remember { mutableStateOf<StudyNote?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    val filteredNotes = remember(notes, selectedSubject) {
        val list = if (selectedSubject == "All") {
            notes
        } else {
            notes.filter { it.subject.equals(selectedSubject, ignoreCase = true) }
        }
        list.sortedWith(compareByDescending<StudyNote> { it.pinned })
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingNote = null
                    showEditor = true
                },
                modifier = Modifier.testTag("notes_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add revision note")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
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
                        modifier = Modifier.testTag("notes_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        Text("Revision Notes", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${notes.size} cloud-synced notes • AI Polish ready",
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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (listOf("All") + NOTE_SUBJECTS).forEach { subj ->
                                FilterChip(
                                    selected = selectedSubject == subj,
                                    onClick = { selectedSubject = subj },
                                    label = { Text(subj.substringBefore(" ")) }
                                )
                            }
                        }
                    }

                    if (filteredNotes.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.EditNote,
                                title = "No revision notes yet",
                                subtitle = "Capture quick formulas, Constitutional Articles, or news snippets — then tap AI Polish to format them for rapid revision.",
                                actionLabel = "Create First Note",
                                onAction = {
                                    editingNote = null
                                    showEditor = true
                                }
                            )
                        }
                    } else {
                        items(filteredNotes, key = { it.id }) { note ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = if (note.pinned) 2.dp else 1.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        editingNote = note
                                        showEditor = true
                                    }
                                    .testTag("note_card_${note.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            if (note.pinned) {
                                                MetaBadge(
                                                    text = "PINNED",
                                                    containerColor = SaffronContainer,
                                                    contentColor = OnSaffronContainer
                                                )
                                            }
                                            MetaBadge(
                                                text = note.subject.substringBefore(" "),
                                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                        Row {
                                            IconButton(onClick = { onTogglePin(note) }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PushPin,
                                                    contentDescription = if (note.pinned) "Unpin note" else "Pin note",
                                                    tint = if (note.pinned) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                                                )
                                            }
                                            IconButton(onClick = { onDeleteNote(note.id) }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Delete note",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = note.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = note.content,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(72.dp)) }
                }
            }
        }
    }

    if (showEditor) {
        NoteEditorDialog(
            existing = editingNote,
            defaultExam = targetExam,
            isPolishing = isPolishingNote,
            onDismiss = { showEditor = false },
            onSave = { title, content, subject ->
                onSaveNote(
                    editingNote?.id,
                    title,
                    content,
                    subject,
                    editingNote?.exam ?: targetExam,
                    editingNote?.pinned ?: false
                )
                showEditor = false
            },
            onPolish = { title, content, subject, callback ->
                onPolishNote(title, content, subject, editingNote?.exam ?: targetExam, callback)
            }
        )
    }
}

@Composable
private fun NoteEditorDialog(
    existing: StudyNote?,
    defaultExam: String,
    isPolishing: Boolean,
    onDismiss: () -> Unit,
    onSave: (title: String, content: String, subject: String) -> Unit,
    onPolish: (title: String, content: String, subject: String, onPolished: (String) -> Unit) -> Unit
) {
    var title by remember(existing?.id) { mutableStateOf(existing?.title.orEmpty()) }
    var content by remember(existing?.id) { mutableStateOf(existing?.content.orEmpty()) }
    var subject by remember(existing?.id) { mutableStateOf(existing?.subject ?: NOTE_SUBJECTS.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) "New Revision Note" else "Edit Note",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Note Title") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_title_input")
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NOTE_SUBJECTS.forEach { subj ->
                        FilterChip(
                            selected = subject == subj,
                            onClick = { subject = subj },
                            label = { Text(subj.substringBefore(" ")) }
                        )
                    }
                }
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Notes / Articles / Formulas") },
                    minLines = 5,
                    maxLines = 9,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_content_input")
                )
                OutlinedButton(
                    onClick = {
                        onPolish(title.ifBlank { "$defaultExam Note" }, content, subject) { polished ->
                            content = polished
                        }
                    },
                    enabled = content.isNotBlank() && !isPolishing,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_ai_polish_button")
                ) {
                    if (isPolishing) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Polishing with AI...")
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AI Polish & Add Mnemonic")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, content, subject) },
                enabled = title.isNotBlank() && content.isNotBlank(),
                modifier = Modifier.testTag("note_save_button")
            ) {
                Text("Save Note")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
