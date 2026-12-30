package com.example.pocketpal.uicontroller.route

import com.example.pocketpal.R

object DestinasiSplash : DestinasiNavigasi {
    override val route = "splash"
    override val titleRes = R.string.app_name
}

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val titleRes = R.string.judul_login
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val titleRes = R.string.judul_register
}

object DestinasiOnboarding : DestinasiNavigasi {
    override val route = "onboarding"
    override val titleRes = R.string.app_name
}