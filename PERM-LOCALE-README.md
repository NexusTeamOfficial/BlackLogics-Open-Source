# Permissions screen (single permission) + all-language strings

## 1. PermissionCenterActivity — sirf "All files access"
- Sirf ek card: **All files access** (storage). Baaki permissions (camera, mic, location,
  contacts, phone, SMS, bluetooth, notifications) hata diye — wo app me use hi nahi hote the
  aur unka Grant button kuch nahi karta tha.
- Button:
  - Android 11+ → `Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION` (package ke saath)
    khulta hai, wahan "Allow access to manage all files" on karna hai.
    (fail ho to `ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION` fallback.)
  - Android 10 aur neeche → normal READ/WRITE_EXTERNAL_STORAGE dialog.
- Status: API 30+ → `Environment.isExternalStorageManager()`; purane Android pe READ+WRITE check.
- Button dabane par ek Toast bhi: "On the next screen, turn on ..." (localized).
- Screen ab string resources use karta hai (`R.string.perm_*`).

## 2. Strings — 10 languages
Naya file har values folder me: `bl_ui_strings.xml` (34 strings, keys `perm_*`, `tt_*`, `set_*`).

| Folder | Language |
|---|---|
| `values/` | English (default) |
| `values-hi/` | Hindi |
| `values-mr/` | Marathi |
| `values-gu/` | Gujarati |
| `values-ta/` | Tamil |
| `values-te/` | Telugu |
| `values-ml/` | Malayalam |
| `values-as/` | Assamese |
| `values-bn/` | Bengali |
| `values-b+ahr/` | Khandeshi (Devanagari, Hindi text) |
| `values-b+bgc/` | Haryanvi (Devanagari, Hindi text) |

Khandeshi/Haryanvi ke liye machine translation available nahi hai, isliye unme Hindi text rakha
hai — baad me koi native speaker chahe to badal sakta hai.

## 3. Localized screens
- `PermissionCenterActivity.java` → `R.string.perm_*`
- `ThemeTransferActivity.java` + `theme_transfer_m3.xml` → `R.string.tt_*`
- `AppSettingsActivity.java` → rows "Theme updates / Festival theme / Snowfall /
  Import / export theme" aur unke on-off labels `R.string.set_*`

## 4. Push
```
cd ~/bl_repo && git pull && unzip -o /storage/emulated/0/Download/perm-single-localized.zip -d . && git add -A && git commit -m "feat: single storage permission + localized strings (10 languages)" && git push
```
Sketchware 601 me: java files `601/files/java/...`, aur `res/values*/bl_ui_strings.xml` +
layouts + drawables `601/files/resource/...` me copy karo (values-b+ahr aur values-b+bgc folder
na ho to bana do).
