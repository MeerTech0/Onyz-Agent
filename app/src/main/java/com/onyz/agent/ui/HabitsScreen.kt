package com.onyz.agent.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onyz.agent.R
import com.onyz.agent.data.HabitItem
import com.onyz.agent.data.Store
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(padding: PaddingValues) {
    val habits by Store.habits.collectAsState()
    var dialog by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = { FloatingActionButton(onClick = { dialog = true }) { Icon(ImageVector.vectorResource(R.drawable.ic_plus), "Add habit") } }
    ) { p2 ->
        Column(Modifier.fillMaxSize().padding(padding).padding(p2)) {
            Text("Habits", fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(20.dp, 16.dp, 20.dp, 2.dp))
            Text(
                "Roz check-in karein — streak banta jayega 🔥",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                modifier = Modifier.padding(20.dp, 0.dp, 20.dp, 12.dp)
            )
            if (habits.isEmpty()) {
                Text(
                    "Koi habit nahi — neeche + dabayein ya Agent se bolein:\n\"add habit workout\"",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(20.dp)
                )
            }
            LazyColumn(contentPadding = PaddingValues(12.dp, 0.dp, 12.dp, 90.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(habits, key = { it.id }) { h ->
                    val done = Store.today() in h.logs
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(Modifier.fillMaxWidth().padding(16.dp, 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(h.name, fontWeight = FontWeight.SemiBold)
                                Text("🔥 ${Store.streak(h)} day streak", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (done) {
                                Text("✅ Today", color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.SemiBold)
                            } else {
                                Button(onClick = { Store.logHabit(h.name) }) { Text("Check-in") }
                            }
                            IconButton(onClick = { Store.deleteHabit(h.id) }) {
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
            title = { Text("New Habit") },
            text = { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Habit name (e.g. workout)") }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) Store.addHabit(HabitItem(UUID.randomUUID().toString().take(8), name.trim()))
                    name = ""; dialog = false
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { dialog = false }) { Text("Cancel") } }
        )
    }
}
