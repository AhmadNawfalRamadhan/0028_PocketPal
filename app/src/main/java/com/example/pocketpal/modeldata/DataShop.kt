package com.example.pocketpal.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataItem(
    val id: Int,
    val name: String,
    val category: String,
    val price: Int,
    val description: String = "",
    @SerialName("effect_hunger") val effectHunger: Int = 0,
    @SerialName("effect_happiness") val effectHappiness: Int = 0,
    @SerialName("effect_cleanliness") val effectCleanliness: Int = 0,
    @SerialName("effect_energy") val effectEnergy: Int = 0,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("is_active") val isActive: Boolean = true
)

@Serializable
data class RequestPurchase(
    @SerialName("item_id") val itemId: Int,
    val quantity: Int
)

@Serializable
data class DataPurchaseResult(
    @SerialName("item_id") val itemId: Int,
    val name: String,
    @SerialName("quantity_bought") val quantityBought: Int,
    @SerialName("total_price") val totalPrice: Int,
    @SerialName("quantity_in_inventory") val quantityInInventory: Int,
    @SerialName("coins_left") val coinsLeft: Int
)

// Semua field opsional: yang null tidak dikirim (ubah sebagian). Kosongkan gambar dengan imageUrl = "".
@Serializable
data class RequestItem(
    val name: String? = null,
    val category: String? = null,
    val price: Int? = null,
    val description: String? = null,
    @SerialName("effect_hunger") val effectHunger: Int? = null,
    @SerialName("effect_happiness") val effectHappiness: Int? = null,
    @SerialName("effect_cleanliness") val effectCleanliness: Int? = null,
    @SerialName("effect_energy") val effectEnergy: Int? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("is_active") val isActive: Boolean? = null
)

// Buang sebagian (hanya boleh lebih kecil). 0 menghapus entri.
@Serializable
data class RequestUpdateQuantity(
    val quantity: Int
)

// Hasil hapus item atau reward: "dihapus" atau "nonaktif"
@Serializable
data class DataDeleteMode(
    val mode: String
)

enum class ItemCategory(val code: String) {
    FOOD("FOOD"), TOY("TOY"), HYGIENE("HYGIENE"), SPECIAL("SPECIAL")
}