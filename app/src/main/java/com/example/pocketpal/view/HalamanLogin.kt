package com.example.pocketpal.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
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
import androidx.compose.ui.text.style.TextAlign

@Composable
fun HalamanLogin(
    onLoginBerhasil: () -> Unit,
    onKeRegister: () -> Unit,
    viewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var identifier by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var sudahKirim by rememberSaveable { mutableStateOf(false) }

    val errId = if (sudahKirim) ValidasiInput.wajib(identifier) else null
    val errPass = if (sudahKirim) ValidasiInput.wajib(password) else null

    fun kirim() {
        sudahKirim = true
        if (ValidasiInput.wajib(identifier) == null && ValidasiInput.wajib(password) == null) {
            viewModel.masuk(identifier, password)
        }
    }

    LaunchedEffect(state.berhasil) {
        if (state.berhasil) {
            viewModel.konsumsiBerhasil()
            onLoginBerhasil()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LogoPocketPal(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 8.dp)
        )
        BannerMiring(stringResource(R.string.judul_login))
        Text(
            text = stringResource(R.string.tagline),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        KolomTeks(
            nilai = identifier,
            onNilaiBerubah = { identifier = it },
            label = stringResource(R.string.label_identifier),
            error = errId
        )
        KolomTeks(
            nilai = password,
            onNilaiBerubah = { password = it },
            label = stringResource(R.string.password),
            error = errPass,
            sandi = true,
            aksiIme = ImeAction.Done,
            onSelesai = ::kirim
        )

        state.error?.let { PesanError(it) }

        TombolMiring(
            teks = stringResource(R.string.tombol_masuk),
            onClick = ::kirim,
            memuat = state.memuat,
            modifier = Modifier.fillMaxWidth()
        )

        TextButton(
            onClick = onKeRegister,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = stringResource(R.string.ke_register),
                textDecoration = TextDecoration.Underline
            )
        }
    }
}