package com.example.reportcnd13

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class RegistroViewModel : ViewModel() {
    var date by mutableStateOf("")
    var ut by mutableStateOf("")
    var point by mutableStateOf("")
    var description by mutableStateOf("")

    fun saveData(context: Context): Boolean {
        return FileManager.saveDataToFile(context, date, ut, point, description)
    }

    fun clearFields() {
        date = ""
        ut = ""
        point = ""
        description = ""
    }
}