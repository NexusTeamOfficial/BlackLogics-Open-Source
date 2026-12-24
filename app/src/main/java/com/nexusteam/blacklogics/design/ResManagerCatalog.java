package com.nexusteam.blacklogics.design;

import android.content.Context;
import android.content.Intent;

import com.nexusteam.blacklogics.R;

/**
 * Single place that describes every resource manager of the design module.
 *
 * <p>Each {@link Type} carries the XML tag it edits, the strings it uses for its title and
 * floating button, its empty-state icon, the file it writes new entries to and the value it
 * offers for a new entry. The seven manager activities read their configuration from here, so
 * a new resource type only has to be added once.
 *
 * <p>Typical use from anywhere in the app:
 * <pre>
 * ResManagerCatalog.open(this, ResManagerCatalog.Type.COLOR, scId);
 * </pre>
 *
 * <p>Java 7 compatible.
 */
public final class ResManagerCatalog {

    /** One editable resource type. */
    public enum Type {

        /** {@code <string>} — the original String Manager screen. */
        STRINGS(new String[]{"string"}, R.string.sm_title, R.string.sm_new_string,
                R.drawable.ic_rm_string, "strings.xml", "", R.string.rm_kind_string,
                StringManagerActivity.class),

        /** {@code <color>} */
        COLOR(new String[]{"color"}, R.string.rm_title_color, R.string.rm_new_color,
                R.drawable.ic_rm_color, "colors.xml", "#FF6200EE", R.string.rm_kind_color,
                ColorManagerActivity.class),

        /** {@code <style>} including its parent and its {@code <item>} attributes. */
        STYLE(new String[]{"style"}, R.string.rm_title_style, R.string.rm_new_style,
                R.drawable.ic_rm_style, "styles.xml", "", R.string.rm_kind_style,
                StyleManagerActivity.class),

        /** {@code <dimen>} */
        DIMEN(new String[]{"dimen"}, R.string.rm_title_dimen, R.string.rm_new_dimen,
                R.drawable.ic_rm_dimen, "dimens.xml", "16dp", R.string.rm_kind_dimen,
                DimenManagerActivity.class),

        /** {@code <integer>} */
        INTEGER(new String[]{"integer"}, R.string.rm_title_integer, R.string.rm_new_integer,
                R.drawable.ic_rm_integer, "integers.xml", "0", R.string.rm_kind_integer,
                IntegerManagerActivity.class),

        /** {@code <bool>} */
        BOOL(new String[]{"bool"}, R.string.rm_title_bool, R.string.rm_new_bool,
                R.drawable.ic_rm_bool, "bools.xml", "true", R.string.rm_kind_bool,
                BoolManagerActivity.class),

        /** {@code <string-array>}, {@code <integer-array>} and {@code <array>}. */
        ARRAY(new String[]{"string-array", "integer-array", "array"}, R.string.rm_title_array,
                R.string.rm_new_array, R.drawable.ic_rm_array, "arrays.xml", "",
                R.string.rm_kind_array, ArrayManagerActivity.class),

        /** {@code <plurals>} */
        PLURALS(new String[]{"plurals"}, R.string.rm_title_plurals, R.string.rm_new_plurals,
                R.drawable.ic_rm_plurals, "plurals.xml", "", R.string.rm_kind_plurals,
                PluralsManagerActivity.class);

        private final String[] tags;
        private final int titleRes;
        private final int newLabelRes;
        private final int iconRes;
        private final String defaultFile;
        private final String defaultValue;
        private final int kindRes;
        private final Class<?> activity;

        Type(String[] tags, int titleRes, int newLabelRes, int iconRes, String defaultFile,
             String defaultValue, int kindRes, Class<?> activity) {
            this.tags = tags;
            this.titleRes = titleRes;
            this.newLabelRes = newLabelRes;
            this.iconRes = iconRes;
            this.defaultFile = defaultFile;
            this.defaultValue = defaultValue;
            this.kindRes = kindRes;
            this.activity = activity;
        }

        /** XML tags this type edits. The first one is the one used for new entries. */
        public String[] tags() {
            return tags;
        }

        /** The tag written when the user creates a new entry. */
        public String tag() {
            return tags[0];
        }

        public int titleRes() {
            return titleRes;
        }

        public int newLabelRes() {
            return newLabelRes;
        }

        public int iconRes() {
            return iconRes;
        }

        public String defaultFile() {
            return defaultFile;
        }

        public String defaultValue() {
            return defaultValue;
        }

        public int kindRes() {
            return kindRes;
        }

        public Class<?> activity() {
            return activity;
        }

        /** Resource type name in the user's language, e.g. "colour" / "rang". */
        public String kindName(Context context) {
            return context.getString(kindRes);
        }
    }

    private ResManagerCatalog() {
    }

    /** Opens the manager for {@code type} on the project's default resource folder. */
    public static void open(Context context, Type type, String scId) {
        open(context, type, scId, null);
    }

    /**
     * Opens the manager for {@code type}.
     *
     * @param resDir optional full path of the resource folder; {@code null} uses
     *               {@code /storage/emulated/0/.blacklogics/data/&lt;sc_id&gt;/files/resource/}
     */
    public static void open(Context context, Type type, String scId, String resDir) {
        Intent i = new Intent(context, type.activity());
        i.putExtra("sc_id", scId == null ? "" : scId);
        if (resDir != null) i.putExtra("res_dir", resDir);
        context.startActivity(i);
    }

    /** Finds the type that owns an XML tag, or {@code null}. */
    public static Type forTag(String tag) {
        if (tag == null) return null;
        for (Type t : Type.values()) {
            for (String candidate : t.tags) {
                if (candidate.equals(tag)) return t;
            }
        }
        return null;
    }
}
