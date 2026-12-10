package com.iyonzkasir.core

import java.util.Locale
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

// ═══════════════════════════════════════════════════════════════════
//  LISENSI KASIRNEEW — modul murni (pure Kotlin, tanpa Android Context
//  dan tanpa Firebase). Penyimpanan lisensi ada di PrefRepository,
//  bukan di sini, supaya modul ini mudah diuji dan dipakai ulang.
// ═══════════════════════════════════════════════════════════════════
//
//  FORMAT KUNCI LISENSI:
//      PREFIX-XXXX-XXXX-EXPIRYBASE36-CHECKSUM6
//      contoh: OFF-A1B2-C3D4-000GCF-2EC6EA
//
//  - PREFIX : OFF (Offline), ON (Online), PRO (Pro)
//  - XXXX   : 2 segmen acak, masing-masing 4 karakter [A-Z0-9]
//  - EXPIRYBASE36 : tanggal kedaluwarsa sebagai JUMLAH HARI sejak
//    epoch Unix (1970-01-01), ditulis basis-36, dipad 6 karakter.
//    Contoh: 2027-12-31 = hari ke-21183 = "GCF" -> "000GCF".
//    Saat divalidasi, hari itu diartikan sebagai AKHIR hari tersebut
//    (23:59:59 UTC), jadi kunci tetap berlaku sepanjang tanggal itu.
//  - CHECKSUM6 : 6 karakter pertama (hex, huruf besar) dari
//    HMAC-SHA256(secret, "PREFIX-XXXX-XXXX-EXPIRYBASE36").
//
//  ███████████████████████████████████████████████████████████████████
//  █  PERINGATAN KEAMANAN — BACA SEBELUM DISTRIBUSI                 █
//  █  LICENSE_SECRET di bawah ini HANYA PLACEHOLDER untuk            █
//  █  pengembangan. JANGAN PAKAI SECRET INI DI PRODUKSI.             █
//  █  Ganti dengan secret acak yang panjang sebelum aplikasi         █
//  █  dibagikan ke penjual/pengguna, simpan secret ASLI hanya di     █
//  █  alat pembuat kunci (key generator) milik penjual, dan           █
//  █  JANGAN PERNAH commit secret produksi ke repo / zip distribusi. █
//  █  Kunci yang dibuat dengan secret placeholder ini TIDAK aman     █
//  █  dan bisa dipalsukan siapa pun yang membaca source code ini.    █
//  ███████████████████████████████████████████████████████████████████

/** Paket lisensi Kasirneew. TRIAL tidak punya kunci (20 transaksi gratis). */
enum class LicensePackage(val prefix: String, val label: String, val description: String) {
    TRIAL("", "Trial Gratis", "20 transaksi gratis, tanpa kunci lisensi"),
    OFFLINE("OFF", "Offline", "Sekali bayar, tanpa langganan, tanpa cloud"),
    ONLINE("ON", "Online", "Offline + sinkronisasi cloud & web order"),
    PRO("PRO", "Pro", "Semua fitur, termasuk multi-cabang cloud");

    companion object {
        fun fromPrefix(prefix: String): LicensePackage? =
            entries.firstOrNull { it.prefix == prefix && it != TRIAL }

        fun fromName(name: String): LicensePackage =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: TRIAL
    }
}

/** Hasil kunci yang lolos validasi: paket + tanggal kedaluwarsa (millis, akhir hari). */
data class ParsedLicenseKey(
    val licensePackage: LicensePackage,
    val expiresAtMillis: Long
)

/**
 * Status lisensi yang tersimpan di perangkat.
 *
 * @param licensePackage paket aktif (TRIAL bila belum ada kunci).
 * @param expiresAtMillis akhir masa berlaku dalam millis epoch; 0 = tidak ada batas
 *        tanggal (dipakai Trial — Trial dibatasi jumlah transaksi, bukan tanggal).
 * @param deviceId id perangkat ini (dipakai membatasi jumlah perangkat).
 * @param maxDevices jumlah perangkat maksimum untuk satu kunci (default 2).
 * @param trialTxUsed jumlah transaksi yang sudah dipakai selama Trial.
 */
data class LicenseInfo(
    val licensePackage: LicensePackage = LicensePackage.TRIAL,
    val expiresAtMillis: Long = 0L,
    val deviceId: String = "",
    val maxDevices: Int = 2,
    val trialTxUsed: Int = 0
) {
    companion object {
        fun trial(deviceId: String = ""): LicenseInfo =
            LicenseInfo(LicensePackage.TRIAL, 0L, deviceId, 2, 0)

        fun fromParsed(parsed: ParsedLicenseKey, deviceId: String = ""): LicenseInfo =
            LicenseInfo(parsed.licensePackage, parsed.expiresAtMillis, deviceId, 2, 0)
    }
}

