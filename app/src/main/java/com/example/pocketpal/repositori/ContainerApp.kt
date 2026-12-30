package com.example.pocketpal.repositori

import android.app.Application
import android.content.Context
import com.example.pocketpal.BuildConfig
import com.example.pocketpal.apiservice.PembaruToken
import com.example.pocketpal.apiservice.PenyisipToken
import com.example.pocketpal.apiservice.ServiceApiAuth
import com.example.pocketpal.apiservice.ServiceApiPocketPal
import com.example.pocketpal.penyimpanan.ManajerEnkripsi
import com.example.pocketpal.penyimpanan.PenyimpanOnboarding
import com.example.pocketpal.penyimpanan.PenyimpanToken
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import com.example.pocketpal.penyimpanan.PenyimpananFile
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val penyimpanToken: PenyimpanToken
    val repositoryAuth: RepositoryAuth
    val repositoryHewan: RepositoryHewan
    val repositoryInventori: RepositoryInventori
    val repositoryToko: RepositoryToko
    val repositoryJurnal: RepositoryJurnal
    val repositoryReward: RepositoryReward
    val repositoryProfil: RepositoryProfil
    val repositoryAdmin: RepositoryAdmin
    val penyimpananFile: PenyimpananFile
    val penyimpanOnboarding: PenyimpanOnboarding
}


class DefaultContainerApp(private val context: Context) : ContainerApp {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private fun klienDasar(): OkHttpClient.Builder = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
                else HttpLoggingInterceptor.Level.NONE
                redactHeader("Authorization")
            }
        )

    private fun buatRetrofit(klien: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(klien)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    override val penyimpanToken: PenyimpanToken by lazy {
        PenyimpanToken(context, ManajerEnkripsi())
    }

    private val pemetaError: PemetaError by lazy { PemetaError(context, json) }

    // Klien polos (tanpa token): register, login, refresh
    private val serviceAuth: ServiceApiAuth by lazy {
        buatRetrofit(klienDasar().build()).create(ServiceApiAuth::class.java)
    }

    // Klien terproteksi: menempelkan token dan refresh otomatis saat 401
    private val klienTerproteksi: OkHttpClient by lazy {
        klienDasar()
            .addInterceptor(PenyisipToken(penyimpanToken))
            .authenticator(PembaruToken(penyimpanToken, serviceAuth))
            .build()
    }

    private val servicePocketPal: ServiceApiPocketPal by lazy {
        buatRetrofit(klienTerproteksi).create(ServiceApiPocketPal::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(serviceAuth, servicePocketPal, penyimpanToken, pemetaError)
    }

    override val repositoryHewan: RepositoryHewan by lazy {
        JaringanRepositoryHewan(servicePocketPal, pemetaError)
    }

    override val repositoryInventori: RepositoryInventori by lazy {
        JaringanRepositoryInventori(servicePocketPal, pemetaError)
    }

    override val repositoryToko: RepositoryToko by lazy {
        JaringanRepositoryToko(servicePocketPal, pemetaError)
    }

    override val repositoryJurnal: RepositoryJurnal by lazy {
        JaringanRepositoryJurnal(servicePocketPal, pemetaError)
    }

    override val repositoryReward: RepositoryReward by lazy {
        JaringanRepositoryReward(servicePocketPal, pemetaError)
    }

    override val repositoryProfil: RepositoryProfil by lazy {
        JaringanRepositoryProfil(servicePocketPal, pemetaError)
    }

    override val repositoryAdmin: RepositoryAdmin by lazy {
        JaringanRepositoryAdmin(servicePocketPal, pemetaError)
    }

    override val penyimpananFile: PenyimpananFile by lazy { PenyimpananFile(context) }

    override val penyimpanOnboarding: PenyimpanOnboarding by lazy { PenyimpanOnboarding(context) }
}

class AplikasiPocketPal : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(applicationContext)
    }
}