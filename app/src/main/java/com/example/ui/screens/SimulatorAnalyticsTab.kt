package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.SimScenario
import com.example.ui.components.TelemetryTag
import com.example.ui.theme.MonoTelemetryFamily
import com.example.ui.theme.ResQTheme
import com.example.ui.viewmodel.SensorStreamSample
import com.example.ui.viewmodel.SimulatorUiState
import com.example.util.ExportHelper
import java.util.Locale
import kotlin.math.roundToInt

private enum class AnalyticsWindow(val label: String, val maxSamples: Int) {
    W15("15s", 30),
    W24("24s", 48),
    W36("36s", 72)
}

@Composable
fun SimulatorAnalyticsTab(
    state: SimulatorUiState,
    onSelectScenario: (SimScenario) -> Unit,
    onToggleRunning: () -> Unit,
    onExportCsv: () -> String,
    onExportJson: () -> String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showHrv by remember { mutableStateOf(true) }
    var showSpo2 by remember { mutableStateOf(true) }
    var showMotion by remember { mutableStateOf(true) }
    var selectedWindow by remember { mutableStateOf(AnalyticsWindow.W24) }
    var scrubbedFraction by remember { mutableStateOf<Float?>(null) }

    val samples = remember(state.streamHistory, selectedWindow) {
        state.streamHistory.takeLast(selectedWindow.maxSamples)
    }

    val scrubbedIndex = remember(scrubbedFraction, samples.size) {
        val f = scrubbedFraction
        if (f == null || samples.isEmpty()) null
        else (f * (samples.size - 1)).roundToInt().coerceIn(0, samples.lastIndex)
    }
    val inspectedSample = scrubbedIndex?.let { samples.getOrNull(it) } ?: samples.lastOrNull()

    val avgHrv = remember(samples) { if (samples.isEmpty()) 0f else samples.map { it.hrvRmssdMs }.average().toFloat() }
    val minHrv = remember(samples) { samples.minOfOrNull { it.hrvRmssdMs } ?: 0f }
    val maxHrv = remember(samples) { samples.maxOfOrNull { it.hrvRmssdMs } ?: 0f }
    val spo2Delta = remember(samples) {
        if (samples.size < 2) 0f else samples.last().spo2Percent - samples.first().spo2Percent
    }
    val peakMotion = remember(samples) { samples.maxOfOrNull { it.motionIndex } ?: 0f }
    val avgSqi = remember(samples) { if (samples.isEmpty()) 0f else samples.map { it.signalQuality }.average().toFloat() }

    val teal = ResQTheme.colors.teal
    val navy = ResQTheme.colors.navy
    val amber = ResQTheme.colors.amber
    val danger = ResQTheme.colors.danger

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ResQTheme.colors.canvas),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Quick scenario switcher + Pause/Resume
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Multi-Stream Sensor Analytics",
                                style = MaterialTheme.typography.headlineSmall,
                                color = ResQTheme.colors.ink
                            )
                            Text(
                                text = "Real-time vector telemetry  ·  Simulated streams",
                                style = MaterialTheme.typography.labelSmall,
                                color = ResQTheme.colors.inkMuted
                            )
                        }
                        OutlinedButton(
                            onClick = onToggleRunning,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("analytics_play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (state.isStreamRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                contentDescription = null,
                                tint = if (state.isStreamRunning) ResQTheme.colors.navy else ResQTheme.colors.teal,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (state.isStreamRunning) "Pause" else "Resume",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SimScenario.entries.forEach { sc ->
                            val selected = state.scenario == sc
                            val chipColor = when (sc) {
                                SimScenario.NORMAL_SINUS -> teal
                                SimScenario.ARTIFACT -> amber
                                SimScenario.SHOCKABLE_VF -> danger
                            }
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    scrubbedFraction = null
                                    onSelectScenario(sc)
                                },
                                label = { Text(sc.shortLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = chipColor.copy(alpha = 0.18f),
                                    selectedLabelColor = chipColor
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    selectedBorderColor = chipColor
                                ),
                                modifier = Modifier.testTag("analytics_scenario_${sc.id}")
                            )
                        }
                    }
                }
            }
        }

        // Interactive Multi-Stream Vector Chart Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .testTag("analytics_vector_chart_card"),
                shape = RoundedCornerShape(16.dp),
                color = ResQTheme.colors.card,
                border = BorderStroke(1.dp, ResQTheme.colors.hairline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Series Toggle Chips + Window Selector
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StreamLegendToggle(
                            label = "HRV (ms)",
                            color = teal,
                            active = showHrv,
                            onClick = { showHrv = !showHrv },
                            testTag = "toggle_stream_hrv"
                        )
                        StreamLegendToggle(
                            label = "SpO2 (%)",
                            color = navy,
                            active = showSpo2,
                            onClick = { showSpo2 = !showSpo2 },
                            testTag = "toggle_stream_spo2"
                        )
                        StreamLegendToggle(
                            label = "Motion",
                            color = amber,
                            active = showMotion,
                            onClick = { showMotion = !showMotion },
                            testTag = "toggle_stream_motion"
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.TouchApp,
                                contentDescription = null,
                                tint = ResQTheme.colors.inkMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (scrubbedIndex != null) "Inspecting sample #${inspectedSample?.index}" else "Tap or drag chart to inspect",
                                style = MaterialTheme.typography.labelSmall,
                                color = ResQTheme.colors.inkMuted
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            AnalyticsWindow.entries.forEach { win ->
                                val active = selectedWindow == win
                                Surface(
                                    onClick = {
                                        selectedWindow = win
                                        scrubbedFraction = null
                                    },
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (active) ResQTheme.colors.navyTint else ResQTheme.colors.cardMuted,
                                    border = BorderStroke(
                                        0.75.dp,
                                        if (active) navy else ResQTheme.colors.hairline
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("analytics_window_${win.label}")
                                ) {
                                    Text(
                                        text = win.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (active) navy else ResQTheme.colors.inkMuted,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Vector Multi-Stream Chart Canvas
                    InteractiveMultiStreamVectorChart(
                        samples = samples,
                        showHrv = showHrv,
                        showSpo2 = showSpo2,
                        showMotion = showMotion,
                        scrubbedIndex = scrubbedIndex,
                        onScrubFraction = { frac -> scrubbedFraction = frac },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(256.dp)
                    )

                    // Time Axis Labels
                    if (samples.size >= 2) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, start = 4.dp, end = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = samples.first().timeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = ResQTheme.colors.inkMuted
                            )
                            Text(
                                text = samples[samples.size / 2].timeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = ResQTheme.colors.inkMuted
                            )
                            Text(
                                text = samples.last().timeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = ResQTheme.colors.inkMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Live / Scrubbed Sample Inspector Strip
                    inspectedSample?.let { s ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("analytics_inspector_card"),
                            shape = RoundedCornerShape(10.dp),
                            color = ResQTheme.colors.cardMuted,
                            border = BorderStroke(
                                1.dp,
                                if (scrubbedIndex != null) navy.copy(alpha = 0.5f) else ResQTheme.colors.hairline
                            )
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        TelemetryTag(
                                            label = if (scrubbedIndex != null) "PINNED @ ${s.timeLabel}" else "LIVE @ ${s.timeLabel}",
                                            accent = if (s.scenario == SimScenario.SHOCKABLE_VF) danger else navy,
                                            tint = if (s.scenario == SimScenario.SHOCKABLE_VF) ResQTheme.colors.dangerTint else ResQTheme.colors.navyTint
                                        )
                                        Text(
                                            text = s.scenario.shortLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ResQTheme.colors.inkMuted
                                        )
                                    }
                                    if (scrubbedIndex != null) {
                                        IconButton(
                                            onClick = { scrubbedFraction = null },
                                            modifier = Modifier.testTag("analytics_clear_pin")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Close,
                                                contentDescription = "Clear pinned sample",
                                                tint = ResQTheme.colors.inkMuted,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    InspectorMetric("HRV", "${"%.1f".format(Locale.US, s.hrvRmssdMs)} ms", teal)
                                    InspectorMetric("SpO2", "${"%.1f".format(Locale.US, s.spo2Percent)}%", navy)
                                    InspectorMetric("MOTION", "${"%.2f".format(Locale.US, s.motionIndex)} g", amber)
                                    InspectorMetric("HR", "${s.heartRateBpm} bpm", ResQTheme.colors.ink)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Statistical Diagnostics Grid
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnalyticsStatCard(
                        title = "HRV VARIABILITY",
                        value = "${"%.1f".format(Locale.US, avgHrv)} ms",
                        detail = "Min ${"%.0f".format(Locale.US, minHrv)}  ·  Max ${"%.0f".format(Locale.US, maxHrv)} ms",
                        accent = teal,
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsStatCard(
                        title = "SpO2 TREND",
                        value = "${if (spo2Delta >= 0) "+" else ""}${"%.1f".format(Locale.US, spo2Delta)}%",
                        detail = "Ref floor: 92.0% threshold",
                        accent = if ((inspectedSample?.spo2Percent ?: 98f) < 92f) danger else navy,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnalyticsStatCard(
                        title = "PEAK MOTION",
                        value = "${"%.2f".format(Locale.US, peakMotion)} g",
                        detail = if (peakMotion >= 0.45f) "Artifact gate triggered" else "Low movement baseline",
                        accent = amber,
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsStatCard(
                        title = "SIGNAL QUALITY",
                        value = "${"%.0f".format(Locale.US, avgSqi)}%",
                        detail = "Composite window SQI (sim)",
                        accent = if (avgSqi >= 80f) teal else amber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Export Stream Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp),
                shape = RoundedCornerShape(14.dp),
                color = ResQTheme.colors.card,
                border = BorderStroke(1.dp, ResQTheme.colors.hairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Export Stream Buffer",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = ResQTheme.colors.ink
                        )
                        Text(
                            text = "${samples.size} samples (simulated telemetry only)",
                            style = MaterialTheme.typography.bodySmall,
                            color = ResQTheme.colors.inkMuted
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                ExportHelper.shareText(
                                    context,
                                    "Project ResQ Analytics CSV",
                                    onExportCsv(),
                                    "text/csv"
                                )
                            },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("analytics_export_csv")
                        ) {
                            Icon(Icons.Outlined.Download, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("CSV")
                        }
                        OutlinedButton(
                            onClick = {
                                ExportHelper.shareText(
                                    context,
                                    "Project ResQ Analytics JSON",
                                    onExportJson(),
                                    "application/json"
                                )
                            },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("analytics_export_json")
                        ) {
                            Icon(Icons.Outlined.Download, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("JSON")
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun InteractiveMultiStreamVectorChart(
    samples: List<SensorStreamSample>,
    showHrv: Boolean,
    showSpo2: Boolean,
    showMotion: Boolean,
    scrubbedIndex: Int?,
    onScrubFraction: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val gridColor = ResQTheme.colors.chartGrid
    val chartBg = ResQTheme.colors.chartBg
    val borderColor = ResQTheme.colors.hairline
    val teal = ResQTheme.colors.teal
    val navy = ResQTheme.colors.navy
    val amber = ResQTheme.colors.amber
    val inkMuted = ResQTheme.colors.inkMuted

    Box(
        modifier = modifier
            .background(chartBg, RoundedCornerShape(12.dp))
            .pointerInput(samples.size) {
                detectTapGestures { offset ->
                    val frac = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onScrubFraction(frac)
                }
            }
            .pointerInput(samples.size) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val frac = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onScrubFraction(frac)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 12.dp)) {
            val w = size.width
            val h = size.height

            // Subtle border frame
            drawRect(
                color = borderColor.copy(alpha = 0.6f),
                style = Stroke(width = 1.dp.toPx())
            )

            // Horizontal & vertical clinical gridlines
            for (i in 1..3) {
                val y = h * i / 4f
                drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
            }
            for (i in 1..5) {
                val x = w * i / 6f
                drawLine(gridColor.copy(alpha = 0.65f), Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
            }

            if (samples.size < 2) return@Canvas
            val stepX = w / (samples.size - 1).coerceAtLeast(1)

            // Reference SpO2 92% hypoxia threshold line (normalized 78%..100%)
            if (showSpo2) {
                val spo2FloorNorm = (92f - 78f) / 22f
                val floorY = h * (1f - spo2FloorNorm)
                drawLine(
                    color = navy.copy(alpha = 0.45f),
                    start = Offset(0f, floorY),
                    end = Offset(w, floorY),
                    strokeWidth = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
            }

            // Motion Artifact Index (0.0 .. 1.0) — amber area/bars at bottom
            if (showMotion) {
                val motionPath = Path().apply {
                    moveTo(0f, h)
                    samples.forEachIndexed { i, s ->
                        val x = i * stepX
                        val y = h * (1f - s.motionIndex.coerceIn(0f, 1f))
                        lineTo(x, y)
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(
                    path = motionPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(amber.copy(alpha = 0.36f), amber.copy(alpha = 0.05f))
                    )
                )
                val motionStroke = Path().apply {
                    samples.forEachIndexed { i, s ->
                        val x = i * stepX
                        val y = h * (1f - s.motionIndex.coerceIn(0f, 1f))
                        if (i == 0) moveTo(x, y) else lineTo(x, y)
                    }
                }
                drawPath(
                    path = motionStroke,
                    color = amber,
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // HRV (0 .. 85 ms) — teal vector curve
            if (showHrv) {
                val hrvPath = Path().apply {
                    samples.forEachIndexed { i, s ->
                        val x = i * stepX
                        val norm = (s.hrvRmssdMs / 85f).coerceIn(0f, 1f)
                        val y = h * (1f - norm)
                        if (i == 0) moveTo(x, y) else {
                            val prevX = (i - 1) * stepX
                            val prevNorm = (samples[i - 1].hrvRmssdMs / 85f).coerceIn(0f, 1f)
                            val prevY = h * (1f - prevNorm)
                            val midX = (prevX + x) / 2f
                            cubicTo(midX, prevY, midX, y, x, y)
                        }
                    }
                }
                drawPath(
                    path = hrvPath,
                    color = teal,
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // SpO2 (78 .. 100 %) — navy vector curve
            if (showSpo2) {
                val spo2Path = Path().apply {
                    samples.forEachIndexed { i, s ->
                        val x = i * stepX
                        val norm = ((s.spo2Percent - 78f) / 22f).coerceIn(0f, 1f)
                        val y = h * (1f - norm)
                        if (i == 0) moveTo(x, y) else {
                            val prevX = (i - 1) * stepX
                            val prevNorm = ((samples[i - 1].spo2Percent - 78f) / 22f).coerceIn(0f, 1f)
                            val prevY = h * (1f - prevNorm)
                            val midX = (prevX + x) / 2f
                            cubicTo(midX, prevY, midX, y, x, y)
                        }
                    }
                }
                drawPath(
                    path = spo2Path,
                    color = navy,
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // Interactive scrub crosshair + sample highlight rings
            val idx = scrubbedIndex ?: samples.lastIndex
            val cx = idx * stepX
            val s = samples[idx]

            drawLine(
                color = inkMuted.copy(alpha = if (scrubbedIndex != null) 0.9f else 0.3f),
                start = Offset(cx, 0f),
                end = Offset(cx, h),
                strokeWidth = 1.4.dp.toPx(),
                pathEffect = if (scrubbedIndex != null) null else PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
            )

            if (showHrv) {
                val y = h * (1f - (s.hrvRmssdMs / 85f).coerceIn(0f, 1f))
                drawCircle(color = chartBg, radius = 6.dp.toPx(), center = Offset(cx, y))
                drawCircle(color = teal, radius = 4.2.dp.toPx(), center = Offset(cx, y))
            }
            if (showSpo2) {
                val y = h * (1f - ((s.spo2Percent - 78f) / 22f).coerceIn(0f, 1f))
                drawCircle(color = chartBg, radius = 6.dp.toPx(), center = Offset(cx, y))
                drawCircle(color = navy, radius = 4.2.dp.toPx(), center = Offset(cx, y))
            }
            if (showMotion) {
                val y = h * (1f - s.motionIndex.coerceIn(0f, 1f))
                drawCircle(color = chartBg, radius = 5.5.dp.toPx(), center = Offset(cx, y))
                drawCircle(color = amber, radius = 3.6.dp.toPx(), center = Offset(cx, y))
            }
        }

        // Subtle axis corner labels
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Text(
                text = "100% / 85ms / 1.0g",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = ResQTheme.colors.inkMuted.copy(alpha = 0.75f)
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Text(
                text = "78% / 0ms / 0.0g",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = ResQTheme.colors.inkMuted.copy(alpha = 0.75f)
            )
        }
    }
}

@Composable
private fun StreamLegendToggle(
    label: String,
    color: Color,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    FilterChip(
        selected = active,
        onClick = onClick,
        leadingIcon = {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .background(if (active) color else color.copy(alpha = 0.3f), CircleShape)
            )
        },
        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = color.copy(alpha = 0.14f),
            selectedLabelColor = ResQTheme.colors.ink
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = active,
            selectedBorderColor = color.copy(alpha = 0.7f)
        ),
        modifier = Modifier.testTag(testTag)
    )
}

@Composable
private fun InspectorMetric(label: String, value: String, accent: Color) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ResQTheme.colors.inkMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = MonoTelemetryFamily,
                fontWeight = FontWeight.Bold
            ),
            color = accent
        )
    }
}

@Composable
private fun AnalyticsStatCard(
    title: String,
    value: String,
    detail: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = ResQTheme.colors.card,
        border = BorderStroke(1.dp, ResQTheme.colors.hairline)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = ResQTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = MonoTelemetryFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accent
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = ResQTheme.colors.inkMuted
            )
        }
    }
}
