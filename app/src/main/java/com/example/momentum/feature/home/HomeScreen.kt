
package com.example.momentum.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.momentum.data.local.entity.RecurringTaskEntity
import com.example.momentum.data.local.entity.TaskEntity
import com.example.momentum.feature.profile.ProfileScreen
import com.example.momentum.feature.settings.SettingScreen
import com.example.momentum.feature.settings.SettingsViewModel
import com.example.momentum.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// -----------------------------------------------------
// COLORS
// -----------------------------------------------------

private val MomentumOrange = Color(0xFFFF6B00)
private val MomentumBlack = Color(0xFF0D0D0D)
private val CardBlack = Color(0xFF1A1A1A)
private val SoftGray = Color(0xFFB5B5B5)
private val White = Color.White
private val OverdueRed = Color(0xFFFF5252)
private val MediumPriorityColor = Color(0xFFFFB74D)
private val DarkButton = Color(0xFF303035)
private val CardBorder = Color(0xFF303035)

private val priorityOptions = listOf("Low", "Medium", "High")
private val taskFilters = listOf("All", "Pending", "Completed", "Overdue")

private val dueTimePattern = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")

// -----------------------------------------------------
// DATE HELPERS
// -----------------------------------------------------

private val dateTimeZone: TimeZone
    get() = TimeZone.getTimeZone("UTC")

private fun getTodayStartUtc(): Long {
    return Calendar.getInstance(dateTimeZone).apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun getTodayDateString(): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = dateTimeZone
    }.format(Date())
}

private fun getDateKeyUtc(timestamp: Long): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = dateTimeZone
    }.format(Date(timestamp))
}

private fun formatDueDate(timestamp: Long): String {
    return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).apply {
        timeZone = dateTimeZone
    }.format(Date(timestamp))
}

private fun priorityColor(priority: String): Color {
    return when (priority) {
        "High" -> OverdueRed
        "Medium" -> MediumPriorityColor
        "Low" -> SoftGray
        else -> SoftGray
    }
}

private fun isTaskOverdue(
    task: TaskEntity,
    todayDate: String
): Boolean {
    return !task.isCompleted &&
            task.dueDate != null &&
            getDateKeyUtc(task.dueDate) < todayDate
}

// -----------------------------------------------------
// MAIN HOME SCREEN
// -----------------------------------------------------

