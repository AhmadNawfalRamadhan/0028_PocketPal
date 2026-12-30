package com.example.pocketpal.view

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketpal.R
import com.example.pocketpal.modeldata.RewardStatus
import com.example.pocketpal.view.komponen.KartuReward
import com.example.pocketpal.view.komponen.KolomCari
import com.example.pocketpal.view.komponen.KontenStatus
import com.example.pocketpal.view.komponen.PilihanMiring
import com.example.pocketpal.view.komponen.PocketPalTopAppBar
import com.example.pocketpal.view.komponen.TampilanKosong
import com.example.pocketpal.view.komponen.labelStatusReward
import com.example.pocketpal.viewmodel.PenyediaViewModel
import com.example.pocketpal.viewmodel.RewardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanReward(
    onKembali: () -> Unit,
    viewModel: RewardViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    // Progres reward berubah setelah merawat hewan, jadi muat ulang tiap kembali ke layar ini
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.muatUlang() }

    val hasil = state.hasilKlaim
    val pesanKlaim = hasil?.let {
        val item = it.item
        if (item != null && item.quantityAdded > 0) {
            stringResource(
                R.string.klaim_berhasil_item,
                it.coinsGained,
                item.name ?: "item",
                item.quantityAdded
            )
        } else {
            stringResource(R.string.klaim_berhasil, it.coinsGained)
        }
    }
    LaunchedEffect(state.hasilKlaim) {
        if (pesanKlaim != null) {
            snackbar.showSnackbar(pesanKlaim)
            viewModel.konsumsiHasil()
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
                judul = stringResource(R.string.judul_reward),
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
                petunjuk = stringResource(R.string.cari_reward)
            )
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PilihanMiring(
                    teks = stringResource(R.string.kategori_semua),
                    terpilih = state.filter == null,
                    onClick = { viewModel.ubahFilter(null) }
                )
                RewardStatus.entries.forEach { s ->
                    PilihanMiring(
                        teks = stringResource(labelStatusReward(s.code)),
                        terpilih = state.filter == s.code,
                        onClick = { viewModel.ubahFilter(s.code) }
                    )
                }
            }
            KontenStatus(
                status = state.daftar,
                onCoba = viewModel::muatUlang,
                kosong = { TampilanKosong(pesan = stringResource(R.string.reward_kosong)) }
            ) { daftar ->
                LazyColumn(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(daftar, key = { it.id }) { reward ->
                        KartuReward(
                            reward = reward,
                            sedangKlaim = state.sedangKlaim == reward.id,
                            onKlaim = { viewModel.klaim(reward.id) }
                        )
                    }
                }
            }
        }
    }
}