package cn.songxukeji.glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.TimeSource

/**
 * Tideglass Standard（04-touch / 05-motion）的果冻按压分档。
 *
 * 尺寸决定档位（[forWidth]）：≤56dp → S，≤160dp → M，更宽 → L；
 * 另有 Firm（确认/支付类，无 peel）与 Lift（表情/反应键）。
 */
enum class GlassJellyTier(
    val dentScaleX: Float,
    val dentScaleY: Float,
    val dentSinkDp: Float,
    val peelScaleX: Float,
    val peelScaleY: Float,
    val peelLiftDp: Float,
    val settleScaleX: Float,
    val settleScaleY: Float,
) {
    /** ≤56dp：图标按钮、圆形按钮、头像、开关。 */
    S(1.035f, 0.93f, 1f, 0.985f, 1.05f, -1.5f, 1.008f, 0.992f),

    /** 57–160dp：chips、胶囊、tab、磁贴、分段控件、短按钮。 */
    M(1.02f, 0.955f, 0.5f, 0.992f, 1.03f, -1f, 1.004f, 0.996f),

    /** 更宽：行、卡片、宽按钮。 */
    L(0.985f, 0.985f, 0f, 1.004f, 1.004f, 0f, 1f, 1f),

    /** 确认/支付/删除：0.97 均匀压下，无 peel，用 Firm 弹簧 360ms 回弹。 */
    Firm(0.97f, 0.97f, 0f, 1f, 1f, 0f, 1f, 1f),

    /** 小型按键（表情/反应）：放大到 1.15 并上浮 4dp，松手用 Glide 弹簧回落。 */
    Lift(1.15f, 1.15f, -4f, 1f, 1f, 0f, 1f, 1f);

    internal val springy: Boolean get() = this == S || this == M || this == L

    companion object {
        /** 与 Tideglass kit 的 tierOf 一致：≤56dp → S，≤160dp → M，否则 L。 */
        fun forWidth(widthDp: Float): GlassJellyTier = when {
            widthDp <= 56f -> S
            widthDp <= 160f -> M
            else -> L
        }
    }
}

/**
 * Tideglass Standard 的 dent / peel / glide / firm 弹簧与时间参数（05-motion、04-touch）。
 */
object GlassJelly {
    /** 小物移动（blob、开关滑块、菜单生长）：response 0.40s / damping 0.75。 */
    fun <T> glide(): SpringSpec<T> = spring(dampingRatio = 0.75f, stiffness = 247f)

    /** 大物与确认类：response 0.30s / damping 1.0，无回弹。 */
    fun <T> firm(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 439f)

    /** Peel 的单弹簧近似（规范值：response 0.34s / damping 0.45；原生实现应播放关键帧）。 */
    fun <T> peel(): SpringSpec<T> = spring(dampingRatio = 0.45f, stiffness = 342f)

    val Glide: SpringSpec<Float> get() = glide()
    val Firm: SpringSpec<Float> get() = firm()
    val Peel: SpringSpec<Float> get() = peel()

    const val DentDurationMillis = 120
    const val PeelDurationMillis = 440

    /** peel 关键帧时间点：38%（167ms）到 peel pose，70%（308ms）到 settle pose。 */
    const val PeelPoseAtMillis = 167
    const val SettlePoseAtMillis = 308
    const val RestAtMillis = 440

    /** 至少展示完整 dent 的时长（TO-2）。 */
    const val MinDentMillis = 90

    val DentEasing: Easing = CubicBezierEasing(0.3f, 0.7f, 0.4f, 1f)
    val PeelEasing: Easing = CubicBezierEasing(0.2f, 0.7f, 0.3f, 1f)
    val PeelLiftEasing: Easing = CubicBezierEasing(0.4f, 0f, 0.5f, 1f)
    val SettleEasing: Easing = CubicBezierEasing(0.3f, 0f, 0.3f, 1f)
}

internal fun lerpPose(from: Float, to: Float, amount: Float): Float = from + (to - from) * amount

