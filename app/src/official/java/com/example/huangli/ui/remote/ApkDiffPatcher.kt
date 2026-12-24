package com.example.huangli.ui.remote

import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.security.MessageDigest
import java.util.zip.GZIPInputStream

/**
 * Pure-Kotlin byte-exact APK differential patcher (HDIFF1 format).
 * Reconstructs the target APK bit-for-bit from the currently installed APK + tiny .hdiff patch,
 * preserving v1/v2/v3 APK signatures and verifying SHA-256 before installation.
 *
 * Only compiled into the 'official' flavor.
 */
object ApkDiffPatcher {
    private val MAGIC = byteArrayOf(
        'H'.code.toByte(), 'D'.code.toByte(), 'I'.code.toByte(), 'F'.code.toByte(),
        'F'.code.toByte(), '1'.code.toByte(), 0, 0,
    )
    private const val OP_EOF = 0
    private const val OP_COPY = 1
    private const val OP_LITERAL = 2

    fun applyPatch(
        oldApkFile: File,
        patchFile: File,
        outApkFile: File,
    ): Result<Unit> = runCatching {
        require(oldApkFile.isFile && oldApkFile.canRead()) { "Installed base APK is unreadable" }
        require(patchFile.isFile && patchFile.length() > 48L) { "Patch file is invalid" }

        outApkFile.parentFile?.mkdirs()
        if (outApkFile.exists()) outApkFile.delete()

        val sha256 = MessageDigest.getInstance("SHA-256")
        var writtenBytes = 0L

        FileInputStream(patchFile).use { rawIn ->
            val hdr = DataInputStream(BufferedInputStream(rawIn))
            val magic = ByteArray(8)
            hdr.readFully(magic)
            require(magic.contentEquals(MAGIC)) { "Unsupported patch format" }

            val targetSize = hdr.readLong()
            require(targetSize > 0L) { "Invalid target size" }

            val expectedSha256 = ByteArray(32)
            hdr.readFully(expectedSha256)

            val buf = ByteArray(64 * 1024)
            RandomAccessFile(oldApkFile, "r").use { oldRaf ->
                DataInputStream(BufferedInputStream(GZIPInputStream(hdr))).use { ops ->
                    BufferedOutputStream(FileOutputStream(outApkFile), 64 * 1024).use { out ->
                        while (true) {
                            val op = ops.readUnsignedByte()
                            when (op) {
                                OP_EOF -> break
                                OP_COPY -> {
                                    val oldOffset = ops.readLong()
                                    val length = ops.readInt()
                                    require(oldOffset >= 0L && length > 0) { "Invalid COPY op" }
                                    oldRaf.seek(oldOffset)
                                    var remain = length
                                    while (remain > 0) {
                                        val toRead = minOf(remain, buf.size)
                                        oldRaf.readFully(buf, 0, toRead)
                                        out.write(buf, 0, toRead)
                                        sha256.update(buf, 0, toRead)
                                        writtenBytes += toRead
                                        remain -= toRead
                                    }
                                }
                                OP_LITERAL -> {
                                    val length = ops.readInt()
                                    require(length > 0) { "Invalid LITERAL op" }
                                    var remain = length
                                    while (remain > 0) {
                                        val toRead = minOf(remain, buf.size)
                                        ops.readFully(buf, 0, toRead)
                                        out.write(buf, 0, toRead)
                                        sha256.update(buf, 0, toRead)
                                        writtenBytes += toRead
                                        remain -= toRead
                                    }
                                }
                                else -> error("Unknown patch op: $op")
                            }
                        }
                        out.flush()
                    }
                }
            }

            if (writtenBytes != targetSize) {
                outApkFile.delete()
                error("Size mismatch: expected $targetSize, got $writtenBytes")
            }
            val actualSha = sha256.digest()
            if (!actualSha.contentEquals(expectedSha256)) {
                outApkFile.delete()
                error("SHA-256 verification failed after patching")
            }
        }
    }
}
