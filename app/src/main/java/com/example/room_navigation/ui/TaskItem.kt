package com.example.room_navigation.ui


import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.room_navigation.domain.model.Task
import com.example.room_navigation.ui.navigation.Screen


@Composable
fun TaskItem(
    modifier: Modifier,
    navController: NavController,
    task: Task,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onSelect: () -> Unit
) {
    //màu background thay đổi có animation khi isDone thay đổi
    val backgroundColor by animateColorAsState(
        targetValue = if (task.isDone) Color(0xFFE8F5F9) else Color.White,
        animationSpec = tween(durationMillis = 300),
        label = "backgroundColor"
    )

    //màu text thay đổi có animation
    val textColor by animateColorAsState(
        targetValue = if(task.isDone) Color.Gray else Color.Black,
        animationSpec = tween(durationMillis = 300),
        label = "textColor"
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        onClick = {
            onSelect()
            navController.navigate(Screen.Detail.createRoute(task.id))
        }
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = if (task.isDone) "✔ ${task.title}" else task.title,
                color = textColor
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onToggle,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (task.isDone) "Hoàn tác" else "Xong")
                }

                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Xóa")
                }
            }
        }
    }
}