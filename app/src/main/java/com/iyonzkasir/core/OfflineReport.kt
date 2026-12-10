package com.iyonzkasir.core

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Laporan harian OFFLINE + Mode Cloud + toggle Menu Web.
 *
 * Prinsip modul ini:
 * - Semua data laporan berasal dari database lokal (Room). Tidak ada panggilan
 *   Firebase / jaringan di file ini.
 * - TIDAK ada auto-bot WA background di sini. Pengiriman laporan dilakukan
 *   oleh pengguna sendiri lewat Share Intent 1 tap (lihat
 *   ShiftCloseReportScreen): teks ringkasan + CSV dibuka di aplikasi
 *   pilihan pengguna (WhatsApp, dsb.). Tidak ada WorkManager, tidak ada
 *   pengiriman otomatis tanpa sepengetahuan pengguna.
 */

// ── Mode Cloud ───────────────────────────────────────────────────────────────

enum class CloudMode(val id: String, val label: String, val desc: String) {
    OFF(
        id = "off",
        label = "Mati",
        desc = "Tanpa sinkronisasi cloud. Data hanya di HP ini + backup file .iyonz."
    ),
    FIREBASE(
        id = "firebase",
        label = "Firebase",
        desc = "Sinkronisasi cloud via Firebase (butuh internet & akun Owner)."
    ),
    FILE(
        id = "file",
        label = "File Saja",
        desc = "Tanpa Firebase. Cadangan hanya lewat file backup .iyonz."
    );

    companion object {
        /**
         * Default FIREBASE supaya instalasi yang sudah berjalan tidak berubah
         * perilakunya sebelum pengguna memilih sendiri di Pengaturan.
         */
        fun fromId(id: String): CloudMode =
            entries.firstOrNull { it.id == id.trim().lowercase(Locale.US) } ?: FIREBASE
    }
}

// ── Toggle Menu Web ──────────────────────────────────────────────────────────

/**
 * Apakah menu Web Store (Menu Online & Link Meja, Web QR, Order Web)
 * ditampilkan untuk mode usaha ini?
 *
 * Tidak ada field `enableWebOrders` di [BusinessConfig], jadi keputusan
 * diambil dari mode usaha (lihat [BusinessConfigPresets]):
 * - Resto / Kafe ([BusinessMode.CULINARY_RESTO]) → true.
 * - Custom ([BusinessMode.CUSTOM]) → true (pengguna mengatur sendiri).
 * - Gerobakan ([BusinessMode.CULINARY_CART]), Sembako ([BusinessMode.GROCERY]),
 *   Retail / Bangunan ([BusinessMode.RETAIL]), Jasa / Laundry
 *   ([BusinessMode.SERVICE]) → false (default).
 *
 * Menu yang mati harus HILANG dari UI, bukan abu-abu — pemanggil membungkus
 * baris menu / route dengan `if (isWebMenuEnabled(cfg))`.
 */
fun isWebMenuEnabled(config: BusinessConfig): Boolean =
    isWebMenuEnabled(config.modeEnum())

fun isWebMenuEnabled(mode: BusinessMode): Boolean = when (mode) {
    BusinessMode.CULINARY_RESTO, BusinessMode.CUSTOM -> true
    BusinessMode.CULINARY_CART, BusinessMode.GROCERY,
    BusinessMode.RETAIL, BusinessMode.SERVICE -> false
}

// ── Laporan harian ───────────────────────────────────────────────────────────

/**
 * Ringkasan satu hari (atau satu shift) untuk laporan ke owner.
 * Semua nominal dalam Rupiah (Long). `topItems` berisi pasangan
 * (nama item, jumlah terjual), sudah diurutkan dari yang terbanyak.
 * `outOfStock` opsional: nama produk yang habis hari itu.
 */
data class DailyReport(
    val date: String,
    val storeName: String,
    val cashierName: String,
    val txCount: Int,
    val grossSales: Long,
    val cashTotal: Long,
    val qrisTotal: Long,
    val transferTotal: Long,
    val kasbonTotal: Long,
    val expenseTotal: Long,
    val topItems: List<Pair<String, Int>> = emptyList(),
    val outOfStock: List<String> = emptyList()
)

/** Format singkat ala WA: Rp 2,35jt / Rp 850rb / Rp 45.000 (pakai [Long.toRupiah] untuk < 1 jt). */
fun Long.toRupiahShort(): String {
    val abs = kotlin.math.abs(this)
    val sign = if (this < 0) "-" else ""
    return when {
        abs >= 1_000_000L -> {
            val v = abs / 1_000_000.0
            val s = if (v == kotlin.math.floor(v)) "%.0f".format(v) else "%.2f".format(v).trimEnd('0').trimEnd('.')
            "${sign}Rp $s jt"
        }
        abs >= 1_000L -> {
            val v = abs / 1_000.0
            val s = if (v == kotlin.math.floor(v)) "%.0f".format(v) else "%.1f".format(v).trimEnd('0').trimEnd('.')
            "${sign}Rp $s rb"
        }
        else -> this.toRupiah()
    }
}

