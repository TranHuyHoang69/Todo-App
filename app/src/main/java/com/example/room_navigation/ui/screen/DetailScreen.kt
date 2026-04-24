package com.example.room_navigation.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.room_navigation.viewmodel.TodoViewModel
@Composable
fun DetailScreen(
    taskId: Int,
    navController: NavController,
    viewModel: TodoViewModel = hiltViewModel()
) {

    val task by viewModel.detailTask.collectAsState()

    LaunchedEffect(taskId) {
        viewModel.loadTaskById(taskId)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text("Screen Detail")
        Spacer(modifier = Modifier.height(20.dp))
        Text("Tiêu đề: ${task?.title ?: "Không có dữ liệu"}")
        Spacer(modifier = Modifier.height(20.dp))
        Text("Trạng thái: ${if (task?.isDone == true) "Hoàn thành" else "Chưa hoàn thành"}")
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back")
        }
    }
}