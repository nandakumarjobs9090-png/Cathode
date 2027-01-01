// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope.data

import app.tellyscope.adb.RemoteKey
import org.junit.Assert.assertEquals
import org.junit.Test

class RoutineBookTest {

    @Test
    fun roundTripsRoutinesJson() {
        val sample = listOf(
            Routine(
                id = "custom",
                name = "Nightly",
                steps = listOf(
                    RoutineStep.ClearCaches,
                    RoutineStep.FastAnimations(true),
                    RoutineStep.SetDns("dns.adguard-dns.com"),
                    RoutineStep.OpenApp("org.xbmc.kodi"),
                    RoutineStep.DelayMinutes(15),
                    RoutineStep.PressKey(RemoteKey.PLAY_PAUSE),
                    RoutineStep.ScreenOff(true),
                ),
            )
        )
        val decoded = RoutineBook.decodeList(RoutineBook.encodeList(sample))
        assertEquals(sample, decoded)
    }
}
