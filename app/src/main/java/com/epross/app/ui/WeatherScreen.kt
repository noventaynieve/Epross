package com.epross.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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

data class DayForecast(
    val day: String,
    val temp: String,
    val icon: String,
    val condition: String,
    val rainProb: String,
    val isRainy: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen() {
    var isRefreshing by remember { mutableStateOf(false) }
    var lastSyncTime by remember { mutableStateOf("Hace 2 min") }
    val scope = rememberCoroutineScope()

    val forecastList = listOf(
        DayForecast("Hoy", "27°C / 16°C", "☀️", "Soleado", "5%"),
        DayForecast("Mañana", "25°C / 15°C", "⛅", "Parcial Nublado", "20%"),
        DayForecast("Miércoles", "21°C / 14°C", "🌧️", "Lluvia Moderada", "85%", isRainy = true),
        DayForecast("Jueves", "24°C / 15°C", "⛅", "Nublado", "15%"),
        DayForecast("Viernes", "28°C / 17°C", "☀️", "Soleado", "0%")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Título y Botón de Actualizar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Información Meteorológica", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Estación Local: Lote Norte - Valle Agrícola", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(
                    onClick = {
                        scope.launch {
                            isRefreshing = true
                            delay(1000)
                            lastSyncTime = "Justo ahora"
                            isRefreshing = false
                        }
                    },
                    enabled = !isRefreshing
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text("🔄", fontSize = 18.sp)
                    }
                }
            }
        }

        // Tarjeta Principal de Clima Actual
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("☀️", fontSize = 42.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("27°C", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Text("Soleado • Máx 29° / Min 16°", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        AssistChip(
                            onClick = {},
                            label = { Text(lastSyncTime, fontSize = 10.sp) }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(12.dp))

                    // Variables meteorológicas clave para agricultura
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("💧 Humedad", style = MaterialTheme.typography.labelSmall)
                            Text("48%", fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("💨 Viento", style = MaterialTheme.typography.labelSmall)
                            Text("12 km/h NE", fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("☀️ Índice UV", style = MaterialTheme.typography.labelSmall)
                            Text("7 (Alto)", fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("🌱 ET0 (Evapo.)", style = MaterialTheme.typography.labelSmall)
                            Text("4.8 mm/día", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Alerta / Recomendación Agronómica de Riego
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("💡", fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Recomendación de Riego del Día", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "Evapotranspiración normal (4.8 mm). Con 5% de probabilidad de lluvia, mantén el plan de riego por goteo programado (45 min) temprano.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        // Pronóstico a 5 Días
        item {
            Text("📅 Pronóstico a 5 Días", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(forecastList) { forecast ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (forecast.isRainy) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.width(130.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(forecast.day, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(forecast.icon, fontSize = 28.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(forecast.temp, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            Text(forecast.condition, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            SuggestionChip(
                                onClick = {},
                                label = { Text("🌧️ ${forecast.rainProb}", fontSize = 10.sp) }
                            )
                        }
                    }
                }
            }
        }

        // Alertas Agrícolas Meteorológicas
        item {
            Text("⚠️ Alertas de Campo Meteorológicas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("🌧️", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Lluvia Probable el Miércoles (18 mm)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Se recomienda suspender la aplicación foliar de plaguicidas 24 horas antes para evitar lavado.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
