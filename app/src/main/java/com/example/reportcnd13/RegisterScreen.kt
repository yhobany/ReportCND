package com.example.reportcnd13

// Importaciones ELIMINADAS (DatePicker)
// import android.app.DatePickerDialog
// import android.widget.DatePicker
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
// Importación ELIMINADA
// import androidx.compose.material.icons.Icons
// import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
// Importación ELIMINADA
// import java.util.Calendar

@Composable
fun RegisterScreen(viewModel: RegistroViewModel = viewModel()) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val pointOptions = listOf(
        "Vib/soporte", "Vib/reductor", "Roce",
        "Holgura", "Golpeteo", "Ruido/bandas",
        "Alta/temp", "Vib/estructural",
        "Soltura/sop", "Ruido/acop",
        "Engranamiento", "Falta/lub", "NA - None"
    )
    var showPointDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showDuplicateDialog by remember { mutableStateOf(false) }
    var showFieldsErrorDialog by remember { mutableStateOf(false) }

    var lastSavedRecord by remember { mutableStateOf<String?>(null) }

    val validPrefixes = listOf("PFM6", "PFM4", "PCM1", "PCM3", "PP30", "PP40",

        "PP50", "PP90", "PP95","PP20", "PR",

    )

    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {

        // BLOQUE DE FECHA MODIFICADO (Ya no es editable)
        Text("Fecha")
        Text(
            text = viewModel.date,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            style = MaterialTheme.typography.bodyLarge
        )
        // FIN DEL BLOQUE MODIFICADO

        Spacer(modifier = Modifier.height(8.dp))

        Text("UT")
        TextField(
            value = viewModel.ut,
            onValueChange = { newText -> viewModel.ut = newText.uppercase() },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Ingrese UT") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Punto")
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextField(
                value = viewModel.point,
                onValueChange = { viewModel.point = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Seleccione punto") },
                readOnly = true
            )
            Button(onClick = { showPointDialog = true }, modifier = Modifier.padding(start = 8.dp)) {
                Text("Sel")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text("Descripción")
        TextField(
            value = viewModel.description,
            onValueChange = { viewModel.description = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            placeholder = { Text("Ingrese descripción") },
            maxLines = 5,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = { keyboardController?.hide() }
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { (context as androidx.activity.ComponentActivity).finish() }) {
                Text("Salir")
            }
            Button(onClick = {
                keyboardController?.hide()

                val isValidPrefix = validPrefixes.any { prefix ->
                    viewModel.ut.startsWith(prefix, ignoreCase = true)
                }
                if (!isValidPrefix) {
                    showErrorDialog = true
                    return@Button
                }

                if (viewModel.date.isBlank() || viewModel.ut.isBlank() || viewModel.point.isBlank()) {
                    showFieldsErrorDialog = true
                    return@Button
                }

                val currentRecord = "${viewModel.date}|${viewModel.ut}|${viewModel.point}|${viewModel.description}"

                if (lastSavedRecord != null && lastSavedRecord == currentRecord) {
                    showDuplicateDialog = true
                } else {
                    val success = viewModel.saveData(context)
                    if (success) {
                        lastSavedRecord = currentRecord
                        showSuccessDialog = true
                    }
                }
            }) {
                Text("Guardar")
            }
            Button(onClick = { viewModel.clearFields() }) {
                Text("Limpiar")
            }
        }

        if (showPointDialog) {
            AlertDialog(
                onDismissRequest = { showPointDialog = false },
                title = { Text("Seleccione el punto") },
                text = {
                    Column {
                        pointOptions.forEach { option ->
                            Text(
                                text = option,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.point = option
                                        showPointDialog = false
                                    }
                                    .padding(8.dp)
                            )
                        }
                    }
                },
                confirmButton = {}
            )
        }

        if (showErrorDialog) {
            AlertDialog(
                onDismissRequest = { showErrorDialog = false },
                title = { Text("Prefijo de planta inválido") },
                text = { Text("El campo UT debe comenzar con uno de los prefijos siguientes: PFM6, PFM4, PCM1, PCM3, PP30, PP40, PP50, PP90, PP95. Por favor revise su entrada.") },
                confirmButton = {
                    Button(onClick = { showErrorDialog = false }) {
                        Text("OK")
                    }
                }
            )
        }

        if (showSuccessDialog) {
            AlertDialog(
                onDismissRequest = { showSuccessDialog = false },
                title = { Text("Registro Guardado") },
                text = { Text("El registro ha sido guardado exitosamente.") },
                confirmButton = {
                    Button(onClick = { showSuccessDialog = false }) {
                        Text("OK")
                    }
                }
            )
        }

        if (showDuplicateDialog) {
            AlertDialog(
                onDismissRequest = { showDuplicateDialog = false },
                title = { Text("Advertencia") },
                text = { Text("Estás a punto de guardar un registro idéntico al último. ¿Deseas continuar?") },
                confirmButton = {
                    Button(onClick = {
                        val success = viewModel.saveData(context)
                        if (success) {
                            lastSavedRecord = "${viewModel.date}|${viewModel.ut}|${viewModel.point}|${viewModel.description}"
                            showSuccessDialog = true
                        }
                        showDuplicateDialog = false
                    }) {
                        Text("Confirmar")
                    }
                },
                dismissButton = {
                    Button(onClick = { showDuplicateDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        if (showFieldsErrorDialog) {
            AlertDialog(
                onDismissRequest = { showFieldsErrorDialog = false },
                title = { Text("Error") },
                text = { Text("Error al guardar el registro - Llene todos los campos") },
                confirmButton = {
                    Button(onClick = { showFieldsErrorDialog = false }) {
                        Text("OK")
                    }
                }
            )
        }
    }
}