import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.material.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.toPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.detc.uiviewer.DebugBridge
import com.detc.uiviewer.UiAutomatorHelper
import com.detc.uiviewer.UiAutomatorModel
import com.detc.uiviewer.tree.BasicTreeNode
import ui.theme.ThemeWrapper
import ui.tree.NodeModel
import ui.tree.toNodeModel
import kotlin.concurrent.thread

@Composable
@Preview
fun app() {
    var isLoading by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("...") }
    val theme = remember { mutableStateOf(ThemeWrapper()) }
    val defaultPainter = painterResource("drawable/view_bg.png")
    var backgroundPainter by remember { mutableStateOf(defaultPainter) }
    var model by remember { mutableStateOf<UiAutomatorModel?>(null) }
    var rootNodeModels by remember { mutableStateOf<List<NodeModel>>(emptyList()) }
    var selectedJavaNode by remember { mutableStateOf<BasicTreeNode?>(null) }
    var hoverJavaNode by remember { mutableStateOf<BasicTreeNode?>(null) }

    Scaffold(
        topBar = {
            appBar(
                naviOnClick = { theme.value.toggleMode() },
                btn1OnClick = {
                    isLoading = true
                    thread(start = true) {
                        try {
                            val result = UiAutomatorHelper.takeSnapshot { taskName ->
                                notice = taskName
                            }
                            if (result != null) {
                                backgroundPainter = result.screenshot.toPainter()
                                model = result.model
                                val root = result.model.xmlRootNode
                                rootNodeModels = listOf(root.toNodeModel())
                                selectedJavaNode = null
                                hoverJavaNode = null
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            notice = "Error: ${e.message}"
                        } finally {
                            isLoading = false
                        }
                    }
                },
                btn2OnClick = {
                    model = null
                    rootNodeModels = emptyList()
                    selectedJavaNode = null
                    hoverJavaNode = null
                    backgroundPainter = defaultPainter
                },
                btn3OnClick = {
                    // placeholder
                },
                theme = theme.value
            )
        },
        content = {
            appBody(
                theme = theme.value,
                backgroundPainter = backgroundPainter,
                model = model,
                rootNodeModels = rootNodeModels,
                selectedJavaNode = selectedJavaNode,
                hoverJavaNode = hoverJavaNode,
                onNodeClick = { node ->
                    selectedJavaNode = node
                    model?.setSelectedNode(node)
                },
                onNodeHover = { hoverJavaNode = it },
                onTreeNodeSelected = { nodeModel ->
                    selectedJavaNode = nodeModel?.javaNode
                }
            )
            loaderDialog(
                showSelf = isLoading,
                notice = notice,
                onDismiss = { isLoading = false }
            )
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
        },
        title = "UIViewer"
    ) {
        app()
    }
}
