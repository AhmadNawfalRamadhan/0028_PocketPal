package com.example.pocketpal.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PageMeta(
    val page: Int,
    val limit: Int,
    val total: Int,
    @SerialName("total_pages") val totalPages: Int
)

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val message: String? = null,
    val meta: PageMeta? = null
)

@Serializable
data class ErrorField(
    val field: String? = null,
    val message: String? = null
)

@Serializable
data class ErrorResponse(
    val message: String? = null,
    val errors: List<ErrorField>? = null
)