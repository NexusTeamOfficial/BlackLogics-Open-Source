package com.nexusteam.internal;

import com.nexusteam.internal.beans.LayoutBean;
import com.nexusteam.internal.beans.TextBean;
import com.nexusteam.internal.beans.ViewBean;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Bridge between the XML attribute names the property panel writes and the typed ViewBean fields
 * that the XML generator (hj) and the design canvas actually read.
 *
 * The bug this fixes: the attribute chips / Custom attributes row store "android:progress",
 * "android:max", "android:indeterminate", "android:progressBarStyle", "android:rating",
 * "android:numStars", "android:checked", "android:dividerHeight" ... in {@code bean.attrs}, but
 * every reader works on the typed field ({@code bean.progress}, {@code bean.progressStyle} ...).
 * The value was written, saved, and then read by nobody — so "attribute set nahi hota".
 *
 * One home per value: the typed field. {@code attrs} keeps only attributes that have no field.
 * A key is only migrated when the widget type really emits it from the field
 * ({@link ViewBeanXmlRegistry} flags), otherwise it stays in attrs and is written raw.
 *
 * Java 7 only, no Android imports — so it is unit-testable on a plain JVM.
 */
public final class AttrFields {

	public static final String STYLE_CIRCLE = "?android:progressBarStyle";
	public static final String STYLE_HORIZONTAL = "?android:progressBarStyleHorizontal";

	private AttrFields() {}

	// ------------------------------------------------------------------ read

	/** true when this key is stored in a typed field of the given bean (and the type supports it). */
	public static boolean isField(ViewBean bean, String key) {
		if (bean == null || key == null) return false;
		String k = key.trim();
		if (k.length() == 0) return false;
		return supported(bean, k) && read(bean, k) != null;
	}

	/**
	 * Current value of a field-backed key as the string the panel shows, or null when the key has
	 * no typed home (then it lives in the attrs map).
	 */
	public static String read(ViewBean bean, String key) {
		if (bean == null || key == null) return null;
		String k = key.trim();
		if (!supported(bean, k)) return null;
		try {
			// ---- progress family -------------------------------------------------
			if (k.equals("android:progress")) return String.valueOf(bean.progress);
			if (k.equals("android:max")) return String.valueOf(bean.max);
			if (k.equals("android:indeterminate")) {
				return "true".equalsIgnoreCase(trim(bean.indeterminate)) ? "true" : "false";
			}
			if (k.equals("android:progressBarStyle")) return bean.progressStyle;
			if (k.equals("style")) {
				// a generic style attr is only ours when it points at a progress bar style
				String s = trim(bean.progressStyle);
				return s.length() == 0 ? null : s;
			}
			if (k.equals("android:numStars")) return String.valueOf(bean.numStars);
			if (k.equals("android:rating")) return String.valueOf(bean.rating);
			// ---- view flags ------------------------------------------------------
			if (k.equals("android:checked")) return bean.checked == 1 ? "true" : "false";
			if (k.equals("android:enabled")) return bean.enabled == 0 ? "false" : "true";
			if (k.equals("android:clickable")) return bean.clickable == 1 ? "true" : "false";
			if (k.equals("android:alpha")) return String.valueOf(bean.alpha);
			// ---- list / pickers --------------------------------------------------
			if (k.equals("android:dividerHeight")) return String.valueOf(bean.dividerHeight);
			if (k.equals("android:choiceMode")) {
				if (bean.choiceMode == 1) return "singleChoice";
				if (bean.choiceMode == 2) return "multipleChoice";
				return "none";
			}
			if (k.equals("android:spinnerMode")) return bean.spinnerMode == 1 ? "dropdown" : "dialog";
			if (k.equals("android:firstDayOfWeek")) return String.valueOf(bean.firstDayOfWeek);
			// ---- layout ----------------------------------------------------------
			LayoutBean l = bean.layout;
			if (l != null) {
				if (k.equals("android:orientation")) return l.orientation == 0 ? "horizontal" : "vertical";
				if (k.equals("android:weightSum")) return String.valueOf(l.weightSum);
				if (k.equals("android:gravity")) return gravityName(l.gravity);
				if (k.equals("android:padding") || k.equals("android:paddingHorizontal")) return String.valueOf(l.paddingLeft);
				if (k.equals("android:paddingVertical")) return String.valueOf(l.paddingTop);
				if (k.equals("android:paddingLeft") || k.equals("android:paddingStart"))
					return String.valueOf(l.paddingLeft);
				if (k.equals("android:paddingTop")) return String.valueOf(l.paddingTop);
				if (k.equals("android:paddingRight") || k.equals("android:paddingEnd"))
					return String.valueOf(l.paddingRight);
				if (k.equals("android:paddingBottom")) return String.valueOf(l.paddingBottom);
			}
			// ---- image -----------------------------------------------------------
			if (k.equals("android:scaleType")) {
				return bean.image == null ? null : bean.image.scaleType;
			}
			// ---- text ------------------------------------------------------------
			TextBean t = bean.text;
			if (t != null) {
				if (k.equals("android:text")) return t.text;
				if (k.equals("android:hint")) return t.hint;
				if (k.equals("android:textSize")) return String.valueOf(t.textSize);
				if (k.equals("android:textColor")) return "#" + Integer.toHexString(t.textColor);
				if (k.equals("android:singleLine")) return t.singleLine == 1 ? "true" : "false";
			}
		} catch (Throwable ignored) {
		}
		return null;
	}

