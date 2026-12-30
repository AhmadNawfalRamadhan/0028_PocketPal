package com.example.pocketpal.view

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketpal.R
import com.example.pocketpal.modeldata.Role
import com.example.pocketpal.ui.theme.BentukMiring
import com.example.pocketpal.view.komponen.ChipMiring
import com.example.pocketpal.view.komponen.DialogGantiPassword
import com.example.pocketpal.view.komponen.DialogKonfirmasi
import com.example.pocketpal.view.komponen.DialogUbahProfil
import com.example.pocketpal.view.komponen.PocketPalTopAppBar
import com.example.pocketpal.view.komponen.TombolMiring
import com.example.pocketpal.viewmodel.PenyediaViewModel
import com.example.pocketpal.viewmodel.ProfilViewModel
import com.example.pocketpal.viewmodel.StatusUi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanProfil(
    onKeluar: () -> Unit,
    onKeReward: () -> Unit,
    onKeLaporan: () -> Unit,
    viewModel: ProfilViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var dialogProfil by remember { mutableStateOf(false) }
    var dialogPassword by remember { mutableStateOf(false) }
    var dialogHapusAkun by remember { mutableStateOf(false) }

    val pemilihFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.simpanFoto(uri)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.muat() }

    val pesanSukses = state.sukses?.let { stringResource(it) }
    val pesanGalat = state.galat?.let { stringResource(it) }
    LaunchedEffect(state.sukses) {
        if (pesanSukses != null) {
            snackbar.showSnackbar(pesanSukses)
            viewModel.konsumsiSukses()
        }
    }
    LaunchedEffect(state.galat) {
        if (pesanGalat != null) {
            snackbar.showSnackbar(pesanGalat)
            viewModel.konsumsiGalat()
        }
    }
    LaunchedEffect(state.pesan) {
        state.pesan?.let {
            snackbar.showSnackbar(it)
            viewModel.konsumsiPesan()
        }
    }
    // Akun terhapus atau password diganti: server mencabut sesi, jadi bersihkan sesi lokal
    LaunchedEffect(state.sesiBerakhir) { if (state.sesiBerakhir) onKeluar() }

    Scaffold(
        topBar = { PocketPalTopAppBar(stringResource(R.string.nav_profil), bisaKembali = false) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (val p = state.pengguna) {
                is StatusUi.Sukses -> {
                    val pengguna = p.data
                    val skema = MaterialTheme.colorScheme

                    Box(
                        Modifier
                            .size(112.dp)
                            .clip(BentukMiring(14.dp))
                            .background(skema.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        val foto = state.foto
                        if (foto != null) {
                            Image(
                                bitmap = foto,
                                contentDescription = stringResource(R.string.foto_profil),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                Icons.Filled.Person,
                                contentDescription = stringResource(R.string.foto_profil),
                                tint = skema.onPrimary,
                                modifier = Modifier.size(56.dp)
                            )
                        }
                    }
                    Text(pengguna.username, style = MaterialTheme.typography.headlineSmall)
                    Text(pengguna.email, style = MaterialTheme.typography.bodyLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChipMiring(stringResource(R.string.label_peran, pengguna.role))
                        ChipMiring(stringResource(R.string.saldo_koin, pengguna.coins))
                    }

                    TombolMiring(
                        teks = stringResource(R.string.pilih_foto),
                        onClick = {
                            pemilihFoto.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (state.foto != null) {
                        TombolMiring(
                            teks = stringResource(R.string.hapus_foto),
                            onClick = viewModel::hapusFoto,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    TombolMiring(
                        teks = stringResource(R.string.ubah_profil),
                        onClick = { dialogProfil = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                    TombolMiring(
                        teks = stringResource(R.string.ganti_password),
                        onClick = { dialogPassword = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                    TombolMiring(
                        teks = stringResource(R.string.lihat_reward),
                        onClick = onKeReward,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TombolMiring(
                        teks = stringResource(R.string.judul_laporan),
                        onClick = onKeLaporan,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TombolMiring(
                        teks = stringResource(R.string.keluar),
                        onClick = onKeluar,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TombolMiring(
                        teks = stringResource(R.string.hapus_akun),
                        onClick = { dialogHapusAkun = true },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (dialogProfil) {
                        DialogUbahProfil(
                            usernameAwal = pengguna.username,
                            emailAwal = pengguna.email,
                            onSimpan = { u, e ->
                                viewModel.ubahProfil(u, e)
                                dialogProfil = false
                            },
                            onBatal = { dialogProfil = false }
                        )
                    }
                    if (dialogPassword) {
                        DialogGantiPassword(
                            onSimpan = { lama, baru ->
                                viewModel.gantiPassword(lama, baru)
                                dialogPassword = false
                            },
                            onBatal = { dialogPassword = false }
                        )
                    }
                    if (dialogHapusAkun) {
                        DialogKonfirmasi(
                            judul = stringResource(R.string.judul_hapus_akun),
                            pesan = stringResource(R.string.pesan_hapus_akun),
                            onKonfirmasi = {
                                viewModel.hapusAkun()
                                dialogHapusAkun = false
                            },
                            onBatal = { dialogHapusAkun = false }
                        )
                    }
                    if (pengguna.role != Role.ADMIN.name) {
                        TombolMiring(
                            teks = stringResource(R.string.hapus_akun),
                            onClick = { dialogHapusAkun = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                is StatusUi.Error -> {
                    Text(p.pesan, color = MaterialTheme.colorScheme.error)
                    TombolMiring(stringResource(R.string.coba_lagi), viewModel::muat)
                }
                else -> CircularProgressIndicator()
            }
        }
    }
}