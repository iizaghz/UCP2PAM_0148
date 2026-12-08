package com.example.ternakku.uicontroller.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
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
                title = stringResource(R.string.edit_hewan),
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
                            ?: stringResource(R.string.gagal),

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
                            stringResource(R.string.btn_update)
                    )
                }
            }
        }
    }
}