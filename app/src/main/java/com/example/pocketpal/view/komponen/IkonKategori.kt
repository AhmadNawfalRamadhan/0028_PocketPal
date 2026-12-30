package com.example.pocketpal.view.komponen

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.ui.graphics.vector.ImageVector

fun ikonKategori(kode: String): ImageVector = when (kode) {
    "FOOD" -> Icons.Filled.Restaurant
    "TOY" -> Icons.Filled.SportsEsports
    "HYGIENE" -> Icons.Filled.CleaningServices
    "SPECIAL" -> Icons.Filled.AutoAwesome
    else -> Icons.Filled.Inventory2
}