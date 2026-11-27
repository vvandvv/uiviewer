import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.detc.uiviewer.UiAutomatorModel
import com.detc.uiviewer.tree.BasicTreeNode
import ui.theme.Theme
import ui.tree.AttributePanel
import ui.tree.NodeModel
import ui.tree.ScreenshotView
import ui.tree.TreeView
import ui.tree.findNodeByJava

@Composable
fun appBody(
    theme: Theme,
    backgroundPainter: Painter,
    model: UiAutomatorModel?,
    rootNodeModels: List<NodeModel>,
    selectedJavaNode: BasicTreeNode?,
    hoverJavaNode: BasicTreeNode?,
    onNodeClick: (BasicTreeNode) -> Unit,
    onNodeHover: (BasicTreeNode?) -> Unit,
    onTreeNodeSelected: (NodeModel?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(4.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(3f)
                .fillMaxHeight()
                .padding(end = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
            ) {
                Text(
                    text = "Device Screenshot",
                    color = Color(0xFFBB86FC),
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.width(12.dp))
                selectedJavaNode?.let { node ->
                    Text(
                        text = "Selected: ${node.width}x${node.height} @(${node.x},${node.y})",
                        color = Color(0xFF4CAF50),
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                hoverJavaNode?.let { node ->
                    Text(
                        text = "Hover: ${node.width}x${node.height} @(${node.x},${node.y})",
                        color = Color(0xFFFFEB3B),
                        fontSize = 11.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (model != null) {
                    val root = model.xmlRootNode
                    val firstChild = root.children.firstOrNull()
                    val w = if (firstChild != null) firstChild.width else 1080
                    val h = if (firstChild != null) firstChild.height else 1920

                    ScreenshotView(
                        painter = backgroundPainter,
                        originalWidth = w,
                        originalHeight = h,
                        model = model,
                        selectedNode = selectedJavaNode,
                        hoverNode = hoverJavaNode,
                        onNodeClick = onNodeClick,
                        onNodeHover = onNodeHover,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF1E1E1E)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Click the download button to capture UI hierarchy\nfrom a connected device",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(2f)
                .fillMaxHeight()
                .padding(start = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(
                        text = "UI Hierarchy Tree",
                        color = Color(0xFFBB86FC),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF1E1E1E))
                            .border(width = 1.dp, color = Color(0xFF444444))
                    ) {
                        if (rootNodeModels.isNotEmpty()) {
                            val scrollState = rememberScrollState()
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(scrollState)
                                    .padding(4.dp)
                            ) {
                                val selectedModel = rootNodeModels.firstOrNull()?.findNodeByJava(selectedJavaNode)
                                TreeView(
                                    rootNodes = rootNodeModels,
                                    selectedNode = selectedModel,
                                    onNodeSelected = onTreeNodeSelected
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No data captured yet",
                                    color = Color.Gray,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            ) {
                val selectedNodeModel = rootNodeModels.firstOrNull()?.findNodeByJava(selectedJavaNode)
                AttributePanel(
                    selectedNode = selectedNodeModel,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
