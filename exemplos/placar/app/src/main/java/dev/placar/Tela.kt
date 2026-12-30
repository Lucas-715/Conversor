package dev.placar

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun Placar() {
    var a by remember { mutableStateOf(0) }
    var b by remember { mutableStateOf(0) }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Color(0xFF101B22), primary = Color(0xFFAAEE76)
    )) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.safeDrawingPadding().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically)
            ) {
                Text("PLACAR", style = MaterialTheme.typography.labelLarge)
                Text("$a × $b", style = MaterialTheme.typography.displayLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(onClick = { a = marcar(a) }) { Text("Time A") }
                    Button(onClick = { b = marcar(b) }) { Text("Time B") }
                }
                OutlinedButton(onClick = { a = 0; b = 0 }) { Text("Zerar") }
            }
        }
    }
}
