package com.example.pocketpal.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketpal.modeldata.DataActivity
import com.example.pocketpal.penyimpanan.PenyimpananFile
import com.example.pocketpal.repositori.RepositoryJurnal
import com.example.pocketpal.uicontroller.route.DestinasiDetailHewan
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class JurnalUiState(
    val kueri: String = "",
    val jenis: String? = null,
    val status: StatusUi<List<DataActivity>> = StatusUi.Memuat,
    val halaman: Int = 1,
    val totalHalaman: Int = 1,
    val sedangMuatLagi: Boolean = false,
    val sedangSimpan: Boolean = false,
    val pesan: String? = null,
    val laporan: String? = null
)

@OptIn(FlowPreview::class)
class JurnalViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryJurnal: RepositoryJurnal,
    private val penyimpananFile: PenyimpananFile
) : ViewModel() {

    private val hewanId: Int = checkNotNull(savedStateHandle[DestinasiDetailHewan.ARG_ID])

    private val _uiState = MutableStateFlow(JurnalUiState())
    val uiState: StateFlow<JurnalUiState> = _uiState.asStateFlow()

    private val pemicu = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            combine(
                _uiState.map { it.kueri }.distinctUntilChanged().debounce { if (it.isBlank()) 0L else 300L },
                _uiState.map { it.jenis }.distinctUntilChanged(),
                pemicu
            ) { kueri, jenis, _ -> kueri to jenis }
                .collectLatest { (kueri, jenis) -> muat(kueri, jenis) }
        }
    }

    private suspend fun muat(kueri: String, jenis: String?) {
        if (_uiState.value.status is StatusUi.Error) _uiState.update { it.copy(status = StatusUi.Memuat) }
        repositoryJurnal.daftar(hewanId, jenis, kueri.trim().ifEmpty { null }, 1, BATAS_HALAMAN).fold(
            onSuccess = { h ->
                _uiState.update {
                    it.copy(
                        status = if (h.data.isEmpty()) StatusUi.Kosong else StatusUi.Sukses(h.data),
                        halaman = 1,
                        totalHalaman = h.meta?.totalPages ?: 1
                    )
                }
            },
            onFailure = { e -> _uiState.update { it.copy(status = StatusUi.Error(e.message.orEmpty())) } }
        )
    }

    fun ubahKueri(kueri: String) = _uiState.update { it.copy(kueri = kueri) }

    fun ubahJenis(jenis: String?) = _uiState.update { it.copy(jenis = jenis) }

    fun muatUlang() = pemicu.update { it + 1 }

    fun muatLagi() {
        val s = _uiState.value
        if (s.sedangMuatLagi || s.halaman >= s.totalHalaman) return
        _uiState.update { it.copy(sedangMuatLagi = true) }
        viewModelScope.launch {
            repositoryJurnal.daftar(
                hewanId, s.jenis, s.kueri.trim().ifEmpty { null }, s.halaman + 1, BATAS_HALAMAN
            ).fold(
                onSuccess = { h ->
                    _uiState.update {
                        val lama = (it.status as? StatusUi.Sukses)?.data.orEmpty()
                        it.copy(
                            status = StatusUi.Sukses(lama + h.data),
                            halaman = s.halaman + 1,
                            totalHalaman = h.meta?.totalPages ?: it.totalHalaman,
                            sedangMuatLagi = false
                        )
                    }
                },
                onFailure = { e -> _uiState.update { it.copy(sedangMuatLagi = false, pesan = e.message) } }
            )
        }
    }

    fun ubahCatatan(id: Long, catatan: String) {
        viewModelScope.launch {
            repositoryJurnal.ubahCatatan(id, catatan).fold(
                onSuccess = { baru ->
                    _uiState.update { s ->
                        s.copy(status = ubahDaftar(s.status) { daftar ->
                            daftar.map { if (it.id == id) it.copy(note = baru.note) else it }
                        })
                    }
                },
                onFailure = { e -> _uiState.update { it.copy(pesan = e.message) } }
            )
        }
    }

    fun hapus(id: Long) {
        viewModelScope.launch {
            repositoryJurnal.hapus(id).fold(
                onSuccess = {
                    _uiState.update { s ->
                        s.copy(status = ubahDaftar(s.status) { daftar -> daftar.filter { it.id != id } })
                    }
                },
                onFailure = { e -> _uiState.update { it.copy(pesan = e.message) } }
            )
        }
    }

    private fun ubahDaftar(
        status: StatusUi<List<DataActivity>>,
        ubah: (List<DataActivity>) -> List<DataActivity>
    ): StatusUi<List<DataActivity>> = when (status) {
        is StatusUi.Sukses -> ubah(status.data).let {
            if (it.isEmpty()) StatusUi.Kosong else StatusUi.Sukses(it)
        }
        else -> status
    }

    /** Mengambil semua halaman sesuai filter aktif, lalu menyimpannya sebagai CSV di folder privat aplikasi. */
    fun simpanLaporan() {
        val s = _uiState.value
        if (s.sedangSimpan) return
        _uiState.update { it.copy(sedangSimpan = true) }
        viewModelScope.launch {
            val semua = mutableListOf<DataActivity>()
            var halaman = 1
            var total = 1
            var galat: String? = null
            while (halaman <= total && halaman <= MAKS_HALAMAN_LAPORAN) {
                val hasil = repositoryJurnal.daftar(
                    hewanId, s.jenis, s.kueri.trim().ifEmpty { null }, halaman, BATAS_LAPORAN
                )
                if (hasil.isFailure) {
                    galat = hasil.exceptionOrNull()?.message
                    break
                }
                val h = hasil.getOrThrow()
                semua += h.data
                total = h.meta?.totalPages ?: 1
                halaman++
            }
            if (galat != null) {
                _uiState.update { it.copy(sedangSimpan = false, pesan = galat) }
                return@launch
            }
            val nama = "jurnal-hewan-$hewanId-" +
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + ".csv"
            runCatching { penyimpananFile.simpanLaporan(nama, buatCsv(semua)) }.fold(
                onSuccess = { berkas ->
                    _uiState.update { it.copy(sedangSimpan = false, laporan = berkas.name) }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(sedangSimpan = false, pesan = e.message.orEmpty()) }
                }
            )
        }
    }

    private fun buatCsv(daftar: List<DataActivity>): String {
        val kepala = "created_at,type,item,note,delta_hunger,delta_happiness,delta_cleanliness,delta_energy,xp_gained"
        val baris = daftar.map { a ->
            listOf(
                csv(a.createdAt), csv(a.type), csv(a.itemName), csv(a.note),
                a.deltaHunger, a.deltaHappiness, a.deltaCleanliness, a.deltaEnergy, a.xpGained
            ).joinToString(",")
        }
        return "\uFEFF" + (listOf(kepala) + baris).joinToString("\n")
    }

    /** Memberi tanda kutip dan menetralkan awalan rumus (= + - @) agar aman dibuka di spreadsheet. */
    private fun csv(teks: String?): String {
        val t = teks.orEmpty().replace("\r", " ").replace("\n", " ")
        val aman = if (t.isNotEmpty() && t[0] in "=+-@") "'$t" else t
        return "\"" + aman.replace("\"", "\"\"") + "\""
    }

    fun konsumsiPesan() = _uiState.update { it.copy(pesan = null) }

    fun konsumsiLaporan() = _uiState.update { it.copy(laporan = null) }

    private companion object {
        const val BATAS_HALAMAN = 20
        const val BATAS_LAPORAN = 100
        const val MAKS_HALAMAN_LAPORAN = 50
    }
}