/**
 * Teks ringkas siap kirim WA ke owner. Contoh:
 * "Resto A, 12 Des 2026: 87 transaksi, Omzet Rp 2.350.000, Tunai 1,2jt,
 *  QRIS 1,15jt, Kasbon 0. Stok habis: ..."
 */
fun buildDailySummaryText(report: DailyReport): String {
    val sb = StringBuilder()
    sb.appendLine("📋 Laporan Harian — ${report.storeName}")
    sb.appendLine("${report.date} • Kasir: ${report.cashierName}")
    sb.appendLine()
    sb.appendLine("${report.txCount} transaksi • Omzet ${report.grossSales.toRupiah()}")
    sb.appendLine("Tunai ${report.cashTotal.toRupiahShort()} • QRIS ${report.qrisTotal.toRupiahShort()}")
    sb.appendLine("Transfer ${report.transferTotal.toRupiahShort()} • Kasbon ${report.kasbonTotal.toRupiahShort()}")
    if (report.expenseTotal > 0L) {
        sb.appendLine("Belanja/pengeluaran: ${report.expenseTotal.toRupiah()}")
        sb.appendLine("Omzet bersih (omzet − belanja): ${(report.grossSales - report.expenseTotal).toRupiah()}")
    }
    if (report.topItems.isNotEmpty()) {
        sb.appendLine()
        sb.appendLine("Terlaris:")
        report.topItems.take(5).forEachIndexed { i, (name, qty) ->
            sb.appendLine("${i + 1}. $name ×$qty")
        }
    }
    if (report.outOfStock.isNotEmpty()) {
        sb.appendLine()
        sb.appendLine("Stok habis: ${report.outOfStock.joinToString(", ")}")
    }
    sb.appendLine()
    sb.append("— dikirim dari Kasirneew (offline, tanpa cloud)")
    return sb.toString()
}

/** CSV sederhana (dipakai sebagai lampiran teks di Share Intent / ekspor manual). */
fun buildDailyReportCsv(report: DailyReport): String {
    fun esc(v: String): String {
        val s = v.replace("\"", "\"\"")
        return if (s.contains(',') || s.contains('"') || s.contains('\n')) "\"$s\"" else s
    }
    val sb = StringBuilder()
    sb.appendLine("tanggal,toko,kasir,transaksi,omzet,tunai,qris,transfer,kasbon,belanja")
    sb.appendLine(
        listOf(
            esc(report.date), esc(report.storeName), esc(report.cashierName),
            report.txCount.toString(), report.grossSales.toString(),
            report.cashTotal.toString(), report.qrisTotal.toString(),
            report.transferTotal.toString(), report.kasbonTotal.toString(),
            report.expenseTotal.toString()
        ).joinToString(",")
    )
    sb.appendLine()
    sb.appendLine("item_terlaris,jumlah")
    report.topItems.forEach { (name, qty) -> sb.appendLine("${esc(name)},$qty") }
    if (report.outOfStock.isNotEmpty()) {
        sb.appendLine()
        sb.appendLine("stok_habis")
        report.outOfStock.forEach { sb.appendLine(esc(it)) }
    }
    return sb.toString()
}

// ── Pengingat kirim laporan 21.00 ────────────────────────────────────────────

/** Kunci pref generik untuk stempel terakhir laporan dikirim (dipakai layar shift). */
const val K_LAST_REPORT_SENT = "v2_report_last_sent"

/**
 * True bila sudah lewat 21.00 dan laporan hari ini belum dikirim.
 * `lastSentMillis` = 0 berarti belum pernah kirim.
 * Logika jam sederhana berbasis [Calendar] lokal — tanpa WorkManager di file
 * ini. Penjadwalan nyata (kalau mau) cukup memanggil fungsi ini dari
 * pengingat yang sudah ada; pengiriman tetap manual 1 tap oleh pengguna.
 */
fun shouldRemindToSend(lastSentMillis: Long, now: Long = System.currentTimeMillis()): Boolean {
    val cal = Calendar.getInstance().apply { timeInMillis = now }
    val hour = cal.get(Calendar.HOUR_OF_DAY)
    if (hour < 21) return false
    if (lastSentMillis <= 0L) return true
    val dayFmt = SimpleDateFormat("yyyyMMdd", Locale.US)
    return dayFmt.format(java.util.Date(lastSentMillis)) != dayFmt.format(java.util.Date(now))
}
