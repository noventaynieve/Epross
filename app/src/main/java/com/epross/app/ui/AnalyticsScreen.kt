package com.epross.app.ui

import androidx.compose.animation.core.animateFloatAsState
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class CostCategory(
    val title: String,
    val amount: Int,
    val percentage: Float,
    val icon: String
)

data class ParcelAnalytics(
    val parcelName: String,
    val crop: String,
    val estimatedYield: String,
    val cost: String,
    val status: String,
    val isGood: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen() {
    var selectedPeriod by remember { mutableStateOf("Ciclo 2026") }
    var isExporting by remember { mutableStateOf(false) }
    var exportSuccess by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val periods = listOf("Ciclo 2026", "Últimos 6 Meses", "Año 2025")

    val costBreakdown = listOf(
        CostCategory("Riego y Energía", 4200, 0.34f, "💧"),
        CostCategory("Fertilizantes y Nutrición", 3850, 0.31f, "🌱"),
        CostCategory("Mano de Obra y Maquinaria", 2900, 0.23f, "🚜"),
        CostCategory("Control de Plagas y Fungicidas", 1500, 0.12f, "🐛")
    )

    val parcelPerformance = listOf(
        ParcelAnalytics("Lote Norte", "Maíz Híbrido", "9.2 Ton/Ha", "$4,100 MXN", "Rendimiento Excelente", true),
        ParcelAnalytics("Lote Sur", "Tomate Saladette", "8.1 Ton/Ha", "$3,950 MXN", "Rendimiento Normal", true),
        ParcelAnalytics("Lote Este", "Aguacate Hass", "8.2 Ton/Ha", "$4,400 MXN", "Rendimiento Óptimo", true)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Encabezado y Acción de Exportar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Analítica y Reportes", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Rendimiento de Cultivo y Costos Operativos", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(
                    onClick = {
                        scope.launch {
                            isExporting = true
                            delay(1200)
                            isExporting = false
                            exportSuccess = true
                            delay(2500)
                            exportSuccess = false
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isExporting
                ) {
                    if (isExporting) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                    } else if (exportSuccess) {
                        Text("✓ Exportado", fontSize = 12.sp)
                    } else {
                        Text("📥 Exportar PDF", fontSize = 12.sp)
                    }
                }
            }
        }

        // Filtro por Período
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                periods.forEach { period ->
                    FilterChip(
                        selected = selectedPeriod == period,
                        onClick = { selectedPeriod = period },
                        label = { Text(period, fontSize = 12.sp) }
                    )
                }
            }
        }

        // Resumen Financiero y Agronómico (KPIs)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("🌾 Rendimiento Est.", style = MaterialTheme.typography.labelSmall)
                            Text("8.5 Ton/Ha", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("+12% vs ciclo anterior", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("💰 Costo Acumulado", style = MaterialTheme.typography.labelSmall)
                            Text("$12,450 MXN", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            Text("-5% del presupuesto", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("💵 Ganancia Est.", style = MaterialTheme.typography.labelSmall)
                            Text("$145,000 MXN", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("📐 Superficie Total", style = MaterialTheme.typography.labelSmall)
                            Text("15.4 Hectáreas", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }

        // Sugerencia de Optimización con IA
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("🤖", fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Optimización Epross AI", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Ajustando la fertilización foliar un 10% en Lote Sur durante la floración, se proyecta un ahorro de $850 MXN manteniendo 8.5 Ton/Ha.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        // Desglose de Costos Operativos por Categoría
        item {
            Text("📊 Desglose de Costos Operativos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(costBreakdown) { item ->
            val animatedProgress by animateFloatAsState(targetValue = item.percentage, label = "progress")

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.icon, fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(item.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }
                        Text("$${item.amount} MXN", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }

        // Rendimiento Detallado por Lote
        item {
            Text("🌾 Rendimiento por Lote", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(parcelPerformance) { parcel ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(parcel.parcelName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Cultivo: ${parcel.crop}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SuggestionChip(
                                onClick = {},
                                label = { Text(parcel.estimatedYield, fontSize = 10.sp) }
                            )
                            SuggestionChip(
                                onClick = {},
                                label = { Text("Costo: ${parcel.cost}", fontSize = 10.sp) }
                            )
                        }
                    }
                    AssistChip(
                        onClick = {},
                        label = { Text("🟢 ${parcel.status}", fontSize = 10.sp) }
                    )
                }
            }
        }
    }
}
