package com.malubifrost.app.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.malubifrost.app.Res
import com.malubifrost.app.logo
import org.jetbrains.compose.resources.painterResource

@Composable
fun AboutPage() {
    Column(
        Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(Res.drawable.logo),
            contentDescription = null,
            tint = androidx.compose.ui.graphics.Color.Unspecified,
            modifier = Modifier.size(96.dp)
        )
        Text("Malu Bifrost", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Samsung firmware downloader", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Mantenedor: Sane Hyuke", style = MaterialTheme.typography.titleSmall)
                Text("Versão: 2.1.0", style = MaterialTheme.typography.bodySmall)
                Text("Plataformas: Windows, Linux, macOS, Android, iOS", style = MaterialTheme.typography.bodySmall)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Funcionalidades da interface", style = MaterialTheme.typography.titleSmall)
                Text("· Cadastro de modelo, CSC e versão de firmware", style = MaterialTheme.typography.bodySmall)
                Text("· Área de descriptografia enc4 / enc5", style = MaterialTheme.typography.bodySmall)
                Text("· Histórico local de consultas", style = MaterialTheme.typography.bodySmall)
                Text("· Tema claro/escuro com paleta inspirada na Samsung One UI", style = MaterialTheme.typography.bodySmall)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Licença", style = MaterialTheme.typography.titleSmall)
                Text("MIT License · Copyright (c) 2026 Sane Hyuke", style = MaterialTheme.typography.bodySmall)
                Text("Projeto original escrito do zero; nenhum componente de código-fonte de terceiros é redistribuído aqui.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
