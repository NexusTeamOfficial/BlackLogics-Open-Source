package com.nexusteam.internal;

import android.content.Context;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.nexusteam.internal.beans.ViewBean;
import com.nexusteam.blacklogics.R;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Single property row → opens Material BottomSheet for
 * RelativeLayout / ConstraintLayout positioning attributes.
 *
 * - Multiple rules supported (no override)
 * - Boolean attributes use MaterialSwitch (false keeps the row)
 * - ID attributes open sibling picker
 * - Long-press to delete
 * - Notifies ha via gi so ViewEditor refreshes layout
 *
 * Java 7 compatible.
 */
public class PropertyPositionItem extends LinearLayout implements View.OnClickListener {

    private TextView tvTitle;
    private TextView tvSubtitle;
    private ImageView imgIcon;

    private ViewBean bean;
    private List<ViewBean> allBeans = new ArrayList<ViewBean>();
    private boolean isConstraint;
    private gi listener;

    private static final String[] RELATIVE_ATTRS = {
            "android:layout_centerInParent",
            "android:layout_centerHorizontal",
            "android:layout_centerVertical",
            "android:layout_alignParentTop",
            "android:layout_alignParentBottom",
            "android:layout_alignParentStart",
            "android:layout_alignParentEnd",
            "android:layout_alignParentLeft",
            "android:layout_alignParentRight",
            "android:layout_above",
            "android:layout_below",
            "android:layout_toStartOf",
            "android:layout_toEndOf",
            "android:layout_toLeftOf",
            "android:layout_toRightOf",
            "android:layout_alignTop",
            "android:layout_alignBottom",
            "android:layout_alignStart",
            "android:layout_alignEnd",
            "android:layout_alignLeft",
            "android:layout_alignRight",
            "android:layout_alignBaseline"
    };

    private static final String[] CONSTRAINT_ATTRS = {
            "app:layout_constraintTop_toTopOf",
            "app:layout_constraintTop_toBottomOf",
            "app:layout_constraintBottom_toTopOf",
            "app:layout_constraintBottom_toBottomOf",
            "app:layout_constraintStart_toStartOf",
            "app:layout_constraintStart_toEndOf",
            "app:layout_constraintEnd_toStartOf",
            "app:layout_constraintEnd_toEndOf",
            "app:layout_constraintLeft_toLeftOf",
            "app:layout_constraintLeft_toRightOf",
            "app:layout_constraintRight_toLeftOf",
            "app:layout_constraintRight_toRightOf",
            "app:layout_constraintBaseline_toBaselineOf",
            "app:layout_constraintHorizontal_bias",
            "app:layout_constraintVertical_bias"
    };

    private static final String[] ID_ATTRS = {
            "android:layout_above", "android:layout_below",
            "android:layout_toStartOf", "android:layout_toEndOf",
            "android:layout_toLeftOf", "android:layout_toRightOf",
            "android:layout_alignTop", "android:layout_alignBottom",
            "android:layout_alignStart", "android:layout_alignEnd",
            "android:layout_alignLeft", "android:layout_alignRight",
            "android:layout_alignBaseline",
            "app:layout_constraintTop_toTopOf", "app:layout_constraintTop_toBottomOf",
            "app:layout_constraintBottom_toTopOf", "app:layout_constraintBottom_toBottomOf",
            "app:layout_constraintStart_toStartOf", "app:layout_constraintStart_toEndOf",
            "app:layout_constraintEnd_toStartOf", "app:layout_constraintEnd_toEndOf",
            "app:layout_constraintLeft_toLeftOf", "app:layout_constraintLeft_toRightOf",
            "app:layout_constraintRight_toLeftOf", "app:layout_constraintRight_toRightOf",
            "app:layout_constraintBaseline_toBaselineOf"
    };

    public PropertyPositionItem(Context context) {
        super(context);
        init(context);
    }

