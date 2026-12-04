<div align="center">

<img src="media-resources/app_icon.png" width="160" alt="GitHub App Market icon" />

# GitHub App Market

**Discover Android apps and projects from GitHub.**

</div>

GitHub App Market is a simple Android app marketplace for apps that publish their releases on GitHub:
search, browse what is popular or recently updated, save favorites, download and install.

It is a customized build of the open-source **Komi Store** project (Apache License 2.0) — see [NOTICE.md](NOTICE.md).
The official GitHub App Market logo is stored in `media-resources/github_app_market_logo_official.jpg`.

## App at a glance

| | |
|---|---|
| Application name | GitHub App Market |
| Application ID | `com.githubappmarket.app` (the Kotlin namespace stays `zed.rainxch.githubstore`) |
| Version | `1.9.7` (`versionCode` 190205) |
| Min / target / compile SDK | 26 / 36 / 36 |
| Gradle / AGP / Kotlin | 8.14.3 / 8.13.2 / 2.3.10 (Compose Multiplatform 1.10.3) |
| Android module | `:composeApp` |

Navigation: **Home** (feed + search field) · **Explore** (trending / releases / popular) ·
**Search** (GitHub open-source leaderboard + repository search) ·
**Downloads** (downloads, ready-to-install apps and updates) · **Favorites** · **Settings**
(GitHub account, appearance, downloads, About; power-user options are under *Advanced*).

## GitHub open-source leaderboard

The **Search** page opens on a GitHub open-source leaderboard and turns into repository search as soon as you type.
The leaderboard ranks public GitHub repositories by stars: an overall top list plus 16 categories
(AI / ML, Web, mobile, developer tools, games, databases, DevOps, learning resources, Python, TypeScript,
Rust, Go, Kotlin, Java, C++ and more). Each row shows rank, owner, description, stars, forks and language,
and opens the normal repository details page. The seed dataset lives in
`composeApp/src/commonMain/composeResources/files/leaderboard.json` (538 de-duplicated projects, updated 2026-04-12;
regenerate it with any GitHub Search API script and rebuild).

## Clay look (soft 3D)

The default look is **Claymorphism**: soft, inflated cards with a cast shadow and a glow on the lit edge, a floating
tab bar, pressed-in search fields, glossy pill buttons. It follows the system **Morning** (light) / **Night** (dark) mode, or
you can pick one in *Settings → App settings → Appearance*; the accent can be Blue (default), Red, Green, Gold or Graphite.
The previous "Manga" look is still available in the same place.
Implementation: `core/presentation/.../personality/clay/ClayStyle.kt` (plain Compose drawing: no blur, no off-screen layers,
so it stays smooth in long lists) used by the Classic-personality components (`KomiSurface`, buttons, chips, bottom bar, text field).

## Self-update (OTA)

This fork also publishes **the store itself** as a GitHub Release, so future versions do not need a browser
download. On launch the app registers itself as an installed app whose source is
`CianLaw/github-app-market` (throttled to one check every 6 hours), and the regular periodic update worker
checks it too. A new release shows up under **Apps → Updates** with the usual badge and installs in-app.

* Release tag and `versionName` must match (for example `v1.9.7` / `1.9.7`).
* The release asset must be an `.apk`; the resolver compares `versionCode` and validates both package name
  and signing certificate before installing.
* The release signing key lives outside the repository (`keystore.properties` + `keystore/`, both git-ignored).
  Keep the same key for every release, otherwise Android refuses to update over the installed copy.

## Build a signed release APK

Create `keystore.properties` in the repository root (never commit it):

```
storeFile=keystore/app-market-release.jks
storePassword=…
keyAlias=…
keyPassword=…
```

Then:

```
./gradlew :composeApp:assembleRelease
```

Output: `composeApp/build/outputs/apk/release/composeApp-release.apk`.

## Build the debug APK (AndroidIDE on a phone, or any machine)

Requirements: JDK 17 or newer, Android SDK platform **36** and build-tools **36.0.0**, internet access for the first sync.

```
./gradlew --version
./gradlew :composeApp:assembleDebug --stacktrace
```

Output: `composeApp/build/outputs/apk/debug/composeApp-debug.apk` — signed with the standard Android **debug** key.
No release keystore, password or secret is needed or stored in this repository.

Phone tips
* Memory profile is in `gradle.properties` (`org.gradle.jvmargs` 3 GB, `kotlin.daemon.jvmargs` 2 GB, no parallel module builds).
  If the build stops with *OutOfMemoryError* / *Gradle daemon disappeared*, lower them (e.g. 2560M / 1536M) and close other apps;
  on 12 GB+ phones you can raise them.
* `ktlintFormat` no longer runs before every compile. To format sources on demand: `./gradlew ktlintFormat`
  (or `-PktlintFormatOnBuild=true`).
* If AGP's `aapt2` cannot run on your device, AndroidIDE substitutes its own ARM64 `aapt2`
  (`android.aapt2FromMavenOverride`). An `aapt2` that is older than AGP 8.13.2 can fail with AAPT2 errors; use a current AndroidIDE.
* If the configuration cache causes trouble in your IDE, add `--no-configuration-cache`.

## Configuration

* `local.properties` (optional, never commit it): `GITHUB_CLIENT_ID=<your GitHub OAuth app client id>`.
  Without it the project's default public OAuth client id (device-flow sign-in) is used. Sign-in is optional.
* Home, Explore, search and sign-in helpers use the GitHub API and the original project's public backend (`https://api.github-store.org`).
  Nothing is hard-coded or mocked; if a service is unreachable the app shows a friendly error with optional technical details.

## Build status

`./gradlew :composeApp:assembleDebug` and `./gradlew :composeApp:assembleRelease` were both verified on
JDK 17 + Android SDK 36 (Linux): 1464 tasks, release APK 43 MB, signed with the project release key.
The bundled `noto_sans_sc.ttf` is packaged unchanged (17,773,248 bytes).

## License

Apache License 2.0 (see `LICENSE`). Original copyright and license notices are kept; see `NOTICE.md`.

## UI credits

The MIUI / HyperOS-inspired UI in this build is adapted from the open-source [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket) project (Apache-2.0), Copyright (c) 2026 Neko Beillc (HSSkyBoy) & AppMarket contributors.
