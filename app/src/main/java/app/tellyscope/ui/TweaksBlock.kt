// SPDX-License-Identifier: GPL-3.0-only

package app.tellyscope.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.tellyscope.R
import app.tellyscope.adb.DisplayState
import app.tellyscope.adb.Overscan
import app.tellyscope.adb.Tweak
import app.tellyscope.adb.Tweaks
import app.tellyscope.data.TvSettings
import app.tellyscope.data.TvTweaks
import app.tellyscope.data.resolve
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Whole-TV settings and housekeeping. The two switches land in History with Undo; clearing
 * caches says up front what it keeps; a screenshot asks where to save it first.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TweaksBlock(ui: DeviceUi, actions: DeviceActions) {
    val tweaks = ui.tweaks
    var askDns by rememberSaveable { mutableStateOf(false) }
    var showDisplay by rememberSaveable { mutableStateOf(false) }
    var showCouchLock by rememberSaveable { mutableStateOf(false) }
    var showRoutines by rememberSaveable { mutableStateOf(false) }
    val dnsOn = tweaks?.dnsHost != null
    if (ui.busy in TWEAK_BUSY) LinearWavyProgressIndicator(Modifier.fillMaxWidth())
    val dnsOk = tweaks?.dnsSupported != false
    SwitchRow(
        Copy.DNS_TITLE.resolve(),
        if (dnsOk) Copy.dnsState(tweaks?.dnsHost).resolve() else Copy.DNS_TOO_OLD.resolve(),
        dnsOn,
        enabled = tweaks != null && dnsOk && ui.busy == null,
    ) { on ->
        if (on) askDns = true else actions.setDns(null)
    }
    val fast = tweaks?.animationScale == TvSettings.FAST
    if (fastAnimationsShown(tweaks)) {
        SwitchRow(Copy.ANIMATIONS_TITLE.resolve(), Copy.animationsState(tweaks?.animationScale).resolve(), fast, enabled = tweaks != null && ui.busy == null) {
            actions.setFastAnimations(it)
        }
    }
    val cachesOk = tweaks?.cachesSupported != false
    ButtonRow(
        Copy.CACHES_TITLE.resolve(),
        if (cachesOk) Copy.CACHES_TEXT.resolve() else Copy.CACHES_TOO_OLD.resolve(),
        Copy.CACHES_BUTTON.resolve(),
        enabled = cachesOk && ui.busy == null,
        actions.clearCaches,
    )
    ButtonRow(Copy.SCREENSHOT_TITLE.resolve(), Copy.SCREENSHOT_TEXT.resolve(), Copy.SCREENSHOT_BUTTON.resolve(), enabled = ui.busy == null, actions.screenshot)
    ButtonRow(
        "Display, overscan & DPI",
        "Fix cropped edges or tune UI resolution and scaling.",
        "Tune",
        enabled = ui.busy == null,
    ) { showDisplay = true }
    val locked = actions.isCouchLocked()
    ButtonRow(
        "Couch-Lock (Kid & Guest)",
        if (locked) "Store & selected apps are suspended." else "Suspend Play Store or selected apps in 1 tap.",
        if (locked) "Unlock" else "Lock",
        enabled = ui.busy == null,
    ) {
        if (locked) actions.releaseCouchLock() else showCouchLock = true
    }
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("Time Machine (.cathode)", style = MaterialTheme.typography.bodyLarge)
            Text("Export or clone TV debloat & tweaks.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(8.dp))
        FilledTonalButton(onClick = actions.exportProfile, enabled = ui.busy == null) { Text("Export") }
        Spacer(Modifier.width(6.dp))
        FilledTonalButton(onClick = actions.importProfile, enabled = ui.busy == null) { Text("Apply") }
    }
    ButtonRow(
        "Routines & Multi-TV",
        "Run Movie Night, Sleep Timer, or broadcast to all online TVs.",
        "Open",
        enabled = ui.busy == null,
    ) { showRoutines = true }
    if (askDns) DnsDialog(onDismiss = { askDns = false }) { host -> askDns = false; actions.setDns(host) }
    if (showDisplay) DisplayTunerDialog(actions) { showDisplay = false }
    if (showCouchLock) CouchLockDialog(ui, actions) { showCouchLock = false }
    if (showRoutines) RoutinesDialog(actions) { showRoutines = false }
}

