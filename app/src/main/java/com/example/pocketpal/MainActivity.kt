package com.example.pocketpal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.pocketpal.ui.theme.PocketPalTheme
import com.example.pocketpal.uicontroller.AplikasiPocketPalUI

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PocketPalTheme {
                AplikasiPocketPalUI()
            }
        }
    }
}