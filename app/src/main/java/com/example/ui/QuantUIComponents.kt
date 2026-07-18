package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.example.data.UserProfile
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RadarDnaChart(
    profile: UserProfile,
    modifier: Modifier = Modifier
) {
    val scores = listOf(
        profile.speedScore,
        profile.probabilityScore,
        profile.statisticsScore,
        profile.codingScore,
        profile.marketIntuitionScore,
        profile.mathReasoningScore,
        profile.riskThinkingScore
    )

    val labels = listOf("Speed ⚡", "Prob 🎲", "Stats 📊", "Coding 💻", "Market 📈", "Reason 🧠", "Risk 🛡️")
    val count = scores.size

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val surfaceColor = MaterialTheme.colorScheme.surface

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .background(surfaceColor, shape = MaterialTheme.shapes.medium)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = (size.height / 2f) - 30.dp.toPx()

            // 1. Draw web concentric polygons (4 levels: 25%, 50%, 75%, 100%)
            val levels = listOf(0.25f, 0.50f, 0.75f, 1.00f)
            for (level in levels) {
                val path = Path()
                for (i in 0 until count) {
                    val angle = (i * 2 * Math.PI / count) - Math.PI / 2
                    val r = maxRadius * level
                    val x = center.x + (r * cos(angle)).toFloat()
                    val y = center.y + (r * sin(angle)).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(
                    path = path,
                    color = primaryColor.copy(alpha = 0.15f),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // 2. Draw axis lines
            for (i in 0 until count) {
                val angle = (i * 2 * Math.PI / count) - Math.PI / 2
                val target = Offset(
                    center.x + (maxRadius * cos(angle)).toFloat(),
                    center.y + (maxRadius * sin(angle)).toFloat()
                )
                drawLine(
                    color = primaryColor.copy(alpha = 0.25f),
                    start = center,
                    end = target,
                    strokeWidth = 1.dp.toPx()
                )
            }

            // 3. Draw the User's dynamic DNA polygon
            val dnaPath = Path()
            for (i in 0 until count) {
                val angle = (i * 2 * Math.PI / count) - Math.PI / 2
                val scorePercent = (scores[i] / 100f).coerceIn(0.1f, 1.0f)
                val r = maxRadius * scorePercent
                val x = center.x + (r * cos(angle)).toFloat()
                val y = center.y + (r * sin(angle)).toFloat()
                if (i == 0) dnaPath.moveTo(x, y) else dnaPath.lineTo(x, y)
            }
            dnaPath.close()

            // Draw filled region inside DNA
            drawPath(
                path = dnaPath,
                color = primaryColor.copy(alpha = 0.35f)
            )

            // Draw thick glowing border
            drawPath(
                path = dnaPath,
                color = primaryColor,
                style = Stroke(width = 2.dp.toPx())
            )

            // Draw points at vertices
            for (i in 0 until count) {
                val angle = (i * 2 * Math.PI / count) - Math.PI / 2
                val scorePercent = (scores[i] / 100f).coerceIn(0.1f, 1.0f)
                val r = maxRadius * scorePercent
                val vertex = Offset(
                    center.x + (r * cos(angle)).toFloat(),
                    center.y + (r * sin(angle)).toFloat()
                )
                drawCircle(
                    color = secondaryColor,
                    radius = 4.dp.toPx(),
                    center = vertex
                )
            }
        }

        // 4. Overlap textual labels around the canvas
        Box(modifier = Modifier.fillMaxSize()) {
            for (i in 0 until count) {
                val angle = (i * 2 * Math.PI / count) - Math.PI / 2
                val xAlign = 0.5f + (cos(angle) * 0.45f).toFloat()
                val yAlign = 0.5f + (sin(angle) * 0.45f).toFloat()

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = BiasAlignment(xAlign * 2f - 1f, yAlign * 2f - 1f)
                ) {
                    Text(
                        text = labels[i],
                        style = MaterialTheme.typography.labelSmall,
                        color = OnQuantumSurface.copy(alpha = 0.9f),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
fun PayoffDiagram(
    points: List<Pair<Float, Float>>,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.medium)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Coordinate grid bounds
            val padding = 20.dp.toPx()
            val drawWidth = width - 2 * padding
            val drawHeight = height - 2 * padding

            val minX = 20f
            val maxX = 80f
            val minY = -20f
            val maxY = 35f

            fun toScreenX(xValue: Float): Float {
                val pct = (xValue - minX) / (maxX - minX)
                return padding + pct * drawWidth
            }

            fun toScreenY(yValue: Float): Float {
                val pct = (yValue - minY) / (maxY - minY)
                return padding + (1f - pct) * drawHeight // Invert Y
            }

            // Draw zero line (Y = 0)
            val zeroY = toScreenY(0f)
            drawLine(
                color = onSurfaceColor.copy(alpha = 0.2f),
                start = Offset(padding, zeroY),
                end = Offset(width - padding, zeroY),
                strokeWidth = 1.dp.toPx()
            )

            // Plot payoff lines
            if (points.isNotEmpty()) {
                val payoffPath = Path()
                points.forEachIndexed { index, pair ->
                    val sx = toScreenX(pair.first)
                    val sy = toScreenY(pair.second)
                    if (index == 0) {
                        payoffPath.moveTo(sx, sy)
                    } else {
                        payoffPath.lineTo(sx, sy)
                    }
                }

                drawPath(
                    path = payoffPath,
                    color = primaryColor,
                    style = Stroke(width = 3.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)
                )

                // Fill area below/above payoff
                val fillPath = Path().apply {
                    addPath(payoffPath)
                    lineTo(toScreenX(points.last().first), zeroY)
                    lineTo(toScreenX(points.first().first), zeroY)
                    close()
                }
                drawPath(
                    path = fillPath,
                    color = primaryColor.copy(alpha = 0.1f)
                )
            }
        }

        // Overlay strategy guide markers
        Box(modifier = Modifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.TopStart) {
            Text(
                "Profit (+)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
            )
        }
        Box(modifier = Modifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.BottomStart) {
            Text(
                "Loss (-)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun MarketPatternChart(
    points: List<Float>,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.medium)
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Draw background grid lines
            val numGridLines = 6
            for (i in 0..numGridLines) {
                val y = (height / numGridLines) * i
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1f
                )
                val x = (width / numGridLines) * i
                drawLine(
                    color = gridColor,
                    start = Offset(x, 0f),
                    end = Offset(x, height),
                    strokeWidth = 1f
                )
            }

            // Map points to graph bounds
            if (points.isNotEmpty()) {
                val minY = points.minOrNull() ?: 50f
                val maxY = points.maxOrNull() ?: 150f
                val deltaY = (maxY - minY).coerceAtLeast(10f)

                val chartPath = Path()
                points.forEachIndexed { idx, value ->
                    val x = (width / (points.size - 1)) * idx
                    val y = height - ((value - minY) / deltaY) * height
                    if (idx == 0) {
                        chartPath.moveTo(x, y)
                    } else {
                        chartPath.lineTo(x, y)
                    }
                }

                drawPath(
                    path = chartPath,
                    color = primaryColor,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}

@Composable
fun DailyStreakProgress(
    math: Int,
    prob: Int,
    stats: Int,
    coding: Int,
    finance: Int,
    modifier: Modifier = Modifier
) {
    val categories = listOf("Math", "Prob", "Stats", "Code", "Risk")
    val currentValues = listOf(math, prob, stats, coding, finance)
    val maxVal = 5

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.tertiary, // EADDFF pastel lavender
                shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp)
            )
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in categories.indices) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = categories[i],
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF49454F),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                
                val completedCount = currentValues[i]
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(40.dp)
                ) {
                    if (completedCount >= maxVal) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Done",
                            tint = MaterialTheme.colorScheme.primary, // #6750A4 deep purple
                            modifier = Modifier.size(32.dp)
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(28.dp)
                                .background(Color(0xFFF3EDF7), shape = CircleShape)
                        ) {
                            Text(
                                text = "$completedCount/$maxVal",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
