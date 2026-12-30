package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.strings.appStrings
import com.example.ui.theme.LocalTurboColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.AppTab

@Composable
fun GlowCard(
    modifier: Modifier = Modifier,
    highlightBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val turbo = LocalTurboColors.current
    val shape = RoundedCornerShape(18.dp)
    val borderColor = if (highlightBorder) turbo.accentBorder else turbo.cardBorder

    Surface(
        modifier = modifier
            .then(
                if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier
            ),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = if (turbo.isDark) 2.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun NeonBadge(
    text: String,
    color: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            ),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        trailing?.invoke()
    }
}

@Composable
fun TurboGaugeButton(
    score: Int,
    isBoosting: Boolean,
    label: String,
    subLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val turbo = LocalTurboColors.current
    val primary = MaterialTheme.colorScheme.primary
    val targetColor by animateColorAsState(
        targetValue = when {
            isBoosting -> primary
            score >= 80 -> turbo.optimal
            score >= 60 -> turbo.warning
            else -> primary
        },
        animationSpec = tween(400),
        label = "gauge_color"
    )

    val animatedProgress by animateFloatAsState(
        targetValue = (score / 100f).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 90f),
        label = "gauge_progress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "boost_pulse")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "boost_spin"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.16f,
        targetValue = if (isBoosting) 0.50f else 0.30f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Box(
        modifier = modifier
            .size(196.dp)
            .clip(CircleShape)
            .clickable(enabled = !isBoosting, onClick = onClick)
            .testTag("one_tap_boost_button"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val diameter = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f)
            val strokePx = 11.dp.toPx()
            val radius = (diameter / 2f) - strokePx

            // Ambient radial glow behind gauge
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primary.copy(alpha = pulseAlpha),
                        Color.Transparent
                    ),
                    center = center,
                    radius = diameter * 0.52f
                ),
                radius = diameter * 0.52f,
                center = center
            )

            // Outer subtle ring
            drawCircle(
                color = turbo.cardBorder,
                radius = radius + strokePx * 0.55f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )

            // Background track
            val arcTopLeft = Offset(center.x - radius, center.y - radius)
            val arcSize = Size(radius * 2f, radius * 2f)
            drawArc(
                color = turbo.cardBorder.copy(alpha = 0.55f),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Active sweep arc
            if (isBoosting) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            primary.copy(alpha = 0.1f),
                            primary,
                            Color(0xFFFF6B2B),
                            primary.copy(alpha = 0.1f)
                        ),
                        center = center
                    ),
                    startAngle = spinAngle,
                    sweepAngle = 210f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            } else {
                drawArc(
                    brush = Brush.horizontalGradient(
                        colors = listOf(primary, targetColor)
                    ),
                    startAngle = 135f,
                    sweepAngle = 270f * animatedProgress,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }

            // Inner metallic core fill
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (turbo.isDark) {
                        listOf(Color(0xFF1D1014), Color(0xFF0E1016))
                    } else {
                        listOf(Color(0xFFFFFFFF), Color(0xFFF1F3F7))
                    },
                    center = center,
                    radius = radius - 14.dp.toPx()
                ),
                radius = radius - 14.dp.toPx(),
                center = center
            )
            drawCircle(
                color = primary.copy(alpha = if (isBoosting) 0.7f else 0.35f),
                radius = radius - 14.dp.toPx(),
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = label,
                tint = primary,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = if (isBoosting) "···" else "$score%",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = MonoFontFamily,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 11.sp,
                    letterSpacing = 0.8.sp
                ),
                color = primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun LiveMetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    detail: String,
    progress: Float? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val turbo = LocalTurboColors.current
    val shape = RoundedCornerShape(16.dp)

    Surface(
        modifier = modifier
            .then(if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, turbo.cardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (progress != null) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearGlowBar(progress = progress, color = accentColor, height = 5.dp)
            }
        }
    }
}

@Composable
fun LinearGlowBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp
) {
    val turbo = LocalTurboColors.current
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(turbo.cardBorder.copy(alpha = 0.5f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(clamped)
                .height(height)
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(
                        listOf(color.copy(alpha = 0.7f), color)
                    )
                )
        )
    }
}

