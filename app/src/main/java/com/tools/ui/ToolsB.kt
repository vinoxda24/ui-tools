package com.tools.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private fun polygonPoints(n: Int, rotDeg: Float = -90f): List<Offset> =
    (0 until n).map { i ->
        val a = Math.toRadians((rotDeg + i * 360f / n).toDouble())
        Offset(0.5f + 0.48f * cos(a).toFloat(), 0.5f + 0.48f * sin(a).toFloat())
    }

private fun starPoints(spikes: Int): List<Offset> =
    (0 until spikes * 2).map { i ->
        val r = if (i % 2 == 0) 0.48f else 0.2f
        val a = Math.toRadians((-90f + i * 180f / spikes).toDouble())
        Offset(0.5f + r * cos(a).toFloat(), 0.5f + r * sin(a).toFloat())
    }

@Composable
fun ClipPathTool() {
    var shape by remember { mutableIntStateOf(2) }
    var scale by remember { mutableFloatStateOf(1f) }
    var hue by remember { mutableFloatStateOf(200f) }
    val names = listOf("Segitiga", "Pentagon", "Heksagon", "Bintang", "Panah", "Chevron")
    val pts = when (shape) {
        0 -> polygonPoints(3)
        1 -> polygonPoints(5)
        2 -> polygonPoints(6)
        3 -> starPoints(5)
        4 -> listOf(Offset(0.05f, 0.35f), Offset(0.6f, 0.35f), Offset(0.6f, 0.12f), Offset(0.98f, 0.5f), Offset(0.6f, 0.88f), Offset(0.6f, 0.65f), Offset(0.05f, 0.65f))
        else -> listOf(Offset(0.15f, 0.08f), Offset(0.75f, 0.5f), Offset(0.15f, 0.92f), Offset(0.38f, 0.92f), Offset(0.98f, 0.5f), Offset(0.38f, 0.08f))
    }
    val scaled = pts.map { Offset(0.5f + (it.x - 0.5f) * scale, 0.5f + (it.y - 0.5f) * scale) }
    Column {
        ToolScaffold("Clip-Path",
            preview = {
                Canvas(Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp))) {
                    drawRect(hsl(230f, 0.25f, 0.13f))
                    val path = Path().apply {
                        scaled.forEachIndexed { i, p ->
                            val x = p.x * size.width; val y = p.y * size.height
                            if (i == 0) moveTo(x, y) else lineTo(x, y)
                        }
                        close()
                    }
                    drawPath(path, Brush.linearGradient(listOf(hsl(hue, 0.85f, 0.55f), hsl(hue + 70f, 0.85f, 0.45f))))
                    drawPath(path, Color.White.copy(alpha = 0.5f), style = Stroke(2f))
                }
            },
            controls = {
                SegRow(names.subList(0, 3), if (shape < 3) shape else -1) { shape = it }
                SegRow(names.subList(3, 6), if (shape >= 3) shape - 3 else -1) { shape = it + 3 }
                SliderRow("Skala", scale, 0.4f..1.1f, "%.2f") { scale = it }
                HueRow("Warna", hue) { hue = it }
            })
        Spacer(Modifier.height(14.dp))
        val poly = scaled.joinToString(", ") { "${(it.x * 100).roundToInt()}% ${(it.y * 100).roundToInt()}%" }
        OutputBox(
            "clip-path: polygon($poly);",
            "Modifier.clip(GenericShape { size, _ ->\n  // titik persen: $poly\n})"
        )
    }
}

