package com.weatherapp.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.absoluteValue
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    elevation: Float = with(LocalDensity.current) { 8.dp.toPx() },
    cornerRadius: Float = with(LocalDensity.current) { 24.dp.toPx() },
    tintColor: Color = Color.White.copy(alpha = 0.08f),
    borderColor: Color = Color.White.copy(alpha = 0.18f),
    content: @Composable () -> Unit
) {
    val animatedElevation by remember { mutableStateOf(elevation) }
    val cornerRadiusDp = with(LocalDensity.current) { cornerRadius.toDp() }
    val shape = RoundedCornerShape(cornerRadiusDp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        tintColor.copy(alpha = 0.12f),
                        tintColor.copy(alpha = 0.04f),
                        Color.Transparent
                    )
                )
            )
            .clip(shape)
            .border(1.dp, borderColor, shape)
    ) {
        LiquidGlassBackground(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape),
            cornerRadius = cornerRadius,
            elevation = animatedElevation
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(Color.White.copy(alpha = 0.03f))
        ) {
            content()
        }
    }
}

@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    cornerRadius: Float,
    elevation: Float
) {
    val time = remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            time.value = (time.value + 0.016f) % 360f
            delay(16)
        }
    }

    Box(
        modifier = modifier
            .drawBehind {
                val centerX = size.width / 2f
                val centerY = size.height / 2f
                val radius = min(size.width, size.height) / 2f

                // Multi-layer glass effect
                drawGlassLayer(
                    centerX = centerX,
                    centerY = centerY,
                    radius = radius,
                    time = time.value,
                    elevation = elevation,
                    cornerRadius = cornerRadius
                )

                drawCaustics(
                    centerX = centerX,
                    centerY = centerY,
                    radius = radius,
                    time = time.value,
                    cornerRadius = cornerRadius
                )

                drawSpecularHighlights(
                    centerX = centerX,
                    centerY = centerY,
                    radius = radius,
                    time = time.value,
                    cornerRadius = cornerRadius
                )
            }
    )
}

private fun DrawScope.drawGlassLayer(
    centerX: Float,
    centerY: Float,
    radius: Float,
    time: Float,
    elevation: Float,
    cornerRadius: Float
) {
    val path = Path().apply {
        addRoundRect(
            RoundRect(
                left = 0f,
                top = 0f,
                right = size.width,
                bottom = size.height,
                cornerRadius = CornerRadius(cornerRadius, cornerRadius)
            )
        )
    }

    clipPath(path) {
        // Base glass gradient
        val glassBrush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.15f),
                Color.White.copy(alpha = 0.06f),
                Color.Transparent,
                Color.Black.copy(alpha = 0.08f)
            ),
            center = Offset(centerX, centerY),
            radius = radius * 1.2f
        )
        drawRect(glassBrush)

        // Refraction simulation - animated distortion waves
        for (i in 0..3) {
            val waveTime = time + i * 45f
            val waveBrush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.03f * sin(waveTime * 0.01f).absoluteValue),
                    Color.Transparent
                ),
                start = Offset(
                    centerX + sin(waveTime * 0.02f) * 50f,
                    0f
                ),
                end = Offset(
                    centerX + cos(waveTime * 0.02f) * 50f,
                    size.height
                )
            )
            drawRect(waveBrush)
        }
    }
}

private fun DrawScope.drawCaustics(
    centerX: Float,
    centerY: Float,
    radius: Float,
    time: Float,
    cornerRadius: Float
) {
    val path = Path().apply {
        addRoundRect(
            RoundRect(
                left = 0f,
                top = 0f,
                right = size.width,
                bottom = size.height,
                cornerRadius = CornerRadius(cornerRadius, cornerRadius)
            )
        )
    }

    clipPath(path) {
        // Animated caustic patterns
        for (i in 0..5) {
            val causticTime = time * 0.5f + i * 60f
            val x = centerX + cos(causticTime * 0.01f) * radius * 0.6f
            val y = centerY + sin(causticTime * 0.013f) * radius * 0.6f
            val causticRadius = radius * 0.15f * (0.7f + 0.3f * sin(causticTime * 0.02f).absoluteValue)

            val causticBrush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF00D4FF).copy(alpha = 0.08f * sin(causticTime * 0.015f).absoluteValue),
                    Color(0xFF00FFB3).copy(alpha = 0.04f * cos(causticTime * 0.012f).absoluteValue),
                    Color.Transparent
                ),
                center = Offset(x, y),
                radius = causticRadius
            )
            drawRect(causticBrush)
        }
    }
}

