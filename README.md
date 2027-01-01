<p align="center">
  <img src="docs/logo/cathode-banner.png" alt="Cathode" width="100%">
</p>

<h3 align="center">Clean, fast, power-user control for your smart TV — straight from your phone.</h3>

<p align="center">
  <img src="https://img.shields.io/badge/version-2.0.0-FF5430?style=flat-square" alt="Version 2.0.0">
  <img src="https://img.shields.io/badge/root-not%20required-1D1D24?style=flat-square" alt="No root">
  <img src="https://img.shields.io/badge/PC-not%20required-1D1D24?style=flat-square" alt="No PC">
  <img src="https://img.shields.io/badge/tracking-none-1D1D24?style=flat-square" alt="No tracking">
  <img src="https://img.shields.io/badge/license-GPL--3.0-FF5430?style=flat-square" alt="GPL-3.0">
</p>

---

**Cathode** is a lightweight, privacy-first companion app for **Google TV, Android TV, NVIDIA Shield, and Fire TV** over Wi-Fi ADB. No root, no laptop, no ads, and no telemetry.

> **Built on [Tellyscope](https://github.com/man15h/tellyscope)** (GPL-3.0). Cathode builds upon Tellyscope's rock-solid ADB foundation with a new visual identity and 2.0 features for multi-TV management, hardware diagnostics, automation, and power-user control.

---

## What Makes Cathode 2.0 Different

### New in Cathode 2.0

- **Wake-on-LAN & HDMI-CEC Input Switcher** — Remembers each TV's MAC address on first connect so you can wake sleeping TVs over UDP magic packets, plus one-tap **HDMI 1–4 / TV** switching and **HDMI-CEC active source** focus from the Remote.
- **Share-to-TV & 2-Way Clipboard Sync** — Share any URL from your phone's browser or apps directly to your TV via Android's Share Sheet, and paste phone clipboard text or pull your TV's clipboard from the Remote menu.
- **Display, Overscan & DPI Tuner** — Fix cropped screen edges on older TVs, switch UI rendering resolution (e.g. **1080p UI** preset for snappier 4K sticks), and adjust DPI — protected by a **10-second auto-revert safety timer**.
- **Time Machine (`.cathode` Profiles)** — Export a TV's debloat state, Private DNS, animation scale, launcher, and 3rd-party package IDs to a portable `.cathode.json` snapshot, preview diffs, and clone your exact setup onto another TV with full History undo.
- **Couch-Lock (Kid & Guest Mode)** — One-tap suspension (`pm suspend`) of Play Store and selected user apps that persists across app restarts and reverses cleanly with **Unlock**.
- **TV Routines & Multi-TV Broadcast** — Run multi-step routines (*Movie Night*, *Sleep Timer (30m)*, *Clean & Speed Up*) and broadcast actions (cache clearing, AdGuard Private DNS) across all online TVs at once.
- **Bluetooth & USB Storage Manager** — View bonded Bluetooth headphones/controllers with one-tap connect/disconnect, and safely eject mounted USB drives (`sm unmount`).
- **TV Health X-Ray & Logcat Snapshot** — Plain-English diagnostics for thermal throttling, temperatures, and foreground frame drops (`dumpsys thermalservice` / `gfxinfo`), plus a quick last-120-lines **Logcat** viewer right inside Advanced Monitor.

### Core Capabilities (Inherited from Tellyscope)

- **Zero-PC Wi-Fi ADB Discovery** — Auto-discovers TVs via LAN sweep and Android 11+ wireless debugging pairing codes, manages multiple TVs, and audits/revokes authorized ADB keys.
- **Safe Debloating & App Management** — Matches 330+ tested device lists (`tellyscope-devices`), warns about dependencies, disables system apps with `pm disable-user` (never `pm uninstall --user 0`), and supports split APK / `.apks` / `.xapk` / `.apkm` sideloading.
- **Launchers & Tweaks** — Swap home screens (Projectivy, FLauncher, AT4K, Monet), toggle ad-blocking Private DNS, speed up animations, clear app caches, and capture TV screenshots.
- **Remote, Pointer, Gamepad & Cast** — D-pad, touchpad, virtual UHID mouse and gamepad, Now Playing controls with YouTube search, streaming shortcuts, and phone-to-TV screen/audio casting over ADB.
- **Files & Interactive Shell** — Transfer, browse, open, and install files on the TV; run `adb shell` commands with confirmation prompts for state-changing commands.
- **Full Reversibility** — Every supported change is tracked in History with per-item Undo and one-tap Restore / Reset TV.

---

## Visual Style

Cathode uses a dedicated dark-first design system inspired by classic CRT broadcast consoles:

| Token | Hex | Role |
| --- | --- | --- |
| **Obsidian** | `#0D0D10` | Primary background & CRT bezel |
| **Graphite** | `#15151A` | Elevated hairline-bordered cards |
| **Off-White** | `#F4F4F6` | Crisp chassis typography & icons |
| **Signal Orange** | `#FF5430` | Primary action & glowing cathode dot |
| **Amber** | `#FFB547` | Status & warning highlights |

Dynamic wallpaper coloring is off by default so Cathode keeps its signature studio look across every Android device, with a matching crisp light theme included.

---

## Quick Start

1. On your TV, open **Settings → About** and press **OK** on **Build** (or device name on Fire TV) 7 times.
2. Open **Developer options** and enable **USB / ADB debugging**, plus **Network debugging** or **Wireless debugging**.
3. Open **Cathode** on your phone (Android 8.0+ on the same Wi-Fi network), select your TV, and approve the debugging prompt or enter the 6-digit pairing code.

---

## Roadmap

- [x] **Phase 1** — Cathode rebrand, Wake-on-LAN, HDMI-CEC inputs, Share-to-TV, clipboard sync, Display/Overscan/DPI tuner
- [x] **Phase 2** — `.cathode` Time Machine profiles, Couch-Lock, TV Routines, Multi-TV broadcast
- [x] **Phase 3** — Bluetooth & USB storage manager, TV Health X-Ray, Logcat snapshot
- [x] **Visual Refresh** — Cathode CRT icon set, Obsidian & Signal Orange theme, custom README
- [ ] **Phase 4** — Reverse Cast (*Peek & Listen*: TV → Phone audio & screen) and physical remote button remapper
- [ ] **Polish** — Home screen widgets, Quick Settings tiles, live logcat filtering, and scheduled maintenance

---

## Project Modules

| Module | Purpose |
| --- | --- |
| `:app` | Android phone UI (Kotlin, Jetpack Compose, Material 3 Expressive) |
| `:adb` | Pure Kotlin ADB layer built on Kadb + Cathode hardware/display/WoL helpers |
| `:receiver` | Lightweight Java receiver APK bundled in the `github` flavor for casting |
| `app/src/helper` | Ephemeral on-TV helpers for labels, keys, UHID input, and casting |
| `:cli` | Desktop smoke-test utility (not shipped) |

### Building Locally

You need the Android SDK (Platform 37) and Gradle (JDK 25 recommended for running all Kadb tests; JDK 17+ compiles `:app` and `:adb` cleanly).

```sh
# Compile both flavors
./gradlew :app:compileGithubDebugKotlin :app:compilePlayDebugKotlin

# Run Cathode unit tests
./gradlew :adb:test --tests "app.tellyscope.adb.WakeOnLanTest" --tests "app.tellyscope.adb.DisplayTunerTest" --tests "app.tellyscope.adb.HardwareHealthTest"
```

---

## Safety & Privacy

- **Disable, never delete system apps** — System apps use `pm disable-user`, reversible anytime via Undo or `pm enable`.
- **Protected package guardrails** — Boot-critical, Wi-Fi, keyboard, input, and WebView packages cannot be disabled.
- **No analytics, no ads, no accounts** — All TV control stays inside your local Wi-Fi ADB session.

---

## Credits & License

- **Cathode** is built on [**Tellyscope**](https://github.com/man15h/tellyscope) by [@man15h](https://github.com/man15h).
- Debloat lists originate from [tellyscope-devices](https://github.com/man15h/tellyscope-devices) / [cleanyourtv](https://github.com/Gathin23/cleanyourtv).
- Licensed under the [**GNU General Public License v3.0**](LICENSE). See [NOTICE](NOTICE) for third-party attributions.
