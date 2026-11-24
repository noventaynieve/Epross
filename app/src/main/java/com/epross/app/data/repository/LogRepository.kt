package com.epross.app.data.repository

import android.util.Log
import com.epross.app.data.local.AppLogDao
import com.epross.app.data.local.AppLogEntity
import kotlinx.coroutines.flow.Flow

class LogRepository(private val appLogDao: AppLogDao) {

    val allLogs: Flow<List<AppLogEntity>> = appLogDao.getAllLogs()

    suspend fun log(tag: String, message: String, level: String = "INFO") {
        Log.d(tag, "[$level] $message")
        val logEntity = AppLogEntity(
            tag = tag,
            message = message,
            level = level,
            timestamp = System.currentTimeMillis()
        )
        appLogDao.insertLog(logEntity)
    }

    suspend fun clearAll() {
        appLogDao.clearLogs()
    }
}
