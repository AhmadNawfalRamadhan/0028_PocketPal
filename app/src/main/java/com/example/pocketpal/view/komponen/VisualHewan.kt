package com.example.pocketpal.view.komponen

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class Ekspresi { SENANG, LAPAR, KOTOR, LELAH, SEDIH, TIDUR }

/** Mood dari server ("Senang", "Lapar", "Kotor", "Lelah", "Sedih") + status tidur -> ekspresi. */
fun ekspresiDari(mood: String, tidur: Boolean): Ekspresi = when {
    tidur -> Ekspresi.TIDUR
    mood.equals("Lapar", true) -> Ekspresi.LAPAR
    mood.equals("Kotor", true) -> Ekspresi.KOTOR
    mood.equals("Lelah", true) -> Ekspresi.LELAH
    mood.equals("Sedih", true) -> Ekspresi.SEDIH
    else -> Ekspresi.SENANG
}

/**
 * Gambar hewan peliharaan (digambar dengan Canvas, tanpa file gambar).
 * [spesies] dicocokkan dengan nama spesies dari server; spesies baru buatan admin memakai bentuk umum.
 */
@Composable
fun VisualHewan(
    spesies: String,
    mood: String,
    tidur: Boolean,
    modifier: Modifier = Modifier,
    ukuran: Dp = 160.dp,
    animasi: Boolean = true
) {
    val ekspresi = ekspresiDari(mood, tidur)
    val geometri = remember(spesies) {
        GEOMETRI[spesies.trim().uppercase()] ?: geometriOtomatis(spesies)
    }
    val transisi = rememberInfiniteTransition(label = "hewan")

    val napas = transisi.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (tidur) 2600 else 1300, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "napas"
    )
    val kedip = transisi.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 4200
                0f at 3900
                1f at 4000
                0f at 4100
            }
        ),
        label = "kedip"
    )

    Canvas(
        modifier
            .size(ukuran)
            .clipToBounds()
            .semantics { contentDescription = "$spesies, ${ekspresi.name.lowercase()}" }
            .graphicsLayer {
                transformOrigin = TransformOrigin(0.5f, 1f)
                val n = if (animasi) napas.value else 0f
                scaleY = 0.985f + 0.03f * n
                scaleX = 1.008f - 0.016f * n
            }
    ) {
        val k = if (animasi) kedip.value else 0f
        val u = minOf(size.width, size.height) / 100f
        val r = Ruang(u, (size.width - 100f * u) / 2f, (size.height - 100f * u) / 2f)
        geometri.bentuk.forEach { gambarBentuk(r, it) }
        gambarWajah(r, geometri, ekspresi, k)
    }
}

// ---------- data bentuk ----------

private sealed interface Bentuk {
    data class Oval(val cx: Float, val cy: Float, val rx: Float, val ry: Float, val isi: Color, val garis: Float) : Bentuk
    data class Poligon(val titik: List<Pair<Float, Float>>, val isi: Color, val garis: Float) : Bentuk
    data class Garis(val x1: Float, val y1: Float, val x2: Float, val y2: Float, val warna: Color, val lebar: Float) : Bentuk
}

private class Geometri(
    val bentuk: List<Bentuk>,
    val ey: Float,   // tinggi mata
    val ex: Float,   // jarak mata dari tengah
    val er: Float,   // jari-jari mata
    val my: Float,   // tinggi mulut
    val mulutW: Boolean
)

