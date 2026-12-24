package com.nexusteam.internal;

import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckedTextView;
import android.widget.CompoundButton;
import android.widget.ListView;
import android.widget.NumberPicker;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.SeekBar;

import com.nexusteam.internal.beans.ViewBean;

/**
 * Design-time values for EVERY widget.
 *
 * The property panel stores a widget's values on its ViewBean (progress, max, indeterminate,
 * progressStyle, checked, rating, numStars, slider range, hint, divider height ...). The canvas
 * only showed them for the few widgets whose preview class happened to carry the bean's exact
 * class name, because ViewPane checked class names as strings ("ProgressBar", "SeekBar") and cast
 * the result. A ProgressBar preview is a ProgressBarWidget, so that check either missed it or
 * threw a ClassCastException that silently killed the rest of the setup: progress / max /
 * progressStyle / indeterminate were never applied and the bar kept animating.
 *
 * This class applies those values by REAL type (instanceof) on the live view, for every widget,
 * and matches what the XML generator writes, so the canvas and the generated layout agree.
 *
 * The canvas preview is always STATIC: an indeterminate progress widget shows a fixed frame,
 * a Lottie animation is stopped. Nothing animates on the design surface.
 *
 * Java 7 only. Every block is guarded; a widget that does not support a value ignores it.
 */
public final class DesignTimeValues {

	private DesignTimeValues() {}

	public static void apply(View view, ViewBean bean) {
		if (view == null || bean == null) return;
		try { ViewAttrs.hydrate(bean); } catch (Throwable ignored) {}
		try { applySeekBar(view, bean); } catch (Throwable ignored) {}
		try { applyProgressBar(view, bean); } catch (Throwable ignored) {}
		try { applyMaterialProgress(view, bean); } catch (Throwable ignored) {}
		try { applyRatingBar(view, bean); } catch (Throwable ignored) {}
		try { applySlider(view, bean); } catch (Throwable ignored) {}
		try { applyCheckable(view, bean); } catch (Throwable ignored) {}
		try { applyHint(view, bean); } catch (Throwable ignored) {}
		try { applyNumberPicker(view, bean); } catch (Throwable ignored) {}
		try { applyList(view, bean); } catch (Throwable ignored) {}
		try { applyEnabled(view, bean); } catch (Throwable ignored) {}
		try { applyGenericFlags(view, bean); } catch (Throwable ignored) {}
		try { applyToolsAttrs(view, bean); } catch (Throwable ignored) {}
		try { stopAnimations(view, bean); } catch (Throwable ignored) {}
	}

	// ------------------------------------------------------------------ progress family

	/** SeekBar extends ProgressBar — checked first so a SeekBar never gets bar semantics. */
	private static void applySeekBar(View view, ViewBean bean) {
		if (!(view instanceof SeekBar)) return;
		SeekBar sb = (SeekBar) view;
		int max = bean.max > 0 ? bean.max : 100;
		sb.setMax(max);
		int progress = bean.progress;
		if (progress < 0) progress = 0;
		if (progress > max) progress = max;
		sb.setProgress(progress);
	}

	private static void applyProgressBar(View view, ViewBean bean) {
		if (!(view instanceof ProgressBar) || view instanceof SeekBar) return;
		if (view instanceof ProgressBarWidget) {
			ProgressBarWidget pbw = (ProgressBarWidget) view;
			pbw.setProgressBarStyle(bean.progressStyle);
			pbw.applyFromBean();
			return;
		}
		// plain ProgressBar / ContentLoadingProgressBar / AppCompatSeekBar-like previews
		ProgressBar pb = (ProgressBar) view;
		int max = bean.max > 0 ? bean.max : 100;
		boolean indeterminate = isTrue(bean.indeterminate)
				|| isTrue(ViewAttrs.get(bean, "android:indeterminate"));
		// never animate on the design canvas
		try { pb.setIndeterminate(false); } catch (Throwable ignored) {}
		pb.setMax(max);
		int progress = bean.progress;
		if (progress < 0) progress = 0;
		if (progress > max) progress = max;
		if (progress == 0 && indeterminate) {
			progress = Math.max(1, (int) (max * 0.35f));
		}
		pb.setProgress(progress);
	}

