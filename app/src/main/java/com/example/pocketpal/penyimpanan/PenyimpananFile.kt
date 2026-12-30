package com.example.pocketpal.penyimpanan

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Penyimpanan file lokal di folder privat aplikasi (filesDir): laporan CSV dan foto profil. */
class PenyimpananFile(private val context: Context) {

    private val folderLaporan: File get() = File(context.filesDir, "laporan").apply { mkdirs() }
    private val folderFoto: File get() = File(context.filesDir, "foto").apply { mkdirs() }

    private fun berkasFoto(idPengguna: Int) = File(folderFoto, "profil_$idPengguna.jpg")

    // Mencegah akses di luar folder laporan
    private fun File.diFolderLaporan(): Boolean =
        runCatching { canonicalFile.parentFile == folderLaporan.canonicalFile }.getOrDefault(false)

    // ----- Laporan CSV

    suspend fun simpanLaporan(nama: String, isi: String): File = withContext(Dispatchers.IO) {
        val aman = nama.replace(Regex("[^A-Za-z0-9._-]"), "_")
        File(folderLaporan, aman).apply { writeText(isi, Charsets.UTF_8) }
    }

    suspend fun daftarLaporan(): List<File> = withContext(Dispatchers.IO) {
        folderLaporan.listFiles { f -> f.isFile && f.extension == "csv" }
            ?.sortedByDescending { it.lastModified() }
            .orEmpty()
    }

    suspend fun bacaLaporan(berkas: File): String? = withContext(Dispatchers.IO) {
        if (!berkas.diFolderLaporan()) null
        else runCatching { berkas.readText().take(MAKS_KARAKTER) }.getOrNull()
    }

    suspend fun hapusLaporan(berkas: File): Boolean = withContext(Dispatchers.IO) {
        berkas.diFolderLaporan() && berkas.delete()
    }

    // ----- Foto profil

    /** Menyalin gambar pilihan pengguna ke folder privat, diperkecil dan dikompres JPEG. */
    suspend fun simpanFoto(idPengguna: Int, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val batas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, batas)
            }
            var sampel = 1
            while (batas.outWidth / sampel > SISI_MAKS || batas.outHeight / sampel > SISI_MAKS) sampel *= 2

            val opsi = BitmapFactory.Options().apply { inSampleSize = sampel }
            val bitmap = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opsi)
            } ?: return@runCatching false

            berkasFoto(idPengguna).outputStream().use {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it)
            }
            bitmap.recycle()
            true
        }.getOrDefault(false)
    }

    suspend fun muatFoto(idPengguna: Int): ImageBitmap? = withContext(Dispatchers.IO) {
        val berkas = berkasFoto(idPengguna)
        if (berkas.exists()) BitmapFactory.decodeFile(berkas.path)?.asImageBitmap() else null
    }

    suspend fun hapusFoto(idPengguna: Int) {
        withContext(Dispatchers.IO) { berkasFoto(idPengguna).delete() }
    }

    private companion object {
        const val MAKS_KARAKTER = 30_000
        const val SISI_MAKS = 1024
    }
}