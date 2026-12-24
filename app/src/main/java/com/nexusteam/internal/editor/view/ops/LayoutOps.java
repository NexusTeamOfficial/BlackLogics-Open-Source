package com.nexusteam.internal.editor.view.ops;

import com.nexusteam.internal.ViewBeanXmlRegistry;
import com.nexusteam.internal.beans.ViewBean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure-Java edits of the flat {@code ArrayList<ViewBean>} that describes one layout.
 *
 * <p>Every method works on a <b>deep copy</b> and returns a {@link Result} (or null when the edit
 * is not possible / changes nothing); the caller's list is never touched. That is what makes one
 * undo step trivial: the host stores {@code before} and {@code after} as a snapshot history entry
 * (see {@code HistoryViewBean.ACTION_TYPE_SNAPSHOT}) and the canvas is rebuilt from the list.</p>
 *
 * <p>Model (same as the canvas): a bean's {@code parent} is the parent's id or {@code "root"},
 * {@code index} is its position among siblings. Every method normalises indexes first, so a
 * stale {@code -1} (append) or a gap never leaks into the result.</p>
 *
 * <p>Java 7 only, no Android classes: unit-tested without an emulator.</p>
 */
public final class LayoutOps {

	public static final String ROOT = "root";

	public static final int WRAP_LINEAR_V = 0;
	public static final int WRAP_LINEAR_H = 1;
	public static final int WRAP_FRAME = 2;
	public static final int WRAP_CONSTRAINT = 3;

	/** ViewBean type ids of the wrapper layouts. */
	private static final int TYPE_LINEAR = 0;
	private static final int TYPE_FRAME = 50;
	private static final int TYPE_CONSTRAINT = 43;

	/** Prefix for new ids of a type ({@code "linear"}, {@code "button"} ...). */
	public interface IdNamer {
		String prefix(int type);
	}

	/** Extra "id already used" check (blocks, events, other layouts). May be null. */
	public interface IdUsed {
		boolean isUsed(String id);
	}

	/** Which child types a parent type accepts (ChipGroup takes chips only ...). */
	public interface ChildRule {
		boolean allowedChild(int parentType, int childType);
	}

	/**
	 * Writes one XML attribute on a bean. The editor passes {@code ViewAttrs.set} (it also refreshes the
	 * inject string); null falls back to the bean's attrs map.
	 */
	public interface AttrWriter {
		void set(ViewBean bean, String key, String value);
	}

	/** New layout + what to select + a short human readable label for the history list. */
	public static final class Result {
		public final ArrayList<ViewBean> beans;
		public final String selectId;
		public final String label;

		Result(ArrayList<ViewBean> beans, String selectId, String label) {
			this.beans = beans;
			this.selectId = selectId;
			this.label = label;
		}
	}

	private LayoutOps() {
	}

	// ------------------------------------------------------------------ queries

	public static ViewBean find(List<ViewBean> list, String id) {
		if (list == null || id == null) return null;
		for (int i = 0; i < list.size(); i++) {
			ViewBean b = list.get(i);
			if (b != null && id.equals(b.id)) return b;
		}
		return null;
	}

	/** Children of {@code parentId} in display order. */
	public static ArrayList<ViewBean> childrenOf(List<ViewBean> list, String parentId) {
		ArrayList<ViewBean> out = new ArrayList<ViewBean>();
		if (list == null || parentId == null) return out;
		for (int i = 0; i < list.size(); i++) {
			ViewBean b = list.get(i);
			if (b != null && parentId.equals(b.parent)) out.add(b);
		}
		sortByIndex(out);
		return out;
	}

	/** The widget and everything below it, parents before children. */
	public static ArrayList<ViewBean> subtree(List<ViewBean> list, String rootId) {
		ArrayList<ViewBean> out = new ArrayList<ViewBean>();
		ViewBean root = find(list, rootId);
		if (root == null) return out;
		collect(list, root, out, 0);
		return out;
	}

	private static void collect(List<ViewBean> list, ViewBean node, ArrayList<ViewBean> out, int depth) {
		out.add(node);
		if (depth > 64) return; // cyclic data must not hang the editor
		ArrayList<ViewBean> kids = childrenOf(list, node.id);
		for (int i = 0; i < kids.size(); i++) {
			if (!out.contains(kids.get(i))) collect(list, kids.get(i), out, depth + 1);
		}
	}

	public static boolean isContainer(ViewBean bean) {
		return bean != null && ViewBeanXmlRegistry.isContainer(bean.type);
	}

