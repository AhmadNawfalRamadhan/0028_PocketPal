package com.example.pocketpal.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketpal.R
import com.example.pocketpal.modeldata.DataInventoryItem
import com.example.pocketpal.view.komponen.DialogBuang
import com.example.pocketpal.view.komponen.FilterKategori
import com.example.pocketpal.view.komponen.KartuInventori
import com.example.pocketpal.view.komponen.KolomCari
import com.example.pocketpal.view.komponen.KontenStatus
import com.example.pocketpal.view.komponen.PocketPalTopAppBar
import com.example.pocketpal.view.komponen.TampilanKosong
import com.example.pocketpal.viewmodel.InventoriViewModel
import com.example.pocketpal.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanInventori(
    onKeToko: () -> Unit,
    viewModel: InventoriViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var akanDibuang by remember { mutableStateOf<DataInventoryItem?>(null) }

    // Muat ulang tiap kembali ke layar ini (setelah membeli, atau memakai item pada hewan)
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.muatUlang() }

    LaunchedEffect(state.pesanError) {
        state.pesanError?.let {
            snackbar.showSnackbar(it)
            viewModel.konsumsiError()
        }
    }

    Scaffold(
        topBar = { PocketPalTopAppBar(stringResource(R.string.nav_inventori), bisaKembali = false) },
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
                petunjuk = stringResource(R.string.cari_item)
            )
            FilterKategori(terpilih = state.kategori, onPilih = viewModel::ubahKategori)
            KontenStatus(
                status = state.status,
                onCoba = viewModel::muatUlang,
                kosong = {
                    if (state.kueri.isBlank() && state.kategori == null) {
                        TampilanKosong(
                            pesan = stringResource(R.string.inventori_kosong),
                            labelAksi = stringResource(R.string.ke_toko),
                            onAksi = onKeToko
                        )
                    } else {
                        TampilanKosong(pesan = stringResource(R.string.item_tak_ditemukan))
                    }
                }
            ) { daftar ->
                LazyColumn(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(daftar, key = { it.id }) { entri ->
                        KartuInventori(entri = entri, onBuang = { akanDibuang = entri })
                    }
                }
            }
        }
    }

    akanDibuang?.let { entri ->
        DialogBuang(
            entri = entri,
            onKonfirmasi = { jumlah ->
                viewModel.buang(entri, jumlah)
                akanDibuang = null
            },
            onBatal = { akanDibuang = null }
        )
    }
}