package com.example.pocketpal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketpal.modeldata.DataSpecies
import com.example.pocketpal.repositori.RepositoryHewan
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

data class AdopsiUiState(
    val kueri: String = "",
    val spesies: StatusUi<List<DataSpecies>> = StatusUi.Memuat,
    val spesiesTerpilih: Int? = null,
    val nama: String = "",
    val kirim: Boolean = false,
    val memuatKirim: Boolean = false,
    val error: String? = null,
    val hewanBaruId: Int? = null
)

@OptIn(FlowPreview::class)
class AdopsiViewModel(private val repositoryHewan: RepositoryHewan) : ViewModel() {

    private val _uiState = MutableStateFlow(AdopsiUiState())
    val uiState: StateFlow<AdopsiUiState> = _uiState.asStateFlow()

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
        if (_uiState.value.spesies is StatusUi.Error) _uiState.update { it.copy(spesies = StatusUi.Memuat) }
        repositoryHewan.daftarSpesies(kueri.trim().ifEmpty { null }).fold(
            onSuccess = { daftar ->
                _uiState.update {
                    it.copy(spesies = if (daftar.isEmpty()) StatusUi.Kosong else StatusUi.Sukses(daftar))
                }
            },
            onFailure = { e -> _uiState.update { it.copy(spesies = StatusUi.Error(e.message.orEmpty())) } }
        )
    }

    fun muatSpesies() = pemicu.update { it + 1 }

    fun ubahKueri(kueri: String) = _uiState.update { it.copy(kueri = kueri) }

    fun pilihSpesies(id: Int) = _uiState.update { it.copy(spesiesTerpilih = id) }

    fun ubahNama(nama: String) = _uiState.update { it.copy(nama = nama) }

    fun adopsi() {
        val s = _uiState.value
        if (s.memuatKirim) return
        _uiState.update { it.copy(kirim = true, error = null) }
        val spesiesId = s.spesiesTerpilih
        if (spesiesId == null || ValidasiInput.namaHewan(s.nama) != null) return

        _uiState.update { it.copy(memuatKirim = true) }
        viewModelScope.launch {
            repositoryHewan.adopsi(s.nama.trim(), spesiesId).fold(
                onSuccess = { h -> _uiState.update { it.copy(memuatKirim = false, hewanBaruId = h.id) } },
                onFailure = { e -> _uiState.update { it.copy(memuatKirim = false, error = e.message) } }
            )
        }
    }

    fun konsumsiBerhasil() = _uiState.update { it.copy(hewanBaruId = null) }
}