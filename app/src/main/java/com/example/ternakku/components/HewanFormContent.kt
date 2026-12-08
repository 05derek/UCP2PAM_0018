package com.example.ternakku.components

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.R
import com.example.ternakku.utils.Validator
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormContent(
    initialNama: String = "",
    initialJenis: String = "",
    initialTanggal: String = "",
    initialHarga: String = "",
    initialStatus: String = "tersedia",
    isLoading: Boolean,
    onSubmit: (nama: String, jenis: String, tanggal: String, harga: Int, status: String) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    submitButtonText: String = stringResource(id = R.string.btn_save)
) {
    var nama by remember { mutableStateOf(initialNama) }
    var jenis by remember { mutableStateOf(initialJenis) }
    var tanggalLahir by remember { mutableStateOf(initialTanggal) }
    var harga by remember { mutableStateOf(initialHarga) }
    var status by remember { mutableStateOf(initialStatus) }

    val isFormValid = nama.isNotBlank() && jenis.isNotBlank() && tanggalLahir.isNotBlank() && harga.isNotBlank()

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding() // Agar saat keyboard muncul, form terdorong ke atas
            .padding(horizontal = 16.dp, vertical = 8.dp), // Padding sedikit dirapatkan
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center // Menaruh konten di tengah secara vertikal
    ) {
        OutlinedTextField(
            value = nama, onValueChange = { nama = it },
            label = { Text(stringResource(id = R.string.label_hewan_nama)) },
            modifier = Modifier.fillMaxWidth(), singleLine = true
        )
        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = jenis, onValueChange = { jenis = it },
            label = { Text(stringResource(id = R.string.label_hewan_jenis)) },
            modifier = Modifier.fillMaxWidth(), singleLine = true
        )
        Spacer(modifier = Modifier.height(6.dp))

        // Date Picker
        val context = LocalContext.current
        val calendar = Calendar.getInstance()
        val datePickerDialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val selectedDate = Calendar.getInstance().apply { set(year, month, dayOfMonth) }
                val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                tanggalLahir = format.format(selectedDate.time)
            },
            calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)
        )

        OutlinedTextField(
            value = tanggalLahir, onValueChange = {}, readOnly = true,
            label = { Text(stringResource(id = R.string.label_hewan_tanggal_lahir)) },
            trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.clickable { datePickerDialog.show() }) },
            modifier = Modifier.fillMaxWidth().clickable { datePickerDialog.show() }
        )
        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = harga,
            onValueChange = { if (Validator.isNumeric(it)) harga = it },
            label = { Text(stringResource(id = R.string.label_hewan_harga)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(), singleLine = true
        )
        Spacer(modifier = Modifier.height(6.dp))

        StatusDropdown(currentStatus = status, onStatusSelected = { status = it })

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f), enabled = !isLoading) {
                Text(stringResource(id = R.string.btn_cancel))
            }
            Button(
                onClick = { onSubmit(nama, jenis, tanggalLahir, harga.trim().toIntOrNull() ?: 0, status) },
                modifier = Modifier.weight(1f),
                enabled = !isLoading && isFormValid
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.height(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text(submitButtonText)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatusDropdown(currentStatus: String, onStatusSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val options = listOf(stringResource(id = R.string.status_tersedia), stringResource(id = R.string.status_terjual))

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = currentStatus, onValueChange = {}, readOnly = true,
            label = { Text(stringResource(id = R.string.label_hewan_status)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { selectionOption ->
                DropdownMenuItem(
                    text = { Text(selectionOption) },
                    onClick = { onStatusSelected(selectionOption); expanded = false }
                )
            }
        }
    }
}