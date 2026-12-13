package com.tools.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun ColorTool() {
    var hue by remember { mutableFloatStateOf(150f) }
    var sat by remember { mutableFloatStateOf(0.85f) }
    var light by remember { mutableFloatStateOf(0.55f) }
    var alpha by remember { mutableFloatStateOf(1f) }
    val c = hsl(hue, sat, light, alpha)
    val solid = hsl(hue, sat, light)
    Column {
        ToolScaffold("Color Picker",
            preview = {
                Box(Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)).background(solid), contentAlignment = Alignment.Center) {
                    Text(solid.hex(), color = if (light > 0.6f) Color.Black else Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                }
            },
            controls = {
                HueRow("Hue", hue) { hue = it }
                SliderRow("Saturasi", sat, 0f..1f, "%.2f") { sat = it }
                SliderRow("Lightness", light, 0f..1f, "%.2f") { light = it }
                SliderRow("Alpha", alpha, 0f..1f, "%.2f") { alpha = it }
            })
        Spacer(Modifier.height(14.dp))
        val r = (solid.red * 255).roundToInt(); val g = (solid.green * 255).roundToInt(); val b = (solid.blue * 255).roundToInt()
        OutputBox(
            "color: ${solid.hex()};\n/* rgb($r, $g, $b) hsl(${hue.roundToInt()}, ${(sat * 100).roundToInt()}%, ${(light * 100).roundToInt()}%) ${c.cssRgba()} */",
            solid.composeCode() + if (alpha < 1f) ".copy(alpha = ${"%.2f".format(alpha)}f)" else ""
        )
    }
}

@Composable
fun PaletteTool() {
    var hue by remember { mutableFloatStateOf(230f) }
    var harmony by remember { mutableIntStateOf(0) }
    val offsets = when (harmony) {
        0 -> listOf(-40f, -20f, 0f, 20f, 40f)
        1 -> listOf(0f, 30f, 180f, 210f, 150f)
        2 -> listOf(0f, 120f, 240f, 60f, 300f)
        else -> listOf(0f, 0f, 0f, 0f, 0f)
    }
    val lights = if (harmony == 3) listOf(0.85f, 0.68f, 0.52f, 0.38f, 0.24f) else listOf(0.62f, 0.55f, 0.5f, 0.45f, 0.58f)
    val colors = offsets.mapIndexed { i, o -> hsl(hue + o, 0.8f, lights[i]) }
    val clipboard = LocalClipboardManager.current
    Column {
        ToolScaffold("Palette",
            preview = {
                Row(Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp))) {
                    colors.forEach { c ->
                        Box(Modifier.weight(1f).fillMaxSize().background(c).clickable { clipboard.setText(AnnotatedString(c.hex())) }, contentAlignment = Alignment.BottomCenter) {
                            Text(c.hex(), color = Color.White, fontSize = 10.sp, modifier = Modifier.padding(bottom = 8.dp))
                        }
                    }
                }
            },
            controls = {
                SegRow(listOf("Analogous", "Komplemen"), if (harmony < 2) harmony else -1) { harmony = it }
                SegRow(listOf("Triadic", "Mono"), if (harmony >= 2) harmony - 2 else -1) { harmony = it + 2 }
                HueRow("Warna dasar", hue) { hue = it }
                Text("Ketuk warna untuk menyalin HEX.", color = InkSoft, fontSize = 12.sp)
            })
        Spacer(Modifier.height(14.dp))
        OutputBox(
            colors.mapIndexed { i, c -> "--color-${i + 1}: ${c.hex()};" }.joinToString("\n"),
            colors.mapIndexed { i, c -> "val Color${i + 1} = ${c.composeCode()}" }.joinToString("\n")
        )
    }
}

@Composable
fun ContrastTool() {
    var fgHue by remember { mutableFloatStateOf(0f) }
    var fgLight by remember { mutableFloatStateOf(1f) }
    var bgHue by remember { mutableFloatStateOf(240f) }
    var bgLight by remember { mutableFloatStateOf(0.16f) }
    val fg = hsl(fgHue, if (fgLight > 0.92f || fgLight < 0.08f) 0f else 0.8f, fgLight)
    val bg = hsl(bgHue, 0.45f, bgLight)
    val ratio = contrastRatio(fg, bg)
    fun verdict(min: Double) = if (ratio >= min) "LOLOS" else "GAGAL"
    Column {
        ToolScaffold("Contrast Checker",
            preview = {
                Box(Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)).background(bg).padding(20.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Teks contoh besar", color = fg, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("Teks contoh kecil untuk uji keterbacaan kontras WCAG.", color = fg, fontSize = 14.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("${"%.2f".format(ratio)} : 1", color = fg, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            controls = {
                HueRow("Hue teks", fgHue) { fgHue = it }
                SliderRow("Terang teks", fgLight, 0f..1f, "%.2f") { fgLight = it }
                HueRow("Hue latar", bgHue) { bgHue = it }
                SliderRow("Terang latar", bgLight, 0f..1f, "%.2f") { bgLight = it }
                Text("AA teks kecil (4.5): ${verdict(4.5)}   AA teks besar (3.0): ${verdict(3.0)}", color = Ink, fontSize = 13.sp)
                Text("AAA teks kecil (7.0): ${verdict(7.0)}   AAA teks besar (4.5): ${verdict(4.5)}", color = Ink, fontSize = 13.sp)
            })
        Spacer(Modifier.height(14.dp))
        OutputBox(
            "color: ${fg.hex()};\nbackground: ${bg.hex()};\n/* rasio kontras ${"%.2f".format(ratio)}:1 */",
            "Text(color = ${fg.composeCode()})\nBox(Modifier.background(${bg.composeCode()}))"
        )
    }
}
