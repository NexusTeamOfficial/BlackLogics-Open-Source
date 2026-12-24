package com.nexusteam.blacklogics.adapter;

/** One drawer entry. {@code id} is the same string the old view id used. */
public class DrawerMenuItem {

    public final String id;
    public final int labelRes;
    public final int iconRes;
    /** null on a plain row, a string res on a section heading. */
    public final Integer sectionRes;

    private DrawerMenuItem(String id, int labelRes, int iconRes, Integer sectionRes) {
        this.id = id;
        this.labelRes = labelRes;
        this.iconRes = iconRes;
        this.sectionRes = sectionRes;
    }

    public static DrawerMenuItem row(String id, int labelRes, int iconRes) {
        return new DrawerMenuItem(id, labelRes, iconRes, null);
    }

    public static DrawerMenuItem section(int sectionRes) {
        return new DrawerMenuItem(null, 0, 0, sectionRes);
    }

    public boolean isSection() {
        return this.sectionRes != null;
    }
}