/** Id fitur yang dipakai [LicenseManager.isFeatureAllowed]. */
object LicenseFeature {
    const val POS = "pos"                       // Kasir / jualan
    const val STOCK = "stock"                   // Stok
    const val KASBON = "kasbon"                 // Kasbon / pelanggan
    const val REPORT = "report"                 // Laporan & grafik
    const val BACKUP_FILE = "backup_file"       // Backup file (export lokal)
    const val RECEIPT_WA = "receipt_wa"         // Struk via WhatsApp
    const val PRINTER = "printer"               // Printer Bluetooth
    const val MENU_MANAGEMENT = "menu_mgmt"     // Kelola menu & paket
    const val EXPENSE = "expense"               // Catat pengeluaran
    const val SHIFT = "shift"                   // Shift kasir
    const val DISCOUNT = "discount"             // Diskon & voucher
    const val WEB_ORDER = "web_order"           // Terima pesanan dari web / QR toko
    const val CLOUD_SYNC = "cloud_sync"         // Sinkronisasi Firebase (cloud)
    const val OWNER_MONITOR = "owner_monitor"   // Pantau usaha owner dari jauh
    const val MULTI_BRANCH_CLOUD = "multi_branch_cloud" // Multi-cabang via cloud

    /** Semua id fitur yang dikenal modul lisensi. */
    val ALL: Set<String> = setOf(
        POS, STOCK, KASBON, REPORT, BACKUP_FILE, RECEIPT_WA, PRINTER,
        MENU_MANAGEMENT, EXPENSE, SHIFT, DISCOUNT,
        WEB_ORDER, CLOUD_SYNC, OWNER_MONITOR, MULTI_BRANCH_CLOUD
    )

    /** Fitur inti yang boleh dipakai Trial & Offline (tanpa cloud). */
    val CORE: Set<String> = setOf(
        POS, STOCK, KASBON, REPORT, BACKUP_FILE, RECEIPT_WA, PRINTER,
        MENU_MANAGEMENT, EXPENSE, SHIFT, DISCOUNT
    )

    /** Tambahan paket Online di atas paket Offline. */
    val ONLINE_EXTRA: Set<String> = setOf(
        WEB_ORDER, CLOUD_SYNC, OWNER_MONITOR
    )
}

object LicenseManager {

    // ═══ Secret placeholder — GANTI SEBELUM PRODUKSI (lihat blok di atas) ═══
    const val LICENSE_SECRET = "TODO-REPLACE-BEFORE-PRODUCTION-CHANGE-ME"

    /** Jumlah transaksi gratis selama Trial, sebelum aplikasi meminta kunci. */
    const val TRIAL_MAX_TRANSACTIONS = 20

    /** Jumlah perangkat default untuk satu kunci lisensi. */
    const val DEFAULT_MAX_DEVICES = 2

    /** Kedaluwarsa kunci contoh: 2027-12-31 23:59:59 UTC (dalam millis epoch). */
    const val SAMPLE_EXPIRY_MILLIS = 1_830_297_599_000L

    private const val MILLIS_PER_DAY = 86_400_000L
    private const val BASE36_CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ"

    // ═══ Validasi & pembuatan kunci ═══

