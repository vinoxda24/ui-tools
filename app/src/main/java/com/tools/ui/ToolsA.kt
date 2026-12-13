package com.tools.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GradientTool() {
    var type by remember { mutableIntStateOf(0) }
    var h1 by remember { mutableFloatStateOf(275f) }
    var h2 by remember { mutableFloatStateOf(200f) }
    var angle by remember { mutableFloatStateOf(135f) }
    val c1 = hsl(h1, 0.85f, 0.55f); val c2 = hsl(h2, 0.85f, 0.5f)
    val rad = Math.toRadians(angle.toDouble())
    val brush = when (type) {
        0 -> Brush.linearGradient(
            listOf(c1, c2),
            start = Offset(0.5f - cos(rad).toFloat() / 2, 0.5f - sin(rad).toFloat() / 2),
            end = Offset(0.5f + cos(rad).toFloat() / 2, 0.5f + sin(rad).toFloat() / 2)
        )
        1 -> Brush.radialGradient(listOf(c1, c2))
        else -> Brush.sweepGradient(listOf(c1, c2, c1))
    }
    Column {
        ToolScaffold("Gradient",
            preview = { Box(Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)).background(brush)) },
            controls = {
                SegRow(listOf("Linear", "Radial", "Conic"), type) { type = it }
                HueRow("Warna 1", h1) { h1 = it }
                HueRow("Warna 2", h2) { h2 = it }
                if (type == 0) SliderRow("Sudut", angle, 0f..360f) { angle = it }
            })
        Spacer(Modifier.height(14.dp))
        val css = when (type) {
            0 -> "background: linear-gradient(${angle.roundToInt()}deg, ${c1.hex()}, ${c2.hex()});"
            1 -> "background: radial-gradient(circle, ${c1.hex()}, ${c2.hex()});"
            else -> "background: conic-gradient(from ${angle.roundToInt()}deg, ${c1.hex()}, ${c2.hex()}, ${c1.hex()});"
        }
        val compose = when (type) {
            0 -> "Brush.linearGradient(listOf(${c1.composeCode()}, ${c2.composeCode()}))"
            1 -> "Brush.radialGradient(listOf(${c1.composeCode()}, ${c2.composeCode()}))"
            else -> "Brush.sweepGradient(listOf(${c1.composeCode()}, ${c2.composeCode()}, ${c1.composeCode()}))"
        }
        OutputBox(css, compose)
    }
}

@Composable
fun MeshTool() {
    var h1 by remember { mutableFloatStateOf(275f) }
    var h2 by remember { mutableFloatStateOf(200f) }
    var h3 by remember { mutableFloatStateOf(320f) }
    var h4 by remember { mutableFloatStateOf(160f) }
    var radius by remember { mutableFloatStateOf(0.75f) }
    val cols = listOf(h1, h2, h3, h4).map { hsl(it, 0.85f, 0.55f) }
    val pos = listOf(Offset(0.2f, 0.25f), Offset(0.85f, 0.2f), Offset(0.75f, 0.85f), Offset(0.15f, 0.8f))
    Column {
        ToolScaffold("Mesh Gradient",
            preview = {
                Canvas(Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp))) {
                    drawRect(Color(0xFF101018))
                    cols.forEachIndexed { i, c ->
                        val center = Offset(pos[i].x * size.width, pos[i].y * size.height)
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(c.copy(alpha = 0.9f), Color.Transparent),
                                center = center, radius = radius * size.maxDimension / 2f
                            ),
                            radius = radius * size.maxDimension / 2f, center = center
                        )
                    }
                }
            },
            controls = {
                HueRow("Titik 1", h1) { h1 = it }
                HueRow("Titik 2", h2) { h2 = it }
                HueRow("Titik 3", h3) { h3 = it }
                HueRow("Titik 4", h4) { h4 = it }
                SliderRow("Radius titik", radius, 0.3f..1.2f, "%.2f") { radius = it }
            })
        Spacer(Modifier.height(14.dp))
        val cssLayers = cols.mapIndexed { i, c ->
            "radial-gradient(circle at ${(pos[i].x * 100).roundToInt()}% ${(pos[i].y * 100).roundToInt()}%, ${c.hex()} 0%, transparent ${(radius * 60).roundToInt()}%)"
        }.joinToString(",\n  ")
        OutputBox(
            "background:\n  $cssLayers,\n  #101018;",
            cols.joinToString("\n") { "// radialGradient ${it.composeCode()} -> Transparent" }
        )
    }
}

