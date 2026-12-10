package com.iyonzkasir.core

/**
 * Katalog fitur Kasirneew v3 — konsep 3 lapis.
 *
 * Lapis 1 (Inti): selalu NYALA untuk semua profesi, tidak bisa dimatikan
 *   dari layar pengaturan. Contoh: jual cepat, tunai + uang pas, QRIS.
 * Lapis 2 (Profesi): NYALA/MATI mengikuti preset profesi yang dipilih.
 *   Pengguna boleh menambah/mengurangi lewat pengaturan (Custom dibatasi:
 *   maksimal [ProfessionPresets.MAX_CUSTOM_EXTRA_FEATURES] fitur Lapis 2
 *   tambahan di atas paket dasarnya).
 * Lapis 3 (Lanjutan): disembunyikan dari pengaturan dasar; hanya muncul
 *   lewat pengaturan lanjutan / paket berbayar. Contoh: web order,
 *   laporan lanjutan, multi-cabang.
 *
 * [FeatureDef.configKey] adalah nama properti boolean di [BusinessConfig]
 * yang menjadi saklar fitur tersebut. Nilai "" berarti fitur ini BELUM
 * punya saklar di BusinessConfig — [FeatureCatalog.isEnabled] mengembalikan
 * false untuk fitur tersebut sampai modul/saklarnya ditambahkan. Jangan
 * mengubah arti "" ini tanpa menambahkan saklar yang bersangkutan.
 *
 * Ganti profesi tidak pernah menghapus data: preset hanya mengubah saklar
 * fitur (lihat [BusinessConfigPresets.forProfession]), bukan isi
 * produk/transaksi/stok.
 */
data class FeatureDef(
    /** Id stabil, dipakai preset & penyimpanan. Jangan diubah setelah rilis. */
    val id: String,
    /** Judul singkat untuk layar pengaturan (bahasa pengguna). */
    val title: String,
    /** Penjelasan satu kalimat untuk pengguna awam. */
    val descUser: String,
    /** 1 = Inti (selalu nyala), 2 = Profesi, 3 = Lanjutan (disembunyikan). */
    val layer: Int,
    /** Nama properti boolean di BusinessConfig, atau "" bila belum ada saklar. */
    val configKey: String
) {
    val isCore: Boolean get() = layer == 1
    val isProfession: Boolean get() = layer == 2
    val isAdvanced: Boolean get() = layer == 3
}

object FeatureCatalog {

    // Id fitur — dipakai juga oleh ProfessionPreset.featuresOn/featuresOptional.
    const val FAST_SALE = "feature_fast_sale"
    const val POS_LIST = "feature_pos_list"
    const val POS_GRID = "feature_pos_grid"
    const val CUSTOM_AMOUNT = "feature_custom_amount"
    const val NEGOTIATION = "feature_negotiation"
    const val BARCODE_SCAN = "feature_barcode_scan"
    const val DECIMAL_QTY = "feature_decimal_qty"
    const val UNITS = "feature_units"
    const val WHOLESALE = "feature_wholesale"
    const val LOW_STOCK_ALERT = "feature_low_stock_alert"
    const val AI_IMPORT = "feature_ai_import"
    const val BUNDLES = "feature_bundles"
    const val CASH_EXACT = "feature_cash_exact"
    const val QRIS = "feature_qris"
    const val NON_CASH = "feature_non_cash"
    const val KASBON = "feature_kasbon"
    const val VOICE_CHANGE = "feature_voice_change"
    const val RECEIPT_WHATSAPP = "feature_receipt_whatsapp"
    const val THERMAL_PRINTER = "feature_thermal_printer"
    const val QUEUE_NUMBER = "feature_queue_number"
    const val TABLES = "feature_tables"
    const val OPEN_BILL = "feature_open_bill"
    const val KITCHEN_TICKET = "feature_kitchen_ticket"
    const val PROCESS_BOARD = "feature_process_board"
    const val PICKUP_REMINDER = "feature_pickup_reminder"
    const val MEMBERS_POINTS = "feature_members_points"
    const val VOUCHER = "feature_voucher"
    const val TAX = "feature_tax"
    const val SHIFT = "feature_shift"
    const val MULTI_BRANCH = "feature_multi_branch"
    const val WEB_ORDER = "feature_web_order"
    const val ADVANCED_REPORTS = "feature_advanced_reports"
    /** Fitur BARU v3 (belum ada saklar di BusinessConfig): pelacakan kadaluarsa & batch obat. */
    const val EXPIRY = "feature_expiry"
    /** Piutang proyek (Toko Bangunan). Saklar sementara: [BusinessConfig.enableKasbon]. */
    const val PROJECT_CREDIT = "feature_project_credit"
    const val ORDER_TYPES = "feature_order_types"

