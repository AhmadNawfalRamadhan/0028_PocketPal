package com.example.pocketpal.repositori

import com.example.pocketpal.apiservice.ServiceApiPocketPal
import com.example.pocketpal.modeldata.DataClaimResult
import com.example.pocketpal.modeldata.DataReward
import com.example.pocketpal.modeldata.RequestReward
import com.example.pocketpal.modeldata.RequestSetRewardActive

interface RepositoryReward {
    suspend fun daftar(status: String?, kueri: String?, semua: Boolean = false): Result<List<DataReward>>
    suspend fun klaim(id: Int): Result<DataClaimResult>

    // Admin
    suspend fun buat(req: RequestReward): Result<DataReward>
    suspend fun ubah(id: Int, req: RequestReward): Result<DataReward>
    suspend fun aturAktif(id: Int, aktif: Boolean): Result<DataReward>

    /** Mengembalikan mode dari server: "dihapus" atau "nonaktif". */
    suspend fun hapus(id: Int): Result<String>
}

class JaringanRepositoryReward(
    private val service: ServiceApiPocketPal,
    private val pemetaError: PemetaError
) : RepositoryReward {

    override suspend fun daftar(status: String?, kueri: String?, semua: Boolean): Result<List<DataReward>> =
        pemetaError.aman {
            service.daftarReward(status, kueri, if (semua) true else null).data.orEmpty()
        }

    override suspend fun klaim(id: Int): Result<DataClaimResult> =
        pemetaError.aman { service.klaimReward(id).data ?: error("Respons server kosong") }

    override suspend fun buat(req: RequestReward): Result<DataReward> =
        pemetaError.aman { service.buatReward(req).data ?: error("Respons server kosong") }

    override suspend fun ubah(id: Int, req: RequestReward): Result<DataReward> =
        pemetaError.aman { service.ubahReward(id, req).data ?: error("Respons server kosong") }

    override suspend fun aturAktif(id: Int, aktif: Boolean): Result<DataReward> =
        pemetaError.aman {
            service.aturAktifReward(id, RequestSetRewardActive(aktif)).data
                ?: error("Respons server kosong")
        }

    override suspend fun hapus(id: Int): Result<String> =
        pemetaError.aman { service.hapusReward(id).data?.mode.orEmpty() }
}