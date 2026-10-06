package com.orbo.shared.store

/** Encrypts whole store snapshots at rest (S-06 §5). Implementations never log plaintext. */
interface BlobCipher {
    fun encrypt(plain: ByteArray): ByteArray
    fun decrypt(blob: ByteArray): ByteArray
}
