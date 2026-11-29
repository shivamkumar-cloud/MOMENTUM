package com.example.momentum.feature.profile

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.momentum.feature.profile.components.EditGoalDialog
import com.example.momentum.feature.profile.components.EditNameDialog
import com.example.momentum.feature.profile.components.PhotoOptionsDialog
import com.example.momentum.feature.profile.components.ProfileHeader
import com.example.momentum.feature.profile.components.ProfileStatsCard
import com.example.momentum.feature.profile.components.WeeklyActivityChart
import com.example.momentum.viewmodel.WeeklyActivity

@Composable
fun ProfileScreen(
    profileViewModel: ProfileViewModel,
    completedTasks: Int,
    totalTasks: Int,
    completionPercent: Int,
    weeklyActivity: List<WeeklyActivity> = emptyList(),
    currentStreak: Int = 0,
    bestStreak: Int = 0,
    onSettingsClick: () -> Unit = {}
) {
    val context = LocalContext.current

    val userName by profileViewModel.userName.collectAsState()
    val profileImageUri by profileViewModel.profileImageUri.collectAsState()
    val dailyGoal by profileViewModel.dailyGoal.collectAsState()

    var showEditDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showPhotoOptions by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }
            profileViewModel.updateProfileImage(uri)
        }
    }

    fun shareProfile() {
        val shareText = """
            My Momentum Productivity Profile

            Completed tasks: $completedTasks
            Total tasks: $totalTasks
            Completion rate: $completionPercent%
            Current streak: $currentStreak days
            Best streak: $bestStreak days
            Daily Goal: $dailyGoal tasks

            Plan. Prioritize. Execute. Grow.
        """.trimIndent()

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(intent, "Share your progress"))
    }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = { shareProfile() }) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = "Share Profile")
                }
                IconButton(onClick = onSettingsClick) {
                    Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings")
                }
            }

            ProfileHeader(
                userName = userName,
                profileImageUri = profileImageUri,
                onAvatarClick = {
                    if (profileImageUri != null) {
                        showPhotoOptions = true
                    } else {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                },
                onEditNameClick = { showEditDialog = true }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProfileStatsCard(
                    modifier = Modifier.weight(1f),
                    title = "Progress",
                    value = completedTasks.toString(),
                    subtitle = "/ $totalTasks tasks",
                    progress = if (totalTasks > 0) completedTasks.toFloat() / totalTasks.toFloat() else 0f
                )
                ProfileStatsCard(
                    modifier = Modifier.weight(1f),
                    title = "Streak",
                    value = "$currentStreak",
                    subtitle = "Best: $bestStreak days"
                )
            }

            if (weeklyActivity.isNotEmpty()) {
                WeeklyActivityChart(weeklyActivity = weeklyActivity)
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showEditDialog) {
        EditNameDialog(
            initialName = userName,
            onDismiss = { showEditDialog = false },
            onConfirm = { profileViewModel.updateUserName(it) }
        )
    }

    if (showGoalDialog) {
        EditGoalDialog(
            initialGoal = dailyGoal,
            onDismiss = { showGoalDialog = false },
            onConfirm = { profileViewModel.updateDailyGoal(it) }
        )
    }

    if (showPhotoOptions) {
        PhotoOptionsDialog(
            onDismiss = { showPhotoOptions = false },
            onChangePhoto = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onRemovePhoto = { profileViewModel.removeProfileImage() }
        )
    }
}
