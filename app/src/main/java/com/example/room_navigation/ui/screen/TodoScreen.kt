package com.example.room_navigation.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.room.Delete
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.room_navigation.data.worker.CleanDoneTaskWorker
import com.example.room_navigation.domain.model.Task
import com.example.room_navigation.model.FilteredType
import com.example.room_navigation.model.TodoEvent
import com.example.room_navigation.ui.TaskItem
import com.example.room_navigation.viewmodel.AuthViewModel
import com.example.room_navigation.viewmodel.TodoViewModel
import com.google.android.gms.auth.api.Auth

@Composable
fun TodoScreen(
    navController: NavController,
    viewModel: TodoViewModel = hiltViewModel()
) {
    val filteredTasks by viewModel.filteredTasks.collectAsState()
    val filter by viewModel.filter.collectAsState()
    val totalCount by viewModel.totalCount.collectAsState()
    val doneCount by viewModel.doneCount.collectAsState()
    val todoCount by viewModel.todoCount.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val globalError by viewModel.globalError.collectAsState()
    val context = LocalContext.current
    val authViewModel: AuthViewModel = hiltViewModel()

    val snackbarHostState = remember { SnackbarHostState() }

    val scale by animateFloatAsState(
        targetValue = if (filter == FilteredType.ALL) 1.1f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "filterScale"
    )

    LaunchedEffect(globalError) {
        if (globalError.isNotEmpty()) {
            snackbarHostState.showSnackbar(globalError)
            viewModel.clearGlobalError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Todo App")

            Spacer(modifier = Modifier.height(8.dp))
            Text("Tổng số task: $totalCount")
            Text("Đã hoàn thành: $doneCount")
            Text("Chưa hoàn thành: $todoCount")

            Spacer(modifier = Modifier.height(16.dp))

            AnimatedVisibility(
                visible = isLoading,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            AnimatedVisibility(
                visible = globalError.isNotEmpty(),
                enter = slideInVertically() + fadeIn(),
                exit = slideOutVertically() + fadeOut()
            ) {
                Text(globalError, color = Color.Red)
            }

//            Button(
//                onClick = { navController.navigate("add") },
//                modifier = Modifier.fillMaxWidth()
//            ) {
//                Text("Add")
//            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { viewModel.onEvent(TodoEvent.OnFetchFromApi) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Tải về từ API")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick ={
                    val workRequest = OneTimeWorkRequestBuilder<CleanDoneTaskWorker>().build()
                    WorkManager.getInstance(context).enqueue(workRequest)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Xoá đã xong(Worker)")
            }
            Spacer(modifier = Modifier.height(8.dp))

//            Button(
//                onClick = {
//                    viewModel.onEvent(TodoEvent.OnLogout)
//                },
//                modifier = Modifier.fillMaxWidth()
//            ) {
//                Text("Logout")
//            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.onEvent(TodoEvent.OnClearAllTask) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Xóa tất cả")
                }
                Button(
                    onClick = { viewModel.onEvent(TodoEvent.OnDeleteDoneTask) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Xóa đã xong")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.onEvent(TodoEvent.OnFilteredChange(FilteredType.ALL)) },
                    modifier = Modifier.weight(1f).scale(scale),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (filter == FilteredType.ALL) Color.Gray else Color.Green,
                        contentColor = Color.Black
                    )
                ) { Text("ALL") }

                Button(
                    onClick = { viewModel.onEvent(TodoEvent.OnFilteredChange(FilteredType.DONE)) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (filter == FilteredType.DONE) Color.Gray else Color.Green,
                        contentColor = Color.Black
                    )
                ) { Text("DONE") }

                Button(
                    onClick = { viewModel.onEvent(TodoEvent.OnFilteredChange(FilteredType.TODO)) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (filter == FilteredType.TODO) Color.Gray else Color.Green,
                        contentColor = Color.Black
                    )
                ) { Text("TODO") }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredTasks.isEmpty()) {
                Text("Không có task nào")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredTasks, key = { it.id }) { task ->
                        SwipeToDeleteTaskItem(
                            task = task,
                            onDelete = {viewModel.onEvent(TodoEvent.OnDeleteTask(task))}
                        ) {
                            TaskItem(
                                modifier = Modifier.animateItem(
                                    fadeInSpec = tween(300),
                                    fadeOutSpec = tween(300),
                                    placementSpec = tween(300)
                                ) ,
                                navController = navController,
                                task = task,
                                onToggle = { viewModel.onEvent(TodoEvent.OnToggleTask(task)) },
                                onDelete = { viewModel.onEvent(TodoEvent.OnDeleteTask(task)) },
                                onSelect = { viewModel.onEvent(TodoEvent.OnSelectedTask(task)) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SwipeToDeleteTaskItem(
    task: Task,
    onDelete: () -> Unit,
    content: @Composable () -> Unit
){
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = {value ->
            if(value == SwipeToDismissBoxValue.EndToStart){
                onDelete()
                true
            }else false
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            //background đổ khi vuốt
            val color by animateColorAsState(
                targetValue = when(dismissState.targetValue){
                    SwipeToDismissBoxValue.EndToStart -> Color.Red
                    else -> Color.Transparent
                },
                label = "swipeBackground"
            )
            Box(
                modifier = Modifier.fillMaxSize().background(color).padding(end = 16.dp),
                contentAlignment = Alignment.CenterEnd
            ){
                if(dismissState.targetValue == SwipeToDismissBoxValue.EndToStart){
                    Text("Xoá", color = Color.White)
                }
            }
        }
    ) {
        content()
    }
}