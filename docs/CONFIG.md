# Configuration (`config.json`)

[English](CONFIG.md) · [العربية](CONFIG.ar.md)

tvhome reads `/sdcard/Android/data/com.gathin.tvhome/files/config.json` when it starts. Every key is optional; a missing or badly typed key keeps the default. After editing, push the file and run `adb shell am force-stop com.gathin.tvhome`, then press HOME.

Values that decide what gets started are checked and ignored when unsafe: `live_tv_package` and `vpn_app` must be package names; `live_tv_action`, `source_panel_action` and `input_action` must be action names, and Android platform actions other than VIEW and MAIN are refused; `source_panel_service` must be `package/class`; `settings_key_keycodes` may not contain Home, Back, the arrows, OK or Power. The file is limited to 64 KB.

Start from `config/config.example.json` or a city in `config/examples/`.

## Apps

| Key | Example | Notes |
|---|---|---|
| `dock_apps` | `["com.google.android.youtube.tv", "net.mbc.shahidTV"]` | Package names for the top row, in order. Get yours from `adb shell pm list packages -3` or `scripts/Get-DeviceInventory.ps1`. |
| `fill_dock` | `true` | Fill empty dock slots with other apps. |
| `hidden_apps` | `["com.example.app"]` | Never shown. Apps hidden on the TV (Launcher settings > Hidden apps) win over this list and a theme push does not clear them; "Use the theme's list" there goes back to it. The launcher itself cannot be hidden. |
| `columns` | `4` | Grid columns. |
| `app_keys` | `{"190": "com.google.android.youtube.tv"}` | Remote key code to app. Needs the HomeKeyService (see INSTALL.md step 6). 190 is the YouTube button. Use the word `ignore` instead of a package to swallow a button pressed by accident: `{"190": "ignore"}`. Home, Back, the arrows, OK and Power can never be mapped; an invalid entry is dropped and the others still work. |
| `vpn_app` | `"com.wireguard.android"` | Shows a green **VPN** capsule in the Wi-Fi pill while a VPN is up, and a red one when this app is set but no VPN is up. |

## Language

| Key | Values | Notes |
|---|---|---|
| `language` | `system` (default), `ar`, `en`, `ca`, `de`, `es`, `fr`, `id`, `pl`, `pt`, `ru`, `sr-Latn`, `th`, `tr`, `ur`, `zh-CN`, `zh-TW` | `system` follows the TV. Arabic is right to left, with Arabic app, league and team names where known (`launcher/app/src/main/assets/names_ar.json`). The screensaver uses the same language as the home screen: this key first, then the launcher's own Android language (see [INSTALL.md](INSTALL.md), step 4), then the TV's. |
| `hijri_date` | `true` / `false` | Umm al-Qura calendar, computed on the TV. |

## Prayer times and weather

