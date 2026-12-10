package com.iyonzkasir.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.iyonzkasir.core.AppColors
import com.iyonzkasir.core.AppRd
import com.iyonzkasir.core.AppSp
import com.iyonzkasir.core.CleanCard
import com.iyonzkasir.core.LicenseManager
import com.iyonzkasir.core.LicensePackage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Layar aktivasi lisensi Kasirneew.
 *
 * - Pengguna menempel/mengetik kunci (format OFF-/ON-/PRO-...), lalu
 *   menekan "Aktivasi". Kunci divalidasi murni oleh [LicenseManager]
 *   (format + checksum HMAC-SHA256); bila lolos, [onActivated]
 *   dipanggil dengan paket yang terdeteksi — penyimpanan kunci ke
 *   PrefRepository menjadi tanggung jawab pemanggil.
 * - [onTrial] memulai Trial gratis 20 transaksi (tanpa kunci).
 * - Tombol beli hanya menampilkan teks "hubungi penjual via WA";
 *   tidak ada link / nomor nyata di sini (diisi penjual saat distribusi).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicenseScreen(
    onActivated: (LicensePackage) -> Unit,
    onTrial: () -> Unit,
    modifier: Modifier = Modifier,
    trialRemaining: Int = LicenseManager.TRIAL_MAX_TRANSACTIONS,
    onBack: (() -> Unit)? = null
) {
    var keyInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showBuyHint by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("d MMMM yyyy", Locale("id", "ID")) }

    // Paket yang terdeteksi dari kunci yang sedang diketik (live preview).
    val detected = remember(keyInput) {
        val trimmed = keyInput.trim()
        if (trimmed.length < 10) null
        else LicenseManager.parseKey(trimmed).getOrNull()
    }

    Scaffold(
        modifier = modifier,
        containerColor = AppColors.canvas,
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = AppColors.card,
                        titleContentColor = AppColors.ink
                    ),
                    title = { Text("Aktivasi Kasirneew", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        if (onBack != null) {
                            TextButton(onClick = onBack) { Text("Nanti", color = AppColors.inkMuted) }
                        }
                    }
                )
                HorizontalDivider(thickness = 1.dp, color = AppColors.border)
            }
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(AppSp.lg),
            verticalArrangement = Arrangement.spacedBy(AppSp.md)
        ) {
            Text(
                "Masukkan kunci lisensi untuk membuka semua fitur paketmu.",
                style = MaterialTheme.typography.bodyMedium,
                color = AppColors.inkMuted
            )

            OutlinedTextField(
                value = keyInput,
                onValueChange = { keyInput = it.uppercase(Locale.US); errorMsg = null },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Kunci lisensi") },
                placeholder = { Text("OFF-XXXX-XXXX-XXXXXX-XXXXXX") },
                singleLine = true,
                shape = AppRd.card,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    keyboardType = KeyboardType.Ascii
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AppColors.brand,
                    cursorColor = AppColors.brand
                )
            )

            // Paket terdeteksi (bila kunci yang diketik valid).
            detected?.let { parsed ->
                CleanCard(shape = AppRd.cardLg) {
                    Column(Modifier.padding(AppSp.lg), verticalArrangement = Arrangement.spacedBy(AppSp.xs)) {
                        Text(
                            "Paket terdeteksi: ${parsed.licensePackage.label}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.ink
                        )
                        Text(
                            "Berlaku sampai ${dateFormat.format(Date(parsed.expiresAtMillis))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AppColors.inkMuted
                        )
                        Text(
                            parsed.licensePackage.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = AppColors.inkMuted
                        )
                    }
                }
            }

            errorMsg?.let {
                Text(
                    it,
                    color = AppColors.danger,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }

            Button(
                onClick = {
                    val result = LicenseManager.parseKey(keyInput)
                    result.onSuccess { parsed -> onActivated(parsed.licensePackage) }
                        .onFailure { e -> errorMsg = e.message ?: "Kunci lisensi tidak valid." }
                },
                enabled = keyInput.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.brand),
                shape = AppRd.card
            ) {
                Text("Aktivasi", fontWeight = FontWeight.SemiBold)
            }

            OutlinedButton(
                onClick = onTrial,
                modifier = Modifier.fillMaxWidth(),
                shape = AppRd.card
            ) {
                Text(
                    "Coba Gratis 20 Transaksi" +
                        if (trialRemaining in 1 until LicenseManager.TRIAL_MAX_TRANSACTIONS) " (sisa $trialRemaining)" else "",
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.ink
                )
            }

            TextButton(
                onClick = { showBuyHint = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Beli / Upgrade — hubungi penjual via WA",
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.brand,
                    textAlign = TextAlign.Center
                )
            }

            if (showBuyHint) {
                CleanCard(shape = AppRd.cardLg) {
                    Column(Modifier.padding(AppSp.lg), verticalArrangement = Arrangement.spacedBy(AppSp.xs)) {
                        Text(
                            "Cara membeli kunci lisensi",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.ink
                        )
                        Text(
                            "Hubungi penjual Kasirneew via WhatsApp, sebutkan paket yang kamu mau " +
                                "(Offline / Online / Pro), lalu penjual akan mengirim kunci aktivasinya. " +
                                "Tempel kunci itu di kolom atas dan tekan Aktivasi.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AppColors.inkMuted
                        )
                    }
                }
            }

            Spacer(Modifier.height(AppSp.sm))
            Text(
                "Offline: semua fitur inti tanpa cloud. Online: + sinkronisasi cloud, web order & pantau owner. " +
                    "Pro: semua fitur, termasuk multi-cabang cloud.",
                style = MaterialTheme.typography.bodySmall,
                color = AppColors.inkMuted
            )
        }
    }
}
