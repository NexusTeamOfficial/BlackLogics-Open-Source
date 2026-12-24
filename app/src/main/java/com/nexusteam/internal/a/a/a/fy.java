package com.nexusteam.internal;

import android.content.Context;
import android.content.res.Configuration;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import com.google.android.material.materialswitch.MaterialSwitch;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.AdTestDeviceBean;
import com.nexusteam.internal.beans.ProjectLibraryBean;

import java.util.ArrayList;

/**
 * AdMob setup step 4 — Review (final step).
 *
 * Shows:
 *   - Enable toggle (Switch) — writes to ProjectLibraryBean.useYn
 *   - Banner ad preview (name : id)
 *   - Interstitial ad preview (name : id)
 *   - Test device list (read-only, delete button hidden)
 *
 * Implements {@link gb}.
 *
 * Readable rewrite. Java 7, AndroidX.
 */
public class fy extends LinearLayout implements gb {

    LinearLayout toggleContainer;
    MaterialSwitch enableSwitch;
    TextView bannerName;
    TextView bannerId;
    TextView interstitialName;
    TextView interstitialId;
    RecyclerView testDeviceList;
    TestDeviceAdapter adapter;
    ArrayList<AdTestDeviceBean> testDevices;

    // ------------------------------------------------------------------
    // gb interface
    // ------------------------------------------------------------------

    @Override
    public boolean a() {
        return true;
    }

    @Override
    public String getDocUrl() {
        return "";
    }

    @Override
    public void setData(ProjectLibraryBean library) {
        enableSwitch.setChecked(true);
        setBannerPreview(library.reserved1);
        setInterstitialPreview(library.reserved2);
        this.testDevices = library.testDevices;
        this.adapter.notifyDataSetChanged();
    }

    @Override
    public void a(ProjectLibraryBean library) {
        if (enableSwitch.isChecked()) {
            library.useYn = ProjectLibraryBean.LIB_USE_Y;
        } else {
            library.useYn = ProjectLibraryBean.LIB_USE_N;
        }
    }

    // ------------------------------------------------------------------
    // Init
    // ------------------------------------------------------------------

    public fy(Context context) {
        super(context);
        this.testDevices = new ArrayList<>();
        bindViews(context);
    }

    private void bindViews(Context context) {
        kp.a(context, this, R.layout.manage_library_admob_preview);
        kf.a(this, 600, 200, null);

        // Ad preview text views
        bannerName = (TextView) findViewById(R.id.tv_banner_name);
        bannerId = (TextView) findViewById(R.id.tv_banner_id);
        interstitialName = (TextView) findViewById(R.id.tv_inter_name);
        interstitialId = (TextView) findViewById(R.id.tv_inter_id);

        // Static labels
        ((TextView) findViewById(R.id.tv_enable))
                .setText(kq.a().a(context, R.string.design_library_settings_title_enabled));

        ((TextView) findViewById(R.id.tv_title_banner))
                .setText(kq.a().a(getContext(), R.string.design_library_admob_title_banner));

        ((TextView) findViewById(R.id.tv_title_banner_name))
                .setText(kq.a().a(getContext(), R.string.design_library_admob_title_ad_name) + " : ");

        ((TextView) findViewById(R.id.tv_title_banner_id))
                .setText(kq.a().a(getContext(), R.string.design_library_admob_title_ad_unit_id) + " : ");

        ((TextView) findViewById(R.id.tv_title_inter))
                .setText(kq.a().a(getContext(), R.string.design_library_admob_title_interstitial));

        ((TextView) findViewById(R.id.tv_title_inter_name))
                .setText(kq.a().a(getContext(), R.string.design_library_admob_title_ad_name) + " : ");

        ((TextView) findViewById(R.id.tv_title_inter_id))
                .setText(kq.a().a(getContext(), R.string.design_library_admob_title_ad_unit_id) + " : ");

        ((TextView) findViewById(R.id.tv_title_test_device))
                .setText(kq.a().a(getContext(), R.string.design_library_admob_dialog_set_test_device_title));

        // Test device list
        testDeviceList = (RecyclerView) findViewById(R.id.list_test_device);
        testDeviceList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        adapter = new TestDeviceAdapter();
        testDeviceList.setAdapter(adapter);

        // Enable switch
        enableSwitch = (MaterialSwitch) findViewById(R.id.lib_switch);
        toggleContainer = (LinearLayout) findViewById(R.id.layout_switch);
        toggleContainer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                enableSwitch.setChecked(!enableSwitch.isChecked());
            }
        });
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    // ------------------------------------------------------------------
    // Preview parsing
    // ------------------------------------------------------------------
    // Ad previews are stored in ProjectLibraryBean as a single string
    // "Name : ID" (colon-space separator). Split into two text views.

    private void setBannerPreview(String combined) {
        if (combined == null || combined.isEmpty()) {
            return;
        }
        if (combined.contains(" : ")) {
            int split = combined.indexOf(" : ");
            bannerName.setText(combined.substring(0, split));
            bannerId.setText(combined.substring(split + 3));
        } else {
            bannerName.setText("");
            bannerId.setText(combined);
        }
    }

    private void setInterstitialPreview(String combined) {
        if (combined == null || combined.isEmpty()) {
            return;
        }
        if (combined.contains(" : ")) {
            int split = combined.indexOf(" : ");
            interstitialName.setText(combined.substring(0, split));
            interstitialId.setText(combined.substring(split + 3));
        } else {
            interstitialName.setText("");
            interstitialId.setText(combined);
        }
    }

    // ------------------------------------------------------------------
    // Adapter
    // ------------------------------------------------------------------

    class TestDeviceAdapter extends RecyclerView.Adapter<TestDeviceAdapter.ViewHolder> {

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new ViewHolder(
                    LayoutInflater.from(parent.getContext())
                            .inflate(R.layout.manage_library_setting_admob_test_device_item, parent, false));
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            holder.deviceId.setText(fy.this.testDevices.get(position).deviceId);
        }

        @Override
        public int getItemCount() {
            return fy.this.testDevices.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {

            public TextView deviceId;
            public ImageView deleteButton;

            public ViewHolder(View view) {
                super(view);
                deviceId = (TextView) view.findViewById(R.id.tv_device_id);
                deleteButton = (ImageView) view.findViewById(R.id.img_delete);
                deleteButton.setVisibility(View.GONE);   // Review step — read only
            }
        }
    }
}