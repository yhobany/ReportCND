package com.example.reportcnd13

import android.Manifest
import android.content.Intent
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Environment
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun EquiposScreen(viewModel: EquipmentViewModel = viewModel()) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val isSmallScreen = screenWidthDp < 500

    val validPrefixes = listOf(
        "PFM6", "PFM4", "PCM1", "PCM3", "PP30", "PP40",
        "PP50", "PP90", "PP95", "PP20", "PR"
    )

    val keyboardController = LocalSoftwareKeyboardController.current
    var showUtErrorDialog by remember { mutableStateOf(false) }
    var showFieldsErrorDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showExportConfirmDialog by remember { mutableStateOf(false) }
    var showExportSelectionDialog by remember { mutableStateOf(false) }
    var showExportErrorDialog by remember { mutableStateOf(false) }
    var showReadErrorDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showDeleteErrorDialog by remember { mutableStateOf(false) }
    var showNoSelectionErrorDialog by remember { mutableStateOf(false) }
    var showDuplicateEquipmentDialog by remember { mutableStateOf(false) }
    var showCameraErrorDialog by remember { mutableStateOf(false) }
    var savedRecords by remember { mutableStateOf(viewModel.readEquipmentRecords(context)) }
    var selectedRecords by remember { mutableStateOf(savedRecords.associate { "${it.date},${it.ut},${it.equipment}" to false }) }
    var isCollapsed by remember { mutableStateOf(false) }
    val additionalEquipments = remember { mutableStateListOf<String>() }
    val additionalImageUris = remember { mutableStateListOf<Uri?>() }
    var mainImageUri by remember { mutableStateOf<Uri?>(null) }
    var availableCsvFiles by remember { mutableStateOf(viewModel.getAvailableCsvFiles(context)) }

    // Cargar registros iniciales con logs para depuración
    LaunchedEffect(Unit) {
        try {
            val records = viewModel.readEquipmentRecords(context)
            Log.d("EquiposScreen", "Loaded ${records.size} records from equipos.csv")
            savedRecords = records
            selectedRecords = records.associate { "${it.date},${it.ut},${it.equipment}" to false }
        } catch (e: Exception) {
            Log.e("EquiposScreen", "Error loading records: ${e.message}")
            showReadErrorDialog = true
        }
    }

    // Lanzador para permisos
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        val cameraGranted = permissions[Manifest.permission.CAMERA] == true
        val storageGranted = permissions[Manifest.permission.WRITE_EXTERNAL_STORAGE] == true || android.os.Build.VERSION.SDK_INT >= 29
        if (cameraGranted && storageGranted) {
            // Permisos concedidos, continuar con la captura
        } else {
            showCameraErrorDialog = true
        }
    }

    // Lanzador para la cámara
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            // La imagen se guardó en el URI proporcionado
            mainImageUri?.let { uri ->
                MediaScannerConnection.scanFile(context, arrayOf(uri.path), arrayOf("image/jpeg")) { _, _ -> }
            }
            additionalImageUris.forEachIndexed { index, uri ->
                uri?.let {
                    MediaScannerConnection.scanFile(context, arrayOf(it.path), arrayOf("image/jpeg")) { _, _ -> }
                }
            }
            // No mostrar diálogo de éxito aquí
        } else {
            showCameraErrorDialog = true
        }
    }

    // Función para lanzar la cámara
    fun launchCamera(index: Int? = null) {
        if (viewModel.ut.isEmpty()) {
            showUtErrorDialog = true
            return
        }
        // Verificar permisos
        val permissions = if (android.os.Build.VERSION.SDK_INT < 29) {
            arrayOf(Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            arrayOf(Manifest.permission.CAMERA)
        }
        permissionLauncher.launch(permissions)

        try {
            val fileName = viewModel.getNextImageName(context, viewModel.ut)
            val file = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                "ReportCND13/$fileName"
            )
            file.parentFile?.mkdirs() ?: run {
                Log.e("EquiposScreen", "Failed to create directory")
                showCameraErrorDialog = true
                return
            }
            val uri = FileProvider.getUriForFile(context, "com.example.reportcnd13.fileprovider", file)
            if (index == null) {
                mainImageUri = uri
                viewModel.equipment = fileName
            } else {
                while (additionalImageUris.size <= index) {
                    additionalImageUris.add(null)
                }
                additionalImageUris[index] = uri
                additionalEquipments[index] = fileName
            }
            cameraLauncher.launch(uri)
        } catch (e: Exception) {
            Log.e("EquiposScreen", "Error launching camera: ${e.message}")
            showCameraErrorDialog = true
        }
    }

    // Interfaz gráfica
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        AnimatedVisibility(visible = !isCollapsed) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Fecha")
                        Text(
                            text = viewModel.date,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("UT")
                        TextField(
                            value = viewModel.ut.uppercase(),
                            onValueChange = { viewModel.ut = it.uppercase() },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Ejemplo: PFM6-123") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { keyboardController?.hide() })
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Equipo Principal")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextField(
                                value = viewModel.equipment.uppercase(),
                                onValueChange = { viewModel.equipment = it.uppercase() },
                                modifier = Modifier.weight(1f),
                                placeholder = { Text("Nombre o deja vacío para foto") },
                                singleLine = true,
                                trailingIcon = {
                                    IconButton(onClick = { launchCamera() }) {
                                        Icon(
                                            imageVector = Icons.Filled.CameraAlt,
                                            contentDescription = "Tomar foto del equipo principal"
                                        )
                                    }
                                },
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() })
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                additionalEquipments.forEachIndexed { index, equipment ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextField(
                            value = equipment.uppercase(),
                            onValueChange = { additionalEquipments[index] = it.uppercase() },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("Equipo adicional") },
                            singleLine = true,
                            trailingIcon = {
                                IconButton(onClick = { launchCamera(index) }) {
                                    Icon(
                                        imageVector = Icons.Filled.CameraAlt,
                                        contentDescription = "Tomar foto del equipo adicional"
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() })
                        )
                        IconButton(onClick = {
                            additionalEquipments.removeAt(index)
                            additionalImageUris.removeAt(index)
                        }) {
                            Icon(
                                imageVector = Icons.Filled.Clear,
                                contentDescription = "Eliminar equipo adicional"
                            )
                        }
                    }
                }
                Button(
                    onClick = { additionalEquipments.add("") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = null)
                    Text("Agregar equipo")
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = {
                    // Validar campos obligatorios
                    if (viewModel.date.isEmpty() || viewModel.ut.isEmpty()) {
                        showFieldsErrorDialog = true
                        return@Button
                    }
                    // Validar prefijo UT
                    val isValidPrefix = validPrefixes.any { prefix -> viewModel.ut.startsWith(prefix, ignoreCase = true) }
                    if (!isValidPrefix) {
                        showUtErrorDialog = true
                        return@Button
                    }
                    // Verificar duplicados
                    val allEquipments = mutableListOf<String>().apply {
                        if (viewModel.equipment.isNotEmpty() || mainImageUri != null) {
                            add(viewModel.equipment)
                        }
                        addAll(additionalEquipments.filter { it.isNotEmpty() })
                    }
                    if (allEquipments.isEmpty()) {
                        showFieldsErrorDialog = true
                        return@Button
                    }
                    if (allEquipments.distinct().size != allEquipments.size) {
                        showDuplicateEquipmentDialog = true
                        return@Button
                    }
                    // Guardar todos los equipos
                    val success = viewModel.saveEquipment(context, allEquipments)
                    if (success) {
                        savedRecords = viewModel.readEquipmentRecords(context)
                        selectedRecords = savedRecords.associate { "${it.date},${it.ut},${it.equipment}" to false }
                        viewModel.clearFields()
                        mainImageUri = null
                        additionalEquipments.clear()
                        additionalImageUris.clear()
                        showSuccessDialog = true
                    } else {
                        showFieldsErrorDialog = true
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Guardar")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    availableCsvFiles = viewModel.getAvailableCsvFiles(context)
                    showExportSelectionDialog = true
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Exportar")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = {
                    isCollapsed = !isCollapsed
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (isCollapsed) Icons.Filled.KeyboardArrowDown else Icons.Filled.KeyboardArrowUp,
                    contentDescription = if (isCollapsed) "Expandir" else "Colapsar"
                )
                Text(if (isCollapsed) "Expandir" else "Colapsar")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    if (selectedRecords.any { it.value }) {
                        showDeleteConfirmDialog = true
                    } else {
                        showNoSelectionErrorDialog = true
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Eliminar")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (savedRecords.isNotEmpty()) {
            Column {
                savedRecords.forEach { record ->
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
                                text = "${record.date} - ${record.ut} - ${record.equipment}",
                                modifier = Modifier.weight(1f)
                            )
                            Checkbox(
                                checked = selectedRecords["${record.date},${record.ut},${record.equipment}"] ?: false,
                                onCheckedChange = { isChecked ->
                                    selectedRecords = selectedRecords.toMutableMap().apply {
                                        this["${record.date},${record.ut},${record.equipment}"] = isChecked
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        if (showUtErrorDialog) {
            AlertDialog(
                onDismissRequest = { showUtErrorDialog = false },
                title = { Text("Error") },
                text = { Text("El campo UT debe comenzar con un prefijo válido (${validPrefixes.joinToString(", ")}).") },
                confirmButton = {
                    Button(onClick = { showUtErrorDialog = false }) {
                        Text("Aceptar")
                    }
                }
            )
        }
        if (showFieldsErrorDialog) {
            AlertDialog(
                onDismissRequest = { showFieldsErrorDialog = false },
                title = { Text("Error") },
                text = { Text("Todos los campos son obligatorios.") },
                confirmButton = {
                    Button(onClick = { showFieldsErrorDialog = false }) {
                        Text("Aceptar")
                    }
                }
            )
        }
        if (showSuccessDialog) {
            AlertDialog(
                onDismissRequest = { showSuccessDialog = false },
                title = { Text("Éxito") },
                text = { Text("Registros guardados exitosamente.") },
                confirmButton = {
                    Button(onClick = { showSuccessDialog = false }) {
                        Text("Aceptar")
                    }
                }
            )
        }
        if (showExportSelectionDialog) {
            AlertDialog(
                onDismissRequest = { showExportSelectionDialog = false },
                title = { Text("Seleccionar archivo para exportar") },
                text = {
                    Column {
                        Text(
                            text = "Seleccione un archivo para exportar: el Maestro contiene todos los registros, el Actual solo los de hoy, y los Anteriores son copias previas.",
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        if (availableCsvFiles.isEmpty()) {
                            Text("No hay archivos CSV disponibles.")
                        } else {
                            LazyColumn {
                                items(availableCsvFiles) { file ->
                                    val isMaster = file.name == "equipos.csv"
                                    val isCurrent = file.name.startsWith("equipos_") && file.name.endsWith(".csv") && file.name.substring(8, 18) == SimpleDateFormat("dd_MM_yy", Locale.getDefault()).format(Calendar.getInstance().time)
                                    val label = when {
                                        isMaster -> "(Maestro)"
                                        isCurrent -> "(Actual - ${viewModel.date})"
                                        else -> "(Anterior - ${file.name.substring(8, 18).replace("_", "/")})"
                                    }
                                    TextButton(
                                        onClick = {
                                            val exportFile = viewModel.exportCsv(context)
                                            if (exportFile != null) {
                                                val uri = FileProvider.getUriForFile(
                                                    context,
                                                    "com.example.reportcnd13.fileprovider",
                                                    exportFile
                                                )
                                                val intent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/csv"
                                                    putExtra(Intent.EXTRA_STREAM, uri)
                                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                }
                                                try {
                                                    context.startActivity(Intent.createChooser(intent, "Compartir archivo CSV"))
                                                } catch (e: Exception) {
                                                    Log.e("EquiposScreen", "Error sharing CSV: ${e.message}")
                                                    showExportErrorDialog = true
                                                }
                                            } else { // <-- AQUÍ ESTABA EL ERROR
                                                showExportErrorDialog = true
                                            }
                                            showExportSelectionDialog = false
                                        },
                                        modifier = if (isCurrent) Modifier.background(Color.LightGray.copy(alpha = 0.3f)) else Modifier
                                    ) {
                                        Text("${file.name} $label")
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = { showExportSelectionDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
        if (showExportErrorDialog) {
            AlertDialog(
                onDismissRequest = { showExportErrorDialog = false },
                title = { Text("Error") },
                text = { Text("No se pudo exportar el archivo.") },
                confirmButton = {
                    Button(onClick = { showExportErrorDialog = false }) {
                        Text("Aceptar")
                    }
                }
            )
        }
        if (showReadErrorDialog) {
            AlertDialog(
                onDismissRequest = { showReadErrorDialog = false },
                title = { Text("Error al cargar registros") },
                text = { Text("No se pudieron cargar los registros de equipos. Verifique el archivo equipos.csv.") },
                confirmButton = {
                    Button(onClick = { showReadErrorDialog = false }) {
                        Text("Aceptar")
                    }
                }
            )
        }
        if (showDeleteConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirmDialog = false },
                title = { Text("Confirmar eliminación") },
                text = {
                    val count = selectedRecords.count { it.value }
                    Text("¿Desea eliminar $count registro(s) seleccionado(s)?")
                },
                confirmButton = {
                    Button(onClick = {
                        val recordsToDelete = selectedRecords.filter { it.value }.keys.map { key ->
                            val parts = key.split(",")
                            EquipmentRecord(parts[0], parts[1], parts[2])
                        }
                        val success = viewModel.deleteSelectedRecords(context, recordsToDelete)
                        if (success) {
                            savedRecords = viewModel.readEquipmentRecords(context)
                            selectedRecords = savedRecords.associate { "${it.date},${it.ut},${it.equipment}" to false }
                        } else {
                            showDeleteErrorDialog = true
                        }
                        showDeleteConfirmDialog = false
                    }) {
                        Text("Confirmar")
                    }
                },
                dismissButton = {
                    Button(onClick = { showDeleteConfirmDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
        if (showDeleteErrorDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteErrorDialog = false },
                title = { Text("Error al eliminar") },
                text = { Text("No se pudo eliminar el registro. Intente nuevamente.") },
                confirmButton = {
                    Button(onClick = { showDeleteErrorDialog = false }) {
                        Text("Aceptar")
                    }
                }
            )
        }
        if (showNoSelectionErrorDialog) {
            AlertDialog(
                onDismissRequest = { showNoSelectionErrorDialog = false },
                title = { Text("Error") },
                text = { Text("No se han seleccionado registros para eliminar.") },
                confirmButton = {
                    Button(onClick = { showNoSelectionErrorDialog = false }) {
                        Text("Aceptar")
                    }
                }
            )
        }
        if (showDuplicateEquipmentDialog) {
            AlertDialog(
                onDismissRequest = { showDuplicateEquipmentDialog = false },
                title = { Text("Error: Equipos duplicados") },
                text = { Text("Se han ingresado nombres de equipos idénticos. Por favor, corríjalos para que sean únicos.") },
                confirmButton = {
                    Button(onClick = { showDuplicateEquipmentDialog = false }) {
                        Text("Aceptar")
                    }
                }
            )
        }
        if (showCameraErrorDialog) {
            AlertDialog(
                onDismissRequest = { showCameraErrorDialog = false },
                title = { Text("Error en la cámara") },
                text = { Text("No se pudo capturar la imagen. Verifique los permisos de la cámara y almacenamiento o intente nuevamente.") },
                confirmButton = {
                    Button(onClick = { showCameraErrorDialog = false }) {
                        Text("Aceptar")
                    }
                }
            )
        }
    }
}