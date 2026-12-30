package com.example.pocketpal.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Untuk font sendiri: taruh .ttf di res/font lalu ganti menjadi FontFamily(Font(R.font.nama_font))
val FontJudul: FontFamily = FontFamily.SansSerif

private fun gayaJudul(ukuran: Int, tinggiBaris: Int) = TextStyle(
    fontFamily = FontJudul,
    fontWeight = FontWeight.Bold,
    fontStyle = FontStyle.Italic,
    fontSize = ukuran.sp,
    lineHeight = tinggiBaris.sp,
    letterSpacing = 0.sp
)

private fun gayaIsi(ukuran: Int, tinggiBaris: Int) = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Normal,
    fontSize = ukuran.sp,
    lineHeight = tinggiBaris.sp
)

val Typography = Typography(
    displaySmall = gayaJudul(32, 38),
    headlineMedium = gayaJudul(26, 32),
    titleLarge = gayaJudul(22, 28),
    titleMedium = gayaJudul(17, 22),
    labelLarge = gayaJudul(18, 22),
    labelMedium = gayaJudul(13, 16),
    labelSmall = gayaJudul(11, 14),
    bodyLarge = gayaIsi(16, 24),
    bodyMedium = gayaIsi(14, 20),
    bodySmall = gayaIsi(12, 16)
)