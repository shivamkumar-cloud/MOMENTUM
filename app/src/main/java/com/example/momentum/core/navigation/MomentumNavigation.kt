package com.example.momentum.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.momentum.core.ui.components.MomentumBottomBar
import com.example.momentum.feature.analytics.AnalyticsScreen
import com.example.momentum.feature.analytics.AnalyticsViewModel
import com.example.momentum.feature.auth.AuthViewModel
import com.example.momentum.feature.auth.ForgotPasswordScreen
import com.example.momentum.feature.auth.LoginScreen
import com.example.momentum.feature.auth.SignUpScreen
import com.example.momentum.feature.focus.FocusScreen
import com.example.momentum.feature.focus.FocusViewModel
import com.example.momentum.feature.habits.AddHabitScreen
import com.example.momentum.feature.habits.HabitViewModel
import com.example.momentum.feature.habits.HabitsScreen
import com.example.momentum.feature.home.HomeScreen
import com.example.momentum.feature.onboarding.OnboardingScreen
import com.example.momentum.feature.onboarding.OnboardingViewModel
import com.example.momentum.feature.profile.ProfileScreen
import com.example.momentum.feature.profile.ProfileViewModel
import com.example.momentum.feature.settings.SettingScreen
import com.example.momentum.feature.settings.SettingsViewModel
import com.example.momentum.feature.tasks.AddTaskScreen
import com.example.momentum.feature.tasks.TasksScreen
import com.example.momentum.viewmodel.TaskViewModel

@Composable
fun MomentumNavHost(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(),
    taskViewModel: TaskViewModel = viewModel(),
    habitViewModel: HabitViewModel = viewModel(),
    focusViewModel: FocusViewModel = viewModel(),
    analyticsViewModel: AnalyticsViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel(),
    onboardingViewModel: OnboardingViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel()
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Tasks.route,
        Screen.Habits.route,
        Screen.Focus.route,
        Screen.Profile.route
    )

    val startDestination = when {
        !onboardingViewModel.isOnboardingDone() -> Screen.Onboarding.route
        currentUser == null -> Screen.Login.route
        else -> Screen.Home.route
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                MomentumBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Onboarding.route) {
                OnboardingScreen(
                    onComplete = {
                        onboardingViewModel.completeOnboarding()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToSignUp = { navController.navigate(Screen.SignUp.route) },
                    onNavigateToForgotPassword = { navController.navigate(Screen.ForgotPassword.route) }
                )
            }

            composable(Screen.SignUp.route) {
                SignUpScreen(
                    viewModel = authViewModel,
                    onSignUpSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.SignUp.route) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }

            composable(Screen.ForgotPassword.route) {
                ForgotPasswordScreen(
                    viewModel = authViewModel,
                    onBackToLogin = { navController.popBackStack() }
                )
            }

            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = taskViewModel,
                    onNavigateToAddTask = { navController.navigate(Screen.AddTask.route) }
                )
            }

            composable(Screen.Tasks.route) {
                TasksScreen(
                    viewModel = taskViewModel,
                    onNavigateToAddTask = { navController.navigate(Screen.AddTask.route) }
                )
            }

            composable(Screen.Habits.route) {
                HabitsScreen(
                    viewModel = habitViewModel,
                    onNavigateToAddHabit = { navController.navigate(Screen.AddHabit.route) }
                )
            }

            composable(Screen.Focus.route) {
                FocusScreen(viewModel = focusViewModel)
            }

            composable(Screen.Profile.route) {
                val completedTasks by taskViewModel.completedTaskCount.collectAsState()
                val totalTasks by taskViewModel.totalTaskCount.collectAsState()
                val completionPercent by taskViewModel.completionPercent.collectAsState()
                val weeklyActivity by taskViewModel.weeklyActivity.collectAsState()
                val currentStreak by taskViewModel.currentStreak.collectAsState()
                val bestStreak by taskViewModel.bestStreak.collectAsState()

                ProfileScreen(
                    profileViewModel = profileViewModel,
                    completedTasks = completedTasks,
                    totalTasks = totalTasks,
                    completionPercent = completionPercent,
                    weeklyActivity = weeklyActivity,
                    currentStreak = currentStreak,
                    bestStreak = bestStreak,
                    onSettingsClick = { navController.navigate(Screen.Settings.route) }
                )
            }

            composable(Screen.AddTask.route) {
                AddTaskScreen(
                    viewModel = taskViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.AddHabit.route) {
                AddHabitScreen(
                    viewModel = habitViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Analytics.route) {
                AnalyticsScreen(
                    viewModel = analyticsViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Settings.route) {
                SettingScreen(viewModel = settingsViewModel)
            }
        }
    }
}
