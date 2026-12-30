package com.example.pocketpal.view.komponen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.pocketpal.R
import com.example.pocketpal.modeldata.DataInventoryItem
import com.example.pocketpal.modeldata.DataLevelUp
import com.example.pocketpal.suara.EfekSuaraDialog
import com.example.pocketpal.viewmodel.StatusUi
import com.example.pocketpal.viewmodel.ValidasiInput

@Composable
fun DialogPilihItem(
    judul: String,
    status: StatusUi<List<DataInventoryItem>>,
    kategori: Set<String>,
    bolehTanpaItem: Boolean,
    onPilih: (DataInventoryItem?) -> Unit,
    onKeToko: () -> Unit,
    onCoba: () -> Unit,
    onBatal: () -> Unit
) {
    val konteks = LocalContext.current
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(judul) },
        text = {
            EfekSuaraDialog()
            when (status) {
                StatusUi.Memuat -> CircularProgressIndicator()
                is StatusUi.Error -> Column {
                    Text(status.pesan, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = onCoba) { Text(stringResource(R.string.coba_lagi)) }
                }
                else -> {
                    val daftar = (status as? StatusUi.Sukses)?.data.orEmpty().filter { it.category in kategori }
                    if (daftar.isEmpty()) {
                        Text(stringResource(R.string.item_tak_ada))
                    } else {
                        LazyColumn(Modifier.heightIn(max = 320.dp)) {
                            items(daftar, key = { it.id }) { item ->
                                val efek = listOf(
                                    item.effectHunger to R.string.efek_kenyang,
                                    item.effectHappiness to R.string.efek_bahagia,
                                    item.effectCleanliness to R.string.efek_bersih,
                                    item.effectEnergy to R.string.efek_energi
                                ).filter { it.first != 0 }
                                    .joinToString(", ") { konteks.getString(it.second, it.first) }
                                Column(
                                    Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clickable { onPilih(item) }
                                        .padding(vertical = 8.dp)
                                ) {
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(item.name, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            stringResource(R.string.jumlah_item, item.quantity),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                    if (efek.isNotEmpty()) Text(efek, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (bolehTanpaItem) {
                TextButton(onClick = { onPilih(null) }) { Text(stringResource(R.string.tanpa_item)) }
            } else {
                TextButton(onClick = onKeToko) { Text(stringResource(R.string.ke_toko)) }
            }
        },
        dismissButton = { TextButton(onClick = onBatal) { Text(stringResource(R.string.batal)) } }
    )
}

@Composable
fun DialogDurasiTidur(onMulai: (Int) -> Unit, onBatal: () -> Unit) {
    var menit by rememberSaveable { mutableStateOf(60f) }
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(stringResource(R.string.judul_durasi_tidur)) },
        text = {
            EfekSuaraDialog()
            Column {
                Text(
                    text = stringResource(R.string.durasi_menit, menit.toInt()),
                    style = MaterialTheme.typography.titleLarge
                )
                // 15, 30, ... 240 = 16 titik -> 14 langkah di antara ujung-ujungnya
                Slider(value = menit, onValueChange = { menit = it }, valueRange = 15f..240f, steps = 14)
            }
        },
        confirmButton = {
            TextButton(onClick = { onMulai(menit.toInt()) }) { Text(stringResource(R.string.mulai)) }
        },
        dismissButton = { TextButton(onClick = onBatal) { Text(stringResource(R.string.batal)) } }
    )
}

@Composable
fun DialogUbahNama(namaAwal: String, onSimpan: (String) -> Unit, onBatal: () -> Unit) {
    var nama by rememberSaveable { mutableStateOf(namaAwal) }
    var sudahCoba by rememberSaveable { mutableStateOf(false) }

    fun simpan() {
        sudahCoba = true
        if (ValidasiInput.namaHewan(nama) == null) onSimpan(nama.trim())
    }

    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(stringResource(R.string.ubah_nama)) },
        text = {
            EfekSuaraDialog()
            KolomTeks(
                nilai = nama,
                onNilaiBerubah = { nama = it },
                label = stringResource(R.string.nama_hewan),
                error = if (sudahCoba) ValidasiInput.namaHewan(nama) else null,
                aksiIme = ImeAction.Done,
                onSelesai = ::simpan
            )
        },
        confirmButton = { TextButton(onClick = ::simpan) { Text(stringResource(R.string.simpan)) } },
        dismissButton = { TextButton(onClick = onBatal) { Text(stringResource(R.string.batal)) } }
    )
}

@Composable
fun DialogNaikLevel(naikLevel: DataLevelUp, onTutup: () -> Unit) {
    AlertDialog(
        onDismissRequest = onTutup,
        title = { Text(stringResource(R.string.judul_naik_level)) },
        text = {
            Text(
                stringResource(
                    R.string.pesan_naik_level,
                    naikLevel.oldLevel, naikLevel.newLevel, naikLevel.bonusCoins
                )
            )
        },
        confirmButton = { TextButton(onClick = onTutup) { Text(stringResource(R.string.ok)) } }
    )
}