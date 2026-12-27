package com.example.koperasiku.model

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null
)

@Serializable
data class PaginatedData<T>(
    val items: List<T> = emptyList(),
    val page: Int = 1,
    val perPage: Int = 20,
    val totalItems: Int = 0,
    val totalPages: Int = 1
)