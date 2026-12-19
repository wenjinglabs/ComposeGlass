package cn.songxukeji.glass.sample.ui

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Text
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.songxukeji.glass.GlassBackdrop
import cn.songxukeji.glass.GlassColorRole
import cn.songxukeji.glass.GlassMotion
import cn.songxukeji.glass.GlassPalette
import cn.songxukeji.glass.GlassStyle
import cn.songxukeji.glass.GlassTheme
import cn.songxukeji.glass.LocalGlassMotionEnabled
import cn.songxukeji.glass.fromColorScheme
import cn.songxukeji.glass.glassBackdrop
import cn.songxukeji.glass.glassJellyPress
import cn.songxukeji.glass.glassMotionSpec
import cn.songxukeji.glass.rememberGlassBackdrop
import cn.songxukeji.glass.sample.ui.catalog.GlassComponentCatalog
import cn.songxukeji.glass.sample.ui.pages.HomePage
import cn.songxukeji.glass.sample.ui.pages.PalettePage
import cn.songxukeji.glass.sample.ui.pages.PlaygroundPage
import cn.songxukeji.glass.sample.ui.pages.UsagePage
import cn.songxukeji.glass.sample.ui.tideglass.TideglassReplica
import cn.songxukeji.glass.sample.ui.tideglass.TideglassScene
import cn.songxukeji.glass.seaGlass

enum class GalleryPage(val title: String, val glyph: Glyph) {
    Home("首页", Glyph.Home),
    Palettes("调色板", Glyph.Palettes),
    Playground("调参", Glyph.Playground),
    Usage("用法", Glyph.Usage),
}

