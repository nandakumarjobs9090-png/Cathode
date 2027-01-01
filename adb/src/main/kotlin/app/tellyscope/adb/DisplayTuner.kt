// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope.adb

/** Overscan inset/outset margins in pixels (`wm overscan left,top,right,bottom`). */
data class Overscan(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val isZero: Boolean get() = left == 0 && top == 0 && right == 0 && bottom == 0
    fun toArg(): String = "$left,$top,$right,$bottom"
}

/** Current display resolution, DPI density, and overscan state reported by `wm`. */
data class DisplayState(
    val physicalSize: String? = null,
    val overrideSize: String? = null,
    val physicalDensity: Int? = null,
    val overrideDensity: Int? = null,
    val overscan: Overscan? = null,
) {
    val effectiveSize: String? get() = overrideSize ?: physicalSize
    val effectiveDensity: Int? get() = overrideDensity ?: physicalDensity
}

/**
 * Reversible display tuner for TVs over stock ADB (`wm size`, `wm density`, `wm overscan`).
 * Useful for fixing cropped edges on older TVs or running 1080p UI on underpowered 4K sticks.
 */
class DisplayTuner(private val session: AdbSession) {

    suspend fun read(): DisplayState {
        val out = session.shell("wm size; wm density; wm overscan 2>/dev/null").output
        return parse(out)
    }

    suspend fun setSize(width: Int, height: Int): Boolean {
        if (width <= 0 || height <= 0) return false
        return session.shell("wm size ${width}x$height 2>&1").exitCode == 0
    }

    suspend fun resetSize(): Boolean =
        session.shell("wm size reset 2>&1").exitCode == 0

    suspend fun setDensity(dpi: Int): Boolean {
        if (dpi !in 72..640) return false
        return session.shell("wm density $dpi 2>&1").exitCode == 0
    }

    suspend fun resetDensity(): Boolean =
        session.shell("wm density reset 2>&1").exitCode == 0

    suspend fun setOverscan(overscan: Overscan): Boolean =
        session.shell("wm overscan ${overscan.toArg()} 2>&1").exitCode == 0

    suspend fun resetOverscan(): Boolean =
        session.shell("wm overscan reset 2>&1").exitCode == 0

    suspend fun resetAll(): Boolean {
        val a = resetSize()
        val b = resetDensity()
        val c = resetOverscan()
        return a && b && c
    }

    companion object {
        private val PHYSICAL_SIZE = Regex("""Physical size:\s*(\d+x\d+)""")
        private val OVERRIDE_SIZE = Regex("""Override size:\s*(\d+x\d+)""")
        private val PHYSICAL_DENSITY = Regex("""Physical density:\s*(\d+)""")
        private val OVERRIDE_DENSITY = Regex("""Override density:\s*(\d+)""")
        private val OVERSCAN_LINE = Regex("""Overscan:\s*(-?\d+)\s*,\s*(-?\d+)\s*,\s*(-?\d+)\s*,\s*(-?\d+)""")

        fun parse(output: String): DisplayState {
            val physSize = PHYSICAL_SIZE.find(output)?.groupValues?.get(1)
            val overSize = OVERRIDE_SIZE.find(output)?.groupValues?.get(1)
            val physDpi = PHYSICAL_DENSITY.find(output)?.groupValues?.get(1)?.toIntOrNull()
            val overDpi = OVERRIDE_DENSITY.find(output)?.groupValues?.get(1)?.toIntOrNull()
            val overscan = OVERSCAN_LINE.find(output)?.let { m ->
                Overscan(
                    left = m.groupValues[1].toInt(),
                    top = m.groupValues[2].toInt(),
                    right = m.groupValues[3].toInt(),
                    bottom = m.groupValues[4].toInt(),
                )
            }
            return DisplayState(
                physicalSize = physSize,
                overrideSize = overSize,
                physicalDensity = physDpi,
                overrideDensity = overDpi,
                overscan = overscan,
            )
        }
    }
}