@Composable
fun BlobTool() {
    var seed by remember { mutableIntStateOf(7) }
    var points by remember { mutableFloatStateOf(8f) }
    var randomness by remember { mutableFloatStateOf(0.35f) }
    var hue by remember { mutableFloatStateOf(320f) }
    val rnd = Random(seed)
    val n = points.roundToInt().coerceIn(4, 14)
    val pts = (0 until n).map { i ->
        val a = 2 * PI * i / n
        val r = 0.36f * (1f + (rnd.nextFloat() - 0.5f) * 2f * randomness)
        Offset(0.5f + r * cos(a).toFloat(), 0.5f + r * sin(a).toFloat())
    }
    fun smoothPath(w: Float, h: Float): Path {
        val p = pts.map { Offset(it.x * w, it.y * h) }
        return Path().apply {
            moveTo((p[0].x + p[n - 1].x) / 2, (p[0].y + p[n - 1].y) / 2)
            for (i in 0 until n) {
                val cur = p[i]; val next = p[(i + 1) % n]
                quadraticBezierTo(cur.x, cur.y, (cur.x + next.x) / 2, (cur.y + next.y) / 2)
            }
            close()
        }
    }
    Column {
        ToolScaffold("Blob",
            preview = {
                Canvas(Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp))) {
                    drawRect(hsl(230f, 0.25f, 0.13f))
                    drawPath(smoothPath(size.width, size.height), Brush.linearGradient(listOf(hsl(hue, 0.85f, 0.6f), hsl(hue + 80f, 0.85f, 0.45f))))
                }
            },
            controls = {
                SliderRow("Jumlah titik", points, 4f..14f) { points = it }
                SliderRow("Keacakan", randomness, 0f..0.8f, "%.2f") { randomness = it }
                HueRow("Warna", hue) { hue = it }
                SegRow(listOf("Acak baru"), -1) { seed = (seed * 31 + 17) % 100000 }
            })
        Spacer(Modifier.height(14.dp))
        val svgPts = pts.joinToString(" L ") { "${(it.x * 200).roundToInt()} ${(it.y * 200).roundToInt()}" }
        OutputBox(
            "<svg viewBox=\"0 0 200 200\"><path fill=\"${hsl(hue, 0.85f, 0.55f).hex()}\" d=\"M $svgPts Z\"/></svg>",
            "// Path blob seed=$seed titik=$n\n// salin titik persen:\n" + pts.joinToString("\n") { "// (${"%.2f".format(it.x)}f, ${"%.2f".format(it.y)}f)" }
        )
    }
}

@Composable
fun WaveTool() {
    var layers by remember { mutableFloatStateOf(3f) }
    var amplitude by remember { mutableFloatStateOf(28f) }
    var frequency by remember { mutableFloatStateOf(2f) }
    var hue by remember { mutableFloatStateOf(200f) }
    val layerCount = layers.roundToInt().coerceIn(1, 5)
    Column {
        ToolScaffold("Wave Divider",
            preview = {
                Canvas(Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp))) {
                    drawRect(hsl(230f, 0.3f, 0.12f))
                    for (layer in 0 until layerCount) {
                        val baseY = size.height * (0.45f + layer * 0.13f)
                        val amp = amplitude * (1f - layer * 0.15f)
                        val path = Path().apply {
                            moveTo(0f, baseY)
                            var x = 0f
                            while (x <= size.width) {
                                val y = baseY + sin(x / size.width * frequency * 2 * PI + layer * 1.3).toFloat() * amp
                                lineTo(x, y); x += 6f
                            }
                            lineTo(size.width, size.height); lineTo(0f, size.height); close()
                        }
                        drawPath(path, hsl(hue, 0.85f, 0.5f, 0.25f + layer * 0.2f))
                    }
                }
            },
            controls = {
                SliderRow("Layer", layers, 1f..5f) { layers = it }
                SliderRow("Amplitudo", amplitude, 4f..60f) { amplitude = it }
                SliderRow("Gelombang", frequency, 1f..5f, "%.1f") { frequency = it }
                HueRow("Warna", hue) { hue = it }
            })
        Spacer(Modifier.height(14.dp))
        OutputBox(
            "<svg viewBox=\"0 0 1440 320\"><path fill=\"${hsl(hue, 0.85f, 0.5f).hex()}\" fill-opacity=\"0.6\" d=\"M0,160 C360,${160 - amplitude.roundToInt() * 2} 1080,${160 + amplitude.roundToInt() * 2} 1440,160 L1440,320 L0,320 Z\"/></svg>",
            "// Canvas: sine wave layer=$layerCount amplitudo=${amplitude.roundToInt()}dp\n// warna ${hsl(hue, 0.85f, 0.5f).composeCode()}"
        )
    }
}