/**
 * 果冻按压（Tideglass 04-touch 的 dent / peel 完整实现）：
 *
 * - 按下：120ms cubic-bezier(.3,.7,.4,1) 到 dent pose（S/M/L/Firm/Lift 各自档位），
 *   transform origin 取触点（TO-3），同时叠约 6% 的 tint；至少保持完整 dent 90ms（TO-2）。
 * - 松手（S/M/L）：440ms 关键帧 peel：0→167ms peel pose（ease .2,.7,.3,1）→
 *   308ms settle pose（ease .4,0,.5,1）→ 440ms 回到 rest（ease .3,0,.3,1）。
 * - Firm：松手用 Firm 弹簧（无 overshoot）；Lift：松手用 Glide 弹簧。
 * - 减少动效（[LocalGlassMotionEnabled] = false）：不压扁/不回弹，按下变 85% 不透明并加深 tint，
 *   松手 150ms 淡回。
 *
 * 与 `Modifier.clickable(interactionSource = interactionSource, indication = null)` 搭配使用；
 * 不传 [tier] 时按控件宽度自动选档。
 */
@Composable
fun Modifier.glassJellyPress(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true,
    tier: GlassJellyTier? = null,
    intensity: Float = 1f,
    pressedTint: Color = Color.Transparent,
    shape: Shape? = null,
): Modifier {
    val motionEnabled = LocalGlassMotionEnabled.current
    val density = LocalDensity.current
    var widthPx by remember { mutableIntStateOf(0) }
    var heightPx by remember { mutableIntStateOf(0) }
    val resolvedTier = tier ?: if (widthPx > 0) GlassJellyTier.forWidth(widthPx / density.density) else GlassJellyTier.M
    val currentTier by rememberUpdatedState(resolvedTier)
    val amount = intensity.coerceIn(0f, 2f)

    val scaleXAnim = remember { Animatable(1f) }
    val scaleYAnim = remember { Animatable(1f) }
    val translateYAnim = remember { Animatable(0f) }
    val pressAmountAnim = remember { Animatable(0f) }
    var pressPosition by remember { mutableStateOf<Offset?>(null) }

    LaunchedEffect(interactionSource, enabled, motionEnabled, amount) {
        if (!enabled) return@LaunchedEffect
        var pressJob: Job? = null
        var peelJob: Job? = null
        var pressStart: TimeSource.Monotonic.ValueTimeMark? = null

        suspend fun playPose(
            targetScaleX: Float,
            targetScaleY: Float,
            targetTranslateY: Float,
            spec: FiniteAnimationSpec<Float>,
        ) = coroutineScope {
            launch { scaleXAnim.animateTo(targetScaleX, spec) }
            launch { scaleYAnim.animateTo(targetScaleY, spec) }
            launch { translateYAnim.animateTo(targetTranslateY, spec) }
        }

        fun scaled(value: Float, rest: Float): Float = lerpPose(rest, value, amount)

        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    peelJob?.cancel()
                    pressJob?.cancel()
                    pressStart = TimeSource.Monotonic.markNow()
                    pressPosition = interaction.pressPosition.takeIf { it != Offset.Zero }
                    pressJob = launch {
                        if (!motionEnabled) {
                            pressAmountAnim.animateTo(1f, tween(GlassJelly.DentDurationMillis, easing = GlassJelly.DentEasing))
                            return@launch
                        }
                        val currentTier = currentTier
                        when (currentTier) {
                            GlassJellyTier.Firm, GlassJellyTier.Lift -> {
                                playPose(
                                    scaled(currentTier.dentScaleX, 1f),
                                    scaled(currentTier.dentScaleY, 1f),
                                    currentTier.dentSinkDp * amount,
                                    tween(GlassJelly.DentDurationMillis, easing = GlassJelly.DentEasing),
                                )
                            }
                            else -> {
                                launch { pressAmountAnim.animateTo(1f, tween(GlassJelly.DentDurationMillis, easing = GlassJelly.DentEasing)) }
                                playPose(
                                    scaled(currentTier.dentScaleX, 1f),
                                    scaled(currentTier.dentScaleY, 1f),
                                    currentTier.dentSinkDp * amount,
                                    tween(GlassJelly.DentDurationMillis, easing = GlassJelly.DentEasing),
                                )
                            }
                        }
                    }
                }

                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    val elapsed = pressStart?.elapsedNow()?.inWholeMilliseconds ?: 0L
                    val remainingDent = (GlassJelly.MinDentMillis - elapsed).coerceAtLeast(0L)
                    peelJob?.cancel()
                    peelJob = launch {
                        if (motionEnabled && remainingDent > 0) {
                            // TO-2：提前松手也要把完整 dent 走完，再 peel
                            delay(remainingDent)
                        }
                        pressJob?.cancel()
                        if (!motionEnabled) {
                            pressAmountAnim.animateTo(0f, tween(150))
                            return@launch
                        }
                        val currentTier = currentTier
                        when (currentTier) {
                            GlassJellyTier.Firm -> {
                                playPose(1f, 1f, 0f, GlassJelly.Firm)
                            }
                            GlassJellyTier.Lift -> {
                                playPose(1f, 1f, 0f, GlassJelly.Glide)
                            }
                            else -> {
                                // 0 → 167ms：dent pose → peel pose
                                playPose(
                                    scaled(currentTier.peelScaleX, 1f),
                                    scaled(currentTier.peelScaleY, 1f),
                                    currentTier.peelLiftDp * amount,
                                    tween(
                                        GlassJelly.PeelPoseAtMillis,
                                        easing = GlassJelly.PeelEasing,
                                    ),
                                )
                                // 167 → 308ms：peel pose → settle pose
                                playPose(
                                    scaled(currentTier.settleScaleX, 1f),
                                    scaled(currentTier.settleScaleY, 1f),
                                    0f,
                                    tween(
                                        GlassJelly.SettlePoseAtMillis - GlassJelly.PeelPoseAtMillis,
                                        easing = GlassJelly.PeelLiftEasing,
                                    ),
                                )
                                // 308 → 440ms：settle pose → rest
                                playPose(
                                    1f,
                                    1f,
                                    0f,
                                    tween(
                                        GlassJelly.RestAtMillis - GlassJelly.SettlePoseAtMillis,
                                        easing = GlassJelly.SettleEasing,
                                    ),
                                )
                            }
                        }
                        pressAmountAnim.animateTo(0f, tween(GlassJelly.DentDurationMillis, easing = GlassJelly.DentEasing))
                    }
                }
            }
        }
    }

    val tintPath = remember { Path() }

    return this
        .onSizeChanged {
            widthPx = it.width
            heightPx = it.height
        }
        .graphicsLayer {
            val position = pressPosition
            transformOrigin = if (position != null && widthPx > 0 && heightPx > 0) {
                TransformOrigin(
                    (position.x / widthPx).coerceIn(0f, 1f),
                    (position.y / heightPx).coerceIn(0f, 1f),
                )
            } else {
                TransformOrigin.Center
            }
            scaleX = scaleXAnim.value
            scaleY = scaleYAnim.value
            translationY = translateYAnim.value.dp.toPx()
            alpha = if (!motionEnabled) 1f - 0.15f * pressAmountAnim.value else 1f
        }
        .drawWithContent {
            drawContent()
            val amountPressed = pressAmountAnim.value
            if (amountPressed > 0.001f && pressedTint.alpha > 0f) {
                // Tideglass：dent 时 tint 加深约 6%
                val overlay = pressedTint.copy(alpha = pressedTint.alpha * 0.06f * amountPressed)
                if (shape != null) {
                    tintPath.reset()
                    tintPath.addOutline(shape.createOutline(size, layoutDirection, this))
                    clipPath(tintPath) {
                        drawRect(overlay)
                    }
                } else {
                    drawRect(overlay)
                }
            }
        }
}
