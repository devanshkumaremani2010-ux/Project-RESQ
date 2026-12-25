package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.ResQTheme
import com.example.ui.viewmodel.SearchHit

/**
 * Circular pulse-line badge motif (no literal heart shape).
 */
@Composable
fun PulseLogoBadge(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    ringColor: Color = ResQTheme.colors.navy,
    pulseColor: Color = ResQTheme.colors.teal,
    backgroundColor: Color = ResQTheme.colors.card
) {
    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = backgroundColor,
        border = BorderStroke(1.5.dp, ringColor)
    ) {
        Canvas(modifier = Modifier.padding(4.dp)) {
            val w = this.size.width
            val h = this.size.height
            val midY = h * 0.52f
            val path = Path().apply {
                moveTo(w * 0.04f, midY)
                lineTo(w * 0.24f, midY)
                lineTo(w * 0.34f, midY - h * 0.16f)
                lineTo(w * 0.43f, midY + h * 0.08f)
                lineTo(w * 0.52f, midY - h * 0.36f)
                lineTo(w * 0.62f, midY + h * 0.34f)
                lineTo(w * 0.72f, midY - h * 0.10f)
                lineTo(w * 0.80f, midY)
                lineTo(w * 0.96f, midY)
            }
            drawPath(
                path = path,
                color = pulseColor,
                style = Stroke(
                    width = (size.value * 0.06f).dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}

@Composable
fun PulseSectionDivider(modifier: Modifier = Modifier) {
    val lineColor = ResQTheme.colors.hairline
    val pulseColor = ResQTheme.colors.teal
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = lineColor)
        Canvas(
            modifier = Modifier
                .width(56.dp)
                .height(18.dp)
                .padding(horizontal = 6.dp)
        ) {
            val w = size.width
            val h = size.height
            val mid = h / 2f
            val path = Path().apply {
                moveTo(0f, mid)
                lineTo(w * 0.22f, mid)
                lineTo(w * 0.36f, mid - h * 0.28f)
                lineTo(w * 0.48f, mid + h * 0.40f)
                lineTo(w * 0.60f, mid - h * 0.42f)
                lineTo(w * 0.72f, mid + h * 0.15f)
                lineTo(w * 0.82f, mid)
                lineTo(w, mid)
            }
            drawPath(
                path = path,
                color = pulseColor,
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
        HorizontalDivider(modifier = Modifier.weight(1f), color = lineColor)
    }
}

@Composable
fun DisclaimerPill(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ResQTheme.colors.amberTint.copy(alpha = if (ResQTheme.colors.isDark) 0.55f else 0.72f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, ResQTheme.colors.amber.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = "Disclaimer",
                tint = ResQTheme.colors.amber,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.disclaimer_banner),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = ResQTheme.colors.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun OnlineStatusBadge(
    isOnline: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (isOnline) ResQTheme.colors.tealTint else ResQTheme.colors.amberTint,
        label = "status_bg"
    )
    val fgColor by animateColorAsState(
        targetValue = if (isOnline) ResQTheme.colors.teal else ResQTheme.colors.amber,
        label = "status_fg"
    )
    Surface(
        modifier = modifier.testTag("network_status_badge"),
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(1.dp, fgColor.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isOnline) Icons.Outlined.Wifi else Icons.Outlined.WifiOff,
                contentDescription = if (isOnline) "Online" else "Offline",
                tint = fgColor,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = if (isOnline) stringResource(R.string.status_online) else stringResource(R.string.status_offline),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = fgColor
            )
        }
    }
}

@Composable
fun GlobalSearchDialog(
    query: String,
    hits: List<SearchHit>,
    onQueryChange: (String) -> Unit,
    onSelectHit: (SearchHit) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .heightIn(max = 520.dp),
            shape = RoundedCornerShape(16.dp),
            color = ResQTheme.colors.card,
            border = BorderStroke(1.dp, ResQTheme.colors.hairline),
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Search Project ResQ",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ResQTheme.colors.ink
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close search",
                            tint = ResQTheme.colors.inkMuted
                        )
                    }
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("global_search_input"),
                    placeholder = {
                        Text(
                            text = "Search paper, simulator, diagrams, open questions...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = ResQTheme.colors.navy
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "${hits.size} RESULT${if (hits.size == 1) "" else "S"}  ·  CTRL+K",
                    style = MaterialTheme.typography.labelSmall,
                    color = ResQTheme.colors.inkMuted
                )
                Spacer(modifier = Modifier.height(6.dp))
                if (hits.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No matching entries found for \"$query\".",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ResQTheme.colors.inkMuted
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(hits, key = { it.id }) { hit ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectHit(hit) }
                                    .testTag("search_hit_${hit.id}"),
                                shape = RoundedCornerShape(10.dp),
                                color = ResQTheme.colors.cardMuted,
                                border = BorderStroke(1.dp, ResQTheme.colors.hairline)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = ResQTheme.colors.navyTint
                                        ) {
                                            Text(
                                                text = hit.badge.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ResQTheme.colors.navy,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = hit.tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ResQTheme.colors.inkMuted
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = hit.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = ResQTheme.colors.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = hit.snippet,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ResQTheme.colors.inkMuted,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TelemetryTag(
    label: String,
    accent: Color,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = tint,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(0.5.dp, accent.copy(alpha = 0.35f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = accent,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

/**
 * Tiny helper for crisp subtle grid backgrounds on academic cards.
 */
@Composable
fun ClinicalGridHeaderAccent(
    modifier: Modifier = Modifier,
    color: Color = ResQTheme.colors.chartGrid
) {
    Canvas(modifier = modifier) {
        val step = 18.dp.toPx()
        var x = 0f
        while (x <= size.width) {
            drawLine(color = color, start = Offset(x, 0f), end = Offset(x, size.height), strokeWidth = 1f)
            x += step
        }
        var y = 0f
        while (y <= size.height) {
            drawLine(color = color, start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = 1f)
            y += step
        }
    }
}
