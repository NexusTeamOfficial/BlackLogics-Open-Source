# Sunset theme test (neon-test / Christmas hata ke)

Zip me:
- `themes/manifest.json` — sirf `sunset` theme ki entry
- `themes/packs/sunset-v1.zip` — pack (1719 bytes)
- `themes/test-src/sunset/` — source (theme.json + 2 icons + 1 lottie)

## Cleanup + push (ek line)

```
cd ~/bl_repo && git pull && git rm -r -q --ignore-unmatch themes/example-christmas themes/example-manifest.json themes/packs/neon-test-v1.zip themes/test-src/neon-test && unzip -o /storage/emulated/0/Download/sunset-theme-test.zip -d . && git add -A && git commit -m "themes: sunset test theme (christmas example + neon-test hata diye)" && git push
```

## App me

1. **Settings → Theme updates** dabao → "Theme pack updated".
2. Sunset active karne ke liye (app me active pehle se `neon-test` pada hai, to wo hi rahega):
   - **Aasan tarika**: app ka data clear karo (Settings → Apps → BlackLogics → Storage → Clear data) → app kholo → start pe check hoga → sunset download hoga → active khaali tha to **sunset khud active** ho jayega.
   - **Ya** code me ek baar: `ThemePackManager.get(this).setActiveTheme("sunset");`
3. Device pe check: `/data/data/com.nexusteam.blacklogics/files/theme_packs/sunset/1/` → `theme.json`, `icons/`, `lottie/`.

## Sunset ke values

- colors: primary `#FF7043`, primary_dark `#E64A19`, accent `#9575CD`, background `#180F20`, surface `#241830`, text `#FFF3E0`, text_muted `#B39DDB`, status_bar/navigation_bar `#E64A19`
- editor: background `#180F20`, text `#FFF3E0`, keyword `#FF7043`, string `#AED581`, comment `#7E57C2`, number `#FFD54F`
- icons: `ic_ast_theme`, `ic_ast_snow` (rounded square PNG)
- lottie: `test` (orange pulsing dot)

## Naya version test karna ho

`themes/test-src/sunset/theme.json` me `"version": 2` karke:
```
python tools/build-theme-pack.py themes/test-src/sunset
```
naya zip + sha256 print karega → manifest me `version`, `zip`, `sha256`, `size` update karke push karo.
