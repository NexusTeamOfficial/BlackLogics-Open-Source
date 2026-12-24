package com.nexusteam.internal;

import com.nexusteam.internal.beans.ViewBean;

/** Single source for the Java class of a widget: the same class the XML writer uses. Java 7 safe. */
public final class JavaViewType {

    private JavaViewType() {
    }

    /** Full tag as written to XML, e.g. "TextClock" or "com.google.android.material.chip.Chip". */
    private static String tagOf(ViewBean bean) {
        try {
            ViewBeanXmlRegistry.Spec spec = ViewBeanXmlRegistry.get(bean);
            if (spec != null && spec.tag != null && spec.tag.trim().length() > 0) {
                return spec.tag.trim();
            }
        } catch (Throwable ignore) {
        }
        String name = bean.getClassInfo().a();
        return name == null || name.length() == 0 ? "View" : name;
    }

    public static String simpleName(ViewBean bean) {
        String tag = tagOf(bean);
        return tag.substring(tag.lastIndexOf('.') + 1);
    }

    /** Class to import, or null when the wildcard android imports already cover it. */
    public static String importOf(ViewBean bean) {
        String tag = tagOf(bean);
        if (tag.indexOf('.') < 0 || tag.startsWith("android.widget.")
                || tag.startsWith("android.view.")) {
            return null;
        }
        return tag.replace('$', '.');
    }
}
