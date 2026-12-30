package com.example.pocketpal.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketpal.R
import com.example.pocketpal.view.komponen.BannerMiring
import com.example.pocketpal.view.komponen.KolomTeks
import com.example.pocketpal.view.komponen.LogoPocketPal
import com.example.pocketpal.view.komponen.PesanError
import com.example.pocketpal.view.komponen.TombolMiring
import com.example.pocketpal.viewmodel.AuthViewModel
import com.example.pocketpal.viewmodel.PenyediaViewModel
import com.example.pocketpal.viewmodel.ValidasiInput

@Composable
fun HalamanRegister(
    onTerdaftar: () -> Unit,
    onKeLogin: () -> Unit,
    viewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var konfirmasi by rememberSaveable { mutableStateOf("") }
    var sudahKirim by rememberSaveable { mutableStateOf(false) }

    val errUser = if (sudahKirim) ValidasiInput.username(username) else null
    val errEmail = if (sudahKirim) ValidasiInput.email(email) else null
    val errPass = if (sudahKirim) ValidasiInput.password(password) else null
    val errKonf = if (sudahKirim) ValidasiInput.konfirmasi(password, konfirmasi) else null

    fun kirim() {
        sudahKirim = true
        if (ValidasiInput.username(username) == null && ValidasiInput.email(email) == null &&
            ValidasiInput.password(password) == null &&
            ValidasiInput.konfirmasi(password, konfirmasi) == null
        ) {
            viewModel.daftar(username, email, password, konfirmasi)
        }
    }

    LaunchedEffect(state.berhasil) {
        if (state.berhasil) {
            viewModel.konsumsiBerhasil()
            Toast.makeText(context, R.string.sukses_daftar, Toast.LENGTH_SHORT).show()
            onTerdaftar()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.Start
    ) {
        LogoPocketPal(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            ukuran = 64.dp,
            tampilkanNama = false
        )
        BannerMiring(stringResource(R.string.judul_register))

        KolomTeks(username, { username = it }, stringResource(R.string.username), error = errUser)
        KolomTeks(
            email, { email = it }, stringResource(R.string.email),
            error = errEmail, jenisKeyboard = KeyboardType.Email
        )
        KolomTeks(
            password, { password = it }, stringResource(R.string.password),
            error = errPass, sandi = true
        )
        KolomTeks(
            konfirmasi, { konfirmasi = it }, stringResource(R.string.konfirmasi_password),
            error = errKonf, sandi = true, aksiIme = ImeAction.Done, onSelesai = ::kirim
        )

        state.error?.let { PesanError(it) }

        TombolMiring(
            teks = stringResource(R.string.tombol_daftar),
            onClick = ::kirim,
            memuat = state.memuat,
            modifier = Modifier.fillMaxWidth()
        )

        TextButton(
            onClick = onKeLogin,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = stringResource(R.string.ke_login),
                textDecoration = TextDecoration.Underline
            )
        }
    }
}