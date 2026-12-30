package com.example.pocketpal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketpal.modeldata.DataInventoryItem
import com.example.pocketpal.repositori.RepositoryInventori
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

data class InventoriUiState(
    val kueri: String = "",
    val kategori: String? = null,
    val status: StatusUi<List<DataInventoryItem>> = StatusUi.Memuat,
    val sedangAksi: Boolean = false,
    val pesanError: String? = null
)

@OptIn(FlowPreview::class)
class InventoriViewModel(private val repositoryInventori: RepositoryInventori) : ViewModel() {

    private val _uiState = MutableStateFlow(InventoriUiState())
    val uiState: StateFlow<InventoriUiState> = _uiState.asStateFlow()

    private val pemicu = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            combine(
                _uiState.map { it.kueri }.distinctUntilChanged().debounce { if (it.isBlank()) 0L else 300L },
                _uiState.map { it.kategori }.distinctUntilChanged(),
                pemicu
            ) { kueri, kategori, _ -> kueri to kategori }
                .collectLatest { (kueri, kategori) -> muat(kueri, kategori) }
        }
    }

    private suspend fun muat(kueri: String, kategori: String?) {
        if (_uiState.value.status is StatusUi.Error) _uiState.update { it.copy(status = StatusUi.Memuat) }
        repositoryInventori.daftar(kategori, kueri.trim().ifEmpty { null }).fold(
            onSuccess = { daftar ->
                _uiState.update {
                    it.copy(status = if (daftar.isEmpty()) StatusUi.Kosong else StatusUi.Sukses(daftar))
                }
            },
            onFailure = { e -> _uiState.update { it.copy(status = StatusUi.Error(e.message.orEmpty())) } }
        )
    }

    fun ubahKueri(kueri: String) = _uiState.update { it.copy(kueri = kueri) }

    fun ubahKategori(kategori: String?) = _uiState.update { it.copy(kategori = kategori) }

    fun muatUlang() = pemicu.update { it + 1 }

    /** Membuang sebagian. Jika jumlah dibuang >= jumlah dimiliki, entri dihapus. */
    fun buang(entri: DataInventoryItem, jumlah: Int) {
        if (_uiState.value.sedangAksi) return
        _uiState.update { it.copy(sedangAksi = true) }
        viewModelScope.launch {
            val hasil = if (jumlah >= entri.quantity) {
                repositoryInventori.hapus(entri.id)
            } else {
                repositoryInventori.ubahJumlah(entri.id, entri.quantity - jumlah)
            }
            hasil.onFailure { e -> _uiState.update { it.copy(pesanError = e.message) } }
            _uiState.update { it.copy(sedangAksi = false) }
            muatUlang()
        }
    }

    fun konsumsiError() = _uiState.update { it.copy(pesanError = null) }
}