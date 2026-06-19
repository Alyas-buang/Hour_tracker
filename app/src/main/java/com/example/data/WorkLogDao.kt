package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkLogDao {
    @Query("SELECT * FROM work_logs ORDER BY dateString DESC")
    fun getAllWorkLogs(): Flow<List<WorkLog>>

    @Query("SELECT * FROM work_logs WHERE dateString = :dateString LIMIT 1")
    suspend fun getWorkLogByDate(dateString: String): WorkLog?

    @Query("SELECT * FROM work_logs WHERE dateString = :dateString LIMIT 1")
    fun getWorkLogByDateFlow(dateString: String): Flow<WorkLog?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateWorkLog(workLog: WorkLog)

    @Query("DELETE FROM work_logs WHERE dateString = :dateString")
    suspend fun deleteWorkLogByDate(dateString: String)
}
