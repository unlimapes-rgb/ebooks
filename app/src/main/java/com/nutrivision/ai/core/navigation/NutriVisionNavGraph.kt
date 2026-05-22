package com.nutrivision.ai.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nutrivision.ai.presentation.chat.ChatScreen
import com.nutrivision.ai.presentation.history.HistoryScreen
import com.nutrivision.ai.presentation.home.HomeScreen
import com.nutrivision.ai.presentation.profile.ProfileScreen
import com.nutrivision.ai.presentation.recipes.RecipesScreen
import com.nutrivision.ai.presentation.results.ResultsScreen
import com.nutrivision.ai.presentation.scanner.ScannerScreen
import com.nutrivision.ai.presentation.splash.SplashScreen

/**
 * Top-level navigation graph. The bottom bar is shown only on top-level
 * destinations; transient screens like [Routes.SCANNER] and [Routes.RESULTS]
 * take the full screen.
 */
@Composable
fun NutriVisionNavGraph(navController: NavHostController = rememberNavController()) {
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val showBottomBar = currentRoute in Routes.topLevel

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                AppBottomBar(currentRoute = currentRoute, onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Routes.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                })
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            NavHost(
                navController = navController,
                startDestination = Routes.SPLASH
            ) {
                composable(Routes.SPLASH) {
                    SplashScreen(onFinished = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    })
                }
                composable(Routes.HOME) {
                    HomeScreen(
                        onScanClick = { navController.navigate(Routes.SCANNER) },
                        onHistoryClick = { navController.navigate(Routes.HISTORY) },
                        onRecipesClick = { navController.navigate(Routes.RECIPES) },
                        onChatClick = { navController.navigate(Routes.CHAT) }
                    )
                }
                composable(Routes.SCANNER) {
                    ScannerScreen(
                        onResults = { navController.navigate(Routes.RESULTS) },
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Routes.RESULTS) {
                    ResultsScreen(
                        onGenerateRecipes = { navController.navigate(Routes.RECIPES) },
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Routes.RECIPES) {
                    RecipesScreen(onBack = { navController.popBackStack() })
                }
                composable(Routes.HISTORY) {
                    HistoryScreen()
                }
                composable(Routes.PROFILE) {
                    ProfileScreen()
                }
                composable(Routes.CHAT) {
                    ChatScreen()
                }
            }
        }
    }
}

private data class BottomItem(val route: String, val label: String, val icon: ImageVector)

@Composable
private fun AppBottomBar(currentRoute: String?, onNavigate: (String) -> Unit) {
    val items = listOf(
        BottomItem(Routes.HOME, "Home", Icons.Outlined.Home),
        BottomItem(Routes.HISTORY, "History", Icons.Outlined.History),
        BottomItem(Routes.RECIPES, "Recipes", Icons.Outlined.MenuBook),
        BottomItem(Routes.CHAT, "Coach", Icons.Outlined.AutoAwesome),
        BottomItem(Routes.PROFILE, "Profile", Icons.Outlined.Person),
    )
    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = { onNavigate(item.route) },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) }
            )
        }
    }
}
