package com.example.pocketpal.repositori

import com.example.pocketpal.apiservice.ServiceApiPocketPal
import com.example.pocketpal.modeldata.DataUser
import com.example.pocketpal.modeldata.RequestChangePassword
import com.example.pocketpal.modeldata.RequestUpdateProfile

interface RepositoryProfil {
    suspend fun saya(): Result<DataUser>
    suspend fun ubah(username: String, email: String): Result<DataUser>
    suspend fun gantiPassword(lama: String, baru: String): Result<Unit>
    suspend fun hapusAkun(): Result<Unit>
}

class JaringanRepositoryProfil(
    private val service: ServiceApiPocketPal,
    private val pemetaError: PemetaError
) : RepositoryProfil {

    override suspend fun saya(): Result<DataUser> =
        pemetaError.aman { service.profilSaya().data ?: error("Respons server kosong") }

    override suspend fun ubah(username: String, email: String): Result<DataUser> =
        pemetaError.aman {
            service.ubahProfil(RequestUpdateProfile(username, email)).data
                ?: error("Respons server kosong")
        }

    override suspend fun gantiPassword(lama: String, baru: String): Result<Unit> =
        pemetaError.aman { service.gantiPassword(RequestChangePassword(lama, baru)); Unit }

    override suspend fun hapusAkun(): Result<Unit> =
        pemetaError.aman { service.hapusAkun(); Unit }
}