package com.example.pocketpal.modeldata

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataReward(
    val id: Int,
    val name: String,
    val description: String = "",
    @SerialName("condition_type") val conditionType: String,
    @SerialName("condition_value") val conditionValue: Int,
    val progress: Int,
    @SerialName("reward_coins") val rewardCoins: Int = 0,
    @SerialName("reward_item_id") val rewardItemId: Int? = null,
    @SerialName("reward_item_name") val rewardItemName: String? = null,
    @SerialName("reward_item_qty") val rewardItemQty: Int = 0,
    @SerialName("is_active") val isActive: Boolean = true,
    val status: String,
    @SerialName("claimed_at") val claimedAt: String? = null
)

@Serializable
data class DataRewardItem(
    @SerialName("item_id") val itemId: Int,
    val name: String? = null,
    @SerialName("quantity_added") val quantityAdded: Int,
    @SerialName("quantity_in_inventory") val quantityInInventory: Int
)

@Serializable
data class DataClaimResult(
    val reward: DataReward,
    @SerialName("coins_gained") val coinsGained: Int,
    val coins: Int,
    val item: DataRewardItem? = null
)

// Ubah penuh: seluruh field dikirim. rewardItemId ikut terkirim walau null (melepas item hadiah).
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class RequestReward(
    val name: String,
    val description: String,
    @SerialName("condition_type") val conditionType: String,
    @SerialName("condition_value") val conditionValue: Int,
    @SerialName("reward_coins") val rewardCoins: Int,
    @EncodeDefault @SerialName("reward_item_id") val rewardItemId: Int? = null,
    @SerialName("reward_item_qty") val rewardItemQty: Int
)

@Serializable
data class RequestSetRewardActive(
    @SerialName("is_active") val isActive: Boolean
)

enum class ConditionType(val code: String) {
    PET_LEVEL("PET_LEVEL"), ADOPT_COUNT("ADOPT_COUNT"), ACTIVITY_COUNT("ACTIVITY_COUNT")
}

enum class RewardStatus(val code: String) {
    LOCKED("LOCKED"), CLAIMABLE("CLAIMABLE"), CLAIMED("CLAIMED")
}