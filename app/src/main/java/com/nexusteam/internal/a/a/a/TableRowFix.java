package com.nexusteam.internal;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TableLayout;
import android.widget.TableRow;

/**
 * Normalises layout params inside every TableRow of a view tree.
 *
 * <p>A TableRow measures its children as TableRow.LayoutParams and throws
 * "LinearLayout$LayoutParams cannot be cast to TableRow$LayoutParams" otherwise — no matter
 * who added the child. Call this once after building a screen or a palette so a stray child
 * can never crash the measure pass.</p>
 */
public final class TableRowFix {

	private TableRowFix() {
	}

	public static void apply(View root) {
		apply(root, 0);
	}

	private static void apply(View root, int depth) {
		if (root == null || depth > 40) return;
		try {
			if (root instanceof TableRow) {
				TableRow row = (TableRow) root;
				for (int i = 0; i < row.getChildCount(); i++) {
					View child = row.getChildAt(i);
					if (child == null) continue;
					if (!(child.getLayoutParams() instanceof TableRow.LayoutParams)) {
						child.setLayoutParams(new TableRow.LayoutParams(-1, -2));
					}
				}
			}
			if (root instanceof TableLayout) {
				TableLayout table = (TableLayout) root;
				for (int i = 0; i < table.getChildCount(); i++) {
					View child = table.getChildAt(i);
					if (child instanceof TableRow) {
						apply(child, depth + 1);
					} else if (child != null) {
						child.setLayoutParams(new TableLayout.LayoutParams(-1, -2));
					}
				}
				return;
			}
			if (root instanceof ViewGroup) {
				ViewGroup group = (ViewGroup) root;
				for (int i = 0; i < group.getChildCount(); i++) {
					apply(group.getChildAt(i));
				}
			}
		} catch (Throwable ignore) {
		}
	}
}
