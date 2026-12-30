package com.example.pocketpal.uicontroller

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pocketpal.modeldata.Role
import com.example.pocketpal.uicontroller.route.*
import com.example.pocketpal.view.HalamanAdopsi
import com.example.pocketpal.view.HalamanDaftarHewan
import com.example.pocketpal.view.HalamanDetailHewan
import com.example.pocketpal.view.HalamanHome
import com.example.pocketpal.view.HalamanLogin
import com.example.pocketpal.view.HalamanPlaceholder
import com.example.pocketpal.view.HalamanRegister
import com.example.pocketpal.view.HalamanSplash
import com.example.pocketpal.view.komponen.TampilanMemuat
import com.example.pocketpal.viewmodel.PenyediaViewModel
import com.example.pocketpal.viewmodel.SesiViewModel

@Composable
fun AplikasiPocketPalUI(
    navController: NavHostController = rememberNavController(),
    sesi: SesiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val sudahLogin by sesi.sudahLogin.collectAsStateWithLifecycle()
    val peran by sesi.peran.collectAsStateWithLifecycle()
    val backStack by navController.currentBackStackEntryAsState()
    val tujuan = backStack?.destination

    // Sesi hilang (logout atau refresh gagal) saat di graf utama -> paksa ke Login
    LaunchedEffect(sudahLogin) {
        if (sudahLogin == false) {
            val diUtama = navController.currentBackStackEntry?.destination?.hierarchy
                ?.any { it.route == GrafNavigasi.UTAMA } == true
            if (diUtama) {
                navController.navigate(DestinasiLogin.route) {
                    popUpTo(GrafNavigasi.UTAMA) { inclusive = true }
                }
            }
        }
    }

    val daftarTab = remember(peran) { daftarTabUntuk(peran) }
    val tampilBilah = daftarTab.any { tab ->
        tujuan?.hierarchy?.any { it.route == tab.route } == true
    }

    Scaffold(
        bottomBar = {
            if (tampilBilah) {
                BilahBawah(daftarTab, tujuan) { route -> navController.pindahTab(route) }
            }
        }
    ) { padding ->
        HostNavigasi(
            navController = navController,
            peran = peran,
            sudahLogin = sudahLogin,
            onKeluar = sesi::keluar,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding)
        )
    }
}

/** Pindah tab tanpa menumpuk backstack, state tab dipulihkan. */
private fun NavHostController.pindahTab(route: String) {
    navigate(route) {
        popUpTo(DestinasiHome.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    peran: Role?,
    sudahLogin: Boolean?,
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = GrafNavigasi.AUTH,
        modifier = modifier
    ) {
        grafAutentikasi(navController, sudahLogin)
        grafUtama(navController, peran, onKeluar)
    }
}

private fun NavGraphBuilder.grafAutentikasi(
    navController: NavHostController,
    sudahLogin: Boolean?
) {
    navigation(startDestination = DestinasiSplash.route, route = GrafNavigasi.AUTH) {
        composable(DestinasiSplash.route) {
            HalamanSplash(
                sudahLogin = sudahLogin,
                keHome = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(GrafNavigasi.AUTH) { inclusive = true }
                    }
                },
                keLogin = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(DestinasiSplash.route) { inclusive = true }
                    }
                }
            )
        }
        composable(DestinasiLogin.route) {
            HalamanLogin(
                onLoginBerhasil = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(GrafNavigasi.AUTH) { inclusive = true }
                    }
                },
                onKeRegister = { navController.navigate(DestinasiRegister.route) }
            )
        }
        composable(DestinasiRegister.route) {
            HalamanRegister(
                onTerdaftar = { navController.popBackStack() },
                onKeLogin = { navController.popBackStack() }
            )
        }
    }
}

