package com.example.pocketpal.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketpal.R
import com.example.pocketpal.view.komponen.ChipMiring
import com.example.pocketpal.view.komponen.KontenStatus
import com.example.pocketpal.view.komponen.PanelMiring
import com.example.pocketpal.view.komponen.PenghitungJumlah
import com.example.pocketpal.view.komponen.PesanError
import com.example.pocketpal.view.komponen.PocketPalTopAppBar
import com.example.pocketpal.view.komponen.TombolMiring
import com.example.pocketpal.view.komponen.ikonKategori
import com.example.pocketpal.view.komponen.labelKategori
import com.example.pocketpal.view.komponen.teksEfek
import com.example.pocketpal.viewmodel.DetailItemViewModel
import com.example.pocketpal.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDetailItem(
    onKembali: () -> Unit,
    onKeInventori: () -> Unit,
    viewModel: DetailItemViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    val pesanSukses = state.hasil?.let {
        stringResource(R.string.berhasil_beli, it.name, it.quantityBought, it.coinsLeft)
    }
    LaunchedEffect(state.hasil) {
        if (pesanSukses != null) {
            snackbar.showSnackbar(pesanSukses)
            viewModel.konsumsiHasil()
        }
    }
    LaunchedEffect(state.pesanError) {
        state.pesanError?.let {
            snackbar.showSnackbar(it)
            viewModel.konsumsiError()
        }
    }

    Scaffold(
        topBar = {
            PocketPalTopAppBar(
                judul = stringResource(R.string.judul_detail_item),
                bisaKembali = true,
                onKembali = onKembali
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            KontenStatus(status = state.item, onCoba = viewModel::muat) { item ->
                val total = item.price * state.jumlah
                val cukup = state.saldo?.let { total <= it } ?: true

                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    state.saldo?.let { ChipMiring(stringResource(R.string.saldo_koin, it)) }

                    PanelMiring(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                ikonKategori(item.category),
                                contentDescription = null,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    stringResource(labelKategori(item.category)),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            Text(
                                stringResource(R.string.harga_koin, item.price),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        if (item.description.isNotBlank()) {
                            Spacer(Modifier.padding(top = 10.dp))
                            Text(item.description, style = MaterialTheme.typography.bodyMedium)
                        }
                        val efek = teksEfek(
                            item.effectHunger, item.effectHappiness,
                            item.effectCleanliness, item.effectEnergy
                        )
                        if (efek.isNotEmpty()) {
                            Spacer(Modifier.padding(top = 8.dp))
                            Text(efek, style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    if (!item.isActive) {
                        PesanError(stringResource(R.string.item_nonaktif))
                    } else {
                        Text(stringResource(R.string.label_jumlah), style = MaterialTheme.typography.labelLarge)
                        PenghitungJumlah(
                            nilai = state.jumlah,
                            min = 1,
                            maks = DetailItemViewModel.MAKS_BELI,
                            onUbah = viewModel::ubahJumlah
                        )
                        Text(
                            stringResource(R.string.total_harga, total),
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (!cukup) PesanError(stringResource(R.string.koin_tidak_cukup))
                        TombolMiring(
                            teks = stringResource(R.string.beli),
                            onClick = viewModel::beli,
                            modifier = Modifier.fillMaxWidth(),
                            memuat = state.sedangBeli,
                            aktif = cukup
                        )
                    }

                    state.dimiliki?.let { jumlah ->
                        Text(
                            stringResource(R.string.dimiliki, jumlah),
                            style = MaterialTheme.typography.titleMedium
                        )
                        TombolMiring(
                            teks = stringResource(R.string.lihat_inventori),
                            onClick = onKeInventori,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}