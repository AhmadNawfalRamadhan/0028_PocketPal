package com.example.pocketpal.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pocketpal.R
import com.example.pocketpal.view.komponen.PocketPalTopAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanPlaceholder(judul: String, onKembali: (() -> Unit)? = null) {
    Scaffold(
        topBar = {
            PocketPalTopAppBar(
                judul = judul,
                bisaKembali = onKembali != null,
                onKembali = { onKembali?.invoke() }
            )
        }
    ) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding).padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(stringResource(R.string.placeholder_segera), style = MaterialTheme.typography.bodyLarge)
        }
    }
}