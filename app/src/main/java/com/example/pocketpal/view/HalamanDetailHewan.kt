package com.example.pocketpal.view

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketpal.R
import com.example.pocketpal.modeldata.ActivityType
import com.example.pocketpal.modeldata.DataActivity
import com.example.pocketpal.modeldata.DataPet
import com.example.pocketpal.view.komponen.BarStat
import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.pocketpal.view.komponen.BarXp
import com.example.pocketpal.view.komponen.ChipMiring
import com.example.pocketpal.view.komponen.DialogDurasiTidur
import com.example.pocketpal.view.komponen.DialogKonfirmasi
import com.example.pocketpal.view.komponen.DialogNaikLevel
import com.example.pocketpal.view.komponen.DialogPilihItem
import com.example.pocketpal.view.komponen.DialogUbahNama
import com.example.pocketpal.view.komponen.KontenStatus
import com.example.pocketpal.view.komponen.PocketPalTopAppBar
import com.example.pocketpal.view.komponen.TombolMiring
import com.example.pocketpal.view.komponen.VisualHewan
import com.example.pocketpal.viewmodel.DetailHewanViewModel
import com.example.pocketpal.viewmodel.PenyediaViewModel
import com.example.pocketpal.viewmodel.StatusUi
import kotlinx.coroutines.delay
import java.time.Instant

private enum class DialogDetail { PILIH_FEED, PILIH_CLEAN, PILIH_PLAY, TIDUR, UBAH_NAMA, LEPAS }

private fun ringkasanAktivitas(konteks: Context, a: DataActivity): String =
    konteks.getString(
        R.string.ringkasan_aktivitas,
        a.deltaHunger, a.deltaHappiness, a.deltaCleanliness, a.deltaEnergy, a.xpGained
    )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDetailHewan(
    onKembali: () -> Unit,
    onKeJurnal: (Int) -> Unit,
    onKeToko: () -> Unit,
    viewModel: DetailHewanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val konteks = LocalContext.current
    var dialog by rememberSaveable { mutableStateOf<DialogDetail?>(null) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.muat() }

    val hasil = state.hasilAksi
    LaunchedEffect(hasil) {
        if (hasil != null) {
            snackbar.showSnackbar(ringkasanAktivitas(konteks, hasil))
            viewModel.konsumsiHasil()
        }
    }
    LaunchedEffect(state.pesanError) {
        state.pesanError?.let {
            snackbar.showSnackbar(it)
            viewModel.konsumsiError()
        }
    }
    LaunchedEffect(state.dilepas) { if (state.dilepas) onKembali() }

    val hewan = (state.hewan as? StatusUi.Sukses)?.data

    fun bukaPilihItem(d: DialogDetail) {
        viewModel.muatInventori()
        dialog = d
    }

    Scaffold(
        topBar = {
            PocketPalTopAppBar(judul = hewan?.name.orEmpty(), bisaKembali = true, onKembali = onKembali)
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            KontenStatus(status = state.hewan, onCoba = viewModel::muat) { h ->
                IsiDetail(
                    hewan = h,
                    sedangAksi = state.sedangAksi,
                    onMakan = { bukaPilihItem(DialogDetail.PILIH_FEED) },
                    onBersih = { bukaPilihItem(DialogDetail.PILIH_CLEAN) },
                    onMain = { bukaPilihItem(DialogDetail.PILIH_PLAY) },
                    onTidur = { dialog = DialogDetail.TIDUR },
                    onJurnal = { onKeJurnal(h.id) },
                    onUbahNama = { dialog = DialogDetail.UBAH_NAMA },
                    onLepas = { dialog = DialogDetail.LEPAS },
                    onSelesaiTidur = viewModel::muat
                )
            }
        }
    }

    when (dialog) {
        DialogDetail.PILIH_FEED, DialogDetail.PILIH_CLEAN, DialogDetail.PILIH_PLAY -> {
            val jenis = when (dialog) {
                DialogDetail.PILIH_FEED -> ActivityType.FEED
                DialogDetail.PILIH_CLEAN -> ActivityType.CLEAN
                else -> ActivityType.PLAY
            }
            DialogPilihItem(
                judul = stringResource(
                    when (jenis) {
                        ActivityType.FEED -> R.string.judul_pilih_makanan
                        ActivityType.CLEAN -> R.string.judul_pilih_sabun
                        else -> R.string.judul_pilih_mainan
                    }
                ),
                status = state.inventori,
                kategori = jenis.itemCategories,
                bolehTanpaItem = jenis == ActivityType.PLAY,
                onPilih = { item ->
                    dialog = null
                    viewModel.lakukan(jenis, item?.itemId)
                },
                onKeToko = {
                    dialog = null
                    onKeToko()
                },
                onCoba = viewModel::muatInventori,
                onBatal = { dialog = null }
            )
        }
        DialogDetail.TIDUR -> DialogDurasiTidur(
            onMulai = { menit ->
                dialog = null
                viewModel.lakukan(ActivityType.SLEEP, menit = menit)
            },
            onBatal = { dialog = null }
        )
        DialogDetail.UBAH_NAMA -> DialogUbahNama(
            namaAwal = hewan?.name.orEmpty(),
            onSimpan = { nama ->
                dialog = null
                viewModel.ubahNama(nama)
            },
            onBatal = { dialog = null }
        )
        DialogDetail.LEPAS -> DialogKonfirmasi(
            judul = stringResource(R.string.judul_lepas),
            pesan = stringResource(R.string.pesan_lepas, hewan?.name.orEmpty()),
            onKonfirmasi = {
                dialog = null
                viewModel.lepas()
            },
            onBatal = { dialog = null }
        )
        null -> Unit
    }

    state.naikLevel?.let { DialogNaikLevel(it, onTutup = viewModel::tutupNaikLevel) }
}

