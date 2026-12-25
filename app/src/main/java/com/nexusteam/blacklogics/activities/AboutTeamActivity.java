package com.nexusteam.blacklogics.activities;

import com.nexusteam.internal.StringResourceManager;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.util.Linkify;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.bean.AboutTeamData;
import com.nexusteam.blacklogics.bean.ChangeLogItem;
import com.nexusteam.blacklogics.bean.TeamMember;
import com.nexusteam.blacklogics.lib.language.LanguageManager;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * About BlackLogics — team, changelog and major changes.
 *
 * Chrome: Material 3 DayNight, edge-to-edge, toolbar + tabs + pager, ExtendedFAB for Discord.
 * Data: remote JSON (HttpURLConnection + Gson), cached in SharedPreferences ("AboutTeam"),
 * so the screen renders instantly offline and refreshes in the background.
 * Intent extra: "select" = "changelog" | "majorChanges".
 * Java 7 compatible — no lambdas.
 */
public class AboutTeamActivity extends AppCompatActivity {

    private static final boolean USE_DYNAMIC_COLORS = true;

    public static final String EXTRA_SELECT = "select";

    private static final String URL_TEAM =
            "https://raw.githubusercontent.com/NexusTeamOfficial/BlackLogics-Pre-Alpha/main/aboutus.json";

    private static final String PREFS = "AboutTeam";
    private static final String KEY_DATA = "aboutTeamData";
    private static final String KEY_UPDATED = "lastUpdated";

    private static final int PAGE_TEAM = 0;
    private static final int PAGE_CHANGELOG = 1;
    private static final int PAGE_MAJOR = 2;

    private static final int FILTER_ALL = 0;
    private static final int FILTER_OFFICIAL = 1;
    private static final int FILTER_BETA = 2;

    private CoordinatorLayout root;
    private AppBarLayout appBar;
    private MaterialToolbar toolbar;
    private TabLayout tabLayout;
    private ViewPager pager;
    private ExtendedFloatingActionButton fab;
    private View loadingView;
    private TextView loadingTitle;
    private TextView loadingDescription;
    private MaterialButton retry;

    private TeamAdapter teamAdapter;
    private ChangeLogAdapter changeLogAdapter;
    private View teamEmpty;
    private View changeLogEmpty;

    private final List<TeamMember> teamMembers = new ArrayList<TeamMember>();
    private final List<ChangeLogItem> changeLogItems = new ArrayList<ChangeLogItem>();