    /**
     * Validasi kunci lisensi mentah.
     * Mengembalikan [Result.success] berisi [ParsedLicenseKey] bila format,
     * prefix, tanggal, dan checksum semuanya benar; bila tidak, [Result]
     * berisi [IllegalArgumentException] dengan pesan yang bisa langsung
     * ditampilkan ke pengguna.
     */
    fun parseKey(raw: String): Result<ParsedLicenseKey> {
        val key = raw.trim().uppercase(Locale.US)
        if (key.isEmpty()) return Result.failure(IllegalArgumentException("Kunci lisensi masih kosong."))
        val parts = key.split("-")
        if (parts.size != 5) {
            return Result.failure(
                IllegalArgumentException("Format kunci salah. Format yang benar: PREFIX-XXXX-XXXX-XXXXXX-XXXXXX (contoh OFF-A1B2-C3D4-000GCF-2EC6EA).")
            )
        }
        val (prefix, seg1, seg2, expiryPart, checksum) = parts
        val licensePackage = LicensePackage.fromPrefix(prefix)
            ?: return Result.failure(IllegalArgumentException("Awalan kunci \"$prefix\" tidak dikenal. Awalan yang benar: OFF, ON, atau PRO."))
        if (!seg1.matches(Regex("[A-Z0-9]{4}")) || !seg2.matches(Regex("[A-Z0-9]{4}"))) {
            return Result.failure(IllegalArgumentException("Bagian tengah kunci harus 4 huruf/angka (contoh A1B2-C3D4)."))
        }
        if (!expiryPart.matches(Regex("[0-9A-Z]{6}"))) {
            return Result.failure(IllegalArgumentException("Bagian tanggal kedaluwarsa kunci tidak valid."))
        }
        if (!checksum.matches(Regex("[0-9A-F]{6}"))) {
            return Result.failure(IllegalArgumentException("Kode checksum kunci tidak valid (harus 6 karakter heksadesimal)."))
        }
        val expiryDays = decodeBase36(expiryPart)
            ?: return Result.failure(IllegalArgumentException("Tanggal kedaluwarsa kunci tidak bisa dibaca."))
        val expectedChecksum = computeChecksum("$prefix-$seg1-$seg2-$expiryPart")
        if (!checksum.equals(expectedChecksum, ignoreCase = true)) {
            return Result.failure(IllegalArgumentException("Kunci lisensi tidak valid (checksum tidak cocok). Periksa lagi huruf/angkanya, atau hubungi penjual."))
        }
        // Hari kedaluwarsa berlaku sampai akhir hari itu (23:59:59.999 UTC).
        val expiresAtMillis = expiryDays * MILLIS_PER_DAY + (MILLIS_PER_DAY - 1)
        return Result.success(ParsedLicenseKey(licensePackage, expiresAtMillis))
    }

    /** Susun kunci lisensi dari paket + 2 segmen + tanggal kedaluwarsa (millis). */
    fun buildKey(licensePackage: LicensePackage, seg1: String, seg2: String, expiresAtMillis: Long): String {
        require(licensePackage != LicensePackage.TRIAL) { "Trial tidak memakai kunci lisensi." }
        val s1 = seg1.trim().uppercase(Locale.US)
        val s2 = seg2.trim().uppercase(Locale.US)
        require(s1.matches(Regex("[A-Z0-9]{4}")) && s2.matches(Regex("[A-Z0-9]{4}"))) {
            "Segmen kunci harus 4 karakter huruf/angka."
        }
        val expiryPart = encodeBase36(expiresAtMillis / MILLIS_PER_DAY)
        val payload = "${licensePackage.prefix}-$s1-$s2-$expiryPart"
        return "$payload-${computeChecksum(payload)}"
    }

    /**
     * 3 kunci contoh yang VALID menurut [parseKey] (kedaluwarsa 2027-12-31).
     * Dipakai koordinator untuk ditulis ke BUILD_NOTES.md / dibagikan ke penjual
     * saat pengujian. Segmennya tetap (deterministik) supaya kunci yang sama
     * dihasilkan setiap kali fungsi ini dipanggil.
     */
    fun generateSampleKeys(): Map<String, String> = linkedMapOf(
        LicensePackage.OFFLINE.name to buildKey(LicensePackage.OFFLINE, "A1B2", "C3D4", SAMPLE_EXPIRY_MILLIS),
        LicensePackage.ONLINE.name to buildKey(LicensePackage.ONLINE, "E5F6", "G7H8", SAMPLE_EXPIRY_MILLIS),
        LicensePackage.PRO.name to buildKey(LicensePackage.PRO, "I9J0", "K1L2", SAMPLE_EXPIRY_MILLIS)
    )

    /** 6 karakter pertama HMAC-SHA256(secret, payload), hex huruf besar. */
    fun computeChecksum(payload: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(LICENSE_SECRET.toByteArray(Charsets.UTF_8), "HmacSHA256"))
        val digest = mac.doFinal(payload.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02X".format(it.toInt() and 0xFF) }.take(6)
    }

    // ═══ Batas fitur per paket ═══

