package com.iyonzkasir.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.iyonzkasir.core.AppColors
import com.iyonzkasir.core.AppRd
import com.iyonzkasir.core.AppSp
import com.iyonzkasir.core.BusinessMode
import com.iyonzkasir.core.CleanCard
import com.iyonzkasir.core.SoftGradientBackground

/**
 * Onboarding V3 — 3 langkah ~60 detik, mode tamu/offline, TANPA email dulu.
 *
 * Langkah 1: pilih profesi (1 ketukan = pilih & lanjut).
 * Langkah 2: cara jualan + Nama Toko + Nomor WhatsApp (hanya 2 kolom itu).
 * Langkah 3: ringkasan + tombol besar "MULAI JUALAN".
 *
 * Layar ini TIDAK memanggil Firebase/Auth dan TIDAK menyimpan apa pun sendiri:
 * semua penyimpanan dilakukan pemanggil lewat [onFinished] (PrefRepository /
 * BusinessConfig yang sudah ada). State di sini murni Compose lokal.
 */
private data class OnboardingProfession(
    val id: String,
    val label: String,
    val emoji: String,
    val example: String,
    val mode: BusinessMode,
    val styles: List<Pair<String, String>>,
    val features: List<String>
)

private val ONBOARDING_PROFESSIONS = listOf(
    OnboardingProfession(
        id = "gerobakan", label = "Gerobakan", emoji = "🛒",
        example = "cth: Bakso keliling, es teh jumbo",
        mode = BusinessMode.CULINARY_CART,
        styles = listOf("bungkus" to "Bungkus Saja", "bungkus_antrean" to "Bungkus + Antrean"),
        features = listOf("Jualan bungkus cepat", "Nomor antrean otomatis", "Tanpa meja & open bill", "Struk via WhatsApp")
    ),
    OnboardingProfession(
        id = "sembako", label = "Sembako", emoji = "🏪",
        example = "cth: Warung kelontong, toko sembako",
        mode = BusinessMode.GROCERY,
        styles = listOf("eceran" to "Eceran Saja", "eceran_grosir" to "Eceran + Grosir", "eceran_kasbon" to "Eceran + Kasbon"),
        features = listOf("Scan barcode cepat", "List harga padat", "Grosir & kasbon", "Peringatan stok menipis")
    ),
    OnboardingProfession(
        id = "resto", label = "Resto / Kafe", emoji = "🍽️",
        example = "cth: Warteg, kafe, rumah makan",
        mode = BusinessMode.CULINARY_RESTO,
        styles = listOf("bungkus" to "Bungkus Saja", "dine_in" to "Makan di Tempat", "keduanya_qr" to "Keduanya + Pesan via QR"),
        features = listOf("Daftar meja & open bill", "Tiket dapur", "Pesan via QR / web", "Tipe order: bungkus / di tempat")
    ),
    OnboardingProfession(
        id = "retail", label = "Retail", emoji = "👕",
        example = "cth: Toko baju, toko kelontong modern",
        mode = BusinessMode.RETAIL,
        styles = listOf("langsung" to "Jual Langsung", "langsung_grosir" to "Jual + Grosir", "langsung_member" to "Jual + Member"),
        features = listOf("Stok & satuan barang", "Harga grosir & diskon", "Member & poin", "Scan barcode")
    ),
    OnboardingProfession(
        id = "laundry", label = "Laundry / Jasa", emoji = "🧺",
        example = "cth: Laundry kiloan, servis HP",
        mode = BusinessMode.SERVICE,
        styles = listOf("langsung" to "Jual Langsung", "langsung_proses" to "Jual + Status Proses", "langsung_kasbon" to "Jual + Kasbon"),
        features = listOf("Board status proses", "Qty desimal (kg)", "Bayar nanti / kasbon", "Struk via WhatsApp")
    ),
    OnboardingProfession(
        id = "apotek", label = "Apotek", emoji = "💊",
        example = "cth: Apotek, toko obat",
        mode = BusinessMode.PHARMACY,
        styles = listOf("langsung" to "Jual Langsung", "langsung_resep" to "Jual + Resep"),
        features = listOf("Jual langsung cepat", "Simpan catatan resep", "Stok obat & peringatan", "Struk via WhatsApp")
    ),
    OnboardingProfession(
        id = "bangunan", label = "Toko Bangunan", emoji = "🧱",
        example = "cth: Toko semen, cat, pipa",
        mode = BusinessMode.BUILDING,
        styles = listOf("langsung" to "Jual Langsung", "langsung_proyek" to "Jual + Proyek"),
        features = listOf("Jual langsung & proyek", "Harga grosir / nego", "Satuan: sak, dus, meter", "Kasbon proyek")
    ),
    OnboardingProfession(
        id = "custom", label = "Lainnya / Custom", emoji = "⚙️",
        example = "cth: Usaha lain — atur sendiri",
        mode = BusinessMode.CUSTOM,
        styles = listOf("langsung" to "Jual Langsung", "langsung_kasbon" to "Jual + Kasbon", "semua" to "Semua Fitur Aktif"),
        features = listOf("Semua fitur aktif", "Atur sendiri di Pengaturan", "Struk via WhatsApp", "Scan barcode")
    )
)

