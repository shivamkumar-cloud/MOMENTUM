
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

// PREMIUM PROFILE SCREEN
@Composable
fun ProfileScreen(
    completedTasks: Int,
    totalTasks: Int,
    completionPercent: Int
) {
    val context = LocalContext.current

    val preferences = remember {
        context.getSharedPreferences(
            "momentum_user",
            Context.MODE_PRIVATE
        )
    }

    // USER NAME
    var userName by remember {
        mutableStateOf(
            preferences.getString("user_name", "") ?: ""
        )
    }

    var editedName by remember { mutableStateOf("") }
    var showEditDialog by remember { mutableStateOf(false) }

    // DAILY GOAL
    var dailyGoal by remember {
        mutableIntStateOf(
            preferences.getInt("daily_task_goal", 5)
        )
    }

    var editedGoal by remember { mutableStateOf("5") }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showPhotoOptions by remember { mutableStateOf(false) }

    // PROFILE IMAGE
    var profileImageUri by remember {
        mutableStateOf(
            preferences.getString("profile_image_uri", null)?.let {
                Uri.parse(it)
            }
        )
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
                // Continue if persistent permission is unavailable.
            }

            preferences.edit()
                .putString("profile_image_uri", uri.toString())
                .apply()

            profileImageUri = uri
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // PAGE HEADER
        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = "YOUR SPACE",
                color = MomentumOrange,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Text(
                text = "Profile",
                color = White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "Your progress. Your goals. Your momentum.",
                color = SoftGray,
                fontSize = 13.sp
            )
        }

        // PROFILE HERO CARD
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1B1B1F)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // SELECTABLE PROFILE PICTURE
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(
                            color = Color(0xFF352316),
                            shape = CircleShape
                        )
                        .clickable {
                            if (profileImageUri != null) {
                                showPhotoOptions = true
                            } else {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            }
                        }
                        .padding(5.dp)
                        .clip(CircleShape)
                        .background(
                            color = MomentumOrange,
                            shape = CircleShape
                        ),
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
                                ?.uppercase()
                                ?: "M",
                            color = MomentumBlack,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                Text(
                    text = userName.ifBlank {
                        "Momentum Member"
                    },
                    color = White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "BUILDING MOMENTUM EVERY DAY",
                    color = SoftGray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.3.sp,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Tap your picture to change it",
                    color = SoftGray,
                    fontSize = 11.sp
                )

                Button(
                    onClick = {
                        editedName = userName
                        showEditDialog = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MomentumOrange,
                        contentColor = MomentumBlack
                    )
                ) {
                    Text(
                        text = "EDIT PROFILE",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // STATISTICS
        Text(
            text = "YOUR ACHIEVEMENTS",
            color = White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ProfileStatCard(
                title = "Completed",
                value = completedTasks.toString(),
                modifier = Modifier.weight(1f)
            )

            ProfileStatCard(
                title = "Total tasks",
                value = totalTasks.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        // COMPLETION RATE
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = CardBlack
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Task completion",
                        color = White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "$completionPercent%",
                        color = MomentumOrange,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(
                            Color(0xFF353535),
                            RoundedCornerShape(50.dp)
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(
                                completionPercent.coerceIn(0, 100) / 100f
                            )
                            .height(8.dp)
                            .background(
                                MomentumOrange,
                                RoundedCornerShape(50.dp)
                            )
                    )
                }

                Text(
                    text = when {
                        totalTasks == 0 ->
                            "Your journey starts with one task."

                        completionPercent == 100 ->
                            "Everything completed. Excellent work!"

                        else ->
                            "Keep going. Every completed task counts."
                    },
                    color = SoftGray,
                    fontSize = 12.sp
                )
            }
        }

        // PERSONALIZATION
        Text(
            text = "PERSONALIZATION",
            color = White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = CardBlack
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        editedGoal = dailyGoal.toString()
                        showGoalDialog = true
                    }
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            Color(0xFF352316),
                            RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "◎",
                        color = MomentumOrange,
                        fontSize = 26.sp
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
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
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // ABOUT
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = CardBlack
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "⚡ MOMENTUM",
                    color = MomentumOrange,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Plan. Prioritize. Execute. Grow.",
                    color = White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Small steps. Consistent progress.",
                    color = SoftGray,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    // EDIT PROFILE DIALOG
    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = {
                showEditDialog = false
            },
            containerColor = Color(0xFF202024),
            title = {
                Text(
                    text = "Edit your profile",
                    color = White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "What should we call you?",
                        color = SoftGray,
                        fontSize = 13.sp
                    )

                    OutlinedTextField(
                        value = editedName,
                        onValueChange = {
                            editedName = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = {
                            Text("Your name")
                        },
                        colors = OutlinedTextFieldDefaults.colors(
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
                    )
                }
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
                    Text("SAVE CHANGES")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showEditDialog = false
                    }
                ) {
                    Text(
                        text = "CANCEL",
                        color = SoftGray
                    )
                }
            }
        )
    }

    // DAILY GOAL DIALOG
    if (showGoalDialog) {
        AlertDialog(
            onDismissRequest = {
                showGoalDialog = false
            },
            containerColor = Color(0xFF202024),
            title = {
                Text(
                    text = "Set your daily goal",
                    color = White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "How many tasks would you like to complete each day?",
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
                        label = {
                            Text("Tasks per day")
                        },
                        colors = OutlinedTextFieldDefaults.colors(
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
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MomentumOrange,
                        contentColor = MomentumBlack
                    )
                ) {
                    Text("SAVE GOAL")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showGoalDialog = false
                    }
                ) {
                    Text(
                        text = "CANCEL",
                        color = SoftGray
                    )
                }
            }
        )
    }
    // PROFILE PHOTO OPTIONS
    if (showPhotoOptions) {
        AlertDialog(
            onDismissRequest = {
                showPhotoOptions = false
            },
            containerColor = Color(0xFF202024),
            title = {
                Text(
                    text = "Profile picture",
                    color = White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "What would you like to do?",
                    color = SoftGray
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPhotoOptions = false

                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    }
                ) {
                    Text(
                        text = "CHANGE PHOTO",
                        color = MomentumOrange
                    )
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
                        Text(
                            text = "REMOVE",
                            color = Color.Red
                        )
                    }

                    TextButton(
                        onClick = {
                            showPhotoOptions = false
                        }
                    ) {
                        Text(
                            text = "CANCEL",
                            color = SoftGray
                        )
                    }
                }
            }
        )
    }
}

// REUSABLE STAT CARD
@Composable
private fun ProfileStatCard(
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
                text = value,
                color = White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = title,
                color = SoftGray,
                fontSize = 12.sp
            )
        }
    }
}