private val BENTUK_KUCING = listOf(
    Bentuk.Poligon(listOf(72f to 84f, 88f to 79f, 92f to 62f, 85f to 58f, 84f to 69f, 72f to 75f), Color(0xFFF2A33A), 2.4f),
    Bentuk.Poligon(listOf(26f to 36f, 29f to 11f, 47f to 25f), Color(0xFFF2A33A), 2.4f),
    Bentuk.Poligon(listOf(74f to 36f, 71f to 11f, 53f to 25f), Color(0xFFF2A33A), 2.4f),
    Bentuk.Poligon(listOf(31f to 30f, 33f to 18f, 41f to 26f), Color(0xFFF7A9B8), 0f),
    Bentuk.Poligon(listOf(69f to 30f, 67f to 18f, 59f to 26f), Color(0xFFF7A9B8), 0f),
    Bentuk.Oval(50f, 72f, 24f, 22f, Color(0xFFF2A33A), 2.4f),
    Bentuk.Oval(50f, 77f, 14f, 13f, Color(0xFFFFE9C7), 0f),
    Bentuk.Oval(37f, 92f, 9f, 5f, Color(0xFFF2A33A), 2.4f),
    Bentuk.Oval(63f, 92f, 9f, 5f, Color(0xFFF2A33A), 2.4f),
    Bentuk.Oval(50f, 44f, 27f, 23f, Color(0xFFF2A33A), 2.4f),
    Bentuk.Garis(50f, 22f, 50f, 29f, Color(0xFFD9822B), 2.2f),
    Bentuk.Garis(42f, 23.5f, 43.5f, 29f, Color(0xFFD9822B), 2.2f),
    Bentuk.Garis(58f, 23.5f, 56.5f, 29f, Color(0xFFD9822B), 2.2f),
    Bentuk.Oval(50f, 53f, 10f, 6.5f, Color(0xFFFFE9C7), 0f),
    Bentuk.Poligon(listOf(47f to 48f, 53f to 48f, 50f to 51.2f), Color(0xFFF7A9B8), 1.1f),
    Bentuk.Garis(21f, 50f, 34f, 52f, Color(0xFF111111), 1f),
    Bentuk.Garis(21f, 56f, 34f, 55f, Color(0xFF111111), 1f),
    Bentuk.Garis(79f, 50f, 66f, 52f, Color(0xFF111111), 1f),
    Bentuk.Garis(79f, 56f, 66f, 55f, Color(0xFF111111), 1f),
)

private val BENTUK_ANJING = listOf(
    Bentuk.Poligon(listOf(72f to 82f, 86f to 66f, 91f to 71f, 79f to 87f), Color(0xFFC48A55), 2.4f),
    Bentuk.Oval(50f, 72f, 24f, 22f, Color(0xFFC48A55), 2.4f),
    Bentuk.Oval(50f, 77f, 14f, 13f, Color(0xFFF3DDB8), 0f),
    Bentuk.Oval(37f, 92f, 9f, 5f, Color(0xFFC48A55), 2.4f),
    Bentuk.Oval(63f, 92f, 9f, 5f, Color(0xFFC48A55), 2.4f),
    Bentuk.Oval(50f, 44f, 27f, 23f, Color(0xFFC48A55), 2.4f),
    Bentuk.Oval(24f, 45f, 8.5f, 16f, Color(0xFF8A5A2B), 2.4f),
    Bentuk.Oval(76f, 45f, 8.5f, 16f, Color(0xFF8A5A2B), 2.4f),
    Bentuk.Oval(38f, 42f, 8f, 8f, Color(0xFF8A5A2B), 0f),
    Bentuk.Oval(50f, 54f, 13f, 9.5f, Color(0xFFF3DDB8), 0f),
    Bentuk.Oval(50f, 49f, 4.6f, 3.3f, Color(0xFF111111), 0f),
)

