package com.tools.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

val Bg = Color(0xFF0B0B10)
val Card = Color.White.copy(alpha = 0.07f)
val Edge = Color.White.copy(alpha = 0.16f)
val Ink = Color.White
val InkSoft = Color.White.copy(alpha = 0.65f)
val Accent = Color(0xFF39FF14)

/** HSL (h 0..360, s/l 0..1) -> Color. */
fun hsl(h: Float, s: Float, l: Float, a: Float = 1f): Color {
    val hh = ((h % 360f) + 360f) % 360f / 60f
    val c = (1f - kotlin.math.abs(2f * l - 1f)) * s
    val x = c * (1f - kotlin.math.abs(hh % 2f - 1f))
    val m = l - c / 2f
    val (r, g, b) = when {
        hh < 1f -> Triple(c, x, 0f)
        hh < 2f -> Triple(x, c, 0f)
        hh < 3f -> Triple(0f, c, x)
        hh < 4f -> Triple(0f, x, c)
        hh < 5f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(r + m, g + m, b + m, a)
}

fun Color.hex(): String {
    fun v(f: Float) = (f.coerceIn(0f, 1f) * 255).roundToInt()
    return "#%02X%02X%02X".format(v(red), v(green), v(blue))
}

fun Color.cssRgba(): String {
    fun v(f: Float) = (f.coerceIn(0f, 1f) * 255).roundToInt()
    return "rgba(${v(red)}, ${v(green)}, ${v(blue)}, ${"%.2f".format(alpha)})"
}

fun Color.composeCode(): String = "Color(0xFF${hex().drop(1)})"

fun luminance(c: Color): Double {
    fun f(v: Float): Double {
        val d = v.toDouble()
        return if (d <= 0.03928) d / 12.92 else ((d + 0.055) / 1.055).pow(2.4)
    }
    return 0.2126 * f(c.red) + 0.7152 * f(c.green) + 0.0722 * f(c.blue)
}

fun contrastRatio(a: Color, b: Color): Double {
    val la = luminance(a); val lb = luminance(b)
    return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
}

@Composable
fun ToolScaffold(title: String, preview: @Composable () -> Unit, controls: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            Modifier.fillMaxWidth().height(240.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Card).border(1.dp, Edge, RoundedCornerShape(16.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) { preview() }
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                .background(Card).border(1.dp, Edge, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) { controls() }
    }
}

@Composable
fun SliderRow(label: String, value: Float, range: ClosedFloatingPointRange<Float>, fmt: String = "%.0f", onChange: (Float) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = InkSoft, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(fmt.format(value), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
    Slider(
        value = value, onValueChange = onChange, valueRange = range,
        colors = SliderDefaults.colors(thumbColor = Accent, activeTrackColor = Accent, inactiveTrackColor = Edge)
    )
}

/** Pemilih warna ringkas: slider hue + swatch preset. */
@Composable
fun HueRow(label: String, hue: Float, onChange: (Float) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(22.dp).clip(CircleShape).background(hsl(hue, 0.85f, 0.55f)).border(1.dp, Edge, CircleShape))
        Spacer(Modifier.size(10.dp))
        Text(label, color = InkSoft, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text("${hue.roundToInt()}°", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
    Slider(
        value = hue, onValueChange = onChange, valueRange = 0f..360f,
        colors = SliderDefaults.colors(thumbColor = hsl(hue, 0.85f, 0.55f), activeTrackColor = Edge, inactiveTrackColor = Edge)
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(0f, 30f, 55f, 120f, 160f, 200f, 240f, 275f, 320f).forEach { h ->
            Box(
                Modifier.size(26.dp).clip(CircleShape).background(hsl(h, 0.85f, 0.55f))
                    .border(if (h == hue) 2.dp else 1.dp, if (h == hue) Ink else Edge, CircleShape)
                    .clickable { onChange(h) }
            )
        }
    }
    Spacer(Modifier.height(4.dp))
}

@Composable
fun SegRow(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        options.forEachIndexed { i, label ->
            val on = i == selected
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(999.dp))
                    .background(if (on) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.05f))
                    .border(1.dp, if (on) Accent else Edge, RoundedCornerShape(999.dp))
                    .clickable { onSelect(i) }.padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(label, color = Ink, fontSize = 13.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
    Spacer(Modifier.height(6.dp))
}

@Composable
fun OutputBox(css: String, compose: String) {
    var tab by remember { mutableStateOf(0) }
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    val text = if (tab == 0) css else compose
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(Color.Black.copy(alpha = 0.45f)).border(1.dp, Edge, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SegRow(listOf("CSS", "Compose"), tab) { tab = it; copied = false }
        Text(text, color = Color(0xFFB9F6CA), fontSize = 12.sp, fontFamily = FontFamily.Monospace)
        Button(
            onClick = { clipboard.setText(AnnotatedString(text)); copied = true },
            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.14f), contentColor = Ink),
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (copied) "Tersalin" else "Salin kode", fontWeight = FontWeight.Bold) }
    }
}
