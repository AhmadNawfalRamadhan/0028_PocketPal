package com.example.pocketpal.suara

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.annotation.RawRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.example.pocketpal.R
import java.util.concurrent.ConcurrentHashMap

/** Semua efek suara aplikasi. Volume sudah disamakan (puncak sekitar 0,7). */
enum class Suara(@RawRes val res: Int, val volume: Float = 1f) {
    KLIK(R.raw.deck_ui_default_activation, 0.7f),
    PILIH(R.raw.deck_ui_navigation),
    TAB(R.raw.deck_ui_tab_transition_01, 0.75f),
    MASUK_DETAIL(R.raw.deck_ui_into_game_detail),
    KELUAR_DETAIL(R.raw.deck_ui_out_of_game_detail),
    MODAL_BUKA(R.raw.deck_ui_show_modal, 0.8f),
    MODAL_TUTUP(R.raw.deck_ui_hide_modal, 0.75f),
    TAMBAH(R.raw.deck_ui_slider_up),
    KURANG(R.raw.deck_ui_slider_down),
    AKTIF(R.raw.deck_ui_switch_toggle_on, 0.7f),
    NONAKTIF(R.raw.deck_ui_switch_toggle_off, 0.7f),
    INFO(R.raw.deck_ui_toast),
    PENCAPAIAN(R.raw.deck_ui_achievement_toast, 0.7f),
    GAGAL(R.raw.deck_ui_bumper_end_02, 0.7f),
    BELI(R.raw.deck_ui_misc_10),
    AKSI(R.raw.deck_ui_volume, 0.76f),
    TIDUR(R.raw.deck_ui_side_menu_fly_out),
    BANGUN(R.raw.deck_ui_side_menu_fly_in),
    MASUK_APP(R.raw.deck_ui_launch_game, 0.86f)
}

class PengelolaSuara(context: Context) {
    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences("pengaturan", Context.MODE_PRIVATE)

    private val kolam: SoundPool = SoundPool.Builder()
        .setMaxStreams(5)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val idSuara = HashMap<Suara, Int>()
    private val siap = ConcurrentHashMap.newKeySet<Int>()

    /** Bisa dipantau Compose, jadi Switch otomatis ikut berubah. */
    var aktif by mutableStateOf(prefs.getBoolean(KUNCI_AKTIF, true))
        private set

    init {
        kolam.setOnLoadCompleteListener { _, id, status -> if (status == 0) siap.add(id) }
        Suara.entries.forEach { idSuara[it] = kolam.load(app, it.res, 1) }
    }

    fun atur(nilai: Boolean) {
        aktif = nilai
        prefs.edit().putBoolean(KUNCI_AKTIF, nilai).apply()
    }

    fun putar(suara: Suara) {
        if (!aktif) return
        val id = idSuara[suara] ?: return
        if (id !in siap) return
        kolam.play(id, suara.volume, suara.volume, 1, 0, 1f)
    }

    fun lepas() = kolam.release()

    private companion object {
        const val KUNCI_AKTIF = "efek_suara"
    }
}

/** Null saat preview, jadi pemanggilan selalu ditulis `suara?.putar(...)`. */
val LocalSuara = staticCompositionLocalOf<PengelolaSuara?> { null }

/** Taruh di awal isi dialog: bunyi saat dialog muncul dan saat ditutup. */
@Composable
fun EfekSuaraDialog() {
    val suara = LocalSuara.current
    DisposableEffect(Unit) {
        suara?.putar(Suara.MODAL_BUKA)
        onDispose { suara?.putar(Suara.MODAL_TUTUP) }
    }
}

/**
 * Satu baris untuk semua perpindahan halaman.
 * Tab ke tab = TAB, ke halaman lain = MASUK_DETAIL, kembali ke tab = KELUAR_DETAIL.
 * Rute di [abaikan] (login, register, splash) tidak berbunyi.
 */
@Composable
fun EfekSuaraNavigasi(
    navController: NavController,
    rutaTab: Set<String>,
    abaikan: Set<String> = emptySet()
) {
    val suara = LocalSuara.current
    DisposableEffect(navController, suara) {
        var terakhir: String? = null
        val pendengar = NavController.OnDestinationChangedListener { _, tujuan, _ ->
            val baru = tujuan.route
            val lama = terakhir
            terakhir = baru
            if (lama != null && baru != null && lama !in abaikan && baru !in abaikan) {
                val tabBaru = baru in rutaTab
                val tabLama = lama in rutaTab
                when {
                    tabBaru && tabLama -> suara?.putar(Suara.TAB)
                    !tabBaru -> suara?.putar(Suara.MASUK_DETAIL)
                    else -> suara?.putar(Suara.KELUAR_DETAIL)
                }
            }
        }
        navController.addOnDestinationChangedListener(pendengar)
        onDispose { navController.removeOnDestinationChangedListener(pendengar) }
    }
}

/** Baris pengaturan "Efek suara" untuk halaman Profil. */
@Composable
fun BarisEfekSuara(modifier: Modifier = Modifier) {
    val suara = LocalSuara.current ?: return
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(stringResource(R.string.efek_suara), style = MaterialTheme.typography.titleMedium)
        Switch(
            checked = suara.aktif,
            onCheckedChange = { nyala ->
                if (nyala) {
                    suara.atur(true)
                    suara.putar(Suara.AKTIF)
                } else {
                    suara.putar(Suara.NONAKTIF)
                    suara.atur(false)
                }
            }
        )
    }
}