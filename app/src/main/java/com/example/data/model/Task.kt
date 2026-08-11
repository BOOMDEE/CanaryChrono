package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class RepeatRule {
    NONE,
    DAILY,
    WEEKLY,
    MONTHLY
}

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val notes: String = "",
    val listIds: List<String> = listOf("ALL"),
    val isCompleted: Boolean = false,
    val estimatedMinutes: Int = 0,
    val actualSecondsAccumulated: Long = 0L,
    val actualMinutesOverride: Int? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val repeatRule: RepeatRule = RepeatRule.NONE,
    val repeatTemplateId: String? = null,
    val reminders: List<String> = emptyList(),
    val isTiming: Boolean = false,
    val timerStartTimestamp: Long? = null
) {
    /**
     * Total actual duration in minutes. If overridden manually, returns override.
     * Otherwise calculates from accumulated seconds.
     */
    val effectiveActualMinutes: Int
        get() {
            if (actualMinutesOverride != null) {
                return actualMinutesOverride
            }
            return (actualSecondsAccumulated / 60).toInt()
        }

    /**
     * Computes real-time elapsed seconds including active timing segment.
     */
    fun currentTotalSeconds(now: Long = System.currentTimeMillis()): Long {
        if (!isTiming || timerStartTimestamp == null) {
            return actualSecondsAccumulated
        }
        val currentSegment = Math.max(0L, (now - timerStartTimestamp) / 1000)
        return actualSecondsAccumulated + currentSegment
    }
}

@Entity(tableName = "task_lists")
data class TaskList(
    @PrimaryKey
    val id: String,
    val name: String,
    val isSystem: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
