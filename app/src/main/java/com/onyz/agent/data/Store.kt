package com.onyz.agent.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.json.Json
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

/** Local-first state: tasks, habits and chat live on the device in one JSON file. */
object Store {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private var file: File? = null

    val tasks = MutableStateFlow<List<TaskItem>>(emptyList())
    val habits = MutableStateFlow<List<HabitItem>>(emptyList())
    val chat = MutableStateFlow<List<ChatMsg>>(emptyList())
    val userName = MutableStateFlow("")

    fun init(ctx: Context) {
        if (file != null) return
        val f = File(ctx.filesDir, "onyz_agent_state.json")
        file = f
        runCatching {
            val s = json.decodeFromString(PersistedState.serializer(), f.readText())
            tasks.value = s.tasks; habits.value = s.habits; chat.value = s.chat; userName.value = s.userName
        }
        if (chat.value.isEmpty()) {
            chat.value = listOf(
                ChatMsg(
                    id = "welcome", role = "agent", at = System.currentTimeMillis(),
                    text = "Assalam-o-Alaikum! 👋 Main **Onyz Agent** hoon — aapka smart AI assistant.\n\n" +
                        "📝 Tasks manage karoonga, 🔁 Habits build karaonga, aur 🧠 aapka din plan karoonga.\n\n" +
                        "Bas likhein — jaise: \"add task gym at 6pm\" ya \"aaj ka plan banao\"."
                )
            )
        }
    }

    private fun save() {
        val f = file ?: return
        runCatching {
            f.writeText(
                json.encodeToString(
                    PersistedState.serializer(),
                    PersistedState(tasks.value, habits.value, chat.value, userName.value)
                )
            )
        }
    }

    fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun addTask(t: TaskItem) { tasks.value = tasks.value + t; save() }
    fun toggleTask(id: String) {
        tasks.value = tasks.value.map { if (it.id == id) it.copy(done = !it.done) else it }; save()
    }
    fun deleteTask(id: String) { tasks.value = tasks.value.filterNot { it.id == id }; save() }

    fun addHabit(h: HabitItem) { habits.value = habits.value + h; save() }
    fun logHabit(name: String) {
        var hit = false
        habits.value = habits.value.map { h ->
            if (h.name.equals(name, true) && today() !in h.logs) { hit = true; h.copy(logs = h.logs + today()) } else h
        }
        if (hit) save()
    }
    fun deleteHabit(id: String) { habits.value = habits.value.filterNot { it.id == id }; save() }

    fun addChat(m: ChatMsg) { chat.value = chat.value + m; save() }
    fun setName(n: String) { userName.value = n; save() }

    /** Applies the actions the brain decided on. */
    fun applyActions(actions: List<AgentAction>) {
        for (a in actions) when (a.type) {
            "add_task" -> if (a.title.isNotBlank()) addTask(
                TaskItem(UUID.randomUUID().toString().take(8), a.title.trim(), due = a.due, priority = a.priority.coerceIn(1, 3), createdAt = System.currentTimeMillis())
            )
            "complete_task" -> tasks.value.firstOrNull { it.id == a.id || it.title.equals(a.title, true) }
                ?.let { if (!it.done) toggleTask(it.id) }
            "delete_task" -> tasks.value.firstOrNull { it.id == a.id || it.title.equals(a.title, true) }
                ?.let { deleteTask(it.id) }
            "add_habit" -> if (a.name.isNotBlank()) addHabit(HabitItem(UUID.randomUUID().toString().take(8), a.name.trim()))
            "log_habit" -> logHabit(a.name)
        }
    }

    /** Consecutive days ending today. */
    fun streak(h: HabitItem): Int {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        var s = 0
        val cal = Calendar.getInstance()
        repeat(365) {
            val d = fmt.format(cal.time)
            if (d in h.logs) { s++; cal.add(Calendar.DAY_OF_YEAR, -1) }
            else if (s == 0 && d == today()) cal.add(Calendar.DAY_OF_YEAR, -1)
            else return s
        }
        return s
    }
}
