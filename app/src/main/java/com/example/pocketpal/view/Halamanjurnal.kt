package com.example.pocketpal.view

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketpal.R
import com.example.pocketpal.modeldata.ActivityType
import com.example.pocketpal.modeldata.DataActivity
import com.example.pocketpal.view.komponen.DialogCatatan
import com.example.pocketpal.view.komponen.DialogKonfirmasi
import com.example.pocketpal.view.komponen.KartuJurnal
import com.example.pocketpal.view.komponen.KolomCari
import com.example.pocketpal.view.komponen.KontenStatus
import com.example.pocketpal.view.komponen.PilihanMiring
import com.example.pocketpal.view.komponen.PocketPalTopAppBar
import com.example.pocketpal.view.komponen.TampilanKosong
import com.example.pocketpal.view.komponen.TombolMiring
import com.example.pocketpal.view.komponen.labelAktivitas
import com.example.pocketpal.viewmodel.JurnalViewModel
import com.example.pocketpal.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanJurnal(
    onKembali: () -> Unit,
    viewModel: JurnalViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var diubah by remember { mutableStateOf<DataActivity?>(null) }
    var dihapus by remember { mutableStateOf<DataActivity?>(null) }

    val pesanLaporan = state.laporan?.let { stringResource(R.string.laporan_tersimpan, it) }
    LaunchedEffect(state.laporan) {
        if (pesanLaporan != null) {
            snackbar.showSnackbar(pesanLaporan)
            viewModel.konsumsiLaporan()
        }
    }
    LaunchedEffect(state.pesan) {
        state.pesan?.let {
            snackbar.showSnackbar(it)
            viewModel.konsumsiPesan()
        }
    }

    Scaffold(
        topBar = {
            PocketPalTopAppBar(
                judul = stringResource(R.string.judul_jurnal),
                bisaKembali = true,
                onKembali = onKembali
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KolomCari(
                nilai = state.kueri,
                onNilaiBerubah = viewModel::ubahKueri,
                petunjuk = stringResource(R.string.cari_jurnal)
            )
            FilterJenis(terpilih = state.jenis, onPilih = viewModel::ubahJenis)
            TombolMiring(
                teks = stringResource(R.string.simpan_laporan),
                onClick = viewModel::simpanLaporan,
                modifier = Modifier.fillMaxWidth(),
                memuat = state.sedangSimpan
            )
            KontenStatus(
                status = state.status,
                onCoba = viewModel::muatUlang,
                kosong = { TampilanKosong(pesan = stringResource(R.string.jurnal_kosong)) }
            ) { daftar ->
                LazyColumn(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(daftar, key = { it.id }) { aktivitas ->
                        KartuJurnal(
                            aktivitas = aktivitas,
                            onUbah = { diubah = aktivitas },
                            onHapus = { dihapus = aktivitas }
                        )
                    }
                    if (state.halaman < state.totalHalaman) {
                        item {
                            TombolMiring(
                                teks = stringResource(R.string.muat_lagi),
                                onClick = viewModel::muatLagi,
                                modifier = Modifier.fillMaxWidth(),
                                memuat = state.sedangMuatLagi
                            )
                        }
                    }
                }
            }
        }
    }

    diubah?.let { a ->
        DialogCatatan(
            awal = a.note.orEmpty(),
            onSimpan = { catatan ->
                viewModel.ubahCatatan(a.id, catatan)
                diubah = null
            },
            onBatal = { diubah = null }
        )
    }
    dihapus?.let { a ->
        DialogKonfirmasi(
            judul = stringResource(R.string.judul_hapus_aktivitas),
            pesan = stringResource(R.string.pesan_hapus_aktivitas),
            onKonfirmasi = {
                viewModel.hapus(a.id)
                dihapus = null
            },
            onBatal = { dihapus = null }
        )
    }
}

@Composable
private fun FilterJenis(terpilih: String?, onPilih: (String?) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PilihanMiring(
            teks = stringResource(R.string.kategori_semua),
            terpilih = terpilih == null,
            onClick = { onPilih(null) }
        )
        ActivityType.entries.forEach { jenis ->
            PilihanMiring(
                teks = stringResource(labelAktivitas(jenis.code)),
                terpilih = terpilih == jenis.code,
                onClick = { onPilih(jenis.code) }
            )
        }
    }
}