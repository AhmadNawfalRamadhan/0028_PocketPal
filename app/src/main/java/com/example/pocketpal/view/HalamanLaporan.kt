package com.example.pocketpal.view

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketpal.R
import com.example.pocketpal.view.komponen.DialogKonfirmasi
import com.example.pocketpal.view.komponen.KontenStatus
import com.example.pocketpal.view.komponen.PanelMiring
import com.example.pocketpal.view.komponen.PocketPalTopAppBar
import com.example.pocketpal.view.komponen.TampilanKosong
import com.example.pocketpal.view.komponen.TombolTeks
import com.example.pocketpal.view.komponen.formatWaktu
import com.example.pocketpal.viewmodel.LaporanViewModel
import com.example.pocketpal.viewmodel.PenyediaViewModel
import java.io.File
import java.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanLaporan(
    onKembali: () -> Unit,
    viewModel: LaporanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var dihapus by remember { mutableStateOf<File?>(null) }

    // Laporan baru disimpan dari halaman Jurnal, jadi muat ulang saat kembali
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.muat() }

    Scaffold(
        topBar = {
            PocketPalTopAppBar(
                judul = stringResource(R.string.judul_laporan),
                bisaKembali = true,
                onKembali = onKembali
            )
        }
    ) { padding ->
        KontenStatus(
            status = state.berkas,
            onCoba = viewModel::muat,
            kosong = {
                TampilanKosong(
                    modifier = Modifier.padding(padding),
                    pesan = stringResource(R.string.laporan_kosong)
                )
            }
        ) { daftar ->
            LazyColumn(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(daftar, key = { it.name }) { berkas ->
                    PanelMiring(Modifier.fillMaxWidth()) {
                        Text(berkas.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            stringResource(R.string.ukuran_kb, berkas.length() / 1024f) + " · " +
                                    formatWaktu(Instant.ofEpochMilli(berkas.lastModified()).toString()),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TombolTeks(stringResource(R.string.buka), { viewModel.buka(berkas) })
                            TombolTeks(stringResource(R.string.hapus), { dihapus = berkas })
                        }
                    }
                }
            }
        }
    }

    state.dibuka?.let { (nama, isi) ->
        AlertDialog(
            onDismissRequest = viewModel::tutup,
            title = { Text(nama, style = MaterialTheme.typography.titleSmall) },
            text = {
                Text(
                    isi,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                        .horizontalScroll(rememberScrollState())
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::tutup) { Text(stringResource(R.string.tutup)) }
            }
        )
    }
    dihapus?.let { berkas ->
        DialogKonfirmasi(
            judul = stringResource(R.string.judul_hapus_laporan),
            pesan = berkas.name,
            onKonfirmasi = {
                viewModel.hapus(berkas)
                dihapus = null
            },
            onBatal = { dihapus = null }
        )
    }
}