package cn.songxukeji.glass

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

/** 背景捕获句柄：挂在背景内容上记录图层，供 [seaGlass] 采样。 */
typealias GlassBackdrop = LayerBackdrop

private val DefaultOnDraw: ContentDrawScope.() -> Unit = { drawContent() }

/**
 * 记住一个背景捕获句柄，配合 [Modifier.glassBackdrop] 使用。
 */
@Composable
fun rememberGlassBackdrop(
    onDraw: ContentDrawScope.() -> Unit = DefaultOnDraw,
): GlassBackdrop = rememberLayerBackdrop(onDraw = onDraw)

/**
 * 把背景内容记录进 [backdrop]，让使用同一 backdrop 的 [Modifier.seaGlass] 能采样到它。
 */
fun Modifier.glassBackdrop(backdrop: GlassBackdrop): Modifier = this.layerBackdrop(backdrop)
