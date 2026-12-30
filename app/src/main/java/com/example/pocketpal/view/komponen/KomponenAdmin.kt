package com.example.pocketpal.view.komponen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pocketpal.R
import com.example.pocketpal.suara.EfekSuaraDialog
import com.example.pocketpal.viewmodel.AdminUiState

/** Pembungkus status dialog form: awal == null berarti tambah, selain itu ubah. */
data class StateForm<T>(val awal: T?)

@Composable
fun KolomForm(
    nilai: String,
    onUbah: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    angka: Boolean = false
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = onUbah,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (angka) KeyboardType.Number else KeyboardType.Text
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun DialogForm(
    judul: String,
    onSimpan: () -> Unit,
    onBatal: () -> Unit,
    konten: @Composable ColumnScope.() -> Unit
) {
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(judul) },
        text = {
            EfekSuaraDialog()
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                content = konten
            )
        },
        confirmButton = {
            TextButton(onClick = onSimpan) { Text(stringResource(R.string.simpan)) }
        },
        dismissButton = {
            TextButton(onClick = onBatal) { Text(stringResource(R.string.batal)) }
        }
    )
}

@Composable
fun KartuAdmin(
    judul: String,
    modifier: Modifier = Modifier,
    chip: String? = null,
    baris: List<String> = emptyList(),
    aksi: List<Pair<String, () -> Unit>> = emptyList()
) {
    PanelMiring(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(judul, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            if (chip != null) ChipMiring(chip)
        }
        baris.filter { it.isNotBlank() }.forEach {
            Text(it, style = MaterialTheme.typography.bodySmall)
        }
        if (aksi.isNotEmpty()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                aksi.forEach { (label, klik) -> TombolTeks(label, klik) }
            }
        }
    }
}

/** Kerangka layar daftar Admin: cari, tombol tambah, daftar, snackbar pesan dan info. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> HalamanDaftarAdmin(
    judul: String,
    labelTambah: String?,
    state: AdminUiState<T>,
    petunjukCari: String,
    onKembali: () -> Unit,
    onKueri: (String) -> Unit,
    onTambah: () -> Unit,
    onCoba: () -> Unit,
    onKonsumsiPesan: () -> Unit,
    onKonsumsiInfo: () -> Unit,
    kunci: (T) -> Any,
    konten: @Composable (T) -> Unit
) {
    val snackbar = remember { SnackbarHostState() }
    val teksInfo = state.info?.let { stringResource(R.string.info_mode, it) }

    LaunchedEffect(state.info) {
        if (teksInfo != null) {
            snackbar.showSnackbar(teksInfo)
            onKonsumsiInfo()
        }
    }
    LaunchedEffect(state.pesan) {
        state.pesan?.let {
            snackbar.showSnackbar(it)
            onKonsumsiPesan()
        }
    }

    Scaffold(
        topBar = { PocketPalTopAppBar(judul = judul, bisaKembali = true, onKembali = onKembali) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KolomCari(nilai = state.kueri, onNilaiBerubah = onKueri, petunjuk = petunjukCari)
            if (labelTambah != null) {
                TombolMiring(
                    teks = labelTambah,
                    onClick = onTambah,
                    modifier = Modifier.fillMaxWidth(),
                    memuat = state.sedangAksi
                )
            }
            KontenStatus(status = state.status, onCoba = onCoba) { daftar ->
                LazyColumn(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(daftar, key = kunci) { konten(it) }
                }
            }
        }
    }
}