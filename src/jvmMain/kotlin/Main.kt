// MainApp.kt


import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.dq.work_task.ui.MainApp
import org.jetbrains.skiko.SkiaLayer
import java.awt.Dimension
import javax.swing.JFrame
import javax.swing.SwingUtilities

//
fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "项目功能点管理工具",
        state = rememberWindowState(width = 1200.dp, height = 800.dp)
    ) {
        MainApp()
    }
}

//fun main() {
//    val skiaLayer = SkiaLayer()
//
//    SwingUtilities.invokeLater {
//        val window = JFrame("Skiko Test").apply {
//            defaultCloseOperation = JFrame.EXIT_ON_CLOSE
//            preferredSize = Dimension(800, 600)
//        }
//        window.isVisible = true
//    }
//}