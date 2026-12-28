package com.example.koperasiku.model

import kotlinx.serialization.Serializable

@Serializable
data class JenisSimpananDto(
    val id: Int,
    val kode: String,
    val nama: String,
    val nominal_default: Double? = null,
    val dapat_ditarik: Int,
    val keterangan: String? = null,
    val status: String
)

@Serializable
data class JenisSimpananRequest(
    val kode: String,
    val nama: String,
    val nominal_default: Double? = null,
    val dapat_ditarik: Int,
    val keterangan: String? = null,
    val status: String = "aktif"
)