package com.example.pocketpal.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import com.example.pocketpal.view.komponen.ChipMiring
import com.example.pocketpal.view.komponen.FilterKategori
import com.example.pocketpal.view.komponen.KartuItem
import com.example.pocketpal.view.komponen.KolomCari
import com.example.pocketpal.view.komponen.KontenStatus
import com.example.pocketpal.view.komponen.PocketPalTopAppBar
import com.example.pocketpal.view.komponen.TampilanKosong
import com.example.pocketpal.viewmodel.PenyediaViewModel
import com.example.pocketpal.viewmodel.TokoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanToko(
    onBukaItem: (Int) -> Unit,
    viewModel: TokoViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Saldo koin berubah setelah membeli, jadi muat ulang tiap kembali ke layar ini
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.muatUlang() }

    Scaffold(
        topBar = { PocketPalTopAppBar(stringResource(R.string.nav_toko), bisaKembali = false) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            state.saldo?.let { ChipMiring(stringResource(R.string.saldo_koin, it)) }
            KolomCari(
                nilai = state.kueri,
                onNilaiBerubah = viewModel::ubahKueri,
                petunjuk = stringResource(R.string.cari_item)
            )
            FilterKategori(terpilih = state.kategori, onPilih = viewModel::ubahKategori)
            KontenStatus(
                status = state.status,
                onCoba = viewModel::muatUlang,
                kosong = { TampilanKosong(pesan = stringResource(R.string.item_tak_ditemukan)) }
            ) { daftar ->
                LazyColumn(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(daftar, key = { it.id }) { item ->
                        KartuItem(item = item, onClick = { onBukaItem(item.id) })
                    }
                }
            }
        }
    }
}