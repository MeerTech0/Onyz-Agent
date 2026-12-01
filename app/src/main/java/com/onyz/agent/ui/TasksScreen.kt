package com.onyz.agent.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onyz.agent.R
import com.onyz.agent.data.Store
import com.onyz.agent.data.TaskItem
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(padding: PaddingValues) {
    val tasks by Store.tasks.collectAsState()
    var dialog by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var due by remember { mutableStateOf("") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = { FloatingActionButton(onClick = { dialog = true }) { Icon(ImageVector.vectorResource(R.drawable.ic_plus), "Add task") } }
    ) { p2 ->
        Column(Modifier.fillMaxSize().padding(padding).padding(p2)) {
            val done = tasks.count { it.done }
            Text(
                "Tasks",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(20.dp, 16.dp, 20.dp, 2.dp)
            )
            Text(
                "$done of ${tasks.size} completed",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                modifier = Modifier.padding(20.dp, 0.dp, 20.dp, 12.dp)
            )
            if (tasks.isEmpty()) {
                Text(
                    "Koi task nahi — neeche + dabayein ya Agent se bolein:\n\"add task gym at 6pm\"",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(20.dp)
                )
            }
            LazyColumn(contentPadding = PaddingValues(12.dp, 0.dp, 12.dp, 90.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tasks.sortedWith(compareBy({ it.done }, { -it.priority }, { it.createdAt })), key = { it.id }) { t ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(Modifier.fillMaxWidth().padding(6.dp, 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = t.done, onCheckedChange = { Store.toggleTask(t.id) })
                            Column(Modifier.weight(1f)) {
                                Text(
                                    t.title,
                                    fontWeight = FontWeight.SemiBold,
                                    textDecoration = if (t.done) TextDecoration.LineThrough else null
                                )
                                if (t.due.isNotBlank() || t.priority > 1) {
                                    val pTxt = when (t.priority) { 3 -> "High"; 2 -> "Medium"; else -> "" }
                                    Text(
                                        listOf(t.due, pTxt).filter { it.isNotBlank() }.joinToString(" · "),
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(onClick = { Store.deleteTask(t.id) }) {
                                Icon(ImageVector.vectorResource(R.drawable.ic_delete), "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    if (dialog) {
        AlertDialog(
            onDismissRequest = { dialog = false },
            title = { Text("New Task") },
            text = {
                Column {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    Spacer(Modifier.width(8.dp))
                    OutlinedTextField(value = due, onValueChange = { due = it }, label = { Text("Due (optional) — today, 6pm…") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank()) {
                        Store.addTask(TaskItem(UUID.randomUUID().toString().take(8), title.trim(), due = due.trim(), createdAt = System.currentTimeMillis()))
                    }
                    title = ""; due = ""; dialog = false
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { dialog = false }) { Text("Cancel") } }
        )
    }
}
