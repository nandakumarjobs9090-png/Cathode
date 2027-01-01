// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope.data

import app.tellyscope.adb.HdmiInput
import app.tellyscope.adb.RemapTrigger
import app.tellyscope.adb.RemoteKey
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** What Cathode should run when a remapped trigger fires. */
sealed interface RemapTarget {
    val label: String

    data class OpenApp(val packageName: String) : RemapTarget {
        override val label: String get() = "Open $packageName"
    }

    data class SwitchInput(val input: HdmiInput) : RemapTarget {
        override val label: String get() = "Switch to ${input.label}"
    }

    data class PressKey(val key: RemoteKey) : RemapTarget {
        override val label: String get() = "Press ${key.name}"
    }

    data class ToggleAdBlockDns(val host: String = "dns.adguard-dns.com") : RemapTarget {
        override val label: String get() = "Toggle Ad-blocking DNS"
    }

    data class RunRoutine(val routineId: String, val routineName: String) : RemapTarget {
        override val label: String get() = "Run $routineName"
    }
}

data class ButtonRemap(
    val id: String,
    val triggerKey: String,
    val triggerLabel: String,
    val target: RemapTarget,
    val enabled: Boolean = true,
) {
    val isAppLaunch: Boolean get() = triggerKey.startsWith("pkg:")
    val packageName: String? get() = triggerKey.takeIf { isAppLaunch }?.removePrefix("pkg:")

    companion object {
        fun fromTrigger(id: String, trigger: RemapTrigger, target: RemapTarget): ButtonRemap =
            ButtonRemap(id = id, triggerKey = trigger.key, triggerLabel = trigger.displayName, target = target)
    }
}

/** Persists user-defined remote button / sponsor-app remap rules in JSON. */
class RemapBook(private val file: File? = null) {

    private val items = mutableListOf<ButtonRemap>()

    init {
        file?.takeIf { it.exists() }?.let { f ->
            runCatching { decodeList(f.readText()) }.getOrNull()?.let { items.addAll(it) }
        }
    }

    @Synchronized
    fun all(): List<ButtonRemap> = items.toList()

    @Synchronized
    fun save(remap: ButtonRemap) {
        val idx = items.indexOfFirst { it.id == remap.id || it.triggerKey == remap.triggerKey }
        if (idx >= 0) items[idx] = remap else items += remap
        persist()
    }

    @Synchronized
    fun delete(id: String) {
        if (items.removeAll { it.id == id }) persist()
    }

    @Synchronized
    fun setEnabled(id: String, enabled: Boolean) {
        val idx = items.indexOfFirst { it.id == id }
        if (idx >= 0) {
            items[idx] = items[idx].copy(enabled = enabled)
            persist()
        }
    }

    @Synchronized
    fun matchPackage(packageName: String): ButtonRemap? =
        items.firstOrNull { it.enabled && it.packageName == packageName }

    private fun persist() {
        val f = file ?: return
        f.parentFile?.mkdirs()
        f.writeText(encodeList(items))
    }

    companion object {
        fun encodeList(remaps: List<ButtonRemap>): String {
            val arr = JSONArray()
            for (r in remaps) {
                arr.put(JSONObject().apply {
                    put("id", r.id)
                    put("triggerKey", r.triggerKey)
                    put("triggerLabel", r.triggerLabel)
                    put("enabled", r.enabled)
                    put("target", encodeTarget(r.target))
                })
            }
            return arr.toString(2)
        }

        fun decodeList(json: String): List<ButtonRemap> {
            val arr = JSONArray(json)
            return buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id").ifEmpty { continue }
                    val key = o.optString("triggerKey").ifEmpty { continue }
                    val label = o.optString("triggerLabel").ifEmpty { key }
                    val enabled = o.optBoolean("enabled", true)
                    val target = o.optJSONObject("target")?.let(::decodeTarget) ?: continue
                    add(ButtonRemap(id, key, label, target, enabled))
                }
            }
        }

        private fun encodeTarget(target: RemapTarget): JSONObject = JSONObject().apply {
            when (target) {
                is RemapTarget.OpenApp -> {
                    put("type", "open_app")
                    put("packageName", target.packageName)
                }
                is RemapTarget.SwitchInput -> {
                    put("type", "switch_input")
                    put("input", target.input.name)
                }
                is RemapTarget.PressKey -> {
                    put("type", "press_key")
                    put("key", target.key.name)
                }
                is RemapTarget.ToggleAdBlockDns -> {
                    put("type", "toggle_dns")
                    put("host", target.host)
                }
                is RemapTarget.RunRoutine -> {
                    put("type", "run_routine")
                    put("routineId", target.routineId)
                    put("routineName", target.routineName)
                }
            }
        }

        private fun decodeTarget(o: JSONObject): RemapTarget? = when (o.optString("type")) {
            "open_app" -> o.optString("packageName").ifEmpty { null }?.let(RemapTarget::OpenApp)
            "switch_input" -> HdmiInput.entries.firstOrNull { it.name == o.optString("input") }?.let(RemapTarget::SwitchInput)
            "press_key" -> RemoteKey.entries.firstOrNull { it.name == o.optString("key") }?.let(RemapTarget::PressKey)
            "toggle_dns" -> RemapTarget.ToggleAdBlockDns(o.optString("host").ifEmpty { "dns.adguard-dns.com" })
            "run_routine" -> {
                val id = o.optString("routineId").ifEmpty { return null }
                val name = o.optString("routineName").ifEmpty { id }
                RemapTarget.RunRoutine(id, name)
            }
            else -> null
        }
    }
}
