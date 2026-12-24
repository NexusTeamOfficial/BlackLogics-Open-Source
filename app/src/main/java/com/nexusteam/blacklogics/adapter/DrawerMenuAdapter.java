package com.nexusteam.blacklogics.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nexusteam.blacklogics.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Drawer menu list.
 *
 * <p>Replaces the nine hand-written MaterialCardViews that used to sit inside a ScrollView in
 * {@code drawer_main.xml}. Rows and section headings share one adapter; every entry keeps the id
 * it had as a view id before, so click handling stays a plain {@code switch} on a string.</p>
 */
public class DrawerMenuAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_ROW = 0;
    private static final int TYPE_SECTION = 1;

    /** Called with the {@code id} of the tapped row. */
    public interface OnItemClick {
        void onItemClick(String id);
    }

    private final List<DrawerMenuItem> items = new ArrayList<DrawerMenuItem>();
    private OnItemClick listener;
    private String selectedId;

    public DrawerMenuAdapter(List<DrawerMenuItem> items, OnItemClick listener) {
        if (items != null) this.items.addAll(items);
        this.listener = listener;
    }

    public void setOnItemClick(OnItemClick listener) {
        this.listener = listener;
    }

    public void setSelectedId(String id) {
        this.selectedId = id;
        notifyDataSetChanged();
    }

    public String getSelectedId() {
        return this.selectedId;
    }

    @Override
    public int getItemViewType(int position) {
        return this.items.get(position).isSection() ? TYPE_SECTION : TYPE_ROW;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_SECTION) {
            return new SectionHolder(inflater.inflate(R.layout.drawer_section_m3, parent, false));
        }
        return new RowHolder(inflater.inflate(R.layout.drawer_row_m3, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        DrawerMenuItem item = this.items.get(position);
        if (holder instanceof SectionHolder) {
            ((SectionHolder) holder).title.setText(item.sectionRes);
            return;
        }
        final RowHolder row = (RowHolder) holder;
        row.icon.setImageResource(item.iconRes);
        row.label.setText(item.labelRes);

        // background ko chhedte nahi — selectableItemBackground ka ripple bana rehta hai.
        // Selection sirf icon ke rang se dikhta hai.
        boolean active = item.id != null && item.id.equals(this.selectedId);
        int tint = com.google.android.material.color.MaterialColors.getColor(row.icon,
                active ? com.google.android.material.R.attr.colorPrimary
                        : com.google.android.material.R.attr.colorOnSurfaceVariant);
        androidx.core.widget.ImageViewCompat.setImageTintList(row.icon,
                android.content.res.ColorStateList.valueOf(tint));

        final String id = item.id;
        row.root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (listener != null) listener.onItemClick(id);
            }
        });
    }

    @Override
    public int getItemCount() {
        return this.items.size();
    }

    static class RowHolder extends RecyclerView.ViewHolder {

        final View root;
        final ImageView icon;
        final TextView label;

        RowHolder(View view) {
            super(view);
            this.root = view.findViewById(R.id.row);
            this.icon = (ImageView) view.findViewById(R.id.icon);
            this.label = (TextView) view.findViewById(R.id.label);
        }
    }

    static class SectionHolder extends RecyclerView.ViewHolder {

        final TextView title;

        SectionHolder(View view) {
            super(view);
            this.title = (TextView) view.findViewById(R.id.section_title);
        }
    }
}
