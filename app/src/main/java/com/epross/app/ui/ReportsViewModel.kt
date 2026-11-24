package com.epross.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.epross.app.data.local.DatabaseProvider
import com.epross.app.data.local.ReportEntity
import com.epross.app.data.repository.LogRepository
import com.epross.app.data.repository.ReportRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class ReportsViewModel(application: Application) : AndroidViewModel(application) {

    private val db = DatabaseProvider.getDatabase(application)
    private val reportRepository = ReportRepository(db.reportDao())
    private val logRepository = LogRepository(db.appLogDao())

    val reports: StateFlow<List<ReportEntity>> = reportRepository.allReports.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun createReport(title: String, description: String, parcelId: String = "Lote Norte - Maíz") {
        if (title.isBlank()) return

        val newReport = ReportEntity(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            description = description.trim(),
            parcelId = parcelId,
            timestamp = System.currentTimeMillis(),
            isSynced = false
        )

        viewModelScope.launch {
            reportRepository.insertReport(newReport)
            logRepository.log(
                tag = "ReportsViewModel",
                message = "Nuevo reporte creado guardado en Room DB: '${newReport.title}'",
                level = "INFO"
            )
        }
    }

    fun seedSampleReports() {
        val samples = listOf(
            ReportEntity(
                id = UUID.randomUUID().toString(),
                title = "Inspección de Riego por Goteo",
                description = "Se verificaron las líneas de riego en el Lote Norte. Presión constante a 1.5 bar.",
                parcelId = "Lote Norte - Maíz",
                timestamp = System.currentTimeMillis() - 3600000 * 2,
                isSynced = true
            ),
            ReportEntity(
                id = UUID.randomUUID().toString(),
                title = "Monitoreo Foliar y Suelo",
                description = "Muestreo realizado. Sin presencia de Mosca Blanca. Suelo con 78% de humedad.",
                parcelId = "Lote Sur - Tomate",
                timestamp = System.currentTimeMillis() - 3600000 * 24,
                isSynced = false
            ),
            ReportEntity(
                id = UUID.randomUUID().toString(),
                title = "Aplicación de Fertilizante NPK",
                description = "Dosis aplicada: 150 kg/ha de fórmula 20-10-10 junto con agua de riego.",
                parcelId = "Lote Este - Aguacate",
                timestamp = System.currentTimeMillis() - 3600000 * 48,
                isSynced = true
            )
        )

        viewModelScope.launch {
            samples.forEach { reportRepository.insertReport(it) }
            logRepository.log(
                tag = "ReportsViewModel",
                message = "Se insertaron 3 reportes de ejemplo iniciales en Room DB",
                level = "INFO"
            )
        }
    }

    fun deleteReport(report: ReportEntity) {
        viewModelScope.launch {
            reportRepository.deleteReport(report)
            logRepository.log(
                tag = "ReportsViewModel",
                message = "Reporte eliminado de Room DB: '${report.id}'",
                level = "WARN"
            )
        }
    }
}
