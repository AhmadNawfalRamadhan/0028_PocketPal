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
import com.example.pocketpal.suara.EfekSuaraNavigasi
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
import com.example.pocketpal.view.HalamanDetailItem
import com.example.pocketpal.view.HalamanInventori
import com.example.pocketpal.view.HalamanToko
import com.example.pocketpal.view.HalamanAdmin
import com.example.pocketpal.view.HalamanAdminItem
import com.example.pocketpal.view.HalamanAdminPengguna
import com.example.pocketpal.view.HalamanAdminReward
import com.example.pocketpal.view.HalamanAdminSpesies
import com.example.pocketpal.view.HalamanJurnal
import com.example.pocketpal.view.HalamanLaporan
import com.example.pocketpal.view.HalamanOnboarding
import com.example.pocketpal.view.HalamanProfil
import com.example.pocketpal.view.HalamanReward

@Composable
fun AplikasiPocketPalUI(
    navController: NavHostController = rememberNavController(),
    sesi: SesiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    EfekSuaraNavigasi(
        navController = navController,
        rutaTab = setOf(
            DestinasiHome.route, DestinasiDaftarHewan.route, DestinasiToko.route,
            DestinasiInventori.route, DestinasiProfil.route
        ),
        abaikan = setOf(DestinasiSplash.route, DestinasiLogin.route, DestinasiRegister.route)
    )

    val sudahLogin by sesi.sudahLogin.collectAsStateWithLifecycle()
    val sudahOnboarding by sesi.sudahOnboarding.collectAsStateWithLifecycle()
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
            sudahOnboarding = sudahOnboarding,
            onSelesaiOnboarding = sesi::selesaiOnboarding,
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
    sudahOnboarding: Boolean?,
    onSelesaiOnboarding: () -> Unit,
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier

) {
    NavHost(
        navController = navController,
        startDestination = GrafNavigasi.AUTH,
        modifier = modifier
    ) {
        grafAutentikasi(navController, sudahLogin, sudahOnboarding, onSelesaiOnboarding)
        grafUtama(navController, peran, onKeluar)
    }
}

private fun NavGraphBuilder.grafAutentikasi(
    navController: NavHostController,
    sudahLogin: Boolean?,
    sudahOnboarding: Boolean?,
    onSelesaiOnboarding: () -> Unit
) {
    navigation(startDestination = DestinasiSplash.route, route = GrafNavigasi.AUTH) {
        composable(DestinasiSplash.route) {
            HalamanSplash(
                sudahLogin = sudahLogin,
                sudahOnboarding = sudahOnboarding,
                keHome = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(GrafNavigasi.AUTH) { inclusive = true }
                    }
                },
                keOnboarding = {
                    navController.navigate(DestinasiOnboarding.route) {
                        popUpTo(DestinasiSplash.route) { inclusive = true }
                    }
                },
                keLogin = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(DestinasiSplash.route) { inclusive = true }
                    }
                }
            )
        }
        composable(DestinasiOnboarding.route) {
            HalamanOnboarding(
                onSelesai = {
                    onSelesaiOnboarding()
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(DestinasiOnboarding.route) { inclusive = true }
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
        composable(DestinasiHome.route) {
            HalamanHome(
                onBukaHewan = { id -> navController.navigate(DestinasiDetailHewan.buatRute(id)) },
                onAdopsi = { navController.navigate(DestinasiAdopsiHewan.route) },
                onKeReward = { navController.navigate(DestinasiReward.route) },
                onKeToko = { navController.pindahTab(DestinasiToko.route) }
            )
        }
        composable(DestinasiDaftarHewan.route) {
            HalamanDaftarHewan(
                onAdopsi = { navController.navigate(DestinasiAdopsiHewan.route) },
                onBukaHewan = { id -> navController.navigate(DestinasiDetailHewan.buatRute(id)) }
            )
        }
        composable(DestinasiToko.route) {
            HalamanToko(
                onBukaItem = { id -> navController.navigate(DestinasiDetailItem.buatRute(id)) }
            )
        }
        composable(DestinasiInventori.route) {
            HalamanInventori(onKeToko = { navController.pindahTab(DestinasiToko.route) })
        }
        composable(DestinasiProfil.route) {
            HalamanProfil(
                onKeluar = onKeluar,
                onKeReward = { navController.navigate(DestinasiReward.route) },
                onKeLaporan = { navController.navigate(DestinasiLaporan.route) }
            )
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
            HalamanJurnal(onKembali = kembali)
        }
        composable(DestinasiDetailItem.route, arguments = argItem) {
            HalamanDetailItem(
                onKembali = kembali,
                onKeInventori = { navController.pindahTab(DestinasiInventori.route) }
            )
        }
        composable(DestinasiReward.route) { HalamanReward(onKembali = kembali) }
        composable(DestinasiLaporan.route) { HalamanLaporan(onKembali = kembali) }

        // ----- Rute Admin: dijaga peran
        composable(DestinasiAdmin.route) {
            PenjagaAdmin(peran, navController) {
                HalamanAdmin(
                    onKeSpesies = { navController.navigate(DestinasiAdminSpesies.route) },
                    onKeItem = { navController.navigate(DestinasiAdminItem.route) },
                    onKeReward = { navController.navigate(DestinasiAdminReward.route) },
                    onKePengguna = { navController.navigate(DestinasiAdminPengguna.route) }
                )
            }
        }
        composable(DestinasiAdminSpesies.route) {
            PenjagaAdmin(peran, navController) { HalamanAdminSpesies(onKembali = kembali) }
        }
        composable(DestinasiAdminItem.route) {
            PenjagaAdmin(peran, navController) { HalamanAdminItem(onKembali = kembali) }
        }
        composable(DestinasiAdminReward.route) {
            PenjagaAdmin(peran, navController) { HalamanAdminReward(onKembali = kembali) }
        }
        composable(DestinasiAdminPengguna.route) {
            PenjagaAdmin(peran, navController) { HalamanAdminPengguna(onKembali = kembali) }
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