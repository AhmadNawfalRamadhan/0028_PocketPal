package com.example.pocketpal.repositori

import com.example.pocketpal.apiservice.ServiceApiAuth
import com.example.pocketpal.apiservice.ServiceApiPocketPal
import com.example.pocketpal.modeldata.*
import com.example.pocketpal.penyimpanan.PenyimpanToken
import kotlinx.coroutines.flow.first

interface RepositoryAuth {
    suspend fun register(
        username: String, email: String, password: String, konfirmasi: String
    ): Result<Unit>

    suspend fun login(identifier: String, password: String): Result<DataUser>
    suspend fun logout()
}

class JaringanRepositoryAuth(
    private val serviceAuth: ServiceApiAuth,
    private val service: ServiceApiPocketPal,
    private val penyimpanToken: PenyimpanToken,
    private val pemetaError: PemetaError
) : RepositoryAuth {

    override suspend fun register(
        username: String, email: String, password: String, konfirmasi: String
    ): Result<Unit> = pemetaError.aman {
        serviceAuth.register(RequestRegister(username, email, password, konfirmasi))
        Unit
    }

    override suspend fun login(identifier: String, password: String): Result<DataUser> =
        pemetaError.aman {
            val data = serviceAuth.login(RequestLogin(identifier, password)).data
                ?: error("Respons server kosong")
            penyimpanToken.simpanSesi(
                data.accessToken, data.refreshToken, data.user.role, data.user.username
            )
            data.user
        }

    // Cabut refresh token di server, lalu hapus sesi lokal
    override suspend fun logout() {
        runCatching {
            val refresh = penyimpanToken.refreshToken.first()
            if (refresh != null) service.logout(RequestRefresh(refresh))
        }
        penyimpanToken.hapus()
    }
}