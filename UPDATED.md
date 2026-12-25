# BlackLogics — updated bundle (theme + skin fixes)

## Files
- `themes/manifest.json`
  - `christmas` v2 at the top (window 2026-12-01 → 2026-12-31, active today)
  - `rose` v2 with `icons.home_logo` (icon URL)
  - `christmas` also gets `icons.home_logo`
  - rest unchanged: ocean, newyear, sankranti, republic, sunset
- `themes/icons/ic_blacklogics.png` — home logo image (hosted on raw.githubusercontent)
- `app/src/main/java/com/nexusteam/blacklogics/themepack/FestivalSkin.java`
  - `festival_banner` is looked up by name (`getIdentifier`) → no compile error when the layout has no banner
- `app/src/main/java/com/nexusteam/blacklogics/themepack/Skin.java`
  - `MyProjectsActivity` is skipped by the deep skin; only `home_logo` is applied there
  - `setHintTextColor` now takes `ColorStateList`

## Push
```
cd ~/bl_repo && git pull && unzip -o /storage/emulated/0/Download/blacklogics-updated.zip -d . && git add -A && git commit -m "theme: christmas back + rose v2 logo + skin fixes" && git push
```

Then rebuild the APK (Java changed), open Settings → Theme updates, restart the app.
Turn on Settings → Snowfall if you want snow.
