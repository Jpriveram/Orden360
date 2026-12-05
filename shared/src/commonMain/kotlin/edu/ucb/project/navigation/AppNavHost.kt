package edu.ucb.project.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import edu.ucb.project.auth.presentation.OrdenBackground
import edu.ucb.project.auth.presentation.OrdenNavy
import edu.ucb.project.exchangerate.presentation.screen.AddExchangeRateScreen
import edu.ucb.project.exchangerate.presentation.screen.ExchangeRateScreen
import edu.ucb.project.login.presentation.screen.LoginDestination
import edu.ucb.project.register.presentation.screen.RegisterDestination
import edu.ucb.project.user_search.presentation.screen.UserSearchScreen
import edu.ucb.project.welcome.presentation.WelcomeScreen
import kotlinx.coroutines.delay

@Composable
fun AppNavHost(
    startDestination: NavRoute = NavRoute.ExchangeRateList,
    onWelcomeChanged: (Boolean) -> Unit = {},
) {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val showingWelcome = entry?.destination?.hasRoute<NavRoute.Welcome>()
        ?: (startDestination == NavRoute.Welcome)
    SideEffect { onWelcomeChanged(showingWelcome) }

    NavHost(navController = navController, startDestination = startDestination) {
        composable<NavRoute.Welcome> {
            AuthDestination(welcome = true) { WelcomeScreen() }
            LaunchedEffect(Unit) {
                delay(1_500)
                navController.navigate(NavRoute.LogIn) {
                    popUpTo<NavRoute.Welcome> { inclusive = true }
                    launchSingleTop = true
                }
            }
        }

        composable<NavRoute.LogIn> {
            AuthDestination {
                LoginDestination(
                    onRegister = {
                        navController.navigate(NavRoute.Register) { launchSingleTop = true }
                    },
                    onAuthenticated = {
                        navController.navigate(NavRoute.UserSearch) {
                            popUpTo<NavRoute.LogIn> { inclusive = true }
                        }
                    },
                )
            }
        }

        composable<NavRoute.Register> {
            AuthDestination {
                RegisterDestination(onBack = { navController.popBackStack() })
            }
        }

        composable<NavRoute.UserSearch> {
            UserSearchScreen()
        }

        composable<NavRoute.ExchangeRateList> {
            ExchangeRateScreen(navController)
        }

        composable<NavRoute.ExchangeRateAdd> {
            AddExchangeRateScreen(navController)
        }
    }
}

@Composable
private fun AuthDestination(welcome: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = lightColorScheme()) {
        Box(
            Modifier.fillMaxSize()
                .background(if (welcome) OrdenNavy else OrdenBackground)
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) { content() }
    }
}
