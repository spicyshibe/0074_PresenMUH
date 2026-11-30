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
 * Generates, saves, lists, and opens local PDF and CSV reports for
 * assistant attendance and 8-meeting payroll via FileProvider.
 */
class FileExportManager(private val context: Context) {

    private val reportsDir: File by lazy {
        File(context.filesDir, "PresenMUH").apply { if (!exists()) mkdirs() }
    }

    private val indonesianLocale: Locale by lazy {
        Locale.Builder().setLanguage("id").setRegion("ID").build()
    }

    fun formatIdr(amount: Long): String {
        val formatter = NumberFormat.getNumberInstance(indonesianLocale)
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
        val file = File(reportsDir, "rekap_kehadiran_asisten_${System.currentTimeMillis()}.csv")
        val sb = StringBuilder()
        sb.appendLine("NIM Asisten,Nama Asisten,Matakuliah,Kelas,Hadir,Izin,Sakit,Total Sesi,Pertemuan Dibayar,Pertemuan Ke,Tanggal,Jam Masuk,Jam Keluar,Status,Materi")
        for (j in records) {
            if (j.riwayatPresensi.isEmpty()) {
                sb.appendLine(
                    "\"${csvEsc(j.nimAsisten)}\",\"${csvEsc(j.namaAsisten)}\",\"${csvEsc(j.matakuliah)}\"," +
                        "\"${csvEsc(j.kelas)}\",${j.totalHadir},${j.totalIzin},${j.totalSakit},${j.totalSesiTerlaksana}," +
                        "${j.pertemuanDibayar},-,-,-,-,-,-"
                )
            } else {
                for (log in j.riwayatPresensi) {
                    sb.appendLine(
                        "\"${csvEsc(j.nimAsisten)}\",\"${csvEsc(j.namaAsisten)}\",\"${csvEsc(j.matakuliah)}\"," +
                            "\"${csvEsc(j.kelas)}\",${j.totalHadir},${j.totalIzin},${j.totalSakit},${j.totalSesiTerlaksana}," +
                            "${j.pertemuanDibayar},${log.pertemuanKe},\"${log.tanggal.take(10)}\",\"${log.jamMasuk?.take(5) ?: "-"}\"," +
                            "\"${log.jamKeluar?.take(5) ?: "-"}\",\"${log.statusKehadiran}\",\"${csvEsc(log.materiTitles)}\""
                    )
                }
            }
        }
        file.writeText(sb.toString(), Charsets.UTF_8)
        return toReportFile(file, isPdf = false)
    }

    fun exportPayrollCsv(records: List<RekapGajiDto>): LocalReportFile {
        val file = File(reportsDir, "rekap_gaji_asisten_${System.currentTimeMillis()}.csv")
        val sb = StringBuilder()
        sb.appendLine("NIM Asisten,Nama Asisten,Matakuliah,Kelas,Periode,Hadir Dihitung (Max 8),Tarif Pertemuan,Bonus,Potongan,Total Gaji,Status Pembayaran,Catatan")
        for (g in records) {
            sb.appendLine(
                "\"${csvEsc(g.nimAsisten)}\",\"${csvEsc(g.namaAsisten)}\",\"${csvEsc(g.matakuliah)}\"," +
                    "\"${csvEsc(g.kelas)}\",\"${csvEsc(g.periode)}\",${g.jumlahHadir},${g.tarifPerPertemuan}," +
                    "${g.bonus},${g.potongan},${g.totalGaji},\"${g.statusPembayaran}\",\"${csvEsc(g.catatan.orEmpty())}\""
            )
        }
        file.writeText(sb.toString(), Charsets.UTF_8)
        return toReportFile(file, isPdf = false)
    }

    fun exportAttendancePdf(records: List<RekapKehadiranDto>): LocalReportFile {
        val lines = mutableListOf<String>()
        lines.add("REKAPITULASI KEHADIRAN ASISTEN DOSEN (PresenMUH)")
        lines.add("================================================================")
        for (j in records) {
            lines.add("")
            lines.add("Asisten    : ${j.namaAsisten} (${j.nimAsisten})")
            lines.add("Matakuliah : ${j.matakuliah} (${j.kelas}) | ${j.ruangan}")
            lines.add("Jadwal     : ${j.hari} ${j.jamMulai.take(5)}-${j.jamSelesai.take(5)} WIB")
            lines.add("Ringkasan  : Hadir=${j.totalHadir}, Izin=${j.totalIzin}, Sakit=${j.totalSakit} (Dibayar: ${j.pertemuanDibayar}/${j.targetPertemuan})")
            if (j.riwayatPresensi.isEmpty()) {
                lines.add("  - Belum ada catatan presensi.")
            } else {
                j.riwayatPresensi.forEach { log ->
                    val jam = "${log.jamMasuk?.take(5) ?: "-"}-${log.jamKeluar?.take(5) ?: "..."}"
                    val mat = log.materiTitles.ifBlank { "-" }
                    lines.add("  * P${log.pertemuanKe} | ${log.tanggal.take(10)} | $jam | ${log.statusKehadiran} | Materi: $mat")
                }
            }
        }
        return writeLinesToPdf("rekap_kehadiran_asisten_${System.currentTimeMillis()}.pdf", lines)
    }

    fun exportPayrollPdf(records: List<RekapGajiDto>): LocalReportFile {
        val lines = mutableListOf<String>()
        lines.add("SLIP REKAP HONORARIUM ASISTEN 8 PERTEMUAN (PresenMUH)")
        lines.add("================================================================")
        var grandTotal = 0L
        records.forEachIndexed { idx, g ->
            grandTotal += g.totalGaji
            lines.add("")
            lines.add("${idx + 1}. ${g.namaAsisten} (${g.nimAsisten})")
            lines.add("   Matakuliah  : ${g.matakuliah} - ${g.kelas} (${g.periode})")
            lines.add("   Hadir       : ${g.jumlahHadir} / 8 Pertemuan (Total HADIR riil: ${g.rawHadirCount})")
            lines.add("   Tarif/Sesi  : ${formatIdr(g.tarifPerPertemuan)} | Bonus: ${formatIdr(g.bonus)} | Potongan: ${formatIdr(g.potongan)}")
            lines.add("   Total Gaji  : ${formatIdr(g.totalGaji)}")
            lines.add("   Status Bayar: ${g.statusPembayaran}")
            if (!g.catatan.isNullOrBlank()) {
                lines.add("   Catatan     : ${g.catatan}")
            }
        }
        lines.add("")
        lines.add("================================================================")
        lines.add("TOTAL KESELURUHAN: ${formatIdr(grandTotal)}")
        return writeLinesToPdf("rekap_gaji_asisten_${System.currentTimeMillis()}.pdf", lines)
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