    val all: List<FeatureDef> = listOf(
        // ---- Lapis 1 — Inti, selalu nyala ----
        FeatureDef(FAST_SALE, "Jual Cepat", "Kasir satu layar: pilih barang, bayar, selesai.", 1, ""),
        FeatureDef(CASH_EXACT, "Tunai + Uang Pas", "Bayar tunai dan hitung kembalian otomatis.", 1, ""),
        FeatureDef(QRIS, "QRIS", "Tampilkan QRIS besar di layar kasir untuk dipindai pembeli.", 1, ""),
        FeatureDef(NON_CASH, "Transfer / E-Wallet / Debit", "Terima bayar non-tunai selain QRIS.", 1, ""),

        // ---- Lapis 2 — Profesi ----
        FeatureDef(POS_LIST, "List Padat", "Daftar produk rapat tanpa foto, cocok untuk barang banyak.", 2, "defaultPosView"),
        FeatureDef(POS_GRID, "Grid Foto", "Produk tampil sebagai kartu foto besar.", 2, "defaultPosView"),
        FeatureDef(CUSTOM_AMOUNT, "Nominal Bebas", "Jual dengan harga ketik manual tanpa produk tersimpan.", 2, "enableCustomAmount"),
        FeatureDef(NEGOTIATION, "Nego Harga", "Turunkan harga saat tawar-menawar di kasir.", 2, "enableDiscountVoucher"),
        FeatureDef(BARCODE_SCAN, "Scan Barcode", "Cari produk dengan memindai barcode.", 2, "enableBarcodePos"),
        FeatureDef(DECIMAL_QTY, "Qty Desimal", "Jumlah bisa pecahan, misal 0,5 kg atau 1,25 m.", 2, "enableDecimalQty"),
        FeatureDef(UNITS, "Satuan", "Satuan produk: pcs, kg, m, sak, dus, dan lainnya.", 2, "enableUnits"),
        FeatureDef(WHOLESALE, "Harga Grosir", "Harga beda untuk pembelian jumlah besar.", 2, "enableWholesalePrice"),
        FeatureDef(LOW_STOCK_ALERT, "Stok Menipis", "Peringatan saat stok produk hampir habis.", 2, "showHomeLowStock"),
        FeatureDef(AI_IMPORT, "Import Nota AI", "Foto nota belanja, barang masuk otomatis ke stok.", 2, "enableAiImport"),
        FeatureDef(BUNDLES, "Bundling / Paket", "Jual beberapa produk sebagai satu paket hemat.", 2, "enableBundles"),
        FeatureDef(KASBON, "Kasbon", "Catat utang pelanggan dan pembayarannya.", 2, "enableKasbon"),
        FeatureDef(QUEUE_NUMBER, "Nomor Antrean", "Pelanggan ambil nomor antrean setelah pesan.", 2, "enableQueueNumber"),
        FeatureDef(TABLES, "Meja Visual", "Pilih meja di denah saat melayani pelanggan dine-in.", 2, "enableTables"),
        FeatureDef(OPEN_BILL, "Open Bill", "Tagihan pelanggan bisa ditambah pesanannya sebelum dibayar.", 2, "enableOpenBill"),
        FeatureDef(KITCHEN_TICKET, "Tiket Dapur", "Pesanan terkirim otomatis ke dapur sebagai tiket.", 2, "enableKitchenTicket"),
        FeatureDef(PROCESS_BOARD, "Board Proses", "Papan status pesanan: baru masuk, diproses, siap.", 2, "enableProcessBoard"),
        FeatureDef(PICKUP_REMINDER, "Pengingat Ambil", "Ingatkan pelanggan saat pesanannya siap diambil.", 2, "enableProcessBoard"),
        FeatureDef(MEMBERS_POINTS, "Member / Poin", "Pelanggan member kumpulkan poin tiap belanja.", 2, "enableMembersPoints"),
        FeatureDef(VOUCHER, "Voucher / Diskon", "Potongan harga lewat voucher atau diskon manual.", 2, "enableDiscountVoucher"),
        FeatureDef(TAX, "Pajak", "Tambahkan pajak / service ke struk.", 2, "enableTax"),
        FeatureDef(SHIFT, "Shift Kasir", "Pergantian shift dengan hitung kas awal dan akhir.", 2, "enableShift"),
        FeatureDef(ORDER_TYPES, "Tipe Order", "Pilih jenis order: dine-in, bungkus, atau antar.", 2, "enableOrderTypes"),
        FeatureDef(EXPIRY, "Kadaluarsa & Batch", "Lacak tanggal kadaluarsa dan nomor batch obat.", 2, ""),
        FeatureDef(PROJECT_CREDIT, "Piutang Proyek", "Catat piutang per proyek / per pelanggan bangunan.", 2, "enableKasbon"),

        // ---- Lapis 3 — Lanjutan, disembunyikan dari pengaturan dasar ----
        FeatureDef(VOICE_CHANGE, "Suara Kembalian", "Suara membacakan jumlah kembalian.", 3, ""),
        FeatureDef(RECEIPT_WHATSAPP, "Struk via WhatsApp", "Kirim struk ke WhatsApp pelanggan.", 3, ""),
        FeatureDef(THERMAL_PRINTER, "Printer Thermal", "Cetak struk ke printer bluetooth / USB.", 3, ""),
        FeatureDef(MULTI_BRANCH, "Multi-Cabang", "Kelola lebih dari satu cabang dalam satu akun.", 3, "showHomeBranchPerf"),
        FeatureDef(WEB_ORDER, "Web Order", "Pelanggan pesan lewat halaman web / QR meja.", 3, ""),
        FeatureDef(ADVANCED_REPORTS, "Laporan Lanjutan", "Laporan laba, produk terlaris, dan per cabang.", 3, "")
    )

