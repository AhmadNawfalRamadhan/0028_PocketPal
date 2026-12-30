package com.example.pocketpal.view.komponen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.pocketpal.R

@Composable
fun TampilanMemuat(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun TampilanKosong(
    modifier: Modifier = Modifier,
    pesan: String = stringResource(R.string.data_kosong),
    labelAksi: String? = null,
    onAksi: (() -> Unit)? = null
) {
    Column(
        modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(pesan, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        if (labelAksi != null && onAksi != null) {
            TombolMiring(teks = labelAksi, onClick = onAksi)
        }
    }
}

@Composable
fun TampilanError(pesan: String, onCoba: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            pesan,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        TombolMiring(teks = stringResource(R.string.coba_lagi), onClick = onCoba)
    }
}