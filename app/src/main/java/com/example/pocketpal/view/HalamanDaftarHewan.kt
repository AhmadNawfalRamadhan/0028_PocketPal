package com.example.pocketpal.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketpal.R
import com.example.pocketpal.modeldata.PetSort
import com.example.pocketpal.view.komponen.KartuHewan
import com.example.pocketpal.view.komponen.KolomCari
import com.example.pocketpal.view.komponen.KontenStatus
import com.example.pocketpal.view.komponen.PilihanMiring
import com.example.pocketpal.view.komponen.PocketPalTopAppBar
import com.example.pocketpal.view.komponen.TampilanKosong
import com.example.pocketpal.view.komponen.TombolMiring
import com.example.pocketpal.viewmodel.DaftarHewanViewModel
import com.example.pocketpal.viewmodel.PenyediaViewModel

private fun labelUrutan(u: PetSort): Int = when (u) {
    PetSort.NEWEST -> R.string.urut_terbaru
    PetSort.NAME -> R.string.urut_nama
    PetSort.LEVEL -> R.string.urut_level
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDaftarHewan(
    onAdopsi: () -> Unit,
    onBukaHewan: (Int) -> Unit,
    viewModel: DaftarHewanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Muat ulang tiap kembali ke layar ini (setelah adopsi, melepas, atau merawat)
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.muatUlang() }

    Scaffold(
        topBar = { PocketPalTopAppBar(stringResource(R.string.nav_hewan), bisaKembali = false) }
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
                petunjuk = stringResource(R.string.cari_hewan)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PetSort.entries.forEach { u ->
                    PilihanMiring(
                        teks = stringResource(labelUrutan(u)),
                        terpilih = state.urutan == u,
                        onClick = { viewModel.ubahUrutan(u) }
                    )
                }
            }
            TombolMiring(
                teks = stringResource(R.string.adopsi_hewan),
                onClick = onAdopsi,
                modifier = Modifier.fillMaxWidth()
            )
            KontenStatus(
                status = state.status,
                onCoba = viewModel::muatUlang,
                kosong = {
                    if (state.kueri.isBlank()) {
                        TampilanKosong(
                            pesan = stringResource(R.string.belum_punya_hewan),
                            labelAksi = stringResource(R.string.adopsi_hewan),
                            onAksi = onAdopsi
                        )
                    } else {
                        TampilanKosong(pesan = stringResource(R.string.hewan_tak_ditemukan))
                    }
                }
            ) { daftar ->
                LazyColumn(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(daftar, key = { it.id }) { hewan ->
                        KartuHewan(hewan = hewan, onClick = { onBukaHewan(hewan.id) })
                    }
                }
            }
        }
    }
}