private val BENTUK_KELINCI = listOf(
    Bentuk.Oval(74f, 86f, 7f, 7f, Color(0xFFFFFFFF), 2.4f),
    Bentuk.Oval(38f, 17f, 8.5f, 20f, Color(0xFFF5F2EE), 2.4f),
    Bentuk.Oval(62f, 17f, 8.5f, 20f, Color(0xFFF5F2EE), 2.4f),
    Bentuk.Oval(38f, 18f, 4f, 14f, Color(0xFFF7B6C2), 0f),
    Bentuk.Oval(62f, 18f, 4f, 14f, Color(0xFFF7B6C2), 0f),
    Bentuk.Oval(50f, 72f, 24f, 22f, Color(0xFFF5F2EE), 2.4f),
    Bentuk.Oval(50f, 77f, 14f, 13f, Color(0xFFFFFFFF), 0f),
    Bentuk.Oval(37f, 92f, 9f, 5f, Color(0xFFF5F2EE), 2.4f),
    Bentuk.Oval(63f, 92f, 9f, 5f, Color(0xFFF5F2EE), 2.4f),
    Bentuk.Oval(50f, 45f, 27f, 22f, Color(0xFFF5F2EE), 2.4f),
    Bentuk.Oval(50f, 53f, 10f, 6.5f, Color(0xFFFFFFFF), 0f),
    Bentuk.Oval(50f, 48.5f, 3.4f, 2.4f, Color(0xFFF7B6C2), 1.1f),
    Bentuk.Poligon(listOf(47f to 57f, 53f to 57f, 53f to 62f, 47f to 62f), Color(0xFFFFFFFF), 1.1f),
)

private val BENTUK_HAMSTER = listOf(
    Bentuk.Oval(50f, 74f, 26f, 20f, Color(0xFFE8B76B), 2.4f),
    Bentuk.Oval(50f, 78f, 16f, 13f, Color(0xFFFFF1D6), 0f),
    Bentuk.Oval(37f, 92f, 9f, 5f, Color(0xFFE8B76B), 2.4f),
    Bentuk.Oval(63f, 92f, 9f, 5f, Color(0xFFE8B76B), 2.4f),
    Bentuk.Oval(30f, 25f, 8f, 8f, Color(0xFFE8B76B), 2.4f),
    Bentuk.Oval(70f, 25f, 8f, 8f, Color(0xFFE8B76B), 2.4f),
    Bentuk.Oval(30f, 26f, 4.2f, 4.2f, Color(0xFFF3B0A0), 0f),
    Bentuk.Oval(70f, 26f, 4.2f, 4.2f, Color(0xFFF3B0A0), 0f),
    Bentuk.Oval(50f, 46f, 30f, 24f, Color(0xFFE8B76B), 2.4f),
    Bentuk.Oval(50f, 31f, 9f, 6f, Color(0xFFFFF1D6), 0f),
    Bentuk.Oval(31f, 55f, 10f, 8f, Color(0xFFFFF1D6), 0f),
    Bentuk.Oval(69f, 55f, 10f, 8f, Color(0xFFFFF1D6), 0f),
    Bentuk.Oval(50f, 50f, 2.8f, 2.2f, Color(0xFFF3B0A0), 1f),
    Bentuk.Oval(41f, 70f, 5.5f, 4.2f, Color(0xFFF3B0A0), 2.4f),
    Bentuk.Oval(59f, 70f, 5.5f, 4.2f, Color(0xFFF3B0A0), 2.4f),
)

private val BENTUK_KUDA = listOf(
    Bentuk.Oval(50f, 84f, 24f, 18f, Color(0xFFB5793F), 2.4f),
    Bentuk.Oval(37f, 95f, 8f, 4f, Color(0xFFB5793F), 2.4f),
    Bentuk.Oval(63f, 95f, 8f, 4f, Color(0xFFB5793F), 2.4f),
    Bentuk.Oval(50f, 46f, 26f, 31f, Color(0xFF6B4524), 2.4f),
    Bentuk.Poligon(listOf(37f to 24f, 35f to 2f, 47f to 16f), Color(0xFFB5793F), 2.4f),
    Bentuk.Poligon(listOf(63f to 24f, 65f to 2f, 53f to 16f), Color(0xFFB5793F), 2.4f),
    Bentuk.Poligon(listOf(39f to 18f, 38f to 8f, 44f to 15f), Color(0xFFF7A4A4), 0f),
    Bentuk.Poligon(listOf(61f to 18f, 62f to 8f, 56f to 15f), Color(0xFFF7A4A4), 0f),
    Bentuk.Oval(50f, 40f, 20f, 27f, Color(0xFFB5793F), 2.4f),
    Bentuk.Oval(50f, 38f, 4.2f, 17f, Color(0xFFFFFFFF), 0f),
    Bentuk.Poligon(listOf(40f to 15f, 60f to 15f, 56f to 27f, 50f to 21f, 44f to 27f), Color(0xFF6B4524), 2.4f),
    Bentuk.Oval(50f, 61f, 13f, 10f, Color(0xFFE3C08F), 0f),
    Bentuk.Oval(44f, 60f, 2.2f, 1.6f, Color(0xFF111111), 0f),
    Bentuk.Oval(56f, 60f, 2.2f, 1.6f, Color(0xFF111111), 0f),
)


