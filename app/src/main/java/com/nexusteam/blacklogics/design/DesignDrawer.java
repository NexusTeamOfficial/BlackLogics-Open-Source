package com.nexusteam.blacklogics.design;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.nexusteam.blacklogics.*;
import com.nexusteam.blacklogics.R;
import a.a.a.mB;
import a.a.a.wB;
import a.a.a.xB;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class DesignDrawer extends LinearLayout {

    public DesignDrawer(Context context) {
        super(context);
        init(context);
    }

    public DesignDrawer(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        init(context);
    }

    private void init(Context context) {
        wB.a(context, this, R.layout.design_drawer);
        ((TextView) findViewById(R.id.tv_title_configuration))
                .setText(xB.b().a(context, R.string.design_drawer_menu_title));

        List<Row> rows = new ArrayList<Row>();
        rows.add(new Row(R.string.drawer_section_content));
        rows.add(new Row(3, R.drawable.categorize_48, R.string.design_drawer_menu_title_library, R.string.design_drawer_menu_description_library));
        rows.add(new Row(4, R.drawable.multiple_devices_48, R.string.design_drawer_menu_title_view, R.string.design_drawer_menu_description_view));
        rows.add(new Row(5, R.drawable.ic_picture_48dp, R.string.design_drawer_menu_title_image, R.string.design_drawer_menu_description_image));
        rows.add(new Row(6, R.drawable.ic_sound_wave_48dp, R.string.design_drawer_menu_title_sound, R.string.design_drawer_menu_description_sound));
        rows.add(new Row(7, R.drawable.ic_font_48dp, R.string.design_drawer_menu_title_font, R.string.design_drawer_menu_description_font));
        rows.add(new Row(26, R.drawable.ic_string_manager, R.string.design_drawer_menu_string_manager, R.string.design_drawer_menu_string_manager_subtitle));
        rows.add(new Row(27, R.drawable.ic_rm_color, R.string.rm_title_color, R.string.design_drawer_menu_color_subtitle));
        rows.add(new Row(28, R.drawable.ic_rm_style, R.string.rm_title_style, R.string.design_drawer_menu_style_subtitle));
        rows.add(new Row(29, R.drawable.ic_rm_dimen, R.string.rm_title_dimen, R.string.design_drawer_menu_dimen_subtitle));
        rows.add(new Row(30, R.drawable.ic_rm_integer, R.string.rm_title_integer, R.string.design_drawer_menu_integer_subtitle));
        rows.add(new Row(31, R.drawable.ic_rm_bool, R.string.rm_title_bool, R.string.design_drawer_menu_bool_subtitle));
        rows.add(new Row(32, R.drawable.ic_rm_array, R.string.rm_title_array, R.string.design_drawer_menu_array_subtitle));
        rows.add(new Row(33, R.drawable.ic_rm_plurals, R.string.rm_title_plurals, R.string.design_drawer_menu_plurals_subtitle));
        rows.add(new Row(9, R.drawable.file_app_icon, R.string.text_title_menu_resource, R.string.text_subtitle_menu_resource));
        rows.add(new Row(10, R.drawable.file_48_blue, R.string.text_title_menu_assets, R.string.text_subtitle_menu_assets));
        rows.add(new Row(R.string.drawer_section_code));
        rows.add(new Row(8, R.drawable.java_96, R.string.text_title_menu_java, R.string.text_subtitle_menu_java));
        rows.add(new Row(13, R.drawable.icon8_code_am, R.string.design_drawer_menu_androidmanifest, R.string.design_drawer_menu_androidmanifest_subtitle));
        rows.add(new Row(11, R.drawable.plugin_purple_96, R.string.text_title_menu_permission, R.string.text_subtitle_menu_permission));
        rows.add(new Row(14, R.drawable.open_box_48, R.string.text_title_menu_local_library, R.string.text_subtitle_menu_local_library));
        rows.add(new Row(20, R.drawable.cpp, R.string.design_drawer_menu_nativelibs, R.string.design_drawer_menu_nativelibs_subtitle));
        rows.add(new Row(21, R.drawable.block_96_blue, R.string.design_drawer_menu_customblocks, R.string.design_drawer_menu_customblocks_subtitle));
        rows.add(new Row(R.string.drawer_section_look));
        rows.add(new Row(15, R.drawable.ic_material_manager, R.string.mm_title, R.string.mm_subtitle));
        rows.add(new Row(12, R.drawable.ic_property_inject, R.string.design_drawer_menu_injection, R.string.design_drawer_menu_injection_subtitle));
        rows.add(new Row(R.string.drawer_section_build));
        rows.add(new Row(24, R.drawable.android_icon, R.string.design_drawer_menu_aab, R.string.design_drawer_menu_aab_subtitle));
        rows.add(new Row(25, R.drawable.icon_security_outline, R.string.design_drawer_menu_keystore, R.string.design_drawer_menu_keystore_subtitle));
        rows.add(new Row(17, R.drawable.connected_96, R.string.design_drawer_menu_proguard, R.string.design_drawer_menu_proguard_subtitle));
        rows.add(new Row(R.string.drawer_section_protect));
        rows.add(new Row(18, R.drawable.color_lock_96, R.string.design_drawer_menu_stringfog, R.string.design_drawer_menu_stringfog_subtitle));
        rows.add(new Row(22, R.drawable.ic_encrypt_48dp, R.string.design_drawer_menu_resource_encrypt, R.string.design_drawer_menu_resource_encrypt_subtitle));
        rows.add(new Row(23, R.drawable.icon_security_outline, R.string.design_drawer_menu_dex_encrypt, R.string.design_drawer_menu_dex_encrypt_subtitle));
        rows.add(new Row(R.string.drawer_section_tools));
        rows.add(new Row(16, R.drawable.code_icon, R.string.design_drawer_menu_title_source_code, R.string.design_drawer_menu_description_source_code));
        rows.add(new Row(19, R.drawable.icon_info_outline, R.string.design_drawer_menu_logcat, R.string.design_drawer_menu_logcat_subtitle));

        RecyclerView list = (RecyclerView) findViewById(R.id.drawer_list);
        list.setLayoutManager(new LinearLayoutManager(context));
        list.setAdapter(new Adapter(rows));
    }

    private void open(int tag) {
        if (mB.a() || !(getContext() instanceof DesignActivity)) return;
        DesignActivity designActivity = (DesignActivity) getContext();
        switch (tag) {
					case 1:
					
					return;
					
					case 3:
					designActivity.toLibraryManager();
					return;
					
					case 4:
					designActivity.toManageViewActivity();
					return;
					
					case 5:
					designActivity.toManageImageActivity();
					return;
					
					case 6:
					designActivity.toManageSoundActivity();
					return;
					
					case 7:
					designActivity.toManageFontActivity();
					return;
					
					case 8:
					designActivity.toJava();
					return;
					
					case 9:
					designActivity.toResource();
					return;
					
					case 10:
					designActivity.toAssets();
					return;
					
					case 11:
					designActivity.toPermission();
					return;
					
					case 12:
					designActivity.toAppCompatManager();
					return;
					
					case 13:
					designActivity.toManifestEditor();
					return;
					
					case 14:
					designActivity.toLocalLibrary();
					return;
					
					case 15:
					designActivity.toMaterialManager();
					return;
					
					case 16:
					designActivity.toSrcViewer();
					return;
					
					case 17:
					designActivity.toProguard();
					return;
					
					case 24:                                    // NEW
					designActivity.toAABManager();
					return;
                    
                	case 25:
					designActivity.toKeystoreManager();
					return;
					
					case 18:
					designActivity.toStringfog();
					return;
					
					case 19:
					designActivity.toLogcatViewer();
					return;
					
					case 20:
					designActivity.toNativelibs();
					return;
					
					case 21:
					
					designActivity.showCustomBlocksDialog();
					return;
					
					case 22:
					
					designActivity.toEncryptManager();
					return;
					
					case 23:
					designActivity.toEncryptDex();
					return;
					
				case 26:
					designActivity.toStringManager();
					return;
				case 27:
					designActivity.toColorManager();
					return;

				case 28:
					designActivity.toStyleManager();
					return;

				case 29:
					designActivity.toDimenManager();
					return;

				case 30:
					designActivity.toIntegerManager();
					return;

				case 31:
					designActivity.toBoolManager();
					return;

				case 32:
					designActivity.toArrayManager();
					return;

				case 33:
					designActivity.toPluralsManager();
					return;

					
					default:
                break;
        }
    }

    private static final class Row {
        final int tag, icon, title, subtitle;

        Row(int section) {
            this(0, 0, section, 0);
        }

        Row(int tag, int icon, int title, int subtitle) {
            this.tag = tag;
            this.icon = icon;
            this.title = title;
            this.subtitle = subtitle;
        }
    }

    private static final class Holder extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView title, subtitle;

        Holder(View v) {
            super(v);
            icon = (ImageView) v.findViewById(R.id.img_icon);
            title = (TextView) v.findViewById(R.id.tv_root_title);
            subtitle = (TextView) v.findViewById(R.id.tv_sub_title);
        }
    }

    private final class Adapter extends RecyclerView.Adapter<Holder> {
        private final List<Row> rows;

        Adapter(List<Row> rows) {
            this.rows = rows;
        }

        @Override
        public int getItemViewType(int position) {
            return rows.get(position).tag == 0 ? R.layout.design_drawer_header
                    : R.layout.design_drawer_item;
        }

        @Override
        public Holder onCreateViewHolder(ViewGroup parent, int layout) {
            return new Holder(LayoutInflater.from(parent.getContext()).inflate(layout, parent, false));
        }

        @Override
        public void onBindViewHolder(Holder h, int position) {
            final Row row = rows.get(position);
            h.title.setText(xB.b().a(getContext(), row.title));
            if (row.tag == 0) return;
            h.icon.setImageResource(row.icon);
            h.subtitle.setText(xB.b().a(getContext(), row.subtitle));
            h.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    open(row.tag);
                }
            });
        }

        @Override
        public int getItemCount() {
            return rows.size();
        }
    }
}
