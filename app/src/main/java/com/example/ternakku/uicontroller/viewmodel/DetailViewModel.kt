package com.example.ternakku.uicontroller.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repositori.RepositoryDataHewan
import com.example.ternakku.uicontroller.route.DestinasiDetail
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

sealed interface StatusUIDetail {

    data class Success(
        val satuHewan: DataHewan
    ) : StatusUIDetail

    data class Error(
        val message: String
    ) : StatusUIDetail

    data object Loading : StatusUIDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataHewan:
    RepositoryDataHewan
) : ViewModel() {

    private val idHewan: Int = checkNotNull(
        savedStateHandle[DestinasiDetail.itemIdArg]
    )

    var statusUIDetail: StatusUIDetail
            by mutableStateOf(StatusUIDetail.Loading)
        private set

    var isDeleted by mutableStateOf(false)
        private set

    var isDeleting by mutableStateOf(false)
        private set

    var deleteError by mutableStateOf<String?>(null)
        private set

    init {
        getSatuHewan()
    }

    fun getSatuHewan() {

        viewModelScope.launch {

            statusUIDetail =
                StatusUIDetail.Loading

            statusUIDetail = try {

                StatusUIDetail.Success(
                    repositoryDataHewan
                        .getSatuHewan(idHewan)
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                StatusUIDetail.Error(
                    pesanError(e)
                )
            }
        }
    }

    fun hapusSatuHewan() {

        if (isDeleting) return

        viewModelScope.launch {

            isDeleting = true
            deleteError = null

            try {

                repositoryDataHewan
                    .hapusSatuHewan(idHewan)

                isDeleted = true

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                deleteError = pesanError(e)

            } finally {

                isDeleting = false
            }
        }
    }
}