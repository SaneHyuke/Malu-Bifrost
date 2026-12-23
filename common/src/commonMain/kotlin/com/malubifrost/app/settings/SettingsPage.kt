package com.malubifrost.app.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsPage(darkTheme: Boolean, onDarkThemeChange: (Boolean) -> Unit) {
    var wifiOnly by remember { mutableStateOf(false) }
    var autoDecrypt by remember { mutableStateOf(true) }
    var account by remember { mutableStateOf("") }

    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Aparência", style = MaterialTheme.typography.titleMedium)
                androidx.compose.foundation.layout.Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Modo escuro")
                    Switch(checked = darkTheme, onCheckedChange = onDarkThemeChange)
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Download", style = MaterialTheme.typography.titleMedium)
                androidx.compose.foundation.layout.Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Apenas Wi-Fi")
                    Switch(checked = wifiOnly, onCheckedChange = { wifiOnly = it })
                }
                androidx.compose.foundation.layout.Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Descriptografar após baixar")
                    Switch(checked = autoDecrypt, onCheckedChange = { autoDecrypt = it })
                }
                OutlinedTextField(
                    value = account,
                    onValueChange = { account = it },
                    label = { Text("Conta do servidor de firmware (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.padding(16.dp)) {
                Text("Manutenção", style = MaterialTheme.typography.titleSmall)
                Text("App: Malu Bifrost", style = MaterialTheme.typography.bodySmall)
                Text("Mantenedor: Sane Hyuke", style = MaterialTheme.typography.bodySmall)
                Text("Versão: 2.1.0", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
