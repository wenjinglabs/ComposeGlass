package cn.songxukeji.glass.sample.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

private val BackgroundWords = listOf(
    "SEA GLASS",
    "TIDE & SALT",
    "COBALT",
    "SEAFOAM",
    "SHELLS",
    "AMBER",
    "LAVENDER",
    "KELP",
)

/**
 * 高对比背景：彩色渐变 + 色块 + 斜条纹 + 点阵 + 大字。
 * 用 [cn.songxukeji.glass.glassBackdrop] 挂到 backdrop 上后被前景玻璃采样。
 * 背景保持静止（固定相位）：之前用无限动画每帧重绘背景并重录 backdrop 图层，
 * 会让所有玻璃表面持续重采样/重绘，在模拟器和中低端设备上明显掉帧。
 */
@Composable
fun GalleryBackground(modifier: Modifier = Modifier) {
    val phase = 0.18f

    Box(modifier = modifier) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val a = phase * 2f * Math.PI.toFloat()

            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color(0xFF06235C),
                    0.42f to Color(0xFF1565A8),
                    0.74f to Color(0xFF12B5A5),
                    1f to Color(0xFFFF8C61),
                ),
            )

            // 大色块缓慢漂移
            drawCircle(
                color = Color(0xFFFFD166).copy(alpha = 0.48f),
                radius = w * 0.44f,
                center = Offset(w * (0.12f + 0.06f * sin(a)), h * (0.20f + 0.05f * cos(a))),
            )
            drawCircle(
                color = Color(0xFFFF6B9A).copy(alpha = 0.40f),
                radius = w * 0.38f,
                center = Offset(w * (0.92f + 0.05f * cos(a)), h * (0.34f + 0.06f * sin(a))),
            )
            drawCircle(
                color = Color(0xFF6EE7C8).copy(alpha = 0.44f),
                radius = w * 0.46f,
                center = Offset(w * (0.26f + 0.07f * cos(a + 1f)), h * (0.72f + 0.04f * sin(a + 1f))),
            )
            drawCircle(
                color = Color(0xFF8A7CFF).copy(alpha = 0.40f),
                radius = w * 0.4f,
                center = Offset(w * (0.84f + 0.06f * sin(a + 2f)), h * (0.86f + 0.05f * cos(a + 2f))),
            )

            // 斜条纹
            val stripeGap = w * 0.16f
            var x = -h
            var index = 0
            while (x < w + h) {
                drawLine(
                    color = Color.White.copy(alpha = if (index % 2 == 0) 0.08f else 0.04f),
                    start = Offset(x, 0f),
                    end = Offset(x + h * 0.55f, h),
                    strokeWidth = w * 0.035f,
                )
                x += stripeGap
                index++
            }

            // 亮色点阵（高频细节，让折射/色散可见）
            val dotGap = w * 0.075f
            val rows = (h / dotGap).toInt() + 1
            val cols = (w / dotGap).toInt() + 1
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val offset = if (r % 2 == 0) 0f else dotGap * 0.5f
                    val dx = c * dotGap + offset
                    val dy = r * dotGap
                    val pulse = 0.5f + 0.5f * sin(a * 2f + r * 0.7f + c * 0.4f)
                    drawCircle(
                        color = Color.White.copy(alpha = 0.07f + 0.13f * pulse),
                        radius = w * (0.007f + 0.004f * pulse),
                        center = Offset(dx, dy),
                    )
                }
            }
        }

        // 慢速滚动的大字（按周期平移，10 行 × 行高 78dp 足够覆盖屏幕并循环衔接）
        val lineHeight = 78.dp
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationY = -(phase * lineHeight.toPx() * BackgroundWords.size)
                },
        ) {
            repeat(BackgroundWords.size * 2) { i ->
                Text(
                    text = BackgroundWords[i % BackgroundWords.size] + "  ✦  " + BackgroundWords[(i + 3) % BackgroundWords.size],
                    color = Color.White.copy(alpha = 0.11f),
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
