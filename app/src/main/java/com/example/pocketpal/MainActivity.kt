package com.example.pocketpal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import com.example.pocketpal.suara.LocalSuara
import com.example.pocketpal.suara.PengelolaSuara
import com.example.pocketpal.ui.theme.PocketPalTheme
import com.example.pocketpal.uicontroller.AplikasiPocketPalUI

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val suara = remember { PengelolaSuara(applicationContext) }
            DisposableEffect(Unit) { onDispose { suara.lepas() } }
            PocketPalTheme {
                CompositionLocalProvider(LocalSuara provides suara) {
                    AplikasiPocketPalUI()
                }
            }
        }
    }
}
