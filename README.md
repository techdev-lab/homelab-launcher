[English](README.md) · [Arabic](README.ar.md) · [Español](README.es.md) · [Français](README.fr.md)

<div align="center">

# HomeLab Launcher

**An Arabic-first, privacy-friendly home screen for Google TV, with prayer times, the Hijri date and your football leagues.**

[![CI](https://github.com/techdev-lab/homelab-launcher/actions/workflows/ci.yml/badge.svg)](https://github.com/techdev-lab/homelab-launcher/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/techdev-lab/homelab-launcher?label=APK)](https://github.com/techdev-lab/homelab-launcher/releases/latest)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Min SDK 26](https://img.shields.io/badge/min%20SDK-26-3DDC84?logo=android&logoColor=white)

**[⬇ Download the APK](https://github.com/techdev-lab/homelab-launcher/releases/latest)** · [Install](docs/INSTALL.md) · [Configuration](docs/CONFIG.md) · [Security](SECURITY.md) · [Contributing](CONTRIBUTING.md)

![Home screen in English](docs/screenshots/home-english.png)

</div>

- **Offline prayer times and Hijri date**, with a city picker on the TV.
- **16 languages:** English, Arabic, Catalan, German, Spanish, French, Indonesian, Polish, Portuguese, Russian, Serbian (Latin), Thai, Turkish, Urdu, Chinese (Simplified) and Chinese (Traditional).
- **Football cards** for your leagues and favourite clubs (online build only).
- **Four wallpaper sets:** HomeLab, Serene, Kids and Islamic.
- **No ads, no accounts**, no analytics.
- **In-app update** (online build).

Built and tested on a Chromecast with Google TV 4K (Android 14), a Xiaomi Mi TV (Android 11), a Xiaomi Mi TV Stick (Android 9) and a TCL Smart TV Pro (Android 14): [what was checked](docs/TESTED_DEVICES.md). Those device checks were made with versions 3.0.0 to 3.1.2. Needs Android 8.0 or later. No root. The changes can be undone; the last rescue is a factory reset, which wipes the TV.

[How it was built](docs/JOURNEY.md) · [Use it with an AI assistant](docs/AI_ASSISTANT_PROMPTS.md)

I built this app with the help of AI, and I say so for transparency.

The stock Google TV home screen is a wall of ads and recommendations and knows nothing about prayer times or the leagues people here follow. HomeLab Launcher replaces it with a calm home screen that shows **what matters at a glance**: your apps, the next prayer, the weather and the next match. It is written for Muslim and Arabic-speaking households first, but it is not tied to one country.

## What's new in 4.0

- **In-app update (online build):** it tells you about a new version, downloads it from this project's GitHub when you press OK, checks its signature, and Android asks you to confirm.
- **16 languages**, including Urdu and Indonesian.
- **Prayer:** offline city picker (about 200 cities), calculation method by country, the four Sunni madhhabs for Asr.
- **Ramadan card all year**, new screensaver faces, Makkah and Madinah live cards (off by default).
- **Islamic wallpapers**, more pictures in the other sets, redesigned Launcher settings, safer handling of `config.json`.
- **4.0.2:** Settings shows the version number; arrows above and below mark hidden rows; a screen the system refuses to open shows a message instead of closing the launcher.
- **4.0.2:** apps on adopted USB storage return to Home when the drive mounts; with Latin digits the clock keeps a steady width.
- **4.0.1:** no functional change; published to exercise the in-app update.

> **Coming from 3.x, install 4.x by hand once.** After updating, check the remote's YouTube button: `adb install -r` turns the button service off; the effect of the in-app update on it has not been tested.

Full history: [CHANGELOG.md](CHANGELOG.md).

## Screenshots

| Arabic home | App grid |
|---|---|
| ![Arabic home screen](docs/screenshots/home-arabic.png) | ![App grid](docs/screenshots/app-grid.png) |

| Side dock, English (right) | Side dock, Arabic (left) |
|---|---|
| ![Side dock in English](docs/screenshots/side-dock-english.png) | ![Side dock in Arabic](docs/screenshots/side-dock-arabic.png) |

| Launcher settings, English | Launcher settings, Arabic |
|---|---|
| ![Settings in English](docs/screenshots/settings-glass-english.png) | ![Settings in Arabic](docs/screenshots/settings-glass-arabic.png) |

| City picker, English | Wallpaper settings, English |
|---|---|
| ![City picker in English](docs/screenshots/city-picker-english.png) | ![Wallpaper settings in English](docs/screenshots/settings-wallpapers-english.png) |

| Wallpaper settings, Arabic | Prayer settings, Arabic |
|---|---|
| ![Wallpaper settings in Arabic](docs/screenshots/settings-wallpapers-arabic.png) | ![Prayer settings in Arabic](docs/screenshots/settings-prayer-arabic.png) |

## Download

| File | What it is |
|---|---|
| `HomeLab-Launcher-<version>.apk` | **The one most people want.** Everything: prayer times, Hijri date, weather, football cards, favourite clubs, all four wallpaper sets. |
| `HomeLab-Launcher-<version>-offline.apk` | No network access at all (no weather, football or self-update). For a TV that must stay offline. |
| `SHA256SUMS.txt` | Checksums, to confirm the download is intact. |

Get them from [Releases](https://github.com/techdev-lab/homelab-launcher/releases/latest). Install like any sideloaded app: `adb install HomeLab-Launcher-<version>.apk`, or copy it to the TV with an app such as *Send files to TV* or *Downloader*. It installs **next to** the stock home screen; making it the Home screen is a separate, reversible step ([INSTALL.md](docs/INSTALL.md)). Every release is built and signed by GitHub Actions from the tagged source ([how](docs/RELEASING.md)), so you do not need to trust a file sent by a person or an AI assistant.

## What works without a computer

| Feature | After installing the APK | How |
|---|---|---|
| Home screen with clock, wallpapers, favourite clubs (online build) and settings | Works | Open *HomeLab Launcher* from your apps |
| Prayer times and weather for your city | Works | *Launcher settings > Prayer and Ramadan > City*; no config file needed (weather: online build) |
| League cards, Hijri date in the header (needs `"hijri_date": true` in config.json), your choice of dock apps, news | Needs a computer once | Push a config file ([CONFIG.md](docs/CONFIG.md), examples in `config/examples`) |
| Open it with the Home button | Needs a computer once | `scripts/Set-TvhomeAsHome.ps1` ([INSTALL.md](docs/INSTALL.md) step 5) |
| YouTube button on the remote | Needs a computer once | One `adb` command ([INSTALL.md](docs/INSTALL.md) step 6) |
| Screensaver | Needs a computer once | One `adb` command: Google TV's menu hides other screensavers (step 6) |

## Quick start

You need a Windows, macOS or Linux computer on the same Wi-Fi as the TV, and about 30 minutes.

> [!WARNING]
> **Write down your Wi-Fi password first.** Making tvhome the Home screen can make the TV forget a saved network.

1. **Read [docs/INSTALL.md](docs/INSTALL.md) once, end to end.** It has the exact order and the one trap that can put the TV in a boot loop.
2. Install the official [Android platform-tools](https://developer.android.com/tools/releases/platform-tools) (adb).
3. On the TV: update the system, enable Developer options and **Wireless debugging**, then pair:
   ```bash
   adb pair <TV-IP>:<PAIR-PORT> <CODE>
   adb connect <TV-IP>:<PORT>
   ```
4. [Download the APK](https://github.com/techdev-lab/homelab-launcher/releases/latest) (or [build it](#build)) and install it; the stock home stays:
   ```bash
   adb install HomeLab-Launcher-<version>.apk
   ```
5. For league cards or your own dock: copy `config/config.example.json`, edit it ([docs/CONFIG.md](docs/CONFIG.md)) and push it:
   ```bash
   adb push config.json /sdcard/Android/data/com.gathin.tvhome/files/config.json
   ```
6. Make it the Home screen with `scripts/Set-TvhomeAsHome.ps1` (dry run first). Then turn on the YouTube button and the screensaver. See [INSTALL.md](docs/INSTALL.md). This Home step needs PowerShell: the script uses Windows environment variables, and the step has not been verified on macOS or Linux. Keep the rollback command ready (the safety timer on the TV may not run if the adb link drops):
   ```powershell
   .\scripts\Set-TvhomeAsHome.ps1 -Alias livingroom -Rollback -ConfirmText "CONFIRM ROLLBACK livingroom"
   ```
7. When you are done, turn **Wireless debugging** off on the TV.

To remove it, follow [UNINSTALL.md](docs/UNINSTALL.md). **Do not uninstall tvhome while it is the only Home app:** give Home back to the stock launcher first.

> [!WARNING]
> **Never disable the stock launcher (`launcherx`) while `setupwraith` is still enabled.** Google TV then falls back to its setup wizard as the Home screen and can loop on boot. The script does it in the safe order; if you do it by hand, follow [INSTALL.md](docs/INSTALL.md) exactly. Rescue, if it happens: [factory reset with the button on the back](docs/INSTALL.md#rescue).

## Features

**Prayer and Ramadan**
- 19 calculation methods (the first 14 checked against api.aladhan.com to within 2 minutes), four madhhabs for Asr, per-time adjustment, all computed on the TV ([details](docs/CONFIG.md)).
- Hijri date (Umm al-Qura), adjustable by up to two days for moon sighting.
- Ramadan card all year: days to Ramadan (expected), iftar and suhoor countdowns, last ten nights, Eid. A silent visual alert at each prayer time.
- Makkah and Madinah live cards open the Saudi Quran TV or Sunnah TV page in the app that handles the link.

**Football and weather (online build)**
- One card per league group; a live match first, otherwise the next kick-off within 7 days.
- Up to 10 favourite clubs (online build only), picked with the remote, with a gold star on their matches.
- Weather for the same city (Open-Meteo, no key).

**Looks and screensaver**
- Four wallpaper sets changing every few minutes, or six plain colours. A fresh install starts on **Serene**; pick **Kids** for a children's TV.
- Classic, Scenes or OLED home look; dock at the bottom or the side; text size, corners, clock and digit styles.
- Screensaver faces: classic sliding clock, large digital, analog, Haram night, Ramadan lanterns.

| Set | Pictures | What is in it |
|---|---|---|
| **HomeLab** | 12 | Server racks, a cluster constellation, a terminal, circuits, a data-centre aisle, network rings, a chip, fibre strands |
| **Serene** | 16 | Calm scenes: dusk, misty ridges, still water, dunes, night stars, aurora, sea at dawn; nothing personal |
| **Kids** | 12 | A rocket, under the sea, a rainbow castle, dinosaurs, balloons, a night garden, a toy train, kites, butterflies, hot-air balloons, a snowy village, a mushroom forest |
| **Islamic** | 6 | The Grand Mosque and the Kaaba, the Prophet's Mosque, Ramadan lanterns, star tiles, a desert crescent, a lit archway; no people and no lettering |

**Home and remote**
- Settings on the TV (hold OK on the Settings button); hide apps, ignore a remote button, switch cards on or off.
- Long-press OK on a tile to open or uninstall an app.
- The YouTube button on the Chromecast remote keeps working after the stock launcher is gone.
- A green or red VPN capsule for the VPN app you set in the config.
- Arabic and Urdu are right to left. In Arabic, app, league and known team names are in Arabic too; in the other non-English languages those names stay in English.

## Permissions and privacy

| Permission or component | Build | What it is for |
|---|---|---|
| `INTERNET` | online only | Football (ESPN public scoreboard, and TheSportsDB's free API for the Egyptian, UAE, Qatari and Moroccan leagues), weather (Open-Meteo, which receives the city's coordinates), the RSS feeds you configure, the update check (`api.github.com`: on tap, and once a day at most, on by default) and the download of an update you asked for (`github.com`, `*.githubusercontent.com`). HTTPS only, short timeouts, capped responses. Nothing installs by itself. |
| `REQUEST_INSTALL_PACKAGES` | online only | Hands the launcher's own downloaded update to the Android installer, which asks you every time. |
| `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE` | both | The Wi-Fi pill. |
| `REQUEST_DELETE_PACKAGES` | both | Lets the tile menu ask the system to uninstall an app; the system shows its own confirmation. |
| `ACCESS_FINE_LOCATION` | both | Android 10 and later only let an app read the Wi-Fi network name with it. No code in the app calls a location API; the city is picked on the TV or typed into the config. |
| Accessibility services (`HomeKeyService`, `InputKeyService`) | both, opt-in | Make the remote's Home and Input buttons work after the stock launcher is disabled. They see key events only, not window content, and stay off until you enable them. |
| Screensaver (`ClockDream`) | both | A daydream you pick in Settings. |

No analytics, no accounts, no crash reporting, no remote configuration. The full list of what the app and the install do to the TV is in [SECURITY.md](SECURITY.md).

## Limits

- Tested on **Chromecast with Google TV 4K** (`sabrina`, Android 14), **Xiaomi Mi TV MOOR2** (Android 11), **Xiaomi Mi TV Stick** (Android 9) and **TCL Smart TV Pro G08** (Android 14), see [Tested devices](docs/TESTED_DEVICES.md). The HD model (`boreal`) should behave the same but was not tested. Other Android TV devices: the app runs, but the Home switch steps differ.
- A prayer time can differ by a few minutes from a printed national calendar; `prayer_adjust` shifts each one. The last five methods are not yet checked against api.aladhan.com.
- The Egyptian, UAE, Qatari and Moroccan leagues show the next kick-off only, no live scores. Kuwait, Jordan, Tunisia and Algeria are still missing.
- Unknown teams show in English. Adding a league is a JSON edit: see [CONTRIBUTING.md](CONTRIBUTING.md).

## Build

JDK 17 and the Android SDK (platform 34, build-tools 34) are needed.

```bash
cd launcher
./gradlew testOnlineReleaseUnitTest assembleOnlineRelease   # football + weather
./gradlew assembleOfflineRelease                             # no network at all
```

The APKs land in `launcher/app/build/outputs/apk/<flavor>/release/`. They are signed with your local debug key, which is fine for sideloading. Your own build cannot update a Release APK in place (different key): uninstall first, or keep to one source. Releases: [docs/RELEASING.md](docs/RELEASING.md).

```
launcher/           Android app (Java), tests in app/src/test
config/             config.example.json and ready examples for a few cities
scripts/            PowerShell helpers: inventory, make-Home, one-shot kit, with a fake-TV test suite
wallpapers/         generated wallpapers built into the APK: homelab/ (12), serene/ (16), kids/ (12), islamic/ (6), with their generators
docs/               install guide, config reference, design notes, the build story, AI prompts, screenshots
```

## Contributing

- **A bug?** Open an issue with the bug-report form. It asks for the app version, the build and the device, and reminds you to remove IP addresses and keys.
- **Want to help?** [CONTRIBUTING.md](CONTRIBUTING.md) lists what is most useful: Arabic team names for more leagues, a free source for the Arab leagues still missing (and live scores for them), and testing on other devices.
- **A security problem?** Follow [SECURITY.md](SECURITY.md) instead of opening a public issue.

## Credits

HomeLab Launcher is a fork of the `tvhome` launcher from [Gathin23/cleanyourtv](https://github.com/Gathin23/cleanyourtv) (MIT), which is why the Android package is still `com.gathin.tvhome`. Fonts: Outfit and IBM Plex Sans Arabic, both SIL Open Font License 1.1. Data: ESPN public scoreboard, [TheSportsDB](https://www.thesportsdb.com), Open-Meteo. The glass dock and glass clock options were inspired by [tvOS Launcher](https://github.com/techgenius1/tvOS-Launcher) by techgenius (Apache-2.0); thank you. Details in [NOTICE.md](NOTICE.md). The *Scenes* home look is inspired by the home screen of [couch-tv](https://github.com/Seagey/couch-tv) by Seagey (MIT); its five scene pictures are used with credit, no code is taken.

MIT License, see [LICENSE](LICENSE).
