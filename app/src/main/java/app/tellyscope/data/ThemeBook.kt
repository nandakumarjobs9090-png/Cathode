// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope.data

import java.io.File
import java.util.Properties

/** User-selectable Cathode appearance mode. */
enum class CathodeThemeMode(val label: String) {
    DARK("Cathode Dark"),
    LIGHT("Cathode Light"),
    SYSTEM("System default"),
    DYNAMIC("Match wallpaper"),
}

/** Persists the chosen [CathodeThemeMode] in `theme.properties`. */
class ThemeBook(private val file: File? = null) {
    private val props = Properties()

    init {
        file?.takeIf { it.exists() }?.inputStream()?.use { props.load(it) }
    }

    @Synchronized
    fun get(): CathodeThemeMode {
        val raw = props.getProperty("mode") ?: return CathodeThemeMode.DARK
        return CathodeThemeMode.entries.firstOrNull { it.name == raw } ?: CathodeThemeMode.DARK
    }

    @Synchronized
    fun set(mode: CathodeThemeMode) {
        props.setProperty("mode", mode.name)
        file?.let { f ->
            f.parentFile?.mkdirs()
            f.outputStream().use { props.store(it, "Cathode theme preference") }
        }
    }
}