	/** True when the widget is a layout whose children are laid out by a free position (relative / constraint). */
	public static boolean isPositional(int type) {
		return ViewBeanXmlRegistry.containerKind(type) == ViewBeanXmlRegistry.C_POSITIONAL;
	}

	// ------------------------------------------------------------------ copies

	public static ArrayList<ViewBean> deepCopy(List<ViewBean> src) {
		ArrayList<ViewBean> out = new ArrayList<ViewBean>();
		if (src == null) return out;
		for (int i = 0; i < src.size(); i++) {
			if (src.get(i) != null) out.add(src.get(i).clone());
		}
		return out;
	}

	/** Gives every sibling group the indexes 0..n-1 and clears the transient pre* fields. */
	public static void normalize(ArrayList<ViewBean> list) {
		Map<String, ArrayList<ViewBean>> groups = new LinkedHashMap<String, ArrayList<ViewBean>>();
		for (int i = 0; i < list.size(); i++) {
			ViewBean b = list.get(i);
			if (b == null || b.parent == null) continue;
			ArrayList<ViewBean> g = groups.get(b.parent);
			if (g == null) {
				g = new ArrayList<ViewBean>();
				groups.put(b.parent, g);
			}
			g.add(b);
		}
		for (ArrayList<ViewBean> g : groups.values()) {
			sortByIndex(g);
			for (int i = 0; i < g.size(); i++) {
				ViewBean b = g.get(i);
				b.index = i;
				b.preIndex = -1;
				b.preParent = "";
				b.preParentType = -1;
				b.preId = "";
			}
		}
	}

	private static void sortByIndex(ArrayList<ViewBean> group) {
		Collections.sort(group, new Comparator<ViewBean>() {
			@Override
			public int compare(ViewBean a, ViewBean b) {
				int x = a.index < 0 ? Integer.MAX_VALUE : a.index;
				int y = b.index < 0 ? Integer.MAX_VALUE : b.index;
				return x < y ? -1 : (x == y ? 0 : 1);
			}
		});
	}

	// ------------------------------------------------------------------ ids

	/** {@code prefix + n}, n one above the highest used suffix and never an id that exists or is used. */
	public static String newId(List<ViewBean> list, String prefix, IdUsed used, Map<String, Boolean> taken) {
		if (prefix == null || prefix.length() == 0) prefix = "view";
		int max = 0;
		for (int i = 0; i < list.size(); i++) {
			ViewBean b = list.get(i);
			if (b == null || b.id == null || !b.id.startsWith(prefix)) continue;
			String rest = b.id.substring(prefix.length());
			if (rest.length() > 0 && rest.length() < 9 && isDigits(rest)) {
				max = Math.max(max, Integer.parseInt(rest));
			}
		}
		int n = max + 1;
		for (int guard = 0; guard < 10000; guard++, n++) {
			String candidate = prefix + n;
			if (find(list, candidate) != null) continue;
			if (taken != null && taken.containsKey(candidate)) continue;
			if (used != null && used.isUsed(candidate)) continue;
			if (taken != null) taken.put(candidate, Boolean.TRUE);
			return candidate;
		}
		return prefix + System.currentTimeMillis();
	}

	private static boolean isDigits(String s) {
		for (int i = 0; i < s.length(); i++) {
			if (s.charAt(i) < '0' || s.charAt(i) > '9') return false;
		}
		return true;
	}

	private static String prefixOf(IdNamer namer, int type) {
		String p = namer == null ? null : namer.prefix(type);
		return (p == null || p.length() == 0) ? "view" : p;
	}

	// ------------------------------------------------------------------ copy / duplicate / paste

	/** Deep copy of the widget and its subtree for the clipboard (parents first). */
	public static ArrayList<ViewBean> copyOf(List<ViewBean> list, String id) {
		return deepCopy(subtree(list, id));
	}

	/** Clones {@code source} (root first) with fresh ids; the cloned root gets parent/index of the caller. */
	private static ArrayList<ViewBean> cloneWithNewIds(List<ViewBean> list, List<ViewBean> source,
			IdNamer namer, IdUsed used) {
		Map<String, String> remap = new HashMap<String, String>();
		Map<String, Boolean> taken = new HashMap<String, Boolean>();
		ArrayList<ViewBean> out = new ArrayList<ViewBean>();
		for (int i = 0; i < source.size(); i++) {
			ViewBean src = source.get(i);
			ViewBean c = src.clone();
			String fresh = newId(list, prefixOf(namer, src.type), used, taken);
			remap.put(src.id, fresh);
			if (src.name == null || src.name.equals(src.id)) c.name = fresh;
			c.id = fresh;
			out.add(c);
		}
		// children point at the new id of their (cloned) parent
		for (int i = 1; i < out.size(); i++) {
			ViewBean c = out.get(i);
			String newParent = remap.get(c.parent);
			if (newParent != null) c.parent = newParent;
		}
		return out;
	}

