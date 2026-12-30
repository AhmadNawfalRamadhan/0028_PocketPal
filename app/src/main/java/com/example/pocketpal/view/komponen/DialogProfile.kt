package com.example.pocketpal.view.komponen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pocketpal.R
import com.example.pocketpal.suara.EfekSuaraDialog
import com.example.pocketpal.viewmodel.ValidasiInput

@Composable
fun DialogUbahProfil(
    usernameAwal: String,
    emailAwal: String,
    onSimpan: (String, String) -> Unit,
    onBatal: () -> Unit
) {
    var username by rememberSaveable { mutableStateOf(usernameAwal) }
    var email by rememberSaveable { mutableStateOf(emailAwal) }
    var kirim by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(stringResource(R.string.ubah_profil)) },
        text = {
            EfekSuaraDialog()
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                KolomTeks(
                    nilai = username,
                    onNilaiBerubah = { username = it },
                    label = stringResource(R.string.username),
                    error = if (kirim) ValidasiInput.username(username) else null
                )
                KolomTeks(
                    nilai = email,
                    onNilaiBerubah = { email = it },
                    label = stringResource(R.string.email),
                    jenisKeyboard = KeyboardType.Email,
                    error = if (kirim) ValidasiInput.email(email) else null
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                kirim = true
                if (ValidasiInput.username(username) == null && ValidasiInput.email(email) == null) {
                    onSimpan(username, email)
                }
            }) { Text(stringResource(R.string.simpan)) }
        },
        dismissButton = {
            TextButton(onClick = onBatal) { Text(stringResource(R.string.batal)) }
        }
    )
}

@Composable
fun DialogGantiPassword(
    onSimpan: (lama: String, baru: String) -> Unit,
    onBatal: () -> Unit
) {
    var lama by rememberSaveable { mutableStateOf("") }
    var baru by rememberSaveable { mutableStateOf("") }
    var konfirmasi by rememberSaveable { mutableStateOf("") }
    var kirim by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(stringResource(R.string.ganti_password)) },
        text = {
            EfekSuaraDialog()
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                KolomTeks(
                    nilai = lama,
                    onNilaiBerubah = { lama = it },
                    label = stringResource(R.string.password_lama),
                    sandi = true,
                    error = if (kirim) ValidasiInput.wajib(lama) else null
                )
                KolomTeks(
                    nilai = baru,
                    onNilaiBerubah = { baru = it },
                    label = stringResource(R.string.password_baru),
                    sandi = true,
                    error = if (kirim) ValidasiInput.password(baru) else null
                )
                KolomTeks(
                    nilai = konfirmasi,
                    onNilaiBerubah = { konfirmasi = it },
                    label = stringResource(R.string.konfirmasi_password),
                    sandi = true,
                    error = if (kirim) ValidasiInput.konfirmasi(baru, konfirmasi) else null
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                kirim = true
                val valid = ValidasiInput.wajib(lama) == null &&
                        ValidasiInput.password(baru) == null &&
                        ValidasiInput.konfirmasi(baru, konfirmasi) == null
                if (valid) onSimpan(lama, baru)
            }) { Text(stringResource(R.string.simpan)) }
        },
        dismissButton = {
            TextButton(onClick = onBatal) { Text(stringResource(R.string.batal)) }
        }
    )
}