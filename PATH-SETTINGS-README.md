# App Settings -> Path settings (Material 3)

## Naye files
```
com/nexusteam/blacklogics/settings/PathSettings.java        (model — saare paths)
com/nexusteam/blacklogics/settings/PathSettingsActivity.java (screen)
res/layout/path_settings_m3.xml
```
Modified: `AppSettingsActivity.java` (naya row), `values/strings.xml` + `values-hi/strings.xml`.

## PathSettings model me kya hai
Har path ka key + default (base: `/storage/emulated/0/.blacklogics`):
`path_root, path_projects (mysc), path_data, path_java, path_resource, path_assets, path_libs,
path_icons, path_keystore, path_export, path_temp`

- `PathSettings.get(ctx, KEY)` — value ya default
- `PathSettings.set(ctx, KEY, value)` / `reset(ctx, KEY)` / `resetAll(ctx)`
- **SD card**: `hasSdCard()` / `sdCardRoot()` (`/storage/<card-id>`) — toggle ON karte hi
  defaultRoot SD card ban jaata hai
- **Auto save projects**: `isAutoSave(ctx)` / `setAutoSave(ctx, on)` (default ON)
- **Vibrate**: `isVibrate(ctx)` / `setVibrate(ctx, on)` (default ON)
Sab SharedPreferences `bl_path_settings` me.

## Screen (Material 3)
- 3 switches: Auto save projects, Vibrate, Use memory card (SD card)
- Har path ka row: title, description, editable TextInputLayout + "Default" button
- Bottom: "Reset all to default"
- FAB "Save" — sab values save karke finish

## Manifest me add karo
```xml
<activity
    android:name="com.nexusteam.blacklogics.settings.PathSettingsActivity"
    android:exported="false" />
```

## Push
```
cd ~/bl_repo && git pull && unzip -o /storage/emulated/0/Download/path-settings.zip -d . && git add -A && git commit -m "feat(settings): path settings screen (custom paths, SD card, auto save, vibrate)" && git push
```

## Baaki (abhi nahi hua)
Model + screen ban gaye, par build/compiler ke 72 `FileUtil.getExternalStorageDir()` call sites
abhi bhi purane default pe chalte hain — inko `PathSettings.get(ctx, KEY)` pe shift karna baaki hai.
Bata do, agla step wahi karunga.
