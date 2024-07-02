package ui.tree

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// 组合元素绘制，迭代的方式进行，子元素是 NodeBox 节点
@ExperimentalAnimationApi
@Composable
fun treeView(
    modifier: Modifier = Modifier,
    nodeModel: NodeModel,
    viewLevel: Int
) {
    Column(
        horizontalAlignment = Alignment.Start
    ) {
        var isChildrenShown by remember { mutableStateOf(nodeModel.expanded) }

        itemView(
            modifier = modifier.clickable(onClick = {
                isChildrenShown = !isChildrenShown
                nodeModel.expanded = !nodeModel.expanded
            }),
            isExpanded = isChildrenShown,
            itemLabel = nodeModel.name
        )

        Spacer(
            modifier = Modifier.size(8.dp)
//            .background(color = Color.Blue)
        )

        AnimatedVisibility(visible = isChildrenShown) {
            Row() {
                if (nodeModel.children.isNotEmpty()) {
                    Spacer(
                        modifier = Modifier.size(34.dp)
//                        .background(color = Color.Red)
                    )
                }
                Column(
                    modifier = modifier,
                    verticalArrangement = Arrangement.Center
                ) {
                    nodeModel.children.forEachIndexed { index, model ->
                        treeView(nodeModel = model, viewLevel = viewLevel + 1)
                        if (index != nodeModel.children.size - 1) {
                            Spacer(
                                modifier = Modifier.size(4.dp)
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
fun itemView(modifier: Modifier = Modifier, isExpanded: Boolean, itemLabel: String) {
    Row(modifier.background(Color.White)) {
        Spacer(
            modifier = modifier.size(width = 5.dp, height = 8.dp)
                .align(Alignment.CenterVertically)
        )
        Box(
            modifier = modifier.size(8.dp)
                .background(color = if (isExpanded) Color.Green else Color.Blue)
                .align(Alignment.CenterVertically)
        )
        Spacer(
            modifier = modifier.size(width = 5.dp, height = 8.dp)
                .align(Alignment.CenterVertically)
        )
        Text(itemLabel, modifier = modifier.align(Alignment.CenterVertically))
        Spacer(
            modifier = modifier.size(width = 5.dp, height = 8.dp)
                .align(Alignment.CenterVertically)
        )
    }
}

// 封装内部实现，对外改名字
@ExperimentalAnimationApi
@Preview
@Composable
fun treePreview() {
    val treeNodes = rootModel()
    Column(modifier = Modifier.absolutePadding(top = 100.dp, left = 60.dp)) {
        for (nodeModel in treeNodes) {
            treeView(
                nodeModel = nodeModel,
                viewLevel = 0
            )
        }
    }
}

// 内部数据结构
data class NodeModel(
    val name: String,
    val children: List<NodeModel> = emptyList(),
    var expanded: Boolean = false
)

private fun templateNode(): NodeModel {
    return NodeModel(
        "lv1",
        listOf(
            NodeModel(
                "lv2",
                listOf(
                    NodeModel(
                        "lv3",
                        listOf(
                            NodeModel(
                                "lv4",
                                listOf(
                                    NodeModel(
                                        "lv5",
                                        listOf(
                                            NodeModel(
                                                "lv6",
                                                listOf(
                                                    NodeModel(
                                                        "lv7",
                                                        listOf(
                                                            NodeModel(
                                                                "lv8"
                                                            ),
                                                            NodeModel(
                                                                "lv8"
                                                            ),
                                                            NodeModel(
                                                                "lv8"
                                                            ),
                                                        )
                                                    ),
                                                    NodeModel(
                                                        "lv7",
                                                        listOf(
                                                            NodeModel(
                                                                "lv8"
                                                            ),
                                                            NodeModel(
                                                                "lv8"
                                                            ),
                                                            NodeModel(
                                                                "lv8"
                                                            ),
                                                        )
                                                    ),
                                                )
                                            ),
                                            NodeModel(
                                                "lv6",
                                                listOf(
                                                    NodeModel(
                                                        "lv7"
                                                    ),
                                                    NodeModel(
                                                        "lv7"
                                                    ),
                                                    NodeModel(
                                                        "lv7"
                                                    ),
                                                )
                                            ),
                                        )
                                    ),
                                    NodeModel(
                                        "lv5",
                                        listOf(
                                            NodeModel(
                                                "lv6"
                                            ),
                                            NodeModel(
                                                "lv6"
                                            ),
                                            NodeModel(
                                                "lv6"
                                            ),
                                        )
                                    ),
                                )
                            ),
                            NodeModel(
                                "lv4",
                                listOf(
                                    NodeModel(
                                        "lv5"
                                    ),
                                    NodeModel(
                                        "lv5"
                                    ),
                                    NodeModel(
                                        "lv5"
                                    ),
                                )
                            ),
                        )
                    ),
                    NodeModel(
                        "lv3",
                        listOf(
                            NodeModel(
                                "lv4"
                            ),
                            NodeModel(
                                "lv4"
                            ),
                            NodeModel(
                                "lv4"
                            ),
                        )
                    ),
                    NodeModel(
                        "lv3",
                        listOf(
                            NodeModel(
                                "lv4"
                            ),
                            NodeModel(
                                "lv4"
                            ),
                            NodeModel(
                                "lv4"
                            ),
                        )
                    )
                ),
                expanded = true
            ),
            NodeModel(
                "lv2",
                listOf(
                    NodeModel(
                        "lv3",
                        listOf(
                            NodeModel(
                                "lv4",
                                listOf(
                                    NodeModel(
                                        "lv5",
                                        listOf(
                                            NodeModel(
                                                "lv6",
                                                listOf(
                                                    NodeModel(
                                                        "lv7",
                                                        listOf(
                                                            NodeModel(
                                                                "lv8",
                                                            ),
                                                            NodeModel(
                                                                "lv8",
                                                            ),
                                                            NodeModel(
                                                                "lv8",
                                                            ),
                                                        )
                                                    ),
                                                    NodeModel(
                                                        "lv7",
                                                        listOf(
                                                            NodeModel(
                                                                "lv8",
                                                            ),
                                                            NodeModel(
                                                                "lv8",
                                                            ),
                                                            NodeModel(
                                                                "lv8",
                                                            ),
                                                        )
                                                    ),
                                                )
                                            ),
                                            NodeModel(
                                                "lv6",
                                                listOf(
                                                    NodeModel(
                                                        "lv7",
                                                    ),
                                                    NodeModel(
                                                        "lv7",
                                                    ),
                                                    NodeModel(
                                                        "lv7",
                                                    ),
                                                )
                                            ),
                                        )
                                    ),
                                    NodeModel(
                                        "lv5",
                                        listOf(
                                            NodeModel(
                                                "lv6",
                                            ),
                                            NodeModel(
                                                "lv6",
                                            ),
                                            NodeModel(
                                                "lv6",
                                            ),
                                        )
                                    ),
                                )
                            ),
                            NodeModel(
                                "lv4",
                                listOf(
                                    NodeModel(
                                        "lv5",
                                    ),
                                    NodeModel(
                                        "lv5",
                                    ),
                                    NodeModel(
                                        "lv5",
                                    ),
                                )
                            ),
                        )
                    ),
                    NodeModel(
                        "lv3",
                        listOf(
                            NodeModel(
                                "lv4",
                            ),
                            NodeModel(
                                "lv4",
                            ),
                            NodeModel(
                                "lv4",
                            ),
                        )
                    ),
                    NodeModel(
                        "lv3",
                        listOf(
                            NodeModel(
                                "lv4",
                            ),
                            NodeModel(
                                "lv4",
                            ),
                            NodeModel(
                                "lv4",
                            ),
                        )
                    )
                ),
                expanded = true
            ),
        ),
        expanded = true
    )
}

// 内部数据的结构化构造，对外改个名字
private fun rootModel(): List<NodeModel> {
    return listOf(
        templateNode(),
        templateNode(),
        templateNode()
    )
}