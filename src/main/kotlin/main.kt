import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.material.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.android.ddmlib.Log
import com.detc.uiviewer.DebugBridge
import com.detc.uiviewer.UiAutomatorHelper
import com.detc.uiviewer.ui.progressMonitor.IProgressMonitor
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import ui.theme.themeWrapper
import ui.tree.treePreview
import ui.`try`.listComposable
import kotlin.concurrent.thread

@OptIn(ExperimentalAnimationApi::class)
@Composable
@Preview
fun app() {
    Log.d("ssp", " recompose of App");
    var flag by mutableStateOf(false)
    var notice by mutableStateOf("...")
    val theme by mutableStateOf(themeWrapper())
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
                        UiAutomatorHelper.takeSnapshot { taskName ->
                            println("notice: $taskName")
                            notice = taskName
                        };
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
                theme
            )
            treePreview()
            loaderDialog(
                flag,
                notice,
                onDismiss = { flag = false }
            )
            listComposable(listOf("aa", "bb", "cc"))
        }
    )
}

fun main() = application {
    LocalLogger.init("code.log")
    DebugBridge.init()
//    Window(onCloseRequest = ::exitApplication) {
    Window(onCloseRequest = {
        LocalLogger.close()
        DebugBridge.terminate()
        exitApplication()
    }, title = "speak") {
        app()
    }
}
