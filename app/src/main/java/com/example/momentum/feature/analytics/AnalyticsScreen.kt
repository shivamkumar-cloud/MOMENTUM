package com.example.momentum.feature.analytics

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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.momentum.core.ui.components.EmptyState
import com.example.momentum.core.ui.components.MomentumCard
import com.example.momentum.core.ui.components.MomentumTopBar

@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val records by viewModel.records.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = { MomentumTopBar(title = "Productivity Analytics", onBackClick = onBack) }
    ) { paddingValues ->
        if (records.isEmpty()) {
            EmptyState(
                title = "No Analytics Yet",
                subtitle = "Complete tasks, habits, or focus sessions to view your productivity reports.",
                icon = Icons.Default.Analytics,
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
                items(records, key = { it.date }) { record ->
                    MomentumCard {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = record.date,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Tasks Completed: ${record.completedTasks}")
                                Text("Habits Done: ${record.completedHabits}")
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Focus Minutes: ${record.focusMinutes}m")
                                Text(
                                    "Score: ${record.momentumScore}/100",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
