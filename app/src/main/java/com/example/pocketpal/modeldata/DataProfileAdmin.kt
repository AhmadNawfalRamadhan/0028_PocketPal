package com.example.pocketpal.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RequestUpdateProfile(
    val username: String? = null,
    val email: String? = null
)

@Serializable
data class RequestChangePassword(
    @SerialName("old_password") val oldPassword: String,
    @SerialName("new_password") val newPassword: String
)

@Serializable
data class RequestRole(
    val role: String
)

@Serializable
data class RequestSpecies(
    val name: String? = null,
    val description: String? = null,
    @SerialName("adopt_price") val adoptPrice: Int? = null,
    @SerialName("base_hunger") val baseHunger: Int? = null,
    @SerialName("base_happiness") val baseHappiness: Int? = null,
    @SerialName("base_cleanliness") val baseCleanliness: Int? = null,
    @SerialName("base_energy") val baseEnergy: Int? = null,
    @SerialName("image_url") val imageUrl: String? = null
)