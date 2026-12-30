package com.example.pocketpal.view.komponen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pocketpal.R
import com.example.pocketpal.modeldata.DataInventoryItem

@Composable
fun PenghitungJumlah(
    nilai: Int,
    min: Int,
    maks: Int,
    onUbah: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        IconButton(onClick = { onUbah(nilai - 1) }, enabled = nilai > min) {
            Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.kurangi))
        }
        Text("$nilai", style = MaterialTheme.typography.titleLarge)
        IconButton(onClick = { onUbah(nilai + 1) }, enabled = nilai < maks) {
            Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.tambah))
        }
    }
}

@Composable
fun DialogBuang(
    entri: DataInventoryItem,
    onKonfirmasi: (Int) -> Unit,
    onBatal: () -> Unit
) {
    var jumlah by rememberSaveable { mutableIntStateOf(1) }
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(stringResource(R.string.judul_buang)) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(stringResource(R.string.pesan_buang, entri.name, entri.quantity))
                PenghitungJumlah(
                    nilai = jumlah,
                    min = 1,
                    maks = entri.quantity,
                    onUbah = { jumlah = it.coerceIn(1, entri.quantity) }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onKonfirmasi(jumlah) }) { Text(stringResource(R.string.buang)) }
        },
        dismissButton = {
            TextButton(onClick = onBatal) { Text(stringResource(R.string.batal)) }
        }
    )
}