	private static void clearTransient(ViewBean b) {
		b.preIndex = -1;
		b.preParent = "";
		b.preParentType = -1;
		b.preId = "";
	}

	/** Duplicate right after the original (same parent). */
	public static Result duplicate(List<ViewBean> list, String id, IdNamer namer, IdUsed used) {
		ArrayList<ViewBean> work = deepCopy(list);
		normalize(work);
		ViewBean target = find(work, id);
		if (target == null || isFab(target) || target.parent == null) return null;
		ArrayList<ViewBean> clones = cloneWithNewIds(work, subtree(work, id), namer, used);
		ViewBean root = clones.get(0);
		root.parent = target.parent;
		root.parentType = target.parentType;
		root.index = target.index + 1;     // between the original and its next sibling
		shiftSiblings(work, target.parent, root.index);
		work.addAll(clones);
		normalize(work);
		return new Result(work, root.id, label(root, " duplicated"));
	}

	/**
	 * Paste the clipboard. Inside {@code targetId} when that widget is a layout that accepts the
	 * pasted widget (appended at the end), otherwise right after it. Null when nothing fits.
	 */
	public static Result paste(List<ViewBean> list, List<ViewBean> clip, String targetId,
			IdNamer namer, IdUsed used, ChildRule rule) {
		if (clip == null || clip.isEmpty()) return null;
		ArrayList<ViewBean> work = deepCopy(list);
		normalize(work);
		ViewBean target = find(work, targetId);
		if (target == null) return null;
		ArrayList<ViewBean> clones = cloneWithNewIds(work, clip, namer, used);
		ViewBean root = clones.get(0);
		boolean inside = pastesInside(target, root.type, rule);
		if (inside) {
			root.parent = target.id;
			root.parentType = target.type;
			root.index = Integer.MAX_VALUE; // end; normalize() turns it into the last slot
		} else {
			if (target.parent == null || isFab(target)) return null;
			if (rule != null && !rule.allowedChild(target.parentType, root.type)) return null;
			root.parent = target.parent;
			root.parentType = target.parentType;
			root.index = target.index + 1;
			shiftSiblings(work, target.parent, root.index);
		}
		clearTransient(root);
		work.addAll(clones);
		normalize(work);
		return new Result(work, root.id, label(root, " pasted"));
	}

	/** True when {@link #paste} would put the widget inside {@code target} (used for the menu label). */
	public static boolean pastesInside(ViewBean target, int clipRootType, ChildRule rule) {
		if (target == null || !isContainer(target)) return false;
		if (isPositional(target.type)) return false; // free-position parents need rules we do not write
		return rule == null || rule.allowedChild(target.type, clipRootType);
	}

	private static void shiftSiblings(ArrayList<ViewBean> list, String parent, int fromIndex) {
		for (int i = 0; i < list.size(); i++) {
			ViewBean b = list.get(i);
			if (b != null && parent.equals(b.parent) && b.index >= fromIndex) b.index++;
		}
	}

	// ------------------------------------------------------------------ z-order

	/** Last child = drawn on top. Null when the widget is already last. */
	public static Result bringToFront(List<ViewBean> list, String id) {
		return reorder(list, id, true);
	}

	/** First child = drawn at the bottom. Null when the widget is already first. */
	public static Result sendToBack(List<ViewBean> list, String id) {
		return reorder(list, id, false);
	}

	public static boolean canBringToFront(List<ViewBean> list, String id) {
		return canReorder(list, id, true);
	}

	public static boolean canSendToBack(List<ViewBean> list, String id) {
		return canReorder(list, id, false);
	}

	private static boolean canReorder(List<ViewBean> list, String id, boolean toFront) {
		ArrayList<ViewBean> work = deepCopy(list);
		normalize(work);
		ViewBean b = find(work, id);
		if (b == null || isFab(b) || b.parent == null) return false;
		int count = childrenOf(work, b.parent).size();
		return toFront ? b.index < count - 1 : b.index > 0;
	}

