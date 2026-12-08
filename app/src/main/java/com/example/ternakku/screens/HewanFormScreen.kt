package com.example.ternakku.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.R
import com.example.ternakku.components.HewanFormContent
import com.example.ternakku.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    viewModel: HewanViewModel,
    onSuccess: () -> Unit,
    onBack: () -> Unit
) {
    var isLoading by remember { mutableStateOf(false) }
    val isSuccess by viewModel.actionState.collectAsStateWithLifecycle()

    LaunchedEffect(isSuccess) {
        if (isSuccess) {
            viewModel.resetActionState()
            isLoading = false
            onSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.form_add_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(id = R.string.cd_back))
                    }
                }
            )
        }
    ) { padding ->
        // Kunci perbaikannya ada di sini: padding(padding) wajib dipakai
        HewanFormContent(
            modifier = Modifier.padding(padding),
            isLoading = isLoading,
            onSubmit = { nama, jenis, tanggal, harga, status ->
                isLoading = true
                viewModel.createHewan(nama, jenis, tanggal, harga, status)
            },
            onCancel = onBack
        )
    }
}