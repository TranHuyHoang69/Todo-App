package com.example.room_navigation.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.room_navigation.model.TodoEvent
import com.example.room_navigation.viewmodel.AuthViewModel
import com.example.room_navigation.viewmodel.TodoViewModel

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
    todoViewModel: TodoViewModel = hiltViewModel()
){
    val authState by authViewModel.uiState.collectAsState()
    val totalCount by todoViewModel.totalCount.collectAsState()
    val doneCount by todoViewModel.doneCount.collectAsState()
    val todoCount by todoViewModel.todoCount.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Profile",fontSize = 24.sp)

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Email: ${authState.user?.email ?: "Chưa đăng nhập"}")
                Spacer(modifier = Modifier.height(4.dp))
                Text("Tên: ${authState.user?.displayName ?: "Không có"}")
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text("Thống kê", fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Tổng task: $totalCount")
                Text("Task đã xong: $doneCount")
                Text("Task chưa hoàn thành: $todoCount")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                todoViewModel.onEvent(TodoEvent.OnLogout)
                onLogout()
            }
        ) {
            Text("Đăng xuất")
        }


    }
}