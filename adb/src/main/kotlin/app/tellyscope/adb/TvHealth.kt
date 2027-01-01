// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope.adb

data class TvHealthReport(
    val thermalStatus: String?,
    val maxTempCelsius: Double?,
    val droppedFramesPercent: Int?,
    val findings: List<String>,
)

/**
 * Plain-English "Why is my TV slow?" diagnostic collector over stock ADB (`dumpsys thermalservice`,
 * `dumpsys gfxinfo`, and sysfs thermal zone temperatures).
 */
object TvHealth {

    private val THERMAL_STATUS = Regex("""Thermal Status:\s*(\w+)""")
    private val TEMP_C = Regex("""mValue=([0-9]+(?:\.[0-9]+)?)""")
    private val JANKY_LINE = Regex("""Janky frames:\s*\d+\s*\(([0-9]+(?:\.[0-9]+)?)%\)""")

    suspend fun inspect(session: AdbSession, foregroundPackage: String? = null): TvHealthReport {
        val thermalOut = session.shell("dumpsys thermalservice 2>/dev/null").output
        val sysTempOut = session.shell("cat /sys/class/thermal/thermal_zone*/temp 2>/dev/null").output
        val gfxOut = if (!foregroundPackage.isNullOrBlank()) {
            session.shell("dumpsys gfxinfo $foregroundPackage 2>/dev/null").output
        } else ""
        return parse(thermalOut, sysTempOut, gfxOut)
    }

    fun parse(thermalOut: String, sysTempOut: String, gfxOut: String = ""): TvHealthReport {
        val status = THERMAL_STATUS.find(thermalOut)?.groupValues?.get(1)
        val serviceTemps = TEMP_C.findAll(thermalOut).mapNotNull { it.groupValues[1].toDoubleOrNull() }.filter { it in 10.0..120.0 }.toList()
        val sysTemps = sysTempOut.lineSequence()
            .mapNotNull { it.trim().toDoubleOrNull() }
            .map { if (it > 1000.0) it / 1000.0 else it }
            .filter { it in 10.0..120.0 }
            .toList()
        val maxTemp = (serviceTemps + sysTemps).maxOrNull()
        val jankyPct = JANKY_LINE.find(gfxOut)?.groupValues?.get(1)?.toDoubleOrNull()?.toInt()

        val findings = buildList {
            if (status != null && status !in setOf("NONE", "LIGHT", "0", "1")) {
                add("Thermal throttling active ($status)")
            }
            if (maxTemp != null && maxTemp >= 75.0) {
                add("TV is running hot (${"%.1f".format(maxTemp)}°C) — check ventilation")
            }
            if (jankyPct != null && jankyPct >= 10) {
                add("High frame drops ($jankyPct% janky frames) in foreground app")
            }
            if (isEmpty()) {
                add("Thermals and frame pacing look healthy")
            }
        }
        return TvHealthReport(
            thermalStatus = status,
            maxTempCelsius = maxTemp,
            droppedFramesPercent = jankyPct,
            findings = findings,
        )
    }
}
