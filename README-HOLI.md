# Holi festival theme + naya `ic_blacklogics` icon

Zip me:
- `app/src/main/res/drawable/ic_blacklogics.xml` — naya brand mark (vector, dark ink — light theme ke liye)
- `app/src/main/res/drawable-night/ic_blacklogics.xml` — wahi icon white ink me (dark theme)
- `themes/manifest.json` — **Holi** theme entry add ki hui (21–23 March 2027) + baaki entries waisi hi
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
4. Test: device ki date Holi window (21–23 Mar 2027) me le jao, ya manifest me `start`/`end`
   aaj ke aas-paas kar do → Settings → Theme updates → home screen pe naya logo + confetti.

## Optional
- Icon ko **hamesha** dikhana ho to `res/layout/myprojects_m3.xml` me `@+id/baseTop` ka
  `android:src="@drawable/ic_blacklogics"` kar do (default `ic_blacklogic_68dp` ki jagah).
- Kisi aur festival me bhi icon chahiye to us theme ke `icons` me `"home_logo": "builtin:ic_blacklogics"`
  daal do.