@Composable
fun PatternTool() {
    var type by remember { mutableIntStateOf(0) }
    var sizeDp by remember { mutableFloatStateOf(28f) }
    var thick by remember { mutableFloatStateOf(3f) }
    var hue by remember { mutableFloatStateOf(160f) }
    val fg = hsl(hue, 0.8f, 0.55f)
    val bg = hsl(hue, 0.35f, 0.12f)
    Column {
        ToolScaffold("Pattern",
            preview = {
                Canvas(Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp))) {
                    drawRect(bg)
                    val step = sizeDp * density
                    val t = thick * density
                    var y = 0f
                    while (y < size.height + step) {
                        var x = 0f
                        while (x < size.width + step) {
                            when (type) {
                                0 -> drawCircle(fg, t * 1.6f, Offset(x, y))
                                1 -> { drawLine(fg, Offset(x, 0f), Offset(x, size.height), t) }
                                2 -> {
                                    drawLine(fg, Offset(x, 0f), Offset(x, size.height), t)
                                    drawLine(fg, Offset(0f, y), Offset(size.width, y), t)
                                }
                                3 -> {
                                    val col = (x / step).roundToInt(); val row = (y / step).roundToInt()
                                    if ((col + row) % 2 == 0) drawRect(fg, Offset(x, y), androidx.compose.ui.geometry.Size(step, step))
                                }
                                else -> drawLine(fg, Offset(x - step, y), Offset(x, y - step / 2), t)
                            }
                            x += step
                        }
                        y += step
                    }
                }
            },
            controls = {
                SegRow(listOf("Titik", "Garis", "Grid"), if (type < 3) type else -1) { type = it }
                SegRow(listOf("Checker", "Zigzag"), if (type >= 3) type - 3 else -1) { type = it + 3 }
                SliderRow("Ukuran ubin", sizeDp, 12f..64f) { sizeDp = it }
                SliderRow("Ketebalan", thick, 1f..10f) { thick = it }
                HueRow("Warna", hue) { hue = it }
            })
        Spacer(Modifier.height(14.dp))
        val s = sizeDp.roundToInt(); val t = thick.roundToInt()
        val css = when (type) {
            0 -> "background-color: ${bg.hex()};\nbackground-image: radial-gradient(${fg.hex()} ${t * 2}px, transparent ${t * 2 + 1}px);\nbackground-size: ${s}px ${s}px;"
            1 -> "background: repeating-linear-gradient(90deg, ${fg.hex()} 0 ${t}px, ${bg.hex()} ${t}px ${s}px);"
            2 -> "background-color: ${bg.hex()};\nbackground-image: linear-gradient(${fg.hex()} ${t}px, transparent ${t}px), linear-gradient(90deg, ${fg.hex()} ${t}px, transparent ${t}px);\nbackground-size: ${s}px ${s}px;"
            3 -> "background: repeating-conic-gradient(${fg.hex()} 0% 25%, ${bg.hex()} 0% 50%) 0 0 / ${s * 2}px ${s * 2}px;"
            else -> "background: linear-gradient(135deg, ${fg.hex()} 25%, transparent 25%) -${s / 2}px 0/${s}px ${s}px, linear-gradient(225deg, ${fg.hex()} 25%, transparent 25%) -${s / 2}px 0/${s}px ${s}px, ${bg.hex()};"
        }
        OutputBox(css, "// Canvas pattern ubin ${s}.dp warna ${fg.composeCode()} di atas ${bg.composeCode()}")
    }
}
