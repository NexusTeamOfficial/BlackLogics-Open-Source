# Deep skin + Ocean theme + snowfall + splash text fix

## Zip me kya hai
| File | Kya |
|---|---|
| `themepack/Skin.java` | **Naya** — deep skin engine: har activity pe theme ka colour/text/flag |
| `themepack/ThemePack.java` | JSON ka `"flags": {...}` object bhi padhta hai (true/false switches) |
| `themepack/FestivalSkin.java` | "Festival theme" toggle ab **default ON** |
| `ui/ChristmasTheme.java` | Snowfall ab **user setting** + JSON flag; theme ka pack hona zaroori nahi |
| `events/EventRenderer.java` | Splash greeting ka fix — event na ho to theme ka `strings.greeting` dikhta hai |
| `AppSettingsActivity.java` | "Snowfall" row (On/Off) — user khud enable kare |
| `builder/ApplicationLoader.java` | `Skin.install(this)` — har activity ke resume pe skin |
| `themes/manifest.json` | Naya **Ocean** skin (aaj ki window me active, sabse upar) |

## Skin kaise kaam karta hai
`Skin.install(app)` ek ActivityLifecycleCallback lagata hai → har activity ke `onResume` pe
`Skin.apply(activity)` chalta hai aur view tree walk karke:
- root/content ka background = `colors.background`
- toolbar / AppBar = `colors.primary`, title text = `on_primary`
- FAB = primary + icon `on_primary`
- MaterialButton = primary + text/icon `on_primary`
- TextInputLayout = box stroke primary, hint secondary
- MaterialCardView = surface background + primary stroke
- TextView = `colors.text` (sirf jab `flags.tint_text` true ho; toolbar ke andar wale chhod ke)

Sab values theme JSON se aati hain — night mode me `colors_dark` use hota hai.

## JSON ke true/false switches (flags)
```json
"flags": {
  "skin": true,            // master switch — false = kuch bhi apply nahi
  "tint_text": true,       // TextView ka text colour bhi theme se
  "tint_cards": true,      // cards ka background + stroke
  "tint_bars": true,       // toolbar/appbar ka background
  "splash_greeting": true, // splash pe strings.greeting dikhe
  "snow": true             // theme snow allow karta hai (user setting ke saath AND)
}
```
Koi bhi switch `false` karo → wo cheez band. (Purana `"effects": {...}` bhi chalta hai, dono ek hi
map me padhte hain.)

## Snowfall
- Settings → **Snowfall** → On. (Default **OFF** — pehle default ON tha, ab user khud on karega.)
- Snow tabhi dikhta hai jab user ne on kiya ho **aur** theme ka `flags.snow` true ho.
- Har activity ke resume pe lagta/hatta hai (ChristmasTheme.install ka callback).

## Splash text
Pehle: koi live event na ho to greeting `GONE` ho jaata tha (isliye text gayab).
Ab: event na ho to theme ka `"strings": {"greeting": "..."}` dikhta hai; `flags.splash_greeting`
false ho to chhupta hai.

## Ocean skin (aaj ke test window me)
- light: primary `#1565C0`, secondary `#00897B`, background `#F4F8FD`, surface `#FFFFFF`,
  text `#10233B`, muted `#5B7185`
- dark: background `#0B1220`, surface `#141D2E`, primary `#5AA9FF`, secondary `#4DD0C0`,
  text `#E7F1FF`
- greeting: `🌊 Ocean Theme 🌊`

## Push
```
cd ~/bl_repo && git pull && unzip -o /storage/emulated/0/Download/deep-skin-ocean.zip -d . && git add -A && git commit -m "feat(skin): deep per-activity skin + flags + snowfall setting + splash greeting fix + ocean theme" && git push
```
Sketchware 601 me compile karte ho to ye files `601/files/java/...` me copy karo (naya file
`themepack/Skin.java` bhi).

## Test
1. APK rebuild (naya class + hooks).
2. App kholo → Settings → Theme updates → "Theme pack updated" → app restart.
3. Ab: toolbar/buttons/cards blue-teal, background halka, splash pe "🌊 Ocean Theme 🌊".
4. Settings → Snowfall → On → snow har screen pe.
