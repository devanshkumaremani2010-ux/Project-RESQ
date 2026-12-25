package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.SatelliteAlt
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.content.DiagramBlockSpec
import com.example.data.content.ResQContent
import com.example.ui.components.TelemetryTag
import com.example.ui.theme.MonoTelemetryFamily
import com.example.ui.theme.ResQTheme

@Composable
fun DiagramsScreen(modifier: Modifier = Modifier) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ResQTheme.colors.canvas)
    ) {
        SecondaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = ResQTheme.colors.card
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier.testTag("diagram_tab_blocks"),
                text = { Text("Block Diagram") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier.testTag("diagram_tab_placement"),
                text = { Text("Placement") }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                modifier = Modifier.testTag("diagram_tab_dualuse"),
                text = { Text("Dual-Use") }
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                AnimatedContent(
                    targetState = selectedTab,
                    label = "diagram_view",
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp)
                ) { tab ->
                    when (tab) {
                        0 -> SystemBlockDiagramCard()
                        1 -> ConceptualPlacementCard()
                        else -> DualUseOverviewCard()
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun SystemBlockDiagramCard() {
    val blocks = ResQContent.diagramBlocks
    var selectedBlock by remember { mutableStateOf(blocks[2]) } // Default: Decision Core*

    val teal = ResQTheme.colors.teal
    val navy = ResQTheme.colors.navy
    val amber = ResQTheme.colors.amber

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ResQTheme.colors.card,
            border = BorderStroke(1.dp, ResQTheme.colors.hairline)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "High-Level System Block Diagram",
                    style = MaterialTheme.typography.headlineSmall,
                    color = ResQTheme.colors.ink
                )
                Text(
                    text = "Tap any block to inspect its functional role. Starred (*) blocks are abstracted.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ResQTheme.colors.inkMuted
                )
                Spacer(modifier = Modifier.height(14.dp))

                // Top horizontal flow: Sensing -> Conditioning -> Decision Core*
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DiagramNodeBox(
                        block = blocks[0],
                        selected = selectedBlock.id == blocks[0].id,
                        accent = teal,
                        onClick = { selectedBlock = blocks[0] },
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = ResQTheme.colors.inkMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    DiagramNodeBox(
                        block = blocks[1],
                        selected = selectedBlock.id == blocks[1].id,
                        accent = teal,
                        onClick = { selectedBlock = blocks[1] },
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = ResQTheme.colors.inkMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    DiagramNodeBox(
                        block = blocks[2],
                        selected = selectedBlock.id == blocks[2].id,
                        accent = navy,
                        onClick = { selectedBlock = blocks[2] },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Vector branching connectors + dashed safety interlock
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val startX = w * 0.83f
                    val leftX = w * 0.16f
                    val midX = w * 0.50f
                    val rightX = w * 0.84f

                    // Main distribution spine from Decision Core*
                    drawLine(navy, Offset(startX, 0f), Offset(startX, h * 0.42f), 2.dp.toPx())
                    drawLine(navy, Offset(leftX, h * 0.42f), Offset(rightX, h * 0.42f), 2.dp.toPx())
                    drawLine(amber, Offset(leftX, h * 0.42f), Offset(leftX, h), 2.dp.toPx())
                    drawLine(navy, Offset(midX, h * 0.42f), Offset(midX, h), 2.dp.toPx())
                    drawLine(teal, Offset(rightX, h * 0.42f), Offset(rightX, h), 2.dp.toPx())

                    // Dashed safety interlock feedback from Override -> Energy Delivery
                    drawLine(
                        color = amber,
                        start = Offset(leftX + 18f, h * 0.78f),
                        end = Offset(midX - 18f, h * 0.78f),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )
                }

                // Bottom 3 branches
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DiagramNodeBox(
                        block = blocks[3],
                        selected = selectedBlock.id == blocks[3].id,
                        accent = amber,
                        onClick = { selectedBlock = blocks[3] },
                        modifier = Modifier.weight(1f)
                    )
                    DiagramNodeBox(
                        block = blocks[4],
                        selected = selectedBlock.id == blocks[4].id,
                        accent = navy,
                        onClick = { selectedBlock = blocks[4] },
                        modifier = Modifier.weight(1f)
                    )
                    DiagramNodeBox(
                        block = blocks[6],
                        selected = selectedBlock.id == blocks[6].id,
                        accent = teal,
                        onClick = { selectedBlock = blocks[6] },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Arrow from Energy Delivery -> Patch Electrodes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "↓  dashed line = safety interlock",
                            style = MaterialTheme.typography.labelSmall,
                            color = amber,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        DiagramNodeBox(
                            block = blocks[5],
                            selected = selectedBlock.id == blocks[5].id,
                            accent = ResQTheme.colors.ink,
                            onClick = { selectedBlock = blocks[5] },
                            modifier = Modifier.widthIn(min = 180.dp)
                        )
                    }
                }
            }
        }

        // Selected block detail panel
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("diagram_block_detail_card"),
            shape = RoundedCornerShape(14.dp),
            color = ResQTheme.colors.card,
            border = BorderStroke(1.2.dp, navy.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TelemetryTag(
                        label = selectedBlock.stageTag,
                        accent = navy,
                        tint = ResQTheme.colors.navyTint
                    )
                    if (selectedBlock.isAbstracted) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Outlined.Lock, null, tint = amber, modifier = Modifier.size(14.dp))
                            Text(
                                text = "ABSTRACTED BLOCK",
                                style = MaterialTheme.typography.labelSmall,
                                color = amber
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = selectedBlock.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = ResQTheme.colors.ink
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = selectedBlock.roleSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ResQTheme.colors.ink
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ResQTheme.colors.cardMuted
                ) {
                    Text(
                        text = if (selectedBlock.isAbstracted) stringResource(R.string.diagram_withheld_notice) else selectedBlock.interfaceNote,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoTelemetryFamily),
                        color = ResQTheme.colors.inkMuted,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DiagramNodeBox(
    block: DiagramBlockSpec,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clickable { onClick() }
            .testTag("diagram_node_${block.id}"),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) accent.copy(alpha = 0.14f) else ResQTheme.colors.cardMuted,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accent else ResQTheme.colors.hairline
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = block.title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = ResQTheme.colors.ink,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = block.shortSubtitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) accent else ResQTheme.colors.inkMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ConceptualPlacementCard() {
    var showSternal by remember { mutableStateOf(true) }
    var showStandardAed by remember { mutableStateOf(true) }

    val teal = ResQTheme.colors.teal
    val navy = ResQTheme.colors.navy
    val amber = ResQTheme.colors.amber
    val ink = ResQTheme.colors.ink
    val hairline = ResQTheme.colors.hairline

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ResQTheme.colors.card,
        border = BorderStroke(1.dp, hairline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Conceptual Thoracic Placement",
                style = MaterialTheme.typography.headlineSmall,
                color = ink
            )
            Text(
                text = "Comparing standard AED anterior-lateral pads vs. proposed Compact Sternal Form Factor.",
                style = MaterialTheme.typography.bodySmall,
                color = ResQTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = showStandardAed,
                    onClick = { showStandardAed = !showStandardAed },
                    label = { Text("Standard AED Pads") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ResQTheme.colors.navyTint),
                    modifier = Modifier.testTag("placement_toggle_aed")
                )
                FilterChip(
                    selected = showSternal,
                    onClick = { showSternal = !showSternal },
                    label = { Text("ZeroSeconds Sternal") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ResQTheme.colors.tealTint),
                    modifier = Modifier.testTag("placement_toggle_sternal")
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Torso schematic Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(ResQTheme.colors.chartBg, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(width = 240.dp, height = 260.dp)) {
                    val w = size.width
                    val h = size.height

                    // Simplified anatomical torso outline
                    val torso = Path().apply {
                        moveTo(w * 0.38f, h * 0.08f)
                        lineTo(w * 0.62f, h * 0.08f)
                        quadraticTo(w * 0.66f, h * 0.16f, w * 0.88f, h * 0.24f)
                        quadraticTo(w * 0.94f, h * 0.27f, w * 0.92f, h * 0.44f)
                        lineTo(w * 0.80f, h * 0.92f)
                        lineTo(w * 0.20f, h * 0.92f)
                        lineTo(w * 0.08f, h * 0.44f)
                        quadraticTo(w * 0.06f, h * 0.27f, w * 0.12f, h * 0.24f)
                        quadraticTo(w * 0.34f, h * 0.16f, w * 0.38f, h * 0.08f)
                        close()
                    }
                    drawPath(torso, color = hairline.copy(alpha = 0.25f))
                    drawPath(torso, color = ink.copy(alpha = 0.55f), style = Stroke(width = 2.dp.toPx()))

                    // Subtle sternum axis guide
                    drawLine(
                        color = hairline,
                        start = Offset(w * 0.50f, h * 0.18f),
                        end = Offset(w * 0.50f, h * 0.78f),
                        strokeWidth = 1.4.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                    )

                    // Standard AED anterior-lateral pads & current vector
                    if (showStandardAed) {
                        val rightUpper = Offset(w * 0.28f, h * 0.32f)
                        val leftLower = Offset(w * 0.72f, h * 0.60f)
                        drawLine(
                            color = navy.copy(alpha = 0.7f),
                            start = rightUpper,
                            end = leftLower,
                            strokeWidth = 2.2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                        )
                        drawRoundRect(
                            color = navy.copy(alpha = 0.22f),
                            topLeft = Offset(rightUpper.x - 20.dp.toPx(), rightUpper.y - 16.dp.toPx()),
                            size = Size(40.dp.toPx(), 32.dp.toPx()),
                            cornerRadius = CornerRadius(6.dp.toPx())
                        )
                        drawRoundRect(
                            color = navy,
                            topLeft = Offset(rightUpper.x - 20.dp.toPx(), rightUpper.y - 16.dp.toPx()),
                            size = Size(40.dp.toPx(), 32.dp.toPx()),
                            cornerRadius = CornerRadius(6.dp.toPx()),
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawRoundRect(
                            color = navy.copy(alpha = 0.22f),
                            topLeft = Offset(leftLower.x - 20.dp.toPx(), leftLower.y - 16.dp.toPx()),
                            size = Size(40.dp.toPx(), 32.dp.toPx()),
                            cornerRadius = CornerRadius(6.dp.toPx())
                        )
                        drawRoundRect(
                            color = navy,
                            topLeft = Offset(leftLower.x - 20.dp.toPx(), leftLower.y - 16.dp.toPx()),
                            size = Size(40.dp.toPx(), 32.dp.toPx()),
                            cornerRadius = CornerRadius(6.dp.toPx()),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }

                    // ZeroSeconds compact sternal-mounted concept
                    if (showSternal) {
                        val center = Offset(w * 0.50f, h * 0.44f)
                        drawRoundRect(
                            color = teal.copy(alpha = 0.24f),
                            topLeft = Offset(center.x - 24.dp.toPx(), center.y - 34.dp.toPx()),
                            size = Size(48.dp.toPx(), 68.dp.toPx()),
                            cornerRadius = CornerRadius(12.dp.toPx())
                        )
                        drawRoundRect(
                            color = teal,
                            topLeft = Offset(center.x - 24.dp.toPx(), center.y - 34.dp.toPx()),
                            size = Size(48.dp.toPx(), 68.dp.toPx()),
                            cornerRadius = CornerRadius(12.dp.toPx()),
                            style = Stroke(width = 2.4.dp.toPx())
                        )
                        // Question-zone ring highlighting open geometry research
                        drawCircle(
                            color = amber.copy(alpha = 0.8f),
                            radius = 38.dp.toPx(),
                            center = center,
                            style = Stroke(
                                width = 1.6.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f),
                                cap = StrokeCap.Round
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ResQTheme.colors.amberTint.copy(alpha = if (ResQTheme.colors.isDark) 0.4f else 0.6f)
            ) {
                Text(
                    text = "Open Research Question (OQ-01): Amber ring highlights the sternal-only current-path geometry zone requiring computational thoracic modeling against established anterior-lateral pads.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ink,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun DualUseOverviewCard() {
    var remoteMode by remember { mutableStateOf(false) }
    val accent = if (remoteMode) ResQTheme.colors.navy else ResQTheme.colors.teal
    val tint = if (remoteMode) ResQTheme.colors.navyTint else ResQTheme.colors.tealTint

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ResQTheme.colors.card,
        border = BorderStroke(1.dp, ResQTheme.colors.hairline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Dual-Use Deployment Overview",
                style = MaterialTheme.typography.headlineSmall,
                color = ResQTheme.colors.ink
            )
            Text(
                text = "High-level concept framing comparing terrestrial community deployment vs. long-duration remote operations.",
                style = MaterialTheme.typography.bodySmall,
                color = ResQTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !remoteMode,
                    onClick = { remoteMode = false },
                    leadingIcon = { Icon(Icons.Outlined.Public, null, Modifier.size(16.dp)) },
                    label = { Text("Earth Community") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ResQTheme.colors.tealTint),
                    modifier = Modifier.testTag("dualuse_earth_chip")
                )
                FilterChip(
                    selected = remoteMode,
                    onClick = { remoteMode = true },
                    leadingIcon = { Icon(Icons.Outlined.SatelliteAlt, null, Modifier.size(16.dp)) },
                    label = { Text("Long-Duration / Remote") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ResQTheme.colors.navyTint),
                    modifier = Modifier.testTag("dualuse_remote_chip")
                )
            }
            Spacer(modifier = Modifier.height(14.dp))

            val rows = if (!remoteMode) {
                listOf(
                    "Power Architecture" to "Compact rechargeable pack concept targeting everyday wearability.",
                    "Electrode Interface" to "Replaceable skin-compatible adhesive patches designed for routine comfort.",
                    "Alert Telemetry" to "Parallel cellular/network EMS dispatch packet with live location coordinates.",
                    "Validation Focus" to "Affordable manufacturing and CDSCO regulatory readiness for India."
                )
            } else {
                listOf(
                    "Power Architecture" to "Sealed environmental power envelope designed for extended autonomous standby.",
                    "Electrode Interface" to "Dry-contact electrode concepts explored for long-duration mission durability.",
                    "Alert Telemetry" to "Delay-tolerant asynchronous telemetry queueing during intermittent links.",
                    "Validation Focus" to "Extreme-environment reliability and abstracted safety redundancy."
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { (title, desc) ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = tint.copy(alpha = if (ResQTheme.colors.isDark) 0.35f else 0.45f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Outlined.Shield, null, tint = accent, modifier = Modifier.size(18.dp))
                            Column {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = ResQTheme.colors.ink
                                )
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ResQTheme.colors.inkMuted
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Concept-level overview only. Specific subsystem specifications are withheld pending formal review.",
                style = MaterialTheme.typography.labelSmall,
                color = ResQTheme.colors.inkMuted
            )
        }
    }
}
