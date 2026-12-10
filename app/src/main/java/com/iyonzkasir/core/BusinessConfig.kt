package com.iyonzkasir.core

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

enum class BusinessMode(
    val id: String,
    val label: String,
    val shortLabel: String,
    val subtitle: String,
    val emoji: String
) {
    CULINARY_RESTO(
        id = "culinary_resto",
        label = "Kuliner — Resto / Kafe",
        shortLabel = "Resto / Kafe",
        subtitle = "Meja, Open Bill, Dapur, Tipe Order",
        emoji = "🍽️"
    ),
    CULINARY_CART(
        id = "culinary_cart",
        label = "Kuliner — Gerobakan / Stand",
        shortLabel = "Gerobakan",
        subtitle = "Take-away cepat, Nomor antrian, Tanpa meja",
        emoji = "🛒"
    ),
    GROCERY(
        id = "grocery",
        label = "Warung Sembako & Kelontong",
        shortLabel = "Sembako",
        subtitle = "Scan barcode, List cepat, Stok, Grosir & Kasbon",
        emoji = "🏪"
    ),
    RETAIL(
        id = "retail",
        label = "Toko Retail / Baju / Bangunan",
        shortLabel = "Toko Retail",
        subtitle = "Stok, Satuan, Harga grosir, Diskon & Member",
        emoji = "👕"
    ),
    SERVICE(
        id = "service",
        label = "Jasa / Laundry / Servis",
        shortLabel = "Jasa / Laundry",
        subtitle = "Board status proses, Qty desimal, Bayar nanti",
        emoji = "🧺"
    ),
    PHARMACY(
        id = "pharmacy",
        label = "Apotek",
        shortLabel = "Apotek",
        subtitle = "Stok obat, Kadaluarsa & Batch, Resep",
        emoji = "💊"
    ),
    BUILDING(
        id = "building",
        label = "Toko Bangunan",
        shortLabel = "Toko Bangunan",
        subtitle = "Satuan m/kg/sak, Grosir proyek, Piutang",
        emoji = "🏗️"
    ),
    CUSTOM(
        id = "custom",
        label = "Atur Sendiri (Custom)",
        shortLabel = "Custom",
        subtitle = "Bebas pilih fitur sesuai kebutuhan usaha",
        emoji = "⚙️"
    );

    val isCulinary: Boolean
        get() = this == CULINARY_RESTO || this == CULINARY_CART

    companion object {
        fun fromId(id: String): BusinessMode =
            entries.firstOrNull { it.id == id } ?: CULINARY_RESTO
    }
}

enum class ProcessBoardLabel(
    val id: String,
    val tabLabel: String,
    val waitingLabel: String,
    val progressLabel: String,
    val readyLabel: String,
    val servedLabel: String,
    val actionStart: String,
    val actionReady: String,
    val actionDone: String
) {
    KITCHEN(
        id = "KITCHEN",
        tabLabel = "Dapur",
        waitingLabel = "Baru Masuk",
        progressLabel = "Dimasak",
        readyLabel = "Siap Antar",
        servedLabel = "Selesai",
        actionStart = "Mulai Masak",
        actionReady = "Tandai Siap",
        actionDone = "Selesai Diantar"
    ),
    LAUNDRY(
        id = "LAUNDRY",
        tabLabel = "Proses Cucian",
        waitingLabel = "Masuk",
        progressLabel = "Dicuci / Setrika",
        readyLabel = "Siap Diambil",
        servedLabel = "Diambil",
        actionStart = "Mulai Proses",
        actionReady = "Siap Diambil",
        actionDone = "Sudah Diambil"
    ),
    SERVICE(
        id = "SERVICE",
        tabLabel = "Proses Kerja",
        waitingLabel = "Antri",
        progressLabel = "Dikerjakan",
        readyLabel = "Selesai Cek",
        servedLabel = "Diserahkan",
        actionStart = "Mulai Kerjakan",
        actionReady = "Tandai Selesai",
        actionDone = "Sudah Diambil"
    );

    companion object {
        fun fromId(id: String): ProcessBoardLabel =
            entries.firstOrNull { it.id == id } ?: KITCHEN
    }
}

enum class PosViewStyle(val id: String, val label: String) {
    GRID("GRID", "Grid Foto"),
    LIST("LIST", "List Padat"),
    TABLE("TABLE", "Daftar Meja");

    companion object {
        fun fromId(id: String): PosViewStyle =
            entries.firstOrNull { it.id == id } ?: GRID
    }
}

