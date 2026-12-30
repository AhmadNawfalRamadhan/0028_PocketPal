package com.example.pocketpal.view

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketpal.R
import com.example.pocketpal.modeldata.ConditionType
import com.example.pocketpal.modeldata.DataReward
import com.example.pocketpal.modeldata.RequestReward
import com.example.pocketpal.view.komponen.DialogForm
import com.example.pocketpal.view.komponen.DialogKonfirmasi
import com.example.pocketpal.view.komponen.HalamanDaftarAdmin
import com.example.pocketpal.view.komponen.KartuAdmin
import com.example.pocketpal.view.komponen.KolomForm
import com.example.pocketpal.view.komponen.PilihanMiring
import com.example.pocketpal.view.komponen.StateForm
import com.example.pocketpal.view.komponen.labelSyarat
import com.example.pocketpal.view.komponen.teksHadiah
import com.example.pocketpal.viewmodel.AdminRewardViewModel
import com.example.pocketpal.viewmodel.PenyediaViewModel

@Composable
fun HalamanAdminReward(
    onKembali: () -> Unit,
    viewModel: AdminRewardViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var form by remember { mutableStateOf<StateForm<DataReward>?>(null) }
    var hapus by remember { mutableStateOf<DataReward?>(null) }

    HalamanDaftarAdmin(
        judul = stringResource(R.string.judul_admin_reward),
        labelTambah = stringResource(R.string.tambah_reward),
        state = state,
        petunjukCari = stringResource(R.string.cari_reward),
        onKembali = onKembali,
        onKueri = viewModel::ubahKueri,
        onTambah = { form = StateForm(null) },
        onCoba = viewModel::muatUlang,
        onKonsumsiPesan = viewModel::konsumsiPesan,
        onKonsumsiInfo = viewModel::konsumsiInfo,
        kunci = { it.id }
    ) { r ->
        KartuAdmin(
            judul = r.name,
            chip = if (r.isActive) null else stringResource(R.string.status_nonaktif),
            baris = listOf(
                stringResource(
                    R.string.admin_syarat,
                    stringResource(labelSyarat(r.conditionType)),
                    r.conditionValue
                ),
                teksHadiah(r)
            ),
            aksi = listOf(
                stringResource(R.string.ubah) to { form = StateForm(r) },
                stringResource(if (r.isActive) R.string.nonaktifkan else R.string.aktifkan) to
                        { viewModel.aturAktif(r.id, !r.isActive) },
                stringResource(R.string.hapus) to { hapus = r }
            )
        )
    }

    form?.let { f ->
        DialogReward(
            awal = f.awal,
            onSimpan = { req ->
                viewModel.simpan(f.awal?.id, req)
                form = null
            },
            onBatal = { form = null }
        )
    }
    hapus?.let { r ->
        DialogKonfirmasi(
            judul = stringResource(R.string.judul_hapus_data),
            pesan = stringResource(R.string.pesan_hapus_data, r.name),
            onKonfirmasi = {
                viewModel.hapus(r.id)
                hapus = null
            },
            onBatal = { hapus = null }
        )
    }
}

@Composable
private fun DialogReward(
    awal: DataReward?,
    onSimpan: (RequestReward) -> Unit,
    onBatal: () -> Unit
) {
    var nama by rememberSaveable { mutableStateOf(awal?.name.orEmpty()) }
    var deskripsi by rememberSaveable { mutableStateOf(awal?.description.orEmpty()) }
    var jenis by rememberSaveable { mutableStateOf(awal?.conditionType ?: ConditionType.PET_LEVEL.code) }
    var nilai by rememberSaveable { mutableStateOf(awal?.conditionValue?.toString().orEmpty()) }
    var koin by rememberSaveable { mutableStateOf(awal?.rewardCoins?.toString().orEmpty()) }
    var idItem by rememberSaveable { mutableStateOf(awal?.rewardItemId?.toString().orEmpty()) }
    var jumlahItem by rememberSaveable { mutableStateOf(awal?.rewardItemQty?.toString().orEmpty()) }

    DialogForm(
        judul = stringResource(if (awal == null) R.string.tambah_reward else R.string.judul_admin_reward),
        onSimpan = {
            val itemId = idItem.trim().toIntOrNull()
            onSimpan(
                RequestReward(
                    name = nama.trim(),
                    description = deskripsi.trim(),
                    conditionType = jenis,
                    conditionValue = nilai.toIntOrNull() ?: 0,
                    rewardCoins = koin.toIntOrNull() ?: 0,
                    rewardItemId = itemId,
                    rewardItemQty = if (itemId == null) 0 else (jumlahItem.toIntOrNull() ?: 0)
                )
            )
        },
        onBatal = onBatal
    ) {
        KolomForm(nama, { nama = it }, stringResource(R.string.f_nama))
        KolomForm(deskripsi, { deskripsi = it }, stringResource(R.string.f_deskripsi))
        Text(stringResource(R.string.f_jenis_syarat))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ConditionType.entries.forEach { k ->
                PilihanMiring(
                    teks = stringResource(labelSyarat(k.code)),
                    terpilih = jenis == k.code,
                    onClick = { jenis = k.code }
                )
            }
        }
        KolomForm(nilai, { nilai = it }, stringResource(R.string.f_nilai_syarat), angka = true)
        KolomForm(koin, { koin = it }, stringResource(R.string.f_koin_hadiah), angka = true)
        KolomForm(idItem, { idItem = it }, stringResource(R.string.f_id_item_hadiah), angka = true)
        KolomForm(jumlahItem, { jumlahItem = it }, stringResource(R.string.f_jumlah_item_hadiah), angka = true)
    }
}