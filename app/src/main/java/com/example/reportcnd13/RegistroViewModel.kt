package com.example.reportcnd13

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
// IMPORTACIONES NECESARIAS (Asegúrate de que estén)
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class RegistroViewModel : ViewModel() {

    // CAMBIO CLAVE:
    // Aquí inicializamos la variable 'date' con la fecha actual.
    // La versión anterior probablemente decía: var date by mutableStateOf("")
    var date by mutableStateOf(SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Calendar.getInstance().time))

    var ut by mutableStateOf("")
    var point by mutableStateOf("")
    var description by mutableStateOf("")

    fun saveData(context: Context): Boolean {
        return FileManager.saveDataToFile(context, date, ut, point, description)
    }

    fun clearFields() {
        // Al limpiar, también reseteamos a la fecha actual, no a vacío
        date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Calendar.getInstance().time)
        ut = ""
        point = ""
        description = ""
    }
}