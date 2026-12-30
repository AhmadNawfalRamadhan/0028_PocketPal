package com.example.pocketpal.view.komponen

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID"))

/** Mengubah waktu ISO dari server (UTC) ke waktu lokal perangkat. Gagal parse: tampilkan apa adanya. */
fun formatWaktu(iso: String): String = runCatching {
    Instant.parse(iso).atZone(ZoneId.systemDefault()).format(FORMAT)
}.recoverCatching {
    LocalDateTime.parse(iso.replace(' ', 'T')).atOffset(ZoneOffset.UTC)
        .atZoneSameInstant(ZoneId.systemDefault()).format(FORMAT)
}.getOrDefault(iso)