	private static Result reorder(List<ViewBean> list, String id, boolean toFront) {
		if (!canReorder(list, id, toFront)) return null;
		ArrayList<ViewBean> work = deepCopy(list);
		normalize(work);
		ViewBean b = find(work, id);
		b.index = toFront ? Integer.MAX_VALUE : -2; // -2 sorts before 0 below
		ArrayList<ViewBean> sibs = childrenOf(work, b.parent);
		sibs.remove(b);
		if (toFront) sibs.add(b); else sibs.add(0, b);
		for (int i = 0; i < sibs.size(); i++) sibs.get(i).index = i;
		return new Result(work, id, label(b, toFront ? " brought to front" : " sent to back"));
	}

	// ------------------------------------------------------------------ wrap

	public static int wrapperType(int kind) {
		switch (kind) {
			case WRAP_FRAME: return TYPE_FRAME;
			case WRAP_CONSTRAINT: return TYPE_CONSTRAINT;
			default: return TYPE_LINEAR;
		}
	}

	public static String wrapperName(int kind) {
		switch (kind) {
			case WRAP_FRAME: return "FrameLayout";
			case WRAP_CONSTRAINT: return "ConstraintLayout";
			case WRAP_LINEAR_H: return "LinearLayout (H)";
			default: return "LinearLayout (V)";
		}
	}

	/**
	 * Why the widget cannot be wrapped, or null when it can. A short reason for the UI.
	 * Free-position parents (relative / constraint) are refused on purpose: the child's
	 * alignParent* / constraint attributes belong to its slot and would not survive the move.
	 */
	public static String wrapBlockedReason(List<ViewBean> list, String id, int kind, ChildRule rule) {
		ViewBean b = find(list, id);
		if (b == null) return "Widget not found";
		if (isFab(b)) return "FAB cannot be wrapped";
		if (b.parent == null) return "Widget not found";
		if (!ROOT.equals(b.parent)) {
			ViewBean parent = find(list, b.parent);
			if (parent != null && isPositional(parent.type)) {
				return "Parent is a relative / constraint layout";
			}
		}
		if (rule != null && !rule.allowedChild(b.parentType, wrapperType(kind))) {
			return "Parent does not accept this layout";
		}
		return null;
	}

	/**
	 * Wraps the widget in a new layout that takes over its slot (size, margins, weight, gravity), so
	 * the screen looks the same; the widget keeps its own size and moves inside. Selection goes to
	 * the new layout, never to the old parent.
	 */
	public static Result wrap(List<ViewBean> list, String id, int kind, IdNamer namer, IdUsed used,
			ChildRule rule, AttrWriter attrs) {
		if (wrapBlockedReason(list, id, kind, rule) != null) return null;
		ArrayList<ViewBean> work = deepCopy(list);
		normalize(work);
		ViewBean child = find(work, id);
		int type = wrapperType(kind);

		String wrapperId = newId(work, prefixOf(namer, type), used, null);
		ViewBean w = new ViewBean(wrapperId, type);
		w.parent = child.parent;
		w.parentType = child.parentType;
		w.index = child.index;
		if (type == TYPE_LINEAR) {
			w.layout.orientation = kind == WRAP_LINEAR_H ? 0 : 1;
		}
		// the wrapper takes the child's place in the parent
		w.layout.width = child.layout.width;
		w.layout.height = child.layout.height;
		w.layout.marginLeft = child.layout.marginLeft;
		w.layout.marginTop = child.layout.marginTop;
		w.layout.marginRight = child.layout.marginRight;
		w.layout.marginBottom = child.layout.marginBottom;
		w.layout.weight = child.layout.weight;
		w.layout.layoutGravity = child.layout.layoutGravity;

		// the child moves inside and drops what now belongs to the wrapper
		child.layout.marginLeft = 0;
		child.layout.marginTop = 0;
		child.layout.marginRight = 0;
		child.layout.marginBottom = 0;
		child.layout.weight = 0;
		child.layout.layoutGravity = 0;
		// match_parent inside a wrap_content wrapper would collapse to nothing
		if (w.layout.width == -2 && child.layout.width == -1) child.layout.width = -2;
		if (w.layout.height == -2 && child.layout.height == -1) child.layout.height = -2;

		child.parent = wrapperId;
		child.parentType = type;
		child.index = 0;
		if (type == TYPE_CONSTRAINT) {
			// without a constraint the child would sit at 0,0 only by accident of the preview
			writeAttr(attrs, child, "app:layout_constraintLeft_toLeftOf", "parent");
			writeAttr(attrs, child, "app:layout_constraintTop_toTopOf", "parent");
		}
		clearTransient(child);
		clearTransient(w);
		work.add(w);
		normalize(work);
		return new Result(work, wrapperId, "Wrapped in " + wrapperName(kind));
	}

