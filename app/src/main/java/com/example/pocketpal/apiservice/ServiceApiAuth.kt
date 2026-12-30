package com.example.pocketpal.apiservice

import com.example.pocketpal.modeldata.*
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface ServiceApiAuth {
    @POST("auth/register")
    suspend fun register(@Body body: RequestRegister): ApiResponse<DataUser>

    @POST("auth/login")
    suspend fun login(@Body body: RequestLogin): ApiResponse<DataLogin>

    // Sinkron (Call) karena dipanggil dari Authenticator OkHttp
    @POST("auth/refresh")
    fun refresh(@Body body: RequestRefresh): Call<ApiResponse<DataToken>>
}