| Key | Example | Notes |
|---|---|---|
| `prayer_city` | the city name in Arabic | Name shown on the Arabic screen. The files in `config/` have examples. |
| `prayer_city_en` | `"Makkah"` | Name shown on the English screen. |
| `prayer_lat`, `prayer_lng` | `21.4225`, `39.8262` | Decimal degrees. `0, 0` turns the prayer card off. |
| (on the TV) City | | *Launcher settings > Prayer and Ramadan > City* picks one of about 200 cities from `assets/cities.tsv`, offline. It replaces `prayer_city`, `prayer_lat` and `prayer_lng` (weather follows it) and stays through pushes until `config.json` names other coordinates. Times are in the city's own time zone (manual coordinates in `config.json` use the TV's). |
| `prayer_method` | `auto`, `umm_al_qura`, `egypt`, `gulf`, `dubai`, `qatar`, `kuwait`, `jordan`, `morocco`, `algeria`, `tunisia`, `turkey`, `mwl`, `isna`, `karachi`, `france`, `russia`, `singapore`, `malaysia`, `indonesia` | The calculation method, as api.aladhan.com defines it (angles and its fixed minute offsets); all but the last five are tested against aladhan to within 2 minutes. A name the launcher does not know shows "Unknown prayer method" on the card instead of times. Without it (or with `auto`) a city picked on the TV uses its country's method, else Umm al-Qura. Launcher settings > Prayer times picks it on the TV, and that choice wins. A method gives that method's times: they can differ by a few minutes from a country's printed calendar. |
| `asr_method` | `hanafi`, `maliki`, `shafii`, `hanbali` (`standard` still works, as `shafii`) | Asr when the shadow is twice the object's length (Hanafi) or its length (the other three). Default: Hanafi for a city picked in PK, IN, BD, AF or TR, else Shafi'i. Also on the TV. |
| `prayer_adjust` | `{"fajr": 2, "isha": -1}` | Your own minutes per time (`fajr`, `sunrise`, `dhuhr`, `asr`, `maghrib`, `isha`), at most 30 either way. |
| `prayer_alert_minutes` | `0` to `30` (default `10`) | For this many minutes after a prayer time (not sunrise) the prayer card says it is time for that prayer, instead of counting down. `0` turns it off. Visual only. The TV's choice (Launcher settings > Prayer alert) wins and a theme push does not clear it. A value outside the range is ignored. |
| `hijri_offset_days` | `-2` to `2` (default `0`) | Days added to the Hijri date, for a country that follows moon sighting. Moves the header date, the screensaver and the start of Ramadan. The TV's choice (Launcher settings > Hijri date) wins and a theme push does not clear it. A value outside the range is ignored, not clamped. |
| `weather` | `true` (default in the online build) | Open-Meteo for the same coordinates (sent at 2 decimals, about 1 km). |

The method is **Umm al-Qura** (Fajr 18.5°, Isha 90 minutes after Maghrib, 120 in Ramadan, Asr shadow factor 1). It was checked against an independent source to within 2 minutes. Where your country's official method differs, expect a few minutes of difference.

At high latitudes, where the sun does not reach the Fajr or Isha angle, or reaches it further from sunrise or sunset than angle/60 of the night, that share of the night is used (angle-based rule).

## Football (online build only)

| Key | Example | Notes |
|---|---|---|
| `sports_cards` | `[["ksa.1"], ["uefa.champions", "eng.1", "esp.1", "ita.1", "ger.1"]]` | One card per group, side by side. Each card shows a live match of its group, otherwise the next kick-off within 7 days. Up to 4 groups of 8 leagues. |
| `sports_leagues` | `["ksa.1"]` | Without `sports_cards`: one card that rotates through these leagues every minute. |
| `sports_teams` | `["Al Hilal"]` | Only matches with one of these teams (case-insensitive, either side). Empty keeps all. |
| `favorite_teams` | `["929", "817", "382"]` | Your clubs, up to 10, by ESPN team id. One extra card shows each club's live or next two matches (within 21 days) in any competition, one match at a time, with a gold star; any league card with one of these clubs gets the star too. Clubs picked on the TV (Launcher settings > Favourite clubs) take priority; "Clear" there goes back to this list. |
| `club_rotate_seconds` | `5` (default) | Seconds per match on the club card, 3 to 60. |
| `text_size` | `small` (default), `medium`, `large` | Text size of the home screen's cards: 5, 4 or 3 places in the one row; the last place shows the remaining cards in turn. The TV's choice (Launcher settings > Text size) wins and a theme push does not clear it. |
| `dock_style` | `band` (default), `floating` | The plate behind the dock row: the flat band of 2.9, or translucent glass that takes the colour of the focused app. The TV's choice (Launcher settings > Dock style) wins and a theme push does not clear it. |
| `tile_corners` | `normal` (default), `soft` | How round the app tiles are (16 dp or 24 dp). The glass highlight and the dock plate follow. The TV's choice (Launcher settings > Tile corners) wins and a theme push does not clear it. |
| `dock_position` | `bottom` (default), `side` | `side` puts the dock in a column at the end of the reading side: on the right on the English screen, on the left on the Arabic one, with the other apps in a grid beside it (one column fewer, and one strip place fewer). The column fits about four or five apps and scrolls for more. The TV's choice (Launcher settings > Dock position) wins and a theme push does not clear it. |
| `key_filter` | `on` (default), `home`, `off` | Whether the key service (`HomeKeyService`) filters the remote's keys. `on` keeps the YouTube button, `app_keys`, the Settings button and a Home that sends `KEYCODE_ALL_APPS` working. `off` leaves the service enabled but stops the filtering, so those buttons stop working and every key reaches the TV untouched; use it if holding Volume only steps once on your TV (some TVs lose a filtered key's auto repeat). `home` filters only while one of this launcher's screens is in front: the buttons work on the home screen and a held Volume key repeats inside other apps, where the buttons stop (keep `on` on a remote whose Home sends `KEYCODE_ALL_APPS`). The TV's choice (Launcher settings > Motion > Remote buttons) wins and a theme push does not clear it. Takes effect at once, no restart. See [KEY_FILTER.md](KEY_FILTER.md). |
| `digits` | `latin` (default), `arabic` | `latin` draws every number on the home screen and the screensaver in Latin digits, on the Arabic screen too; `arabic` draws them all in Arabic-Indic digits (the clock, the dates, prayer times, scores, temperatures), on either language. The TV's choice (Launcher settings > Digits) wins and a theme push does not clear it. |
| `wallpaper_dim` | `0` to `80` (default `35`) | How dark the veil over a wallpaper picture is, in percent black. 35 is the veil of 2.9. No effect with a plain colour. The TV's choice (Launcher settings > Wallpaper dim: 15, 35, 55, 75) wins. A value outside the range is ignored. |
| `clock_style` | `plain` (default), `glass` | The header clock: plain text, or the time on a small glass capsule. The TV's choice (Launcher settings > Clock style) wins and a theme push does not clear it. |

