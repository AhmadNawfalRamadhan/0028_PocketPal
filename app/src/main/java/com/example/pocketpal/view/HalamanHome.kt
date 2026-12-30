package com.example.pocketpal.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.example.pocketpal.view.komponen.BannerMiring
import com.example.pocketpal.view.komponen.ChipMiring
import com.example.pocketpal.view.komponen.KartuHewan
import com.example.pocketpal.view.komponen.PocketPalTopAppBar
import com.example.pocketpal.view.komponen.TombolMiring
import com.example.pocketpal.viewmodel.HomeViewModel
import com.example.pocketpal.viewmodel.PenyediaViewModel
import com.example.pocketpal.viewmodel.StatusUi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanHome(
    onBukaHewan: (Int) -> Unit,
    onAdopsi: () -> Unit,
    onKeReward: () -> Unit,
    onKeToko: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.muat() }

    Scaffold(
        topBar = { PocketPalTopAppBar(stringResource(R.string.nav_home), bisaKembali = false) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            state.pengguna?.let { u ->
                BannerMiring(stringResource(R.string.sambutan_nama, u.username))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChipMiring(stringResource(R.string.saldo_koin, u.coins))
                    ChipMiring(stringResource(R.string.label_peran, u.role))
                }
            }

            when (val h = state.hewan) {
                StatusUi.Memuat -> CircularProgressIndicator()
                StatusUi.Kosong -> {
                    Text(stringResource(R.string.belum_punya_hewan), style = MaterialTheme.typography.bodyLarge)
                    TombolMiring(
                        teks = stringResource(R.string.adopsi_hewan),
                        onClick = onAdopsi,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                is StatusUi.Error -> Text(h.pesan, color = MaterialTheme.colorScheme.error)
                is StatusUi.Sukses -> {
                    Text(
                        stringResource(R.string.jumlah_hewan, h.data.size),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    // Hewan dengan stat terendah paling butuh perawatan
                    val prioritas = h.data.minByOrNull {
                        minOf(it.hunger, it.happiness, it.cleanliness, it.energy)
                    }
                    if (prioritas != null) {
                        Text(
                            stringResource(R.string.butuh_perhatian),
                            style = MaterialTheme.typography.titleMedium
                        )
                        KartuHewan(hewan = prioritas, onClick = { onBukaHewan(prioritas.id) })
                    }
                }
            }

            TombolMiring(
                teks = stringResource(R.string.lihat_reward),
                onClick = onKeReward,
                modifier = Modifier.fillMaxWidth()
            )
            TombolMiring(
                teks = stringResource(R.string.ke_toko),
                onClick = onKeToko,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}