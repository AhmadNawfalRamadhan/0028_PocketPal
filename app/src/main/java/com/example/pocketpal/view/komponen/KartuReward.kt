package com.example.pocketpal.view.komponen

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pocketpal.R
import com.example.pocketpal.modeldata.DataReward
import com.example.pocketpal.modeldata.RewardStatus

@StringRes
fun labelSyarat(tipe: String): Int = when (tipe) {
    "PET_LEVEL" -> R.string.cond_pet_level
    "ADOPT_COUNT" -> R.string.cond_adopt_count
    else -> R.string.cond_activity_count
}

@StringRes
fun labelStatusReward(status: String): Int = when (status) {
    "CLAIMABLE" -> R.string.status_claimable
    "CLAIMED" -> R.string.status_claimed
    else -> R.string.status_locked
}

@Composable
fun teksHadiah(reward: DataReward): String =
    if (reward.rewardItemId != null && reward.rewardItemQty > 0) {
        stringResource(
            R.string.hadiah_koin_item,
            reward.rewardCoins,
            reward.rewardItemName ?: "item",
            reward.rewardItemQty
        )
    } else {
        stringResource(R.string.hadiah_koin, reward.rewardCoins)
    }

@Composable
fun KartuReward(
    reward: DataReward,
    sedangKlaim: Boolean,
    onKlaim: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fraksi = if (reward.conditionValue > 0) reward.progress.toFloat() / reward.conditionValue else 0f
    PanelMiring(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                reward.name,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            ChipMiring(stringResource(labelStatusReward(reward.status)))
        }
        if (reward.description.isNotBlank()) {
            Text(reward.description, style = MaterialTheme.typography.bodySmall)
        }
        Text(
            stringResource(
                R.string.progres_syarat,
                stringResource(labelSyarat(reward.conditionType)),
                reward.progress,
                reward.conditionValue
            ),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
        )
        BarProgres(fraksi)
        Text(
            teksHadiah(reward),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp)
        )
        if (reward.status == RewardStatus.CLAIMABLE.code) {
            Spacer(Modifier.height(10.dp))
            TombolMiring(
                teks = stringResource(R.string.klaim),
                onClick = onKlaim,
                modifier = Modifier.fillMaxWidth(),
                memuat = sedangKlaim
            )
        }
    }
}