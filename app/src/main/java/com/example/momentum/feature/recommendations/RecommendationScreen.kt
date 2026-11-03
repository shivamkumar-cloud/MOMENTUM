
package com.example.momentum.feature.recommendation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.momentum.domain.model.Recommendation

@Composable
fun RecommendationScreen(
    recommendations: List<Recommendation>,
    onCompleteTask: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "What Should I Do Now?",
            style = MaterialTheme.typography.headlineSmall
        )

        if (recommendations.isEmpty()) {
            Text(
                text = "No pending tasks. You're all caught up!",
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(recommendations) { recommendation ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = recommendation.title,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = recommendation.reason,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Text(
                                text = "Priority score: ${recommendation.priorityScore}",
                                style = MaterialTheme.typography.labelMedium
                            )

                            val taskId = recommendation.taskId

                            if (taskId != null) {
                                androidx.compose.material3.TextButton(
                                    onClick = { onCompleteTask(taskId) }
                                ) {
                                    Text("Mark as completed")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
