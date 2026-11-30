import com.detc.uiviewer.UiAutomatorModel
import com.detc.uiviewer.tree.AttributePair
import com.detc.uiviewer.tree.BasicTreeNode

fun BasicTreeNode.coversPoint(x: Int, y: Int): Boolean {
    return x >= this.x && x <= this.x + this.width && y >= this.y && y <= this.y + this.height
}

fun UiAutomatorModel.getAllNodesAtPoint(x: Int, y: Int): List<BasicTreeNode> {
    val leafMost = updateSelectionForCoordinates(x, y) ?: return emptyList()
    val chain = mutableListOf<BasicTreeNode>()
    var cur: BasicTreeNode? = leafMost
    while (cur != null) {
        if (cur.coversPoint(x, y)) {
            chain.add(cur)
        }
        cur = cur.parent
    }
    chain.reverse()
    return chain
}

fun List<BasicTreeNode>.sameBoundsGroup(): List<BasicTreeNode> {
    if (isEmpty()) return emptyList()
    val group = mutableListOf<BasicTreeNode>()
    group.add(last())
    for (i in size - 1 downTo 1) {
        val cur = this[i]
        val parent = this[i - 1]
        if (cur.x == parent.x && cur.y == parent.y &&
            cur.width == parent.width && cur.height == parent.height) {
            group.add(parent)
        } else {
            break
        }
    }
    group.reverse()
    return group
}

fun UiAutomatorModel.searchNodes(keyword: String, fields: Set<String>): List<BasicTreeNode> {
    val result = mutableListOf<BasicTreeNode>()
    if (keyword.isBlank()) return result

    val isRegex = keyword.startsWith("/") && keyword.endsWith("/") && keyword.length > 2
    val regex = if (isRegex) {
        try { Regex(keyword.substring(1, keyword.length - 1), RegexOption.IGNORE_CASE) }
        catch (_: Exception) { null }
    } else null

    val isCamelInitial = !isRegex && keyword.length >= 2 && keyword.all { it.isUpperCase() || it.isDigit() } && keyword.any { it.isUpperCase() }

    val kwLower = keyword.lowercase()
    for (node in getAllNodes()) {
        val attrs = node.attributesArray ?: continue
        for (attr in attrs) {
            val pair = attr as? AttributePair ?: continue
            if (pair.key !in fields) continue
            val value = pair.value ?: continue

            val matched = when {
                regex != null -> regex.containsMatchIn(value)
                isCamelInitial -> {
                    val uppercaseLetters = value.filter { it.isUpperCase() || it.isDigit() }.lowercase()
                    if (uppercaseLetters.isNotEmpty()) {
                        uppercaseLetters.contains(kwLower)
                    } else {
                        value.lowercase().contains(kwLower)
                    }
                }
                else -> value.lowercase().contains(kwLower)
            }
            if (matched) {
                result.add(node)
                break
            }
        }
    }
    return result
}