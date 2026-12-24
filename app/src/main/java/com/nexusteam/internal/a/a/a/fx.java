package com.nexusteam.internal;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputLayout;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.AdUnitBean;
import com.nexusteam.internal.beans.ProjectLibraryBean;
import com.nexusteam.internal.editor.manage.library.admob.AdmobActivity;

import java.util.ArrayList;

/**
 * AdMob setup step 1 — Ad Unit list.
 *
 * Shows:
 *   - "Add manually" row → dialog with name + unit id
 *   - "Import from AdMob" row → calls AdmobActivity.openAccountPicker()
 *   - RecyclerView of ad units (each row: name + unit id + delete)
 *
 * Implements {@link gb} (step data contract).
 *
 * Readable rewrite. Java 7, AndroidX.
 */
public class fx extends LinearLayout implements gb, View.OnClickListener {

    RecyclerView adUnitList;
    AdUnitAdapter adapter;
    ArrayList<AdUnitBean> adUnits;
    AdmobActivity admobActivity;
    TextView emptyMessage;

    // ------------------------------------------------------------------
    // gb interface
    // ------------------------------------------------------------------

    @Override
    public String getDocUrl() {
        return "https://docs.sketchware.io/docs/admob-creating-ad-unit.html";
    }

    @Override
    public boolean a() {
        if (adUnits.size() > 0) {
            return true;
        }
        showAddAdUnitWarning();
        return false;
    }

    @Override
    public void setData(ProjectLibraryBean library) {
        this.adUnits = library.adUnits;
        this.adapter.notifyDataSetChanged();
    }

    @Override
    public void a(ProjectLibraryBean library) {
        library.adUnits = this.adUnits;
    }

    // ------------------------------------------------------------------
    // Init
    // ------------------------------------------------------------------

    public fx(AdmobActivity activity) {
        super(activity);
        this.adUnits = new ArrayList<>();
        this.admobActivity = activity;
        bindViews(activity);
    }

    private void bindViews(Context context) {
        kp.a(context, this, R.layout.manage_library_admob_listing);
        kf.a(this, 600, 200, null);

        ((TextView) findViewById(R.id.tv_manual_add_ad_unit))
                .setText(kq.a().a(getContext(), R.string.design_library_admob_button_manual_add_to_adunit));

        ((TextView) findViewById(R.id.tv_import_adunits))
                .setText(kq.a().a(getContext(), R.string.design_library_admob_button_request_adunit));

        findViewById(R.id.layout_manual_add_ad_unit).setOnClickListener(this);
        findViewById(R.id.layout_import_ad_units).setOnClickListener(this);

        emptyMessage = (TextView) findViewById(R.id.tv_warning);

        adUnitList = (RecyclerView) findViewById(R.id.list_ad_unit);
        adUnitList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        adapter = new AdUnitAdapter();
        adUnitList.setAdapter(adapter);
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    // ------------------------------------------------------------------
    // Click handling
    // ------------------------------------------------------------------

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.layout_import_ad_units) {
            admobActivity.openAccountPicker();
        } else if (id == R.id.layout_manual_add_ad_unit) {
            showAddAdUnitDialog();
        }
    }

    private void showAddAdUnitWarning() {
        ke.a(getContext(),
                kq.a().a(getContext(), R.string.design_library_admob_setting_message_add_ad_unit),
                1).show();
    }

    // ------------------------------------------------------------------
    // Add dialog
    // ------------------------------------------------------------------

    private void showAddAdUnitDialog() {
        final kd dialog = new kd((Activity) getContext());
        dialog.a(kq.a().a(getContext(), R.string.design_library_admob_dialog_add_adunit_title));
        dialog.a(R.drawable.add_96_blue);

        View content = kp.a(getContext(), R.layout.manage_library_setting_admob_adunit_add);

        // Name field
        final EditText nameInput = (EditText) content.findViewById(R.id.ed_name);
        ((TextInputLayout) content.findViewById(R.id.ti_name))
                .setHint(kq.a().a(getContext(),
                        R.string.design_library_admob_dialog_add_adunit_hint_adunit_name));
        final lk nameValidator = new lk(getContext(),
                (TextInputLayout) content.findViewById(R.id.ti_name), 1, 50);

        // Ad unit id field
        final EditText idInput = (EditText) content.findViewById(R.id.ed_adunit_id);
        ((TextInputLayout) content.findViewById(R.id.ti_adunit_id))
                .setHint(kq.a().a(getContext(),
                        R.string.design_library_admob_dialog_add_adunit_hint_adunit_id));
        final lk idValidator = new lk(getContext(),
                (TextInputLayout) content.findViewById(R.id.ti_adunit_id), 1, 100);

        nameInput.setPrivateImeOptions("defaultInputmode=english;");

        dialog.a(content);
        dialog.a(kq.a().a(getContext(), R.string.common_word_add), new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!nameValidator.a()) {
                    nameInput.requestFocus();
                    return;
                }
                if (!idValidator.a()) {
                    idInput.requestFocus();
                    return;
                }
                // AdUnitBean(id, name) — id first, then name (original order)
                fx.this.adUnits.add(new AdUnitBean(
                        idInput.getText().toString(),
                        nameInput.getText().toString()));
                fx.this.adapter.notifyItemInserted(fx.this.adUnits.size() - 1);
                dialog.dismiss();
            }
        });
        dialog.b(kq.a().a(getContext(), R.string.common_word_cancel), new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    // ------------------------------------------------------------------
    // Delete dialog
    // ------------------------------------------------------------------

    private void showDeleteAdUnitDialog(final int position) {
        final kd dialog = new kd((Activity) getContext());
        dialog.a(kq.a().a(getContext(), R.string.design_library_admob_dialog_delete_adunit_title));
        dialog.a(R.drawable.delete_96);
        dialog.b(kq.a().a(getContext(), R.string.design_library_admob_dialog_confirm_delete_adunit));
        dialog.a(kq.a().a(getContext(), R.string.common_word_delete), new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                fx.this.adUnits.remove(position);
                fx.this.adapter.notifyItemRemoved(position);
                ke.a(fx.this.getContext(),
                        kq.a().a(fx.this.getContext(),
                                R.string.common_message_complete_delete),
                        0).show();
                dialog.dismiss();
            }
        });
        dialog.b(kq.a().a(getContext(), R.string.common_word_cancel), new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    // ------------------------------------------------------------------
    // Adapter
    // ------------------------------------------------------------------

    class AdUnitAdapter extends RecyclerView.Adapter<AdUnitAdapter.ViewHolder> {

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new ViewHolder(
                    LayoutInflater.from(parent.getContext())
                            .inflate(R.layout.manage_library_setting_admob_adunit_item, parent, false));
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            AdUnitBean adUnit = fx.this.adUnits.get(position);
            holder.name.setText(adUnit.name);
            holder.unitId.setText(adUnit.id);
        }

        @Override
        public int getItemCount() {
            if (fx.this.adUnits.size() == 0) {
                fx.this.emptyMessage.setVisibility(View.VISIBLE);
            } else {
                fx.this.emptyMessage.setVisibility(View.GONE);
            }
            return fx.this.adUnits.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {

            public TextView name;
            public TextView unitId;
            public ImageView deleteButton;

            public ViewHolder(View view) {
                super(view);
                name = (TextView) view.findViewById(R.id.tv_name);
                unitId = (TextView) view.findViewById(R.id.tv_unit_id);
                deleteButton = (ImageView) view.findViewById(R.id.img_delete);
                deleteButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        fx.this.showDeleteAdUnitDialog(getLayoutPosition());
                    }
                });
            }
        }
    }
}