package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.Task
import com.example.data.model.TaskList
import com.example.data.repository.TaskRepository
import com.example.notification.NotificationHelper
import com.example.ui.theme.AppThemeColor
import com.example.util.AppLanguage
import com.example.util.PreferencesManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repository = TaskRepository(db.taskDao(), db.taskListDao())
    val preferencesManager = PreferencesManager(application)

    val language: StateFlow<AppLanguage> = preferencesManager.language
    val themeColor: StateFlow<AppThemeColor> = preferencesManager.themeColor

    private val _selectedListId = MutableStateFlow("ALL")
    val selectedListId: StateFlow<String> = _selectedListId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Live ticker for stopwatch UI recalculation every second
    private val _currentTimeMillis = MutableStateFlow(System.currentTimeMillis())
    val currentTimeMillis: StateFlow<Long> = _currentTimeMillis.asStateFlow()

    val allLists: StateFlow<List<TaskList>> = repository.allLists
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = listOf(
                TaskList(id = "ALL", name = "全部", isSystem = true),
                TaskList(id = "DAILY", name = "每日", isSystem = true)
            )
        )

    val tasks: StateFlow<List<Task>> = combine(
        repository.allTasks,
        _selectedListId,
        _searchQuery
    ) { rawTasks, listId, query ->
        rawTasks.filter { task ->
            val matchesList = when (listId) {
                "ALL" -> true
                else -> task.listIds.contains(listId)
            }
            val matchesQuery = query.isBlank() ||
                    task.title.contains(query, ignoreCase = true) ||
                    task.notes.contains(query, ignoreCase = true)

            matchesList && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val activeTimingTask: StateFlow<Task?> = repository.allTasks.combine(_currentTimeMillis) { all, _ ->
        all.firstOrNull { it.isTiming }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }

        // Ticker loop for live timer UI
        viewModelScope.launch {
            while (true) {
                _currentTimeMillis.value = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }

    fun selectList(listId: String) {
        _selectedListId.value = listId
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setLanguage(appLanguage: AppLanguage) {
        preferencesManager.setLanguage(appLanguage)
    }

    fun setThemeColor(color: AppThemeColor) {
        preferencesManager.setThemeColor(color)
    }

    fun saveTask(task: Task) {
        viewModelScope.launch {
            repository.insertTask(task)
            NotificationHelper.scheduleTaskReminders(getApplication(), task)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    fun startTimer(task: Task) {
        viewModelScope.launch {
            // Pause any currently running timer on other tasks first
            activeTimingTask.value?.let { currentActive ->
                if (currentActive.id != task.id) {
                    repository.pauseTimer(currentActive)
                }
            }
            repository.startTimer(task)
        }
    }

    fun pauseTimer(task: Task) {
        viewModelScope.launch {
            repository.pauseTimer(task)
        }
    }

    fun completeTask(task: Task) {
        viewModelScope.launch {
            repository.completeTask(task)
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            repository.toggleTaskCompletion(task)
        }
    }

    fun addCustomList(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val newList = TaskList(
                id = UUID.randomUUID().toString(),
                name = name.trim(),
                isSystem = false
            )
            repository.insertList(newList)
            _selectedListId.value = newList.id
        }
    }

    fun deleteCustomList(listId: String) {
        viewModelScope.launch {
            repository.deleteCustomList(listId)
            if (_selectedListId.value == listId) {
                _selectedListId.value = "ALL"
            }
        }
    }
}