enum class HomeQuickAction(val id: String, val label: String) {
    TABLES("tables", "Meja"),
    PROCESS("process", "Dapur / Proses"),
    EXPENSE("expense", "Belanja"),
    WEB_QR("web_qr", "Web QR"),
    KASBON("kasbon", "Kasbon"),
    STOCK("stock", "Stok"),
    SHIFT("shift", "Shift"),
    NOTE_AI("note_ai", "Nota AI"),
    SCAN("scan", "Scan"),
    REPORT("report", "Laporan");

    companion object {
        fun fromId(id: String): HomeQuickAction? = entries.firstOrNull { it.id == id }
    }
}

data class BusinessConfig(
    val mode: String = BusinessMode.CULINARY_RESTO.id,
    val setupCompleted: Boolean = true,

    // Operasional
    val enableProcessBoard: Boolean = true,
    val processLabelMode: String = ProcessBoardLabel.KITCHEN.id,
    val enableTables: Boolean = true,
    val enableOrderTypes: Boolean = true,
    val enableOpenBill: Boolean = true,
    val enableQueueNumber: Boolean = false,
    val enableKitchenTicket: Boolean = false,
    val enableShift: Boolean = true,

    // Kasir, Produk & Harga
    val defaultPosView: String = PosViewStyle.GRID.id,
    val enableBarcodePos: Boolean = true,
    val enableBundles: Boolean = true,
    val enableUnits: Boolean = false,
    val enableDecimalQty: Boolean = false,
    val enableWholesalePrice: Boolean = false,
    val enableCustomAmount: Boolean = false,
    val enableTax: Boolean = true,
    val enableDiscountVoucher: Boolean = true,
    val enableMembersPoints: Boolean = true,
    val enableKasbon: Boolean = true,
    val enableAiImport: Boolean = true,

    // Custom Beranda
    val showHomeOmzet: Boolean = true,
    val showHomeOpsStatus: Boolean = true,
    val showHomeTopItems: Boolean = true,
    val showHomeLowStock: Boolean = false,
    val showHomeKasbonAlert: Boolean = false,
    val showHomeBranchPerf: Boolean = true,
    val homeQuickActions: List<String> = listOf("tables", "process", "expense", "web_qr"),

    // Preset profesi v3 — semua field baru punya default yang TIDAK mengubah
    // perilaku konfigurasi lama (config lama yang dibaca tetap sama).
    /** Id [ProfessionId] (nama enum), "" = belum dimigrasi, pakai [mode]. */
    val professionId: String = "",
    /**
     * Mode sinkronisasi cloud. Nilai: "OFF" (lokal saja), "FIREBASE"
     * (sinkron Firebase), "FILE" (sinkron lewat file). Default "FILE".
     */
    val cloudMode: String = "FILE",
    /** Paket lisensi, misal "TRIAL", "BASIC", "PRO". Default "TRIAL". */
    val licensePackage: String = "TRIAL",
    /** Kartu beranda pilihan pengguna; kosong = pakai kartu preset profesi. */
    val dashboardCards: List<String> = emptyList(),
    /** Gaya jualan utama (lihat [ProfessionPreset.sellingStyles]), "" = bawaan preset. */
    val sellingStyle: String = "",

    val updatedAt: Long = 0L
) {
    fun modeEnum(): BusinessMode = BusinessMode.fromId(mode)
    fun processLabels(): ProcessBoardLabel = ProcessBoardLabel.fromId(processLabelMode)
    fun posViewEnum(): PosViewStyle = PosViewStyle.fromId(defaultPosView)

    fun isAccessRelevant(access: AppAccess): Boolean = when (access) {
        AppAccess.KITCHEN -> enableProcessBoard
        AppAccess.KASBON -> enableMembersPoints || enableKasbon
        AppAccess.SHIFT -> enableShift
        AppAccess.GIVE_DISCOUNT -> enableDiscountVoucher
        else -> true
    }

    fun toJsonString(): String = JSONObject().apply {
        put("mode", mode)
        put("setupCompleted", setupCompleted)
        put("enableProcessBoard", enableProcessBoard)
        put("processLabelMode", processLabelMode)
        put("enableTables", enableTables)
        put("enableOrderTypes", enableOrderTypes)
        put("enableOpenBill", enableOpenBill)
        put("enableQueueNumber", enableQueueNumber)
        put("enableKitchenTicket", enableKitchenTicket)
        put("enableShift", enableShift)
        put("defaultPosView", defaultPosView)
        put("enableBarcodePos", enableBarcodePos)
        put("enableBundles", enableBundles)
        put("enableUnits", enableUnits)
        put("enableDecimalQty", enableDecimalQty)
        put("enableWholesalePrice", enableWholesalePrice)
        put("enableCustomAmount", enableCustomAmount)
        put("enableTax", enableTax)
        put("enableDiscountVoucher", enableDiscountVoucher)
        put("enableMembersPoints", enableMembersPoints)
        put("enableKasbon", enableKasbon)
        put("enableAiImport", enableAiImport)
        put("showHomeOmzet", showHomeOmzet)
        put("showHomeOpsStatus", showHomeOpsStatus)
        put("showHomeTopItems", showHomeTopItems)
        put("showHomeLowStock", showHomeLowStock)
        put("showHomeKasbonAlert", showHomeKasbonAlert)
        put("showHomeBranchPerf", showHomeBranchPerf)
        put("homeQuickActions", JSONArray(homeQuickActions))
        put("professionId", professionId)
        put("cloudMode", cloudMode)
        put("licensePackage", licensePackage)
        put("dashboardCards", JSONArray(dashboardCards))
        put("sellingStyle", sellingStyle)
        put("updatedAt", updatedAt)
    }.toString()

    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "mode" to mode,
        "setupCompleted" to setupCompleted,
        "enableProcessBoard" to enableProcessBoard,
        "processLabelMode" to processLabelMode,
        "enableTables" to enableTables,
        "enableOrderTypes" to enableOrderTypes,
        "enableOpenBill" to enableOpenBill,
        "enableQueueNumber" to enableQueueNumber,
        "enableKitchenTicket" to enableKitchenTicket,
        "enableShift" to enableShift,
        "defaultPosView" to defaultPosView,
        "enableBarcodePos" to enableBarcodePos,
        "enableBundles" to enableBundles,
        "enableUnits" to enableUnits,
        "enableDecimalQty" to enableDecimalQty,
        "enableWholesalePrice" to enableWholesalePrice,
        "enableCustomAmount" to enableCustomAmount,
        "enableTax" to enableTax,
        "enableDiscountVoucher" to enableDiscountVoucher,
        "enableMembersPoints" to enableMembersPoints,
        "enableKasbon" to enableKasbon,
        "enableAiImport" to enableAiImport,
        "showHomeOmzet" to showHomeOmzet,
        "showHomeOpsStatus" to showHomeOpsStatus,
        "showHomeTopItems" to showHomeTopItems,
        "showHomeLowStock" to showHomeLowStock,
        "showHomeKasbonAlert" to showHomeKasbonAlert,
        "showHomeBranchPerf" to showHomeBranchPerf,
        "homeQuickActions" to homeQuickActions,
        "professionId" to professionId,
        "cloudMode" to cloudMode,
        "licensePackage" to licensePackage,
        "dashboardCards" to dashboardCards,
        "sellingStyle" to sellingStyle,
        "updatedAt" to updatedAt
    )

    companion object {
        fun fromJsonString(raw: String): BusinessConfig {
            if (raw.isBlank()) return BusinessConfig()
            return runCatching {
                val o = JSONObject(raw)
                val qaArr = o.optJSONArray("homeQuickActions")
                val qa = if (qaArr != null) {
                    (0 until qaArr.length()).mapNotNull { i -> qaArr.optString(i).takeIf { it.isNotBlank() } }
                } else {
                    listOf("tables", "process", "expense", "web_qr")
                }
                val dcArr = o.optJSONArray("dashboardCards")
                val dc = if (dcArr != null) {
                    (0 until dcArr.length()).mapNotNull { i -> dcArr.optString(i).takeIf { it.isNotBlank() } }
                } else {
                    emptyList()
                }
                BusinessConfig(
                    mode = o.optString("mode", BusinessMode.CULINARY_RESTO.id),
                    setupCompleted = o.optBoolean("setupCompleted", true),
                    enableProcessBoard = o.optBoolean("enableProcessBoard", true),
                    processLabelMode = o.optString("processLabelMode", ProcessBoardLabel.KITCHEN.id),
                    enableTables = o.optBoolean("enableTables", true),
                    enableOrderTypes = o.optBoolean("enableOrderTypes", true),
                    enableOpenBill = o.optBoolean("enableOpenBill", true),
                    enableQueueNumber = o.optBoolean("enableQueueNumber", false),
                    enableKitchenTicket = o.optBoolean("enableKitchenTicket", false),
                    enableShift = o.optBoolean("enableShift", true),
                    defaultPosView = o.optString("defaultPosView", PosViewStyle.GRID.id),
                    enableBarcodePos = o.optBoolean("enableBarcodePos", true),
                    enableBundles = o.optBoolean("enableBundles", true),
                    enableUnits = o.optBoolean("enableUnits", false),
                    enableDecimalQty = o.optBoolean("enableDecimalQty", false),
                    enableWholesalePrice = o.optBoolean("enableWholesalePrice", false),
                    enableCustomAmount = o.optBoolean("enableCustomAmount", false),
                    enableTax = o.optBoolean("enableTax", true),
                    enableDiscountVoucher = o.optBoolean("enableDiscountVoucher", true),
                    enableMembersPoints = o.optBoolean("enableMembersPoints", true),
                    enableKasbon = o.optBoolean("enableKasbon", true),
                    enableAiImport = o.optBoolean("enableAiImport", true),
                    showHomeOmzet = o.optBoolean("showHomeOmzet", true),
                    showHomeOpsStatus = o.optBoolean("showHomeOpsStatus", true),
                    showHomeTopItems = o.optBoolean("showHomeTopItems", true),
                    showHomeLowStock = o.optBoolean("showHomeLowStock", false),
                    showHomeKasbonAlert = o.optBoolean("showHomeKasbonAlert", false),
                    showHomeBranchPerf = o.optBoolean("showHomeBranchPerf", true),
                    homeQuickActions = qa,
                    professionId = o.optString("professionId", ""),
                    cloudMode = o.optString("cloudMode", "FILE").takeIf { it.isNotBlank() } ?: "FILE",
                    licensePackage = o.optString("licensePackage", "TRIAL").takeIf { it.isNotBlank() } ?: "TRIAL",
                    dashboardCards = dc,
                    sellingStyle = o.optString("sellingStyle", ""),
                    updatedAt = o.optLong("updatedAt", 0L)
                )
            }.getOrDefault(BusinessConfig())
        }

        fun fromFirestoreMap(m: Map<String, Any?>?): BusinessConfig? {
            if (m == null || m.isEmpty()) return null
            fun b(key: String, def: Boolean) = m[key] as? Boolean ?: def
            fun s(key: String, def: String) = (m[key] as? String)?.takeIf { it.isNotBlank() } ?: def
            @Suppress("UNCHECKED_CAST")
            val qa = (m["homeQuickActions"] as? List<String>)?.filter { it.isNotBlank() }
                ?: listOf("tables", "process", "expense", "web_qr")
            @Suppress("UNCHECKED_CAST")
            val dc = (m["dashboardCards"] as? List<String>)?.filter { it.isNotBlank() }
                ?: emptyList()
            return BusinessConfig(
                mode = s("mode", BusinessMode.CULINARY_RESTO.id),
                setupCompleted = b("setupCompleted", true),
                enableProcessBoard = b("enableProcessBoard", true),
                processLabelMode = s("processLabelMode", ProcessBoardLabel.KITCHEN.id),
                enableTables = b("enableTables", true),
                enableOrderTypes = b("enableOrderTypes", true),
                enableOpenBill = b("enableOpenBill", true),
                enableQueueNumber = b("enableQueueNumber", false),
                enableKitchenTicket = b("enableKitchenTicket", false),
                enableShift = b("enableShift", true),
                defaultPosView = s("defaultPosView", PosViewStyle.GRID.id),
                enableBarcodePos = b("enableBarcodePos", true),
                enableBundles = b("enableBundles", true),
                enableUnits = b("enableUnits", false),
                enableDecimalQty = b("enableDecimalQty", false),
                enableWholesalePrice = b("enableWholesalePrice", false),
                enableCustomAmount = b("enableCustomAmount", false),
                enableTax = b("enableTax", true),
                enableDiscountVoucher = b("enableDiscountVoucher", true),
                enableMembersPoints = b("enableMembersPoints", true),
                enableKasbon = b("enableKasbon", true),
                enableAiImport = b("enableAiImport", true),
                showHomeOmzet = b("showHomeOmzet", true),
                showHomeOpsStatus = b("showHomeOpsStatus", true),
                showHomeTopItems = b("showHomeTopItems", true),
                showHomeLowStock = b("showHomeLowStock", false),
                showHomeKasbonAlert = b("showHomeKasbonAlert", false),
                showHomeBranchPerf = b("showHomeBranchPerf", true),
                homeQuickActions = qa,
                professionId = s("professionId", ""),
                cloudMode = s("cloudMode", "FILE"),
                licensePackage = s("licensePackage", "TRIAL"),
                dashboardCards = dc,
                sellingStyle = s("sellingStyle", ""),
                updatedAt = (m["updatedAt"] as? Number)?.toLong() ?: 0L
            )
        }
    }
}

