package com.example.pocketpal.uicontroller.route

import com.example.pocketpal.R

object DestinasiAdmin : DestinasiNavigasi {
    override val route = "admin"
    override val titleRes = R.string.nav_admin
}

object DestinasiAdminSpesies : DestinasiNavigasi {
    override val route = "admin/species"
    override val titleRes = R.string.judul_admin_spesies
}

object DestinasiAdminItem : DestinasiNavigasi {
    override val route = "admin/items"
    override val titleRes = R.string.judul_admin_item
}

object DestinasiAdminReward : DestinasiNavigasi {
    override val route = "admin/rewards"
    override val titleRes = R.string.judul_admin_reward
}

object DestinasiAdminPengguna : DestinasiNavigasi {
    override val route = "admin/users"
    override val titleRes = R.string.judul_admin_pengguna
}