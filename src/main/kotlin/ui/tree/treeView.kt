package ui.tree

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import com.detc.uiviewer.tree.BasicTreeNode
import kotlinx.coroutines.delay

private fun findAncestorChain(roots: List<NodeModel>, target: NodeModel): List<NodeModel>? {
    fun dfs(nodes: List<NodeModel>, path: MutableList<NodeModel>): List<NodeModel>? {
        for (n in nodes) {
            path.add(n)
            if (n.javaNode === target.javaNode) return path.toList()
            val found = dfs(n.children, path)
            if (found != null) return found
            path.removeAt(path.size - 1)
        }
        return null
    }
    return dfs(roots, mutableListOf())
}

@Composable
fun TreeView(
    modifier: Modifier = Modifier,
    rootNodes: List<NodeModel>,
    selectedNode: NodeModel?,
    hoverJavaNode: BasicTreeNode?,
    screenshotHoverNode: BasicTreeNode?,
    expandOnHover: Boolean = false,
    autoFocusSel: Boolean = true,
    scrollToSelectionTrigger: Int = 0,
    onNodeSelected: (NodeModel?) -> Unit,
    onNodeHover: (NodeModel?) -> Unit
) {
    var lastHoveredKey by remember { mutableStateOf<BasicTreeNode?>(null) }
    val rowBounds = remember { mutableStateMapOf<BasicTreeNode, ClosedFloatingPointRange<Float>>() }

    LaunchedEffect(rootNodes) {
        rowBounds.clear()
        lastHoveredKey = null
        rootNodes.forEach { node ->
            if (node.children.isNotEmpty() && !node.expanded.value) {
                node.expanded.value = true
            }
        }
    }

    LaunchedEffect(selectedNode) {
        if (selectedNode != null) {
            val chain = findAncestorChain(rootNodes, selectedNode)
            if (chain != null) {
                chain.forEach { it.expanded.value = true }
            }
        }
    }

    LaunchedEffect(screenshotHoverNode, expandOnHover) {
        if (expandOnHover && screenshotHoverNode != null) {
            val hoverModel = run {
                fun search(nodes: List<NodeModel>): NodeModel? {
                    for (n in nodes) {
                        if (n.javaNode === screenshotHoverNode) return n
                        val found = search(n.children)
                        if (found != null) return found
                    }
                    return null
                }
                search(rootNodes)
            }
            if (hoverModel != null) {
                val chain = findAncestorChain(rootNodes, hoverModel)
                if (chain != null) {
                    chain.forEach { it.expanded.value = true }
                }
            }
        }
    }

    val scrollState = rememberScrollState()
    var viewportHeight by remember { mutableIntStateOf(0) }
    var containerWindowY by remember { mutableFloatStateOf(0f) }
    var selectedItemContentAbsY by remember { mutableFloatStateOf(-1f) }
    var selectedItemHeight by remember { mutableFloatStateOf(0f) }
    var hoverItemContentAbsY by remember { mutableFloatStateOf(-1f) }
    var hoverItemHeight by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(scrollToSelectionTrigger) {
        if (scrollToSelectionTrigger > 0 && selectedNode != null) {
            delay(100)
            val y = selectedItemContentAbsY
            if (y >= 0f && viewportHeight > 0) {
                val halfItem = selectedItemHeight / 2f
                val halfViewport = viewportHeight / 2f
                val desiredScroll = (y - halfViewport + halfItem).coerceIn(
                    0f, scrollState.maxValue.toFloat()
                )
                scrollState.animateScrollTo(desiredScroll.toInt())
            }
        }
    }

    LaunchedEffect(selectedNode, autoFocusSel) {
        if (autoFocusSel && selectedNode != null) {
            delay(100)
            val y = selectedItemContentAbsY
            if (y >= 0f && viewportHeight > 0) {
                val halfItem = selectedItemHeight / 2f
                val halfViewport = viewportHeight / 2f
                val desiredScroll = (y - halfViewport + halfItem).coerceIn(
                    0f, scrollState.maxValue.toFloat()
                )
                scrollState.animateScrollTo(desiredScroll.toInt())
            }
        }
    }

    LaunchedEffect(screenshotHoverNode, autoFocusSel) {
        if (!autoFocusSel && screenshotHoverNode != null) {
            delay(100)
            val y = hoverItemContentAbsY
            if (y >= 0f && viewportHeight > 0) {
                val halfItem = hoverItemHeight / 2f
                val halfViewport = viewportHeight / 2f
                val desiredScroll = (y - halfViewport + halfItem).coerceIn(
                    0f, scrollState.maxValue.toFloat()
                )
                scrollState.animateScrollTo(desiredScroll.toInt())
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coordinates ->
                viewportHeight = coordinates.size.height
                containerWindowY = coordinates.positionInRoot().y
            }
            .pointerInput(rootNodes, scrollState) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: continue
                        if (!change.pressed) {
                            val pointerContentY = change.position.y + scrollState.value
                            var foundKey: BasicTreeNode? = null
                            for ((key, range) in rowBounds) {
                                if (pointerContentY in range) {
                                    foundKey = key
                                    break
                                }
                            }
                            if (foundKey !== lastHoveredKey) {
                                lastHoveredKey = foundKey
                                if (foundKey != null) {
                                    val nodeModel = run {
                                        fun search(nodes: List<NodeModel>): NodeModel? {
                                            for (n in nodes) {
                                                if (n.javaNode === foundKey) return n
                                                val found = search(n.children)
                                                if (found != null) return found
                                            }
                                            return null
                                        }
                                        search(rootNodes)
                                    }
                                    onNodeHover(nodeModel)
                                }
                            }
                        }
                    }
                }
            }
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            rootNodes.forEachIndexed { index, node ->
                TreeItem(
                    node = node,
                    depth = 0,
                    selectedJavaNode = selectedNode?.javaNode,
                    hoverJavaNode = hoverJavaNode,
                    screenshotHoverNode = screenshotHoverNode,
                    onNodeSelected = onNodeSelected,
                    scrollState = scrollState,
                    containerWindowY = containerWindowY,
                    onReportBounds = { key, contentRange ->
                        rowBounds[key] = contentRange
                    },
                    onReportSelectedContentY = { contentY, height ->
                        selectedItemContentAbsY = contentY
                        selectedItemHeight = height
                    },
                    onReportHoverContentY = { contentY, height ->
                        hoverItemContentAbsY = contentY
                        hoverItemHeight = height
                    }
                )
                if (index != rootNodes.size - 1) {
                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        }
    }
}