	// ------------------------------------------------------------------ write

	/**
	 * Writes the value into the matching typed field.
	 *
	 * @return true when the key has a typed home (the caller must then keep it OUT of the attrs
	 *         map), false when the key must be stored as a plain attribute.
	 */
	public static boolean apply(ViewBean bean, String key, String value) {
		if (bean == null || key == null) return false;
		String k = key.trim();
		if (k.length() == 0) return false;
		if (!supported(bean, k)) return false;
		String v = value == null ? "" : value.trim();
		try {
			// ---- progress family -------------------------------------------------
			if (k.equals("android:progress")) {
				int p = intOf(v, bean.progress);
				bean.progress = p < 0 ? 0 : p;
				return true;
			}
			if (k.equals("android:max")) {
				int m = intOf(v, bean.max);
				bean.max = m <= 0 ? 100 : m;
				if (bean.progress > bean.max) bean.progress = bean.max;
				return true;
			}
			if (k.equals("android:indeterminate")) {
				bean.indeterminate = boolText(v, bean.indeterminate);
				return true;
			}
			if (k.equals("android:progressBarStyle") || k.equals("style")) {
				if (k.equals("style") && v.length() > 0 && v.indexOf("progressBarStyle") < 0) {
					return false;      // a real XML style, not ours
				}
				bean.progressStyle = styleValue(v, bean.progressStyle);
				return true;
			}
			if (k.equals("android:numStars")) {
				int n = intOf(v, bean.numStars);
				bean.numStars = n <= 0 ? 5 : n;
				return true;
			}
			if (k.equals("android:rating")) {
				bean.rating = floatOf(v, bean.rating);
				return true;
			}
			// ---- view flags ------------------------------------------------------
			if (k.equals("android:checked")) {
				bean.checked = boolFlag(v, bean.checked);
				return true;
			}
			if (k.equals("android:enabled")) {
				bean.enabled = boolFlag(v, bean.enabled);
				return true;
			}
			if (k.equals("android:clickable")) {
				bean.clickable = boolFlag(v, bean.clickable);
				return true;
			}
			if (k.equals("android:alpha")) {
				float a = floatOf(v, bean.alpha);
				if (a < 0f) a = 0f;
				if (a > 1f) a = 1f;
				bean.alpha = a;
				return true;
			}
			// ---- list / pickers --------------------------------------------------
			if (k.equals("android:dividerHeight")) {
				bean.dividerHeight = dimenInt(v, bean.dividerHeight);
				return true;
			}
			if (k.equals("android:choiceMode")) {
				if ("singleChoice".equalsIgnoreCase(v)) bean.choiceMode = 1;
				else if ("multipleChoice".equalsIgnoreCase(v)) bean.choiceMode = 2;
				else if ("none".equalsIgnoreCase(v)) bean.choiceMode = 0;
				else bean.choiceMode = intOf(v, bean.choiceMode);
				return true;
			}
			if (k.equals("android:spinnerMode")) {
				if ("dropdown".equalsIgnoreCase(v)) bean.spinnerMode = 1;
				else if ("dialog".equalsIgnoreCase(v)) bean.spinnerMode = 0;
				else bean.spinnerMode = intOf(v, bean.spinnerMode);
				return true;
			}
			if (k.equals("android:firstDayOfWeek")) {
				bean.firstDayOfWeek = intOf(v, bean.firstDayOfWeek);
				return true;
			}
			// ---- layout ----------------------------------------------------------
			LayoutBean l = bean.layout;
			if (l != null) {
				if (k.equals("android:orientation")) {
					if ("horizontal".equalsIgnoreCase(v)) l.orientation = LayoutBean.ORIENTATION_HORIZONTAL;
					else if ("vertical".equalsIgnoreCase(v)) l.orientation = LayoutBean.ORIENTATION_VERTICAL;
					else l.orientation = intOf(v, l.orientation);
					return true;
				}
				if (k.equals("android:weightSum")) {
					l.weightSum = (int) floatOf(v, l.weightSum);
					return true;
				}
				if (k.equals("android:gravity")) {
					l.gravity = gravityValue(v, l.gravity);
					return true;
				}
				if (k.equals("android:paddingHorizontal")) {
					int p = dimenInt(v, l.paddingLeft);
					l.paddingLeft = p;
					l.paddingRight = p;
					return true;
				}
				if (k.equals("android:paddingVertical")) {
					int p = dimenInt(v, l.paddingTop);
					l.paddingTop = p;
					l.paddingBottom = p;
					return true;
				}
				if (k.equals("android:padding")) {
					int p = dimenInt(v, l.paddingLeft);
					l.paddingLeft = p;
					l.paddingTop = p;
					l.paddingRight = p;
					l.paddingBottom = p;
					return true;
				}
				if (k.equals("android:paddingLeft") || k.equals("android:paddingStart")) {
					l.paddingLeft = dimenInt(v, l.paddingLeft);
					return true;
				}
				if (k.equals("android:paddingTop")) {
					l.paddingTop = dimenInt(v, l.paddingTop);
					return true;
				}
				if (k.equals("android:paddingRight") || k.equals("android:paddingEnd")) {
					l.paddingRight = dimenInt(v, l.paddingRight);
					return true;
				}
				if (k.equals("android:paddingBottom")) {
					l.paddingBottom = dimenInt(v, l.paddingBottom);
					return true;
				}
			}
			// ---- image -----------------------------------------------------------
			if (k.equals("android:scaleType")) {
				if (bean.image == null) return false;
				String s = v.toUpperCase();
				if (s.length() == 0) return true;
				bean.image.scaleType = s;
				return true;
			}
			// ---- text ------------------------------------------------------------
			TextBean t = bean.text;
			if (t != null) {
				if (k.equals("android:text")) {
					t.text = v;
					return true;
				}
				if (k.equals("android:hint")) {
					t.hint = v;
					return true;
				}
				if (k.equals("android:textSize")) {
					t.textSize = dimenInt(v, t.textSize);
					return true;
				}
				if (k.equals("android:textColor")) {
					t.textColor = colorValue(v, t.textColor);
					return true;
				}
				if (k.equals("android:singleLine")) {
					t.singleLine = boolFlag(v, t.singleLine);
					return true;
				}
			}
		} catch (Throwable ignored) {
		}
		return false;
	}

