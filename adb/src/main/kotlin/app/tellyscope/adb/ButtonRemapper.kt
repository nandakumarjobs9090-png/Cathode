// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope.adb

/** What physical remote press or unwanted vendor app launch a remap rule listens for. */
sealed interface RemapTrigger {
    val key: String
    val displayName: String

    data class KeyCode(val codeName: String) : RemapTrigger {
        override val key: String get() = "key:$codeName"
        override val displayName: String get() = codeName.removePrefix("KEY_").removePrefix("KEYCODE_").replace('_', ' ')
    }

    data class AppLaunch(val packageName: String) : RemapTrigger {
        override val key: String get() = "pkg:$packageName"
        override val displayName: String get() = packageName
    }
}

/**
 * Detects dead/sponsor TV remote buttons over stock ADB (`getevent -ql` / `logcat -d`).
 * Works without root or an accessibility service during capture, and pairs with [AppLaunch]
 * watching to intercept hardcoded Netflix/Prime/Freevee buttons on stock remotes.
 */
object ButtonRemapper {

    private val GETEVENT_KEY = Regex("""\b(KEY_[A-Z0-9_]+)\s+(?:DOWN|1)\b""")
    private val LOGCAT_KEY = Regex("""keyCode=(KEYCODE_[A-Z0-9_]+)""")
    private val APP_START = Regex("""\b(?:START|Displayed)\s+(?:u\d+\s+)?\{[^}]*cmp=([A-Za-z0-9_.]+)/|Displayed\s+([A-Za-z0-9_.]+)/""")

    /** Captures a short window of input events or recent launches to identify the last button pressed. */
    suspend fun captureNextTrigger(session: AdbSession, seconds: Int = 5): RemapTrigger? {
        val clamped = seconds.coerceIn(2, 12)
        val out = session.shell(
            "timeout $clamped getevent -ql 2>/dev/null | head -n 40; echo '---LOG---'; logcat -d -t 40 -s InputDispatcher:V ActivityTaskManager:I ActivityManager:I 2>/dev/null"
        ).output
        return parseTrigger(out)
    }

    /** Parses the first recognized physical key event or recent app launch from ADB output. */
    fun parseTrigger(output: String): RemapTrigger? {
        GETEVENT_KEY.find(output)?.groupValues?.get(1)?.let { name ->
            if (name !in IGNORED_KEYS) return RemapTrigger.KeyCode(name)
        }
        LOGCAT_KEY.find(output)?.groupValues?.get(1)?.let { name ->
            if (name !in IGNORED_KEYS) return RemapTrigger.KeyCode(name)
        }
        val logSection = output.substringAfter("---LOG---", missingDelimiterValue = output)
        APP_START.findAll(logSection).lastOrNull()?.let { match ->
            val pkg = match.groupValues[1].ifEmpty { match.groupValues[2] }
            if (pkg.isNotEmpty() && pkg != "app.cathode" && pkg != "com.android.systemui") {
                return RemapTrigger.AppLaunch(pkg)
            }
        }
        return null
    }

    /** Reads the currently resumed foreground package for lightweight sponsor-button watching. */
    suspend fun currentForegroundPackage(session: AdbSession): String? =
        Parsers.resumedPackage(session.shell(Commands.RESUMED).output)

    private val IGNORED_KEYS = setOf(
        "KEY_POWER", "KEY_HOME", "KEY_BACK",
        "KEYCODE_POWER", "KEYCODE_HOME", "KEYCODE_BACK",
    )
}
