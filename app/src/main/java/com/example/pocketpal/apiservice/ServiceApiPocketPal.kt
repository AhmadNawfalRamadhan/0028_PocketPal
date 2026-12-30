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

    // ----- Profil
    @GET("users/me")
    suspend fun profilSaya(): ApiResponse<DataUser>

    @PUT("users/me")
    suspend fun ubahProfil(@Body body: RequestUpdateProfile): ApiResponse<DataUser>

    @PUT("users/me/password")
    suspend fun gantiPassword(@Body body: RequestChangePassword): ApiResponse<JsonElement>

    @DELETE("users/me")
    suspend fun hapusAkun(): ApiResponse<JsonElement>

    // ----- Spesies dan hewan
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

    // ----- Jurnal
    @GET("pets/{id}/activities")
    suspend fun daftarJurnal(
        @Path("id") id: Int,
        @Query("type") jenis: String? = null,
        @Query("q") kueri: String? = null,
        @Query("page") halaman: Int? = null,
        @Query("limit") batas: Int? = null
    ): ApiResponse<List<DataActivity>>

    @PUT("activities/{id}")
    suspend fun ubahCatatan(@Path("id") id: Long, @Body body: RequestNote): ApiResponse<DataActivity>

    @DELETE("activities/{id}")
    suspend fun hapusAktivitas(@Path("id") id: Long): ApiResponse<JsonElement>

    // ----- Toko dan inventori
    @GET("items")
    suspend fun daftarItem(
        @Query("category") kategori: String? = null,
        @Query("q") kueri: String? = null,
        @Query("include_inactive") semua: Boolean? = null
    ): ApiResponse<List<DataItem>>

    @GET("items/{id}")
    suspend fun detailItem(@Path("id") id: Int): ApiResponse<DataItem>

    @POST("shop/purchase")
    suspend fun beliItem(@Body body: RequestPurchase): ApiResponse<DataPurchaseResult>

    @GET("inventory")
    suspend fun daftarInventori(
        @Query("category") kategori: String? = null,
        @Query("q") kueri: String? = null
    ): ApiResponse<List<DataInventoryItem>>

    @PUT("inventory/{id}")
    suspend fun ubahJumlahInventori(
        @Path("id") id: Int,
        @Body body: RequestUpdateQuantity
    ): ApiResponse<JsonElement>

    @DELETE("inventory/{id}")
    suspend fun hapusInventori(@Path("id") id: Int): ApiResponse<JsonElement>

    // ----- Reward
    @GET("rewards")
    suspend fun daftarReward(
        @Query("status") status: String? = null,
        @Query("q") kueri: String? = null,
        @Query("include_inactive") semua: Boolean? = null
    ): ApiResponse<List<DataReward>>

    @POST("rewards/{id}/claim")
    suspend fun klaimReward(@Path("id") id: Int): ApiResponse<DataClaimResult>

    // ----- Admin: pengguna
    @GET("users")
    suspend fun daftarPengguna(@Query("q") kueri: String? = null): ApiResponse<List<DataUser>>

    @GET("users")
    suspend fun daftarPengguna(
        @Query("q") kueri: String? = null,
        @Query("limit") batas: Int? = null
    ): ApiResponse<List<DataUser>>

    @PUT("users/{id}/role")
    suspend fun ubahPeran(@Path("id") id: Int, @Body body: RequestRole): ApiResponse<DataUser>

    @DELETE("users/{id}")
    suspend fun hapusPengguna(@Path("id") id: Int): ApiResponse<JsonElement>

    // ----- Admin: spesies
    @POST("species")
    suspend fun buatSpesies(@Body body: RequestSpecies): ApiResponse<DataSpecies>

    @PUT("species/{id}")
    suspend fun ubahSpesies(@Path("id") id: Int, @Body body: RequestSpecies): ApiResponse<DataSpecies>

    @DELETE("species/{id}")
    suspend fun hapusSpesies(@Path("id") id: Int): ApiResponse<JsonElement>

    // ----- Admin: item
    @POST("items")
    suspend fun buatItem(@Body body: RequestItem): ApiResponse<DataItem>

    @PUT("items/{id}")
    suspend fun ubahItem(@Path("id") id: Int, @Body body: RequestItem): ApiResponse<DataItem>

    @DELETE("items/{id}")
    suspend fun hapusItem(@Path("id") id: Int): ApiResponse<DataDeleteMode>

    // ----- Admin: reward
    @POST("rewards")
    suspend fun buatReward(@Body body: RequestReward): ApiResponse<DataReward>

    @PUT("rewards/{id}")
    suspend fun ubahReward(@Path("id") id: Int, @Body body: RequestReward): ApiResponse<DataReward>

    @PUT("rewards/{id}")
    suspend fun aturAktifReward(
        @Path("id") id: Int,
        @Body body: RequestSetRewardActive
    ): ApiResponse<DataReward>

    @DELETE("rewards/{id}")
    suspend fun hapusReward(@Path("id") id: Int): ApiResponse<DataDeleteMode>
}