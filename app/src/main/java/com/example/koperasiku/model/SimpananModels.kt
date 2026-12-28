package com.example.koperasiku.model

import kotlinx.serialization.Serializable

@Serializable
data class SimpananDto(
    val id: Int,
    val anggota_id: Int,
    val nama_anggota: String? = null,
    val no_anggota: String? = null,
    val jenis_simpanan_id: Int,
    val nama_jenis: String? = null,
    val kode_jenis: String? = null,
    val dicatat_oleh: Int? = null,
    val tipe: String,
    val jumlah: Double,
    val tanggal: String,
    val keterangan: String? = null,
    val bukti_path: String? = null
)

@Serializable
data class SaldoSimpananItem(
    val jenis_simpanan_id: Int,
    val kode: String,
    val nama: String,
    val dapat_ditarik: Int,
    val saldo: Double
)