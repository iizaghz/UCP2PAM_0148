package com.example.ternakku.uicontroller.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.repositori.RepositoryDataHewan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

data class DetailHewan(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia"
)

data class UIStateHewan(
    val detailHewan: DetailHewan = DetailHewan(),
    val isEntryValid: Boolean = false,
    val isSaving: Boolean = false,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

fun tanggalValid(value: String): Boolean {

    if (value.isBlank()) return true

    if (!Regex("\\d{4}-\\d{2}-\\d{2}")
            .matches(value)) return false

    return runCatching {
        SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).apply {
            isLenient = false
        }.parse(value) != null
    }.getOrDefault(false)
}

fun DetailHewan.isValid(): Boolean {

    return nama.isNotBlank() &&
            jenis.isNotBlank() &&
            (harga.toIntOrNull() ?: 0) > 0 &&
            tanggalValid(tanggalLahir) &&
            status in listOf("tersedia", "terjual")
}

fun DetailHewan.toHewanRequest(): HewanRequest {

    return HewanRequest(
        nama = nama.trim(),
        jenis = jenis.trim(),
        tanggal_lahir =
            tanggalLahir.trim().ifBlank { null },
        harga = harga.toInt(),
        status = status
    )
}

fun DataHewan.toDetailHewan(): DetailHewan {

    return DetailHewan(
        nama = nama,
        jenis = jenis,
        tanggalLahir = tanggal_lahir ?: "",
        harga = harga.toString(),
        status = status
    )
}

class EntryViewModel(
    private val repositoryDataHewan:
    RepositoryDataHewan
) : ViewModel() {

    var uiStateHewan by mutableStateOf(
        UIStateHewan()
    )
        private set

    fun updateUiState(
        detailHewan: DetailHewan
    ) {

        uiStateHewan = uiStateHewan.copy(
            detailHewan = detailHewan,
            isEntryValid = detailHewan.isValid(),
            error = null
        )
    }

    fun addHewan() {

        if (
            !uiStateHewan.isEntryValid ||
            uiStateHewan.isSaving
        ) return

        viewModelScope.launch {

            uiStateHewan = uiStateHewan.copy(
                isSaving = true,
                error = null
            )

            try {

                repositoryDataHewan.postDataHewan(
                    uiStateHewan.detailHewan
                        .toHewanRequest()
                )

                uiStateHewan = uiStateHewan.copy(
                    isSaving = false,
                    isSaved = true
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                uiStateHewan = uiStateHewan.copy(
                    isSaving = false,
                    error = pesanError(e)
                )
            }
        }
    }
}