package com.example.pocketpal.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketpal.modeldata.ActivityType
import com.example.pocketpal.modeldata.DataActivity
import com.example.pocketpal.modeldata.DataInventoryItem
import com.example.pocketpal.modeldata.DataLevelUp
import com.example.pocketpal.modeldata.DataPet
import com.example.pocketpal.modeldata.RequestActivity
import com.example.pocketpal.repositori.RepositoryHewan
import com.example.pocketpal.repositori.RepositoryInventori
import com.example.pocketpal.uicontroller.route.DestinasiDetailHewan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailHewanUiState(
    val hewan: StatusUi<DataPet> = StatusUi.Memuat,
    val inventori: StatusUi<List<DataInventoryItem>> = StatusUi.Memuat,
    val sedangAksi: Boolean = false,
    val hasilAksi: DataActivity? = null,
    val naikLevel: DataLevelUp? = null,
    val pesanError: String? = null,
    val dilepas: Boolean = false
)

class DetailHewanViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryHewan: RepositoryHewan,
    private val repositoryInventori: RepositoryInventori
) : ViewModel() {

    private val hewanId: Int = checkNotNull(savedStateHandle[DestinasiDetailHewan.ARG_ID])

    private val _uiState = MutableStateFlow(DetailHewanUiState())
    val uiState: StateFlow<DetailHewanUiState> = _uiState.asStateFlow()

    /** Memuat ulang hewan. Bila data sudah ada, data lama dipertahankan saat gagal. */
    fun muat() {
        viewModelScope.launch {
            if (_uiState.value.hewan !is StatusUi.Sukses) _uiState.update { it.copy(hewan = StatusUi.Memuat) }
            repositoryHewan.detail(hewanId).fold(
                onSuccess = { h -> _uiState.update { it.copy(hewan = StatusUi.Sukses(h)) } },
                onFailure = { e ->
                    _uiState.update {
                        if (it.hewan is StatusUi.Sukses) it.copy(pesanError = e.message)
                        else it.copy(hewan = StatusUi.Error(e.message.orEmpty()))
                    }
                }
            )
        }
    }

    fun muatInventori() {
        _uiState.update { it.copy(inventori = StatusUi.Memuat) }
        viewModelScope.launch {
            repositoryInventori.daftar().fold(
                onSuccess = { daftar ->
                    _uiState.update {
                        it.copy(inventori = if (daftar.isEmpty()) StatusUi.Kosong else StatusUi.Sukses(daftar))
                    }
                },
                onFailure = { e -> _uiState.update { it.copy(inventori = StatusUi.Error(e.message.orEmpty())) } }
            )
        }
    }

    fun lakukan(jenis: ActivityType, itemId: Int? = null, menit: Int? = null) {
        if (_uiState.value.sedangAksi) return
        _uiState.update { it.copy(sedangAksi = true) }
        viewModelScope.launch {
            repositoryHewan.lakukanAktivitas(hewanId, RequestActivity(jenis.code, itemId, menit)).fold(
                onSuccess = { h ->
                    _uiState.update {
                        it.copy(
                            sedangAksi = false,
                            hewan = StatusUi.Sukses(h.pet),
                            hasilAksi = h.activity,
                            naikLevel = h.levelUp
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(sedangAksi = false, pesanError = e.message) }
                    muat() // sinkronkan kondisi (mis. hewan ternyata sedang tidur)
                }
            )
        }
    }

    fun ubahNama(nama: String) {
        viewModelScope.launch {
            repositoryHewan.ubahNama(hewanId, nama).fold(
                onSuccess = { h -> _uiState.update { it.copy(hewan = StatusUi.Sukses(h)) } },
                onFailure = { e -> _uiState.update { it.copy(pesanError = e.message) } }
            )
        }
    }

    fun lepas() {
        viewModelScope.launch {
            repositoryHewan.lepas(hewanId).fold(
                onSuccess = { _uiState.update { it.copy(dilepas = true) } },
                onFailure = { e -> _uiState.update { it.copy(pesanError = e.message) } }
            )
        }
    }

    fun konsumsiHasil() = _uiState.update { it.copy(hasilAksi = null) }

    fun konsumsiError() = _uiState.update { it.copy(pesanError = null) }

    fun tutupNaikLevel() = _uiState.update { it.copy(naikLevel = null) }
}