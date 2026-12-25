package com.example.ui.screens

import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import com.example.data.local.ContactRequestEntity
import com.example.ui.components.PulseSectionDivider
import com.example.ui.components.TelemetryTag
import com.example.ui.theme.ResQTheme
import com.example.util.ExportHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollaborateScreen(
    requests: List<ContactRequestEntity>,
    onSubmitRequest: (name: String, email: String, affiliation: String, interest: String, message: String) -> Unit,
    onDeleteRequest: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var affiliation by remember { mutableStateOf("") }
    var interest by remember { mutableStateOf(ResQContent.interestOptions.first()) }
    var interestExpanded by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var touched by remember { mutableStateOf(false) }

    val emailValid = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val formValid = name.isNotBlank() && emailValid && message.trim().length >= 8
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
                    text = "Team & Collaboration",
                    style = MaterialTheme.typography.headlineLarge,
                    color = ResQTheme.colors.ink
                )
                Text(
                    text = "Student research initiative inviting clinical, biomedical, and regulatory mentorship.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ResQTheme.colors.inkMuted
                )
            }
        }

        // Two Team Cards
        items(ResQContent.teamMembers, key = { it.name }) { member ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp),
                shape = RoundedCornerShape(14.dp),
                color = ResQTheme.colors.card,
                border = BorderStroke(1.dp, ResQTheme.colors.hairline)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(ResQTheme.colors.navyTint, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = member.initials,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ResQTheme.colors.navy
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = member.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = ResQTheme.colors.ink
                        )
                        Text(
                            text = "${member.credential}  ·  ${member.focus}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ResQTheme.colors.teal
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = member.bio,
                            style = MaterialTheme.typography.bodySmall,
                            color = ResQTheme.colors.inkMuted
                        )
                    }
                }
            }
        }

        // Public Roadmap Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp),
                shape = RoundedCornerShape(14.dp),
                color = ResQTheme.colors.card,
                border = BorderStroke(1.dp, ResQTheme.colors.hairline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Public Research Roadmap",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ResQTheme.colors.ink
                    )
                    ResQContent.roadmapMilestones.forEach { m ->
                        val active = m.status == "Active"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            TelemetryTag(
                                label = m.phase.uppercase(),
                                accent = if (active) ResQTheme.colors.teal else ResQTheme.colors.inkMuted,
                                tint = if (active) ResQTheme.colors.tealTint else ResQTheme.colors.cardMuted
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${m.title} (${m.status})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = ResQTheme.colors.ink
                                )
                                Text(
                                    text = m.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ResQTheme.colors.inkMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        item { PulseSectionDivider(modifier = Modifier.widthIn(max = 860.dp)) }

        // Contact / NDA Technical Brief Request Form
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp),
                shape = RoundedCornerShape(16.dp),
                color = ResQTheme.colors.card,
                border = BorderStroke(1.dp, ResQTheme.colors.hairline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Request Technical Brief / Contact",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ResQTheme.colors.ink
                    )
                    Text(
                        text = "Requests queue locally on-device with one-tap email export and JSON backup.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ResQTheme.colors.inkMuted
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name *") },
                        isError = touched && name.isBlank(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("collab_name_input")
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address *") },
                        isError = touched && !emailValid,
                        supportingText = if (touched && !emailValid) {
                            { Text("Enter a valid email address.") }
                        } else null,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("collab_email_input")
                    )
                    OutlinedTextField(
                        value = affiliation,
                        onValueChange = { affiliation = it },
                        label = { Text("Affiliation / Role") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("collab_affiliation_input")
                    )
                    ExposedDropdownMenuBox(
                        expanded = interestExpanded,
                        onExpandedChange = { interestExpanded = !interestExpanded }
                    ) {
                        OutlinedTextField(
                            value = interest,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Collaboration Interest") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = interestExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .testTag("collab_interest_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = interestExpanded,
                            onDismissRequest = { interestExpanded = false }
                        ) {
                            ResQContent.interestOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        interest = option
                                        interestExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Message * (min 8 characters)") },
                        isError = touched && message.trim().length < 8,
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("collab_message_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                touched = true
                                if (formValid) {
                                    onSubmitRequest(name, email, affiliation, interest, message)
                                    name = ""
                                    email = ""
                                    affiliation = ""
                                    message = ""
                                    touched = false
                                    Toast.makeText(context, "Saved to local request queue", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ResQTheme.colors.navy),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("collab_submit_button")
                        ) {
                            Icon(Icons.Outlined.Send, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Queue Request")
                        }
                        OutlinedButton(
                            onClick = {
                                val opened = ExportHelper.openMailTo(
                                    context = context,
                                    subject = "Project ResQ — $interest",
                                    body = "Name: $name\nAffiliation: $affiliation\nEmail: $email\n\n$message"
                                )
                                if (!opened) {
                                    Toast.makeText(context, "No email app available on this device", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("collab_mailto_button")
                        ) {
                            Icon(Icons.Outlined.Email, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.action_open_email))
                        }
                    }
                }
            }
        }

        // Saved Queue List
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Local Request Queue (${requests.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = ResQTheme.colors.ink
                )
                OutlinedButton(
                    onClick = {
                        ExportHelper.shareText(
                            context,
                            "Project ResQ Collaboration Queue JSON",
                            buildRequestsJson(requests),
                            "application/json"
                        )
                    },
                    enabled = requests.isNotEmpty(),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("collab_export_json")
                ) {
                    Icon(Icons.Outlined.Download, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.action_export_json))
                }
            }
        }

        if (requests.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = ResQTheme.colors.cardMuted
                ) {
                    Text(
                        text = "No queued collaboration requests yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ResQTheme.colors.inkMuted,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(requests, key = { it.id }) { req ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = ResQTheme.colors.card,
                    border = BorderStroke(1.dp, ResQTheme.colors.hairline)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TelemetryTag(req.interest.uppercase(), ResQTheme.colors.navy, ResQTheme.colors.navyTint)
                            Row {
                                IconButton(
                                    onClick = {
                                        ExportHelper.openMailTo(
                                            context,
                                            "Project ResQ — ${req.interest}",
                                            "Name: ${req.name}\nAffiliation: ${req.affiliation}\nEmail: ${req.email}\n\n${req.message}"
                                        )
                                    },
                                    modifier = Modifier.testTag("collab_email_item_${req.id}")
                                ) {
                                    Icon(Icons.Outlined.Email, "Send via email", tint = ResQTheme.colors.teal)
                                }
                                IconButton(
                                    onClick = { onDeleteRequest(req.id) },
                                    modifier = Modifier.testTag("collab_delete_item_${req.id}")
                                ) {
                                    Icon(Icons.Outlined.DeleteOutline, "Delete request", tint = ResQTheme.colors.danger)
                                }
                            }
                        }
                        Text(
                            text = "${req.name} (${req.email})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = ResQTheme.colors.ink
                        )
                        if (req.affiliation.isNotBlank()) {
                            Text(
                                text = req.affiliation,
                                style = MaterialTheme.typography.labelSmall,
                                color = ResQTheme.colors.inkMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = req.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = ResQTheme.colors.ink
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Queued ${dateFormatter.format(Date(req.createdAt))}",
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

private fun buildRequestsJson(requests: List<ContactRequestEntity>): String {
    val rows = requests.joinToString(",\n") { r ->
        fun esc(s: String) = s.replace("\\", "\\\\").replace("\"", "\\\"")
        """  {"id": ${r.id}, "name": "${esc(r.name)}", "email": "${esc(r.email)}", "affiliation": "${esc(r.affiliation)}", "interest": "${esc(r.interest)}", "message": "${esc(r.message)}"}"""
    }
    return "[\n$rows\n]"
}
