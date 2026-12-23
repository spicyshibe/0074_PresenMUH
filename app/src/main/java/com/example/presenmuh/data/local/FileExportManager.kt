package com.example.presenmuh.data.local

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.presenmuh.data.model.RekapGajiRowDto
import java.io.File
import java.text.NumberFormat
import java.util.Locale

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
        File(context.filesDir, "reports").apply { if (!exists()) mkdirs() }
    }

    private val indonesianLocale: Locale by lazy {
        Locale.Builder().setLanguage("id").setRegion("ID").build()
    }

    fun formatRupiah(amount: Long): String {
        val formatter = NumberFormat.getNumberInstance(indonesianLocale)
        return "Rp${formatter.format(amount)}"
    }

    fun openFileWithViewer(file: LocalReportFile): Result<Intent> {
        return runCatching {
            val f = File(file.path)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                f
            )
            val mime = if (file.isPdf) "application/pdf" else "text/csv"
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
        val file = File(reportsDir, "rekap_gaji_${bulanAwal}_sd_${bulanAkhir}_${System.currentTimeMillis()}.csv")
        val sb = StringBuilder()
        sb.appendLine("Tanggal,Nama,MK,Semester,Tahun Ajaran,Status,Kehadiran,Tarif Status,Gaji")
        for (r in records) {
            sb.appendLine(
                "\"${csvEsc(r.tanggal.take(10))}\",\"${csvEsc(r.nama)}\",\"${csvEsc(r.matakuliah)}\"," +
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
        val lines = mutableListOf<String>()
        lines.add("REKAP PEROLEHAN GAJI PRESENMUH ($bulanAwal s.d. $bulanAkhir)")
        lines.add("===========================================================================")
        var grandTotal = 0L
        records.forEachIndexed { idx, r ->
            grandTotal += r.totalGaji
            lines.add("")
            lines.add("${idx + 1}. ${r.nama} [${r.statusPengajar}] | Tanggal: ${r.tanggal.take(10)}")
            lines.add("   MK / SMT / TA : ${r.matakuliah} | SMT ${r.semester} | TA ${r.tahunAjaran}")
            lines.add("   Kehadiran     : ${r.totalKehadiran} pertemuan x ${formatRupiah(r.tarifPerPertemuan)} = ${formatRupiah(r.totalGaji)}")
        }
        lines.add("")
        lines.add("===========================================================================")
        lines.add("TOTAL KESELURUHAN (${records.size} baris): ${formatRupiah(grandTotal)}")
        return writeLinesToPdf("rekap_gaji_${bulanAwal}_sd_${bulanAkhir}_${System.currentTimeMillis()}.pdf", lines)
    }

    private fun writeLinesToPdf(filename: String, lines: List<String>): LocalReportFile {
        val file = File(reportsDir, filename)
        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = 11.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val bodyPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 9f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas
        var y = 44f

        for ((index, line) in lines.withIndex()) {
            if (y > pageHeight - 48f) {
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = 44f
            }
            val paint = if (index == 0) titlePaint else bodyPaint
            canvas.drawText(line.take(92), 28f, y, paint)
            y += 16f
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
