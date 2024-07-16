import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.android.ddmlib.Log
import com.detc.uiviewer.DebugBridge
import com.detc.uiviewer.UiAutomatorHelper
import ui.theme.ThemeWrapper
import kotlin.concurrent.thread

@OptIn(ExperimentalAnimationApi::class)
@Composable
@Preview
fun app() {
    Log.d("ssp", " recompose of App");
    var flag by mutableStateOf(false)
    var notice by mutableStateOf("...")
    val theme by mutableStateOf(ThemeWrapper())
    var backgroundPainter by mutableStateOf(painterResource("drawable/view_bg.png"))
    Scaffold(
        topBar = {
            Log.d("ssp", " recompose of Scaffold.topBar");
            appBar(
                naviOnClick = {
                    Log.d("ssp", "naviOnClick triggered!");
                    theme.toggleMode()
                },
                btn1OnClick = {
                    Log.d("ssp", "btn1OnClick triggered!");
                    flag = true;
                    thread(start = true) {
                        println("running from thread(): ${Thread.currentThread()}")
                        var result = UiAutomatorHelper.takeSnapshot { taskName ->
                            println("notice: $taskName")
                            notice = taskName
                        };
                        backgroundPainter = result.screenshot.toPainter()
                        flag = false
                    }
                },
                btn2OnClick = {
                    Log.d("ssp", "btn2OnClick triggered!");
                },
                btn3OnClick = {
                    Log.d("ssp", "btn3OnClick triggered!");
                },
                theme
            )
        },
        content = {
            Log.d("ssp", " recompose of Scaffold.content");
            appBody(
                theme,
                backgroundPainter
            )
            loaderDialog(
                flag,
                notice,
                onDismiss = { flag = false }
            )
//            listComposable(listOf("aa", "bb", "cc"))
        }
    )
}

fun main() = application {
    LocalLogger.init("code.log")
    DebugBridge.init()
    val windowState = rememberWindowState(size = DpSize(1280.dp, 720.dp))
    Window(
        state = windowState,
        onCloseRequest = {
        LocalLogger.close()
        DebugBridge.terminate()
        exitApplication()
    }, title = "speak") {
        app()
    }
}
