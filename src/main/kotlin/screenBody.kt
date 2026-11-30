import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.detc.uiviewer.UiAutomatorModel
import com.detc.uiviewer.tree.BasicTreeNode
import ui.theme.Theme
import ui.tree.AttributePanel
import ui.tree.NodeModel
import ui.tree.ScreenshotView
import ui.tree.TreeView
import ui.tree.findNodeByJava
import java.awt.image.BufferedImage
import kotlin.math.roundToInt

@Composable
private fun IconButton(
    enabled: Boolean,
    tooltip: String,
    onClick: () -> Unit,
    content: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit
) {
    Box {
        val src = remember { MutableInteractionSource() }
        val hovered by src.collectIsHoveredAsState()
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(
                    when {
                        !enabled -> Color(0xFF2A2A2A)
                        hovered -> Color(0xFF444444)
                        else -> Color(0xFF333333)
                    }
                )
                .then(if (enabled) Modifier.clickable { onClick() } else Modifier)
                .hoverable(src),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(14.dp)) {
                content()
            }
        }
        if (enabled && hovered) {
            Popup(alignment = Alignment.TopStart, offset = IntOffset(0, 26)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF3D3D3D))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = tooltip,
                        color = Color(0xFFE0E0E0),
                        fontSize = 9.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ChipWithTooltip(
    label: String,
    selected: Boolean,
    labelColor: Color,
    tooltip: String,
    onToggle: () -> Unit
) {
    Box {
        val src = remember { MutableInteractionSource() }
        val hovered by src.collectIsHoveredAsState()
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clickable { onToggle() }
                .hoverable(src)
        ) {
            Text(text = label, color = labelColor, fontSize = 10.sp)
            Spacer(modifier = Modifier.width(3.dp))
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(
                        if (selected) labelColor else Color(0xFF555555),
                        shape = RoundedCornerShape(2.dp)
                    )
            )
        }
        if (hovered) {
            Popup(alignment = Alignment.TopStart, offset = IntOffset(0, 18)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF3D3D3D))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = tooltip,
                        color = Color(0xFFE0E0E0),
                        fontSize = 9.sp
                    )
                }
            }
        }
    }
}

