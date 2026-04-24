package com.example.room_navigation.ui.navigation

sealed class Screen(val route: String){
    object Todo: Screen("todo")
    object Add : Screen("add")
    object Profile: Screen("profile")
    object Detail: Screen("detail/{taskId}"){
        fun createRoute(taskId: Int) = "detail/$taskId"
    }


}