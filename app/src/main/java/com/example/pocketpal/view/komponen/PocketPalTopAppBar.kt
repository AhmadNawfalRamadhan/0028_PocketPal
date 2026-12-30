package com.example.pocketpal.view.komponen

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.pocketpal.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PocketPalTopAppBar(
    judul: String,
    bisaKembali: Boolean,
    modifier: Modifier = Modifier,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    onKembali: () -> Unit = {}
) {
    val skema = MaterialTheme.colorScheme
    CenterAlignedTopAppBar(
        title = { Text(judul, style = MaterialTheme.typography.titleLarge) },
        modifier = modifier,
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = skema.primary,
            scrolledContainerColor = skema.primary,
            titleContentColor = skema.onPrimary,
            navigationIconContentColor = skema.onPrimary
        ),
        navigationIcon = {
            if (bisaKembali) {
                IconButton(onClick = onKembali) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.kembali)
                    )
                }
            }
        }
    )
}