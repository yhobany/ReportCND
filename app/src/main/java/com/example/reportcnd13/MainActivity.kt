package com.example.reportcnd13

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
// --- NUEVA IMPORTACIÓN ---
// Necesitamos esto para acceder a las opciones de orientación
import android.content.pm.ActivityInfo
// --- FIN NUEVA IMPORTACIÓN ---
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.reportcnd13.ui.theme.ReportCND13Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --- CAMBIO AÑADIDO: Forzar orientación vertical ---
        // Esto bloquea la app permanentemente en modo retrato (vertical)
        // y evita que rote al girar el dispositivo.
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        // --- FIN DEL CAMBIO ---

        enableEdgeToEdge()
        setContent {
            ReportCND13Theme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Register", "Report", "Equipos")

    Scaffold(
        topBar = {
            TabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.statusBarsPadding()
            ) {
                tabs.forEachIndexed { index, title ->

                    val isSelected = (selectedTab == index)
                    val tabBackgroundColor = if (isSelected) {
                        when (index) {
                            0 -> Color(0xFFE8F5E9) // Verde claro para Register
                            1 -> Color(0xFFFFFDE7) // Amarillo claro para Report
                            2 -> Color(0xFFE3F2FD) // Azul claro para Equipos
                            else -> Color.Transparent
                        }
                    } else {
                        Color.Transparent // Pestañas inactivas sin fondo
                    }

                    Tab(
                        text = { Text(title) },
                        selected = isSelected,
                        onClick = {
                            selectedTab = index
                            navController.navigate(
                                when (index) {
                                    0 -> "register"
                                    1 -> "report"
                                    else -> "equipos"
                                }
                            )
                        },
                        modifier = Modifier.background(tabBackgroundColor)
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "register",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("register") { RegisterScreen() }
            composable("report") { ReportScreenContent() }
            composable("equipos") { EquiposScreen() }
        }
    }
}