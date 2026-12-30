package com.example.pocketpal.view.komponen

import androidx.compose.runtime.Composable
import com.example.pocketpal.viewmodel.StatusUi

@Composable
fun <T> KontenStatus(
    status: StatusUi<T>,
    onCoba: () -> Unit,
    kosong: @Composable () -> Unit = { TampilanKosong() },
    konten: @Composable (T) -> Unit
) {
    when (status) {
        StatusUi.Memuat -> TampilanMemuat()
        StatusUi.Kosong -> kosong()
        is StatusUi.Error -> TampilanError(status.pesan, onCoba)
        is StatusUi.Sukses -> konten(status.data)
    }
}