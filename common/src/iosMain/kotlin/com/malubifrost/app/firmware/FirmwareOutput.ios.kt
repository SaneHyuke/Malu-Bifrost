package com.malubifrost.app.firmware

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.Foundation.NSHomeDirectory
import platform.posix.fclose
import platform.posix.fopen
import platform.posix.fwrite

@OptIn(ExperimentalForeignApi::class)
internal actual fun openFirmwareOutput(fileName: String): FirmwareOutput {
    val path = NSHomeDirectory() + "/Documents/" + fileName
    val file = fopen(path, "wb") ?: error("Não foi possível criar $path")
    return object : FirmwareOutput {
        override suspend fun write(bytes: ByteArray) = withContext(Dispatchers.Default) {
            if (bytes.isNotEmpty()) {
                bytes.usePinned { pinned ->
                    fwrite(pinned.addressOf(0), 1u, bytes.size.toULong(), file)
                }
            }
        }

        override fun close() {
            fclose(file)
        }

        override fun path(): String = path
    }
}
