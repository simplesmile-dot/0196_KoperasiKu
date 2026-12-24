package com.example.koperasiku.model

import kotlinx.serialization.Serializable

@Serializable
data class AngsuranDto(
    val id: Int,
    val pinjaman_id: Int,
    val no_pinjaman: String? = null,
    val nama_anggota: String? = null,
    val angsuran_ke: Int,
    val jatuh_tempo: String,
    val jumlah_pokok: Double,
    val jumlah_bunga: Double,
    val total_tagihan: Double,
    val status: String,
    val metode: String? = null,
    val tanggal_bayar: String? = null,
    val bukti_path: String? = null,
    val catatan_verifikasi: String? = null,
    val diverifikasi_oleh: Int? = null
)

@Serializable
data class VerifikasiAngsuranRequest(
    val aksi: String,
    val catatan_verifikasi: String? = null
)