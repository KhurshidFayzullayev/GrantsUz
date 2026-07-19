package com.example.grantsuz.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.*
import androidx.navigation.compose.*
import com.example.grantsuz.ui.components.BottomNavBar
import com.example.grantsuz.ui.screens.auth.LoginScreen
import com.example.grantsuz.ui.screens.auth.RegisterScreen
import com.example.grantsuz.ui.screens.detail.GrantDetailScreen
import com.example.grantsuz.ui.screens.home.HomeScreen
import com.example.grantsuz.ui.screens.profile.ProfileScreen
import com.example.grantsuz.ui.screens.saved.SavedScreen
import com.example.grantsuz.ui.screens.splash.SplashScreen
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

sealed class Screen(val route: String) {
    object Splash   : Screen("splash")
    object Login    : Screen("login")
    object Register : Screen("register")
    object Home     : Screen("home")
    object Detail   : Screen("detail/{grantId}") {
        fun createRoute(id: String) = "detail/$id"
    }
    object Saved   : Screen("saved")
    object Profile : Screen("profile")
}

private val bottomNavRoutes = setOf(
    Screen.Home.route,
    Screen.Saved.route,
    Screen.Profile.route
)

private val enterFromRight = slideInHorizontally(
    initialOffsetX = { it },
    animationSpec = tween(300, easing = EaseOutCubic)
) + fadeIn(tween(300))

private val exitToLeft = slideOutHorizontally(
    targetOffsetX = { -it / 3 },
    animationSpec = tween(300, easing = EaseOutCubic)
) + fadeOut(tween(200))

private val enterFromLeft = slideInHorizontally(
    initialOffsetX = { -it },
    animationSpec = tween(300, easing = EaseOutCubic)
) + fadeIn(tween(300))

private val exitToRight = slideOutHorizontally(
    targetOffsetX = { it },
    animationSpec = tween(300, easing = EaseOutCubic)
) + fadeOut(tween(200))

private val fadeEnter = fadeIn(tween(250))
private val fadeExit  = fadeOut(tween(200))

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route
    val showBottomBar = currentRoute in bottomNavRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(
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
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition  = { enterFromRight },
            exitTransition   = { exitToLeft },
            popEnterTransition  = { enterFromLeft },
            popExitTransition   = { exitToRight }
        ) {
            composable(
                Screen.Splash.route,
                enterTransition = { fadeEnter },
                exitTransition  = { fadeExit }
            ) {
                SplashScreen(
                    onNavigate = {
                        val dest = if (Firebase.auth.currentUser != null)
                            Screen.Home.route else Screen.Login.route
                        navController.navigate(dest) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    onRegisterSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                Screen.Home.route,
                enterTransition  = { fadeEnter },
                exitTransition   = { fadeExit },
                popEnterTransition  = { fadeEnter },
                popExitTransition   = { fadeExit }
            ) {
                HomeScreen(onGrantClick = { id ->
                    navController.navigate(Screen.Detail.createRoute(id))
                })
            }

            composable(
                Screen.Saved.route,
                enterTransition  = { fadeEnter },
                exitTransition   = { fadeExit },
                popEnterTransition  = { fadeEnter },
                popExitTransition   = { fadeExit }
            ) {
                SavedScreen(onGrantClick = { id ->
                    navController.navigate(Screen.Detail.createRoute(id))
                })
            }

            composable(
                Screen.Profile.route,
                enterTransition  = { fadeEnter },
                exitTransition   = { fadeExit },
                popEnterTransition  = { fadeEnter },
                popExitTransition   = { fadeExit }
            ) {
                ProfileScreen(
                    onSignOut = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = Screen.Detail.route,
                arguments = listOf(navArgument("grantId") { type = NavType.StringType })
            ) { backStackEntry ->
                GrantDetailScreen(
                    grantId = backStackEntry.arguments?.getString("grantId") ?: "",
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}