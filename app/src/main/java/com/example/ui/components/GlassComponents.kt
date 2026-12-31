package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppTab
import com.example.ui.theme.CanvasLightEnd
import com.example.ui.theme.CanvasLightMid
import com.example.ui.theme.CanvasLightStart
import com.example.ui.theme.ChilliCrimson
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassBorderMint
import com.example.ui.theme.GlassCardFill
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.TurmericAmber

/**
 * Ambient botanical background with soft emerald and warm sunlit glow blobs so
 * frosted glass cards have subtle depth behind them.
 */
@Composable
fun BotanicalAmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(CanvasLightStart, CanvasLightMid, CanvasLightEnd)
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x3822C55E), Color.Transparent),
                        center = Offset(size.width * 0.9f, size.height * 0.08f),
                        radius = size.width * 0.7f
                    ),
                    radius = size.width * 0.7f,
                    center = Offset(size.width * 0.9f, size.height * 0.08f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x28D92D20), Color.Transparent),
                        center = Offset(size.width * 0.08f, size.height * 0.36f),
                        radius = size.width * 0.55f
                    ),
                    radius = size.width * 0.55f,
                    center = Offset(size.width * 0.08f, size.height * 0.36f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x290284C7), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.78f),
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.85f, size.height * 0.78f)
                )
            },
        content = content
    )
}

/**
 * Frosted glassmorphic card container with delicate gradient hairline border and soft shadow.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    fillAlpha: Float = 0.82f,
    tintColor: Color = Color.White,
    borderBrush: Brush = Brush.linearGradient(
        colors = listOf(GlassBorderLight, GlassBorderMint, GlassBorderLight)
    ),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = EmeraldPrimary.copy(alpha = 0.08f),
                spotColor = EmeraldPrimary.copy(alpha = 0.12f)
            )
            .clip(shape)
            .background(tintColor.copy(alpha = fillAlpha))
            .border(width = 1.2.dp, brush = borderBrush, shape = shape),
        content = content
    )
}

/**
 * Animated circular health score gauge (0..100).
 */
@Composable
fun HealthScoreGauge(
    score: Int,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp
) {
    val clampedScore = score.coerceIn(0, 100)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedScore / 100f,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "health_score_arc"
    )
    val arcColor = when {
        clampedScore >= 75 -> EmeraldPrimary
        clampedScore >= 45 -> TurmericAmber
        else -> ChilliCrimson
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 8.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(this.size.width - strokeWidth, this.size.height - strokeWidth)
            drawArc(
                color = arcColor.copy(alpha = 0.16f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = arcColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$clampedScore",
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = arcColor,
                lineHeight = 24.sp
            )
            Text(
                text = "/100",
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted,
                fontSize = 10.sp
            )
        }
    }
}

/**
 * Animated camera viewfinder brackets + optional sweeping scan laser beam.
 */
@Composable
fun ScannerViewfinderOverlay(
    isScanning: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scan_line")
    val lineFraction by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line_y"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bracket_alpha"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val pad = 20.dp.toPx()
        val cornerLen = 28.dp.toPx()
        val stroke = 3.5.dp.toPx()
        val bracketColor = Color.White.copy(alpha = if (isScanning) pulseAlpha else 0.9f)

        // Top-left bracket
        drawLine(bracketColor, Offset(pad, pad), Offset(pad + cornerLen, pad), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(pad, pad), Offset(pad, pad + cornerLen), stroke, StrokeCap.Round)
        // Top-right bracket
        drawLine(bracketColor, Offset(size.width - pad, pad), Offset(size.width - pad - cornerLen, pad), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(size.width - pad, pad), Offset(size.width - pad, pad + cornerLen), stroke, StrokeCap.Round)
        // Bottom-left bracket
        drawLine(bracketColor, Offset(pad, size.height - pad), Offset(pad + cornerLen, size.height - pad), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(pad, size.height - pad), Offset(pad, size.height - pad - cornerLen), stroke, StrokeCap.Round)
        // Bottom-right bracket
        drawLine(bracketColor, Offset(size.width - pad, size.height - pad), Offset(size.width - pad - cornerLen, size.height - pad), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(size.width - pad, size.height - pad), Offset(size.width - pad, size.height - pad - cornerLen), stroke, StrokeCap.Round)

        if (isScanning) {
            val y = size.height * lineFraction
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, EmeraldBright.copy(alpha = 0.45f), Color.Transparent),
                    startY = y - 26.dp.toPx(),
                    endY = y + 26.dp.toPx()
                ),
                topLeft = Offset(pad, y - 26.dp.toPx()),
                size = Size(size.width - pad * 2, 52.dp.toPx()),
                cornerRadius = CornerRadius(10.dp.toPx())
            )
            drawLine(
                color = Color(0xFF86EFAC),
                start = Offset(pad + 6.dp.toPx(), y),
                end = Offset(size.width - pad - 6.dp.toPx(), y),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Floating glassmorphic bottom pill navigation bar with smooth spring selection.
 */
@Composable
fun FloatingGlassBottomBar(
    selectedTab: AppTab,
    historyCount: Int,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = GlassCardFill.copy(alpha = 0.92f),
            shadowElevation = 14.dp,
            border = BorderStroke(
                width = 1.2.dp,
                brush = Brush.horizontalGradient(
                    listOf(GlassBorderLight, GlassBorderMint, GlassBorderLight)
                )
            )
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FloatingNavItem(
                    label = "Scan",
                    selected = selectedTab == AppTab.SCAN,
                    selectedIcon = Icons.Filled.DocumentScanner,
                    unselectedIcon = Icons.Outlined.DocumentScanner,
                    badgeCount = 0,
                    testTag = "nav_tab_scan",
                    onClick = { onSelectTab(AppTab.SCAN) }
                )
                FloatingNavItem(
                    label = "Weather",
                    selected = selectedTab == AppTab.WEATHER,
                    selectedIcon = Icons.Filled.Cloud,
                    unselectedIcon = Icons.Outlined.Cloud,
                    badgeCount = 0,
                    testTag = "nav_tab_weather",
                    onClick = { onSelectTab(AppTab.WEATHER) }
                )
                FloatingNavItem(
                    label = "History",
                    selected = selectedTab == AppTab.HISTORY,
                    selectedIcon = Icons.Filled.History,
                    unselectedIcon = Icons.Outlined.History,
                    badgeCount = historyCount,
                    testTag = "nav_tab_history",
                    onClick = { onSelectTab(AppTab.HISTORY) }
                )
            }
        }
    }
}

@Composable
private fun FloatingNavItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    badgeCount: Int,
    testTag: String,
    onClick: () -> Unit
) {
    val pillPadding by animateDpAsState(
        targetValue = if (selected) 18.dp else 14.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "nav_pill_pad"
    )
    val bgColor = if (selected) EmeraldContainer else Color.Transparent
    val contentColor = if (selected) EmeraldPrimary else InkMuted

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .testTag(testTag)
            .height(48.dp)
            .padding(horizontal = pillPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
            if (badgeCount > 0 && !selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(ChilliCrimson)
                )
            }
        }
        if (selected) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}
