package com.example.pocketpal.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketpal.R
import com.example.pocketpal.modeldata.DataSpecies
import com.example.pocketpal.modeldata.RequestSpecies
import com.example.pocketpal.view.komponen.DialogForm
import com.example.pocketpal.view.komponen.DialogKonfirmasi
import com.example.pocketpal.view.komponen.HalamanDaftarAdmin
import com.example.pocketpal.view.komponen.KartuAdmin
import com.example.pocketpal.view.komponen.KolomForm
import com.example.pocketpal.view.komponen.StateForm
import com.example.pocketpal.viewmodel.AdminSpesiesViewModel
import com.example.pocketpal.viewmodel.PenyediaViewModel

@Composable
fun HalamanAdminSpesies(
    onKembali: () -> Unit,
    viewModel: AdminSpesiesViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var form by remember { mutableStateOf<StateForm<DataSpecies>?>(null) }
    var hapus by remember { mutableStateOf<DataSpecies?>(null) }

    HalamanDaftarAdmin(
        judul = stringResource(R.string.judul_admin_spesies),
        labelTambah = stringResource(R.string.tambah_spesies),
        state = state,
        petunjukCari = stringResource(R.string.cari_spesies),
        onKembali = onKembali,
        onKueri = viewModel::ubahKueri,
        onTambah = { form = StateForm(null) },
        onCoba = viewModel::muatUlang,
        onKonsumsiPesan = viewModel::konsumsiPesan,
        onKonsumsiInfo = viewModel::konsumsiInfo,
        kunci = { it.id }
    ) { s ->
        KartuAdmin(
            judul = s.name,
            chip = stringResource(R.string.harga_koin, s.adoptPrice),
            baris = listOf(s.description),
            aksi = listOf(
                stringResource(R.string.ubah) to { form = StateForm(s) },
                stringResource(R.string.hapus) to { hapus = s }
            )
        )
    }

    form?.let { f ->
        DialogSpesies(
            awal = f.awal,
            onSimpan = { req ->
                viewModel.simpan(f.awal?.id, req)
                form = null
            },
            onBatal = { form = null }
        )
    }
    hapus?.let { s ->
        DialogKonfirmasi(
            judul = stringResource(R.string.judul_hapus_data),
            pesan = stringResource(R.string.pesan_hapus_data, s.name),
            onKonfirmasi = {
                viewModel.hapus(s.id)
                hapus = null
            },
            onBatal = { hapus = null }
        )
    }
}

@Composable
private fun DialogSpesies(
    awal: DataSpecies?,
    onSimpan: (RequestSpecies) -> Unit,
    onBatal: () -> Unit
) {
    var nama by rememberSaveable { mutableStateOf(awal?.name.orEmpty()) }
    var deskripsi by rememberSaveable { mutableStateOf(awal?.description.orEmpty()) }
    var harga by rememberSaveable { mutableStateOf(awal?.adoptPrice?.toString().orEmpty()) }
    var kenyang by rememberSaveable { mutableStateOf(awal?.baseHunger?.toString().orEmpty()) }
    var bahagia by rememberSaveable { mutableStateOf(awal?.baseHappiness?.toString().orEmpty()) }
    var bersih by rememberSaveable { mutableStateOf(awal?.baseCleanliness?.toString().orEmpty()) }
    var energi by rememberSaveable { mutableStateOf(awal?.baseEnergy?.toString().orEmpty()) }
    var url by rememberSaveable { mutableStateOf(awal?.imageUrl.orEmpty()) }

    DialogForm(
        judul = stringResource(if (awal == null) R.string.tambah_spesies else R.string.judul_admin_spesies),
        onSimpan = {
            onSimpan(
                RequestSpecies(
                    name = nama.trim().ifEmpty { null },
                    description = deskripsi.trim().ifEmpty { null },
                    adoptPrice = harga.toIntOrNull(),
                    baseHunger = kenyang.toIntOrNull(),
                    baseHappiness = bahagia.toIntOrNull(),
                    baseCleanliness = bersih.toIntOrNull(),
                    baseEnergy = energi.toIntOrNull(),
                    imageUrl = url.trim().ifEmpty { null }
                )
            )
        },
        onBatal = onBatal
    ) {
        KolomForm(nama, { nama = it }, stringResource(R.string.f_nama))
        KolomForm(deskripsi, { deskripsi = it }, stringResource(R.string.f_deskripsi))
        KolomForm(harga, { harga = it }, stringResource(R.string.f_harga), angka = true)
        KolomForm(kenyang, { kenyang = it }, stringResource(R.string.label_kenyang), angka = true)
        KolomForm(bahagia, { bahagia = it }, stringResource(R.string.label_bahagia), angka = true)
        KolomForm(bersih, { bersih = it }, stringResource(R.string.label_bersih), angka = true)
        KolomForm(energi, { energi = it }, stringResource(R.string.label_energi), angka = true)
        KolomForm(url, { url = it }, stringResource(R.string.f_url_gambar))
    }
}