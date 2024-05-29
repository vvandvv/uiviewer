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
import ui.theme.ThemeWrapper
import ui.tree.TreePreview
import ui.`try`.ListComposable

@OptIn(ExperimentalAnimationApi::class)
@Composable
@Preview
fun App() {
    Log.d("ssp", " recompose of App");
    var flag by mutableStateOf(false)
    val theme by mutableStateOf(ThemeWrapper())
    Scaffold(
        topBar = {
            Log.d("ssp", " recompose of Scaffold.topBar");
            AppBar(
                naviOnClick = {
                    Log.d("ssp", "naviOnClick triggered!");
                    theme.changeMode()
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
            AppBody(
                theme
            )
            TreePreview()
            LoaderDialog(
                flag,
                onDismiss = { flag = false }
            )
            ListComposable(listOf("aa", "bb", "cc"))
        }
    )
}

fun main() = application {
    LocalLogger.init("code.log")
    DebugBridge.init()
//    Window(onCloseRequest = ::exitApplication) {
    Window(onCloseRequest = {
        LocalLogger.close()
        exitApplication()
    }, title = "speak") {
        App()
    }
}
