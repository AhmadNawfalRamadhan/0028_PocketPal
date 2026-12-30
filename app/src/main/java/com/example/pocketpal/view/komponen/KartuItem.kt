package com.example.pocketpal.view.komponen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pocketpal.R
import com.example.pocketpal.modeldata.DataInventoryItem
import com.example.pocketpal.modeldata.DataItem

@Composable
fun teksEfek(kenyang: Int, bahagia: Int, bersih: Int, energi: Int): String {
    val bagian = buildList {
        if (kenyang != 0) add("${stringResource(R.string.label_kenyang)} ${tanda(kenyang)}")
        if (bahagia != 0) add("${stringResource(R.string.label_bahagia)} ${tanda(bahagia)}")
        if (bersih != 0) add("${stringResource(R.string.label_bersih)} ${tanda(bersih)}")
        if (energi != 0) add("${stringResource(R.string.label_energi)} ${tanda(energi)}")
    }
    return if (bagian.isEmpty()) "-" else bagian.joinToString("  ")
}

private fun tanda(n: Int): String = if (n > 0) "+$n" else "$n"

@Composable
fun KartuItem(
    item: DataItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(ikonKategori(item.category), contentDescription = null, modifier = Modifier.size(36.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    teksEfek(item.effectHunger, item.effectHappiness, item.effectCleanliness, item.effectEnergy),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(
                stringResource(R.string.harga_koin, item.price),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun KartuInventori(
    entri: DataInventoryItem,
    onBuang: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(ikonKategori(entri.category), contentDescription = null, modifier = Modifier.size(36.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(entri.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    teksEfek(entri.effectHunger, entri.effectHappiness, entri.effectCleanliness, entri.effectEnergy),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text("×${entri.quantity}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            IconButton(onClick = onBuang) {
                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.buang_item))
            }
        }
    }
}