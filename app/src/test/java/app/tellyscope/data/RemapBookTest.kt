// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope.data

import app.tellyscope.adb.HdmiInput
import app.tellyscope.adb.RemapTrigger
import app.tellyscope.adb.RemoteKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RemapBookTest {

    @Test
    fun roundTripsRemapRulesAndMatchesPackage() {
        val rules = listOf(
            ButtonRemap.fromTrigger(
                id = "r1",
                trigger = RemapTrigger.AppLaunch("com.netflix.ninja"),
                target = RemapTarget.OpenApp("com.spocky.projengmenu"),
            ),
            ButtonRemap.fromTrigger(
                id = "r2",
                trigger = RemapTrigger.KeyCode("KEY_APPSELECT"),
                target = RemapTarget.SwitchInput(HdmiInput.HDMI_2),
            ),
            ButtonRemap.fromTrigger(
                id = "r3",
                trigger = RemapTrigger.KeyCode("KEYCODE_PROG_RED"),
                target = RemapTarget.PressKey(RemoteKey.MUTE),
            ),
            ButtonRemap.fromTrigger(
                id = "r4",
                trigger = RemapTrigger.KeyCode("KEYCODE_PROG_GREEN"),
                target = RemapTarget.ToggleAdBlockDns(),
            ),
            ButtonRemap.fromTrigger(
                id = "r5",
                trigger = RemapTrigger.KeyCode("KEYCODE_PROG_YELLOW"),
                target = RemapTarget.RunRoutine("movie-night", "Movie Night"),
            ),
        )
        val decoded = RemapBook.decodeList(RemapBook.encodeList(rules))
        assertEquals(rules, decoded)

        val book = RemapBook()
        rules.forEach(book::save)
        assertEquals("r1", book.matchPackage("com.netflix.ninja")?.id)
        book.setEnabled("r1", false)
        assertNull(book.matchPackage("com.netflix.ninja"))
    }
}
