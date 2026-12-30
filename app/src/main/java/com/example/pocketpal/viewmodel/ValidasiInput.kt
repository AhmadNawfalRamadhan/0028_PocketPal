package com.example.pocketpal.viewmodel

import android.util.Patterns
import androidx.annotation.StringRes
import com.example.pocketpal.R

object ValidasiInput {
    private val POLA_USERNAME = Regex("^[A-Za-z0-9_]{3,20}$")

    @StringRes fun wajib(v: String): Int? = if (v.isBlank()) R.string.err_wajib else null

    @StringRes fun username(v: String): Int? =
        if (POLA_USERNAME.matches(v)) null else R.string.err_username

    @StringRes fun email(v: String): Int? =
        if (Patterns.EMAIL_ADDRESS.matcher(v).matches()) null else R.string.err_email

    @StringRes fun password(v: String): Int? =
        if (v.length >= 8 && v.any { it.isLetter() } && v.any { it.isDigit() }) null
        else R.string.err_password

    @StringRes fun konfirmasi(p: String, k: String): Int? =
        if (p == k) null else R.string.err_konfirmasi

    @StringRes fun namaHewan(v: String): Int? =
        if (v.trim().length in 2..20) null else R.string.err_nama_hewan
}