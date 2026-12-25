# Permission redirect + new BlackLogics icons

## 1. MyProjectsActivity -> PermissionCenterActivity
- `onResume()`: storage access na ho to pehli baar **PermissionCenterActivity** (Material 3 screen)
  khulta hai, purana storage dialog nahi.
- Agar user grant kiye bina wapas aata hai -> purana dialog (fallback, infinite loop se bachne ke liye).
- Legacy permission result pe bhi ab Permission Center khulta hai.

## 2. Naye icons (purane christmas wale replace)
- `res/drawable-xhdpi/ic_blacklogic.png` (1024x258) — badge + bolt + "BlackLogics" wordmark
- `res/drawable-xhdpi/ic_blacklogic_68dp.png` (724x191) — home toolbar logo
- `res/drawable-night/ic_blacklogic.png`, `ic_blacklogic_68dp.png` — white ink (dark theme)
- Resource names wahi hain (`ic_blacklogic`, `ic_blacklogic_68dp`) taaki layouts me kuch na badalna pade.
