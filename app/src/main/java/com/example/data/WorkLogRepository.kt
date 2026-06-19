package com.example.data

import kotlinx.coroutines.flow.Flow

class WorkLogRepository(private val workLogDao: WorkLogDao) {
    val allWorkLogs: Flow<List<WorkLog>> = workLogDao.getAllWorkLogs()

    fun getWorkLogByDateFlow(dateString: String): Flow<WorkLog?> =
        workLogDao.getWorkLogByDateFlow(dateString)

    suspend fun getWorkLogByDate(dateString: String): WorkLog? =
        workLogDao.getWorkLogByDate(dateString)

    suspend fun insertOrUpdate(workLog: WorkLog) {
        workLogDao.insertOrUpdateWorkLog(workLog)
    }

    suspend fun delete(dateString: String) {
        workLogDao.deleteWorkLogByDate(dateString)
    }
}
