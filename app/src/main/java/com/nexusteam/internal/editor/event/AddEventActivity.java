package com.nexusteam.internal.editor.event;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Pair;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.transition.TransitionManager;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.lib.language.LanguageManager;
import com.nexusteam.internal.BlockMakerLayout;
import com.nexusteam.internal.StringResourceManager;
import com.nexusteam.internal.beans.ComponentBean;
import com.nexusteam.internal.beans.CustomEventBean;
import com.nexusteam.internal.beans.EventBean;
import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.internal.beans.TutorialStepBean;
import com.nexusteam.internal.beans.ViewBean;
import com.nexusteam.internal.editor.LogicListFragment;
import com.nexusteam.internal.ex;
import com.nexusteam.internal.ke;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.ma;
import com.nexusteam.internal.manager.EventManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;

/**
 * "Add event" screen opened from the Logic tab's FAB (Material 3).
 *
 * Top    = category chips (Activity / View / Component / Drawer / More block) with the number of
 *          events still available in each,
 * Center = available events of the selected category (searchable) or the more block editor,
 * Bottom = preview of the checked events + Cancel / Add.
 *
 * Intent extras and the result contract are unchanged: "sc_id", "project_file", "category_index";
 * RESULT_OK after events (or a new more block) were saved, RESULT_CANCELED otherwise.
 *
 * Theme: @style/Theme.AppCompatManager (Material 3 DayNight, NoActionBar) in the manifest.
 * Java 7 source level, AndroidX, no lambdas.
 *
 * Internal (obfuscated) classes used here, inferred from usage:
 *   ma  - per-project data store: ma.a(scId) = view/event/block store (lw)
 *   ex  - event metadata helper (available event names for a view/component class)
 *   ki  - UI helpers (click debounce)
 *   kq  - string/translation manager
 *   ke  - toast helper (a = normal, b = error) - kept for the "event added" toast because the
 *         screen closes right after it
 */
public class AddEventActivity extends AppCompatActivity implements View.OnClickListener {

    private static final boolean USE_DYNAMIC_COLORS = true;

    // Category indexes - keys of eventsByCategory and the initial tab.
    private static final int CATEGORY_ACTIVITY = 0;
    private static final int CATEGORY_VIEW = 1;
    private static final int CATEGORY_COMPONENT = 2;
    private static final int CATEGORY_DRAWER = 3;
    private static final int CATEGORY_MORE_BLOCK = 4;
    private static final int CATEGORY_COUNT = 5;

    // EventBean.eventType values.
    private static final int EVENT_TYPE_VIEW = 1;
    private static final int EVENT_TYPE_COMPONENT = 2;
    private static final int EVENT_TYPE_ACTIVITY = 3;
    private static final int EVENT_TYPE_DRAWER = 4;
    private static final int EVENT_TYPE_MORE_BLOCK = 5;

    // Activity options bit flags.
    private static final int OPTION_DRAWER = 4;
    private static final int OPTION_FAB = 8;

    private String scId;
    private ProjectFileBean projectFile;

    private EventAdapter eventAdapter;
    private SelectedEventAdapter selectedAdapter;

    private View container;
    private View bottomBar;
    private AppBarLayout appBar;
    private MaterialToolbar toolbar;
    private ChipGroup categoryChips;
    private final Chip[] categoryChipViews = new Chip[CATEGORY_COUNT];
    private TextInputLayout searchLayout;
    private RecyclerView eventList;
    private RecyclerView selectedList;
    private ScrollView moreBlockLayout;
    private TextView emptyMessage;

    private MaterialButton addButton;
    private MaterialButton cancelButton;

    private HashMap<Integer, ArrayList<EventBean>> eventsByCategory;
    private ArrayList<EventBean> moreBlockEvents;
    private ArrayList<EventBean> viewEvents;
    private ArrayList<EventBean> componentEvents;
    private ArrayList<EventBean> activityEvents;
    private ArrayList<EventBean> drawerEvents;

    /** Events currently checked by the user. */
    private ArrayList<EventBean> selectedEvents;

