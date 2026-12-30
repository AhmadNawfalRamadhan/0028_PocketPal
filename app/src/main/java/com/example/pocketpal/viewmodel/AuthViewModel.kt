package com.example.pocketpal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketpal.repositori.RepositoryAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val memuat: Boolean = false,
    val error: String? = null,
    val berhasil: Boolean = false
)

class AuthViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun masuk(identifier: String, password: String) {
        if (_uiState.value.memuat) return
        _uiState.value = AuthUiState(memuat = true)
        viewModelScope.launch {
            repositoryAuth.login(identifier.trim(), password).fold(
                onSuccess = { _uiState.value = AuthUiState(berhasil = true) },
                onFailure = { _uiState.value = AuthUiState(error = it.message) }
            )
        }
    }

    fun daftar(username: String, email: String, password: String, konfirmasi: String) {
        if (_uiState.value.memuat) return
        _uiState.value = AuthUiState(memuat = true)
        viewModelScope.launch {
            repositoryAuth.register(username.trim(), email.trim(), password, konfirmasi).fold(
                onSuccess = { _uiState.value = AuthUiState(berhasil = true) },
                onFailure = { _uiState.value = AuthUiState(error = it.message) }
            )
        }
    }

    fun konsumsiBerhasil() = _uiState.update { it.copy(berhasil = false) }
}