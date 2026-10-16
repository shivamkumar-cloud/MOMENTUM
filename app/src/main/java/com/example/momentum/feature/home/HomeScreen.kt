package com.example.momentum.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import com.example.momentum.data.local.entity.TaskEntity
import com.example.momentum.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val MomentumOrange = Color(0xFFFF6B00)
private val MomentumBlack = Color(0xFF0D0D0D)
private val CardBlack = Color(0xFF1A1A1A)
private val SoftGray = Color(0xFFB5B5B5)
private val White = Color.White
private val OverdueRed = Color(0xFFFF5252)
private val MediumPriorityColor = Color(0xFFFFB74D)

private val DateTimeZone: TimeZone
    get() = TimeZone.getTimeZone("UTC")

private fun getTodayStartUtc(): Long {
    return Calendar.getInstance(DateTimeZone).apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun formatDueDate(timestamp: Long): String {
    return SimpleDateFormat(
        "dd MMM yyyy",
        Locale.getDefault()
    ).apply {
        timeZone = DateTimeZone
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

@Composable
fun HomeScreen(viewModel: TaskViewModel) {
    val tasks by viewModel.tasks.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddTaskDialog by remember { mutableStateOf(false) }

    var newTaskTitle by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf("Medium") }
    var selectedDueDate by remember { mutableStateOf<Long?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    val completedTasks = tasks.count { it.isCompleted }
    val totalTasks = tasks.size

    val completionPercent = if (totalTasks == 0) {
        0
    } else {
        completedTasks * 100 / totalTasks
    }

    fun resetAddTaskFields() {
        newTaskTitle = ""
        selectedPriority = "Medium"
        selectedDueDate = null
        showDatePicker = false
    }

    Scaffold(
        containerColor = MomentumBlack,
        floatingActionButton = {
            if (selectedTab == 1) {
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
            NavigationBar(
                containerColor = CardBlack
            ) {
                val tabs = listOf(
                    "Home",
                    "Tasks",
                    "Progress",
                    "Profile"
                )

                val icons = listOf("⌂", "✓", "▥", "○")

                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                        },
                        icon = {
                            Text(
                                icons[index],
                                fontSize = 20.sp
                            )
                        },
                        label = {
                            Text(title)
                        },
                        colors = androidx.compose.material3
                            .NavigationBarItemDefaults.colors(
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
                    tasks = tasks,
                    completedTasks = completedTasks,
                    totalTasks = totalTasks,
                    completionPercent = completionPercent,
                    onViewTasks = {
                        selectedTab = 1
                    }
                )

                1 -> TasksScreen(
                    tasks = tasks,
                    onToggleTask = viewModel::toggleTask,
                    onDeleteTask = viewModel::deleteTask
                )

                2 -> ProgressScreen(
                    completedTasks = completedTasks,
                    totalTasks = totalTasks,
                    completionPercent = completionPercent
                )

                else -> ProfileScreen()
            }
        }
    }

    // ADD TASK DIALOG
    if (showAddTaskDialog) {
        AlertDialog(
            onDismissRequest = {
                showAddTaskDialog = false
                showDatePicker = false
            },
            containerColor = CardBlack,
            title = {
                Text(
                    text = "Add a new task",
                    color = White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = newTaskTitle,
                        onValueChange = {
                            newTaskTitle = it
                        },
                        label = {
                            Text(
                                "Task name",
                                color = SoftGray
                            )
                        },
                        placeholder = {
                            Text(
                                "e.g. Practice Kotlin",
                                color = SoftGray
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = androidx.compose.material3
                            .OutlinedTextFieldDefaults.colors(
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
                    )

                    Text(
                        text = "Priority",
                        color = White,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Low", "Medium", "High").forEach { priority ->
                            val isSelected = selectedPriority == priority

                            Button(
                                onClick = {
                                    selectedPriority = priority
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) {
                                        priorityColor(priority)
                                    } else {
                                        Color(0xFF303035)
                                    },
                                    contentColor = if (isSelected) {
                                        MomentumBlack
                                    } else {
                                        White
                                    }
                                )
                            ) {
                                Text(
                                    text = priority,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Text(
                        text = "Due date",
                        color = White,
                        fontWeight = FontWeight.SemiBold
                    )

                    Button(
                        onClick = {
                            showDatePicker = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF303035),
                            contentColor = White
                        )
                    ) {
                        Text(
                            text = selectedDueDate?.let {
                                formatDueDate(it)
                            } ?: "Choose a due date"
                        )
                    }

                    if (selectedDueDate != null) {
                        TextButton(
                            onClick = {
                                selectedDueDate = null
                            }
                        ) {
                            Text(
                                "Remove due date",
                                color = MomentumOrange
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newTaskTitle.isNotBlank()) {
                            viewModel.addTask(
                                newTaskTitle.trim(),
                                selectedPriority,
                                selectedDueDate
                            )

                            selectedTab = 1
                            showAddTaskDialog = false
                            showDatePicker = false
                            resetAddTaskFields()
                        }
                    }
                ) {
                    Text(
                        "ADD TASK",
                        color = MomentumOrange
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAddTaskDialog = false
                        showDatePicker = false
                    }
                ) {
                    Text(
                        "CANCEL",
                        color = SoftGray
                    )
                }
            }
        )
    }

    // DATE PICKER DIALOG
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDueDate
        )

        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedDueDate =
                            datePickerState.selectedDateMillis
                        showDatePicker = false
                    }
                ) {
                    Text(
                        "SELECT",
                        color = MomentumOrange
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text(
                        "CANCEL",
                        color = SoftGray
                    )
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

// HOME DASHBOARD
@Composable
private fun HomeDashboard(
    tasks: List<TaskEntity>,
    completedTasks: Int,
    totalTasks: Int,
    completionPercent: Int,
    onViewTasks: () -> Unit
) {
    val todayStartUtc = getTodayStartUtc()
    val tomorrowStartUtc =
        todayStartUtc + 24L * 60L * 60L * 1000L

    val nextTask = tasks
        .filter { !it.isCompleted }
        .minWithOrNull(
            compareBy<TaskEntity> {
                when {
                    it.dueDate != null &&
                            it.dueDate < todayStartUtc -> 0

                    it.dueDate != null &&
                            it.dueDate < tomorrowStartUtc -> 1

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
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                "⚡ MOMENTUM",
                color = MomentumOrange,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Let's make progress.",
                color = SoftGray
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = CardBlack
            )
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
                            .background(
                                Color(0xFF352316),
                                CircleShape
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "$completionPercent%",
                            color = White,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Complete",
                            color = SoftGray,
                            fontSize = 11.sp
                        )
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

                HorizontalDivider(color = Color(0xFF303035))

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

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Your next move",
                color = White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = CardBlack
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = nextTask?.title ?: if (totalTasks == 0) {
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
                            text = "${nextTask.priority} priority",
                            color = priorityColor(nextTask.priority),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )

                        if (nextTask.dueDate != null) {
                            val isOverdue =
                                nextTask.dueDate < todayStartUtc

                            Text(
                                text = if (isOverdue) {
                                    "OVERDUE · Due ${formatDueDate(nextTask.dueDate)}"
                                } else {
                                    "Due ${formatDueDate(nextTask.dueDate)}"
                                },
                                color = if (isOverdue) OverdueRed else SoftGray,
                                fontSize = 12.sp,
                                fontWeight = if (isOverdue) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Normal
                                }
                            )
                        }
                    }

                    Text(
                        text = if (nextTask == null) {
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
                        Text(
                            "VIEW TASKS",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// TASKS SCREEN
@Composable
private fun TasksScreen(
    tasks: List<TaskEntity>,
    onToggleTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit
) {
    val todayStartUtc = getTodayStartUtc()

    // Declare the filter state only once.
    var selectedFilter by remember {
        mutableStateOf("All")
    }

    // Filter the tasks based on the selected button.
    val filteredTasks = when (selectedFilter) {
        "Pending" -> tasks.filter { !it.isCompleted }

        "Completed" -> tasks.filter { it.isCompleted }

        "Overdue" -> tasks.filter { task ->
            !task.isCompleted &&
                    task.dueDate != null &&
                    task.dueDate < todayStartUtc
        }

        else -> tasks
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp)
    ) {
        Text(
            "Your Tasks",
            color = White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        // FILTER BUTTONS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All", "Pending", "Completed", "Overdue")
                .forEach { filter ->
                    val isSelected = selectedFilter == filter

                    Text(
                        text = filter,
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                color = if (isSelected) {
                                    MomentumOrange
                                } else {
                                    CardBlack
                                },
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                selectedFilter = filter
                            }
                            .padding(vertical = 10.dp),
                        color = if (isSelected) {
                            MomentumBlack
                        } else {
                            SoftGray
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            "One step at a time.",
            color = SoftGray
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredTasks.isEmpty()) {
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
                    Text(
                        "✓",
                        color = MomentumOrange,
                        fontSize = 42.sp
                    )

                    Text(
                        text = when {
                            tasks.isEmpty() ->
                                "No tasks yet"

                            selectedFilter == "Pending" ->
                                "No pending tasks"

                            selectedFilter == "Completed" ->
                                "No completed tasks"

                            selectedFilter == "Overdue" ->
                                "No overdue tasks"

                            else ->
                                "No tasks found"
                        },
                        color = White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = if (tasks.isEmpty()) {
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = filteredTasks,
                    key = { it.id }
                ) { task ->
                    val isOverdue =
                        !task.isCompleted &&
                                task.dueDate != null &&
                                task.dueDate < todayStartUtc

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = CardBlack
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = 8.dp,
                                    vertical = 6.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = task.isCompleted,
                                onCheckedChange = {
                                    onToggleTask(task)
                                }
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = task.title,
                                    color = if (task.isCompleted) {
                                        SoftGray
                                    } else {
                                        White
                                    },
                                    textDecoration = if (task.isCompleted) {
                                        TextDecoration.LineThrough
                                    } else {
                                        TextDecoration.None
                                    },
                                    fontWeight = FontWeight.Medium
                                )

                                if (isOverdue) {
                                    Text(
                                        text = "OVERDUE",
                                        color = OverdueRed,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (task.dueDate != null) {
                                    Text(
                                        text = "Due: ${formatDueDate(task.dueDate)}",
                                        color = if (isOverdue) {
                                            OverdueRed
                                        } else {
                                            SoftGray
                                        },
                                        fontSize = 11.sp
                                    )
                                }

                                Text(
                                    text = "${task.priority} priority",
                                    color = priorityColor(task.priority),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            TextButton(
                                onClick = {
                                    onDeleteTask(task)
                                }
                            ) {
                                Text(
                                    "Delete",
                                    color = MomentumOrange
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// PROGRESS SCREEN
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

        Text(
            "Your saved task activity.",
            color = SoftGray
        )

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

// PROFILE SCREEN
@Composable
private fun ProfileScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Your Profile",
            color = White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Your personal productivity space.",
            color = SoftGray
        )

        Text(
            "Plan. Prioritize. Execute. Grow.",
            color = MomentumOrange,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Profile settings and personalization will be added later.",
            color = SoftGray
        )
    }
}

// REUSABLE STAT CARD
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
