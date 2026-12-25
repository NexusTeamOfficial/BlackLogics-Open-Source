package com.nexusteam.blacklogics;

import com.nexusteam.internal.StringResourceManager;
import com.nexusteam.blacklogics.lib.language.LanguageManager;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.color.DynamicColors;

import java.util.ArrayList;
import java.util.List;

/**
 * Onboarding — Material 3.
 *
 * Expanding dots indicator, page counter, Back button from page 2 on, button text switching to
 * "Get started" on the last page, optional "don't show again" flag, entrance animation per page.
 * Icons are the project's existing illustrations; chrome icons come from Material
 * (ic_arrow_back_black_24, Material 1.9.0+).
 * Java 7 compatible — no lambdas.
 */
public class WelcomeActivity extends com.nexusteam.blacklogics.lib.base.LocaleBaseActivity {

    private static final boolean USE_DYNAMIC_COLORS = true;

    private static final String PREFS_NAME = "app_prefs";
    private static final String KEY_SEEN_WELCOME = "seen_welcome";
    private static final String KEY_SKIP_WELCOME = "skip_welcome_next_time";

    private static final int PAGE_ANIM_MS = 220;

    private ViewPager2 viewPager;
    private MaterialButton btnNext;
    private MaterialButton btnSkip;
    private MaterialButton btnBack;
    private MaterialCheckBox cbDontShow;
    private TextView tvCounter;

    private View[] dots;
    private final List<WelcomePage> pages = new ArrayList<WelcomePage>();
    private boolean leaving;

