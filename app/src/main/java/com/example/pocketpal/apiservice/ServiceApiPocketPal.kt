package com.example.pocketpal.apiservice

import com.example.pocketpal.modeldata.*
import kotlinx.serialization.json.JsonElement
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiPocketPal {
    @POST("auth/logout")
    suspend fun logout(@Body body: RequestRefresh): ApiResponse<Unit>

    @GET("users/me")
    suspend fun profilSaya(): ApiResponse<DataUser>

    @GET("species")
    suspend fun daftarSpesies(@Query("q") kueri: String? = null): ApiResponse<List<DataSpecies>>

    @GET("pets")
    suspend fun daftarHewan(
        @Query("q") kueri: String? = null,
        @Query("sort") urutan: String? = null
    ): ApiResponse<List<DataPet>>

    @GET("pets/{id}")
    suspend fun detailHewan(@Path("id") id: Int): ApiResponse<DataPet>

    @POST("pets")
    suspend fun adopsiHewan(@Body body: RequestAdopt): ApiResponse<DataPet>

    @PUT("pets/{id}")
    suspend fun ubahHewan(@Path("id") id: Int, @Body body: RequestUpdatePet): ApiResponse<DataPet>

    @DELETE("pets/{id}")
    suspend fun lepasHewan(@Path("id") id: Int): ApiResponse<Unit>

    @POST("pets/{id}/activities")
    suspend fun lakukanAktivitas(
        @Path("id") id: Int,
        @Body body: RequestActivity
    ): ApiResponse<DataActivityResult>

    @GET("inventory")
    suspend fun daftarInventori(
        @Query("category") kategori: String? = null,
        @Query("q") kueri: String? = null
    ): ApiResponse<List<DataInventoryItem>>

    @GET("items")
    suspend fun daftarItem(
        @Query("category") kategori: String? = null,
        @Query("q") kueri: String? = null
    ): ApiResponse<List<DataItem>>

    @GET("items/{id}")
    suspend fun detailItem(@Path("id") id: Int): ApiResponse<DataItem>

    @POST("shop/purchase")
    suspend fun beliItem(@Body body: RequestPurchase): ApiResponse<DataPurchaseResult>

    @PUT("inventory/{id}")
    suspend fun ubahJumlahInventori(
        @Path("id") id: Int,
        @Body body: RequestUpdateQuantity
    ): ApiResponse<JsonElement>

    @DELETE("inventory/{id}")
    suspend fun hapusInventori(@Path("id") id: Int): ApiResponse<JsonElement>

    // Endpoint reward, jurnal, profil, dan admin ditambahkan saat layarnya dikerjakan
}