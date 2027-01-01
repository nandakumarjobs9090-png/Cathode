// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope.adb

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

/**
 * Wake-on-LAN helper for saved TVs that drop Wi-Fi ADB while in deep sleep.
 * Captures the TV's primary network interface MAC over ADB on connect and sends standard
 * UDP magic packets (ports 9 and 7) when the user taps Wake TV.
 */
object WakeOnLan {

    private val MAC_REGEX = Regex("""([0-9a-fA-F]{2}[:-]){5}[0-9a-fA-F]{2}""")
    private val IPV4_REGEX = Regex("""^(\d{1,3})\.(\d{1,3})\.(\d{1,3})\.(\d{1,3})$""")

    /** Reads the TV's Wi-Fi or Ethernet MAC address over an active ADB session. */
    suspend fun readMac(session: AdbSession): String? {
        val out = session.shell(
            "cat /sys/class/net/wlan0/address /sys/class/net/eth0/address 2>/dev/null || ip link show 2>/dev/null"
        ).output
        return parseMac(out)
    }

    /** Extracts the first non-zero, non-broadcast MAC address from `sysfs` or `ip link` output. */
    fun parseMac(output: String): String? {
        for (line in output.lineSequence()) {
            if ("loopback" in line.lowercase()) continue
            val match = MAC_REGEX.find(line)?.value ?: continue
            val normalized = normalizeMac(match) ?: continue
            if (normalized == "00:00:00:00:00:00" || normalized == "FF:FF:FF:FF:FF:FF") continue
            return normalized
        }
        return null
    }

    fun normalizeMac(mac: String): String? {
        val hex = mac.replace(":", "").replace("-", "").trim()
        if (hex.length != 12 || !hex.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) return null
        return hex.uppercase().chunked(2).joinToString(":")
    }

    /** Builds a 102-byte Wake-on-LAN magic packet (6×0xFF followed by 16×6-byte MAC). */
    fun magicPacket(mac: String): ByteArray {
        val normalized = normalizeMac(mac) ?: throw IllegalArgumentException("Invalid MAC: $mac")
        val macBytes = normalized.split(":").map { it.toInt(16).toByte() }.toByteArray()
        val packet = ByteArray(6 + 16 * 6)
        for (i in 0 until 6) packet[i] = 0xFF.toByte()
        for (i in 0 until 16) macBytes.copyInto(packet, destinationOffset = 6 + i * 6)
        return packet
    }

    /** Sends a Wake-on-LAN magic packet to [mac] via broadcast (and subnet broadcast if [host] is IPv4). */
    suspend fun wake(mac: String, host: String? = null): Boolean = withContext(Dispatchers.IO) {
        val payload = runCatching { magicPacket(mac) }.getOrNull() ?: return@withContext false
        val targets = buildList {
            add("255.255.255.255")
            host?.let { IPV4_REGEX.matchEntire(it.trim()) }?.let { m ->
                val (a, b, c) = Triple(m.groupValues[1], m.groupValues[2], m.groupValues[3])
                add("$a.$b.$c.255")
            }
        }.distinct()

        var sent = false
        DatagramSocket().use { socket ->
            socket.broadcast = true
            for (addrStr in targets) {
                val addr = runCatching { InetAddress.getByName(addrStr) }.getOrNull() ?: continue
                for (port in intArrayOf(9, 7)) {
                    runCatching {
                        socket.send(DatagramPacket(payload, payload.size, addr, port))
                        sent = true
                    }
                }
            }
        }
        sent
    }
}
