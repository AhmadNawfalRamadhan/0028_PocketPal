package com.example.pocketpal.view.komponen

import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pocketpal.R
import com.example.pocketpal.modeldata.ItemCategory

@StringRes
fun labelKategori(kode: String): Int = when (kode) {
    "FOOD" -> R.string.kategori_food
    "TOY" -> R.string.kategori_toy
    "HYGIENE" -> R.string.kategori_hygiene
    "SPECIAL" -> R.string.kategori_special
    else -> R.string.kategori_semua
}

@Composable
fun FilterKategori(
    terpilih: String?,
    onPilih: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PilihanMiring(
            teks = stringResource(R.string.kategori_semua),
            terpilih = terpilih == null,
            onClick = { onPilih(null) }
        )
        ItemCategory.entries.forEach { k ->
            PilihanMiring(
                teks = stringResource(labelKategori(k.code)),
                terpilih = terpilih == k.code,
                onClick = { onPilih(k.code) }
            )
        }
    }
}