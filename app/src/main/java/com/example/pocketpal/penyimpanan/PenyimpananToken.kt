package com.example.pocketpal.penyimpanan

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStoreSesi by preferencesDataStore(name = "sesi")

class PenyimpanToken(
    private val context: Context,
    private val enkripsi: ManajerEnkripsi
) {
    private object Kunci {
        val AKSES = stringPreferencesKey("akses")
        val REFRESH = stringPreferencesKey("refresh")
        val PERAN = stringPreferencesKey("peran")
        val USERNAME = stringPreferencesKey("username")
    }

    val accessToken: Flow<String?> =
        context.dataStoreSesi.data.map { p -> p[Kunci.AKSES]?.let(enkripsi::dekripsi) }

    val refreshToken: Flow<String?> =
        context.dataStoreSesi.data.map { p -> p[Kunci.REFRESH]?.let(enkripsi::dekripsi) }

    // Peran hanya untuk mengatur tampilan. Hak akses sebenarnya ditegakkan server.
    val peran: Flow<String?> = context.dataStoreSesi.data.map { it[Kunci.PERAN] }
    val username: Flow<String?> = context.dataStoreSesi.data.map { it[Kunci.USERNAME] }

    suspend fun simpanSesi(akses: String, refresh: String, peran: String, username: String) {
        context.dataStoreSesi.edit {
            it[Kunci.AKSES] = enkripsi.enkripsi(akses)
            it[Kunci.REFRESH] = enkripsi.enkripsi(refresh)
            it[Kunci.PERAN] = peran
            it[Kunci.USERNAME] = username
        }
    }

    suspend fun perbaruiToken(akses: String, refresh: String) {
        context.dataStoreSesi.edit {
            it[Kunci.AKSES] = enkripsi.enkripsi(akses)
            it[Kunci.REFRESH] = enkripsi.enkripsi(refresh)
        }
    }

    suspend fun hapus() {
        context.dataStoreSesi.edit { it.clear() }
    }
}