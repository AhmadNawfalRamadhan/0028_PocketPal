package com.example.pocketpal.view.komponen

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pocketpal.R
import com.example.pocketpal.modeldata.DataActivity
import com.example.pocketpal.suara.EfekSuaraDialog

@StringRes
fun labelAktivitas(kode: String): Int = when (kode) {
    "FEED" -> R.string.aksi_makan
    "CLEAN" -> R.string.aksi_bersih
    "SLEEP" -> R.string.aksi_tidur
    "PLAY" -> R.string.aksi_main
    else -> R.string.kategori_semua
}

@Composable
fun KartuJurnal(
    aktivitas: DataActivity,
    onUbah: () -> Unit,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    PanelMiring(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ChipMiring(stringResource(labelAktivitas(aktivitas.type)))
            Spacer(Modifier.weight(1f))
            Text(formatWaktu(aktivitas.createdAt), style = MaterialTheme.typography.labelSmall)
        }
        aktivitas.itemName?.let {
            Text(
                it,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        aktivitas.note?.takeIf { it.isNotBlank() }?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium)
        }
        val efek = teksEfek(
            aktivitas.deltaHunger, aktivitas.deltaHappiness,
            aktivitas.deltaCleanliness, aktivitas.deltaEnergy
        )
        val xp = if (aktivitas.xpGained != 0) stringResource(R.string.xp_diperoleh, aktivitas.xpGained) else ""
        val ringkas = listOf(efek, xp).filter { it.isNotEmpty() }.joinToString(" · ")
        if (ringkas.isNotEmpty()) Text(ringkas, style = MaterialTheme.typography.bodySmall)

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TombolTeks(stringResource(R.string.ubah_catatan), onUbah)
            TombolTeks(stringResource(R.string.hapus), onHapus)
        }
    }
}

@Composable
fun DialogCatatan(awal: String, onSimpan: (String) -> Unit, onBatal: () -> Unit) {
    var teks by rememberSaveable { mutableStateOf(awal) }
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(stringResource(R.string.ubah_catatan)) },
        text = {
            EfekSuaraDialog()
            OutlinedTextField(
                value = teks,
                onValueChange = { teks = it.take(200) },
                label = { Text(stringResource(R.string.catatan)) },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = { onSimpan(teks.trim()) }) { Text(stringResource(R.string.simpan)) }
        },
        dismissButton = {
            TextButton(onClick = onBatal) { Text(stringResource(R.string.batal)) }
        }
    )
}