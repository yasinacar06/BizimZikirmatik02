package com.example.bizimzikirmatik

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.rememberNavController
import com.example.bizimzikirmatik.domain.repository.AuthRepository
import com.example.bizimzikirmatik.domain.repository.SettingsRepository
import com.example.bizimzikirmatik.ui.navigation.NavGraph
import com.example.bizimzikirmatik.ui.navigation.Screen
import com.example.bizimzikirmatik.ui.theme.BizimZikirmatikTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var authRepository: AuthRepository

    @Inject
    lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkModePref by settingsRepository.isDarkMode.collectAsState(initial = true)
            
            BizimZikirmatikTheme(darkTheme = isDarkModePref) {
                val navController = rememberNavController()
                // Uygulama artık Splash ekranı ile başlar.
                val startDestination = Screen.Splash.route
                
                NavGraph(
                    navController = navController,
                    startDestination = startDestination
                )
            }
        }
    }
}