    fun byId(id: String): FeatureDef? = all.firstOrNull { it.id == id }

    fun forLayer(layer: Int): List<FeatureDef> = all.filter { it.layer == layer }

    /**
     * Apakah fitur [featureId] sedang NYALA untuk [config].
     *
     * - Lapis 1 selalu true.
     * - Fitur dengan [FeatureDef.configKey] membaca boolean yang sesuai di
     *   [BusinessConfig] (lihat catatan per fitur di [all]).
     * - Fitur tanpa saklar (configKey "") mengembalikan false sampai
     *   saklar/modulnya ditambahkan — termasuk [EXPIRY] (kadaluarsa/batch,
     *   baru di v3) dan fitur Lapis 3 [VOICE_CHANGE], [RECEIPT_WHATSAPP],
     *   [THERMAL_PRINTER], [WEB_ORDER], [ADVANCED_REPORTS].
     * - Id yang tidak dikenal mengembalikan false.
     *
     * Catatan pemetaan yang memakai proksi (bukan saklar khusus):
     * - [NEGOTIATION] memakai [BusinessConfig.enableDiscountVoucher].
     * - [PICKUP_REMINDER] memakai [BusinessConfig.enableProcessBoard].
     * - [PROJECT_CREDIT] memakai [BusinessConfig.enableKasbon].
     * - [MULTI_BRANCH] memakai [BusinessConfig.showHomeBranchPerf].
     * - [POS_LIST]/[POS_GRID] memakai [BusinessConfig.defaultPosView]
     *   (NYALA = tampilan tersebut yang sedang aktif sebagai default).
     */
    fun isEnabled(featureId: String, config: BusinessConfig): Boolean = when (featureId) {
        FAST_SALE, CASH_EXACT, QRIS, NON_CASH -> true
        POS_LIST -> config.defaultPosView == PosViewStyle.LIST.id
        POS_GRID -> config.defaultPosView == PosViewStyle.GRID.id
        CUSTOM_AMOUNT -> config.enableCustomAmount
        NEGOTIATION -> config.enableDiscountVoucher
        BARCODE_SCAN -> config.enableBarcodePos
        DECIMAL_QTY -> config.enableDecimalQty
        UNITS -> config.enableUnits
        WHOLESALE -> config.enableWholesalePrice
        LOW_STOCK_ALERT -> config.showHomeLowStock
        AI_IMPORT -> config.enableAiImport
        BUNDLES -> config.enableBundles
        KASBON -> config.enableKasbon
        QUEUE_NUMBER -> config.enableQueueNumber
        TABLES -> config.enableTables
        OPEN_BILL -> config.enableOpenBill
        KITCHEN_TICKET -> config.enableKitchenTicket
        PROCESS_BOARD -> config.enableProcessBoard
        PICKUP_REMINDER -> config.enableProcessBoard
        MEMBERS_POINTS -> config.enableMembersPoints
        VOUCHER -> config.enableDiscountVoucher
        TAX -> config.enableTax
        SHIFT -> config.enableShift
        ORDER_TYPES -> config.enableOrderTypes
        PROJECT_CREDIT -> config.enableKasbon
        MULTI_BRANCH -> config.showHomeBranchPerf
        // Belum ada saklar di BusinessConfig: EXPIRY, VOICE_CHANGE,
        // RECEIPT_WHATSAPP, THERMAL_PRINTER, WEB_ORDER, ADVANCED_REPORTS.
        else -> false
    }

    /** Semua fitur yang sedang NYALA untuk [config], sesuai urutan [all]. */
    fun enabledFeatures(config: BusinessConfig): List<FeatureDef> =
        all.filter { isEnabled(it.id, config) }
}
