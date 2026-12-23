package com.malubifrost.app.firmware

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.userAgent

private const val USER_AGENT = "Kiss2.0_FUS"
private const val BASE_URL = "https://fota-cloud-dn.ospserver.net:443/firmware"

data class FirmwareUpgradeEntry(
    val version: String,
    val fileSizeBytes: Long?,
    val rcount: Int?,
)

data class FirmwareUpdateInfo(
    val model: String,
    val region: String,
    val pda: String,
    val csc: String,
    val bootloader: String,
    val androidVersion: String?,
    val upgrades: List<FirmwareUpgradeEntry>,
) {
    val fullVersion: String get() = "$pda/$csc/$bootloader"
}

sealed interface UpdateCheckResult {
    data class Success(val info: FirmwareUpdateInfo) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

/**
 * Consults Samsung's public FOTA version endpoint (same feed used by the
 * official update check in Bifrost) to discover the latest firmware for a
 * model + CSC combination.
 */
class FirmwareUpdateChecker {
    private val client = HttpClient(httpEngineFactory())

    suspend fun checkLatest(model: String, region: String): UpdateCheckResult {
        val cleanModel = model.trim().uppercase()
        val cleanRegion = region.trim().uppercase()

        if (cleanModel.isEmpty() || cleanRegion.isEmpty()) {
            return UpdateCheckResult.Error("Informe o modelo e a região/CSC para consultar.")
        }

        return try {
            val xml = client.get("$BASE_URL/$cleanRegion/$cleanModel/version.xml") {
                userAgent(USER_AGENT)
                header("Accept", "application/xml, text/xml, */*")
            }.bodyAsText()
            parse(xml, cleanModel, cleanRegion)
        } catch (e: Exception) {
            UpdateCheckResult.Error(
                "Não foi possível consultar o servidor Samsung: ${e.message ?: "falha de rede"}"
            )
        }
    }

    fun close() = client.close()

    private fun parse(xml: String, model: String, region: String): UpdateCheckResult {
        val errorCode = REGEX_ERROR_CODE.find(xml)?.groupValues?.get(1)
        if (errorCode != null) {
            val message = REGEX_ERROR_MESSAGE.find(xml)?.groupValues?.get(1)
            return UpdateCheckResult.Error(
                if (errorCode.equals("AccessDenied", ignoreCase = true)) {
                    "Modelo ou CSC inválido, ou firmware não publicado para $model ($region)."
                } else {
                    "Erro do servidor Samsung ($errorCode): ${message ?: "sem detalhes"}"
                }
            )
        }

        val latestMatch = REGEX_LATEST.find(xml)
            ?: return UpdateCheckResult.Error("Nenhuma versão de firmware encontrada para $model ($region).")

        val androidVersion = latestMatch.groupValues[1].ifEmpty { null }
        val parts = latestMatch.groupValues[2].trim().split("/")
        if (parts.isEmpty() || parts[0].isBlank()) {
            return UpdateCheckResult.Error("Resposta do servidor sem versão válida para $model ($region).")
        }
        val pda = parts[0]
        val csc = parts.getOrNull(1)?.ifBlank { pda } ?: pda
        val bootloader = parts.getOrNull(2)?.ifBlank { pda } ?: pda

        val upgradeText = REGEX_UPGRADE_BLOCK.find(xml)?.groupValues?.get(1).orEmpty()
        val upgrades = REGEX_UPGRADE_ENTRY.findAll(upgradeText).map { match ->
            FirmwareUpgradeEntry(
                version = match.groupValues[3].trim(),
                rcount = match.groupValues[1].toIntOrNull(),
                fileSizeBytes = match.groupValues[2].toLongOrNull(),
            )
        }.take(10).toList()

        return UpdateCheckResult.Success(
            FirmwareUpdateInfo(
                model = model,
                region = region,
                pda = pda,
                csc = csc,
                bootloader = bootloader,
                androidVersion = androidVersion,
                upgrades = upgrades,
            )
        )
    }

    companion object {
        private val REGEX_ERROR_CODE = Regex("<Code>([^<]+)</Code>", RegexOption.IGNORE_CASE)
        private val REGEX_ERROR_MESSAGE = Regex("<Message>([^<]+)</Message>", RegexOption.IGNORE_CASE)
        private val REGEX_LATEST = Regex("""<latest(?:\s+o="(\d+)")?>([^<]+)</latest>""")
        private val REGEX_UPGRADE_BLOCK = Regex("<upgrade>(.*?)</upgrade>", RegexOption.DOT_MATCHES_ALL)
        private val REGEX_UPGRADE_ENTRY = Regex(
            """<value\s+rcount=['"](\d+)['"]\s+fwsize=['"](\d+)['"]>([^<]+)</value>"""
        )
    }
}
