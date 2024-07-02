package ui.tree

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// 组合元素绘制，迭代的方式进行，子元素是 NodeBox 节点
@ExperimentalAnimationApi
@Composable
fun node(
    modifier: Modifier = Modifier,
    nodeModel: NodeModel,
    viewLevel: Int
) {
    Column(
        horizontalAlignment = Alignment.Start
    ) {
        var isChildrenShown by remember { mutableStateOf(nodeModel.expanded) }

        nodeBox(
            modifier = modifier.clickable(onClick = {
                isChildrenShown = !isChildrenShown
                nodeModel.expanded = !nodeModel.expanded
            }),
            isExpanded = isChildrenShown
        )

        Spacer(modifier = Modifier.size(8.dp)
//            .background(color = Color.Blue)
        )

        AnimatedVisibility(visible = isChildrenShown) {
            Row() {
                if (nodeModel.children.isNotEmpty()) {
                    Spacer(modifier = Modifier.size(10.dp)
//                        .background(color = Color.Red)
                    )
                }
                Column(
                    modifier = modifier,
                    verticalArrangement = Arrangement.Center
                ) {
                    nodeModel.children.forEachIndexed { index, model ->
                        node(nodeModel = model, viewLevel = viewLevel + 1)
                        if (index != nodeModel.children.size - 1) {
                            Spacer(modifier = Modifier.size(4.dp)
//                                .background(color = Color.DarkGray)
                            )
                        }
                    }
                }
            }
        }
    }
}

// 子元素
@Composable
fun nodeBox(modifier: Modifier = Modifier, isExpanded: Boolean) {
    Box(
        modifier = modifier.size(8.dp)
            .background(color = if (isExpanded) Color.Green else Color.Blue)
    )
}

// 封装内部实现，对外改名字
@ExperimentalAnimationApi
@Preview
@Composable
fun treePreview() {
    node(
        nodeModel = rootModel(),
        viewLevel = 0
    )
}

// 内部数据结构
data class NodeModel(
    val children: List<NodeModel> = emptyList(),
    var expanded: Boolean = true
)

// 内部数据的结构化构造，对外改个名字
private fun rootModel(): NodeModel {
    return NodeModel(
        listOf(
            NodeModel(
                listOf(
                    NodeModel(
                        listOf(
                            NodeModel(
                                listOf(
                                    NodeModel(
                                        listOf(
                                            NodeModel(
                                                listOf(
                                                    NodeModel(
                                                        listOf(
                                                            NodeModel(),
                                                            NodeModel(),
                                                            NodeModel(),
                                                        )
                                                    ),
                                                    NodeModel(
                                                        listOf(
                                                            NodeModel(),
                                                            NodeModel(),
                                                            NodeModel(),
                                                        )
                                                    ),
                                                )
                                            ),
                                            NodeModel(
                                                listOf(
                                                    NodeModel(),
                                                    NodeModel(),
                                                    NodeModel(),
                                                )
                                            ),
                                        )
                                    ),
                                    NodeModel(
                                        listOf(
                                            NodeModel(),
                                            NodeModel(),
                                            NodeModel(),
                                        )
                                    ),
                                )
                            ),
                            NodeModel(
                                listOf(
                                    NodeModel(),
                                    NodeModel(),
                                    NodeModel(),
                                )
                            ),
                        )
                    ),
                    NodeModel(
                        listOf(
                            NodeModel(),
                            NodeModel(),
                            NodeModel(),
                        )
                    ),
                    NodeModel(
                        listOf(
                            NodeModel(),
                            NodeModel(),
                            NodeModel(),
                        )
                    )
                )
            ),

            NodeModel(
                listOf(
                    NodeModel(
                        listOf(
                            NodeModel(
                                listOf(
                                    NodeModel(
                                        listOf(
                                            NodeModel(
                                                listOf(
                                                    NodeModel(
                                                        listOf(
                                                            NodeModel(),
                                                            NodeModel(),
                                                            NodeModel(),
                                                        )
                                                    ),
                                                    NodeModel(
                                                        listOf(
                                                            NodeModel(),
                                                            NodeModel(),
                                                            NodeModel(),
                                                        )
                                                    ),
                                                )
                                            ),
                                            NodeModel(
                                                listOf(
                                                    NodeModel(),
                                                    NodeModel(),
                                                    NodeModel(),
                                                )
                                            ),
                                        )
                                    ),
                                    NodeModel(
                                        listOf(
                                            NodeModel(),
                                            NodeModel(),
                                            NodeModel(),
                                        )
                                    ),
                                )
                            ),
                            NodeModel(
                                listOf(
                                    NodeModel(),
                                    NodeModel(),
                                    NodeModel(),
                                )
                            ),
                        )
                    ),
                    NodeModel(
                        listOf(
                            NodeModel(),
                            NodeModel(),
                            NodeModel(),
                        )
                    ),
                    NodeModel(
                        listOf(
                            NodeModel(),
                            NodeModel(),
                            NodeModel(),
                        )
                    )
                )
            ),
        )
    )
}