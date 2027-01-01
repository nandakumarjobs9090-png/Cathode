<p align="center">
  <img src="docs/logo/cathode-hero.svg" alt="Cathode 2.0 — Take your TV back." width="100%">
</p>

<h2 align="center">Your TV shipped with ads, bloat, and dead sponsor buttons.<br>Take it back in 30 seconds — from your phone.</h2>

<p align="center">
  <a href="https://github.com/nandakumarjobs9090-png/Cathode/releases/latest/download/Cathode-2.0.0.apk">
    <img src="https://img.shields.io/badge/%E2%AC%87%EF%B8%8F_DOWNLOAD_APK-Cathode_v2.0.0-FF5430?style=for-the-badge&logo=android&logoColor=white" alt="Download Cathode v2.0.0 APK" height="42">
  </a>
  &nbsp;
  <a href="https://github.com/nandakumarjobs9090-png/Cathode/releases/latest">
    <img src="https://img.shields.io/badge/Releases-GitHub-1D1D24?style=for-the-badge&logo=github&logoColor=white" alt="GitHub Releases" height="42">
  </a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/no%20root-required-15151A?style=flat-square" alt="No root">
  <img src="https://img.shields.io/badge/no%20PC-required-15151A?style=flat-square" alt="No PC">
  <img src="https://img.shields.io/badge/tracking-zero-15151A?style=flat-square" alt="Zero tracking">
  <img src="https://img.shields.io/badge/auto--update-GitHub%20Releases-FF5430?style=flat-square" alt="Auto-update">
  <img src="https://img.shields.io/badge/license-GPL--3.0-15151A?style=flat-square" alt="GPL-3.0">
</p>

<p align="center">
  <img src="docs/logo/cathode-demo.gif" alt="Cathode 2.0 Feature Showcase" width="100%">
</p>

---

### Before vs. After Cathode

| Stock Smart TV | With **Cathode 2.0** |
| --- | --- |
| Banner ads & sponsored rows everywhere | **Debloated + Private DNS ad-blocking** in 1 tap |
| TV falls asleep and disappears from Wi-Fi | **Wake-on-LAN** magic packet wakes it straight from your phone |
| Cropped edges & sluggish 4K home UI | **Display / Overscan / DPI Tuner** with **10s auto-revert safety** |
| Useless Netflix / Prime / Freevee button | **Button Rescue & Remapper** hijacks it for apps, HDMI, DNS, or Routines |
| Setting up a second TV takes an hour | **`.cathode` Time Machine** clones your exact setup in one pass |
| Guests or kids mess with your Store & apps | **Couch-Lock** suspends Store & selected apps in 1 tap |
| No idea why 4K playback is stuttering | **Health X-Ray** checks thermals, frame drops & Logcat/Connections |

---

## Everything Inside Cathode 2.0

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>Remote & Control</h3>
      <ul>
        <li><strong>Obsidian hardware-style Remote</strong> with D-pad, Touchpad, UHID Mouse & Gamepad</li>
        <li><strong>Dedicated HDMI 1–4 / TV chip strip</strong> + HDMI-CEC wake/focus</li>
        <li><strong>Wake-on-LAN</strong> (auto-captures TV MAC on first connect)</li>
        <li><strong>Share-to-TV</strong> — share any URL from your phone straight to your TV</li>
        <li><strong>2-Way Clipboard Sync</strong> — paste to TV or copy TV clipboard</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>Power-User & Safety</h3>
      <ul>
        <li><strong>330+ tested debloat lists</strong> (<code>pm disable-user</code>, never deletes system apps)</li>
        <li><strong>Screen Peek (TV → Phone)</strong> live ADB preview inside a CRT bezel + Mute TV</li>
        <li><strong>Button Rescue & Remapper</strong> with <code>getevent</code>/<code>logcat</code> capture & watcher</li>
        <li><strong>.cathode Time Machine</strong> export/clone snapshots with full diff preview</li>
        <li><strong>Couch-Lock (Kid & Guest Mode)</strong> via reversible <code>pm suspend</code></li>
      </ul>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>Diagnostics & Hardware</h3>
      <ul>
        <li><strong>TV Health X-Ray</strong> — thermal throttling, temps & <code>gfxinfo</code> frame drops</li>
        <li><strong>Bluetooth & USB Storage Manager</strong> — connect headsets & safely eject drives</li>
        <li><strong>Logcat & Telemetry Audit</strong> — level filter (All / Warn+ / Error), search & active outbound connections</li>
        <li><strong>Interactive <code>adb shell</code></strong> with confirmation before state changes</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>Automation & Polish</h3>
      <ul>
        <li><strong>TV Routines</strong> — <em>Movie Night</em>, <em>Sleep Timer (30m)</em>, <em>Clean & Speed Up</em></li>
        <li><strong>Multi-TV Broadcast</strong> — clear caches or apply AdGuard DNS across all online TVs</li>
        <li><strong>Quick Settings Tile & Home Screen Widget</strong> for 1-tap launch</li>
        <li><strong>Theme Switcher</strong> — Cathode Dark, Cathode Light, System, or Match Wallpaper</li>
        <li><strong>Built-in Auto-Updater</strong> — checks <code>Cathode/releases</code> automatically</li>
      </ul>
    </td>
  </tr>
