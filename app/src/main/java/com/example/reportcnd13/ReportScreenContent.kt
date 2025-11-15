package com.example.reportcnd13

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import java.util.Calendar

@Composable
fun ReportScreenContent() {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var selectedPlant by remember { mutableStateOf("") }
    var utQuery by remember { mutableStateOf("") }
    var results by remember { mutableStateOf(listOf<String>()) }
    var selectedRecords by remember { mutableStateOf(mapOf<String, Boolean>()) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showUtErrorDialog by remember { mutableStateOf(false) }

    val plantOptions = listOf("PFM6", "PFM4", "PCM1", "PCM3", "PP30", "PP40", "PP50", "PP90", "PP95")
    var expandedPlant by remember { mutableStateOf(false) }

    // --- CAMBIO AQUÍ: Lista de prefijos actualizada ---
    val validPrefixes = listOf(
        "PFM6", "PFM4", "PCM1", "PCM3", "PP30", "PP40",
        "PP50", "PP90", "PP95", "PP20", "PR"
    )
    // --- FIN DEL CAMBIO ---

    fun performSearch() {
        if (utQuery.isNotEmpty()) {
            val isValidPrefix = validPrefixes.any { prefix ->
                utQuery.startsWith(prefix, ignoreCase = true)
            }
            if (!isValidPrefix) {
                showUtErrorDialog = true
                return
            }
        }

        results = FileManager.searchInFile(
            context = context,
            startDate = startDate,
            endDate = endDate,
            ut = utQuery,
            plant = selectedPlant
        )
        selectedRecords = results.associateWith { false }
    }

    fun toggleSelectAll() {
        val allSelected = selectedRecords.all { it.value }
        selectedRecords = if (allSelected) {
            selectedRecords.mapValues { false }
        } else {
            selectedRecords.mapValues { true }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Fecha de inicio")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("") },
                        readOnly = true,
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Filled.DateRange,
                                contentDescription = "Seleccionar fecha de inicio",
                                modifier = Modifier
                                    .size(40.dp)
                                    .clickable {
                                        val calendar = Calendar.getInstance()
                                        DatePickerDialog(
                                            context,
                                            { _, year, month, day -> startDate = "$day/${month + 1}/$year" },
                                            calendar.get(Calendar.YEAR),
                                            calendar.get(Calendar.MONTH),
                                            calendar.get(Calendar.DAY_OF_MONTH)
                                        ).show()
                                    }
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text("Fecha de fin")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextField(
                        value = endDate,
                        onValueChange = { endDate = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("") },
                        readOnly = true,
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Filled.DateRange,
                                contentDescription = "Seleccionar fecha de fin",
                                modifier = Modifier
                                    .size(40.dp)
                                    .clickable {
                                        val calendar = Calendar.getInstance()
                                        DatePickerDialog(
                                            context,
                                            { _, year, month, day -> endDate = "$day/${month + 1}/$year" },
                                            calendar.get(Calendar.YEAR),
                                            calendar.get(Calendar.MONTH),
                                            calendar.get(Calendar.DAY_OF_MONTH)
                                        ).show()
                                    }
                            )
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Planta")
                Box {
                    TextField(
                        value = selectedPlant,
                        onValueChange = { selectedPlant = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedPlant = true },
                        placeholder = { Text("") },
                        readOnly = true,
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Seleccionar planta",
                                modifier = Modifier.clickable { expandedPlant = true }
                            )
                        }
                    )
                    DropdownMenu(
                        expanded = expandedPlant,
                        onDismissRequest = { expandedPlant = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        plantOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    selectedPlant = option
                                    expandedPlant = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text("UT")
                val keyboardController = LocalSoftwareKeyboardController.current
                TextField(
                    value = utQuery,
                    onValueChange = { utQuery = it.uppercase() },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = { keyboardController?.hide() }
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { performSearch() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Buscar")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { toggleSelectAll() },
                enabled = results.isNotEmpty(),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 4.dp)
            ) {
                Text("Todo")
            }

            Button(
                onClick = { showDeleteDialog = true },
                enabled = selectedRecords.any { it.value },
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp)
            ) {
                Text("Borrar")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (results.isEmpty() && (startDate.isNotEmpty() || endDate.isNotEmpty() || selectedPlant.isNotEmpty() || utQuery.isNotEmpty())) {
            Text("Sin resultados", color = MaterialTheme.colorScheme.error)
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
            ) {
                results.forEach { result ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = result,
                                modifier = Modifier.weight(1f)
                            )
                            Checkbox(
                                checked = selectedRecords[result] ?: false,
                                onCheckedChange = { isChecked ->
                                    selectedRecords = selectedRecords.toMutableMap().apply {
                                        this[result] = isChecked
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Confirmar borrar") },
                text = { Text("¿Estás seguro de que deseas borrar los registros seleccionados?") },
                confirmButton = {
                    Button(onClick = {
                        val recordsToDelete = selectedRecords.filter { it.value }.keys.toList()
                        if (FileManager.deleteRecords(context, recordsToDelete)) {
                            performSearch()
                        }
                        showDeleteDialog = false
                    }) {
                        Text("Confirmar")
                    }
                },
                dismissButton = {
                    Button(onClick = { showDeleteDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        if (showUtErrorDialog) {
            AlertDialog(
                onDismissRequest = { showUtErrorDialog = false },
                title = { Text("Prefijo de planta inválido") },
                // --- CAMBIO AQUÍ: Mensaje de error dinámico ---
                text = { Text("El campo UT debe comenzar con uno de los prefijos siguientes: ${validPrefixes.joinToString(", ")}. Por favor verifica su entrada.") },
                // --- FIN DEL CAMBIO ---
                confirmButton = {
                    Button(onClick = { showUtErrorDialog = false }) {
                        Text("OK")
                    }
                }
            )
        }
    }
}