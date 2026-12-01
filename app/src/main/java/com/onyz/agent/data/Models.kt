package com.onyz.agent.data

import kotlinx.serialization.Serializable

@Serializable
data class TaskItem(
    val id: String,
    val title: String,
    val notes: String = "",
    val due: String = "",
    val priority: Int = 1,
    val done: Boolean = false,
    val createdAt: Long = 0L,
)

@Serializable
data class HabitItem(
    val id: String,
    val name: String,
    val goal: String = "daily",
    val logs: List<String> = emptyList(),
)

@Serializable
data class AgentAction(
    val type: String = "",
    val title: String = "",
    val name: String = "",
    val due: String = "",
    val priority: Int = 1,
    val id: String = "",
)

@Serializable
data class ChatMsg(
    val id: String,
    val role: String,
    val text: String,
    val at: Long = 0L,
    val actions: List<AgentAction> = emptyList(),
)

@Serializable
data class BrainReply(
    val reply: String = "",
    val actions: List<AgentAction> = emptyList(),
)

@Serializable
data class PersistedState(
    val tasks: List<TaskItem> = emptyList(),
    val habits: List<HabitItem> = emptyList(),
    val chat: List<ChatMsg> = emptyList(),
    val userName: String = "",
)
