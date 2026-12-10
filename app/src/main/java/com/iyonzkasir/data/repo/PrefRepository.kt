package com.iyonzkasir.data.repo

import com.iyonzkasir.core.*
import com.iyonzkasir.data.local.*

class PrefRepository(private val dao: LocalPrefDao) {
    suspend fun get(key: String, default: String = ""): String = dao.get(key)?.value ?: default
    suspend fun set(key: String, value: String) = dao.set(LocalPrefEntity(key, value))

    suspend fun getThemeMode() = DisplayThemeMode.fromId(get(K_THEME_MODE, "system"))
    suspend fun setThemeMode(m: DisplayThemeMode) = set(K_THEME_MODE, m.id)
    suspend fun getBrandPreset() = BrandPreset.fromId(get(K_BRAND_PRESET, "orange"))
    suspend fun setBrandPreset(p: BrandPreset) = set(K_BRAND_PRESET, p.id)

    suspend fun getBusinessConfig(): BusinessConfig {
        val raw = get(K_BUSINESS_CONFIG, "")
        return if (raw.isBlank()) BusinessConfig() else BusinessConfig.fromJsonString(raw)
    }

    suspend fun setBusinessConfig(cfg: BusinessConfig) {
        val updated = cfg.copy(updatedAt = if (cfg.updatedAt > 0L) cfg.updatedAt else System.currentTimeMillis())
        set(K_BUSINESS_CONFIG, updated.toJsonString())
        BusinessConfigState.update(updated)
    }

    suspend fun hasBusinessConfigSaved(): Boolean = get(K_BUSINESS_CONFIG, "").isNotBlank()

    suspend fun getPrinterMac() = get(K_PRINTER_MAC)
    suspend fun setPrinterMac(v: String) = set(K_PRINTER_MAC, v)
    suspend fun getPrinterName() = get(K_PRINTER_NAME)
    suspend fun setPrinterName(v: String) = set(K_PRINTER_NAME, v)
    suspend fun getPaperWidth() = get(K_PAPER_WIDTH, "58").toIntOrNull() ?: 58
    suspend fun setPaperWidth(w: Int) = set(K_PAPER_WIDTH, w.toString())
    suspend fun isAutoPrint() = get(K_AUTO_PRINT, "0") == "1"
    suspend fun setAutoPrint(v: Boolean) = set(K_AUTO_PRINT, if (v) "1" else "0")

    suspend fun getDefaultTaxPercent() = get(K_DEFAULT_TAX, "0").toIntOrNull() ?: 0
    suspend fun setDefaultTaxPercent(v: Int) = set(K_DEFAULT_TAX, v.coerceIn(0, 100).toString())
    suspend fun isSoundEnabled() = get(K_SOUND, "1") == "1"
    suspend fun setSoundEnabled(v: Boolean) = set(K_SOUND, if (v) "1" else "0")
    suspend fun getActivePayments(): Set<String> =
        get(K_PAYMENTS, "CASH,QRIS,TRANSFER,EWALLET,DEBIT,KASBON").split(",").filter { it.isNotBlank() }.toSet()
    suspend fun setActivePayments(v: Set<String>) = set(K_PAYMENTS, v.joinToString(","))

    suspend fun isQueueEnabled() = get(K_QUEUE_ON, "0") == "1"
    suspend fun setQueueEnabled(v: Boolean) = set(K_QUEUE_ON, if (v) "1" else "0")
    suspend fun getQueuePrefix() = get(K_QUEUE_PREFIX, "")
    suspend fun setQueuePrefix(v: String) = set(K_QUEUE_PREFIX, v)

    suspend fun getWebSlug() = get(K_WEB_SLUG, "")
    suspend fun setWebSlug(v: String) = set(K_WEB_SLUG, v)
    suspend fun getLastSyncTs() = get(K_LAST_SYNC, "0").toLongOrNull() ?: 0L
    suspend fun setLastSyncTs(ts: Long) = set(K_LAST_SYNC, ts.toString())
    suspend fun getLastBackupTs() = get(K_LAST_BACKUP, "0").toLongOrNull() ?: 0L
    suspend fun setLastBackupTs(ts: Long) = set(K_LAST_BACKUP, ts.toString())

    suspend fun getGeminiApiKey() = get(K_GEMINI_API_KEY, "")
    suspend fun setGeminiApiKey(v: String) = set(K_GEMINI_API_KEY, v.trim())

