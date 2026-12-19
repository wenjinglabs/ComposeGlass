package cn.songxukeji.glass

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/** Material 3 颜色角色，用于从 ColorScheme / Material You 动态色派生海盐调色板。 */
enum class GlassColorRole {
    Primary,
    Secondary,
    Tertiary,
    SurfaceContainer;

    fun container(scheme: ColorScheme): Color = when (this) {
        Primary -> scheme.primaryContainer
        Secondary -> scheme.secondaryContainer
        Tertiary -> scheme.tertiaryContainer
        SurfaceContainer -> scheme.surfaceContainerHigh
    }

    fun accent(scheme: ColorScheme): Color = when (this) {
        Primary -> scheme.primary
        Secondary -> scheme.secondary
        Tertiary -> scheme.tertiary
        SurfaceContainer -> scheme.surfaceContainerLow
    }

    fun onContainer(scheme: ColorScheme): Color = when (this) {
        Primary -> scheme.onPrimaryContainer
        Secondary -> scheme.onSecondaryContainer
        Tertiary -> scheme.onTertiaryContainer
        SurfaceContainer -> scheme.onSurface
    }
}

/**
 * 从 Material 3 [ColorScheme]（含 Android 12+ 的 Material You 动态色）派生调色板：
 * tint = 对应角色的 container 色，tintDeep = accent 色，rim = container 提亮 72%，ink = onContainer。
 */
fun GlassPalette.Companion.fromColorScheme(
    colorScheme: ColorScheme,
    role: GlassColorRole = GlassColorRole.Primary,
): GlassPalette {
    val container = role.container(colorScheme)
    return GlassPalette(
        tint = container,
        tintDeep = role.accent(colorScheme),
        rim = lerp(container, Color.White, 0.72f),
        ink = role.onContainer(colorScheme),
    )
}

/** 读取当前 MaterialTheme.colorScheme 并在角色变化时重新派生。 */
@Composable
fun rememberGlassPalette(role: GlassColorRole = GlassColorRole.Primary): GlassPalette {
    val scheme = MaterialTheme.colorScheme
    return remember(scheme, role) { GlassPalette.fromColorScheme(scheme, role) }
}
