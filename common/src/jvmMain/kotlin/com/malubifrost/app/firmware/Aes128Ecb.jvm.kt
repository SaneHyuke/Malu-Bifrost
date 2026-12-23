package com.malubifrost.app.firmware

import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

internal actual object Aes128Ecb {
    private fun cipher(mode: Int, key: ByteArray): Cipher =
        Cipher.getInstance("AES/ECB/NoPadding").apply {
            init(mode, SecretKeySpec(key, "AES"))
        }

    actual fun encryptBlock(input: ByteArray, key: ByteArray): ByteArray =
        cipher(Cipher.ENCRYPT_MODE, key).doFinal(input)

    actual fun decrypt(input: ByteArray, key: ByteArray): ByteArray =
        cipher(Cipher.DECRYPT_MODE, key).doFinal(input)
}
