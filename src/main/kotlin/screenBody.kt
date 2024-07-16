import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.android.ddmlib.Log
import ui.theme.Theme
import ui.tree.treePreview

@Composable
fun appBody(
    theme: Theme,
    backgroundPainter: Painter
) {
//    testBody(theme)
    leftRightView(theme, backgroundPainter)
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun leftRightView(
    theme: Theme,
    backgroundPainter: Painter
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
            .paint(painter = painterResource(theme.bodyBackground), contentScale = ContentScale.Crop)
    ) {
        Spacer(
            modifier = Modifier.size(4.dp, 100.dp)
        )
        Box(
            modifier = Modifier.size(800.dp, 450.dp).border(width = 4.dp, color = Color.Gray)
        ) {
            Image(
                painter = backgroundPainter,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        Spacer(
            modifier = Modifier.size(4.dp, 100.dp)
        )
        Box(
            modifier = Modifier.size(448.dp, 600.dp).border(width = 4.dp, color = Color.Gray)
        ) {
            treePreview()
        }
    }
}

@Composable
fun testBody(theme: Theme) {
    Log.d("ssp", " recompose of AppBody");
    var text1 by remember { mutableStateOf("Hello, World!") }
    var text2 by remember { mutableStateOf("Hellosss World!") }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
            .paint(painter = painterResource(theme.bodyBackground), contentScale = ContentScale.Crop)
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