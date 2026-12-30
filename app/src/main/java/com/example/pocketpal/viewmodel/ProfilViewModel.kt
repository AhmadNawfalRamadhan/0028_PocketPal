package com.example.pocketpal.viewmodel

import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketpal.R
import com.example.pocketpal.modeldata.DataUser
import com.example.pocketpal.penyimpanan.PenyimpananFile
import com.example.pocketpal.repositori.RepositoryProfil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfilUiState(
    val pengguna: StatusUi<DataUser> = StatusUi.Memuat,
    val foto: ImageBitmap? = null,
    val sedangSimpan: Boolean = false,
    val pesan: String? = null,
    @StringRes val sukses: Int? = null,
    @StringRes val galat: Int? = null,
    val sesiBerakhir: Boolean = false
)

class ProfilViewModel(
    private val repositoryProfil: RepositoryProfil,
    private val penyimpananFile: PenyimpananFile
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfilUiState())
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()

    private fun idPengguna(): Int? = (_uiState.value.pengguna as? StatusUi.Sukses)?.data?.id

    fun muat() {
        viewModelScope.launch {
            if (_uiState.value.pengguna !is StatusUi.Sukses) {
                _uiState.update { it.copy(pengguna = StatusUi.Memuat) }
            }
            repositoryProfil.saya().fold(
                onSuccess = { u ->
                    val foto = penyimpananFile.muatFoto(u.id)
                    _uiState.update { it.copy(pengguna = StatusUi.Sukses(u), foto = foto) }
                },
                onFailure = { e ->
                    _uiState.update {
                        if (it.pengguna is StatusUi.Sukses) it.copy(pesan = e.message)
                        else it.copy(pengguna = StatusUi.Error(e.message.orEmpty()))
                    }
                }
            )
        }
    }

    fun ubahProfil(username: String, email: String) {
        if (_uiState.value.sedangSimpan) return
        _uiState.update { it.copy(sedangSimpan = true) }
        viewModelScope.launch {
            repositoryProfil.ubah(username.trim(), email.trim()).fold(
                onSuccess = {
                    _uiState.update { it.copy(sedangSimpan = false, sukses = R.string.sukses_profil) }
                    muat()
                },
                onFailure = { e -> _uiState.update { it.copy(sedangSimpan = false, pesan = e.message) } }
            )
        }
    }

    fun gantiPassword(lama: String, baru: String) {
        if (_uiState.value.sedangSimpan) return
        _uiState.update { it.copy(sedangSimpan = true) }
        viewModelScope.launch {
            repositoryProfil.gantiPassword(lama, baru).fold(
                onSuccess = {
                    _uiState.update { it.copy(sedangSimpan = false, sesiBerakhir = true) }
                },
                onFailure = { e -> _uiState.update { it.copy(sedangSimpan = false, pesan = e.message) } }
            )
        }
    }

    fun hapusAkun() {
        val id = idPengguna() ?: return
        viewModelScope.launch {
            repositoryProfil.hapusAkun().fold(
                onSuccess = {
                    penyimpananFile.hapusFoto(id)
                    _uiState.update { it.copy(sesiBerakhir = true) }
                },
                onFailure = { e -> _uiState.update { it.copy(pesan = e.message) } }
            )
        }
    }

    fun simpanFoto(uri: Uri) {
        val id = idPengguna() ?: return
        viewModelScope.launch {
            if (penyimpananFile.simpanFoto(id, uri)) {
                val foto = penyimpananFile.muatFoto(id)
                _uiState.update { it.copy(foto = foto, sukses = R.string.sukses_foto) }
            } else {
                _uiState.update { it.copy(galat = R.string.err_foto) }
            }
        }
    }

    fun hapusFoto() {
        val id = idPengguna() ?: return
        viewModelScope.launch {
            penyimpananFile.hapusFoto(id)
            _uiState.update { it.copy(foto = null) }
        }
    }

    fun konsumsiPesan() = _uiState.update { it.copy(pesan = null) }

    fun konsumsiSukses() = _uiState.update { it.copy(sukses = null) }

    fun konsumsiGalat() = _uiState.update { it.copy(galat = null) }
}