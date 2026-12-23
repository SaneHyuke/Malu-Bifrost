package com.malubifrost.app.firmware

internal expect object Aes128Ecb {
    fun encryptBlock(input: ByteArray, key: ByteArray): ByteArray
    fun decrypt(input: ByteArray, key: ByteArray): ByteArray
}

internal fun ByteArray.toHexString(): String {
    val digits = "0123456789abcdef"
    return buildString(size * 2) {
        for (b in this@toHexString) {
            val v = b.toInt() and 0xff
            append(digits[v ushr 4])
            append(digits[v and 0x0f])
        }
    }
}
