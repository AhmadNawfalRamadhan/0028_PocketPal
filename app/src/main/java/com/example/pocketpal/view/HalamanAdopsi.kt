package com.example.pocketpal.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketpal.R
import com.example.pocketpal.view.komponen.KartuSpesies
import com.example.pocketpal.view.komponen.KolomCari
import com.example.pocketpal.view.komponen.KolomTeks
import com.example.pocketpal.view.komponen.KontenStatus
import com.example.pocketpal.view.komponen.PesanError
import com.example.pocketpal.view.komponen.PocketPalTopAppBar
import com.example.pocketpal.view.komponen.TampilanKosong
import com.example.pocketpal.view.komponen.TombolMiring
import com.example.pocketpal.viewmodel.AdopsiViewModel
import com.example.pocketpal.viewmodel.PenyediaViewModel
import com.example.pocketpal.viewmodel.ValidasiInput

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanAdopsi(
    onKembali: () -> Unit,
    onBerhasil: (Int) -> Unit,
    viewModel: AdopsiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.hewanBaruId) {
        state.hewanBaruId?.let {
            viewModel.konsumsiBerhasil()
            onBerhasil(it)
        }
    }

    Scaffold(
        topBar = {
            PocketPalTopAppBar(
                judul = stringResource(R.string.judul_adopsi),
                bisaKembali = true,
                onKembali = onKembali
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.info_adopsi_gratis),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            KolomCari(
                nilai = state.kueri,
                onNilaiBerubah = viewModel::ubahKueri,
                petunjuk = stringResource(R.string.cari_spesies)
            )

            Box(Modifier.weight(1f)) {
                KontenStatus(
                    status = state.spesies,
                    onCoba = viewModel::muatSpesies,
                    kosong = { TampilanKosong(pesan = stringResource(R.string.hewan_tak_ditemukan)) }
                ) { daftar ->
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(daftar, key = { it.id }) { spesies ->
                            KartuSpesies(
                                spesies = spesies,
                                terpilih = state.spesiesTerpilih == spesies.id,
                                onPilih = { viewModel.pilihSpesies(spesies.id) }
                            )
                        }
                    }
                }
            }

            if (state.kirim && state.spesiesTerpilih == null) {
                PesanError(stringResource(R.string.err_pilih_spesies))
            }
            KolomTeks(
                nilai = state.nama,
                onNilaiBerubah = viewModel::ubahNama,
                label = stringResource(R.string.nama_hewan),
                error = if (state.kirim) ValidasiInput.namaHewan(state.nama) else null,
                aksiIme = ImeAction.Done,
                onSelesai = viewModel::adopsi
            )
            state.error?.let { PesanError(it) }
            TombolMiring(
                teks = stringResource(R.string.tombol_adopsi),
                onClick = viewModel::adopsi,
                memuat = state.memuatKirim,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}