package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Task
import com.example.ui.components.TaskItemCard
import com.example.ui.viewmodel.TaskViewModel
import com.example.util.LocalizedStrings
import com.example.util.TimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    viewModel: TaskViewModel
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val allLists by viewModel.allLists.collectAsStateWithLifecycle()
    val selectedListId by viewModel.selectedListId.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val activeTimingTask by viewModel.activeTimingTask.collectAsStateWithLifecycle()
    val nowMillis by viewModel.currentTimeMillis.collectAsStateWithLifecycle()

    val appLanguage by viewModel.language.collectAsStateWithLifecycle()
    val appThemeColor by viewModel.themeColor.collectAsStateWithLifecycle()

    var showTaskDetailDialog by remember { mutableStateOf(false) }
    var selectedTaskForEdit by remember { mutableStateOf<Task?>(null) }
    var showNewListDialog by remember { mutableStateOf(false) }
    var showSearchField by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val pendingTasks = remember(tasks) { tasks.filter { !it.isCompleted } }
    val completedTasks = remember(tasks) { tasks.filter { it.isCompleted } }

    val isZh = LocalizedStrings.isChinese(appLanguage)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "CanaryChrono",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 22.sp
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = LocalizedStrings.appSubtitle(appLanguage),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showSearchField = !showSearchField },
                        modifier = Modifier.testTag("search_icon_button")
                    ) {
                        Icon(
                            if (showSearchField) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = "Search"
                        )
                    }
                    IconButton(
                        onClick = { showSettingsDialog = true },
                        modifier = Modifier.testTag("settings_icon_button")
                    ) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Settings"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    selectedTaskForEdit = null
                    showTaskDetailDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_task_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Task")
                    Spacer(Modifier.width(6.dp))
                    Text(LocalizedStrings.newTask(appLanguage), fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Search Bar
            AnimatedVisibility(visible = showSearchField) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text(LocalizedStrings.searchPlaceholder(appLanguage)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            // List switcher horizontal tabs/chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                allLists.forEach { list ->
                    val isSelected = list.id == selectedListId
                    val displayName = when (list.id) {
                        "ALL" -> if (isZh) "全部" else "All"
                        "DAILY" -> if (isZh) "每日" else "Daily"
                        else -> list.name
                    }
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.selectList(list.id) },
                        label = { Text(displayName, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("list_tab_${list.id}")
                    )
                }

                // Delete custom list button if selected list is custom
                val currentList = allLists.firstOrNull { it.id == selectedListId }
                if (currentList != null && !currentList.isSystem) {
                    IconButton(
                        onClick = { viewModel.deleteCustomList(currentList.id) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete list",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Add New Custom List button
                FilterChip(
                    selected = false,
                    onClick = { showNewListDialog = true },
                    label = { Text(LocalizedStrings.addList(appLanguage)) },
                    modifier = Modifier.testTag("add_custom_list_chip")
                )
            }

            // Active Timing Hero Card
            if (activeTimingTask != null) {
                val timingTask = activeTimingTask!!
                val currentSec = timingTask.currentTotalSeconds(nowMillis)
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("active_timer_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Timer,
                                    contentDescription = "Timer",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = LocalizedStrings.timingProgress(appLanguage),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = timingTask.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = TimeUtils.formatStopwatchTime(currentSec),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 24.sp
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = { viewModel.pauseTimer(timingTask) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Icon(Icons.Default.Pause, contentDescription = "Pause", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(LocalizedStrings.pauseTimer(appLanguage))
                            }

                            Button(
                                onClick = { viewModel.completeTask(timingTask) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = "Complete", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(LocalizedStrings.complete(appLanguage))
                            }
                        }
                    }
                }
            }

            // Task List
            if (tasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = LocalizedStrings.noTasksTitle(appLanguage),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = LocalizedStrings.noTasksDesc(appLanguage),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (pendingTasks.isNotEmpty()) {
                        item {
                            Text(
                                text = LocalizedStrings.inProgress(appLanguage, pendingTasks.size),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }

                        items(
                            items = pendingTasks,
                            key = { it.id }
                        ) { task ->
                            TaskItemCard(
                                task = task,
                                nowMillis = nowMillis,
                                appLanguage = appLanguage,
                                onClick = {
                                    selectedTaskForEdit = task
                                    showTaskDetailDialog = true
                                },
                                onToggleComplete = { viewModel.toggleTaskCompletion(task) },
                                onStartTimer = { viewModel.startTimer(task) },
                                onPauseTimer = { viewModel.pauseTimer(task) },
                                onCompleteTask = { viewModel.completeTask(task) }
                            )
                        }
                    }

                    if (completedTasks.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = LocalizedStrings.completedHeader(appLanguage, completedTasks.size),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }

                        items(
                            items = completedTasks,
                            key = { it.id }
                        ) { task ->
                            TaskItemCard(
                                task = task,
                                nowMillis = nowMillis,
                                appLanguage = appLanguage,
                                onClick = {
                                    selectedTaskForEdit = task
                                    showTaskDetailDialog = true
                                },
                                onToggleComplete = { viewModel.toggleTaskCompletion(task) },
                                onStartTimer = { viewModel.startTimer(task) },
                                onPauseTimer = { viewModel.pauseTimer(task) },
                                onCompleteTask = { viewModel.completeTask(task) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Task Detail / Edit Dialog
    if (showTaskDetailDialog) {
        TaskDetailDialog(
            task = selectedTaskForEdit,
            availableLists = allLists,
            nowMillis = nowMillis,
            appLanguage = appLanguage,
            onDismiss = { showTaskDetailDialog = false },
            onSave = { task -> viewModel.saveTask(task) },
            onDelete = { task -> viewModel.deleteTask(task) },
            onStartTimer = { task -> viewModel.startTimer(task) },
            onPauseTimer = { task -> viewModel.pauseTimer(task) },
            onCompleteTask = { task -> viewModel.completeTask(task) }
        )
    }

    // New Custom List Dialog
    if (showNewListDialog) {
        CustomListDialog(
            appLanguage = appLanguage,
            onDismiss = { showNewListDialog = false },
            onConfirm = { name -> viewModel.addCustomList(name) }
        )
    }

    // Settings Dialog
    if (showSettingsDialog) {
        SettingsDialog(
            currentLanguage = appLanguage,
            currentThemeColor = appThemeColor,
            onLanguageSelected = { viewModel.setLanguage(it) },
            onThemeColorSelected = { viewModel.setThemeColor(it) },
            onDismiss = { showSettingsDialog = false }
        )
    }
}