	private static void applyMaterialProgress(View view, ViewBean bean) {
		boolean circular = view instanceof com.google.android.material.progressindicator.CircularProgressIndicator;
		boolean linear = view instanceof com.google.android.material.progressindicator.LinearProgressIndicator;
		if (!circular && !linear) return;
		com.google.android.material.progressindicator.BaseProgressIndicator bpi =
				(com.google.android.material.progressindicator.BaseProgressIndicator) view;
		int max = bean.max > 0 ? bean.max : 100;
		boolean indeterminate = isTrue(bean.indeterminate);
		// setIndeterminate / setMax / setProgress live on ProgressBar; setProgressCompat is the
		// Material call that also handles the indicator's own drawing state.
		ProgressBar pb = (ProgressBar) view;
		try { pb.setIndeterminate(false); } catch (Throwable ignored) {}
		try { pb.setMax(max); } catch (Throwable ignored) {}
		int progress = bean.progress;
		if (progress < 0) progress = 0;
		if (progress > max) progress = max;
		if (progress == 0 && indeterminate) {
			progress = Math.max(1, (int) (max * 0.35f));
		}
		try {
			bpi.setProgressCompat(progress, false);
		} catch (Throwable t) {
			try { pb.setProgress(progress); } catch (Throwable ignored) {}
		}
	}

	// ------------------------------------------------------------------ rating

	private static void applyRatingBar(View view, ViewBean bean) {
		if (!(view instanceof RatingBar)) return;
		RatingBar rb = (RatingBar) view;
		int stars = bean.numStars > 0 ? bean.numStars : 5;
		// the "Max" row is used as the star count for a rating bar (values above 20 are not stars)
		if (bean.max > 0 && bean.max <= 20) {
			stars = bean.max;
		}
		rb.setNumStars(stars);
		float rating = bean.rating;
		if (rating < 0f) rating = 0f;
		if (rating > stars) rating = stars;
		rb.setRating(rating);
		String step = ViewAttrs.get(bean, "android:stepSize");
		if (step.length() > 0) {
			float s = floatOf(step, 0f);
			if (s > 0f) rb.setStepSize(s);
		}
		String isIndicator = ViewAttrs.get(bean, "android:isIndicator");
		if (isIndicator.length() > 0) rb.setIsIndicator(boolOf(isIndicator, false));
	}

	// ------------------------------------------------------------------ slider

	private static void applySlider(View view, ViewBean bean) {
		float from = bean.sliderValueFrom;
		float to = bean.sliderValueTo;
		if (to <= from) {
			to = from + 100.0f;
		}
		if (view instanceof com.google.android.material.slider.RangeSlider) {
			com.google.android.material.slider.RangeSlider rs =
					(com.google.android.material.slider.RangeSlider) view;
			rs.setValueFrom(from);
			rs.setValueTo(to);
			float span = to - from;
			java.util.List<Float> values = new java.util.ArrayList<Float>();
			values.add(Float.valueOf(from + span * 0.25f));
			values.add(Float.valueOf(from + span * 0.75f));
			rs.setValues(values);
			return;
		}
		if (view instanceof com.google.android.material.slider.Slider) {
			com.google.android.material.slider.Slider sl =
					(com.google.android.material.slider.Slider) view;
			sl.setValueFrom(from);
			sl.setValueTo(to);
			float val = bean.sliderValue;
			if (val < from) val = from;
			if (val > to) val = to;
			sl.setValue(val);
		}
	}

	// ------------------------------------------------------------------ checked state

	private static void applyCheckable(View view, ViewBean bean) {
		boolean checked = bean.checked == 1;
		if (view instanceof CompoundButton) {
			((CompoundButton) view).setChecked(checked);
			return;
		}
		if (view instanceof CheckedTextView) {
			((CheckedTextView) view).setChecked(checked);
		}
	}

