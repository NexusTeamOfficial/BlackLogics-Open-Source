package com.nexusteam.blacklogics.adapter;

import android.app.Activity;
import android.content.Context;

import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nexusteam.blacklogics.R;

import java.util.ArrayList;
import java.util.List;

/**
 * One call to put the whole drawer together.
 *
 * <pre>
 * DrawerMenuController.attach(this, drawerLayout, new DrawerMenuController.OnMenuClick() {
 *     &#64;Override
 *     public void onMenuClick(String id) {
 *         if (DrawerMenuController.ID_SETTING.equals(id)) { ... }
 *     }
 * });
 * </pre>
 *
 * <p>It finds {@code menu_list}, builds the item list, sets the adapter, closes the drawer on a
 * tap and keeps the active row highlighted.</p>
 */
public class DrawerMenuController {

    public static final String ID_ABOUT = "about";
    public static final String ID_CHANGELOG = "Changelog";
    public static final String ID_SETTING = "Setting";
    public static final String ID_PROGRAMS = "Programs";
    public static final String ID_DEVELOPER = "developer";
    public static final String ID_CREATE = "Create";
    public static final String ID_WEB_TO_APK = "webtoapktool";
    public static final String ID_JAVA_TO_SMALI = "cardview3";
    public static final String ID_DONATE = "donate";

    /** Called with one of the {@code ID_*} constants. */
    public interface OnMenuClick {
        void onMenuClick(String id);
    }

    private final Activity activity;
    private final DrawerLayout drawerLayout;
    private final DrawerMenuAdapter adapter;

    private DrawerMenuController(Activity activity, DrawerLayout drawerLayout,
                                 RecyclerView list, final OnMenuClick listener) {
        this.activity = activity;
        this.drawerLayout = drawerLayout;
        // adapter pehle banao, listener baad me — warna field khud ko assignment se pehle
        // refer karta hai aur click kabhi fire nahi hota
        this.adapter = new DrawerMenuAdapter(buildItems(), null);
        this.adapter.setOnItemClick(new DrawerMenuAdapter.OnItemClick() {
            @Override
            public void onItemClick(String id) {
                DrawerMenuController.this.adapter.setSelectedId(id);
                close();
                if (listener != null) listener.onMenuClick(id);
            }
        });

        list.setLayoutManager(new LinearLayoutManager(activity, LinearLayoutManager.VERTICAL, false));
        list.setHasFixedSize(false);
        list.setAdapter(this.adapter);
    }

    /** Builds the drawer for the given activity. Returns null when {@code menu_list} is missing. */
    public static DrawerMenuController attach(Activity activity, DrawerLayout drawerLayout,
                                              OnMenuClick listener) {
        if (activity == null) return null;
        RecyclerView list = (RecyclerView) activity.findViewById(R.id.menu_list);
        if (list == null) return null;
        return new DrawerMenuController(activity, drawerLayout, list, listener);
    }

    /** Marks a row active without firing the click callback. */
    public void setSelected(String id) {
        this.adapter.setSelectedId(id);
    }

    public String getSelected() {
        return this.adapter.getSelectedId();
    }

    public void close() {
        if (this.drawerLayout != null && this.drawerLayout.isDrawerOpen(
                androidx.core.view.GravityCompat.START)) {
            this.drawerLayout.closeDrawer(androidx.core.view.GravityCompat.START);
        }
    }

    public void open() {
        if (this.drawerLayout != null) {
            this.drawerLayout.openDrawer(androidx.core.view.GravityCompat.START);
        }
    }

    private List<DrawerMenuItem> buildItems() {
        List<DrawerMenuItem> items = new ArrayList<DrawerMenuItem>();

        items.add(DrawerMenuItem.section(R.string.drw_section_app));
        items.add(DrawerMenuItem.row(ID_ABOUT, R.string.about_team, R.drawable.jdjd));
        items.add(DrawerMenuItem.row(ID_CHANGELOG, R.string.changelog, R.drawable.rjrhjr));
        items.add(DrawerMenuItem.row(ID_SETTING, R.string.system_settings, R.drawable.developer_4));

        items.add(DrawerMenuItem.section(R.string.drw_section_tools));
        items.add(DrawerMenuItem.row(ID_PROGRAMS, R.string.program_information, R.drawable.jdjd));
        items.add(DrawerMenuItem.row(ID_DEVELOPER, R.string.developer_tools, R.drawable.developer_1));
        items.add(DrawerMenuItem.row(ID_CREATE, R.string.create_release_keystore, R.drawable.developer_5));
        items.add(DrawerMenuItem.row(ID_WEB_TO_APK, R.string.web_to_apk_beta, R.drawable.icon_android_round));
        items.add(DrawerMenuItem.row(ID_JAVA_TO_SMALI, R.string.java_to_smali_beta, R.drawable.ic_change));

        items.add(DrawerMenuItem.section(R.string.drw_section_support));
        items.add(DrawerMenuItem.row(ID_DONATE, R.string.donate, R.drawable.icon_android_round));

        return items;
    }
}
