package com.example.pocketpal.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketpal.modeldata.DataItem
import com.example.pocketpal.modeldata.DataPurchaseResult
import com.example.pocketpal.repositori.RepositoryToko
import com.example.pocketpal.uicontroller.route.DestinasiDetailItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailItemUiState(
    val item: StatusUi<DataItem> = StatusUi.Memuat,
    val saldo: Int? = null,
    val jumlah: Int = 1,
    val sedangBeli: Boolean = false,
    val hasil: DataPurchaseResult? = null,
    val dimiliki: Int? = null,
    val pesanError: String? = null
)

class DetailItemViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryToko: RepositoryToko
) : ViewModel() {

    private val itemId: Int = checkNotNull(savedStateHandle[DestinasiDetailItem.ARG_ID])

    private val _uiState = MutableStateFlow(DetailItemUiState())
    val uiState: StateFlow<DetailItemUiState> = _uiState.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        viewModelScope.launch {
            if (_uiState.value.item !is StatusUi.Sukses) _uiState.update { it.copy(item = StatusUi.Memuat) }
            repositoryToko.detailItem(itemId).fold(
                onSuccess = { i -> _uiState.update { it.copy(item = StatusUi.Sukses(i)) } },
                onFailure = { e -> _uiState.update { it.copy(item = StatusUi.Error(e.message.orEmpty())) } }
            )
        }
        viewModelScope.launch {
            repositoryToko.saldoKoin().onSuccess { s -> _uiState.update { it.copy(saldo = s) } }
        }
    }

    fun ubahJumlah(jumlah: Int) =
        _uiState.update { it.copy(jumlah = jumlah.coerceIn(1, MAKS_BELI)) }

    fun beli() {
        val s = _uiState.value
        val item = (s.item as? StatusUi.Sukses)?.data ?: return
        if (s.sedangBeli) return
        _uiState.update { it.copy(sedangBeli = true) }
        viewModelScope.launch {
            repositoryToko.beli(item.id, s.jumlah).fold(
                onSuccess = { h ->
                    _uiState.update {
                        it.copy(
                            sedangBeli = false,
                            saldo = h.coinsLeft,
                            hasil = h,
                            dimiliki = h.quantityInInventory,
                            jumlah = 1
                        )
                    }
                },
                onFailure = { e -> _uiState.update { it.copy(sedangBeli = false, pesanError = e.message) } }
            )
        }
    }

    fun konsumsiHasil() = _uiState.update { it.copy(hasil = null) }

    fun konsumsiError() = _uiState.update { it.copy(pesanError = null) }

    companion object {
        const val MAKS_BELI = 99
    }
}