package com.example.pocketpal.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataInventoryItem(
    val id: Int,
    @SerialName("item_id") val itemId: Int,
    val quantity: Int,
    @SerialName("updated_at") val updatedAt: String,
    val name: String,
    val category: String,
    val description: String = "",
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("effect_hunger") val effectHunger: Int = 0,
    @SerialName("effect_happiness") val effectHappiness: Int = 0,
    @SerialName("effect_cleanliness") val effectCleanliness: Int = 0,
    @SerialName("effect_energy") val effectEnergy: Int = 0
)