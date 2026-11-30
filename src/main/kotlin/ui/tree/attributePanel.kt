package ui.tree

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Divider
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val FILTERED_KEYS = setOf(
    "clickable", "scrollable", "long-clickable", "checkable", "focusable",
    "focused", "password", "checkable"
)

private val PREFERRED_ORDER = listOf(
    "class", "resource-id", "text", "content-desc",
    "bounds", "package", "index", "enabled", "selected"
)

private fun List<Pair<String, String>>.filteredAndSorted(): List<Pair<String, String>> {
    val filtered = filter { (k, v) ->
        k !in FILTERED_KEYS && !(k == "bounds" && v.isBlank())
    }
    val orderMap = PREFERRED_ORDER.withIndex().associate { it.value to it.index }
    return filtered.sortedWith(compareBy<Pair<String, String>> { orderMap[it.first] ?: Int.MAX_VALUE }.thenBy { it.first })
}

@Composable
fun AttributePanel(
    selectedNode: NodeModel?,
    hoverNode: NodeModel?,
    modifier: Modifier = Modifier
) {
    var showHover by remember { mutableStateOf(false) }
    val activeNode = if (showHover) hoverNode else selectedNode
    val sourceLabel = if (showHover) "Hover" else "Selected"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E1E))
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Attributes",
                color = Color(0xFFBB86FC),
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            val selSrc = remember { MutableInteractionSource() }
            val hovSrc = remember { MutableInteractionSource() }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (!showHover) Color(0xFF4CAF50) else Color(0xFF333333))
                        .clickable { showHover = false }
                        .hoverable(selSrc)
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
                        .background(if (showHover) Color(0xFFFFEB3B) else Color(0xFF333333))
                        .clickable { showHover = true }
                        .hoverable(hovSrc)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Hov",
                        color = if (showHover) Color.Black else Color.White,
                        fontSize = 9.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Divider(color = Color(0xFF444444))
        Spacer(modifier = Modifier.height(4.dp))

        if (activeNode == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (showHover) {
                        "Hover over the screenshot or hierarchy\nto see attributes"
                    } else {
                        "No element selected\nClick on the screenshot or tree to select"
                    },
                    color = Color.Gray,
                    fontSize = 11.sp
                )
            }
            return
        }

        val filteredAttrs = activeNode.attributes.filteredAndSorted()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            filteredAttrs.forEach { (key, value) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                ) {
                    Text(
                        text = "$key:",
                        color = Color(0xFF82AAFF),
                        fontSize = 10.sp,
                        modifier = Modifier.width(80.dp)
                    )
                    Text(
                        text = if (value.isBlank()) "—" else value,
                        color = if (value.isBlank()) Color.Gray else Color(0xFFC3E88D),
                        fontSize = 10.sp,
                        modifier = Modifier.weight(1f),
                        maxLines = 3
                    )
                }
            }

            val b = activeNode.bounds
            if (b != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Divider(color = Color(0xFF444444))
                Spacer(modifier = Modifier.height(4.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Size:", color = Color(0xFFFFCB6B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("${b.width} x ${b.height} px", color = Color.White, fontSize = 10.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Position:", color = Color(0xFFFFCB6B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("(${b.x}, ${b.y})", color = Color.White, fontSize = 10.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Source: $sourceLabel",
                color = if (showHover) Color(0xFFFFEB3B) else Color(0xFF4CAF50),
                fontSize = 9.sp
            )
        }
    }
}