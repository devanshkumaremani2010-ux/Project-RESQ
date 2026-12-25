package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.TextDecrease
import androidx.compose.material.icons.outlined.TextIncrease
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.content.PaperSection
import com.example.data.content.ResQContent
import com.example.ui.components.DisclaimerPill
import com.example.ui.components.PulseSectionDivider
import com.example.ui.components.TelemetryTag
import com.example.ui.theme.MonoTelemetryFamily
import com.example.ui.theme.ResQTheme
import com.example.util.ExportHelper
import kotlinx.coroutines.launch

@Composable
fun PaperScreen(
    fontScale: Float,
    bookmarkedIds: List<String>,
    pendingSectionId: String?,
    onConsumePendingSection: () -> Unit,
    onAdjustFontScale: (Float) -> Unit,
    onToggleBookmark: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var showToc by remember { mutableStateOf(false) }
    var showCitationDialog by remember { mutableStateOf(false) }

    val sections = ResQContent.paperSections

    val readProgress by remember {
        derivedStateOf {
            val total = sections.size.coerceAtLeast(1)
            val firstIdx = listState.firstVisibleItemIndex
            val frac = ((firstIdx + 1).toFloat() / (total + 1).toFloat()).coerceIn(0.08f, 1f)
            if (listState.canScrollForward) frac else 1f
        }
    }

    LaunchedEffect(pendingSectionId) {
        if (pendingSectionId != null) {
            val index = sections.indexOfFirst { it.id == pendingSectionId }
            if (index >= 0) {
                listState.animateScrollToItem(index + 2)
            }
            onConsumePendingSection()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ResQTheme.colors.canvas)
    ) {
        // Reading progress bar
        LinearProgressIndicator(
            progress = { readProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .testTag("paper_reading_progress"),
            color = ResQTheme.colors.teal,
            trackColor = ResQTheme.colors.hairline
        )

        // Sticky Paper Reader Toolbar
        Surface(
            color = ResQTheme.colors.card,
            tonalElevation = 1.dp,
            border = BorderStroke(0.5.dp, ResQTheme.colors.hairline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OutlinedButton(
                    onClick = { showToc = !showToc },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("paper_toc_toggle")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.FormatListBulleted,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Contents", style = MaterialTheme.typography.labelLarge)
                }

                IconButton(
                    onClick = { onAdjustFontScale(-0.1f) },
                    modifier = Modifier.testTag("paper_font_decrease")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.TextDecrease,
                        contentDescription = "Decrease font size",
                        tint = ResQTheme.colors.ink
                    )
                }
                Text(
                    text = "${(fontScale * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = ResQTheme.colors.inkMuted
                )
                IconButton(
                    onClick = { onAdjustFontScale(0.1f) },
                    modifier = Modifier.testTag("paper_font_increase")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.TextIncrease,
                        contentDescription = "Increase font size",
                        tint = ResQTheme.colors.ink
                    )
                }

                OutlinedButton(
                    onClick = { showCitationDialog = true },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("paper_copy_citation_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FormatQuote,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.action_copy_citation), style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = { ExportHelper.printConceptPaperPdf(context, sections) },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("paper_print_pdf_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Print,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.action_print_pdf), style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Expandable Table of Contents
        AnimatedVisibility(visible = showToc) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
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
                        Text(
                            text = "TABLE OF CONTENTS",
                            style = MaterialTheme.typography.labelMedium,
                            color = ResQTheme.colors.navy
                        )
                        Text(
                            text = "${bookmarkedIds.size} BOOKMARKED",
                            style = MaterialTheme.typography.labelSmall,
                            color = ResQTheme.colors.teal
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    sections.forEachIndexed { idx, section ->
                        val bookmarked = bookmarkedIds.contains(section.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showToc = false
                                    scope.launch { listState.animateScrollToItem(idx + 2) }
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${section.number}. ${section.title}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = ResQTheme.colors.ink,
                                modifier = Modifier.weight(1f)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${section.readMinutes}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ResQTheme.colors.inkMuted
                                )
                                if (bookmarked) {
                                    Icon(
                                        imageVector = Icons.Filled.Bookmark,
                                        contentDescription = "Bookmarked",
                                        tint = ResQTheme.colors.teal,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Paper Body
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(modifier = Modifier.widthIn(max = 760.dp)) {
                    DisclaimerPill()
                }
            }
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = ResQTheme.colors.card,
                    border = BorderStroke(1.dp, ResQTheme.colors.hairline)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        TelemetryTag(
                            label = "PUBLIC ABSTRACTED EDITION  ·  2026",
                            accent = ResQTheme.colors.navy,
                            tint = ResQTheme.colors.navyTint
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "ZeroSeconds: Concept Paper for a Bystander-Independent Sternal-Mounted Wearable Defibrillator",
                            style = MaterialTheme.typography.headlineLarge,
                            color = ResQTheme.colors.ink
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Abir Saidi Mazumder & E. Devansh Kumar  ·  Aster School, India",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoTelemetryFamily),
                            color = ResQTheme.colors.inkMuted
                        )
                    }
                }
            }

            itemsIndexed(sections, key = { _, s -> s.id }) { idx, section ->
                PaperSectionCard(
                    section = section,
                    fontScale = fontScale,
                    isBookmarked = bookmarkedIds.contains(section.id),
                    onToggleBookmark = { onToggleBookmark(section.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                )
                if (idx < sections.lastIndex) {
                    PulseSectionDivider(modifier = Modifier.widthIn(max = 760.dp))
                }
            }

            item { Spacer(modifier = Modifier.height(28.dp)) }
        }
    }

    if (showCitationDialog) {
        CitationDialog(
            onDismiss = { showCitationDialog = false },
            onCopy = { format, content ->
                ExportHelper.copyToClipboard(context, "Project ResQ Citation ($format)", content)
                Toast.makeText(context, "$format citation copied", Toast.LENGTH_SHORT).show()
                showCitationDialog = false
            }
        )
    }
}

@Composable
private fun PaperSectionCard(
    section: PaperSection,
    fontScale: Float,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.testTag("paper_section_${section.id}"),
        shape = RoundedCornerShape(14.dp),
        color = ResQTheme.colors.card,
        border = BorderStroke(1.dp, if (isBookmarked) ResQTheme.colors.teal else ResQTheme.colors.hairline)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    TelemetryTag(
                        label = "§${section.number}",
                        accent = ResQTheme.colors.teal,
                        tint = ResQTheme.colors.tealTint
                    )
                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = ResQTheme.colors.ink
                    )
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("bookmark_${section.id}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark section",
                        tint = if (isBookmarked) ResQTheme.colors.teal else ResQTheme.colors.inkMuted
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            section.paragraphs.forEachIndexed { idx, para ->
                Text(
                    text = para,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = (15f * fontScale).sp,
                        lineHeight = (23f * fontScale).sp
                    ),
                    color = ResQTheme.colors.ink
                )
                if (idx < section.paragraphs.lastIndex) {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
            section.callout?.let { callout ->
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ResQTheme.colors.cardMuted, RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = callout,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontStyle = FontStyle.Italic,
                            fontSize = (13.5f * fontScale).sp
                        ),
                        color = ResQTheme.colors.navy
                    )
                }
            }
        }
    }
}

@Composable
private fun CitationDialog(
    onDismiss: () -> Unit,
    onCopy: (String, String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val citationText = if (selectedTab == 0) ResQContent.citationApa else ResQContent.citationBibtex
    val formatLabel = if (selectedTab == 0) "APA" else "BibTeX"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Cite Concept Paper",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column {
                SecondaryTabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("APA") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("BibTeX") }
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ResQTheme.colors.cardMuted,
                    border = BorderStroke(1.dp, ResQTheme.colors.hairline)
                ) {
                    Text(
                        text = citationText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = MonoTelemetryFamily,
                            lineHeight = 18.sp
                        ),
                        color = ResQTheme.colors.ink,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCopy(formatLabel, citationText) },
                colors = ButtonDefaults.buttonColors(containerColor = ResQTheme.colors.navy)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copy $formatLabel")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
