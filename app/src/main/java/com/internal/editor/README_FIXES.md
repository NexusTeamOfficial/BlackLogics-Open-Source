# BlackLogics Fixes — 2026-11-13

## Fixed files in this zip

### 1. `map/editor/LogicEditorBlockCallbacks.java`
**Bug:** "Select FragmentAdapter" dialog was always empty.
**Cause:** Queried `ma.e(javaName, 22)` but `COMPONENT_TYPE_FRAGMENT_ADAPTER = 27`.
**Fix:**
- Query type **27** (`ComponentBean.COMPONENT_TYPE_FRAGMENT_ADAPTER`)
- Also load from `ma.k(javaName)` ComponentBean list (most reliable after BlockStorage removal)
- Custom ComponentManager FA clones still supported

**Also:** Free-text / string-value dialog now has a **Code Editor** button on the left.
- Opens `SrcCodeEditor` with current text
- Request code `9911` — handle in `LogicEditorActivity.onActivityResult` (see note below)

### 2. `map/a/a/a/CustomAlertDialog.java`
**Change:** Material-style surface + rounded corners + primary-colored positive button
(similar to kq / MaterialAlertDialog look). Falls back gracefully if Material attrs missing.

### 3. `map/SrcCodeEditor.java` (from attachments)
Unchanged source — used by the new Code Editor button.
Add result handling in LogicEditorActivity (snippet below).

### 4. `map/editor/ComponentListFragment.java`
Your current version (events registration + lw load). Keep as-is; works with type 27.

---

## Required one-liner in LogicEditorActivity

```java
@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    if (requestCode == 9911 && resultCode == RESULT_OK && data != null) {
        String path = data.getStringExtra("content");
        if (path != null) {
            String text = com.nexusteam.blacklogics.utils.FileUtil.readFile(path);
            // If you keep a weak ref to the last EditText used in free-text dialog:
            // lastArgEditText.setText(text);
            // Or broadcast / store in a static holder temporarily.
        }
    }
}
```

And in `SrcCodeEditor.save()` after write:

```java
Intent result = new Intent();
result.putExtra("content", getIntent().getStringExtra("content"));
setResult(RESULT_OK, result);
```

---

## Expected result after merge

1. Add FragmentAdapter component → open setFragmentAdapter block → dialog shows `drh` (or your id).
2. Generated code becomes:
   ```java
   drh.setTabCount(6);
   viewpager2.setAdapter(drh);
   ```
3. Free-text arg dialog has Code Editor icon on the left.
4. All CustomAlertDialog popups get Material rounded + primary buttons.
