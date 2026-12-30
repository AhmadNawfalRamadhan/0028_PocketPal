package com.example.pocketpal.repositori

import com.example.pocketpal.apiservice.ServiceApiPocketPal
import com.example.pocketpal.modeldata.DataItem
import com.example.pocketpal.modeldata.DataPurchaseResult
import com.example.pocketpal.modeldata.RequestPurchase

interface RepositoryToko {
    suspend fun daftarItem(kategori: String?, kueri: String?): Result<List<DataItem>>
    suspend fun detailItem(id: Int): Result<DataItem>
    suspend fun beli(itemId: Int, jumlah: Int): Result<DataPurchaseResult>
    suspend fun saldoKoin(): Result<Int>
}

class JaringanRepositoryToko(
    private val service: ServiceApiPocketPal,
    private val pemetaError: PemetaError
) : RepositoryToko {

    override suspend fun daftarItem(kategori: String?, kueri: String?): Result<List<DataItem>> =
        pemetaError.aman { service.daftarItem(kategori, kueri).data.orEmpty() }

    override suspend fun detailItem(id: Int): Result<DataItem> =
        pemetaError.aman { service.detailItem(id).data ?: error("Respons server kosong") }

    override suspend fun beli(itemId: Int, jumlah: Int): Result<DataPurchaseResult> =
        pemetaError.aman {
            service.beliItem(RequestPurchase(itemId, jumlah)).data ?: error("Respons server kosong")
        }

    override suspend fun saldoKoin(): Result<Int> =
        pemetaError.aman { service.profilSaya().data?.coins ?: 0 }
}