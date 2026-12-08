package com.example.ternakku.uicontroller.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.uicontroller.viewmodel.EditViewModel
import com.example.ternakku.uicontroller.viewmodel.PenyediaViewModel

@Composable
fun EditHewanScreen(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    viewModel: EditViewModel = viewModel(
        factory = PenyediaViewModel.Factory
    )
) {

    val state = viewModel.uiStateHewan

    LaunchedEffect(state.isSaved) {

        if (state.isSaved) {
            navigateBack()
        }
    }

    Scaffold(

        topBar = {

            TernakTopAppBar(
                title = "Edit Hewan",
                canNavigateBack = true,
                navigateUp = onNavigateUp
            )
        }

    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            when {

                state.isLoading ->
                    LoadingContent()

                !viewModel.loadSuccess ->
                    ErrorContent(
                        message = state.error
                            ?: "Gagal memuat data",

                        onRetry = viewModel::loadHewan
                    )

                else -> {

                    FormHewan(
                        uiState = state,
                        onValueChange =
                            viewModel::updateUiState,
                        onSaveClick =
                            viewModel::updateHewan,
                        buttonText =
                            "Simpan Perubahan"
                    )
                }
            }
        }
    }
}