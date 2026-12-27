package com.malubifrost.app.firmware

import android.os.Environment
import com.malubifrost.app.android.AppContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

internal actual fun openFirmwareOutput(fileName: String): FirmwareOutput {
    val context = runCatching { AppContext.appContext }.getOrNull()
    val dir = context?.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        ?: File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).path)
    if (!dir.exists()) dir.mkdirs()
    val file = File(dir, fileName)
    val stream = FileOutputStream(file)
    return object : FirmwareOutput {
        override suspend fun write(bytes: ByteArray) = withContext(Dispatchers.IO) {
            stream.write(bytes)
        }

        override fun close() = stream.close()
        override fun path(): String = file.absolutePath
    }
}