object BusinessConfigPresets {
    fun forMode(mode: BusinessMode, setupCompleted: Boolean = true): BusinessConfig {
        val now = System.currentTimeMillis()
        return when (mode) {
            BusinessMode.CULINARY_RESTO -> BusinessConfig(
                mode = mode.id, setupCompleted = setupCompleted,
                enableProcessBoard = true, processLabelMode = ProcessBoardLabel.KITCHEN.id,
                enableTables = true, enableOrderTypes = true, enableOpenBill = true,
                enableQueueNumber = true, enableKitchenTicket = true, enableShift = true,
                defaultPosView = PosViewStyle.GRID.id, enableBarcodePos = false,
                enableBundles = true, enableUnits = false, enableDecimalQty = false,
                enableWholesalePrice = false, enableCustomAmount = true,
                enableTax = true, enableDiscountVoucher = true, enableMembersPoints = true,
                enableKasbon = true, enableAiImport = true,
                showHomeOmzet = true, showHomeOpsStatus = true, showHomeTopItems = true,
                showHomeLowStock = false, showHomeKasbonAlert = false, showHomeBranchPerf = true,
                homeQuickActions = listOf("tables", "process", "expense", "web_qr"),
                updatedAt = now
            )

            BusinessMode.CULINARY_CART -> BusinessConfig(
                mode = mode.id, setupCompleted = setupCompleted,
                enableProcessBoard = false, processLabelMode = ProcessBoardLabel.KITCHEN.id,
                enableTables = false, enableOrderTypes = false, enableOpenBill = false,
                enableQueueNumber = true, enableKitchenTicket = false, enableShift = true,
                defaultPosView = PosViewStyle.GRID.id, enableBarcodePos = false,
                enableBundles = true, enableUnits = false, enableDecimalQty = false,
                enableWholesalePrice = false, enableCustomAmount = true,
                enableTax = false, enableDiscountVoucher = true, enableMembersPoints = true,
                enableKasbon = false, enableAiImport = true,
                showHomeOmzet = true, showHomeOpsStatus = false, showHomeTopItems = true,
                showHomeLowStock = false, showHomeKasbonAlert = false, showHomeBranchPerf = true,
                homeQuickActions = listOf("expense", "shift", "web_qr", "report"),
                updatedAt = now
            )

            BusinessMode.GROCERY -> BusinessConfig(
                mode = mode.id, setupCompleted = setupCompleted,
                enableProcessBoard = false, processLabelMode = ProcessBoardLabel.KITCHEN.id,
                enableTables = false, enableOrderTypes = false, enableOpenBill = true,
                enableQueueNumber = false, enableKitchenTicket = false, enableShift = true,
                defaultPosView = PosViewStyle.LIST.id, enableBarcodePos = true,
                enableBundles = true, enableUnits = true, enableDecimalQty = true,
                enableWholesalePrice = true, enableCustomAmount = true,
                enableTax = false, enableDiscountVoucher = true, enableMembersPoints = true,
                enableKasbon = true, enableAiImport = true,
                showHomeOmzet = true, showHomeOpsStatus = false, showHomeTopItems = false,
                showHomeLowStock = true, showHomeKasbonAlert = true, showHomeBranchPerf = true,
                homeQuickActions = listOf("scan", "note_ai", "stock", "kasbon"),
                updatedAt = now
            )

            BusinessMode.RETAIL -> BusinessConfig(
                mode = mode.id, setupCompleted = setupCompleted,
                enableProcessBoard = false, processLabelMode = ProcessBoardLabel.SERVICE.id,
                enableTables = false, enableOrderTypes = false, enableOpenBill = true,
                enableQueueNumber = false, enableKitchenTicket = false, enableShift = true,
                defaultPosView = PosViewStyle.GRID.id, enableBarcodePos = true,
                enableBundles = true, enableUnits = true, enableDecimalQty = true,
                enableWholesalePrice = true, enableCustomAmount = true,
                enableTax = false, enableDiscountVoucher = true, enableMembersPoints = true,
                enableKasbon = true, enableAiImport = true,
                showHomeOmzet = true, showHomeOpsStatus = false, showHomeTopItems = true,
                showHomeLowStock = true, showHomeKasbonAlert = true, showHomeBranchPerf = true,
                homeQuickActions = listOf("scan", "stock", "kasbon", "web_qr"),
                updatedAt = now
            )

            BusinessMode.SERVICE -> BusinessConfig(
                mode = mode.id, setupCompleted = setupCompleted,
                enableProcessBoard = true, processLabelMode = ProcessBoardLabel.LAUNDRY.id,
                enableTables = false, enableOrderTypes = false, enableOpenBill = true,
                enableQueueNumber = true, enableKitchenTicket = false, enableShift = true,
                defaultPosView = PosViewStyle.LIST.id, enableBarcodePos = false,
                enableBundles = true, enableUnits = true, enableDecimalQty = true,
                enableWholesalePrice = false, enableCustomAmount = true,
                enableTax = false, enableDiscountVoucher = true, enableMembersPoints = true,
                enableKasbon = true, enableAiImport = true,
                showHomeOmzet = true, showHomeOpsStatus = true, showHomeTopItems = false,
                showHomeLowStock = false, showHomeKasbonAlert = true, showHomeBranchPerf = true,
                homeQuickActions = listOf("process", "kasbon", "expense", "web_qr"),
                updatedAt = now
            )

            BusinessMode.PHARMACY -> BusinessConfig(
                mode = mode.id, setupCompleted = setupCompleted,
                enableProcessBoard = true, processLabelMode = ProcessBoardLabel.SERVICE.id,
                enableTables = false, enableOrderTypes = false, enableOpenBill = true,
                enableQueueNumber = true, enableKitchenTicket = false, enableShift = true,
                defaultPosView = PosViewStyle.LIST.id, enableBarcodePos = true,
                enableBundles = false, enableUnits = true, enableDecimalQty = true,
                enableWholesalePrice = false, enableCustomAmount = true,
                enableTax = false, enableDiscountVoucher = true, enableMembersPoints = true,
                enableKasbon = false, enableAiImport = true,
                showHomeOmzet = true, showHomeOpsStatus = true, showHomeTopItems = false,
                showHomeLowStock = true, showHomeKasbonAlert = false, showHomeBranchPerf = false,
                homeQuickActions = listOf("scan", "stock", "process", "report"),
                professionId = ProfessionId.APOTEK.name,
                sellingStyle = "resep",
                updatedAt = now
            )

            BusinessMode.BUILDING -> BusinessConfig(
                mode = mode.id, setupCompleted = setupCompleted,
                enableProcessBoard = false, processLabelMode = ProcessBoardLabel.SERVICE.id,
                enableTables = false, enableOrderTypes = false, enableOpenBill = true,
                enableQueueNumber = false, enableKitchenTicket = false, enableShift = true,
                defaultPosView = PosViewStyle.LIST.id, enableBarcodePos = true,
                enableBundles = true, enableUnits = true, enableDecimalQty = true,
                enableWholesalePrice = true, enableCustomAmount = true,
                enableTax = true, enableDiscountVoucher = true, enableMembersPoints = false,
                enableKasbon = true, enableAiImport = true,
                showHomeOmzet = true, showHomeOpsStatus = false, showHomeTopItems = true,
                showHomeLowStock = true, showHomeKasbonAlert = true, showHomeBranchPerf = false,
                homeQuickActions = listOf("scan", "stock", "kasbon", "report"),
                professionId = ProfessionId.BANGUNAN.name,
                sellingStyle = "proyek",
                updatedAt = now
            )

            BusinessMode.CUSTOM -> BusinessConfig(
                mode = mode.id, setupCompleted = setupCompleted,
                enableProcessBoard = true, processLabelMode = ProcessBoardLabel.KITCHEN.id,
                enableTables = true, enableOrderTypes = true, enableOpenBill = true,
                enableQueueNumber = true, enableKitchenTicket = false, enableShift = true,
                defaultPosView = PosViewStyle.GRID.id, enableBarcodePos = true,
                enableBundles = true, enableUnits = true, enableDecimalQty = true,
                enableWholesalePrice = true, enableCustomAmount = true,
                enableTax = true, enableDiscountVoucher = true, enableMembersPoints = true,
                enableKasbon = true, enableAiImport = true,
                showHomeOmzet = true, showHomeOpsStatus = true, showHomeTopItems = true,
                showHomeLowStock = true, showHomeKasbonAlert = true, showHomeBranchPerf = true,
                homeQuickActions = listOf("process", "expense", "stock", "kasbon"),
                updatedAt = now
            )
        }
    }

