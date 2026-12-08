package com.example.ternakku.uicontroller.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale
import com.example.ternakku.R
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.dimensionResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TernakTopAppBar(
    title: String,
    canNavigateBack: Boolean = false,
    navigateUp: () -> Unit = {},
    onLogout: (() -> Unit)? = null
) {

    TopAppBar(
        title = {
            Text(title)
        },
        navigationIcon = {

            if (canNavigateBack) {

                IconButton(
                    onClick = navigateUp
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription =
                            stringResource(R.string.back)                    )
                }
            }
        },
        actions = {

            if (onLogout != null) {

                IconButton(onClick = onLogout) {
                    Icon(
                        Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription =
                            stringResource(R.string.logout)                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor =
                MaterialTheme.colorScheme.background
        )
    )
}

fun formatRupiah(harga: Int): String {

    return NumberFormat.getCurrencyInstance(
        Locale("id", "ID")
    ).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }.format(harga)
}

fun ikonHewan(jenis: String): String {

    return when (jenis.lowercase()) {
        "sapi" -> "🐄"
        "kambing" -> "🐐"
        "domba" -> "🐑"
        "ayam" -> "🐓"
        "bebek" -> "🦆"
        "kerbau" -> "🐃"
        "kuda" -> "🐎"
        else -> "🐾"
    }
}

@Composable
fun LoadingContent() {

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorContent(
    message: String,
    onRetry: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                dimensionResource(R.dimen.padding_24)
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(message)

        Spacer(
            Modifier.height(
                dimensionResource(R.dimen.spacing_large)
            )
        )
        Button(onClick = onRetry) {
            Text(stringResource(R.string.retry))
        }
    }
}