package com.example.pocketpal.view.komponen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.pocketpal.ui.theme.BentukMiring

/** Tombol teks yang terbaca di atas panel (warna isi mengikuti onSurface, bukan kuning). */
@Composable
fun TombolTeks(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    aktif: Boolean = true
) {
    TextButton(
        onClick = onClick,
        enabled = aktif,
        modifier = modifier,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
    ) {
        Text(teks, style = MaterialTheme.typography.labelLarge)
    }
}

/** Bar progres di atas panel. [fraksi] 0f sampai 1f. */
@Composable
fun BarProgres(fraksi: Float, modifier: Modifier = Modifier) {
    val skema = MaterialTheme.colorScheme
    Box(
        modifier
            .fillMaxWidth()
            .height(14.dp)
            .clip(BentukMiring(6.dp))
            .background(skema.primary)
            .padding(2.dp)
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraksi.coerceIn(0f, 1f))
                .clip(BentukMiring(4.dp))
                .background(skema.onPrimary)
        )
    }
}