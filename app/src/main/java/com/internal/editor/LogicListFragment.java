package com.nexusteam.internal.editor;

import android.animation.Animator;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.os.Bundle;
import android.text.InputType;
import android.util.Pair;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;
import androidx.transition.TransitionManager;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.BlockBean;
import com.nexusteam.internal.beans.ComponentBean;
import com.nexusteam.internal.beans.EventBean;
import com.nexusteam.internal.beans.MoreBlockCollectionBean;
import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.internal.beans.ProjectResourceBean;
import com.nexusteam.internal.beans.TutorialStepBean;
import com.nexusteam.internal.beans.ViewBean;
// Obfuscated project classes (names unchanged, see the table below).
import com.nexusteam.internal.ej;
import com.nexusteam.internal.ek;
import com.nexusteam.internal.el;
import com.nexusteam.internal.em;
import com.nexusteam.internal.et;
import com.nexusteam.internal.ex;
import com.nexusteam.internal.manager.EventManager;
import com.nexusteam.internal.fc;
import com.nexusteam.internal.fe;
import com.nexusteam.internal.fm;
import com.nexusteam.internal.fo;
import com.nexusteam.internal.hc;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.kk;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.kx;
import com.nexusteam.internal.lf;
import com.nexusteam.internal.lr;
import com.nexusteam.internal.ma;
// ADJUST THESE THREE if they live in a different package in your project.
import com.nexusteam.internal.editor.event.AddEventActivity;
/*import com.nexusteam.internal.shared.moreblocks.SharedMoreBlocksListActivity;*/

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

/**
 * Logic tab of the editor: left column = categories (Activity, View, Component,
 * Drawer, More block), right column = the events of the selected category.
 *
 * Readable rewrite of the decompiled class. Java 7 source level, AndroidX.
 *
 * Material 3 UI: card rows, tonal action buttons with M3 confirm dialogs, event search, empty
 * states, Snackbars instead of toasts. All data/logic calls into the obfuscated classes are unchanged.
 *
 * Internal (obfuscated) classes used here, inferred from how they are used:
 *   ma  - per-project singleton loader: ma.a(scId) = view/event/block store (lw),
 *         ma.c(scId) = resource store (mb: images f373a, sounds b, fonts c)
 *   kq  - string/translation manager        ke  - toast helper (no longer used: Snackbars now)
 *   ki  - UI helpers (a() = click debounce, a(ctx, editText) = hide keyboard)
 *   kd  - custom dialog (replaced by MaterialAlertDialogBuilder)   kp  - layout inflater helper (unused now)
 *   kf  - view animation helpers (replaced by TransitionManager)   kk  - file copy helper
 *   lf / lr - input validators for the name field (favorite / more-block name)
 *   el  - more-block collection manager      ek / em / ej - image / sound / font collection managers
 *   ex  - event metadata (icon + description) et / kx - block spec helpers
 *   fm / fo - block views                    fk / fj - old per-event action buttons (replaced by M3 buttons)
 *   fc  - reserved-word lists                fe - project directory paths
 *   hc  - parameter class info
 */
public class LogicListFragment extends Fragment implements View.OnClickListener {

    // Category indexes (keys of eventsByCategory).
    private static final int CATEGORY_ACTIVITY = 0;
    private static final int CATEGORY_VIEW = 1;
    private static final int CATEGORY_COMPONENT = 2;
    private static final int CATEGORY_DRAWER = 3;
    private static final int CATEGORY_MORE_BLOCK = 4;

    // EventBean.eventType values.
    private static final int EVENT_TYPE_VIEW = 1;
    private static final int EVENT_TYPE_COMPONENT = 2;
    private static final int EVENT_TYPE_ACTIVITY = 3;
    private static final int EVENT_TYPE_DRAWER = 4;
    private static final int EVENT_TYPE_MORE_BLOCK = 5;

    private static final int REQUEST_ADD_EVENT = 223;
    private static final int REQUEST_SHARED_MORE_BLOCKS = 464;
    private static final String SPEC_SEPARATOR = " ";
    private static final String TYPE_DOUBLE = "d";
    /** The "explore shared more blocks" screen is commented out, so its button stays hidden. */
    private static final boolean SHARED_MORE_BLOCKS_ENABLED = false;

    // Package-private (the original fields were package-private too).
    RecyclerView categoryList;
    RecyclerView eventList;
    MoreBlockImportAdapter importAdapter;
    ArrayList<MoreBlockCollectionBean> collectionMoreBlocks;

    private ProjectFileBean projectFile;
    private CategoryAdapter categoryAdapter;
    private EventAdapter eventAdapter;
    private FloatingActionButton fab;
    private HashMap<Integer, ArrayList<EventBean>> eventsByCategory;
    private ArrayList<EventBean> moreBlockEvents;
    private ArrayList<EventBean> viewEvents;
    private ArrayList<EventBean> componentEvents;
    private ArrayList<EventBean> activityEvents;
    private ArrayList<EventBean> drawerEvents;
    private View rootView;
    private View importRow;
    private String eventQuery = "";
    private TextView noEventsText;
    private TextView importText;
    private TextView sharedText;
    private String scId;

    // Collected while importing a more block from the collection.
    private ArrayList<Pair<Integer, String>> pendingVariables;
    private ArrayList<Pair<Integer, String>> pendingLists;
    private ArrayList<ProjectResourceBean> pendingImages;
    private ArrayList<ProjectResourceBean> pendingSounds;
    private ArrayList<ProjectResourceBean> pendingFonts;

    private final kk fileUtil = new kk();

    // ------------------------------------------------------------------
    // Static helpers
    // ------------------------------------------------------------------

    public static int getCategoryIcon(int category) {
        if (category == CATEGORY_MORE_BLOCK) {
            return R.drawable.more_block_96dp;
        }
        if (category == CATEGORY_VIEW) {
            return R.drawable.multiple_devices_48;
        }
        if (category == CATEGORY_ACTIVITY) {
            return R.drawable.ic_cycle_color_48dp;
        }
        if (category == CATEGORY_DRAWER) {
            return R.drawable.ic_drawer_color_48dp;
        }
        if (category == CATEGORY_COMPONENT) {
            return R.drawable.component_96;
        }
        return 0;
    }

