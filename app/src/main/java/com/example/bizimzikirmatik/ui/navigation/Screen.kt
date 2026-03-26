package com.example.bizimzikirmatik.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Auth : Screen("auth")
    object Home : Screen("home")
    object Social : Screen("social")
    object Feed : Screen("feed")
    object Counter : Screen("counter/{zikirId}") {
        fun createRoute(zikirId: Int) = "counter/$zikirId"
    }
    object Profile : Screen("profile/{userId}") {
        fun createRoute(userId: String) = "profile/$userId"
    }
    object UserDetail : Screen("user_detail/{userId}") {
        fun createRoute(userId: String) = "user_detail/$userId"
    }
    object Settings : Screen("settings")
    object Quran : Screen("quran")
    object Reports : Screen("reports")
}
