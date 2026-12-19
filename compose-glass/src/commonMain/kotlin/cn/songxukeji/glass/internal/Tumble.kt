package cn.songxukeji.glass.internal

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/*
 * Seeded tumbled contour. Adapted from mttmcknn/sea-glass (Apache License 2.0):
 * Contour.kt / RenderModel.kt (SeededRandom) / SeaGlass.kt (TumbledOutline).
 * https://github.com/mttmcknn/sea-glass
 */

private const val TAU = PI * 2.0

internal data class TumblePoint(val x: Double, val y: Double)

internal data class TumbleSegment(
    val start: TumblePoint,
    val control1: TumblePoint,
    val control2: TumblePoint,
    val end: TumblePoint,
)

/** Mulberry32：与参考实现一致的可复现伪随机序列。 */
internal class SeededRandom(seed: Int) {
    private var value = seed

    fun nextDouble(): Double {
        value += 0x6D2B79F5
        return mix(value)
    }

    private fun mix(state: Int): Double {
        var n = state
        n = (n xor (n ushr 15)) * (n or 1)
        n = n xor (n + (n xor (n ushr 7)) * (n or 61))
        return (n xor (n ushr 14)).toUInt().toDouble() / 4294967296.0
    }
}

/**
 * 生成带 seed 的「磨圆」圆角矩形轮廓点（逻辑单位）。
 * [tumble] 范围 0..0.065，按短边比例扰动轮廓；0 时接近平滑圆角矩形。
 */
internal fun buildTumblePoints(
    width: Double,
    height: Double,
    cornerRadius: Double,
    tumble: Double,
    seed: Int,
    count: Int = 160,
): List<TumblePoint> {
    val w = max(1.0, width)
    val h = max(1.0, height)
    val short = min(w, h)
    val amount = tumble.coerceIn(0.0, 0.065)
    val radius = cornerRadius.coerceIn(0.0, short / 2.0)

    if (radius <= 0.0) {
        return listOf(
            TumblePoint(0.0, 0.0),
            TumblePoint(w, 0.0),
            TumblePoint(w, h),
            TumblePoint(0.0, h),
        )
    }

    val random = SeededRandom(seed)
    val phase = DoubleArray(3) { random.nextDouble() * TAU }
    val strength = doubleArrayOf(
        0.70 + random.nextDouble() * 0.10,
        0.18 + random.nextDouble() * 0.04,
    )
    val samples = max(64, count)
    val arc = PI * radius / 2.0
    val horizontal = max(0.0, w - radius * 2.0)
    val vertical = max(0.0, h - radius * 2.0)
    val lengths = doubleArrayOf(horizontal, arc, vertical, arc, horizontal, arc, vertical, arc)
    val perimeter = lengths.sum()

    val base = DoubleArray(samples * 2)
    for (i in 0 until samples) {
        val offset = i * 2
        var distance = i.toDouble() / samples * perimeter
        var segment = 0
        while (segment < 7 && distance >= lengths[segment]) {
            distance -= lengths[segment]
            segment++
        }
        val unit = if (lengths[segment] != 0.0) distance / lengths[segment] else 0.0
        when (segment) {
            0 -> {
                base[offset] = radius + distance
                base[offset + 1] = 0.0
            }

            2 -> {
                base[offset] = w
                base[offset + 1] = radius + distance
            }

            4 -> {
                base[offset] = w - radius - distance
                base[offset + 1] = h
            }

            6 -> {
                base[offset] = 0.0
                base[offset + 1] = h - radius - distance
            }

            else -> {
                val corner = (segment - 1) / 2
                val angle = -PI / 2.0 + corner * PI / 2.0 + unit * PI / 2.0
                val centerX = if (corner < 2) w - radius else radius
                val centerY = if (corner == 0 || corner == 3) radius else h - radius
                base[offset] = centerX + cos(angle) * radius
                base[offset + 1] = centerY + sin(angle) * radius
            }
        }
    }

    val sigma = max(0.7, short * 0.065 / (perimeter / samples))
    val reach = ceil(sigma * 3.0).toInt()
    val weights = DoubleArray(reach * 2 + 1) { i ->
        val distance = (i - reach).toDouble()
        exp(-(distance * distance) / (2.0 * sigma * sigma))
    }
    val weightSum = weights.sum()
    val smooth = DoubleArray(samples * 2)
    for (i in 0 until samples) {
        var x = 0.0
        var y = 0.0
        for (k in weights.indices) {
            val neighbor = ((i + k - reach + samples) % samples) * 2
            x += base[neighbor] * weights[k] / weightSum
            y += base[neighbor + 1] * weights[k] / weightSum
        }
        smooth[i * 2] = x
        smooth[i * 2 + 1] = y
    }

    val points = base
    for (i in 0 until samples) {
        val offset = i * 2
        val prev = ((i - 1 + samples) % samples) * 2
        val next = ((i + 1) % samples) * 2
        val dx = smooth[next] - smooth[prev]
        val dy = smooth[next + 1] - smooth[prev + 1]
        val length = hypot(dx, dy).takeIf { it > 1e-9 } ?: 1.0
        val t = i.toDouble() / samples * TAU
        val ripple = sin(t * 2.0 + phase[0]) * strength[0] + sin(t * 3.0 + phase[1]) * strength[1]
        val displacement = short * amount * ripple
        points[offset] = smooth[offset] + dy / length * displacement
        points[offset + 1] = smooth[offset + 1] - dx / length * displacement
    }

    var minX = points[0]
    var maxX = points[0]
    var minY = points[1]
    var maxY = points[1]
    for (i in 1 until samples) {
        minX = min(minX, points[i * 2])
        maxX = max(maxX, points[i * 2])
        minY = min(minY, points[i * 2 + 1])
        maxY = max(maxY, points[i * 2 + 1])
    }
    val spanX = (maxX - minX).takeIf { it > 1e-9 } ?: 1.0
    val spanY = (maxY - minY).takeIf { it > 1e-9 } ?: 1.0
    val inset = min(0.45, short * 0.005)
    return List(samples) { i ->
        TumblePoint(
            inset + (points[i * 2] - minX) / spanX * (w - inset * 2.0),
            inset + (points[i * 2 + 1] - minY) / spanY * (h - inset * 2.0),
        )
    }
}

