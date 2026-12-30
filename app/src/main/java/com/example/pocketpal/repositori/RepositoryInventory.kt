package com.example.pocketpal.repositori

import com.example.pocketpal.apiservice.ServiceApiPocketPal
import com.example.pocketpal.modeldata.DataInventoryItem
import com.example.pocketpal.modeldata.RequestUpdateQuantity

interface RepositoryInventori {
    suspend fun daftar(kategori: String? = null, kueri: String? = null): Result<List<DataInventoryItem>>
    suspend fun ubahJumlah(id: Int, jumlahBaru: Int): Result<Unit>
    suspend fun hapus(id: Int): Result<Unit>
}

class JaringanRepositoryInventori(
    private val service: ServiceApiPocketPal,
    private val pemetaError: PemetaError
) : RepositoryInventori {

    override suspend fun daftar(kategori: String?, kueri: String?): Result<List<DataInventoryItem>> =
        pemetaError.aman { service.daftarInventori(kategori, kueri).data.orEmpty() }

    override suspend fun ubahJumlah(id: Int, jumlahBaru: Int): Result<Unit> =
        pemetaError.aman { service.ubahJumlahInventori(id, RequestUpdateQuantity(jumlahBaru)); Unit }

    override suspend fun hapus(id: Int): Result<Unit> =
        pemetaError.aman { service.hapusInventori(id); Unit }
}