    // ------------------------------------------------------------------ lifecycle

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageManager.apply(newBase));
    }

    @Override
    public void applyOverrideConfiguration(Configuration overrideConfiguration) {
        if (overrideConfiguration != null) {
            int uiMode = overrideConfiguration.uiMode;
            overrideConfiguration.setTo(getBaseContext().getResources().getConfiguration());
            overrideConfiguration.uiMode = uiMode;
        }
        super.applyOverrideConfiguration(overrideConfiguration);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.activity_welcome);

        final View root = findViewById(R.id.root);
        viewPager = findViewById(R.id.viewpager_welcome);
        btnNext = findViewById(R.id.btn_next);
        btnSkip = findViewById(R.id.btn_skip);
        btnBack = findViewById(R.id.btn_back);
        cbDontShow = findViewById(R.id.cb_dont_show);
        tvCounter = findViewById(R.id.tv_counter);
        TextView tvVersion = findViewById(R.id.tv_version);

        // edge-to-edge insets
        ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                root.setPadding(sb.left, sb.top, sb.right, sb.bottom);
                return insets;
            }
        });

        // Version
        try {
            String versionName = getPackageManager()
                    .getPackageInfo(getPackageName(), 0).versionName;
            tvVersion.setText(StringResourceManager.a().a((Context) this, R.string.ui_blacklogics_v, versionName));
        } catch (Exception e) {
            tvVersion.setText("BlackLogics");
        }

        dots = new View[4];
        dots[0] = findViewById(R.id.dot0);
        dots[1] = findViewById(R.id.dot1);
        dots[2] = findViewById(R.id.dot2);
        dots[3] = findViewById(R.id.dot3);

        buildPages();

        WelcomeAdapter adapter = new WelcomeAdapter(pages);
        viewPager.setAdapter(adapter);
        viewPager.setOffscreenPageLimit(1);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                updateDots(position);
                updateBottomButtons(position);
            }
        });

        updateDots(0);
        updateBottomButtons(0);

        btnSkip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToMain();
            }
        });

        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int current = viewPager.getCurrentItem();
                if (current < pages.size() - 1) {
                    viewPager.setCurrentItem(current + 1, true);
                } else {
                    goToMain();
                }
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int current = viewPager.getCurrentItem();
                if (current > 0) viewPager.setCurrentItem(current - 1, true);
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                int current = viewPager.getCurrentItem();
                if (current > 0) viewPager.setCurrentItem(current - 1, true);
                else finish();
            }
        });
    }

    // ------------------------------------------------------------------ state

    private void updateDots(int selected) {
        if (dots == null) return;
        for (int i = 0; i < dots.length; i++) {
            final View dot = dots[i];
            final boolean isSelected = (i == selected);

            // Animate width: selected = 24dp, inactive = 8dp
            int startWidth = dot.getWidth() > 0 ? dot.getWidth() : (isSelected ? dpToPx(8) : dpToPx(24));
            int endWidth = isSelected ? dpToPx(24) : dpToPx(8);

            ValueAnimator animator = ValueAnimator.ofInt(startWidth, endWidth);
            animator.setDuration(PAGE_ANIM_MS);
            animator.setInterpolator(new DecelerateInterpolator());
            animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    int value = (Integer) animation.getAnimatedValue();
                    ViewGroup.LayoutParams params = dot.getLayoutParams();
                    params.width = value;
                    params.height = dpToPx(8);
                    dot.setLayoutParams(params);
                }
            });
            animator.start();

            dot.setBackgroundResource(isSelected
                    ? R.drawable.welcome_dot_active
                    : R.drawable.welcome_dot_inactive);
        }
    }

    private void updateBottomButtons(int position) {
        boolean last = position == pages.size() - 1;

        btnNext.setText(last ? R.string.welcome_get_started : R.string.welcome_next);
        btnSkip.setVisibility(last ? View.GONE : View.VISIBLE);
        btnBack.setVisibility(position == 0 ? View.GONE : View.VISIBLE);
        tvCounter.setText(getString(R.string.welcome_page_of, position + 1, pages.size()));
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    private void goToMain() {
        if (leaving) return;
        leaving = true;

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit()
                .putBoolean(KEY_SEEN_WELCOME, true)
                .putBoolean(KEY_SKIP_WELCOME, cbDontShow.isChecked())
                .apply();

        startActivity(new Intent(WelcomeActivity.this, com.nexusteam.blacklogics.projects.MyProjectsActivity.class));
        finish();
    }

    // ------------------------------------------------------------------ content

    private void buildPages() {
        // Page 1: Visual Builder
        WelcomePage page1 = new WelcomePage();
        page1.icon = R.drawable.ic_view_headline_black;
        page1.title = getString(R.string.welcome_page1_title);
        page1.description = getString(R.string.welcome_page1_desc);
        page1.features.add(new Feature(R.drawable.ic_view_headline_black, getString(R.string.welcome_feature_drag_drop)));
        page1.features.add(new Feature(R.drawable.icon8_code_am, getString(R.string.welcome_feature_xml_preview)));
        page1.features.add(new Feature(R.drawable.multiple_devices_48, getString(R.string.welcome_feature_live_preview)));
        pages.add(page1);

        // Page 2: Code Generation
        WelcomePage page2 = new WelcomePage();
        page2.icon = R.drawable.code_icon;
        page2.title = getString(R.string.welcome_page2_title);
        page2.description = getString(R.string.welcome_page2_desc);
        page2.features.add(new Feature(R.drawable.java_96, getString(R.string.welcome_feature_java_gen)));
        page2.features.add(new Feature(R.drawable.icon8_code_am, getString(R.string.welcome_feature_xml_gen)));
        page2.features.add(new Feature(R.drawable.ic_edit_white_48dp, getString(R.string.welcome_feature_live_edit)));
        pages.add(page2);

        // Page 3: Libraries
        WelcomePage page3 = new WelcomePage();
        page3.icon = R.drawable.icon_androidx;
        page3.title = getString(R.string.welcome_page3_title);
        page3.description = getString(R.string.welcome_page3_desc);
        page3.features.add(new Feature(R.drawable.icon_androidx, getString(R.string.welcome_feature_builtin_libs)));
        page3.features.add(new Feature(R.drawable.open_box_48, getString(R.string.welcome_feature_local_libs)));
        page3.features.add(new Feature(R.drawable.cpp, getString(R.string.welcome_feature_native_libs)));
        pages.add(page3);

        // Page 4: Security & Export
        WelcomePage page4 = new WelcomePage();
        page4.icon = R.drawable.color_lock_96;
        page4.title = getString(R.string.welcome_page4_title);
        page4.description = getString(R.string.welcome_page4_desc);
        page4.features.add(new Feature(R.drawable.connected_96, getString(R.string.welcome_feature_proguard)));
        page4.features.add(new Feature(R.drawable.ic_encrypt_48dp, getString(R.string.welcome_feature_resource_encrypt)));
        page4.features.add(new Feature(R.drawable.icon_security_outline, getString(R.string.welcome_feature_dex_encrypt)));
        page4.features.add(new Feature(R.drawable.ic_build, getString(R.string.welcome_feature_apk_export)));
        pages.add(page4);
    }

    // ------------------------------------------------------------------
    // Data classes
    // ------------------------------------------------------------------

    static class Feature {
        final int iconRes;
        final String text;

        Feature(int iconRes, String text) {
            this.iconRes = iconRes;
            this.text = text;
        }
    }

    static class WelcomePage {
        int icon;
        String title;
        String description;
        final List<Feature> features = new ArrayList<Feature>();
    }

    // ------------------------------------------------------------------
    // Adapter
    // ------------------------------------------------------------------

    static class WelcomeAdapter extends RecyclerView.Adapter<WelcomeAdapter.PageViewHolder> {

        private final List<WelcomePage> pages;

        WelcomeAdapter(List<WelcomePage> pages) {
            this.pages = pages;
        }

        @NonNull
        @Override
        public PageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_welcome_page, parent, false);
            return new PageViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull PageViewHolder holder, int position) {
            WelcomePage page = pages.get(position);

            holder.ivIcon.setImageResource(page.icon);
            holder.tvTitle.setText(page.title);
            holder.tvDesc.setText(page.description);

            holder.llFeatures.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(holder.itemView.getContext());

            for (int i = 0; i < page.features.size(); i++) {
                Feature f = page.features.get(i);
                View row = inflater.inflate(R.layout.item_feature_row, holder.llFeatures, false);
                ImageView icon = row.findViewById(R.id.iv_feature_icon);
                TextView text = row.findViewById(R.id.tv_feature_text);
                icon.setImageResource(f.iconRes);
                text.setText(f.text);
                holder.llFeatures.addView(row);
            }

            // entrance animation
            float offset = holder.itemView.getResources().getDisplayMetrics().density * 16f;
            holder.itemView.setAlpha(0f);
            holder.itemView.setTranslationY(offset);
            holder.itemView.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(PAGE_ANIM_MS)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }

        @Override
        public int getItemCount() {
            return pages.size();
        }

        static class PageViewHolder extends RecyclerView.ViewHolder {
            final ImageView ivIcon;
            final TextView tvTitle;
            final TextView tvDesc;
            final LinearLayout llFeatures;

            PageViewHolder(@NonNull View itemView) {
                super(itemView);
                ivIcon = itemView.findViewById(R.id.iv_page_icon);
                tvTitle = itemView.findViewById(R.id.tv_page_title);
                tvDesc = itemView.findViewById(R.id.tv_page_desc);
                llFeatures = itemView.findViewById(R.id.ll_page_features);
            }
        }
    }
}
