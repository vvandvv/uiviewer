package ui.tree

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Divider
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AttributePanel(
    selectedNode: NodeModel?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E1E))
            .padding(8.dp)
    ) {
        Text(
            text = "Attributes",
            color = Color(0xFFBB86FC),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))
        Divider(color = Color(0xFF444444))
        Spacer(modifier = Modifier.height(4.dp))

        if (selectedNode == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No element selected\nClick on the screenshot or tree to select",
                    color = Color.Gray,
                    fontSize = 11.sp
                )
            }
            return
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            selectedNode.attributes.forEach { (key, value) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                ) {
                    Text(
                        text = "$key:",
                        color = Color(0xFF82AAFF),
                        fontSize = 10.sp,
                        modifier = Modifier.width(100.dp)
                    )
                    Text(
                        text = value,
                        color = Color(0xFFC3E88D),
                        fontSize = 10.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (selectedNode.bounds != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Divider(color = Color(0xFF444444))
                Spacer(modifier = Modifier.height(4.dp))

                val b = selectedNode.bounds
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
        }
    }
}
