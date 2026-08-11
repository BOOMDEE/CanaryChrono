package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.model.RepeatRule
import com.example.data.model.Task
import com.example.data.model.TaskList
import com.example.util.AppLanguage
import com.example.util.LocalizedStrings
import com.example.util.TimeUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskDetailDialog(
    task: Task?,
    availableLists: List<TaskList>,
    nowMillis: Long,
    appLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (Task) -> Unit,
    onDelete: (Task) -> Unit,
    onStartTimer: (Task) -> Unit,
    onPauseTimer: (Task) -> Unit,
    onCompleteTask: (Task) -> Unit
) {
    var title by remember { mutableStateOf(task?.title ?: "") }
    var titleError by remember { mutableStateOf(false) }

    var notes by remember { mutableStateOf(task?.notes ?: "") }

    var estimatedInput by remember {
        mutableStateOf(if ((task?.estimatedMinutes ?: 0) > 0) "${task?.estimatedMinutes}min" else "")
    }

    var actualInput by remember {
        mutableStateOf(
            if (task?.actualMinutesOverride != null) "${task.actualMinutesOverride}min"
            else if ((task?.effectiveActualMinutes ?: 0) > 0) "${task?.effectiveActualMinutes}min"
            else ""
        )
    }

    var selectedListIds by remember {
        mutableStateOf(task?.listIds?.toSet() ?: setOf("ALL"))
    }

    var repeatRule by remember { mutableStateOf(task?.repeatRule ?: RepeatRule.NONE) }
    var repeatExpanded by remember { mutableStateOf(false) }

    var remindersText by remember {
        mutableStateOf(task?.reminders?.joinToString("\n") ?: "")
    }

    val isEditing = task != null
    val isZh = LocalizedStrings.isChinese(appLanguage)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEditing) LocalizedStrings.editTask(appLanguage) else LocalizedStrings.newTask(appLanguage),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Task Title (Required)
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (it.isNotBlank()) titleError = false
                    },
                    label = { Text(LocalizedStrings.titleLabel(appLanguage)) },
                    isError = titleError,
                    supportingText = {
                        if (titleError) Text(LocalizedStrings.titleRequired(appLanguage))
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_title_input")
                )

                // 2. Estimated Time Input
                Column {
                    OutlinedTextField(
                        value = estimatedInput,
                        onValueChange = { estimatedInput = it },
                        label = { Text(LocalizedStrings.estimatedLabel(appLanguage)) },
                        placeholder = { Text("例: 30min, 45min, 1h, 90min") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("task_estimated_input")
                    )

                    // Quick presets
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("15min", "30min", "45min", "1h", "2h").forEach { preset ->
                            FilterChip(
                                selected = estimatedInput == preset,
                                onClick = { estimatedInput = preset },
                                label = { Text(preset, fontSize = 12.sp) }
                            )
                        }
                    }
                }

                // 3. Actual Time Input
                OutlinedTextField(
                    value = actualInput,
                    onValueChange = { actualInput = it },
                    label = { Text(LocalizedStrings.actualLabel(appLanguage)) },
                    placeholder = { Text(LocalizedStrings.actualPlaceholder(appLanguage)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_actual_input")
                )

                // Display Timing Status if task exists
                if (task != null) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (task.isTiming) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            val totalSec = task.currentTotalSeconds(nowMillis)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = if (task.isTiming) LocalizedStrings.timingProgress(appLanguage) else LocalizedStrings.timerStatus(appLanguage),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = TimeUtils.formatStopwatchTime(totalSec),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 22.sp
                                        )
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (task.isTiming) {
                                        Button(
                                            onClick = { onPauseTimer(task) },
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
                                    } else if (!task.isCompleted) {
                                        Button(
                                            onClick = { onStartTimer(task) },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                            modifier = Modifier.height(36.dp)
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = "Start", modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(LocalizedStrings.startTimer(appLanguage))
                                        }
                                    }

                                    if (!task.isCompleted) {
                                        OutlinedButton(
                                            onClick = { onCompleteTask(task) },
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

                            // Show stats if completed or has actual time
                            if (task.isCompleted || task.effectiveActualMinutes > 0) {
                                val estMin = TimeUtils.parseDurationMinutes(estimatedInput)
                                val actMin = if (actualInput.isNotBlank()) TimeUtils.parseDurationMinutes(actualInput)
                                else task.effectiveActualMinutes

                                val (variance, pct) = TimeUtils.formatVarianceInfo(estMin, actMin)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "${LocalizedStrings.estimated(appLanguage)}: ${TimeUtils.formatMinutes(estMin)}  |  ${LocalizedStrings.actual(appLanguage)}: ${TimeUtils.formatMinutes(actMin)}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "${LocalizedStrings.variance(appLanguage)}: $variance  ($pct)",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                // 4. Notes with MD Badge
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(LocalizedStrings.notesLabel(appLanguage), style = MaterialTheme.typography.labelLarge)
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.padding(start = 6.dp)
                        ) {
                            Text(
                                text = "MD",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = { Text(LocalizedStrings.notesPlaceholder(appLanguage)) },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("task_notes_input")
                    )
                }

                // 5. Belongs to Lists
                Text(LocalizedStrings.listsLabel(appLanguage), style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    availableLists.forEach { list ->
                        val isSelected = selectedListIds.contains(list.id)
                        val displayName = when (list.id) {
                            "ALL" -> if (isZh) "全部" else "All"
                            "DAILY" -> if (isZh) "每日" else "Daily"
                            else -> list.name
                        }
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedListIds = if (isSelected) {
                                    if (selectedListIds.size > 1) selectedListIds - list.id else selectedListIds
                                } else {
                                    selectedListIds + list.id
                                }
                            },
                            label = { Text(displayName) }
                        )
                    }
                }

                // 6. Repeat Rule
                Text(LocalizedStrings.repeatLabel(appLanguage), style = MaterialTheme.typography.labelLarge)
                ExposedDropdownMenuBox(
                    expanded = repeatExpanded,
                    onExpandedChange = { repeatExpanded = !repeatExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = LocalizedStrings.repeatName(repeatRule, appLanguage),
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = repeatExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = repeatExpanded,
                        onDismissRequest = { repeatExpanded = false }
                    ) {
                        RepeatRule.entries.forEach { rule ->
                            DropdownMenuItem(
                                text = { Text(LocalizedStrings.repeatName(rule, appLanguage)) },
                                onClick = {
                                    repeatRule = rule
                                    repeatExpanded = false
                                }
                            )
                        }
                    }
                }

                // 7. Reminders
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(LocalizedStrings.remindersLabel(appLanguage), style = MaterialTheme.typography.labelLarge)
                        TextButton(
                            onClick = {
                                val nextHour = TimeUtils.formatDateTime(System.currentTimeMillis() + 3600_000L)
                                remindersText = if (remindersText.isBlank()) nextHour else "$remindersText\n$nextHour"
                            }
                        ) {
                            Icon(Icons.Default.Alarm, contentDescription = "Add Alarm", modifier = Modifier.padding(end = 4.dp))
                            Text(LocalizedStrings.addTime(appLanguage), fontSize = 12.sp)
                        }
                    }

                    OutlinedTextField(
                        value = remindersText,
                        onValueChange = { remindersText = it },
                        placeholder = { Text(LocalizedStrings.remindersPlaceholder(appLanguage)) },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) {
                        titleError = true
                        return@Button
                    }

                    val parsedEst = TimeUtils.parseDurationMinutes(estimatedInput)
                    val parsedActOverride = if (actualInput.isNotBlank()) {
                        TimeUtils.parseDurationMinutes(actualInput)
                    } else null

                    val remindersList = remindersText.lines().map { it.trim() }.filter { it.isNotEmpty() }

                    val taskToSave = (task ?: Task(title = title.trim())).copy(
                        title = title.trim(),
                        notes = notes.trim(),
                        estimatedMinutes = parsedEst,
                        actualMinutesOverride = parsedActOverride,
                        listIds = selectedListIds.toList(),
                        repeatRule = repeatRule,
                        reminders = remindersList
                    )

                    onSave(taskToSave)
                    onDismiss()
                },
                modifier = Modifier.testTag("save_task_button")
            ) {
                Text(LocalizedStrings.save(appLanguage))
            }
        },
        dismissButton = {
            Row {
                if (isEditing && task != null) {
                    IconButton(
                        onClick = {
                            onDelete(task)
                            onDismiss()
                        }
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(LocalizedStrings.cancel(appLanguage))
                }
            }
        }
    )
}
