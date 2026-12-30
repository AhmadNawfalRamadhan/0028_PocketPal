package com.example.pocketpal.view.komponen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.pocketpal.R
import com.example.pocketpal.ui.theme.BentukMiring

@Composable
fun BarXp(level: Int, xp: Int, xpNeeded: Int, modifier: Modifier = Modifier) {
    val skema = MaterialTheme.colorScheme
    val fraksi = if (xpNeeded > 0) (xp.toFloat() / xpNeeded).coerceIn(0f, 1f) else 0f
    val deskripsi = stringResource(R.string.deskripsi_xp, level, xp, xpNeeded)

    Column(
        modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = deskripsi }
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChipMiring(stringResource(R.string.level_label, level))
            Text(
                text = stringResource(R.string.xp_label, xp, xpNeeded),
                style = MaterialTheme.typography.labelMedium,
                color = skema.onBackground
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(16.dp)
                .clip(BentukMiring(6.dp))
                .background(skema.primary)
                .padding(2.dp)
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraksi)
                    .clip(BentukMiring(4.dp))
                    .background(skema.background)
            )
        }
    }
}