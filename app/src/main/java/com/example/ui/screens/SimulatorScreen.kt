package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.content.SimScenario
import com.example.ui.components.TelemetryTag
import com.example.ui.theme.MonoTelemetryFamily
import com.example.ui.theme.ResQTheme
import com.example.ui.viewmodel.PipelineStage
import com.example.ui.viewmodel.SimulatorUiState
import com.example.util.ExportHelper
import java.util.Locale

@Composable
fun SimulatorScreen(
    state: SimulatorUiState,
    onSelectSubTab: (Int) -> Unit,
    onSelectScenario: (SimScenario) -> Unit,
    onSelectStageManual: (PipelineStage) -> Unit,
    onCancelOverride: () -> Unit,
    onReset: () -> Unit,
    onToggleBeep: () -> Unit,
    onToggleStreamRunning: () -> Unit,
    onClearLog: () -> Unit,
    onExportLogJson: () -> String,
    onExportStreamCsv: () -> String,
    onExportStreamJson: () -> String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ResQTheme.colors.canvas)
    ) {
        SecondaryTabRow(
            selectedTabIndex = state.activeSubTab,
            containerColor = ResQTheme.colors.card
        ) {
            Tab(
                selected = state.activeSubTab == 0,
                onClick = { onSelectSubTab(0) },
                modifier = Modifier.testTag("sim_tab_pipeline"),
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Outlined.MonitorHeart, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Pipeline Sandbox")
                    }
                }
            )
            Tab(
                selected = state.activeSubTab == 1,
                onClick = { onSelectSubTab(1) },
                modifier = Modifier.testTag("sim_tab_analytics"),
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Outlined.Analytics, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Advanced Analytics")
                    }
                }
            )
        }

        if (state.activeSubTab == 1) {
            SimulatorAnalyticsTab(
                state = state,
                onSelectScenario = onSelectScenario,
                onToggleRunning = onToggleStreamRunning,
                onExportCsv = onExportStreamCsv,
                onExportJson = onExportStreamJson
            )
        } else {
            PipelineSandboxContent(
                state = state,
                onSelectScenario = onSelectScenario,
                onSelectStageManual = onSelectStageManual,
                onCancelOverride = onCancelOverride,
                onReset = onReset,
                onToggleBeep = onToggleBeep,
                onClearLog = onClearLog,
                onExportLogJson = onExportLogJson
            )
        }
    }
}