	// ------------------------------------------------------------------ attribute driven position

	/**
	 * Gives the widget the position attributes its PARENT understands, so it lands in a sensible,
	 * non-overlapping place without any dragging — and from then on the canvas positions it from
	 * those attributes alone (see {@code ViewLayoutHelper}).
	 *
	 * <p>Only the missing side is filled: attributes the user already set are never removed, so a
	 * half-configured constraint stays exactly as the user left it.</p>
	 *
	 * <p>Constraint / MotionLayout: {@code Start_toStartOf=parent} plus {@code Top_toTopOf=parent},
	 * or {@code Top_toBottomOf=<previous sibling>} when the widget has an earlier brother.</p>
	 * <p>RelativeLayout: {@code alignParentStart} plus {@code alignParentTop}, or
	 * {@code layout_below=<previous sibling>}.</p>
	 * <p>FrameLayout / Card: {@code layout_gravity="top|start"} (+ 8dp margin when it has none).</p>
	 * <p>LinearLayout: {@code layout_gravity} on the cross axis ({@code start} in a vertical parent,
	 * {@code top} in a horizontal one).</p>
	 */
	public static Result autoPosition(List<ViewBean> list, String id, AttrWriter writer) {
		if (list == null || id == null) return null;
		ViewBean found = find(list, id);
		if (found == null || isFab(found) || found.parent == null) return null;

		ArrayList<ViewBean> work = deepCopy(list);
		normalize(work);
		ViewBean bean = find(work, id);
		if (bean == null) return null;

		ViewBean parent = find(work, bean.parent);
		int ptype = parent != null ? parent.type : 0;      // "root" is the LinearLayout of the layout

		ArrayList<ViewBean> sibs = childrenOf(work, bean.parent);
		int at = sibs.indexOf(bean);
		ViewBean prev = at > 0 ? sibs.get(at - 1) : null;
		String prevId = prev != null && prev.id != null ? prev.id : null;

		int kind = parentKind(ptype);
		if (!autoPositionAttrs(bean, ptype, prevId, writer)) return null;
		clearTransient(bean);
		normalize(work);
		return new Result(work, bean.id, "Auto position (" + kindName(kind) + ")");
	}

	/**
	 * The attribute part of {@link #autoPosition}, without needing the whole bean list — the canvas
	 * uses it on drop, where only the parent type and the previous sibling id are known.
	 *
	 * @return true when at least one attribute (or margin) was written
	 */
	public static boolean autoPositionAttrs(ViewBean bean, int parentType, String prevId,
			AttrWriter writer) {
		if (bean == null) return false;
		int kind = parentKind(parentType);
		int wrote = 0;
		if (kind == PK_CONSTRAINT) {
			if (!hasAny(bean, CON_H)) {
				writeAttr(writer, bean, "app:layout_constraintStart_toStartOf", "parent");
				wrote++;
			}
			if (!hasAny(bean, CON_V)) {
				if (prevId != null) {
					writeAttr(writer, bean, "app:layout_constraintTop_toBottomOf", prevId);
				} else {
					writeAttr(writer, bean, "app:layout_constraintTop_toTopOf", "parent");
				}
				wrote++;
			}
			if (bean.layout != null && bean.layout.marginTop == 0) bean.layout.marginTop = 8;
			if (bean.layout != null && bean.layout.marginLeft == 0) bean.layout.marginLeft = 8;
		} else if (kind == PK_RELATIVE) {
			if (!hasAny(bean, REL_H)) {
				writeAttr(writer, bean, "android:layout_alignParentStart", "true");
				wrote++;
			}
			if (!hasAny(bean, REL_V)) {
				if (prevId != null) {
					writeAttr(writer, bean, "android:layout_below", "@id/" + prevId);
				} else {
					writeAttr(writer, bean, "android:layout_alignParentTop", "true");
				}
				wrote++;
			}
		} else if (kind == PK_LINEAR) {
			if (!hasAny(bean, LINEAR_G)) {
				writeAttr(writer, bean, "android:layout_gravity", "start");
				wrote++;
			}
		} else {
			if (!hasAny(bean, LINEAR_G)) {
				writeAttr(writer, bean, "android:layout_gravity", "top|start");
				wrote++;
			}
			if (bean.layout != null && bean.layout.marginTop == 0
					&& bean.layout.marginLeft == 0 && bean.layout.marginRight == 0
					&& bean.layout.marginBottom == 0) {
				bean.layout.marginTop = 8;
				bean.layout.marginLeft = 8;
			}
		}
		return wrote > 0;
	}

