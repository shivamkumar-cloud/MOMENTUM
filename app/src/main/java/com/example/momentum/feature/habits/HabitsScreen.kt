package com.example.momentum.feature.habits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.momentum.core.ui.components.EmptyState
import com.example.momentum.core.ui.components.MomentumFab
import com.example.momentum.core.ui.components.MomentumTopBar

@Composable
fun HabitsScreen(
    viewModel: HabitViewModel,
    onNavigateToAddHabit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val habits by viewModel.habits.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = { MomentumTopBar(title = "Habits & Routines") },
        floatingActionButton = {
            MomentumFab(
                onClick = onNavigateToAddHabit,
                contentDescription = "Add Habit"
            )
        }
    ) { paddingValues ->
        if (habits.isEmpty()) {
            EmptyState(
                title = "No Habits Configured",
                subtitle = "Track daily habits to build consistency and keep your momentum active.",
                icon = Icons.Default.Repeat,
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(habits, key = { it.id }) { habit ->
                    HabitItem(
                        habit = habit,
                        onToggleCompletion = {
                            if (habit.isCompletedToday) {
                                viewModel.undoHabit(habit.id)
                            } else {
                                viewModel.completeHabit(habit.id)
                            }
                        },
                        onDelete = { viewModel.deleteHabit(habit.id) }
                    )
                }
            }
        }
    }
}
