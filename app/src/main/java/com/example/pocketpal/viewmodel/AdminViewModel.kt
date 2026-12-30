package com.example.pocketpal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketpal.modeldata.DataItem
import com.example.pocketpal.modeldata.DataReward
import com.example.pocketpal.modeldata.DataSpecies
import com.example.pocketpal.modeldata.DataUser
import com.example.pocketpal.modeldata.RequestItem
import com.example.pocketpal.modeldata.RequestReward
import com.example.pocketpal.modeldata.RequestSpecies
import com.example.pocketpal.modeldata.Role
import com.example.pocketpal.repositori.RepositoryAdmin
import com.example.pocketpal.repositori.RepositoryReward
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminUiState<T>(
    val kueri: String = "",
    val status: StatusUi<List<T>> = StatusUi.Memuat,
    val sedangAksi: Boolean = false,
    val pesan: String? = null,
    /** Teks hasil dari server (mis. mode hapus "dihapus" atau "nonaktif"). */
    val info: String? = null
)

/**
 * Dasar untuk layar daftar Admin: cari (debounce), muat ulang, dan aksi tulis.
 * Fungsi pengambil data dikirim lewat konstruktor agar aman dipanggil dari init.
 */
@OptIn(FlowPreview::class)
open class DaftarAdminViewModel<T>(
    private val ambil: suspend (String?) -> Result<List<T>>
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState<T>())
    val uiState: StateFlow<AdminUiState<T>> = _uiState.asStateFlow()

    private val pemicu = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            combine(
                _uiState.map { it.kueri }.distinctUntilChanged().debounce { if (it.isBlank()) 0L else 300L },
                pemicu
            ) { kueri, _ -> kueri }
                .collectLatest { muat(it) }
        }
    }

    private suspend fun muat(kueri: String) {
        if (_uiState.value.status is StatusUi.Error) _uiState.update { it.copy(status = StatusUi.Memuat) }
        ambil(kueri.trim().ifEmpty { null }).fold(
            onSuccess = { daftar ->
                _uiState.update {
                    it.copy(status = if (daftar.isEmpty()) StatusUi.Kosong else StatusUi.Sukses(daftar))
                }
            },
            onFailure = { e -> _uiState.update { it.copy(status = StatusUi.Error(e.message.orEmpty())) } }
        )
    }

    fun ubahKueri(kueri: String) = _uiState.update { it.copy(kueri = kueri) }

    fun muatUlang() = pemicu.update { it + 1 }

    fun konsumsiPesan() = _uiState.update { it.copy(pesan = null) }

    fun konsumsiInfo() = _uiState.update { it.copy(info = null) }

    /** Menjalankan aksi tulis, lalu memuat ulang daftar. Gagal: pesan server ditampilkan. */
    protected fun aksi(blok: suspend () -> Result<Any?>) {
        if (_uiState.value.sedangAksi) return
        _uiState.update { it.copy(sedangAksi = true) }
        viewModelScope.launch {
            blok().fold(
                onSuccess = { nilai ->
                    _uiState.update {
                        it.copy(sedangAksi = false, info = (nilai as? String)?.takeIf { s -> s.isNotBlank() })
                    }
                    muatUlang()
                },
                onFailure = { e -> _uiState.update { it.copy(sedangAksi = false, pesan = e.message) } }
            )
        }
    }
}

class AdminSpesiesViewModel(private val repositoryAdmin: RepositoryAdmin) :
    DaftarAdminViewModel<DataSpecies>({ repositoryAdmin.daftarSpesies(it) }) {

    fun simpan(id: Int?, req: RequestSpecies) = aksi {
        if (id == null) repositoryAdmin.buatSpesies(req) else repositoryAdmin.ubahSpesies(id, req)
    }

    fun hapus(id: Int) = aksi { repositoryAdmin.hapusSpesies(id) }
}

class AdminItemViewModel(private val repositoryAdmin: RepositoryAdmin) :
    DaftarAdminViewModel<DataItem>({ repositoryAdmin.daftarItem(it) }) {

    fun simpan(id: Int?, req: RequestItem) = aksi {
        if (id == null) repositoryAdmin.buatItem(req) else repositoryAdmin.ubahItem(id, req)
    }

    fun hapus(id: Int) = aksi { repositoryAdmin.hapusItem(id) }
}

class AdminRewardViewModel(private val repositoryReward: RepositoryReward) :
    DaftarAdminViewModel<DataReward>({ repositoryReward.daftar(null, it, true) }) {

    fun simpan(id: Int?, req: RequestReward) = aksi {
        if (id == null) repositoryReward.buat(req) else repositoryReward.ubah(id, req)
    }

    fun aturAktif(id: Int, aktif: Boolean) = aksi { repositoryReward.aturAktif(id, aktif) }

    fun hapus(id: Int) = aksi { repositoryReward.hapus(id) }
}

class AdminPenggunaViewModel(private val repositoryAdmin: RepositoryAdmin) :
    DaftarAdminViewModel<DataUser>({ repositoryAdmin.daftarPengguna(it) }) {

    fun ubahPeran(id: Int, peran: Role) = aksi { repositoryAdmin.ubahPeran(id, peran) }

    fun hapus(id: Int) = aksi { repositoryAdmin.hapusPengguna(id) }
}