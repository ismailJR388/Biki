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
- biki(4).apk (2026-12-24): Developer Profile system. Checks: profile UI
  looks exactly as biki(3) (same layout/cards/avatar fit-in-circle, no
  crop); Developer page shows live name/handle/title/bio from
  developer/profile.json; announcement empty shows no banner, non-empty
  shows banner; Featured songs list shows Starboy + Die For You, tapping
  one searches and plays it, no-result shows a toast not a crash; Discord/
  GitHub buttons open Alvi's links; offline reopen shows cached profile;
  editing profile.json on GitHub changes the page without app update.
  Version 1.0/103, installs over biki(3).
- biki(5).apk (2026-12-24): developer avatar circle crop. Checks:
  Developer page avatar fills the whole circle center-cropped like a
  social profile pic (no pale ring/gaps, no fit-inside square); App
  info developer row avatar same; new expanded picture is the bundled
  fallback; live profile.json avatar also circle-cropped; profile UI
  layout otherwise unchanged. Version 1.0/104, installs over biki(4).
- biki(6).apk (2026-12-24): cold-start fix. Checks: tap icon -> Biki logo
  splash appears almost immediately (no multi-second blank black screen);
  intro animation itself unchanged; home interactive noticeably sooner;
  installs over biki(5) with data intact; playback/background, profile,
  Developer page + featured songs still work. Version 1.0/105.
  Alvi to time cold start (force-stop, then launch) vs biki(5)'s ~6-7s.
- biki(7).apk (2026-12-25): Biki Floating player. Checks: Styles picker
  shows "Biki Floating" FIRST (before Flagship) with a preview card that
  shows the floating rounded cover on near-black; selecting it keeps
  title/artist, heart + chevron, minimal progress line (no waveform),
  plain white prev/play/next and download/playlist actions exactly as
  Flagship; cover is a big floating card with extra-round corners and a
  dim blurred glow of the same cover behind it on near-black; track
  change crossfades cover + glow, cover swipe works, pause settles the
  card smaller; no jank opening/closing or swiping (Pixel 6a); other
  styles (Flagship, Turntable, ...) unchanged. Version 1.0/106,
  installs over biki(6).
- biki(8).apk (2026-12-25): Biki Floating corrections. Checks: glow/blur
  covers the FULL screen with no hard edge near progress/buttons, darker
  gradient from progress area to bottom (player + Styles preview);
  lyrics show blurred cover-colour background with past/upcoming lines
  visible dimmed/blurred and active line bright (not black with only
  the sung line); Styles Edit button enabled for Biki Floating and the
  editor customises middle/menu/controls/bottom bar, cover page shows
  the floating card only. Version 1.0/107, installs over biki(7).
- biki(9).apk (2026-12-25): profile fixes. Checks: scratch card foil reads
  "SCRATCH · BIKI" repeating, no MOCHY text anywhere on profile/scratch
  surfaces; tapping the profile card opens Edit profile (username, profile
  picture, passcode), never Socials/"Official Biki only"; long-press card
  still opens profile switching; saving edit updates card name/photo.
  Version 1.0/108, installs over biki(8).
- biki(10).apk (2026-12-25): checks: Biki Floating cover same size playing
  and paused (paused size, no grow on play); home logo visibly slightly
  smaller and launcher icon mark smaller with more black margin, not
  cropped/distorted; Settings shows Theme card under App behaviour /
  Security & privacy, opens Theme page listing only Default selected/
  Applied, tapping it keeps current look, choice persists after restart,
  settings search "theme" finds it. Version 1.0/109, installs over biki(9).
- biki(11).apk (2026-12-25): Theme card design. Checks: Settings Theme
  card corner shows big fanned dark swatch chips (slate/plum/amber/teal/
  charcoal with hole) cropped by card edges, NOT the Customisation colour
  dots; small icon above "Theme" is overlapping swatch tabs, same size as
  other card icons; Customisation card unchanged; Theme card still opens
  Theme page with Default selected. Version 1.0/110, installs over biki(10).
- biki(12).apk (2026-12-25): Light theme. Checks: Theme page lists Default
  first, Light below with preview; selecting Light instantly re-skins
  Home/Search/Library/Profile/Settings/Player/Lyrics/dialogs (near-white
  bg, black text, light cards, bright mini player/nav, dark status icons,
  Rewrap text black, library numbers readable darker gray, progress line
  black played part with shadow under it); no white-on-white or black
  cards left; placement/mechanisms unchanged; switching back to Default
  restores exact previous look; choice persists after restart; data,
  playlists, liked songs untouched; no jank on switch/scroll.
  Version 1.0/111, installs over biki(11).
