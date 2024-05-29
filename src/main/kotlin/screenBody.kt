import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.android.ddmlib.Log

@Composable
fun AppBody() {
    Log.d("ssp", " recompose of AppBody");
    var text1 by remember { mutableStateOf("Hello, World!") }
    var text2 by remember { mutableStateOf("Hellosss World!") }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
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