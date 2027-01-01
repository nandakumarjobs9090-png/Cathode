// SPDX-License-Identifier: GPL-3.0-only
package app.tellyscope.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.tellyscope.adb.HdmiInput
import app.tellyscope.adb.PeekFrame
import app.tellyscope.adb.RemapTrigger
import app.tellyscope.adb.RemoteKey
import app.tellyscope.adb.ReverseCast
import app.tellyscope.data.AppInfo
import app.tellyscope.data.ButtonRemap
import app.tellyscope.data.RemapTarget
import app.tellyscope.data.Routine
import app.tellyscope.ui.theme.CathodePalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Live TV → Phone "Screen Peek" monitor inside a Cathode obsidian CRT bezel, showing a glowing
 * signal-orange LIVE dot, latency/FPS readout, pause/resume, and quick TV mute control.
 */
@Composable
internal fun ReverseCastPeekDialog(
    peekFrame: suspend () -> PeekFrame?,
    onMuteTv: suspend () -> Boolean,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var frameBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var latencyMs by remember { mutableLongStateOf(0L) }
    var paused by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Connecting to TV display…") }
    val timestamps = remember { mutableStateListOf<Long>() }

    LaunchedEffect(paused) {
        if (paused) return@LaunchedEffect
        while (true) {
            val frame = peekFrame()
            if (frame != null) {
                val bmp = BitmapFactory.decodeByteArray(frame.pngBytes, 0, frame.pngBytes.size)
                if (bmp != null) {
                    frameBitmap = bmp.asImageBitmap()
                    latencyMs = frame.latencyMs
                    timestamps.add(frame.capturedAtMs)
                    while (timestamps.size > 8) timestamps.removeAt(0)
                    statusText = "LIVE"
                }
            } else {
                statusText = "Waiting for frame…"
            }
            delay(350L)
        }
    }

    val fps = ReverseCast.estimateFps(timestamps)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (!paused && statusText == "LIVE") CathodePalette.SignalOrange else MaterialTheme.colorScheme.outline)
                )
                Text("Screen Peek (TV → Phone)")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(MaterialTheme.shapes.medium)
                        .background(CathodePalette.Obsidian)
                        .border(1.dp, CathodePalette.Hairline, MaterialTheme.shapes.medium),
                    contentAlignment = Alignment.Center,
                ) {
                    val img = frameBitmap
                    if (img != null) {
                        Image(
                            bitmap = img,
                            contentDescription = "Live TV preview",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                        )
                    } else {
                        Text(statusText, style = MaterialTheme.typography.bodySmall, color = CathodePalette.MutedInk)
                    }
                }
                Text(
                    if (paused) "Paused · ${latencyMs}ms last frame"
                    else "${"%.1f".format(fps)} fps · ${latencyMs}ms latency · DRM video shows black",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = { paused = !paused }) {
                        Text(if (paused) "Resume" else "Pause")
                    }
                    FilledTonalButton(onClick = { scope.launch { onMuteTv() } }) {
                        Text("Mute TV")
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

/**
 * Dead/sponsor remote button capture and rescue rules.
 * Users press a button on their physical remote during a 5s listen window, then map it to
 * open an app, switch HDMI input, mute, toggle Ad-Block DNS, or run a Routine.
 */
@Composable
internal fun ButtonRemapperDialog(
    rules: () -> List<ButtonRemap>,
    watching: Boolean,
    onSetWatching: (Boolean) -> Unit,
    onCapture: suspend () -> RemapTrigger?,
    onSave: (ButtonRemap) -> Unit,
    onDelete: (String) -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onDismiss: () -> Unit,
    apps: List<AppInfo> = emptyList(),
    routines: List<Routine> = emptyList(),
) {
    val scope = rememberCoroutineScope()
    var list by remember { mutableStateOf(rules()) }
    var listening by remember { mutableStateOf(false) }
    var captured by remember { mutableStateOf<RemapTrigger?>(null) }
    var captureStatus by remember { mutableStateOf<String?>(null) }
    var pickApp by remember { mutableStateOf(false) }
    var pickRoutine by remember { mutableStateOf(false) }

    fun refresh() {
        list = rules()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Button Rescue & Remapper") },
        text = {
            Column(
                Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Active sponsor-app watcher", style = MaterialTheme.typography.bodyMedium)
                        Text("Intercepts mapped app launches while Cathode is connected.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(checked = watching, onCheckedChange = onSetWatching)
                }
                HorizontalDivider()
                Button(
                    enabled = !listening,
                    onClick = {
                        listening = true
                        captured = null
                        captureStatus = "Press a remote button on your TV now (5s)…"
                        scope.launch {
                            val trigger = onCapture()
                            captured = trigger
                            captureStatus = if (trigger != null) "Detected: ${trigger.displayName}" else "No button detected — try again."
                            listening = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (listening) "Listening (5s)…" else "Listen for remote button")
                }
                captureStatus?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                captured?.let { trig ->
                    Text("Map \"${trig.displayName}\" to:", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledTonalButton(onClick = {
                            onSave(ButtonRemap.fromTrigger(UUID.randomUUID().toString(), trig, RemapTarget.ToggleAdBlockDns()))
                            captured = null; captureStatus = "Saved rule."; refresh()
                        }) { Text("DNS") }
                        FilledTonalButton(onClick = {
                            onSave(ButtonRemap.fromTrigger(UUID.randomUUID().toString(), trig, RemapTarget.PressKey(RemoteKey.MUTE)))
                            captured = null; captureStatus = "Saved rule."; refresh()
                        }) { Text("Mute") }
                        FilledTonalButton(onClick = {
                            onSave(ButtonRemap.fromTrigger(UUID.randomUUID().toString(), trig, RemapTarget.SwitchInput(HdmiInput.HDMI_1)))
                            captured = null; captureStatus = "Saved rule."; refresh()
                        }) { Text("HDMI 1") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (apps.isNotEmpty()) FilledTonalButton(onClick = { pickApp = !pickApp; pickRoutine = false }) { Text("Pick app") }
                        if (routines.isNotEmpty()) FilledTonalButton(onClick = { pickRoutine = !pickRoutine; pickApp = false }) { Text("Pick routine") }
                    }
                    if (pickApp) {
                        apps.filter { it.enabled && it.opens }.take(10).forEach { app ->
                            TextButton(onClick = {
                                onSave(ButtonRemap.fromTrigger(UUID.randomUUID().toString(), trig, RemapTarget.OpenApp(app.packageName)))
                                captured = null; pickApp = false; captureStatus = "Mapped to ${app.label}."; refresh()
                            }) { Text(app.label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        }
                    }
                    if (pickRoutine) {
                        routines.forEach { routine ->
                            TextButton(onClick = {
                                onSave(ButtonRemap.fromTrigger(UUID.randomUUID().toString(), trig, RemapTarget.RunRoutine(routine.id, routine.name)))
                                captured = null; pickRoutine = false; captureStatus = "Mapped to ${routine.name}."; refresh()
                            }) { Text(routine.name) }
                        }
                    }
                }
                if (list.isNotEmpty()) {
                    HorizontalDivider()
                    Text("Saved rules", style = MaterialTheme.typography.labelLarge)
                    for (rule in list) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(rule.triggerLabel, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(rule.target.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Switch(checked = rule.enabled, onCheckedChange = { onToggle(rule.id, it); refresh() })
                            TextButton(onClick = { onDelete(rule.id); refresh() }) { Text("Del", color = Color(0xFFFF6B6B)) }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}
