package com.example.pocketpal.viewmodel

sealed interface StatusUi<out T> {
    data object Memuat : StatusUi<Nothing>
    data object Kosong : StatusUi<Nothing>
    data class Sukses<T>(val data: T) : StatusUi<T>
    data class Error(val pesan: String) : StatusUi<Nothing>
}