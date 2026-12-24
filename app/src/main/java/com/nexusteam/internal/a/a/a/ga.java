package com.nexusteam.internal;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.provider.Settings;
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
//import com.google.common.primitives.UnsignedBytes;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.AdTestDeviceBean;
import com.nexusteam.internal.beans.ProjectLibraryBean;

import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * AdMob setup step 3 — Test Devices list.
 *
 * Shows:
 *   - "Add test device" row (opens dialog, auto-fills current device id)
 *   - RecyclerView of saved test device ids (each row: id + delete)
 *
 * Step data implements {@link gb}.
 *
 * Readable rewrite. Java 7, AndroidX.
 */
public class ga extends LinearLayout implements gb, View.OnClickListener {

    RecyclerView deviceList;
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
        return "https://docs.sketchware.io/docs/admob-adding-test-device.html";
    }

    @Override
    public void setData(ProjectLibraryBean library) {
        this.testDevices = library.testDevices;
        this.adapter.notifyDataSetChanged();
    }

    @Override
    public void a(ProjectLibraryBean library) {
        library.testDevices = this.testDevices;
    }

    // ------------------------------------------------------------------
    // Init
    // ------------------------------------------------------------------

    public ga(Context context) {
        super(context);
        this.testDevices = new ArrayList<>();
        bindViews(context);
    }

    private void bindViews(Context context) {
        kp.a(context, this, R.layout.manage_library_admob_test_device);
        kf.a(this, 600, 200, null);

        ((TextView) findViewById(R.id.tv_set_test_device))
                .setText(kq.a().a(getContext(), R.string.design_library_admob_button_set_test_device));

        findViewById(R.id.layout_set_test_device).setOnClickListener(this);

        deviceList = (RecyclerView) findViewById(R.id.list_test_device);
        deviceList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        adapter = new TestDeviceAdapter();
        deviceList.setAdapter(adapter);
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    // ------------------------------------------------------------------
    // Click: "Add test device"
    // ------------------------------------------------------------------

    @Override
    public void onClick(View view) {
        if (view.getId() != R.id.layout_set_test_device) {
            return;
        }
        showAddTestDeviceDialog();
    }

    // ------------------------------------------------------------------
    // Current device ID (hashed)
    // ------------------------------------------------------------------

    private String getCurrentDeviceId() {
        return md5(
                Settings.Secure.getString(getContext().getContentResolver(), "android_id")
        ).toUpperCase();
    }

    private String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update(input.getBytes());
            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02X", Integer.valueOf(b & 0xFF)));
            }
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    // ------------------------------------------------------------------
    // Add dialog
    // ------------------------------------------------------------------

    private void showAddTestDeviceDialog() {
        final kd dialog = new kd((Activity) getContext());
        dialog.a(kq.a().a(getContext(), R.string.design_library_admob_dialog_set_test_device_title));
        dialog.a(R.drawable.add_96_blue);

        View content = kp.a(getContext(), R.layout.manage_library_setting_admob_test_device_add);
        final EditText deviceIdInput = (EditText) content.findViewById(R.id.ed_device_id);
        ((TextInputLayout) content.findViewById(R.id.ti_device_id))
                .setHint(kq.a().a(getContext(), R.string.design_library_admob_dialog_set_test_device_hint_device_id));

        final lk validator = new lk(getContext(),
                (TextInputLayout) content.findViewById(R.id.ti_device_id), 1, 100);

        deviceIdInput.setText(getCurrentDeviceId());
        deviceIdInput.setPrivateImeOptions("defaultInputmode=english;");

        dialog.a(content);
        dialog.a(kq.a().a(getContext(), R.string.common_word_add), new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!validator.a()) {
                    deviceIdInput.requestFocus();
                    return;
                }

                String deviceId = deviceIdInput.getText().toString();

                // duplicate check
                for (AdTestDeviceBean existing : ga.this.testDevices) {
                    if (existing.deviceId.equals(deviceId)) {
                        ke.a(ga.this.getContext(),
                                kq.a().a(ga.this.getContext(),
                                        R.string.design_library_admob_dialog_set_test_device_warning_duplicated),
                                0).show();
                        return;
                    }
                }

                ga.this.testDevices.add(new AdTestDeviceBean(deviceId));
                ga.this.adapter.notifyItemInserted(ga.this.testDevices.size() - 1);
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

    private void showDeleteTestDeviceDialog(final int position) {
        final kd dialog = new kd((Activity) getContext());
        dialog.a(kq.a().a(getContext(), R.string.design_library_admob_dialog_delete_test_device_title));
        dialog.a(R.drawable.delete_96);
        dialog.b(kq.a().a(getContext(), R.string.design_library_admob_dialog_confirm_delete_test_device));
        dialog.a(kq.a().a(getContext(), R.string.common_word_delete), new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ga.this.testDevices.remove(position);
                ga.this.adapter.notifyItemRemoved(position);
                ke.a(ga.this.getContext(),
                        kq.a().a(ga.this.getContext(),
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
    // RecyclerView adapter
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
            holder.deviceId.setText(ga.this.testDevices.get(position).deviceId);
        }

        @Override
        public int getItemCount() {
            return ga.this.testDevices.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {

            public TextView deviceId;
            public ImageView deleteButton;

            public ViewHolder(View view) {
                super(view);
                deviceId = (TextView) view.findViewById(R.id.tv_device_id);
                deleteButton = (ImageView) view.findViewById(R.id.img_delete);
                deleteButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        ga.this.showDeleteTestDeviceDialog(getLayoutPosition());
                    }
                });
            }
        }
    }
}