@Composable
private fun CouchLockDialog(ui: DeviceUi, actions: DeviceActions, onDismiss: () -> Unit) {
    val defaultTargets = listOf("com.android.vending", "com.amazon.venezia")
    val installed = ui.apps.map { it.packageName }.toSet()
    val candidates = defaultTargets.filter { it in installed } +
        ui.apps.filter { it.removable && it.enabled }.take(8).map { it.packageName }
    val unique = candidates.distinct()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Enable Couch-Lock?") },
        text = {
            Text(
                if (unique.isEmpty()) "No suspendable store or user apps found on this TV."
                else "Suspends Play Store / user apps (${unique.take(4).joinToString(", ")}${if (unique.size > 4) ", …" else ""}) until you tap Unlock."
            )
        },
        confirmButton = {
            Button(
                enabled = unique.isNotEmpty(),
                onClick = {
                    actions.engageCouchLock(unique)
                    onDismiss()
                },
            ) { Text("Lock TV") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun RoutinesDialog(actions: DeviceActions, onDismiss: () -> Unit) {
    val routines = actions.routines()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("TV Routines & Multi-TV") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (r in routines) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(r.name, style = MaterialTheme.typography.bodyLarge)
                            Text("${r.steps.size} steps", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        FilledTonalButton(onClick = { actions.runRoutine(r); onDismiss() }) { Text("Run") }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = { actions.broadcastCaches(); onDismiss() }) { Text("Clear all TVs") }
                    FilledTonalButton(onClick = { actions.broadcastDns("dns.adguard-dns.com"); onDismiss() }) { Text("AdGuard all TVs") }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

@Composable
private fun DisplayTunerDialog(actions: DeviceActions, onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf<DisplayState?>(null) }
    var dpiText by remember { mutableStateOf("") }
    var marginText by remember { mutableStateOf("0") }
    var confirmRevert by remember { mutableStateOf(false) }
    var revertSeconds by remember { mutableIntStateOf(10) }

    suspend fun refresh() {
        val loaded = actions.loadDisplay()
        state = loaded
        if (loaded != null) {
            dpiText = loaded.effectiveDensity?.toString().orEmpty()
            marginText = (loaded.overscan?.left ?: 0).toString()
        }
    }

    LaunchedEffect(Unit) { refresh() }

    LaunchedEffect(confirmRevert) {
        if (!confirmRevert) return@LaunchedEffect
        revertSeconds = 10
        while (revertSeconds > 0 && confirmRevert) {
            delay(1_000L)
            revertSeconds--
        }
        if (confirmRevert) {
            confirmRevert = false
            actions.resetDisplayAll()
            refresh()
        }
    }

    if (confirmRevert) {
        AlertDialog(
            onDismissRequest = {
                confirmRevert = false
                scope.launch { actions.resetDisplayAll(); refresh() }
            },
            title = { Text("Keep display changes?") },
            text = { Text("Reverting automatically in ${revertSeconds}s if your TV looks wrong.") },
            confirmButton = {
                Button(onClick = { confirmRevert = false }) { Text("Keep") }
            },
            dismissButton = {
                TextButton(onClick = {
                    confirmRevert = false
                    scope.launch { actions.resetDisplayAll(); refresh() }
                }) { Text("Revert now") }
            },
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Display, overscan & DPI") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val s = state
                Text(
                    if (s == null) "Reading TV display..."
                    else "Size: ${s.effectiveSize ?: "—"} (physical ${s.physicalSize ?: "—"})\nDPI: ${s.effectiveDensity ?: "—"} · Overscan: ${s.overscan?.toArg() ?: "0,0,0,0"}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = {
                        scope.launch {
                            if (actions.setDisplaySize(1920, 1080)) {
                                refresh()
                                confirmRevert = true
                            }
                        }
                    }) { Text("1080p UI") }
                    FilledTonalButton(onClick = {
                        scope.launch {
                            actions.resetDisplayAll()
                            refresh()
                        }
                    }) { Text("Reset all") }
                }
                OutlinedTextField(
                    value = dpiText,
                    onValueChange = { dpiText = it.filter(Char::isDigit) },
                    label = { Text("DPI (72–640)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = marginText,
                    onValueChange = { marginText = it.filter { ch -> ch.isDigit() || ch == '-' } },
                    label = { Text("Uniform overscan margin (px)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                scope.launch {
                    var changed = false
                    val dpi = dpiText.toIntOrNull()
                    if (dpi != null && dpi != state?.effectiveDensity) {
                        changed = actions.setDisplayDensity(dpi) || changed
                    }
                    val margin = marginText.toIntOrNull()
                    if (margin != null && margin != (state?.overscan?.left ?: 0)) {
                        changed = actions.setOverscan(Overscan(margin, margin, margin, margin)) || changed
                    }
                    refresh()
                    if (changed) confirmRevert = true else onDismiss()
                }
            }) { Text("Apply") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

/** On Fire OS the row shows only while it's on, left from an older version, so it can be turned off (#356). */
internal fun fastAnimationsShown(tweaks: TvTweaks?) = tweaks?.fireOs != true || tweaks.animationScale == TvSettings.FAST

@Composable
private fun SwitchRow(title: String, state: String, checked: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    // The whole row toggles, not just the thumb: a bigger target, read as one switch by TalkBack.
    Row(
        Modifier.fillMaxWidth().toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onChange).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(state, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

@Composable
private fun ButtonRow(title: String, text: String, button: String, enabled: Boolean, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FilledTonalButton(onClick = onClick, enabled = enabled) { Text(button) }
    }
}

/** AdGuard is filled in; any other DoT hostname works too. */
@Composable
private fun DnsDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var host by rememberSaveable { mutableStateOf(TvSettings.ADGUARD) }
    val valid = Tweaks.isHostname(host.trim())
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(Copy.DNS_DIALOG.resolve()) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(Copy.DNS_TEXT.resolve())
                OutlinedTextField(
                    value = host,
                    onValueChange = { host = it },
                    label = { Text(Copy.DNS_FIELD.resolve()) },
                    singleLine = true,
                    isError = !valid,
                    supportingText = { if (!valid) Text(Copy.DNS_BAD.resolve()) },
                )
            }
        },
        confirmButton = { Button(onClick = { onConfirm(host.trim()) }, enabled = valid) { Text(Copy.DNS_CONFIRM.resolve()) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.screen_cancel)) } },
    )
}

/** [DeviceUi.busy] values that belong to this block. */
private val TWEAK_BUSY = Tweak.entries.map { it.name } + listOf(CLEARING, SCREENSHOT)