**Finding a team id.** The picker on the TV covers 136 clubs. For any other club, open
`https://site.api.espn.com/apis/site/v2/sports/soccer/<league>/teams` (for example `ksa.1`) and use the `id` next to the
club's name. A few common ones: Al Hilal `929`, Al Nassr `817`, Al Ittihad `2276`, Al Ahli `8346`, Man City `382`,
Real Madrid `86`, Barcelona `83`, Liverpool `364`, Arsenal `359`, Al Ain `7128`, Al Sadd `7135`.

ESPN has no domestic data for the Egyptian, Moroccan, UAE or Qatari leagues, so the favourite-clubs card shows clubs
from those leagues only in their continental matches. Their **leagues** come from a second source (below).

League codes are ESPN's, except the `tsdb.` ones. Checked to work:

| Code | League | Code | League |
|---|---|---|---|
| `ksa.1` | Saudi Pro League | `uefa.champions` | UEFA Champions League |
| `ksa.kings.cup` | Saudi King's Cup | `afc.champions` | AFC Champions League Elite |
| `eng.1` | Premier League | `caf.champions` | CAF Champions League |
| `esp.1` | LaLiga | `caf.confed` | CAF Confederation Cup |
| `ita.1` | Serie A | `global.gulf_cup` | Arabian Gulf Cup |
| `ger.1` | Bundesliga | `fifa.worldq.afc` / `fifa.worldq.caf` | World Cup qualifiers |
| `fra.1` | Ligue 1 | | |

**Arab domestic leagues** come from [TheSportsDB](https://www.thesportsdb.com)'s free API (its documented public key, so
nothing secret is in the app). They show the **next kick-off only, no live scores** (live scores are a paid feature
there), refreshed at most once an hour and spaced so a TV stays far below the free limit of 30 requests a minute. A
postponed or cancelled match is never shown as upcoming. Checked on 2026-10-28:

| Code | League |
|---|---|
| `tsdb.4829` | Egyptian Premier League |
| `tsdb.4678` | UAE Pro League |
| `tsdb.4663` | Qatar Stars League |
| `tsdb.4520` | Moroccan Botola Pro |

Example: `"sports_cards": [["ksa.1"], ["tsdb.4829", "tsdb.4678", "tsdb.4663", "tsdb.4520"]]` gives the Saudi league and
one card for the four Arab leagues. Still not available (no free source checked yet): Kuwait, Jordan, Tunisia, Algeria.

## News (online build only, off in the examples)