@Composable
fun HomeScreen(viewModel: TaskViewModel) {

    val tasks by viewModel.tasks.collectAsState()
    val prioritizedTasks by viewModel.prioritizedTasks.collectAsState()

    val recurringTasks by viewModel.recurringTasks.collectAsState()
    val activeRecurringCount by viewModel.activeRecurringTaskCount.collectAsState()
    val pausedRecurringCount by viewModel.pausedRecurringTaskCount.collectAsState()

    val settingsViewModel: SettingsViewModel = viewModel()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showManageRecurringScreen by remember { mutableStateOf(false) }

    // Normal task dialog state
    var showAddTaskDialog by remember { mutableStateOf(false) }
    var newTaskTitle by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf("Medium") }
    var selectedDueDate by remember { mutableStateOf<Long?>(null) }
    var selectedRepeatType by remember { mutableStateOf("Does not repeat") }
    var showDatePicker by remember { mutableStateOf(false) }

    // Recurring task dialog state
    var showAddRecurringTaskDialog by remember { mutableStateOf(false) }
    var newRecurringTaskTitle by remember { mutableStateOf("") }
    var selectedRecurringPriority by remember { mutableStateOf("Medium") }
    var newRecurringDueTime by remember { mutableStateOf("") }

    val isRecurringDueTimeValid =
        newRecurringDueTime.isBlank() || dueTimePattern.matches(newRecurringDueTime)

    // Statistics
    val completedTasks = tasks.count { it.isCompleted }
    val totalTasks = tasks.size
    val completionPercent =
        if (totalTasks == 0) 0 else completedTasks * 100 / totalTasks

    fun resetAddTaskFields() {
        newTaskTitle = ""
        selectedPriority = "Medium"
        selectedDueDate = null
        selectedRepeatType = "Does not repeat"
        showDatePicker = false
    }

    fun resetRecurringTaskFields() {
        newRecurringTaskTitle = ""
        selectedRecurringPriority = "Medium"
        newRecurringDueTime = ""
    }

    Scaffold(
        containerColor = MomentumBlack,

        floatingActionButton = {
            if (selectedTab == 1 && !showManageRecurringScreen) {
                FloatingActionButton(
                    onClick = {
                        resetAddTaskFields()
                        showAddTaskDialog = true
                    },
                    containerColor = MomentumOrange,
                    contentColor = White
                ) {
                    Text("+", fontSize = 28.sp)
                }
            }
        },

        bottomBar = {
            NavigationBar(containerColor = CardBlack) {
                val tabs = listOf("Home", "Tasks", "Progress", "Profile", "Settings")
                val icons = listOf("⌂", "▤", "▥", "♙", "⚙")

                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                            showManageRecurringScreen = false
                        },
                        icon = {
                            Text(icons[index], fontSize = 20.sp)
                        },
                        label = {
                            Text(title)
                        },
                        colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                            selectedIconColor = MomentumOrange,
                            selectedTextColor = MomentumOrange,
                            indicatorColor = Color(0xFF352316),
                            unselectedIconColor = SoftGray,
                            unselectedTextColor = SoftGray
                        )
                    )
                }
            }
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MomentumBlack)
                .padding(innerPadding)
        ) {
            when (selectedTab) {

                0 -> HomeDashboard(
                    tasks = prioritizedTasks,
                    completedTasks = completedTasks,
                    totalTasks = totalTasks,
                    completionPercent = completionPercent,
                    onViewTasks = {
                        selectedTab = 1
                        showManageRecurringScreen = false
                    }
                )

                1 -> {
                    if (showManageRecurringScreen) {
                        ManageRecurringTasksScreen(
                            recurringTasks = recurringTasks,
                            activeCount = activeRecurringCount,
                            pausedCount = pausedRecurringCount,
                            onBack = {
                                showManageRecurringScreen = false
                            },
                            onPause = viewModel::pauseRecurringTask,
                            onResume = viewModel::resumeRecurringTask,
                            onEdit = viewModel::updateRecurringTask,
                            onDelete = viewModel::deleteRecurringTask
                        )
                    } else {
                        TasksScreen(
                            tasks = tasks,
                            onToggleTask = viewModel::toggleTask,
                            onDeleteTask = viewModel::deleteTask,
                            onAddRecurringTask = {
                                resetRecurringTaskFields()
                                showAddRecurringTaskDialog = true
                            },
                            onManageRecurring = {
                                showManageRecurringScreen = true
                            }
                        )
                    }
                }

                2 -> ProgressScreen(
                    completedTasks = completedTasks,
                    totalTasks = totalTasks,
                    completionPercent = completionPercent
                )

                3 -> ProfileScreen(
                    completedTasks = completedTasks,
                    totalTasks = totalTasks,
                    completionPercent = completionPercent
                )

                4 -> SettingScreen(viewModel = settingsViewModel)
            }
        }
    }

    // -------------------------------------------------
    // ADD TASK DIALOG
    // -------------------------------------------------

    if (showAddTaskDialog) {
        AlertDialog(
            onDismissRequest = {
                showAddTaskDialog = false
                showDatePicker = false
            },
            containerColor = CardBlack,
            title = {
                Text(
                    "Add a new task",
                    color = White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {

                    MomentumTextField(
                        value = newTaskTitle,
                        onValueChange = { newTaskTitle = it },
                        label = "Task name",
                        placeholder = "e.g. Practice Kotlin"
                    )

                    PrioritySelector(
                        selectedPriority = selectedPriority,
                        onPrioritySelected = { selectedPriority = it }
                    )

                    Text(
                        "Repeat",
                        color = White,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Does not repeat", "Every day").forEach { repeatType ->
                            val selected = selectedRepeatType == repeatType

                            Button(
                                onClick = {
                                    selectedRepeatType = repeatType
                                    if (repeatType == "Every day") {
                                        showDatePicker = false
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(
                                    horizontal = 4.dp,
                                    vertical = 10.dp
                                ),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selected) MomentumOrange else DarkButton,
                                    contentColor = if (selected) MomentumBlack else White
                                )
                            ) {
                                Text(
                                    repeatType,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    if (selectedRepeatType == "Every day") {
                        Text(
                            "A recurring rule will generate daily task occurrences.",
                            color = SoftGray,
                            fontSize = 12.sp
                        )
                    } else {
                        Text(
                            "Due date",
                            color = White,
                            fontWeight = FontWeight.SemiBold
                        )

                        Button(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DarkButton,
                                contentColor = White
                            )
                        ) {
                            Text(
                                selectedDueDate?.let(::formatDueDate)
                                    ?: "Choose a due date"
                            )
                        }

                        if (selectedDueDate != null) {
                            TextButton(
                                onClick = { selectedDueDate = null }
                            ) {
                                Text("Remove due date", color = MomentumOrange)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newTaskTitle.isNotBlank()) {
                            if (selectedRepeatType == "Every day") {
                                viewModel.addRecurringTask(
                                    title = newTaskTitle.trim(),
                                    priority = selectedPriority,
                                    repeatType = "Daily",
                                    dueTime = null
                                )
                            } else {
                                viewModel.addTask(
                                    newTaskTitle.trim(),
                                    selectedPriority,
                                    selectedDueDate
                                )
                            }

                            showAddTaskDialog = false
                            showDatePicker = false
                            resetAddTaskFields()
                        }
                    },
                    enabled = newTaskTitle.isNotBlank()
                ) {
                    Text(
                        if (selectedRepeatType == "Every day") "ADD DAILY TASK" else "ADD TASK",
                        color = MomentumOrange
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAddTaskDialog = false
                        resetAddTaskFields()
                    }
                ) {
                    Text("CANCEL", color = SoftGray)
                }
            }
        )
    }

    // -------------------------------------------------
    // DATE PICKER
    // -------------------------------------------------

    if (
        showDatePicker &&
        showAddTaskDialog &&
        selectedRepeatType == "Does not repeat"
    ) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDueDate
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedDueDate = datePickerState.selectedDateMillis
                        showDatePicker = false
                    }
                ) {
                    Text("SELECT", color = MomentumOrange)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("CANCEL", color = SoftGray)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // -------------------------------------------------
    // ADD RECURRING TASK DIALOG
    // -------------------------------------------------

    if (showAddRecurringTaskDialog) {
        AlertDialog(
            onDismissRequest = {
                showAddRecurringTaskDialog = false
                resetRecurringTaskFields()
            },
            containerColor = CardBlack,
            title = {
                Text(
                    "Add recurring task",
                    color = White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {

                    MomentumTextField(
                        value = newRecurringTaskTitle,
                        onValueChange = { newRecurringTaskTitle = it },
                        label = "Task name",
                        placeholder = "e.g. Read for 20 minutes"
                    )

                    PrioritySelector(
                        selectedPriority = selectedRecurringPriority,
                        onPrioritySelected = { selectedRecurringPriority = it }
                    )

                    Text(
                        "Repeat",
                        color = White,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        "Every day",
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkButton, RoundedCornerShape(10.dp))
                            .padding(14.dp),
                        color = MomentumOrange,
                        fontWeight = FontWeight.SemiBold
                    )

                    OutlinedTextField(
                        value = newRecurringDueTime,
                        onValueChange = { newRecurringDueTime = it },
                        label = {
                            Text("Daily due time (optional)", color = SoftGray)
                        },
                        placeholder = {
                            Text("09:30", color = SoftGray)
                        },
                        supportingText = {
                            Text(
                                if (isRecurringDueTimeValid) {
                                    "Use 24-hour time, for example 09:30"
                                } else {
                                    "Enter a valid time, such as 09:30"
                                },
                                color = if (isRecurringDueTimeValid) SoftGray else OverdueRed
                            )
                        },
                        singleLine = true,
                        isError = !isRecurringDueTimeValid,
                        modifier = Modifier.fillMaxWidth(),
                        colors = momentumTextFieldColors()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (
                            newRecurringTaskTitle.isNotBlank() &&
                            isRecurringDueTimeValid
                        ) {
                            viewModel.addRecurringTask(
                                title = newRecurringTaskTitle.trim(),
                                priority = selectedRecurringPriority,
                                repeatType = "Daily",
                                dueTime = newRecurringDueTime
                                    .trim()
                                    .takeIf { it.isNotBlank() }
                            )

                            showAddRecurringTaskDialog = false
                            resetRecurringTaskFields()
                        }
                    },
                    enabled = newRecurringTaskTitle.isNotBlank() &&
                            isRecurringDueTimeValid
                ) {
                    Text("SAVE RECURRING TASK", color = MomentumOrange)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAddRecurringTaskDialog = false
                        resetRecurringTaskFields()
                    }
                ) {
                    Text("CANCEL", color = SoftGray)
                }
            }
        )
    }
}

// -----------------------------------------------------
// REUSABLE TEXT FIELD
// -----------------------------------------------------

@Composable
private fun MomentumTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = SoftGray) },
        placeholder = { Text(placeholder, color = SoftGray) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        colors = momentumTextFieldColors()
    )
}

