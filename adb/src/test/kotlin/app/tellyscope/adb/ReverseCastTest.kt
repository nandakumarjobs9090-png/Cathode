// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope.adb

import kotlin.test.Test
import kotlin.test.assertEquals

class ReverseCastTest {

    @Test
    fun estimatesFpsFromTimestamps() {
        assertEquals(0.0, ReverseCast.estimateFps(emptyList()))
        assertEquals(0.0, ReverseCast.estimateFps(listOf(1000L)))
        assertEquals(0.0, ReverseCast.estimateFps(listOf(1000L, 1000L)))
        assertEquals(2.0, ReverseCast.estimateFps(listOf(0L, 500L, 1000L)))
        assertEquals(1.0, ReverseCast.estimateFps(listOf(1000L, 2000L, 3000L, 4000L)))
    }
}
