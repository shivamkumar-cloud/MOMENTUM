package com.example.momentum.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.example.momentum.feature.home.components.HomeHeaderSection
import com.example.momentum.feature.home.components.HomeTaskCard
import com.example.momentum.viewmodel.TaskViewModel

enum class HomeTaskFilter { ALL, PENDING, COMPLETED, OVERDUE }

@Composable
fun HomeScreen(
    viewModel: TaskViewModel,
    onNavigateToAddTask: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val tasks by viewModel.prioritizedTasks.collectAsState()
    val completedCount by viewModel.completedTaskCount.collectAsState()
    val totalCount by viewModel.totalTaskCount.collectAsState()
    val completionPercent by viewModel.completionPercent.collectAsState()

    var activeFilter by remember { mutableStateOf(HomeTaskFilter.ALL) }

    val todayDateStr = com.example.momentum.core.util.DateUtils.today()

    val filteredTasks = remember(tasks, activeFilter) {
        when (activeFilter) {
            HomeTaskFilter.ALL -> tasks
            HomeTaskFilter.PENDING -> tasks.filter { !it.isCompleted }
            HomeTaskFilter.COMPLETED -> tasks.filter { it.isCompleted }
            HomeTaskFilter.OVERDUE -> tasks.filter {
                !it.isCompleted && it.dueDate != null && it.dueDate < System.currentTimeMillis()
            }
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = { MomentumTopBar(title = "Momentum Dashboard") },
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
            HomeHeaderSection(
                userName = "",
                completedTasks = completedCount,
                totalTasks = totalCount,
                completionPercent = completionPercent,
                modifier = Modifier.padding(16.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeTaskFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = activeFilter == filter,
                        onClick = { activeFilter = filter },
                        label = { Text(filter.name.lowercase().replaceFirstChar { it.uppercase() }) }
                    )
                }
            }

            if (filteredTasks.isEmpty()) {
                EmptyState(
                    title = "No Tasks Here",
                    subtitle = "Enjoy your clean slate or add a new task to build your momentum.",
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
                        HomeTaskCard(
                            task = task,
                            onToggle = { viewModel.toggleTask(task) },
                            onDelete = { viewModel.deleteTask(task) }
                        )
                    }
                }
            }
        }
    }
}
