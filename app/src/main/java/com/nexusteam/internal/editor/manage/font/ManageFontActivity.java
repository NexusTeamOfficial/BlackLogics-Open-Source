package com.nexusteam.internal.editor.manage.font;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.tabs.TabLayout;
import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.lib.language.LanguageManager;
import com.nexusteam.internal.ej;
import com.nexusteam.internal.jj;
import com.nexusteam.internal.jq;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.lib.base.BaseAppCompatActivity;

/**
 * Font Manager – Material 3 UI layer.
 * Public contract, tabs, save-on-back, fragment wiring unchanged.
 */
public class ManageFontActivity extends BaseAppCompatActivity
        implements ViewPager.OnPageChangeListener {

    private static final boolean USE_DYNAMIC_COLORS = true;
    private static final boolean EDGE_TO_EDGE = true;
    private static final int TAB_COUNT = 2;

    ManageFontProjectFragment projectFragment;
    ManageFontCollectionFragment collectionFragment;

    private String scId;
    private Toolbar toolbar;
    private ViewPager viewPager;
    private TabLayout tabLayout;
    private AppBarLayout appBar;
    private String defaultTitle;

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
    public void onPageScrollStateChanged(int state) { }

    @Override
    public void onPageScrolled(int pos, float offset, int offsetPx) { }

    @Override
    public void onPageSelected(int pos) {
        // Leaving project tab exits selection mode
        if (pos != 0 && projectFragment != null && projectFragment.b) {
            projectFragment.a(false);
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        if (USE_DYNAMIC_COLORS) {
            com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        }
        super.onCreate(savedInstanceState);
        setContentView(R.layout.manage_font_m3);
        if (!super.n()) {
            finish();
            return;
        }

        setupEdgeToEdge();

        appBar = (AppBarLayout) findViewById(R.id.mf_appbar);
        toolbar = (Toolbar) findViewById(R.id.toolbar);
        // Base / existing screens expect support ActionBar from this toolbar include
        setSupportActionBar(toolbar);
        View logo = findViewById(R.id.layout_main_logo);
        if (logo != null) {
            logo.setVisibility(View.GONE);
        }

        defaultTitle = kq.a().a(getApplicationContext(), R.string.design_actionbar_title_manager_font);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(defaultTitle);
            getSupportActionBar().setHomeButtonEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ki.a()) {
                    return;
                }
                ManageFontActivity.this.onBackPressed();
            }
        });

        if (savedInstanceState == null) {
            scId = getIntent().getStringExtra("sc_id");
        } else {
            scId = savedInstanceState.getString("sc_id");
        }

        tabLayout = (TabLayout) findViewById(R.id.tab_layout);
        viewPager = (ViewPager) findViewById(R.id.view_pager);
        viewPager.setAdapter(new FontPagerAdapter(getSupportFragmentManager()));
        viewPager.setOffscreenPageLimit(TAB_COUNT);
        viewPager.addOnPageChangeListener(this);
        tabLayout.setupWithViewPager(viewPager);

        applyInsets();
    }

    private void setupEdgeToEdge() {
        if (!EDGE_TO_EDGE) {
            return;
        }
        Window window = getWindow();
        WindowCompat.setDecorFitsSystemWindows(window, false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat c = WindowCompat.getInsetsController(window, window.getDecorView());
        if (c != null) {
            c.setAppearanceLightStatusBars(!night);
            c.setAppearanceLightNavigationBars(!night);
        }
    }

    private void applyInsets() {
        final View root = findViewById(R.id.mf_root);
        if (root == null) {
            return;
        }
        ViewCompat.setOnApplyWindowInsetsListener(root, new androidx.core.view.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                if (appBar != null) {
                    appBar.setPadding(sb.left, sb.top, sb.right, 0);
                }
                return insets;
            }
        });
    }

    /**
     * Called by project fragment when selection mode toggles.
     * Updates toolbar title to "N selected" / default — does not change public API of activity.
     */
    public void updateSelectionTitle(int count) {
        if (getSupportActionBar() == null) {
            return;
        }
        if (count > 0) {
            getSupportActionBar().setTitle(count + " selected");
        } else {
            getSupportActionBar().setTitle(defaultTitle);
        }
    }

    @Override
    public void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        outState.putString("sc_id", scId);
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!super.n()) {
            finish();
        }
    }

    @Override
    public void onBackPressed() {
        if (projectFragment != null && projectFragment.b) {
            projectFragment.a(false);
            return;
        }
        try {
            m();
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    new SaveTask(ManageFontActivity.this, ManageFontActivity.this.K).execute();
                }
            }, 500L);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public ManageFontProjectFragment getProjectFragment() {
        return projectFragment;
    }

    public ManageFontCollectionFragment getCollectionFragment() {
        return collectionFragment;
    }

    public void switchToTab(int index) {
        if (viewPager != null) {
            viewPager.setCurrentItem(index);
        }
    }

    class SaveTask extends jq {
        public SaveTask(Context context, Context ctx) {
            super(context);
            ManageFontActivity.this.a(this);
        }

        @Override
        public void a() {
            try {
                publishProgress(new String[]{"Now processing.."});
                ManageFontActivity.this.projectFragment.a();
            } catch (Throwable e) {
                e.printStackTrace();
                throw new RuntimeException(
                        kq.a().a(ManageFontActivity.this.getApplicationContext(),
                                R.string.common_error_unknown), e);
            }
        }

        @Override
        public void b() {
            ManageFontActivity.this.o();
            ManageFontActivity.this.setResult(android.app.Activity.RESULT_OK);
            ManageFontActivity.this.finish();
            ej.f().e();
        }

        @Override
        public void a(String error) {
            ManageFontActivity.this.o();
        }
    }

    class FontPagerAdapter extends FragmentPagerAdapter {
        private String[] titles;

        public FontPagerAdapter(FragmentManager fm) {
            super(fm);
            titles = new String[TAB_COUNT];
            titles[0] = kq.a().a(ManageFontActivity.this.getApplicationContext(),
                    R.string.design_manager_tab_title_this_project).toUpperCase();
            titles[1] = kq.a().a(ManageFontActivity.this.getApplicationContext(),
                    R.string.design_manager_tab_title_my_collection).toUpperCase();
        }

        @Override
        public int getCount() {
            return TAB_COUNT;
        }

        @Override
        public Object instantiateItem(ViewGroup container, int position) {
            Fragment f = (Fragment) super.instantiateItem(container, position);
            if (position == 0) {
                projectFragment = (ManageFontProjectFragment) f;
            } else {
                collectionFragment = (ManageFontCollectionFragment) f;
            }
            return f;
        }

        @Nullable
        @Override
        public CharSequence getPageTitle(int position) {
            return titles[position];
        }

        @Override
        public Fragment getItem(int position) {
            if (position == 0) {
                return new ManageFontProjectFragment();
            }
            return new ManageFontCollectionFragment();
        }
    }
}
