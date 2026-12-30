package com.example.pocketpal.repositori

import com.example.pocketpal.apiservice.ServiceApiPocketPal
import com.example.pocketpal.modeldata.DataActivity
import com.example.pocketpal.modeldata.PageMeta
import com.example.pocketpal.modeldata.RequestNote

data class HasilHalaman<T>(val data: List<T>, val meta: PageMeta?)

interface RepositoryJurnal {
    suspend fun daftar(
        petId: Int, jenis: String?, kueri: String?, halaman: Int, batas: Int
    ): Result<HasilHalaman<DataActivity>>

    suspend fun ubahCatatan(id: Long, catatan: String): Result<DataActivity>
    suspend fun hapus(id: Long): Result<Unit>
}

class JaringanRepositoryJurnal(
    private val service: ServiceApiPocketPal,
    private val pemetaError: PemetaError
) : RepositoryJurnal {

    override suspend fun daftar(
        petId: Int, jenis: String?, kueri: String?, halaman: Int, batas: Int
    ): Result<HasilHalaman<DataActivity>> = pemetaError.aman {
        val respons = service.daftarJurnal(petId, jenis, kueri, halaman, batas)
        HasilHalaman(respons.data.orEmpty(), respons.meta)
    }

    override suspend fun ubahCatatan(id: Long, catatan: String): Result<DataActivity> =
        pemetaError.aman {
            service.ubahCatatan(id, RequestNote(catatan)).data ?: error("Respons server kosong")
        }

    override suspend fun hapus(id: Long): Result<Unit> =
        pemetaError.aman { service.hapusAktivitas(id); Unit }
}