    // ═══ Lisensi (lihat LicenseManager di core) ═══
    suspend fun getLicenseKey() = get(K_LICENSE_KEY, "")
    suspend fun setLicenseKey(v: String) = set(K_LICENSE_KEY, v.trim().uppercase())
    suspend fun getLicensePackage(): LicensePackage =
        LicensePackage.fromName(get(K_LICENSE_PACKAGE, LicensePackage.TRIAL.name))
    suspend fun setLicensePackage(p: LicensePackage) = set(K_LICENSE_PACKAGE, p.name)
    suspend fun getLicenseExpiry() = get(K_LICENSE_EXPIRY, "0").toLongOrNull() ?: 0L
    suspend fun setLicenseExpiry(ts: Long) = set(K_LICENSE_EXPIRY, ts.toString())
    suspend fun getLicenseDeviceId() = get(K_LICENSE_DEVICE_ID, "")
    suspend fun setLicenseDeviceId(v: String) = set(K_LICENSE_DEVICE_ID, v.trim())
    suspend fun getTrialTxCount() = get(K_TRIAL_TX_COUNT, "0").toIntOrNull() ?: 0
    suspend fun setTrialTxCount(n: Int) = set(K_TRIAL_TX_COUNT, n.coerceAtLeast(0).toString())
    suspend fun incrementTrialTxCount(): Int {
        val next = getTrialTxCount() + 1
        setTrialTxCount(next)
        return next
    }

    /** Simpan lisensi yang baru diaktivasi (kunci + paket + kedaluwarsa). */
    suspend fun saveLicense(key: String, parsed: ParsedLicenseKey, deviceId: String) {
        setLicenseKey(key)
        setLicensePackage(parsed.licensePackage)
        setLicenseExpiry(parsed.expiresAtMillis)
        setLicenseDeviceId(deviceId)
    }

    /** Baca status lisensi tersimpan sebagai [LicenseInfo] (default: Trial). */
    suspend fun getLicenseInfo(): LicenseInfo = LicenseInfo(
        licensePackage = getLicensePackage(),
        expiresAtMillis = getLicenseExpiry(),
        deviceId = getLicenseDeviceId(),
        maxDevices = LicenseManager.DEFAULT_MAX_DEVICES,
        trialTxUsed = getTrialTxCount()
    )

    /** Hapus lisensi tersimpan (kembali ke Trial). Jumlah transaksi Trial tidak direset. */
    suspend fun clearLicense() {
        setLicenseKey("")
        setLicensePackage(LicensePackage.TRIAL)
        setLicenseExpiry(0L)
    }

    // Mode Cloud (OfflineReport.CloudMode). Default FIREBASE: perilaku lama dipertahankan
    // sampai pengguna memilih sendiri di Pengaturan > Mode Cloud.
    suspend fun getCloudMode() = CloudMode.fromId(get(K_CLOUD_MODE, CloudMode.FIREBASE.id))
    suspend fun setCloudMode(mode: CloudMode) = set(K_CLOUD_MODE, mode.id)

    suspend fun isReceiptFlag(key: String, default: Boolean = true) = get(key, if (default) "1" else "0") == "1"
    suspend fun setReceiptFlag(key: String, v: Boolean) = set(key, if (v) "1" else "0")

    companion object {
        const val K_THEME_MODE = "v2_theme_mode"
        const val K_BRAND_PRESET = "v2_brand_preset"
        const val K_BUSINESS_CONFIG = "v2_business_config"
        const val K_PRINTER_MAC = "v2_printer_mac"
        const val K_PRINTER_NAME = "v2_printer_name"
        const val K_PAPER_WIDTH = "v2_paper_width"
        const val K_AUTO_PRINT = "v2_auto_print"
        const val K_DEFAULT_TAX = "v2_default_tax"
        const val K_SOUND = "v2_sound"
        const val K_PAYMENTS = "v2_payments"
        const val K_QUEUE_ON = "v2_queue_on"
        const val K_QUEUE_PREFIX = "v2_queue_prefix"
        const val K_WEB_SLUG = "v2_web_slug"
        const val K_LAST_SYNC = "v2_last_sync"
        const val K_LAST_BACKUP = "v2_last_backup"
        const val K_GEMINI_API_KEY = "v2_gemini_api_key"
        const val K_LICENSE_KEY = "v2_license_key"
        const val K_LICENSE_PACKAGE = "v2_license_package"
        const val K_LICENSE_EXPIRY = "v2_license_expiry"
        const val K_LICENSE_DEVICE_ID = "v2_license_device_id"
        const val K_TRIAL_TX_COUNT = "v2_trial_tx_count"
        const val K_CLOUD_MODE = "v2_cloud_mode"
        const val R_ADDRESS = "v2_r_address"
        const val R_PHONE = "v2_r_phone"
        const val R_STAFF = "v2_r_staff"
        const val R_TABLE = "v2_r_table"
        const val R_CUSTOMER = "v2_r_customer"
        const val R_QUEUE = "v2_r_queue"
        const val R_NOTE = "v2_r_note"
        const val R_POINTS = "v2_r_points"
    }
}
