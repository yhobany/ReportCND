# ReportCND13

## Descripción General del Proyecto

`ReportCND13` es una aplicación Android nativa diseñada para la gestión y el registro de reportes de mantenimiento industrial en campo. El objetivo principal de la aplicación es permitir a los técnicos registrar rápidamente observaciones, puntos de inspección y equipos (incluyendo fotografías) directamente desde un dispositivo móvil.

La aplicación almacena todos los datos localmente en el dispositivo en archivos de formato `.csv` y `.txt` para garantizar la simplicidad y el funcionamiento sin conexión.

## Características Principales

La aplicación se divide en tres módulos principales accesibles mediante pestañas:

### 1. Register (Registro)
* **Propósito:** Registrar nuevos hallazgos o novedades.
* **Funcionalidad:**
    * Formulario de entrada para **UT** (Unidad Técnica), **Punto** (de inspección) y **Descripción**.
    * La fecha se establece automáticamente como la fecha actual del sistema.
    * Valida que la **UT** pertenezca a un prefijo de planta válido (ej. "PFM6", "PP20", etc.).
    * Guarda los datos en `registro.txt`.

### 2. Report (Reporte)
* **Propósito:** Consultar, filtrar y depurar los registros históricos.
* **Funcionalidad:**
    * Filtra los registros de `registro.txt` por **Rango de Fechas**, **Planta** o **UT**.
    * Muestra los resultados en tarjetas individuales.
    * Permite la selección múltiple y la **eliminación** de registros.

### 3. Equipos
* **Propósito:** Registrar equipos específicos (motores, reductores, etc.) asociados a una UT.
* **Funcionalidad:**
    * Permite la entrada de un **Equipo Principal** y múltiples **Equipos Adicionales**.
    * **Integración con Cámara:** Permite tomar fotografías que se guardan con un nombre consecutivo único (ej. `PFM6-001.jpg`), y ese nombre se utiliza como el "equipo".
    * **Exportación de Datos:** Exporta los registros de equipos (`equipos.csv`) a un nuevo archivo CSV filtrado que contiene **solo los registros del día actual**.

## Tecnologías Utilizadas

* **Lenguaje:** Kotlin
* **Interfaz de Usuario (UI):** Jetpack Compose (Modern UI Toolkit)
* **Almacenamiento:** Sistema de archivos interno de Android (archivos `.csv` y `.txt`).
* **Gestión de Cámara:** `ActivityResultLauncher` y `FileProvider`.