- biki(13).apk (2026-12-26): Light perfection. Checks: Light cold start
  gradients black->white slowly with logo fading white->black (never
  white-on-white), then intro as before; Default intro unchanged; home
  roll/hero has white blurry wash, no dark shade; home covers have soft
  shadow; no black gradient behind bottom bar, bar/mini player shadow
  visible; Playlists top is white only, playlist covers shadowed;
  Library + Profile option boxes shadowed minimally/premium; progress
  line/dot shadow exactly under the line; no jank. Version 1.0/112,
  installs over biki(12).
- biki(14).apk (2026-12-26): per-theme opening animation. Checks: Light
  cold start exactly as biki(13) (black->white gradient, logo white->black
  fade, then intro); Default cold start exactly pre-biki(13) (black
  backdrop, white logo visible the whole flight into home logo, no fade
  to white/black logo); switching theme and cold-starting each way shows
  its own animation; nothing else changed. Version 1.0/113, installs
  over biki(13).
- biki(14) extra checks: Light playlist detail cover gradient blends to
  white, title/meta readable, list area white; scrolling playlist up
  brings no dark gradient (top bar white); home roll page top/bottom
  shades white, no black gradient. Default unchanged.

- [ ] biki(14) aapt package is com.alvi.biki (no .debug suffix); installs fresh alongside old com.mochy.mochymusic.debug; launcher shortcuts open the app.

- [ ] biki(16) PREPARED, NOT compiled (hold until Alvi build order): Divine
  middle Dock-style selector animation on main dock selected pill, button
  placement/order/Search unchanged; dialogue/bottom sheets (version, About,
  Edit profile) background = page background colour with rim edge, clearly
  distinct, not blended; home hero KEEPS top-side black gradient, has NO
  black gradient band in middle, background colour plate stays, recommended
  cover lower edge gradient-blends into background colour. Version 1.0/115,
  package com.alvi.biki.
  Launcher icon = exact biki(13) logo (white on black, original
  proportions, same 88% size, no distortion/stroke/crop), app drawer
  check vs old Biki. icon side by side.

