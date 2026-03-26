package com.example.bizimzikirmatik.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.bizimzikirmatik.ui.screens.auth.AuthScreen
import com.example.bizimzikirmatik.ui.screens.feed.FeedScreen
import com.example.bizimzikirmatik.ui.screens.counter.CounterScreen
import com.example.bizimzikirmatik.ui.screens.profile.ProfileScreen
import com.example.bizimzikirmatik.ui.screens.settings.SettingsScreen
import com.example.bizimzikirmatik.ui.screens.splash.SplashScreen
import com.example.bizimzikirmatik.ui.screens.quran.QuranScreen
import com.example.bizimzikirmatik.ui.screens.reports.ReportsScreen
import com.example.bizimzikirmatik.ui.screens.social.SocialScreen
import com.example.bizimzikirmatik.ui.screens.social.UserDetailScreen
import com.example.bizimzikirmatik.ui.screens.home.HomeScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(onNextScreen = {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToZikirler = { navController.navigate(Screen.Feed.route) },
                onNavigateToQuran = { navController.navigate(Screen.Quran.route) },
                onNavigateToReports = { navController.navigate(Screen.Reports.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToSocial = { navController.navigate(Screen.Social.route) },
                onNavigateToAuth = { navController.navigate(Screen.Auth.route) }
            )
        }
        composable(Screen.Auth.route) {
            AuthScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.Social.route) {
            SocialScreen(
                onNavigateToUserDetail = { userId: String ->
                    navController.navigate(Screen.UserDetail.createRoute(userId))
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                onNavigateToZikirler = {
                    navController.navigate(Screen.Feed.route) {
                        popUpTo(Screen.Feed.route) { inclusive = true }
                    }
                },
                onNavigateToQuran = {
                    navController.navigate(Screen.Quran.route)
                },
                onNavigateToReports = {
                    navController.navigate(Screen.Reports.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onNavigateToSocial = { }
            )
        }
        composable(
            route = Screen.UserDetail.route,
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            UserDetailScreen(
                userId = userId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.Feed.route) {
            FeedScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                onNavigateToProfile = { userId ->
                    navController.navigate(Screen.Profile.createRoute(userId))
                },
                onNavigateToCounter = { zikirId ->
                    navController.navigate(Screen.Counter.createRoute(zikirId))
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onNavigateToQuran = {
                    navController.navigate(Screen.Quran.route)
                },
                onNavigateToReports = {
                    navController.navigate(Screen.Reports.route)
                },
                onNavigateToSocial = {
                    navController.navigate(Screen.Social.route)
                }
            )
        }
        composable(
            route = Screen.Counter.route,
            arguments = listOf(navArgument("zikirId") { type = NavType.IntType })
        ) { backStackEntry ->
            val zikirId = backStackEntry.arguments?.getInt("zikirId") ?: 0
            CounterScreen(
                zikirId = zikirId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable(
            route = Screen.Profile.route,
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            ProfileScreen(
                userId = userId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                onNavigateToQuran = {
                    navController.navigate(Screen.Quran.route)
                },
                onNavigateToReports = {
                    navController.navigate(Screen.Reports.route)
                },
                onNavigateToZikirler = {
                    navController.navigate(Screen.Feed.route)
                },
                onNavigateToSocial = {
                    navController.navigate(Screen.Social.route)
                },
                onLogout = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0)
                    }
                }
            )
        }
        composable(Screen.Quran.route) {
            QuranScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                onNavigateToZikirler = {
                    navController.navigate(Screen.Feed.route)
                },
                onNavigateToReports = {
                    navController.navigate(Screen.Reports.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onNavigateToSocial = {
                    navController.navigate(Screen.Social.route)
                }
            )
        }
        composable(Screen.Reports.route) {
            ReportsScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                onNavigateToZikirler = {
                    navController.navigate(Screen.Feed.route)
                },
                onNavigateToQuran = {
                    navController.navigate(Screen.Quran.route)
                },
                onNavigateToReports = { },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onNavigateToSocial = {
                    navController.navigate(Screen.Social.route)
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
