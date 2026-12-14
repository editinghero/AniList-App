# AniList — Native Android Wrapper

A lightweight, native-feeling Android wrapper app for [AniList](https://anilist.co) built with Kotlin and Jetpack Compose, featuring floating frosted-glass navigation, custom themes, dynamic theme-colored app icons, and **tactile haptics.**

> It's not a custom vibe coded app, just a wrapper like a chrome tab but with extra feature and native app feel

---

Install Android App — **v3.9** ([Releases](https://github.com/editinghero/AniList-App/releases))

---
## Screenshots 


| Image                                                             | Details                                                                                                  |
| ----------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------- |
| ![Main app](screenshots/Main%20app.jpg)                           | Main app interface with custom top bar, navbar and tweaks                                                |
| ![Login](screenshots/Login%20page.png)                            | Login Page                                                                                               |
| ![Theme details](screenshots/Themes%20Details.jpg)                | Theme details— Custom Section on top of the site for custom css themes                                   |
| ![D1](screenshots/Dark%20theme%201.jpg)                           | Catppuccin Theme                                                                                         |
| ![D2](screenshots/Dark%20theme%202.jpg)                           | Smoked Espresso Theme                                                                                    |
| ![D3](screenshots/Dark%20theme%203.jpg)                           | Velvet Theme                                                                                             |
| ![D4](screenshots/Dark%20theme%204.jpg)                           | Ume Theme                                                                                                |
| ![L1](screenshots/Light%20theme%201.jpg)                          | Sakura Theme                                                                                             |
| ![L2](screenshots/Light%20theme%202.jpg)                          | Bara Theme                                                                                               |
| ![Collapse Able Footer](screenshots/Collapse%20Able%20Footer.jpg) | **Collapse Able Footer** — Press to collapse the bottom links and theme settings to make the app minimal |


---
## Features

- **Custom Dark & Light Themes** - Injects custom styling directly inside AniList's Site Theme settings and footer, syncing the status bar, navigation bar, scrollbars, loading bar, and overriding AniList profile colors consistently across the site.
- **Tactile Haptics** - Layered haptic feedback wired to native navigation pills and interactive AniList controls.
- **Frosted-Glass Navigation** - Edge-to-edge translucent top and bottom navigation pills with real backdrop blur, active-icon highlighting, and an auto-hiding top bar while scrolling.
- **Native Bottom & Top Bar Layout** - Quick tabs for Home, Anime, Manga, Search, and Notification/Forum, plus Profile, Settings, and Forum/Notification shortcuts on Home.
- **Swap Forum & Notification** - Built-in toggle in the Custom Theme panel to swap the Forum and Notification buttons between the top bar and bottom bar.
- **Theme-Matched App Icons** - Adaptive launcher icons update automatically to match your active theme when you leave the app, including a Material You monochrome icon layer.
- **Collapsible Footer Drawers** - Collapsible `Theme` and `Links` sections in the footer (`Links` collapsed by default) that remember your preference across sessions.
- **Native WebView Polish** - custom dynamic logo, pull-to-refresh, fullscreen video support, file picker uploads, Chrome Custom Tabs for external links, and an offline recovery screen.

---

## Extra Custom Themes

### Dark Themes
AMOLED, Catppuccin, Smoked Espresso, Vice City, Noir, Velvet, Ume, Cyber

### Light Themes
Pastel, Paper, Matcha, Momiji — Autumn, Sakura — Spring, Bara, Haze, Snax Box

---

## Install as App

### Install Android App (APK)

Download the latest APK (`v3.9`) directly from GitHub:

[Check The Latest Release](https://github.com/editinghero/AniList-App/releases)

**Why use the APK over the browser:**

- Tactile haptic feedback across navigation and page interactions
- 16 built-in custom dark and light themes
- Floating native navigation bars with live blur and scroll-hide behavior
- Status bar, navigation bar, and loading progress bar sync with your selected theme
- Dynamic app icon matching the active theme + monochrome Material You support

---

## For Developers

### Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose, Material 3
- **Persistence:** Jetpack DataStore Preferences
- **Web Engine:** Android WebView (`androidx.webkit`), SwipeRefreshLayout, Chrome Custom Tabs
- **Image Loading:** Coil

### Build Locally

1. Open the project in Android Studio (JDK 17 / Android SDK 36) or build from the terminal:

```bash
./gradlew assembleDebug
```

2. The debug APK will be generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```
---
---
---

10% AI coded - 70% Reused from [Koka Wrapper](https://github.com/editinghero/Koka/tree/main/kokaAndroidWrapper) - 10% Custom for this

----
> Check out my custom anime all in one dashboard with various feature based - [Koka](https://GitHub.com/editinghero/koka/)
