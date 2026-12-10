package com.iyonzkasir.core

/**
 * Preset profesi Kasirneew v3.
 *
 * Satu profesi = satu paket dashboard + gaya jualan + saklar fitur yang
 * sudah disesuaikan dengan cara kerja profesi itu. Pengguna memilih profesi
 * saat setup; ganti profesi nanti TIDAK pernah menghapus data (produk,
 * transaksi, stok, kasbon) — lihat [BusinessConfigPresets.forProfession]
 * yang memakai merge, bukan overwrite.
 *
 * Kosakata yang dipakai di preset ini:
 * - dashboardCards: id kartu beranda. "omzet", "top_produk",
 *   "stok_menipis", "kasbon", "meja_aktif", "antrean", "pesanan_masuk",
 *   "siap_diambil", "kadaluarsa", "resep_masuk", "proyek_aktif",
 *   "piutang", "shift". Maksimal 6 kartu per profesi.
 * - sellingStyles: id gaya jualan. "jual_cepat", "dine_in", "takeaway",
 *   "antar", "open_bill", "grosir", "kasbon", "layanan_proses",
 *   "preorder", "resep", "proyek". Gaya pertama = gaya utama
 *   ([BusinessConfig.sellingStyle]).
 * - processLabel: id [ProcessBoardLabel] ("KITCHEN", "LAUNDRY",
 *   "SERVICE"), atau "" bila profesi tidak memakai board proses.
 * - terms: istilah yang tampil di layar, per profesi. Kunci yang dipakai
 *   semua preset: "process", "process_tab", "waiting", "in_progress",
 *   "ready", "done", "customer", "order". Contoh: resto memakai "Dapur",
 *   jasa memakai "Proses Cucian", apotek memakai "Resep Masuk".
 */
enum class ProfessionId(
    /** Id stabil yang juga dipakai sebagai [BusinessMode.id] bila ada. */
    val id: String,
    val label: String
) {
    GEROBAKAN("culinary_cart", "Gerobakan"),
    SEMBAKO("grocery", "Sembako"),
    RESTO("culinary_resto", "Resto / Kafe"),
    RETAIL("retail", "Toko Retail"),
    JASA("service", "Jasa / Laundry"),
    APOTEK("pharmacy", "Apotek"),
    BANGUNAN("building", "Toko Bangunan"),
    CUSTOM("custom", "Custom");

    companion object {
        /** Id tak dikenal jatuh ke GEROBAKAN (paket paling ramping). */
        fun fromId(id: String): ProfessionId =
            entries.firstOrNull { it.id == id || it.name.equals(id, ignoreCase = true) }
                ?: GEROBAKAN

        fun fromBusinessMode(mode: BusinessMode): ProfessionId = when (mode) {
            BusinessMode.CULINARY_CART -> GEROBAKAN
            BusinessMode.GROCERY -> SEMBAKO
            BusinessMode.CULINARY_RESTO -> RESTO
            BusinessMode.RETAIL -> RETAIL
            BusinessMode.SERVICE -> JASA
            BusinessMode.PHARMACY -> APOTEK
            BusinessMode.BUILDING -> BANGUNAN
            BusinessMode.CUSTOM -> CUSTOM
        }
    }
}

data class ProfessionPreset(
    val id: ProfessionId,
    val label: String,
    val subtitle: String,
    val emoji: String,
    /** Kartu beranda, maksimal 4–6. Kosong berarti pakai bawaan mode. */
    val dashboardCards: List<String>,
    /** Id [PosViewStyle] ("GRID" / "LIST" / "TABLE"). */
    val defaultPosView: String,
    /** Gaya jualan; elemen pertama adalah gaya utama. */
    val sellingStyles: List<String>,
    /** Id fitur ([FeatureCatalog]) yang NYALA dari preset ini. */
    val featuresOn: Set<String>,
    /** Id fitur yang BOLEH dinyalakan pengguna sebagai tambahan. */
    val featuresOptional: Set<String>,
    /** Id [ProcessBoardLabel], atau "" bila tanpa board proses. */
    val processLabel: String,
    /** Istilah layar per profesi (lihat KDoc di atas untuk kunci yang dipakai). */
    val terms: Map<String, String>,
    /** Id fitur yang DISEMBUNYIKAN (menu/fiturnya tidak ditampilkan). */
    val featuresHidden: Set<String> = emptySet()
) {
    /** Gaya jualan utama preset ini. */
    val primarySellingStyle: String get() = sellingStyles.firstOrNull().orEmpty()
}

