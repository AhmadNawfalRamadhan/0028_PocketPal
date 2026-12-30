package com.example.pocketpal.view.komponen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.example.pocketpal.suara.LocalSuara
import com.example.pocketpal.suara.Suara
import com.example.pocketpal.ui.theme.BentukMiring
import com.example.pocketpal.ui.theme.bayanganKeras

@Composable
fun BannerMiring(teks: String, modifier: Modifier = Modifier) {
    val skema = MaterialTheme.colorScheme
    Box(
        modifier
            .semantics { heading() }
            .rotate(-2f)
            .clip(BentukMiring(14.dp))
            .background(skema.primary)
            .padding(horizontal = 28.dp, vertical = 8.dp)
    ) {
        Text(text = teks, style = MaterialTheme.typography.headlineMedium, color = skema.onPrimary)
    }
}

@Composable
fun ChipMiring(
    teks: String,
    modifier: Modifier = Modifier,
    gaya: TextStyle = MaterialTheme.typography.labelMedium
) {
    val skema = MaterialTheme.colorScheme
    Box(
        modifier
            .clip(BentukMiring(8.dp))
            .background(skema.primary)
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Text(text = teks, style = gaya, color = skema.onPrimary)
    }
}

@Composable
fun PesanError(teks: String, modifier: Modifier = Modifier) {
    val skema = MaterialTheme.colorScheme
    Box(
        modifier
            .padding(top = 6.dp, start = 10.dp)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .clip(BentukMiring(6.dp))
            .background(skema.primary)
            .padding(horizontal = 14.dp, vertical = 4.dp)
    ) {
        Text(text = teks, style = MaterialTheme.typography.bodySmall, color = skema.onPrimary)
    }
}

@Composable
fun TombolMiring(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    memuat: Boolean = false,
    aktif: Boolean = true
) {
    val skema = MaterialTheme.colorScheme
    val suara = LocalSuara.current
    Surface(
        onClick = { suara?.putar(Suara.KLIK); onClick() },
        enabled = aktif && !memuat,
        modifier = modifier.heightIn(min = 48.dp),
        shape = BentukMiring(10.dp),
        color = if (aktif) skema.primary else skema.onSurface.copy(alpha = 0.12f),
        contentColor = if (aktif) skema.onPrimary else skema.onSurface.copy(alpha = 0.38f)
    ) {
        Box(
            Modifier.padding(horizontal = 28.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            if (memuat) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = LocalContentColor.current,
                    strokeWidth = 2.dp
                )
            } else {
                Text(text = teks, style = MaterialTheme.typography.labelLarge)
            }
        }
    }

}

@Composable
fun PilihanMiring(
    teks: String,
    terpilih: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val skema = MaterialTheme.colorScheme
    val bentuk = BentukMiring(8.dp)
    val suara = LocalSuara.current
    Box(
        modifier
            .heightIn(min = 48.dp)
            .clip(bentuk)
            .background(if (terpilih) skema.primary else skema.surface)
            .border(2.dp, skema.outline, bentuk)
            .selectable(
                selected = terpilih,
                onClick = { if (!terpilih) suara?.putar(Suara.PILIH); onClick() },
                role = Role.RadioButton
            )
            .padding(horizontal = 18.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = teks,
            style = MaterialTheme.typography.labelMedium,
            color = if (terpilih) skema.onPrimary else skema.onSurface
        )
    }
}

@Composable
fun PanelMiring(
    modifier: Modifier = Modifier,
    terpilih: Boolean = false,
    onClick: (() -> Unit)? = null,
    konten: @Composable ColumnScope.() -> Unit
) {
    val skema = MaterialTheme.colorScheme
    val bentuk = BentukMiring(12.dp)
    val isi = if (terpilih) skema.onPrimary else skema.onSurface

    var dasar = modifier
        .padding(end = 5.dp, bottom = 5.dp)
        .bayanganKeras(bentuk, skema.primary, 5.dp)
        .clip(bentuk)
        .background(if (terpilih) skema.primary else skema.surface)
        .border(2.dp, if (terpilih) skema.primary else skema.outline, bentuk)
    if (onClick != null) dasar = dasar.clickable(role = Role.Button, onClick = onClick)

    CompositionLocalProvider(LocalContentColor provides isi) {
        Column(dasar.padding(horizontal = 24.dp, vertical = 14.dp), content = konten)
    }
}