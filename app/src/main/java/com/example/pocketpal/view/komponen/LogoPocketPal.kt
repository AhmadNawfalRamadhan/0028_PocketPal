package com.example.pocketpal.view.komponen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.pocketpal.R
import com.example.pocketpal.ui.theme.BentukMiring
import com.example.pocketpal.ui.theme.bayanganKeras

@Composable
fun LogoPocketPal(
    modifier: Modifier = Modifier,
    ukuran: Dp = 96.dp,
    tampilkanNama: Boolean = true
) {
    val skema = MaterialTheme.colorScheme
    val bentuk = BentukMiring(ukuran / 6)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(Modifier.padding(end = 6.dp, bottom = 6.dp)) {
            Surface(
                shape = bentuk,
                color = skema.primary,
                modifier = Modifier
                    .size(ukuran)
                    .bayanganKeras(bentuk, skema.surface, offset = 6.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Pets,
                        contentDescription = null,
                        tint = skema.onPrimary,
                        modifier = Modifier.size(ukuran * 0.58f)
                    )
                }
            }
        }
        if (tampilkanNama) {
            Text(
                text = stringResource(R.string.app_name).uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                color = skema.onBackground
            )
        }
    }
}