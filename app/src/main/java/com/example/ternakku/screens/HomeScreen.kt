package com.example.ternakku.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.R
import com.example.ternakku.components.HewanFormContent
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.utils.formatRupiah
import com.example.ternakku.viewmodel.HewanState
import com.example.ternakku.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HewanViewModel,
    onLogout: () -> Unit,
    onNavigateToAdd: () -> Unit
) {
    val hewanState by viewModel.hewanState.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }

    // State untuk Bottom Sheet Edit
    var showEditSheet by remember { mutableStateOf(false) }
    var editingHewan by remember { mutableStateOf<Hewan?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val isSuccess by viewModel.actionState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.fetchHewan() }

    // Efek ketika edit berhasil
    LaunchedEffect(isSuccess) {
        if (isSuccess) {
            viewModel.resetActionState()
            isLoading = false
            showEditSheet = false // Tutup bottom sheet
            viewModel.fetchHewan() // Refresh data
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.home_title)) },
                actions = {
                    TextButton(onClick = onLogout) {
                        Text(stringResource(id = R.string.btn_logout), color = MaterialTheme.colorScheme.error)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAdd) {
                Icon(Icons.Default.Add, contentDescription = stringResource(id = R.string.cd_add_hewan))
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            OutlinedTextField(
                value = searchQuery, onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text(stringResource(id = R.string.search_hint)) },
                singleLine = true
            )

            Box(modifier = Modifier.fillMaxSize()) {
                when (val state = hewanState) {
                    is HewanState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    is HewanState.Error -> Text(state.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center))
                    is HewanState.Success -> {
                        val filteredData = state.data.filter { it.nama.contains(searchQuery, ignoreCase = true) || it.jenis.contains(searchQuery, ignoreCase = true) }
                        if (filteredData.isEmpty()) {
                            Text(stringResource(id = R.string.msg_empty_hewan), modifier = Modifier.align(Alignment.Center))
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(filteredData) { hewan ->
                                    HewanItemCard(
                                        hewan = hewan,
                                        onDelete = { viewModel.deleteHewan(hewan.id!!) },
                                        onEdit = {
                                            editingHewan = hewan
                                            showEditSheet = true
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

    // --- MODAL BOTTOM SHEET UNTUK EDIT ---
    if (showEditSheet && editingHewan != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showEditSheet = false },
            sheetState = sheetState
        ) {
            // Modifier 0.75f agar mengisi 3/4 layar
            Box(modifier = Modifier.fillMaxHeight(0.75f)) {
                Column {
                    Text(
                        text = stringResource(id = R.string.form_edit_title),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                    HewanFormContent(
                        initialNama = editingHewan!!.nama,
                        initialJenis = editingHewan!!.jenis,
                        initialTanggal = editingHewan!!.tanggal_lahir ?: "",
                        initialHarga = editingHewan!!.harga.toString(),
                        initialStatus = editingHewan!!.status ?: "tersedia",
                        isLoading = isLoading,
                        onSubmit = { nama, jenis, tanggal, harga, status ->
                            isLoading = true
                            viewModel.updateHewan(editingHewan!!.id!!, nama, jenis, tanggal, harga, status)
                        },
                        onCancel = { showEditSheet = false }
                    )
                }
            }
        }
    }
}

@Composable
fun HewanItemCard(hewan: Hewan, onDelete: () -> Unit, onEdit: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = hewan.nama, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = stringResource(id = R.string.item_hewan_jenis, hewan.jenis), style = MaterialTheme.typography.bodyMedium)
                Text(text = stringResource(id = R.string.item_hewan_detail, hewan.tanggal_lahir ?: "-", hewan.status ?: "-"), style = MaterialTheme.typography.bodySmall)
                Text(text = stringResource(id = R.string.item_hewan_harga, formatRupiah(hewan.harga.toDouble())), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = stringResource(id = R.string.cd_edit_hewan), tint = MaterialTheme.colorScheme.primary) }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = stringResource(id = R.string.cd_delete_hewan), tint = MaterialTheme.colorScheme.error) }
        }
    }
}