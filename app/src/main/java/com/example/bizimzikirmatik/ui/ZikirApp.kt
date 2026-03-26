package com.example.bizimzikirmatik.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun ZikirApp(viewModel: ZikirViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToDetail = { zikirId ->
                    navController.navigate("detail/$zikirId")
                }
            )
        }
        composable(
            route = "detail/{zikirId}",
            arguments = listOf(navArgument("zikirId") { type = NavType.IntType })
        ) { backStackEntry ->
            val zikirId = backStackEntry.arguments?.getInt("zikirId") ?: 0
            DetailScreen(
                zikirId = zikirId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
