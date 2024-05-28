import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.material.Button
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.android.ddmlib.Log
import ui.theme.DarkTheme
import ui.theme.LightTheme
import ui.theme.ThemeWrapper
import ui.tree.TreePreview

@OptIn(ExperimentalAnimationApi::class)
@Composable
@Preview
fun App() {
    var flag by remember { mutableStateOf(false) }
    var theme by remember { mutableStateOf(ThemeWrapper()) }
    Scaffold(
        topBar = {
            AppBar(
                naviOnClick = {
                    theme.changeMode()
                },
                btn1OnClick = {
                    Log.d("ssp", "btn1OnClick triggered!");
                    flag = true;
                },
                btn2OnClick = {},
                btn3OnClick = {
                },
                theme
            )
        },
        content = {
            AppBody()
            TreePreview()
            if (flag) {
                LoaderDialog(
                    onDismissRequest = { flag = false }
                )
            }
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