@Composable
private fun IsiDetail(
    hewan: DataPet,
    sedangAksi: Boolean,
    onMakan: () -> Unit,
    onBersih: () -> Unit,
    onMain: () -> Unit,
    onTidur: () -> Unit,
    onJurnal: () -> Unit,
    onUbahNama: () -> Unit,
    onLepas: () -> Unit,
    onSelesaiTidur: () -> Unit
) {
    val bisaAksi = !hewan.sleeping && !sedangAksi

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            VisualHewan(
                spesies = hewan.speciesName,
                mood = hewan.mood,
                tidur = hewan.sleeping,
                ukuran = 180.dp
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChipMiring(hewan.speciesName)
            ChipMiring(if (hewan.sleeping) stringResource(R.string.status_tidur) else hewan.mood)
            Text(
                text = stringResource(R.string.usia_hari, hewan.ageDays),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (hewan.sleeping && hewan.sleepUntil != null) {
            SisaTidur(sleepUntil = hewan.sleepUntil, onSelesai = onSelesaiTidur)
        }

        BarXp(level = hewan.level, xp = hewan.xp, xpNeeded = hewan.xpNeeded)
        BarStat(stringResource(R.string.label_kenyang), hewan.hunger, Icons.Filled.Restaurant)
        BarStat(stringResource(R.string.label_bahagia), hewan.happiness, Icons.Filled.SentimentSatisfied)
        BarStat(stringResource(R.string.label_bersih), hewan.cleanliness, Icons.Filled.CleaningServices)
        BarStat(stringResource(R.string.label_energi), hewan.energy, Icons.Filled.Bolt)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TombolMiring(stringResource(R.string.aksi_makan), onMakan, Modifier.weight(1f), aktif = bisaAksi)
            TombolMiring(stringResource(R.string.aksi_bersih), onBersih, Modifier.weight(1f), aktif = bisaAksi)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TombolMiring(stringResource(R.string.aksi_tidur), onTidur, Modifier.weight(1f), aktif = bisaAksi)
            TombolMiring(stringResource(R.string.aksi_main), onMain, Modifier.weight(1f), aktif = bisaAksi)
        }
        TombolMiring(stringResource(R.string.buka_jurnal), onJurnal, Modifier.fillMaxWidth())

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onUbahNama) { Text(stringResource(R.string.ubah_nama)) }
            TextButton(onClick = onLepas) { Text(stringResource(R.string.lepas_hewan)) }
        }
    }
}

/** Hitung mundur sampai hewan bangun. Saat habis, data dimuat ulang agar energi terbarui. */
@Composable
private fun SisaTidur(sleepUntil: String, onSelesai: () -> Unit) {
    val akhirMs = remember(sleepUntil) {
        runCatching { Instant.parse(sleepUntil).toEpochMilli() }.getOrDefault(0L)
    }
    var sisaMs by remember(akhirMs) { mutableLongStateOf(akhirMs - System.currentTimeMillis()) }

    LaunchedEffect(akhirMs) {
        while (true) {
            sisaMs = akhirMs - System.currentTimeMillis()
            if (sisaMs <= 0L) {
                onSelesai()
                break
            }
            delay(1000)
        }
    }

    val detik = sisaMs.coerceAtLeast(0L) / 1000
    ChipMiring(
        stringResource(R.string.sisa_tidur, detik / 3600, (detik % 3600) / 60, detik % 60)
    )
}