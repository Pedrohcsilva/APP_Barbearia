package com.barbearia.pedro.presentation.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Home : Screen("home")
    data object Agenda : Screen("agenda")
    data object Services : Screen("services")
    data object Clients : Screen("clients")
    data object Appointment : Screen("appointment")
    data object Profile : Screen("profile")
    data object EditProfile : Screen("edit_profile")
    data object Notifications : Screen("notifications")
}
