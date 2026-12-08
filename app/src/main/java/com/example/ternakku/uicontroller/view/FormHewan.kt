package com.example.ternakku.uicontroller.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.R
import com.example.ternakku.uicontroller.viewmodel.DetailHewan
import com.example.ternakku.uicontroller.viewmodel.UIStateHewan
import com.example.ternakku.uicontroller.viewmodel.tanggalValid
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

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

    var jenisExpanded by remember {
        mutableStateOf(false)
    }

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    val opsiJenis = listOf(
        "Sapi",
        "Kambing",
        "Domba",
        "Ayam",
        "Bebek",
        "Kerbau",
        "Kuda"
    )

    if (showDatePicker) {
        val initialMillis = remember(detail.tanggalLahir) {
            try {
                if (detail.tanggalLahir.isNotBlank()) {
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }
                    sdf.parse(detail.tanggalLahir)?.time
                } else null
            } catch (_: Exception) {
                null
            }
        }

        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            val formattedDate = sdf.format(Date(millis))
                            onValueChange(detail.copy(tanggalLahir = formattedDate))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.yes))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePicker = false }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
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
            stringResource(R.string.form_title),
            style =
                MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Text(
            stringResource(R.string.form_description)
        )

        // 1. Nama Hewan (Text Field)
        OutlinedTextField(
            value = detail.nama,
            onValueChange = {
                onValueChange(
                    detail.copy(nama = it)
                )
            },
            label = { Text(stringResource(R.string.nama)) },
            placeholder = {
                Text(stringResource(R.string.nama_hint))
            },
            singleLine = true,
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        // 2. Jenis Hewan (Editable Combobox / Custom Input)
        val filteredOpsiJenis = remember(detail.jenis) {
            opsiJenis.filter { it.contains(detail.jenis, ignoreCase = true) }
        }

        ExposedDropdownMenuBox(
            expanded = jenisExpanded,
            onExpandedChange = {
                if (enabled) jenisExpanded = it
            }
        ) {

            OutlinedTextField(
                value = detail.jenis,
                onValueChange = { newValue ->
                    onValueChange(detail.copy(jenis = newValue))
                    if (enabled) jenisExpanded = true
                },
                enabled = enabled,
                singleLine = true,
                label = { Text(stringResource(R.string.jenis)) },
                placeholder = {
                    Text(stringResource(R.string.jenis_hint))
                },
                trailingIcon = {
                    ExposedDropdownMenuDefaults
                        .TrailingIcon(jenisExpanded)
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .menuAnchor(
                        ExposedDropdownMenuAnchorType
                            .PrimaryEditable
                    )
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = jenisExpanded && filteredOpsiJenis.isNotEmpty(),
                onDismissRequest = {
                    jenisExpanded = false
                }
            ) {

                filteredOpsiJenis.forEach { jenis ->

                    DropdownMenuItem(
                        text = { Text(jenis) },
                        onClick = {
                            onValueChange(
                                detail.copy(jenis = jenis)
                            )
                            jenisExpanded = false
                        }
                    )
                }
            }
        }

        // 3. Tanggal Lahir (Date Picker)
        Box(modifier = Modifier.fillMaxWidth()) {

            OutlinedTextField(
                value = detail.tanggalLahir,
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                label = { Text(stringResource(R.string.tanggal_lahir)) },
                placeholder = {
                    Text(stringResource(R.string.tanggal_hint))
                },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            if (enabled) showDatePicker = true
                        }
                    ) {
                        Icon(
                            Icons.Default.DateRange,
                            contentDescription = null
                        )
                    }
                },
                supportingText = {
                    Text(
                        if (!tanggalValid(detail.tanggalLahir))
                            stringResource(R.string.tanggal_invalid)
                        else
                            stringResource(R.string.tanggal_optional)
                    )
                },
                isError = !tanggalValid(detail.tanggalLahir),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(enabled = enabled) {
                        showDatePicker = true
                    }
            )
        }

        // 4. Harga (Text Field)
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
            label = { Text(stringResource(R.string.harga)) },
            prefix = { Text(stringResource(R.string.rupiah_prefix) + " ") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            isError =
                detail.harga.isNotBlank() &&
                        (detail.harga.toIntOrNull() ?: 0) <= 0,
            supportingText = {

                Text(
                    stringResource(R.string.harga_hint)
                )
            },
            singleLine = true,
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        // 5. Status (Radio Button)
        Column {

            Text(
                stringResource(R.string.status),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable(enabled = enabled) {
                            onValueChange(
                                detail.copy(status = "tersedia")
                            )
                        }
                        .padding(end = 24.dp, top = 4.dp, bottom = 4.dp)
                ) {

                    RadioButton(
                        selected = detail.status == "tersedia",
                        onClick = {
                            if (enabled) {
                                onValueChange(
                                    detail.copy(status = "tersedia")
                                )
                            }
                        },
                        enabled = enabled
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(stringResource(R.string.tersedia))
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable(enabled = enabled) {
                            onValueChange(
                                detail.copy(status = "terjual")
                            )
                        }
                        .padding(top = 4.dp, bottom = 4.dp)
                ) {

                    RadioButton(
                        selected = detail.status == "terjual",
                        onClick = {
                            if (enabled) {
                                onValueChange(
                                    detail.copy(status = "terjual")
                                )
                            }
                        },
                        enabled = enabled
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(stringResource(R.string.terjual))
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