private fun NavGraphBuilder.grafUtama(
    navController: NavHostController,
    peran: Role?,
    onKeluar: () -> Unit
) {
    val argHewan = listOf(navArgument(DestinasiDetailHewan.ARG_ID) { type = NavType.IntType })
    val argItem = listOf(navArgument(DestinasiDetailItem.ARG_ID) { type = NavType.IntType })
    val kembali = { navController.popBackStack(); Unit }

    navigation(startDestination = DestinasiHome.route, route = GrafNavigasi.UTAMA) {

        // ----- Tab utama
        composable(DestinasiHome.route) { HalamanHome(peran = peran, onKeluar = onKeluar) }
        composable(DestinasiDaftarHewan.route) {
            HalamanDaftarHewan(
                onAdopsi = { navController.navigate(DestinasiAdopsiHewan.route) },
                onBukaHewan = { id -> navController.navigate(DestinasiDetailHewan.buatRute(id)) }
            )
        }
        composable(DestinasiToko.route) {
            HalamanPlaceholder(stringResource(DestinasiToko.titleRes))
        }
        composable(DestinasiInventori.route) {
            HalamanPlaceholder(stringResource(DestinasiInventori.titleRes))
        }
        composable(DestinasiProfil.route) {
            HalamanPlaceholder(stringResource(DestinasiProfil.titleRes))
        }

        // ----- Layar turunan
        composable(DestinasiAdopsiHewan.route) {
            HalamanAdopsi(
                onKembali = kembali,
                onBerhasil = { id ->
                    navController.navigate(DestinasiDetailHewan.buatRute(id)) {
                        popUpTo(DestinasiAdopsiHewan.route) { inclusive = true }
                    }
                }
            )
        }
        composable(DestinasiDetailHewan.route, arguments = argHewan) {
            HalamanDetailHewan(
                onKembali = kembali,
                onKeJurnal = { id -> navController.navigate(DestinasiJurnal.buatRute(id)) },
                onKeToko = { navController.pindahTab(DestinasiToko.route) }
            )
        }
        composable(DestinasiEditHewan.route, arguments = argHewan) {
            HalamanPlaceholder(stringResource(DestinasiEditHewan.titleRes), kembali)
        }
        composable(DestinasiJurnal.route, arguments = argHewan) {
            HalamanPlaceholder(stringResource(DestinasiJurnal.titleRes), kembali)
        }
        composable(DestinasiDetailItem.route, arguments = argItem) {
            HalamanPlaceholder(stringResource(DestinasiDetailItem.titleRes), kembali)
        }
        composable(DestinasiReward.route) {
            HalamanPlaceholder(stringResource(DestinasiReward.titleRes), kembali)
        }
        composable(DestinasiLaporan.route) {
            HalamanPlaceholder(stringResource(DestinasiLaporan.titleRes), kembali)
        }

        // ----- Rute Admin: dijaga peran
        composable(DestinasiAdmin.route) {
            PenjagaAdmin(peran, navController) {
                HalamanPlaceholder(stringResource(DestinasiAdmin.titleRes))
            }
        }
        composable(DestinasiAdminSpesies.route) {
            PenjagaAdmin(peran, navController) {
                HalamanPlaceholder(stringResource(DestinasiAdminSpesies.titleRes), kembali)
            }
        }
        composable(DestinasiAdminItem.route) {
            PenjagaAdmin(peran, navController) {
                HalamanPlaceholder(stringResource(DestinasiAdminItem.titleRes), kembali)
            }
        }
        composable(DestinasiAdminReward.route) {
            PenjagaAdmin(peran, navController) {
                HalamanPlaceholder(stringResource(DestinasiAdminReward.titleRes), kembali)
            }
        }
        composable(DestinasiAdminPengguna.route) {
            PenjagaAdmin(peran, navController) {
                HalamanPlaceholder(stringResource(DestinasiAdminPengguna.titleRes), kembali)
            }
        }
    }
}

/** Non-Admin yang mencapai rute Admin dialihkan ke Home. Penegakan sebenarnya tetap di server. */
@Composable
private fun PenjagaAdmin(
    peran: Role?,
    navController: NavHostController,
    konten: @Composable () -> Unit
) {
    when (peran) {
        Role.ADMIN -> konten()
        null -> TampilanMemuat()
        else -> LaunchedEffect(Unit) {
            navController.navigate(DestinasiHome.route) {
                popUpTo(DestinasiHome.route)
                launchSingleTop = true
            }
        }
    }
}