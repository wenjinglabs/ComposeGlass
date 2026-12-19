package cn.songxukeji.glass

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/**
 * M3 Expressive MotionScheme 的弹簧 token（与 androidx.compose.material3 1.5.0 的
 * `MotionScheme.expressive()` / `MotionScheme.standard()` 数值一致）。
 *
 * - 空间类（位置/尺寸/缩放）：expressive 快 0.6/800、默认 0.8/380、慢 0.8/200
 * - 效果类（颜色/透明度）：临界阻尼 1.0/3800、1.0/1600、1.0/800
 */
object GlassMotion {
    fun <T> expressiveFastSpatial(): SpringSpec<T> = spring(dampingRatio = 0.6f, stiffness = 800f)
    fun <T> expressiveDefaultSpatial(): SpringSpec<T> = spring(dampingRatio = 0.8f, stiffness = 380f)
    fun <T> expressiveSlowSpatial(): SpringSpec<T> = spring(dampingRatio = 0.8f, stiffness = 200f)
    fun <T> standardFastSpatial(): SpringSpec<T> = spring(dampingRatio = 0.9f, stiffness = 1400f)
    fun <T> standardDefaultSpatial(): SpringSpec<T> = spring(dampingRatio = 0.9f, stiffness = 700f)
    fun <T> standardSlowSpatial(): SpringSpec<T> = spring(dampingRatio = 0.9f, stiffness = 300f)
    fun <T> expressiveFastEffects(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 3800f)
    fun <T> expressiveDefaultEffects(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 1600f)
    fun <T> expressiveSlowEffects(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 800f)

    val ExpressiveFastSpatial: SpringSpec<Float> get() = expressiveFastSpatial()
    val ExpressiveDefaultSpatial: SpringSpec<Float> get() = expressiveDefaultSpatial()
    val ExpressiveSlowSpatial: SpringSpec<Float> get() = expressiveSlowSpatial()
    val StandardFastSpatial: SpringSpec<Float> get() = standardFastSpatial()
    val StandardDefaultSpatial: SpringSpec<Float> get() = standardDefaultSpatial()
    val StandardSlowSpatial: SpringSpec<Float> get() = standardSlowSpatial()
    val ExpressiveFastEffects: SpringSpec<Float> get() = expressiveFastEffects()
    val ExpressiveDefaultEffects: SpringSpec<Float> get() = expressiveDefaultEffects()
    val ExpressiveSlowEffects: SpringSpec<Float> get() = expressiveSlowEffects()
}

/**
 * 按压回弹：按下时按 M3E expressive fast spatial spring 缩放到 [pressedScale]，松手弹回。
 * 与 `Modifier.clickable(interactionSource = interactionSource, indication = null)` 搭配使用。
 */
@Composable
fun Modifier.glassPress(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = 0.95f,
    animationSpec: FiniteAnimationSpec<Float> = GlassMotion.ExpressiveFastSpatial,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) pressedScale else 1f,
        animationSpec = animationSpec,
        label = "glassPress",
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