@Composable
private fun PipelineSandboxContent(
    state: SimulatorUiState,
    onSelectScenario: (SimScenario) -> Unit,
    onSelectStageManual: (PipelineStage) -> Unit,
    onCancelOverride: () -> Unit,
    onReset: () -> Unit,
    onToggleBeep: () -> Unit,
    onClearLog: () -> Unit,
    onExportLogJson: () -> String
) {
    val context = LocalContext.current
    val teal = ResQTheme.colors.teal
    val navy = ResQTheme.colors.navy
    val amber = ResQTheme.colors.amber
    val danger = ResQTheme.colors.danger

    val waveColor by animateColorAsState(
        targetValue = when (state.scenario) {
            SimScenario.NORMAL_SINUS -> teal
            SimScenario.ARTIFACT -> amber
            SimScenario.SHOCKABLE_VF -> danger
        },
        label = "ecg_color"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Scenario Controls + Live ECG Plotter
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp),
                shape = RoundedCornerShape(16.dp),
                color = ResQTheme.colors.card,
                border = BorderStroke(1.dp, ResQTheme.colors.hairline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "4-Stage Pipeline Sandbox",
                                style = MaterialTheme.typography.headlineSmall,
                                color = ResQTheme.colors.ink
                            )
                            Text(
                                text = "Simulated Lead-II Proxy  ·  Not clinical data",
                                style = MaterialTheme.typography.labelSmall,
                                color = ResQTheme.colors.inkMuted
                            )
                        }
                        TelemetryTag(
                            label = "SIMULATION ONLY",
                            accent = amber,
                            tint = ResQTheme.colors.amberTint
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SimScenario.entries.forEach { sc ->
                            val selected = state.scenario == sc
                            val chipAccent = when (sc) {
                                SimScenario.NORMAL_SINUS -> teal
                                SimScenario.ARTIFACT -> amber
                                SimScenario.SHOCKABLE_VF -> danger
                            }
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectScenario(sc) },
                                label = { Text(sc.label, style = MaterialTheme.typography.labelLarge) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = chipAccent.copy(alpha = 0.16f),
                                    selectedLabelColor = chipAccent
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    selectedBorderColor = chipAccent
                                ),
                                modifier = Modifier.testTag("sim_scenario_${sc.id}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    // Live ECG Waveform Plotter (vector Canvas)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(144.dp)
                            .background(ResQTheme.colors.chartBg, RoundedCornerShape(10.dp))
                    ) {
                        val gridColor = ResQTheme.colors.chartGrid
                        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                            val w = size.width
                            val h = size.height
                            val step = 18.dp.toPx()
                            var gx = 0f
                            while (gx <= w) {
                                drawLine(gridColor.copy(alpha = 0.7f), Offset(gx, 0f), Offset(gx, h), 1f)
                                gx += step
                            }
                            var gy = 0f
                            while (gy <= h) {
                                drawLine(gridColor.copy(alpha = 0.7f), Offset(0f, gy), Offset(w, gy), 1f)
                                gy += step
                            }
                            val samples = state.ecgSamples
                            if (samples.size >= 2) {
                                val path = Path()
                                val dx = w / (samples.size - 1)
                                val mid = h * 0.56f
                                val amp = h * 0.42f
                                samples.forEachIndexed { idx, value ->
                                    val x = idx * dx
                                    val y = mid - value * amp
                                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                }
                                drawPath(
                                    path = path,
                                    color = waveColor,
                                    style = Stroke(
                                        width = 2.2.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                                val lastX = (samples.size - 1) * dx
                                val lastY = mid - samples.last() * amp
                                drawCircle(color = waveColor, radius = 4.dp.toPx(), center = Offset(lastX, lastY))
                            }
                        }
                        Text(
                            text = "${state.heartRateBpm} BPM  ·  ${"%.1f".format(Locale.US, state.spo2Percent)}% SpO2",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = waveColor,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        )
                    }
                }
            }
        }

        // Interactive 4-Stage Stepper Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PipelineStage.entries.forEach { st ->
                    val active = state.stage == st
                    val stageAccent = when (st) {
                        PipelineStage.WATCH -> teal
                        PipelineStage.THINK -> navy
                        PipelineStage.WARN -> amber
                        PipelineStage.ACT -> ResQTheme.colors.ink
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelectStageManual(st) }
                            .testTag("sim_stage_${st.code.lowercase()}"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) stageAccent.copy(alpha = 0.14f) else ResQTheme.colors.card,
                        border = BorderStroke(
                            if (active) 1.8.dp else 1.dp,
                            if (active) stageAccent else ResQTheme.colors.hairline
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "0${st.stepIndex + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) stageAccent else ResQTheme.colors.inkMuted
                            )
                            Text(
                                text = st.code,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (active) stageAccent else ResQTheme.colors.ink
                            )
                        }
                    }
                }
            }
        }

        // Stage Detail Cards (WATCH / THINK / WARN / ACT)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // WATCH — Teal
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ResQTheme.colors.card,
                    border = BorderStroke(1.dp, if (state.stage == PipelineStage.WATCH) teal else ResQTheme.colors.hairline)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TelemetryTag("STAGE 1 · WATCH", teal, ResQTheme.colors.tealTint)
                            Text("Multi-modal proxies", style = MaterialTheme.typography.labelSmall, color = ResQTheme.colors.inkMuted)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ReadoutTile("HEART RATE", "${state.heartRateBpm}", "bpm", teal, Modifier.weight(1f))
                            ReadoutTile("SpO2", "${"%.1f".format(Locale.US, state.spo2Percent)}", "%", navy, Modifier.weight(1f))
                            ReadoutTile("HRV", "${"%.0f".format(Locale.US, state.hrvMs)}", "ms", teal, Modifier.weight(1f))
                            ReadoutTile("MOTION", "${"%.2f".format(Locale.US, state.motionIndex)}", "g", amber, Modifier.weight(1f))
                        }
                    }
                }

                // THINK — Navy
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ResQTheme.colors.card,
                    border = BorderStroke(1.dp, if (state.stage == PipelineStage.THINK) navy else ResQTheme.colors.hairline)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TelemetryTag("STAGE 2 · THINK", navy, ResQTheme.colors.navyTint)
                            Text("SIMULATED INFERENCE", style = MaterialTheme.typography.labelSmall, color = ResQTheme.colors.inkMuted)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = state.scenario.edgeLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (state.scenario.isShockable) danger else ResQTheme.colors.ink
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = state.scenario.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = ResQTheme.colors.inkMuted
                        )
                    }
                }

                // WARN — Amber (15-second override countdown)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ResQTheme.colors.card,
                    border = BorderStroke(1.dp, if (state.stage == PipelineStage.WARN) amber else ResQTheme.colors.hairline)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TelemetryTag("STAGE 3 · WARN", amber, ResQTheme.colors.amberTint)
                            IconButton(
                                onClick = onToggleBeep,
                                modifier = Modifier.testTag("sim_beep_toggle")
                            ) {
                                Icon(
                                    imageVector = if (state.beepEnabled) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff,
                                    contentDescription = if (state.beepEnabled) "Mute warning beep" else "Enable warning beep",
                                    tint = if (state.beepEnabled) amber else ResQTheme.colors.inkMuted
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Countdown ring
                            Box(
                                modifier = Modifier.size(68.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val frac = (state.warnSecondsLeft / 15f).coerceIn(0f, 1f)
                                val trackColor = ResQTheme.colors.hairline
                                val ringColor = if (state.stage == PipelineStage.WARN) amber else ResQTheme.colors.inkMuted
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val stroke = 6.dp.toPx()
                                    drawArc(
                                        color = trackColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(stroke, cap = StrokeCap.Round),
                                        size = Size(size.width, size.height)
                                    )
                                    drawArc(
                                        color = ringColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f * frac,
                                        useCenter = false,
                                        style = Stroke(stroke, cap = StrokeCap.Round),
                                        size = Size(size.width, size.height)
                                    )
                                }
                                Text(
                                    text = "${state.warnSecondsLeft}s",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = MonoTelemetryFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (state.stage == PipelineStage.WARN) amber else ResQTheme.colors.ink
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = when {
                                        state.stage == PipelineStage.WARN -> "Override active — tap below to cancel simulated alert."
                                        state.overrideCancelled -> "Override acknowledged. Monitoring returned to baseline."
                                        else -> "Select 'Shockable VF (Simulated)' to test the 15s countdown."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ResQTheme.colors.inkMuted
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = onCancelOverride,
                                        enabled = state.stage == PipelineStage.WARN || state.stage == PipelineStage.ACT,
                                        colors = ButtonDefaults.buttonColors(containerColor = amber),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.testTag("sim_override_cancel_button")
                                    ) {
                                        Text("Cancel / I'm Conscious", style = MaterialTheme.typography.labelLarge)
                                    }
                                    OutlinedButton(
                                        onClick = onReset,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.testTag("sim_reset_button")
                                    ) {
                                        Icon(Icons.Outlined.Refresh, null, Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Reset")
                                    }
                                }
                            }
                        }
                    }
                }

                // ACT — Slate & Parallel EMS Preview
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ResQTheme.colors.card,
                    border = BorderStroke(
                        1.dp,
                        if (state.stage == PipelineStage.ACT) danger else ResQTheme.colors.hairline
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TelemetryTag(
                                "STAGE 4 · ACT",
                                if (state.stage == PipelineStage.ACT) danger else ResQTheme.colors.ink,
                                if (state.stage == PipelineStage.ACT) ResQTheme.colors.dangerTint else ResQTheme.colors.cardMuted
                            )
                            Text("SIMULATION ONLY", style = MaterialTheme.typography.labelSmall, color = ResQTheme.colors.inkMuted)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        if (state.stage == PipelineStage.ACT) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Outlined.WarningAmber, null, tint = danger, modifier = Modifier.size(20.dp))
                                Text(
                                    text = "Simulated Shock-Ready State Active",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = danger
                                )
                            }
                        } else {
                            Text(
                                text = "Standby — discharge interlock closed.",
                                style = MaterialTheme.typography.titleSmall,
                                color = ResQTheme.colors.ink
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            color = ResQTheme.colors.cardMuted,
                            border = BorderStroke(1.dp, ResQTheme.colors.hairline)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Outlined.LocationOn, null, tint = navy, modifier = Modifier.size(20.dp))
                                Column {
                                    Text(
                                        text = "PARALLEL EMS ALERT PREVIEW (MOCK)",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = navy
                                    )
                                    Text(
                                        text = "Coords: 28.6139° N, 77.2090° E  ·  TS: ${state.actAlertTimestamp ?: "Awaiting trigger"}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoTelemetryFamily),
                                        color = ResQTheme.colors.ink
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // On-body execution note
        item {
            Text(
                text = stringResource(R.string.sim_pipeline_note),
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoTelemetryFamily),
                color = ResQTheme.colors.teal,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .padding(horizontal = 4.dp)
            )
        }

        // Timestamped Event Log
        item {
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
                        Text(
                            text = "Event Log (${state.eventLog.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = ResQTheme.colors.ink
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = onClearLog,
                                modifier = Modifier.testTag("sim_log_clear")
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Clear event log", tint = ResQTheme.colors.inkMuted)
                            }
                            OutlinedButton(
                                onClick = {
                                    ExportHelper.shareText(
                                        context,
                                        "Project ResQ Event Log JSON",
                                        onExportLogJson(),
                                        "application/json"
                                    )
                                },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("sim_log_export_json")
                            ) {
                                Icon(Icons.Outlined.Download, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(stringResource(R.string.action_export_json))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    if (state.eventLog.isEmpty()) {
                        Text(
                            text = "No logged events yet. Trigger a scenario above to populate the timeline.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ResQTheme.colors.inkMuted,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    } else {
                        state.eventLog.take(12).forEachIndexed { idx, entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = entry.timestamp,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ResQTheme.colors.inkMuted
                                )
                                Text(
                                    text = entry.stage,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = when (entry.stage) {
                                        "WATCH" -> teal
                                        "THINK" -> navy
                                        "WARN" -> amber
                                        else -> danger
                                    },
                                    modifier = Modifier.width(44.dp)
                                )
                                Text(
                                    text = entry.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ResQTheme.colors.ink,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (idx < state.eventLog.take(12).lastIndex) {
                                HorizontalDivider(color = ResQTheme.colors.hairline.copy(alpha = 0.6f))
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
private fun ReadoutTile(
    label: String,
    value: String,
    unit: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = ResQTheme.colors.inkMuted
        )
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = MonoTelemetryFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accent
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall,
                color = ResQTheme.colors.inkMuted,
                modifier = Modifier.padding(bottom = 2.dp)
            )
        }
    }
}