	/**
	 * Moves every field-backed key out of {@code bean.attrs} into its typed field.
	 * Used for old projects (values saved as raw attributes) and after a Custom attributes edit.
	 *
	 * @return number of keys moved
	 */
	public static int sync(ViewBean bean) {
		if (bean == null || bean.attrs == null || bean.attrs.isEmpty()) return 0;
		Map<String, String> map = bean.attrs;
		List<String> moved = new ArrayList<String>();
		for (Map.Entry<String, String> e : map.entrySet()) {
			if (e == null) continue;
			String key = e.getKey();
			if (key == null || ViewBeanXmlRegistry.ATTR_TAG.equals(key)) continue;
			if (!supported(bean, key.trim())) continue;
			// supported() sirf type check hai; jis key ka typed field hi nahi (read == null) wo attrs me
			// hi rehni chahiye, warna move hote hi value gum ho jaati thi.
			if (read(bean, key.trim()) == null) continue;
			// colour REFERENCE (@color/x, ?attr/x): the typed int field only drives the canvas
			// preview; the reference itself must stay in attrs, otherwise the XML gets "#FFFFFF"
			// instead of "@color/text_primary".
			String rawVal = e.getValue();
			if (key.trim().toLowerCase(java.util.Locale.US).contains("color") && rawVal != null
					&& (rawVal.trim().startsWith("@") || rawVal.trim().startsWith("?"))) {
				apply(bean, key, rawVal);
				continue;
			}
			// The field already holds a value the user typed -> the saved attribute is stale
			// (written by an older build); drop it instead of letting it overwrite the field.
			if (fieldAtDefault(bean, key.trim())) {
				if (!apply(bean, key, e.getValue())) continue; // apply na ho paya -> attribute bachao
			}
			moved.add(key);
		}
		for (int i = 0; i < moved.size(); i++) {
			map.remove(moved.get(i));
		}
		return moved.size();
	}

