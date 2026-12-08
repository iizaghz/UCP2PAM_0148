package com.example.ternakku.uicontroller.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repositori.RepositoryDataHewan
import com.example.ternakku.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataHewan:
    RepositoryDataHewan
) : ViewModel() {

    private val idHewan: Int = checkNotNull(
        savedStateHandle[DestinasiEdit.itemIdArg]
    )

    var uiStateHewan by mutableStateOf(
        UIStateHewan(isLoading = true)
    )
        private set

    var loadSuccess by mutableStateOf(false)
        private set

    init {
        loadHewan()
    }

    fun loadHewan() {

        viewModelScope.launch {

            uiStateHewan = uiStateHewan.copy(
                isLoading = true,
                error = null
            )

            try {

                val detail = repositoryDataHewan
                    .getSatuHewan(idHewan)
                    .toDetailHewan()

                uiStateHewan = UIStateHewan(
                    detailHewan = detail,
                    isEntryValid = detail.isValid()
                )

                loadSuccess = true

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                uiStateHewan = uiStateHewan.copy(
                    isLoading = false,
                    error = pesanError(e)
                )
            }
        }
    }

    fun updateUiState(
        detailHewan: DetailHewan
    ) {

        uiStateHewan = uiStateHewan.copy(
            detailHewan = detailHewan,
            isEntryValid = detailHewan.isValid(),
            error = null
        )
    }

    fun updateHewan() {

        if (
            !loadSuccess ||
            !uiStateHewan.isEntryValid ||
            uiStateHewan.isSaving
        ) return

        viewModelScope.launch {

            uiStateHewan = uiStateHewan.copy(
                isSaving = true,
                error = null
            )

            try {

                repositoryDataHewan.editSatuHewan(
                    idHewan,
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