@Composable
private fun TreeItem(
    node: NodeModel,
    depth: Int,
    selectedJavaNode: BasicTreeNode?,
    hoverJavaNode: BasicTreeNode?,
    screenshotHoverNode: BasicTreeNode?,
    onNodeSelected: (NodeModel?) -> Unit,
    scrollState: androidx.compose.foundation.ScrollState,
    containerWindowY: Float,
    onReportBounds: (BasicTreeNode, ClosedFloatingPointRange<Float>) -> Unit,
    onReportSelectedContentY: (Float, Float) -> Unit,
    onReportHoverContentY: (Float, Float) -> Unit
) {
    Column {
        val isSelected = selectedJavaNode != null && selectedJavaNode === node.javaNode
        val isHovered = hoverJavaNode != null && hoverJavaNode === node.javaNode
        val isScreenshotHovered = screenshotHoverNode != null && screenshotHoverNode === node.javaNode
        val isExpanded = node.expanded.value

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordinates ->
                    val rowContentAbsY = coordinates.positionInRoot().y - containerWindowY + scrollState.value
                    val h = coordinates.size.height.toFloat()
                    onReportBounds(node.javaNode, rowContentAbsY..(rowContentAbsY + h))
                    if (isSelected) {
                        onReportSelectedContentY(rowContentAbsY, h)
                    }
                    if (isScreenshotHovered) {
                        onReportHoverContentY(rowContentAbsY, h)
                    }
                }
                .clip(RoundedCornerShape(4.dp))
                .background(
                    when {
                        isSelected -> Color(0xFF4CAF50)
                        isHovered -> Color(0xFFFFEB3B)
                        else -> Color.Transparent
                    }
                )
                .clickable {
                    onNodeSelected(node)
                }
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width((depth * 16).dp))

            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        when {
                            node.children.isNotEmpty() && isExpanded -> Color(0xFF4CAF50)
                            node.children.isNotEmpty() -> Color(0xFF2196F3)
                            else -> Color(0xFFBDBDBD)
                        }
                    )
                    .clickable {
                        if (node.children.isNotEmpty()) {
                            node.expanded.value = !node.expanded.value
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (node.children.isNotEmpty()) {
                        if (isExpanded) "▼" else "▶"
                    } else {
                        "●"
                    },
                    fontSize = 8.sp,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Text(
                text = node.displayName,
                fontSize = 11.sp,
                color = when {
                    isSelected -> Color.Black
                    isHovered -> Color.Black
                    else -> Color(0xFFE0E0E0)
                },
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
        }

        if (isExpanded && node.children.isNotEmpty()) {
            Column {
                node.children.forEach { child ->
                    TreeItem(
                        node = child,
                        depth = depth + 1,
                        selectedJavaNode = selectedJavaNode,
                        hoverJavaNode = hoverJavaNode,
                        screenshotHoverNode = screenshotHoverNode,
                        onNodeSelected = onNodeSelected,
                        scrollState = scrollState,
                        containerWindowY = containerWindowY,
                        onReportBounds = onReportBounds,
                        onReportSelectedContentY = onReportSelectedContentY,
                        onReportHoverContentY = onReportHoverContentY
                    )
                }
            }
        }
    }
}