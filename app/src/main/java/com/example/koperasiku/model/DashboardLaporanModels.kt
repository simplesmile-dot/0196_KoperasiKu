package com.example.koperasiku.model

import kotlinx.serialization.Serializable

@Serializable
data class DashboardResponse(
    val role: String,
    val jumlah_anggota_aktif: Int? = null,
    val total_saldo_simpanan: Double? = null,
    val jumlah_pinjaman_berjalan: Int? = null,
    val jumlah_angsuran_menunggu_verifikasi: Int? = null,
    val jumlah_angsuran_terlambat: Int? = null,
    val pinjaman_aktif_sisa_tagihan: Double? = null,
    val angsuran_berikutnya_jatuh_tempo: String? = null,
    val angsuran_berikutnya_nominal: Double? = null
)

@Serializable
data class LaporanSimpananRow(
    val tanggal: String,
    val no_anggota: String? = null,
    val nama_anggota: String? = null,
    val jenis_simpanan: String,
    val tipe: String,
    val jumlah: Double,
    val keterangan: String? = null
)

@Serializable
data class LaporanPinjamanRow(
    val no_pinjaman: String,
    val no_anggota: String? = null,
    val nama_anggota: String? = null,
    val jumlah_pinjaman: Double,
    val tenor_bulan: Int,
    val bunga_persen: Double? = null,
    val total_tagihan: Double? = null,
    val sisa_tagihan: Double? = null,
    val status: String,
    val angsuran_ke: Int? = null,
    val jatuh_tempo: String? = null,
    val status_angsuran: String? = null
)