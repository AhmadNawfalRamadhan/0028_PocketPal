package com.example.pocketpal.view.komponen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.pocketpal.R
import com.example.pocketpal.modeldata.DataPet
import com.example.pocketpal.modeldata.DataSpecies

@Composable
fun KartuHewan(hewan: DataPet, onClick: () -> Unit, modifier: Modifier = Modifier) {
    PanelMiring(modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Pets, contentDescription = null, modifier = Modifier.size(36.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = hewan.name,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.info_hewan, hewan.speciesName, hewan.level),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            ChipMiring(if (hewan.sleeping) stringResource(R.string.status_tidur) else hewan.mood)
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            StatKecil(Icons.Filled.Restaurant, hewan.hunger)
            StatKecil(Icons.Filled.SentimentSatisfied, hewan.happiness)
            StatKecil(Icons.Filled.CleaningServices, hewan.cleanliness)
            StatKecil(Icons.Filled.Bolt, hewan.energy)
        }
    }
}

@Composable
private fun StatKecil(ikon: ImageVector, nilai: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(ikon, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text("$nilai", style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun KartuSpesies(
    spesies: DataSpecies,
    terpilih: Boolean,
    onPilih: () -> Unit,
    modifier: Modifier = Modifier
) {
    PanelMiring(modifier.fillMaxWidth(), terpilih = terpilih, onClick = onPilih) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Pets, contentDescription = null, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(spesies.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = spesies.description,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.harga_koin, spesies.adoptPrice),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}