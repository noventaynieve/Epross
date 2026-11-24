package com.epross.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

data class DailyTask(val id: String, val text: String, var done: Boolean)

@Composable
fun TasksScreen(
    navController: NavController,
    reportsViewModel: ReportsViewModel = viewModel()
) {
    val reports by reportsViewModel.reports.collectAsState()

    var dailyTasks by remember {
        mutableStateOf(
            listOf(
                DailyTask("1", "Muestreo de suelo en Lote Norte", false),
                DailyTask("2", "Verificar trampas cromáticas para Mosca Blanca", true),
                DailyTask("3", "Programar fertirriego para Lote Sur", false)
            )
        )
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("new_report") }) {
                Text("+", fontSize = 24.sp)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Accesos Rápidos Principales
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { navController.navigate("pest_detection") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cámara IA", fontSize = 12.sp)
                    }
                    Button(
                        onClick = { navController.navigate("ai_assistant") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Asistente IA", fontSize = 12.sp)
                    }
                    Button(
                        onClick = { navController.navigate("parcel_map") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Mapa GIS", fontSize = 12.sp)
                    }
                }
            }

            // Resumen Agronómico / Métricas Rápidas
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("🌾 Lotes", style = MaterialTheme.typography.labelSmall)
                            Text("4 Activos", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("💧 Humedad", style = MaterialTheme.typography.labelSmall)
                            Text("78% Optima", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("☀️ Clima", style = MaterialTheme.typography.labelSmall)
                            Text("27°C Soleado", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // Checklist de Tareas Diarias
            item {
                Text("📋 Tareas de Campo del Día", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            items(dailyTasks, key = { it.id }) { task ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = task.text,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Checkbox(
                            checked = task.done,
                            onCheckedChange = { isChecked ->
                                dailyTasks = dailyTasks.map {
                                    if (it.id == task.id) it.copy(done = isChecked) else it
                                }
                            }
                        )
                    }
                }
            }

            // Sección de Reportes en Room DB
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📁 Reportes Guardados (Room DB)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (reports.isEmpty()) {
                        TextButton(onClick = { reportsViewModel.seedSampleReports() }) {
                            Text("🌱 Cargar Ejemplos", fontSize = 12.sp)
                        }
                    }
                }
            }

            if (reports.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("No hay reportes guardados aún en Room.", style = MaterialTheme.typography.bodyMedium)
                            Text("Presiona '+' para crear uno nuevo o 'Cargar Ejemplos' arriba.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            } else {
                items(reports, key = { it.id }) { report ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { navController.navigate("report_detail/${report.id}") }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = report.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (report.description.isNotBlank()) {
                                    Text(text = report.description, style = MaterialTheme.typography.bodySmall)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SuggestionChip(
                                        onClick = {},
                                        label = { Text(report.parcelId, fontSize = 10.sp) }
                                    )
                                    if (report.isSynced) {
                                        Text("✓ Sincronizado", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterVertically))
                                    }
                                }
                            }
                            TextButton(onClick = { reportsViewModel.deleteReport(report) }) {
                                Text("Eliminar", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}
