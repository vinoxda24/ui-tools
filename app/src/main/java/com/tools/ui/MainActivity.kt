package com.tools.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = Bg, surface = Bg)) {
                Surface(Modifier.fillMaxSize(), color = Bg) { UiToolsApp() }
            }
        }
    }
}

private data class ToolDef(val name: String, val desc: String, val hue: Float)

private val TOOLS = listOf(
    ToolDef("Gradient", "Linear, radial, conic + sudut", 275f),
    ToolDef("Mesh Gradient", "4 titik warna berlapis", 320f),
    ToolDef("Box Shadow", "Offset, blur, spread, opasitas", 240f),
    ToolDef("Border Radius", "4 sudut bebas", 200f),
    ToolDef("Glassmorphism", "Kartu kaca + backdrop blur", 190f),
    ToolDef("Neumorphism", "Soft UI dua bayangan", 230f),
    ToolDef("Clip-Path", "Preset poligon siap salin", 160f),
    ToolDef("Blob", "Bentuk organik acak (seed)", 330f),
    ToolDef("Wave Divider", "Gelombang berlapis SVG", 205f),
    ToolDef("Pattern", "Titik, garis, grid, checker, zigzag", 140f),
    ToolDef("Color Picker", "HSL + HEX/RGB/alpha", 150f),
    ToolDef("Palette", "Harmoni warna 5 swatch", 45f),
    ToolDef("Contrast Checker", "Rasio WCAG AA/AAA", 0f),
)

@Composable
fun UiToolsApp() {
    var selected by remember { mutableIntStateOf(-1) }
    BackHandler(enabled = selected >= 0) { selected = -1 }
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF14101F), Bg))
        )
    ) {
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp)) {
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (selected >= 0) {
                    Box(
                        Modifier.size(40.dp).clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, Edge, CircleShape)
                            .clickable { selected = -1 },
                        contentAlignment = Alignment.Center
                    ) { Text("‹", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.size(12.dp))
                }
                Column {
                    Text(
                        if (selected >= 0) TOOLS[selected].name.uppercase() else "UI TOOLS",
                        color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (selected >= 0) TOOLS[selected].desc else "13 generator UI · offline · CSS + Compose",
                        color = InkSoft, fontSize = 13.sp
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            if (selected < 0) {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(TOOLS) { i, tool ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                                .background(Card).border(1.dp, Edge, RoundedCornerShape(16.dp))
                                .clickable { selected = i }.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(
                                    Brush.linearGradient(listOf(hsl(tool.hue, 0.85f, 0.55f), hsl(tool.hue + 60f, 0.85f, 0.42f)))
                                ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(tool.name.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                            Spacer(Modifier.size(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(tool.name, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                Text(tool.desc, color = InkSoft, fontSize = 13.sp)
                            }
                            Text("›", color = InkSoft, fontSize = 22.sp)
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        when (selected) {
                            0 -> GradientTool()
                            1 -> MeshTool()
                            2 -> ShadowTool()
                            3 -> RadiusTool()
                            4 -> GlassTool()
                            5 -> NeumorphismTool()
                            6 -> ClipPathTool()
                            7 -> BlobTool()
                            8 -> WaveTool()
                            9 -> PatternTool()
                            10 -> ColorTool()
                            11 -> PaletteTool()
                            else -> ContrastTool()
                        }
                    }
                }
            }
        }
    }
}
