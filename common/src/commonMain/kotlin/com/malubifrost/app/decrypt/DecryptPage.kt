package com.malubifrost.app.decrypt

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.malubifrost.app.components.PrimaryButton
import com.malubifrost.app.components.SecondaryButton

@androidx.compose.runtime.Composable
fun DecryptPage() {
    var file by remember { mutableStateOf("") }
    var key by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("Escolha um arquivo .enc4 ou .enc5 e informe a chave de descriptografia.") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Descriptografar firmware", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = file, onValueChange = { file = it },
                    label = { Text("Caminho do arquivo (enc4 / enc5)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = key, onValueChange = { key = it },
                    label = { Text("Chave (hex)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryButton("Descriptografar", onClick = {
                        result = if (file.isBlank() || key.isBlank()) {
                            "Informe o arquivo e a chave antes de continuar."
                        } else {
                            "Arquivo preparado: $file . Este build não executa o decodificador; conecte o backend de firmware nesta aba."
                        }
                    })
                    SecondaryButton("Procurar arquivo…", onClick = {
                        result = "Seletor de arquivos da plataforma será conectado aqui."
                    })
                }
                Text(result, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.padding(16.dp)) {
                Text("Formatos suportados pela interface", style = MaterialTheme.typography.titleSmall)
                Text("· Encrypted firmware (.enc4 / .enc5)", style = MaterialTheme.typography.bodySmall)
                Text("· Arquivo binário .tar após a decodificação", style = MaterialTheme.typography.bodySmall)
                Text("· Chave derivada do modelo e região do aparelho", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