@Composable
fun GalleryApp() {
    val context = LocalContext.current
    val backdrop = rememberGlassBackdrop()
    var page by remember { mutableStateOf(GalleryPage.Home) }
    var paletteIndex by remember { mutableIntStateOf(0) }
    var tideglassScene by remember { mutableStateOf<TideglassScene?>(null) }
    var catalogOpen by remember { mutableStateOf(false) }
    var dynamicColor by remember { mutableStateOf(false) }
    var m3Role by remember { mutableStateOf(GlassColorRole.Primary) }
    var reducedMotion by remember { mutableStateOf(false) }

    val scheme = remember(dynamicColor) {
        if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            dynamicLightColorScheme(context)
        } else {
            lightColorScheme(
                primary = Color(0xFF1FA98A),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFB2F2DF),
                onPrimaryContainer = Color(0xFF06382D),
                secondary = Color(0xFF6898FF),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFD8E2FF),
                onSecondaryContainer = Color(0xFF0B1E55),
                tertiary = Color(0xFFC97A22),
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFFFE0C2),
                onTertiaryContainer = Color(0xFF4A2800),
            )
        }
    }

    MaterialExpressiveTheme(
        colorScheme = scheme,
        motionScheme = if (reducedMotion) MotionScheme.standard() else MotionScheme.expressive(),
    ) {
        CompositionLocalProvider(LocalGlassMotionEnabled provides !reducedMotion) {
            val motionEnabled = LocalGlassMotionEnabled.current
            val targetPalette = if (dynamicColor) {
                GlassPalette.fromColorScheme(MaterialTheme.colorScheme, m3Role)
            } else {
                PaletteEntries[paletteIndex].palette
            }
            val palette = animatedGlassPalette(targetPalette)

            val openScene = tideglassScene
            if (openScene != null) {
                BackHandler { tideglassScene = null }
                TideglassReplica(scene = openScene, onBack = { tideglassScene = null })
                return@CompositionLocalProvider
            }

            GlassTheme(
                palette = palette,
                style = GlassStyle.Regular.copy(
                    frostRadius = 12.dp,
                    tintDensity = 0.32f,
                    coarseness = 0.28f,
                    rimGlow = 0.55f,
                    shadowRadius = 18.dp,
                    shadowAlpha = 0.16f,
                ),
            ) {
                if (catalogOpen) {
                    BackHandler { catalogOpen = false }
                    GlassComponentCatalog(onBack = { catalogOpen = false })
                } else {
                Box(Modifier.fillMaxSize()) {
                    GalleryBackground(
                        modifier = Modifier
                            .fillMaxSize()
                            .glassBackdrop(backdrop),
                    )

                    AnimatedContent(
                        targetState = page,
                        modifier = Modifier.fillMaxSize(),
                        transitionSpec = {
                            if (motionEnabled) {
                                (
                                    fadeIn(animationSpec = GlassMotion.expressiveDefaultEffects()) +
                                        slideInHorizontally(animationSpec = GlassMotion.expressiveFastSpatial()) { it / 10 }
                                    ) togetherWith (
                                    fadeOut(animationSpec = GlassMotion.expressiveFastEffects()) +
                                        slideOutHorizontally(animationSpec = GlassMotion.expressiveFastSpatial()) { -it / 12 }
                                    )
                            } else {
                                fadeIn(tween(150)) togetherWith fadeOut(tween(150))
                            }
                        },
                        label = "galleryPage",
                    ) { targetPage ->
                        when (targetPage) {
                            GalleryPage.Home -> HomePage(
                                backdrop = backdrop,
                                forceFallback = false,
                                onOpenPalettes = { page = GalleryPage.Palettes },
                                onOpenPlayground = { page = GalleryPage.Playground },
                                onOpenCatalog = { catalogOpen = true },
                                onOpenTideglass = { tideglassScene = it },
                            )

                            GalleryPage.Palettes -> PalettePage(
                                backdrop = backdrop,
                                forceFallback = false,
                                selectedIndex = if (dynamicColor) -1 else paletteIndex,
                                onSelect = {
                                    dynamicColor = false
                                    paletteIndex = it
                                },
                            )

                            GalleryPage.Playground -> PlaygroundPage(
                                backdrop = backdrop,
                                palette = palette,
                                dynamicColor = dynamicColor,
                                m3Role = m3Role,
                                reducedMotion = reducedMotion,
                                onReducedMotionChange = { reducedMotion = it },
                                onDynamicColorChange = { dynamicColor = it },
                                onM3RoleChange = { m3Role = it },
                                onPaletteSelected = {
                                    dynamicColor = false
                                    paletteIndex = it
                                },
                            )

                            GalleryPage.Usage -> UsagePage(
                                backdrop = backdrop,
                                forceFallback = false,
                            )
                        }
                    }

                    GalleryBottomBar(
                        backdrop = backdrop,
                        palette = palette,
                        current = page,
                        forceFallback = false,
                        onSelect = { page = it },
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
                }
            }
        }
    }
}

@Composable
private fun GalleryBottomBar(
    backdrop: GlassBackdrop,
    palette: GlassPalette,
    current: GalleryPage,
    forceFallback: Boolean,
    onSelect: (GalleryPage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val barStyle = GlassStyle.Regular.copy(
        cornerRadius = 30.dp,
        frostRadius = 12.dp,
        shadowRadius = 18.dp,
        shadowAlpha = 0.2f,
        tintDensity = 0.5f,
    )
    val shape = RoundedCornerShape(30.dp)
    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .seaGlass(
                backdrop = backdrop,
                style = barStyle,
                palette = palette,
                shape = shape,
                forceFallback = forceFallback,
            )
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GalleryPage.entries.forEach { candidate ->
            val selected = candidate == current
            val ink = palette.ink
            val interaction = remember(candidate) { MutableInteractionSource() }
            val backgroundColor by animateColorAsState(
                targetValue = if (selected) ink.copy(alpha = 0.14f) else Color.Transparent,
                animationSpec = glassMotionSpec(GlassMotion.expressiveDefaultEffects()),
                label = "tabBackground",
            )
            val selectedScale by animateFloatAsState(
                targetValue = if (selected) 1f else 0.92f,
                animationSpec = glassMotionSpec(GlassMotion.expressiveDefaultSpatial()),
                label = "tabScale",
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .glassJellyPress(interaction, pressedTint = palette.tint, shape = RoundedCornerShape(22.dp))
                    .graphicsLayer {
                        scaleX = selectedScale
                        scaleY = selectedScale
                    }
                    .clip(RoundedCornerShape(22.dp))
                    .background(backgroundColor)
                    .clickable(interactionSource = interaction, indication = null) { onSelect(candidate) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                GlyphIcon(
                    glyph = candidate.glyph,
                    color = ink.copy(alpha = if (selected) 1f else 0.72f),
                    size = 20.dp,
                )
                Text(
                    text = candidate.title,
                    color = ink.copy(alpha = if (selected) 1f else 0.72f),
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                )
            }
        }
    }
}