</table>

---

## One-Click Install & Auto-Updates

1. Tap **[Download Cathode v2.0.0 APK](https://github.com/nandakumarjobs9090-png/Cathode/releases/latest/download/Cathode-2.0.0.apk)** on your Android phone (Android 8.0+).
2. Open the APK to install.
3. **Automatic Updates:** Cathode checks [`nandakumarjobs9090-png/Cathode/releases`](https://github.com/nandakumarjobs9090-png/Cathode/releases) every 30 minutes (toggleable in Settings) and notifies you with a direct download button whenever a new version ships.

### Connecting Your TV (30 Seconds)

1. On your TV: **Settings → About → press OK on Build** (or device name on Fire TV) **7 times**.
2. Open **Developer options** and turn on **ADB / USB debugging**, plus **Network debugging** or **Wireless debugging**.
3. Open **Cathode** on the same Wi-Fi, tap your TV, and approve the prompt (or enter the 6-digit pairing code).

---

## Cathode Design System

| Swatch | Color | Hex | Usage |
| --- | --- | --- | --- |
| ![#0D0D10](https://placehold.co/16x16/0D0D10/0D0D10.png) | **Obsidian** | `#0D0D10` | CRT bezel background & splash |
| ![#15151A](https://placehold.co/16x16/15151A/15151A.png) | **Graphite** | `#15151A` | Hairline-bordered studio cards |
| ![#F4F4F6](https://placehold.co/16x16/F4F4F6/F4F4F6.png) | **Off-White** | `#F4F4F6` | Crisp chassis typography & icons |
| ![#FF5430](https://placehold.co/16x16/FF5430/FF5430.png) | **Signal Orange** | `#FF5430` | Primary actions, live pulse dot & logo beam |
| ![#FFB547](https://placehold.co/16x16/FFB547/FFB547.png) | **Amber** | `#FFB547` | Connecting pulse & warnings |

---

## Built for Safety & Privacy

- **Zero accounts, zero ads, zero telemetry.** Everything runs directly between your phone and TV over Wi-Fi ADB.
- **Reversible by default.** System apps are only ever disabled (`pm disable-user`), protected boot/Wi-Fi/input packages cannot be touched, and every supported change goes into **History** with Undo.
- **Honest Screen Peek note:** Live TV → Phone **Screen Peek** pulls PNG frames over ADB so it works universally on stock TVs with zero extra apps installed (DRM-protected video renders black). Native 60fps H.264 + `AudioPlaybackCapture` headphone audio requires a TV-side receiver upgrade on Android 10+.

---

## Building from Source

```sh
# Compile both flavors
./gradlew :app:compileGithubDebugKotlin :app:compilePlayDebugKotlin

# Build installable APK
./gradlew :app:assembleGithubDebug

# Run Cathode unit tests
./gradlew :adb:test --tests "app.tellyscope.adb.WakeOnLanTest" --tests "app.tellyscope.adb.DisplayTunerTest" --tests "app.tellyscope.adb.HardwareHealthTest" --tests "app.tellyscope.adb.ButtonRemapperTest" --tests "app.tellyscope.adb.ReverseCastTest"
```

---

## Contributors

- **Nandakumar Alagu** ([@nandakumarjobs9090-png](https://github.com/nandakumarjobs9090-png)) — Creator & Maintainer
- **Antigravity** — Architecture, UI redesign, Phase 1–4 implementation & CI automation

## Attribution & License

- **Cathode** is built on [**Tellyscope**](https://github.com/man15h/tellyscope) by [@man15h](https://github.com/man15h).
- Device debloat lists come from [tellyscope-devices](https://github.com/man15h/tellyscope-devices) / [cleanyourtv](https://github.com/Gathin23/cleanyourtv).
- Licensed under the [**GNU General Public License v3.0**](LICENSE). See [NOTICE](NOTICE) for full third-party credits.