/** 周期三次 B 样条：把轮廓点变成光滑闭合曲线段。 */
internal fun tumbleSegments(points: List<TumblePoint>): List<TumbleSegment> {
    require(points.size >= 4) { "tumble contour needs at least 4 points" }
    val n = points.size
    val first = TumblePoint(
        (points[n - 1].x + 4.0 * points[0].x + points[1].x) / 6.0,
        (points[n - 1].y + 4.0 * points[0].y + points[1].y) / 6.0,
    )
    var start = first
    return List(n) { i ->
        val b = points[i]
        val c = points[(i + 1) % n]
        val d = points[(i + 2) % n]
        val end = if (i == n - 1) {
            first
        } else {
            TumblePoint(
                (b.x + 4.0 * c.x + d.x) / 6.0,
                (b.y + 4.0 * c.y + d.y) / 6.0,
            )
        }
        TumbleSegment(
            start = start,
            control1 = TumblePoint((2.0 * b.x + c.x) / 3.0, (2.0 * b.y + c.y) / 3.0),
            control2 = TumblePoint((b.x + 2.0 * c.x) / 3.0, (b.y + 2.0 * c.y) / 3.0),
            end = end,
        ).also { start = end }
    }
}

internal fun tumblePath(points: List<TumblePoint>, scale: Float): Path {
    val segments = tumbleSegments(points)
    return Path().apply {
        val first = segments.first()
        moveTo((first.start.x * scale).toFloat(), (first.start.y * scale).toFloat())
        for (segment in segments) {
            cubicTo(
                (segment.control1.x * scale).toFloat(),
                (segment.control1.y * scale).toFloat(),
                (segment.control2.x * scale).toFloat(),
                (segment.control2.y * scale).toFloat(),
                (segment.end.x * scale).toFloat(),
                (segment.end.y * scale).toFloat(),
            )
        }
        close()
    }
}

/** 把圆角矩形类 Shape 包一层 seeded 磨圆轮廓。 */
@Immutable
internal data class TumbledShape(
    val base: Shape,
    val tumble: Float,
    val seed: Int,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val radii = cornerRadiiFor(base, size, layoutDirection, density)
        val logicalWidth = size.width / density.density.toDouble()
        val logicalHeight = size.height / density.density.toDouble()
        val logicalRadius = radii.minOrNull()!! / density.density.toDouble()
        val points = buildTumblePoints(
            width = logicalWidth,
            height = logicalHeight,
            cornerRadius = logicalRadius,
            tumble = tumble.toDouble(),
            seed = seed,
        )
        return Outline.Generic(tumblePath(points, density.density))
    }
}
