package ui.`try`

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.android.ddmlib.Log

@Composable
fun CardItem() {
    Log.d("ssp", " recompose of CardItem.")
//    var quantity by mutableStateOf(1)
    var quantity by remember { mutableStateOf(1) }
    Row {
        Button(onClick = { ++quantity }) {
            Text("+")
        }
        Spacer(modifier = Modifier.width(20.dp))
        Text(quantity.toString(), modifier = Modifier.align(Alignment.CenterVertically))
        Spacer(modifier = Modifier.width(20.dp))
        Button(onClick = { --quantity }) {
            Text("-")
        }
    }
}

@Composable
fun CardItemWrapper(
    viewA: @Composable () -> Unit = {},
    viewB: @Composable () -> Unit = {}
) {
    Log.d("ssp", " recompose of CardItemWrapper.")
    Column {
        Text("-----------------------")
        viewA()
        Text("-----------------------")
        viewB()
        Text("-----------------------")
    }
}

@Composable
fun SimpleItemDisplay(flag: Boolean) {
    Log.d("ssp", " recompose of SimpleItemDisplay.")
    Row {
        Button(onClick = {  }) {
            Text("=")
        }
        Spacer(modifier = Modifier.width(20.dp))
        Text("display flag $flag", modifier = Modifier.align(Alignment.CenterVertically))
        Spacer(modifier = Modifier.width(20.dp))
        Button(onClick = {  }) {
            Text("=")
        }
    }
}

@Composable
fun SimpleItemTrigger(change: () -> Unit) {
    Log.d("ssp", " recompose of SimpleItemTrigger.")
    Row {
        Button(onClick = { change() }) {
            Text("=")
        }
        Spacer(modifier = Modifier.width(20.dp))
        Text("change flag value", modifier = Modifier.align(Alignment.CenterVertically))
        Spacer(modifier = Modifier.width(20.dp))
        Button(onClick = { change() }) {
            Text("=")
        }
    }
}

@Composable
fun ListComposable(myList: List<String>) {
    Column {
        Text("Count: ${myList.size}")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column {
                for (item in myList) {
                    Text("item: $item")
                }
            }
            Column {
                for (item in myList) {
                    Text("copy item: $item")
                }
            }
        }
    }
}
