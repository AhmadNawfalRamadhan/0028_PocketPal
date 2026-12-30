package com.example.pocketpal.apiservice

import com.example.pocketpal.modeldata.RequestRefresh
import com.example.pocketpal.penyimpanan.PenyimpanToken
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

class PembaruToken(
    private val penyimpanToken: PenyimpanToken,
    private val serviceAuth: ServiceApiAuth
) : Authenticator {

    @Synchronized
    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.request.header("X-Retry") != null) return null

        // Request lain mungkin sudah memperbarui token saat kita menunggu giliran
        val dikirim = response.request.header("Authorization")?.removePrefix("Bearer ")
        val sekarang = runBlocking { penyimpanToken.accessToken.first() }
        if (sekarang != null && sekarang != dikirim) return ulangi(response, sekarang)

        val refresh = runBlocking { penyimpanToken.refreshToken.first() } ?: return null

        val hasil = try {
            serviceAuth.refresh(RequestRefresh(refresh)).execute()
        } catch (e: IOException) {
            return null // gagal karena jaringan: sesi jangan dihapus
        }

        val token = hasil.takeIf { it.isSuccessful }?.body()?.data
        if (token == null) {
            // Server menolak refresh token -> sesi berakhir, UI diarahkan ke Login
            runBlocking { penyimpanToken.hapus() }
            return null
        }
        runBlocking { penyimpanToken.perbaruiToken(token.accessToken, token.refreshToken) }
        return ulangi(response, token.accessToken)
    }

    private fun ulangi(response: Response, token: String): Request =
        response.request.newBuilder()
            .header("Authorization", "Bearer $token")
            .header("X-Retry", "1")
            .build()
}