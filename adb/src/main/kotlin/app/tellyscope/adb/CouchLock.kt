// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope.adb

/**
 * Couch-Lock (Kid & Guest Mode) over stock ADB (`pm suspend` / `pm unsuspend`, Android 9+).
 * Suspends selected apps (e.g., Play Store, browsers, or non-kid apps) without uninstalling
 * or breaking protected boot/input services.
 */
object CouchLock {

    suspend fun suspend(session: AdbSession, packages: List<String>): List<String> {
        val locked = mutableListOf<String>()
        for (pkg in packages) {
            val r = session.shell("pm suspend $pkg 2>&1")
            if (r.exitCode == 0 && "Exception" !in r.output && "Error" !in r.output) {
                locked += pkg
            }
        }
        return locked
    }

    suspend fun unsuspend(session: AdbSession, packages: List<String>): List<String> {
        val unlocked = mutableListOf<String>()
        for (pkg in packages) {
            val r = session.shell("pm unsuspend $pkg 2>&1")
            if (r.exitCode == 0 && "Exception" !in r.output && "Error" !in r.output) {
                unlocked += pkg
            }
        }
        return unlocked
    }
}
