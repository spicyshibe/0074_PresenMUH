package com.example.presenmuh.data.local

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.presenmuh.data.model.RekapGajiDto
import com.example.presenmuh.data.model.RekapKehadiranDto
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
 * Generates, saves, lists, and opens local PDF and CSV recap reports
 * satisfying FR-50 through FR-54 and Pedoman D.9 Local File Storage.
 */
class FileExportManager(private val context: Context) {

    private val reportsDir: File by lazy {
        File(context.filesDir, "PresenMUH").apply { if (!exists()) mkdirs() }
    }

    fun formatIdr(amount: Long): String {
        val formatter = NumberFormat.getNumberInstance(Locale("in", "ID"))
        return "IDR ${formatter.format(amount)}"
    }

    fun listSavedReports(): List<LocalReportFile> {
        return reportsDir.listFiles()
            ?.filter { it.isFile && (it.name.endsWith(".pdf") || it.name.endsWith(".csv")) }
            ?.sortedByDescending { it.lastModified() }
            ?.map {
                LocalReportFile(
                    name = it.name,
                    path = it.absolutePath,
                    sizeBytes = it.length(),
                    isPdf = it.name.endsWith(".pdf"),
                    lastModified = it.lastModified()
                )
            } ?: emptyList()
    }

    fun readFilePreviewText(file: LocalReportFile): String {
        val f = File(file.path)
        if (!f.exists()) return "File tidak ditemukan."
        return if (file.isPdf) {
            "Dokumen PDF (${file.name}, ${file.sizeBytes} bytes).\nLokasi: ${file.path}"
        } else {
            f.readText(Charsets.UTF_8)
        }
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

    fun exportAttendanceCsv(records: List<RekapKehadiranDto>): LocalReportFile {
        val file = File(reportsDir, "rekap_kehadiran_${System.currentTimeMillis()}.csv")
        val sb = StringBuilder()
        sb.appendLine("Matakuliah,Kelas,Asisten,Pertemuan Terlaksana,NIM Siswa,Nama Siswa,Status Enrollment,Hadir,Izin,Sakit,Alpa")
        for (j in records) {
            if (j.siswaSummary.isEmpty()) {
                sb.appendLine("\"${csvEsc(j.matakuliah)}\",\"${csvEsc(j.kelas)}\",\"${csvEsc(j.namaAsisten)}\",${j.totalPertemuanTerlaksana},-,-,-,-,-,-,-")
            } else {
                for (s in j.siswaSummary) {
                    sb.appendLine(
                        "\"${csvEsc(j.matakuliah)}\",\"${csvEsc(j.kelas)}\",\"${csvEsc(j.namaAsisten)}\"," +
                            "${j.totalPertemuanTerlaksana},\"${csvEsc(s.nimSiswa)}\",\"${csvEsc(s.namaSiswa)}\"," +
                            "\"${s.statusEnrollment}\",${s.totalHadir},${s.totalIzin},${s.totalSakit},${s.totalAlpa}"
                    )
                }
            }
        }
        file.writeText(sb.toString(), Charsets.UTF_8)
        return toReportFile(file, isPdf = false)
    }

    fun exportPayrollCsv(records: List<RekapGajiDto>): LocalReportFile {
        val file = File(reportsDir, "rekap_gaji_${System.currentTimeMillis()}.csv")
        val sb = StringBuilder()
        sb.appendLine("Asisten,NIM Asisten,Matakuliah,Kelas,Jumlah Hadir (Max 8),Tarif Pertemuan,Total Gaji,Status Pembayaran")
        for (g in records) {
            sb.appendLine(
                "\"${csvEsc(g.namaAsisten)}\",\"${csvEsc(g.nimAsisten)}\",\"${csvEsc(g.matakuliah)}\"," +
                    "\"${csvEsc(g.kelas)}\",${g.jumlahHadir},${g.tarifPerPertemuan},${g.totalGaji},\"${g.statusPembayaran}\""
            )
        }
        file.writeText(sb.toString(), Charsets.UTF_8)
        return toReportFile(file, isPdf = false)
    }

    fun exportAttendancePdf(records: List<RekapKehadiranDto>): LocalReportFile {
        val lines = mutableListOf<String>()
        lines.add("LAPORAN REKAPITULASI KEHADIRAN PERKULIAHAN (PresenMUH)")
        lines.add("================================================================")
        for (j in records) {
            lines.add("")
            lines.add("Matakuliah : ${j.matakuliah} (${j.kelas})")
            lines.add("Asisten    : ${j.namaAsisten} (${j.nimAsisten})")
            lines.add("Jadwal     : ${j.hari} ${j.jamMulai}-${j.jamSelesai} | ${j.ruangan}")
            lines.add("Sesi       : ${j.totalPertemuanTerlaksana} / ${j.targetPertemuan} Pertemuan")
            lines.add("Daftar Siswa:")
            if (j.siswaSummary.isEmpty()) {
                lines.add("  - Belum ada siswa terdaftar.")
            } else {
                j.siswaSummary.forEachIndexed { idx, s ->
                    lines.add("  ${idx + 1}. [${s.nimSiswa}] ${s.namaSiswa} (${s.statusEnrollment}) -> H:${s.totalHadir} I:${s.totalIzin} S:${s.totalSakit} A:${s.totalAlpa}")
                }
            }
        }
        return writeLinesToPdf("rekap_kehadiran_${System.currentTimeMillis()}.pdf", lines)
    }

    fun exportPayrollPdf(records: List<RekapGajiDto>): LocalReportFile {
        val lines = mutableListOf<String>()
        lines.add("SLIP REKAPITULASI HONORARIUM ASISTEN 8 PERTEMUAN (PresenMUH)")
        lines.add("================================================================")
        var grandTotal = 0L
        records.forEachIndexed { idx, g ->
            grandTotal += g.totalGaji
            lines.add("")
            lines.add("${idx + 1}. ${g.namaAsisten} (${g.nimAsisten})")
            lines.add("   Kelas        : ${g.matakuliah} - ${g.kelas}")
            lines.add("   Hadir Dihitung: ${g.jumlahHadir} / 8 Pertemuan (Total Sesi Riil: ${g.rawSesiCount})")
            lines.add("   Tarif        : ${formatIdr(g.tarifPerPertemuan)} / pertemuan")
            lines.add("   Total Gaji   : ${formatIdr(g.totalGaji)}")
            lines.add("   Status Bayar : ${g.statusPembayaran}")
        }
        lines.add("")
        lines.add("================================================================")
        lines.add("TOTAL KESELURUHAN: ${formatIdr(grandTotal)}")
        return writeLinesToPdf("rekap_gaji_${System.currentTimeMillis()}.pdf", lines)
    }

    private fun writeLinesToPdf(filename: String, lines: List<String>): LocalReportFile {
        val file = File(reportsDir, filename)
        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = 12f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val bodyPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 9.5f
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
            canvas.drawText(line, 32f, y, paint)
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