    private SharedPreferences prefs;
    private String discordInviteLink;
    private boolean cacheShown;
    private int currentFilter = FILTER_ALL;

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

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.about);

        root = findViewById(R.id.root);
        appBar = findViewById(R.id.app_bar);
        toolbar = findViewById(R.id.toolbar);
        tabLayout = findViewById(R.id.tab_layout);
        pager = findViewById(R.id.pager);
        fab = findViewById(R.id.fab);
        loadingView = findViewById(R.id.loading_view);
        loadingTitle = findViewById(R.id.tv_loading);
        loadingDescription = findViewById(R.id.tv_loading_desc);
        retry = findViewById(R.id.btn_retry);

        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(R.string.about_title);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goBack();
            }
        });

        // edge-to-edge insets
        ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                View host = findViewById(R.id.pager_host);
                host.setPadding(sb.left, 0, sb.right, sb.bottom);
                CoordinatorLayout.LayoutParams lp =
                        (CoordinatorLayout.LayoutParams) fab.getLayoutParams();
                lp.bottomMargin = dp(16) + sb.bottom;
                lp.rightMargin = dp(16) + sb.right;
                lp.leftMargin = dp(16) + sb.left;
                fab.setLayoutParams(lp);
                return insets;
            }
        });

        teamAdapter = new TeamAdapter();
        changeLogAdapter = new ChangeLogAdapter();

        setupPager();
        setupActions();
        updateSubtitle();

        String select = getIntent().getStringExtra(EXTRA_SELECT);
        if ("changelog".equals(select)) {
            pager.setCurrentItem(PAGE_CHANGELOG);
        } else if ("majorChanges".equals(select)) {
            pager.setCurrentItem(PAGE_MAJOR);
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                goBack();
            }
        });

        loadData(false);
    }

    // ------------------------------------------------------------------ setup

    private void setupPager() {
        pager.setAdapter(new AboutPagerAdapter());
        pager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            }

            @Override
            public void onPageSelected(int position) {
                if (position == PAGE_MAJOR) fab.hide();
                else if (loadingView.getVisibility() != View.VISIBLE) fab.show();
            }

            @Override
            public void onPageScrollStateChanged(int state) {
            }
        });
        tabLayout.setupWithViewPager(pager);
    }

    private void setupActions() {
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDiscordInvite();
            }
        });
        retry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadData(true);
            }
        });
    }

    private void goBack() {
        if (pager.getCurrentItem() != PAGE_TEAM) {
            pager.setCurrentItem(PAGE_TEAM);
        } else {
            finish();
        }
    }

    // ------------------------------------------------------------------ menu

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.about_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_refresh) {
            loadData(true);
        } else if (id == R.id.action_copy_invite) {
            copyInvite();
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }

    // ------------------------------------------------------------------ data flow

    private void loadData(boolean force) {
        String cached = prefs.getString(KEY_DATA, null);
        if (cached != null) {
            parseAndDisplayData(cached, true);
        }
        if (!cacheShown) showLoading();
        new FetchTeamDataTask().execute(URL_TEAM);
    }

    private void parseAndDisplayData(String jsonData, boolean fromCache) {
        try {
            Gson gson = new Gson();
            AboutTeamData data = gson.fromJson(jsonData, AboutTeamData.class);
            if (data == null) {
                if (!fromCache) showError(getString(R.string.about_error_parse));
                return;
            }

            discordInviteLink = data.getDiscordInviteLink();

            teamMembers.clear();
            if (data.getTeamMembers() != null) {
                for (Object obj : data.getTeamMembers()) {
                    if (obj instanceof TeamMember) teamMembers.add((TeamMember) obj);
                }
            }

            changeLogItems.clear();
            if (data.getChangeLogItems() != null) {
                for (Object obj : data.getChangeLogItems()) {
                    if (obj instanceof ChangeLogItem) changeLogItems.add((ChangeLogItem) obj);
                }
            }

            teamAdapter.setItems(teamMembers);
            changeLogAdapter.setItems(changeLogItems);
            updateEmptyStates();

            if (!fromCache) {
                saveDataLocally(jsonData);
                updateSubtitle();
                showMessage(getString(R.string.about_updated_on, lastUpdatedText()));
            }

            cacheShown = true;
            hideLoading();
            if (pager.getCurrentItem() != PAGE_MAJOR) fab.show();
        } catch (JsonParseException e) {
            Log.e("AboutTeamActivity", "Error parsing JSON", e);
            if (!fromCache) showError(getString(R.string.about_error_parse));
        } catch (Exception e) {
            Log.e("AboutTeamActivity", "Unexpected error", e);
            if (!fromCache) showError(getString(R.string.about_error_parse));
        }
    }

    private void saveDataLocally(String jsonData) {
        prefs.edit()
                .putString(KEY_DATA, jsonData)
                .putLong(KEY_UPDATED, System.currentTimeMillis())
                .apply();
    }

    private void updateSubtitle() {
        long updated = prefs.getLong(KEY_UPDATED, 0L);
        if (updated <= 0) {
            toolbar.setSubtitle(null);
            return;
        }
        toolbar.setSubtitle(getString(R.string.about_updated_on, formatDate(updated)));
    }

    private static String formatDate(long millis) {
        return new SimpleDateFormat("dd MMM, h:mm a", Locale.getDefault()).format(new Date(millis));
    }

    private String lastUpdatedText() {
        return formatDate(System.currentTimeMillis());
    }

    // ------------------------------------------------------------------ states

    private void showLoading() {
        loadingView.setVisibility(View.VISIBLE);
        loadingTitle.setText(StringResourceManager.a().a((Context) this, R.string.ui_loading_team_data));
        loadingDescription.setText(StringResourceManager.a().a((Context) this, R.string.ui_fetching_latest_information));
        retry.setVisibility(View.GONE);
        fab.hide();
    }

    private void hideLoading() {
        loadingView.setVisibility(View.GONE);
        retry.setVisibility(View.GONE);
    }

    private void showError(String message) {
        loadingView.setVisibility(View.VISIBLE);
        loadingTitle.setText(StringResourceManager.a().a((Context) this, R.string.ui_oops_something_went_wrong));
        loadingDescription.setText(message);
        retry.setVisibility(View.VISIBLE);
        fab.hide();
    }

    private void updateEmptyStates() {
        if (teamEmpty != null) {
            teamEmpty.setVisibility(teamAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
        }
        if (changeLogEmpty != null) {
            changeLogEmpty.setVisibility(changeLogAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
        }
    }

    // ------------------------------------------------------------------ discord

    private void openDiscordInvite() {
        if (discordInviteLink == null || discordInviteLink.length() == 0) {
            showMessage(getString(R.string.about_discord_unavailable));
            return;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(discordInviteLink)));
        } catch (Exception e) {
            copyInvite();
        }
    }

    private void copyInvite() {
        if (discordInviteLink == null || discordInviteLink.length() == 0) {
            showMessage(getString(R.string.about_invite_missing));
            return;
        }
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) throw new IllegalStateException("no clipboard");
            cm.setPrimaryClip(ClipData.newPlainText("Discord invite", discordInviteLink));
            showMessage(getString(R.string.about_invite_copied));
        } catch (Exception e) {
            showMessage(getString(R.string.about_invite_missing));
        }
    }

    // ------------------------------------------------------------------ pager

    private class AboutPagerAdapter extends PagerAdapter {

        @Override
        public int getCount() {
            return 3;
        }

        @Override
        public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
            return view == object;
        }

        @NonNull
        @Override
        public Object instantiateItem(@NonNull ViewGroup container, int position) {
            LayoutInflater inflater = getLayoutInflater();
            View page;
            if (position == PAGE_TEAM) {
                page = inflater.inflate(R.layout.about_page_team, container, false);
                RecyclerView recycler = page.findViewById(R.id.recycler_team);
                recycler.setLayoutManager(new LinearLayoutManager(AboutTeamActivity.this));
                recycler.setAdapter(teamAdapter);
                recycler.addOnScrollListener(scrollListener);
                teamEmpty = page.findViewById(R.id.empty_state);
                teamEmpty.setVisibility(teamAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
            } else if (position == PAGE_CHANGELOG) {
                page = inflater.inflate(R.layout.about_page_changelog, container, false);
                RecyclerView recycler = page.findViewById(R.id.recycler_changelog);
                recycler.setLayoutManager(new LinearLayoutManager(AboutTeamActivity.this));
                recycler.setAdapter(changeLogAdapter);
                recycler.addOnScrollListener(scrollListener);
                changeLogEmpty = page.findViewById(R.id.empty_state);
                changeLogEmpty.setVisibility(changeLogAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
                setupFilterChips(page);
            } else {
                page = inflater.inflate(R.layout.about_page_major, container, false);
                TextView text = page.findViewById(R.id.tv_major_changes);
                text.setText(StringResourceManager.a().a((Context) AboutTeamActivity.this,
                        R.string.ui_major_changes_to_blacklogics_will_appear));
            }
            container.addView(page);
            return page;
        }

        @Override
        public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
            container.removeView((View) object);
        }

        @Override
        public CharSequence getPageTitle(int position) {
            if (position == PAGE_TEAM) return getString(R.string.about_tab_team);
            if (position == PAGE_CHANGELOG) return getString(R.string.about_tab_changelog);
            return getString(R.string.about_tab_major);
        }
    }

    private void setupFilterChips(View page) {
        ChipGroup group = page.findViewById(R.id.chip_group);
        group.setOnCheckedChangeListener(new ChipGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(ChipGroup g, int checkedId) {
                if (checkedId == R.id.chip_official) currentFilter = FILTER_OFFICIAL;
                else if (checkedId == R.id.chip_beta) currentFilter = FILTER_BETA;
                else currentFilter = FILTER_ALL;
                changeLogAdapter.setFilter(currentFilter);
                updateEmptyStates();
            }
        });
    }

    private final RecyclerView.OnScrollListener scrollListener = new RecyclerView.OnScrollListener() {
        @Override
        public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
            if (dy > 8) fab.shrink();
            else if (dy < -8) fab.extend();
        }
    };

    // ------------------------------------------------------------------ adapters

    private void loadImage(ImageView imageView, String url) {
        Glide.with(getApplicationContext())
                .load(url)
                .placeholder(R.drawable.ic_user)
                .error(R.drawable.ic_user)
                .into(imageView);
    }

    private class TeamAdapter extends RecyclerView.Adapter<TeamAdapter.VH> {

        private final List<TeamMember> items = new ArrayList<TeamMember>();

        void setItems(List<TeamMember> source) {
            items.clear();
            if (source != null) {
                for (Object obj : source) {
                    if (obj instanceof TeamMember) items.add((TeamMember) obj);
                }
            }
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.about_moddersview, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            TeamMember member = items.get(position);

            if (member.isTitle()) {
                holder.title.setText(member.getTitle());
                holder.title.setVisibility(View.VISIBLE);
            } else {
                holder.title.setVisibility(View.GONE);
            }

            loadImage(holder.avatar, member.getImageUrl());
            holder.name.setText(member.getName());
            holder.description.setText(member.getDescription());

            boolean main = member.isMainModder();
            int accent = MaterialColors.getColor(holder.sideBar,
                    main ? com.google.android.material.R.attr.colorPrimary
                            : com.google.android.material.R.attr.colorTertiary,
                    0xff008dcd);
            int container = MaterialColors.getColor(holder.avatarCard,
                    main ? com.google.android.material.R.attr.colorPrimaryContainer
                            : com.google.android.material.R.attr.colorTertiaryContainer,
                    0xffcfe9ff);
            holder.sideBar.setBackgroundColor(accent);
            holder.avatarCard.setCardBackgroundColor(container);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class VH extends RecyclerView.ViewHolder {
            final TextView title;
            final TextView name;
            final TextView description;
            final View sideBar;
            final ImageView avatar;
            final MaterialCardView avatarCard;

            VH(View v) {
                super(v);
                title = v.findViewById(R.id.tv_title);
                name = v.findViewById(R.id.tv_user_name);
                description = v.findViewById(R.id.tv_description);
                sideBar = v.findViewById(R.id.view_leftline);
                avatar = v.findViewById(R.id.img_user_icon);
                avatarCard = v.findViewById(R.id.card_avatar);
            }
        }
    }

    private class ChangeLogAdapter extends RecyclerView.Adapter<ChangeLogAdapter.VH> {

        private final List<ChangeLogItem> all = new ArrayList<ChangeLogItem>();
        private final List<ChangeLogItem> visible = new ArrayList<ChangeLogItem>();

        void setItems(List<ChangeLogItem> source) {
            all.clear();
            if (source != null) {
                for (Object obj : source) {
                    if (obj instanceof ChangeLogItem) all.add((ChangeLogItem) obj);
                }
            }
            rebuild();
        }

        void setFilter(int filter) {
            currentFilter = filter;
            rebuild();
        }

        private void rebuild() {
            visible.clear();
            for (int i = 0; i < all.size(); i++) {
                ChangeLogItem item = all.get(i);
                if (currentFilter == FILTER_OFFICIAL && item.isBeta()) continue;
                if (currentFilter == FILTER_BETA && !item.isBeta()) continue;
                visible.add(item);
            }
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.about_changelog, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull final VH holder, int position) {
            final ChangeLogItem item = visible.get(position);

            boolean section = item.isTitle();
            holder.section.setVisibility(section ? View.VISIBLE : View.GONE);
            holder.section.setText(item.getTitle());

            holder.logTitle.setVisibility(section ? View.GONE : View.VISIBLE);
            holder.logTitle.setText(item.getTitle());

            holder.variant.setText(item.isBeta()
                    ? getString(R.string.about_variant_beta)
                    : getString(R.string.about_variant_official));

            if (item.getReleaseDate() > 0) {
                holder.releaseNote.setVisibility(View.VISIBLE);
                String date = new SimpleDateFormat("yyyy-MM-dd", Locale.US)
                        .format(new Date(item.getReleaseDate()));
                holder.releaseNote.setText(
                        StringResourceManager.a().a((Context) AboutTeamActivity.this,
                                R.string.ui_released_on, date));
            } else {
                holder.releaseNote.setVisibility(View.GONE);
            }

            holder.description.setText(item.getDescription());
            Linkify.addLinks(holder.description, Linkify.WEB_URLS);

            final boolean expanded = item.isShowingAdditionalInfo();
            applyExpanded(holder, expanded);

            holder.card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean next = !item.isShowingAdditionalInfo();
                    item.setShowingAdditionalInfo(next);
                    applyExpanded(holder, next);
                }
            });

            int accent = MaterialColors.getColor(holder.sideBar,
                    item.isBeta() ? com.google.android.material.R.attr.colorTertiary
                            : com.google.android.material.R.attr.colorPrimary,
                    0xff008dcd);
            holder.sideBar.setBackgroundColor(accent);
        }

        private void applyExpanded(VH holder, boolean expanded) {
            holder.description.setVisibility(expanded ? View.VISIBLE : View.GONE);
            holder.divider.setVisibility(expanded ? View.VISIBLE : View.GONE);
            holder.arrow.setRotation(expanded ? 0 : 180);
        }

        @Override
        public int getItemCount() {
            return visible.size();
        }

        class VH extends RecyclerView.ViewHolder {
            final TextView section;
            final TextView logTitle;
            final TextView variant;
            final TextView releaseNote;
            final TextView description;
            final View sideBar;
            final View divider;
            final ImageView arrow;
            final MaterialCardView card;

            VH(View v) {
                super(v);
                section = v.findViewById(R.id.tv_section);
                logTitle = v.findViewById(R.id.tv_log_title);
                variant = v.findViewById(R.id.tv_variant);
                releaseNote = v.findViewById(R.id.tv_release_note);
                description = v.findViewById(R.id.tv_sub_title);
                sideBar = v.findViewById(R.id.view_leftline);
                divider = v.findViewById(R.id.view_divider);
                arrow = v.findViewById(R.id.ic_arrow);
                card = v.findViewById(R.id.card);
            }
        }
    }

    // ------------------------------------------------------------------ network

    private class FetchTeamDataTask extends AsyncTask<String, Void, String> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            if (!cacheShown) showLoading();
        }

        @Override
        protected String doInBackground(String... urls) {
            if (urls.length == 0 || urls[0] == null) return null;

            HttpURLConnection connection = null;
            BufferedReader reader = null;
            try {
                URL url = new URL(urls[0]);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                connection.connect();

                if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    StringBuilder builder = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        builder.append(line).append("\n");
                    }
                    return builder.toString();
                }
                Log.e("FetchTeamDataTask", "HTTP error: " + connection.getResponseCode());
            } catch (IOException e) {
                Log.e("FetchTeamDataTask", "Error fetching data", e);
            } finally {
                if (connection != null) connection.disconnect();
                if (reader != null) {
                    try {
                        reader.close();
                    } catch (IOException e) {
                        Log.e("FetchTeamDataTask", "Error closing reader", e);
                    }
                }
            }
            return null;
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            if (isFinishing() || isDestroyed()) return;

            if (result != null && result.length() > 0) {
                parseAndDisplayData(result, false);
            } else if (cacheShown) {
                hideLoading();
                showMessage(getString(R.string.about_offline));
                if (pager.getCurrentItem() != PAGE_MAJOR) fab.show();
            } else {
                showError(getString(R.string.about_error_fetch));
            }
        }
    }

    // ------------------------------------------------------------------ helpers

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private void showMessage(String message) {
        if (message == null) return;
        if (isFinishing() || isDestroyed() || root == null) return;
        Snackbar.make(root, message, Snackbar.LENGTH_SHORT).show();
    }
}