	private static final int PK_LINEAR = 1, PK_FRAME = 2, PK_RELATIVE = 3, PK_CONSTRAINT = 4;

	private static int parentKind(int parentType) {
		switch (parentType) {
			case 1:                                    // RelativeLayout
				return PK_RELATIVE;
			case 43:                                   // ConstraintLayout
			case 56:                                   // MotionLayout (a ConstraintLayout)
				return PK_CONSTRAINT;
			case 0:                                    // LinearLayout
			case 2:                                    // HorizontalScrollView
			case 12:                                   // ScrollView
			case 202:                                  // MaterialButtonToggleGroup
			case 231:                                  // LinearLayoutCompat
				return PK_LINEAR;
			default:
				return PK_FRAME;
		}
	}

	private static String kindName(int kind) {
		if (kind == PK_CONSTRAINT) return "Constraint";
		if (kind == PK_RELATIVE) return "Relative";
		if (kind == PK_LINEAR) return "Linear";
		return "Frame";
	}

	private static final String[] CON_H = new String[]{
			"app:layout_constraintStart_toStartOf", "app:layout_constraintStart_toEndOf",
			"app:layout_constraintLeft_toLeftOf", "app:layout_constraintLeft_toRightOf",
			"app:layout_constraintEnd_toEndOf", "app:layout_constraintEnd_toStartOf",
			"app:layout_constraintRight_toRightOf", "app:layout_constraintRight_toLeftOf"
	};

	private static final String[] CON_V = new String[]{
			"app:layout_constraintTop_toTopOf", "app:layout_constraintTop_toBottomOf",
			"app:layout_constraintBottom_toBottomOf", "app:layout_constraintBottom_toTopOf"
	};

	private static final String[] REL_H = new String[]{
			"android:layout_alignParentStart", "android:layout_alignParentLeft",
			"android:layout_alignParentEnd", "android:layout_alignParentRight",
			"android:layout_centerHorizontal", "android:layout_centerInParent",
			"android:layout_toStartOf", "android:layout_toLeftOf",
			"android:layout_toEndOf", "android:layout_toRightOf",
			"android:layout_alignStart", "android:layout_alignLeft",
			"android:layout_alignEnd", "android:layout_alignRight"
	};

	private static final String[] REL_V = new String[]{
			"android:layout_alignParentTop", "android:layout_alignParentBottom",
			"android:layout_centerVertical", "android:layout_centerInParent",
			"android:layout_above", "android:layout_below",
			"android:layout_alignTop", "android:layout_alignBottom",
			"android:layout_alignBaseline"
	};

	private static final String[] LINEAR_G = new String[]{
			"android:layout_gravity", "layout_gravity"
	};

	/** true when the bean already has one of these attributes with a value. */
	private static boolean hasAny(ViewBean bean, String[] keys) {
		if (bean == null || keys == null) return false;
		for (int i = 0; i < keys.length; i++) {
			String v = attrOf(bean, keys[i]);
			if (v.length() > 0) return true;
		}
		return false;
	}

	private static String attrOf(ViewBean bean, String key) {
		if (bean == null || key == null) return "";
		if (bean.attrs != null) {
			String v = bean.attrs.get(key);
			if (v != null && v.trim().length() > 0) return v.trim();
		}
		if (bean.attr != null) {
			try {
				String v = bean.attr.get(key);
				if (v != null && v.trim().length() > 0) return v.trim();
			} catch (Throwable ignored) {}
		}
		return "";
	}

	// ------------------------------------------------------------------ helpers

	private static void writeAttr(AttrWriter writer, ViewBean bean, String key, String value) {
		if (writer != null) {
			writer.set(bean, key, value);
		} else if (bean.attrs != null) {
			bean.attrs.put(key, value);
		}
	}

	private static boolean isFab(ViewBean b) {
		return b.id != null && b.id.length() > 0 && b.id.charAt(0) == '_';
	}

	private static String label(ViewBean b, String suffix) {
		return (b.id == null ? "widget" : b.id) + suffix;
	}
}