    /**
     * Terapkan [preset] profesi ke konfigurasi.
     *
     * MERGE, bukan overwrite — ganti profesi tidak pernah menghapus data
     * maupun pilihan pengguna:
     * - Saklar fitur (enable*): gabungan (OR) antara preset baru dan config
     *   lama. Fitur yang sudah NYALA di config lama tetap NYALA walau preset
     *   baru mematikannya; fitur preset baru yang NYALA ikut dinyalakan.
     *   Jadi tidak ada kemampuan yang hilang diam-diam saat ganti profesi.
     * - [BusinessConfig.cloudMode] dan [BusinessConfig.licensePackage]
     *   selalu dipertahankan dari config lama (ganti profesi tidak pernah
     *   mengubah paket/mode cloud).
     * - [BusinessConfig.dashboardCards]: kartu pilihan pengguna (non-empty)
     *   dipertahankan; bila kosong, pakai kartu preset.
     * - [BusinessConfig.sellingStyle]: gaya lama dipertahankan bila masih
     *   ada di [ProfessionPreset.sellingStyles], bila tidak pakai gaya utama preset.
     * - [BusinessConfig.homeQuickActions]: gabungan (preset dulu, lalu
     *   tambahan lama yang belum ada, urutan dipertahankan).
     * - Mode, tampilan POS default, dan label board proses mengikuti preset.
     * - [ProfessionPreset.featuresHidden] tidak punya saklar boolean di
     *   BusinessConfig, jadi penanganannya ada di layar (menu disembunyikan);
     *   di sini tidak ada yang perlu diubah.
     *
     * Tanpa [existing] (pemakaian `forProfession(preset)`), hasilnya adalah
     * preset murni untuk profesi tersebut.
     */
    fun forProfession(
        preset: ProfessionPreset,
        existing: BusinessConfig? = null,
        setupCompleted: Boolean = true
    ): BusinessConfig {
        val now = System.currentTimeMillis()
        val mode = BusinessMode.fromId(preset.id.id)
        val base = forMode(mode, setupCompleted = existing?.setupCompleted ?: setupCompleted)
        if (existing == null) {
            var fresh = base.copy(
                professionId = preset.id.name,
                dashboardCards = preset.dashboardCards,
                sellingStyle = preset.primarySellingStyle,
                defaultPosView = preset.defaultPosView,
                processLabelMode = preset.processLabel.ifBlank { base.processLabelMode },
                updatedAt = now
            )
            preset.featuresOn.forEach { fresh = applyFeatureOn(fresh, it) }
            return fresh
        }
        // Merge dengan config lama: fitur = OR, pilihan pengguna dipertahankan.
        var merged = base.copy(
            mode = mode.id,
            setupCompleted = existing.setupCompleted,
            enableProcessBoard = base.enableProcessBoard || existing.enableProcessBoard,
            enableTables = base.enableTables || existing.enableTables,
            enableOrderTypes = base.enableOrderTypes || existing.enableOrderTypes,
            enableOpenBill = base.enableOpenBill || existing.enableOpenBill,
            enableQueueNumber = base.enableQueueNumber || existing.enableQueueNumber,
            enableKitchenTicket = base.enableKitchenTicket || existing.enableKitchenTicket,
            enableShift = base.enableShift || existing.enableShift,
            enableBarcodePos = base.enableBarcodePos || existing.enableBarcodePos,
            enableBundles = base.enableBundles || existing.enableBundles,
            enableUnits = base.enableUnits || existing.enableUnits,
            enableDecimalQty = base.enableDecimalQty || existing.enableDecimalQty,
            enableWholesalePrice = base.enableWholesalePrice || existing.enableWholesalePrice,
            enableCustomAmount = base.enableCustomAmount || existing.enableCustomAmount,
            enableTax = base.enableTax || existing.enableTax,
            enableDiscountVoucher = base.enableDiscountVoucher || existing.enableDiscountVoucher,
            enableMembersPoints = base.enableMembersPoints || existing.enableMembersPoints,
            enableKasbon = base.enableKasbon || existing.enableKasbon,
            enableAiImport = base.enableAiImport || existing.enableAiImport,
            showHomeOmzet = base.showHomeOmzet || existing.showHomeOmzet,
            showHomeOpsStatus = base.showHomeOpsStatus || existing.showHomeOpsStatus,
            showHomeTopItems = base.showHomeTopItems || existing.showHomeTopItems,
            showHomeLowStock = base.showHomeLowStock || existing.showHomeLowStock,
            showHomeKasbonAlert = base.showHomeKasbonAlert || existing.showHomeKasbonAlert,
            showHomeBranchPerf = base.showHomeBranchPerf || existing.showHomeBranchPerf,
            homeQuickActions = (base.homeQuickActions + existing.homeQuickActions).distinct(),
            professionId = preset.id.name,
            cloudMode = existing.cloudMode,
            licensePackage = existing.licensePackage,
            dashboardCards = existing.dashboardCards.ifEmpty { preset.dashboardCards },
            sellingStyle = if (existing.sellingStyle.isNotBlank() &&
                existing.sellingStyle in preset.sellingStyles
            ) existing.sellingStyle else preset.primarySellingStyle,
            defaultPosView = preset.defaultPosView,
            processLabelMode = preset.processLabel.ifBlank { existing.processLabelMode },
            updatedAt = now
        )
        preset.featuresOn.forEach { merged = applyFeatureOn(merged, it) }
        return merged
    }

