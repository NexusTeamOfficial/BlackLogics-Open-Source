# Fixes on the new base (java.zip + resource-2.zip)

## 1. PresetSettingActivity crash (Resources$NotFoundException, line 163)
`ez.d/e/f(name)` unknown preset name par `-1` deta hai aur `setImageResource(-1)` crash karta tha.
Ab: `iD > 0` ho to hi set karta hai, warna `setImageDrawable(null)`.

## 2. Deleted screens compile me aa rahe the (stale registry)
- `ActivityStructureRegistry.removeActivity()` sirf exact naam match karta tha. Fragment ka entry
  `DrgaFragment` hota hai, delete `DrgaActivity` se aata tha -> entry bach jaati thi.
  Ab case-insensitive + base naam (Activity/Fragment hata ke) se bhi match hota hai.
- `SourceCodeGenerator.extractAllJavaCodes()` ab entry skip karta hai jab uska layout XML
  `files/resource/layout/<name>.xml` me hi nahi hai (deleted screen) -> "R.layout.xxx cannot be
  resolved" wala compile error nahi aata.

## 3. Manage View me fragment ka naam "DrgaActivity" dikhta tha
`ManageViewFragment` label ab ActivityTypeRegistry se type padh kar
`ActivityNaming.toClassName(name, type) + ".java"` dikhata hai -> `DrgaFragment.java`
(src viewer ke saath match).

## 4. Project settings ke flags ab kaam karte hain (manifest)
`generator/source/AndroidManifestGenerator.java`:
- **Allow backup** -> `android:allowBackup="true|false"` (pehle hardcoded "true" tha)
- **Enable logging** -> OFF ho to `.DebugActivity` manifest me nahi jaati
- **Encrypt resources / Obfuscate code** -> pehle se kaam karte the (StringFog / ApkProtector)

Abhi bhi bina consumer: **Compress resources** aur **Auto save** (in dono ke liye koi build step
hi nahi hai — batao kya behaviour chahiye).

## 5. Build Settings -> "Don't include http-legacy-28.dex" ab asar karta hai
Manifest generator ab `<uses-library android:name="org.apache.http.legacy" .../>` tabhi likhta
hai jab ye option OFF ho. Option ON = library manifest me nahi.

## 6. Build Settings ke naye rows ke texts 10 languages me
`values*/bg_build_strings.xml` me 8 naye strings (selective compile + schedule):
`bg_sel_title, bg_sel_desc, bg_sel_desc_n, bg_sel_open_fail, bg_sched_title, bg_sched_desc,
bg_sched_at, bg_sched_done` — hi, mr, gu, ta, te, ml, as, bn, b+ahr, b+bgc (ahr/bgc me Hindi).
`BuildSettingsActivity` ab inhe `getString()` se use karta hai (hardcoded text hata diya).

## Push
```
cd ~/bl_repo && git pull && unzip -o /storage/emulated/0/Download/fixes-newbase.zip -d . && git add -A && git commit -m "fix: preset crash, deleted screens, fragment name, settings flags, http-legacy, build settings i18n" && git push
```

---

## 7. (naya) Deleted screens ab build me hi nahi aate — root cause
Pehle sirf registry clean hoti thi. Asli wajah ye thi ki **purani generated files disk pe padi rehti thi**:
- `mysc/<sc>/app/src/main/java/<pkg>/<Name>Activity.java` (purane build se),
- project data `<sc>/files/java/**/<Name>Activity.java` (ECJ isko bhi compile karta hai),
- `<sc>/files/resource/layout/<name>.xml` aur `mysc/.../res/layout/<name>.xml`.

ECJ in sab roots ko compile karta hai, isliye delete ki hui screen bhi error deti thi
(`R.layout.xxx cannot be resolved`, `getApplicationContext() undefined`).

Ab `ProjectBuilder.buildProject()` ke end me `removeStaleScreens()` chalta hai:
- `ActivityStructureRegistry` se current screens ke naam nikalta hai,
- mysc java dir + files/java (recursive) me se wo `*Activity.java` / `*Fragment.java` delete
  karta hai jo current list me nahi hain (support classes jaise RequestNetwork chhod deta hai),
- dono layout dirs me se stale `*.xml` bhi delete karta hai.

Matlab: Manage View se delete karo -> next build pe wo screen source, layout, registry — sab se
hat jaati hai aur compile me nahi aati.
