// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TvProfileTest {

    @Test
    fun roundTripsProfileJson() {
        val profile = TvProfile(
            exportedAt = 1_700_000_000_000L,
            deviceName = "Living Room TV",
            model = "Chromecast with Google TV",
            disabledPackages = listOf("com.vendor.bloat", "com.partner.ads"),
            dnsHost = "dns.adguard-dns.com",
            animationScale = "0.5",
            homePackage = "com.spocky.projengmenu",
            thirdPartyPackages = listOf("org.xbmc.kodi", "com.spocky.projengmenu"),
        )
        val encoded = TvProfileCodec.encode(profile)
        val decoded = TvProfileCodec.decode(encoded)
        assertNotNull(decoded)
        assertEquals(profile, decoded)
    }

    @Test
    fun planSkipsProtectedAndAlreadyDisabledApps() {
        val profile = TvProfile(
            exportedAt = 1L,
            deviceName = "Source",
            model = "TV",
            disabledPackages = listOf("com.vendor.bloat", "com.android.systemui", "com.already.off"),
            dnsHost = "dns.adguard-dns.com",
            animationScale = "0.5",
            homePackage = null,
            thirdPartyPackages = listOf("org.xbmc.kodi"),
        )
        val apps = listOf(
            AppInfo("com.vendor.bloat", "Bloat", iconColor = null, system = true, enabled = true, protectedReason = null, version = "1.0"),
            AppInfo("com.android.systemui", "System UI", iconColor = null, system = true, enabled = true, protectedReason = UiText.Raw("system"), version = "1.0"),
            AppInfo("com.already.off", "Already Off", iconColor = null, system = true, enabled = false, protectedReason = null, version = "1.0"),
        )
        val tweaks = TvTweaks(dnsHost = null, dnsSupported = true, animationScale = "1", cachesSupported = true)
        val plan = TvProfileCodec.plan(profile, apps, tweaks)
        assertEquals(listOf("com.vendor.bloat"), plan.toDisable.map { it.packageName })
        assertTrue(plan.dnsDiffers)
        assertTrue(plan.animationDiffers)
        assertEquals(listOf("org.xbmc.kodi"), plan.missingThirdParty)
    }
}