    /**
     * Nyalakan satu fitur preset ([FeatureCatalog] id) pada [config].
     * Hanya fitur yang punya saklar boolean di BusinessConfig yang bisa
     * diterapkan; fitur tanpa saklar (misal [FeatureCatalog.EXPIRY],
     * [FeatureCatalog.WEB_ORDER]) dilewati — modul/saklarnya harus
     * ditambahkan dulu sebelum fitur itu bisa benar-benar menyala.
     * [FeatureCatalog.POS_LIST]/[FeatureCatalog.POS_GRID] mengubah
     * tampilan POS default.
     */
    private fun applyFeatureOn(config: BusinessConfig, featureId: String): BusinessConfig =
        when (featureId) {
            FeatureCatalog.POS_LIST -> config.copy(defaultPosView = PosViewStyle.LIST.id)
            FeatureCatalog.POS_GRID -> config.copy(defaultPosView = PosViewStyle.GRID.id)
            FeatureCatalog.CUSTOM_AMOUNT -> config.copy(enableCustomAmount = true)
            FeatureCatalog.NEGOTIATION -> config.copy(enableDiscountVoucher = true)
            FeatureCatalog.BARCODE_SCAN -> config.copy(enableBarcodePos = true)
            FeatureCatalog.DECIMAL_QTY -> config.copy(enableDecimalQty = true)
            FeatureCatalog.UNITS -> config.copy(enableUnits = true)
            FeatureCatalog.WHOLESALE -> config.copy(enableWholesalePrice = true)
            FeatureCatalog.LOW_STOCK_ALERT -> config.copy(showHomeLowStock = true)
            FeatureCatalog.AI_IMPORT -> config.copy(enableAiImport = true)
            FeatureCatalog.BUNDLES -> config.copy(enableBundles = true)
            FeatureCatalog.KASBON -> config.copy(enableKasbon = true)
            FeatureCatalog.QUEUE_NUMBER -> config.copy(enableQueueNumber = true)
            FeatureCatalog.TABLES -> config.copy(enableTables = true)
            FeatureCatalog.OPEN_BILL -> config.copy(enableOpenBill = true)
            FeatureCatalog.KITCHEN_TICKET -> config.copy(enableKitchenTicket = true)
            FeatureCatalog.PROCESS_BOARD -> config.copy(enableProcessBoard = true)
            FeatureCatalog.PICKUP_REMINDER -> config.copy(enableProcessBoard = true)
            FeatureCatalog.MEMBERS_POINTS -> config.copy(enableMembersPoints = true)
            FeatureCatalog.VOUCHER -> config.copy(enableDiscountVoucher = true)
            FeatureCatalog.TAX -> config.copy(enableTax = true)
            FeatureCatalog.SHIFT -> config.copy(enableShift = true)
            FeatureCatalog.ORDER_TYPES -> config.copy(enableOrderTypes = true)
            FeatureCatalog.PROJECT_CREDIT -> config.copy(enableKasbon = true)
            FeatureCatalog.MULTI_BRANCH -> config.copy(showHomeBranchPerf = true)
            else -> config
        }

