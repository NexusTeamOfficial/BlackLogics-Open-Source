# Nebula skin + Theme pack import / export

## 1. Naya skin: Nebula (`themes/manifest.json`)
- id `nebula`, version 1, window `2026-12-01` → `2026-12-31` (aaj active), list me sabse upar
- light: primary `#5B3FD8` (indigo), secondary `#00A8A8` (teal), background `#F7F6FD`,
  surface `#FFFFFF`, text `#1A1533`, muted `#6B6690`
- dark: background `#0E0C1A`, surface `#17142B`, primary `#A996FF`, secondary `#4DE1E1`,
  text `#ECE9FF`, muted `#9A93C4`
- greeting `🌌 Nebula Theme 🌌`, particles ✨ emoji, wishes English
- `icons.home_logo` + `lottie.loading` / `lottie.logo` (same hosted URLs)
- flags: sab true

## 2. Import / export theme packs (`.bltheme`)
Naye files:
- `themepack/ThemePackTransfer.java`
  - `exportTheme(context, id)` → `getExternalFilesDir(null)/theme_exports/<id>-v<version>.bltheme`
    (zip: `theme.json` + `icons/` + `lottie/` + `fonts/` jo theme use karta hai)
  - `importTheme(context, uri)` → zip validate, `theme_packs/<id>/<version+1>/` me install,
    prefs `installed_<id>` update, cache invalidate, aur theme **active** kar deta hai
- `themepack/ThemeTransferActivity.java` — Material 3 screen: "Export theme" + "Import theme pack"
  (SAF file picker), export pe share sheet bhi khulta hai (app ka existing FileProvider,
  authority `com.nexusteam.blacklogics.provider`, external-files-path already allowed)
- `res/layout/theme_transfer_m3.xml`, `res/drawable/ic_theme_export.xml`, `ic_theme_import.xml`

Patched:
- `themepack/ThemePackManager.java` — naya method `invalidate(id)` (import ke baad cache clear)
- `AppSettingsActivity.java` — Settings me naya row **"Import / export theme"** → ThemeTransferActivity

## AndroidManifest me add karo
```xml
<activity
    android:name="com.nexusteam.blacklogics.themepack.ThemeTransferActivity"
    android:exported="false" />
```

## Flow
- Export: Settings → Import / export theme → Export → file banti hai + share sheet.
  Path: `/sdcard/Android/data/com.nexusteam.blacklogics/files/theme_exports/<id>-v<n>.bltheme`
- Import: Choose file → .bltheme select → "Imported & active: <id>" → screen recreate.
  Import version hamesha `max(declared, installed) + 1` hota hai, isliye same theme dobara
  import karne par bhi naya version ban jaata hai (koi conflict nahi).

## Push
```
cd ~/bl_repo && git pull && unzip -o /storage/emulated/0/Download/theme-transfer-nebula.zip -d . && git add -A && git commit -m "feat(theme): nebula skin + import/export theme packs" && git push
```
