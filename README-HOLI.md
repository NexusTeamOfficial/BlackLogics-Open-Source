# Holi festival theme + naya `ic_blacklogics` icon

Zip me:
- `app/src/main/res/drawable/ic_blacklogics.xml` — naya brand mark (vector, dark ink — light theme ke liye)
- `app/src/main/res/drawable-night/ic_blacklogics.xml` — wahi icon white ink me (dark theme)
- `themes/manifest.json` — **Holi** theme entry **sabse upar**, date window `2026-12-01` → `2026-12-31`
  (aaj 25 Dec 2026 isi me aata hai) — testing ke liye abhi turant active ho jayega
- `preview/ic_blacklogics_preview.png` — icon ka approximate preview (repo me nahi jaata)

## Holi theme me kya hai
- colours: primary `#C2185B`, secondary `#00796B`, background `#FFF7FB` (dark variants bhi)
- greeting: `🎨 Happy Holi 🎨`, wishes: title + message
- particles: confetti (4 rang, dark ke liye alag palette)
- **icons.home_logo: `builtin:ic_blacklogics`** → festival ke dinon me home toolbar ka logo naya icon ban jayega

## Steps

1. Repo me unzip + push:
   ```
   cd ~/bl_repo && git pull && unzip -o /storage/emulated/0/Download/holi-theme-ic-blacklogics.zip -d . && git add -A && git commit -m "feat(theme): Holi festival theme + new ic_blacklogics icon" && git push
   ```
2. `builtin:ic_blacklogics` APK ka drawable hai — isliye **ek baar APK rebuild** karna padega
   (drawable add hua hai). Manifest/theme entry khud remote se aati hai, uske liye rebuild nahi chahiye.
3. Sketchware 601 me compile kar rahe ho to `ic_blacklogics.xml` dono folder me daalo:
   `601/files/resource/drawable/` aur `601/files/resource/drawable-night/` (agar night folder na ho to bana do).
4. Test (abhi): Settings → Theme updates → "Theme pack updated". App restart / home screen pe
   Holi colours + confetti + naya `ic_blacklogics` logo dikhna chahiye.
   (Entry list me sabse pehle hai, aur pehla date-match jeetta hai — isliye christmas ke baad
   bhi Holi hi chalega.)

## Test ke baad
Holi asli date par lane ke liye manifest me us entry ka `start`/`end` badal do:
`"start": "2027-03-21", "end": "2027-03-23"` (Holi 2027 = 22 March, Holika Dahan 21 March).
Aur usko list me sahi jagah (republic ke baad) le jaana — order matter karta hai, jo pehla match
kare wahi theme lagta hai.

Note: `start`/`end` hataana mat — dono ke bina engine us theme ko skip kar deta hai
(`scheduledThemeId()` sirf date-window wali entries leta hai).

## Optional
- Icon ko **hamesha** dikhana ho to `res/layout/myprojects_m3.xml` me `@+id/baseTop` ka
  `android:src="@drawable/ic_blacklogics"` kar do (default `ic_blacklogic_68dp` ki jagah).
- Kisi aur festival me bhi icon chahiye to us theme ke `icons` me `"home_logo": "builtin:ic_blacklogics"`
  daal do.

## Images kyun nahi badli thi (aur ab kya kiya)

Pehle manifest me `"home_logo": "builtin:ic_blacklogics"` tha — `builtin:` ka matlab hai **APK ke andar
ka drawable**. Wo APK me tabhi jaata hai jab `ic_blacklogics.xml` dono folder me daal ke APK rebuild karo.
Rebuild na hua to `getIdentifier()` 0 deta hai aur logo purana hi rehta hai (colours phir bhi badal jaate
hain kyunki wo manifest se aate hain).

Ab `home_logo` ko **https URL** kar diya hai:
```
https://raw.githubusercontent.com/NexusTeamOfficial/BlackLogics-Open-Source/main/themes/icons/ic_blacklogics.png
```
Engine inline theme ke https icons khud download karke theme folder me rakh leta hai — **APK rebuild
ki zaroorat nahi**. Bas ye PNG repo me push karo (`themes/icons/ic_blacklogics.png`), phir
Settings → Theme updates.

Icon: dark badge (#111318) + white bolt — light aur dark dono theme pe dikhta hai.
`ic_blacklogics.xml` (vector) bhi zip me hai — agar APK me hamesha ke liye chahiye to use bhi rakh lo.