	// ------------------------------------------------------------------ hint / text

	private static void applyHint(View view, ViewBean bean) {
		if (bean.text == null || bean.text.hint == null) return;
		String hint = bean.text.hint.trim();
		if (hint.length() == 0 || hint.startsWith("@")) return;
		if (view instanceof com.google.android.material.textfield.TextInputLayout) {
			((com.google.android.material.textfield.TextInputLayout) view).setHint(hint);
		}
	}

	// ------------------------------------------------------------------ number picker

	private static void applyNumberPicker(View view, ViewBean bean) {
		if (!(view instanceof NumberPicker)) return;
		String minAttr = ViewAttrs.get(bean, "android:minValue");
		String maxAttr = ViewAttrs.get(bean, "android:maxValue");
		// nothing set by the user: keep the preview's own default range
		if (minAttr.length() == 0 && maxAttr.length() == 0 && bean.progress <= 0) return;
		NumberPicker np = (NumberPicker) view;
		int min = intOf(minAttr, 0);
		int max = intOf(maxAttr, bean.max > 0 ? bean.max : 100);
		if (max <= min) max = min + 1;
		int value = intOf(ViewAttrs.get(bean, "android:value"), bean.progress);
		if (value < min) value = min;
		if (value > max) value = max;
		np.setMinValue(min);
		np.setMaxValue(max);
		np.setValue(value);
	}

	// ------------------------------------------------------------------ lists

	private static void applyList(View view, ViewBean bean) {
		if (!(view instanceof ListView)) return;
		// 1 is the ViewBean default ("not set") and the XML generator skips it too
		if (bean.dividerHeight <= 1) return;
		ListView lv = (ListView) view;
		lv.setDividerHeight((int) (bean.dividerHeight * kp.a(view.getContext(), 1.0f)));
	}

	// ------------------------------------------------------------------ misc

	private static void applyEnabled(View view, ViewBean bean) {
		view.setEnabled(bean.enabled != 0);
	}

