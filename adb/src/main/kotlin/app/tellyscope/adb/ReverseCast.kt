// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope.adb

import okio.Buffer

/** One captured TV display frame returned over the existing ADB connection. */
data class PeekFrame(
    val pngBytes: ByteArray,
    val capturedAtMs: Long,
    val latencyMs: Long,
) {
    override fun equals(other: Any?): Boolean =
        this === other || (other is PeekFrame && capturedAtMs == other.capturedAtMs && latencyMs == other.latencyMs && pngBytes.contentEquals(other.pngBytes))

    override fun hashCode(): Int {
        var result = pngBytes.contentHashCode()
        result = 31 * result + capturedAtMs.hashCode()
        result = 31 * result + latencyMs.hashCode()
        return result
    }
}

/**
 * Reverse Cast ("Peek & Listen") TV → Phone preview over stock ADB.
 * Uses `screencap -p` pulled over the existing ADB tunnel so it works on any stock Android TV,
 * Google TV, or Fire TV with zero root and zero extra TV apps installed. DRM-protected video
 * renders black, matching Android's screenshot protection.
 */
object ReverseCast {

    /** Captures a single PNG frame from the TV and measures round-trip capture latency. */
    suspend fun captureFrame(session: AdbSession, clock: () -> Long = System::currentTimeMillis): PeekFrame? {
        val start = clock()
        val buffer = Buffer()
        return runCatching {
            Tweaks(session).screenshot(buffer)
            val bytes = buffer.readByteArray()
            if (bytes.isEmpty()) return null
            val end = clock()
            PeekFrame(
                pngBytes = bytes,
                capturedAtMs = end,
                latencyMs = (end - start).coerceAtLeast(1L),
            )
        }.getOrNull()
    }

    /** Estimates effective frames-per-second from a rolling list of frame timestamps (ms). */
    fun estimateFps(timestampsMs: List<Long>): Double {
        if (timestampsMs.size < 2) return 0.0
        val spanMs = timestampsMs.last() - timestampsMs.first()
        if (spanMs <= 0L) return 0.0
        return ((timestampsMs.size - 1) * 1000.0) / spanMs
    }
}
