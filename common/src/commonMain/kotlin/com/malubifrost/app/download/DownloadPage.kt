package com.malubifrost.app.download

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.malubifrost.app.components.PrimaryButton
import com.malubifrost.app.components.SecondaryButton

private val CSC_HINTS = listOf("ZTO (Brasil)", "ZVV (Brasil Vivo)", "ZBM (Brasil Claro)", "TMM (Brasil TIM)", "XAR (EUA)", "EUX (Europa)", "ARO (Argentina)")

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@androidx.compose.runtime.Composable
fun DownloadPage() {
    var model by remember { mutableStateOf("") }
    var csc by remember { mutableStateOf("") }
    var pda by remember { mutableStateOf("") }
    var working by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Preencha os dados do aparelho para iniciar a consulta.") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Dados do modelo", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = model, onValueChange = { model = it },
                    label = { Text("Modelo (ex.: SM-S918B)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = csc, onValueChange = { csc = it },
                    label = { Text("Região / CSC (ex.: ZTO)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pda, onValueChange = { pda = it },
                    label = { Text("Versão / PDA (opcional, ex.: S918BXXU)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                androidx.compose.foundation.layout.Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PrimaryButton(
                        text = if (working) "Buscando…" else "Baixar firmware",
                        onClick = {
                            working = true
                            status = "Consulta iniciada para $model ($csc). Neste build limpo a conexão de rede não está embutida; configure o backend em Ajustes."
                        },
                        enabled = !working && model.isNotBlank()
                    )
                    SecondaryButton("Limpar campos", onClick = {
                        model = ""; csc = ""; pda = ""
                    })
                }
                if (working) {
                    androidx.compose.foundation.layout.Row(
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.padding(4.dp), strokeWidth = 2.dp)
                        Text("Verificando disponibilidade…", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("CSCs comuns", style = MaterialTheme.typography.titleSmall)
                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CSC_HINTS.forEach { hint ->
                        AssistChip(onClick = { csc = hint.substringBefore(" ") }, label = { Text(hint) })
                    }
                }
            }
        }
    }
}
