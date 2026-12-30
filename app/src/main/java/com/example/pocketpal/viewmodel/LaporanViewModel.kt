package com.example.pocketpal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketpal.penyimpanan.PenyimpananFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class LaporanUiState(
    val berkas: StatusUi<List<File>> = StatusUi.Memuat,
    /** Pasangan (nama berkas, isi) untuk dialog baca. */
    val dibuka: Pair<String, String>? = null
)

class LaporanViewModel(private val penyimpananFile: PenyimpananFile) : ViewModel() {

    private val _uiState = MutableStateFlow(LaporanUiState())
    val uiState: StateFlow<LaporanUiState> = _uiState.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        viewModelScope.launch {
            val daftar = penyimpananFile.daftarLaporan()
            _uiState.update {
                it.copy(berkas = if (daftar.isEmpty()) StatusUi.Kosong else StatusUi.Sukses(daftar))
            }
        }
    }

    fun buka(berkas: File) {
        viewModelScope.launch {
            val isi = penyimpananFile.bacaLaporan(berkas) ?: return@launch
            _uiState.update { it.copy(dibuka = berkas.name to isi) }
        }
    }

    fun tutup() = _uiState.update { it.copy(dibuka = null) }

    fun hapus(berkas: File) {
        viewModelScope.launch {
            penyimpananFile.hapusLaporan(berkas)
            muat()
        }
    }
}