@Composable
fun ShadowTool() {
    var ox by remember { mutableFloatStateOf(0f) }
    var oy by remember { mutableFloatStateOf(12f) }
    var blur by remember { mutableFloatStateOf(24f) }
    var spread by remember { mutableFloatStateOf(0f) }
    var alpha by remember { mutableFloatStateOf(0.45f) }
    var hue by remember { mutableFloatStateOf(240f) }
    val shadowColor = hsl(hue, 0.6f, 0.2f, alpha)
    Column {
        ToolScaffold("Box Shadow",
            preview = {
                Box(Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)).background(hsl(230f, 0.25f, 0.16f)), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(150.dp + spread.dp).offset(ox.dp, oy.dp).blur(blur.dp.coerceAtLeast(1.dp)).clip(RoundedCornerShape(20.dp)).background(shadowColor))
                    Box(Modifier.size(150.dp).clip(RoundedCornerShape(20.dp)).background(hsl(230f, 0.3f, 0.3f)).border(1.dp, Edge, RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
                        Text("Kartu", color = Ink, fontWeight = FontWeight.Bold)
                    }
                }
            },
            controls = {
                SliderRow("Offset X", ox, -40f..40f) { ox = it }
                SliderRow("Offset Y", oy, -40f..40f) { oy = it }
                SliderRow("Blur", blur, 0f..80f) { blur = it }
                SliderRow("Spread", spread, -20f..40f) { spread = it }
                SliderRow("Opasitas", alpha, 0f..1f, "%.2f") { alpha = it }
                HueRow("Warna bayangan", hue) { hue = it }
            })
        Spacer(Modifier.height(14.dp))
        OutputBox(
            "box-shadow: ${ox.roundToInt()}px ${oy.roundToInt()}px ${blur.roundToInt()}px ${spread.roundToInt()}px ${shadowColor.cssRgba()};",
            "Modifier.shadow(elevation = ${(blur / 2).roundToInt()}.dp, shape = RoundedCornerShape(20.dp))"
        )
    }
}

@Composable
fun RadiusTool() {
    var tl by remember { mutableFloatStateOf(24f) }
    var tr by remember { mutableFloatStateOf(24f) }
    var br by remember { mutableFloatStateOf(24f) }
    var bl by remember { mutableFloatStateOf(24f) }
    var hue by remember { mutableFloatStateOf(200f) }
    val shape = RoundedCornerShape(tl.dp, tr.dp, br.dp, bl.dp)
    Column {
        ToolScaffold("Border Radius",
            preview = {
                Box(Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)).background(hsl(230f, 0.25f, 0.14f)), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(170.dp).clip(shape).background(Brush.linearGradient(listOf(hsl(hue, 0.85f, 0.55f), hsl(hue + 60f, 0.85f, 0.45f)))).border(1.dp, Edge, shape))
                }
            },
            controls = {
                SliderRow("Kiri atas", tl, 0f..90f) { tl = it }
                SliderRow("Kanan atas", tr, 0f..90f) { tr = it }
                SliderRow("Kanan bawah", br, 0f..90f) { br = it }
                SliderRow("Kiri bawah", bl, 0f..90f) { bl = it }
                HueRow("Warna", hue) { hue = it }
            })
        Spacer(Modifier.height(14.dp))
        OutputBox(
            "border-radius: ${tl.roundToInt()}px ${tr.roundToInt()}px ${br.roundToInt()}px ${bl.roundToInt()}px;",
            "RoundedCornerShape(topStart = ${tl.roundToInt()}.dp, topEnd = ${tr.roundToInt()}.dp, bottomEnd = ${br.roundToInt()}.dp, bottomStart = ${bl.roundToInt()}.dp)"
        )
    }
}

