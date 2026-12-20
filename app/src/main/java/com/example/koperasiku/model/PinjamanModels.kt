package com.example.koperasiku.model

import kotlinx.serialization.Serializable

@Serializable
data class PinjamanDto(
    val id: Int,
    val no_pinjaman: String,
    val anggota_id: Int,
    val nama_anggota: String? = null,
    val no_anggota: String? = null,
    val diproses_oleh: Int? = null,
    val jumlah_pinjaman: Double,
    val tenor_bulan: Int,
    val tujuan: String,
    val bunga_persen: Double? = null,
    val total_bunga: Double? = null,
    val total_tagihan: Double? = null,
    val sisa_tagihan: Double? = null,
    val status: String,
    val tanggal_pengajuan: String,
    val tanggal_persetujuan: String? = null,
    val catatan_pengurus: String? = null,
    val jadwal_angsuran: List<AngsuranDto> = emptyList()
)

@Serializable
data class CreatePinjamanRequest(
    val jumlah_pinjaman: Double,
    val tenor_bulan: Int,
    val tujuan: String
)

@Serializable
data class UpdatePinjamanRequest(
    val jumlah_pinjaman: Double,
    val tenor_bulan: Int,
    val tujuan: String
)

@Serializable
data class SetujuiPinjamanRequest(
    val bunga_persen: Double
)

@Serializable
data class TolakPinjamanRequest(
    val catatan_pengurus: String
)