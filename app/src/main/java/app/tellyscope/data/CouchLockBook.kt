// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope.data

import java.io.File
import java.util.Properties

/** Remembers which packages Couch-Lock suspended per TV so Unlock survives app restarts. */
class CouchLockBook(private val file: File? = null) {
    private val props = Properties()

    init {
        file?.takeIf { it.exists() }?.inputStream()?.use { props.load(it) }
    }

    @Synchronized
    fun locked(deviceKey: String): List<String> =
        props.getProperty(deviceKey).orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() }

    @Synchronized
    fun isLocked(deviceKey: String): Boolean = locked(deviceKey).isNotEmpty()

    @Synchronized
    fun setLocked(deviceKey: String, packages: List<String>) {
        if (packages.isEmpty()) props.remove(deviceKey)
        else props.setProperty(deviceKey, packages.distinct().joinToString(","))
        save()
    }

    private fun save() {
        val f = file ?: return
        f.parentFile?.mkdirs()
        f.outputStream().use { props.store(it, "Cathode Couch-Lock state") }
    }
}
