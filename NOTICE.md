# Notice

**GitHub App Market** is a customized build of the open-source project **Komi Store**
(https://github.com/kurikomi-labs/komi-store), licensed under the **Apache License, Version 2.0**.

* The original source code, copyright notices and the Apache-2.0 license text (`LICENSE`) are kept unchanged.
* This build changes branding (name, logo, launcher icon, splash), the application ID and version, the navigation,
  user-facing wording and error messages, and the Gradle memory profile. The application logic, networking and
  data layers are those of the original project.
* The kept Kotlin namespace `zed.rainxch.githubstore` is an internal package name inherited from the original project.
* The in-app **About** screen shows this notice and links to the original source code and privacy policy.
* The official GitHub App Market logo (`media-resources/github_app_market_logo_official.jpg`) is the property of its owner and is
  **not** covered by the Apache-2.0 license of the original project.
* "GitHub" and the GitHub logo are trademarks of GitHub, Inc. This app is not affiliated with or endorsed by GitHub.
* The original project's release notes (`core/presentation/src/commonMain/composeResources/files/whatsnew/15..21.json`)
  are kept for reference but are not shown in the app.

## UI design reference

The MIUI / HyperOS-inspired visual language used in this build (large page titles, flat white cards on a light grey canvas, grey pill search field, and the floating translucent bottom navigation bar) is adapted from **AppMarket** by HSSkyBoy:

- https://github.com/HSSkyBoy/AppMarket
- Copyright (c) 2026 Neko Beillc (HSSkyBoy) & AppMarket contributors
- Licensed under the Apache License, Version 2.0

Only the visual design and interaction patterns were adapted for this GitHub-focused build; the data layer, networking and application logic remain those of GitHub App Market / Komi Store.

## Liquid glass floating bottom bar

The liquid-glass floating bottom bar is a source-level port of `FloatingBottomBar.kt` and its animation/lens
helpers from **AppMarket** (same repository and copyright above), with package names adjusted for this
Kotlin Multiplatform project. The port keeps the original Apache-2.0 file headers.

The blur, runtime-shader and backdrop implementation bundled under
`core/presentation/src/androidMain/kotlin/top/yukonga/miuix/kmp/` is copied from **compose-miuix-ui**
(Miuix `miuix-blur` / `miuix-shader` 0.9.4):

- https://github.com/miuix-kotlin-multiplatform/compose-miuix-ui
- Copyright 2026, compose-miuix-ui contributors
- Licensed under the Apache License, Version 2.0

The interaction model is mirrored from KernelSU's Miuix floating bottom bar. No upstream code is relicensed;
all copied files retain their original copyright and SPDX headers.