object ProfessionPresets {

    /** Batas tambahan untuk Custom: maksimal 5 fitur Lapis 2 di atas paket dasar. */
    const val MAX_CUSTOM_EXTRA_FEATURES = 5

    /** Apakah Custom masih boleh menambah [currentExtraCount] fitur Lapis 2 lagi. */
    fun canAddCustomExtra(currentExtraCount: Int): Boolean =
        currentExtraCount < MAX_CUSTOM_EXTRA_FEATURES

    private val gerobakanTerms = mapOf(
        "process" to "Antrean",
        "process_tab" to "Antrean",
        "waiting" to "Antri",
        "in_progress" to "Dibuat",
        "ready" to "Siap Diambil",
        "done" to "Selesai",
        "customer" to "Pelanggan",
        "order" to "Pesanan"
    )

    private val sembakoTerms = mapOf(
        "process" to "Pesanan",
        "process_tab" to "Pesanan",
        "waiting" to "Baru Masuk",
        "in_progress" to "Disiapkan",
        "ready" to "Siap Diambil",
        "done" to "Selesai",
        "customer" to "Pelanggan",
        "order" to "Belanjaan"
    )

    private val restoTerms = mapOf(
        "process" to "Dapur",
        "process_tab" to "Dapur",
        "waiting" to "Baru Masuk",
        "in_progress" to "Dimasak",
        "ready" to "Siap Antar",
        "done" to "Selesai",
        "customer" to "Pelanggan",
        "order" to "Pesanan"
    )

    private val retailTerms = mapOf(
        "process" to "Pesanan",
        "process_tab" to "Pesanan",
        "waiting" to "Baru Masuk",
        "in_progress" to "Disiapkan",
        "ready" to "Siap Diambil",
        "done" to "Selesai",
        "customer" to "Pelanggan",
        "order" to "Pesanan"
    )

    private val jasaTerms = mapOf(
        "process" to "Proses Cucian",
        "process_tab" to "Proses Cucian",
        "waiting" to "Masuk",
        "in_progress" to "Dicuci / Setrika",
        "ready" to "Siap Diambil",
        "done" to "Diambil",
        "customer" to "Pelanggan",
        "order" to "Cucian"
    )

    private val apotekTerms = mapOf(
        "process" to "Resep Masuk",
        "process_tab" to "Resep Masuk",
        "waiting" to "Resep Masuk",
        "in_progress" to "Disiapkan",
        "ready" to "Siap Diambil",
        "done" to "Diambil",
        "customer" to "Pasien",
        "order" to "Resep"
    )

    private val bangunanTerms = mapOf(
        "process" to "Pesanan Proyek",
        "process_tab" to "Pesanan Proyek",
        "waiting" to "Baru Masuk",
        "in_progress" to "Disiapkan",
        "ready" to "Siap Diambil",
        "done" to "Selesai",
        "customer" to "Pelanggan",
        "order" to "Pesanan",
        // Satuan yang dipakai Toko Bangunan.
        "units" to "m, kg, sak, pcs"
    )

    private val customTerms = gerobakanTerms

    // Paket dasar Gerobakan — dipakai juga sebagai titik awal Custom.
    private val gerobakanFeaturesOn = setOf(
        FeatureCatalog.FAST_SALE,
        FeatureCatalog.POS_GRID,
        FeatureCatalog.CUSTOM_AMOUNT,
        FeatureCatalog.BUNDLES,
        FeatureCatalog.QUEUE_NUMBER,
        FeatureCatalog.CASH_EXACT,
        FeatureCatalog.QRIS,
        FeatureCatalog.NON_CASH,
        FeatureCatalog.VOUCHER,
        FeatureCatalog.MEMBERS_POINTS,
        FeatureCatalog.SHIFT
    )

    private val gerobakanPreset = ProfessionPreset(
        id = ProfessionId.GEROBAKAN,
        label = "Gerobakan",
        subtitle = "Take-away cepat, nomor antrean, tanpa meja",
        emoji = "🛒",
        dashboardCards = listOf("omzet", "antrean", "top_produk", "shift"),
        defaultPosView = PosViewStyle.GRID.id,
        sellingStyles = listOf("jual_cepat", "takeaway", "preorder"),
        featuresOn = gerobakanFeaturesOn,
        featuresOptional = setOf(
            FeatureCatalog.BARCODE_SCAN,
            FeatureCatalog.AI_IMPORT,
            FeatureCatalog.KASBON,
            FeatureCatalog.ORDER_TYPES,
            FeatureCatalog.VOICE_CHANGE,
            FeatureCatalog.RECEIPT_WHATSAPP,
            FeatureCatalog.THERMAL_PRINTER,
            FeatureCatalog.WEB_ORDER
        ),
        processLabel = "",
        terms = gerobakanTerms
    )

