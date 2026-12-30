package com.example.pocketpal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketpal.modeldata.DataClaimResult
import com.example.pocketpal.modeldata.DataReward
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

data class RewardUiState(
    val kueri: String = "",
    val filter: String? = null,
    val daftar: StatusUi<List<DataReward>> = StatusUi.Memuat,
    val sedangKlaim: Int? = null,
    val hasilKlaim: DataClaimResult? = null,
    val pesan: String? = null
)

@OptIn(FlowPreview::class)
class RewardViewModel(private val repositoryReward: RepositoryReward) : ViewModel() {

    private val _uiState = MutableStateFlow(RewardUiState())
    val uiState: StateFlow<RewardUiState> = _uiState.asStateFlow()

    private val pemicu = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            combine(
                _uiState.map { it.kueri }.distinctUntilChanged().debounce { if (it.isBlank()) 0L else 300L },
                _uiState.map { it.filter }.distinctUntilChanged(),
                pemicu
            ) { kueri, filter, _ -> kueri to filter }
                .collectLatest { (kueri, filter) -> muat(kueri, filter) }
        }
    }

    private suspend fun muat(kueri: String, filter: String?) {
        if (_uiState.value.daftar is StatusUi.Error) _uiState.update { it.copy(daftar = StatusUi.Memuat) }
        repositoryReward.daftar(filter, kueri.trim().ifEmpty { null }).fold(
            onSuccess = { d ->
                _uiState.update {
                    it.copy(daftar = if (d.isEmpty()) StatusUi.Kosong else StatusUi.Sukses(d))
                }
            },
            onFailure = { e -> _uiState.update { it.copy(daftar = StatusUi.Error(e.message.orEmpty())) } }
        )
    }

    fun ubahKueri(kueri: String) = _uiState.update { it.copy(kueri = kueri) }

    fun ubahFilter(filter: String?) = _uiState.update { it.copy(filter = filter) }

    fun muatUlang() = pemicu.update { it + 1 }

    fun klaim(id: Int) {
        if (_uiState.value.sedangKlaim != null) return
        _uiState.update { it.copy(sedangKlaim = id) }
        viewModelScope.launch {
            repositoryReward.klaim(id).fold(
                onSuccess = { h ->
                    _uiState.update { it.copy(sedangKlaim = null, hasilKlaim = h) }
                    muatUlang()
                },
                onFailure = { e ->
                    _uiState.update { it.copy(sedangKlaim = null, pesan = e.message) }
                    muatUlang()
                }
            )
        }
    }

    fun konsumsiHasil() = _uiState.update { it.copy(hasilKlaim = null) }

    fun konsumsiPesan() = _uiState.update { it.copy(pesan = null) }
}