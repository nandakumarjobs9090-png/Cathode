// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope.adb

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HardwareHealthTest {

    @Test
    fun parsesBondedBluetoothAndUsbVolumes() {
        val btOut = """
            Connected: AA:BB:CC:DD:EE:01
            Bonded devices:
              AA:BB:CC:DD:EE:01 [LE] Sony WH-1000XM5
              11:22:33:44:55:66 Xbox Wireless Controller
        """.trimIndent()
        val devices = HardwareManager.parseBluetooth(btOut)
        assertEquals(2, devices.size)
        assertTrue(devices[0].connected)
        assertEquals("Sony WH-1000XM5", devices[0].name)

        val volOut = "public:8,1 mounted 1A2B-3C4D\n"
        val vols = HardwareManager.parseVolumes(volOut)
        assertEquals(1, vols.size)
        assertEquals("public:8,1", vols[0].id)
        assertEquals("mounted", vols[0].state)
    }

    @Test
    fun parsesThermalAndJankyFramesFindings() {
        val thermal = "Thermal Status: SEVERE\nmValue=79.5"
        val gfx = "Janky frames: 24 (18.50%)"
        val report = TvHealth.parse(thermal, "", gfx)
        assertEquals("SEVERE", report.thermalStatus)
        assertEquals(79.5, report.maxTempCelsius)
        assertEquals(18, report.droppedFramesPercent)
        assertTrue(report.findings.any { "Thermal throttling" in it })
        assertTrue(report.findings.any { "frame drops" in it })
    }
}
