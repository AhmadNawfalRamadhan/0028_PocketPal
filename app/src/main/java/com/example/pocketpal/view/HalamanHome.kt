package com.example.pocketpal.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pocketpal.R
import com.example.pocketpal.modeldata.Role
import com.example.pocketpal.view.komponen.BannerMiring
import com.example.pocketpal.view.komponen.ChipMiring
import com.example.pocketpal.view.komponen.TombolMiring

@Composable
fun HalamanHome(peran: Role?, onKeluar: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.Start
    ) {
        BannerMiring(stringResource(R.string.sambutan))
        ChipMiring(stringResource(R.string.label_peran, peran?.name ?: "-"))
        TombolMiring(
            teks = stringResource(R.string.keluar),
            onClick = onKeluar,
            modifier = Modifier.width(160.dp)
        )
    }
}