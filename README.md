# BlackLogics

**An open-source, no-code Android IDE that runs entirely on your phone.**  
Design professional user interfaces with drag & drop, build complex logic using visual blocks, and export fully functional Android applications — without writing a single line of code.

![Version](https://img.shields.io/badge/version-0.2.0-blueviolet)
![Platform](https://img.shields.io/badge/platform-Android%205.0%2B-3DDC84)
![Language](https://img.shields.io/badge/language-Java-orange)
![Build](https://img.shields.io/badge/build-Gradle-02303A)
[![XERJ Corpus Hub](https://hub.xerj.org/contributors/NexusTeamOfficial/badge.svg)](https://hub.xerj.org/contributors/NexusTeamOfficial)

[Releases](https://github.com/NexusTeamOfficial/BlackLogics-Open-Source/releases) · [Changelog](CHANGELOG.md) · [Telegram](https://t.me/blacklogics) · [Report a Bug](https://github.com/NexusTeamOfficial/BlackLogics-Open-Source/issues)

---

## What is BlackLogics?

BlackLogics is a powerful open-source alternative to Sketchware, designed for developers, students, and creators who want to build real Android applications directly from their smartphones.

Unlike traditional development environments that require a computer, BlackLogics runs natively on Android. You can design beautiful Material Design interfaces using a visual drag-and-drop editor, create complex application logic through an advanced block-based system, and generate clean, production-ready Java code — all without leaving your phone.

The project aims to lower the barrier to Android development while still offering advanced features expected by experienced developers, such as AndroidX support, ProGuard, resource encryption, library management, and full project import/export capabilities.

BlackLogics is actively developed by **NexusTeam (SmartIndiaGaming)** with contributions from the community.

---

## Features

### Design & Logic
- Intuitive drag-and-drop layout editor with real-time preview
- Advanced block-based logic editor with support for custom blocks
- Custom attributes editor for fine-grained widget control
- Full AndroidX and Material Components support
- Built-in Java source code viewer
- AndroidManifest editor
- Multi-style icon importer (Outline, Filled, Round, Sharp)

### Build & Export
- Export projects as standard APK
- Android App Bundle (AAB) support
- Automatic keystore creation and APK signing
- Web-to-APK converter
- Java to Smali conversion tool
- Integrated library manager with downloader

### Security & Protection
- ProGuard support for code obfuscation
- DEX encryption
- Resource encryption

### Developer Tools
- Package refactor tool (renames packages and updates imports)
- Batch find & replace across project files
- Real-time Logcat viewer with filtering capabilities

### What's New in v0.2.0
- Complete **Material 3** redesign of the entire IDE interface
- Major workflows converted from dialogs to dedicated Activities for better usability
- Full **Java 16** language support (including Lambda expressions)
- Native integration for **Firebase**, **AdMob**, and **MapView**
- Ability to import projects from both original **Sketchware** and **Sketchware Pro**
- Multi-language interface support: Hindi, English, Gujarati, Marathi, and Ahirani
- Dark, Light, and System theme support

---

## Screenshots

| | | |
|:---:|:---:|:---:|
| <img src="screenshots/Screenshot_20261202_175106.jpg" width="200"> | <img src="screenshots/Screenshot_20261202_175610.jpg" width="200"> | <img src="screenshots/Screenshot_20261202_175935.jpg" width="200"> |
| <img src="screenshots/Screenshot_20261202_180309.jpg" width="200"> | <img src="screenshots/Screenshot_20261202_180544.jpg" width="200"> | <img src="screenshots/Screenshot_20261202_180534.jpg" width="200"> |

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

---

## License

This project is licensed under the **GNU General Public License v3.0**.  
Please refer to the [LICENSE](LICENSE) file for the full license text.

For commercial licensing options, see [COMMERCIAL.md](COMMERCIAL.md).

---

## Community

Join the official community on [Telegram](https://t.me/blacklogics) to discuss development, report issues, or share your projects.  
You can also open an [issue](https://github.com/NexusTeamOfficial/BlackLogics-Open-Source/issues) directly on GitHub.
```