// ---------- spesies buatan admin: bentuk dibuat otomatis dari namanya ----------

private enum class Telinga { BULAT, LANCIP, PANJANG, KULAI, TANDUK, TANPA }

private class Resep(
    val kata: List<String>,
    val warna: Color? = null,
    val telinga: Telinga? = null,
    val warnaTelinga: Color? = null,
    val moncong: Boolean? = null,
    val hidung: Color? = null,
    val surai: Boolean = false,
    val paruh: Boolean = false
)

private val DAFTAR_RESEP = listOf(
    Resep(listOf("kuda", "horse", "pony", "zebra"), Color(0xFFB5793F), Telinga.LANCIP, moncong = true, surai = true),
    Resep(listOf("sapi", "cow", "banteng", "kerbau"), Color(0xFFF1EDE6), Telinga.TANDUK, moncong = true, hidung = Color(0xFFF7A4A4)),
    Resep(listOf("kambing", "goat"), Color(0xFFE6E0D4), Telinga.TANDUK, moncong = true),
    Resep(listOf("domba", "sheep"), Color(0xFFF4F4F4), Telinga.KULAI, moncong = true, surai = true),
    Resep(listOf("babi", "pig"), Color(0xFFF7B6C2), Telinga.KULAI, moncong = true, hidung = Color(0xFFD9778B)),
    Resep(listOf("burung", "bird", "ayam", "chicken", "bebek", "duck", "beo", "merpati", "penguin"), Color(0xFF6EC6FF), Telinga.TANPA, paruh = true),
    Resep(listOf("panda", "beruang", "bear"), Color(0xFFF5F2EE), Telinga.BULAT, warnaTelinga = Color(0xFF111111), moncong = true),
    Resep(listOf("rubah", "fox", "serigala", "wolf"), Color(0xFFE8793A), Telinga.LANCIP, moncong = true),
    Resep(listOf("tikus", "mouse", "rat"), Color(0xFFB9B9C4), Telinga.BULAT, hidung = Color(0xFFF7A4A4)),
    Resep(listOf("singa", "lion"), Color(0xFFE3A94B), Telinga.BULAT, moncong = true, surai = true),
    Resep(listOf("harimau", "tiger", "macan"), Color(0xFFF0A02E), Telinga.BULAT, moncong = true),
    Resep(listOf("monyet", "monkey"), Color(0xFFA06A3C), Telinga.BULAT, moncong = true),
    Resep(listOf("rusa", "deer"), Color(0xFFC9915A), Telinga.TANDUK, moncong = true)
)

