
package com.example.momentum.feature.profile

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.momentum.viewmodel.WeeklyActivity

private val PageBackground = Color(0xFF0D0D0F)
private val SurfaceColor = Color(0xFF25262C)
private val BorderColor = Color(0xFF34353D)
private val PrimaryText = Color(0xFFF2F2F7)
private val SecondaryText = Color(0xFF999BA8)
private val AccentOrange = Color(0xFFFF982F)
private val ActivityGreen = Color(0xFF35CE70)
private val InactiveDot = Color(0xFF414249)

@Composable
fun ProfileScreen(
    completedTasks: Int,
    totalTasks: Int,
    completionPercent: Int,
    weeklyActivity: List<WeeklyActivity> = emptyList(),
    currentStreak: Int = 0,
    bestStreak: Int = 0,
    onSettingsClick: () -> Unit = {}
) {
    val context = LocalContext.current

    val preferences = remember {
        context.getSharedPreferences("momentum_user", Context.MODE_PRIVATE)
    }

    var userName by remember {
        mutableStateOf(preferences.getString("user_name", "") ?: "")
    }

    var profileImageUri by remember {
        mutableStateOf(
            preferences.getString("profile_image_uri", null)?.let(Uri::parse)
        )
    }

    var dailyGoal by remember {
        mutableIntStateOf(preferences.getInt("daily_task_goal", 5))
    }

    var editedName by remember { mutableStateOf("") }
    var editedGoal by remember { mutableStateOf("") }

    var showEditDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showPhotoOptions by remember { mutableStateOf(false) }

    val safeCompleted = completedTasks.coerceAtLeast(0)
    val safeTotal = totalTasks.coerceAtLeast(0)
    val safeRemaining = (safeTotal - safeCompleted).coerceAtLeast(0)

    val progress = if (safeTotal > 0) {
        (safeCompleted.toFloat() / safeTotal).coerceIn(0f, 1f)
    } else {
        0f
    }

    val safePercentage = (progress * 100).toInt()

    val safeStreak = currentStreak.coerceAtLeast(0)
    val safeBestStreak = bestStreak.coerceAtLeast(0)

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
                // The selected image can still be displayed in this session.
            }

            preferences.edit()
                .putString("profile_image_uri", uri.toString())
                .apply()

            profileImageUri = uri
        }
    }

    fun selectPhoto() {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(
                ActivityResultContracts.PickVisualMedia.ImageOnly
            )
        )
    }

    fun shareProfile() {
        val shareText = """
            My Momentum Productivity Profile

            Completed tasks: $safeCompleted
            Total tasks: $safeTotal
            Completion rate: $safePercentage%
            Current streak: $safeStreak days
            Best streak: $safeBestStreak days

            Plan. Prioritize. Execute. Grow.
        """.trimIndent()

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }

        context.startActivity(
            Intent.createChooser(intent, "Share your progress")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {

        // TOP ACTIONS

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "⚙",
                color = PrimaryText,
                fontSize = 27.sp,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onSettingsClick() }
                    .padding(10.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "⇧",
                color = PrimaryText,
                fontSize = 30.sp,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { shareProfile() }
                    .padding(10.dp)
            )
        }

        // PROFILE HEADER

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(112.dp)
                    .border(
                        width = 3.dp,
                        color = Color(0xFFB8B8B8),
                        shape = CircleShape
                    )
                    .padding(5.dp)
                    .clip(CircleShape)
                    .background(SurfaceColor)
                    .clickable {
                        if (profileImageUri != null) {
                            showPhotoOptions = true
                        } else {
                            selectPhoto()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (profileImageUri != null) {
                    AsyncImage(
                        model = profileImageUri,
                        contentDescription = "Profile picture",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                } else {
                    Text(
                        text = userName.trim()
                            .firstOrNull()
                            ?.uppercase() ?: "M",
                        color = AccentOrange,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(18.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = userName.ifBlank { "Momentum Member" },
                    color = PrimaryText,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 28.sp
                )

                Text(
                    text = "Momentum Member",
                    color = SecondaryText,
                    fontSize = 14.sp
                )

                Text(
                    text = "Edit profile",
                    color = AccentOrange,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable {
                        editedName = userName
                        showEditDialog = true
                    }
                )
            }
        }

        // PROGRESS AND STREAK

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            ProfileMetricCard(
                modifier = Modifier.weight(1f),
                title = "Progress",
                value = safeCompleted.toString(),
                subtitle = "/ $safeTotal tasks",
                progress = progress,
                progressColor = ActivityGreen
            )

            ProfileMetricCard(
                modifier = Modifier.weight(1f),
                title = "Streak",
                value = safeStreak.toString(),
                subtitle = "Best: $safeBestStreak days",
                progress = null,
                progressColor = AccentOrange
            )
        }

        // ACTIVITY

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Activity",
                    color = PrimaryText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "LAST 7 DAYS",
                    color = SecondaryText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(
                    containerColor = SurfaceColor
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    BorderColor
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {

                    Text(
                        text = safeCompleted.toString(),
                        color = PrimaryText,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = "Total completed tasks",
                        color = SecondaryText,
                        fontSize = 12.sp
                    )

                    HorizontalDivider(color = BorderColor)

                    if (weeklyActivity.isNotEmpty()) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            weeklyActivity.forEach { day ->

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(17.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (day.completedCount > 0) {
                                                    ActivityGreen
                                                } else {
                                                    InactiveDot
                                                }
                                            )
                                            .then(
                                                if (day.isToday) {
                                                    Modifier.border(
                                                        2.dp,
                                                        Color.White.copy(alpha = 0.7f),
                                                        CircleShape
                                                    )
                                                } else {
                                                    Modifier
                                                }
                                            )
                                    )

                                    Text(
                                        text = day.dayLabel.take(3),
                                        color = if (day.isToday) {
                                            PrimaryText
                                        } else {
                                            SecondaryText
                                        },
                                        fontSize = 10.sp,
                                        fontWeight = if (day.isToday) {
                                            FontWeight.Bold
                                        } else {
                                            FontWeight.Normal
                                        }
                                    )
                                }
                            }
                        }

                    } else {

                        Text(
                            text = "Your weekly activity will appear here as you complete tasks.",
                            color = SecondaryText,
                            fontSize = 13.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }

        // PRODUCTIVITY SUMMARY

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "Productivity Overview",
                color = PrimaryText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = SurfaceColor
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    BorderColor
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    OverviewRow(
                        label = "Completed tasks",
                        value = safeCompleted.toString()
                    )

                    HorizontalDivider(color = BorderColor)

                    OverviewRow(
                        label = "Remaining tasks",
                        value = safeRemaining.toString()
                    )

                    HorizontalDivider(color = BorderColor)

                    OverviewRow(
                        label = "Completion rate",
                        value = "$safePercentage%"
                    )

                    HorizontalDivider(color = BorderColor)

                    OverviewRow(
                        label = "Daily task goal",
                        value = "$dailyGoal tasks"
                    )
                }
            }
        }

        // DAILY GOAL

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "Personalization",
                color = PrimaryText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        editedGoal = dailyGoal.toString()
                        showGoalDialog = true
                    },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = SurfaceColor
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    BorderColor
                )
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "Daily task goal",
                            color = PrimaryText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "Set your daily productivity target",
                            color = SecondaryText,
                            fontSize = 12.sp
                        )
                    }

                    Text(
                        text = "EDIT",
                        color = AccentOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // ABOUT

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = SurfaceColor
            ),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                BorderColor
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "MOMENTUM",
                    color = AccentOrange,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )

                Text(
                    text = "Plan. Prioritize. Execute. Grow.",
                    color = PrimaryText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Your personal productivity companion.",
                    color = SecondaryText,
                    fontSize = 12.sp
                )
            }
        }

        Text(
            text = "MOMENTUM • VERSION 1.1.0",
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            color = SecondaryText,
            fontSize = 10.sp,
            letterSpacing = 1.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }

    // EDIT PROFILE DIALOG

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = SurfaceColor,
            title = {
                Text(
                    "Edit profile",
                    color = PrimaryText,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                OutlinedTextField(
                    value = editedName,
                    onValueChange = { editedName = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Your name") },
                    colors = profileTextFieldColors()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanName = editedName.trim()

                        if (cleanName.isNotBlank()) {
                            preferences.edit()
                                .putString("user_name", cleanName)
                                .apply()

                            userName = cleanName
                            showEditDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentOrange,
                        contentColor = PageBackground
                    )
                ) {
                    Text("SAVE")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("CANCEL", color = SecondaryText)
                }
            }
        )
    }

    // DAILY GOAL DIALOG

    if (showGoalDialog) {
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            containerColor = SurfaceColor,
            title = {
                Text(
                    "Daily task goal",
                    color = PrimaryText,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

                    Text(
                        text = "Choose how many tasks you want to complete each day.",
                        color = SecondaryText,
                        fontSize = 13.sp
                    )

                    OutlinedTextField(
                        value = editedGoal,
                        onValueChange = {
                            if (it.all(Char::isDigit) && it.length <= 2) {
                                editedGoal = it
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Tasks per day") },
                        colors = profileTextFieldColors()
                    )

                    Text(
                        text = "Choose a value between 1 and 50.",
                        color = SecondaryText,
                        fontSize = 11.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val goal = editedGoal.toIntOrNull()

                        if (goal != null && goal in 1..50) {
                            preferences.edit()
                                .putInt("daily_task_goal", goal)
                                .apply()

                            dailyGoal = goal
                            showGoalDialog = false
                        }
                    },
                    enabled = editedGoal.toIntOrNull() in 1..50,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentOrange,
                        contentColor = PageBackground
                    )
                ) {
                    Text("SAVE")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoalDialog = false }) {
                    Text("CANCEL", color = SecondaryText)
                }
            }
        )
    }

    // PROFILE PHOTO OPTIONS

    if (showPhotoOptions) {
        AlertDialog(
            onDismissRequest = { showPhotoOptions = false },
            containerColor = SurfaceColor,
            title = {
                Text(
                    "Profile picture",
                    color = PrimaryText,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "What would you like to do?",
                    color = SecondaryText
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPhotoOptions = false
                        selectPhoto()
                    }
                ) {
                    Text("CHANGE PHOTO", color = AccentOrange)
                }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = {
                            preferences.edit()
                                .remove("profile_image_uri")
                                .apply()

                            profileImageUri = null
                            showPhotoOptions = false
                        }
                    ) {
                        Text("REMOVE", color = Color.Red)
                    }

                    TextButton(onClick = { showPhotoOptions = false }) {
                        Text("CANCEL", color = SecondaryText)
                    }
                }
            }
        )
    }
}

@Composable
private fun ProfileMetricCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String,
    progress: Float?,
    progressColor: Color
) {
    Card(
        modifier = modifier.height(180.dp),
        shape = RoundedCornerShape(25.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = title,
                color = SecondaryText,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = value,
                        color = PrimaryText,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = subtitle,
                        color = SecondaryText,
                        fontSize = 11.sp
                    )
                }

                if (progress != null) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.size(54.dp),
                            color = progressColor,
                            trackColor = BorderColor,
                            strokeWidth = 5.dp
                        )
                    }
                } else {
                    Text(
                        text = "♨",
                        color = progressColor,
                        fontSize = 39.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun OverviewRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = SecondaryText,
            fontSize = 13.sp
        )

        Text(
            text = value,
            color = PrimaryText,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun profileTextFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedTextColor = PrimaryText,
        unfocusedTextColor = PrimaryText,
        focusedLabelColor = AccentOrange,
        unfocusedLabelColor = SecondaryText,
        cursorColor = AccentOrange,
        focusedBorderColor = AccentOrange,
        unfocusedBorderColor = SecondaryText,
        focusedContainerColor = PageBackground,
        unfocusedContainerColor = PageBackground
    )
