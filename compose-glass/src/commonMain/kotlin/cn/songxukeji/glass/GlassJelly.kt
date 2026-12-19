package cn.songxukeji.glass

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/**
 * Tideglass Standard（04-touch / springs）的果冻按压（dent + peel）参数：
 * 按下 120ms 内压扁（scaleX 1.035 / scaleY 0.93，cubic-bezier(.3,.7,.4,1)），
 * 松手用欠阻尼弹簧（damping .45，response .34s）回弹。
 */
object GlassJelly {
    const val PressedScaleX = 1.035f
    const val PressedScaleY = 0.93f
    const val DentDurationMillis = 120
    const val PeelDampingRatio = 0.45f
    const val PeelStiffness = 340f
}

/**
 * 果冻按压：按下压扁、松手弹性回弹（Tideglass dent/peel）。
 * 与 `Modifier.clickable(interactionSource = interactionSource, indication = null)` 搭配使用。
 *
 * @param intensity 0..2，1 为 Tideglass 标准果冻形变；用于按控件尺寸微调
 */
@Composable
fun Modifier.glassJellyPress(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true,
    intensity: Float = 1f,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val active = pressed && enabled
    val amount = intensity.coerceIn(0f, 2f)
    val dentEasing = CubicBezierEasing(0.3f, 0.7f, 0.4f, 1f)
    val dentSpec = tween<Float>(durationMillis = GlassJelly.DentDurationMillis, easing = dentEasing)
    val peelSpec = spring<Float>(dampingRatio = GlassJelly.PeelDampingRatio, stiffness = GlassJelly.PeelStiffness)
    val spec: FiniteAnimationSpec<Float> = if (active) dentSpec else peelSpec

    val scaleX by animateFloatAsState(
        targetValue = if (active) 1f + (GlassJelly.PressedScaleX - 1f) * amount else 1f,
        animationSpec = spec,
        label = "jellyScaleX",
    )
    val scaleY by animateFloatAsState(
        targetValue = if (active) 1f + (GlassJelly.PressedScaleY - 1f) * amount else 1f,
        animationSpec = spec,
        label = "jellyScaleY",
    )

    return this.graphicsLayer {
        this.scaleX = scaleX
        this.scaleY = scaleY
        translationY = if (active) 1.dp.toPx() * amount else 0f
    }
}
