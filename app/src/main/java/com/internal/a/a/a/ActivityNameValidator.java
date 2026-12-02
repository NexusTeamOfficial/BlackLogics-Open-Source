package com.nexusteam.internal;

import android.content.Context;
import android.text.Spanned;

import com.google.android.material.textfield.TextInputLayout;
import com.nexusteam.blacklogics.R;

import java.util.ArrayList;
import java.util.regex.Pattern;

/**
 * Validator for Activity / Custom View names.
 * Rules:
 *  - 3–20 characters
 *  - must start with a lowercase letter
 *  - only a-z, 0-9 and underscore allowed (NO spaces)
 *  - uppercase letters are auto-converted to lowercase
 *  - cannot be a reserved keyword
 *  - cannot collide with existing names (case + underscore/hyphen insensitive)
 */
public class ActivityNameValidator extends le {

    private static final int MAX_LENGTH = 20;
    private static final int MIN_LENGTH = 3;

    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-z][a-z0-9_]*");

    private final String[] reservedKeywords;
    private final ArrayList<String> existingNames;
    private final String originalName;   // used when editing (allow the same name)

    public ActivityNameValidator(Context context, TextInputLayout inputLayout,
              String[] reservedKeywords, ArrayList<String> existingNames) {
        this(context, inputLayout, reservedKeywords, existingNames, null);
    }

    public ActivityNameValidator(Context context, TextInputLayout inputLayout,
              String[] reservedKeywords, ArrayList<String> existingNames, String originalName) {
        super(context, inputLayout);
        this.reservedKeywords = reservedKeywords != null ? reservedKeywords : new String[0];
        this.existingNames = existingNames != null ? existingNames : new ArrayList<String>();
        this.originalName = originalName;
    }

    /**
     * - Space and every invalid character is removed (typing and paste)
     * - A-Z is converted to a-z
     * - Total length is limited to MAX_LENGTH
     */
    @Override
    public CharSequence filter(CharSequence source, int start, int end,
                               Spanned dest, int dstart, int dend) {
        // how many characters can still be added
        int room = MAX_LENGTH - (dest.length() - (dend - dstart));
        if (room <= 0) return "";

        StringBuilder sb = new StringBuilder();

        for (int i = start; i < end && sb.length() < room; i++) {
            char ch = Character.toLowerCase(source.charAt(i));
            boolean ok = (ch >= 'a' && ch <= 'z')
                      || (ch >= '0' && ch <= '9')
                      || ch == '_';
            if (ok) {
                sb.append(ch);
            }
            // else: space / invalid char is dropped
        }

        String result = sb.toString();

        // null = accept input as it is
        if (result.equals(source.subSequence(start, end).toString())) {
            return null;
        }
        return result;
    }

    @Override
    public void onTextChanged(CharSequence text, int start, int before, int count) {
        String value = text.toString();   // no trim, so spaces are never hidden

        // 0. Safety net: space anywhere is invalid
        if (value.contains(" ")) {
            showError(kq.a().a(b, R.string.invalid_value_rule_4));
            return;
        }

        // 1. Minimum length
        if (value.length() < MIN_LENGTH) {
            showError(kq.a().a(b, R.string.invalid_value_min_lenth, MIN_LENGTH));
            return;
        }

        // 2. Maximum length
        if (value.length() > MAX_LENGTH) {
            showError(kq.a().a(b, R.string.invalid_value_max_lenth, MAX_LENGTH));
            return;
        }

        // 3. Editing the same item → always valid
        if (originalName != null && originalName.length() > 0 && value.equals(originalName)) {
            clearError();
            return;
        }

        // 4. Reserved keywords
        if (containsNormalized(reservedKeywords, value)) {
            showError(kq.a().a(b, R.string.logic_editor_message_reserved_keywords));
            return;
        }

        // 5. Already used name (or "main")
        if ("main".equalsIgnoreCase(value) || containsNormalized(existingNames, value)) {
            showError(kq.a().a(b, R.string.common_message_name_unavailable));
            return;
        }

        // 6. Must start with a letter
        if (!Character.isLetter(value.charAt(0))) {
            showError(kq.a().a(b, R.string.logic_editor_message_variable_name_must_start_letter));
            return;
        }

        // 7. Pattern check
        if (NAME_PATTERN.matcher(value).matches()) {
            clearError();
        } else {
            showError(kq.a().a(b, R.string.invalid_value_rule_4));
        }
    }

    // ──────────────────────────────────────────────────────────────
    // Helpers
    // ──────────────────────────────────────────────────────────────

    private void showError(String message) {
        c.setErrorEnabled(true);
        c.setError(message);
        e = false;
    }

    private void clearError() {
        c.setErrorEnabled(false);
        e = true;
    }

    /** Canonical form used only for duplicate detection. */
    private static String normalize(String name) {
        if (name == null) return "";
        name = name.trim().toLowerCase();
        if (name.endsWith(".xml"))  name = name.substring(0, name.length() - 4);
        if (name.endsWith(".java")) name = name.substring(0, name.length() - 5);
        return name.replace("_", "").replace("-", "");
    }

    private boolean containsNormalized(String[] list, String name) {
        if (list == null) return false;
        String key = normalize(name);
        for (String item : list) {
            if (normalize(item).equals(key)) return true;
        }
        return false;
    }

    private boolean containsNormalized(ArrayList<String> list, String name) {
        if (list == null) return false;
        String key = normalize(name);
        for (String item : list) {
            if (normalize(item).equals(key)) return true;
        }
        return false;
    }
}