	/**
	 * The plain View / ViewGroup flags the attribute chips expose (measureAllChildren,
	 * clipChildren, keepScreenOn, adjustViewBounds, tints ...). They used to be saved and then
	 * never applied, so a chip change was invisible on the canvas.
	 */
	private static void applyGenericFlags(View view, ViewBean bean) {
		if (view instanceof ViewGroup) {
			ViewGroup vg = (ViewGroup) view;
			// measureAllChildren is a FrameLayout method (not ViewGroup) — Card / NestedScroll /
			// ScrollView inherit it through FrameLayout, everything else simply ignores it.
			String m = ViewAttrs.get(bean, "android:measureAllChildren");
			if (m.length() > 0 && vg instanceof android.widget.FrameLayout) {
				((android.widget.FrameLayout) vg).setMeasureAllChildren(boolOf(m, false));
			}
			String cc = ViewAttrs.get(bean, "android:clipChildren");
			if (cc.length() > 0) vg.setClipChildren(boolOf(cc, true));
			String cp = ViewAttrs.get(bean, "android:clipToPadding");
			if (cp.length() > 0) vg.setClipToPadding(boolOf(cp, true));
		}
		if (view instanceof android.widget.LinearLayout) {
			String ba = ViewAttrs.get(bean, "android:baselineAligned");
			if (ba.length() > 0) {
				((android.widget.LinearLayout) view).setBaselineAligned(boolOf(ba, true));
			}
		}
		if (view instanceof android.widget.ScrollView) {
			String fv = ViewAttrs.get(bean, "android:fillViewport");
			if (fv.length() > 0) ((android.widget.ScrollView) view).setFillViewport(boolOf(fv, true));
		}
		if (view instanceof android.widget.ImageView) {
			String ab = ViewAttrs.get(bean, "android:adjustViewBounds");
			if (ab.length() > 0) {
				((android.widget.ImageView) view).setAdjustViewBounds(boolOf(ab, true));
			}
		}
		if (view instanceof android.widget.TextView) {
			android.widget.TextView tv = (android.widget.TextView) view;
			String ac = ViewAttrs.get(bean, "android:textAllCaps");
			if (ac.length() > 0) tv.setAllCaps(boolOf(ac, false));
			if (bean.text != null && bean.text.singleLine == 1) tv.setSingleLine(true);
		}
		if (view instanceof android.widget.Switch) {
			android.widget.Switch sw = (android.widget.Switch) view;
			String st = ViewAttrs.get(bean, "android:showText");
			if (st.length() > 0) sw.setShowText(boolOf(st, false));
			String split = ViewAttrs.get(bean, "android:splitTrack");
			if (split.length() > 0) sw.setSplitTrack(boolOf(split, true));
		}
		if (view instanceof NumberPicker) {
			String w = ViewAttrs.get(bean, "android:wrapSelectorWheel");
			if (w.length() > 0) ((NumberPicker) view).setWrapSelectorWheel(boolOf(w, true));
		}
		if (view instanceof android.widget.DatePicker) {
			String cv = ViewAttrs.get(bean, "android:calendarViewShown");
			if (cv.length() > 0) {
				((android.widget.DatePicker) view).setCalendarViewShown(boolOf(cv, true));
			}
		}
		String ks = ViewAttrs.get(bean, "android:keepScreenOn");
		if (ks.length() > 0) view.setKeepScreenOn(boolOf(ks, false));
		String ns = ViewAttrs.get(bean, "android:nestedScrollingEnabled");
		if (ns.length() > 0) view.setNestedScrollingEnabled(boolOf(ns, true));

		// ---- tints ----------------------------------------------------------
		if (view instanceof ProgressBar) {
			ProgressBar pb = (ProgressBar) view;
			android.content.res.ColorStateList pt = colorState(ViewAttrs.get(bean, "android:progressTint"));
			if (pt != null) pb.setProgressTintList(pt);
			android.content.res.ColorStateList it =
					colorState(ViewAttrs.get(bean, "android:indeterminateTint"));
			if (it != null) pb.setIndeterminateTintList(it);
		}
		if (view instanceof android.widget.AbsSeekBar) {
			android.content.res.ColorStateList tt = colorState(ViewAttrs.get(bean, "android:thumbTint"));
			if (tt != null) ((android.widget.AbsSeekBar) view).setThumbTintList(tt);
		}
	}

	/** Static by default (stop Lottie, keep a readable frame); plays when Canvas "Animate preview" is on. */
	/**
	 * tools:text / tools:src / tools:visibility: values that exist only for the preview (like Android
	 * Studio's tools namespace). A real android:text / image / visibility always wins; the saved XML
	 * keeps the tools attributes untouched.
	 */
	private static void applyToolsAttrs(View view, ViewBean bean) {
		if (view == null || bean == null || bean.attrs == null) return;
		try {
			String toolsText = bean.attrs.get("tools:text");
			if (toolsText != null && toolsText.trim().length() > 0 && view instanceof android.widget.TextView) {
				android.widget.TextView tv = (android.widget.TextView) view;
				String real = bean.attrs.get("android:text");
				boolean hasReal = (real != null && real.trim().length() > 0)
						|| (bean.text != null && bean.text.text != null && bean.text.text.length() > 0);
				if (!hasReal) {
					String v = toolsText.trim();
					if (v.startsWith("@string/")) {
						String r = ResourceResolver.resolveString(v);
						if (r != null) v = r;
					}
					tv.setText(v);
				}
			}
		} catch (Throwable ignored) {}
		try {
			String toolsSrc = bean.attrs.get("tools:src");
			if (toolsSrc != null && toolsSrc.trim().length() > 0 && view instanceof android.widget.ImageView) {
				String real = bean.attrs.get("android:src");
				String cur = bean.image == null || bean.image.resName == null ? "" : bean.image.resName;
				boolean hasReal = (real != null && real.trim().length() > 0)
						|| (cur.length() > 0 && !"default_image".equals(cur));
				if (!hasReal) {
					String name = toolsSrc.trim();
					int slash = name.lastIndexOf('/');
					if (slash >= 0) name = name.substring(slash + 1);
					android.graphics.drawable.Drawable d = ResourceResolver.resolveDrawableOrNull(view.getContext(), name);
					if (d != null) ((android.widget.ImageView) view).setImageDrawable(d);
				}
			}
		} catch (Throwable ignored) {}
		try {
			String toolsVis = bean.attrs.get("tools:visibility");
			if (toolsVis != null && "visible".equalsIgnoreCase(toolsVis.trim())) view.setVisibility(View.VISIBLE);
		} catch (Throwable ignored) {}
	}

