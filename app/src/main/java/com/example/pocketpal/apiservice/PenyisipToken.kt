package com.example.pocketpal.apiservice

import com.example.pocketpal.penyimpanan.PenyimpanToken
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class PenyisipToken(private val penyimpanToken: PenyimpanToken) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { penyimpanToken.accessToken.first() }
        val request = chain.request().newBuilder().apply {
            if (token != null) header("Authorization", "Bearer $token")
        }.build()
        return chain.proceed(request)
    }
}