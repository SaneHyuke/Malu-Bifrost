package com.malubifrost.app.firmware

internal actual object Aes128Ecb {
    actual fun encryptBlock(input: ByteArray, key: ByteArray): ByteArray =
        Aes128EcbKotlin.encryptBlock(input, key)

    actual fun decrypt(input: ByteArray, key: ByteArray): ByteArray =
        Aes128EcbKotlin.decrypt(input, key)
}
