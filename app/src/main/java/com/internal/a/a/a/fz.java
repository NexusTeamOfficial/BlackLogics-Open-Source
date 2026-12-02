package com.nexusteam.internal;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;

import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.AdUnitBean;
import com.nexusteam.internal.beans.ProjectLibraryBean;

import java.util.ArrayList;
import java.util.Iterator;

/**
 * AdMob setup step 2 — Select Ad Unit.
 *
 * Lets the user pick one ad unit for Banner and one for Interstitial
 * from the ad units added in step 1.
 *
 * Selected values are stored as combined "Name : ID" strings in
 * ProjectLibraryBean.reserved1 (banner) and .reserved2 (interstitial).
 *
 * Implements {@link gb}.
 *
 * Readable rewrite. Java 7, AndroidX.
 */
public class fz extends LinearLayout implements gb, View.OnClickListener {

    private static final int SLOT_BANNER = 0;
    private static final int SLOT_INTERSTITIAL = 1;

    // Combined "Name : ID" strings
    String selectedBanner;
    String selectedInterstitial;

    // Available options (combined "Name : ID")
    ArrayList<String> adUnitOptions;

    TextView bannerNameView;
    TextView bannerIdView;
    TextView interstitialNameView;
    TextView interstitialIdView;

    // ------------------------------------------------------------------
    // gb interface
    // ------------------------------------------------------------------

    @Override
    public String getDocUrl() {
        return "";
    }

    @Override
    public void setData(ProjectLibraryBean library) {
        // Build "Name : ID" option list from ad units added in step 1
        if (library.adUnits.size() > 0) {
            for (AdUnitBean adUnit : library.adUnits) {
                adUnitOptions.add(adUnit.name + " : " + adUnit.id);
            }
        }
        setBannerSelection(library.reserved1);
        setInterstitialSelection(library.reserved2);
    }

    @Override
    public void a(ProjectLibraryBean library) {
        library.reserved1 = selectedBanner;
        library.reserved2 = selectedInterstitial;
    }

    @Override
    public boolean a() {
        if (!selectedBanner.isEmpty() && !selectedInterstitial.isEmpty()) {
            return true;
        }
        showSelectAdUnitWarning();
        return false;
    }

    // ------------------------------------------------------------------
    // Init
    // ------------------------------------------------------------------

    public fz(Context context) {
        super(context);
        this.selectedBanner = "";
        this.selectedInterstitial = "";
        this.adUnitOptions = new ArrayList<>();
        bindViews(context);
    }

    private void bindViews(Context context) {
        kp.a(context, this, R.layout.manage_library_admob_set_unit);
        kf.a(this, 600, 200, null);

        // Preview text views
        bannerNameView = (TextView) findViewById(R.id.tv_banner_name);
        bannerIdView = (TextView) findViewById(R.id.tv_banner_id);
        interstitialNameView = (TextView) findViewById(R.id.tv_inter_name);
        interstitialIdView = (TextView) findViewById(R.id.tv_inter_id);

        // Static labels
        ((TextView) findViewById(R.id.tv_banner_title))
                .setText(kq.a().a(getContext(), R.string.design_library_admob_title_banner));

        ((TextView) findViewById(R.id.tv_banner_name_title))
                .setText(kq.a().a(getContext(), R.string.design_library_admob_title_ad_name) + " : ");

        ((TextView) findViewById(R.id.tv_banner_id_title))
                .setText(kq.a().a(getContext(), R.string.design_library_admob_title_ad_unit_id) + " : ");

        ((TextView) findViewById(R.id.tv_inter_title))
                .setText(kq.a().a(getContext(), R.string.design_library_admob_title_interstitial));

        ((TextView) findViewById(R.id.tv_inter_name_title))
                .setText(kq.a().a(getContext(), R.string.design_library_admob_title_ad_name) + " : ");

        ((TextView) findViewById(R.id.tv_inter_id_title))
                .setText(kq.a().a(getContext(), R.string.design_library_admob_title_ad_unit_id) + " : ");

        // Clickable select / edit targets
        findViewById(R.id.img_select_banner).setOnClickListener(this);
        findViewById(R.id.img_select_inter).setOnClickListener(this);
        findViewById(R.id.tv_banner_edit).setOnClickListener(this);
        findViewById(R.id.tv_inter_edit).setOnClickListener(this);
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    // ------------------------------------------------------------------
    // Selection setters
    // ------------------------------------------------------------------

    private void setBannerSelection(String combined) {
        if (combined == null || combined.isEmpty()) {
            return;
        }
        selectedBanner = combined;
        if (combined.contains(" : ")) {
            int split = combined.indexOf(" : ");
            bannerNameView.setText(combined.substring(0, split));
            bannerIdView.setText(combined.substring(split + 3));
        } else {
            bannerNameView.setText("");
            bannerIdView.setText(combined);
        }
    }

    private void setInterstitialSelection(String combined) {
        if (combined == null || combined.isEmpty()) {
            return;
        }
        selectedInterstitial = combined;
        if (combined.contains(" : ")) {
            int split = combined.indexOf(" : ");
            interstitialNameView.setText(combined.substring(0, split));
            interstitialIdView.setText(combined.substring(split + 3));
        } else {
            interstitialNameView.setText("");
            interstitialIdView.setText(combined);
        }
    }

    private void showSelectAdUnitWarning() {
        ke.a(getContext(),
                kq.a().a(getContext(), R.string.design_library_admob_message_select_ad_unit),
                1).show();
    }

    // ------------------------------------------------------------------
    // Click handling
    // ------------------------------------------------------------------

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.img_select_banner || id == R.id.tv_banner_edit) {
            showAdUnitSelector(SLOT_BANNER);
        } else if (id == R.id.img_select_inter || id == R.id.tv_inter_edit) {
            showAdUnitSelector(SLOT_INTERSTITIAL);
        }
    }

    // ------------------------------------------------------------------
    // Selector dialog
    // ------------------------------------------------------------------

    private RadioButton createRadioButton(String label) {
        RadioButton radioButton = new RadioButton(getContext());
        radioButton.setText(label);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        layoutParams.topMargin = (int) kp.a(getContext(), 4.0f);
        layoutParams.bottomMargin = (int) kp.a(getContext(), 4.0f);
        radioButton.setGravity(19);
        radioButton.setLayoutParams(layoutParams);
        return radioButton;
    }

    private void showAdUnitSelector(final int slot) {
        final kd dialog = new kd((Activity) getContext());
        View content = kp.a(getContext(), R.layout.property_popup_selector_single);
        final ViewGroup radioGroup = (ViewGroup) content.findViewById(R.id.rg_content);

        dialog.a(kq.a().a(getContext(), R.string.design_library_admob_dialog_select_unit_title));

        // Populate radio buttons with all available ad units
        for (String option : adUnitOptions) {
            radioGroup.addView(createRadioButton(option));
        }

        dialog.a(content);
        dialog.a(kq.a().a(getContext(), R.string.common_word_select), new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int childCount = radioGroup.getChildCount();
                for (int i = 0; i < childCount; i++) {
                    RadioButton radioButton = (RadioButton) radioGroup.getChildAt(i);
                    if (radioButton.isChecked()) {
                        if (slot == SLOT_BANNER) {
                            setBannerSelection(radioButton.getText().toString());
                        } else {
                            setInterstitialSelection(radioButton.getText().toString());
                        }
                        break;
                    }
                }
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
}