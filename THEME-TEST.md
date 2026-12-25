# Theme pack test (neon-test v1)

Zip me:
- `themes/manifest.json` — is entry ke saath ready (agar tumhare manifest me pehle se themes hain to entry merge karo)
- `themes/packs/neon-test-v1.zip` — theme pack (colors + editor colors + 2 icons + 1 lottie)
- `themes/test-src/neon-test/` — source (theme.json + icons + lottie), dobara build karne ke liye

## Steps

1. Repo me unzip karo aur push:
   ```
   cd ~/bl_repo && git pull && unzip -o /storage/emulated/0/Download/theme-test-pack.zip -d . && git add -A && git commit -m "themes: add neon-test v1 test pack" && git push
   ```
2. GitHub pe check karo ki ye URL khul raha hai:
   `https://raw.githubusercontent.com/NexusTeamOfficial/BlackLogics-Open-Source/main/themes/manifest.json`
3. App me: **Settings → Theme updates** → "Theme pack updated" aana chahiye.
   (App start pe bhi 12h throttle ke saath automatic check hota hai.)
4. App ke private storage me check karo (root device):
   `ls /data/data/com.nexusteam.blacklogics/files/theme_packs/neon-test/1/`
   → `theme.json`, `icons/`, `lottie/` dikhne chahiye.
   Manifest copy: `.../files/theme_packs/manifest.json`

## Pack me kya hai

- colors: primary `#00E5FF`, accent `#FF4081`, background `#0B0E14` ...
- editor: keyword `#FF4081`, string `#00E676`, comment `#546E7A`, number `#FFD740`
- icons: `ic_ast_theme`, `ic_ast_snow` (48px PNG)
- lottie: `test` (simple pulsing dot)

## Code me test karne ke liye

```java
ThemePack pack = ThemePackManager.get(this).getActiveTheme();   // null nahi aana chahiye
int primary = pack.color("primary", 0);                          // 0xFF00E5FF
int kw = pack.editorColor("keyword", 0);                         // 0xFFFF4081
ThemePackUi.applyIcon(imageView, "ic_ast_theme", R.drawable.ic_ast_theme);
ThemePackUi.applyLottie(lottieView, "test");
```

## Naya version test karna ho

`themes/test-src/neon-test/theme.json` me `"version": 2` karo, phir:
```
python tools/build-theme-pack.py themes/test-src/neon-test
```
→ naya zip + naya sha256 aayega; manifest me `version` aur `sha256`/`zip` update karke push karo.
App dobara download karega aur purani version folder delete kar dega.

## Agar update na aaye

- Settings → Theme updates dabao (throttle ignore karta hai, seedha check karega).
- Logcat: `adb logcat -s ThemePack`
- Manifest URL galat/404 → "Theme update check failed".
- `sha256` match nahi hua → "All themes are up to date" (log me `sha256 mismatch`).
