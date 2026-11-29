package com.example.momentum.feature.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.momentum.core.ui.components.EmptyState
import com.example.momentum.core.ui.components.MomentumFab
import com.example.momentum.core.ui.components.MomentumTopBar
import com.example.momentum.viewmodel.TaskViewModel

enum class TaskFilter { ALL, PENDING, COMPLETED }

@Composable
fun TasksScreen(
    viewModel: TaskViewModel,
    onNavigateToAddTask: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tasks by viewModel.prioritizedTasks.collectAsState()
    var currentFilter by remember { mutableStateOf(TaskFilter.ALL) }

    val filteredTasks = remember(tasks, currentFilter) {
        when (currentFilter) {
            TaskFilter.ALL -> tasks
            TaskFilter.PENDING -> tasks.filter { !it.isCompleted }
            TaskFilter.COMPLETED -> tasks.filter { it.isCompleted }
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = { MomentumTopBar(title = "Tasks") },
        floatingActionButton = {
            MomentumFab(
                onClick = onNavigateToAddTask,
                contentDescription = "Add Task"
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskFilter.values().forEach { filter ->
                    FilterChip(
                        selected = currentFilter == filter,
                        onClick = { currentFilter = filter },
                        label = { Text(filter.name.lowercase().replaceFirstChar { it.uppercase() }) }
                    )
                }
            }

            if (filteredTasks.isEmpty()) {
                EmptyState(
                    title = "No Tasks Found",
                    subtitle = "Create a task to keep track of your daily goals.",
                    icon = Icons.Default.CheckCircle,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredTasks, key = { it.id }) { task ->
                        TaskItem(
                            task = task,
                            onToggleCompletion = { viewModel.toggleTask(task) },
                            onDelete = { viewModel.deleteTask(task) }
                        )
                    }
                }
            }
        }
    }
}
