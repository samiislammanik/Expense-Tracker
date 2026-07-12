package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.ExpenseViewModel
import com.example.ui.screens.AddEditTransactionScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatisticsScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val expenseViewModel: ExpenseViewModel = viewModel()

            // Connect Dark Theme Settings to Theme Configuration
            val systemDark = isSystemInDarkTheme()
            val finalDarkTheme = when (expenseViewModel.isDarkThemeOverride) {
                true -> true
                false -> false
                null -> systemDark
            }

            MyApplicationTheme(darkTheme = finalDarkTheme) {
                PocketFlowNavigation(viewModel = expenseViewModel)
            }
        }
    }
}

@Composable
fun PocketFlowNavigation(viewModel: ExpenseViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "dashboard",
        modifier = Modifier.fillMaxSize()
    ) {
        composable("dashboard") {
            DashboardScreen(
                viewModel = viewModel,
                onNavigateToAddTransaction = { id ->
                    if (id != null) {
                        navController.navigate("add_transaction?id=$id")
                    } else {
                        navController.navigate("add_transaction")
                    }
                },
                onNavigateToStats = {
                    navController.navigate("statistics")
                },
                onNavigateToSettings = {
                    navController.navigate("settings")
                }
            )
        }

        composable(
            route = "add_transaction?id={id}",
            arguments = listOf(
                navArgument("id") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val idStr = backStackEntry.arguments?.getString("id")
            val id = idStr?.toIntOrNull()

            AddEditTransactionScreen(
                viewModel = viewModel,
                transactionId = id,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("statistics") {
            StatisticsScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("settings") {
            SettingsScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
