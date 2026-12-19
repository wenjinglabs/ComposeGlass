package cn.songxukeji.glass.internal

import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.fastCoerceAtMost
import com.kyant.shapes.RoundedRectangularShape

/**
 * Backdrop 的 lens 效果只支持圆角矩形形状；其他形状跳过折射以免抛 UnsupportedOperationException。
 */
internal fun Shape.supportsBackdropLens(): Boolean =
    (this is CornerBasedShape && this !is CutCornerShape) ||
        this is AbsoluteRoundedCornerShape ||
        this is RoundedRectangularShape

/**
 * 按 左上、右上、右下、左下 的顺序返回圆角半径（px），并 clamp 到短边的一半。
 */
internal fun cornerRadiiFor(
    shape: Shape,
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
): FloatArray {
    val radii = FloatArray(4)
    fillCornerRadii(shape, size, layoutDirection, density, radii)
    return radii
}

/** 与 [cornerRadiiFor] 相同，但把结果写入已有的 [out] 数组以避免每帧分配。 */
internal fun fillCornerRadii(
    shape: Shape,
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
    out: FloatArray,
): FloatArray {
    val maxRadius = size.minDimension / 2f
    val radii = when (shape) {
        is RoundedRectangularShape -> {
            val corners = shape.corners(size, layoutDirection, density)
            floatArrayOf(corners.topLeft, corners.topRight, corners.bottomRight, corners.bottomLeft)
        }

        is AbsoluteRoundedCornerShape -> floatArrayOf(
            shape.topStart.toPx(size, density),
            shape.topEnd.toPx(size, density),
            shape.bottomEnd.toPx(size, density),
            shape.bottomStart.toPx(size, density),
        )

        is CornerBasedShape -> {
            val isLtr = layoutDirection == LayoutDirection.Ltr
            floatArrayOf(
                (if (isLtr) shape.topStart else shape.topEnd).toPx(size, density),
                (if (isLtr) shape.topEnd else shape.topStart).toPx(size, density),
                (if (isLtr) shape.bottomEnd else shape.bottomStart).toPx(size, density),
                (if (isLtr) shape.bottomStart else shape.bottomEnd).toPx(size, density),
            )
        }

        else -> floatArrayOf(maxRadius, maxRadius, maxRadius, maxRadius)
    }
    for (i in 0..3) {
        out[i] = radii[i].coerceAtLeast(0f).fastCoerceAtMost(maxRadius)
    }
    return out
}
