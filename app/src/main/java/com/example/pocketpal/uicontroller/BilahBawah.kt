package com.example.pocketpal.uicontroller

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import com.example.pocketpal.R
import com.example.pocketpal.modeldata.Role as PeranPengguna
import com.example.pocketpal.ui.theme.BentukMiring
import com.example.pocketpal.uicontroller.route.*

data class ItemTab(val route: String, @StringRes val label: Int, val ikon: ImageVector)

private val tabUser = listOf(
    ItemTab(DestinasiHome.route, R.string.nav_home, Icons.Filled.Home),
    ItemTab(DestinasiDaftarHewan.route, R.string.nav_hewan, Icons.Filled.Pets),
    ItemTab(DestinasiToko.route, R.string.nav_toko, Icons.Filled.Storefront),
    ItemTab(DestinasiInventori.route, R.string.nav_inventori, Icons.Filled.Inventory2),
    ItemTab(DestinasiProfil.route, R.string.nav_profil, Icons.Filled.Person)
)

private val tabAdmin = ItemTab(DestinasiAdmin.route, R.string.nav_admin, Icons.Filled.AdminPanelSettings)

fun daftarTabUntuk(peran: PeranPengguna?): List<ItemTab> =
    if (peran == PeranPengguna.ADMIN) tabUser + tabAdmin else tabUser

@Composable
fun BilahBawah(
    daftarTab: List<ItemTab>,
    tujuan: NavDestination?,
    onPilih: (String) -> Unit
) {
    val skema = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(skema.primary)
            .navigationBarsPadding()
            .height(64.dp)
            .selectableGroup()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        daftarTab.forEach { tab ->
            val terpilih = tujuan?.hierarchy?.any { it.route == tab.route } == true
            ItemBilah(
                tab = tab,
                terpilih = terpilih,
                latar = if (terpilih) skema.background else Color.Transparent,
                isi = if (terpilih) skema.primary else skema.onPrimary,
                onPilih = onPilih
            )
        }
    }
}

@Composable
private fun RowScope.ItemBilah(
    tab: ItemTab,
    terpilih: Boolean,
    latar: Color,
    isi: Color,
    onPilih: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .padding(horizontal = 2.dp)
            .clip(BentukMiring(8.dp))
            .background(latar)
            .selectable(selected = terpilih, onClick = { onPilih(tab.route) }, role = Role.Tab)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(tab.ikon, contentDescription = null, tint = isi, modifier = Modifier.size(22.dp))
        Text(
            text = stringResource(tab.label),
            style = MaterialTheme.typography.labelSmall,
            color = isi,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}