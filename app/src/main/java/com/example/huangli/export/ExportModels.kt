package com.example.huangli.export

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

enum class PrintableExportFormat(
    val shortLabel: String,
    val title: String,
    val extension: String,
    val mimeType: String,
) {
    PDF(
        shortLabel = "PDF",
        title = "PDF（A4 排版 · 推荐打印）",
        extension = "pdf",
        mimeType = "application/pdf",
    ),
    DOCX(
        shortLabel = "Word",
        title = "Word 文档 (.docx)",
        extension = "docx",
        mimeType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
    ),
    XLSX(
        shortLabel = "Excel",
        title = "Excel 表格 (.xlsx)",
        extension = "xlsx",
        mimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
    ),
}

object ExportFileActions {

    fun exportDir(context: Context): File = File(context.cacheDir, "exports").apply { mkdirs() }

    fun shareFile(context: Context, file: File, mimeType: String, subject: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(intent, chooserTitle).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    fun printPdfFile(
        context: Context,
        pdfFile: File,
        jobName: String,
        landscape: Boolean,
        pageCount: Int = PrintDocumentInfo.PAGE_COUNT_UNKNOWN,
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager == null) {
            Toast.makeText(context, "当前设备不支持系统打印服务，已改为分享 PDF", Toast.LENGTH_SHORT).show()
            shareFile(context, pdfFile, PrintableExportFormat.PDF.mimeType, jobName, "分享 PDF 打印")
            return
        }
        val mediaSize = if (landscape) {
            PrintAttributes.MediaSize.ISO_A4.asLandscape()
        } else {
            PrintAttributes.MediaSize.ISO_A4.asPortrait()
        }
        val attributes = PrintAttributes.Builder()
            .setMediaSize(mediaSize)
            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()
        val adapter = PdfFilePrintAdapter(pdfFile = pdfFile, documentName = pdfFile.name, pageCount = pageCount)
        printManager.print(jobName, adapter, attributes)
    }

    fun formatMoneyYuan(cents: Long, symbol: String): String {
        val absYuan = "%.2f".format(Locale.US, kotlin.math.abs(cents) / 100.0)
        return if (cents < 0) "-$symbol$absYuan" else "$symbol$absYuan"
    }

    fun formatPlainYuan(cents: Long): String = "%.2f".format(Locale.US, cents / 100.0)
}

private class PdfFilePrintAdapter(
    private val pdfFile: File,
    private val documentName: String,
    private val pageCount: Int,
) : PrintDocumentAdapter() {

    override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes?,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback?,
        extras: Bundle?,
    ) {
        if (cancellationSignal?.isCanceled == true) {
            callback?.onLayoutCancelled()
            return
        }
        val info = PrintDocumentInfo.Builder(documentName)
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
            .apply {
                if (pageCount > 0) setPageCount(pageCount)
            }
            .build()
        callback?.onLayoutFinished(info, true)
    }

    override fun onWrite(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor?,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback?,
    ) {
        if (cancellationSignal?.isCanceled == true || destination == null) {
            callback?.onWriteCancelled()
            return
        }
        runCatching {
            FileInputStream(pdfFile).use { input ->
                FileOutputStream(destination.fileDescriptor).use { output ->
                    input.copyTo(output)
                }
            }
        }.onSuccess {
            callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        }.onFailure { error ->
            callback?.onWriteFailed(error.message ?: "打印文件写入失败")
        }
    }
}

object OfficeXmlHelper {

    fun escapeXml(raw: String): String {
        if (raw.isEmpty()) return ""
        val sb = StringBuilder(raw.length + 16)
        for (ch in raw) {
            when (ch) {
                '&' -> sb.append("&amp;")
                '<' -> sb.append("&lt;")
                '>' -> sb.append("&gt;")
                '"' -> sb.append("&quot;")
                '\'' -> sb.append("&apos;")
                else -> {
                    // Filter out illegal XML 1.0 control characters
                    if (ch == '\t' || ch == '\n' || ch == '\r' || ch.code >= 0x20) {
                        sb.append(ch)
                    }
                }
            }
        }
        return sb.toString()
    }

    fun writeZip(target: File, entries: Map<String, String>) {
        ZipOutputStream(FileOutputStream(target)).use { zip ->
            for ((path, content) in entries) {
                zip.putNextEntry(ZipEntry(path))
                zip.write(content.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
        }
    }

    fun colRef(colIndexZeroBased: Int, rowIndexOneBased: Int): String {
        var n = colIndexZeroBased + 1
        val col = StringBuilder()
        while (n > 0) {
            val rem = (n - 1) % 26
            col.append(('A'.code + rem).toChar())
            n = (n - 1) / 26
        }
        return "${col.reverse()}$rowIndexOneBased"
    }
}
