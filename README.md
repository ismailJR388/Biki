<div align="center">

# Biki.

**A free and open-source music player for Android.**

Two black ovals and a little sparkle — that's the Biki. mark.
The name comes from the Japanese word *hibiki* (響き), meaning "echo".

[![Discord](https://img.shields.io/badge/Discord-Join%20biki%20bar-5865F2?logo=discord&logoColor=white)](https://discord.gg/WbRCTPpJR)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL--3.0-blue.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-8.0%2B-green.svg)](#building)

</div>

---

## What is Biki.?

Biki. is a sleek, modern music player for Android — online and offline,
packed with features, and it doesn't collect your data. It's Alvi's own
fork of the open-source [Mochy Music](https://github.com/realidkroo/Mochy-Music),
rebranded and customized with its own name, logo, mascot and community links,
while keeping everything that makes the original great.

Current version: **1.0** (first launch).

## Features

- 🎵 Online streaming + fully offline local playback
- 🎨 Beautiful, customizable player with multiple skins and themes
- 📝 Synced lyrics with a floating lyrics island
- 🧩 Module system — extend the app with modules you add yourself
- 👤 Profiles, stats and yearly recap cards
- 🎧 Discord rich presence, Last.fm / ListenBrainz scrobbling
- 📺 TV mode and phone-to-TV control
- 🌍 Many languages included

## Community

- 💬 **Discord (biki bar):** https://discord.gg/WbRCTPpJR
- 🐛 **Reviews, bugs & ideas (Users Playground):**
  [GitHub Issues](https://github.com/ismailJR388/Biki/issues) — open for everyone,
  free to post.

## Repository layout

| Folder | What's inside |
| --- | --- |
| `app/` | The main Android app (Kotlin + Jetpack Compose) |
| `assets/` | Images, screenshots and other assets |
| `modules/` | Module system code |
| `providers/` | Music/lyrics providers |
| `docs/` | Documentation |
| `fastlane/` | Store metadata and screenshots |
| `tools/` | Helper tools |
| `scripts/` | Build/helper scripts |

> Note: binary asset files (images etc.) are being uploaded separately —
> see [BINARY-ASSETS.md](BINARY-ASSETS.md) for the current list.

## Building

Requirements: JDK 21, Android SDK (compileSdk/targetSdk 37), NDK 27, CMake 3.22.1.

```bash
./gradlew :app:assembleArm64FossDebug
```

## Credit & license

Biki. is a fork of **[Mochy Music](https://github.com/realidkroo/Mochy-Music)**
by realidkroo and its contributors. All original credit and license notices
are kept intact. The changes made in this fork are listed in
[CHANGES.md](CHANGES.md).

Licensed under the **GNU General Public License v3.0** — see [LICENSE](LICENSE).
Biki. is free software and will stay free.
