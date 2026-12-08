package com.example.ternakku.uicontroller.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.uicontroller.viewmodel.*

@Composable
fun HomeScreen(
    username: String,
    navigateToItemEntry: () -> Unit,
    navigateToItemDetail: (Int) -> Unit,
    onLogout: () -> Unit,
    viewModel: HomeViewModel = viewModel(
        factory = PenyediaViewModel.Factory
    )
) {

    var showLogoutDialog by remember {
        mutableStateOf(false)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.getHewan()
    }

    Scaffold(

        topBar = {

            TernakTopAppBar(
                title = stringResource(R.string.title_home),
                onLogout = {
                    showLogoutDialog = true
                }
            )
        },

        floatingActionButton = {

            ExtendedFloatingActionButton(
                onClick = navigateToItemEntry,
                icon = {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null
                    )
                },
                text = { Text(stringResource(R.string.entry_hewan)) }
            )
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {

            Surface(
                color =
                    MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        stringResource(R.string.greeting, username),
                        color = Color.White.copy(
                            alpha = 0.85f
                        )
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        stringResource(R.string.catalog_title),
                        style = MaterialTheme.typography
                            .headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        stringResource(R.string.catalog_description),
                        color = Color.White.copy(
                            alpha = 0.85f
                        )
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange =
                    viewModel::updateSearch,
                placeholder = {
                    Text(stringResource(R.string.search_placeholder))
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = stringResource(R.string.search)
                    )
                },
                trailingIcon = {

                    if (viewModel.searchQuery.isNotEmpty()) {

                        IconButton(
                            onClick = {
                                viewModel.updateSearch("")
                            }
                        ) {
                            Icon(
                                Icons.Default.Clear,
                                contentDescription =
                                    stringResource(R.string.clear_search)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text(
                    stringResource(R.string.list_hewan),
                    style =
                        MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                IconButton(
                    onClick = viewModel::getHewan
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.refresh)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {

                when (
                    val status = viewModel.statusUIHewan
                ) {

                    StatusUIHewan.Loading ->
                        LoadingContent()

                    is StatusUIHewan.Error ->
                        ErrorContent(
                            message = status.message,
                            onRetry = viewModel::getHewan
                        )

                    is StatusUIHewan.Success -> {

                        if (status.dataHewan.isEmpty()) {

                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {

                                Text(
                                    if (
                                        viewModel.searchQuery
                                            .isNotBlank()
                                    )
                                        stringResource(R.string.search_empty)
                                    else
                                        stringResource(R.string.deskripsi_no_item)
                                )
                            }

                        } else {

                            LazyColumn(
                                verticalArrangement =
                                    Arrangement.spacedBy(12.dp),
                                contentPadding =
                                    PaddingValues(bottom = 96.dp)
                            ) {

                                items(
                                    status.dataHewan,
                                    key = { it.id }
                                ) { hewan ->

                                    KartuHewan(
                                        hewan = hewan,
                                        onClick = {
                                            navigateToItemDetail(
                                                hewan.id
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {

        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            title = { Text(stringResource(R.string.logout_title)) },
            text = {
                Text(
                    stringResource(R.string.logout_description)
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text(stringResource(R.string.logout))
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        showLogoutDialog = false
                    }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
fun KartuHewan(
    hewan: DataHewan,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Surface(
                modifier = Modifier.size(68.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme
                    .primaryContainer
            ) {

                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        ikonHewan(hewan.jenis),
                        fontSize = 34.sp
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    hewan.nama,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                Text(
                    hewan.jenis,
                    style =
                        MaterialTheme.typography.bodySmall
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    formatRupiah(hewan.harga),
                    fontWeight = FontWeight.SemiBold,
                    color =
                        MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.height(6.dp))

                StatusHewan(hewan.status)
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = stringResource(R.string.view_detail)
            )
        }
    }
}

@Composable
fun StatusHewan(status: String) {

    val tersedia = status == "tersedia"

    Surface(
        shape = RoundedCornerShape(8.dp),
        color =
            if (tersedia)
                Color(0xFFDCEEDC)
            else
                Color(0xFFFBEBCB)
    ) {

        Text(
            if (tersedia)
                stringResource(R.string.tersedia)
            else
                stringResource(R.string.terjual),
            color =
                if (tersedia)
                    Color(0xFF246B43)
                else
                    Color(0xFF8A5B13),

            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 4.dp
            ),

            style = MaterialTheme.typography.labelSmall
        )
    }
}