    public static String getCategoryName(Context context, int category) {
        if (category == CATEGORY_MORE_BLOCK) {
            return kq.a().a(context, R.string.common_word_moreblock);
        }
        if (category == CATEGORY_VIEW) {
            return kq.a().a(context, R.string.common_word_view);
        }
        if (category == CATEGORY_ACTIVITY) {
            return kq.a().a(context, R.string.common_word_activity);
        }
        if (category == CATEGORY_DRAWER) {
            return kq.a().a(context, R.string.common_word_drawer);
        }
        return category == CATEGORY_COMPONENT
                ? kq.a().a(context, R.string.common_word_component) : "";
    }

    /** @deprecated old obfuscated name, use {@link #getCategoryIcon(int)}. */
    @Deprecated
    public static int a(int category) {
        return getCategoryIcon(category);
    }

    /** @deprecated old obfuscated name, use {@link #getCategoryName(Context, int)}. */
    @Deprecated
    public static String a(Context context, int category) {
        return getCategoryName(context, category);
    }

    // ------------------------------------------------------------------
    // Fragment lifecycle
    // ------------------------------------------------------------------

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        ViewGroup root = (ViewGroup) inflater.inflate(R.layout.fr_logic_list_m3, container, false);
        bindViews(root);
        setHasOptionsMenu(true);
        if (savedInstanceState != null) {
            scId = savedInstanceState.getString("sc_id");
        } else {
            scId = getActivity().getIntent().getStringExtra("sc_id");
        }
        return root;
    }


    private void bindViews(ViewGroup root) {
        rootView = root;
        importRow = root.findViewById(R.id.import_row);
        noEventsText = (TextView) root.findViewById(R.id.tv_no_events);
        eventList = (RecyclerView) root.findViewById(R.id.event_list);
        categoryList = (RecyclerView) root.findViewById(R.id.category_list);
        fab = (FloatingActionButton) root.findViewById(R.id.fab);
        noEventsText.setVisibility(View.GONE);
        noEventsText.setText(kq.a().a(getContext(), R.string.event_message_no_events));

        eventList.setHasFixedSize(true);
        eventList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        categoryList.setHasFixedSize(true);
        categoryList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        ((SimpleItemAnimator) categoryList.getItemAnimator()).setSupportsChangeAnimations(false);

        categoryAdapter = new CategoryAdapter();
        categoryList.setAdapter(categoryAdapter);
        eventAdapter = new EventAdapter();
        eventList.setAdapter(eventAdapter);
        fab.setOnClickListener(this);

        // Hide the FAB while scrolling down, show it while scrolling up.
        eventList.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (dy > 2) {
                    if (fab.isEnabled()) {
                        fab.hide();
                    }
                } else if (dy < -2 && fab.isEnabled()) {
                    fab.show();
                }
            }
        });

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

        TextInputEditText searchEdit = (TextInputEditText) root.findViewById(R.id.event_search);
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
                eventAdapter.filter();
                eventAdapter.notifyDataSetChanged();
            }
        });

        importText = (TextView) root.findViewById(R.id.tv_import);
        importText.setText(kq.a().a(getContext(), R.string.logic_button_import_more_block));
        sharedText = (TextView) root.findViewById(R.id.tv_shared);
        sharedText.setText(kq.a().a(getContext(), R.string.logic_button_explore_shared_more_block));
        importText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showImportMoreBlockDialog();
            }
        });
        sharedText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
               /* Intent intent = new Intent(getActivity(), SharedMoreBlocksListActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivityForResult(intent, REQUEST_SHARED_MORE_BLOCKS);*/
            }
        });
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater menuInflater) {
        super.onCreateOptionsMenu(menu, menuInflater);
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        outState.putString("sc_id", scId);
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_ADD_EVENT) {
            return;
        }
        refreshEvents();
    }

    // ------------------------------------------------------------------
    // Public API (old obfuscated names kept as @Deprecated forwarders)
    // ------------------------------------------------------------------

    public void setProjectFile(ProjectFileBean projectFile) {
        this.projectFile = projectFile;
    }

    public ProjectFileBean getProjectFile() {
        return projectFile;
    }

    /** Reloads all events of the current file and refreshes both lists. */
    public void refreshEvents() {
        if (projectFile == null) {
            return;
        }
        moreBlockEvents.clear();
        viewEvents.clear();
        componentEvents.clear();
        activityEvents.clear();
        drawerEvents.clear();

        String javaName = projectFile.getJavaName();
        ArrayList<EventBean> savedEvents = ma.a(scId).j(javaName);
        Iterator<Pair<String, String>> moreBlocks = ma.a(scId).h(javaName).iterator();
        while (moreBlocks.hasNext()) {
            EventBean moreBlockEvent = new EventBean(EVENT_TYPE_MORE_BLOCK, -1, moreBlocks.next().first, "moreBlock");
            moreBlockEvent.initValue();
            moreBlockEvents.add(moreBlockEvent);
        }

        EventBean initializeLogic = new EventBean(EVENT_TYPE_ACTIVITY, -1, "onCreate", "initializeLogic");
        initializeLogic.initValue();
        activityEvents.add(initializeLogic);

        for (EventBean event : savedEvents) {
            event.initValue();
            if (event.eventType == EVENT_TYPE_VIEW) {
                viewEvents.add(event);
            } else if (event.eventType == EVENT_TYPE_COMPONENT) {
                componentEvents.add(event);
            } else if (event.eventType == EVENT_TYPE_ACTIVITY) {
                activityEvents.add(event);
            } else if (event.eventType == EVENT_TYPE_DRAWER) {
                drawerEvents.add(event);
            }
        }

        if (categoryAdapter.selectedCategory == -1) {
            eventAdapter.setItems(eventsByCategory.get(CATEGORY_ACTIVITY));
            categoryAdapter.selectedCategory = CATEGORY_ACTIVITY;
            categoryAdapter.notifyDataSetChanged();
        }
        updateImportButtons();
        if (eventAdapter != null) {
            categoryAdapter.notifyDataSetChanged();
            eventAdapter.setItems(eventsByCategory.get(categoryAdapter.selectedCategory));
            eventAdapter.notifyDataSetChanged();
        }
    }

    /** Re-initializes the display values of every event and redraws the event list. */
    public void refreshEventValues() {
        if (projectFile == null) {
            return;
        }
        for (Map.Entry<Integer, ArrayList<EventBean>> entry : eventsByCategory.entrySet()) {
            initEventValues(entry.getValue());
        }
        eventAdapter.notifyDataSetChanged();
    }

    /** @deprecated use {@link #refreshEvents()}. */
    @Deprecated
    public void a() {
        refreshEvents();
    }

    /** @deprecated use {@link #refreshEventValues()}. */
    @Deprecated
    public void b() {
        refreshEventValues();
    }

    /** @deprecated use {@link #setProjectFile(ProjectFileBean)}. */
    @Deprecated
    public void a(ProjectFileBean projectFile) {
        setProjectFile(projectFile);
    }

    /** @deprecated use {@link #getProjectFile()}. */
    @Deprecated
    public ProjectFileBean c() {
        return getProjectFile();
    }

    // ------------------------------------------------------------------
    // Clicks
    // ------------------------------------------------------------------

    @Override
    public void onClick(View view) {
        if (!ki.a() && view.getId() == R.id.fab) {
            Intent intent = new Intent(getActivity().getApplicationContext(), AddEventActivity.class);
            intent.putExtra("sc_id", scId);
            intent.putExtra("project_file", projectFile);
            intent.putExtra("category_index", categoryAdapter.selectedCategory);
            startActivityForResult(intent, REQUEST_ADD_EVENT);
        }
    }


    private void updateImportButtons() {
        boolean moreBlock = categoryAdapter.selectedCategory == CATEGORY_MORE_BLOCK;
        importRow.setVisibility(moreBlock ? View.VISIBLE : View.GONE);
        importText.setVisibility(moreBlock ? View.VISIBLE : View.GONE);
        sharedText.setVisibility(moreBlock && SHARED_MORE_BLOCKS_ENABLED ? View.VISIBLE : View.GONE);
    }

    private void initEventValues(ArrayList<EventBean> events) {
        for (EventBean event : events) {
            event.initValue();
        }
    }

    private void openLogicEditor(String targetId, String eventName, String eventText) {
        Intent intent = new Intent(getActivity(), LogicEditorActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        intent.putExtra("sc_id", scId);
        intent.putExtra("id", targetId);
        intent.putExtra("event", eventName);
        intent.putExtra("project_file", projectFile);
        intent.putExtra("event_text", eventText);

        // SK alignment: activityName always from ProjectFileBean (strip .java), fallback MainActivity
        String javaNameWithoutExtension = "MainActivity";
        if (projectFile != null) {
            String jn = projectFile.getJavaName();
            if (jn != null && jn.length() > 0) {
                if (jn.endsWith(".java")) {
                    javaNameWithoutExtension = jn.substring(0, jn.length() - 5);
                } else {
                    javaNameWithoutExtension = jn;
                }
            }
        }
        intent.putExtra("activityName", javaNameWithoutExtension);

        startActivity(intent);
    }

    // ------------------------------------------------------------------
    // Delete / reset
    // ------------------------------------------------------------------


    private void removeEvent(EventBean event) {
        ArrayList<EventBean> sourceList = eventsByCategory.get(categoryAdapter.selectedCategory);
        sourceList.remove(event);
        int index = eventAdapter.items.indexOf(event);
        if (index >= 0) {
            eventAdapter.items.remove(index);
            eventAdapter.notifyItemRemoved(index);
            eventAdapter.notifyItemRangeChanged(index, eventAdapter.items.size() - index);
        }
        eventAdapter.updateEmptyText();
    }

    private void confirmResetEvent(final EventBean event) {
        new MaterialAlertDialogBuilder(getActivity())
                .setTitle(R.string.ll_reset_title)
                .setIcon(R.drawable.break_warning_96_red)
                .setMessage(getString(R.string.ll_reset_message, eventLabel(event)))
                .setNegativeButton(kq.a().a(getContext(), R.string.common_word_cancel), null)
                .setPositiveButton(R.string.ll_reset, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        event.isConfirmation = false;
                        event.isCollapsed = true;
                        resetEventBlocks(event);
                        int index = eventAdapter.items.indexOf(event);
                        if (index >= 0) {
                            eventAdapter.notifyItemChanged(index);
                        }
                        fab.show();
                    }
                })
                .show();
    }

    private void confirmDeleteEvent(final EventBean event) {
        final boolean moreBlock = categoryAdapter.selectedCategory == CATEGORY_MORE_BLOCK;
        String message = moreBlock
                ? getString(R.string.ll_delete_message_block, event.targetId)
                : getString(R.string.ll_delete_message_event, eventLabel(event));
        new MaterialAlertDialogBuilder(getActivity())
                .setTitle(R.string.ll_delete_title)
                .setIcon(R.drawable.break_warning_96_red)
                .setMessage(message)
                .setNegativeButton(kq.a().a(getContext(), R.string.common_word_cancel), null)
                .setPositiveButton(R.string.ll_delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        event.isConfirmation = false;
                        if (moreBlock) {
                            deleteMoreBlock(event);
                        } else {
                            deleteEvent(event);
                        }
                        fab.show();
                    }
                })
                .show();
    }

    private String eventLabel(EventBean event) {
        String label = null;
        try {
            label = EventManager.getDisplayLabel(event.eventName);
        } catch (Throwable ignore) {
        }
        if (label == null || label.length() == 0) {
            label = ex.a(event.eventName, getContext());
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

    private void snack(String message) {
        showSnack(message, false);
    }

    private void snackError(String message) {
        showSnack(message, true);
    }

    private void showSnack(String message, boolean error) {
        View anchorRoot = getView() != null ? getView() : rootView;
        if (anchorRoot == null || message == null) {
            return;
        }
        Snackbar snackbar = Snackbar.make(anchorRoot, message,
                error ? Snackbar.LENGTH_LONG : Snackbar.LENGTH_SHORT);
        if (fab != null && fab.getVisibility() == View.VISIBLE) {
            snackbar.setAnchorView(fab);
        }
        snackbar.show();
    }

    private void deleteEvent(EventBean event) {
        ma.a(scId).d(projectFile.getJavaName(), event.targetId, event.eventName);
        ma.a(scId).m(projectFile.getJavaName(), event.targetId + EventBean.SEPARATOR + event.eventName);
        snack(kq.a().a(getContext(), R.string.common_message_complete_delete));
        removeEvent(event);
    }

    private void deleteMoreBlock(EventBean event) {
        if (ma.a(scId).d(projectFile.getJavaName(), event.targetId)) {
            snackError(kq.a().a(getContext(), R.string.logic_editor_message_currently_used_block));
            return;
        }
        ma.a(scId).h(projectFile.getJavaName(), event.targetId);
        snack(kq.a().a(getContext(), R.string.common_message_complete_delete));
        removeEvent(event);
    }

    private void resetEventBlocks(EventBean event) {
        ma.a(scId).a(projectFile.getJavaName(), event.targetId + EventBean.SEPARATOR + event.eventName, new ArrayList<BlockBean>());
        snack(kq.a().a(getContext(), R.string.common_message_complete_reset));
    }

    // ------------------------------------------------------------------
    // "Save more block to favorites"
    // ------------------------------------------------------------------


    private void showSaveToFavoritesDialog(final EventBean event) {
        View content = LayoutInflater.from(getActivity()).inflate(R.layout.fr_logic_name_dialog, null);
        ((TextView) content.findViewById(R.id.tv_favorites_guide))
                .setText(kq.a().a(getContext(), R.string.logic_more_block_favorites_save_guide));
        final EditText nameInput = (EditText) content.findViewById(R.id.ed_input);
        configureNameInput(nameInput);
        final lf validator = new lf(getContext(), (TextInputLayout) content.findViewById(R.id.ti_input), el.f().h());
        final AlertDialog dialog = new MaterialAlertDialogBuilder(getActivity())
                .setTitle(kq.a().a(getContext(), R.string.logic_more_block_favorites_save_title))
                .setIcon(R.drawable.ic_bookmark_red_48dp)
                .setView(content)
                .setNegativeButton(kq.a().a(getContext(), R.string.common_word_cancel), null)
                .setPositiveButton(kq.a().a(getContext(), R.string.common_word_save), null)
                .create();
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface d) {
                ki.a(getContext(), nameInput);
            }
        });
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (validator.a()) {
                    saveMoreBlockToFavorites(nameInput.getText().toString(), event);
                    dialog.dismiss();
                }
            }
        });
        showKeyboard(dialog, nameInput);
    }

    private void showKeyboard(AlertDialog dialog, EditText input) {
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        input.requestFocus();
    }

    private void configureNameInput(EditText input) {
        input.setPrivateImeOptions("defaultInputmode=english;");
        input.setLines(1);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
    }

    private void saveMoreBlockToFavorites(String favoriteName, EventBean event) {
        String spec = ma.a(scId).i(projectFile.getJavaName(), event.targetId);
        ArrayList<BlockBean> blocks = ma.a(scId).l(projectFile.getJavaName(),
                event.targetId + EventBean.SEPARATOR + event.eventName);

        boolean resourceAdded = false;
        boolean resourceMissing = false;
        for (BlockBean block : blocks) {
            ArrayList<hc> paramClasses = block.getParamClassInfo();
            for (int i = 0; i < paramClasses.size(); i++) {
                hc paramClass = paramClasses.get(i);
                String param = block.parameters.get(i);
                if (paramClass.b("resource") || paramClass.b("resource_bg")) {
                    if (ma.c(scId).h(param) && !ek.f().a(param)) {
                        ek.f().a(scId, ma.c(scId).k(param));
                        resourceAdded = true;
                    }
                } else if (paramClass.b("sound")) {
                    if (ma.c(scId).i(param) && !em.f().a(param)) {
                        try {
                            em.f().a(scId, ma.c(scId).l(param));
                            resourceAdded = true;
                        } catch (Exception e) {
                            resourceMissing = true;
                        }
                    }
                } else if (paramClass.b("font") && ma.c(scId).j(param) && !ej.f().a(param)) {
                    ej.f().a(scId, ma.c(scId).m(param));
                    resourceAdded = true;
                }
            }
        }
        if (resourceAdded) {
            if (resourceMissing) {
                snackError(kq.a().a(getContext(), R.string.logic_more_block_message_missed_resource_exist));
            } else {
                snack(kq.a().a(getContext(), R.string.logic_more_block_message_resource_added));
            }
        }
        try {
            el.f().a(favoriteName, spec, blocks, true);
        } catch (Exception e) {
            snackError(kq.a().a(getContext(), R.string.common_error_failed_to_save));
        }
    }

    // ------------------------------------------------------------------
    // Import a more block from the collection
    // ------------------------------------------------------------------


    private void showImportMoreBlockDialog() {
        View content = LayoutInflater.from(getActivity())
                .inflate(R.layout.manage_collection_popup_import_more_block, null);
        RecyclerView list = (RecyclerView) content.findViewById(R.id.list);
        list.setHasFixedSize(true);
        list.setLayoutManager(new LinearLayoutManager(getContext()));
        importAdapter = new MoreBlockImportAdapter();
        list.setAdapter(importAdapter);
        loadCollectionMoreBlocks();
        final AlertDialog dialog = new MaterialAlertDialogBuilder(getActivity())
                .setTitle(kq.a().a(getContext(), R.string.logic_more_block_title_select_more_block))
                .setIcon(R.drawable.more_block_96dp)
                .setView(content)
                .setNegativeButton(kq.a().a(getContext(), R.string.common_word_cancel), null)
                .setPositiveButton(kq.a().a(getContext(), R.string.common_word_select), null)
                .create();
        dialog.show();
        // Stays open until something is selected (same as before).
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!ki.a() && importAdapter.selectedPosition >= 0) {
                    importMoreBlock(collectionMoreBlocks.get(importAdapter.selectedPosition));
                    dialog.dismiss();
                }
            }
        });
    }

    private void loadCollectionMoreBlocks() {
        collectionMoreBlocks = el.f().g();
        importAdapter.notifyDataSetChanged();
    }

    private void importMoreBlock(MoreBlockCollectionBean moreBlock) {
        String name = moreBlock.spec;
        if (name.contains(SPEC_SEPARATOR)) {
            name = name.substring(0, name.indexOf(' '));
        }
        boolean alreadyExists = false;
        Iterator<Pair<String, String>> existing = ma.a(scId).h(projectFile.getJavaName()).iterator();
        while (existing.hasNext()) {
            if (existing.next().first.equals(name)) {
                alreadyExists = true;
                break;
            }
        }
        if (alreadyExists) {
            showRenameMoreBlockDialog(moreBlock);
        } else {
            collectRequirements(moreBlock);
        }
    }

    /** Name clash: ask for a new name, then continue with the import. */

    private void showRenameMoreBlockDialog(final MoreBlockCollectionBean moreBlock) {
        View content = LayoutInflater.from(getActivity()).inflate(R.layout.fr_logic_name_dialog, null);
        ((TextView) content.findViewById(R.id.tv_favorites_guide))
                .setText(kq.a().a(getContext(), R.string.logic_more_block_desc_change_block_name));
        final EditText nameInput = (EditText) content.findViewById(R.id.ed_input);
        configureNameInput(nameInput);
        final lr validator = new lr(getContext(), (TextInputLayout) content.findViewById(R.id.ti_input),
                fc.b, fc.c(), ma.a(scId).b(projectFile));
        final AlertDialog dialog = new MaterialAlertDialogBuilder(getActivity())
                .setTitle(kq.a().a(getContext(), R.string.logic_more_block_title_change_block_name))
                .setIcon(R.drawable.more_block_96dp)
                .setView(content)
                .setNegativeButton(kq.a().a(getContext(), R.string.common_word_cancel), null)
                .setPositiveButton(kq.a().a(getContext(), R.string.common_word_save), null)
                .create();
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface d) {
                ki.a(getContext(), nameInput);
            }
        });
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (validator.a()) {
                    String spec = moreBlock.spec;
                    String params = spec.contains(SPEC_SEPARATOR) ? spec.substring(spec.indexOf(SPEC_SEPARATOR)) : "";
                    moreBlock.spec = nameInput.getText().toString() + params;
                    collectRequirements(moreBlock);
                    dialog.dismiss();
                }
            }
        });
        showKeyboard(dialog, nameInput);
    }

    /**
     * Scans the more block for variables, lists and resources (image / sound / font)
     * that the project does not have yet. If any are missing asks to add them.
     */
    private void collectRequirements(MoreBlockCollectionBean moreBlock) {
        pendingVariables = new ArrayList<Pair<Integer, String>>();
        pendingLists = new ArrayList<Pair<Integer, String>>();
        pendingImages = new ArrayList<ProjectResourceBean>();
        pendingSounds = new ArrayList<ProjectResourceBean>();
        pendingFonts = new ArrayList<ProjectResourceBean>();

        for (BlockBean block : moreBlock.blocks) {
            if (block.opCode.equals("getVar")) {
                if (block.type.equals("b")) {
                    collectVariable(0, block.spec);
                } else if (block.type.equals(TYPE_DOUBLE)) {
                    collectVariable(1, block.spec);
                } else if (block.type.equals("s")) {
                    collectVariable(2, block.spec);
                } else if (block.type.equals("a")) {
                    collectVariable(3, block.spec);
                } else if (block.type.equals("l")) {
                    if (block.typeName.equals("List Number")) {
                        collectList(1, block.spec);
                    } else if (block.typeName.equals("List String")) {
                        collectList(2, block.spec);
                    } else if (block.typeName.equals("List Map")) {
                        collectList(3, block.spec);
                    }
                }
            }
            ArrayList<hc> paramClasses = block.getParamClassInfo();
            for (int i = 0; i < paramClasses.size(); i++) {
                hc paramClass = paramClasses.get(i);
                String param = block.parameters.get(i);
                if (param.length() > 0 && param.charAt(0) != '@') {
                    if (paramClass.b("boolean.SelectBoolean")) {
                        collectVariable(0, param);
                    } else if (paramClass.b("double.SelectDouble")) {
                        collectVariable(1, param);
                    } else if (paramClass.b("String.SelectString")) {
                        collectVariable(2, param);
                    } else if (paramClass.b("Map")) {
                        collectVariable(3, param);
                    } else if (paramClass.b("ListInt")) {
                        collectList(1, param);
                    } else if (paramClass.b("ListString")) {
                        collectList(2, param);
                    } else if (paramClass.b("ListMap")) {
                        collectList(3, param);
                    } else if (paramClass.b("resource_bg") || paramClass.b("resource")) {
                        collectImage(param);
                    } else if (paramClass.b("sound")) {
                        collectSound(param);
                    } else if (paramClass.b("font")) {
                        collectFont(param);
                    }
                }
            }
        }

        if (pendingVariables.isEmpty() && pendingLists.isEmpty() && pendingImages.isEmpty()
                && pendingSounds.isEmpty() && pendingFonts.isEmpty()) {
            saveImportedMoreBlock(moreBlock);
        } else {
            showAddResourcesDialog(moreBlock);
        }
    }

    private static boolean containsPair(ArrayList<Pair<Integer, String>> list, int type, String name) {
        for (Pair<Integer, String> pair : list) {
            if (pair.first.intValue() == type && pair.second.equals(name)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsResource(ArrayList<ProjectResourceBean> list, String resName) {
        for (ProjectResourceBean bean : list) {
            if (bean.resName.equals(resName)) {
                return true;
            }
        }
        return false;
    }

    private void collectVariable(int type, String name) {
        if (pendingVariables == null) {
            pendingVariables = new ArrayList<Pair<Integer, String>>();
        }
        if (containsPair(ma.a(scId).e(projectFile.getJavaName()), type, name)) {
            return; // already in the project
        }
        if (!containsPair(pendingVariables, type, name)) {
            pendingVariables.add(new Pair<Integer, String>(Integer.valueOf(type), name));
        }
    }

    private void collectList(int type, String name) {
        if (pendingLists == null) {
            pendingLists = new ArrayList<Pair<Integer, String>>();
        }
        if (containsPair(ma.a(scId).f(projectFile.getJavaName()), type, name)) {
            return;
        }
        if (!containsPair(pendingLists, type, name)) {
            pendingLists.add(new Pair<Integer, String>(Integer.valueOf(type), name));
        }
    }

    private void collectImage(String resName) {
        if (pendingImages == null) {
            pendingImages = new ArrayList<ProjectResourceBean>();
        }
        if (ma.c(scId).m().contains(resName)) {
            return; // project already has it
        }
        ProjectResourceBean bean = ek.f().b(resName);
        if (bean != null && !containsResource(pendingImages, resName)) {
            pendingImages.add(bean);
        }
    }

    private void collectSound(String resName) {
        if (pendingSounds == null) {
            pendingSounds = new ArrayList<ProjectResourceBean>();
        }
        if (ma.c(scId).n().contains(resName)) {
            return;
        }
        ProjectResourceBean bean = em.f().b(resName);
        if (bean != null && !containsResource(pendingSounds, resName)) {
            pendingSounds.add(bean);
        }
    }

    private void collectFont(String resName) {
        if (pendingFonts == null) {
            pendingFonts = new ArrayList<ProjectResourceBean>();
        }
        if (ma.c(scId).o().contains(resName)) {
            return;
        }
        ProjectResourceBean bean = ej.f().b(resName);
        if (bean != null && !containsResource(pendingFonts, resName)) {
            pendingFonts.add(bean);
        }
    }

    // Copies a collection resource into the project, then registers it.

    private void copyImageToProject(String resName) {
        if (ek.f().a(resName)) {
            ProjectResourceBean bean = ek.f().b(resName);
            try {
                fileUtil.a(fe.w() + File.separator + "image" + File.separator + "data" + File.separator + bean.resFullName,
                        fe.r() + File.separator + scId + File.separator + bean.resFullName);
                ma.c(scId).f373a.add(bean);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void copySoundToProject(String resName) {
        if (em.f().a(resName)) {
            ProjectResourceBean bean = em.f().b(resName);
            try {
                fileUtil.a(fe.w() + File.separator + "sound" + File.separator + "data" + File.separator + bean.resFullName,
                        fe.s() + File.separator + scId + File.separator + bean.resFullName);
                ma.c(scId).b.add(bean);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void copyFontToProject(String resName) {
        if (ej.f().a(resName)) {
            ProjectResourceBean bean = ej.f().b(resName);
            try {
                fileUtil.a(fe.w() + File.separator + "font" + File.separator + "data" + File.separator + bean.resFullName,
                        fe.t() + File.separator + scId + File.separator + bean.resFullName);
                ma.c(scId).c.add(bean);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    private void showAddResourcesDialog(final MoreBlockCollectionBean moreBlock) {
        new MaterialAlertDialogBuilder(getActivity())
                .setTitle(kq.a().a(getContext(), R.string.logic_more_block_title_add_variable_resource))
                .setIcon(R.drawable.break_warning_96_red)
                .setMessage(kq.a().a(getContext(), R.string.logic_more_block_desc_add_variable_resource))
                .setNegativeButton(kq.a().a(getContext(), R.string.common_word_cancel), null)
                .setPositiveButton(kq.a().a(getContext(), R.string.common_word_continue),
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                String javaName = projectFile.getJavaName();
                                for (Pair<Integer, String> variable : pendingVariables) {
                                    ma.a(scId).a(javaName, variable.first.intValue(), variable.second);
                                }
                                for (Pair<Integer, String> list : pendingLists) {
                                    ma.a(scId).b(javaName, list.first.intValue(), list.second);
                                }
                                for (ProjectResourceBean image : pendingImages) {
                                    copyImageToProject(image.resName);
                                }
                                for (ProjectResourceBean sound : pendingSounds) {
                                    copySoundToProject(sound.resName);
                                }
                                for (ProjectResourceBean font : pendingFonts) {
                                    copyFontToProject(font.resName);
                                }
                                saveImportedMoreBlock(moreBlock);
                            }
                        })
                .show();
    }

    private void saveImportedMoreBlock(MoreBlockCollectionBean moreBlock) {
        String spec = moreBlock.spec;
        String name = spec.contains(SPEC_SEPARATOR) ? spec.substring(0, spec.indexOf(' ')) : spec;
        ma.a(scId).c(projectFile.getJavaName(), name, spec);
        ma.a(scId).a(projectFile.getJavaName(), name + EventBean.SEPARATOR + "moreBlock", moreBlock.blocks);
        snack(kq.a().a(getContext(), R.string.common_message_complete_save));
        refreshEvents();
    }

    // ------------------------------------------------------------------
    // Left column: categories
    // ------------------------------------------------------------------

    private static void animateIcon(ImageView icon, float scale, Interpolator interpolator) {
        icon.animate().scaleX(scale).scaleY(scale).setDuration(300L).setInterpolator(interpolator).start();
    }

    class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

        int selectedCategory = -1;

        @Override
        public CategoryViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new CategoryViewHolder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.common_category_triangle_item, parent, false));
        }

        @Override
        public void onBindViewHolder(CategoryViewHolder holder, int position) {
            holder.name.setText(getCategoryName(getContext(), position));
            holder.icon.setImageResource(getCategoryIcon(position));
            ColorMatrix colorMatrix = new ColorMatrix();
            if (selectedCategory == position) {
                animateIcon(holder.icon, 1.0f, new AccelerateInterpolator());
                holder.pointer.setVisibility(View.VISIBLE);
                colorMatrix.setSaturation(1.0f);
            } else {
                animateIcon(holder.icon, 0.8f, new DecelerateInterpolator());
                holder.pointer.setVisibility(View.GONE);
                colorMatrix.setSaturation(0.0f);
            }
            holder.icon.setColorFilter(new ColorMatrixColorFilter(colorMatrix));
        }

        @Override
        public int getItemCount() {
            return eventsByCategory.size();
        }

        class CategoryViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

            public ImageView icon;
            public TextView name;
            public View pointer;

            public CategoryViewHolder(View view) {
                super(view);
                icon = (ImageView) view.findViewById(R.id.img_icon);
                name = (TextView) view.findViewById(R.id.tv_name);
                pointer = view.findViewById(R.id.pointer_left);
                view.setOnClickListener(this);
            }

            @Override
            public void onClick(View view) {
                notifyItemChanged(selectedCategory);
                selectedCategory = getLayoutPosition();
                notifyItemChanged(selectedCategory);
                ArrayList<EventBean> events = eventsByCategory.get(selectedCategory);
                initEventValues(events);
                updateImportButtons();
                eventAdapter.setItems(events);
                eventAdapter.notifyDataSetChanged();
            }
        }
    }

    // ------------------------------------------------------------------
    // Right column: events of the selected category
    // ------------------------------------------------------------------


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
            updateEmptyText();
        }

        void updateEmptyText() {
            if (items.size() > 0) {
                noEventsText.setVisibility(View.GONE);
                return;
            }
            noEventsText.setVisibility(View.VISIBLE);
            noEventsText.setText(source.size() == 0
                    ? kq.a().a(getContext(), R.string.event_message_no_events)
                    : getString(R.string.ll_no_matches));
        }

        @Override
        public EventViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new EventViewHolder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.fr_logic_list_item_m3, parent, false));
        }

        @Override
        public void onBindViewHolder(EventViewHolder holder, int position) {
            EventBean event = items.get(position);
            boolean isInitializeLogic = event.eventType == EVENT_TYPE_ACTIVITY
                    && "initializeLogic".equals(event.eventName);

            holder.targetType.setVisibility(View.VISIBLE);
            holder.previewLayout.setVisibility(View.VISIBLE);
            holder.preview.setVisibility(View.VISIBLE);
            holder.preview.setImageResource(ex.b(event.eventName));

            // Row actions: Favorite is only for more blocks, onCreate (initializeLogic) cannot be deleted.
            holder.btnFavorite.setVisibility(event.eventType == EVENT_TYPE_MORE_BLOCK ? View.VISIBLE : View.GONE);
            holder.btnDelete.setVisibility(isInitializeLogic ? View.GONE : View.VISIBLE);

            if (event.eventType == EVENT_TYPE_ACTIVITY) {
                holder.targetId.setText(event.targetId);
                holder.eventText.setText(eventLabel(event));
                holder.icon.setImageResource(R.drawable.widget_source);
                holder.preview.setVisibility(View.GONE);
                holder.targetType.setVisibility(View.GONE);
            } else {
                holder.icon.setImageResource(EventBean.getEventIconResource(event.eventType, event.targetType));
                if (event.eventType == EVENT_TYPE_VIEW || event.eventType == EVENT_TYPE_DRAWER) {
                    holder.targetType.setText(ViewBean.getViewTypeName(event.targetType));
                } else if (event.eventType == EVENT_TYPE_COMPONENT) {
                    holder.targetType.setText(ComponentBean.getComponentName(getContext(), event.targetType));
                } else if (event.eventType == EVENT_TYPE_MORE_BLOCK) {
                    holder.icon.setImageResource(R.drawable.widget_source);
                    holder.targetType.setVisibility(View.GONE);
                    holder.previewLayout.setVisibility(View.GONE);
                }
                if (event.targetId.equals("_fab")) {
                    holder.targetId.setText(TutorialStepBean.TARGET_ID_FAB);
                } else {
                    holder.targetId.setText(event.targetId);
                }
                holder.eventText.setText(eventLabel(event));
            }

            holder.setExpanded(!event.isCollapsed);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        /** Event shown at an adapter position (null while the row is being removed). */
        EventBean eventAt(int position) {
            if (position < 0 || position >= items.size()) {
                return null;
            }
            return items.get(position);
        }

        class EventViewHolder extends RecyclerView.ViewHolder {

            public View container;
            public ImageView icon;
            public TextView targetType;
            public TextView targetId;
            public TextView eventText;
            public ImageView menuIcon;
            public ImageView preview;
            public LinearLayout previewLayout;
            public LinearLayout optionLayout;
            public MaterialButton btnFavorite;
            public MaterialButton btnReset;
            public MaterialButton btnDelete;

            public EventViewHolder(View view) {
                super(view);
                container = view.findViewById(R.id.container);
                icon = (ImageView) view.findViewById(R.id.img_icon);
                targetType = (TextView) view.findViewById(R.id.tv_target_type);
                targetId = (TextView) view.findViewById(R.id.tv_target_id);
                eventText = (TextView) view.findViewById(R.id.tv_event_text);
                menuIcon = (ImageView) view.findViewById(R.id.img_menu);
                preview = (ImageView) view.findViewById(R.id.img_preview);
                previewLayout = (LinearLayout) view.findViewById(R.id.ll_preview);
                optionLayout = (LinearLayout) view.findViewById(R.id.event_option_layout);
                btnFavorite = (MaterialButton) view.findViewById(R.id.btn_favorite);
                btnReset = (MaterialButton) view.findViewById(R.id.btn_reset);
                btnDelete = (MaterialButton) view.findViewById(R.id.btn_delete);

                btnFavorite.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View clicked) {
                        if (ki.a()) {
                            return;
                        }
                        EventBean event = eventAt(getAdapterPosition());
                        if (event == null) {
                            return;
                        }
                        event.isConfirmation = false;
                        event.isCollapsed = false;
                        showSaveToFavoritesDialog(event);
                    }
                });
                btnReset.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View clicked) {
                        if (ki.a()) {
                            return;
                        }
                        EventBean event = eventAt(getAdapterPosition());
                        if (event != null) {
                            confirmResetEvent(event);
                        }
                    }
                });
                btnDelete.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View clicked) {
                        if (ki.a()) {
                            return;
                        }
                        EventBean event = eventAt(getAdapterPosition());
                        if (event != null) {
                            confirmDeleteEvent(event);
                        }
                    }
                });

                menuIcon.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View clicked) {
                        toggleOptions();
                    }
                });
                view.setOnLongClickListener(new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View clicked) {
                        toggleOptions();
                        return true;
                    }
                });
                view.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View clicked) {
                        if (ki.a()) {
                            return;
                        }
                        selectedPosition = getAdapterPosition();
                        EventBean event = eventAt(selectedPosition);
                        if (event == null) {
                            return;
                        }
                        openLogicEditor(event.targetId, event.eventName, eventText.getText().toString());
                    }
                });
            }

            /** Applies the expanded state without animation (used when binding). */
            void setExpanded(boolean expanded) {
                optionLayout.setVisibility(expanded ? View.VISIBLE : View.GONE);
                menuIcon.setRotation(expanded ? -180.0f : 0.0f);
            }

            private void toggleOptions() {
                selectedPosition = getAdapterPosition();
                EventBean event = eventAt(selectedPosition);
                if (event == null) {
                    return;
                }
                event.isCollapsed = !event.isCollapsed;
                TransitionManager.beginDelayedTransition(eventList);
                optionLayout.setVisibility(event.isCollapsed ? View.GONE : View.VISIBLE);
                menuIcon.animate().rotation(event.isCollapsed ? 0.0f : -180.0f).setDuration(200L).start();
            }
        }
    }

    // ------------------------------------------------------------------
    // Import dialog list
    // ------------------------------------------------------------------

    public class MoreBlockImportAdapter extends RecyclerView.Adapter<MoreBlockImportAdapter.ImportViewHolder> {

        int selectedPosition = -1;

        @Override
        public ImportViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new ImportViewHolder(LayoutInflater.from(getContext())
                    .inflate(R.layout.manage_collection_popup_import_more_block_list_item, parent, false));
        }

        @Override
        public void onBindViewHolder(ImportViewHolder holder, int position) {
            MoreBlockCollectionBean moreBlock = collectionMoreBlocks.get(position);
            holder.selectedMark.setVisibility(moreBlock.isSelected ? View.VISIBLE : View.GONE);
            holder.blockName.setText(moreBlock.name);
            holder.blockArea.removeAllViews();

            fm definition = new fm(getContext(), 0, moreBlock.spec, SPEC_SEPARATOR, "definedFunc");
            holder.blockArea.addView(definition);

            int paramIndex = 0;
            for (String token : kx.d(moreBlock.spec)) {
                if (token.charAt(0) != '%') {
                    continue;
                }
                fm param = null;
                char kind = token.charAt(1);
                if (kind == 'b') {
                    param = new fm(getContext(), paramIndex + 1, token.substring(3), "b", "getVar");
                } else if (kind == 'd') {
                    param = new fm(getContext(), paramIndex + 1, token.substring(3), TYPE_DOUBLE, "getVar");
                } else if (kind == 's') {
                    param = new fm(getContext(), paramIndex + 1, token.substring(3), "s", "getVar");
                } else if (kind == 'm') {
                    String variableName = token.substring(token.lastIndexOf(".") + 1);
                    String typeName = token.substring(token.indexOf(".") + 1, token.lastIndexOf("."));
                    param = new fm(getContext(), paramIndex + 1, variableName, et.b(typeName), et.a(typeName), "getVar");
                }
                if (param != null) {
                    holder.blockArea.addView(param);
                    definition.a((fo) definition.c.get(paramIndex), param);
                    paramIndex++;
                }
            }
            definition.b();
        }

        @Override
        public int getItemCount() {
            return collectionMoreBlocks.size();
        }

        class ImportViewHolder extends RecyclerView.ViewHolder {

            public ViewGroup itemLayout;
            public ImageView selectedMark;
            public TextView blockName;
            public ViewGroup blockArea;

            public ImportViewHolder(View view) {
                super(view);
                itemLayout = (ViewGroup) view.findViewById(R.id.layout_item);
                selectedMark = (ImageView) view.findViewById(R.id.img_selected);
                blockName = (TextView) view.findViewById(R.id.tv_block_name);
                blockArea = (ViewGroup) view.findViewById(R.id.block_area);
                selectedMark.setVisibility(View.GONE);
                View.OnClickListener selectListener = new View.OnClickListener() {
                    @Override
                    public void onClick(View clicked) {
                        selectedPosition = getLayoutPosition();
                        select(selectedPosition);
                    }
                };
                itemLayout.setOnClickListener(selectListener);
                blockArea.setOnClickListener(selectListener);
            }

            private void select(int position) {
                if (collectionMoreBlocks.size() <= 0) {
                    return;
                }
                for (MoreBlockCollectionBean moreBlock : collectionMoreBlocks) {
                    moreBlock.isSelected = false;
                }
                collectionMoreBlocks.get(position).isSelected = true;
                importAdapter.notifyDataSetChanged();
            }
        }
    }
}
