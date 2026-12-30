package com.example.pocketpal.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.pocketpal.R
import com.example.pocketpal.ui.theme.BentukMiring
import com.example.pocketpal.view.komponen.TombolMiring
import kotlinx.coroutines.launch

private data class HalamanIntro(val ikon: ImageVector, val judul: Int, val isi: Int)

private val daftarIntro = listOf(
    HalamanIntro(Icons.Filled.Pets, R.string.onboarding_judul_1, R.string.onboarding_isi_1),
    HalamanIntro(Icons.Filled.Restaurant, R.string.onboarding_judul_2, R.string.onboarding_isi_2),
    HalamanIntro(Icons.Filled.ShoppingCart, R.string.onboarding_judul_3, R.string.onboarding_isi_3)
)

@Composable
fun HalamanOnboarding(onSelesai: () -> Unit) {
    val pager = rememberPagerState(pageCount = { daftarIntro.size })
    val scope = rememberCoroutineScope()
    val terakhir = pager.currentPage == daftarIntro.lastIndex

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            if (!terakhir) {
                TextButton(onClick = onSelesai) {
                    Text(stringResource(R.string.onboarding_lewati))
                }
            } else {
                Box(Modifier.height(48.dp))
            }
        }

        HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { indeks ->
            val h = daftarIntro[indeks]
            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = BentukMiring(18.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(160.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = h.ikon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(84.dp)
                        )
                    }
                }
                Text(
                    text = stringResource(h.judul),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 32.dp)
                )
                Text(
                    text = stringResource(h.isi),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 12.dp, start = 8.dp, end = 8.dp)
                )
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(daftarIntro.size) { i ->
                val aktif = i == pager.currentPage
                Box(
                    Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (aktif) 12.dp else 8.dp)
                        .clip(CircleShape)
                        .background(
                            if (aktif) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                        )
                )
            }
        }

        TombolMiring(
            teks = stringResource(if (terakhir) R.string.onboarding_mulai else R.string.onboarding_lanjut),
            onClick = {
                if (terakhir) onSelesai()
                else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}