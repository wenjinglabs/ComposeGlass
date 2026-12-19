package cn.songxukeji.glass.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cn.songxukeji.glass.GlassBackdrop
import cn.songxukeji.glass.GlassMotion
import cn.songxukeji.glass.GlassPalette
import cn.songxukeji.glass.GlassStyle
import cn.songxukeji.glass.GlassTheme
import cn.songxukeji.glass.LocalGlassMotionEnabled

enum class GlassWindowSizeClass { Compact, Medium, Expanded }

/** 自适应布局容器：按宽度给出 Compact(<600dp) / Medium(<840dp) / Expanded 窗口尺寸档。 */
@Composable
fun GlassAdaptiveScaffold(
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
    content: @Composable (GlassWindowSizeClass) -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val sizeClass = when {
            maxWidth < 600.dp -> GlassWindowSizeClass.Compact
            maxWidth < 840.dp -> GlassWindowSizeClass.Medium
            else -> GlassWindowSizeClass.Expanded
        }
        // 保持 palette/style 参数参与 @Composable 签名，便于主题化调用方统一传参
        @Suppress("UNUSED_EXPRESSION")
        palette
        @Suppress("UNUSED_EXPRESSION")
        style
        content(sizeClass)
    }
}

/**
 * M3E 风格页面/内容切换动画：进入 = 效果淡入 + 空间右滑入，退出 = 快速淡出 + 左滑出；
 * 开启减少动效时降级为 150ms 无回弹淡入淡出。
 */
@Composable
fun <T> GlassAnimatedContent(
    targetState: T,
    modifier: Modifier = Modifier,
    label: String = "glassTransition",
    content: @Composable AnimatedContentScope.(T) -> Unit,
) {
    val motionEnabled = LocalGlassMotionEnabled.current
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        transitionSpec = {
            if (motionEnabled) {
                (
                    fadeIn(GlassMotion.expressiveDefaultEffects()) +
                        slideInHorizontally(GlassMotion.expressiveDefaultSpatial()) { it / 10 }
                    ) togetherWith (
                    fadeOut(GlassMotion.expressiveFastEffects()) +
                        slideOutHorizontally(GlassMotion.expressiveFastSpatial()) { -it / 12 }
                    )
            } else {
                fadeIn(tween(150)) togetherWith fadeOut(tween(150))
            }
        },
        label = label,
        content = content,
    )
}
