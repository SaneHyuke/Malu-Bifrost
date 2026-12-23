package com.malubifrost.app.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.malubifrost.app.components.QuietButton

data class HistoryItem(
    val model: String,
    val csc: String,
    val version: String,
    val date: String,
    val status: String
)

@Composable
fun HistoryPage() {
    val items = remember {
        mutableStateListOf(
            HistoryItem("SM-S918B", "ZTO", "S918BXXU7FJK1", "22/12/2026", "Concluído"),
            HistoryItem("SM-A546M", "ZVV", "A546MUBU5DWK1", "20/12/2026", "Na fila"),
            HistoryItem("SM-G990E", "EUX", "G990EXXU5FVK1", "18/12/2026", "Concluído")
        )
    }

    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Text("Histórico de downloads", style = MaterialTheme.typography.titleMedium)
            QuietButton("Limpar histórico", onClick = { items.clear() })
        }

        if (items.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Text("Nenhum registro ainda. Os downloads aparecem aqui.", Modifier.padding(16.dp))
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(items) { item ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${item.model} · ${item.csc}", style = MaterialTheme.typography.titleSmall)
                            Text(item.version, style = MaterialTheme.typography.bodySmall)
                            Text("${item.date} — ${item.status}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
