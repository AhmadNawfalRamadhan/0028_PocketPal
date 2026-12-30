package com.example.pocketpal.repositori

import com.example.pocketpal.apiservice.ServiceApiPocketPal
import com.example.pocketpal.modeldata.*

interface RepositoryAdmin {
    suspend fun daftarPengguna(kueri: String?): Result<List<DataUser>>
    suspend fun ubahPeran(id: Int, peran: Role): Result<DataUser>
    suspend fun hapusPengguna(id: Int): Result<Unit>

    suspend fun daftarSpesies(kueri: String?): Result<List<DataSpecies>>
    suspend fun buatSpesies(req: RequestSpecies): Result<DataSpecies>
    suspend fun ubahSpesies(id: Int, req: RequestSpecies): Result<DataSpecies>
    suspend fun hapusSpesies(id: Int): Result<Unit>

    suspend fun daftarItem(kueri: String?): Result<List<DataItem>>
    suspend fun buatItem(req: RequestItem): Result<DataItem>
    suspend fun ubahItem(id: Int, req: RequestItem): Result<DataItem>

    /** Mengembalikan mode dari server: "dihapus" atau "nonaktif". */
    suspend fun hapusItem(id: Int): Result<String>
}

class JaringanRepositoryAdmin(
    private val service: ServiceApiPocketPal,
    private val pemetaError: PemetaError
) : RepositoryAdmin {

    private fun <T> ApiResponse<T>.wajib(): T = data ?: error("Respons server kosong")

    override suspend fun daftarPengguna(kueri: String?): Result<List<DataUser>> =
        pemetaError.aman { service.daftarPengguna(kueri).data.orEmpty() }

    override suspend fun ubahPeran(id: Int, peran: Role): Result<DataUser> =
        pemetaError.aman { service.ubahPeran(id, RequestRole(peran.name)).wajib() }

    override suspend fun hapusPengguna(id: Int): Result<Unit> =
        pemetaError.aman { service.hapusPengguna(id); Unit }

    override suspend fun daftarSpesies(kueri: String?): Result<List<DataSpecies>> =
        pemetaError.aman { service.daftarSpesies(kueri).data.orEmpty() }

    override suspend fun buatSpesies(req: RequestSpecies): Result<DataSpecies> =
        pemetaError.aman { service.buatSpesies(req).wajib() }

    override suspend fun ubahSpesies(id: Int, req: RequestSpecies): Result<DataSpecies> =
        pemetaError.aman { service.ubahSpesies(id, req).wajib() }

    override suspend fun hapusSpesies(id: Int): Result<Unit> =
        pemetaError.aman { service.hapusSpesies(id); Unit }

    override suspend fun daftarItem(kueri: String?): Result<List<DataItem>> =
        pemetaError.aman { service.daftarItem(null, kueri, true).data.orEmpty() }

    override suspend fun buatItem(req: RequestItem): Result<DataItem> =
        pemetaError.aman { service.buatItem(req).wajib() }

    override suspend fun ubahItem(id: Int, req: RequestItem): Result<DataItem> =
        pemetaError.aman { service.ubahItem(id, req).wajib() }

    override suspend fun hapusItem(id: Int): Result<String> =
        pemetaError.aman { service.hapusItem(id).data?.mode.orEmpty() }
}