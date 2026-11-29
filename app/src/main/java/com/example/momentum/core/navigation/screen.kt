package com.example.momentum.core.navigation

/** All navigation destinations in Momentum. */
sealed class Screen(val route: String) {
    // Splash / Auth gates
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object Login : Screen("login")
    data object SignUp : Screen("signup")
    data object ForgotPassword : Screen("forgot_password")

    // Main tabs
    data object Main : Screen("main")
    data object Home : Screen("home")
    data object Tasks : Screen("tasks")
    data object Habits : Screen("habits")
    data object Focus : Screen("focus")
    data object Profile : Screen("profile")

    // Feature destinations
    data object AddTask : Screen("add_task")
    data object AddHabit : Screen("add_habit")
    data object Analytics : Screen("analytics")
    data object Settings : Screen("settings")
}