    /**
     * Migrasi config lama (sebelum v3) ke field baru TANPA mengubah perilaku:
     * - [BusinessConfig.professionId] diisi dari [BusinessConfig.mode]
     *   bila masih kosong.
     * - [BusinessConfig.sellingStyle] diisi gaya utama preset bila masih kosong.
     * - [BusinessConfig.cloudMode]/[BusinessConfig.licensePackage]/
     *   [BusinessConfig.dashboardCards] dibiarkan pada default aman
     *   ("FILE" / "TRIAL" / kosong = pakai kartu preset).
     * Config yang sudah punya professionId dikembalikan apa adanya.
     */
    fun migrateFromLegacy(config: BusinessConfig): BusinessConfig {
        if (config.professionId.isNotBlank()) return config
        val profession = ProfessionId.fromBusinessMode(config.modeEnum())
        val preset = ProfessionPresets.forId(profession)
        return config.copy(
            professionId = profession.name,
            sellingStyle = config.sellingStyle.ifBlank { preset.primarySellingStyle }
        )
    }
}

object BusinessConfigState {
    var current by mutableStateOf(BusinessConfig())
        private set

    fun update(config: BusinessConfig) {
        current = config
    }
}

fun Double.formatQty(): String {
    val roundedInt = kotlin.math.round(this).toLong()
    return if (kotlin.math.abs(this - roundedInt) < 0.0001) {
        roundedInt.toString()
    } else {
        String.format(Locale.US, "%.2f", this).trimEnd('0').trimEnd('.')
    }
}