| Key | Example | Notes |
|---|---|---|
| `news_feeds` | `["https://feeds.bbci.co.uk/arabic/rss.xml"]` | HTTPS RSS or Atom, for the Arabic screen. `[]` turns the card off. |
| `news_feeds_en` | `["https://feeds.bbci.co.uk/news/rss.xml"]` | For the English screen. |

## Look

| Key | Values | Notes |
|---|---|---|
| `wallpaper_mode` | `serene`, `homelab`, `kids`, `islamic`, `rotate`, `fixed`, `plain` | `serene`, `homelab` and `kids` rotate the sets built into the APK; `plain` shows `background_color`. `rotate` uses every picture you pushed to `files/wallpapers/`, `fixed` the single `files/wallpaper.jpg`. Without a config.json a fresh install shows `serene`. A choice made on the TV (*Launcher settings > Wallpapers*) wins until the theme changes `wallpaper_mode`, a new `theme_revision` arrives, or *Follow theme*. |
| `wallpaper_interval_min` | `1` to `240` (default 5) | Minutes per picture, for `rotate` and for the built-in sets. |
| `background_color` | `"#0B0B0C"` | Behind everything. |
| `animations`, `reduced_motion` | `true` / `false` | Turn effects down on slow TVs. |
| `advanced_effects` | `true` / `false` | The *Lively* motion choice: lifted tiles, icon zoom, smooth colour transitions. Default `false`. A TV with about 2 GB of memory or less (or one Android marks as low-RAM) counts as small and always starts with it off unless this key or the TV's own choice says otherwise; the TV's choice wins, then this key, then the default. *Launcher settings > Motion* shows the memory class the launcher read, for example `Memory: small (1938 MiB)`. |
| `home_look` | `classic`, `scenes`, `oled` | The look of the whole home screen. `classic` is the home as it has always been (`wallpaper_mode` decides the picture). `scenes` draws a full-screen scene with a large clock behind the tiles (inspired by couch-tv, see [NOTICE.md](../NOTICE.md)); it uses no wallpaper, sky or veil, does not draw the strip cards (they would cover the clock) and has no frame around the Wi-Fi and Settings pills at rest. `oled` is plain black `#000000`. Default `classic`. The TV's choice (*Launcher settings > Home look*) wins. |
| `scenes` | any of `"night"`, `"fog"`, `"golden"`, `"dawn"`, `"water"` | The scenes the Scenes look shows, always in that order. Unknown names are ignored; an empty list means `night` alone. Default: all five. The TV's choice wins. |
| `scene_seconds` | `5` to `600` (default `20`) | Seconds each scene stays. A value outside the range is clamped. The TV offers 10, 20, 30, 60 and 120. |
| `scene_follow_sun` | `true` / `false` (default `false`) | Picks the scene from the time of day instead of rotating: dawn from Fajr to 45 minutes after sunrise, then the day scene (`water`, or `fog` if `water` is off), then `golden` from Asr to 15 minutes after Maghrib, then `night`. It uses the place in `prayer_lat` and `prayer_lng`; without a valid place it uses the clock (05-08 dawn, 08-16 day, 16-19 golden, else night). No permission is needed. |
| `scene_scrim` | `off`, `auto`, `on` (default `auto`) | A soft shade at the top behind the header. `auto` adds it only for the bright scenes (golden, dawn). |
| `sky_intensity` | `0` to `100` | Optional time-of-day sky behind the screen; 0 hides it. |
| `shamsi_date`, `festival` | | Inherited from the upstream launcher; off in the examples. |

## Choices made on the TV

*Launcher settings* (hold OK on the Settings button) saves these on the TV. They win over `config.json`:

