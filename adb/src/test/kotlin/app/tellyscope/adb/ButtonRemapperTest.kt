// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope.adb

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ButtonRemapperTest {

    @Test
    fun parsesGetEventVendorKeyAndIgnoresCoreButtons() {
        val out = """
            /dev/input/event2: EV_KEY       KEY_APPSELECT        DOWN
            /dev/input/event2: EV_SYN       SYN_REPORT           00000000
        """.trimIndent()
        assertEquals(RemapTrigger.KeyCode("KEY_APPSELECT"), ButtonRemapper.parseTrigger(out))

        val powerOnly = "/dev/input/event2: EV_KEY       KEY_POWER            DOWN"
        assertNull(ButtonRemapper.parseTrigger(powerOnly))
    }

    @Test
    fun parsesLogcatKeyCodeAndSponsorAppLaunch() {
        val logcat = "I/InputDispatcher: keyCode=KEYCODE_BUTTON_3 action=0"
        assertEquals(RemapTrigger.KeyCode("KEYCODE_BUTTON_3"), ButtonRemapper.parseTrigger(logcat))

        val appLaunch = """
            ---LOG---
            I/ActivityTaskManager: START u0 {cmp=com.amazon.avod.thirdpartyclient/.MainActivity}
            I/ActivityTaskManager: Displayed com.netflix.ninja/.MainActivity: +412ms
        """.trimIndent()
        assertEquals(RemapTrigger.AppLaunch("com.netflix.ninja"), ButtonRemapper.parseTrigger(appLaunch))
    }
}
