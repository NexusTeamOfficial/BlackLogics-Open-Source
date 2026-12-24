package com.nexusteam.internal.editor.view.ops;

import com.nexusteam.internal.beans.ViewBean;

import java.util.ArrayList;

/**
 * In-memory clipboard for Copy / Cut / Paste. Process-wide on purpose: copy in one layout, paste in
 * another. Holds deep copies, so later edits of the original never change what is pasted.
 * Java 7 only, no Android classes.
 */
public final class WidgetClipboard {

	private static ArrayList<ViewBean> content = null;

	private WidgetClipboard() {
	}

	public static synchronized void set(ArrayList<ViewBean> subtreeParentsFirst) {
		content = (subtreeParentsFirst == null || subtreeParentsFirst.isEmpty())
				? null : LayoutOps.deepCopy(subtreeParentsFirst);
	}

	public static synchronized boolean hasContent() {
		return content != null && !content.isEmpty();
	}

	/** A fresh copy each call, so a paste can rename ids freely. */
	public static synchronized ArrayList<ViewBean> get() {
		return content == null ? new ArrayList<ViewBean>() : LayoutOps.deepCopy(content);
	}

	/** Type of the widget on the clipboard, -1 when empty. */
	public static synchronized int rootType() {
		return hasContent() ? content.get(0).type : -1;
	}

	public static synchronized void clear() {
		content = null;
	}
}