/** Dipakai MainActivity untuk memetakan professionId onboarding ke preset BusinessMode. */
fun onboardingProfessionToBusinessMode(professionId: String): BusinessMode =
    ONBOARDING_PROFESSIONS.firstOrNull { it.id == professionId }?.mode ?: BusinessMode.CUSTOM

fun onboardingProfessionLabel(professionId: String): String =
    ONBOARDING_PROFESSIONS.firstOrNull { it.id == professionId }?.label ?: "Custom"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingV3Screen(
    onFinished: (professionId: String, sellingStyle: String, storeName: String, waNumber: String) -> Unit,
    onOpenLegacySetup: () -> Unit = {}
) {
    var step by remember { mutableIntStateOf(1) }
    var professionId by remember { mutableStateOf<String?>(null) }
    var sellingStyle by remember { mutableStateOf<String?>(null) }
    var storeName by remember { mutableStateOf("") }
    var waNumber by remember { mutableStateOf("") }

    val profession = ONBOARDING_PROFESSIONS.firstOrNull { it.id == professionId }
    val styles = profession?.styles.orEmpty()
    // Begitu profesi dipilih, gaya jualan default = opsi pertama; pengguna bisa ganti di langkah 2.
    LaunchedEffect(professionId) { sellingStyle = styles.firstOrNull()?.first }

    Scaffold(
        containerColor = AppColors.canvas,
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = AppColors.card,
                        titleContentColor = AppColors.ink
                    ),
                    navigationIcon = {
                        if (step > 1) {
                            IconButton(onClick = { step -= 1 }) {
                                Icon(Icons.Default.ArrowBack, "Kembali")
                            }
                        }
                    },
                    title = {
                        Text("Langkah $step dari 3", fontWeight = FontWeight.Bold)
                    }
                )
                LinearProgressIndicator(
                    progress = step / 3f,
                    modifier = Modifier.fillMaxWidth(),
                    color = AppColors.brand,
                    trackColor = AppColors.cardAlt
                )
                HorizontalDivider(thickness = 1.dp, color = AppColors.border)
            }
        }
    ) { pad ->
        // Soft-gradient hanya di langkah 1 (pilih profesi); langkah 2-3 tetap canvas.
        // TopAppBar + progress bar "Langkah x dari 3" tetap.
        Box(Modifier.padding(pad).fillMaxSize()) {
            if (step == 1) {
                SoftGradientBackground { }
            } else {
                Box(Modifier.fillMaxSize().background(AppColors.canvas))
            }
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(AppSp.lg),
            verticalArrangement = Arrangement.spacedBy(AppSp.md)
        ) {
            when (step) {
                1 -> {
                    Text(
                        "Kamu jualan apa?",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = AppColors.ink
                    )
                    Text(
                        "60 detik, tanpa email dulu. Pilih satu — kasir langsung diatur sesuai usahamu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AppColors.inkMuted
                    )
                    ONBOARDING_PROFESSIONS.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(AppSp.md)) {
                            row.forEach { p ->
                                val isSel = professionId == p.id
                                CleanCard(
                                    modifier = Modifier.weight(1f),
                                    shape = AppRd.cardLg,
                                    containerColor = if (isSel) AppColors.brandSoft else AppColors.card,
                                    borderColor = if (isSel) AppColors.brand else AppColors.border,
                                    borderWidth = if (isSel) 1.5.dp else 1.dp,
                                    onClick = {
                                        professionId = p.id
                                        step = 2
                                    }
                                ) {
                                    Column(
                                        Modifier.padding(AppSp.md),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(p.emoji, style = MaterialTheme.typography.headlineMedium)
                                        Spacer(Modifier.height(AppSp.xs))
                                        Text(
                                            p.label,
                                            fontWeight = FontWeight.Bold,
                                            color = AppColors.ink,
                                            maxLines = 1
                                        )
                                        Text(
                                            p.example,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AppColors.inkMuted
                                        )
                                    }
                                }
                            }
                            if (row.size < 2) Spacer(Modifier.weight(1f))
                        }
                    }
                    TextButton(
                        onClick = onOpenLegacySetup,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Pakai pengisian lama (2 langkah)", color = AppColors.inkMuted)
                    }
                }

                2 -> {
                    Text(
                        "Cara jualanmu gimana?",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = AppColors.ink
                    )
                    Text(
                        "Profesi: ${profession?.label ?: "-"} — bisa diubah kapan saja nanti.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AppColors.inkMuted
                    )
                    styles.forEach { (id, label) ->
                        val isSel = sellingStyle == id
                        CleanCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppRd.cardLg,
                            containerColor = if (isSel) AppColors.brandSoft else AppColors.card,
                            borderColor = if (isSel) AppColors.brand else AppColors.border,
                            borderWidth = if (isSel) 1.5.dp else 1.dp,
                            onClick = { sellingStyle = id }
                        ) {
                            Row(
                                Modifier.padding(AppSp.lg),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(label, Modifier.weight(1f), fontWeight = FontWeight.Bold, color = AppColors.ink)
                                Icon(
                                    if (isSel) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    null,
                                    tint = if (isSel) AppColors.brand else AppColors.inkMuted
                                )
                            }
                        }
                    }

                    CleanCard(Modifier.fillMaxWidth(), shape = AppRd.cardLg) {
                        Column(
                            Modifier.padding(AppSp.lg),
                            verticalArrangement = Arrangement.spacedBy(AppSp.md)
                        ) {
                            OutlinedTextField(
                                value = storeName,
                                onValueChange = { storeName = it.take(40) },
                                label = { Text("Nama Toko *") },
                                placeholder = { Text("cth: Warung Berkah Jaya") },
                                singleLine = true,
                                shape = AppRd.card,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = waNumber,
                                onValueChange = { waNumber = it.filter { c -> c.isDigit() || c == '+' }.take(18) },
                                label = { Text("Nomor WhatsApp") },
                                placeholder = { Text("cth: 081234567890") },
                                supportingText = { Text("Dipakai untuk struk via WhatsApp") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                shape = AppRd.card,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Button(
                        onClick = { step = 3 },
                        enabled = storeName.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = AppRd.pill,
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.brand)
                    ) {
                        Text("Lihat Ringkasan", fontWeight = FontWeight.Bold)
                    }
                    if (storeName.isBlank()) {
                        Text(
                            "Isi Nama Toko dulu untuk lanjut.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AppColors.inkMuted
                        )
                    }
                }

                3 -> {
                    Text(
                        "Siap jualan?",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = AppColors.ink
                    )
                    CleanCard(Modifier.fillMaxWidth(), shape = AppRd.cardLg) {
                        Column(
                            Modifier.padding(AppSp.lg),
                            verticalArrangement = Arrangement.spacedBy(AppSp.sm)
                        ) {
                            SummaryLine("Profesi", profession?.label ?: "-")
                            SummaryLine(
                                "Cara jualan",
                                styles.firstOrNull { it.first == sellingStyle }?.second ?: "-"
                            )
                            SummaryLine("Nama toko", storeName.trim())
                            SummaryLine("WhatsApp", waNumber.trim().ifBlank { "-" })
                            HorizontalDivider(thickness = 1.dp, color = AppColors.border)
                            Text(
                                "FITUR YANG AKTIF",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.inkMuted
                            )
                            (profession?.features.orEmpty()).forEach { f ->
                                Text("✓ $f", style = MaterialTheme.typography.bodySmall, color = AppColors.ink)
                            }
                        }
                    }

                    // Satu-satunya tombol utama di langkah ini.
                    Button(
                        onClick = {
                            onFinished(
                                professionId.orEmpty(),
                                sellingStyle.orEmpty(),
                                storeName.trim(),
                                waNumber.trim()
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = AppRd.pill,
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.brand)
                    ) {
                        Text("MULAI JUALAN", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "Bisa diubah kapan saja di Pengaturan > Profesi dan Fitur. Data tidak hilang kalau ganti profesi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AppColors.inkMuted
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = AppColors.inkMuted)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = AppColors.ink)
    }
}