private fun DrawScope.drawSpecularHighlights(
    centerX: Float,
    centerY: Float,
    radius: Float,
    time: Float,
    cornerRadius: Float
) {
    val path = Path().apply {
        addRoundRect(
            RoundRect(
                left = 0f,
                top = 0f,
                right = size.width,
                bottom = size.height,
                cornerRadius = CornerRadius(cornerRadius, cornerRadius)
            )
        )
    }

    clipPath(path) {
        // Top edge highlight
        val topHighlight = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.25f),
                Color.White.copy(alpha = 0.1f),
                Color.Transparent
            ),
            start = Offset(centerX, 0f),
            end = Offset(centerX, radius * 0.3f)
        )
        drawRect(topHighlight)

        // Left edge highlight
        val leftHighlight = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.18f),
                Color.White.copy(alpha = 0.05f),
                Color.Transparent
            ),
            start = Offset(0f, centerY),
            end = Offset(radius * 0.25f, centerY)
        )
        drawRect(leftHighlight)

        // Animated moving highlight
        val highlightX = centerX + sin(time * 0.008f) * radius * 0.4f
        val highlightY = centerY + cos(time * 0.01f) * radius * 0.4f

        val movingHighlight = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.15f),
                Color.White.copy(alpha = 0.05f),
                Color.Transparent
            ),
            center = Offset(highlightX, highlightY),
            radius = radius * 0.2f
        )
        drawRect(movingHighlight)
    }
}

@Composable
fun LiquidGlassButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    var hover by remember { mutableStateOf(false) }
    val density = LocalDensity.current

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else if (hover) 1.02f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "buttonScale"
    )

    val alpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.5f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy),
        label = "buttonAlpha"
    )

    val cornerRadiusPx = with(density) { 16.dp.toPx() }
    val elevationPx = with(density) { if (pressed) 2.dp.toPx() else 8.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Transparent)
            .pointerInput(enabled) {
                detectTapGestures(
                    onPress = {
                        if (enabled) {
                            pressed = true
                            val released = tryAwaitRelease()
                            pressed = false
                            if (released) onClick()
                        }
                    }
                )
            }
    ) {
        LiquidGlassBackground(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp)),
            cornerRadius = cornerRadiusPx,
            elevation = elevationPx
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = if (pressed) 0.12f else 0.06f))
        ) {
            content()
        }
    }
}

@Composable
fun LiquidGlassProgressIndicator(
    modifier: Modifier = Modifier.size(48.dp),
    progress: Float,
    color: Color = Color(0xFF00D4FF)
) {
    val density = LocalDensity.current
    val cornerRadiusPx = with(density) { 24.dp.toPx() }
    val elevationPx = with(density) { 4.dp.toPx() }

    val time = remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            time.value = (time.value + 0.02f) % 360f
            delay(16)
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = 0.08f))
    ) {
        LiquidGlassBackground(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(999.dp)),
            cornerRadius = cornerRadiusPx,
            elevation = elevationPx
        )

        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val centerX = size.width / 2f
            val centerY = size.height / 2f
            val radius = min(size.width, size.height) / 2f - 4.dp.toPx()
            val strokeWidth = 4.dp.toPx()

            // Background circle
            drawCircle(
                color = color.copy(alpha = 0.15f),
                center = Offset(centerX, centerY),
                radius = radius,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Progress arc
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = Offset(centerX - radius, centerY - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Animated glow
            val glowAlpha = (0.3f + 0.2f * sin(time.value * 0.05f)).absoluteValue
            drawCircle(
                color = color.copy(alpha = glowAlpha * progress),
                center = Offset(centerX, centerY),
                radius = radius + 2.dp.toPx(),
                style = Stroke(width = 2.dp.toPx())
            )
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${(progress * 100).toInt()}%",
                fontSize = 14.sp,
                fontWeight = FontWeight.W700,
                color = color
            )
        }
    }
}