@Composable
private fun momentumTextFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedTextColor = White,
        unfocusedTextColor = White,
        cursorColor = MomentumOrange,
        focusedBorderColor = MomentumOrange,
        unfocusedBorderColor = SoftGray,
        focusedLabelColor = MomentumOrange,
        unfocusedLabelColor = SoftGray,
        focusedContainerColor = CardBlack,
        unfocusedContainerColor = CardBlack
    )

// -----------------------------------------------------
// PRIORITY SELECTOR
// -----------------------------------------------------

@Composable
private fun PrioritySelector(
    selectedPriority: String,
    onPrioritySelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Priority",
            color = White,
            fontWeight = FontWeight.SemiBold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            priorityOptions.forEach { priority ->
                val selected = selectedPriority == priority

                Button(
                    onClick = { onPrioritySelected(priority) },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(
                        horizontal = 2.dp,
                        vertical = 10.dp
                    ),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selected) priorityColor(priority) else DarkButton,
                        contentColor = if (selected) MomentumBlack else White
                    )
                ) {
                    Text(
                        priority,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------
// HOME DASHBOARD
// -----------------------------------------------------

@Composable
private fun HomeDashboard(
    tasks: List<TaskEntity>,
    completedTasks: Int,
    totalTasks: Int,
    completionPercent: Int,
    onViewTasks: () -> Unit
) {
    val todayStartUtc = getTodayStartUtc()
    val tomorrowStartUtc = todayStartUtc + 24L * 60L * 60L * 1000L

    val nextTask = tasks
        .asSequence()
        .filter { !it.isCompleted }
        .minWithOrNull(
            compareBy<TaskEntity> {
                when {
                    it.dueDate != null && it.dueDate < todayStartUtc -> 0
                    it.dueDate != null && it.dueDate < tomorrowStartUtc -> 1
                    it.dueDate != null -> 2
                    else -> 3
                }
            }.thenBy {
                when (it.priority) {
                    "High" -> 0
                    "Medium" -> 1
                    "Low" -> 2
                    else -> 3
                }
            }.thenBy {
                it.dueDate ?: Long.MAX_VALUE
            }
        )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                "⚡ MOMENTUM",
                color = MomentumOrange,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Text("Let's make progress.", color = SoftGray)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardBlack)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "TODAY'S MOMENTUM",
                    color = SoftGray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .size(96.dp)
                            .background(Color(0xFF352316), CircleShape),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "$completionPercent%",
                            color = White,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text("Complete", color = SoftGray, fontSize = 11.sp)
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            when {
                                totalTasks == 0 -> "A fresh start."
                                completionPercent == 100 -> "Excellent work!"
                                else -> "Keep moving forward."
                            },
                            color = White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            "Small steps today lead to consistent progress.",
                            color = SoftGray,
                            fontSize = 13.sp
                        )
                    }
                }

                HorizontalDivider(color = CardBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Tasks done",
                        value = "$completedTasks / $totalTasks",
                        modifier = Modifier.weight(1f)
                    )

                    StatCard(
                        title = "Remaining",
                        value = "${totalTasks - completedTasks}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "Your next move",
                color = White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBlack)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        nextTask?.title ?: if (totalTasks == 0) {
                            "Nothing planned yet"
                        } else {
                            "All tasks completed!"
                        },
                        color = White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (nextTask != null) {
                        Text(
                            "${nextTask.priority} priority",
                            color = priorityColor(nextTask.priority),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )

                        nextTask.dueDate?.let { dueDate ->
                            val overdue = getDateKeyUtc(dueDate) < getTodayDateString()

                            Text(
                                if (overdue) {
                                    "OVERDUE · Due ${formatDueDate(dueDate)}"
                                } else {
                                    "Due ${formatDueDate(dueDate)}"
                                },
                                color = if (overdue) OverdueRed else SoftGray,
                                fontSize = 12.sp,
                                fontWeight = if (overdue) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }

                    Text(
                        if (nextTask == null) {
                            "Add a task to keep building your momentum."
                        } else {
                            "Start with this task and keep moving forward."
                        },
                        color = SoftGray,
                        fontSize = 13.sp
                    )

                    Button(
                        onClick = onViewTasks,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MomentumOrange
                        )
                    ) {
                        Text("VIEW TASKS", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------
// TASKS SCREEN
// -----------------------------------------------------

@Composable
private fun TasksScreen(
    tasks: List<TaskEntity>,
    onToggleTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onAddRecurringTask: () -> Unit,
    onManageRecurring: () -> Unit
) {
    val todayDate = getTodayDateString()

    var selectedFilter by remember { mutableStateOf("All") }

    val incompleteTasks = tasks.filter { !it.isCompleted }
    val completedTasks = tasks.filter { it.isCompleted }

    val overdueTasks = incompleteTasks.filter {
        isTaskOverdue(it, todayDate)
    }

    val overdueIds = overdueTasks.map { it.id }.toSet()

    val dailyTasks = incompleteTasks.filter {
        it.recurringTaskId != null && it.id !in overdueIds
    }

    val pendingTasks = incompleteTasks.filter {
        it.recurringTaskId == null && it.id !in overdueIds
    }

    val filteredTasks = when (selectedFilter) {
        "Pending" -> incompleteTasks
        "Completed" -> completedTasks
        "Overdue" -> overdueTasks
        else -> emptyList()
    }

    val allTasksEmpty = dailyTasks.isEmpty() &&
            pendingTasks.isEmpty() &&
            overdueTasks.isEmpty()

    val showEmptyState =
        if (selectedFilter == "All") allTasksEmpty else filteredTasks.isEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Your Tasks",
                color = White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onManageRecurring) {
                    Text(
                        "Manage",
                        color = White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                TextButton(onClick = onAddRecurringTask) {
                    Text(
                        "+ Recurring",
                        color = MomentumOrange,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            taskFilters.forEach { filter ->
                val selected = selectedFilter == filter

                Text(
                    filter,
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (selected) MomentumOrange else CardBlack,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { selectedFilter = filter }
                        .padding(vertical = 10.dp),
                    color = if (selected) MomentumBlack else SoftGray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Text("One step at a time.", color = SoftGray)

        Spacer(Modifier.height(16.dp))

        if (showEmptyState) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("✓", color = MomentumOrange, fontSize = 42.sp)

                    Text(
                        when {
                            tasks.isEmpty() -> "No tasks yet"
                            selectedFilter == "Pending" -> "No pending tasks"
                            selectedFilter == "Completed" -> "No completed tasks"
                            selectedFilter == "Overdue" -> "No overdue tasks"
                            else -> "No active tasks"
                        },
                        color = White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        if (tasks.isEmpty()) {
                            "Tap + to add your first task."
                        } else {
                            "Try another filter to see your tasks."
                        },
                        color = SoftGray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (selectedFilter == "All") {

                    if (dailyTasks.isNotEmpty()) {
                        item(key = "daily_header") {
                            TaskSectionHeader("Daily Tasks", dailyTasks.size)
                        }

                        items(dailyTasks, key = { it.id }) { task ->
                            TaskItem(
                                task = task,
                                todayDate = todayDate,
                                onToggleTask = onToggleTask,
                                onDeleteTask = onDeleteTask
                            )
                        }
                    }

                    if (pendingTasks.isNotEmpty()) {
                        item(key = "pending_header") {
                            TaskSectionHeader("Pending Tasks", pendingTasks.size)
                        }

                        items(pendingTasks, key = { it.id }) { task ->
                            TaskItem(
                                task = task,
                                todayDate = todayDate,
                                onToggleTask = onToggleTask,
                                onDeleteTask = onDeleteTask
                            )
                        }
                    }

                    if (overdueTasks.isNotEmpty()) {
                        item(key = "overdue_header") {
                            TaskSectionHeader("Overdue Tasks", overdueTasks.size)
                        }

                        items(overdueTasks, key = { it.id }) { task ->
                            TaskItem(
                                task = task,
                                todayDate = todayDate,
                                onToggleTask = onToggleTask,
                                onDeleteTask = onDeleteTask
                            )
                        }
                    }
                } else {
                    items(filteredTasks, key = { it.id }) { task ->
                        TaskItem(
                            task = task,
                            todayDate = todayDate,
                            onToggleTask = onToggleTask,
                            onDeleteTask = onDeleteTask
                        )
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------
// RECURRING TASK MANAGEMENT SCREEN
// -----------------------------------------------------

@Composable
private fun ManageRecurringTasksScreen(
    recurringTasks: List<RecurringTaskEntity>,
    activeCount: Int,
    pausedCount: Int,
    onBack: () -> Unit,
    onPause: (Long) -> Unit,
    onResume: (Long) -> Unit,
    onEdit: (Long, String, String, String?) -> Unit,
    onDelete: (Long) -> Unit
) {
    var editingTask by remember { mutableStateOf<RecurringTaskEntity?>(null) }
    var deletingTask by remember { mutableStateOf<RecurringTaskEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text("← Back", color = MomentumOrange)
            }

            Text(
                "Manage Recurring",
                modifier = Modifier.weight(1f),
                color = White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Active rules",
                value = activeCount.toString(),
                modifier = Modifier.weight(1f)
            )

            StatCard(
                title = "Paused rules",
                value = pausedCount.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(18.dp))

        Text(
            "Your recurring rules",
            color = White,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(10.dp))

        if (recurringTasks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("↻", color = MomentumOrange, fontSize = 42.sp)

                    Text(
                        "No recurring tasks",
                        color = White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Recurring tasks you create will appear here.",
                        color = SoftGray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(recurringTasks, key = { it.id }) { task ->
                    RecurringTaskCard(
                        task = task,
                        onPause = { onPause(task.id) },
                        onResume = { onResume(task.id) },
                        onEdit = { editingTask = task },
                        onDelete = { deletingTask = task }
                    )
                }
            }
        }
    }

    // EDIT DIALOG

    editingTask?.let { task ->
        EditRecurringTaskDialog(
            task = task,
            onDismiss = { editingTask = null },
            onSave = { title, priority, dueTime ->
                onEdit(task.id, title, priority, dueTime)
                editingTask = null
            }
        )
    }

    // DELETE CONFIRMATION

    deletingTask?.let { task ->
        AlertDialog(
            onDismissRequest = { deletingTask = null },
            containerColor = CardBlack,
            title = {
                Text("Delete recurring rule?", color = White, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "Delete \"${task.title}\" permanently? Existing generated tasks and their history will remain.",
                    color = SoftGray
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(task.id)
                        deletingTask = null
                    }
                ) {
                    Text("DELETE", color = OverdueRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingTask = null }) {
                    Text("CANCEL", color = SoftGray)
                }
            }
        )
    }
}

// -----------------------------------------------------
// RECURRING TASK CARD
// -----------------------------------------------------

@Composable
private fun RecurringTaskCard(
    task: RecurringTaskEntity,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBlack)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        task.title,
                        color = White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        "${task.repeatType} · ${task.priority} priority",
                        color = priorityColor(task.priority),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    if (task.isActive) "ACTIVE" else "PAUSED",
                    modifier = Modifier
                        .background(
                            if (task.isActive) Color(0xFF24442F) else Color(0xFF393939),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    color = if (task.isActive) Color(0xFF81C784) else SoftGray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                "Daily due time: ${task.dueTime ?: "Not set"}",
                color = White,
                fontSize = 12.sp
            )

            HorizontalDivider(color = CardBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = if (task.isActive) onPause else onResume
                ) {
                    Text(
                        if (task.isActive) "Pause" else "Resume",
                        color = MomentumOrange
                    )
                }

                TextButton(onClick = onEdit) {
                    Text("Edit", color = White)
                }

                Spacer(Modifier.weight(1f))

                TextButton(onClick = onDelete) {
                    Text("Delete", color = OverdueRed)
                }
            }
        }
    }
}

// -----------------------------------------------------
// EDIT RECURRING TASK DIALOG
// -----------------------------------------------------

@Composable
private fun EditRecurringTaskDialog(
    task: RecurringTaskEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, String?) -> Unit
) {
    var title by remember(task.id) { mutableStateOf(task.title) }
    var priority by remember(task.id) { mutableStateOf(task.priority) }
    var dueTime by remember(task.id) { mutableStateOf(task.dueTime.orEmpty()) }

    val isDueTimeValid = dueTime.isBlank() || dueTimePattern.matches(dueTime)
    val canSave = title.isNotBlank() && isDueTimeValid

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBlack,
        title = {
            Text("Edit recurring task", color = White, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                MomentumTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = "Task name",
                    placeholder = "Task title"
                )

                PrioritySelector(
                    selectedPriority = priority,
                    onPrioritySelected = { priority = it }
                )

                OutlinedTextField(
                    value = dueTime,
                    onValueChange = { dueTime = it },
                    label = {
                        Text("Daily due time (optional)", color = SoftGray)
                    },
                    placeholder = {
                        Text("09:30", color = SoftGray)
                    },
                    supportingText = {
                        Text(
                            if (isDueTimeValid) {
                                "Use 24-hour time, for example 09:30"
                            } else {
                                "Enter a valid time, such as 09:30"
                            },
                            color = if (isDueTimeValid) SoftGray else OverdueRed
                        )
                    },
                    singleLine = true,
                    isError = !isDueTimeValid,
                    modifier = Modifier.fillMaxWidth(),
                    colors = momentumTextFieldColors()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (canSave) {
                        onSave(
                            title.trim(),
                            priority,
                            dueTime.trim().takeIf { it.isNotBlank() }
                        )
                    }
                },
                enabled = canSave
            ) {
                Text("SAVE CHANGES", color = MomentumOrange)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = SoftGray)
            }
        }
    )
}

// -----------------------------------------------------
// TASK SECTION HEADER
// -----------------------------------------------------

@Composable
private fun TaskSectionHeader(
    title: String,
    count: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            title,
            color = White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            count.toString(),
            color = MomentumOrange,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// -----------------------------------------------------
// TASK ITEM
// -----------------------------------------------------

@Composable
private fun TaskItem(
    task: TaskEntity,
    todayDate: String,
    onToggleTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit
) {
    val overdue = isTaskOverdue(task, todayDate)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onToggleTask(task) }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    task.title,
                    color = if (task.isCompleted) SoftGray else White,
                    textDecoration = if (task.isCompleted) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    },
                    fontWeight = FontWeight.Medium
                )

                if (overdue) {
                    Text(
                        "OVERDUE",
                        color = OverdueRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                task.dueDate?.let { dueDate ->
                    Text(
                        "Due: ${formatDueDate(dueDate)}",
                        color = if (overdue) OverdueRed else White,
                        fontSize = 11.sp
                    )
                }

                Text(
                    "${task.priority} priority",
                    color = priorityColor(task.priority),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            TextButton(onClick = { onDeleteTask(task) }) {
                Text("Delete", color = MomentumOrange)
            }
        }
    }
}

// -----------------------------------------------------
// PROGRESS SCREEN
// -----------------------------------------------------

@Composable
private fun ProgressScreen(
    completedTasks: Int,
    totalTasks: Int,
    completionPercent: Int
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            "Your Progress",
            color = White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Text("Your saved task activity.", color = SoftGray)

        StatCard(
            title = "Completion rate",
            value = "$completionPercent%",
            modifier = Modifier.fillMaxWidth()
        )

        StatCard(
            title = "Tasks completed",
            value = completedTasks.toString(),
            modifier = Modifier.fillMaxWidth()
        )

        StatCard(
            title = "Tasks created",
            value = totalTasks.toString(),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// -----------------------------------------------------
// REUSABLE STAT CARD
// -----------------------------------------------------

@Composable
private fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF262626)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                value,
                color = White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                title,
                color = SoftGray,
                fontSize = 12.sp
            )
        }
    }
}
