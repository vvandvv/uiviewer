package ui.tree

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import com.detc.uiviewer.tree.BasicTreeNode
import com.detc.uiviewer.tree.UiNode

class NodeModel(
    val displayName: String,
    val bounds: RectModel?,
    val attributes: List<Pair<String, String>>,
    val javaNode: BasicTreeNode,
    val children: MutableList<NodeModel> = mutableListOf(),
    expanded: Boolean = false,
) {
    var expanded: MutableState<Boolean> = mutableStateOf(expanded)
}

data class RectModel(val x: Int, val y: Int, val width: Int, val height: Int) {
    val left: Int get() = x
    val top: Int get() = y
    val right: Int get() = x + width
    val bottom: Int get() = y + height
}

fun BasicTreeNode.toNodeModel(): NodeModel {
    val bounds = if (this is UiNode) {
        RectModel(x, y, width, height)
    } else if (this.width > 0 || this.height > 0) {
        RectModel(x, y, width, height)
    } else {
        null
    }

    val attributes = if (this is UiNode) {
        getAttributes().entries.map { it.key to it.value }
    } else {
        emptyList()
    }

    val name = this.toString() ?: this.javaClass.simpleName

    val model = NodeModel(
        displayName = name,
        bounds = bounds,
        attributes = attributes,
        expanded = false,
        javaNode = this
    )
    for (child in this.children) {
        model.children.add(child.toNodeModel())
    }
    return model
}

fun NodeModel.findNodeByJava(target: BasicTreeNode?): NodeModel? {
    if (target == null) return null
    if (javaNode === target) return this
    for (child in children) {
        val found = child.findNodeByJava(target)
        if (found != null) return found
    }
    return null
}