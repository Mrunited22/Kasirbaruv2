package com.iyonzkasir.core

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf

data class ActiveSessionUser(
    val id: String,
    val name: String,
    val jobTitle: String,
    val isOwner: Boolean,
    val outletId: String,
    val accesses: Set<AppAccess>
)

data class ActiveOutletContext(
    val id: String,
    val name: String
)

/**
 * Menyimpan sesi staff yang sedang aktif di perangkat,
 * serta menyimpan metadata ringan ke SharedPreferences agar aman
 * saat Android melakukan process death di background.
 */
object SessionManager {
    private const val PREFS = "iyonz_session_state"
    private const val KEY_BUSINESS_ID = "business_id"
    private const val KEY_DEVICE_OUTLET_ID = "device_outlet_id"
    private const val KEY_ACTIVE_STAFF_ID = "active_staff_id"
    private const val KEY_SELECTED_OUTLET_FILTER = "selected_outlet_filter"
    private const val KEY_ROLE = "role"
    private const val KEY_HIDE_HPP_FROM_ADMIN = "hide_hpp_from_admin"
    private const val KEY_ALLOW_ADMIN_FULL_BACKUP = "allow_admin_full_backup"

    // ═══ Peran (Role) — lihat Role / RolePolicy di Access.kt ═══
    // Akun karyawan dibuat OFFLINE oleh Owner di perangkat ini dengan
    // PIN 4 digit (tanpa email Firebase, tanpa akun cloud). Peran
    // menentukan batas lihat/ubah: Owner semua boleh; Admin hampir
    // semua kecuali hapus Owner; Kasir hanya POS + omzet hari ini
    // (tanpa HPP/untung, tanpa edit harga, tanpa hapus transaksi
    // lunas); Dapur hanya board proses (tanpa angka uang).
    private val _role = mutableStateOf(Role.OWNER)
    val roleState: State<Role> get() = _role
    val currentRole: Role get() = _role.value

    // Flag yang diatur Owner: sembunyikan HPP dari Admin, dan larang
    // Admin mengekspor backup penuh. Default: Admin boleh lihat HPP
    // dan boleh backup penuh (sesuai perilaku lama).
    private val _hideHppFromAdmin = mutableStateOf(false)
    val hideHppFromAdmin: Boolean get() = _hideHppFromAdmin.value
    private val _allowAdminFullBackup = mutableStateOf(true)
    val allowAdminFullBackup: Boolean get() = _allowAdminFullBackup.value

    private val _user = mutableStateOf<ActiveSessionUser?>(null)
    val userState: State<ActiveSessionUser?> get() = _user
    val currentUser: ActiveSessionUser? get() = _user.value

    private val _businessId = mutableStateOf("")
    val businessIdState: State<String> get() = _businessId
    val businessId: String get() = _businessId.value

    // Cabang tempat HP ini ditugaskan (kosong = HP Owner bebas lihat semua cabang)
    private val _deviceOutletId = mutableStateOf("")
    val deviceOutletIdState: State<String> get() = _deviceOutletId
    val deviceOutletId: String get() = _deviceOutletId.value

    // Filter cabang yang sedang dilihat Owner ("ALL" atau outletId tertentu)
    private val _viewingOutletId = mutableStateOf("ALL")
    val viewingOutletIdState: State<String> get() = _viewingOutletId
    val viewingOutletId: String get() = _viewingOutletId.value

    fun initFromPrefs(context: Context) {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        _businessId.value = sp.getString(KEY_BUSINESS_ID, "") ?: ""
        _deviceOutletId.value = sp.getString(KEY_DEVICE_OUTLET_ID, "") ?: ""
        _viewingOutletId.value = sp.getString(KEY_SELECTED_OUTLET_FILTER, "ALL") ?: "ALL"
        _role.value = Role.fromId(sp.getString(KEY_ROLE, Role.OWNER.id) ?: Role.OWNER.id)
        _hideHppFromAdmin.value = sp.getBoolean(KEY_HIDE_HPP_FROM_ADMIN, false)
        _allowAdminFullBackup.value = sp.getBoolean(KEY_ALLOW_ADMIN_FULL_BACKUP, true)
    }

