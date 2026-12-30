package com.example.pocketpal.view.komponen

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.pocketpal.R
import com.example.pocketpal.suara.EfekSuaraDialog

@Composable
fun DialogKonfirmasi(
    judul: String,
    pesan: String,
    onKonfirmasi: () -> Unit,
    onBatal: () -> Unit,
    labelKonfirmasi: String = stringResource(R.string.ya)
) {
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(judul) },
        text = { EfekSuaraDialog(); Text(pesan) },
        confirmButton = { TextButton(onClick = onKonfirmasi) { Text(labelKonfirmasi) } },
        dismissButton = { TextButton(onClick = onBatal) { Text(stringResource(R.string.batal)) } }
    )
}