package com.nexusteam.blacklogics.design;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.nexusteam.blacklogics.R;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Icon picker for custom components.
 *
 * Every drawable in com.nexusteam.blacklogics.R.drawable is listed by reflection,
 * so any image bundled in the app can be picked. The chosen resource id is what
 * ComponentManager stores in component.json ("icon" is the res id as a string).
 *
 * AppCompat / Material internal assets are skipped — edit SKIP_PREFIX to change that.
 */
public class IconChooserDialog {

    public interface OnIconPicked {
        void onPicked(String name, int resId);
    }

    public static class IconEntry {
        public final String name;
        public final int resId;

        IconEntry(String name, int resId) {
            this.name = name;
            this.resId = resId;
        }
    }

    /** Library assets that are never a component icon. */
    private static final String[] SKIP_PREFIX = {
            "abc_", "mtrl_", "design_", "notification_", "common_google"
    };

    private IconChooserDialog() {
    }

    /** All pickable drawables, sorted by name. */
    public static List<IconEntry> loadIcons() {
        List<IconEntry> out = new ArrayList<IconEntry>();
        Field[] fields = R.drawable.class.getFields();
        for (int i = 0; i < fields.length; i++) {
            String name = fields[i].getName();
            if (name.startsWith("$")) continue;

            boolean skip = false;
            for (int p = 0; p < SKIP_PREFIX.length; p++) {
                if (name.startsWith(SKIP_PREFIX[p])) {
                    skip = true;
                    break;
                }
            }
            if (skip) continue;

            try {
                out.add(new IconEntry(name, fields[i].getInt(null)));
            } catch (Exception ignored) {
                // not an int constant — skip
            }
        }
        Collections.sort(out, new Comparator<IconEntry>() {
            @Override
            public int compare(IconEntry a, IconEntry b) {
                return a.name.compareTo(b.name);
            }
        });
        return out;
    }

    /**
     * Shows the picker.
     *
     * @param currentName currently selected drawable name, may be null
     * @param currentRes  currently selected drawable id, 0 for none
     */
    public static void show(Context ctx, String currentName, int currentRes,
                            final OnIconPicked callback) {
        View body = LayoutInflater.from(ctx).inflate(R.layout.cmp_icon_dialog_m3, null);

        final ImageView preview = (ImageView) body.findViewById(R.id.preview);
        final TextView previewName = (TextView) body.findViewById(R.id.preview_name);
        final TextInputEditText search = (TextInputEditText) body.findViewById(R.id.et_search);
        final RecyclerView list = (RecyclerView) body.findViewById(R.id.icon_list);
        final View emptyNote = body.findViewById(R.id.empty_note);

        final List<IconEntry> all = loadIcons();
        final List<IconEntry> shown = new ArrayList<IconEntry>(all);

        list.setLayoutManager(new GridLayoutManager(ctx, 4));
        list.setHasFixedSize(true);

        final GridAdapter adapter = new GridAdapter(shown);
        adapter.select(currentRes);
        list.setAdapter(adapter);

        setPreview(preview, previewName, currentRes, currentName);

        adapter.setOnPicked(new GridAdapter.OnPicked() {
            @Override
            public void onPicked(IconEntry entry) {
                setPreview(preview, previewName, entry.resId, entry.name);
            }
        });

        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String q = s == null ? "" : s.toString().trim().toLowerCase();
                shown.clear();
                for (int i = 0; i < all.size(); i++) {
                    IconEntry e = all.get(i);
                    if (q.length() == 0 || e.name.toLowerCase().contains(q)) shown.add(e);
                }
                adapter.notifyDataSetChanged();
                boolean empty = shown.isEmpty();
                emptyNote.setVisibility(empty ? View.VISIBLE : View.GONE);
                list.setVisibility(empty ? View.GONE : View.VISIBLE);
            }
        });

        final AlertDialog dialog = new MaterialAlertDialogBuilder(ctx)
                .setTitle(R.string.mcm_icon_title)
                .setView(body)
                .setNegativeButton(R.string.common_word_cancel, null)
                .setPositiveButton(R.string.common_word_select, null)
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                IconEntry picked = adapter.getSelected();
                if (picked == null) return;
                if (callback != null) callback.onPicked(picked.name, picked.resId);
                dialog.dismiss();
            }
        });
    }

    private static void setPreview(ImageView preview, TextView label, int resId, String name) {
        if (resId == 0) {
            preview.setImageResource(R.drawable.ic_cmp_icon);
            label.setText(R.string.mcm_icon_none);
            return;
        }
        try {
            preview.setImageResource(resId);
        } catch (Exception e) {
            preview.setImageResource(R.drawable.ic_cmp_icon);
        }
        label.setText(name == null ? "" : name);
    }

    // ------------------------------------------------------------------ grid

    static class GridAdapter extends RecyclerView.Adapter<GridAdapter.VH> {

        interface OnPicked {
            void onPicked(IconEntry entry);
        }

        private final List<IconEntry> items;
        private int selectedPos = -1;
        private OnPicked onPicked;

        GridAdapter(List<IconEntry> items) {
            this.items = items;
        }

        void setOnPicked(OnPicked l) {
            onPicked = l;
        }

        void select(int resId) {
            selectedPos = -1;
            if (resId == 0) return;
            for (int i = 0; i < items.size(); i++) {
                if (items.get(i).resId == resId) {
                    selectedPos = i;
                    return;
                }
            }
        }

        IconEntry getSelected() {
            if (selectedPos < 0 || selectedPos >= items.size()) return null;
            return items.get(selectedPos);
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.cmp_icon_cell_m3, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull final VH h, int position) {
            final IconEntry entry = items.get(position);

            try {
                h.icon.setImageResource(entry.resId);
            } catch (Exception e) {
                h.icon.setImageResource(R.drawable.ic_cmp_icon);
            }

            boolean isSelected = position == selectedPos;
            h.icon.setSelected(isSelected);
            h.cell.setSelected(isSelected);
            h.badge.setVisibility(isSelected ? View.VISIBLE : View.GONE);

            int tint = com.google.android.material.color.MaterialColors.getColor(
                    h.icon,
                    isSelected
                            ? com.google.android.material.R.attr.colorPrimary
                            : com.google.android.material.R.attr.colorOnSurfaceVariant);
            h.icon.setColorFilter(tint);

            h.cell.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int pos = h.getLayoutPosition();
                    if (pos == RecyclerView.NO_POSITION) return;
                    selectedPos = pos;
                    notifyDataSetChanged();
                    if (onPicked != null) onPicked.onPicked(items.get(pos));
                }
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class VH extends RecyclerView.ViewHolder {
            final View cell;
            final ImageView icon;
            final ImageView badge;

            VH(View v) {
                super(v);
                cell = v.findViewById(R.id.cell);
                icon = (ImageView) v.findViewById(R.id.cell_icon);
                badge = (ImageView) v.findViewById(R.id.cell_badge);
            }
        }
    }
}