private fun geometriOtomatis(nama: String): Geometri {
    val n = nama.trim().lowercase()
    val h = n.fold(7) { a, c -> a * 31 + c.code } and 0x7fffffff
    val resep = DAFTAR_RESEP.firstOrNull { r -> r.kata.any { n.contains(it) } }

    val warna = resep?.warna ?: Color.hsv((h % 360).toFloat(), 0.5f, 0.98f)
    val terang = lerp(warna, PUTIH, 0.55f)
    val gelap = lerp(warna, HITAM, 0.3f)
    val telinga = resep?.telinga ?: Telinga.entries[(h / 360) % 5]
    val warnaTelinga = resep?.warnaTelinga ?: if (telinga == Telinga.KULAI) gelap else warna
    val moncong = resep?.moncong ?: (((h shr 9) and 1) == 1)
    val paruh = resep?.paruh == true
    val hidung = resep?.hidung ?: HITAM
    val tanduk = Color(0xFFF3E3B8)

    val b = mutableListOf<Bentuk>()
    fun o(cx: Float, cy: Float, rx: Float, ry: Float, isi: Color, g: Float = 2.4f) {
        b += Bentuk.Oval(cx, cy, rx, ry, isi, g)
    }
    fun p(titik: List<Pair<Float, Float>>, isi: Color, g: Float = 2.4f) {
        b += Bentuk.Poligon(titik, isi, g)
    }

    // ekor, badan, perut, kaki
    o(74f, 86f, 7f, 7f, warna)
    o(50f, 72f, 24f, 22f, warna)
    o(50f, 77f, 14f, 13f, terang, 0f)
    o(37f, 92f, 9f, 5f, warna)
    o(63f, 92f, 9f, 5f, warna)

    // telinga atau tanduk yang berada di belakang kepala
    when (telinga) {
        Telinga.BULAT -> {
            o(31f, 25f, 8f, 8f, warnaTelinga); o(69f, 25f, 8f, 8f, warnaTelinga)
            if (resep?.warnaTelinga == null) {
                o(31f, 26f, 4.2f, 4.2f, PIPI, 0f); o(69f, 26f, 4.2f, 4.2f, PIPI, 0f)
            }
        }
        Telinga.LANCIP -> {
            p(listOf(26f to 36f, 29f to 11f, 47f to 25f), warnaTelinga)
            p(listOf(74f to 36f, 71f to 11f, 53f to 25f), warnaTelinga)
            p(listOf(31f to 30f, 33f to 18f, 41f to 26f), PIPI, 0f)
            p(listOf(69f to 30f, 67f to 18f, 59f to 26f), PIPI, 0f)
        }
        Telinga.PANJANG -> {
            o(38f, 17f, 8.5f, 20f, warnaTelinga); o(62f, 17f, 8.5f, 20f, warnaTelinga)
            o(38f, 18f, 4f, 14f, PIPI, 0f); o(62f, 18f, 4f, 14f, PIPI, 0f)
        }
        Telinga.TANDUK -> {
            o(25f, 32f, 6f, 5f, warna); o(75f, 32f, 6f, 5f, warna)
            p(listOf(37f to 27f, 33f to 8f, 45f to 24f), tanduk)
            p(listOf(63f to 27f, 67f to 8f, 55f to 24f), tanduk)
        }
        else -> Unit
    }

    // surai atau bulu tebal di belakang kepala
    if (resep?.surai == true) o(50f, 43f, 34f, 30f, gelap)

    // kepala
    o(50f, 44f, 27f, 23f, warna)
    if (telinga == Telinga.KULAI) {
        o(24f, 46f, 8.5f, 16f, warnaTelinga); o(76f, 46f, 8.5f, 16f, warnaTelinga)
    }

    // moncong, hidung, paruh
    if (moncong) o(50f, 54f, 13f, 9.5f, terang, 0f)
    if (paruh) {
        p(listOf(44f to 49f, 56f to 49f, 50f to 56f), Color(0xFFF5A623), 1.8f)
    } else {
        o(50f, 49f, if (moncong) 4.6f else 3f, if (moncong) 3.3f else 2.2f, hidung, 0f)
    }

    return Geometri(
        bentuk = b,
        ey = if (moncong) 42f else 44f,
        ex = if (moncong) 12f else 11f,
        er = 3.6f,
        my = when { paruh -> 59f; moncong -> 56f; else -> 54f },
        mulutW = false
    )
}