@Composable
fun TelemetryLineChart(
    values: List<Float>,
    lineColor: Color,
    minValue: Float = 0f,
    maxValue: Float = 100f,
    unitSuffix: String = "%",
    emptyText: String,
    modifier: Modifier = Modifier
) {
    val turbo = LocalTurboColors.current

    if (values.size < 2) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(turbo.surfaceDeep)
                .border(1.dp, turbo.cardBorder, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Min ${"%.1f".format(values.minOrNull() ?: 0f)}$unitSuffix",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Latest ${"%.1f".format(values.last())}$unitSuffix",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = lineColor
            )
            Text(
                text = "Max ${"%.1f".format(values.maxOrNull() ?: 0f)}$unitSuffix",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(turbo.surfaceDeep)
                .border(1.dp, turbo.cardBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 8.dp, vertical = 14.dp)
        ) {
            val range = (maxValue - minValue).coerceAtLeast(1f)
            val stepX = size.width / (values.size - 1).coerceAtLeast(1)

            // Subtle horizontal reference grid
            for (i in 0..3) {
                val y = size.height * (i / 3f)
                drawLine(
                    color = turbo.cardBorder.copy(alpha = 0.45f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val linePath = Path()
            val fillPath = Path()

            values.forEachIndexed { index, v ->
                val x = index * stepX
                val normalized = ((v - minValue) / range).coerceIn(0f, 1f)
                val y = size.height - (normalized * size.height)
                if (index == 0) {
                    linePath.moveTo(x, y)
                    fillPath.moveTo(x, size.height)
                    fillPath.lineTo(x, y)
                } else {
                    linePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }
            fillPath.lineTo(size.width, size.height)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.30f), Color.Transparent)
                )
            )
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )

            // Highlight latest data point
            val lastNorm = ((values.last() - minValue) / range).coerceIn(0f, 1f)
            val lastY = size.height - (lastNorm * size.height)
            drawCircle(
                color = lineColor.copy(alpha = 0.35f),
                radius = 7.dp.toPx(),
                center = Offset(size.width, lastY)
            )
            drawCircle(
                color = lineColor,
                radius = 3.5.dp.toPx(),
                center = Offset(size.width, lastY)
            )
        }
    }
}

@Composable
fun TurboBottomBar(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    val s = appStrings()
    val turbo = LocalTurboColors.current
    val primary = MaterialTheme.colorScheme.primary

    Surface(
        color = if (turbo.isDark) Color(0xFF0C0E13) else MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                primary.copy(alpha = if (turbo.isDark) 0.45f else 0.25f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomTabItem(
                    label = s.navDashboard,
                    selected = currentTab == AppTab.DASHBOARD,
                    selectedIcon = Icons.Filled.Bolt,
                    unselectedIcon = Icons.Outlined.Bolt,
                    testTag = "nav_dashboard",
                    onClick = { onSelectTab(AppTab.DASHBOARD) }
                )
                BottomTabItem(
                    label = s.navFreeFire,
                    selected = currentTab == AppTab.FREE_FIRE,
                    selectedIcon = Icons.Filled.SportsEsports,
                    unselectedIcon = Icons.Outlined.SportsEsports,
                    testTag = "nav_free_fire",
                    onClick = { onSelectTab(AppTab.FREE_FIRE) }
                )
                BottomTabItem(
                    label = s.navMonitor,
                    selected = currentTab == AppTab.MONITOR,
                    selectedIcon = Icons.Filled.ShowChart,
                    unselectedIcon = Icons.Outlined.ShowChart,
                    testTag = "nav_monitor",
                    onClick = { onSelectTab(AppTab.MONITOR) }
                )
                BottomTabItem(
                    label = s.navSettings,
                    selected = currentTab == AppTab.SETTINGS,
                    selectedIcon = Icons.Filled.Settings,
                    unselectedIcon = Icons.Outlined.Settings,
                    testTag = "nav_settings",
                    onClick = { onSelectTab(AppTab.SETTINGS) }
                )
            }
        }
    }
}

@Composable
private fun BottomTabItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val inactive = MaterialTheme.colorScheme.onSurfaceVariant
    val tint by animateColorAsState(if (selected) primary else inactive, label = "tab_tint")

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (selected) primary.copy(alpha = 0.16f) else Color.Transparent)
                .padding(horizontal = 14.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
