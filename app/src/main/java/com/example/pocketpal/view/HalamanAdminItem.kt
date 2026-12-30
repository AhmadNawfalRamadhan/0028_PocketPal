package com.example.pocketpal.view

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketpal.R
import com.example.pocketpal.modeldata.DataItem
import com.example.pocketpal.modeldata.ItemCategory
import com.example.pocketpal.modeldata.RequestItem
import com.example.pocketpal.view.komponen.DialogForm
import com.example.pocketpal.view.komponen.DialogKonfirmasi
import com.example.pocketpal.view.komponen.HalamanDaftarAdmin
import com.example.pocketpal.view.komponen.KartuAdmin
import com.example.pocketpal.view.komponen.KolomForm
import com.example.pocketpal.view.komponen.PilihanMiring
import com.example.pocketpal.view.komponen.StateForm
import com.example.pocketpal.view.komponen.labelKategori
import com.example.pocketpal.view.komponen.teksEfek
import com.example.pocketpal.viewmodel.AdminItemViewModel
import com.example.pocketpal.viewmodel.PenyediaViewModel

@Composable
fun HalamanAdminItem(
    onKembali: () -> Unit,
    viewModel: AdminItemViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var form by remember { mutableStateOf<StateForm<DataItem>?>(null) }
    var hapus by remember { mutableStateOf<DataItem?>(null) }

    HalamanDaftarAdmin(
        judul = stringResource(R.string.judul_admin_item),
        labelTambah = stringResource(R.string.tambah_item),
        state = state,
        petunjukCari = stringResource(R.string.cari_item),
        onKembali = onKembali,
        onKueri = viewModel::ubahKueri,
        onTambah = { form = StateForm(null) },
        onCoba = viewModel::muatUlang,
        onKonsumsiPesan = viewModel::konsumsiPesan,
        onKonsumsiInfo = viewModel::konsumsiInfo,
        kunci = { it.id }
    ) { item ->
        KartuAdmin(
            judul = item.name,
            chip = if (item.isActive) stringResource(labelKategori(item.category))
            else stringResource(R.string.status_nonaktif),
            baris = listOf(
                stringResource(R.string.harga_koin, item.price),
                teksEfek(
                    item.effectHunger, item.effectHappiness,
                    item.effectCleanliness, item.effectEnergy
                )
            ),
            aksi = listOf(
                stringResource(R.string.ubah) to { form = StateForm(item) },
                stringResource(R.string.hapus) to { hapus = item }
            )
        )
    }

    form?.let { f ->
        DialogItem(
            awal = f.awal,
            onSimpan = { req ->
                viewModel.simpan(f.awal?.id, req)
                form = null
            },
            onBatal = { form = null }
        )
    }
    hapus?.let { item ->
        DialogKonfirmasi(
            judul = stringResource(R.string.judul_hapus_data),
            pesan = stringResource(R.string.pesan_hapus_data, item.name),
            onKonfirmasi = {
                viewModel.hapus(item.id)
                hapus = null
            },
            onBatal = { hapus = null }
        )
    }
}

@Composable
private fun DialogItem(
    awal: DataItem?,
    onSimpan: (RequestItem) -> Unit,
    onBatal: () -> Unit
) {
    var nama by rememberSaveable { mutableStateOf(awal?.name.orEmpty()) }
    var kategori by rememberSaveable { mutableStateOf(awal?.category ?: ItemCategory.FOOD.code) }
    var harga by rememberSaveable { mutableStateOf(awal?.price?.toString().orEmpty()) }
    var deskripsi by rememberSaveable { mutableStateOf(awal?.description.orEmpty()) }
    var kenyang by rememberSaveable { mutableStateOf(awal?.effectHunger?.toString().orEmpty()) }
    var bahagia by rememberSaveable { mutableStateOf(awal?.effectHappiness?.toString().orEmpty()) }
    var bersih by rememberSaveable { mutableStateOf(awal?.effectCleanliness?.toString().orEmpty()) }
    var energi by rememberSaveable { mutableStateOf(awal?.effectEnergy?.toString().orEmpty()) }
    var url by rememberSaveable { mutableStateOf(awal?.imageUrl.orEmpty()) }
    var aktif by rememberSaveable { mutableStateOf(awal?.isActive ?: true) }

    DialogForm(
        judul = stringResource(if (awal == null) R.string.tambah_item else R.string.judul_admin_item),
        onSimpan = {
            onSimpan(
                RequestItem(
                    name = nama.trim().ifEmpty { null },
                    category = kategori,
                    price = harga.toIntOrNull(),
                    description = deskripsi.trim().ifEmpty { null },
                    effectHunger = kenyang.toIntOrNull(),
                    effectHappiness = bahagia.toIntOrNull(),
                    effectCleanliness = bersih.toIntOrNull(),
                    effectEnergy = energi.toIntOrNull(),
                    imageUrl = url.trim().ifEmpty { null },
                    isActive = aktif
                )
            )
        },
        onBatal = onBatal
    ) {
        KolomForm(nama, { nama = it }, stringResource(R.string.f_nama))
        Text(stringResource(R.string.f_kategori))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ItemCategory.entries.forEach { k ->
                PilihanMiring(
                    teks = stringResource(labelKategori(k.code)),
                    terpilih = kategori == k.code,
                    onClick = { kategori = k.code }
                )
            }
        }
        KolomForm(harga, { harga = it }, stringResource(R.string.f_harga), angka = true)
        KolomForm(deskripsi, { deskripsi = it }, stringResource(R.string.f_deskripsi))
        KolomForm(kenyang, { kenyang = it }, stringResource(R.string.label_kenyang), angka = true)
        KolomForm(bahagia, { bahagia = it }, stringResource(R.string.label_bahagia), angka = true)
        KolomForm(bersih, { bersih = it }, stringResource(R.string.label_bersih), angka = true)
        KolomForm(energi, { energi = it }, stringResource(R.string.label_energi), angka = true)
        KolomForm(url, { url = it }, stringResource(R.string.f_url_gambar))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.f_aktif))
            Switch(checked = aktif, onCheckedChange = { aktif = it })
        }
    }
}