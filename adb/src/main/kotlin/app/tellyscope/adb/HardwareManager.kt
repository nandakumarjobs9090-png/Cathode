// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope.adb

data class BluetoothDeviceInfo(
    val address: String,
    val name: String,
    val connected: Boolean,
)

data class UsbVolume(
    val id: String,
    val label: String,
    val state: String,
)

/**
 * Manages bonded Bluetooth audio/input devices and mounted USB storage volumes over stock ADB.
 */
object HardwareManager {

    private val BONDED_LINE = Regex("""([0-9A-Fa-f]{2}(?::[0-9A-Fa-f]{2}){5})\s*(?:\[[^\]]*\]\s*)?(.+)?""")
    private val VOLUME_LINE = Regex("""^(public:\S+)\s+(\S+)\s*(.*)$""")

    suspend fun bluetoothDevices(session: AdbSession): List<BluetoothDeviceInfo> {
        val out = session.shell("dumpsys bluetooth_manager 2>/dev/null").output
        return parseBluetooth(out)
    }

    suspend fun connectBluetooth(session: AdbSession, address: String): Boolean {
        val r = session.shell("cmd bluetooth_manager connect $address 2>&1")
        return r.exitCode == 0 && "Unknown" !in r.output && "Error" !in r.output
    }

    suspend fun disconnectBluetooth(session: AdbSession, address: String): Boolean {
        val r = session.shell("cmd bluetooth_manager disconnect $address 2>&1")
        return r.exitCode == 0 && "Unknown" !in r.output && "Error" !in r.output
    }

    suspend fun usbVolumes(session: AdbSession): List<UsbVolume> {
        val out = session.shell("sm list-volumes public 2>/dev/null").output
        return parseVolumes(out)
    }

    suspend fun unmountUsb(session: AdbSession, volumeId: String): Boolean {
        val safeId = volumeId.replace(Regex("[^A-Za-z0-9:._-]"), "")
        if (safeId.isEmpty()) return false
        return session.shell("sm unmount $safeId 2>&1").exitCode == 0
    }

    fun parseBluetooth(output: String): List<BluetoothDeviceInfo> {
        val result = mutableListOf<BluetoothDeviceInfo>()
        var inBonded = false
        val connectedAddrs = mutableSetOf<String>()
        for (line in output.lineSequence()) {
            val trimmed = line.trim()
            if (trimmed.contains("Connected", ignoreCase = true) && trimmed.contains(":")) {
                BONDED_LINE.find(trimmed)?.groupValues?.get(1)?.uppercase()?.let { connectedAddrs += it }
            }
            if (trimmed.startsWith("Bonded devices:", ignoreCase = true)) {
                inBonded = true
                continue
            }
            if (inBonded) {
                if (trimmed.isEmpty() || (!trimmed.first().isDigit() && !trimmed.first().isLetter())) {
                    if (result.isNotEmpty()) inBonded = false
                    continue
                }
                val m = BONDED_LINE.find(trimmed) ?: continue
                val addr = m.groupValues[1].uppercase()
                val name = m.groupValues[2].trim().ifEmpty { addr }
                result += BluetoothDeviceInfo(addr, name, addr in connectedAddrs)
            }
        }
        return result.distinctBy { it.address }
    }

    fun parseVolumes(output: String): List<UsbVolume> =
        output.lineSequence().mapNotNull { line ->
            val m = VOLUME_LINE.find(line.trim()) ?: return@mapNotNull null
            val id = m.groupValues[1]
            val state = m.groupValues[2]
            val label = m.groupValues[3].trim().ifEmpty { id }
            UsbVolume(id, label, state)
        }.toList()
}
