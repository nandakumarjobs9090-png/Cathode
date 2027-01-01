// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope.data

import app.tellyscope.adb.RemoteKey
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

sealed interface RoutineStep {
    val label: String

    data object ClearCaches : RoutineStep {
        override val label = "Clear app caches"
    }

    data class FastAnimations(val fast: Boolean) : RoutineStep {
        override val label = if (fast) "Fast animations (0.5x)" else "Default animations (1x)"
    }

    data class SetDns(val host: String?) : RoutineStep {
        override val label = if (host != null) "Private DNS: $host" else "Private DNS: Automatic"
    }

    data class OpenApp(val packageName: String) : RoutineStep {
        override val label = "Open $packageName"
    }

    data class PressKey(val key: RemoteKey) : RoutineStep {
        override val label = "Press ${key.name}"
    }

    data class ScreenOff(val off: Boolean) : RoutineStep {
        override val label = if (off) "Turn screen off" else "Turn screen on"
    }

    data class DelayMinutes(val minutes: Int) : RoutineStep {
        override val label = "Wait $minutes min"
    }
}

data class Routine(
    val id: String,
    val name: String,
    val steps: List<RoutineStep>,
)

/** Stores user-editable TV Routines in JSON, seeded with helpful starter presets on first run. */
class RoutineBook(private val file: File? = null) {

    private val items = mutableListOf<Routine>()

    init {
        file?.takeIf { it.exists() }?.let { f ->
            runCatching { decodeList(f.readText()) }.getOrNull()?.let { items.addAll(it) }
        }
        if (items.isEmpty()) {
            items.addAll(DEFAULT_ROUTINES)
        }
    }

    @Synchronized
    fun all(): List<Routine> = items.toList()

    @Synchronized
    fun saveRoutine(routine: Routine) {
        val idx = items.indexOfFirst { it.id == routine.id }
        if (idx >= 0) items[idx] = routine else items += routine
        persist()
    }

    @Synchronized
    fun deleteRoutine(id: String) {
        if (items.removeAll { it.id == id }) persist()
    }

    private fun persist() {
        val f = file ?: return
        f.parentFile?.mkdirs()
        f.writeText(encodeList(items))
    }

    companion object {
        val DEFAULT_ROUTINES = listOf(
            Routine(
                id = "movie-night",
                name = "Movie Night",
                steps = listOf(
                    RoutineStep.ClearCaches,
                    RoutineStep.FastAnimations(true),
                    RoutineStep.SetDns("dns.adguard-dns.com"),
                ),
            ),
            Routine(
                id = "sleep-30",
                name = "Sleep Timer (30m)",
                steps = listOf(
                    RoutineStep.DelayMinutes(30),
                    RoutineStep.PressKey(RemoteKey.PLAY_PAUSE),
                    RoutineStep.ScreenOff(true),
                ),
            ),
            Routine(
                id = "clean-speed",
                name = "Clean & Speed Up",
                steps = listOf(
                    RoutineStep.ClearCaches,
                    RoutineStep.FastAnimations(true),
                ),
            ),
        )

        fun encodeList(routines: List<Routine>): String {
            val arr = JSONArray()
            for (r in routines) {
                val obj = JSONObject()
                obj.put("id", r.id)
                obj.put("name", r.name)
                val stepsArr = JSONArray()
                for (s in r.steps) stepsArr.put(encodeStep(s))
                obj.put("steps", stepsArr)
                arr.put(obj)
            }
            return arr.toString(2)
        }

        fun decodeList(json: String): List<Routine> {
            val arr = JSONArray(json)
            return buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "").ifEmpty { continue }
                    val name = obj.optString("name", "").ifEmpty { continue }
                    val stepsArr = obj.optJSONArray("steps") ?: JSONArray()
                    val steps = buildList {
                        for (j in 0 until stepsArr.length()) {
                            decodeStep(stepsArr.optJSONObject(j) ?: continue)?.let(::add)
                        }
                    }
                    add(Routine(id, name, steps))
                }
            }
        }

        private fun encodeStep(step: RoutineStep): JSONObject = JSONObject().apply {
            when (step) {
                RoutineStep.ClearCaches -> put("type", "clear_caches")
                is RoutineStep.FastAnimations -> {
                    put("type", "fast_animations")
                    put("fast", step.fast)
                }
                is RoutineStep.SetDns -> {
                    put("type", "set_dns")
                    if (step.host != null) put("host", step.host)
                }
                is RoutineStep.OpenApp -> {
                    put("type", "open_app")
                    put("packageName", step.packageName)
                }
                is RoutineStep.PressKey -> {
                    put("type", "press_key")
                    put("key", step.key.name)
                }
                is RoutineStep.ScreenOff -> {
                    put("type", "screen_off")
                    put("off", step.off)
                }
                is RoutineStep.DelayMinutes -> {
                    put("type", "delay_minutes")
                    put("minutes", step.minutes)
                }
            }
        }

        private fun decodeStep(obj: JSONObject): RoutineStep? = when (obj.optString("type")) {
            "clear_caches" -> RoutineStep.ClearCaches
            "fast_animations" -> RoutineStep.FastAnimations(obj.optBoolean("fast", true))
            "set_dns" -> RoutineStep.SetDns(obj.optString("host", "").ifEmpty { null })
            "open_app" -> obj.optString("packageName", "").ifEmpty { null }?.let { RoutineStep.OpenApp(it) }
            "press_key" -> RemoteKey.entries.firstOrNull { it.name == obj.optString("key") }?.let { RoutineStep.PressKey(it) }
            "screen_off" -> RoutineStep.ScreenOff(obj.optBoolean("off", true))
            "delay_minutes" -> RoutineStep.DelayMinutes(obj.optInt("minutes", 1).coerceAtLeast(1))
            else -> null
        }
    }
}
