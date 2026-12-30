package dev.calculadora

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun Calculadora() {
    var primeiro by remember { mutableStateOf("12") }
    var segundo by remember { mutableStateOf("3") }
    var operacao by remember { mutableStateOf(Operacao.DIVISAO) }
    MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF20584B))) {
        Surface(Modifier.fillMaxSize(), color = Color(0xFFF4F6EF)) {
            Column(
                modifier = Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Calculadora", style = MaterialTheme.typography.headlineMedium)
                OutlinedTextField(primeiro, { primeiro = it }, Modifier.fillMaxWidth(),
                    label = { Text("Primeiro número") }, singleLine = true)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (item in Operacao.entries) {
                        FilterChip(selected = operacao == item, onClick = { operacao = item },
                            label = { Text(item.simbolo) }, modifier = Modifier.weight(1f))
                    }
                }
                OutlinedTextField(segundo, { segundo = it }, Modifier.fillMaxWidth(),
                    label = { Text("Segundo número") }, singleLine = true)
                HorizontalDivider()
                Text("Resultado", style = MaterialTheme.typography.labelLarge)
                Text(calcular(primeiro, segundo, operacao),
                    style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
                TextButton(onClick = { primeiro = "0"; segundo = "0"; operacao = Operacao.SOMA }) {
                    Text("Limpar")
                }
            }
        }
    }
}
