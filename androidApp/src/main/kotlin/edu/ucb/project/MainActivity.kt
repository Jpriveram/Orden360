package edu.ucb.project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import edu.ucb.project.navigation.AppNavHost
import edu.ucb.project.navigation.NavRoute

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppNavHost(startDestination = NavRoute.Welcome) { showingWelcome ->
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !showingWelcome
                    isAppearanceLightNavigationBars = !showingWelcome
                }
            }
        }
    }
}
