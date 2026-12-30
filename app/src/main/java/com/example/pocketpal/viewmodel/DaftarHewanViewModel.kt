package com.example.pocketpal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketpal.modeldata.DataPet
import com.example.pocketpal.modeldata.PetSort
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

data class DaftarHewanUiState(
    val kueri: String = "",
    val urutan: PetSort = PetSort.NEWEST,
    val status: StatusUi<List<DataPet>> = StatusUi.Memuat
)

@OptIn(FlowPreview::class)
class DaftarHewanViewModel(private val repositoryHewan: RepositoryHewan) : ViewModel() {

    private val _uiState = MutableStateFlow(DaftarHewanUiState())
    val uiState: StateFlow<DaftarHewanUiState> = _uiState.asStateFlow()

    private val pemicu = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            combine(
                // Pencarian ditunda 300 ms agar tidak memanggil server tiap ketukan
                _uiState.map { it.kueri }.distinctUntilChanged().debounce { if (it.isBlank()) 0L else 300L },
                _uiState.map { it.urutan }.distinctUntilChanged(),
                pemicu
            ) { kueri, urutan, _ -> kueri to urutan }
                .collectLatest { (kueri, urutan) -> muat(kueri, urutan) }
        }
    }

    private suspend fun muat(kueri: String, urutan: PetSort) {
        if (_uiState.value.status is StatusUi.Error) _uiState.update { it.copy(status = StatusUi.Memuat) }
        repositoryHewan.daftarHewan(kueri.trim().ifEmpty { null }, urutan).fold(
            onSuccess = { daftar ->
                _uiState.update {
                    it.copy(status = if (daftar.isEmpty()) StatusUi.Kosong else StatusUi.Sukses(daftar))
                }
            },
            onFailure = { e -> _uiState.update { it.copy(status = StatusUi.Error(e.message.orEmpty())) } }
        )
    }

    fun ubahKueri(kueri: String) = _uiState.update { it.copy(kueri = kueri) }

    fun ubahUrutan(urutan: PetSort) = _uiState.update { it.copy(urutan = urutan) }

    fun muatUlang() = pemicu.update { it + 1 }
}