private val GEOMETRI: Map<String, Geometri> = mapOf(
    "KUCING" to Geometri(BENTUK_KUCING, 43f, 11f, 3.6f, 53.5f, true),
    "ANJING" to Geometri(BENTUK_ANJING, 42f, 12f, 3.6f, 56f, false),
    "KELINCI" to Geometri(BENTUK_KELINCI, 44f, 11f, 3.6f, 54f, true),
    "HAMSTER" to Geometri(BENTUK_HAMSTER, 44f, 13f, 3.4f, 54.5f, true),
    "KUDA" to Geometri(BENTUK_KUDA, 36f, 14f, 3.6f, 66f, false)
)

// ---------- penggambaran ----------

private val HITAM = Color(0xFF111111)
private val PUTIH = Color(0xFFFFFFFF)
private val PIPI = Color(0xFFF7A4A4)
private val MERAH_TUA = Color(0xFF7A1F1F)
private val LIDAH = Color(0xFFF28B9B)
private val AIR = Color(0xFF6EC6FF)
private val KOTORAN = Color(0xFF6B4A2B)
private val BAU = Color(0xFF7FB069)

private class Ruang(val u: Float, val ox: Float, val oy: Float) {
    fun x(v: Float) = ox + v * u
    fun y(v: Float) = oy + v * u
    fun l(v: Float) = v * u
}

private fun DrawScope.oval(r: Ruang, cx: Float, cy: Float, rx: Float, ry: Float, isi: Color, garis: Float = 0f) {
    val kiriAtas = Offset(r.x(cx - rx), r.y(cy - ry))
    val ukuran = Size(r.l(2 * rx), r.l(2 * ry))
    drawOval(isi, kiriAtas, ukuran)
    if (garis > 0f) drawOval(HITAM, kiriAtas, ukuran, style = Stroke(r.l(garis)))
}

private fun DrawScope.poligon(r: Ruang, titik: List<Pair<Float, Float>>, isi: Color, garis: Float) {
    val jalur = Path().apply {
        moveTo(r.x(titik[0].first), r.y(titik[0].second))
        for (i in 1 until titik.size) lineTo(r.x(titik[i].first), r.y(titik[i].second))
        close()
    }
    drawPath(jalur, isi)
    if (garis > 0f) drawPath(jalur, HITAM, style = Stroke(r.l(garis), join = StrokeJoin.Round))
}

private fun DrawScope.garis(r: Ruang, x1: Float, y1: Float, x2: Float, y2: Float, warna: Color, lebar: Float) {
    drawLine(warna, Offset(r.x(x1), r.y(y1)), Offset(r.x(x2), r.y(y2)), r.l(lebar), StrokeCap.Round)
}

private fun DrawScope.busur(
    r: Ruang, cx: Float, cy: Float, rx: Float, ry: Float,
    mulai: Float, sapu: Float, warna: Color, lebar: Float
) {
    drawArc(
        color = warna,
        startAngle = mulai,
        sweepAngle = sapu,
        useCenter = false,
        topLeft = Offset(r.x(cx - rx), r.y(cy - ry)),
        size = Size(r.l(2 * rx), r.l(2 * ry)),
        style = Stroke(r.l(lebar), cap = StrokeCap.Round)
    )
}

private fun DrawScope.gambarBentuk(r: Ruang, b: Bentuk) = when (b) {
    is Bentuk.Oval -> oval(r, b.cx, b.cy, b.rx, b.ry, b.isi, b.garis)
    is Bentuk.Poligon -> poligon(r, b.titik, b.isi, b.garis)
    is Bentuk.Garis -> garis(r, b.x1, b.y1, b.x2, b.y2, b.warna, b.lebar)
}

