# 📦 Changelog for BlackLogics-Open-Source

All notable changes to this project will be documented in this file.

---

## 🏷 v0.2.4 — Resource Managers, Incremental Build & Christmas Snow 🎄
**Release Date:** 24 Dec 2026  
**Highlights:**

- 🎨 **8 Resource Managers** in the Design module — Colour, String, Dimension, Integer, Boolean, Array, Plurals and Style
  - Lossless XML editing — comments, indentation and other resources stay untouched
  - Search, filter chips (All / Issues / Missing / File), sorting, multi-language folders, bulk edit, "fill missing", "move to file", copy reference, import from clipboard
- 🎯 **Material Color Guide** — live swatches and copy-ready `?attr/...` references
  - New **"Color attributes"** toggle in Material Manager — layout XML uses theme attributes instead of fixed hex colours
- ⚙️ **Build Settings** is now a full-screen Material 3 activity — custom android.jar, classpath, dexer, Java version, hide-warnings, http-legacy dex, Logcat toggle, Incremental build switch, reset and unsaved-changes guard
- 🧩 **Project Settings** is now a full-screen activity — exposes encrypt, obfuscate, logging, compress, backup and auto save
- ⚡ **Incremental build** — AAPT2 resource cache + step-wise input signatures; unchanged steps (resources, ECJ, ProGuard, D8, APK packaging/signing/AAB) are skipped
- 🚀 **Faster D8** — libraries merged to a cached dex once; each build only dexes app + R classes (minSdk 21+); prebuilt DEX-only libraries supported
- 📚 **Smarter libraries** — AAR, flat JAR and prebuilt DEX support; rewritten `local_library` JSON parser; automatic Gradle dependencies on export; `fileTree libs` + multidex in exported `build.gradle`
- 🔥 **Firebase** — import `google-services.json` directly; fixed project list for older projects; play-services version derived from the bundled library; validated extraction cache
- 🎄 **Christmas Snow theme** — `ChristmasTheme` + `SnowView`, app-wide Christmas colours, Snow toggle in App Settings (single `ENABLED` flag to switch off after the season)
- 🌐 **Full-screen language picker** — English, Hindi, Marathi, Gujarati, Khandeshi, Tamil, Telugu, Malayalam, Assamese and Haryanvi
- 🧭 Rebuilt **navigation drawer** on RecyclerView (shared by Home and My Projects)
- ✨ Redesigned **Material 3 splash screen** with animation
- 🖥️ **Source Code viewer** is now a full-screen activity
- 🧱 **DesignActivity** — edge-to-edge insets, Extended FAB for Build, double-tap guard while building
- 🧰 New palette widgets — **TextClock** and **ToggleButton**; `JavaViewType` as single source for widget class names
- 🗂️ `BeanExtras` — unknown keys in Sketchware view JSON are preserved through Gson
- 📝 **Manifest editor** — activity-name dropdown suggestions from project layouts and custom views
- 🐛 **Fixes** — ECJ logs a missing library `classes.jar` with the library name; Firebase build cache validation; Firebase project list; property panel animation
- 🧹 **Cleanup** — `FileUtil` and `ManageImageActivity` moved to their proper packages; `SketchwareUtil` and `ViewBuilderFragment` removed

---

## 🏷 v0.2.0 — The Reimagined Update: Material 3, Java 16 & Full Sketchware Support
**Release Date:** 02 Dec 2026  
**Highlights:**

- 🎨 **Full Material 3 Redesign** — Home project list, Create Project flow, Java Manager, Library Manager, Resource Manager (Images, Fonts, Sounds), Permission Activity and Code Editor
- 🪟 **Activity-Based Workflows** — Create Project, Activity Selector, Add Component and other key tools moved from dialogs to dedicated activities
- ☕ **Java 16 Support (D8/R8/DX)** — full Java 16 language features, including **Lambda expressions**
- 🧠 **New Logic Editor Blocks** — many new blocks, including dedicated blocks for **String References**
- 🔄 **Sketchware Project Import (Full Support)** — import projects from both **Sketchware Pro** and the original **Sketchware**
- 📦 **Bundle Creation & Firebase Integration** — Android App Bundles (AAB); native integration support for **Firebase**, **AdMob** and **MapView**
- 🌐 **Multi-Language & Theme Support** — Hindi, English, Gujarati, Marathi and Ahirani; Dark, Light and System themes
- 🛠️ **Redesigned Core Managers** — Library Manager, Image Manager, Font Manager and Sound Manager rebuilt with Material 3; Java Manager and Code Editor improved
- 💾 **Backup & Restore Overhaul** — safer and easier project migration
- 🐛 **Java Code Generation Fixes** — critical issues fixed for correct builds with the new toolchains
- ⚡ General stability and performance improvements

