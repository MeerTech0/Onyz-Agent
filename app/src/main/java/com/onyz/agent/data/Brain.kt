package com.onyz.agent.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

/**
 * The bridge to the Onyz Agent brain (Supabase Edge Function).
 * The cloud brain is an LLM with a tool-calling system prompt (designed by Onyz Team);
 * when it is unreachable, [localFallback] still handles basic task/habit commands
 * so the assistant never goes completely silent.
 */
object Brain {

    const val FUNCTION_URL = "https://euqcvplrlbzgvwwzlgqf.supabase.co/functions/v1/onyz-agent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()
    private val json = Json { ignoreUnknownKeys = true }

    @Serializable
    private data class Req(
        val message: String,
        val userName: String = "",
        val tasks: List<TaskItem> = emptyList(),
        val habits: List<HabitItem> = emptyList(),
        val history: List<ChatMsg> = emptyList(),
    )

    suspend fun ask(message: String): BrainReply = withContext(Dispatchers.IO) {
        try {
            val body = json.encodeToString(
                Req.serializer(),
                Req(message, Store.userName.value, Store.tasks.value, Store.habits.value, Store.chat.value.takeLast(10))
            )
            val req = Request.Builder()
                .url(FUNCTION_URL)
                .addHeader("Content-Type", "application/json")
                .post(body.toRequestBody("application/json".toMediaType()))
                .build()
            client.newCall(req).execute().use { r ->
                val t = r.body?.string().orEmpty()
                if (r.isSuccessful && t.isNotBlank()) {
                    json.decodeFromString(BrainReply.serializer(), t)
                } else localFallback(message)
            }
        } catch (e: Exception) {
            localFallback(message)
        }
    }

    /** Rule-based pocket brain — works offline and before the LLM key is configured. */
    fun localFallback(message: String): BrainReply {
        val m = message.trim()
        val lower = m.lowercase()

        fun after(vararg prefixes: String): String {
            var t = m
            for (p in prefixes) {
                val i = lower.indexOf(p)
                if (i >= 0) { t = m.substring(i + p.length).trim(' ', ':', ',', '.', '-'); break }
            }
            return t.trim()
        }

        return when {
            lower.startsWith("add task") || lower.startsWith("add a task") || lower.startsWith("task add") || lower.startsWith("new task") -> {
                val title = after("add a task", "add task", "task add", "new task")
                if (title.isBlank()) BrainReply("Task ka title bata dein — jaise: \"add task gym at 6pm\".")
                else BrainReply("✅ Task add kar di: **$title**", listOf(AgentAction(type = "add_task", title = title)))
            }
            lower.startsWith("add habit") || lower.startsWith("habit add") || lower.startsWith("new habit") -> {
                val name = after("add habit", "habit add", "new habit")
                if (name.isBlank()) BrainReply("Habit ka naam bata dein — jaise: \"add habit workout\".")
                else BrainReply("🔁 Habit bana di: **$name** — roz check-in karna!", listOf(AgentAction(type = "add_habit", name = name)))
            }
            lower.startsWith("done") || lower.startsWith("complete") || lower.startsWith("mark done") -> {
                val title = after("mark done", "complete", "done")
                val t = Store.tasks.value.firstOrNull { !it.done && it.title.contains(title, true) }
                if (t != null) BrainReply("✅ Ho gaya: **${t.title}**", listOf(AgentAction(type = "complete_task", title = t.title)))
                else BrainReply("Woh task nahi mili — Tasks tab mein check karein ya poora naam likhein.")
            }
            lower.startsWith("delete task") || lower.startsWith("remove task") -> {
                val title = after("delete task", "remove task")
                val t = Store.tasks.value.firstOrNull { it.title.contains(title, true) }
                if (t != null) BrainReply("🗑️ Delete kar di: **${t.title}**", listOf(AgentAction(type = "delete_task", title = t.title)))
                else BrainReply("Woh task nahi mili.")
            }
            "plan" in lower || "aaj ka plan" in lower || "schedule" in lower -> {
                val open = Store.tasks.value.filter { !it.done }
                val hs = Store.habits.value
                buildString {
                    appendLine("📋 **Aaj ka plan:**")
                    if (open.isEmpty()) appendLine("• Koi pending task nahi — naye add karein!")
                    else open.take(6).forEach { appendLine("• ${it.title}" + if (it.due.isNotBlank()) " (${it.due})" else "") }
                    if (hs.isNotEmpty()) {
                        appendLine()
                        appendLine("🔁 Habits:")
                        hs.forEach { h -> val done = Store.today() in h.logs; appendLine("• ${h.name} — " + if (done) "✅ done" else "abhi baqi") }
                    }
                }.trim().let { BrainReply(it) }
            }
            lower.contains("who are you") || lower.contains("tum kaun") || lower.contains("kaun ho") ->
                BrainReply("Main **Onyz Agent** hoon 🤖 — Onyz Team ka smart AI assistant. Tasks, habits aur aapka daily kaam automate karta hoon. Bolein, kya help karun?")
            else -> BrainReply(
                "Main abhi **offline brain** par chal raha hoon (cloud brain jald connect hoga). Tab tak yeh commands kaam karti hain:\n\n" +
                    "• \"add task gym at 6pm\"\n• \"add habit workout\"\n• \"done gym\"\n• \"aaj ka plan banao\""
            )
        }
    }
}
