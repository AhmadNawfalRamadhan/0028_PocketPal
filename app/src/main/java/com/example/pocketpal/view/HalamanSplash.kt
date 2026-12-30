package com.example.pocketpal.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.pocketpal.view.komponen.TampilanMemuat

@Composable
fun HalamanSplash(
    sudahLogin: Boolean?,
    sudahOnboarding: Boolean?,
    keHome: () -> Unit,
    keOnboarding: () -> Unit,
    keLogin: () -> Unit
) {
    LaunchedEffect(sudahLogin, sudahOnboarding) {
        if (sudahLogin == null || sudahOnboarding == null) return@LaunchedEffect
        when {
            sudahLogin -> keHome()
            !sudahOnboarding -> keOnboarding()
            else -> keLogin()
        }
    }
    TampilanMemuat()
}