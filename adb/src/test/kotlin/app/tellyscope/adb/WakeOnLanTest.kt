// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope.adb

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WakeOnLanTest {

    @Test
    fun parsesValidMacFromSysfsOrIpLink() {
        assertEquals("AA:BB:CC:DD:EE:FF", WakeOnLan.parseMac("aa:bb:cc:dd:ee:ff\n"))
        val ipLink = """
            1: lo: <LOOPBACK,UP> mtu 65536
                link/loopback 00:00:00:00:00:00 brd 00:00:00:00:00:00
            2: wlan0: <BROADCAST,MULTICAST,UP> mtu 1500
                link/ether 14:2d:27:8a:9b:0c brd ff:ff:ff:ff:ff:ff
        """.trimIndent()
        assertEquals("14:2D:27:8A:9B:0C", WakeOnLan.parseMac(ipLink))
    }

    @Test
    fun ignoresLoopbackAndBroadcastMacs() {
        assertNull(WakeOnLan.parseMac("00:00:00:00:00:00"))
        assertNull(WakeOnLan.parseMac("ff:ff:ff:ff:ff:ff"))
        assertNull(WakeOnLan.parseMac("not-a-mac"))
    }

    @Test
    fun buildsValid102ByteMagicPacket() {
        val pkt = WakeOnLan.magicPacket("14-2d-27-8a-9b-0c")
        assertEquals(102, pkt.size)
        assertTrue(pkt.sliceArray(0 until 6).all { it == 0xFF.toByte() })
        val expectedMac = byteArrayOf(0x14, 0x2d, 0x27, 0x8a.toByte(), 0x9b.toByte(), 0x0c)
        for (i in 0 until 16) {
            val slice = pkt.sliceArray(6 + i * 6 until 12 + i * 6)
            assertTrue(expectedMac.contentEquals(slice))
        }
    }
}
