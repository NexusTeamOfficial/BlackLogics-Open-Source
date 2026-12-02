package com.nexusteam.internal;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TableRow;

/**
 * Adds a view to any container without the classic
 * "LinearLayout$LayoutParams cannot be cast to TableRow$LayoutParams" crash.
 *
 * <p>TableRow (and TableLayout) only accept their own LayoutParams, every other container is
 * happy with the default ones.</p>
 */
public final class SafeAdd {

	private SafeAdd() {
	}

	public static void add(ViewGroup parent, View child) {
		if (parent == null || child == null) return;
		try {
			if (parent instanceof TableRow) {
				parent.addView(child, new TableRow.LayoutParams(-1, -2));
			} else if (child.getLayoutParams() instanceof TableRow.LayoutParams) {
				// moving a view out of a TableRow: give it plain params again
				parent.addView(child);
				child.setLayoutParams(new ViewGroup.LayoutParams(-1, -2));
			} else {
				parent.addView(child);
			}
			com.nexusteam.internal.TableRowFix.apply(parent);
		} catch (Throwable t) {
			try {
				parent.addView(child);
			} catch (Throwable ignore) {
			}
		}
	}

	public static void add(ViewGroup parent, View child, int index) {
		if (parent == null || child == null) return;
		try {
			if (parent instanceof TableRow) {
				parent.addView(child, index, new TableRow.LayoutParams(-1, -2));
			} else {
				parent.addView(child, index);
			}
			com.nexusteam.internal.TableRowFix.apply(parent);
		} catch (Throwable t) {
			add(parent, child);
		}
	}
}
