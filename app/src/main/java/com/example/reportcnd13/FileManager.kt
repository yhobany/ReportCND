package com.example.reportcnd13

import android.content.Context
import android.os.Environment
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// Data class para representar un registro de equipos.csv
data class EquipmentRecord(val date: String, val ut: String, val equipment: String)

object FileManager {

    /**
     * Guarda un registro en registro.txt para la pestaña "Register".
     * Formato: Fecha,UT,Punto,Descripción
     */
    fun saveDataToFile(context: Context, date: String, ut: String, point: String, description: String): Boolean {
        return try {
            val file = File(context.filesDir, "registro.txt")
            val data = "$date,$ut,$point,$description\n"
            file.appendText(data)
            true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Guarda un registro en equipos.csv para la pestaña "Equipos".
     * Formato: Fecha,UT,Equipo
     */
    fun saveEquipmentToCsv(context: Context, date: String, ut: String, equipment: String): Boolean {
        return try {
            val file = File(context.filesDir, "equipos.csv")
            val data = "$date,$ut,$equipment\n"
            file.appendText(data)
            true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Genera una copia fechada de equipos.csv con solo los registros de la fecha actual.
     * Nombre: equipos_DD_MM_YY.csv
     */
    fun generateDatedCsvFileWithFilter(context: Context): File? {
        val masterFile = File(context.filesDir, "equipos.csv")
        if (!masterFile.exists()) return null

        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val currentDate = dateFormat.format(Calendar.getInstance().time)
        val datedFileName = "equipos_${SimpleDateFormat("dd_MM_yy", Locale.getDefault()).format(Calendar.getInstance().time)}.csv"
        val datedFile = File(context.filesDir, datedFileName)

        val records = readEquipmentRecords(context)
        val filteredRecords = records.filter { it.date == currentDate }

        if (filteredRecords.isNotEmpty()) {
            try {
                datedFile.writeText("")
                filteredRecords.forEach { record ->
                    datedFile.appendText("${record.date},${record.ut},${record.equipment}\n")
                }
            } catch (e: IOException) {
                e.printStackTrace()
                return null
            }
        } else {
            // Si no hay registros para la fecha actual, copia el archivo vacío o no lo crea
            if (!datedFile.exists()) {
                try {
                    masterFile.copyTo(datedFile, overwrite = true)
                } catch (e: IOException) {
                    e.printStackTrace()
                    return null
                }
            }
        }
        return datedFile
    }

    /**
     * Lista todos los archivos CSV disponibles que comienzan con "equipos" en el directorio interno.
     */
    fun getAvailableCsvFiles(context: Context): List<File> {
        val dir = context.filesDir
        return dir.listFiles { _, name ->
            name.startsWith("equipos") && name.endsWith(".csv")
        }?.toList() ?: emptyList()
    }

    /**
     * Devuelve el archivo equipos.csv para exportación.
     */
    fun getEquipmentCsvFile(context: Context): File? {
        val file = File(context.filesDir, "equipos.csv")
        return if (file.exists()) file else null
    }

    /**
     * Genera el siguiente número consecutivo para un equipo (por ejemplo, MOTOR1, MOTOR2).
     */
    fun getNextEquipmentNumber(context: Context, equipmentBase: String): String {
        val file = File(context.filesDir, "equipos.csv")
        val existingEquipments = mutableSetOf<String>()

        if (file.exists()) {
            try {
                file.readLines().forEach { line ->
                    val parts = line.split(",")
                    if (parts.size >= 3) {
                        existingEquipments.add(parts[2])
                    }
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }

        // Si el equipo no existe, devolverlo sin modificar
        if (equipmentBase !in existingEquipments) {
            return equipmentBase
        }

        // Para nombres simples (por ejemplo, MOTOR), generar MOTOR1, MOTOR2, etc.
        val baseName = equipmentBase.replace(Regex("\\d+$"), "")
        var number = 1
        var newName = equipmentBase

        while (newName in existingEquipments) {
            newName = "$baseName$number"
            number++
        }
        return newName
    }

    /**
     * Genera el siguiente nombre consecutivo para una imagen (por ejemplo, PFM6-001.jpg, PFM6-002.jpg).
     */
    fun getNextImageName(context: Context, ut: String): String {
        val prefix = ut.take(4).uppercase() // Toma las primeras 4 letras de UT
        val prefs = context.getSharedPreferences("ImageCounterPrefs", Context.MODE_PRIVATE)
        val counterKey = "image_counter_$prefix" // Clave única por prefijo
        var counter = prefs.getInt(counterKey, 1) // Inicia en 1 si no existe
        val fileName = "$prefix-${String.format("%03d", counter)}.jpg" // Ejemplo: PFM6-001.jpg
        counter++ // Incrementa el contador
        prefs.edit().putInt(counterKey, counter).apply() // Guarda el nuevo contador
        return fileName
    }

    /**
     * Busca registros en registro.txt para la pestaña "Report".
     * Filtra por fecha, UT y planta.
     */
    fun searchInFile(context: Context, startDate: String, endDate: String, ut: String, plant: String): List<String> {
        val results = mutableListOf<String>()
        val file = File(context.filesDir, "registro.txt")
        if (!file.exists()) return results

        val start = parseDate(startDate)
        val end = parseDate(endDate)

        try {
            file.readLines().forEach { line ->
                val parts = line.split(",")
                if (parts.size >= 4) {
                    val recordDate = parseDate(parts[0])
                    val recordUt = parts[1]
                    val matchesDate = when {
                        start != null && end != null -> recordDate != null && recordDate in start..end
                        start != null -> recordDate != null && recordDate >= start
                        end != null -> recordDate != null && recordDate <= end
                        else -> true
                    }

                    val matchesUt = ut.isEmpty() || recordUt.contains(ut, ignoreCase = true)
                    val matchesPlant = plant.isEmpty() || recordUt.startsWith(plant, ignoreCase = true)

                    if (matchesDate && matchesUt && matchesPlant) {
                        results.add(line)
                    }
                }
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return results
    }

    /**
     * Elimina registros específicos de registro.txt para la pestaña "Report".
     */
    fun deleteRecords(context: Context, recordsToDelete: List<String>): Boolean {
        val file = File(context.filesDir, "registro.txt")
        if (!file.exists()) return false

        val lines = file.readLines().toMutableList()
        var modified = false

        recordsToDelete.forEach { record ->
            if (lines.remove(record)) {
                modified = true
            }
        }

        return try {
            if (modified) {
                file.writeText(lines.joinToString("\n"))
                if (lines.isNotEmpty()) {
                    file.appendText("\n")
                }
            }
            true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Lee todos los registros de equipos.csv y los devuelve como una lista de EquipmentRecord.
     */
    fun readEquipmentRecords(context: Context): List<EquipmentRecord> {
        val file = File(context.filesDir, "equipos.csv")
        val records = mutableListOf<EquipmentRecord>()
        if (!file.exists()) return records

        try {
            file.readLines().forEach { line ->
                if (line.isNotBlank()) {
                    val parts = line.split(",")
                    if (parts.size >= 3) {
                        records.add(EquipmentRecord(parts[0], parts[1], parts[2]))
                    }
                }
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return records
    }

    /**
     * Elimina un registro específico de equipos.csv.
     * @param context Contexto de la aplicación.
     * @param record Registro a eliminar (Fecha,UT,Equipo).
     * @return true si la eliminación fue exitosa, false en caso de error.
     */
    fun deleteEquipmentRecord(context: Context, record: EquipmentRecord): Boolean {
        val file = File(context.filesDir, "equipos.csv")
        if (!file.exists()) return false

        val lines = file.readLines().toMutableList()
        val recordLine = "${record.date},${record.ut},${record.equipment}"
        var modified = false

        if (lines.remove(recordLine)) {
            modified = true
        }

        // Eliminar la imagen asociada si existe
        if (record.equipment.endsWith(".jpg")) {
            val imageFile = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                "ReportCND13/${record.equipment}"
            )
            if (imageFile.exists()) {
                imageFile.delete()
            }
        }

        return try {
            if (modified) {
                file.writeText(lines.joinToString("\n"))
                if (lines.isNotEmpty()) {
                    file.appendText("\n")
                }
            }
            true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Elimina múltiples registros de equipos.csv.
     * @param context Contexto de la aplicación.
     * @param records Lista de registros a eliminar (Fecha,UT,Equipo).
     * @return true si al menos un registro fue eliminado exitosamente, false en caso de error.
     */
    fun deleteMultipleEquipmentRecords(context: Context, records: List<EquipmentRecord>): Boolean {
        val file = File(context.filesDir, "equipos.csv")
        if (!file.exists()) return false

        val lines = file.readLines().toMutableList()
        val recordLines = records.map { "${it.date},${it.ut},${it.equipment}" }
        var modified = false

        recordLines.forEach { recordLine ->
            if (lines.remove(recordLine)) {
                modified = true
            }
        }

        // Eliminar imágenes asociadas
        records.forEach { record ->
            if (record.equipment.endsWith(".jpg")) {
                val imageFile = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                    "ReportCND13/${record.equipment}"
                )
                if (imageFile.exists()) {
                    imageFile.delete()
                }
            }
        }

        return try {
            if (modified) {
                file.writeText(lines.joinToString("\n"))
                if (lines.isNotEmpty()) {
                    file.appendText("\n")
                }
            }
            true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Convierte una fecha en formato DD/MM/YYYY a milisegundos para comparaciones.
     */
    private fun parseDate(dateStr: String): Long? {
        return try {
            val parts = dateStr.split("/")
            if (parts.size == 3) {
                val day = parts[0].toInt()
                val month = parts[1].toInt() - 1 // Meses en Calendar son 0-based
                val year = parts[2].toInt()
                Calendar.getInstance().apply {
                    set(year, month, day, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}