    fun bindBusiness(context: Context, businessId: String, deviceOutletId: String = "") {
        _businessId.value = businessId
        _deviceOutletId.value = deviceOutletId
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_BUSINESS_ID, businessId)
            .putString(KEY_DEVICE_OUTLET_ID, deviceOutletId)
            .apply()
    }

    fun setViewingOutlet(context: Context, outletId: String) {
        _viewingOutletId.value = outletId
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_SELECTED_OUTLET_FILTER, outletId)
            .apply()
    }

    fun loginStaff(context: Context, user: ActiveSessionUser) {
        _user.value = user
        // Peran ditebak dari akun: Owner -> OWNER, sisanya dari jabatan.
        // Pemilik bisa mengoreksinya lewat setRole() bila perlu.
        val inferred = when {
            user.isOwner -> Role.OWNER
            user.jobTitle.contains("dapur", ignoreCase = true) -> Role.DAPUR
            user.jobTitle.contains("admin", ignoreCase = true) -> Role.ADMIN
            else -> Role.KASIR
        }
        _role.value = inferred
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_ACTIVE_STAFF_ID, user.id)
            .putString(KEY_ROLE, inferred.id)
            .apply()
    }

    fun getLastStaffId(context: Context): String {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_ACTIVE_STAFF_ID, "") ?: ""
    }

    fun logoutStaff(context: Context) {
        _user.value = null
        _role.value = Role.KASIR
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove(KEY_ACTIVE_STAFF_ID)
            .remove(KEY_ROLE)
            .apply()
    }

    fun clearAll(context: Context) {
        _user.value = null
        _role.value = Role.OWNER
        _hideHppFromAdmin.value = false
        _allowAdminFullBackup.value = true
        _businessId.value = ""
        _deviceOutletId.value = ""
        _viewingOutletId.value = "ALL"
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }

    fun isLoggedIn(): Boolean = _user.value != null
    fun isOwner(): Boolean = _user.value?.isOwner == true

    /** Ganti peran sesi aktif (dipakai Owner saat mengatur akun karyawan). */
    fun setRole(context: Context, role: Role) {
        _role.value = role
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_ROLE, role.id)
            .apply()
    }

    /** True hanya bila peran sesi aktif adalah OWNER. */
    fun requireOwner(): Boolean = _role.value == Role.OWNER && isOwner()

    /** Atur flag Owner: sembunyikan HPP dari Admin & izin backup penuh Admin. */
    fun setRolePolicyFlags(context: Context, hideHppFromAdmin: Boolean, allowAdminFullBackup: Boolean) {
        _hideHppFromAdmin.value = hideHppFromAdmin
        _allowAdminFullBackup.value = allowAdminFullBackup
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_HIDE_HPP_FROM_ADMIN, hideHppFromAdmin)
            .putBoolean(KEY_ALLOW_ADMIN_FULL_BACKUP, allowAdminFullBackup)
            .apply()
    }

    /** Kebijakan peran sesi aktif (termasuk flag Owner). */
    fun currentRolePolicy(): RolePolicy =
        RolePolicy(_role.value, hideHppFromAdmin = _hideHppFromAdmin.value, allowAdminFullBackup = _allowAdminFullBackup.value)

    /** Apakah pengguna saat ini boleh melihat HPP / untung bersih. */
    fun canSeeProfitNow(): Boolean {
        if (!isLoggedIn()) return false
        if (isOwner()) return true
        return currentRolePolicy().canSeeProfit() && can(AppAccess.VIEW_PROFIT_HPP)
    }

    fun can(access: AppAccess): Boolean {
        val u = _user.value ?: return false
        if (u.isOwner) return true
        return access in u.accesses
    }

    fun canAny(vararg accesses: AppAccess): Boolean = accesses.any { can(it) }

    /** Outlet aktif untuk transaksi baru (Kasir/Belanja). */
    fun activeTransactionOutletId(fallbackOutletId: String): String {
        val userOutlet = _user.value?.outletId.orEmpty()
        if (userOutlet.isNotBlank() && userOutlet != "ALL") return userOutlet
        if (_deviceOutletId.value.isNotBlank() && _deviceOutletId.value != "ALL") {
            return _deviceOutletId.value
        }
        val view = _viewingOutletId.value
        if (view.isNotBlank() && view != "ALL") return view
        return fallbackOutletId
    }
}
