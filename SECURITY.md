# Security

[English](SECURITY.md) · [العربية](SECURITY.ar.md)

## What the app can do

- **offline build:** no INTERNET permission. It cannot reach the network.
- **online build:** HTTPS requests to the ESPN scoreboard, TheSportsDB, Open-Meteo, and RSS feeds you configure — 8-second timeouts, a 768 KB response cap, no redirects followed, plus the update check and the self-update described below.
- **Update check (online build):** an HTTPS GET to `api.github.com` for the newest version tag, on *Check for updates* and at most once a day when Home opens (switch in *Launcher settings > System*, on by default). 6-second timeouts, a 64 KB response cap, no redirects followed. Nothing is sent about you or the TV beyond what any HTTPS request carries, and nothing is downloaded by the check.
- **`REQUEST_INSTALL_PACKAGES` (online build only):** needed so the launcher can hand its own newer APK to the Android installer when you ask. The address is fixed in the code (the release of the tag under `github.com/techdev-lab/homelab-launcher`); redirects are followed only over HTTPS to `github.com` and `*.githubusercontent.com`, five at most; the file is size-capped and kept in the app's private cache; it is refused unless it has the same package name, a higher `versionCode` and the same signing certificate as the installed app. Android asks you to allow the app once and shows its own confirm dialog every time: nothing installs silently. The offline build has neither permission.
- No location lookup: the place for prayer times and weather is typed into `config.json` or picked from the built-in city list on the TV, and no code in the app calls a location API. The manifest does declare `ACCESS_FINE_LOCATION`, because Android 10 and later only let an app read the Wi-Fi network name (shown in the Wi-Fi pill) with it. In the online build, having a place (either way) starts weather requests to Open-Meteo with its coordinates, unless weather is switched off.
- `HomeKeyService` and `InputKeyService` are accessibility services limited to key events (`canRequestFilterKeyEvents`, no `canRetrieveWindowContent`). They do not read window content, and every key they do not handle passes through untouched. Both are opt-in: they stay off until you enable them.
- No analytics, accounts, crash reporting or remote configuration.

## Settings file

`config.json` lives in the app's external files directory, which other apps can write on Android 8 to 10. It is read as untrusted input: 64 KB at most, typed values only, and package, action and component names are checked before anything is started. It can still choose which installed apps and vendor screens the launcher opens. The launcher settings screen cannot be opened by other apps.

## What the install does to the TV

- Packages are only disabled (`pm disable-user`), never uninstalled. Every change has a written rollback.
- Wireless debugging is needed during the install. **Turn it off when you are done**: anyone on your network who can pair could otherwise control the TV.
- Release APKs are built and signed by GitHub Actions from the tagged source with the project key (see [docs/RELEASING.md](docs/RELEASING.md)). An APK you build yourself on your own computer is signed with your own debug key instead, so its fingerprint will differ. Verify any APK you did not build yourself, as below.

## Checking an APK

Every release publishes `SHA256SUMS.txt` next to the APKs. Check the file, then check who signed it:

```
sha256sum --ignore-missing -c SHA256SUMS.txt
apksigner verify --print-certs HomeLab-Launcher-<version>.apk
```

The line `Signer #1 certificate SHA-256 digest` must be:

```
14849bdb3ed13523f75eede24e6b8cc36270d3a6f8f4bcb86f454311c616affe
```

This fingerprint is public. The release workflow and `scripts/Test-Release.ps1` both pin it, and the workflow stops before publishing an APK that carries any other certificate. The project signs every release with one long-lived key, so a different fingerprint on a file that claims to be a release means the file did not come from this project: do not install it, and open an issue or use the private reporting below. If the project ever has to change its key, the change will be announced in `CHANGELOG.md` and on the Releases page before any APK signed with the new key is published.

## Reporting a problem

Open a GitHub issue for bugs. For a security issue, use GitHub's private vulnerability reporting on this repository instead of a public issue.
