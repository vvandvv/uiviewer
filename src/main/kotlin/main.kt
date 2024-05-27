import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

@Composable
@Preview
fun App() {
    var text1 by remember { mutableStateOf("Hello, World!") }
    var text2 by remember { mutableStateOf("Hellosss World!") }

    MaterialTheme {
        Column(horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { text1 = "Hello dododo Desktop!" },
                modifier = Modifier.testTag("button")
            ) {
                Text(text1)
            }
            Button(
                onClick = { text2 = Speak.sayHello() },
                modifier = Modifier.testTag("button2")
            ) {
                Text(text2)
            }
        }
    }
}

fun main() = application {
    LocalLogger.init("code.log")
//    Window(onCloseRequest = ::exitApplication) {
    Window(onCloseRequest = {
        LocalLogger.close()
        exitApplication()
    }) {
        App()
    }
}
