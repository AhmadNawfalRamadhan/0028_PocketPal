package com.example.pocketpal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketpal.modeldata.Role
import com.example.pocketpal.penyimpanan.PenyimpanOnboarding
import com.example.pocketpal.penyimpanan.PenyimpanToken
import com.example.pocketpal.repositori.RepositoryAuth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SesiViewModel(
    penyimpanToken: PenyimpanToken,
    private val penyimpanOnboarding: PenyimpanOnboarding,
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    // null = DataStore masih membaca. Sesi dianggap valid selama refresh token ada.
    val sudahLogin: StateFlow<Boolean?> = penyimpanToken.refreshToken
        .map<String?, Boolean?> { it != null }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val sudahOnboarding: StateFlow<Boolean?> = penyimpanOnboarding.selesai
        .map<Boolean, Boolean?> { it }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val peran: StateFlow<Role?> = penyimpanToken.peran
        .map { Role.from(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun selesaiOnboarding() {
        viewModelScope.launch { penyimpanOnboarding.tandaiSelesai() }
    }

    fun keluar() {
        viewModelScope.launch { repositoryAuth.logout() }
    }
}