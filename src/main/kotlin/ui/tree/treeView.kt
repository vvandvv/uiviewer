package ui.tree

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TreeView(
    modifier: Modifier = Modifier,
    rootNodes: List<NodeModel>,
    selectedNode: NodeModel?,
    onNodeSelected: (NodeModel?) -> Unit
) {
    Column(modifier = modifier) {
        rootNodes.forEachIndexed { index, node ->
            TreeItem(
                node = node,
                depth = 0,
                selectedNode = selectedNode,
                onNodeSelected = onNodeSelected
            )
            if (index != rootNodes.size - 1) {
                Spacer(modifier = Modifier.height(2.dp))
            }
        }
    }
}

@Composable
private fun TreeItem(
    node: NodeModel,
    depth: Int,
    selectedNode: NodeModel?,
    onNodeSelected: (NodeModel?) -> Unit
) {
    Column {
        val isSelected = selectedNode != null && selectedNode.javaNode === node.javaNode
        val isExpanded = remember { mutableStateOf(node.expanded) }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(
                    when {
                        isSelected -> Color(0xFFBB86FC)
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
                            node.children.isNotEmpty() && isExpanded.value -> Color(0xFF4CAF50)
                            node.children.isNotEmpty() -> Color(0xFF2196F3)
                            else -> Color(0xFFBDBDBD)
                        }
                    )
                    .clickable {
                        if (node.children.isNotEmpty()) {
                            isExpanded.value = !isExpanded.value
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (node.children.isNotEmpty()) {
                        if (isExpanded.value) "▼" else "▶"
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
                    else -> Color(0xFFE0E0E0)
                },
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
        }

        if (isExpanded.value && node.children.isNotEmpty()) {
            Column {
                node.children.forEach { child ->
                    TreeItem(
                        node = child,
                        depth = depth + 1,
                        selectedNode = selectedNode,
                        onNodeSelected = onNodeSelected
                    )
                }
            }
        }
    }
}
