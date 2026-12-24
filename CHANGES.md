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
