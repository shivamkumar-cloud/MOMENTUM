package com.example.momentum.feature.profile

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

private val MomentumOrange = Color(0xFFFF6B00)
private val MomentumBlack = Color(0xFF0D0D0D)
private val CardBlack = Color(0xFF1A1A1A)
private val SoftGray = Color(0xFFB5B5B5)
private val White = Color.White
private val BorderGray = Color(0xFF303030)

@Composable
fun ProfileScreen(
    completedTasks: Int,
    totalTasks: Int,
    completionPercent: Int
) {
    val context = LocalContext.current

    val preferences = remember {
        context.getSharedPreferences("momentum_user", Context.MODE_PRIVATE)
    }

    // PROFILE DATA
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

    // DIALOG STATES
    var editedName by remember { mutableStateOf("") }
    var editedGoal by remember { mutableStateOf("") }

    var showEditDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showPhotoOptions by remember { mutableStateOf(false) }

    // SAFE STATISTICS
    val safeCompleted = completedTasks.coerceAtLeast(0)
    val safeTotal = totalTasks.coerceAtLeast(0)
    val safeRemaining = (safeTotal - safeCompleted).coerceAtLeast(0)

    val progress = if (safeTotal > 0) {
        (safeCompleted.toFloat() / safeTotal).coerceIn(0f, 1f)
    } else {
        0f
    }

    val safePercentage = if (safeTotal > 0) {
        (progress * 100).toInt()
    } else {
        0
    }

    // PHOTO PICKER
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
                // Image selection still works for the current session.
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MomentumBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {

        // HEADER
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "YOUR SPACE",
                color = MomentumOrange,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Text(
                text = "Profile",
                color = White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "Your journey. Your growth. Your momentum.",
                color = SoftGray,
                fontSize = 13.sp
            )
        }

        // PROFILE HERO
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1D1B1A)
            ),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                Color(0xFF382719)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {

                Box(
                    modifier = Modifier
                        .size(108.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF352316))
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
                            color = MomentumOrange,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                Text(
                    text = userName.ifBlank { "Momentum Member" },
                    color = White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "BUILDING MOMENTUM EVERY DAY",
                    color = SoftGray,
                    fontSize = 10.sp,
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            editedName = userName
                            showEditDialog = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            MomentumOrange
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MomentumOrange
                        )
                    ) {
                        Text("EDIT PROFILE", fontWeight = FontWeight.Bold)
                    }

                    TextButton(
                        onClick = {
                            if (profileImageUri != null) {
                                showPhotoOptions = true
                            } else {
                                selectPhoto()
                            }
                        }
                    ) {
                        Text(
                            text = "PHOTO",
                            color = SoftGray,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // ACHIEVEMENTS
        ProfileSectionTitle(
            title = "YOUR ACHIEVEMENTS",
            subtitle = "Every completed task is progress."
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileStatCard(
                title = "Completed",
                value = safeCompleted.toString(),
                symbol = "✓",
                modifier = Modifier.weight(1f)
            )

            ProfileStatCard(
                title = "Total tasks",
                value = safeTotal.toString(),
                symbol = "▤",
                modifier = Modifier.weight(1f)
            )
        }

        // YOUR PROGRESS
        ProfileSectionTitle(
            title = "YOUR PROGRESS",
            subtitle = "See how far you've come."
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = CardBlack
            ),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                BorderGray
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "Overall completion",
                            color = White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Your task completion journey",
                            color = SoftGray,
                            fontSize = 11.sp
                        )
                    }

                    Text(
                        text = "$safePercentage%",
                        color = MomentumOrange,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50.dp)),
                    color = MomentumOrange,
                    trackColor = Color(0xFF383838)
                )

                HorizontalDivider(color = BorderGray)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ProgressDetail(
                        label = "Completed",
                        value = safeCompleted.toString()
                    )

                    ProgressDetail(
                        label = "Remaining",
                        value = safeRemaining.toString()
                    )

                    ProgressDetail(
                        label = "Total",
                        value = safeTotal.toString()
                    )
                }
            }
        }

        // PRODUCTIVITY INSIGHT
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF261D16)
            )
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF422A19)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("⚡", fontSize = 23.sp)
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "A little progress every day.",
                        color = MomentumOrange,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = when {
                            safeTotal == 0 ->
                                "Your productivity journey starts with your first task."

                            safeRemaining == 0 ->
                                "All your tasks are completed. Amazing work!"

                            safePercentage >= 80 ->
                                "Outstanding progress! You're almost there."

                            safePercentage >= 50 ->
                                "You're making good progress. Keep going."

                            else ->
                                "Stay consistent. Every completed task counts."
                        },
                        color = SoftGray,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // PERSONALIZATION
        ProfileSectionTitle(
            title = "PERSONALIZATION",
            subtitle = "Make Momentum work your way."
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
                containerColor = CardBlack
            ),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                BorderGray
            )
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                FeatureIcon(symbol = "◎")

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Daily task goal",
                        color = White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "Your target: $dailyGoal tasks per day",
                        color = SoftGray,
                        fontSize = 12.sp
                    )
                }

                Text(
                    text = "EDIT",
                    color = MomentumOrange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // ABOUT MOMENTUM
        ProfileSectionTitle(
            title = "ABOUT",
            subtitle = "A little reminder of what Momentum stands for."
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = CardBlack
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "⚡ MOMENTUM",
                    color = MomentumOrange,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )

                Text(
                    text = "Plan. Prioritize. Execute. Grow.",
                    color = White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Momentum helps you organize your work, " +
                            "focus on priorities, and build consistent habits.",
                    color = SoftGray,
                    fontSize = 12.sp,
                    lineHeight = 19.sp
                )

                HorizontalDivider(color = BorderGray)

                Text(
                    text = "YOUR DAY. YOUR PRIORITIES. YOUR MOMENTUM.",
                    color = SoftGray,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }

        Text(
            text = "Made for consistent progress.",
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            color = Color(0xFF777777),
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )
    }

    // EDIT PROFILE DIALOG
    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = Color(0xFF202024),
            title = {
                Text("Edit your profile", color = White, fontWeight = FontWeight.Bold)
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
                        containerColor = MomentumOrange,
                        contentColor = MomentumBlack
                    )
                ) {
                    Text("SAVE")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("CANCEL", color = SoftGray)
                }
            }
        )
    }

    // DAILY GOAL DIALOG
    if (showGoalDialog) {
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            containerColor = Color(0xFF202024),
            title = {
                Text("Daily task goal", color = White, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Choose how many tasks you want to complete each day.",
                        color = SoftGray,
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
                        color = SoftGray,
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
                        containerColor = MomentumOrange,
                        contentColor = MomentumBlack
                    )
                ) {
                    Text("SAVE GOAL")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoalDialog = false }) {
                    Text("CANCEL", color = SoftGray)
                }
            }
        )
    }

    // PROFILE PHOTO OPTIONS
    if (showPhotoOptions) {
        AlertDialog(
            onDismissRequest = { showPhotoOptions = false },
            containerColor = Color(0xFF202024),
            title = {
                Text("Profile picture", color = White, fontWeight = FontWeight.Bold)
            },
            text = {
                Text("What would you like to do?", color = SoftGray)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPhotoOptions = false
                        selectPhoto()
                    }
                ) {
                    Text("CHANGE PHOTO", color = MomentumOrange)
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
                        Text("CANCEL", color = SoftGray)
                    }
                }
            }
        )
    }
}

