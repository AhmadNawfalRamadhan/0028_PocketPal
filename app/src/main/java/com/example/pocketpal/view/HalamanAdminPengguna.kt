package com.example.pocketpal.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketpal.R
import com.example.pocketpal.modeldata.DataUser
import com.example.pocketpal.modeldata.Role
import com.example.pocketpal.view.komponen.DialogKonfirmasi
import com.example.pocketpal.view.komponen.HalamanDaftarAdmin
import com.example.pocketpal.view.komponen.KartuAdmin
import com.example.pocketpal.viewmodel.AdminPenggunaViewModel
import com.example.pocketpal.viewmodel.PenyediaViewModel

@Composable
fun HalamanAdminPengguna(
    onKembali: () -> Unit,
    viewModel: AdminPenggunaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var ubahPeran by remember { mutableStateOf<DataUser?>(null) }
    var hapus by remember { mutableStateOf<DataUser?>(null) }

    HalamanDaftarAdmin(
        judul = stringResource(R.string.judul_admin_pengguna),
        labelTambah = null,
        state = state,
        petunjukCari = stringResource(R.string.cari_pengguna),
        onKembali = onKembali,
        onKueri = viewModel::ubahKueri,
        onTambah = {},
        onCoba = viewModel::muatUlang,
        onKonsumsiPesan = viewModel::konsumsiPesan,
        onKonsumsiInfo = viewModel::konsumsiInfo,
        kunci = { it.id }
    ) { u ->
        KartuAdmin(
            judul = u.username,
            chip = u.role,
            baris = listOf(u.email, stringResource(R.string.saldo_koin, u.coins)),
            aksi = listOf(
                stringResource(if (u.role == Role.ADMIN.name) R.string.jadikan_user else R.string.jadikan_admin) to
                        { ubahPeran = u },
                stringResource(R.string.hapus) to { hapus = u }
            )
        )
    }

    ubahPeran?.let { u ->
        val target = if (u.role == Role.ADMIN.name) Role.USER else Role.ADMIN
        DialogKonfirmasi(
            judul = stringResource(R.string.judul_ubah_peran),
            pesan = stringResource(R.string.pesan_ubah_peran, u.username, target.name),
            onKonfirmasi = {
                viewModel.ubahPeran(u.id, target)
                ubahPeran = null
            },
            onBatal = { ubahPeran = null }
        )
    }
    hapus?.let { u ->
        DialogKonfirmasi(
            judul = stringResource(R.string.judul_hapus_data),
            pesan = stringResource(R.string.pesan_hapus_data, u.username),
            onKonfirmasi = {
                viewModel.hapus(u.id)
                hapus = null
            },
            onBatal = { hapus = null }
        )
    }
}