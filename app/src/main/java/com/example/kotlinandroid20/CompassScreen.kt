package com.example.kotlinandroid20

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.roundToInt

@Composable
fun CompassScreen(vm: CompassViewModel) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    val bg = Color(0xFF0B0F14)
    val disk = Color(0xFF121824)
    val ring = Color(0xFF223044)
    val textPrimary = Color(0xFFE7EEF8)
    val textSecondary = Color(0xFF9FB0C7)
    val northRed = Color(0xFFE53935)
    val southDark = Color(0xFF1F1F1F)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Text(
            text = "Компас",
            color = textPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.TopStart)
        )

        if (!state.hasSensor) {
            Text(
                text = state.errorMessage ?: "Устройство не поддерживает датчик ориентации",
                color = Color.Red,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )
            return@Box
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "N",
                color = textPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(10.dp))

            val targetAzimuth = state.azimuthDeg
            val smoothRotation = rememberSmoothCompassRotation(targetAzimuth)

            val animatedRotation by animateFloatAsState(
                targetValue = smoothRotation,
                animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.85f),
                label = "compassRotation"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.78f)
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .background(disk),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension / 2f

                    drawCircle(
                        color = ring,
                        radius = radius * 0.98f,
                        center = center,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = radius * 0.03f)
                    )

                    rotate(degrees = -animatedRotation, pivot = center) {
                        val arrowLen = radius * 0.78f
                        val halfWidth = radius * 0.10f

                        val northPath = Path().apply {
                            moveTo(center.x, center.y - arrowLen)
                            lineTo(center.x - halfWidth, center.y)
                            lineTo(center.x + halfWidth, center.y)
                            close()
                        }
                        drawPath(northPath, color = northRed)

                        val southPath = Path().apply {
                            moveTo(center.x, center.y + arrowLen)
                            lineTo(center.x - halfWidth, center.y)
                            lineTo(center.x + halfWidth, center.y)
                            close()
                        }
                        drawPath(southPath, color = southDark)

                        drawCircle(
                            color = Color(0xFF2B3B55),
                            radius = radius * 0.06f,
                            center = center
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            val azInt = targetAzimuth.roundToInt()
            Text(
                text = "Азимут: ${azInt}°",
                color = textSecondary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun rememberSmoothCompassRotation(targetDeg: Float): Float {
    var last by remember { mutableFloatStateOf(targetDeg) }
    var accumulated by remember { mutableFloatStateOf(targetDeg) }

    LaunchedEffect(targetDeg) {
        val from = last
        val to = targetDeg

        var delta = (to - from) % 360f
        if (delta > 180f) delta -= 360f
        if (delta < -180f) delta += 360f

        accumulated += delta
        last = to
    }

    return accumulated
}