package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "work_logs")
data class WorkLog(
    @PrimaryKey val dateString: String, // Format: "YYYY-MM-DD" e.g. "2026-06-19"
    val amIn: String? = null,           // Format: "HH:mm", e.g. "08:30"
    val amOut: String? = null,          // Format: "HH:mm"
    val pmIn: String? = null,           // Format: "HH:mm"
    val pmOut: String? = null,          // Format: "HH:mm"
    val note: String? = null
) {
    // Utility functions to calculate active components
    fun getAmMinutes(): Int = getMinutesBetween(amIn, amOut)
    fun getPmMinutes(): Int = getMinutesBetween(pmIn, pmOut)
    fun getTotalMinutes(): Int = getAmMinutes() + getPmMinutes()

    fun getAmDurationString(): String = formatMinutes(getAmMinutes())
    fun getPmDurationString(): String = formatMinutes(getPmMinutes())
    fun getTotalDurationString(): String = formatMinutes(getTotalMinutes())
    fun getTotalDurationDecimal(): Double = getTotalMinutes() / 60.0

    private fun getMinutesBetween(start: String?, end: String?): Int {
        if (start.isNullOrBlank() || end.isNullOrBlank()) return 0
        try {
            val startParts = start.split(":").map { it.toInt() }
            val endParts = end.split(":").map { it.toInt() }
            if (startParts.size != 2 || endParts.size != 2) return 0
            val startMin = startParts[0] * 60 + startParts[1]
            val endMin = endParts[0] * 60 + endParts[1]
            return if (endMin >= startMin) {
                endMin - startMin
            } else {
                // If out is earlier than in, assume it crossed midnight
                (endMin + 1440) - startMin
            }
        } catch (e: Exception) {
            return 0
        }
    }

    private fun formatMinutes(minutes: Int): String {
        if (minutes <= 0) return "0h 0m"
        val h = minutes / 60
        val m = minutes % 60
        return "${h}h ${m}m"
    }
}
