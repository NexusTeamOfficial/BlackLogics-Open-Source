package com.nexusteam.internal.editor.view.ops;

import android.content.Context;
import android.view.View;
import android.widget.Toast;

import com.nexusteam.internal.ViewBeanXmlRegistry;
import com.nexusteam.internal.beans.ViewBean;
import com.nexusteam.internal.editor.view.ViewEditor;
import com.nexusteam.internal.editor.view.chrome.ChromeGlyphView;
import com.nexusteam.internal.editor.view.chrome.ChromeStrings;

import java.util.ArrayList;

/**
 * Glue between the canvas (long-press, Wrap chip), the pure edits in {@link LayoutOps} and the
 * owner of the layout data ({@link Host}). Builds the action sheet, runs the chosen action and
 * hands every layout change to {@link Host#apply} — which records ONE undo step and keeps the
 * selection. Java 7 only.
 */
public final class WidgetActionController implements WidgetActions {

	/** Implemented by the screen that owns the layout (ViewBuilderFragmentActivity). */
	public interface Host {
		/** The live bean list of the open layout. The controller never modifies it. */
		ArrayList<ViewBean> beans();

		/** Installs an edited layout: snapshot history entry, canvas rebuild, selection. */
		void apply(LayoutOps.Result result, String selectIdBefore);

		/** Deletes the widget and its children through the normal (undoable) remove path. */
		void delete(ViewBean bean);

		/** Selects the widget and opens its property panel (ID row lives there). */
		void editId(ViewBean bean);

		LayoutOps.IdNamer namer();

		LayoutOps.IdUsed used();

		LayoutOps.ChildRule rule();

		LayoutOps.AttrWriter attrs();
	}

	private final Context context;
	private final ViewEditor editor;
	private final Host host;

	public WidgetActionController(Context context, ViewEditor editor, Host host) {
		this.context = context;
		this.editor = editor;
		this.host = host;
	}

	// ------------------------------------------------------------------ WidgetActions

	@Override
	public void onWidgetMenuRequested(final ViewBean bean) {
		if (bean == null || bean.id == null) return;
		final String id = bean.id;
		final ArrayList<ViewBean> list = host.beans();
		if (list == null) return;

		WidgetActionSheet sheet = new WidgetActionSheet(context, typeName(bean), id);

		sheet.add(new WidgetActionSheet.Item(ChromeGlyphView.GLYPH_DUPLICATE, ChromeStrings.actDuplicate(),
				true, null, false, new Runnable() {
					public void run() {
						duplicate(id);
					}
				}));
		sheet.add(new WidgetActionSheet.Item(ChromeGlyphView.GLYPH_COPY, ChromeStrings.actCopy(),
				true, null, false, new Runnable() {
					public void run() {
						copy(id);
					}
				}));
		sheet.add(new WidgetActionSheet.Item(ChromeGlyphView.GLYPH_CUT, ChromeStrings.actCut(),
				true, null, false, new Runnable() {
					public void run() {
						cut(id);
					}
				}));

		boolean clip = WidgetClipboard.hasContent();
		boolean inside = clip && LayoutOps.pastesInside(bean, WidgetClipboard.rootType(), host.rule());
		boolean canPaste = clip && LayoutOps.paste(list, WidgetClipboard.get(), id, host.namer(),
				host.used(), host.rule()) != null;
		sheet.add(new WidgetActionSheet.Item(ChromeGlyphView.GLYPH_PASTE,
				inside ? ChromeStrings.actPasteInside() : ChromeStrings.actPasteAfter(),
				canPaste, clip ? ChromeStrings.toastCannotPaste() : ChromeStrings.toastNothingToPaste(),
				false, new Runnable() {
					public void run() {
						paste(id);
					}
				}));

		String blocked = LayoutOps.wrapBlockedReason(list, id, LayoutOps.WRAP_LINEAR_V, host.rule());
		sheet.add(new WidgetActionSheet.Item(ChromeGlyphView.GLYPH_WRAP, ChromeStrings.actWrap(),
				blocked == null, blocked, false, new Runnable() {
					public void run() {
						showWrapPopup(id, editor.getSelectedView());
					}
				}));
		sheet.add(new WidgetActionSheet.Item(ChromeGlyphView.GLYPH_CONSTRAINT,
				ChromeStrings.actAutoPosition(), true, null, false, new Runnable() {
					public void run() {
						onAutoPositionRequested(LayoutOps.find(host.beans(), id));
					}
				}));
		sheet.add(new WidgetActionSheet.Item(ChromeGlyphView.GLYPH_FRONT, ChromeStrings.actFront(),
				LayoutOps.canBringToFront(list, id), null, false, new Runnable() {
					public void run() {
						apply(LayoutOps.bringToFront(host.beans(), id), id);
					}
				}));
		sheet.add(new WidgetActionSheet.Item(ChromeGlyphView.GLYPH_BACK, ChromeStrings.actBack(),
				LayoutOps.canSendToBack(list, id), null, false, new Runnable() {
					public void run() {
						apply(LayoutOps.sendToBack(host.beans(), id), id);
					}
				}));
		sheet.add(new WidgetActionSheet.Item(ChromeGlyphView.GLYPH_EDIT, ChromeStrings.actEditId(),
				true, null, false, new Runnable() {
					public void run() {
						ViewBean b = LayoutOps.find(host.beans(), id);
						if (b != null) host.editId(b);
					}
				}));
		sheet.add(new WidgetActionSheet.Item(ChromeGlyphView.GLYPH_DELETE, ChromeStrings.actDelete(),
				true, null, true, new Runnable() {
					public void run() {
						ViewBean b = LayoutOps.find(host.beans(), id);
						if (b != null) host.delete(b);
					}
				}));
		sheet.show();
	}

