# Developer profile

This folder controls the **Developer page inside the Biki app** — for every
user, on every phone. There is no server: the app reads
[`profile.json`](profile.json) from this repository, so editing that one file
updates everyone's app. No app update needed.

## How Alvi edits his profile

1. Open `developer/profile.json` on GitHub (website or GitHub app).
2. Tap the pencil (Edit) button.
3. Change the text you want (see fields below).
4. Tap **Commit changes**.
5. Done. Apps pick the change up the next time the Developer page opens
   (a cached copy is kept, so it also works offline with the last version).

You can also just ask Muse to edit it for you.

## Fields

| Field | What it does |
|---|---|
| `name` | Big name on the Developer page. |
| `handle` | Small line under the name, e.g. `@alvi_onto`. |
| `title` | Shown next to the handle, e.g. `Lead developer of Biki`. |
| `bio` | Short paragraph about you. Keep it 1–3 lines. |
| `avatarUrl` | Link to your picture. Must be a direct image link (`https://…`). The whole picture is shown inside the round frame, nothing cropped. |
| `discordUrl` | Discord button link. Empty `""` hides the button. |
| `githubUrl` | GitHub button link. Empty `""` hides the button. |
| `announcement` | Optional banner on the page, e.g. `"New update coming soon!"`. Leave `""` to show nothing. |
| `featuredSongs` | Your song list. Everyone can tap a song to play it. |

## Featured songs

Each song is one block:

```json
{
  "title": "Starboy",
  "artist": "The Weeknd",
  "query": "The Weeknd Starboy"
}
```

- `title` / `artist` — what people see in the list.
- `query` — what the app searches for when someone taps it. Artist + song
  name works best.

Add or remove blocks to change the list. Mind the commas: every block except
the last one ends with a comma.

## Rules that keep it working

- Keep the quotes and commas exactly like the example — it is JSON, and one
  missing comma breaks the whole file (apps then keep showing the last good
  copy, so nothing crashes, but your change won't appear).
- Only `https://` links are opened.
- Unknown extra fields are ignored, missing fields fall back to defaults.

## Remote update page

`update.json` controls the update page shown when the app opens. It stays
hidden while `enabled` is `false` or `versionCode` is not newer than the
installed app. To send an update page to everyone, set a new `id`, the new
`version` and higher `versionCode`, fill `whatsNew`, set `downloadUrl` to the
new APK, then set `enabled` to `true`. `mandatory: true` removes Later;
`showEveryOpen: true` shows it again on the next open after Later.
