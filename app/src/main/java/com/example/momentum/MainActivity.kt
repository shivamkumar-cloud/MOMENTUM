package com.example.momentum

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.momentum.core.ui.theme.MOMENTUMTheme
import com.example.momentum.feature.home.HomeScreen
import com.example.momentum.viewmodel.TaskViewModel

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

        handler.postDelayed(openDashboard, 2000)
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