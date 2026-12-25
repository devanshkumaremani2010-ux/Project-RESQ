package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.content.ComparisonCategory
import com.example.data.content.ComparisonRow
import com.example.data.content.ResQContent
import com.example.data.content.StatAccent
import com.example.data.content.StatMetric
import com.example.ui.components.ClinicalGridHeaderAccent
import com.example.ui.components.DisclaimerPill
import com.example.ui.components.PulseLogoBadge
import com.example.ui.components.PulseSectionDivider
import com.example.ui.components.TelemetryTag
import com.example.ui.theme.MonoTelemetryFamily
import com.example.ui.theme.ResQTheme

@Composable
fun OverviewScreen(
    onOpenPaper: () -> Unit,
    onOpenSimulator: () -> Unit,
    onOpenAnalytics: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by rememberSaveable { mutableStateOf(ComparisonCategory.ALL) }
    val filteredRows = if (selectedCategory == ComparisonCategory.ALL) {
        ResQContent.comparisonRows
    } else {
        ResQContent.comparisonRows.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ResQTheme.colors.canvas),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 840.dp)) {
                DisclaimerPill()
            }
        }

        // Compact Hero Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp)
                    .testTag("overview_hero_card"),
                shape = RoundedCornerShape(16.dp),
                color = ResQTheme.colors.card,
                border = BorderStroke(1.dp, ResQTheme.colors.hairline)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    ClinicalGridHeaderAccent(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(16.dp)),
                        color = ResQTheme.colors.chartGrid.copy(alpha = 0.5f)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PulseLogoBadge(size = 44.dp)
                            Column {
                                Text(
                                    text = "${stringResource(R.string.brand_project)}  ·  CONCEPT PAPER v1.0",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ResQTheme.colors.teal
                                )
                                Text(
                                    text = stringResource(R.string.brand_product),
                                    style = MaterialTheme.typography.displaySmall,
                                    color = ResQTheme.colors.navy
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.brand_tagline),
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = ResQTheme.colors.ink
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Public abstracted workbench, interactive 4-stage pipeline sandbox, and open peer-critique portal by two Grade 12 students in India.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ResQTheme.colors.inkMuted
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onOpenPaper,
                                colors = ButtonDefaults.buttonColors(containerColor = ResQTheme.colors.navy),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("hero_open_paper_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Read Paper")
                            }
                            OutlinedButton(
                                onClick = onOpenSimulator,
                                border = BorderStroke(1.dp, ResQTheme.colors.teal),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("hero_open_sim_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MonitorHeart,
                                    contentDescription = null,
                                    tint = ResQTheme.colors.teal,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Simulator", color = ResQTheme.colors.teal)
                            }
                            OutlinedButton(
                                onClick = onOpenAnalytics,
                                border = BorderStroke(1.dp, ResQTheme.colors.hairline),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("hero_open_analytics_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Analytics,
                                    contentDescription = null,
                                    tint = ResQTheme.colors.ink,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Analytics", color = ResQTheme.colors.ink)
                            }
                        }
                    }
                }
            }
        }

        // Three Stat Cards
        item {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp)
            ) {
                val wide = maxWidth >= 560.dp
                if (wide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ResQContent.overviewStats.forEach { stat ->
                            StatMetricCard(
                                stat = stat,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ResQContent.overviewStats.forEach { stat ->
                            StatMetricCard(
                                stat = stat,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // Clinical Context Paragraph
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp),
                shape = RoundedCornerShape(14.dp),
                color = ResQTheme.colors.card,
                border = BorderStroke(1.dp, ResQTheme.colors.hairline)
            ) {
                Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .fillMaxHeight()
                            .background(ResQTheme.colors.teal)
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TelemetryTag(
                                label = "PROBLEM STATEMENT",
                                accent = ResQTheme.colors.teal,
                                tint = ResQTheme.colors.tealTint
                            )
                            Text(
                                text = "AED USE < 3%",
                                style = MaterialTheme.typography.labelSmall,
                                color = ResQTheme.colors.inkMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = ResQContent.overviewProblemSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ResQTheme.colors.ink
                        )
                    }
                }
            }
        }

        item {
            PulseSectionDivider(modifier = Modifier.widthIn(max = 840.dp))
        }

        // Comparison Table Header & Filters
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp)
            ) {
                Text(
                    text = "System Comparison Matrix",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ResQTheme.colors.ink
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Existing WCDs (ZOLL LifeVest, Kestra ASSURE) vs. ZeroSeconds (proposed)",
                    style = MaterialTheme.typography.bodySmall,
                    color = ResQTheme.colors.inkMuted
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ComparisonCategory.entries.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category.label, style = MaterialTheme.typography.labelLarge) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ResQTheme.colors.navy,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("compare_filter_${category.name.lowercase()}")
                        )
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp),
                shape = RoundedCornerShape(14.dp),
                color = ResQTheme.colors.card,
                border = BorderStroke(1.dp, ResQTheme.colors.hairline)
            ) {
                AnimatedContent(
                    targetState = filteredRows,
                    label = "comparison_rows"
                ) { rows ->
                    Column(modifier = Modifier.padding(14.dp)) {
                        rows.forEachIndexed { idx, row ->
                            ComparisonRowItem(row = row)
                            if (idx < rows.lastIndex) {
                                HorizontalDivider(
                                    color = ResQTheme.colors.hairline,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun StatMetricCard(
    stat: StatMetric,
    modifier: Modifier = Modifier
) {
    val accentColor = when (stat.accent) {
        StatAccent.NAVY -> ResQTheme.colors.navy
        StatAccent.AMBER -> ResQTheme.colors.amber
        StatAccent.TEAL -> ResQTheme.colors.teal
    }
    val tintColor = when (stat.accent) {
        StatAccent.NAVY -> ResQTheme.colors.navyTint
        StatAccent.AMBER -> ResQTheme.colors.amberTint
        StatAccent.TEAL -> ResQTheme.colors.tealTint
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = ResQTheme.colors.card,
        border = BorderStroke(1.dp, ResQTheme.colors.hairline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stat.value,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = MonoTelemetryFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    ),
                    color = accentColor
                )
                Surface(
                    modifier = Modifier.size(10.dp),
                    shape = RoundedCornerShape(50),
                    color = tintColor,
                    border = BorderStroke(2.dp, accentColor)
                ) {}
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stat.label,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = ResQTheme.colors.ink
            )
            Text(
                text = stat.detail,
                style = MaterialTheme.typography.bodySmall,
                color = ResQTheme.colors.inkMuted
            )
        }
    }
}

@Composable
private fun ComparisonRowItem(row: ComparisonRow) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = row.dimension,
                style = MaterialTheme.typography.titleMedium,
                color = ResQTheme.colors.ink
            )
            TelemetryTag(
                label = row.category.label.uppercase(),
                accent = ResQTheme.colors.navy,
                tint = ResQTheme.colors.navyTint
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(ResQTheme.colors.cardMuted, RoundedCornerShape(8.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = "EXISTING WCDS",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ResQTheme.colors.inkMuted
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = row.existingWcds,
                    style = MaterialTheme.typography.bodySmall,
                    color = ResQTheme.colors.ink
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(ResQTheme.colors.tealTint.copy(alpha = if (ResQTheme.colors.isDark) 0.45f else 0.55f), RoundedCornerShape(8.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = "ZEROSECONDS (PROPOSED)",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ResQTheme.colors.teal
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = row.zeroSeconds,
                    style = MaterialTheme.typography.bodySmall,
                    color = ResQTheme.colors.ink
                )
            }
        }
    }
}
