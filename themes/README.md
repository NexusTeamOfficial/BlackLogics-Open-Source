# Theme packs (remote, one-time download)

App ka `ThemePackManager` is folder ke `manifest.json` ko GitHub raw se padhta hai:

```
https://raw.githubusercontent.com/NexusTeamOfficial/BlackLogics-Open-Source/main/themes/manifest.json
```

Naya theme / icon / font / lottie dene ke liye **APK update nahi chahiye** — bas zip push karo
aur `manifest.json` me entry ka `version` badha do.

## Manifest format

```json
{
  "schema": 1,
  "updated": "2026-12-25",
  "themes": [
    {
      "id": "christmas",
      "name": "Christmas",
      "version": 1,
      "description": "Red/gold Christmas theme",
      "zip": "https://raw.githubusercontent.com/.../themes/packs/christmas-v1.zip",
      "sha256": "<zip ka sha256>",
      "size": 123456
    }
  ]
}
```

- `version` integer hai. App ke paas agar usi ya bade version ka pack already installed hai to
  wo dobara download nahi karta.
- `sha256` optional hai par recommended — galat hash par install cancel ho jaata hai.
- `id` sirf `a-z0-9_` rakho (folder name banta hai).

## Pack (zip) ke andar

```
theme.json
icons/<name>.png | .webp
fonts/<name>.ttf | .otf
lottie/<name>.json
```

`theme.json`:

```json
{
  "id": "christmas",
  "name": "Christmas",
  "version": 1,
  "colors": {
    "primary": "#B71C1C",
    "primary_dark": "#7F0000",
    "accent": "#FFC107",
    "background": "#121212",
    "surface": "#1E1E1E",
    "text": "#FFFFFF",
    "text_muted": "#B0B0B0",
    "status_bar": "#7F0000",
    "navigation_bar": "#7F0000"
  },
  "editor": {
    "background": "#1E1E1E",
    "text": "#E0E0E0",
    "keyword": "#FF7043",
    "string": "#AED581",
    "comment": "#757575",
    "number": "#FFD54F"
  },
  "icons": {
    "ic_ast_theme": "icons/ic_ast_theme.png",
    "ic_ast_snow": "icons/ic_ast_snow.png"
  },
  "fonts": {
    "default": "fonts/Inter-Regular.ttf",
    "mono": "fonts/JetBrainsMono-Regular.ttf"
  },
  "lottie": {
    "splash": "lottie/splash.json",
    "empty": "lottie/empty.json"
  }
}
```

Sab sections optional hain — jo nahi hoga uske liye app apna default use karega.

- **Icons**: PNG / WebP files (vector XML file se load nahi hota, kyunki wo compiled resource
  hota hai). 24dp–48dp, transparent background.
- **Fonts**: TTF / OTF.
- **Lottie**: Lottie JSON (Bodymovin export).

## Zip banane ke steps (Termux)

```bash
# 1) theme source folder banao: mytheme/theme.json + icons/ fonts/ lottie/
python tools/build-theme-pack.py mytheme

# output: themes/packs/<id>-v<version>.zip  + ready manifest entry (sha256 ke saath)
# 2) zip ko themes/packs/ me copy karo, entry themes/manifest.json me daalo
git add themes && git commit -m "themes: add <id> v<version>" && git push
```

App next check (12h me ek baar, ya Settings → "Theme updates") par naya pack khud le lega.
