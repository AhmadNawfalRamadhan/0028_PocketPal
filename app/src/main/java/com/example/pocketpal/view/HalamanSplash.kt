package com.example.pocketpal.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.pocketpal.view.komponen.TampilanMemuat

@Composable
fun HalamanSplash(
    sudahLogin: Boolean?,
    keHome: () -> Unit,
    keLogin: () -> Unit
) {
    LaunchedEffect(sudahLogin) {
        when (sudahLogin) {
            true -> keHome()
            false -> keLogin()
            null -> Unit
        }
    }
    TampilanMemuat()
}