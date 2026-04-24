package com.example.room_navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.room_navigation.ui.navigation.BottomNavBar
import com.example.room_navigation.ui.navigation.Screen
import com.example.room_navigation.ui.screen.AddTaskScreen
import com.example.room_navigation.ui.screen.DetailScreen
import com.example.room_navigation.ui.screen.LoginScreen
import com.example.room_navigation.ui.screen.ProfileScreen
import com.example.room_navigation.ui.screen.ResgiterScreen
import com.example.room_navigation.ui.screen.TodoScreen
import com.example.room_navigation.viewmodel.AuthViewModel
import com.example.room_navigation.viewmodel.TodoViewModel


@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: TodoViewModel = hiltViewModel()
    val authViewModel: AuthViewModel = hiltViewModel()
    val authState by authViewModel.uiState.collectAsState()

    val startDestination = if (authState.isLoggedIn) "todo" else "login"

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in listOf(
        Screen.Todo.route,
        Screen.Add.route,
        Screen.Profile.route
    )

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                BottomNavBar(navController = navController)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding)
        ) {
            composable("login") {
                LoginScreen(navController = navController)
            }

            composable("register"){
                ResgiterScreen(navController = navController)
            }

            composable(Screen.Todo.route) {
                val viewModel: TodoViewModel = hiltViewModel()
                TodoScreen(navController = navController, viewModel = viewModel)
            }

            composable(Screen.Add.route) {
                val viewModel: TodoViewModel = hiltViewModel()
                AddTaskScreen(navController = navController, viewModel = viewModel)
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    onLogout = {
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = Screen.Detail.route,
                arguments = listOf(
                    navArgument("taskId") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                val taskId = backStackEntry.arguments?.getInt("taskId") ?: 0
                val viewModel: TodoViewModel = hiltViewModel()
                DetailScreen(
                    taskId = taskId,
                    navController = navController,
                    viewModel = viewModel
                )
            }
        }
    }
}