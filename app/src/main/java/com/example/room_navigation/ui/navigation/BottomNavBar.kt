package com.example.room_navigation.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun BottomNavBar(navController: NavController){
    val items = listOf(
        Triple(Screen.Todo.route,"Trang chủ", Icons.Default.Home),
        Triple(Screen.Add.route,"Thêm",Icons.Default.Add),
        Triple(Screen.Profile.route,"Profile",Icons.Default.Person)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar{
        items.forEach {(route,label,icon) ->
            NavigationBarItem(
                selected = currentRoute == route,
                onClick = {
                    navController.navigate(route){
                        popUpTo(Screen.Todo.route){saveState = true}
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {Icon(icon, contentDescription = label)},
                label = {Text(label)}
            )
        }
    }
}