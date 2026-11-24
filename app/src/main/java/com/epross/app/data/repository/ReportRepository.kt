package com.epross.app.data.repository

import com.epross.app.data.local.ReportDao
import com.epross.app.data.local.ReportEntity
import kotlinx.coroutines.flow.Flow

class ReportRepository(private val reportDao: ReportDao) {

    val allReports: Flow<List<ReportEntity>> = reportDao.getAllReports()

    suspend fun insertReport(report: ReportEntity) {
        reportDao.insertReport(report)
    }

    suspend fun deleteReport(report: ReportEntity) {
        reportDao.deleteReport(report)
    }

    suspend fun getUnsyncedReports(): List<ReportEntity> {
        return reportDao.getUnsyncedReports()
    }

    suspend fun markAsSynced(reportId: String) {
        reportDao.markAsSynced(reportId)
    }
}