	@Override
	public boolean canWrap(ViewBean bean) {
		if (bean == null || bean.id == null) return false;
		ArrayList<ViewBean> list = host.beans();
		return list != null
				&& LayoutOps.wrapBlockedReason(list, bean.id, LayoutOps.WRAP_LINEAR_V, host.rule()) == null;
	}

	@Override
	public void onWrapChipClicked(ViewBean bean, View chip) {
		if (bean != null) showWrapPopup(bean.id, chip);
	}

	@Override
	public void onAutoPositionRequested(ViewBean bean) {
		if (bean == null || bean.id == null) return;
		ArrayList<ViewBean> list = host.beans();
		if (list == null) return;
		try {
			LayoutOps.Result result = LayoutOps.autoPosition(list, bean.id, host.attrs());
			if (result == null) {
				Toast.makeText(context, ChromeStrings.actAutoPositionNone(), Toast.LENGTH_SHORT).show();
				return;
			}
			host.apply(result, bean.id);
		} catch (Throwable t) {
			Toast.makeText(context, ChromeStrings.actAutoPositionNone(), Toast.LENGTH_SHORT).show();
		}
	}

	// ------------------------------------------------------------------ actions

	private void showWrapPopup(final String id, View anchor) {
		ArrayList<ViewBean> list = host.beans();
		if (list == null || anchor == null) return;
		int[] kinds = {LayoutOps.WRAP_LINEAR_V, LayoutOps.WRAP_LINEAR_H, LayoutOps.WRAP_FRAME,
				LayoutOps.WRAP_CONSTRAINT};
		String[] reasons = new String[kinds.length];
		boolean any = false;
		for (int i = 0; i < kinds.length; i++) {
			reasons[i] = LayoutOps.wrapBlockedReason(list, id, kinds[i], host.rule());
			any |= reasons[i] == null;
		}
		if (!any) {
			toast(ChromeStrings.toastCannotWrap());
			return;
		}
		WrapPopup.show(context, anchor, reasons, new WrapPopup.Listener() {
			@Override
			public void onKind(int kind) {
				apply(LayoutOps.wrap(host.beans(), id, kind, host.namer(), host.used(), host.rule(),
						host.attrs()), id);
			}
		});
	}

	private void duplicate(String id) {
		apply(LayoutOps.duplicate(host.beans(), id, host.namer(), host.used()), id);
	}

	private void copy(String id) {
		ArrayList<ViewBean> sub = LayoutOps.copyOf(host.beans(), id);
		if (sub.isEmpty()) return;
		WidgetClipboard.set(sub);
		toast(ChromeStrings.toastCopied());
	}

	private void cut(String id) {
		ViewBean bean = LayoutOps.find(host.beans(), id);
		if (bean == null) return;
		ArrayList<ViewBean> sub = LayoutOps.copyOf(host.beans(), id);
		WidgetClipboard.set(sub);
		host.delete(bean);          // normal remove path: one undo brings the widget back
	}

	private void paste(String id) {
		LayoutOps.Result r = LayoutOps.paste(host.beans(), WidgetClipboard.get(), id, host.namer(),
				host.used(), host.rule());
		if (r == null) {
			toast(WidgetClipboard.hasContent() ? ChromeStrings.toastCannotPaste()
					: ChromeStrings.toastNothingToPaste());
			return;
		}
		apply(r, id);
	}

	private void apply(LayoutOps.Result r, String selectBefore) {
		if (r == null) return;     // nothing changed (already in front, ...)
		host.apply(r, selectBefore);
	}

	private void toast(String text) {
		Toast.makeText(context, text, Toast.LENGTH_SHORT).show();
	}

	/** "Button (MaterialButton)" style title; falls back to the id prefix. */
	private static String typeName(ViewBean bean) {
		try {
			ViewBeanXmlRegistry.Spec spec = ViewBeanXmlRegistry.get(bean);
			if (spec != null && spec.tag != null && spec.tag.length() > 0) {
				String tag = spec.tag;
				int dot = tag.lastIndexOf('.');
				return dot >= 0 ? tag.substring(dot + 1) : tag;
			}
		} catch (Throwable ignored) {
		}
		return "Widget";
	}
}
