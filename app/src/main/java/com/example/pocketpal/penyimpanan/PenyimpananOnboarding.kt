package com.example.pocketpal.penyimpanan

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStoreOnboarding by preferencesDataStore(name = "onboarding")

class PenyimpanOnboarding(private val context: Context) {
    private val kunci = booleanPreferencesKey("selesai")

    val selesai: Flow<Boolean> = context.dataStoreOnboarding.data.map { it[kunci] ?: false }

    suspend fun tandaiSelesai() {
        context.dataStoreOnboarding.edit { it[kunci] = true }
    }
}