# BlackLogics

**An open-source, no-code Android IDE that runs entirely on your phone.**  
Design professional user interfaces with drag & drop, build complex logic using visual blocks, and export fully functional Android applications — without writing a single line of code.

![Version](https://img.shields.io/badge/version-0.2.4-blueviolet)
![Platform](https://img.shields.io/badge/platform-Android%205.0%2B-3DDC84)
![Language](https://img.shields.io/badge/language-Java-orange)
![Build](https://img.shields.io/badge/build-Gradle-02303A)
![License](https://img.shields.io/badge/license-GPL--3.0-blue)
[![XERJ Corpus Hub](https://hub.xerj.org/contributors/NexusTeamOfficial/badge.svg)](https://hub.xerj.org/contributors/NexusTeamOfficial)

[Releases](https://github.com/NexusTeamOfficial/BlackLogics-Open-Source/releases) · [Changelog](CHANGELOG.md) · [Telegram](https://t.me/blacklogics) · [Report a Bug](https://github.com/NexusTeamOfficial/BlackLogics-Open-Source/issues)

---

## Table of Contents

- [What is BlackLogics?](#what-is-blacklogics)
- [Feature Highlights](#-feature-highlights)
- [Features](#features)
- [Coming in v0.2.7](#-coming-in-v027)
- [What's New in v0.2.4](#whats-new-in-v024)
- [Screenshots](#screenshots)
- [Getting Started](#getting-started)
- [Project Structure](#project-structure)
- [Contributing](#contributing)
- [Credits](#credits)
- [License](#license)
- [Community](#community)

---

## What is BlackLogics?

BlackLogics is a powerful open-source alternative to Sketchware, designed for developers, students, and creators who want to build real Android applications directly from their smartphones.

Unlike traditional development environments that require a computer, BlackLogics runs natively on Android. You can design beautiful Material Design interfaces using a visual drag-and-drop editor, create complex application logic through an advanced block-based system, and generate clean, production-ready Java code — all without leaving your phone.

The project aims to lower the barrier to Android development while still offering advanced features expected by experienced developers, such as AndroidX support, ProGuard, resource encryption, library management, and full project import/export capabilities.

BlackLogics is actively developed by **NexusTeam (SmartIndiaGaming)** with contributions from the community.

---

## ✨ Feature Highlights

- **No-code, block-based builder** — build full Android apps on the phone, no computer, no coding
- **Drag & drop layout editor** with 100+ Material widgets and live preview
- **On-device compiler** — AAPT2, ECJ, D8/R8 and APK signing, no Gradle needed
- **One-toggle customization** — biometric lock, Splash API, manifest features (v0.2.7)
- **Theme Studio** — .bltheme theme packs, custom colours, icons and images
- **8 Resource Managers** — colours, strings, dimens, integers, booleans, arrays, plurals, styles
- **14 languages** — English, Hindi, Marathi, Gujarati, Khandeshi, Haryanvi, Bengali, Tamil, Telugu, Malayalam, Assamese, Japanese, Chinese, Korean
- **Built-in tools** — Logcat viewer, package refactor, find & replace, Web-to-APK, Java to Smali
- **Security** — ProGuard, DEX encryption, resource encryption
- **Import & backup** — open Sketchware (.swb) projects, .blb backups
- **Integrations** — Firebase (Auth, Phone Auth, Google Login, Cloud Messaging, Realtime Database), AdMob (Banner, Interstitial, Rewarded), GitHub (OAuth + Git push)
- **NDK support** — compile C/C++ with clang (v0.2.7)

---

## Features

### 🎨 Design
- Drag-and-drop layout editor with live preview
- 100+ palette widgets across Constraint, Relative, Frame, Scroll (V/H), NestedScroll, SwipeRefresh, Coordinator, AppBar, DrawerLayout, Navigation Rail, Segmented, ChipGroup, TextInputLayout, RadioGroup and Material components
- Lottie and YouTube Player widgets built in
- Custom attributes editor for fine-grained widget control
- **Resource Managers** — Colour, String, Dimension, Integer, Boolean, Array, Plurals and Style, each with lossless XML editing, search, filter chips, multi-language folders and bulk edit
- **Material Color Guide** — live swatches and copy-ready `?attr/...` references, plus a "Color attributes" toggle for theme-aware layout XML
- Multi-style icon importer (Outline, Filled, Round, Sharp)
- AndroidManifest editor with activity-name suggestions
- Full AndroidX and Material Components support, ViewBinding support
- **Manage View / Image / Sound / Font** managers
- Custom view presets
- Permission Center and Manifest permission manager
- **Path Settings** — set project and build paths

### 🧩 Logic
- Advanced block-based logic editor with custom blocks
- Block manager — create, edit and delete custom blocks
- **Code to Block** conversion
- Built-in Java source code viewer (full-screen Sora editor)
- Variable and component managers
- Logic editor with block search palette
- **Import Sketchware projects** (.swb) and **.blb backups**

### 📦 Build & Export
- On-device build pipeline — AAPT2, ECJ, D8/R8, signing; no Gradle required
- Export projects as standard **APK**
- **Android App Bundle (AAB)** support
- Automatic keystore creation and APK signing
- **Incremental build** — only changed sources are recompiled
- Full-screen **Build Settings** — custom android.jar, classpath, dexer, Java version, Logcat toggle
- Full-screen **Project Settings** — min/target SDK, Application class, ViewBinding, encrypt, obfuscate, logging, compress, backup, auto save
- Integrated **Library Manager** with downloader — AAR, flat `.jar` and prebuilt `.dex` libraries
- Gradle export with `implementation` dependencies generated automatically
- **Web-to-APK** converter
- **Java to Smali** conversion tool

### 🔐 Security & Protection
- ProGuard support for code obfuscation
- DEX encryption
- Resource encryption

### 🛠️ Developer Tools
- Package refactor tool (renames packages and updates imports)
- Batch find & replace across project files
- Real-time Logcat viewer with filtering capabilities
- Firebase integration — import `google-services.json` directly
- AppCompat Manager and Material Manager
- AdMob support

### 🎭 Themes
- Theme packs (`.bltheme`) with import/export and remote manifest updates
- Theme Studio — build themes in-app (colours, icons, images)
- Dark, Light and System theme support
- Dynamic Colors (Material You) on Android 12+
- Christmas snow theme with a Snow toggle in App Settings

### 🌐 Languages
- Interface languages: English, Hindi, Marathi, Gujarati, Khandeshi, Haryanvi, Bengali, Tamil, Telugu, Malayalam, Assamese, Japanese, Chinese and Korean
- Every string is translated across all language folders

### 🚧 Coming in v0.2.7
- **Customization → Activity behavior** — biometric lock (platform or AndroidX BiometricPrompt, with an activity picker), Splash API, manifest features, edge-to-edge, dynamic colors
- **Theme Studio** and live theme packs
- **Translator** screen (ML Kit)
- **NDK (C/C++)** support via clang — direct or through the Termux bridge
- **Git push** and GitHub integration (device flow + in-app WebView OAuth)
- **Phone Auth** — 11 blocks (send code, timeout, resend, sign-in, link, update phone, reauthenticate, unlink, phone number, signed in, sign out)
- **Rewarded Video Ad** — new component, blocks, ad-unit ID and wizard step
- **SAF file picker**, `.swb` / `.blb` library restore, real-time Gradle export
- See [Coming in v0.2.7](#-coming-in-v027) for the full list

---

## 🚧 Coming in v0.2.7

> **Work in progress — v0.2.7 is not released yet.** Everything listed below is already done and will ship in the next release.

v0.2.7 is the biggest update so far — one-toggle customization, NDK, Firebase / AdMob / GitHub integrations, a lot of new blocks, and a long list of code-generation fixes.

### 🔐 Customization → Activity behavior
- **Biometric lock** — single toggle, two modes: platform `BiometricPrompt` (API 28+) or `androidx.biometric:biometric:1.1.0`, with an **activity picker** so only the chosen screens are locked
- **Splash API** — `installSplashScreen()` only in the launcher activity (read from the AndroidManifest Manager), splash icon / colour pickers, `android:windowSplashScreen*` only when targetSdk ≥ 31
- **Manifest features** — one-tap feature toggles that edit the manifest for you
- **Edge-to-edge**, **Dynamic colors (Material You)**, UI / theme, Build sections (SDK, Compose)
- Every toggle is wired to the generator — no dummy switches
- Fixed: settings were never applied because `hf` read the package name instead of the project id

### 🧱 NDK (C/C++)
- New `NdkCompiler` — `jni/*.c` / `*.cpp` compiled with clang per ABI into `lib<name>.so`
- Two modes: **Direct clang** or **Termux bridge** (`RUN_COMMAND`, `allow-external-apps=true`)
- Prebuilt `files/native/<abi>/*.so` and local-library `jni/<abi>/*.so` are packaged too
- `android:extractNativeLibs` handled in the manifest

### 🔌 Integrations
- **Firebase** — `google-services.json` import, 14 Auth events, **Phone Auth (11 blocks)**, Google Login blocks, Cloud Messaging blocks, Realtime Database blocks, Auth profile blocks
- **AdMob** (play-services-ads 25.x) — Banner, Interstitial and **RewardedVideoAd** components, Rewarded Video block group, ad-unit ID fields (including rewarded) in Manage AdMob and in the wizard Step 2, test device IDs via `RequestConfiguration`, modern load / show code generation
- **GitHub** — Git push, OAuth **device flow** and **in-app WebView** OAuth, a Manage GitHub OAuth screen (same M3 template as the other managers), a "GitHub OAuth" row in Manage Library, and 8 profile blocks (avatar, bio, name, email, followers …)
- **Notification** — `POST_NOTIFICATIONS` runtime permission request

### 🧩 Logic editor & blocks
- New block groups: **Rewarded Video Ad**, **Phone Auth**, **Google Login**, **Cloud Messaging**, **Firebase Auth / Database**, **AsyncTask**, **Text to Speech**, **Speech to Text**, **Operator+**, **Resource values**, custom variables, Math / File / Number / Text tools
- **Block colours survive a rebuild** — every block is registered when the logic editor opens
- **Component blocks fixed**
  - `DatePickerDialog` / `TimePickerDialog` / `ProgressDialog` are created before their listeners (no more NPE at startup)
  - `TimePickerDialog` is built with its listener in the constructor — it has no `setOnTimeSetListener`
  - AsyncTask events are generated inside an inner `AsyncTask` class, and `new <id>().execute(...)` now resolves
  - Event parameter names match the blocks: `_year / _month / _day`, `_hour / _minute`, `_progressValue`, `_totalByteCount`, `_childKey`
  - `datePickerDialogShow` has its component slot again (label `%m.datepickerdialog show`)
- **Component slots open the component selector** (never the widget selector) — Cloud Messaging, Google Login, Phone Auth, GitHub Auth, Notification, Date / Time pickers, AsyncTask …
- **Map / list blocks are real map / list blocks** (e.g. `data` of `onMessageReceived`)
- **Fragment / DialogFragment selector** always opens its dialog, with the `</>` code option
- **Component event icons** for every component event
- Whole-block verification pass: every block's slots vs its code template checked (duplicate slots, empty templates, label / param mismatch)

### 📦 Build & Export
- **AAPT2** — hash cache (size + mtime) and parallel per-file compile (up to 4 workers)
- **D8** — duplicate dex entries deduped; **cross-bundle library version conflicts** resolved (newest wins)
- **AndroidX ON → D8 + Java 10** automatically; Android Support libraries removed; Lottie auto-enables AndroidX
- Compiler errors now carry the real ECJ message (file, line, text)
- **Gradle export** writes `implementation` lines, Java version and AndroidX state in real time
- **Support files** (BlackLogger, BlackApplication, DebugActivity, FileUtil, BlackLogicsUtil) are generated from source templates instead of copied from assets

### 📁 Projects & files
- **SAF file picker** replaces the old file-picker libraries (picked files are copied to cache)
- **.swb import** — typed variables, `local_libs` restore, `@customview` layouts
- **.blb backup** — includes project libraries in the Sketchware layout (`local_libs/<name>/…`)
- **Project strings extractor** now also reads the view file (ViewBean store)
- Path Settings, Permission Center, Menu XML manager, Manage View / Image / Sound / Font

### 🎨 Design & themes
- **Theme Studio** (12 colours, 46 Material roles, icons / images), `.bltheme` import / export, live theme packs driven by the GitHub manifest
- **View editor** — every widget attribute is a property row (no attribute chips in the strip), live preview updates for every widget, dp selector, Extended FAB label, Barrier / Flow specs, Material You conversion
- Material Color Guide, 8 Resource Managers, **Code to Block** (all blocks), **Translator** screen (ML Kit)
- **14 languages** — English, Hindi, Marathi, Gujarati, Khandeshi, Haryanvi, Bengali, Tamil, Telugu, Malayalam, Assamese, Japanese, Chinese, Korean

### 🐞 Fixes
- Settings (biometric, splash, edge-to-edge, dynamic colors …) never generated — wrong sc_id source
- `@NonNull` removed from generated code (ECJ has no `androidx.annotation` on the classpath)
- RewardedVideoAd no longer flags the project as Firebase (manifest `FirebaseInitProvider` crash)
- Assamese apostrophe escaping, duplicate resource keys, and more

---

## What's New in v0.2.4

- **Full Resource Managers** in the Design module — Colour, String, Dimension, Integer, Boolean, Array, Plurals and Style
- **Material Color Guide** and a "Color attributes" toggle for theme-aware layout XML
- **Build Settings** and **Project Settings** are now full-screen Material 3 activities
- **Incremental build** — AAPT2 resource cache plus step-wise input signatures
- **Faster D8** — cached merged library dex, only app classes are dexed per build
- **Smarter libraries** — AAR / JAR / DEX support and automatic Gradle dependencies on export
- **Firebase** — import `google-services.json`, improved project list and version detection
- **Christmas Snow theme** with a Snow toggle in App Settings
- Full-screen **language picker** with 10 languages
- Rebuilt navigation drawer, redesigned splash screen, new palette widgets

---

## Screenshots

| | | |
|:---:|:---:|:---:|
| <img src="screenshots/Screenshot_20261225_004210.jpg" width="200"> | <img src="screenshots/Screenshot_20261225_004217.jpg" width="200"> | <img src="screenshots/Screenshot_20261225_004224.jpg" width="200"> |
| Settings — Block Manager, Component Manager, Snowfall | App language picker | Navigation drawer |
| <img src="screenshots/Screenshot_20261225_004302.jpg" width="200"> | <img src="screenshots/Screenshot_20261225_004316.jpg" width="200"> | <img src="screenshots/Screenshot_20261225_004734.jpg" width="200"> |
| Design — Configuration drawer with all Resource Managers | Material Manager — colors, seed palette, color guide | Logic Editor — Add new variable |
| <img src="screenshots/Screenshot_20261225_004739.jpg" width="200"> | <img src="screenshots/Screenshot_20261225_004806.jpg" width="200"> | <img src="screenshots/Screenshot_20261225_004824.jpg" width="200"> |
| Logic Editor — blocks and variable palette | Logic Editor — Duplicate variable | Source Code viewer |
| <img src="screenshots/Screenshot_20261225_004836.jpg" width="200"> | <img src="screenshots/Screenshot_20261225_004850.jpg" width="200"> | |
| Build Settings — dexer, Java version, Incremental | Export Project | |

---

## Getting Started

### Install the App

1. Go to the [Releases](https://github.com/NexusTeamOfficial/BlackLogics-Open-Source/releases) page
2. Download the latest APK
3. Install it on your Android device

- **Minimum Android version:** 5.0 (API 21)  
- **Target SDK:** 36

### Build from Source

**Requirements**
- Latest version of Android Studio
- JDK 17
- Android SDK Platform 34 and 36

**Steps**

```bash
git clone https://github.com/NexusTeamOfficial/BlackLogics-Open-Source.git
cd BlackLogics-Open-Source
```

1. Open the project in Android Studio
2. Allow Gradle to sync completely
3. Run the `app` module on a physical device or emulator (API 21 or higher)

> **Note:** The repository currently does not include the Gradle wrapper (`gradlew`). Please use Android Studio or install Gradle locally.

---

## Project Structure

```
.
├── app/
│   ├── build.gradle
│   ├── libs/
│   └── src/main/
│       ├── java/com/nexusteam/blacklogics/
│       └── assets/
├── assets/
├── screenshots/
├── CHANGELOG.md
├── CONTRIBUTORS.md
├── ATTRIBUTION.md
└── THIRD_PARTY_LICENSES.md
```

---

## Contributing

We welcome contributions of all kinds — bug fixes, performance improvements, UI enhancements, documentation, and new features.

### How to contribute:

1. Fork the repository
2. Create a new branch (`git checkout -b feature/your-feature-name`)
3. Make your changes and test them thoroughly on a real device
4. Submit a Pull Request with a clear description of what was changed and why

Please keep pull requests focused and avoid committing temporary files or build outputs.

---

## Credits

- **SmartIndiaGaming** — Creator and Founder of NexusTeam
- **@neplozin** — Community Contributor

A complete list of contributors can be found in [ATTRIBUTION.md](ATTRIBUTION.md) and [CONTRIBUTORS.md](CONTRIBUTORS.md).

BlackLogics draws inspiration from Sketchware. Some naming conventions and internal utilities follow a similar design philosophy.  
All third-party libraries and their respective licenses are documented in [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md).

### Sketchware 3.9.0 code notice

The **Logic editor** and **block editor** in BlackLogics use code from the original **Sketchware 3.9.0**. That code has been modified for BlackLogics: the block definitions, UI and behaviour were changed, and the **code generation has been improved** (more blocks, better generated Java, and BlackLogics-specific features). The original Sketchware code remains the work of its original authors, and **BlackLogics does not claim any copyright over it**. Credit for that code belongs to the Sketchware 3.9.0 authors.

**Why this code is used:** BlackLogics's goal is to open Sketchware's original projects in BlackLogics and build them better on Android, and to keep Sketchware's legacy alive. The original base stays the property of the original Sketchware authors — **whatever Sketchware (SK) code is here, all of it belongs to Sketchware, and BlackLogics acknowledges that**.

---

## License

This project is licensed under the **GNU General Public License v3.0**.  
Please refer to the [LICENSE](LICENSE) file for the full license text.

For commercial licensing options, see [COMMERCIAL.md](COMMERCIAL.md).

---

## Community

Join the official community on [Telegram](https://t.me/blacklogics) to discuss development, report issues, or share your projects.  
You can also open an [issue](https://github.com/NexusTeamOfficial/BlackLogics-Open-Source/issues) directly on GitHub.

---

<p align="center"><b>Built with ❤️ by NexusTeam</b></p>
