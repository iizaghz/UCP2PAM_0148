package com.example.ternakku.uicontroller.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.uicontroller.viewmodel.*

@Composable
fun DetailHewanScreen(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    viewModel: DetailViewModel = viewModel(
        factory = PenyediaViewModel.Factory
    )
) {

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(viewModel.isDeleted) {

        if (viewModel.isDeleted) {
            navigateBack()
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {

        viewModel.getSatuHewan()
    }

    Scaffold(

        topBar = {

            TernakTopAppBar(
                title = stringResource(R.string.detail_hewan),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }

    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            when (
                val state = viewModel.statusUIDetail
            ) {

                StatusUIDetail.Loading ->
                    LoadingContent()

                is StatusUIDetail.Error ->
                    ErrorContent(
                        state.message,
                        viewModel::getSatuHewan
                    )

                is StatusUIDetail.Success -> {

                    val hewan = state.satuHewan

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(
                                rememberScrollState()
                            )
                            .padding(20.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(16.dp)
                    ) {

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),

                            color =
                                MaterialTheme.colorScheme
                                    .primaryContainer,

                            shape =
                                RoundedCornerShape(20.dp)
                        ) {

                            Box(
                                contentAlignment =
                                    Alignment.Center
                            ) {

                                Text(
                                    ikonHewan(hewan.jenis),
                                    fontSize = 86.sp
                                )
                            }
                        }

                        Text(
                            hewan.nama,
                            style =
                                MaterialTheme.typography
                                    .headlineMedium,
                            fontWeight = FontWeight.Bold
                        )

                        StatusHewan(hewan.status)

                        Text(
                            formatRupiah(hewan.harga),
                            style =
                                MaterialTheme.typography
                                    .headlineSmall,

                            fontWeight = FontWeight.Bold,

                            color =
                                MaterialTheme.colorScheme
                                    .primary
                        )

                        Card(
                            colors =
                                CardDefaults.cardColors(
                                    containerColor =
                                        MaterialTheme
                                            .colorScheme
                                            .surface
                                )
                        ) {

                            Column(
                                modifier =
                                    Modifier.padding(16.dp),

                                verticalArrangement =
                                    Arrangement.spacedBy(12.dp)
                            ) {

                                DetailItem(
                                    stringResource(R.string.id_hewan),
                                    stringResource(R.string.id_hewan_format, hewan.id)
                                )

                                HorizontalDivider()

                                DetailItem(
                                    stringResource(R.string.jenis1),
                                    hewan.jenis
                                )

                                HorizontalDivider()

                                DetailItem(
                                    stringResource(R.string.tanggal_lahir1),
                                    hewan.tanggal_lahir
                                        ?: stringResource(R.string.unknown_date)
                                )
                            }
                        }

                        viewModel.deleteError?.let {

                            Text(
                                it,
                                color =
                                    MaterialTheme.colorScheme
                                        .error
                            )
                        }

                        Button(
                            onClick = {
                                navigateToEditItem(hewan.id)
                            },
                            enabled = !viewModel.isDeleting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {

                            Icon(
                                Icons.Default.Edit,
                                contentDescription = null
                            )

                            Spacer(Modifier.width(8.dp))

                            Text(stringResource(R.string.update))
                        }

                        OutlinedButton(
                            onClick = {
                                showDeleteDialog = true
                            },
                            enabled = !viewModel.isDeleting,
                            colors =
                                ButtonDefaults
                                    .outlinedButtonColors(
                                        contentColor =
                                            MaterialTheme
                                                .colorScheme
                                                .error
                                    ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {

                            if (viewModel.isDeleting) {

                                CircularProgressIndicator(
                                    modifier =
                                        Modifier.size(24.dp),
                                    strokeWidth = 2.dp
                                )

                            } else {

                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = null
                                )

                                Spacer(Modifier.width(8.dp))

                                Text(stringResource(R.string.delete))
                            }
                        }
                    }

                    if (showDeleteDialog) {

                        AlertDialog(
                            onDismissRequest = {
                                showDeleteDialog = false
                            },
                            title = {
                                Text(stringResource(R.string.tanya))
                            },
                            text = {

                                Text(
                                    stringResource(R.string.delete_description, hewan.nama)
                                )
                            },
                            confirmButton = {

                                TextButton(
                                    onClick = {

                                        showDeleteDialog =
                                            false

                                        viewModel
                                            .hapusSatuHewan()
                                    }
                                ) {

                                    Text(
                                        stringResource(R.string.confirm_delete),
                                        color =
                                            MaterialTheme
                                                .colorScheme
                                                .error
                                    )
                                }
                            },
                            dismissButton = {

                                TextButton(
                                    onClick = {
                                        showDeleteDialog =
                                            false
                                    }
                                ) {
                                    Text(stringResource(R.string.cancel))
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DetailItem(
    label: String,
    value: String
) {

    Column {

        Text(
            label,
            style =
                MaterialTheme.typography.bodySmall,
            color =
                MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(4.dp))

        Text(
            value,
            fontWeight = FontWeight.Medium
        )
    }
}