    private val sembakoPreset = ProfessionPreset(
        id = ProfessionId.SEMBAKO,
        label = "Warung Sembako",
        subtitle = "Scan barcode, list cepat, stok, grosir & kasbon",
        emoji = "🏪",
        dashboardCards = listOf("omzet", "stok_menipis", "kasbon", "top_produk"),
        defaultPosView = PosViewStyle.LIST.id,
        sellingStyles = listOf("jual_cepat", "grosir", "kasbon"),
        featuresOn = setOf(
            FeatureCatalog.FAST_SALE,
            FeatureCatalog.POS_LIST,
            FeatureCatalog.BARCODE_SCAN,
            FeatureCatalog.DECIMAL_QTY,
            FeatureCatalog.UNITS,
            FeatureCatalog.WHOLESALE,
            FeatureCatalog.LOW_STOCK_ALERT,
            FeatureCatalog.AI_IMPORT,
            FeatureCatalog.BUNDLES,
            FeatureCatalog.CUSTOM_AMOUNT,
            FeatureCatalog.CASH_EXACT,
            FeatureCatalog.QRIS,
            FeatureCatalog.NON_CASH,
            FeatureCatalog.KASBON,
            FeatureCatalog.MEMBERS_POINTS,
            FeatureCatalog.VOUCHER,
            FeatureCatalog.SHIFT,
            FeatureCatalog.OPEN_BILL
        ),
        featuresOptional = setOf(
            FeatureCatalog.NEGOTIATION,
            FeatureCatalog.QUEUE_NUMBER,
            FeatureCatalog.TAX,
            FeatureCatalog.RECEIPT_WHATSAPP,
            FeatureCatalog.THERMAL_PRINTER,
            FeatureCatalog.WEB_ORDER,
            FeatureCatalog.ADVANCED_REPORTS
        ),
        processLabel = "",
        terms = sembakoTerms
    )

    private val restoPreset = ProfessionPreset(
        id = ProfessionId.RESTO,
        label = "Resto / Kafe",
        subtitle = "Meja, open bill, dapur, tipe order",
        emoji = "🍽️",
        dashboardCards = listOf("omzet", "meja_aktif", "pesanan_masuk", "top_produk", "shift"),
        defaultPosView = PosViewStyle.GRID.id,
        sellingStyles = listOf("dine_in", "takeaway", "antar", "open_bill"),
        featuresOn = setOf(
            FeatureCatalog.FAST_SALE,
            FeatureCatalog.POS_GRID,
            FeatureCatalog.CUSTOM_AMOUNT,
            FeatureCatalog.BUNDLES,
            FeatureCatalog.QUEUE_NUMBER,
            FeatureCatalog.TABLES,
            FeatureCatalog.OPEN_BILL,
            FeatureCatalog.KITCHEN_TICKET,
            FeatureCatalog.PROCESS_BOARD,
            FeatureCatalog.ORDER_TYPES,
            FeatureCatalog.CASH_EXACT,
            FeatureCatalog.QRIS,
            FeatureCatalog.NON_CASH,
            FeatureCatalog.KASBON,
            FeatureCatalog.MEMBERS_POINTS,
            FeatureCatalog.VOUCHER,
            FeatureCatalog.TAX,
            FeatureCatalog.SHIFT,
            FeatureCatalog.AI_IMPORT
        ),
        featuresOptional = setOf(
            FeatureCatalog.PICKUP_REMINDER,
            FeatureCatalog.VOICE_CHANGE,
            FeatureCatalog.RECEIPT_WHATSAPP,
            FeatureCatalog.THERMAL_PRINTER,
            FeatureCatalog.WEB_ORDER,
            FeatureCatalog.ADVANCED_REPORTS,
            FeatureCatalog.MULTI_BRANCH
        ),
        processLabel = ProcessBoardLabel.KITCHEN.id,
        terms = restoTerms
    )

