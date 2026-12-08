package com.example.ternakku.uicontroller.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.AplikasiTernak

fun CreationExtras.aplikasiTernak():
        AplikasiTernak {

    return this[
        ViewModelProvider
            .AndroidViewModelFactory
            .APPLICATION_KEY
    ] as AplikasiTernak
}

object PenyediaViewModel {

    val Factory = viewModelFactory {

        initializer {

            LoginViewModel(
                aplikasiTernak()
                    .container.repositoryAuth
            )
        }

        initializer {

            HomeViewModel(
                aplikasiTernak()
                    .container.repositoryDataHewan
            )
        }

        initializer {

            EntryViewModel(
                aplikasiTernak()
                    .container.repositoryDataHewan
            )
        }

        initializer {

            DetailViewModel(
                createSavedStateHandle(),
                aplikasiTernak()
                    .container.repositoryDataHewan
            )
        }

        initializer {

            EditViewModel(
                createSavedStateHandle(),
                aplikasiTernak()
                    .container.repositoryDataHewan
            )
        }
    }
}