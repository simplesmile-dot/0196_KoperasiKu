package com.example.koperasiku.ui1

sealed class AppRoute(val route: String) {
    data object Splash : AppRoute("splash")
    data object Login : AppRoute("login")
    data object Register : AppRoute("register")

    data object PengurusDashboard : AppRoute("pengurus_dashboard")
    data object AnggotaDashboard : AppRoute("anggota_dashboard")

    data object AnggotaList : AppRoute("anggota")
    data object AnggotaDetail : AppRoute("anggota/{id}") {
        fun createRoute(id: Int) = "anggota/$id"
    }
    data object AnggotaForm : AppRoute("anggota/form?id={id}") {
        fun createRoute(id: Int? = null) = if (id != null) "anggota/form?id=$id" else "anggota/form"
    }

    data object JenisSimpananList : AppRoute("jenis_simpanan")
    data object JenisSimpananForm : AppRoute("jenis_simpanan/form?id={id}") {
        fun createRoute(id: Int? = null) = if (id != null) "jenis_simpanan/form?id=$id" else "jenis_simpanan/form"
    }

    data object PengurusSimpanan : AppRoute("simpanan_pengurus")
    data object AnggotaSimpanan : AppRoute("simpanan_anggota")

    data object PinjamanList : AppRoute("pinjaman")
    data object PinjamanDetail : AppRoute("pinjaman/{id}") {
        fun createRoute(id: Int) = "pinjaman/$id"
    }
    data object AjukanPinjaman : AppRoute("pinjaman/ajukan?editId={editId}") {
        fun createRoute(editId: Int? = null) = if (editId != null) "pinjaman/ajukan?editId=$editId" else "pinjaman/ajukan"
    }
    data object ProsesPinjaman : AppRoute("pinjaman/{id}/proses") {
        fun createRoute(id: Int) = "pinjaman/$id/proses"
    }

    data object BayarAngsuran : AppRoute("angsuran/{id}/bayar") {
        fun createRoute(id: Int) = "angsuran/$id/bayar"
    }
    data object VerifikasiAngsuran : AppRoute("verifikasi_angsuran")

    data object Laporan : AppRoute("laporan")
    data object BerkasTersimpan : AppRoute("berkas_tersimpan")
    data object Profil : AppRoute("profil")
    data object LainnyaPengurus : AppRoute("lainnya_pengurus")
}