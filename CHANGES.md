# Changes in this fork (Biki.)

Biki. is a personal fork of [Mochy Music](https://github.com/realidkroo/Mochy-Music)
by realidkroo, used under the GNU General Public License v3.0 (see LICENSE).
All original credit and license notices are kept intact, and this fork remains free.

Changes made on 2026-12-23:
- App name changed from "Mochy" to "Biki." (main and debug app_name.xml).
- Launcher icon replaced with the Biki. logo (two black ovals + four-point sparkle
  on white): adaptive icon foreground/monochrome PNGs, legacy mipmap densities,
  and the play-store icon. Adaptive icon background set to white.
- Final logo is the updated version chosen 2026-12-23 evening (bigger top oval,
  smaller bottom oval, smaller sparkle on the right).
- Build-only tweak: compileSdkMinor = 0 added next to compileSdk = 37 in a few
  module build files so the locally installed android-37.0 platform resolves.
- No features, UI, or package name changed.

Changes made on 2026-12-23 (v1.0 rebrand pass):
- Version set to 1.0 (versionCode 100) for Biki.'s first launch; version card
  shows "1.0 /first launch" instead of "10 Beta /10.5.0".
- All user-visible "Mochy" branding replaced with "Biki" across string resources
  (all locales) and hardcoded UI text, including onboarding, settings, module
  store/manager (pack names like "Mochy Essentials Pack" are remapped to
  "Biki Essentials Pack" at display time). Package/class names, the .mochypck
  pack format, download folder names, LICENSE and original author credits are
  unchanged.
- In-app logo glyph replaced everywhere (home, bottom nav, App Manager, version
  card, share cards, splash/launch intro, notification small icon, widgets,
  share footer) with the transparent-background Biki. mark (white on dark,
  black on light); no square background behind the in-app logo.
- Launcher icon regenerated with safe-zone padding (mark ~58% of canvas) so it
  is not cropped by circular/squircle masks; white background kept.
- Anime mascot replaced everywhere with Alvi's pink/mint TV-face robot character
  (box pose: modulepack onboarding/module store; phone pose: join/social/welcome/
  TV/onboarding rig; headphones peace pose: terms/donate/alternate icon), same
  frames and crop amounts as the originals, transparent background.
- Watermark/marquee text ("MOCHY" profile card strip, ID card, recap, donate,
  welcome curtain, profile giant text) changed to "BIKI" with spacing rebalanced.
- Delivery naming rule (Alvi, 2026-12-23): versionName stays 1.0 until he says
  to change it; delivery files are named biki(<edition>).apk — this build is
  biki(1).apk; versionCode keeps incrementing so updates install in place.

Changes made on 2026-12-24 (biki(2).apk):
- In-app logo mark re-traced from the approved logo at its original
  proportions (the previous vector was squeezed tall/narrow in-app);
  all mark drawables, splash/launch intro and notification icon updated,
  non-square mark containers squared. Launcher icon unchanged.
- Upstream self-update disabled: no update notification/prompt, version
  sheet reports up to date, no nightly/downgrade offer. Version stays 1.0
  (versionCode 101) until the owner says otherwise. Module/pack updates
  are unaffected.
- QA-CHECKLIST.md added beside the source with regression checks.

Changes made on 2026-12-24 (biki(3), Alvi's customization list):
- Developer section: upstream people removed from App info; single developer
  profile Alvi (@alvi_onto) with his picture shown whole inside the round
  frame (no crop). GPL-3.0 license card/text kept, with a plain credit line
  "Based on the open-source Mochy Music (GPL-3.0)".
- Module Store removed (FeedUrl empty, store cards/catalog entry gone);
  installed and manually added modules keep working via Modules/App Manager.
- Socials removed: it requires the official-build server signature
  (HMAC key not in public code), so it cannot work in a fork without
  bypassing server auth. Entry points removed (profile tile, profile
  quick sheet, playlist collaborate, search users category).
- Join biki bar: DiscordUrl constant blank until Alvi's server invite
  exists; tapping opens Alvi's Biki Discord invite.
- Support the project opens https://github.com/ismailJR388/Biki;
  Developer playground renamed Users Playground, opens GitHub Issues
  (reviews/bugs for everyone). GitHub owner/repo live in one place:
  GithubOwner/GithubRepo in core/updater/GithubUpdates.kt.
- Upstream donate links/prompts and personal social links removed/blanked.
- versionName stays 1.0, versionCode 102.

Changes made on 2026-12-24 (biki(4), Developer Profile system):
- Developer page is now live-synced from developer/profile.json in the
  GitHub repo (ismailJR388/Biki): name, handle, title, bio, avatar,
  Discord/GitHub links, optional announcement banner, and featured songs
  (tap to search + play). Editing that one file on GitHub updates every
  user's app with no app update. Cached copy shows offline; bundled seed
  profile is the first-run fallback. Profile UI unchanged in style/layout.
- App info developer row shows the same live name/handle/title/avatar
  (whole picture inside the round frame, no crop).
- developer/README.md explains how to edit profile.json.
- versionName stays 1.0, versionCode 103.

Changes made on 2026-12-24 (biki(5), developer avatar circle crop):
- Developer avatar now fills the circular frame center-cropped
  (ContentScale.Crop + circle clip), like a social-platform profile
  picture, on the Developer page and the App info developer row.
  Replaces the previous whole-picture fit-inside-circle style, at
  Alvi's request, with his slightly expanded picture as the new
  bundled fallback (dev_alvi.jpg). Live avatarUrl from profile.json
  gets the same circle-crop treatment. Everything else unchanged.
- versionName stays 1.0, versionCode 104.

Changes made on 2026-12-24 (biki(6), cold-start fix):
- Alvi reported ~6-7s blank/black screen before the launch animation even
  appears. Causes found: (1) shipped builds were debuggable, so ART ignored
  the baseline profile and JIT-compiled the huge Compose/Hilt graph on every
  cold start; (2) none of the 50 launcher icon aliases carried the splash
  theme, so the system showed a plain black window instead of the Biki mark
  while the process started; (3) the intro waited up to 2.5s for
  "essentials" including artwork palette loading; (4) storage cleanup ran
  synchronously in Application.onCreate.
- Fixes: debug build type is now non-debuggable + profileable (same .debug
  package suffix and signing key, updates install in place); every launcher
  alias gets Theme.App.Starting (anime aliases Theme.App.Starting.Icon) so
  the logo splash shows immediately on tap; essentials timeout 2.5s -> 1s
  and splash-gone timeout 1.5s -> 0.6s (animation itself unchanged);
  dynamic-theme palette loading no longer gates the intro; storage cleanup
  deferred until after the intro. Developer profile.json fetch was already
  off the startup path (only on Developer page open, cached first).
- versionCode 105, versionName stays 1.0.
- biki(6) is additionally a release-variant build (R8 minify + resource
  shrink, non-debuggable) signed with the same debug key and keeping the
  .debug package suffix, so it installs as an update over biki(5) with data
  intact while running at release speed like the original Mochy.
- Launcher icon inverted (Alvi approved 2026-12-24): white Biki mark on
  black background (adaptive foreground white, background #000000, legacy
  mipmaps + play-store icon inverted), same proportions/safe-zone padding,
  circle/squircle preview verified not cropped. In-app logos unchanged.

Changes made on 2026-12-25 (biki(7), Biki Floating player):
- New player style "Biki Floating", FIRST in the Styles selector (before
  Flagship). It is the flagship player with every control untouched
  (title/artist, heart + chevron, minimal progress line, plain white
  prev/play/next, download/playlist actions) and only the cover changed:
  a big floating rounded card (30dp corners, 20dp side inset) over a
  near-black background with a soft, dimmed, blurred glow of the same
  cover behind it. Existing styles unchanged.
- Glow uses a pre-blurred cached bitmap and a transform-only layer, so
  no per-frame blur; it crossfades/swipes with the cover carousel and
  fades with sheet/lyrics progress. Pause shrink/settle, cover swipe,
  canvas and zoom options behave like the Squared style.
- versionCode 106, versionName stays 1.0. Same package/signer and
  non-debuggable + profileable config as biki(6).

Changes made on 2026-12-25 (biki(8), Biki Floating corrections from Alvi's screenshots):
- Background blur no longer ends abruptly near the progress/buttons: the
  cover's dimmed blurred glow now covers the full screen height in the
  player and the Styles preview, deepening into a smooth dark gradient
  from the progress/button area down to the bottom edge.
- Lyrics fixed: the glow stays up behind the lyrics (slightly stronger,
  gradient eased) instead of fading to black, so resting/upcoming lines
  soft-light onto the cover-colour backdrop and stay visible dimmed/
  blurred with the sung line bright, like the other styles. Previously
  the black backdrop made every non-active line invisible.
- Edit enabled for Biki Floating like the other styles: it opens the
  full editor (middle, menu, controls/transport, bottom bar customise
  as the flagship's; cover page holds the floating card with its
  zoom/canvas options, backdrop stays the cover glow).
- versionCode 107, versionName stays 1.0. Same package/signer and
  non-debuggable + profileable config as biki(7).

Changes made on 2026-12-25 (biki(9), profile fixes from Alvi's screenshots):
- Scratch card foil text "SCRATCH · MOCHY" -> "SCRATCH · BIKI" (last visible
  MOCHY text in profile/scratch surfaces; license/credits untouched).
- Profile card tap no longer opens Socials: it opens the Edit profile sheet
  (username / profile picture / passcode) instead. The Socials morph host
  is no longer composed on the profile screen; long-press profile switching
  and other navigation unchanged.
- versionCode 108, versionName stays 1.0. Same package/signer and
  non-debuggable + profileable config as biki(8).
- Home screen logo slightly smaller at Alvi's request: 34dp -> 30dp
  (~12%), proportions/background unchanged.

Changes made on 2026-12-25 (biki(10), Alvi's 3 issues):
- Biki Floating cover size is now constant: it stays at the paused size
  (0.94 scale) while playing too, no grow/shrink on play/pause.
- Home logo slightly smaller again (in-app home mark 30dp -> 28dp, ~18%
  under the original 34dp) and the launcher/home-screen icon mark scaled
  to 88% (adaptive foreground/monochrome + legacy mipmaps), proportions
  exact, after Alvi said biki(9)'s shrink was not visible.
- Theme system: Settings grid gains a full-width Theme card under
  App behaviour / Security & privacy (styled like Customisation) opening
  Settings > Theme with readymade whole-app themes. Only Default ships
  for now (current black-and-white look, selected). Architecture:
  BikiThemeTokens palette + LocalBikiTheme + persisted appTheme choice;
  MochyTheme applies the chosen tokens whole-app. Next theme (bright)
  adds one token entry; switching never touches music/data.
- versionCode 109, versionName stays 1.0. Same package/signer and
  non-debuggable + profileable config as biki(9).

Changes made on 2026-12-25 (biki(11), Theme card design):
- Theme settings card now has its own artwork (Alvi-approved mockup):
  big fanned dark colour-swatch chips (slate blue, dark plum, dark amber,
  deep teal, charcoal front chip with swatch hole) cropped by the card
  edges, replacing the copied Customisation colour-dots artwork.
- Small icon above "Theme" is now an overlapping swatch-tabs outline icon
  (new drawable theme_swatches, same size/stroke style as other card
  icons); settings category catalog uses it too. Customisation card
  unchanged.
- versionCode 110, versionName stays 1.0. Same package/signer and
  non-debuggable + profileable config as biki(10).

Changes made on 2026-12-25 (biki(12), Light theme):
- New readymade **Light** theme in Settings > Theme, below Default:
  near-white background, black text, gray secondary, light cards/pills,
  pastel settings artwork, bright mini player and bottom nav, dark
  status-bar icons. No layout/placement/mechanism changes; Default
  unchanged; switching is instant, persisted, data untouched.
- Implementation: Light BikiThemeTokens (light Material scheme) plus a
  snapshot palette state; legacy hardcoded monochrome colours across the
  UI now read ink/paper/neutral helpers that reproduce Default exactly
  and invert in Light. Shadow colours stay black so elevation reads on
  white. Rewrap banner text turns black on its lightened gradient.
- versionCode 111, versionName stays 1.0. Same package/signer and
  non-debuggable + profileable config as biki(11).

Changes made on 2026-12-26 (biki(13), Light theme perfection):
- Intro (Light only): backdrop gradients slowly black -> white and the
  logo crossfades white -> black during it, then the intro animation runs
  as before. Default intro unchanged.
- Home hero/roll: Light scrim is a white blurry wash that mixes into the
  page (no dark shade). Home cover cards get a minimal premium shadow.
- Bottom chrome: black gradient behind the bar removed in Light (scrim
  tint now follows the theme paper); the bar/mini player carry their own
  soft shadow.
- Playlists/collection pages: top dark gradient removed in Light, only
  white; playlist covers get a soft shadow.
- Library option boxes (Songs/Playlists/Albums/Artists/Recently added/
  Liked/pinned) and Profile option boxes (settings, stats, version,
  Biki bar, others) get minimal premium shadows in Light.
- Progress line/dot get an exactly-aligned soft shadow in Light.
- All shadows are one cheap dropShadow/drawLine, Light only; Default,
  placement and mechanisms unchanged.
- versionCode 112, versionName stays 1.0. Same package/signer and
  non-debuggable + profileable config as biki(12).

Changes made on 2026-12-26 (biki(14), per-theme opening animation):
- Light opening animation unchanged from biki(13): black -> white
  gradient, logo crossfades white -> black, then intro as before.
- Default/Dark opening animation restored to the exact pre-biki(13)
  mechanism: black backdrop, white mark throughout (the biki(13) fade
  colour was also applied in Default, turning the mark black on black);
  no theme fade runs in Default. Nothing else changes.
- versionCode 113, versionName stays 1.0. Same package/signer and
  non-debuggable + profileable config as biki(13).
- biki(14) also: Light playlist detail header cover gradient blends into
  white (page background/accent white in Light, sampled dark cover colour
  no longer sinks list area to gray/dark, scrolling brings no dark
  gradient); home roll (gacha) top/bottom shades are white in Light
  (top blur-like, bottom matching theme), black only in Default.

- biki(14): permanent applicationId changed to com.alvi.biki (no .debug suffix), Alvi approved 2026-12-28; fresh install, old .debug app/data not carried over. Shortcuts targetPackage updated to match.

## biki(16) prepared (not compiled, awaiting Alvi build order)
- Divine middle Dock-style selector spring animation applied to main dock
  selected pill (NavPill.kt); placement/order/function unchanged.
- Dialogue/bottom sheet background now page background colour (Fluid Base)
  with 1dp rim stroke; dialogs match.
- Home hero: top-side black gradient kept (original stops); only the
  middle black gradient removed; recommended cover gradient-blends into
  home background colour plate at its lower edge.
- Launcher logo restored to exact biki(13) mark: white mark on black,
  original proportions, same 88% size (bbox 108,107-319,324 / 432).
  Vector re-traced from saved final-logo foreground PNG (IoU 0.969 vs
  PNG, proof ~/workspace/biki/final-logo/biki16-logo-restore-proof.png);
  distorted biki(15) vector + stroke removed. Legacy mipmaps/playstore
  regenerated from same PNG. Prepared only, not compiled.

## biki(17)
- Home hero: cover image itself fades in opacity to zero at its lower
  edge into the home background (DstIn alpha mask, opaque to 50%,
  eased to 0 at bottom). No extra black/colour gradient overlay in the
  middle or bottom; bottom blur band removed. Top black gradient kept
  with original stops.
- Signing continuity: cloud workflow restores the same keystore from
  repo secret DEBUG_KEYSTORE_BASE64 and fails if it is missing instead
  of generating a fresh key each run (fresh keys made each APK refuse
  to install over the previous). One last fresh install for biki(17)
  over biki(16) (biki(16)'s runner key is gone); biki(18)+ update in
  place.
- versionCode 116, versionName 1.0, package com.alvi.biki.

## biki(20)
- Material 3 Expressive + Pop: full Claude card effects on every dialogue/card
  box, not just background colour. Pop: 2.5dp black border, hard offset shadow,
  coloured sticker cards cycling white/blue/violet/mint/pink/orange, dotted page
  texture, saturated mood tiles. Material: accent tonal shadow + rim, tonal
  coloured cards cycling by seed. Applied via central bikiCardEffect/bikiCardColor
  to settings grid, profile, library, search mood/search field, home, dock,
  sheets/dialogues. Placement unchanged. versionCode 119, 1.0, com.alvi.biki,
  permanent signer re-sign after cloud compile.