// SECTION HEADING
@Composable
private fun ProfileSectionTitle(
    title: String,
    subtitle: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = title,
            color = White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Text(
            text = subtitle,
            color = SoftGray,
            fontSize = 11.sp
        )
    }
}

// STAT CARD
@Composable
private fun ProfileStatCard(
    title: String,
    value: String,
    symbol: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardBlack
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            BorderGray
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = symbol,
                color = MomentumOrange,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = value,
                color = White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                text = title,
                color = SoftGray,
                fontSize = 11.sp
            )
        }
    }
}

// PROGRESS DETAILS
@Composable
private fun ProgressDetail(
    label: String,
    value: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = value,
            color = White,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = label,
            color = SoftGray,
            fontSize = 11.sp
        )
    }
}

// FEATURE ICON
@Composable
private fun FeatureIcon(symbol: String) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(Color(0xFF352316)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            color = MomentumOrange,
            fontSize = 27.sp
        )
    }
}

// COMMON TEXT FIELD COLORS
@Composable
private fun profileTextFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedTextColor = White,
        unfocusedTextColor = White,
        focusedLabelColor = MomentumOrange,
        unfocusedLabelColor = SoftGray,
        cursorColor = MomentumOrange,
        focusedBorderColor = MomentumOrange,
        unfocusedBorderColor = SoftGray,
        focusedContainerColor = Color(0xFF161619),
        unfocusedContainerColor = Color(0xFF161619)
    )
