# Biki. QA checklist

Run through this on every build. Packaging checks (compile, signature, badging)
are not runtime proof; mark each item verified / not verified plainly.
Delivery naming: biki(<edition>).apk. Visible version stays 1.0 until Alvi
says to change it; versionCode increments every build so updates install over
the previous build without data loss.

## Defects Alvi has caught (regression checks)

1. **Mochy branding left in app** (caught 2026-12-23, 6 screenshots):
   - Onboarding says "I'm new to Biki" / "I've used Biki before", modulepack
     text says Biki, never Mochy.
   - "biki stuff", "Join biki bar!", "Biki Essentials Pack" (incl. already
     installed pack names remapped at display time).
   - Every window corner/header mark is the Biki mark: home top-left,
     settings top-left, profile card top-left, version card, App Manager
     Mode card, bottom-nav right tab.
   - Profile card vertical strip reads "BIKI BIKI", evenly filling the edge.
   - No user-visible "Mochy/mochy/MOCHY" anywhere (grep resources + code);
     leftovers only: package/class/internal IDs, .mochypck format, download
     folder names, LICENSE/original credits, mochy.fun/dev endpoints.
2. **Launcher icon cropped** (caught 2026-12-23, app drawer screenshot):
   - Icon under circle and squircle masks shows the whole mark, nothing cut
     (proof: ~/workspace/biki/final-logo/biki-icon-circle-preview.png).
3. **Version** (caught 2026-12-23): versionName 1.0 everywhere; version card
   "1.0 /first launch", no "10 Beta /10.5.0"; versionCode higher than the
   previous delivery.
4. **Mascot** (caught 2026-12-23): no anime girl anywhere; robot character
   in the same frame/crop each spot (box pose module store/onboarding,
   phone pose join card, headphones pose elsewhere), background removed,
   cream jacket intact.
5. **In-app logo distorted** (caught 2026-12-24, 4 screenshots): every
   in-app mark matches the original logo proportions — two wide
   horizontal/diagonal ovals (bigger top oval ratio ~1.32, smaller bottom
   oval ratio ~1.50, bottom oval right-shifted, gap between ovals) +
   sparkle at right (~1.0 ratio). Never squeezed tall/narrow like a
   figure-8, sparkle never tiny. Check: home corner, bottom nav, profile
   card, version sheet large mark, settings corner, notification/media
   small icon while playing, splash. Transparent background in-app
   (white on dark, black on light), no square box. Proof:
   ~/workspace/biki/final-logo/biki-inapp-logo-proof.png.
6. **Upstream update prompt** (caught 2026-12-24): no "Biki 10.5.0 is out"
   notification, no "New update! 10.5.0 / UPDATE NOW" in version sheet, no
   home update prompt, no nightly/downgrade offer. "Check for update"
   reports up to date. Module/pack updates still work.

## Core flows (phone, Pixel 6a)

- Installs as update over previous biki(<n>).apk, library/data intact.
- Launch, home loads, search finds a song, play/pause, queue, lyrics,
  download, settings open, background playback + media notification
  (Biki mark top-left of the card), profile screen, module store.
- Launcher icon + name "Biki." in app drawer; original Mochy untouched.

## Build log

- biki(1).apk (2026-12-23): full rebrand. Alvi verified playback/background;
  caught defects 5 and 6 above.
- biki(2).apk (2026-12-24): logo re-traced at original proportions in all
  mark drawables + splash/launch intro; non-square mark containers squared;
  upstream self-update disabled (central gate + launch check + version
  sheet + legacy updater). Verified without device: proof image ratios,
  grep for old path, aapt badging, sha256. Not verified: on-device
  rendering (Alvi's check: home corner, bottom nav, profile, notification
  while playing, version sheet shows no 10.5.0 update).
- biki(3).apk (2026-12-24): Alvi confirmed biki(2) perfect. Checks added:
  App info shows only Alvi (@alvi_onto), avatar whole picture inside round
  frame with NO crop top/bottom/sides; no Roo/key/vivizzz/Mostafa/And more/
  cool contributors; GPL card + credit line present. No Store card/screen
  anywhere; Modules screen + installed modules still open. No Socials tile/
  row/category/collaborate entry. Join biki bar tap opens discord.gg/WbRCTPpJR,
  never upstream Discord. Support tile opens github.com/ismailJR388/Biki;
  Users Playground tile opens .../Biki/issues; no "Developer playground"
  text. Version 1.0/102, installs over biki(2).
