// SPDX-License-Identifier: GPL-3.0-only

package app.tellyscope.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import app.tellyscope.R
import app.tellyscope.ui.theme.CathodePalette
import app.tellyscope.ui.theme.SmallNumber

/**
 * Cathode 2.0 onboarding screen featuring the obsidian CRT emblem, signal-orange badge,
 * and a clean 3-step setup card deck.
 */
@Composable
fun WelcomeScreen(askLocalNetwork: Boolean, onContinue: () -> Unit, onSkip: () -> Unit) {
    Scaffold(
        bottomBar = {
            ActionBar {
                TextButton(onClick = onSkip) { Text(stringResource(R.string.welcome_skip)) }
                Button(onClick = onContinue) { Text(stringResource(R.string.screen_continue)) }
            }
        },
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PageMargin, vertical = 40.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    Modifier
                        .size(72.dp)
                        .clip(MaterialTheme.shapes.extraLarge)
                        .background(CathodePalette.Obsidian)
                        .border(1.dp, CathodePalette.Hairline, MaterialTheme.shapes.extraLarge),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painterResource(R.drawable.ic_launcher_foreground),
                        contentDescription = null,
                        Modifier.requiredSize(104.dp),
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(CathodePalette.SignalOrange))
                        Text(
                            "CATHODE 2.0",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = FontFamily.Monospace),
                            color = CathodePalette.SignalOrange,
                        )
                    }
                    Text(
                        "Take your TV back.",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                }
            }
            Text(
                "Debloat, cast, wake over LAN, switch HDMI inputs, tune overscan, lock down apps, and peek your TV screen — all from your phone. No root, no PC.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val deck = listOf(
                Triple("01", "Enable ADB on your TV", "Settings → About → press Build 7 times, then enable Network or Wireless debugging."),
                Triple("02", "Connect over Wi-Fi", "Cathode finds TVs automatically on your LAN — approve the prompt or enter the 6-digit code."),
                Triple("03", "Tune, automate & lock", "Debloat safely with Undo, swap launchers, clone .cathode profiles, and run Routines."),
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                deck.forEach { (num, title, body) ->
                    AppCard(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                            Text(
                                num,
                                style = SmallNumber.copy(fontFamily = FontFamily.Monospace),
                                color = CathodePalette.SignalOrange,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(title, style = MaterialTheme.typography.titleSmall)
                                Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            if (askLocalNetwork) {
                Text(
                    stringResource(R.string.permission_local_network_text),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
