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

data class InventoryItem(
    val id: String,
    val name: String,
    val category: String,
    var stock: Int,
    val unit: String,
    val minStockThreshold: Int = 30
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen() {
    var itemsList by remember {
        mutableStateOf(
            listOf(
                InventoryItem("1", "Fertilizante NPK 15-15-15", "Fertilizantes", 450, "kg", 50),
                InventoryItem("2", "Aceite de Neem Biológico", "Control Plagas", 18, "L", 25),
                InventoryItem("3", "Jabón Potásico Concentrado", "Control Plagas", 60, "L", 20),
                InventoryItem("4", "Semillas Maíz Híbrido DK-390", "Semillas", 120, "kg", 40),
                InventoryItem("5", "Fungicida Ciproconazol 25 EC", "Fungicidas", 12, "L", 15),
                InventoryItem("6", "Sulfato de Amonio", "Fertilizantes", 300, "kg", 50)
            )
        )
    }

    var selectedCategory by remember { mutableStateOf("Todos") }
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    var newName by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("Fertilizantes") }
    var newStock by remember { mutableStateOf("") }
    var newUnit by remember { mutableStateOf("kg") }

    val categories = listOf("Todos", "Fertilizantes", "Control Plagas", "Semillas", "Fungicidas")

    val filteredItems = itemsList.filter { item ->
        val matchesCategory = (selectedCategory == "Todos") || (item.category == selectedCategory)
        val matchesSearch = item.name.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesSearch
    }

    val lowStockCount = itemsList.count { it.stock <= it.minStockThreshold }
    val totalProducts = itemsList.size

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Agregar Nuevo Insumo", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Nombre del Producto / Insumo") },
                        placeholder = { Text("Ej: Urea Agrícola 46%") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newCategory,
                        onValueChange = { newCategory = it },
                        label = { Text("Categoría") },
                        placeholder = { Text("Ej: Fertilizantes") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newStock,
                            onValueChange = { newStock = it },
                            label = { Text("Cantidad Inicial") },
                            placeholder = { Text("100") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = newUnit,
                            onValueChange = { newUnit = it },
                            label = { Text("Unidad") },
                            placeholder = { Text("kg / L") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = newStock.toIntOrNull() ?: 0
                        if (newName.isNotBlank()) {
                            val newItem = InventoryItem(
                                id = java.util.UUID.randomUUID().toString(),
                                name = newName.trim(),
                                category = newCategory.ifBlank { "General" },
                                stock = amount,
                                unit = newUnit.ifBlank { "unidades" }
                            )
                            itemsList = itemsList + newItem
                            newName = ""
                            newStock = ""
                            showAddDialog = false
                        }
                    },
                    enabled = newName.isNotBlank() && newStock.isNotBlank()
                ) {
                    Text("Guardar Insumo")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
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
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Gestión de Inventario", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("Control de Insumos y Fertilizantes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Métricas Rápidas de Inventario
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
                            Text("📦 Total Insumos", style = MaterialTheme.typography.labelSmall)
                            Text("$totalProducts Ítems", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = if (lowStockCount > 0) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("⚠️ Stock Bajo", style = MaterialTheme.typography.labelSmall)
                            Text(
                                "$lowStockCount Alertas",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (lowStockCount > 0) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("💰 Valor Est.", style = MaterialTheme.typography.labelSmall)
                            Text("$94,200 MXN", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // Barra de Búsqueda
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar insumo por nombre...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Chips de Categorías
            item {
                ScrollableTabRow(
                    selectedTabIndex = categories.indexOf(selectedCategory).coerceAtLeast(0),
                    edgePadding = 0.dp,
                    divider = {},
                    indicator = {},
                    modifier = Modifier.fillMaxWidth()
                ) {
                    categories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category, fontSize = 12.sp) },
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }
            }

            // Lista de Ítems de Inventario
            items(filteredItems, key = { it.id }) { item ->
                val isLowStock = item.stock <= item.minStockThreshold

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isLowStock) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SuggestionChip(
                                    onClick = {},
                                    label = { Text(item.category, fontSize = 10.sp) }
                                )
                                if (isLowStock) {
                                    AssistChip(
                                        onClick = {},
                                        label = { Text("⚠️ Reabastecer", fontSize = 10.sp, color = MaterialTheme.colorScheme.error) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Stock Disponible: ${item.stock} ${item.unit}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isLowStock) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    itemsList = itemsList.map {
                                        if (it.id == item.id && it.stock > 0) it.copy(stock = it.stock - 5) else it
                                    }
                                }
                            ) {
                                Text("-", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }
                            IconButton(
                                onClick = {
                                    itemsList = itemsList.map {
                                        if (it.id == item.id) it.copy(stock = it.stock + 10) else it
                                    }
                                }
                            ) {
                                Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
