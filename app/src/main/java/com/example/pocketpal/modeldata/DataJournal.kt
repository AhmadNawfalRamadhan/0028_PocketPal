package com.example.pocketpal.modeldata

import kotlinx.serialization.Serializable

// Ubah catatan entri jurnal. Kirim "" untuk mengosongkan.
@Serializable
data class RequestNote(
    val note: String
)