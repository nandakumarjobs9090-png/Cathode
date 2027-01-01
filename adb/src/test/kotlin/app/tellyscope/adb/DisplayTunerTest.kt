// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope.adb

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DisplayTunerTest {

    @Test
    fun parsesPhysicalAndOverrideDisplayState() {
        val out = """
            Physical size: 3840x2160
            Override size: 1920x1080
            Physical density: 320
            Override density: 240
            Overscan: 12,8,12,8
        """.trimIndent()
        val state = DisplayTuner.parse(out)
        assertEquals("3840x2160", state.physicalSize)
        assertEquals("1920x1080", state.overrideSize)
        assertEquals(320, state.physicalDensity)
        assertEquals(240, state.overrideDensity)
        assertEquals(Overscan(12, 8, 12, 8), state.overscan)
        assertEquals("1920x1080", state.effectiveSize)
        assertEquals(240, state.effectiveDensity)
    }

    @Test
    fun handlesMissingOverrideAndMissingOverscan() {
        val out = """
            Physical size: 1920x1080
            Physical density: 320
        """.trimIndent()
        val state = DisplayTuner.parse(out)
        assertEquals("1920x1080", state.effectiveSize)
        assertNull(state.overrideSize)
        assertEquals(320, state.effectiveDensity)
        assertNull(state.overscan)
    }
}