    private int selectedCategory = -1;
    private String eventQuery = "";
    private boolean selectedPanelHidden = true;
    private boolean fadedIn;
    private int initialCategory;
    private BlockMakerLayout moreBlockEditor;

    private int cSurfaceHigh;
    private int cSelected;

    // ------------------------------------------------------------------
    // Lifecycle
    // ------------------------------------------------------------------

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

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.logic_popup_add_event_m3);

        cSurfaceHigh = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorSurfaceContainerHigh, 0xFFECE6F0);
        cSelected = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorSecondaryContainer, 0xFFE8DEF8);

        Intent intent = getIntent();
        if (savedInstanceState == null) {
            scId = intent.getStringExtra("sc_id");
            projectFile = intent.getParcelableExtra("project_file");
            initialCategory = intent.getIntExtra("category_index", 0);
        } else {
            scId = savedInstanceState.getString("sc_id");
            projectFile = savedInstanceState.getParcelable("project_file");
            initialCategory = savedInstanceState.getInt("category_index");
        }

        container = findViewById(R.id.container);
        bottomBar = findViewById(R.id.bottom_bar);
        appBar = findViewById(R.id.app_bar);
        toolbar = findViewById(R.id.toolbar);
        categoryChips = findViewById(R.id.category_chips);
        searchLayout = findViewById(R.id.event_search_layout);
        eventList = findViewById(R.id.event_list);
        selectedList = findViewById(R.id.events_preview);
        addButton = findViewById(R.id.add_button);
        cancelButton = findViewById(R.id.cancel_button);
        emptyMessage = findViewById(R.id.empty_message);
        moreBlockLayout = findViewById(R.id.moreblock_layout);

        setupToolbar();
        setupInsets();

        moreBlockEditor = new BlockMakerLayout(this);
        moreBlockLayout.addView(moreBlockEditor);
        moreBlockLayout.setVisibility(View.GONE);

        addButton.setOnClickListener(this);
        cancelButton.setOnClickListener(this);

        eventsByCategory = new HashMap<Integer, ArrayList<EventBean>>();
        moreBlockEvents = new ArrayList<EventBean>();
        viewEvents = new ArrayList<EventBean>();
        componentEvents = new ArrayList<EventBean>();
        activityEvents = new ArrayList<EventBean>();
        drawerEvents = new ArrayList<EventBean>();
        eventsByCategory.put(CATEGORY_ACTIVITY, activityEvents);
        eventsByCategory.put(CATEGORY_VIEW, viewEvents);
        eventsByCategory.put(CATEGORY_COMPONENT, componentEvents);
        eventsByCategory.put(CATEGORY_DRAWER, drawerEvents);
        eventsByCategory.put(CATEGORY_MORE_BLOCK, moreBlockEvents);

        eventList.setHasFixedSize(true);
        eventList.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        eventAdapter = new EventAdapter();
        eventList.setAdapter(eventAdapter);

        selectedList.setHasFixedSize(true);
        selectedAdapter = new SelectedEventAdapter();
        selectedList.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        selectedList.setAdapter(selectedAdapter);

        selectedPanelHidden = true;
        selectedList.setVisibility(View.GONE);
        emptyMessage.setVisibility(View.GONE);
        selectedEvents = new ArrayList<EventBean>();

        buildCategoryChips();

        TextInputEditText searchEdit = findViewById(R.id.event_search);
        searchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                eventQuery = s.toString().trim().toLowerCase(Locale.ROOT);
                if (selectedCategory != CATEGORY_MORE_BLOCK && selectedCategory >= 0) {
                    eventAdapter.filter();
                    eventAdapter.notifyDataSetChanged();
                }
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleBack();
            }
        });

        updateAddButton();
        overridePendingTransition(R.anim.ani_fade_in, R.anim.ani_fade_out);
    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        cancelButton.setText(kq.a().a(this, R.string.common_word_cancel));
        emptyMessage.setText(kq.a().a(this, R.string.event_message_no_avail_events));
        moreBlockEditor.setFuncNameValidator(ma.a(scId).b(projectFile));
        updateAddButton();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putString("sc_id", scId);
        outState.putParcelable("project_file", projectFile);
        outState.putInt("category_index", initialCategory);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!fadedIn) {
            fadedIn = true;
            container.setAlpha(0.0f);
            container.animate().alpha(1.0f).setDuration(300L).start();
        }
        if (projectFile != null) {
            loadAvailableEvents();
        }
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.ani_fade_in, R.anim.ani_fade_out);
    }

    private void setupToolbar() {
        toolbar.inflateMenu(R.menu.add_event_menu);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleBack();
            }
        });
        toolbar.setOnMenuItemClickListener(new androidx.appcompat.widget.Toolbar.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.ae_action_select_all) {
                    selectAllShown();
                } else if (id == R.id.ae_action_clear) {
                    clearSelection();
                } else {
                    return false;
                }
                return true;
            }
        });
    }

    private void setupInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(container, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v,
                                                          @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
                appBar.setPadding(0, sb.top, 0, 0);
                container.setPadding(sb.left, 0, sb.right, Math.max(sb.bottom, ime.bottom));
                return insets;
            }
        });
    }

    private void handleBack() {
        boolean hasWork = selectedEvents.size() > 0 || !moreBlockEditor.isEmpty();
        if (!hasWork) {
            setResult(RESULT_CANCELED);
            finish();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.ae_discard_title)
                .setMessage(R.string.ae_discard_message)
                .setNegativeButton(R.string.ae_keep_editing, null)
                .setPositiveButton(R.string.ae_discard, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        setResult(RESULT_CANCELED);
                        finish();
                    }
                })
                .show();
    }

    // ------------------------------------------------------------------
    // Categories
    // ------------------------------------------------------------------

    private void buildCategoryChips() {
        for (int i = 0; i < CATEGORY_COUNT; i++) {
            final int category = i;
            Chip chip = (Chip) getLayoutInflater()
                    .inflate(R.layout.logic_add_event_category_chip, categoryChips, false);
            chip.setId(View.generateViewId());
            chip.setText(LogicListFragment.getCategoryName(getApplicationContext(), i));
            chip.setChipIconResource(LogicListFragment.getCategoryIcon(i));
            chip.setChipIconTint(null);          // keep the coloured category icons
            chip.setChipIconVisible(true);
            chip.setCheckedIconVisible(false);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (category != selectedCategory) {
                        selectCategory(category);
                    }
                }
            });
            categoryChips.addView(chip);
            categoryChipViews[i] = chip;
        }
    }

    private void selectCategory(int category) {
        selectedCategory = category;
        categoryChips.check(categoryChipViews[category].getId());
        toolbar.setSubtitle(LogicListFragment.getCategoryName(getApplicationContext(), category));
        boolean moreBlock = category == CATEGORY_MORE_BLOCK;
        searchLayout.setVisibility(moreBlock ? View.GONE : View.VISIBLE);
        if (moreBlock) {
            moreBlockLayout.setVisibility(View.VISIBLE);
            emptyMessage.setVisibility(View.GONE);
            eventList.setVisibility(View.GONE);
        } else {
            moreBlockLayout.setVisibility(View.GONE);
            eventList.setVisibility(View.VISIBLE);
            eventAdapter.setItems(eventsByCategory.get(category));
            eventAdapter.notifyDataSetChanged();
        }
    }

    /** "View 12" style label: how many events of that category can still be added. */
    private void updateChipCounts() {
        for (int i = 0; i < CATEGORY_COUNT; i++) {
            String name = LogicListFragment.getCategoryName(getApplicationContext(), i);
            ArrayList<EventBean> list = eventsByCategory.get(i);
            categoryChipViews[i].setText(i == CATEGORY_MORE_BLOCK || list.size() == 0
                    ? name : name + " \u00B7 " + list.size());
        }
    }

    // ------------------------------------------------------------------
    // Available-events loading
    // ------------------------------------------------------------------

    /**
     * Populates the category lists with every event that is not already saved
     * for the current project file.
     *
     * Activity tab sources names from {@link ex#a()} which includes:
     *   - Imports              -> user-defined Java imports (palette: importStatement / addSourceDirectly)
     *   - Lifecycle            -> onBackPressed, onStart, onResume, ...
     *   - Results / system     -> onActivityResult, onRequestPermissionsResult, ...
     *   - Menu / memory        -> onCreateOptionsMenu, onTrimMemory, ...
     *
     * initializeLogic is NOT listed here; LogicListFragment always pins it.
     */
    private void loadAvailableEvents() {
        moreBlockEvents.clear();
        activityEvents.clear();
        componentEvents.clear();
        drawerEvents.clear();
        viewEvents.clear();
        selectedEvents.clear();

        String javaName = projectFile.getJavaName();
        String xmlName = projectFile.getXmlName();

        // --- Activity-level events (built-in from ex.a()) ---
        for (String eventName : ex.a()) {
            if (eventName == null || eventName.length() == 0) continue;
            if (!isEventSaved(EVENT_TYPE_ACTIVITY, null, eventName)) {
                activityEvents.add(new EventBean(
                        EVENT_TYPE_ACTIVITY,
                        0,
                        eventName,
                        eventName
                ));
            }
        }

        // --- Custom events from events.json (EventManager, same folder as component.json) ---
        try {
            EventManager.getInstance().refresh();
            for (CustomEventBean custom : EventManager.getInstance().getActivityEvents()) {
                if (custom == null || custom.name == null || custom.name.length() == 0) continue;
                if (isEventSaved(EVENT_TYPE_ACTIVITY, null, custom.name)) continue;
                boolean listed = false;
                for (EventBean existing : activityEvents) {
                    if (custom.name.equals(existing.eventName)) { listed = true; break; }
                }
                if (listed) continue;
                activityEvents.add(new EventBean(
                        EVENT_TYPE_ACTIVITY,
                        0,
                        custom.name,
                        custom.name
                ));
            }
        } catch (Throwable t) {
            t.printStackTrace();
        }

        // --- View events ---
        ArrayList<ViewBean> views = ma.a(scId).a(xmlName);
        if (views != null) {
            for (ViewBean view : views) {
                addViewEvents(view);
            }
        }

        // --- Component events ---
        ArrayList<ComponentBean> components = ma.a(scId).k(javaName);
        if (components != null) {
            for (ComponentBean component : components) {
                String[] eventNames = ex.b(component.getClassInfo());
                if (eventNames == null) continue;
                for (String eventName : eventNames) {
                    if (!isEventSaved(EVENT_TYPE_COMPONENT, component.componentId, eventName)) {
                        componentEvents.add(new EventBean(EVENT_TYPE_COMPONENT, component.type, component.componentId, eventName));
                    }
                }
            }
        }

        // --- FAB events (only when the activity has a FAB) ---
        if (projectFile.hasActivityOption(OPTION_FAB)) {
            ViewBean fab = ma.a(scId).d(xmlName);
            if (fab != null) {
                addViewEvents(fab);
            }
        }

        // --- Drawer events (only when the activity has a drawer) ---
        if (projectFile.hasActivityOption(OPTION_DRAWER)) {
            ArrayList<ViewBean> drawerViews = ma.a(scId).a(projectFile.getDrawerXmlName());
            if (drawerViews != null) {
                for (ViewBean view : drawerViews) {
                    String[] eventNames = ex.a(view.getClassInfo());
                    if (eventNames == null) continue;
                    for (String eventName : eventNames) {
                        if (!isEventSaved(EVENT_TYPE_DRAWER, view.id, eventName)) {
                            drawerEvents.add(new EventBean(EVENT_TYPE_DRAWER, view.type, view.id, eventName));
                        }
                    }
                }
            }
        }

        // The checked events were cleared above: bring the preview panel in line.
        selectedAdapter.notifyDataSetChanged();
        updateSelectedPanel();
        updateAddButton();
        updateChipCounts();

        // First open: pick the category passed in the intent. Later: refresh the shown list.
        if (selectedCategory == -1) {
            selectCategory(initialCategory);
        } else if (selectedCategory != CATEGORY_MORE_BLOCK) {
            eventAdapter.setItems(eventsByCategory.get(selectedCategory));
            eventAdapter.notifyDataSetChanged();
        }
    }

    /** Adds the events of one view (or FAB) that are not saved yet. */
    private void addViewEvents(ViewBean view) {
        String[] eventNames = ex.a(view.getClassInfo());
        if (eventNames != null) {
            for (String eventName : eventNames) {
                boolean alreadyHandled = false;
                if ("onBindCustomView".equals(eventName)
                        && view.type == 9
                        && ("".equals(view.customView) || "none".equals(view.customView))) {
                    alreadyHandled = true;
                }
                if (!alreadyHandled && !isEventSaved(EVENT_TYPE_VIEW, view.id, eventName)) {
                    viewEvents.add(new EventBean(EVENT_TYPE_VIEW, view.type, view.id, eventName));
                }
            }
        }
        // events.json: var matches view type (WebView, ScrollView, ...)
        try {
            String typeName = ViewBean.getViewTypeName(view.type);
            if (typeName != null) {
                for (CustomEventBean custom : EventManager.getInstance().getEventsForVar(typeName)) {
                    if (custom == null || custom.name == null) continue;
                    if (!isEventSaved(EVENT_TYPE_VIEW, view.id, custom.name)) {
                        viewEvents.add(new EventBean(EVENT_TYPE_VIEW, view.type, view.id, custom.name));
                    }
                }
            }
        } catch (Throwable ignore) {}
    }

    /**
     * True when an event with the same type + target + name is already saved for this file.
     * Activity events (Imports, onResume, ...): match by eventName only.
     */
    private boolean isEventSaved(int eventType, String targetId, String eventName) {
        ArrayList<EventBean> savedList = ma.a(scId).j(projectFile.getJavaName());
        if (savedList == null) return false;
        Iterator<EventBean> it = savedList.iterator();
        while (it.hasNext()) {
            EventBean saved = it.next();
            if (saved.eventType != eventType) continue;
            // Activity / more-block style: identity is the event name
            if (eventType == EVENT_TYPE_ACTIVITY || targetId == null) {
                if (eventName != null && eventName.equals(saved.eventName)) return true;
                continue;
            }
            if (targetId.equals(saved.targetId) && eventName.equals(saved.eventName)) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------
    // Selection
    // ------------------------------------------------------------------

    private void toggleEvent(EventBean event) {
        if (event.isSelected) {
            event.isSelected = false;
            int index = selectedEvents.indexOf(event);
            selectedEvents.remove(event);
            if (index >= 0) {
                selectedAdapter.notifyItemRemoved(index);
            }
        } else {
            event.isSelected = true;
            selectedEvents.add(event);
            selectedAdapter.notifyItemInserted(selectedEvents.size() - 1);
        }
        updateSelectedPanel();
        updateAddButton();
    }

    private void selectAllShown() {
        if (selectedCategory == CATEGORY_MORE_BLOCK) {
            return;
        }
        for (EventBean event : eventAdapter.items) {
            if (!event.isSelected) {
                event.isSelected = true;
                selectedEvents.add(event);
            }
        }
        selectedAdapter.notifyDataSetChanged();
        eventAdapter.notifyDataSetChanged();
        updateSelectedPanel();
        updateAddButton();
    }

    private void clearSelection() {
        for (EventBean event : selectedEvents) {
            event.isSelected = false;
        }
        selectedEvents.clear();
        selectedAdapter.notifyDataSetChanged();
        eventAdapter.notifyDataSetChanged();
        updateSelectedPanel();
        updateAddButton();
    }

    private void updateSelectedPanel() {
        boolean show = selectedEvents.size() > 0;
        if (show == !selectedPanelHidden) {
            return;
        }
        selectedPanelHidden = !show;
        TransitionManager.beginDelayedTransition((ViewGroup) bottomBar);
        selectedList.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void updateAddButton() {
        String add = kq.a().a(this, R.string.common_word_add);
        addButton.setText(selectedEvents != null && selectedEvents.size() > 0
                ? add + " (" + selectedEvents.size() + ")" : add);
    }

    // ------------------------------------------------------------------
    // Add / cancel
    // ------------------------------------------------------------------

    @Override
    public void onClick(View view) {
        if (ki.a()) {
            return;
        }
        int id = view.getId();
        if (id == R.id.cancel_button) {
            setResult(RESULT_CANCELED);
            finish();
            return;
        }
        if (id != R.id.add_button) {
            return;
        }

        // "Add" can mean: add a new more block, or add the checked events.
        if (selectedEvents.size() == 0 && moreBlockEditor.isEmpty()) {
            snack(getString(R.string.ae_nothing_selected));
            return;
        }
        if (!moreBlockEditor.isEmpty()) {
            if (!moreBlockEditor.isValid()) {
                // Switch to the "More block" tab so the user can finish the block.
                selectCategory(CATEGORY_MORE_BLOCK);
                snack(getString(R.string.ae_finish_block));
                return;
            }
            Pair<String, String> blockInfo = moreBlockEditor.getBlockInformation();
            ma.a(scId).c(projectFile.getJavaName(), blockInfo.first, blockInfo.second);
        }

        for (EventBean event : selectedEvents) {
            ma.a(scId).a(projectFile.getJavaName(), event);
        }
        if (selectedEvents.size() == 1) {
            ke.a(getApplicationContext(), kq.a().a(getApplicationContext(), R.string.event_message_new_event), 0).show();
        } else if (selectedEvents.size() > 1) {
            ke.a(getApplicationContext(), kq.a().a(getApplicationContext(), R.string.event_message_new_events), 0).show();
        }
        ma.a(scId).c();
        setResult(RESULT_OK);
        finish();
    }

    private void snack(String message) {
        Snackbar.make(container, message, Snackbar.LENGTH_SHORT).setAnchorView(bottomBar).show();
    }

    // ------------------------------------------------------------------
    // Center: available events of the selected category
    // ------------------------------------------------------------------

    private String eventLabel(EventBean event) {
        // Prefer events.json headerSpec so custom event specs show in the list
        String label = null;
        try {
            label = EventManager.getDisplayLabel(event.eventName);
        } catch (Throwable ignore) {}
        if (label == null || label.length() == 0) {
            label = ex.a(event.eventName, getApplicationContext());
        }
        if (label == null || label.length() == 0) {
            label = event.eventName;
        }
        return label;
    }

    private boolean matchesQuery(EventBean event) {
        if (eventQuery.length() == 0) {
            return true;
        }
        return contains(event.targetId) || contains(event.eventName) || contains(eventLabel(event));
    }

    private boolean contains(String text) {
        return text != null && text.toLowerCase(Locale.ROOT).contains(eventQuery);
    }

    class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

        int selectedPosition = -1;
        /** The events of the selected category (the very list stored in eventsByCategory). */
        ArrayList<EventBean> source = new ArrayList<EventBean>();
        /** What is shown: source filtered by the search text. */
        ArrayList<EventBean> items = new ArrayList<EventBean>();

        public void setItems(ArrayList<EventBean> events) {
            source = events;
            filter();
        }

        void filter() {
            ArrayList<EventBean> visible = new ArrayList<EventBean>();
            for (EventBean event : source) {
                if (matchesQuery(event)) {
                    visible.add(event);
                }
            }
            items = visible;
            if (items.size() == 0) {
                emptyMessage.setVisibility(View.VISIBLE);
                emptyMessage.setText(source.size() == 0
                        ? kq.a().a(AddEventActivity.this, R.string.event_message_no_avail_events)
                        : getString(R.string.ae_no_matches));
            } else {
                emptyMessage.setVisibility(View.GONE);
                eventList.setVisibility(View.VISIBLE);
            }
        }

        @Override
        public EventViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new EventViewHolder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.fr_logic_list_item_addevent_m3, parent, false));
        }

        @Override
        public void onBindViewHolder(EventViewHolder holder, int position) {
            EventBean event = items.get(position);

            holder.preview.setVisibility(View.VISIBLE);
            holder.targetType.setVisibility(View.VISIBLE);
            holder.preview.setImageResource(ex.b(event.eventName));
            holder.icon.setImageResource(EventBean.getEventIconResource(event.eventType, event.targetType));

            if (event.eventType == EVENT_TYPE_ACTIVITY) {
                holder.targetType.setText(StringResourceManager.a().a(AddEventActivity.this, R.string.ui_activity));
                holder.preview.setVisibility(View.GONE);
            } else if (event.eventType == EVENT_TYPE_VIEW || event.eventType == EVENT_TYPE_DRAWER) {
                holder.targetType.setText(ViewBean.getViewTypeName(event.targetType));
            } else if (event.eventType == EVENT_TYPE_COMPONENT) {
                holder.targetType.setText(ComponentBean.getComponentName(getApplicationContext(), event.targetType));
            } else if (event.eventType == EVENT_TYPE_MORE_BLOCK) {
                holder.preview.setVisibility(View.GONE);
                holder.targetType.setVisibility(View.GONE);
            }

            if (event.targetId.equals("_fab")) {
                holder.targetId.setText(TutorialStepBean.TARGET_ID_FAB);
            } else {
                holder.targetId.setText(event.targetId);
            }
            holder.eventName.setText(eventLabel(event));
            holder.checkBox.setChecked(event.isSelected);
            holder.card.setCardBackgroundColor(event.isSelected ? cSelected : cSurfaceHigh);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class EventViewHolder extends RecyclerView.ViewHolder {

            public MaterialCardView card;
            public ImageView icon;
            public ImageView preview;
            public TextView targetType;
            public TextView targetId;
            public TextView eventName;
            public MaterialCheckBox checkBox;

            public EventViewHolder(View view) {
                super(view);
                card = (MaterialCardView) view.findViewById(R.id.card);
                icon = (ImageView) view.findViewById(R.id.img_icon);
                preview = (ImageView) view.findViewById(R.id.img_preview);
                targetType = (TextView) view.findViewById(R.id.tv_target_type);
                targetId = (TextView) view.findViewById(R.id.tv_target_id);
                eventName = (TextView) view.findViewById(R.id.tv_event_name);
                checkBox = (MaterialCheckBox) view.findViewById(R.id.checkbox);

                view.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View clicked) {
                        if (ki.a()) {
                            return;
                        }
                        int position = getAdapterPosition();
                        if (position < 0 || position >= items.size()) {
                            return;
                        }
                        EventAdapter.this.selectedPosition = position;
                        toggleEvent(items.get(position));
                        notifyItemChanged(position);
                    }
                });
            }
        }
    }

    // ------------------------------------------------------------------
    // Bottom: preview of selected events
    // ------------------------------------------------------------------

    class SelectedEventAdapter extends RecyclerView.Adapter<SelectedEventAdapter.SelectedViewHolder> {

        @Override
        public SelectedViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new SelectedViewHolder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.fr_logic_list_preview_with_event_item, parent, false));
        }

        @Override
        public void onBindViewHolder(SelectedViewHolder holder, int position) {
            holder.eventPreviewIcon.setVisibility(View.VISIBLE);
            EventBean event = selectedEvents.get(position);
            if (event.eventType == EVENT_TYPE_ACTIVITY || event.eventType == EVENT_TYPE_MORE_BLOCK) {
                holder.eventPreviewIcon.setVisibility(View.GONE);
            }
            holder.targetIcon.setImageResource(EventBean.getEventIconResource(event.eventType, event.targetType));
            holder.eventIcon.setImageResource(ex.b(event.eventName));
        }

        @Override
        public int getItemCount() {
            return selectedEvents.size();
        }

        class SelectedViewHolder extends RecyclerView.ViewHolder {

            public LinearLayout eventPreviewIcon;
            public RelativeLayout container;
            public ImageView targetIcon;
            public ImageView eventIcon;

            public SelectedViewHolder(View view) {
                super(view);
                container = (RelativeLayout) view.findViewById(R.id.container);
                targetIcon = (ImageView) view.findViewById(R.id.img_icon);
                eventIcon = (ImageView) view.findViewById(R.id.img_event);
                eventPreviewIcon = (LinearLayout) view.findViewById(R.id.ll_img_event);
            }
        }
    }
}