    private val retailPreset = ProfessionPreset(
        id = ProfessionId.RETAIL,
        label = "Toko Retail",
        subtitle = "Stok, satuan, harga grosir, diskon & member",
        emoji = "👕",
        dashboardCards = listOf("omzet", "stok_menipis", "kasbon", "top_produk"),
        defaultPosView = PosViewStyle.GRID.id,
        sellingStyles = listOf("jual_cepat", "grosir", "kasbon"),
        featuresOn = setOf(
            FeatureCatalog.FAST_SALE,
            FeatureCatalog.POS_GRID,
            FeatureCatalog.BARCODE_SCAN,
            FeatureCatalog.DECIMAL_QTY,
            FeatureCatalog.UNITS,
            FeatureCatalog.WHOLESALE,
            FeatureCatalog.LOW_STOCK_ALERT,
            FeatureCatalog.AI_IMPORT,
            FeatureCatalog.BUNDLES,
            FeatureCatalog.CUSTOM_AMOUNT,
            FeatureCatalog.CASH_EXACT,
            FeatureCatalog.QRIS,
            FeatureCatalog.NON_CASH,
            FeatureCatalog.KASBON,
            FeatureCatalog.MEMBERS_POINTS,
            FeatureCatalog.VOUCHER,
            FeatureCatalog.SHIFT,
            FeatureCatalog.OPEN_BILL
        ),
        featuresOptional = setOf(
            FeatureCatalog.NEGOTIATION,
            FeatureCatalog.TAX,
            FeatureCatalog.RECEIPT_WHATSAPP,
            FeatureCatalog.THERMAL_PRINTER,
            FeatureCatalog.WEB_ORDER,
            FeatureCatalog.ADVANCED_REPORTS,
            FeatureCatalog.MULTI_BRANCH
        ),
        processLabel = "",
        terms = retailTerms
    )

    private val jasaPreset = ProfessionPreset(
        id = ProfessionId.JASA,
        label = "Jasa / Laundry",
        subtitle = "Board status proses, qty desimal, bayar nanti",
        emoji = "🧺",
        dashboardCards = listOf("omzet", "pesanan_masuk", "siap_diambil", "kasbon", "shift"),
        defaultPosView = PosViewStyle.LIST.id,
        sellingStyles = listOf("layanan_proses", "takeaway", "kasbon"),
        featuresOn = setOf(
            FeatureCatalog.FAST_SALE,
            FeatureCatalog.POS_LIST,
            FeatureCatalog.DECIMAL_QTY,
            FeatureCatalog.UNITS,
            FeatureCatalog.BUNDLES,
            FeatureCatalog.CUSTOM_AMOUNT,
            FeatureCatalog.PROCESS_BOARD,
            FeatureCatalog.PICKUP_REMINDER,
            FeatureCatalog.QUEUE_NUMBER,
            FeatureCatalog.CASH_EXACT,
            FeatureCatalog.QRIS,
            FeatureCatalog.NON_CASH,
            FeatureCatalog.KASBON,
            FeatureCatalog.MEMBERS_POINTS,
            FeatureCatalog.VOUCHER,
            FeatureCatalog.SHIFT,
            FeatureCatalog.OPEN_BILL,
            FeatureCatalog.AI_IMPORT
        ),
        featuresOptional = setOf(
            FeatureCatalog.BARCODE_SCAN,
            FeatureCatalog.TAX,
            FeatureCatalog.RECEIPT_WHATSAPP,
            FeatureCatalog.THERMAL_PRINTER,
            FeatureCatalog.WEB_ORDER,
            FeatureCatalog.ADVANCED_REPORTS
        ),
        processLabel = ProcessBoardLabel.LAUNDRY.id,
        terms = jasaTerms
    )

    private val apotekPreset = ProfessionPreset(
        id = ProfessionId.APOTEK,
        label = "Apotek",
        subtitle = "Stok obat, kadaluarsa & batch, resep masuk",
        emoji = "💊",
        dashboardCards = listOf("omzet", "kadaluarsa", "stok_menipis", "resep_masuk", "shift"),
        defaultPosView = PosViewStyle.LIST.id,
        sellingStyles = listOf("resep", "jual_cepat", "takeaway"),
        featuresOn = setOf(
            FeatureCatalog.FAST_SALE,
            FeatureCatalog.POS_LIST,
            FeatureCatalog.BARCODE_SCAN,
            FeatureCatalog.DECIMAL_QTY,
            FeatureCatalog.UNITS,
            FeatureCatalog.LOW_STOCK_ALERT,
            FeatureCatalog.AI_IMPORT,
            FeatureCatalog.CUSTOM_AMOUNT,
            FeatureCatalog.CASH_EXACT,
            FeatureCatalog.QRIS,
            FeatureCatalog.NON_CASH,
            FeatureCatalog.MEMBERS_POINTS,
            FeatureCatalog.VOUCHER,
            FeatureCatalog.SHIFT,
            FeatureCatalog.QUEUE_NUMBER,
            FeatureCatalog.PROCESS_BOARD,
            FeatureCatalog.PICKUP_REMINDER,
            FeatureCatalog.EXPIRY
        ),
        featuresOptional = setOf(
            FeatureCatalog.OPEN_BILL,
            FeatureCatalog.KASBON,
            FeatureCatalog.TAX,
            FeatureCatalog.RECEIPT_WHATSAPP,
            FeatureCatalog.THERMAL_PRINTER,
            FeatureCatalog.ADVANCED_REPORTS
        ),
        // Web order / web menu DISEMBUNYIKAN untuk Apotek.
        featuresHidden = setOf(FeatureCatalog.WEB_ORDER),
        processLabel = ProcessBoardLabel.SERVICE.id,
        terms = apotekTerms
    )

