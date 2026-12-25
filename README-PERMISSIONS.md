# PermissionCenterActivity — Material 3 permissions screen

Language selector (LanguageSelectActivity) / AppCompat Manager jaisa hi look:
CollapsingToolbar header + MaterialCardView rows + RecyclerView.

## Files
```
app/src/main/java/com/nexusteam/blacklogics/permission/PermissionCenterActivity.java
app/src/main/res/layout/perm_select_m3.xml
app/src/main/res/layout/perm_item_m3.xml
app/src/main/res/drawable/ic_perm_storage.xml
app/src/main/res/drawable/ic_perm_camera.xml
app/src/main/res/drawable/ic_perm_mic.xml
app/src/main/res/drawable/ic_perm_location.xml
app/src/main/res/drawable/ic_perm_notification.xml
app/src/main/res/drawable/ic_perm_contacts.xml
app/src/main/res/drawable/ic_perm_phone.xml
app/src/main/res/drawable/ic_perm_sms.xml
app/src/main/res/drawable/ic_perm_bluetooth.xml
```

## Permissions list (rows)
- Storage (READ + WRITE external storage)
- All files access (Android 11+ → Settings screen, MANAGE_EXTERNAL_STORAGE)
- Camera, Microphone, Location (fine + coarse)
- Notifications (Android 13+ only)
- Contacts, Phone, SMS
- Nearby devices (Android 12+ → BLUETOOTH_CONNECT + BLUETOOTH_SCAN)

Each row: icon + title + subtitle + `Grant` button. Granted hone par button "Granted" (disabled)
ho jaata hai. Tap karte hi system permission dialog aata hai.

## AndroidManifest
```xml
<activity
    android:name="com.nexusteam.blacklogics.permission.PermissionCenterActivity"
    android:exported="false" />
```

## Open from anywhere (e.g. AppSettingsActivity row)
```java
startActivity(new Intent(this,
        com.nexusteam.blacklogics.permission.PermissionCenterActivity.class));
```

Sketchware 601 me compile: java file -> `601/files/java/com/nexusteam/blacklogics/permission/`,
layout + drawable XML -> `601/files/resource/layout/` aur `601/files/resource/drawable/`.

## MyProjectsActivity.java bhi zip me hai
`app/src/main/java/com/nexusteam/internal/projects/MyProjectsActivity.java` — wahi restored version
(no FestivalSkin, no festival_banner, storage permission flow intact).

### Optional: My Projects se permissions screen kholna
`MyProjectsActivity.onCreate()` me `setContentView(...)` ke baad ek baar:
```java
if (!getSharedPreferences("app_prefs", MODE_PRIVATE).getBoolean("perm_center_seen", false)) {
    getSharedPreferences("app_prefs", MODE_PRIVATE).edit()
            .putBoolean("perm_center_seen", true).apply();
    startActivity(new Intent(this,
            com.nexusteam.blacklogics.permission.PermissionCenterActivity.class));
}
```
