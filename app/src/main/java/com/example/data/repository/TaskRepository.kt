package com.example.data.repository

import com.example.data.local.TaskDao
import com.example.data.local.TaskListDao
import com.example.data.model.RepeatRule
import com.example.data.model.Task
import com.example.data.model.TaskList
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class TaskRepository(
    private val taskDao: TaskDao,
    private val taskListDao: TaskListDao
) {
    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()
    val allLists: Flow<List<TaskList>> = taskListDao.getAllLists()

    suspend fun insertTask(task: Task) {
        taskDao.insertTask(task)
    }

    suspend fun updateTask(task: Task) {
        taskDao.updateTask(task)
    }

    suspend fun deleteTask(task: Task) {
        taskDao.deleteTask(task)
    }

    suspend fun startTimer(task: Task) {
        // Pause any other active timing tasks first
        val updated = task.copy(
            isTiming = true,
            timerStartTimestamp = System.currentTimeMillis()
        )
        taskDao.updateTask(updated)
    }

    suspend fun pauseTimer(task: Task) {
        if (!task.isTiming || task.timerStartTimestamp == null) return
        val now = System.currentTimeMillis()
        val elapsedSec = Math.max(0L, (now - task.timerStartTimestamp) / 1000)
        val updated = task.copy(
            isTiming = false,
            timerStartTimestamp = null,
            actualSecondsAccumulated = task.actualSecondsAccumulated + elapsedSec
        )
        taskDao.updateTask(updated)
    }

    suspend fun completeTask(task: Task) {
        val now = System.currentTimeMillis()
        var accumulated = task.actualSecondsAccumulated
        if (task.isTiming && task.timerStartTimestamp != null) {
            val elapsedSec = Math.max(0L, (now - task.timerStartTimestamp) / 1000)
            accumulated += elapsedSec
        }

        val updated = task.copy(
            isCompleted = true,
            completedAt = now,
            isTiming = false,
            timerStartTimestamp = null,
            actualSecondsAccumulated = accumulated
        )
        taskDao.updateTask(updated)

        // Handle repeat instance generation if repeating task template
        if (task.repeatRule != RepeatRule.NONE) {
            val newInstance = Task(
                id = UUID.randomUUID().toString(),
                title = task.title,
                notes = task.notes,
                listIds = task.listIds,
                isCompleted = false,
                estimatedMinutes = task.estimatedMinutes,
                actualSecondsAccumulated = 0L,
                actualMinutesOverride = null,
                createdAt = now,
                completedAt = null,
                repeatRule = task.repeatRule,
                repeatTemplateId = task.id,
                reminders = task.reminders
            )
            taskDao.insertTask(newInstance)
        }
    }

    suspend fun toggleTaskCompletion(task: Task) {
        if (task.isCompleted) {
            val updated = task.copy(
                isCompleted = false,
                completedAt = null
            )
            taskDao.updateTask(updated)
        } else {
            completeTask(task)
        }
    }

    suspend fun insertList(list: TaskList) {
        taskListDao.insertList(list)
    }

    suspend fun deleteCustomList(listId: String) {
        // System lists ALL and DAILY cannot be deleted
        if (listId == "ALL" || listId == "DAILY") return
        taskListDao.deleteCustomListById(listId)
    }

    suspend fun seedInitialDataIfEmpty() {
        // Ensure system lists exist
        taskListDao.insertList(TaskList(id = "ALL", name = "全部", isSystem = true))
        taskListDao.insertList(TaskList(id = "DAILY", name = "每日", isSystem = true))

        // Custom default lists
        taskListDao.insertList(TaskList(id = "study", name = "学习", isSystem = false))
        taskListDao.insertList(TaskList(id = "coding", name = "编程", isSystem = false))
    }
}
