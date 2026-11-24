package com.epross.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun PestGuideScreen(
    pestName: String = "Mosca Blanca (Bemisia tabaci)",
    navController: NavController? = null
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Guía de Control de Plagas", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(pestName, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Tratamiento preventivo: Aplicación de jabón potásico o aceite de neem en horas tempranas de la mañana.")
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        navController?.navigate("ai_assistant?prompt=Tratamiento y plan de control para $pestName")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("🤖 Consultar Diagnóstico Completo con IA")
                }
            }
        }
    }
}
