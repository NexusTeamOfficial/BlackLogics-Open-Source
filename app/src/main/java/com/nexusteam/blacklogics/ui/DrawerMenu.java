package com.nexusteam.blacklogics.ui;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nexusteam.blacklogics.AppSettingsActivity;
import com.nexusteam.blacklogics.DonateActivity;
import com.nexusteam.blacklogics.JavaToSmaliActivity;
import com.nexusteam.blacklogics.NewKeyStoreActivity;
import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.WebToApkActivity;
import com.nexusteam.blacklogics.activities.AboutTeamActivity;

import java.util.ArrayList;
import java.util.List;

/** Navigation drawer rows, shared by MainActivity and MyProjectsActivity. */
public final class DrawerMenu {

    private DrawerMenu() {
    }

    public static void setup(Activity activity, DrawerLayout drawer, View navView, Class<?> programInfo) {
        List<Item> items = new ArrayList<Item>();
        items.add(new Item(R.drawable.jdjd, R.string.about_team, AboutTeamActivity.class, null));
        items.add(new Item(R.drawable.rjrhjr, R.string.changelog, AboutTeamActivity.class, "changelog"));
        items.add(new Item(R.drawable.developer_4, R.string.system_settings, null, null));
        items.add(new Item(R.drawable.jdjd, R.string.program_information, programInfo, null));
        items.add(new Item(R.drawable.developer_1, R.string.developer_tools, AppSettingsActivity.class, null));
        items.add(new Item(R.drawable.developer_5, R.string.create_release_keystore, NewKeyStoreActivity.class, null));
        items.add(new Item(R.drawable.icon_android_round, R.string.web_to_apk_beta, WebToApkActivity.class, null));
        items.add(new Item(R.drawable.ic_change, R.string.java_to_smali_beta, JavaToSmaliActivity.class, null));
        items.add(new Item(R.drawable.icon_android_round, R.string.donate, DonateActivity.class, null));

        RecyclerView list = (RecyclerView) navView.findViewById(R.id.drawer_list);
        list.setLayoutManager(new LinearLayoutManager(activity));
        list.setAdapter(new Adapter(activity, drawer, items));
    }

    private static final class Item {
        final int icon;
        final int title;
        final Class<?> target;
        final String select;

        Item(int icon, int title, Class<?> target, String select) {
            this.icon = icon;
            this.title = title;
            this.target = target;
            this.select = select;
        }
    }

    private static final class Holder extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView title;

        Holder(View view) {
            super(view);
            icon = (ImageView) view.findViewById(R.id.drawer_icon);
            title = (TextView) view.findViewById(R.id.drawer_title);
        }
    }

    private static final class Adapter extends RecyclerView.Adapter<Holder> {
        private final Activity activity;
        private final DrawerLayout drawer;
        private final List<Item> items;

        Adapter(Activity activity, DrawerLayout drawer, List<Item> items) {
            this.activity = activity;
            this.drawer = drawer;
            this.items = items;
        }

        @Override
        public Holder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new Holder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_drawer_row, parent, false));
        }

        @Override
        public void onBindViewHolder(Holder holder, int position) {
            final Item item = items.get(position);
            holder.icon.setImageResource(item.icon);
            holder.title.setText(item.title);
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (item.target == null) return;
                    Intent intent = new Intent(activity, item.target);
                    intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    if (item.select != null) intent.putExtra("select", item.select);
                    activity.startActivity(intent);
                    drawer.closeDrawer(GravityCompat.START);
                }
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }
    }
}
