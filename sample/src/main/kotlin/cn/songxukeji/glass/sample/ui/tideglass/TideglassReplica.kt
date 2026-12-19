package cn.songxukeji.glass.sample.ui.tideglass

import androidx.compose.runtime.Composable
import cn.songxukeji.glass.rememberGlassBackdrop

/** 复刻 Tideglass Standard 素材图中的三个界面：Fitness / Messages / Smart home。 */
@Composable
fun TideglassReplica(scene: TideglassScene, onBack: () -> Unit) {
    val backdrop = rememberGlassBackdrop()
    when (scene) {
        TideglassScene.Fitness -> TideglassFitness(backdrop, onBack)
        TideglassScene.Messages -> TideglassMessages(backdrop, onBack)
        TideglassScene.SmartHome -> TideglassSmartHome(backdrop, onBack)
    }
}
