package com.malubifrost.app.firmware

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.prepareGet
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.http.userAgent
import io.ktor.utils.io.readAvailable

private const val FUS_HOST = "https://neofussvr.sslcs.cdngc.net"
private const val DOWNLOAD_HOST = "http://cloud-neofussvr.samsungmobile.com"
private const val USER_AGENT = "SMART 2.0"

/** Public AES-128 key used by Samsung Smart Switch / samloader FUS auth. */
private val AUTH_KEY = byteArrayOf(
    0x42, 0x2e, 0x73, 0x73, 0x36, 0x17, 0xae.toByte(), 0x2b,
    0x19, 0x89.toByte(), 0x40, 0xfd.toByte(), 0x4e, 0x32, 0xb0.toByte(), 0xa5.toByte(),
)

private const val INITIAL_AUTH =
    "FUS nonce=\"\", signature=\"\", nc=\"\", type=\"\", realm=\"\""

data class BinaryFirmwareInfo(
    val fileName: String,
    val modelPath: String,
    val sizeBytes: Long,
    val logicValue: String,
    val version: String,
    val modelType: String,
    val crc: String?,
)

data class DownloadProgress(val downloaded: Long, val total: Long)

/**
 * Samsung FUS (Firmware Update Server) client: nonce handshake, binary inform,
 * binary init and decrypted firmware stream download.
 */
class FusDownloadClient {
    private val client = HttpClient(httpEngineFactory()) {
        install(HttpTimeout) {
            requestTimeoutMillis = null
            connectTimeoutMillis = 60_000
            socketTimeoutMillis = 180_000
        }
    }

    private var nonce = ""
    private val cookies = LinkedHashMap<String, String>()

    fun close() = client.close()

    private fun cookieHeader(): String =
        cookies.entries.joinToString("; ") { (k, v) -> "$k=$v" }

    private fun authHeader(): String {
        val block = nonce.take(16).padEnd(16, '0').toByteArray()
        val signature = Aes128Ecb.encryptBlock(block, AUTH_KEY).toHexString()
        return "FUS nonce=\"$nonce\", signature=\"$signature\", nc=\"\", type=\"\", realm=\"\", newauth=\"1\""
    }

    private fun consumeHeaders(response: HttpResponse) {
        response.headers["NONCE"]?.let { nonce = it }
            ?: response.headers["nonce"]?.let { nonce = it }
        response.headers.getAll("Set-Cookie").orEmpty().forEach { header ->
            val pair = header.substringBefore(';').trim()
            val eq = pair.indexOf('=')
            if (eq > 0) {
                cookies[pair.substring(0, eq)] = pair.substring(eq + 1)
            }
        }
    }

    private suspend fun post(path: String, body: String, authenticated: Boolean): String {
        val response = client.post("$FUS_HOST/$path") {
            headers {
                append("Authorization", if (authenticated) authHeader() else INITIAL_AUTH)
                userAgent(USER_AGENT)
                if (cookies.isNotEmpty()) append("Cookie", cookieHeader())
            }
            setBody(body)
        }
        consumeHeaders(response)
        return response.bodyAsText()
    }

    private suspend fun generateNonce() {
        post("NF_SmartDownloadGenerateNonce.do", "", authenticated = false)
        if (nonce.isBlank()) error("O servidor Samsung não retornou um nonce válido.")
    }

    private fun logicCheck(input: String, nonceValue: String): String = buildString {
        nonceValue.forEach { ch ->
            val idx = ch.code and 0xf
            if (idx < input.length) append(input[idx])
        }
    }

    private fun tag(xml: String, name: String): String? =
        Regex("<$name><Data>([^<]+)</Data></$name>").find(xml)?.groupValues?.get(1)

    private fun status(xml: String): String? =
        Regex("<Status>([^<]+)</Status>").find(xml)?.groupValues?.get(1)

