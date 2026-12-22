package cn.songxukeji.glass.components

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.graphics.shapes.Morph

/**
 * 把 `androidx.graphics.shapes.Morph` 在 progress（0..1）处转成 Compose [Shape]：
 * 两侧 M3E MaterialShapes 按相同贝塞尔段逐点插值，并归一化到控件尺寸。
 */
@Immutable
class GlassMorphShape(
    private val morph: Morph,
    private val progress: Float,
) : Shape {
    private val path = Path()

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val t = progress.coerceIn(0f, 1f)
        val bounds = morph.calculateBounds()
        val left = bounds[0]
        val top = bounds[1]
        val width = (bounds[2] - left).takeIf { it > 1e-4f } ?: 1f
        val height = (bounds[3] - top).takeIf { it > 1e-4f } ?: 1f

        fun px(x: Float) = (x - left) / width * size.width
        fun py(y: Float) = (y - top) / height * size.height

        path.reset()
        morph.asCubics(t).forEachIndexed { index, cubic ->
            if (index == 0) path.moveTo(px(cubic.anchor0X), py(cubic.anchor0Y))
            path.cubicTo(
                px(cubic.control0X), py(cubic.control0Y),
                px(cubic.control1X), py(cubic.control1Y),
                px(cubic.anchor1X), py(cubic.anchor1Y),
            )
        }
        path.close()
        return Outline.Generic(path)
    }
}
