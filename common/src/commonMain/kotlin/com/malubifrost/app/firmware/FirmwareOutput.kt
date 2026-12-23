package com.malubifrost.app.firmware

internal interface FirmwareOutput {
    suspend fun write(bytes: ByteArray)
    fun close()
    fun path(): String
}

internal expect fun openFirmwareOutput(fileName: String): FirmwareOutput
