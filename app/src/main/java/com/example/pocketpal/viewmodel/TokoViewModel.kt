package com.example.pocketpal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketpal.modeldata.DataItem
import com.example.pocketpal.repositori.RepositoryToko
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

data class TokoUiState(
    val kueri: String = "",
    val kategori: String? = null,
    val status: StatusUi<List<DataItem>> = StatusUi.Memuat,
    val saldo: Int? = null
)

@OptIn(FlowPreview::class)
class TokoViewModel(private val repositoryToko: RepositoryToko) : ViewModel() {

    private val _uiState = MutableStateFlow(TokoUiState())
    val uiState: StateFlow<TokoUiState> = _uiState.asStateFlow()

    private val pemicu = MutableStateFlow(0)

    init {
        muatSaldo()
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
        repositoryToko.daftarItem(kategori, kueri.trim().ifEmpty { null }).fold(
            onSuccess = { daftar ->
                _uiState.update {
                    it.copy(status = if (daftar.isEmpty()) StatusUi.Kosong else StatusUi.Sukses(daftar))
                }
            },
            onFailure = { e -> _uiState.update { it.copy(status = StatusUi.Error(e.message.orEmpty())) } }
        )
    }

    private fun muatSaldo() {
        viewModelScope.launch {
            repositoryToko.saldoKoin().onSuccess { s -> _uiState.update { it.copy(saldo = s) } }
        }
    }

    fun ubahKueri(kueri: String) = _uiState.update { it.copy(kueri = kueri) }

    fun ubahKategori(kategori: String?) = _uiState.update { it.copy(kategori = kategori) }

    fun muatUlang() {
        pemicu.update { it + 1 }
        muatSaldo()
    }
}