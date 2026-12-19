package cn.songxukeji.glass.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import cn.songxukeji.glass.sample.ui.GalleryApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            MaterialExpressiveTheme(motionScheme = MotionScheme.expressive()) {
                GalleryApp()
            }
        }
    }
}
