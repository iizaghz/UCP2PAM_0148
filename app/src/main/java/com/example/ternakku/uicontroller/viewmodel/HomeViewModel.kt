package com.example.ternakku.uicontroller.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repositori.RepositoryDataHewan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed interface StatusUIHewan {

    data class Success(
        val dataHewan: List<DataHewan>
    ) : StatusUIHewan

    data class Error(
        val message: String
    ) : StatusUIHewan

    data object Loading : StatusUIHewan
}

class HomeViewModel(
    private val repositoryDataHewan:
    RepositoryDataHewan
) : ViewModel() {

    var statusUIHewan: StatusUIHewan
            by mutableStateOf(StatusUIHewan.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var selectedFilter by mutableStateOf("semua")
        private set

    private var searchJob: Job? = null

    init {
        getHewan()
    }

    fun getHewan() {
        loadData(0)
    }

    fun updateSearch(query: String) {

        searchQuery = query

        loadData(400)
    }

    fun updateFilter(filter: String) {
        selectedFilter = filter
    }

    private fun loadData(delayMillis: Long) {

        searchJob?.cancel()

        searchJob = viewModelScope.launch {

            statusUIHewan =
                StatusUIHewan.Loading

            delay(delayMillis)

            statusUIHewan = try {

                StatusUIHewan.Success(
                    repositoryDataHewan.getDataHewan(
                        searchQuery.trim().ifBlank {
                            null
                        }
                    )
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                StatusUIHewan.Error(
                    pesanError(e)
                )
            }
        }
    }
}