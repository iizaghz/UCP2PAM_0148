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

    val (totalCount, tersediaCount, terjualCount) = remember(viewModel.statusUIHewan) {
        when (val status = viewModel.statusUIHewan) {
            is StatusUIHewan.Success -> Triple(
                status.dataHewan.size,
                status.dataHewan.count { it.status.equals("tersedia", ignoreCase = true) },
                status.dataHewan.count { it.status.equals("terjual", ignoreCase = true) }
            )
            else -> Triple(0, 0, 0)
        }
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
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                ) {

                    Text(
                        stringResource(R.string.greeting, username),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(
                            alpha = 0.85f
                        )
                    )

                    Spacer(Modifier.height(2.dp))

                    Text(
                        stringResource(R.string.catalog_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(Modifier.height(2.dp))

                    Text(
                        stringResource(R.string.catalog_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(
                            alpha = 0.85f
                        )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // 1. Pencarian Hewan (Lebih sempit/ringkas)
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange =
                    viewModel::updateSearch,
                placeholder = {
                    Text(
                        stringResource(R.string.search_placeholder),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = stringResource(R.string.search),
                        modifier = Modifier.size(20.dp)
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
                                    stringResource(R.string.clear_search),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            )

            Spacer(Modifier.height(8.dp))

            // 3. Filter Status (Semua, Tersedia, Terjual) di bawah Pencarian
            FilterStatusRow(
                selectedFilter = viewModel.selectedFilter,
                onFilterSelect = viewModel::updateFilter,
                totalCount = totalCount,
                tersediaCount = tersediaCount,
                terjualCount = terjualCount
            )

            Spacer(Modifier.height(10.dp))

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

                        val filteredHewan = remember(status.dataHewan, viewModel.selectedFilter) {
                            when (viewModel.selectedFilter) {
                                "tersedia" -> status.dataHewan.filter {
                                    it.status.equals("tersedia", ignoreCase = true)
                                }
                                "terjual" -> status.dataHewan.filter {
                                    it.status.equals("terjual", ignoreCase = true)
                                }
                                else -> status.dataHewan
                            }
                        }

                        if (filteredHewan.isEmpty()) {

                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {

                                Text(
                                    if (
                                        viewModel.searchQuery.isNotBlank() ||
                                        viewModel.selectedFilter != "semua"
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
                                    filteredHewan,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterStatusRow(
    selectedFilter: String,
    onFilterSelect: (String) -> Unit,
    totalCount: Int,
    tersediaCount: Int,
    terjualCount: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selectedFilter == "semua",
            onClick = { onFilterSelect("semua") },
            label = { Text("${stringResource(R.string.filter_semua)} ($totalCount)") },
            shape = RoundedCornerShape(20.dp),
            leadingIcon = if (selectedFilter == "semua") {
                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
            } else null
        )

        FilterChip(
            selected = selectedFilter == "tersedia",
            onClick = { onFilterSelect("tersedia") },
            label = { Text("${stringResource(R.string.tersedia)} ($tersediaCount)") },
            shape = RoundedCornerShape(20.dp),
            leadingIcon = if (selectedFilter == "tersedia") {
                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
            } else null
        )

        FilterChip(
            selected = selectedFilter == "terjual",
            onClick = { onFilterSelect("terjual") },
            label = { Text("${stringResource(R.string.terjual)} ($terjualCount)") },
            shape = RoundedCornerShape(20.dp),
            leadingIcon = if (selectedFilter == "terjual") {
                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
            } else null
        )
    }
}