@Composable
fun appBody(
    backgroundPainter: Painter,
    screenshotImage: BufferedImage?,
    model: UiAutomatorModel?,
    rootNodeModels: List<NodeModel>,
    selectedJavaNode: BasicTreeNode?,
    hoverJavaNode: BasicTreeNode?,
    screenshotHoverNode: BasicTreeNode?,
    canBack: Boolean,
    canForward: Boolean,
    onScreenshotHover: (BasicTreeNode?) -> Unit,
    onHierarchyHover: (BasicTreeNode?) -> Unit,
    onNodeClick: (BasicTreeNode, Int, Int) -> Unit,
    onTreeNodeSelected: (NodeModel?) -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit
) {
    var selectionToTop by remember { mutableStateOf(false) }
    var expandToHover by remember { mutableStateOf(false) }
    var autoFocusSel by remember { mutableStateOf(true) }
    var scrollToSelectionTrigger by remember { mutableIntStateOf(0) }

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
                if (model != null && screenshotImage != null) {
                    val w = screenshotImage.width
                    val h = screenshotImage.height

                    ScreenshotView(
                        painter = backgroundPainter,
                        originalWidth = w,
                        originalHeight = h,
                        model = model,
                        selectedNode = selectedJavaNode,
                        hoverNode = hoverJavaNode,
                        onNodeClick = onNodeClick,
                        onNodeHover = onScreenshotHover,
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
                    val selectedModel = rootNodeModels.firstOrNull()?.findNodeByJava(selectedJavaNode)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "UI Hierarchy",
                            color = Color(0xFFBB86FC),
                            fontSize = 13.sp
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(enabled = canBack, tooltip = "Previous selection (Back)", onClick = onBack) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val color = if (canBack) Color(0xFFE0E0E0) else Color(0xFF555555)
                            drawPath(
                                path = Path().apply {
                                    moveTo(cx + 2f, cy - 4f)
                                    lineTo(cx - 3f, cy)
                                    lineTo(cx + 2f, cy + 4f)
                                },
                                color = color,
                                style = Stroke(width = 1.6f)
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        IconButton(enabled = canForward, tooltip = "Next selection (Forward)", onClick = onForward) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val color = if (canForward) Color(0xFFE0E0E0) else Color(0xFF555555)
                            drawPath(
                                path = Path().apply {
                                    moveTo(cx - 2f, cy - 4f)
                                    lineTo(cx + 3f, cy)
                                    lineTo(cx - 2f, cy + 4f)
                                },
                                color = color,
                                style = Stroke(width = 1.6f)
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        IconButton(enabled = selectedModel != null, tooltip = "Center selected node in viewport", onClick = { scrollToSelectionTrigger++ }) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val color = if (selectedModel != null) Color(0xFFE0E0E0) else Color(0xFF555555)
                            drawCircle(color = color, radius = size.minDimension / 2f - 1f, center = Offset(cx, cy), style = Stroke(width = 1.5f))
                            drawCircle(color = color, radius = 1.8f, center = Offset(cx, cy))
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        ChipWithTooltip(
                            label = "Selection to Top",
                            selected = selectionToTop,
                            labelColor = if (selectionToTop) Color(0xFF4CAF50) else Color(0xFF999999),
                            tooltip = "Show the selected node as the tree root,\nhiding all ancestors",
                            onToggle = { selectionToTop = !selectionToTop }
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        ChipWithTooltip(
                            label = "Expand to Hover",
                            selected = expandToHover,
                            labelColor = if (expandToHover) Color(0xFFFFEB3B) else Color(0xFF999999),
                            tooltip = "Automatically expand the hierarchy tree\nwhen hovering over elements",
                            onToggle = { expandToHover = !expandToHover }
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Box {
                            val segSrc = remember { MutableInteractionSource() }
                            val segHovered by segSrc.collectIsHoveredAsState()
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.hoverable(segSrc)
                            ) {
                                Text(
                                    text = "Auto-Focus",
                                    color = Color(0xFF999999),
                                    fontSize = 10.sp
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(if (autoFocusSel) Color(0xFF4CAF50) else Color(0xFF333333))
                                            .clickable { autoFocusSel = true }
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Sel",
                                            color = Color.White,
                                            fontSize = 9.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(if (!autoFocusSel) Color(0xFFFFEB3B) else Color(0xFF333333))
                                            .clickable { autoFocusSel = false }
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Hov",
                                            color = if (!autoFocusSel) Color.Black else Color.White,
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                            }
                            if (segHovered) {
                                Popup(alignment = Alignment.TopStart, offset = IntOffset(0, 18)) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(Color(0xFF3D3D3D))
                                            .padding(horizontal = 6.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "Auto-scroll hierarchy to follow\nselected node (Sel) or screenshot hover (Hov)",
                                            color = Color(0xFFE0E0E0),
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF1E1E1E))
                            .border(width = 1.dp, color = Color(0xFF444444))
                    ) {
                        val effectiveRoots = if (selectionToTop && selectedModel != null) {
                            listOf(selectedModel)
                        } else {
                            rootNodeModels
                        }
                        if (effectiveRoots.isNotEmpty()) {
                            TreeView(
                                modifier = Modifier.padding(4.dp),
                                rootNodes = effectiveRoots,
                                selectedNode = selectedModel,
                                hoverJavaNode = hoverJavaNode,
                                screenshotHoverNode = screenshotHoverNode,
                                expandOnHover = expandToHover,
                                autoFocusSel = autoFocusSel,
                                scrollToSelectionTrigger = scrollToSelectionTrigger,
                                onNodeSelected = onTreeNodeSelected,
                                onNodeHover = { onHierarchyHover(it?.javaNode) }
                            )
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
                val hoverNodeModel = rootNodeModels.firstOrNull()?.findNodeByJava(hoverJavaNode)
                AttributePanel(
                    selectedNode = selectedNodeModel,
                    hoverNode = hoverNodeModel,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}