package com.example.presenmuh.data.local

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.presenmuh.R
import com.example.presenmuh.data.model.RekapGajiRowDto
import java.io.File
import java.text.NumberFormat

data class LocalReportFile(
    val name: String,
    val path: String,
    val sizeBytes: Long,
    val isPdf: Boolean,
    val lastModified: Long
)

/**
 * Generates, saves to filesDir/reports/, lists, and opens local PDF A4 and UTF-8 CSV
 * payroll reports via FileProvider (FR-45).
 */
class FileExportManager(private val context: Context) {

    private val reportsDir: File by lazy {
        File(context.filesDir, AppConstants.Export.REPORTS_DIR).apply { if (!exists()) mkdirs() }
    }

    fun formatRupiah(amount: Long): String {
        val formatter = NumberFormat.getNumberInstance(AppConstants.Format.LOCALE_INDONESIA)
        return "${context.getString(R.string.currency_prefix)}${formatter.format(amount)}"
    }

    fun openFileWithViewer(file: LocalReportFile): Result<Intent> {
        return runCatching {
            val f = File(file.path)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}${AppConstants.Export.FILE_PROVIDER_SUFFIX}",
                f
            )
            val mime = if (file.isPdf) AppConstants.Export.MIME_PDF else AppConstants.Export.MIME_CSV
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mime)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }

    fun exportPayrollCsv(
        records: List<RekapGajiRowDto>,
        bulanAwal: String,
        bulanAkhir: String
    ): LocalReportFile {
        val filename = buildReportFilename(bulanAwal, bulanAkhir, AppConstants.Export.EXT_CSV)
        val file = File(reportsDir, filename)
        val sb = StringBuilder()
        sb.appendLine(context.getString(R.string.csv_payroll_header))
        for (r in records) {
            sb.appendLine(
                "\"${csvEsc(r.tanggal.take(AppConstants.Bounds.ISO_DATE_LEN))}\"," +
                    "\"${csvEsc(r.nama)}\",\"${csvEsc(r.matakuliah)}\"," +
                    "${r.semester},\"${csvEsc(r.tahunAjaran)}\",\"${csvEsc(r.statusPengajar)}\"," +
                    "${r.totalKehadiran},${r.tarifPerPertemuan},${r.totalGaji}"
            )
        }
        file.writeText(sb.toString(), Charsets.UTF_8)
        return toReportFile(file, isPdf = false)
    }

    fun exportPayrollPdf(
        records: List<RekapGajiRowDto>,
        bulanAwal: String,
        bulanAkhir: String
    ): LocalReportFile {
        val divider = context.getString(R.string.pdf_payroll_divider)
        val lines = mutableListOf<String>()
        lines.add(context.getString(R.string.pdf_payroll_title_fmt, bulanAwal, bulanAkhir))
        lines.add(divider)
        var grandTotal = 0L
        records.forEachIndexed { idx, r ->
            grandTotal += r.totalGaji
            lines.add("")
            lines.add(
                context.getString(
                    R.string.pdf_payroll_row_header_fmt,
                    idx + 1,
                    r.nama,
                    r.statusPengajar,
                    r.tanggal.take(AppConstants.Bounds.ISO_DATE_LEN)
                )
            )
            lines.add(
                context.getString(
                    R.string.pdf_payroll_row_course_fmt,
                    r.matakuliah,
                    r.semester,
                    r.tahunAjaran
                )
            )
            lines.add(
                context.getString(
                    R.string.pdf_payroll_row_pay_fmt,
                    r.totalKehadiran,
                    formatRupiah(r.tarifPerPertemuan),
                    formatRupiah(r.totalGaji)
                )
            )
        }
        lines.add("")
        lines.add(divider)
        lines.add(context.getString(R.string.pdf_payroll_grand_total_fmt, records.size, formatRupiah(grandTotal)))
        val filename = buildReportFilename(bulanAwal, bulanAkhir, AppConstants.Export.EXT_PDF)
        return writeLinesToPdf(filename, lines)
    }

    private fun buildReportFilename(bulanAwal: String, bulanAkhir: String, ext: String): String =
        "${AppConstants.Export.REPORT_PREFIX}${bulanAwal}${AppConstants.Export.REPORT_RANGE_JOINER}${bulanAkhir}_${System.currentTimeMillis()}$ext"

    private fun writeLinesToPdf(filename: String, lines: List<String>): LocalReportFile {
        val file = File(reportsDir, filename)
        val doc = PdfDocument()
        val pageWidth = AppConstants.Export.PDF_PAGE_WIDTH
        val pageHeight = AppConstants.Export.PDF_PAGE_HEIGHT
        val titlePaint = Paint().apply {
            color = ContextCompat.getColor(context, R.color.pdf_title_text)
            textSize = AppConstants.Export.PDF_TITLE_TEXT_SIZE
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val bodyPaint = Paint().apply {
            color = ContextCompat.getColor(context, R.color.pdf_body_text)
            textSize = AppConstants.Export.PDF_BODY_TEXT_SIZE
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas
        var y = AppConstants.Export.PDF_START_Y

        for ((index, line) in lines.withIndex()) {
            if (y > pageHeight - AppConstants.Export.PDF_BOTTOM_MARGIN) {
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = AppConstants.Export.PDF_START_Y
            }
            val paint = if (index == 0) titlePaint else bodyPaint
            canvas.drawText(
                line.take(AppConstants.Export.PDF_MAX_LINE_CHARS),
                AppConstants.Export.PDF_LEFT_X,
                y,
                paint
            )
            y += AppConstants.Export.PDF_LINE_STEP
        }
        doc.finishPage(page)
        file.outputStream().use { out -> doc.writeTo(out) }
        doc.close()
        return toReportFile(file, isPdf = true)
    }

    private fun csvEsc(text: String): String = text.replace("\"", "\"\"")

    private fun toReportFile(f: File, isPdf: Boolean) = LocalReportFile(
        name = f.name,
        path = f.absolutePath,
        sizeBytes = f.length(),
        isPdf = isPdf,
        lastModified = f.lastModified()
    )
}