	/** true when the typed field still holds its "nothing was ever set" value. */
	private static boolean fieldAtDefault(ViewBean bean, String key) {
		try {
			if (key.equals("android:progress")) return bean.progress == 0;
			if (key.equals("android:max")) return bean.max == 100;
			if (key.equals("android:indeterminate")) {
				return !"true".equalsIgnoreCase(trim(bean.indeterminate));
			}
			if (key.equals("android:progressBarStyle") || key.equals("style")) {
				String s = trim(bean.progressStyle);
				return s.length() == 0 || s.equals(STYLE_CIRCLE);
			}
			if (key.equals("android:numStars")) return bean.numStars == 5;
			if (key.equals("android:rating")) return bean.rating == 0f;
			if (key.equals("android:checked")) return bean.checked == 0;
			if (key.equals("android:enabled")) return bean.enabled != 0;
			if (key.equals("android:clickable")) return bean.clickable == 0;
			if (key.equals("android:alpha")) return bean.alpha == 1f;
			if (key.equals("android:dividerHeight")) return bean.dividerHeight == 1;
			if (key.equals("android:choiceMode")) return bean.choiceMode == 0;
			if (key.equals("android:spinnerMode")) return bean.spinnerMode == 0;
			if (key.equals("android:firstDayOfWeek")) return bean.firstDayOfWeek == 1;
			LayoutBean l = bean.layout;
			if (l != null) {
				if (key.equals("android:orientation")) return l.orientation == LayoutBean.ORIENTATION_NONE;
				if (key.equals("android:weightSum")) return l.weightSum == 0;
				if (key.equals("android:gravity")) return l.gravity == 0;
				if (key.equals("android:paddingLeft") || key.equals("android:paddingStart")) return l.paddingLeft == 0;
				if (key.equals("android:paddingRight") || key.equals("android:paddingEnd")) return l.paddingRight == 0;
				if (key.equals("android:paddingTop")) return l.paddingTop == 0;
				if (key.equals("android:paddingBottom")) return l.paddingBottom == 0;
				if (key.equals("android:paddingHorizontal")) return l.paddingLeft == 0 && l.paddingRight == 0;
				if (key.equals("android:paddingVertical")) return l.paddingTop == 0 && l.paddingBottom == 0;
				if (key.startsWith("android:padding")) {
					return l.paddingLeft == 0 && l.paddingTop == 0
							&& l.paddingRight == 0 && l.paddingBottom == 0;
				}
			}
			TextBean t = bean.text;
			if (t != null) {
				if (key.equals("android:text")) return t.text == null || t.text.length() == 0;
				if (key.equals("android:hint")) return t.hint == null || t.hint.length() == 0;
				if (key.equals("android:textSize")) return t.textSize == 0 || t.textSize == 12;
				if (key.equals("android:textColor")) return t.textColor == 0;
				if (key.equals("android:singleLine")) return t.singleLine == 0;
			}
			if (key.equals("android:scaleType")) {
				return bean.image == null || bean.image.scaleType == null
						|| bean.image.scaleType.length() == 0;
			}
		} catch (Throwable ignored) {
		}
		return true;
	}

	// ------------------------------------------------------------------ type gate

