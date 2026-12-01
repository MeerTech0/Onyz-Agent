package com.onyz.agent.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.onyz.agent.R

private data class Tab(val label: String, val iconRes: Int)

private val tabs = listOf(
    Tab("Agent", R.drawable.ic_tab_chat),
    Tab("Tasks", R.drawable.ic_tab_tasks),
    Tab("Habits", R.drawable.ic_tab_habits),
    Tab("Profile", R.drawable.ic_tab_profile),
)

@Composable
fun App() {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { i, t ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = { tab = i },
                        icon = { Icon(ImageVector.vectorResource(t.iconRes), contentDescription = t.label) },
                        label = { Text(t.label) },
                    )
                }
            }
        }
    ) { p ->
        when (tab) {
            0 -> ChatScreen(p)
            1 -> TasksScreen(p)
            2 -> HabitsScreen(p)
            else -> ProfileScreen(p)
        }
    }
}
