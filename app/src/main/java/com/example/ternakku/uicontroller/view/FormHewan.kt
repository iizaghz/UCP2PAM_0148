package com.example.ternakku.uicontroller.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.uicontroller.viewmodel.DetailHewan
import com.example.ternakku.uicontroller.viewmodel.UIStateHewan
import com.example.ternakku.uicontroller.viewmodel.tanggalValid

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewan(
    uiState: UIStateHewan,
    onValueChange: (DetailHewan) -> Unit,
    onSaveClick: () -> Unit,
    buttonText: String,
    modifier: Modifier = Modifier
) {

    val detail = uiState.detailHewan
    val enabled = !uiState.isSaving

    var expanded by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        Text(
            "Informasi ternak",
            style =
                MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Lengkapi informasi hewan ternak berikut."
        )

        OutlinedTextField(
            value = detail.nama,
            onValueChange = {
                onValueChange(
                    detail.copy(nama = it)
                )
            },
            label = { Text("Nama hewan") },
            placeholder = {
                Text("Contoh: Sapi Limosin")
            },
            singleLine = true,
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detail.jenis,
            onValueChange = {
                onValueChange(
                    detail.copy(jenis = it)
                )
            },
            label = { Text("Jenis hewan") },
            placeholder = {
                Text("Contoh: Sapi")
            },
            singleLine = true,
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detail.tanggalLahir,
            onValueChange = {

                if (it.length <= 10) {

                    onValueChange(
                        detail.copy(
                            tanggalLahir = it
                        )
                    )
                }
            },
            label = { Text("Tanggal lahir") },
            placeholder = {
                Text("YYYY-MM-DD")
            },
            supportingText = {

                Text(
                    if (
                        !tanggalValid(
                            detail.tanggalLahir
                        )
                    )
                        "Tanggal tidak valid"
                    else
                        "Opsional, format YYYY-MM-DD"
                )
            },
            isError = !tanggalValid(
                detail.tanggalLahir
            ),
            singleLine = true,
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detail.harga,
            onValueChange = {

                if (
                    it.all { char -> char.isDigit() }
                    && it.length <= 10
                ) {

                    onValueChange(
                        detail.copy(harga = it)
                    )
                }
            },
            label = { Text("Harga") },
            prefix = { Text("Rp ") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            isError =
                detail.harga.isNotBlank() &&
                        (detail.harga.toIntOrNull() ?: 0) <= 0,
            supportingText = {

                Text(
                    "Masukkan harga tanpa titik atau koma"
                )
            },
            singleLine = true,
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = {
                if (enabled) expanded = it
            }
        ) {

            OutlinedTextField(
                value =
                    if (detail.status == "tersedia")
                        "Tersedia"
                    else
                        "Terjual",

                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                label = { Text("Status") },
                trailingIcon = {

                    ExposedDropdownMenuDefaults
                        .TrailingIcon(expanded)
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .menuAnchor(
                        ExposedDropdownMenuAnchorType
                            .PrimaryNotEditable
                    )
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                }
            ) {

                listOf(
                    "tersedia",
                    "terjual"
                ).forEach { status ->

                    DropdownMenuItem(
                        text = {
                            Text(
                                status.replaceFirstChar {
                                    it.uppercase()
                                }
                            )
                        },
                        onClick = {

                            onValueChange(
                                detail.copy(status = status)
                            )

                            expanded = false
                        }
                    )
                }
            }
        }

        uiState.error?.let {

            Text(
                it,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = onSaveClick,
            enabled = uiState.isEntryValid &&
                    !uiState.isSaving,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {

            if (uiState.isSaving) {

                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )

            } else {

                Text(buttonText)
            }
        }
    }
}