	/**
	 * Only migrate a key when the widget type really writes that value from the field
	 * (see {@link ViewBeanXmlRegistry} flags). Otherwise the raw attribute must stay in the map,
	 * or the generated XML would silently lose it.
	 */
	private static boolean supported(ViewBean bean, String key) {
		ViewBeanXmlRegistry.Spec spec = ViewBeanXmlRegistry.get(bean.type);
		int f = spec == null ? 0 : spec.flags;
		if (key.equals("android:progress") || key.equals("android:max")) {
			return (f & ViewBeanXmlRegistry.F_PROGRESS) != 0
					|| (f & ViewBeanXmlRegistry.F_PROGRESS_MD) != 0;
		}
		if (key.equals("android:indeterminate")) {
			return (f & ViewBeanXmlRegistry.F_PROGRESS) != 0
					|| (f & ViewBeanXmlRegistry.F_PROGRESS_MD) != 0;
		}
		if (key.equals("android:progressBarStyle")) {
			return (f & ViewBeanXmlRegistry.F_PROGRESS) != 0;
		}
		if (key.equals("style")) {
			return (f & ViewBeanXmlRegistry.F_PROGRESS) != 0;
		}
		if (key.equals("android:numStars") || key.equals("android:rating")) {
			return (f & ViewBeanXmlRegistry.F_RATING) != 0;
		}
		if (key.equals("android:checked")) {
			return (f & ViewBeanXmlRegistry.F_CHECKABLE) != 0;
		}
		if (key.equals("android:dividerHeight") || key.equals("android:choiceMode")) {
			return (f & ViewBeanXmlRegistry.F_LISTLIKE) != 0;
		}
		if (key.equals("android:spinnerMode")) {
			return (f & ViewBeanXmlRegistry.F_SPINNER) != 0;
		}
		if (key.equals("android:firstDayOfWeek")) {
			return (f & ViewBeanXmlRegistry.F_CALENDAR) != 0;
		}
		// flags that every view carries
		if (key.equals("android:enabled") || key.equals("android:clickable")
				|| key.equals("android:alpha")) {
			return true;
		}
		// text / layout / image: the canvas reads them from the bean for every widget
		if (key.startsWith("android:text") || key.equals("android:hint")
				|| key.equals("android:singleLine")) {
			return true;
		}
		if (key.equals("android:orientation") || key.equals("android:weightSum")
				|| key.equals("android:gravity") || key.startsWith("android:padding")) {
			return true;
		}
		if (key.equals("android:scaleType")) {
			return true;
		}
		return false;
	}

	// ------------------------------------------------------------------ parsers

	private static String trim(String s) {
		return s == null ? "" : s.trim();
	}

	/** "Horizontal" / "?android:progressBarStyleHorizontal" / "1" → the style constant. */
	private static String styleValue(String v, String fallback) {
		String s = trim(v).toLowerCase();
		if (s.length() == 0) return STYLE_CIRCLE;
		if (s.indexOf("horizontal") >= 0) return STYLE_HORIZONTAL;
		if (s.indexOf("circle") >= 0) return STYLE_CIRCLE;
		if (s.equals("1") || s.equals("true")) return STYLE_HORIZONTAL;
		if (s.equals("0") || s.equals("false")) return STYLE_CIRCLE;
		return fallback == null ? STYLE_CIRCLE : fallback;
	}

	/** "true"/"false"/"1"/"0" → "true"/"false" (the field is a String). */
	private static String boolText(String v, String fallback) {
		String s = trim(v).toLowerCase();
		if (s.equals("true") || s.equals("1") || s.equals("yes")) return "true";
		if (s.equals("false") || s.equals("0") || s.equals("no") || s.length() == 0) return "false";
		return fallback == null ? "false" : fallback;
	}

	/** "true"/"1" → 1, "false"/"0" → 0, anything else keeps the old value. */
	private static int boolFlag(String v, int fallback) {
		String s = trim(v).toLowerCase();
		if (s.equals("true") || s.equals("1") || s.equals("yes")) return 1;
		if (s.equals("false") || s.equals("0") || s.equals("no")) return 0;
		return fallback;
	}

	private static int intOf(String v, int fallback) {
		String s = trim(v);
		if (s.length() == 0) return fallback;
		try {
			return Integer.parseInt(s);
		} catch (Exception e) {
			return fallback;
		}
	}

	private static float floatOf(String v, float fallback) {
		String s = stripUnit(trim(v));
		if (s.length() == 0) return fallback;
		try {
			return Float.parseFloat(s);
		} catch (Exception e) {
			return fallback;
		}
	}

