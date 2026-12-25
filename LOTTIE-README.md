# Redesigned Lottie assets + manifest control

## Files
- `app/src/main/assets/process.json` — **new** loading animation (rotating arc ring, trim-path).
  Used by `res/layout/loading.xml` (`app:lottie_fileName="process.json"`).
- `app/src/main/assets/anim/sketchware_logo.json` — **new** logo animation (pulsing ring +
  dark badge + bolt). Used by `res/layout/progress.xml` (`anim/sketchware_logo.json`).
- `themes/lottie/loading.json`, `themes/lottie/logo.json` — same animations hosted for the manifest.
- `themes/manifest.json` — christmas v3, rose v3, ocean v2 now carry:
  ```json
  "lottie": {
    "loading": "https://raw.githubusercontent.com/.../main/themes/lottie/loading.json",
    "logo":    "https://raw.githubusercontent.com/.../main/themes/lottie/logo.json"
  }
  ```

## How it works
- Theme install (inline) downloads every `https://` entry in `lottie` into the theme folder.
- `ThemePackUi.applyLoadingLottie(view)` (already called from `LoadingDialog`,
  `DesignActivity`, `SrcViewerActivity`, `jz`) swaps `R.id.lottie1` / `R.id.anim_sketchware`
  to the theme's `loading` animation — so changing the JSON on GitHub changes the animation
  without an APK update.
- If the theme has no `lottie.loading`, the bundled asset (`process.json`) plays — which is
  also the new design.

## Push
```
cd ~/bl_repo && git pull && unzip -o /storage/emulated/0/Download/lottie-redesign.zip -d . && git add -A && git commit -m "assets: new loading + logo lottie, manifest lottie control" && git push
```
APK rebuild needed for the two asset files (they are inside the APK). The manifest part
(`themes/lottie/*.json` + `themes/manifest.json`) works without a rebuild after Theme updates.
