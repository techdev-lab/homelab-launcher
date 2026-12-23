[English](README.md) · [Arabic](README.ar.md) · [Español](README.es.md) · [Français](README.fr.md)

<div align="center">

# HomeLab Launcher · هوم لاب لانشر

**An Arabic-first, privacy-friendly home screen for Google TV, with prayer times, the Hijri date and your football leagues.**

**شاشة رئيسية عربية لأجهزة Google TV: مواقيت الصلاة، التاريخ الهجري، الطقس، ومباريات دوريك، بدون إعلانات.**

[![CI](https://github.com/techdev-lab/homelab-launcher/actions/workflows/ci.yml/badge.svg)](https://github.com/techdev-lab/homelab-launcher/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/techdev-lab/homelab-launcher?label=APK)](https://github.com/techdev-lab/homelab-launcher/releases/latest)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Min SDK 26](https://img.shields.io/badge/min%20SDK-26-3DDC84?logo=android&logoColor=white)

### [English](#english) · [العربية](#العربية)

**[⬇ Download the APK](https://github.com/techdev-lab/homelab-launcher/releases/latest)** · [Install](docs/INSTALL.md) · [Configuration](docs/CONFIG.md) · [Security](SECURITY.md) · [Contributing](CONTRIBUTING.md)

<div dir="rtl">

**[⬇ نزّل ملف APK](https://github.com/techdev-lab/homelab-launcher/releases/latest)** · [التثبيت](docs/INSTALL.ar.md) · [الإعدادات](docs/CONFIG.ar.md) · [الأمان](SECURITY.ar.md) · [المساهمة](CONTRIBUTING.ar.md)

</div>

![Home screen in Arabic · الشاشة الرئيسية بالعربي](docs/screenshots/home-arabic.png)

</div>

---

## English

Built and tested on a Chromecast with Google TV 4K (Android 14), a Xiaomi Mi TV (Android 11), a Xiaomi Mi TV Stick (Android 9) and a TCL Smart TV Pro (Android 14): [what was checked](docs/TESTED_DEVICES.md). No root. No account. Fully reversible.

[How it was built](docs/JOURNEY.md) · [Use it with an AI assistant](docs/AI_ASSISTANT_PROMPTS.md)

I built this app with the help of AI, and I say so for transparency.

Most of the people using it are probably Muslims, whatever they speak: it comes in 16 languages, Arabic and Chinese among them, and more may follow.

### Why

The stock Google TV home screen is a wall of ads and recommendations, it speaks English to an Arabic household, and it knows nothing about prayer times or the leagues people here actually follow. HomeLab Launcher replaces it with a calm, glass-style home screen that shows **what matters at a glance** and gets out of the way: your apps, the next prayer, the weather, and the next match of your league.

It is written for Muslim and Arabic-speaking households first, but it is not tied to one country: you choose the city for prayer times and the leagues for the football cards.

**One app, four looks.** The same APK carries four wallpaper sets, picked with the remote in *Launcher settings > Wallpapers*, plus six plain colours:

| Look | For | Wallpapers |
|---|---|---|
| **HomeLab** | Home-lab and tech fans | Server racks, a cluster constellation, a terminal, circuits, a data-centre aisle, network rings, a chip, fibre strands |
| **Serene** | Any home: your parents' TV, a guest room, a waiting room | Sixteen calm scenes: dusk, misty ridges, still water, dunes, night stars, aurora, sea at dawn... nothing personal |
| **Kids** | A children's TV | A rocket in space, under the sea, a rainbow castle, friendly dinosaurs, balloons, a night garden, a toy train, kites, butterflies, hot-air balloons, a snowy village, a mushroom forest |
| **Islamic** | A calm religious look | The Grand Mosque and the Kaaba, the Prophet's Mosque, a Ramadan night with lanterns, star tiles, a desert crescent, a lit archway. No people and no lettering |
| **Plain colour** | Anyone who wants no picture | Black, navy, teal, forest, burgundy or graphite |

A fresh install starts on **Serene**. Got a Google TV for the children? Pick **Kids**, switch off the football cards, and it is ready.

### What's new in 4.0

- **Updates are easy now:** the online build tells you about a new version, downloads it from this project's GitHub when you press OK, checks its signature, and Android asks you to confirm. Coming from 3.x, install 4.0 by hand once.
- **16 languages**, including Urdu and Indonesian (Hebrew is no longer included).
- **Prayer:** an offline city picker (about 200 cities), calculation method by country, four Sunni madhhabs for Asr.
- **Ramadan card all year:** days left, the day itself, and Eid.
- **Makkah and Madinah live cards** (off by default).
- **Screensaver faces:** large digital, analog, Haram night and Ramadan lanterns.
- **Islamic wallpapers** and more pictures in the other sets.
- **Redesigned Launcher settings**, and safer handling of `config.json`.

### What's new in 3.1 and 3.2

- **Tile menu (3.2):** long-press OK (or press Menu) on an app tile to open a short list: **Open** or **Uninstall**. A short press still launches the app. Uninstall hands over to Android's own confirm dialog, and the launcher itself and untouched system apps are not offered.
- **Check for updates (3.1.2, self-update from 4):** *Launcher settings* asks GitHub for the newest release; the online build can download and install it after you confirm, and the offline build just opens the releases page.
- **Settings apply when you leave with Home (3.1.1):** apps per row, text size, dock, corners, digits and looks now show at once, not only after Back.
- **Scenes look (3.1.0, off by default):** a full-screen scene with a large clock, five scenes that rotate (or follow the sun), picked in *Launcher settings > Home look*. There is also a plain black **OLED** look.
- **Lighter on small TVs (3.1.0):** the APK is much smaller (the wallpapers are WebP now), and a TV with little memory starts with the lively effects off.
- **Prayer countdown matches the screen (3.1.1):** the card no longer shows one minute more than the two times next to it.

### What's new in 3.0

The biggest release since the fork. Every new option defaults to the 2.9 look, so an upgrade changes nothing until you pick.

- **Ramadan and prayer:** in Ramadan a card counts down to the **iftar** and to the end of **suhoor**; for a few minutes after each prayer time the prayer card says it is time (no sound); and the **Hijri date** can be moved by up to two days for countries that follow moon sighting.
- **A dock at the side:** put your favourite apps in a column at the end of the reading side, on the **right** on the English screen and on the **left** on the Arabic one, with the other apps beside it. The bottom row of 2.9 is still the default.
- **More looks, all on the TV:** floating-glass or flat dock, soft or normal corners, a glass clock, **Arabic-Indic digits** on either language, and how dark the wallpaper veil is.
- **Hide apps** from the grid, **ignore a remote button** pressed by accident, and matches and weather that come back soon after a start with no network.
- **A calmer settings screen, and a switch for TVs that stumble on held keys:** the Launcher settings are four glass sections with previews, and *Remote buttons* (On or Off) lets a TV that changes the volume only one step per press when Volume is held repeat normally again.
- **Arabic for everything on GitHub:** the install guide, configuration guide, security notes, changelog and release notes now come in Arabic too, and so does the store listing.

### 2.9

- **Prayer methods:** 14 methods and Hanafi Asr, picked on the TV; and the **Egyptian, UAE, Qatari and Moroccan leagues** (next kick-off).
- **Your clubs stand out:** a gold star on every match of your favourite clubs, and each club's next two matches, so Al Hilal's AFC Champions League Elite game shows next to the league one.
- **Text size** on the TV: Small, Medium or Large (5, 4 or 3 cards; the rest take turns in the last place).
- A short kick-off line that no longer gets cut or reversed in Arabic, and a new font, **IBM Plex Sans Arabic**.
- Module cards and Move mode, which never worked with the remote, are gone.

### 2.8

- **Everything on the TV, no computer needed** (hold OK on the Settings button > *Launcher settings*): the language (TV language, or one of 16: English, Arabic, Catalan, German, Spanish, French, Indonesian, Polish, Portuguese, Russian, Serbian (Latin), Thai, Turkish, Urdu, Chinese (Simplified and Traditional)), the wallpapers (HomeLab, Serene, **Kids**, **Islamic**, or a plain colour), **which cards show** (prayer times, weather, football, your clubs: each one on or off), and the **motion** (calm, lively or off).
- **The cards answer the remote:** from the apps press Up to reach them. OK on the clubs card jumps to the next club; OK on the others opens the settings.
- **A ready APK to download** from [Releases](https://github.com/techdev-lab/homelab-launcher/releases/latest) (2.7), and **favourite clubs** (2.6): up to 10 clubs, each one's next or live match in any competition.

Full history: [CHANGELOG.md](CHANGELOG.md).

### Download

| File | What it is |
|---|---|
| `HomeLab-Launcher-<version>.apk` | **The one most people want.** Everything: prayer times, Hijri date, weather, football cards, favourite clubs, all four wallpaper sets. |
| `HomeLab-Launcher-<version>-offline.apk` | The same without any network access (no weather or football). For a TV that must stay offline. |
| `SHA256SUMS.txt` | Checksums, to confirm the download is intact. |

Install it like any sideloaded app: `adb install HomeLab-Launcher-<version>.apk`, or copy it to the TV with an app such as *Send files to TV* or *Downloader* and open it there. It installs **next to** the stock home screen; making it the Home screen is a separate, reversible step ([INSTALL.md](docs/INSTALL.md)). Every release is built and signed by GitHub Actions from the tagged source ([how](docs/RELEASING.md)), so you do not need to trust a file sent by a person or an AI assistant.

**What works straight after installing, and what needs a computer once.** Google TV keeps three things for its own apps, so they take one step with a computer and `adb` (all in [INSTALL.md](docs/INSTALL.md), and all reversible):

| Feature | After installing the APK | How |
|---|---|---|
| Home screen with clock, Hijri date, prayer times, weather, football, clubs, wallpapers and all settings | Works: open *HomeLab Launcher* from your apps | Nothing to do |
| Your city for prayer times and weather | Needs a config file | Copy an example from `config/examples`, push it once ([CONFIG.md](docs/CONFIG.md)) |
| Open it with the Home button (replace Google's home screen) | Needs a computer once | `scripts/Set-TvhomeAsHome.ps1` ([INSTALL.md](docs/INSTALL.md) step 5) |
| YouTube button on the remote | Needs a computer once | One `adb` command ([INSTALL.md](docs/INSTALL.md) step 6) |
| Screensaver (gliding clock with the Hijri date and next prayer) | Needs a computer once | One `adb` command: Google TV's menu hides other screensavers (step 6) |

### What you get

| | |
|---|---|
| **Arabic and English, end to end** | Follows the TV's language, or its own: pick it in *Launcher settings*. In Arabic the whole screen is Arabic, right to left, including app names, league names and 156 team names, and the screensaver follows the same language. In English it is fully English. Every launcher string is also translated into Catalan, German, Spanish, French, Indonesian, Polish, Portuguese, Russian, Serbian (Latin), Thai, Turkish, Urdu (right to left) and Chinese (Simplified and Traditional); app, league and team names stay in English there. |
| **Prayer times, offline** | 19 calculation methods (Umm al-Qura by default, Egyptian, Gulf, Dubai, Qatar, Kuwait, Jordan, Morocco, Algeria, Tunisia, Turkey, Muslim World League, ISNA, Karachi, France, Russia, Singapore, Malaysia, Indonesia) and standard or Hanafi Asr, picked on the TV. Computed on the TV from the coordinates you set: no network and no location lookup. The first 14 are checked against api.aladhan.com to within 2 minutes; the last five use their published angles and are not yet checked against it; `prayer_adjust` shifts a time by a few minutes if your printed calendar differs. |
| **City picker, offline** | About 200 cities by region, picked with the remote in *Launcher settings > Prayer and Ramadan*. It stays through config pushes until `config.json` names another place. Times are in the city's own time zone. |
| **Hijri date** | Umm al-Qura calendar from the platform's ICU, next to the Gregorian date, with an adjustment of up to two days for countries that follow moon sighting. |
| **Ramadan** | Days to Ramadan all year (expected), then the day, the time left to the iftar or to the end of suhoor, the last ten nights and the days to Eid al-Fitr (expected). The start can be picked on the TV, up to two days either side. Silent. A visual alert at each prayer time. |
| **Makkah and Madinah live** | Two optional cards (one switch, off by default) that open the Saudi Quran TV or Saudi Sunnah TV live page in the app that handles the link. No player, no new permission. |
| **Football cards** | One card per league group, side by side, e.g. the Saudi Pro League and "the big European leagues". A live match first, otherwise the next kick-off within 7 days. The **Egyptian, UAE, Qatari and Moroccan leagues** work too (next kick-off, no live score). Matches of your favourite clubs carry a gold star. |
| **Wallpapers** | Four built-in sets, **HomeLab**, **Serene** **Kids** and **Islamic**, changing every few minutes, or a plain colour; picked on the TV. Your own pictures still work through the config. |
| **Settings on the TV** | Hold OK on the Settings button: language, apps per row, wallpapers and their dim, which cards show, text size, dock position, dock and clock look, digits, prayer method and Asr, prayer alert, Hijri date, favourite clubs, hidden apps, motion, and a *Check for updates* that asks GitHub for a newer release (online build; installs only after you confirm). No computer needed. |
| **Favourite clubs** | Pick up to 10 clubs with the remote (Al Hilal, Al Nassr, Man City...). One card shows each club's live or next two matches in any competition, league, cup or continental, one every 5 seconds, and every match of your clubs gets a gold star. |
| **Weather** | Current conditions for the same city (Open-Meteo, free, no key). |
| **Your dock** | The apps of your choice (YouTube, Netflix, Shahid, Jellyfin, an IPTV player, anything) in a row at the bottom or in a column at the side, the rest in a grid. |
| **Remote buttons** | The YouTube button on the Chromecast remote keeps working after the stock launcher is gone. |
| **Screensaver** | A thin clock that glides around the screen with the Hijri date, the next prayer and a slow colour glow (no burn-in). |
| **Screensaver faces** | Classic, large digital, round analog, Haram night (Makkah or Madinah) or Ramadan lanterns, three colour sets, optional change every 10 minutes and a preview, all in *Launcher settings > Screensaver*. |
| **Ramadan card** | Shows all year while its switch is on: days to Ramadan (expected), the day, or Eid. The iftar and suhoor times need a prayer place. |
| **VPN indicator** | Set your VPN app (e.g. WireGuard) and the Wi-Fi pill shows a green "VPN" capsule while the tunnel is up, red when it dropped. |
| **Self-update** | The `online` build tells you about a new version (daily check, can be switched off), downloads it from this project's GitHub when you press OK, checks its signature and lets Android ask you to confirm. The `offline` build has no network and no install permission. |
| **Two builds** | `online` (football, weather) and `offline` (no INTERNET permission at all). |
| **Small and private** | About 3 to 4 MB with fonts and 46 wallpapers. No analytics, no accounts, no ads. The offline build cannot reach the network. |

| English | Arabic | App grid |
|---|---|---|
| ![English home screen](docs/screenshots/home-english.png) | ![Arabic home screen](docs/screenshots/home-arabic.png) | ![App grid](docs/screenshots/app-grid.png) |

| Side dock, English (right) | Side dock, Arabic (left) |
|---|---|
| ![Side dock in English](docs/screenshots/side-dock-english.png) | ![Side dock in Arabic](docs/screenshots/side-dock-arabic.png) |

| Launcher settings, English | Launcher settings, Arabic |
|---|---|
| ![Glass settings in English](docs/screenshots/settings-glass-english.png) | ![Glass settings in Arabic](docs/screenshots/settings-glass-arabic.png) |

### Quick start

You need a Windows, macOS or Linux computer on the same Wi-Fi as the TV, and about 30 minutes.

1. **Read [docs/INSTALL.md](docs/INSTALL.md) once, end to end.** It has the exact order and the one trap that can put the TV in a boot loop.
2. Install the official [Android platform-tools](https://developer.android.com/tools/releases/platform-tools) (adb).
3. On the TV: update the system, enable Developer options and **Wireless debugging**, then pair:
   ```bash
   adb pair <TV-IP>:<PAIR-PORT> <CODE>
   adb connect <TV-IP>:<PORT>
   ```
4. [Download the APK](https://github.com/techdev-lab/homelab-launcher/releases/latest) (or [build it](#build)) and install it as a normal app, the stock home stays:
   ```bash
   adb install HomeLab-Launcher-<version>.apk
   ```
5. Copy `config/config.example.json`, set your city and leagues ([docs/CONFIG.md](docs/CONFIG.md)), push it:
   ```bash
   adb push config.json /sdcard/Android/data/com.gathin.tvhome/files/config.json
   ```
6. Make it the Home screen with `scripts/Set-TvhomeAsHome.ps1` (dry run first). Then turn on the YouTube button and the screensaver. See [INSTALL.md](docs/INSTALL.md).

> [!WARNING]
> **Never disable the stock launcher (`launcherx`) while `setupwraith` is still enabled.** Google TV then falls back to its setup wizard as the Home screen and can loop on boot. The script does it in the safe order; if you do it by hand, follow [INSTALL.md](docs/INSTALL.md) exactly. Rescue, if it happens: [factory reset with the button on the back](docs/INSTALL.md#rescue).

### Build

JDK 17 and the Android SDK (platform 34, build-tools 34) are needed.

```bash
cd launcher
./gradlew testOnlineReleaseUnitTest assembleOnlineRelease   # football + weather
./gradlew assembleOfflineRelease                             # no network at all
```

The APKs land in `launcher/app/build/outputs/apk/<flavor>/release/`. They are signed with your local debug key, which is fine for sideloading. Your own build cannot update a Release APK in place (different key): uninstall first, or keep to one source. Releases: [docs/RELEASING.md](docs/RELEASING.md).

### Repository layout

```
launcher/           Android app (Java), tests in app/src/test
config/             config.example.json and ready examples for a few cities
scripts/            PowerShell helpers: inventory, make-Home, one-shot kit, with a fake-TV test suite
wallpapers/         generated wallpapers built into the APK: homelab/ (12), serene/ (16), kids/ (12), islamic/ (6), with their generators
docs/               install guide, config reference, design notes, the build story, AI prompts, screenshots
```

### Permissions and privacy

| Permission or component | Build | What it is for |
|---|---|---|
| `INTERNET` | online only | Football (ESPN public scoreboard, and TheSportsDB's free API for the Egyptian, UAE, Qatari and Moroccan leagues), weather (Open-Meteo), the RSS feeds you configure, the update check (`api.github.com`: on tap and at most once a day) and the download of an update you asked for (`github.com`, `*.githubusercontent.com`). HTTPS only, short timeouts, capped responses. Nothing installs by itself. |
| `REQUEST_INSTALL_PACKAGES` | online only | Hands the launcher's own downloaded update to the Android installer, which asks you every time. |
| `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE` | both | The Wi-Fi pill. |
| `REQUEST_DELETE_PACKAGES` | both | Lets the tile menu ask the system to uninstall an app; the system shows its own confirmation. |
| `ACCESS_FINE_LOCATION` | both | Android 10 and later only let an app read the Wi-Fi network name with it. No code in the app calls a location API; the city for prayer times and weather is typed into the config. |
| Accessibility services (`HomeKeyService`, `InputKeyService`) | both, opt-in | Make the remote's Home and Input buttons work after the stock launcher is disabled. They see key events only, not window content, and stay off until you enable them. |
| Screensaver (`ClockDream`) | both | A daydream you pick in Settings. |

No analytics, no accounts, no crash reporting, no remote configuration. The full list of what the app and the install do to the TV is in [SECURITY.md](SECURITY.md).

### Status and limits

- Tested on **Chromecast with Google TV 4K** (`sabrina`, Android 14), **Xiaomi Mi TV MOOR2** (Android 11), **Xiaomi Mi TV Stick** (Android 9) and **TCL Smart TV Pro G08** (Android 14), see [Tested devices](docs/TESTED_DEVICES.md). The HD model (`boreal`) should behave the same but was not tested. Other Android TV devices: the app runs, but the Home switch steps differ.
- Prayer times: **19 methods** (Umm al-Qura by default, Egyptian, Gulf, Dubai, Qatar, Kuwait, Jordan, Morocco, Algeria, Tunisia, Turkey, MWL, ISNA, Karachi, France, Russia, Singapore, Malaysia, Indonesia) and standard or Hanafi Asr, picked on the TV or in the config, the first 14 tested against api.aladhan.com. A method can still differ by a few minutes from a printed national calendar; `prayer_adjust` shifts each time.
- Football data comes from ESPN's public scoreboard (Saudi Pro League, the big European leagues, the AFC and CAF Champions Leagues, the Gulf Cup) and, for the **Egyptian, UAE, Qatari and Moroccan leagues**, from TheSportsDB's free API: next kick-off only, no live scores. Kuwait, Jordan, Tunisia and Algeria are still missing.
- Arabic team names cover the Saudi league, the five big European leagues, the UEFA and AFC Champions League clubs (156 teams). Unknown teams show in English. Adding a league is a JSON edit: see [CONTRIBUTING.md](CONTRIBUTING.md).

### Contributing and support

- **A bug?** Open an issue with the bug-report form. It asks for the app version, the build and the device, and reminds you to remove IP addresses and keys.
- **Want to help?** [CONTRIBUTING.md](CONTRIBUTING.md) lists what is most useful: Arabic team names for more leagues, a free source for the Arab leagues still missing (and live scores for them), and testing on other devices.
- **A security problem?** Follow [SECURITY.md](SECURITY.md) instead of opening a public issue.

### Credits and license

HomeLab Launcher is a fork of the `tvhome` launcher from [Gathin23/cleanyourtv](https://github.com/Gathin23/cleanyourtv) (MIT), which is why the Android package is still `com.gathin.tvhome`. Fonts: Outfit and IBM Plex Sans Arabic, both SIL Open Font License 1.1. Data: ESPN public scoreboard, Open-Meteo. The glass dock and glass clock options were inspired by [tvOS Launcher](https://github.com/techgenius1/tvOS-Launcher) by techgenius (Apache-2.0); thank you. Details in [NOTICE.md](NOTICE.md). The *Scenes* home look is inspired by the home screen of [couch-tv](https://github.com/Seagey/couch-tv) by Seagey (MIT); its five scene pictures are used with credit, no code is taken.

MIT License, see [LICENSE](LICENSE).

---

## العربية

<div dir="rtl">

جُرّبت على Chromecast with Google TV 4K (أندرويد 14) وعلى Xiaomi Mi TV (أندرويد 11) وعلى Xiaomi Mi TV Stick (أندرويد 9) وعلى TCL Smart TV Pro (أندرويد 14): [وش انفحص](docs/TESTED_DEVICES.ar.md). بدون روت، وبدون حساب، وكل خطوة لها رجوع.

[قصة المشروع](docs/JOURNEY.ar.md) · [أوامر جاهزة للذكاء الاصطناعي](docs/AI_ASSISTANT_PROMPTS.ar.md)

أنا بنيت هذا التطبيق بمساعدة الذكاء الاصطناعي، وأذكرها من باب الشفافية.

أغلب من يستخدمه غالباً من المسلمين، أياً كانت لغتهم: اللانشر يجي بـ16 لغة، منها العربية والصينية، وقد تُضاف غيرها.

### ليش هذا المشروع؟

الشاشة الأصلية في Google TV مليانة إعلانات واقتراحات، وتكلم البيت العربي بالإنجليزي، وما تعرف شي عن الصلاة ولا عن الدوريات اللي نتابعها. هذا اللانشر يحل محلها بشاشة هادئة بتصميم زجاجي تعرض **المهم بنظرة وحدة**: تطبيقاتك، والصلاة الجاية، والطقس، ومباراة دوريك الجاية.

موجّه للبيوت المسلمة والعربية، لكنه مو مربوط بدولة: تختار مدينتك للصلاة، ودورياتك لبطاقات الكورة. المصري يحط دوري أبطال أفريقيا، والإماراتي دوري أبطال آسيا وكأس الخليج، والسعودي دوري روشن، وهكذا.

**تطبيق واحد بأربعة أشكال.** نفس ملف APK فيه أربع مجموعات خلفيات، تختار بينها بالريموت من *إعدادات المشغّل ← الخلفيات*، ومعها ستة ألوان سادة:

| الشكل | لمين | الخلفيات |
|---|---|---|
| **هوم لاب** | محبين الهوم لاب والتقنية | خوادم، عنقود سيرفرات كالنجوم، شاشة أوامر، دوائر، ممر مركز بيانات |
| **سكينة** | أي بيت: تلفزيون الوالد، مجلس الضيوف، صالة انتظار | عشر مناظر هادئة: الغروب، جبال في ضباب، ماء ساكن، كثبان، نجوم الليل، شفق، فجر على البحر… بدون أي شي شخصي |
| **أطفال** | تلفزيون الصغار | صاروخ في الفضاء، تحت البحر، قلعة وقوس قزح، ديناصورات لطيفة، بالونات، حديقة الليل |
| **إسلامية** | شكل ديني هادئ | الحرم المكي والكعبة، المسجد النبوي، ليلة رمضانية بالفوانيس، زخارف نجمية، هلال الصحراء، عقد مضيء. بدون أشخاص ولا كتابة |
| **لون سادة** | اللي ما يبي صورة | أسود، كحلي، فيروزي، أخضر، عنابي، رمادي |

التثبيت الجديد يبدأ على **سكينة**. **عندك جوجل تي في للأطفال؟** اختر خلفيات **أطفال**، وأطفئ بطاقات الكورة من الإعدادات، وصار جاهز لهم.

### الجديد في 4.0

- **التحديث صار سهل:** نسخة الإنترنت تنبهك بالإصدار الجديد، وتنزّله من صفحة المشروع لما تضغط موافق، وتفحص توقيعه، ويطلب أندرويد تأكيدك. اللي عنده إصدار 3 يثبّت 4.0 يدوياً مرة وحدة.
- **16 لغة**، منها الأردية والإندونيسية.
- **الصلاة:** اختيار المدينة بدون إنترنت (حوالي 200 مدينة)، وطريقة الحساب حسب الدولة، ومذاهب أهل السنة الأربعة للعصر.
- **بطاقة رمضان طول السنة:** العد التنازلي، ويوم رمضان، والعيد.
- **بطاقة البث المباشر من مكة والمدينة** (مطفية افتراضياً).
- **أشكال لشاشة التوقف:** رقمية كبيرة، وعقارب، وليل الحرم، وفوانيس رمضان.
- **خلفيات إسلامية** وصور أكثر في بقية المجموعات.
- **تصميم جديد لإعدادات المشغّل**، وتعامل أأمن مع ملف الإعدادات.

### الجديد في 3.1 و3.2

- **قائمة البلاطة (3.2):** اضغط OK مطولاً (أو زر القائمة) على بلاطة تطبيق تطلع لك قائمة قصيرة: **فتح** أو **إلغاء التثبيت**. والضغطة القصيرة تفتح التطبيق مثل قبل. إلغاء التثبيت يسلّمك لنافذة التأكيد حقت أندرويد نفسه، والمشغّل نفسه وتطبيقات النظام اللي ما تحدّثت ما تظهر لها.
- **افحص التحديثات (3.1.2):** زر جديد في *إعدادات المشغّل* يسأل GitHub عن أحدث إصدار ويقول لك لو إصدارك أقدم. ما ينزّل ولا يثبّت شي من نفسه، ونسخة بدون إنترنت تفتح لك صفحة الإصدارات بس.
- **الإعدادات تنطبق لما تطلع بزر Home (3.1.1):** عدد التطبيقات في الصف وحجم النص والرصيف والزوايا والأرقام والمظاهر صارت تظهر على طول، مو بعد زر الرجوع بس.
- **مظهر مشاهد (3.1.0، مطفي افتراضياً):** مشهد بكامل الشاشة مع ساعة كبيرة، وخمسة مشاهد تتبدّل (أو تتبع الشمس)، تختارها من *إعدادات المشغّل ← مظهر الشاشة الرئيسية*. وفيه كذلك مظهر **OLED** أسود سادة.
- **أخف على التلفزيونات الصغيرة (3.1.0):** ملف APK أصغر بكثير (الخلفيات صارت WebP)، والتلفزيون قليل الذاكرة يبدأ والتأثيرات الحيوية مطفية.
- **عدّاد الصلاة يطابق الشاشة (3.1.1):** البطاقة ما عادت تعرض دقيقة زيادة عن الوقتين اللي جنبها.

### الجديد في 3.0

أكبر إصدار من وقت ما تفرّع المشروع. كل خيار جديد قيمته الافتراضية شكل 2.9، فالترقية ما تغيّر شي لين تختار.

- **رمضان والصلاة:** في رمضان بطاقة تعدّ تنازلياً **للإفطار** ولنهاية **السحور**؛ وبعد كل وقت صلاة بدقائق تكتب بطاقة الصلاة إن الوقت حان (بدون صوت)؛ و**التاريخ الهجري** تقدر تحرّكه حتى يومين للبلدان اللي تتبع رؤية الهلال.
- **رصيف على الجنب:** حط تطبيقاتك المفضلة في عمود في نهاية جهة القراءة، على **اليمين** في الشاشة الإنجليزية وعلى **اليسار** في العربية، وباقي التطبيقات بجانبه. والصف تحت (شكل 2.9) يبقى الافتراضي.
- **أشكال أكثر، كلها من التلفزيون:** رصيف زجاجي عائم أو مسطح، وزوايا ناعمة أو عادية، وساعة زجاجية، و**أرقام عربية** بأي لغة، ودرجة تعتيم الخلفية.
- **إخفاء التطبيقات** من الشبكة، و**تجاهل زر في الريموت** ينضغط بالغلط، ورجوع المباريات والطقس بسرعة بعد تشغيل بدون شبكة.
- **شاشة إعدادات أهدى، ومفتاح لتلفزيونات تتعثر بالأزرار المضغوطة:** إعدادات المشغّل صارت أربعة أقسام زجاجية بمعاينات، و*أزرار الريموت* (تشغيل أو إيقاف) يخلّي تلفزيوناً كان الضغط المطوّل على الصوت فيه يغيّر خطوة واحدة فقط يتكرر عادي.
- **العربي لكل شي في GitHub:** دليل التثبيت ودليل الإعدادات وملاحظات الأمان وسجل التغييرات وملاحظات الإصدار صارت بالعربي كذلك، وصفحة المتاجر بعد.

### 2.9

- **طرق حساب الصلاة:** 14 طريقة والعصر الحنفي من التلفزيون؛ و**الدوري المصري والإماراتي والقطري والمغربي** (المباراة الجاية).
- **أنديتك واضحة:** نجمة ذهبية على كل مباراة لأنديتك المفضلة، ومباراتين لكل نادٍ، فتطلع مباراة الهلال في النخبة الآسيوية جنب مباراة الدوري.
- **حجم النص** من التلفزيون: صغير أو متوسط أو كبير (٥ أو ٤ أو ٣ بطاقات، والباقي يتناوب في آخر مكان).
- سطر موعد المباراة صار قصير وما يتقص ولا ينقلب بالعربي، وخط جديد **IBM Plex Sans Arabic**.
- شلنا «بطاقات الوحدات» و«وضع النقل» لأنها ما كانت تشتغل بالريموت.

### 2.8

- **كل شي من التلفزيون بدون كمبيوتر** (ضغطة مطوّلة على زر الإعدادات ← *إعدادات المشغّل*): اللغة (لغة التلفزيون أو واحدة من 16 لغة، كل لغة باسمها)، والخلفيات (هوم لاب، سكينة، **أطفال**، **إسلامية**، أو لون سادة)، و**أي البطاقات تظهر** (مواقيت الصلاة، الطقس، الكورة، أنديتك: كل وحدة تشغّلها أو تطفيها)، و**الحركة** (هادئة، حيوية، بدون).
- **البطاقات تتحرك لها بالأسهم:** من التطبيقات اضغط فوق توصلها. OK على بطاقة الأندية ينقلك للنادي اللي بعده، وعلى الباقي يفتح الإعدادات.
- **ملف APK جاهز للتنزيل** من [صفحة الإصدارات](https://github.com/techdev-lab/homelab-launcher/releases/latest) (2.7)، و**أنديتك المفضلة** (2.6): حتى 10 أندية، مباراة كل نادٍ الجاية أو المباشرة في أي بطولة.

كل التغييرات: [CHANGELOG.md](CHANGELOG.ar.md).

### التنزيل

| الملف | وش هو |
|---|---|
| `HomeLab-Launcher-<الإصدار>.apk` | **اللي يبيه أغلب الناس.** كل شي: الصلاة، الهجري، الطقس، الكورة، الأندية المفضلة، وأربع مجموعات للخلفيات. |
| `HomeLab-Launcher-<الإصدار>-offline.apk` | نفسه بدون أي اتصال إنترنت (بدون طقس وكورة). لتلفزيون لازم يبقى بدون إنترنت. |
| `SHA256SUMS.txt` | بصمات الملفات، تتأكد إن التنزيل سليم. |

تثبّته مثل أي تطبيق من برا المتجر: `adb install HomeLab-Launcher-<الإصدار>.apk`، أو تنقله للتلفزيون بتطبيق مثل *Send files to TV* أو *Downloader* وتفتحه هناك. ينزل **جنب** الشاشة الأصلية، وتحويله للشاشة الرئيسية خطوة ثانية لها رجوع ([دليل التثبيت](docs/INSTALL.ar.md)). كل إصدار يبنيه ويوقّعه GitHub Actions من الكود نفسه ([كيف](docs/RELEASING.md))، فما تحتاج تثق بملف أرسله لك شخص أو ذكاء اصطناعي.

**وش يشتغل مباشرة بعد التثبيت، ووش يحتاج كمبيوتر مرة وحدة.** جوجل تي في يحتفظ بثلاث أشياء لتطبيقاته، فتحتاج خطوة وحدة بكمبيوتر و`adb` (كلها في [دليل التثبيت](docs/INSTALL.ar.md)، وكلها لها رجوع):

| الميزة | بعد تثبيت الملف | الطريقة |
|---|---|---|
| الشاشة الرئيسية: الساعة، الهجري، الصلاة، الطقس، الكورة، الأندية، الخلفيات، وكل الإعدادات | تشتغل: افتح *HomeLab Launcher* من تطبيقاتك | ما تسوي شي |
| مدينتك للصلاة والطقس | تحتاج ملف إعدادات | انسخ مثال من `config/examples` وادفعه مرة ([الإعدادات](docs/CONFIG.ar.md)) |
| يفتح بزر الهوم (بدل شاشة جوجل) | كمبيوتر مرة وحدة | السكربت `scripts/Set-TvhomeAsHome.ps1` ([دليل التثبيت](docs/INSTALL.ar.md) الخطوة 5) |
| زر يوتيوب في الريموت | كمبيوتر مرة وحدة | أمر `adb` واحد ([دليل التثبيت](docs/INSTALL.ar.md) الخطوة 6) |
| شاشة التوقف (ساعة تنساب مع الهجري والصلاة الجاية) | كمبيوتر مرة وحدة | أمر `adb` واحد: قائمة جوجل تي في تخفي شاشات التوقف الثانية (الخطوة 6) |

### وش فيه؟

| | |
|---|---|
| **عربي وإنجليزي بالكامل** | يتبع لغة التلفزيون، أو لغته الخاصة: تختارها من *إعدادات المشغّل*. بالعربي الشاشة كلها عربي من اليمين لليسار، حتى أسماء التطبيقات (يوتيوب، شاهد، جيليفين…) والدوريات و156 فريقاً، وشاشة التوقف تتبع نفس اللغة. بالإنجليزي كلها إنجليزي. ونصوص المشغّل مترجمة كمان لـ14 لغة ثانية منها الأردية (من اليمين لليسار)، وأسماء التطبيقات والدوريات والفرق فيها بالإنجليزي. |
| **مواقيت الصلاة بدون إنترنت** | 19 طريقة حساب (أم القرى الافتراضية، والمصرية، والخليج، ودبي، وقطر، والكويت، والأردن، والمغرب، والجزائر، وتونس، وتركيا، ورابطة العالم الإسلامي، وأمريكا الشمالية، وكراتشي، وفرنسا، وروسيا، وسنغافورة، وماليزيا، وإندونيسيا) والعصر على مذهب الجمهور أو الحنفي، تختارها من التلفزيون. تنحسب على الجهاز من إحداثيات مدينتك، بدون إنترنت وبدون تحديد موقع. أول 14 طريقة فرقها عن api.aladhan.com أقل من دقيقتين (والخمس الأخيرة بزواياها المنشورة ولم تقارن بعد)، و`prayer_adjust` يعدّل الوقت دقائق لو تقويم بلدك يفرق. |
| **اختيار المدينة بدون إنترنت** | حوالي 200 مدينة حسب المنطقة، تختارها بالريموت من *إعدادات المشغّل ← الصلاة ورمضان*. يبقى الاختيار بعد دفع الإعدادات إلى أن يحدد `config.json` مكاناً آخر. المواقيت بساعة المدينة المختارة ومنطقتها الزمنية. |
| **التاريخ الهجري** | تقويم أم القرى، جنب الميلادي، مع تعديل حتى يومين للبلدان اللي تتبع رؤية الهلال. |
| **رمضان** | الأيام الباقية لرمضان طوال السنة (متوقع)، ثم رقم اليوم والوقت الباقي للإفطار أو لنهاية السحور، والعشر الأواخر، والأيام الباقية لعيد الفطر (متوقع). وتقدر تختار بداية الشهر من التلفزيون حتى يومين قبل أو بعد. بدون صوت. وتنبيه على الشاشة عند كل صلاة. |
| **أشكال شاشة التوقف** | كلاسيكي، رقمي كبير، عقارب، ليل الحرم (مكة أو المدينة) أو فوانيس رمضان، وثلاثة ألوان وتبديل اختياري كل 10 دقائق ومعاينة، من *إعدادات المشغّل ← شاشة التوقف*. |
| **بطاقة رمضان** | تظهر طوال السنة ما دام مفتاحها مفعّلاً: الأيام الباقية (متوقع) أو رقم اليوم أو العيد. وقتا الإفطار والسحور يحتاجان مكان الصلاة. |
| **مكة والمدينة مباشر** | بطاقتان اختياريتان (مفتاح واحد، مطفأ افتراضياً) تفتحان صفحة البث المباشر لقناة القرآن الكريم أو قناة السنة النبوية السعودية في التطبيق اللي يفتح الرابط. بدون مشغّل وبدون صلاحية جديدة. |
| **بطاقات الكورة** | بطاقة لكل مجموعة دوريات جنب بعض، مثلاً: الدوري السعودي، والدوريات الأوروبية الكبرى. المباشر أولاً، وإلا أقرب مباراة خلال 7 أيام. و**الدوري المصري والإماراتي والقطري والمغربي** صارت تشتغل (المباراة الجاية، بدون نتيجة مباشرة). ومباريات أنديتك المفضلة عليها نجمة ذهبية. |
| **الخلفيات** | أربع مجموعات داخل التطبيق، **هوم لاب** و**سكينة** و**أطفال** و**إسلامية**، تتبدّل كل كم دقيقة، أو لون سادة؛ تختارها من التلفزيون. صورك الخاصة تشتغل من ملف الإعدادات. |
| **الإعدادات من التلفزيون** | ضغطة مطوّلة على زر الإعدادات: اللغة، عدد التطبيقات في الصف، الخلفيات وتعتيمها، أي البطاقات تظهر، حجم النص، مكان الرصيف وشكله وشكل الساعة، الأرقام، طريقة حساب الصلاة والعصر، تنبيه الصلاة، التاريخ الهجري، الأندية المفضلة، التطبيقات المخفية، الحركة، و«افحص التحديثات» اللي يسأل GitHub عن إصدار أحدث (نسخة الإنترنت؛ وما ينثبّت شيء من تلقاء نفسه). بدون كمبيوتر. |
| **أنديتك المفضلة** | تختار حتى 10 أندية بالريموت (الهلال، النصر، مانشستر سيتي…). بطاقة وحدة تعرض مباراتين لكل نادٍ (المباشرة أو الجاية) في أي بطولة: الدوري أو الكأس أو النخبة الآسيوية أو أبطال أوروبا، مباراة كل 5 ثواني، وكل مباراة لأنديتك عليها نجمة ذهبية. |
| **الطقس** | لنفس المدينة (Open-Meteo، مجاني وبدون مفتاح). |
| **رصيف تطبيقاتك** | التطبيقات اللي تختارها (يوتيوب، نتفليكس، شاهد، جيليفين، برنامج IPTV، أي شي) في صف تحت أو في عمود على الجنب، والباقي في شبكة. |
| **زر يوتيوب في الريموت** | يبقى شغّال بعد ما نوقف اللانشر الأصلي. |
| **شاشة توقف** | ساعة رفيعة تنساب على الشاشة، معها الهجري والصلاة الجاية ووهج يتغيّر لونه بهدوء (تحمي الشاشة من الحرق). |
| **علامة الـVPN** | لو حطيت تطبيق الـVPN (مثل WireGuard) في الإعدادات، يطلع جنب كلمة واي فاي **VPN بالأخضر** وقت ما يكون شغّال، وبالأحمر لو انقطع. |
| **التحديث الذاتي** | نسخة `online` تنبهك بالإصدار الجديد (فحص يومي تقدر تطفيه)، وتنزّله من GitHub الخاص بالمشروع لما تضغط OK، وتفحص توقيعه، ويطلب أندرويد تأكيدك. ونسخة `offline` بدون شبكة وبدون صلاحية تثبيت. |
| **نسختين** | `online` (كورة وطقس) و`offline` (بدون صلاحية إنترنت أبداً). |
| **خفيف وخاص** | حوالي 4 ميغابايت مع الخطوط و46 خلفية. لا تتبع ولا حسابات ولا إعلانات. نسخة offline ما تقدر توصل للإنترنت أصلاً. |

| بالعربي | بالإنجليزي | شبكة التطبيقات |
|---|---|---|
| ![الشاشة الرئيسية بالعربي](docs/screenshots/home-arabic.png) | ![الشاشة الرئيسية بالإنجليزي](docs/screenshots/home-english.png) | ![شبكة التطبيقات](docs/screenshots/app-grid.png) |

| الرصيف الجانبي بالعربي (يسار) | الرصيف الجانبي بالإنجليزي (يمين) |
|---|---|
| ![الرصيف الجانبي بالعربي](docs/screenshots/side-dock-arabic.png) | ![الرصيف الجانبي بالإنجليزي](docs/screenshots/side-dock-english.png) |

| إعدادات المشغّل بالعربي | إعدادات المشغّل بالإنجليزي |
|---|---|
| ![الإعدادات الزجاجية بالعربي](docs/screenshots/settings-glass-arabic.png) | ![الإعدادات الزجاجية بالإنجليزي](docs/screenshots/settings-glass-english.png) |

### البداية السريعة

تحتاج كمبيوتر (ويندوز أو ماك أو لينكس) على نفس الواي فاي حق التلفزيون، والريموت، وحوالي نص ساعة.

1. **اقرأ [دليل التثبيت](docs/INSTALL.ar.md) مرة كاملة قبل ما تبدأ.** فيه الترتيب الصحيح، والفخ الوحيد اللي ممكن يدخل الجهاز في إعادة تشغيل متكررة.
2. **اكتب كلمة سر الواي فاي على ورقة.**
3. نزّل أداة [Android platform-tools](https://developer.android.com/tools/releases/platform-tools) الرسمية (فيها `adb`).
4. في التلفزيون: حدّث النظام، فعّل Developer options (اضغط 7 مرات على Android TV OS build في About)، وشغّل **Wireless debugging**، ثم:
   ```bash
   adb pair <TV-IP>:<PAIR-PORT> <CODE>
   adb connect <TV-IP>:<PORT>
   ```
5. [نزّل ملف APK](https://github.com/techdev-lab/homelab-launcher/releases/latest) (أو ابنِه من قسم «بناء التطبيق» تحت) وثبّته كتطبيق عادي (الشاشة الأصلية تبقى):
   ```bash
   adb install HomeLab-Launcher-<version>.apk
   ```
6. انسخ `config/config.example.json` أو ملف مدينة من مجلد `config/examples`، عدّل المدينة والدوريات والتطبيقات، وادفعه:
   ```bash
   adb push config.json /sdcard/Android/data/com.gathin.tvhome/files/config.json
   ```
7. خلّه الشاشة الرئيسية بالسكربت `scripts/Set-TvhomeAsHome.ps1` (يجرب أول بدون تغيير)، ثم فعّل زر يوتيوب وشاشة التوقف. التفاصيل في [دليل التثبيت](docs/INSTALL.ar.md).

> ⚠️ **تحذير:**
> **لا توقف اللانشر الأصلي `launcherx` وحزمة `setupwraith` لسه شغّالة.** Google TV ساعتها يخلي معالج الإعداد هو الشاشة الرئيسية، والجهاز ممكن يعلق في إعادة تشغيل. السكربت يسويها بالترتيب الصحيح. ولو صارت، الحل: **اضغط مطوّلاً الزر اللي ورا الكروم كاست لين اللمبة تصير صفراء ثم بيضاء** (factory reset). كل التفاصيل في [قسم الإنقاذ](docs/INSTALL.ar.md#الإنقاذ).

### أسماء الدوريات اللي تشتغل

`ksa.1` دوري روشن · `ksa.kings.cup` كأس الملك · `afc.champions` أبطال آسيا · `caf.champions` أبطال أفريقيا · `caf.confed` الكونفدرالية · `global.gulf_cup` كأس الخليج · `uefa.champions` أبطال أوروبا · `eng.1` الإنجليزي · `esp.1` الإسباني · `ita.1` الإيطالي · `ger.1` الألماني · `fra.1` الفرنسي · `fifa.worldq.afc` و`fifa.worldq.caf` تصفيات كأس العالم · `tsdb.4829` الدوري المصري · `tsdb.4678` الدوري الإماراتي · `tsdb.4663` دوري نجوم قطر · `tsdb.4520` البطولة المغربية.

**الدوريات العربية:** الدوري المصري والإماراتي والقطري والمغربي صارت تجي من مصدر ثاني مجاني (TheSportsDB): المباراة الجاية فقط، بدون نتيجة مباشرة. الكويتي والأردني والتونسي والجزائري لسه ما لقينا لها مصدر.

### مواقيت الصلاة

**19 طريقة حساب** تختارها من التلفزيون أو الإعدادات: أم القرى (الافتراضية)، المصرية، الخليج، دبي، قطر، الكويت، الأردن، المغرب، الجزائر، تونس، تركيا، رابطة العالم الإسلامي، أمريكا الشمالية، كراتشي، فرنسا، روسيا، سنغافورة، ماليزيا، إندونيسيا، والعصر على مذهب الجمهور أو الحنفي. أول 14 طريقة مختبرة مقابل api.aladhan.com بفرق دقيقتين كحد أقصى، لكنها ممكن تختلف دقائق عن التقويم المطبوع في بلدك؛ و`prayer_adjust` يقدّم أو يؤخّر كل وقت.

### الصلاحيات والخصوصية

| الصلاحية أو المكوّن | النسخة | وش تسوي |
|---|---|---|
| `INTERNET` | online فقط | الكورة (مصدر ESPN العام، وTheSportsDB المجاني للدوري المصري والإماراتي والقطري والمغربي) والطقس (Open-Meteo) وخلاصات RSS اللي تضبطها، وفحص التحديث (`api.github.com`: عند الضغط ومرة في اليوم على الأكثر) وتنزيل التحديث الذي تطلبه (`github.com` و`*.githubusercontent.com`). HTTPS فقط، ومهلات قصيرة، وحجم محدود. وما يتثبّت شي من تلقاء نفسه. |
| `REQUEST_INSTALL_PACKAGES` | online فقط | يسلّم تحديث المشغّل نفسه لمثبّت أندرويد، وهو يسألك كل مرة. |
| `ACCESS_NETWORK_STATE` و`ACCESS_WIFI_STATE` | النسختين | شريحة الواي فاي. |
| `REQUEST_DELETE_PACKAGES` | النسختين | تخلي قائمة البلاطة تطلب من النظام إلغاء تثبيت تطبيق؛ ونافذة النظام هي اللي تعرض التأكيد. |
| `ACCESS_FINE_LOCATION` | النسختين | أندرويد 10 وما فوق ما يخلي التطبيق يقرأ اسم شبكة الواي فاي إلا بها. التطبيق ما يستدعي أي واجهة موقع؛ المدينة تكتبها في الإعدادات. |
| خدمات إمكانية الوصول (`HomeKeyService` و`InputKeyService`) | النسختين، اختيارية | تشغّل زرّي Home وInput في الريموت بعد إيقاف اللانشر الأصلي. ترى ضغطات الأزرار فقط، مو محتوى الشاشة، وتبقى مطفية لين تفعّلها. |
| شاشة التوقف (`ClockDream`) | النسختين | تختارها من الإعدادات. |

بدون تتبع ولا حسابات ولا تقارير أعطال ولا إعدادات عن بُعد. كل التفاصيل في [SECURITY.md](SECURITY.ar.md).

### بناء التطبيق

تقدر تنزّل الملف جاهز من [الإصدارات](https://github.com/techdev-lab/homelab-launcher/releases/latest)، أو تبنيه بنفسك. تحتاج JDK 17 وAndroid SDK (المنصة 34):

```bash
cd launcher
./gradlew testOnlineReleaseUnitTest assembleOnlineRelease
```

### المساهمة والدعم

- **مشكلة؟** افتح بلاغاً من نموذج «Bug report». يسألك عن إصدار التطبيق والنسخة والجهاز، ويذكّرك تشيل عناوين IP والمفاتيح.
- **تبي تساهم؟** [CONTRIBUTING.md](CONTRIBUTING.ar.md) فيه أنفع المساهمات: أسماء فرق عربية لدوريات أكثر، ومصدر مجاني للدوريات العربية الناقصة (ونتائجها المباشرة)، والتجربة على أجهزة ثانية.
- **ثغرة أمنية؟** اتبع [SECURITY.md](SECURITY.ar.md) وما تفتح بلاغاً عاماً.

### الشكر والرخصة

المشروع مبني على لانشر `tvhome` من مشروع [Gathin23/cleanyourtv](https://github.com/Gathin23/cleanyourtv) (رخصة MIT)، ولهذا اسم الحزمة `com.gathin.tvhome`. الخطوط: Outfit وIBM Plex Sans Arabic (رخصة SIL OFL 1.1). البيانات: ESPN وOpen-Meteo. خيارا الرصيف الزجاجي والساعة الزجاجية مستوحيان من [tvOS Launcher](https://github.com/techgenius1/tvOS-Launcher) للمطوّر techgenius (رخصة Apache-2.0)، له الشكر. التفاصيل في [NOTICE.md](NOTICE.ar.md). مظهر «مشاهد» للشاشة الرئيسية مستوحى من [couch-tv](https://github.com/Seagey/couch-tv) للمطوّر Seagey (رخصة MIT)، وصور مشاهده الخمس مستعملة مع الشكر، ولم يؤخذ منه أي كود.

رخصة MIT، شوف [LICENSE](LICENSE).

</div>
