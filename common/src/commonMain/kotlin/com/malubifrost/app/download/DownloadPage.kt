package com.malubifrost.app.download

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.malubifrost.app.components.PrimaryButton
import com.malubifrost.app.components.SecondaryButton
import com.malubifrost.app.firmware.DownloadProgress
import com.malubifrost.app.firmware.FirmwareUpdateChecker
import com.malubifrost.app.firmware.FirmwareUpdateInfo
import com.malubifrost.app.firmware.FusDownloadClient
import com.malubifrost.app.firmware.UpdateCheckResult
import com.malubifrost.app.firmware.openFirmwareOutput
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val CSC_HINTS = listOf("ZTO (Brasil)", "ZVV (Brasil Vivo)", "ZBM (Brasil Claro)", "TMM (Brasil TIM)", "XAR (EUA)", "EUX (Europa)", "ARO (Argentina)")

private fun formatSize(bytes: Long?): String = when {
    bytes == null -> ""
    bytes >= 1_000_000_000 -> {
        val whole = bytes / 1_000_000_000
        val decimals = (bytes % 1_000_000_000 / 10_000_000).toString().padStart(2, '0')
        "$whole.$decimals GB"
    }
    bytes >= 1_000_000 -> "${bytes / 1_000_000} MB"
    else -> "${bytes / 1_000} KB"
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun DownloadPage() {
    var model by remember { mutableStateOf("") }
    var csc by remember { mutableStateOf("") }
    var pda by remember { mutableStateOf("") }
    var working by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Preencha modelo e CSC: o PDA mais recente é verificado automaticamente.") }
    var result by remember { mutableStateOf<FirmwareUpdateInfo?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var autoCheckedKey by remember { mutableStateOf<String?>(null) }
    var downloading by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf<DownloadProgress?>(null) }
    var downloadMessage by remember { mutableStateOf<String?>(null) }
    var downloadError by remember { mutableStateOf<String?>(null) }
    var downloadedPath by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val checker = remember { FirmwareUpdateChecker() }
    val downloader = remember { FusDownloadClient() }
    DisposableEffect(checker, downloader) {
        onDispose {
            checker.close()
            downloader.close()
        }
    }

    suspend fun runCheck() {
        working = true
        result = null
        error = null
        when (val check = checker.checkLatest(model, csc)) {
            is UpdateCheckResult.Success -> {
                result = check.info
                status = "Último PDA verificado automaticamente para ${check.info.model} (${check.info.region})."
            }
            is UpdateCheckResult.Error -> {
                error = check.message
                status = check.message
            }
        }
        working = false
    }

    suspend fun runDownload(info: FirmwareUpdateInfo) {
        downloading = true
        downloadError = null
        downloadedPath = null
        progress = null
        try {
            val version4 = listOf(info.pda, info.csc, info.bootloader, info.pda).joinToString("/")
            val binary = downloader.binaryInform(info.model, info.region, version4)
            downloadMessage = "Iniciando ${binary.fileName} (${formatSize(binary.sizeBytes)})…"
            downloader.binaryInit(binary, info.region)
            val outputName = binary.fileName.removeSuffix(".enc4").let { if (it.endsWith(".zip")) it else "$it.zip" }
            val output = openFirmwareOutput(outputName)
            try {
                downloader.download(
                    binary,
                    onProgress = { progress = it },
                    onChunk = { output.write(it) },
                )
            } finally {
                output.close()
            }
            downloadedPath = output.path()
            downloadMessage = "Download concluído: $outputName"
        } catch (e: Exception) {
            downloadError = "Falha no download: ${e.message ?: "erro desconhecido"}"
            downloadMessage = null
        } finally {
            progress = null
            downloading = false
        }
    }

    // Consulta automática do PDA assim que modelo e CSC estiverem completos.
    LaunchedEffect(model, csc) {
        val key = "${model.trim().uppercase()}|${csc.trim().uppercase()}"
        if (model.trim().length >= 5 && csc.trim().length == 3) {
            if (key != autoCheckedKey) {
                delay(700)
                autoCheckedKey = key
                runCheck()
            }
        } else {
            result = null
            error = null
            status = "Preencha modelo e CSC: o PDA mais recente é verificado automaticamente."
        }
    }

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
                    label = { Text("Seu PDA atual (opcional, para comparar)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryButton(
                        text = if (working) "Verificando…" else "Verificar novamente",
                        onClick = { scope.launch { runCheck() } },
                        enabled = !working && model.isNotBlank() && csc.isNotBlank()
                    )
                    SecondaryButton("Limpar campos", onClick = {
                        model = ""; csc = ""; pda = ""
                        result = null
                        error = null
                        autoCheckedKey = null
                        status = "Preencha modelo e CSC: o PDA mais recente é verificado automaticamente."
                    })
                }
                if (working) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.padding(4.dp), strokeWidth = 2.dp)
                        Text("Verificando PDA no servidor Samsung…", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        result?.let { info ->
            val enteredPda = pda.trim().uppercase()
            val isUpToDate = enteredPda.isNotEmpty() &&
                (enteredPda == info.pda || enteredPda == info.fullVersion)

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        when {
                            enteredPda.isEmpty() -> "Último PDA disponível"
                            isUpToDate -> "Seu aparelho está atualizado"
                            else -> "Atualização disponível"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text("Modelo: ${info.model} · CSC: ${info.region}", style = MaterialTheme.typography.bodySmall)
                    Text("PDA / CSC / Bootloader:", style = MaterialTheme.typography.labelMedium)
                    Text(info.fullVersion, style = MaterialTheme.typography.titleSmall)
                    info.androidVersion?.let {
                        Text("Android: $it", style = MaterialTheme.typography.bodySmall)
                    }
                    if (enteredPda.isNotEmpty() && !isUpToDate) {
                        Text(
                            "PDA informado: $enteredPda → mais recente: ${info.pda}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    SecondaryButton("Usar PDA mais recente", onClick = { pda = info.pda })
                    PrimaryButton(
                        text = if (downloading) "Baixando…" else "Baixar firmware",
                        onClick = { scope.launch { runDownload(info) } },
                        enabled = !downloading && !working,
                    )
                    if (downloading) {
                        val p = progress
                        if (p != null && p.total > 0) {
                            LinearProgressIndicator(
                                progress = { (p.downloaded.toFloat() / p.total.toFloat()).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text(
                                "${formatSize(p.downloaded)} / ${formatSize(p.total)}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        } else {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                    }
                    downloadMessage?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall)
                    }
                    downloadedPath?.let {
                        Text("Salvo em: $it", style = MaterialTheme.typography.bodySmall)
                    }
                    downloadError?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            if (info.upgrades.isNotEmpty()) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Últimos caminhos de atualização (PDA/CSC/Bootloader)", style = MaterialTheme.typography.titleSmall)
                        info.upgrades.take(5).forEach { entry ->
                            val size = formatSize(entry.fileSizeBytes)
                            Text(
                                if (size.isEmpty()) entry.version else "${entry.version} · $size",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        if (error != null) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Text(
                    error ?: "",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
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