	private static void stopAnimations(View view, ViewBean bean) {
		if (!(view instanceof com.airbnb.lottie.LottieAnimationView)) return;
		com.airbnb.lottie.LottieAnimationView la = (com.airbnb.lottie.LottieAnimationView) view;
		if (ResourceResolver.isAnimationEnabled()) {
			// "Animate preview" is on: really play it, with the loop / speed the XML asks for
			try {
				String loop = ViewAttrs.get(bean, "app:lottie_loop");
				la.setRepeatCount("true".equalsIgnoreCase(loop == null ? "" : loop.trim()) ? -1 : 0);
				float speed = floatOf(ViewAttrs.get(bean, "app:lottie_speed"), 1f);
				if (speed != 0f) la.setSpeed(speed);
				la.playAnimation();
				return;
			} catch (Throwable ignored) {}
		}
		try { la.cancelAnimation(); } catch (Throwable ignored) {}
		float progress = floatOf(ViewAttrs.get(bean, "app:lottie_progress"), -1f);
		if (progress < 0f || progress > 1f) progress = 0.35f;
		try { la.setProgress(progress); } catch (Throwable ignored) {}
	}

	// ------------------------------------------------------------------ helpers

	/** "#AARRGGBB" / "#RRGGBB" / "0xFF112233" → ColorStateList, or null when not a colour. */
	private static android.content.res.ColorStateList colorState(String v) {
		if (v == null) return null;
		String s = v.trim();
		if (s.length() == 0) return null;
		try {
			int c;
			if (s.startsWith("#")) {
				long raw = Long.parseLong(s.substring(1), 16);
				if (s.length() == 7) raw |= 0xFF000000L;
				c = (int) raw;
			} else if (s.startsWith("0x") || s.startsWith("0X")) {
				c = (int) Long.parseLong(s.substring(2), 16);
			} else {
				c = (int) Long.parseLong(s);
			}
			return android.content.res.ColorStateList.valueOf(c);
		} catch (Exception e) {
			return null;
		}
	}

	private static boolean isTrue(String v) {
		if (v == null) return false;
		String s = v.trim();
		return "true".equalsIgnoreCase(s) || "1".equals(s) || "yes".equalsIgnoreCase(s);
	}

	private static boolean boolOf(String v, boolean fallback) {
		if (v == null || v.trim().length() == 0) return fallback;
		String s = v.trim();
		if ("true".equalsIgnoreCase(s) || "1".equals(s) || "yes".equalsIgnoreCase(s)) return true;
		if ("false".equalsIgnoreCase(s) || "0".equals(s) || "no".equalsIgnoreCase(s)) return false;
		return fallback;
	}

	private static int intOf(String v, int fallback) {
		if (v == null) return fallback;
		String s = v.trim();
		if (s.length() == 0) return fallback;
		try {
			return Integer.parseInt(s);
		} catch (Exception e) {
			return fallback;
		}
	}

	private static float floatOf(String v, float fallback) {
		if (v == null) return fallback;
		String s = v.trim().toLowerCase();
		if (s.endsWith("dp") || s.endsWith("sp") || s.endsWith("px")) {
			s = s.substring(0, s.length() - 2).trim();
		}
		if (s.length() == 0) return fallback;
		try {
			return Float.parseFloat(s);
		} catch (Exception e) {
			return fallback;
		}
	}
}