    private val bangunanPreset = ProfessionPreset(
        id = ProfessionId.BANGUNAN,
        label = "Toko Bangunan",
        subtitle = "Satuan m/kg/sak, grosir proyek, piutang proyek",
        emoji = "🏗️",
        dashboardCards = listOf("omzet", "proyek_aktif", "piutang", "stok_menipis", "top_produk"),
        defaultPosView = PosViewStyle.LIST.id,
        sellingStyles = listOf("proyek", "grosir", "kasbon", "jual_cepat"),
        featuresOn = setOf(
            FeatureCatalog.FAST_SALE,
            FeatureCatalog.POS_LIST,
            FeatureCatalog.BARCODE_SCAN,
            FeatureCatalog.DECIMAL_QTY,
            FeatureCatalog.UNITS,
            FeatureCatalog.WHOLESALE,
            FeatureCatalog.LOW_STOCK_ALERT,
            FeatureCatalog.AI_IMPORT,
            FeatureCatalog.BUNDLES,
            FeatureCatalog.CUSTOM_AMOUNT,
            FeatureCatalog.CASH_EXACT,
            FeatureCatalog.QRIS,
            FeatureCatalog.NON_CASH,
            FeatureCatalog.KASBON,
            FeatureCatalog.PROJECT_CREDIT,
            FeatureCatalog.MEMBERS_POINTS,
            FeatureCatalog.VOUCHER,
            FeatureCatalog.TAX,
            FeatureCatalog.SHIFT,
            FeatureCatalog.OPEN_BILL
        ),
        featuresOptional = setOf(
            FeatureCatalog.NEGOTIATION,
            FeatureCatalog.RECEIPT_WHATSAPP,
            FeatureCatalog.THERMAL_PRINTER,
            FeatureCatalog.ADVANCED_REPORTS,
            FeatureCatalog.MULTI_BRANCH
        ),
        // Web order / web menu DISEMBUNYIKAN untuk Toko Bangunan.
        featuresHidden = setOf(FeatureCatalog.WEB_ORDER),
        processLabel = "",
        terms = bangunanTerms
    )

    private val customPreset = ProfessionPreset(
        id = ProfessionId.CUSTOM,
        label = "Custom",
        subtitle = "Mulai dari paket gerobakan, tambah sampai 5 fitur",
        emoji = "⚙️",
        dashboardCards = listOf("omzet", "antrean", "top_produk", "shift"),
        defaultPosView = PosViewStyle.GRID.id,
        sellingStyles = listOf("jual_cepat", "takeaway"),
        // Mulai dari paket Gerobakan paling ramping; tambahan dibatasi
        // MAX_CUSTOM_EXTRA_FEATURES fitur Lapis 2 (lihat canAddCustomExtra).
        featuresOn = gerobakanFeaturesOn,
        featuresOptional = FeatureCatalog.forLayer(2)
            .map { it.id }
            .filter { it !in gerobakanFeaturesOn }
            .toSet(),
        processLabel = "",
        terms = customTerms
    )

    val all: List<ProfessionPreset> = listOf(
        gerobakanPreset,
        sembakoPreset,
        restoPreset,
        retailPreset,
        jasaPreset,
        apotekPreset,
        bangunanPreset,
        customPreset
    )

    fun forId(id: ProfessionId): ProfessionPreset =
        all.firstOrNull { it.id == id } ?: gerobakanPreset

    fun forId(id: String): ProfessionPreset = forId(ProfessionId.fromId(id))
}
