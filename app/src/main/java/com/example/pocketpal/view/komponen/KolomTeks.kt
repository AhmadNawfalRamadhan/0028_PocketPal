package com.example.pocketpal.view.komponen

import androidx.annotation.StringRes
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.pocketpal.R
import com.example.pocketpal.ui.theme.BentukMiring
import com.example.pocketpal.ui.theme.bayanganKeras

@Composable
fun KolomTeks(
    nilai: String,
    onNilaiBerubah: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    @StringRes error: Int? = null,
    sandi: Boolean = false,
    jenisKeyboard: KeyboardType = KeyboardType.Text,
    aksiIme: ImeAction = ImeAction.Next,
    onSelesai: () -> Unit = {}
) {
    var terlihat by rememberSaveable { mutableStateOf(false) }
    val skema = MaterialTheme.colorScheme
    val bentuk = BentukMiring(10.dp)
    val warnaGaris = if (error != null) skema.error else skema.outline

    Column(modifier.fillMaxWidth()) {
        TextField(
            value = nilai,
            onValueChange = onNilaiBerubah,
            label = { Text(label) },
            singleLine = true,
            isError = error != null,
            shape = bentuk,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = skema.surface,
                unfocusedContainerColor = skema.surface,
                errorContainerColor = skema.surface,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent,
                focusedTextColor = skema.onSurface,
                unfocusedTextColor = skema.onSurface,
                errorTextColor = skema.onSurface,
                cursorColor = skema.onSurface,
                errorCursorColor = skema.onSurface,
                focusedLabelColor = skema.onSurface,
                unfocusedLabelColor = skema.onSurface,
                errorLabelColor = skema.error,
                focusedTrailingIconColor = skema.onSurface,
                unfocusedTrailingIconColor = skema.onSurface,
                errorTrailingIconColor = skema.onSurface
            ),
            visualTransformation =
                if (sandi && !terlihat) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = {
                if (sandi) {
                    IconButton(onClick = { terlihat = !terlihat }) {
                        Icon(
                            imageVector = if (terlihat) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = stringResource(
                                if (terlihat) R.string.sembunyikan_password else R.string.tampilkan_password
                            )
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = if (sandi) KeyboardType.Password else jenisKeyboard,
                imeAction = aksiIme
            ),
            keyboardActions = KeyboardActions(onDone = { onSelesai() }),
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 5.dp, bottom = 5.dp)
                .bayanganKeras(bentuk, warnaGaris, 5.dp)
                .border(2.dp, warnaGaris, bentuk)
        )
        if (error != null) PesanError(stringResource(error))
    }
}