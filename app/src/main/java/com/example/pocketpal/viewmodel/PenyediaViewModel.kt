package com.example.pocketpal.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pocketpal.repositori.AplikasiPocketPal

fun CreationExtras.aplikasiPocketPal(): AplikasiPocketPal =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiPocketPal)

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            val c = aplikasiPocketPal().container
            SesiViewModel(c.penyimpanToken, c.repositoryAuth)
        }
        initializer {
            AuthViewModel(aplikasiPocketPal().container.repositoryAuth)
        }
        initializer {
            DaftarHewanViewModel(aplikasiPocketPal().container.repositoryHewan)
        }
        initializer {
            AdopsiViewModel(aplikasiPocketPal().container.repositoryHewan)
        }
        initializer {
            val c = aplikasiPocketPal().container
            // Argumen rute (petId) otomatis ada di SavedStateHandle
            DetailHewanViewModel(this.createSavedStateHandle(), c.repositoryHewan, c.repositoryInventori)
        }
    }
}