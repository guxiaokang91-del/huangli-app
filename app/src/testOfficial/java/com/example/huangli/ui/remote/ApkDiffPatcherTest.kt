package com.example.huangli.ui.remote

import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.File
import java.security.MessageDigest
import java.util.zip.GZIPOutputStream
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ApkDiffPatcherTest {

    @Test
    fun appliesHdiff1PatchBitForBitAndRejectsTampering() {
        val tmpDir = createTempDir(prefix = "hdiff_test")
        try {
            val sharedChunk = ByteArray(120_000) { (it * 31 % 251).toByte() }
            val oldBytes = sharedChunk + "OLD_DEX_V90".toByteArray()
            val newBytes = sharedChunk + "NEW_DEX_V91_UPDATED_CONTENT".toByteArray()

            val oldFile = File(tmpDir, "old.apk").apply { writeBytes(oldBytes) }
            val patchFile = File(tmpDir, "delta.hdiff")
            val outFile = File(tmpDir, "rebuilt.apk")

            // Build HDIFF1 patch: COPY(0, sharedChunk.size) + LITERAL("NEW_DEX_V91_UPDATED_CONTENT") + EOF
            val targetSha = MessageDigest.getInstance("SHA-256").digest(newBytes)
            val opsRaw = ByteArrayOutputStream().apply {
                DataOutputStream(this).use { dos ->
                    dos.writeByte(1) // OP_COPY
                    dos.writeLong(0L)
                    dos.writeInt(sharedChunk.size)
                    val delta = "NEW_DEX_V91_UPDATED_CONTENT".toByteArray()
                    dos.writeByte(2) // OP_LITERAL
                    dos.writeInt(delta.size)
                    dos.write(delta)
                    dos.writeByte(0) // OP_EOF
                }
            }.toByteArray()

            val gzOps = ByteArrayOutputStream().apply {
                GZIPOutputStream(this).use { it.write(opsRaw) }
            }.toByteArray()

            ByteArrayOutputStream().apply {
                DataOutputStream(this).use { dos ->
                    dos.write("HDIFF1\u0000\u0000".toByteArray(Charsets.US_ASCII))
                    dos.writeLong(newBytes.size.toLong())
                    dos.write(targetSha)
                    dos.write(gzOps)
                }
            }.toByteArray().also { patchFile.writeBytes(it) }

            // Patch must be drastically smaller than full APK
            assertTrue(patchFile.length() < newBytes.size / 10)

            // Apply patch and verify byte-exact equality
            val ok = ApkDiffPatcher.applyPatch(oldFile, patchFile, outFile)
            assertTrue(ok.isSuccess)
            assertArrayEquals(newBytes, outFile.readBytes())

            // Tampering with old base APK must fail SHA-256 check
            val corruptedOld = File(tmpDir, "corrupted.apk").apply {
                val bad = oldBytes.copyOf()
                bad[500] = (bad[500].toInt() xor 0xFF).toByte()
                writeBytes(bad)
            }
            val badResult = ApkDiffPatcher.applyPatch(corruptedOld, patchFile, File(tmpDir, "bad.apk"))
            assertTrue(badResult.isFailure)
        } finally {
            tmpDir.deleteRecursively()
        }
    }
}