    /**
     * Apakah [featureId] (lihat [LicenseFeature]) boleh dipakai pada [licensePackage].
     * - TRIAL / OFFLINE: semua fitur inti (POS, stok, kasbon, laporan, backup
     *   file, struk WA, printer, dst) — tapi TIDAK web order, TIDAK sync cloud,
     *   TIDAK multi-cabang cloud, TIDAK pantau owner jarak jauh.
     * - ONLINE: semua fitur Offline + sync Firebase + web order + pantau owner.
     * - PRO: semua fitur, termasuk multi-cabang cloud.
     * Fitur yang tidak dikenal selalu ditolak (fail-closed).
     */
    fun isFeatureAllowed(licensePackage: LicensePackage, featureId: String): Boolean {
        if (featureId !in LicenseFeature.ALL) return false
        return when (licensePackage) {
            LicensePackage.TRIAL -> featureId in LicenseFeature.CORE
            LicensePackage.OFFLINE -> featureId in LicenseFeature.CORE
            LicensePackage.ONLINE -> featureId in LicenseFeature.CORE || featureId in LicenseFeature.ONLINE_EXTRA
            LicensePackage.PRO -> true
        }
    }

    /** Apakah fitur web order / cloud diizinkan — jalan pintas untuk pemeriksaan umum. */
    fun isCloudAllowed(licensePackage: LicensePackage): Boolean =
        isFeatureAllowed(licensePackage, LicenseFeature.CLOUD_SYNC)

    // ═══ Masa berlaku, Trial & perangkat ═══

    /** True bila lisensi berbayar sudah lewat tanggal kedaluwarsa. Trial tidak pernah "kedaluwarsa" tanggal. */
    fun isExpired(info: LicenseInfo, now: Long = System.currentTimeMillis()): Boolean {
        if (info.licensePackage == LicensePackage.TRIAL) return false
        if (info.expiresAtMillis <= 0L) return true
        return now > info.expiresAtMillis
    }

    /** Lisensi masih bisa dipakai: paket dikenal, belum kedaluwarsa, dan Trial belum habis. */
    fun isActive(info: LicenseInfo, now: Long = System.currentTimeMillis()): Boolean =
        !isExpired(info, now) && !isTrialExhausted(info)

    /** Sisa transaksi gratis Trial (0 bila sudah habis atau bukan Trial). */
    fun trialTransactionsRemaining(info: LicenseInfo): Int =
        if (info.licensePackage != LicensePackage.TRIAL) 0
        else (TRIAL_MAX_TRANSACTIONS - info.trialTxUsed).coerceAtLeast(0)

    /** True bila Trial sudah memakai 20 transaksi dan wajib memasukkan kunci. */
    fun isTrialExhausted(info: LicenseInfo): Boolean =
        info.licensePackage == LicensePackage.TRIAL && info.trialTxUsed >= TRIAL_MAX_TRANSACTIONS

    /**
     * Apakah perangkat ini boleh memakai lisensi.
     * - Perangkat sudah terdaftar -> boleh.
     * - Perangkat baru -> boleh selama jumlah perangkat terdaftar < [LicenseInfo.maxDevices].
     * - Perangkat baru dan kuota penuh -> tidak boleh (Owner harus melepas salah satu perangkat).
     */
    fun canUseDevice(info: LicenseInfo, currentDeviceId: String, registeredDevices: List<String>): Boolean {
        if (currentDeviceId.isBlank()) return false
        if (currentDeviceId in registeredDevices) return true
        return registeredDevices.size < info.maxDevices
    }

    /** Pesan ajakan upgrade yang sesuai paket saat ini (ditampilkan di layar lisensi). */
    fun upgradeNote(current: LicensePackage): String = when (current) {
        LicensePackage.TRIAL -> "Masa Trial hampir habis (20 transaksi gratis). Beli kunci Offline untuk jualan tanpa batas, atau Online/Pro untuk sinkronisasi cloud & web order."
        LicensePackage.OFFLINE -> "Kamu memakai paket Offline (tanpa cloud). Upgrade ke Online untuk sinkronisasi Firebase, web order & pantau owner, atau ke Pro untuk multi-cabang cloud."
        LicensePackage.ONLINE -> "Kamu memakai paket Online. Upgrade ke Pro untuk multi-cabang cloud dan semua fitur tanpa batas."
        LicensePackage.PRO -> "Kamu memakai paket Pro — semua fitur sudah terbuka, termasuk multi-cabang cloud."
    }

    // ═══ Util internal ═══

    private fun encodeBase36(value: Long): String {
        if (value == 0L) return "000000"
        var n = value
        val sb = StringBuilder()
        while (n > 0) {
            sb.append(BASE36_CHARS[(n % 36).toInt()])
            n /= 36
        }
        return sb.reverse().toString().padStart(6, '0')
    }

    private fun decodeBase36(raw: String): Long? {
        var result = 0L
        for (ch in raw) {
            val digit = BASE36_CHARS.indexOf(ch)
            if (digit < 0) return null
            result = result * 36 + digit
            if (result < 0) return null // overflow
        }
        return result
    }
}
