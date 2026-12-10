package com.iyonzkasir.ui.manage

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.iyonzkasir.core.*
import com.iyonzkasir.data.local.ShiftEntity
import com.iyonzkasir.di.AppContainer
import kotlinx.coroutines.launch

/**
 * Layar laporan saat Tutup Shift.
 *
 * Data diambil dari database LOKAL saja (order & belanja hari/shift itu).
 * TIDAK memanggil Firebase di sini.
 *
 * Pengiriman ke owner: Share Intent 1 tap oleh pengguna (bukan bot WA
 * background). Teks ringkasan + CSV digabung dalam EXTRA_TEXT
 * (type text/plain) — tidak ada FileProvider di manifest, jadi CSV belum
 * dikirim sebagai lampiran file .csv terpisah; kalau lampiran file
 * dibutuhkan, tambahkan FileProvider di AndroidManifest.xml dulu.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftCloseReportScreen(app: AppContainer, shift: ShiftEntity, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var report by remember(shift.id) { mutableStateOf<DailyReport?>(null) }
    var lastSent by remember { mutableStateOf(0L) }
    var msg by remember { mutableStateOf<String?>(null) }

    // Backup .iyonz (pakai V2BackupHelper yang sudah ada, logikanya tidak diubah)
    var pendingUri by remember { mutableStateOf<Uri?>(null) }
    var pwd by remember { mutableStateOf("") }
    val saveLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri -> if (uri != null) { pendingUri = uri; pwd = "" } }

    LaunchedEffect(shift.id) {
        lastSent = app.prefRepo.get(K_LAST_REPORT_SENT, "0").toLongOrNull() ?: 0L
        val end = shift.closedAt.takeIf { it > 0L } ?: System.currentTimeMillis()
        val start = shift.openedAt
        // Pecah pembayaran per metode dari order PAID pada rentang shift.
        // CASH/QRIS/TRANSFER/KASBON dipetakan persis; E-Wallet & Debit
        // (non-tunai lain) digabung ke Transfer supaya total tetap cocok.
        val stats = runCatching { app.orderRepo.paymentStats(shift.outletId, start, end) }.getOrDefault(emptyList())
        var cash = 0L; var qris = 0L; var transfer = 0L; var kasbon = 0L
        stats.forEach { row ->
            when (row.paymentMethod.uppercase()) {
                "CASH" -> cash += row.totalSales
                "QRIS" -> qris += row.totalSales
                "TRANSFER" -> transfer += row.totalSales
                "KASBON" -> kasbon += row.totalSales
                else -> transfer += row.totalSales
            }
        }
        val top = runCatching { app.orderRepo.topProducts(shift.outletId, start, end, 5) }
            .getOrDefault(emptyList())
            .map { it.name to it.totalQty.toInt() }
        val expense = runCatching { app.expenseRepo.sumInRange(shift.outletId, start, end) }.getOrDefault(0L)
        report = DailyReport(
            date = end.formatDate(),
            storeName = shift.outletName.ifBlank { "Toko" },
            cashierName = shift.staffName.ifBlank { "Kasir" },
            txCount = shift.txCount,
            grossSales = shift.totalSales,
            cashTotal = cash,
            qrisTotal = qris,
            transferTotal = transfer,
            kasbonTotal = kasbon,
            expenseTotal = expense,
            topItems = top
        )
    }

    Scaffold(
        containerColor = AppColors.canvas,
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColors.card, titleContentColor = AppColors.ink),
                    title = { Text("Laporan Tutup Shift", fontWeight = FontWeight.Bold) },
                    navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
                )
                HorizontalDivider(thickness = 1.dp, color = AppColors.border)
            }
        }
    ) { pad ->
        Column(
            Modifier.padding(pad).fillMaxSize().background(AppColors.canvas)
                .verticalScroll(rememberScrollState()).padding(AppSp.lg),
            verticalArrangement = Arrangement.spacedBy(AppSp.md)
        ) {
            val r = report
            if (r == null) {
                Box(Modifier.fillMaxWidth().padding(AppSp.xl), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AppColors.brand)
                }
            } else {
                CleanCard(Modifier.fillMaxWidth(), shape = AppRd.cardLg) {
                    Column(Modifier.padding(AppSp.lg), verticalArrangement = Arrangement.spacedBy(AppSp.sm)) {
                        Text("${r.storeName} • ${r.date}", fontWeight = FontWeight.Bold, color = AppColors.ink)
                        Text("Kasir: ${r.cashierName}", style = MaterialTheme.typography.bodySmall, color = AppColors.inkMuted)
                        HorizontalDivider(thickness = 1.dp, color = AppColors.border)
                        ReportRow("Transaksi", "${r.txCount}x")
                        ReportRow("Omzet", r.grossSales.toRupiah())
                        ReportRow("Tunai", r.cashTotal.toRupiah())
                        ReportRow("QRIS", r.qrisTotal.toRupiah())
                        ReportRow("Transfer", r.transferTotal.toRupiah())
                        ReportRow("Kasbon", r.kasbonTotal.toRupiah())
                        if (r.expenseTotal > 0L) ReportRow("Belanja", r.expenseTotal.toRupiah())
                        if (r.topItems.isNotEmpty()) {
                            HorizontalDivider(thickness = 1.dp, color = AppColors.border)
                            Text("TERLARIS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = AppColors.inkMuted)
                            r.topItems.forEachIndexed { i, (name, qty) ->
                                ReportRow("${i + 1}. $name", "×$qty")
                            }
                        }
                    }
                }

                if (shouldRemindToSend(lastSent)) {
                    CleanCard(Modifier.fillMaxWidth(), shape = AppRd.cardLg, containerColor = AppColors.brandSoft, borderColor = AppColors.brand.copy(alpha = 0.35f)) {
                        Text(
                            "Sudah lewat 21.00 dan laporan hari ini belum dikirim. Kirim ke owner sebelum pulang.",
                            Modifier.padding(AppSp.md),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = AppColors.ink
                        )
                    }
                }

                Button(
                    onClick = {
                        val text = buildDailySummaryText(r) +
                            "\n\n--- CSV ---\n" + buildDailyReportCsv(r)
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Laporan Harian ${r.storeName} — ${r.date}")
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        runCatching { ctx.startActivity(Intent.createChooser(intent, "Kirim Laporan ke Owner")) }
                        scope.launch {
                            val now = System.currentTimeMillis()
                            app.prefRepo.set(K_LAST_REPORT_SENT, now.toString())
                            lastSent = now
                            msg = "Laporan dibuka di aplikasi berbagi — pilih WhatsApp owner untuk mengirim."
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppRd.card,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.brand)
                ) {
                    Icon(Icons.Default.Share, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(AppSp.sm))
                    Text("Kirim Laporan ke Owner", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { saveLauncher.launch(V2BackupHelper.defaultFileName()) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppRd.card,
                    border = androidx.compose.foundation.BorderStroke(1.dp, AppColors.border)
                ) {
                    Icon(Icons.Default.Backup, null, tint = AppColors.ink, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(AppSp.sm))
                    Text("Buat Backup .iyonz", color = AppColors.ink, fontWeight = FontWeight.Bold)
                }

                Text(
                    "Laporan dibuat dari data offline di HP ini. Tidak ada pengiriman otomatis — kamu yang menekan tombol kirim.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AppColors.inkMuted
                )
                msg?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = AppColors.brand, fontWeight = FontWeight.SemiBold) }
            }
        }
    }

    if (pendingUri != null) {
        AlertDialog(
            onDismissRequest = { pendingUri = null },
            containerColor = AppColors.card,
            title = { Text("Buat Password Backup", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    pwd, { pwd = it },
                    label = { Text("Password (min 6 karakter)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(enabled = pwd.length >= 6, onClick = {
                    val uri = pendingUri!!; pendingUri = null
                    scope.launch {
                        val res = ctx.contentResolver.openOutputStream(uri)
                            ?.use { V2BackupHelper.backup(ctx, pwd, it) }
                            ?: Result.failure(Exception("Gagal buka file"))
                        msg = if (res.isSuccess) "✅ Backup tersimpan!" else "❌ ${res.exceptionOrNull()?.message}"
                    }
                }) { Text("Lanjut", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { pendingUri = null }) { Text("Batal") } }
        )
    }
}

@Composable
private fun ReportRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), color = AppColors.ink)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = AppColors.ink)
    }
}
