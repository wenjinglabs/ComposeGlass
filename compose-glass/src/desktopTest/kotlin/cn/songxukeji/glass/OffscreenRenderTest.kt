package cn.songxukeji.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalComposeUiApi::class)
class OffscreenRenderTest {

    @Test
    fun seaGlassRendersOffscreenWithShader() {
        val scene = ImageComposeScene(width = 480, height = 320, density = Density(2f)) {
            val backdrop = rememberGlassBackdrop()
            Box(Modifier.fillMaxSize()) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .glassBackdrop(backdrop)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF0B3D91),
                                    Color(0xFF00B4A6),
                                    Color(0xFFFF7A59),
                                )
                            )
                        ),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(220.dp, 120.dp)
                        .seaGlass(
                            backdrop = backdrop,
                            style = GlassStyle.Regular,
                            palette = GlassPalette.SeafoamMint,
                            shape = RoundedCornerShape(28.dp),
                        ),
                ) {
                    BasicText(
                        text = "Sea Glass",
                        modifier = Modifier.align(Alignment.Center),
                        style = androidx.compose.ui.text.TextStyle(color = Color.White),
                    )
                }
            }
        }
        val image = scene.render()
        val bytes = image.encodeToData()?.bytes
        scene.close()

        assertTrue(bytes != null && bytes.isNotEmpty(), "render produced no PNG bytes")
        val out = File("build/reports/glass/offscreen.png")
        out.parentFile.mkdirs()
        out.writeBytes(bytes)
        assertTrue(out.length() > 1000, "PNG suspiciously small: ${out.length()}")
    }
}
