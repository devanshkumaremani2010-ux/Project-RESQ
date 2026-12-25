package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.content.ResQContent
import com.example.data.local.CritiqueNoteEntity
import com.example.ui.components.PulseSectionDivider
import com.example.ui.components.TelemetryTag
import com.example.ui.theme.ResQTheme
import com.example.util.ExportHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CritiqueScreen(
    notes: List<CritiqueNoteEntity>,
    onAddNote: (questionId: String, tag: String, text: String, authorLabel: String) -> Unit,
    onSetReviewed: (Long, Boolean) -> Unit,
    onDeleteNote: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTagFilter by remember { mutableStateOf("All") }
    var draftQuestionId by remember { mutableStateOf(ResQContent.openQuestions.first().id) }
    var draftTag by remember { mutableStateOf("Physics") }
    var draftAuthor by remember { mutableStateOf("") }
    var draftText by remember { mutableStateOf("") }

    val filteredNotes = remember(notes, selectedTagFilter) {
        if (selectedTagFilter == "All") notes
        else notes.filter { it.tag.equals(selectedTagFilter, ignoreCase = true) }
    }

    val dateFormatter = remember { SimpleDateFormat("MMM d, HH:mm", Locale.US) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ResQTheme.colors.canvas),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
            ) {
                Text(
                    text = "What We Don't Know Yet",
                    style = MaterialTheme.typography.headlineLarge,
                    color = ResQTheme.colors.ink
                )
                Text(
                    text = "Core unresolved scientific, engineering, and regulatory questions inviting peer critique.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ResQTheme.colors.inkMuted
                )
            }
        }

        // Open Engineering Question Cards
        items(ResQContent.openQuestions, key = { it.id }) { q ->
            val accent = when (q.tag) {
                "Physics" -> ResQTheme.colors.navy
                "Data" -> ResQTheme.colors.teal
                "Regulatory" -> ResQTheme.colors.amber
                else -> ResQTheme.colors.ink
            }
            val tint = when (q.tag) {
                "Physics" -> ResQTheme.colors.navyTint
                "Data" -> ResQTheme.colors.tealTint
                "Regulatory" -> ResQTheme.colors.amberTint
                else -> ResQTheme.colors.cardMuted
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp),
                shape = RoundedCornerShape(14.dp),
                color = ResQTheme.colors.card,
                border = BorderStroke(1.dp, ResQTheme.colors.hairline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TelemetryTag(q.code, accent, tint)
                            TelemetryTag(q.tag.uppercase(), ResQTheme.colors.inkMuted, ResQTheme.colors.cardMuted)
                        }
                        Text(
                            text = "${notes.count { it.questionId == q.id }} note${if (notes.count { it.questionId == q.id } == 1) "" else "s"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ResQTheme.colors.inkMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = q.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = ResQTheme.colors.ink
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = q.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = ResQTheme.colors.ink
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Research need: ${q.researchNeed}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ResQTheme.colors.inkMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            draftQuestionId = q.id
                            draftTag = q.tag
                        },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("critique_select_${q.id}")
                    ) {
                        Icon(Icons.Outlined.AddComment, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Attach note to ${q.code}")
                    }
                }
            }
        }

        item {
            PulseSectionDivider(modifier = Modifier.widthIn(max = 860.dp))
        }

        // Local Reviewer Workspace Form
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp),
                shape = RoundedCornerShape(16.dp),
                color = ResQTheme.colors.card,
                border = BorderStroke(1.dp, ResQTheme.colors.hairline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Local Reviewer Workspace",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ResQTheme.colors.ink
                    )
                    Text(
                        text = "Critique notes are saved privately on-device and can be exported as .md or .json.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ResQTheme.colors.inkMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ResQContent.critiqueTags.forEach { tag ->
                            FilterChip(
                                selected = draftTag == tag,
                                onClick = { draftTag = tag },
                                label = { Text(tag) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ResQTheme.colors.navy,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("critique_draft_tag_${tag.lowercase()}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val targetCode = ResQContent.openQuestions.firstOrNull { it.id == draftQuestionId }?.code ?: "OQ-01"
                    Text(
                        text = "Linked Question: $targetCode",
                        style = MaterialTheme.typography.labelSmall,
                        color = ResQTheme.colors.teal
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = draftAuthor,
                        onValueChange = { draftAuthor = it },
                        label = { Text("Reviewer Label (optional)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("critique_author_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        label = { Text("Critique / Observation") },
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("critique_note_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                if (draftText.isNotBlank()) {
                                    onAddNote(draftQuestionId, draftTag, draftText, draftAuthor)
                                    draftText = ""
                                    Toast.makeText(context, "Note saved locally", Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = draftText.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = ResQTheme.colors.navy),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("critique_save_note_button")
                        ) {
                            Text("Save Note")
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = {
                                    ExportHelper.shareText(
                                        context,
                                        "Project ResQ Critique Notes (.md)",
                                        buildMarkdownExport(notes),
                                        "text/markdown"
                                    )
                                },
                                enabled = notes.isNotEmpty(),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("critique_export_md")
                            ) {
                                Icon(Icons.Outlined.Download, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(stringResource(R.string.action_export_md))
                            }
                            OutlinedButton(
                                onClick = {
                                    ExportHelper.shareText(
                                        context,
                                        "Project ResQ Critique Notes (.json)",
                                        buildJsonExport(notes),
                                        "application/json"
                                    )
                                },
                                enabled = notes.isNotEmpty(),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("critique_export_json")
                            ) {
                                Icon(Icons.Outlined.Download, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("JSON")
                            }
                        }
                    }
                }
            }
        }

        // Filter row for saved notes
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                (listOf("All") + ResQContent.critiqueTags).forEach { tag ->
                    FilterChip(
                        selected = selectedTagFilter == tag,
                        onClick = { selectedTagFilter = tag },
                        label = { Text(tag) },
                        modifier = Modifier.testTag("critique_filter_${tag.lowercase()}")
                    )
                }
            }
        }

        if (filteredNotes.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = ResQTheme.colors.cardMuted
                ) {
                    Text(
                        text = if (notes.isEmpty()) "No local reviewer notes yet. Add a critique above to start your workspace." else "No notes match the \"$selectedTagFilter\" tag.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ResQTheme.colors.inkMuted,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(filteredNotes, key = { it.id }) { note ->
                val qCode = ResQContent.openQuestions.firstOrNull { it.id == note.questionId }?.code ?: "OQ"
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = ResQTheme.colors.card,
                    border = BorderStroke(
                        1.dp,
                        if (note.isReviewed) ResQTheme.colors.teal else ResQTheme.colors.hairline
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                TelemetryTag(qCode, ResQTheme.colors.navy, ResQTheme.colors.navyTint)
                                TelemetryTag(note.tag.uppercase(), ResQTheme.colors.amber, ResQTheme.colors.amberTint)
                                if (note.isReviewed) {
                                    TelemetryTag("REVIEWED", ResQTheme.colors.teal, ResQTheme.colors.tealTint)
                                }
                            }
                            Row {
                                IconButton(
                                    onClick = { onSetReviewed(note.id, !note.isReviewed) },
                                    modifier = Modifier.testTag("critique_toggle_reviewed_${note.id}")
                                ) {
                                    Icon(
                                        imageVector = if (note.isReviewed) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                        contentDescription = if (note.isReviewed) "Mark unreviewed" else "Mark reviewed",
                                        tint = if (note.isReviewed) ResQTheme.colors.teal else ResQTheme.colors.inkMuted
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteNote(note.id) },
                                    modifier = Modifier.testTag("critique_delete_${note.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Delete note",
                                        tint = ResQTheme.colors.danger
                                    )
                                }
                            }
                        }
                        Text(
                            text = note.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ResQTheme.colors.ink
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${note.authorLabel}  ·  ${dateFormatter.format(Date(note.createdAt))}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ResQTheme.colors.inkMuted
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

private fun buildMarkdownExport(notes: List<CritiqueNoteEntity>): String = buildString {
    appendLine("# Project ResQ — Reviewer Critique Notes")
    appendLine()
    notes.forEach { n ->
        val qCode = ResQContent.openQuestions.firstOrNull { it.id == n.questionId }?.code ?: n.questionId
        val status = if (n.isReviewed) "[x]" else "[ ]"
        appendLine("- $status **[$qCode · ${n.tag}]** ${n.text} — *${n.authorLabel}*")
    }
}

private fun buildJsonExport(notes: List<CritiqueNoteEntity>): String {
    val body = notes.joinToString(",\n") { n ->
        val safe = n.text.replace("\\", "\\\\").replace("\"", "\\\"")
        val author = n.authorLabel.replace("\\", "\\\\").replace("\"", "\\\"")
        """  {"id": ${n.id}, "questionId": "${n.questionId}", "tag": "${n.tag}", "author": "$author", "reviewed": ${n.isReviewed}, "text": "$safe"}"""
    }
    return "[\n$body\n]"
}