---

## 🏷 v0.1.5 — Material 3 UI, AppCompat Injection & Android 15 Support
**Release Date:** 21 Oct 2026  
**Highlights:**

- 🎨 **Material UI 1.14.3 Beta 3** — upgraded Material components
- 🔌 **AppCompat Injection** — direct Activity injection support
- 🖼️ **Enhanced Icon Importer** — Outline, Filled, Round and Sharp styles
- 🤖 **Android 15 Support** — API 35 compatibility (Target SDK 36, Min SDK 26)
- 🧱 **Safer & Easier Project Creation** — redesigned flow
- 🛠️ **Direct Code-to-XML Fix** — critical issues fixed
- 🖌️ **Improved Layout Editor** — bug fixes and performance improvements
- 🔐 **R8 Integration Fixed** — better code shrinking and performance
- 🛡️ **Resource Encryption** — keep assets and strings secure
- 🐛 Bug fixes and general stability improvements

---

## 🏷 v0.0.7-alpha7 — Rose Engine 🌸
**Release Date:** 25 Mar 2026  
**Highlights:**

- 🌸 **Material You (M3) Redesign** — Pink Rose inspired theme, better UI consistency and visual hierarchy
- 🛠️ **View Editor Improvements** — critical crashes fixed, redesigned View Editor interface, Undo/Redo fixed
- 🧠 **Logic Editor Enhancements** — Collection support, Undo/Redo, improved Save/Load, Variables and Components support, less lag
- 🔌 **Sketchware Pro Compatibility** — Sketchware Pro blocks, components, custom events and lifecycle events
- ⚙️ **Code Generation** — cleaner and optimized generated code
- 📱 **UI & Activity Fixes** — Design Activity on small screens, Main Drawer, Donate XML layout
- 🧩 Additional utility functions, internal improvements and minor fixes

---

## 🏷 v0.0.6 — Stability, Security & Compatibility Upgrade 🚀
**Release Date:** 03 Mar 2026  
**Highlights:**

- 🌍 **Android 7 – Android 15 full compatibility**
- 🔐 Integrated **Dex Encryption (AiJiaMi Enterprise)** with runtime protection
- 📦 Advanced **Package Refactor Tool** (auto import updates + directory restructuring)
- 🧾 Built-in **Real-time Logcat Viewer** with filtering & regex support
- ✨ Added **Batch Replace tool** for multi-file editing
- ⚡ Improved SDK handling & API-level stability
- 🛠 Multiple internal optimizations & crash fixes

---

## 🏷 v0.0.5 — Resource Encryption & Architectural Overhaul
**Release Date:** 30 Oct 2025  
**Highlights:**

- 🔐 Resource Encryption added for better project security
- 🧱 New core ecosystem project for SDK & manifest handling
- 🎨 Redesigned custom blocks color picker (Bottom Sheet UI)
- ⚡️ Build system optimizations & stability improvements
- 🆕 UI Editor polish & lifecycle hook additions
- 📦 Web-to-APK feature for exporting web projects
- 🐛 Multiple bug fixes in code generation & UI stability

---

## 🏷 v0.0.4-alpha4 — Major Update 🚀
**Release Date:** 07 Oct 2025  
**Highlights:**

- 🆕 Redesigned widget icons for better UX
- ✅ Fixes to Save/Load systems for stability
- 💬 Fragment lifecycle callbacks added
- 🎨 Custom blocks color handling fixed
- 🌐 Web-to-APK support introduced
- 🛠 20+ bug fixes throughout the app

---

## 🏷 v0.0.3 — Patch Update 🧩
**Release Date:** 08 Jun 2025  
**Highlights:**

- 🐛 Minor component bug fixes
- 🔒 Improved layout save/load with AES encryption
- 📍 NavigationView added in Event Fragment (UI only)
- 📈 Prep for future direct event handling
- 🛠 Secure logic save groundwork laid

---

## 🏷 v0.0.2 — Beta Release 🧪
**Release Date:** 06 Jun 2025  
**Highlights:**

- 🔄 Bug fixes & performance improvements
- 💾 Layout save/load enhanced
- 🔁 Multiple activity logic issues fixed
- 🎨 Dark/Light themes refined
- 📤 Export/Import for custom blocks
- 🔘 Direct click listener support added
- ⚙️ 80% AndroidX integration completed

---

## 🏷 v0.0.1 — First Release (Alpha) ✨
**Release Date:** 26 May 2025  
**Highlights:**

- 📱 Initial alpha release of BlackLogics
- 📦 APK export supported
- 🔧 Integrated D8 compiler
- ➕ Support for custom libraries
- 🧑‍💻 Beginner-friendly app builder

---

*Changelog maintained from official GitHub Releases.*
