package com.example.infohub.ui.screens.todo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.infohub.data.db.entity.TodoEntity
import com.example.infohub.viewmodel.RepeatMode
import com.example.infohub.viewmodel.TodoPriority
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTodoScreen(
    existingTodo: TodoEntity? = null,
    onSave: (TodoEntity) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf(existingTodo?.title ?: "") }
    var description by remember { mutableStateOf(existingTodo?.description ?: "") }
    var priority by remember { mutableStateOf(
        TodoPriority.values().find { it.value == (existingTodo?.priority ?: 0) } ?: TodoPriority.NONE
    ) }
    var repeatMode by remember { mutableStateOf(
        RepeatMode.values().find { it.value == (existingTodo?.repeatMode ?: 0) } ?: RepeatMode.NONE
    ) }
    var reminderMinutes by remember { mutableStateOf(existingTodo?.reminderMinutesBefore ?: 0) }
    var hasDueDate by remember { mutableStateOf(existingTodo?.dueDate != null) }
    var dueDateMillis by remember { mutableStateOf(existingTodo?.dueDate ?: System.currentTimeMillis()) }
    var dueTimeMillis by remember { mutableStateOf(existingTodo?.dueTime ?: System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val isEditing = existingTodo != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "编辑待办" else "添加待办") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            if (title.isNotBlank()) {
                                val todo = TodoEntity(
                                    id = existingTodo?.id ?: 0,
                                    title = title,
                                    description = description,
                                    dueDate = if (hasDueDate) dueDateMillis else null,
                                    dueTime = if (hasDueDate) dueTimeMillis else null,
                                    priority = priority.value,
                                    repeatMode = repeatMode.value,
                                    reminderMinutesBefore = reminderMinutes,
                                    createdAt = existingTodo?.createdAt ?: System.currentTimeMillis()
                                )
                                onSave(todo)
                            }
                        },
                        enabled = title.isNotBlank()
                    ) {
                        Text("保存", color = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Title
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("标题") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Description
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("描述") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 5
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Due date toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("设置截止日期", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = hasDueDate, onCheckedChange = { hasDueDate = it })
            }

            if (hasDueDate) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        val date = Date(dueDateMillis)
                        Text(java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(date))
                    }

                    OutlinedButton(
                        onClick = { showTimePicker = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(Date(dueTimeMillis)))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Priority
            Text("优先级", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TodoPriority.values().forEach { p ->
                    FilterChip(
                        selected = priority == p,
                        onClick = { priority = p },
                        label = { Text(p.label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Repeat mode
            Text("重复", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                RepeatMode.values().forEach { r ->
                    FilterChip(
                        selected = repeatMode == r,
                        onClick = { repeatMode = r },
                        label = { Text(r.label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Reminder
            Text("提醒", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0, 5, 15, 30, 60).forEach { mins ->
                    FilterChip(
                        selected = reminderMinutes == mins,
                        onClick = { reminderMinutes = mins },
                        label = { Text(if (mins == 0) "不提醒" else "${mins}分钟前") }
                    )
                }
            }
        }
    }

    // Date picker dialog
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = dueDateMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { dueDateMillis = it }
                    showDatePicker = false
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("取消") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Time picker dialog
    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = (dueTimeMillis / 3600000 % 24).toInt(),
            initialMinute = (dueTimeMillis / 60000 % 60).toInt()
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("选择时间") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(onClick = {
                    dueTimeMillis = (timePickerState.hour * 3600 + timePickerState.minute * 60) * 1000L
                    showTimePicker = false
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("取消") }
            }
        )
    }
}
