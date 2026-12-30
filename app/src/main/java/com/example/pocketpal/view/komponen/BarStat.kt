package com.example.pocketpal.view.komponen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.pocketpal.R
import com.example.pocketpal.ui.theme.BentukMiring

@Composable
fun BarStat(
    label: String,
    nilai: Int,
    ikon: ImageVector,
    modifier: Modifier = Modifier
) {
    val skema = MaterialTheme.colorScheme
    val aman = nilai.coerceIn(0, 100)
    val deskripsi = stringResource(R.string.deskripsi_stat, label, aman)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = deskripsi },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .width(104.dp)
                .clip(BentukMiring(6.dp))
                .background(skema.primary)
                .padding(horizontal = 12.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(ikon, contentDescription = null, tint = skema.onPrimary, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = skema.onPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .height(16.dp)
                .clip(BentukMiring(6.dp))
                .background(skema.primary)
                .padding(2.dp)
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(aman / 100f)
                    .clip(BentukMiring(4.dp))
                    .background(skema.background)
            )
        }
        Spacer(Modifier.width(8.dp))

        Text(
            text = "$aman",
            style = MaterialTheme.typography.labelMedium,
            color = skema.onBackground,
            modifier = Modifier.width(32.dp),
            textAlign = TextAlign.End
        )
    }
}