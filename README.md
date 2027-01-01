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
- [Features](#features)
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

## Features

### 🎨 Design & Logic
- Intuitive drag-and-drop layout editor with real-time preview
- Advanced block-based logic editor with support for custom blocks
- Custom attributes editor for fine-grained widget control
- Full AndroidX and Material Components support
- Built-in Java source code viewer (full-screen, Sora editor)
- AndroidManifest editor with activity-name suggestions
- Multi-style icon importer (Outline, Filled, Round, Sharp)
- New palette widgets: TextClock, ToggleButton
- **Resource Managers** — Colour, String, Dimension, Integer, Boolean, Array, Plurals and Style managers, each with lossless XML editing, search, filter chips, multi-language folders and bulk edit
- **Material Color Guide** — live swatches and copy-ready `?attr/...` references, plus a "Color attributes" toggle for theme-aware layout XML

### 📦 Build & Export
- Export projects as standard APK
- Android App Bundle (AAB) support
- Automatic keystore creation and APK signing
- **Incremental build** — only changed sources are recompiled
- Full-screen **Build Settings** — custom android.jar, classpath, dexer, Java version, Logcat toggle
- Full-screen **Project Settings** — min/target SDK, Application class, ViewBinding, encrypt, obfuscate, logging, compress, backup, auto save
- Web-to-APK converter
- Java to Smali conversion tool
- Integrated library manager with downloader — supports **AAR**, flat **.jar** and prebuilt **.dex** libraries
- Gradle export with `implementation` dependencies generated automatically

### 🔐 Security & Protection
- ProGuard support for code obfuscation
- DEX encryption
- Resource encryption

### 🛠️ Developer Tools
- Package refactor tool (renames packages and updates imports)
- Batch find & replace across project files
- Real-time Logcat viewer with filtering capabilities
- Firebase integration — import `google-services.json` directly

### 🌐 Languages & Themes
- Interface languages: English, Hindi, Marathi, Gujarati, Khandeshi, Tamil, Telugu, Malayalam, Assamese and Haryanvi
- Dark, Light and System theme support
- Dynamic Colors (Material You) on Android 12+
- Christmas snow theme with a Snow toggle in App Settings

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
