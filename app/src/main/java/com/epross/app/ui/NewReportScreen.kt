package com.epross.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

@Composable
fun NewReportScreen(
    navController: NavController,
    reportsViewModel: ReportsViewModel = viewModel()
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Nuevo Reporte de Campo", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Título del reporte") },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        )
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Descripción u observaciones") },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        )
        Button(
            onClick = {
                if (title.isNotBlank()) {
                    reportsViewModel.createReport(title, description)
                    navController.popBackStack()
                }
            },
            enabled = title.isNotBlank(),
            modifier = Modifier.padding(top = 16.dp).fillMaxWidth()
        ) {
            Text("Guardar Reporte en Room DB")
        }
    }
}
