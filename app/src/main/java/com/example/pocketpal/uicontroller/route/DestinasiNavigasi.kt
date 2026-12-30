package com.example.pocketpal.uicontroller.route

interface DestinasiNavigasi {
    val route: String
    val titleRes: Int
}

object GrafNavigasi {
    const val AUTH = "graf_auth"
    const val UTAMA = "graf_utama"
}