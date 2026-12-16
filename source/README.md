# ADDITIONAL-ANY-CD

An Android app built with Kotlin and Jetpack Compose for tracking free games across Epic Games Store, Steam, and GOG.

## Included features

- Free-game tracking across Epic, Steam, and GOG
- Sorting and store filters
- New-game and last-chance notifications, with per-store first-run baselines and duplicate suppression
- Live offer countdowns
- Home-screen widget
- Store-blocked / VPN warning banner
- Game details sheet
- Appearance settings (system, light, dark)
- Persian and English interface strings
- GitHub-based update checker

The account vault, multi-region price search, additional widget sizes, and extra themes are not included in this source package.

## Android requirements

- Android Studio Koala or newer
- JDK 17
- Android SDK 34
- Gradle 8.7
- Minimum Android version: Android 8.0 (API 26)
- Application ID: `com.additionalany.app`
- App version: `3.2.1` (version code `1`)

The repository does not include a Gradle Wrapper. Android Studio can sync the project directly; for a terminal build, install Gradle 8.7 and run:

```bash
gradle :app:assembleDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Build APK with GitHub Actions

The workflow at `.github/workflows/build-apk.yml` runs on pushes to `main` or `master`, pull requests, and manual dispatches. After a successful run, download the artifact named `ADDITIONAL-ANY-CD-v3.2.2-debug-apk` from that workflow run's **Artifacts** section.

## Project layout

```text
app/src/main/java/com/additionalany/app/
├── data/
│   ├── model/          Game and GameDetails models
│   ├── remote/         Retrofit services for Epic, Steam, GOG, and GitHub
│   ├── repository/     GamesRepository
│   └── local/          DataStore-backed preferences
├── ui/
│   ├── theme/          Material 3 theme
│   ├── components/     Reusable Compose components
│   ├── screens/        Home and settings screens
│   └── navigation/     Navigation graph
├── notification/       Notification and WorkManager implementation
├── widget/             Glance home-screen widget
└── util/               Locale and HTML helpers
```

## Known limitations to verify

- Store endpoints have not been live-tested in this environment. The Epic and Steam endpoints are community-used endpoints; the GOG endpoint is less certain and may need query-parameter changes.
- The launcher icon is a simple placeholder vector, not a final brand identity.
- Vazirmatn font files are not bundled; the current app uses its configured fallback font family.
- No automated unit or UI tests are included in this source package.

Treat the store integrations as needing a live-network check before relying on them for alerts or availability decisions.
