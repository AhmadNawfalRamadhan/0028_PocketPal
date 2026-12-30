package com.example.pocketpal.repositori

import android.content.Context
import com.example.pocketpal.R
import com.example.pocketpal.modeldata.ErrorResponse
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

class PemetaError(
    private val context: Context,
    private val json: Json
) {
    fun petakan(t: Throwable): String = when (t) {
        is HttpException -> {
            val isi = runCatching { t.response()?.errorBody()?.string() }.getOrNull()
            val respon = isi?.let {
                runCatching { json.decodeFromString<ErrorResponse>(it) }.getOrNull()
            }
            val rincian = respon?.errors?.mapNotNull { it.message }?.distinct()?.joinToString("\n")
            respon?.message?.takeIf { it.isNotBlank() }
                ?: rincian?.takeIf { it.isNotBlank() }
                ?: context.getString(R.string.err_server, t.code())
        }
        is IOException -> context.getString(R.string.err_jaringan)
        else -> context.getString(R.string.err_tak_terduga)
    }

    /** Bungkus pemanggilan jaringan menjadi Result. CancellationException tidak ditelan. */
    suspend fun <T> aman(blok: suspend () -> T): Result<T> = try {
        Result.success(blok())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Result.failure(Exception(petakan(e)))
    }
}