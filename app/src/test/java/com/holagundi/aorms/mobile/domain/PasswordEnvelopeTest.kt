package com.holagundi.aorms.mobile.domain

import org.junit.Assert.*
import org.junit.Test

class PasswordEnvelopeTest {
    private val password = "sample strong passphrase".toCharArray()
    @Test fun roundTripAndRandomization() {
        val plain = "Private practice information".toByteArray()
        val first = PasswordEnvelope.encrypt(plain,password,1024)
        val second = PasswordEnvelope.encrypt(plain,password,1024)
        assertFalse(first.contentEquals(second)); assertTrue(PasswordEnvelope.isEncrypted(first))
        assertArrayEquals(plain,PasswordEnvelope.decrypt(first,password,1024))
        assertFalse(first.toString(Charsets.ISO_8859_1).contains("Private practice"))
    }
    @Test fun readsFilesWrittenWithTheEarlierMarker() {
        // An envelope exactly as earlier releases wrote it: the earlier 8-byte marker, version 1, 600,000 iterations, salt, nonce; the
        // header is the GCM associated data.
        val marker = com.holagundi.aorms.mobile.compat.LegacyIds.PROTECTED_FILE_MARKER.toByteArray(Charsets.US_ASCII)
        val salt = ByteArray(16) { it.toByte() }; val nonce = ByteArray(12) { (it + 1).toByte() }
        val header = java.io.ByteArrayOutputStream().also { s -> java.io.DataOutputStream(s).use { it.write(marker); it.writeByte(1); it.writeInt(600_000); it.write(salt); it.write(nonce) } }.toByteArray()
        val spec = javax.crypto.spec.PBEKeySpec(password, salt, 600_000, 256)
        val key = javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        val sealed = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding").run {
            init(javax.crypto.Cipher.ENCRYPT_MODE, javax.crypto.spec.SecretKeySpec(key, "AES"), javax.crypto.spec.GCMParameterSpec(128, nonce)); updateAAD(header); doFinal("older file".toByteArray())
        }
        val file = header + sealed
        assertTrue(PasswordEnvelope.isEncrypted(file))
        assertArrayEquals("older file".toByteArray(), PasswordEnvelope.decrypt(file, password, 1024))
        assertEquals("AORMSSEC", PasswordEnvelope.encrypt(byteArrayOf(1), password, 1024).copyOfRange(0, 8).toString(Charsets.US_ASCII))
    }
    @Test fun rejectsWrongPasswordAndTampering() {
        val bytes = PasswordEnvelope.encrypt("confidential".toByteArray(),password,1024)
        assertTrue(runCatching { PasswordEnvelope.decrypt(bytes,"wrong password".toCharArray(),1024) }.isFailure)
        bytes[bytes.lastIndex] = (bytes.last().toInt() xor 1).toByte()
        assertTrue(runCatching { PasswordEnvelope.decrypt(bytes,password,1024) }.isFailure)
    }
    @Test fun rejectsHeaderWorkFactorBomb() {
        val bytes = PasswordEnvelope.encrypt(byteArrayOf(1),password,1024)
        bytes[9] = 127
        assertTrue(runCatching { PasswordEnvelope.decrypt(bytes,password,1024) }.isFailure)
    }
    @Test fun rejectsWeakPasswordAndOversize() {
        assertTrue(runCatching { PasswordEnvelope.encrypt(byteArrayOf(1),"short".toCharArray(),1024) }.isFailure)
        assertTrue(runCatching { PasswordEnvelope.encrypt(ByteArray(20),password,10) }.isFailure)
        assertTrue(runCatching { PasswordEnvelope.readBounded(ByteArray(20).inputStream(),10) }.isFailure)
        assertTrue(runCatching { PasswordEnvelope.decrypt(ByteArray(200),password,100) }.isFailure)
    }
    @Test fun rejectsTruncationAndUnknownVersion() {
        val bytes = PasswordEnvelope.encrypt(byteArrayOf(1),password,1024)
        assertTrue(runCatching { PasswordEnvelope.decrypt(bytes.copyOf(12),password,1024) }.isFailure)
        bytes[8] = 2
        assertTrue(runCatching { PasswordEnvelope.decrypt(bytes,password,1024) }.isFailure)
    }
}
