
package com.example.momentum

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope

import com.example.momentum.core.ui.theme.MOMENTUMTheme
import com.example.momentum.data.local.database.MomentumDatabase
import com.example.momentum.data.local.RecurringTaskGenerator
import com.example.momentum.feature.home.HomeScreen
import com.example.momentum.viewmodel.TaskViewModel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: TaskViewModel by viewModels()

    private val handler = Handler(Looper.getMainLooper())

    private val openDashboard = Runnable {
        showDashboard()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_splash)

        generateDailyTasks()

        handler.postDelayed(openDashboard, 2000)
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

    private fun showDashboard() {
        setContent {
            MOMENTUMTheme {
                HomeScreen(viewModel = viewModel)
            }
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(openDashboard)
        super.onDestroy()
    }
}