	/** "8dp" / "8" / "8px" → 8 */
	private static int dimenInt(String v, int fallback) {
		String s = stripUnit(trim(v));
		if (s.length() == 0) return fallback;
		try {
			return Math.round(Float.parseFloat(s));
		} catch (Exception e) {
			return fallback;
		}
	}

	private static String stripUnit(String s) {
		if (s == null) return "";
		String t = s.toLowerCase();
		if (t.endsWith("dip")) return t.substring(0, t.length() - 3).trim();
		if (t.endsWith("dp") || t.endsWith("sp") || t.endsWith("px")) {
			return t.substring(0, t.length() - 2).trim();
		}
		return t;
	}

	/** "#AARRGGBB" / "#RRGGBB" / "0xFF112233" / "16711680" → int */
	private static int colorValue(String v, int fallback) {
		String s = trim(v);
		if (s.length() == 0) return fallback;
		try {
			if (s.startsWith("#")) {
				long c = Long.parseLong(s.substring(1), 16);
				if (s.length() == 7) c |= 0xFF000000L;    // #RRGGBB → opaque
				return (int) c;
			}
			if (s.startsWith("0x") || s.startsWith("0X")) {
				return (int) Long.parseLong(s.substring(2), 16);
			}
			return (int) Long.parseLong(s);
		} catch (Exception e) {
			return fallback;
		}
	}

	/** "center|bottom" / "17" → LayoutBean gravity int. */
	private static int gravityValue(String v, int fallback) {
		String s = trim(v).toLowerCase();
		if (s.length() == 0) return fallback;
		try {
			return Integer.parseInt(s);
		} catch (Exception ignored) {
		}
		int g = LayoutBean.GRAVITY_NONE;
		if (s.indexOf("center") >= 0 && s.indexOf('|') < 0) {
			return LayoutBean.GRAVITY_CENTER;
		}
		if (s.indexOf("center_horizontal") >= 0) g |= LayoutBean.GRAVITY_CENTER_HORIZONTAL;
		if (s.indexOf("center_vertical") >= 0) g |= LayoutBean.GRAVITY_CENTER_VERTICAL;
		if (s.indexOf("left") >= 0 || s.indexOf("start") >= 0) g |= LayoutBean.GRAVITY_LEFT;
		if (s.indexOf("right") >= 0 || s.indexOf("end") >= 0) g |= LayoutBean.GRAVITY_RIGHT;
		if (s.indexOf("top") >= 0) g |= LayoutBean.GRAVITY_TOP;
		if (s.indexOf("bottom") >= 0) g |= LayoutBean.GRAVITY_BOTTOM;
		return g;
	}

	private static String gravityName(int g) {
		if (g == LayoutBean.GRAVITY_NONE) return "none";
		if (g == LayoutBean.GRAVITY_CENTER) return "center";
		StringBuilder sb = new StringBuilder();
		if ((g & LayoutBean.GRAVITY_LEFT) == LayoutBean.GRAVITY_LEFT) sb.append("left");
		if ((g & LayoutBean.GRAVITY_RIGHT) == LayoutBean.GRAVITY_RIGHT) {
			if (sb.length() > 0) sb.append('|');
			sb.append("right");
		}
		if ((g & LayoutBean.GRAVITY_CENTER_HORIZONTAL) == LayoutBean.GRAVITY_CENTER_HORIZONTAL) {
			if (sb.length() > 0) sb.append('|');
			sb.append("center_horizontal");
		}
		if ((g & LayoutBean.GRAVITY_TOP) == LayoutBean.GRAVITY_TOP) {
			if (sb.length() > 0) sb.append('|');
			sb.append("top");
		}
		if ((g & LayoutBean.GRAVITY_BOTTOM) == LayoutBean.GRAVITY_BOTTOM) {
			if (sb.length() > 0) sb.append('|');
			sb.append("bottom");
		}
		if ((g & LayoutBean.GRAVITY_CENTER_VERTICAL) == LayoutBean.GRAVITY_CENTER_VERTICAL) {
			if (sb.length() > 0) sb.append('|');
			sb.append("center_vertical");
		}
		return sb.length() == 0 ? String.valueOf(g) : sb.toString();
	}
}