If `config.json` is there but broken or larger than 64 KB, the last one that parsed (kept in the app's private storage) stays in force. Deleting the file drops that copy.

| Setting | Overrides | Cleared by |
|---|---|---|
| Language (TV language or any translated language) | `language` | choosing *TV language* |
| Apps per row, wallpapers and plain colour, motion | `columns`, `wallpaper_mode`, `background_color`, `animations`, `advanced_effects` | a theme push that changes that same value (only that choice), a new `theme_revision` token (all of them), or *Follow theme*. Without a `theme_revision` file, only a changed theme value clears its choice |
| Cards: prayer times, weather, football, my clubs | a card that is off never shows, whatever the config says | switching it on again |
| Favourite clubs | `favorite_teams` | *Clear* on the clubs screen |
| Text size, dock position, dock style, tile corners, clock style, digits, wallpaper dim, remote buttons, prayer method and Asr, prayer alert, Hijri date, hidden apps | `text_size`, `dock_position`, `dock_style`, `tile_corners`, `clock_style`, `digits`, `wallpaper_dim`, `key_filter`, `prayer_method`, `asr_method`, `prayer_alert_minutes`, `hijri_offset_days`, `hidden_apps` | **A theme push does not clear them**; change them on the same screen (hidden apps: *Use the theme's list*) |
| Ramadan start and the *Makkah and Madinah live* cards (TV only, no `config.json` key) | `ramadan_start`, `ramadan_start_year`, `card_live` | **A theme push does not clear them**; the start expires with its Ramadan |
| Home look, scenes, seconds per scene, follow the sun, top shade | `home_look`, `scenes`, `scene_seconds`, `scene_follow_sun`, `scene_scrim` | **A theme push does not clear them**; change them on the same screen |

### When a change shows on Home

Most of these are read only while Home is built (apps per row, text size, dock, corners, digits, looks, cards). A change you
make in *Launcher settings* is applied as soon as you are back on Home, **whether you leave with Back or with the Home
button**. Every screen that saves a choice also adds one to a counter, `settings_rev`, kept in the same private preferences
as the choices. Home remembers the value it was built with and, when it comes back to the front and the value has moved,
rebuilds itself once. A missing, damaged or reset counter reads as 0 and never causes a loop: the rebuilt Home reads the
stored value, so the next comparison is equal.

Builds before this change applied the choices only after Back. After the Home button the old layout stayed until the TV was
restarted, because Android closes the settings with a cancelled result when Home is pressed and the result was the only
trigger. The counter is not a setting and is not in `config.json`; you never need to edit it.

## Wallpapers

Four generated sets, no photos and no third-party images. All four are copied into the APK at build time
(`syncWallpaperAssets` in `launcher/app/build.gradle`), so `"wallpaper_mode": "homelab"`, `"serene"`, `"kids"` or `"islamic"` needs no push:

| Folder | Pictures | Made by | For |
|---|---|---|---|
| `wallpapers/homelab/` | 12 | `wallpapers/gen.html` (open in a browser, export; 07-12: `gen-more.py`) | A home-lab look: racks, terminals, circuits. |
| `wallpapers/kids/` | 12 | `wallpapers/gen-kids.html` (open in a browser, `?s=1` to `?s=6`, export; 07-12: `gen-more.py`, Pillow) | A children's TV: a rocket in space, under the sea, a rainbow castle, dinosaurs, balloons, a night garden. |
| `wallpapers/serene/` | 16 | `wallpapers/gen-serene.py` (Python, Pillow and numpy; 11-16: `gen-more.py`) | Any TV: dusk, ridges, still water, dunes, ribbons, circles, night stars, aurora, sea at dawn, a faint geometric lattice. Nothing that points to a household. (Called "general" in 2.6.0.) |
| `wallpapers/islamic/` | 6 | `wallpapers/gen-more.py` (Python, Pillow) | The Grand Mosque, the Prophet's Mosque, Ramadan lanterns, star tiles, a desert crescent, a lit archway. No people, no lettering. |

The pictures are stored twice in the repository: the `.jpg` files are the masters and the `.webp` files beside them (same name, same pixel size) are what goes into the APK, about a fifth of the size. `python wallpapers/to-webp.py` makes them (quality 80 per folder, set in the script; `--quality serene=90` for one run; `--check` verifies the pairs). After changing a `.jpg`, run it again. If a folder shows banding on a TV, raise its number in the script.

To use your own pictures instead, push them to `files/wallpapers/` (`.jpg`, `.jpeg`, `.png` or `.webp`) and set `"wallpaper_mode": "rotate"`.
`config/examples/general.json` is a neutral starting point for a TV you set up for someone else (Serene, no leagues).
