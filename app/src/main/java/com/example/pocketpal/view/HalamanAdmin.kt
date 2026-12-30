package com.example.pocketpal.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pocketpal.R
import com.example.pocketpal.view.komponen.PocketPalTopAppBar
import com.example.pocketpal.view.komponen.TombolMiring

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanAdmin(
    onKeSpesies: () -> Unit,
    onKeItem: () -> Unit,
    onKeReward: () -> Unit,
    onKePengguna: () -> Unit
) {
    Scaffold(
        topBar = { PocketPalTopAppBar(stringResource(R.string.nav_admin), bisaKembali = false) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.menu_admin_info), style = MaterialTheme.typography.bodyMedium)
            TombolMiring(stringResource(R.string.judul_admin_spesies), onKeSpesies, Modifier.fillMaxWidth())
            TombolMiring(stringResource(R.string.judul_admin_item), onKeItem, Modifier.fillMaxWidth())
            TombolMiring(stringResource(R.string.judul_admin_reward), onKeReward, Modifier.fillMaxWidth())
            TombolMiring(stringResource(R.string.judul_admin_pengguna), onKePengguna, Modifier.fillMaxWidth())
        }
    }
}