private fun DrawScope.gambarWajah(r: Ruang, g: Geometri, e: Ekspresi, kedip: Float) {
    val ki = 50f - g.ex
    val ka = 50f + g.ex
    val ey = g.ey
    val my = g.my

    if (e == Ekspresi.SENANG) {
        oval(r, ki - 6f, ey + 7f, 4.5f, 2.8f, PIPI)
        oval(r, ka + 6f, ey + 7f, 4.5f, 2.8f, PIPI)
    }

    // mata
    when (e) {
        Ekspresi.TIDUR -> {
            busur(r, ki, ey, 4f, 3f, 20f, 140f, HITAM, 2.2f)
            busur(r, ka, ey, 4f, 3f, 20f, 140f, HITAM, 2.2f)
        }
        Ekspresi.LELAH -> {
            garis(r, ki - 4f, ey + 0.5f, ki + 4f, ey + 0.5f, HITAM, 2.4f)
            garis(r, ka - 4f, ey + 0.5f, ka + 4f, ey + 0.5f, HITAM, 2.4f)
        }
        else -> {
            val ry = g.er * 1.15f * (1f - 0.9f * kedip)
            oval(r, ki, ey, g.er, ry, HITAM)
            oval(r, ka, ey, g.er, ry, HITAM)
            if (kedip < 0.5f) {
                oval(r, ki + 1.3f, ey - 1.5f, 1.2f, 1.2f, PUTIH)
                oval(r, ka + 1.3f, ey - 1.5f, 1.2f, 1.2f, PUTIH)
            }
        }
    }

    // pelengkap ekspresi
    when (e) {
        Ekspresi.SEDIH -> {
            garis(r, ki - 5f, ey - 5f, ki + 4f, ey - 8f, HITAM, 1.8f)
            garis(r, ka + 5f, ey - 5f, ka - 4f, ey - 8f, HITAM, 1.8f)
            oval(r, ki - 2f, ey + 7.5f, 1.8f, 3f, AIR)
        }
        Ekspresi.LELAH -> poligon(r, listOf(82f to 24f, 86f to 32f, 82f to 38f, 78f to 32f), AIR, 1f)
        Ekspresi.KOTOR -> {
            oval(r, 62f, 35f, 3.4f, 2.5f, KOTORAN)
            oval(r, 33f, 70f, 4.2f, 3f, KOTORAN)
            oval(r, 66f, 76f, 3.6f, 2.8f, KOTORAN)
            oval(r, 40f, 30f, 2.4f, 1.8f, KOTORAN)
            listOf(76f, 81f, 86f).forEach { garis(r, it, 10f, it, 22f, BAU, 1.6f) }
        }
        else -> Unit
    }

    // mulut
    when (e) {
        Ekspresi.SENANG ->
            if (g.mulutW) {
                busur(r, 46.5f, my - 0.5f, 3.6f, 3f, 10f, 160f, HITAM, 1.9f)
                busur(r, 53.5f, my - 0.5f, 3.6f, 3f, 10f, 160f, HITAM, 1.9f)
            } else {
                busur(r, 50f, my - 1.5f, 6f, 4.5f, 20f, 140f, HITAM, 2f)
            }
        Ekspresi.LAPAR -> {
            oval(r, 50f, my + 2.5f, 4.2f, 3.4f, MERAH_TUA, 1.3f)
            oval(r, 50f, my + 4f, 2.4f, 1.3f, LIDAH)
        }
        Ekspresi.KOTOR, Ekspresi.SEDIH -> busur(r, 50f, my + 4.5f, 5.5f, 3.5f, 200f, 140f, HITAM, 1.9f)
        Ekspresi.LELAH -> garis(r, 46f, my + 1.5f, 54f, my + 1.5f, HITAM, 1.9f)
        Ekspresi.TIDUR -> {
            busur(r, 50f, my - 0.5f, 3f, 2.2f, 20f, 140f, HITAM, 1.8f)
            gambarZ(r, 74f, 17f, 1f)
            gambarZ(r, 84f, 8f, 0.65f)
        }
    }
}

private fun DrawScope.gambarZ(r: Ruang, x: Float, y: Float, skala: Float) {
    val s = 8f * skala
    garis(r, x, y, x + s, y, HITAM, 1.9f)
    garis(r, x + s, y, x, y + s, HITAM, 1.9f)
    garis(r, x, y + s, x + s, y + s, HITAM, 1.9f)
}