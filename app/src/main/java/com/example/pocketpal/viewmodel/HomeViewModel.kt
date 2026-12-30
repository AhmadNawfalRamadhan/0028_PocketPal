package com.example.pocketpal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketpal.modeldata.DataPet
import com.example.pocketpal.modeldata.DataUser
import com.example.pocketpal.modeldata.PetSort
import com.example.pocketpal.repositori.RepositoryHewan
import com.example.pocketpal.repositori.RepositoryProfil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val pengguna: DataUser? = null,
    val hewan: StatusUi<List<DataPet>> = StatusUi.Memuat
)

class HomeViewModel(
    private val repositoryHewan: RepositoryHewan,
    private val repositoryProfil: RepositoryProfil
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    /** Dipanggil tiap layar tampil. Data lama dipertahankan selama memuat ulang. */
    fun muat() {
        viewModelScope.launch {
            repositoryProfil.saya().onSuccess { u -> _uiState.update { it.copy(pengguna = u) } }
        }
        viewModelScope.launch {
            repositoryHewan.daftarHewan(null, PetSort.NEWEST).fold(
                onSuccess = { daftar ->
                    _uiState.update {
                        it.copy(hewan = if (daftar.isEmpty()) StatusUi.Kosong else StatusUi.Sukses(daftar))
                    }
                },
                onFailure = { e ->
                    _uiState.update {
                        if (it.hewan is StatusUi.Sukses) it else it.copy(hewan = StatusUi.Error(e.message.orEmpty()))
                    }
                }
            )
        }
    }
}