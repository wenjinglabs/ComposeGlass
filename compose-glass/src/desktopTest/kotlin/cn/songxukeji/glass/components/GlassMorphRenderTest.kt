package cn.songxukeji.glass.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import cn.songxukeji.glass.GlassPalette
import cn.songxukeji.glass.GlassStyle
import cn.songxukeji.glass.glassBackdrop
import cn.songxukeji.glass.rememberGlassBackdrop
import cn.songxukeji.glass.seaGlass
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3ExpressiveApi::class)
class GlassMorphRenderTest {

    @Test
    fun morphShapeRendersWithSeaGlassInOffscreenScene() {
        val morph = Morph(MaterialShapes.Circle, MaterialShapes.Cookie7Sided)
        val scene = ImageComposeScene(width = 240, height = 240, density = Density(2f)) {
            val backdrop = rememberGlassBackdrop()
            Box(Modifier.fillMaxSize()) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .glassBackdrop(backdrop)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF123C8A), Color(0xFF00B4A6), Color(0xFFFF7A59)),
                            ),
                        ),
                )
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .size(140.dp)
                        .seaGlass(
                            backdrop = backdrop,
                            style = GlassStyle.Regular,
                            palette = GlassPalette.SeafoamMint,
                            shape = GlassMorphShape(morph, 0.5f),
                        ),
                )
            }
        }
        val image = scene.render()
        val bytes = image.encodeToData()?.bytes
        scene.close()

        assertTrue(bytes != null && bytes.isNotEmpty(), "morph sea glass render produced no PNG bytes")
        val out = File("build/reports/glass/morph.png")
        out.parentFile.mkdirs()
        out.writeBytes(bytes)
        assertTrue(out.length() > 1000, "PNG suspiciously small: ${out.length()}")
    }
}
