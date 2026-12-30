package com.example.pocketpal.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataSpecies(
    val id: Int,
    val name: String,
    val description: String = "",
    @SerialName("adopt_price") val adoptPrice: Int = 0,
    @SerialName("base_hunger") val baseHunger: Int = 80,
    @SerialName("base_happiness") val baseHappiness: Int = 80,
    @SerialName("base_cleanliness") val baseCleanliness: Int = 80,
    @SerialName("base_energy") val baseEnergy: Int = 80,
    @SerialName("image_url") val imageUrl: String? = null
)

@Serializable
data class DataPet(
    val id: Int,
    val name: String,
    @SerialName("species_id") val speciesId: Int,
    @SerialName("species_name") val speciesName: String,
    @SerialName("species_image_url") val speciesImageUrl: String? = null,
    val level: Int,
    val xp: Int,
    @SerialName("xp_needed") val xpNeeded: Int,
    val hunger: Int,
    val happiness: Int,
    val cleanliness: Int,
    val energy: Int,
    val mood: String,
    val sleeping: Boolean = false,
    @SerialName("sleep_until") val sleepUntil: String? = null,
    @SerialName("age_days") val ageDays: Int = 0,
    @SerialName("adopted_at") val adoptedAt: String,
    @SerialName("last_updated") val lastUpdated: String,
    @SerialName("coins_left") val coinsLeft: Int? = null
)

@Serializable
data class DataActivity(
    val id: Long,
    @SerialName("pet_id") val petId: Int,
    val type: String,
    @SerialName("item_id") val itemId: Int? = null,
    @SerialName("item_name") val itemName: String? = null,
    val note: String? = null,
    @SerialName("delta_hunger") val deltaHunger: Int,
    @SerialName("delta_happiness") val deltaHappiness: Int,
    @SerialName("delta_cleanliness") val deltaCleanliness: Int,
    @SerialName("delta_energy") val deltaEnergy: Int,
    @SerialName("xp_gained") val xpGained: Int,
    @SerialName("created_at") val createdAt: String
)

@Serializable
data class DataLevelUp(
    @SerialName("old_level") val oldLevel: Int,
    @SerialName("new_level") val newLevel: Int,
    @SerialName("bonus_coins") val bonusCoins: Int
)

@Serializable
data class DataActivityResult(
    val activity: DataActivity,
    val pet: DataPet,
    @SerialName("level_up") val levelUp: DataLevelUp? = null,
    val coins: Int
)

@Serializable
data class RequestAdopt(
    val name: String,
    @SerialName("species_id") val speciesId: Int
)

@Serializable
data class RequestUpdatePet(
    val name: String
)

@Serializable
data class RequestActivity(
    val type: String,
    @SerialName("item_id") val itemId: Int? = null,
    val minutes: Int? = null,
    val note: String? = null
)

enum class ActivityType(val code: String) {
    FEED("FEED"), CLEAN("CLEAN"), SLEEP("SLEEP"), PLAY("PLAY");

    /** Kategori item yang boleh dipakai. Item SPECIAL boleh untuk semua aktivitas ber-item. */
    val itemCategories: Set<String>
        get() = when (this) {
            FEED -> setOf("FOOD", "SPECIAL")
            CLEAN -> setOf("HYGIENE", "SPECIAL")
            PLAY -> setOf("TOY", "SPECIAL")
            SLEEP -> emptySet()
        }
}

enum class PetSort(val sort: String) {
    NEWEST("adopted_at"), NAME("name"), LEVEL("level")
}