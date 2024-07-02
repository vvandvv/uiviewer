import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.android.ddmlib.Log
import com.detc.uiviewer.DebugBridge
import ui.theme.themeWrapper
import ui.tree.treePreview
import ui.`try`.listComposable

@OptIn(ExperimentalAnimationApi::class)
@Composable
@Preview
fun app() {
    Log.d("ssp", " recompose of App");
    var flag by mutableStateOf(false)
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
