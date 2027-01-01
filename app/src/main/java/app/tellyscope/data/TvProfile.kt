// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope.data

import app.tellyscope.adb.ProtectedReason
import org.json.JSONArray
import org.json.JSONObject

/**
 * Portable `.cathode` TV Time Machine snapshot. Captures a TV's debloat state, Private DNS,
 * animation scale, home launcher, and 3rd-party package IDs so another TV can be cloned in one pass.
 */
data class TvProfile(
    val version: Int = 1,
    val exportedAt: Long,
    val deviceName: String?,
    val model: String?,
    val disabledPackages: List<String>,
    val dnsHost: String?,
    val animationScale: String?,
    val homePackage: String?,
    val thirdPartyPackages: List<String>,
)

data class ProfilePlan(
    val toDisable: List<AppInfo>,
    val dnsTarget: String?,
    val dnsDiffers: Boolean,
    val animationTarget: String?,
    val animationDiffers: Boolean,
    val missingThirdParty: List<String>,
) {
    val isEmpty: Boolean get() = toDisable.isEmpty() && !dnsDiffers && !animationDiffers
}

object TvProfileCodec {

    fun encode(profile: TvProfile): String {
        val root = JSONObject()
        root.put("version", profile.version)
        root.put("exportedAt", profile.exportedAt)
        profile.deviceName?.let { root.put("deviceName", it) }
        profile.model?.let { root.put("model", it) }
        profile.dnsHost?.let { root.put("dnsHost", it) }
        profile.animationScale?.let { root.put("animationScale", it) }
        profile.homePackage?.let { root.put("homePackage", it) }
        root.put("disabledPackages", JSONArray(profile.disabledPackages))
        root.put("thirdPartyPackages", JSONArray(profile.thirdPartyPackages))
        return root.toString(2)
    }

    fun decode(json: String): TvProfile? = runCatching {
        val root = JSONObject(json)
        val version = root.optInt("version", 1)
        if (version != 1) return null
        TvProfile(
            version = version,
            exportedAt = root.optLong("exportedAt", 0L),
            deviceName = root.optString("deviceName", "").ifEmpty { null },
            model = root.optString("model", "").ifEmpty { null },
            disabledPackages = root.optJSONArray("disabledPackages").toStringList(),
            dnsHost = root.optString("dnsHost", "").ifEmpty { null },
            animationScale = root.optString("animationScale", "").ifEmpty { null },
            homePackage = root.optString("homePackage", "").ifEmpty { null },
            thirdPartyPackages = root.optJSONArray("thirdPartyPackages").toStringList(),
        )
    }.getOrNull()

    fun snapshot(
        device: Device,
        apps: List<AppInfo>,
        tweaks: TvTweaks?,
        now: Long = System.currentTimeMillis(),
    ): TvProfile = TvProfile(
        exportedAt = now,
        deviceName = device.nickname ?: device.hit.hostname,
        model = device.model,
        disabledPackages = apps.filter { !it.enabled && !it.removable }.map { it.packageName }.sorted(),
        dnsHost = tweaks?.dnsHost,
        animationScale = tweaks?.animationScale,
        homePackage = apps.firstOrNull { it.home }?.packageName,
        thirdPartyPackages = apps.filter { it.removable }.map { it.packageName }.sorted(),
    )

    /** Computes a safe, reversible apply plan against [targetApps] and [targetTweaks]. */
    fun plan(profile: TvProfile, targetApps: List<AppInfo>, targetTweaks: TvTweaks?): ProfilePlan {
        val disableSet = profile.disabledPackages.toSet()
        val toDisable = targetApps.filter { app ->
            app.packageName in disableSet &&
                app.enabled &&
                app.protectedReason == null &&
                !app.home
        }
        val installedSet = targetApps.map { it.packageName }.toSet()
        val missingThirdParty = profile.thirdPartyPackages.filter { it !in installedSet }
        val dnsDiffers = targetTweaks != null && targetTweaks.dnsSupported && profile.dnsHost != targetTweaks.dnsHost
        val animDiffers = targetTweaks != null && profile.animationScale != null && profile.animationScale != targetTweaks.animationScale
        return ProfilePlan(
            toDisable = toDisable,
            dnsTarget = profile.dnsHost,
            dnsDiffers = dnsDiffers,
            animationTarget = profile.animationScale,
            animationDiffers = animDiffers,
            missingThirdParty = missingThirdParty,
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList(length()) {
            for (i in 0 until length()) {
                val item = optString(i, "").trim()
                if (item.isNotEmpty()) add(item)
            }
        }
    }
}