- [ ] biki(21) Material/Pop exact-match (Alvi biki(20): "still not even close"):
  no non-Claude blue glow/rim on cards/dock/covers; card colours assigned
  per Claude page/component (not hash cycle) with exact ink/secondary
  (orange/violet cards dark text where Claude specifies); scallop/badge
  icon chips; settings corner artwork recoloured; mini player Material
  violet / Pop white+orange; dock selected lilac/orange pill; Search wavy
  divider + 900 headings + exact field/mood cards; Library exact
  field/chips/cards/counts; Profile exact card/sheet (#211E27 Material),
  tiles/Modules/version; Home hero/Play/sections/covers/Rewrap; player
  cover/controls/progress/lyrics/sheets; Pop thick black border + hard
  shadow + sticker colours + dots on every surface, no Material glow leak;
  scroll/sheet/dialogue/menu/onboarding sweep; Default/Light/Fluid
  unchanged; placement/order/function unchanged. Version 1.0/120.

- [ ] biki(22) Material 3 Expressive dock rebuild (Alvi biki(21): dock
  mechanism not working; screenshot pill overlapped icons, label cut):
  Material ONLY uses M3ExpressiveDock; Default/Light/Pop/Fluid/module bars
  look and behave exactly as biki(21), original NavTab icon-only again.
  M3 order Home/Search/Library/Biki with exactly those labels (never
  "Your Library"/"Settings"); container 64dp, 20dp side margins, fully
  rounded, same bottom position/insets, mini player unmoved; Row 6dp
  padding; selected weight 1.9f vs 1f others; pill is selected item's own
  52dp fully-rounded background, never a separate offset indicator;
  selected filled 24dp icon + 8dp gap + 14sp ExtraBold one-line label,
  others outline icon only centred, Library download badge still works.
  Colours only from MaterialTheme.colorScheme (surfaceContainerHighest
  container, primary pill, onPrimary selected content, onSurfaceVariant
  other icons; violet = #37333D/#D0BCFF/#3C0091/#CBC3D7) and every
  Material palette re-tints the dock. Selected tab only from navigation
  route; tap animates weights with spring dampingRatio 0.7 /
  StiffnessMediumLow, label fade+expand / fade+shrink horizontally,
  pressed scale 0.92, light haptic on tab change; navigation, reselect
  scroll-to-top, Search double-tap and sideways drag pick all still work.
  At 360dp and 412dp widths all four tabs + fast tapping: no overlap, no
  cut label. Version 1.0/121, package com.alvi.biki, updates over
  biki(21) with data intact after permanent-key re-sign.

- [ ] biki(23) Material 3 Expressive 26-colour palette recolours whole app
  (Alvi biki(22): dock correct, colours mixing): Material ONLY, colour-only —
  navigation, playback, buttons, layouts, sizes, gestures, animations,
  saved settings, dock design/mechanism and Default/Light/Fluid/Pop look and
  behave exactly as biki(22). Root scheme is exactly
  m3ExpressiveColorScheme(saved materialAccent); picker circles/order/names
  are M3ExpressiveSwatches from the attached file, no invented/edited colour;
  selecting any of the 26 recolours instantly and survives restart.
  Role map everywhere: background surface/onSurface; search field + neutral
  cards surfaceContainerHigh/onSurface; unselected chips + dock bar
  surfaceContainerHighest/onSurface; dock pill + selected chip + main
  buttons primary/onPrimary; mini player + strongest card
  primaryContainer/onPrimaryContainer; second card
  secondaryContainer/onSecondaryContainer; banner/accent card
  tertiaryContainer/onTertiaryContainer; section titles + wavy line primary;
  avatar ring primaryContainer; unselected dock icons + subtitles
  onSurfaceVariant. Test Red, Mono, Yellow and Rust on Home, Search,
  Library, Profile, Settings, Theme page (Applied text/check/outline),
  mini player, full player, dialogs, bottom sheets, menus, switches,
  sliders, progress bars and system bars: NO violet/old fixed colour remains
  in Material chrome; album art and mood/genre tile colours stay fixed.
  Version 1.0/122, package com.alvi.biki, updates over biki(22) with data
  intact after permanent-key re-sign; public stays biki(10).

- [ ] biki(24) Pop theme only (Alvi biki(23) screenshot + 5 tasks):
  Default/Light/Fluid/Material look and behave exactly as biki(23);
  navigation/playback/button placement/order/function unchanged.
  Home hero (Pop): artwork + label/title + Continue/Play inside a rounded
  card with black border + hard shadow (same as dock) over the dotted
  selected-palette theme background; artwork blends smoothly inside the
  card to the exact theme background colour at 100% opacity at the image
  bottom edge, no seam/line above Recently Played, no old external
  gradient fade/blur band/line under the hero; Play pill coral #FF7A59
  with black border and black icon/text; carousel swipe/auto-advance/
  tap/play/resume still work; mini player/dock unmoved.
  Profile (Pop): same ticket card/layout/wavy side edge/vertical BIKI as
  Default; area behind card is dotted theme colour, not plain white;
  card white with black border + hard shadow like the bottom nav; side
  strip coral #FF7A59 with black BIKI; avatar/name/date/USR text black
  and readable; status bar icons dark/readable on the bright background;
  card tap/long-press/pull/recap still work.
  Settings header (Pop): visible extra space between title and search
  bar; when scrolled, solid theme-colour background behind the search
  bar, no blur/translucency; search function/placement otherwise same.
  Check more than one Pop palette (theme colour follows the palette;
  white/coral/black fixed). Version 1.0/123, package com.alvi.biki,
  updates over biki(23) with data intact after permanent-key re-sign;
  public stays biki(10).

- Rollback (2026-12-29): biki(25) discarded at Alvi's word ("biki 25e
  shobgulo design boshto hoye giyeche. biki 24 e latest hishebe rakho
  and biki 25 bad"). Source/design restored exactly to biki(24)
  (a565675); only versionCode 125 (was 123) so the restored build
  installs over installed biki(25) 124 without delete/data loss,
  versionName 1.0, package com.alvi.biki. Future builds base on
  biki(24) design. Public stays biki(10).

- biki(26) from restored biki(24) (biki25 discarded, its shared border
  change NOT reintroduced; AppThemes/bikiCardEffect untouched):
  Pop Summon speed dial hero sits in the same box as other Pop hero
  pages: rounded card, black border + hard shadow, collage clipped
  inside, dotted theme bg outside, title/Summon pill inside, gradient
  to exact Pop bg at card bottom, no full-bleed white fade; chevrons
  inside card; Summon tap/pill/animation still work; other themes'
  Summon hero full-bleed exactly as biki(24). Recently Played covers,
  dock and other Pop surfaces exactly as biki(24).
  Pop Customize page: every option box (Icons, Open font customizer,
  Cover rounding, customize-it slider, Playlist/Player/Home/Lyrics
  style cards, Blur/Element blur/Animation/Top bar/Bottom bar effect
  cards + their slider cards, lyrics toggles card, swipe cards,
  player-gesture card) has black outline + hard shadow like other Pop
  cards, shadow not clipped; layout/order/function unchanged; other
  themes' Customize page exactly as biki(24).
  Customize page has no Theme section (no heading/Biki/Fluid rows);
  Settings > Theme page still opens and theme switching still works.
  Cover rounding: fresh install / no saved value shows and uses 18px
  everywhere (Customize card, reset target, home covers); a saved
  user value is kept, not overwritten; slider still changes it.
  Version 1.0/126, package com.alvi.biki, updates over restored
  biki(24) with data intact after permanent-key re-sign; public
  stays biki(10).

- TEST biki(27) Pearmochy dock (Fluid motion theme ONLY, rollback
  biki(26) b4a402f intact): dock is Pear liquid glass — height 61,
  side 20, ends 14, icon 28, label 11 under icon (Home/Search/
  Library/Biki), white unlit, accent #2F8FFF lit, indicator pill
  #26FFFFFF, exact liquid_glass.agsl shader (blur 5, margin 20,
  liquidness 1, tintOpacity 0.18, splitting 1), outline off, shadow
  on, swell 0.04, rise 420ms stagger 18ms, press 220ms, pop 320ms.
  Button placement/order/function exactly biki(26): Home, Search,
  Library in capsule, Biki own circle; Search inside pill, no
  separate search/Explore/Mochy tab; tap, reselect, double-tap
  Search, drag-across-tabs and haptics all work; Library download
  badge still shows. Scroll fold: height 48, gap 10, spring
  stiffness 150 damping 0.8, folded mini player between circles,
  tap folded circle reopens; mini player placement/function
  otherwise unchanged. Other themes (Default/Light/Material/Pop)
  and every non-dock Fluid surface exactly biki(26). Version
  1.0/127, package com.alvi.biki, updates over biki(26) with data
  intact after permanent-key re-sign; public stays biki(10). If
  rejected, rollback is biki(26) design (b4a402f) untouched.

- ROLLBACK biki(27) discarded (2026-12-29): Alvi rejected the
  Pearmochy dock test ("eta vallagchena. puro jinishta baddao and
  biki 26 e last build rakho. 27 vanish"). FluidDock.kt restored
  byte-identical to biki(26) b4a402f, pear_liquid_glass.agsl
  deleted; all app code/design exactly biki(26), which is the
  last build. Only versionCode 128 (installs over biki(27)/127
  without delete/data loss), versionName 1.0, package
  com.alvi.biki; public stays biki(10).

## Clean release test (2.0 candidate, branch clean-release-test)
- [ ] Side-by-side install beside biki(26): package com.alvi.biki.clean, label Biki, version 2.0/200, current Biki/data untouched.
- [ ] Play Protect: note whether "App scan recommended" appears on first install.
- [ ] Merged manifest has none of: REQUEST_INSTALL_PACKAGES, MANAGE_EXTERNAL_STORAGE, WRITE_EXTERNAL_STORAGE, SYSTEM_ALERT_WINDOW, RECORD_AUDIO, REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, RECEIVE_BOOT_COMPLETED, ACCESS_LOCAL_NETWORK, CHANGE_WIFI_MULTICAST_STATE, FOREGROUND_SERVICE_CONNECTED_DEVICE, BLUETOOTH_ADMIN, POST_PROMOTED_NOTIFICATIONS.
- [ ] Core: launch, home/search/library/profile, playback + background, downloads to app folder, themes exactly biki(26).
- [ ] Disabled gracefully: in-app update opens browser releases; no custom storage folder row; floating lyrics stays off; recognition unavailable; no battery prompt row; background TV/phone link off.

## Remote update test
- [ ] v1.0/100 side-by-side install opens with no popup while update.json is disabled.
- [ ] Enabling update.json as 2.0/202 while test app is already open, then backgrounding and resuming it, shows Claude update page with no delete-old-APK warning or why sheet. (Defect caught 2026-12-29: fetch ran only once per process.)
- [ ] Back up my data opens Backup; What's new lists remote items; lead dev opens Developer Profile; Download opens browser; Later snoozes that id.
- [ ] Mandatory update has no Later and cannot be dismissed.

## Final Biki 2.0 icon sweep (2026-12-30)
- [ ] App Manager Modulepack, Sources, Module packs, Audio Quality streaming/download order: Biki Essentials pack/providers show Biki mark, no Mochy play-arrow icon anywhere (defect caught by Alvi screenshots 2026-12-30).
- [ ] YouTube red play icon rows in Audio Quality stay as-is; third-party module icons unchanged; GPL/Mochy credit text kept.
- [ ] Onboarding essentials rows, module page header/banner, player provider logo: Biki mark for essentials, original proportions, white on dark / ink on light.