@Composable
fun GlassTool() {
    var blur by remember { mutableFloatStateOf(14f) }
    var alpha by remember { mutableFloatStateOf(0.16f) }
    var borderAlpha by remember { mutableFloatStateOf(0.35f) }
    var radius by remember { mutableFloatStateOf(20f) }
    var hue by remember { mutableFloatStateOf(275f) }
    Column {
        ToolScaffold("Glassmorphism",
            preview = {
                Box(Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(listOf(hsl(hue, 0.9f, 0.45f), hsl(hue + 90f, 0.9f, 0.35f))))) {
                    Box(Modifier.size(110.dp).offset(30.dp, 20.dp).clip(CircleShapeBackground).background(Color.White.copy(alpha = 0.35f)))
                    Box(
                        Modifier.size(210.dp, 130.dp).align(Alignment.Center)
                            .clip(RoundedCornerShape(radius.dp))
                            .background(Color.White.copy(alpha = alpha))
                            .border(1.dp, Color.White.copy(alpha = borderAlpha), RoundedCornerShape(radius.dp))
                            .padding(18.dp)
                    ) {
                        Column {
                            Text("Glass Card", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("backdrop blur ${blur.roundToInt()}px", color = InkSoft, fontSize = 13.sp)
                        }
                    }
                }
            },
            controls = {
                SliderRow("Blur latar", blur, 0f..40f) { blur = it }
                SliderRow("Opasitas kaca", alpha, 0f..0.6f, "%.2f") { alpha = it }
                SliderRow("Opasitas border", borderAlpha, 0f..1f, "%.2f") { borderAlpha = it }
                SliderRow("Radius", radius, 0f..48f) { radius = it }
                HueRow("Warna latar", hue) { hue = it }
            })
        Spacer(Modifier.height(14.dp))
        OutputBox(
            "background: rgba(255,255,255,${"%.2f".format(alpha)});\nbackdrop-filter: blur(${blur.roundToInt()}px);\n-webkit-backdrop-filter: blur(${blur.roundToInt()}px);\nborder: 1px solid rgba(255,255,255,${"%.2f".format(borderAlpha)});\nborder-radius: ${radius.roundToInt()}px;",
            "Modifier.clip(RoundedCornerShape(${radius.roundToInt()}.dp))\n  .background(Color.White.copy(alpha = ${"%.2f".format(alpha)}f))\n  .border(1.dp, Color.White.copy(alpha = ${"%.2f".format(borderAlpha)}f), RoundedCornerShape(${radius.roundToInt()}.dp))"
        )
    }
}

private val CircleShapeBackground = androidx.compose.foundation.shape.CircleShape

@Composable
fun NeumorphismTool() {
    var hue by remember { mutableFloatStateOf(230f) }
    var light by remember { mutableFloatStateOf(0.22f) }
    var distance by remember { mutableFloatStateOf(10f) }
    var blur by remember { mutableFloatStateOf(20f) }
    var style by remember { mutableIntStateOf(0) }
    val base = hsl(hue, 0.25f, light)
    val dark = hsl(hue, 0.3f, (light - 0.09f).coerceAtLeast(0.02f), 0.85f)
    val lite = hsl(hue, 0.3f, (light + 0.11f).coerceAtMost(0.95f), 0.7f)
    val sign = if (style == 1) -1f else 1f
    Column {
        ToolScaffold("Neumorphism",
            preview = {
                Box(Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)).background(base), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(150.dp).offset((distance * sign).dp, (distance * sign).dp).blur(blur.dp.coerceAtLeast(1.dp)).clip(RoundedCornerShape(28.dp)).background(dark))
                    Box(Modifier.size(150.dp).offset((-distance * sign).dp, (-distance * sign).dp).blur(blur.dp.coerceAtLeast(1.dp)).clip(RoundedCornerShape(28.dp)).background(lite))
                    Box(Modifier.size(150.dp).clip(RoundedCornerShape(28.dp)).background(base), contentAlignment = Alignment.Center) {
                        Text("Soft UI", color = Ink, fontWeight = FontWeight.Bold)
                    }
                }
            },
            controls = {
                SegRow(listOf("Flat", "Pressed"), style) { style = it }
                HueRow("Warna dasar", hue) { hue = it }
                SliderRow("Terang dasar", light, 0.08f..0.9f, "%.2f") { light = it }
                SliderRow("Jarak shadow", distance, 2f..28f) { distance = it }
                SliderRow("Blur shadow", blur, 4f..48f) { blur = it }
            })
        Spacer(Modifier.height(14.dp))
        OutputBox(
            "background: ${base.hex()};\nborder-radius: 28px;\nbox-shadow: ${if (style == 1) "inset " else ""}${(distance * sign).roundToInt()}px ${(distance * sign).roundToInt()}px ${blur.roundToInt()}px ${dark.hex()},\n  ${if (style == 1) "inset " else ""}${(-distance * sign).roundToInt()}px ${(-distance * sign).roundToInt()}px ${blur.roundToInt()}px ${lite.hex()};",
            "// Dua bayangan manual via drawBehind/blur:\n// gelap ${dark.composeCode()} offset ${distance.roundToInt()}.dp\n// terang ${lite.composeCode()} offset -${distance.roundToInt()}.dp"
        )
    }
}
