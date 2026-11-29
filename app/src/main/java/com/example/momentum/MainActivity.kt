package com.example.momentum

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope

import com.example.momentum.core.navigation.MomentumNavHost
import com.example.momentum.core.ui.theme.MOMENTUMTheme
import com.example.momentum.data.local.RecurringTaskGenerator
import com.example.momentum.data.local.database.MomentumDatabase
import com.example.momentum.notification.manager.MomentumNotificationManager
import com.example.momentum.notification.scheduler.ReminderScheduler

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (isGranted) {
                scheduleDailyRemindersIfEnabled()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        MomentumNotificationManager.createNotificationChannel(this)
        requestNotificationPermission()
        scheduleDailyRemindersIfEnabled()
        generateDailyTasks()

        setContent {
            MOMENTUMTheme {
                MomentumNavHost()
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = Manifest.permission.POST_NOTIFICATIONS
            val isGranted = ContextCompat.checkSelfPermission(
                this,
                permission
            ) == PackageManager.PERMISSION_GRANTED

            if (!isGranted) {
                notificationPermissionLauncher.launch(permission)
            }
        }
    }

    private fun scheduleDailyRemindersIfEnabled() {
        val preferences = getSharedPreferences(
            "momentum_user",
            MODE_PRIVATE
        )

        val notificationsEnabled = preferences.getBoolean(
            "notifications_enabled",
            true
        )

        if (notificationsEnabled) {
            ReminderScheduler.scheduleDailyReminders(this)
        } else {
            ReminderScheduler.cancelAllReminders(this)
        }
    }

    private fun generateDailyTasks() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val database = MomentumDatabase.getDatabase(
                    applicationContext
                )

                val generator = RecurringTaskGenerator(
                    taskDao = database.taskDao(),
                    recurringTaskDao = database.recurringTaskDao()
                )

                generator.generateDailyOccurrences()

            } catch (exception: Exception) {
                Log.e(
                    "Momentum",
                    "Failed to generate daily recurring tasks",
                    exception
                )
            }
        }
    }
}
