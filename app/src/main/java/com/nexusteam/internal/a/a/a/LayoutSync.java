package com.nexusteam.internal;

import com.nexusteam.internal.beans.LayoutBean;
import com.nexusteam.internal.beans.ViewBean;

import java.util.Map;

/**
 * Keeps LayoutBean.width / height in sync with android:layout_width / layout_height
 * (attrs / inject). This is the #1 reason "new" Material widgets look like width/height
 * is not saved — property panel writes one side, canvas/XML reads the other.
 *
 * Sketchware-Pro pattern: LayoutBean is source of truth for size; inject is for extras.
 * BlackLogics dual-writes both so either path works.
 */
public final class LayoutSync {

	private LayoutSync() {
	}

	public static final String ATTR_WIDTH = "android:layout_width";
	public static final String ATTR_HEIGHT = "android:layout_height";

	/** Call after property change OR before apply / XML generate / save. */
	public static void syncFromAttrs(ViewBean bean) {
		if (bean == null || bean.layout == null) return;
		ViewAttrs.hydrate(bean);
		Map<String, String> map = ViewAttrs.ensureAttrs(bean);

		String w = firstNonEmpty(map.get(ATTR_WIDTH), map.get("layout_width"));
		String h = firstNonEmpty(map.get(ATTR_HEIGHT), map.get("layout_height"));

		if (w != null) bean.layout.width = parseSize(w, bean.layout.width);
		if (h != null) bean.layout.height = parseSize(h, bean.layout.height);
	}

	/** Call after LayoutBean fields are edited (classic property panel). */
	public static void syncToAttrs(ViewBean bean) {
		if (bean == null || bean.layout == null) return;
		Map<String, String> map = ViewAttrs.ensureAttrs(bean);
		map.put(ATTR_WIDTH, sizeToString(bean.layout.width));
		map.put(ATTR_HEIGHT, sizeToString(bean.layout.height));
		ViewAttrs.persist(bean);
	}

	/** Full round-trip: attrs → LayoutBean → attrs (authoritative). */
	public static void syncBoth(ViewBean bean) {
		if (bean == null) return;
		// Prefer LayoutBean if it already has a real value; else pull from attrs
		boolean layoutHasWidth = bean.layout != null
				&& (bean.layout.width == -1 || bean.layout.width == -2 || bean.layout.width > 0);
		boolean layoutHasHeight = bean.layout != null
				&& (bean.layout.height == -1 || bean.layout.height == -2 || bean.layout.height > 0);

		if (!layoutHasWidth || !layoutHasHeight) {
			syncFromAttrs(bean);
		}
		syncToAttrs(bean);
	}

	/** Ensure every newly created bean has sensible defaults (match Sketchware LayoutBean ctor). */
	public static void ensureDefaults(ViewBean bean) {
		if (bean == null) return;
		if (bean.layout == null) {
			try {
				bean.layout = new LayoutBean();
			} catch (Throwable t) {
				return;
			}
		}
		// 0 is LAYOUT_NOTUSED in some paths — force wrap/match like Sketchware
		if (bean.layout.width == 0) bean.layout.width = LayoutBean.LAYOUT_WRAP_CONTENT;
		if (bean.layout.height == 0) bean.layout.height = LayoutBean.LAYOUT_WRAP_CONTENT;
		syncToAttrs(bean);
	}

	public static int parseSize(String raw, int fallback) {
		if (raw == null) return fallback;
		String s = raw.trim().toLowerCase();
		if (s.length() == 0) return fallback;
		if ("match_parent".equals(s) || "fill_parent".equals(s) || "-1".equals(s)) {
			return LayoutBean.LAYOUT_MATCH_PARENT;
		}
		if ("wrap_content".equals(s) || "-2".equals(s)) {
			return LayoutBean.LAYOUT_WRAP_CONTENT;
		}
		// "48dp" / "48"
		try {
			if (s.endsWith("dp")) s = s.substring(0, s.length() - 2).trim();
			if (s.endsWith("px")) s = s.substring(0, s.length() - 2).trim();
			return Integer.parseInt(s);
		} catch (Exception e) {
			return fallback;
		}
	}

	public static String sizeToString(int size) {
		if (size == LayoutBean.LAYOUT_MATCH_PARENT || size == -1) return "match_parent";
		if (size == LayoutBean.LAYOUT_WRAP_CONTENT || size == -2) return "wrap_content";
		if (size <= 0) return "wrap_content";
		return size + "dp";
	}

	private static String firstNonEmpty(String a, String b) {
		if (a != null && a.trim().length() > 0) return a.trim();
		if (b != null && b.trim().length() > 0) return b.trim();
		return null;
	}
}
