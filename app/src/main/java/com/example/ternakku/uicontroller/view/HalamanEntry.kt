package com.example.ternakku.uicontroller.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.uicontroller.viewmodel.EntryViewModel
import com.example.ternakku.uicontroller.viewmodel.PenyediaViewModel

@Composable
fun EntryHewanScreen(
    navigateBack: () -> Unit,
    viewModel: EntryViewModel = viewModel(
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
                title = stringResource(R.string.entry_hewan),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { padding ->

        FormHewan(
            uiState = state,
            onValueChange = viewModel::updateUiState,
            onSaveClick = viewModel::addHewan,
            buttonText = stringResource(R.string.btn_submit),
            modifier = Modifier.padding(padding)
        )
    }
}