    private void init(Context context) {
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        int pad = dp(12);
        setPadding(pad, dp(10), pad, dp(10));
        setClickable(true);
        setOnClickListener(this);

        imgIcon = new ImageView(context);
        try {
            imgIcon.setImageResource(R.drawable.ic_property_parent_attr);
        } catch (Exception e) {
            try {
                imgIcon.setImageResource(R.drawable.grid_3_48);
            } catch (Exception ignored) {}
        }
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(24), dp(24));
        ip.rightMargin = dp(12);
        addView(imgIcon, ip);

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        tvTitle = new TextView(context);
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tvTitle.setTextColor(MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorOnSurface));
        texts.addView(tvTitle);

        tvSubtitle = new TextView(context);
        tvSubtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvSubtitle.setTextColor(MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorOnSurfaceVariant));
        texts.addView(tvSubtitle);

        addView(texts);
    }

    public void bind(ViewBean bean, List<ViewBean> allBeans, boolean isConstraint) {
        this.bean = bean;
        this.allBeans = allBeans != null ? allBeans : new ArrayList<ViewBean>();
        this.isConstraint = isConstraint;
        tvTitle.setText(isConstraint ? "Constraints" : "Parent attributes");
        updateSubtitle();
    }

    private void updateSubtitle() {
        int count = getCurrentRules().size();
        tvSubtitle.setText(count == 0 ? "None set" : (count + " rule" + (count > 1 ? "s" : "") + " set"));
    }

    public void setOnPropertyValueChangeListener(gi listener) {
        this.listener = listener;
    }

    @Override
    public void onClick(View v) {
        if (bean == null) return;
        showBottomSheet();
    }

    // -------------------------------------------------------------------------
    // BottomSheet
    // -------------------------------------------------------------------------

    private void showBottomSheet() {
        final BottomSheetDialog sheet = new BottomSheetDialog(getContext());
        LinearLayout root = new LinearLayout(getContext());
        root.setOrientation(VERTICAL);
        int pad = dp(16);
        root.setPadding(pad, pad, pad, pad);

        TextView header = new TextView(getContext());
        header.setText(isConstraint ? "Constraints" : "Parent attributes");
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        header.setTextColor(MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorOnSurface));
        root.addView(header);

        TextView sub = new TextView(getContext());
        sub.setText("Widget: " + (bean != null ? bean.id : "?"));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        sub.setTextColor(MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorOnSurfaceVariant));
        sub.setPadding(0, 0, 0, dp(12));
        root.addView(sub);

        final RecyclerView rv = new RecyclerView(getContext());
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        rv.setNestedScrollingEnabled(false);
        final RulesAdapter adapter = new RulesAdapter();
        rv.setAdapter(adapter);
        root.addView(rv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        MaterialButton addBtn = new MaterialButton(getContext(), null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle);
        addBtn.setText("Add attribute");
        addBtn.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddAttributeDialog(adapter);
            }
        });
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bp.topMargin = dp(12);
        root.addView(addBtn, bp);

        sheet.setContentView(root);
        sheet.show();
    }

    private void showAddAttributeDialog(final RulesAdapter adapter) {
        final String[] source = isConstraint ? CONSTRAINT_ATTRS : RELATIVE_ATTRS;
        Map<String, String> current = getCurrentRules();
        final List<String> available = new ArrayList<String>();
        for (int i = 0; i < source.length; i++) {
            if (!current.containsKey(source[i])) {
                available.add(source[i]);
            }
        }
        if (available.isEmpty()) {
            try {
                ke.a(getContext(), "All attributes already added", 0).show();
            } catch (Throwable ignored) {}
            return;
        }

        new MaterialAlertDialogBuilder(getContext())
                .setTitle("Choose attribute")
                .setAdapter(new ArrayAdapter<String>(getContext(),
                                android.R.layout.simple_list_item_1, available),
                        new android.content.DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(android.content.DialogInterface dialog, int which) {
                                String attr = available.get(which);
                                if (isIdAttr(attr)) {
                                    showIdPicker(attr, adapter);
                                } else if (attr.contains("bias")) {
                                    putRule(attr, "0.5");
                                    adapter.refresh();
                                    notifyChanged();
                                } else {
                                    putRule(attr, "true");
                                    adapter.refresh();
                                    notifyChanged();
                                }
                            }
                        })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showIdPicker(final String attr, final RulesAdapter adapter) {
        final List<String> ids = new ArrayList<String>();
        ids.add("parent");
        for (int i = 0; i < allBeans.size(); i++) {
            ViewBean b = allBeans.get(i);
            if (b != null && b.id != null
                    && !b.id.equals(bean.id)
                    && !"_fab".equals(b.id)) {
                ids.add(b.id);
            }
        }

        new MaterialAlertDialogBuilder(getContext())
                .setTitle("Choose target")
                .setAdapter(new ArrayAdapter<String>(getContext(),
                                android.R.layout.simple_list_item_1, ids),
                        new android.content.DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(android.content.DialogInterface dialog, int which) {
                                putRule(attr, ids.get(which));
                                adapter.refresh();
                                notifyChanged();
                            }
                        })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // -------------------------------------------------------------------------
    // Storage – multiple rules safe
    // -------------------------------------------------------------------------

    private Map<String, String> getCurrentRules() {
        if (bean == null) return new LinkedHashMap<String, String>();

        try {
            ViewAttrs.hydrate(bean);
        } catch (Throwable ignored) {}

        Map<String, String> map = new LinkedHashMap<String, String>();
        String[] source = isConstraint ? CONSTRAINT_ATTRS : RELATIVE_ATTRS;

        for (int i = 0; i < source.length; i++) {
            String key = source[i];
            String v = null;
            try {
                v = ViewAttrs.get(bean, key);
            } catch (Throwable ignored) {}
            if (v != null) {
                v = v.trim();
                // keep both true and false so switch stays visible
                if (v.length() > 0) {
                    map.put(key, v);
                }
            }
        }
        return map;
    }

    private void putRule(String attr, String value) {
        if (bean == null || attr == null) return;

        try {
            ViewAttrs.hydrate(bean);
        } catch (Throwable ignored) {}

        String finalValue;
        if (value == null || value.trim().length() == 0) {
            finalValue = "";
        } else if ("parent".equalsIgnoreCase(value.trim())) {
            finalValue = "parent";
        } else if (isIdAttr(attr)) {
            String id = value.trim();
            if (!id.startsWith("@id/") && !id.startsWith("@+id/")) {
                id = "@id/" + id;
            }
            finalValue = id;
        } else {
            finalValue = value.trim();
        }

        try {
            ViewAttrs.set(bean, attr, finalValue);
            ViewAttrs.persist(bean);
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    private void removeRule(String attr) {
        if (bean == null || attr == null) return;
        try {
            ViewAttrs.hydrate(bean);
            ViewAttrs.set(bean, attr, "");
            ViewAttrs.persist(bean);
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    private boolean isIdAttr(String attr) {
        for (int i = 0; i < ID_ATTRS.length; i++) {
            if (ID_ATTRS[i].equals(attr)) return true;
        }
        return false;
    }

    private boolean isBooleanAttr(String attr) {
        return !isIdAttr(attr) && attr != null && !attr.contains("bias");
    }

    private void notifyChanged() {
        updateSubtitle();
        if (bean == null) return;

        try {
            ViewAttrs.persist(bean);
        } catch (Throwable ignored) {}

        // Tell ha → ViewEditor → ViewPane to re-apply layout
        if (listener != null) {
            listener.a("property_position", bean);
        }
    }

    // -------------------------------------------------------------------------
    // RecyclerView Adapter
    // -------------------------------------------------------------------------

    private class RulesAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        private static final int TYPE_BOOL = 0;
        private static final int TYPE_ID = 1;

        private List<Map.Entry<String, String>> items = new ArrayList<Map.Entry<String, String>>();

        RulesAdapter() {
            refresh();
        }

        void refresh() {
            items.clear();
            items.addAll(getCurrentRules().entrySet());
            notifyDataSetChanged();
        }

        @Override
        public int getItemViewType(int position) {
            String key = items.get(position).getKey();
            return isBooleanAttr(key) ? TYPE_BOOL : TYPE_ID;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            Context ctx = parent.getContext();
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            int p = dp(12);
            row.setPadding(p, p, p, p);
            row.setLayoutParams(new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView name = new TextView(ctx);
            name.setId(android.R.id.text1);
            name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            name.setLayoutParams(new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
            row.addView(name);

            if (viewType == TYPE_BOOL) {
                MaterialSwitch sw = new MaterialSwitch(ctx);
                sw.setId(android.R.id.toggle);
                row.addView(sw);
                return new BoolHolder(row);
            } else {
                TextView val = new TextView(ctx);
                val.setId(android.R.id.text2);
                val.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                val.setTextColor(MaterialColors.getColor(row,
                        com.google.android.material.R.attr.colorPrimary));
                row.addView(val);
                return new IdHolder(row);
            }
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            final Map.Entry<String, String> e = items.get(position);
            String shortName = e.getKey();
            if (shortName.contains(":")) {
                shortName = shortName.substring(shortName.indexOf(':') + 1);
            }

            if (holder instanceof BoolHolder) {
                BoolHolder h = (BoolHolder) holder;
                h.name.setText(shortName);
                final String attr = e.getKey();
                boolean checked = "true".equalsIgnoreCase(e.getValue());

                h.sw.setOnCheckedChangeListener(null);
                h.sw.setChecked(checked);
                h.sw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                        // keep the row even when false
                        putRule(attr, isChecked ? "true" : "false");
                        notifyChanged();
                    }
                });

                h.itemView.setOnLongClickListener(new OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View v) {
                        confirmDelete(attr);
                        return true;
                    }
                });

            } else if (holder instanceof IdHolder) {
                IdHolder h = (IdHolder) holder;
                h.name.setText(shortName);
                String display = e.getValue();
                if (display != null && (display.startsWith("@id/") || display.startsWith("@+id/"))) {
                    display = display.substring(display.indexOf('/') + 1);
                }
                h.value.setText(display != null ? display : "");

                h.itemView.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showIdPicker(e.getKey(), RulesAdapter.this);
                    }
                });
                h.itemView.setOnLongClickListener(new OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View v) {
                        confirmDelete(e.getKey());
                        return true;
                    }
                });
            }
        }

        private void confirmDelete(final String attr) {
            new MaterialAlertDialogBuilder(getContext())
                    .setTitle("Remove attribute")
                    .setMessage("Remove " + attr + "?")
                    .setPositiveButton("Remove", new android.content.DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(android.content.DialogInterface dialog, int which) {
                            removeRule(attr);
                            refresh();
                            notifyChanged();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class BoolHolder extends RecyclerView.ViewHolder {
            TextView name;
            MaterialSwitch sw;
            BoolHolder(View itemView) {
                super(itemView);
                name = (TextView) itemView.findViewById(android.R.id.text1);
                sw = (MaterialSwitch) itemView.findViewById(android.R.id.toggle);
            }
        }

        class IdHolder extends RecyclerView.ViewHolder {
            TextView name, value;
            IdHolder(View itemView) {
                super(itemView);
                name = (TextView) itemView.findViewById(android.R.id.text1);
                value = (TextView) itemView.findViewById(android.R.id.text2);
            }
        }
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