    suspend fun binaryInform(model: String, region: String, version: String): BinaryFirmwareInfo {
        if (nonce.isBlank()) generateNonce()

        suspend fun request(): String {
            val fw = version.split("/").let { parts ->
                when {
                    parts.size >= 4 -> parts.take(4).joinToString("/")
                    parts.size == 3 -> "${parts[0]}/${parts[1]}/${parts[2]}/${parts[0]}"
                    else -> error("Versão de firmware inválida: $version")
                }
            }
            val xml = buildString {
                append("""<FUSMsg><FUSHdr><ProtoVer>1.0</ProtoVer><SessionID>0</SessionID><MsgID>1</MsgID></FUSHdr>""")
                append("<FUSBody><Put><CmdID>1</CmdID>")
                append("<ACCESS_MODE><Data>1</Data></ACCESS_MODE>")
                append("<BINARY_NATURE><Data>1</Data></BINARY_NATURE>")
                append("<REQUEST_TYPE><Data>2</Data></REQUEST_TYPE>")
                append("<LOGIC_CHECK><Data>${logicCheck(fw, nonce)}</Data></LOGIC_CHECK>")
                append("<BINARY_SW_VERSION><Data>$fw</Data></BINARY_SW_VERSION>")
                append("<BINARY_LOCAL_CODE><Data>$region</Data></BINARY_LOCAL_CODE>")
                append("<BINARY_MODEL_NAME><Data>$model</Data></BINARY_MODEL_NAME>")
                append("</Put><Get><CmdID>2</CmdID><BINARY_SW_VERSION></BINARY_SW_VERSION></Get></FUSBody></FUSMsg>")
            }
            return post("NF_SmartDownloadBinaryInform.do", xml, authenticated = true)
        }

        var response = request()
        if (status(response) == "401") {
            generateNonce()
            response = request()
        }
        val st = status(response)
        if (st != "S00" && st != "200") {
            throw IllegalStateException("Servidor Samsung recusou a consulta ($st). Tente novamente.")
        }

        val fileName = tag(response, "BINARY_NAME")
            ?: throw IllegalStateException("Servidor não retornou o nome do arquivo de firmware.")
        val modelPath = tag(response, "MODEL_PATH")
            ?: throw IllegalStateException("Servidor não retornou o caminho do firmware.")
        val size = tag(response, "BINARY_BYTE_SIZE")?.toLongOrNull()
            ?: throw IllegalStateException("Servidor não retornou o tamanho do firmware.")

        return BinaryFirmwareInfo(
            fileName = fileName,
            modelPath = modelPath,
            sizeBytes = size,
            logicValue = tag(response, "LOGIC_VALUE_FACTORY")
                ?: tag(response, "LOGIC_VALUE_HOME")
                ?: error("Servidor não retornou a chave lógica do firmware."),
            version = tag(response, "BINARY_SW_VERSION") ?: version,
            modelType = tag(response, "DEVICE_MODEL_TYPE").orEmpty(),
            crc = tag(response, "BINARY_CRC"),
        )
    }

    suspend fun binaryInit(info: BinaryFirmwareInfo, region: String) {
        generateNonce()
        val baseName = info.fileName.substringBefore('.')
        val special = if (baseName.length > 16) baseName.takeLast(16) else baseName
        val xml = buildString {
            append("""<FUSMsg><FUSHdr><ProtoVer>1.0</ProtoVer><SessionID>0</SessionID><MsgID>1</MsgID></FUSHdr>""")
            append("<FUSBody><Put><BINARY_NAME><Data>${info.fileName}</Data></BINARY_NAME>")
            append("<LOGIC_CHECK><Data>${logicCheck(special, nonce)}</Data></LOGIC_CHECK>")
            append("</Put></FUSBody></FUSMsg>")
        }
        val response = post("NF_SmartDownloadBinaryInitForMass.do", xml, authenticated = true)
        val st = status(response)
        if (st != "S00" && st != "200") {
            throw IllegalStateException("Falha ao iniciar o download ($st) para $region.")
        }
    }

    /**
     * Downloads and decrypts the `.enc4` stream to a ZIP, invoking [onChunk]
     * with plaintext bytes and [onProgress] with encrypted-byte progress.
     */
    suspend fun download(
        info: BinaryFirmwareInfo,
        onProgress: (DownloadProgress) -> Unit,
        onChunk: suspend (ByteArray) -> Unit,
    ) {
        val keyString = logicCheck(info.version, info.logicValue)
        val key = Md5.digest(keyString.toByteArray())
        val url = "$DOWNLOAD_HOST/NF_SmartDownloadBinaryForMass.do?file=${info.modelPath}${info.fileName}"

        client.prepareGet(url) {
            headers {
                append("Authorization", authHeader())
                userAgent(USER_AGENT)
                if (cookies.isNotEmpty()) append("Cookie", cookieHeader())
            }
        }.execute { response ->
            if (response.status.value !in 200..299) {
                throw IllegalStateException(
                    "Servidor de download retornou HTTP ${response.status.value}. " +
                        "Tente novamente ou use outra rede."
                )
            }

            val channel = response.bodyAsChannel()
            val buffer = ByteArray(1024 * 1024)
            var pendingEncrypted = ByteArray(0)
            var heldPlain = ByteArray(0)
            var totalRead = 0L

            while (true) {
                val read = channel.readAvailable(buffer)
                if (read <= 0) break
                val data = if (pendingEncrypted.isEmpty()) {
                    buffer.copyOfRange(0, read)
                } else {
                    pendingEncrypted + buffer.copyOfRange(0, read)
                }
                val aligned = (data.size / 16) * 16
                if (aligned > 0) {
                    val plain = Aes128Ecb.decrypt(data.copyOfRange(0, aligned), key)
                    if (heldPlain.isNotEmpty()) onChunk(heldPlain)
                    val lastStart = plain.size - 16
                    heldPlain = plain.copyOfRange(lastStart, plain.size)
                    if (lastStart > 0) onChunk(plain.copyOfRange(0, lastStart))
                }
                pendingEncrypted = data.copyOfRange(aligned, data.size)
                totalRead += read
                onProgress(DownloadProgress(totalRead, info.sizeBytes))
            }

            if (pendingEncrypted.isNotEmpty()) {
                throw IllegalStateException("Arquivo de firmware incompleto ou corrompido.")
            }
            if (heldPlain.isNotEmpty()) {
                val pad = heldPlain.last().toInt() and 0xff
                val usable = if (pad in 1..16) heldPlain.size - pad else heldPlain.size
                if (usable > 0) onChunk(heldPlain.copyOfRange(0, usable))
            }
        }
    }
}
