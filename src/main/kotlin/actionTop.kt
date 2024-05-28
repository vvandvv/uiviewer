import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ui.theme.Theme

@Composable
fun AppBar(
    naviOnClick: () -> Unit,
    btn1OnClick: () -> Unit,
    btn2OnClick: () -> Unit,
    btn3OnClick: () -> Unit,
    theme: Theme
) {
    TopAppBar(
        title = {
            Text(
                "Centered TopAppBar",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            IconButton(onClick = naviOnClick) {
                Icon(
//                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    painter = painterResource(theme.changeStyleIcon),
                    contentDescription = "Change appearance style",
                    modifier = Modifier.requiredSize(34.dp, 34.dp)
                )
            }
        },
        actions = {
            IconButton(onClick = btn1OnClick) {
                Icon(
//                    imageVector = Icons.Filled.Favorite,
                    painter = painterResource(theme.downloadIcon),
                    contentDescription = "Localized description",
                    modifier = Modifier.requiredSize(34.dp, 34.dp)
                )
            }
            IconButton(onClick = btn2OnClick) {
                Icon(
//                    imageVector = Icons.Filled.Favorite,
                    painter = painterResource(theme.uploadIcon),
                    contentDescription = "Localized description",
                    modifier = Modifier.requiredSize(34.dp, 34.dp)
                )
            }
            IconButton(onClick = btn3OnClick) {
                Icon(
//                    imageVector = Icons.Filled.Favorite,
                    painter = painterResource(theme.cloudIcon),
                    contentDescription = "Localized description",
                    modifier = Modifier.requiredSize(34.dp, 34.dp)
                )
            }
        }
    )
}
