package com.onyz.agent.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onyz.agent.R
import com.onyz.agent.data.Brain
import com.onyz.agent.data.ChatMsg
import com.onyz.agent.data.Store
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun ChatScreen(padding: PaddingValues) {
    val chat by Store.chat.collectAsState()
    val listState = rememberLazyListState()
    var input by remember { mutableStateOf("") }
    var thinking by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun send() {
        val text = input.trim()
        if (text.isEmpty() || thinking) return
        input = ""
        Store.addChat(ChatMsg(UUID.randomUUID().toString().take(8), "user", text, System.currentTimeMillis()))
        thinking = true
        scope.launch {
            val reply = Brain.ask(text)
            Store.applyActions(reply.actions)
            Store.addChat(
                ChatMsg(UUID.randomUUID().toString().take(8), "agent", reply.reply, System.currentTimeMillis(), reply.actions)
            )
            thinking = false
        }
    }

    Column(Modifier.fillMaxSize().padding(padding).imePadding()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(chat, key = { it.id }) { m ->
                val isUser = m.role == "user"
                Box(Modifier.fillMaxWidth(), contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart) {
                    Surface(
                        color = if (isUser) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.widthIn(max = 320.dp)
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(m.text, fontSize = 15.sp, lineHeight = 21.sp, color = MaterialTheme.colorScheme.onSurface)
                            if (m.actions.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                m.actions.forEach { a ->
                                    val label = when (a.type) {
                                        "add_task" -> "📝 Task: ${a.title}"
                                        "complete_task" -> "✅ Done: ${a.title}"
                                        "delete_task" -> "🗑️ Deleted: ${a.title}"
                                        "add_habit" -> "🔁 Habit: ${a.name}"
                                        "log_habit" -> "✓ Habit logged: ${a.name}"
                                        else -> a.type
                                    }
                                    Text(
                                        label,
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (thinking) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(6.dp)) {
                        CircularProgressIndicator(Modifier.height(18.dp).widthIn(min = 18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.height(0.dp))
                        Text("  Soch raha hoon…", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                    }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Message karein… (e.g. add task gym)") },
                shape = RoundedCornerShape(16.dp),
                maxLines = 4
            )
            Spacer(Modifier.height(0.dp))
            IconButton(onClick = ::send, enabled = !thinking) {
                Box(
                    Modifier.clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(10.dp)
                ) {
                    Icon(ImageVector.vectorResource(R.drawable.ic_send), contentDescription = "Send", tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    }
}
