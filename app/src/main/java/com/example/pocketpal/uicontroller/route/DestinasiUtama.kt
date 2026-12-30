package com.example.pocketpal.uicontroller.route

import com.example.pocketpal.R

object DestinasiHome : DestinasiNavigasi {
    override val route = "home"
    override val titleRes = R.string.nav_home
}

object DestinasiDaftarHewan : DestinasiNavigasi {
    override val route = "pets"
    override val titleRes = R.string.nav_hewan
}

object DestinasiAdopsiHewan : DestinasiNavigasi {
    override val route = "pets/adopt"
    override val titleRes = R.string.judul_adopsi
}

object DestinasiDetailHewan : DestinasiNavigasi {
    override val route = "pets/{petId}"
    override val titleRes = R.string.judul_detail_hewan
    const val ARG_ID = "petId"
    fun buatRute(id: Int) = "pets/$id"
}

object DestinasiEditHewan : DestinasiNavigasi {
    override val route = "pets/{petId}/edit"
    override val titleRes = R.string.judul_edit_hewan
    fun buatRute(id: Int) = "pets/$id/edit"
}

object DestinasiJurnal : DestinasiNavigasi {
    override val route = "pets/{petId}/journal"
    override val titleRes = R.string.judul_jurnal
    fun buatRute(id: Int) = "pets/$id/journal"
}

object DestinasiToko : DestinasiNavigasi {
    override val route = "shop"
    override val titleRes = R.string.nav_toko
}

object DestinasiDetailItem : DestinasiNavigasi {
    override val route = "shop/{itemId}"
    override val titleRes = R.string.judul_detail_item
    const val ARG_ID = "itemId"
    fun buatRute(id: Int) = "shop/$id"
}

object DestinasiInventori : DestinasiNavigasi {
    override val route = "inventory"
    override val titleRes = R.string.nav_inventori
}

object DestinasiReward : DestinasiNavigasi {
    override val route = "rewards"
    override val titleRes = R.string.judul_reward
}

object DestinasiProfil : DestinasiNavigasi {
    override val route = "profile"
    override val titleRes = R.string.nav_profil
}

object DestinasiLaporan : DestinasiNavigasi {
    override val route = "reports"
    override val titleRes = R.string.judul_laporan
}