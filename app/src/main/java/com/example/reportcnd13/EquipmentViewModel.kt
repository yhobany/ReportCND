package com.example.reportcnd13

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EquipmentViewModel : ViewModel() {
    var date by mutableStateOf(SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Calendar.getInstance().time))
    var ut by mutableStateOf("")
    var equipment by mutableStateOf("")

    fun saveEquipment(context: Context, equipments: List<String>): Boolean {
        var success = true
        equipments.forEach { equipment ->
            val equipmentName = FileManager.getNextEquipmentNumber(context, equipment)
            if (!FileManager.saveEquipmentToCsv(context, date, ut, equipmentName)) {
                success = false
            }
        }
        return success
    }

    fun readEquipmentRecords(context: Context): List<EquipmentRecord> {
        return FileManager.readEquipmentRecords(context)
    }

    fun exportCsv(context: Context): File? {
        return FileManager.generateDatedCsvFileWithFilter(context)
    }

    fun getAvailableCsvFiles(context: Context): List<File> {
        return FileManager.getAvailableCsvFiles(context)
    }

    fun clearFields() {
        ut = ""
        equipment = ""
        date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Calendar.getInstance().time)
    }

    fun deleteSelectedRecords(context: Context, records: List<EquipmentRecord>): Boolean {
        return FileManager.deleteMultipleEquipmentRecords(context, records)
    }

    fun getNextImageName(context: Context, ut: String): String {
        return FileManager.getNextImageName(context, ut)
    }
}