package com.example.pocketpal.repositori

import com.example.pocketpal.apiservice.ServiceApiPocketPal
import com.example.pocketpal.modeldata.DataInventoryItem

interface RepositoryInventori {
    suspend fun daftar(): Result<List<DataInventoryItem>>
}

class JaringanRepositoryInventori(
    private val service: ServiceApiPocketPal,
    private val pemetaError: PemetaError
) : RepositoryInventori {
    override suspend fun daftar(): Result<List<DataInventoryItem>> =
        pemetaError.aman { service.daftarInventori().data.orEmpty() }
}