package com.nexusteam.internal.editor.view;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.nexusteam.internal.beans.ViewBean;
import com.nexusteam.internal.hq;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Component tree (outline) — Sketchware-Pro style hierarchy panel.
 * Shows parent → children, click selects widget on canvas.
 *
 * Usage:
 *   ComponentTreePanel tree = findViewById(R.id.component_tree);
 *   tree.bind(viewEditor);
 *   tree.refresh(rootBeanList);   // after reload / drop / undo
 */
public class ComponentTreePanel extends ScrollView {

	public interface OnNodeClickListener {
		void onNodeClick(String viewId);
	}

	private final LinearLayout container;
	private OnNodeClickListener listener;
	private String selectedId = "";
	private final Map<String, View> rowById = new HashMap<String, View>();

	public ComponentTreePanel(Context context) {
		this(context, null);
	}

	public ComponentTreePanel(Context context, AttributeSet attrs) {
		super(context, attrs);
		setFillViewport(true);
		setVerticalScrollBarEnabled(true);
		container = new LinearLayout(context);
		container.setOrientation(LinearLayout.VERTICAL);
		container.setPadding(dp(4), dp(8), dp(4), dp(8));
		addView(container, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
	}

	public void setOnNodeClickListener(OnNodeClickListener l) {
		this.listener = l;
	}

	/** Rebuild tree from flat list of ViewBeans (has parent + index). */
	public void refresh(List<ViewBean> beans) {
		container.removeAllViews();
		rowById.clear();
		if (beans == null || beans.isEmpty()) {
			TextView empty = new TextView(getContext());
			empty.setText("No widgets");
			empty.setTextColor(MaterialYouColors.onSurfaceVariant(getContext()));
			empty.setTextSize(12f);
			empty.setPadding(dp(12), dp(16), dp(12), dp(16));
			container.addView(empty);
			return;
		}

		// Build parent → children map
		Map<String, List<ViewBean>> children = new HashMap<String, List<ViewBean>>();
		List<ViewBean> roots = new ArrayList<ViewBean>();
		for (ViewBean b : beans) {
			if (b == null || b.id == null) continue;
			String p = b.parent;
			if (p == null || p.length() == 0 || "root".equals(p) || "_root".equals(p)) {
				roots.add(b);
			} else {
				List<ViewBean> list = children.get(p);
				if (list == null) {
					list = new ArrayList<ViewBean>();
					children.put(p, list);
				}
				list.add(b);
			}
		}

		// Sort siblings by index
		sortByIndex(roots);
		for (List<ViewBean> list : children.values()) sortByIndex(list);

		for (ViewBean root : roots) {
			addNode(root, children, 0);
		}
		highlightSelected();
	}

	/** Select node by id (from canvas selection). */
	public void setSelectedId(String id) {
		selectedId = id != null ? id : "";
		highlightSelected();
	}

	private void addNode(ViewBean bean, Map<String, List<ViewBean>> children, int depth) {
		final String id = bean.id;
		LinearLayout row = new LinearLayout(getContext());
		row.setOrientation(LinearLayout.HORIZONTAL);
		row.setGravity(Gravity.CENTER_VERTICAL);
		row.setPadding(dp(8) + depth * dp(14), dp(8), dp(8), dp(8));
		row.setClickable(true);
		row.setFocusable(true);
		try {
			TypedValue out = new TypedValue();
			getContext().getTheme().resolveAttribute(android.R.attr.selectableItemBackground, out, true);
			if (out.resourceId != 0) row.setBackgroundResource(out.resourceId);
		} catch (Throwable ignore) {}

		// Expand indicator for containers
		List<ViewBean> kids = children.get(id);
		boolean hasKids = kids != null && !kids.isEmpty();
		TextView chevron = new TextView(getContext());
		chevron.setText(hasKids ? "▾" : "·");
		chevron.setTextSize(11f);
		chevron.setTextColor(MaterialYouColors.onSurfaceVariant(getContext()));
		chevron.setMinWidth(dp(16));
		row.addView(chevron);

		TextView label = new TextView(getContext());
		String typeName = shortType(bean);
		label.setText(typeName + "  " + id);
		label.setTextSize(12f);
		label.setTextColor(MaterialYouColors.onSurface(getContext()));
		label.setSingleLine(true);
		label.setLayoutParams(new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
		row.addView(label);

		row.setTag(id);
		row.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				selectedId = id;
				highlightSelected();
				if (listener != null) listener.onNodeClick(id);
			}
		});

		container.addView(row, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
		rowById.put(id, row);

		if (hasKids) {
			for (ViewBean child : kids) {
				addNode(child, children, depth + 1);
			}
		}
	}

	private void highlightSelected() {
		int selBg = MaterialYouColors.selectionFill(getContext());
		int transparent = 0x00000000;
		for (Map.Entry<String, View> e : rowById.entrySet()) {
			boolean sel = e.getKey().equals(selectedId);
			e.getValue().setBackgroundColor(sel ? selBg : transparent);
			if (e.getValue() instanceof LinearLayout) {
				LinearLayout row = (LinearLayout) e.getValue();
				for (int i = 0; i < row.getChildCount(); i++) {
					View c = row.getChildAt(i);
					if (c instanceof TextView) {
						((TextView) c).setTypeface(null, sel ? Typeface.BOLD : Typeface.NORMAL);
						((TextView) c).setTextColor(sel
								? MaterialYouColors.primary(getContext())
								: MaterialYouColors.onSurface(getContext()));
					}
				}
			}
		}
	}

	private static void sortByIndex(List<ViewBean> list) {
		if (list == null || list.size() < 2) return;
		// Simple insertion sort (Java 7 safe, no Comparator lambda needed)
		for (int i = 1; i < list.size(); i++) {
			ViewBean key = list.get(i);
			int j = i - 1;
			while (j >= 0 && list.get(j).index > key.index) {
				list.set(j + 1, list.get(j));
				j--;
			}
			list.set(j + 1, key);
		}
	}

	private static String shortType(ViewBean b) {
		if (b == null) return "?";
		// Prefer convert / class tag if present
		try {
			if (b.convert != null && b.convert.length() > 0) {
				String c = b.convert;
				int dot = c.lastIndexOf('.');
				return dot >= 0 ? c.substring(dot + 1) : c;
			}
		} catch (Throwable ignore) {}
		return "View";
	}

	private int dp(int v) {
		return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
				getResources().getDisplayMetrics());
	}
}
