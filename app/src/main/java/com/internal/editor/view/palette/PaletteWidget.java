package com.nexusteam.internal.editor.view.palette;

import com.nexusteam.internal.ik;
import com.nexusteam.internal.il;
import com.nexusteam.internal.im;
import com.nexusteam.internal.in;
import com.nexusteam.internal.io;
import com.nexusteam.internal.ip;
import com.nexusteam.internal.ir;
import com.nexusteam.internal.is;
import com.nexusteam.internal.it;
import com.nexusteam.internal.iu;
import com.nexusteam.internal.iv;
import com.nexusteam.internal.iw;
import com.nexusteam.internal.ix;
import com.nexusteam.internal.iy;
import com.nexusteam.internal.iz;
import com.nexusteam.internal.ja;
import com.nexusteam.internal.jb;
import com.nexusteam.internal.jc;
import com.nexusteam.internal.jd;
import com.nexusteam.internal.kp;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.*;
import android.content.Context;
import android.os.Build;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.nexusteam.internal.lib.ui.CustomScrollView;
import com.nexusteam.blacklogics.R;

public class PaletteWidget extends LinearLayout implements View.OnClickListener {

    private LinearLayout f1417a;
    private LinearLayout b;
    private View c;
    private TextView d;
    private TextView e;
    private CustomScrollView f;

    // ---- search + category filter (palette_widget.xml) ----
    private android.widget.EditText searchField;
    private LinearLayout filterRow;
    private String searchQuery = "";
    private int filterMode = 0;                 // 0 all · 1 layouts · 2 widgets · 3 material · 4 basic
    private final java.util.ArrayList<TextView> filterChips = new java.util.ArrayList<TextView>();

    public enum a {
        eLinearHorizontal,
        eLinearVertical,
        eRelativeLayout,
        eScrollHorizontal,
        eScrollVertical,
        eFrameLayout,
        eConstraintLayout,
        eNestedScroll,
        eRadioGroup,
        eMaterialCard,
        eTextInputLayout,
        eMaterialButtonToggleGroup,
        eSegmentedButton,
        eAppBarLayout,
        eDrawerLayout,
        eChipGroup,
        eCoordinatorLayout,
        eCardView,
        eMaterialCardView,
        eNavigationRailView,
        eLinearLayoutCompat,
        eNestedScrollView
    }

    public enum b {
        eButton,
        eTextView,
        eEditText,
        eImageView,
        eCheckBox,
        eWebView,
        eSwitch,
        eRecyclerView,
        eMaterialButton,
        // M3 button variants (v28) — same ViewBean type 29, only the style attribute differs
        eMaterialButtonTonal,
        eMaterialButtonOutlined,
        eMaterialButtonText,
        eMaterialButtonElevated,
        eTextInputLayout,
        eChip,
        eTabLayout,
        eLottie,
        eRadioButton,
        eTextInputEditText,
        eSlider,
        // ---- SK-Pro style extras ----
        eSwipeRefresh,
        eMaterialDivider,
        eMaterialCheckBox,
        eMaterialRadioButton,
        eMaterialSwitch,
        ePatternLock,
        eOTPView,
        eLinearProgressIndicator,
        eCircularProgressIndicator,
        eBottomNavigationView,
        eRangeSlider,
        eMaterialAutoCompleteTextView,
        eViewPager2,
        eMaterialTextView,
        eSearchBar,
        eListView,
        eSpinner,
        eSeekBar,
        eCalendarView,
        eAdView,
        eProgressBar,
        eMapView,
        eVideoView,
        eViewPager,
        eBottomNav,
        eCardView,
        eSwitchMaterial,
        eMaterialToolbar,
        eCircularProgress,
        eLinearProgress,
        eInputChip,
        eFilterChip,
        eSuggestionChip,
        eSwitchCompat,
        eDatePicker,
        eTimePicker,
        eAnalogClock,
        eDigitalClock,
        eRatingBar,
        eSearchView,
        eNumberPicker,
        eImageButton,
        eSpace,
        eCheckedTextView,
        eChronometer,
        eMultiAutoComplete,
        eGridView,
        eAutoCompleteTextView,
        eCollapsingToolbar,
        eCircleImageView,
        eShapeableImage,
        eExtendedFab,
        eCodeView,
        eYoutubePlayer,
        eBadgeView,
        eSignInButton,
        eFloatingActionButton,
        eExtendedFloatingActionButton,
        eContentLoadingProgressBar,
        eBottomAppBar,
        eNavigationView,
        eShapeableImageView,
        eAppCompatButton,
        eAppCompatTextView,
        eAppCompatEditText,
        eAppCompatImageView,
        eAppCompatImageButton,
        eAppCompatCheckBox,
        eAppCompatRadioButton,
        eAppCompatAutoCompleteTextView,
        eAppCompatMultiAutoCompleteTextView,
        eAppCompatSpinner,
        eAppCompatSeekBar,
        eAppCompatRatingBar,
        eAppCompatToggleButton,
        eAppCompatCheckedTextView,
        eToolbar,
        eTabItem,
        eBarrier,
        eFlow,
        eGroup
    }

    /**
     * Palette sections. Layout sections are shown under "Layouts", widget sections under
     * "Widgets". Declaration order is the display order — the sections are inserted in this
     * order even if the host adds the items in a different order.
     */
    public enum Category {
        // ---- layouts (host = R.id.layout) ----
        lContainer("Containers", true),
        lScroll("Scroll", true),
        lMaterial("Material containers", true),
        lAppBar("App bar & navigation", true),
        // ---- widgets (host = R.id.widget) ----
        wBasic("Basic", false),
        wInput("Text & input", false),
        wDisplay("Media & display", false),
        wMaterial("Material", false),
        wLists("Lists & navigation", false),
        wCompat("AppCompat (legacy)", false),
        wOther("Other", false);

        final String title;
        final boolean layoutSection;

        Category(String title, boolean layoutSection) {
            this.title = title;
            this.layoutSection = layoutSection;
        }

        boolean isLayout() {
            return this.layoutSection;
        }
    }

    private final java.util.EnumMap<Category, LinearLayout> categoryBoxes =
            new java.util.EnumMap<Category, LinearLayout>(Category.class);
    private final java.util.HashMap<View, Category> categorySections =
            new java.util.HashMap<View, Category>();

    public void onClick(View view) {
    }

    public PaletteWidget(Context context) {
        super(context);
        a(context);
    }

    public PaletteWidget(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        a(context);
    }

    private void a(Context context) {
        kp.a(context, this, R.layout.palette_widget);
        this.f1417a = (LinearLayout) findViewById(R.id.layout);
        this.b = (LinearLayout) findViewById(R.id.widget);
        this.c = findViewById(R.id.divider);
        this.d = (TextView) findViewById(R.id.tv_layout);
        this.e = (TextView) findViewById(R.id.tv_widget);
        this.d.setText(StringResourceManager.a().a(this.getContext(), R.string.ui_layouts));
        this.e.setText(StringResourceManager.a().a(this.getContext(), R.string.ui_widgets));
        this.f = (CustomScrollView) findViewById(R.id.scv);
        bindSearch();
    }

    /** Search box + category chips; both are optional (older layout still works). */
    private void bindSearch() {
        try {
            // looked up by name so the code also compiles against the older palette layout
            int searchId = idOf("et_palette_search");
            this.searchField = searchId == 0 ? null : (android.widget.EditText) findViewById(searchId);
            if (this.searchField == null) {
                // layout may be an older one — use the first EditText in the palette
                this.searchField = firstEditText(this);
            }
            if (this.searchField != null) {
                this.searchField.addTextChangedListener(new android.text.TextWatcher() {
                    public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
                    public void onTextChanged(CharSequence s, int a, int b, int c) {}
                    public void afterTextChanged(android.text.Editable e) {
                        searchQuery = e == null ? "" : e.toString().trim().toLowerCase();
                        applyFilter();
                    }
                });
            }
            int filterId = idOf("palette_filters");
            this.filterRow = filterId == 0 ? null : (LinearLayout) findViewById(filterId);
            buildFilterChips();
        } catch (Throwable ignored) {
        }
    }

    /** Depth-first search for the search box, whatever the layout calls it. */
    private android.widget.EditText firstEditText(View root) {
        return firstEditText(root, 0);
    }

    private android.widget.EditText firstEditText(View root, int depth) {
        if (root == null || depth > 20) return null;
        if (root instanceof android.widget.EditText) return (android.widget.EditText) root;
        if (root instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) root;
            for (int i = 0; i < g.getChildCount(); i++) {
                android.widget.EditText found = firstEditText(g.getChildAt(i), depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private void buildFilterChips() {
        if (this.filterRow == null) return;
        this.filterRow.removeAllViews();
        this.filterChips.clear();
        String[] labels = new String[]{"All", "Layouts", "Widgets", "Material", "Basic"};
        for (int i = 0; i < labels.length; i++) {
            final int mode = i;
            TextView chip = new TextView(getContext());
            chip.setText(labels[i]);
            chip.setTextSize(10.5f);
            chip.setGravity(android.view.Gravity.CENTER);
            chip.setPadding(dp(9), dp(4), dp(9), dp(4));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.setMargins(0, 0, dp(6), 0);
            chip.setLayoutParams(lp);
            chip.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    filterMode = mode;
                    styleFilterChips();
                    applyFilter();
                }
            });
            this.filterChips.add(chip);
            this.filterRow.addView(chip);
        }
        styleFilterChips();
    }

    private void styleFilterChips() {
        for (int i = 0; i < this.filterChips.size(); i++) {
            TextView chip = this.filterChips.get(i);
            boolean on = i == filterMode;
            android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
            bg.setCornerRadius(dp(14));
            bg.setColor(on ? themeColor(com.google.android.material.R.attr.colorSecondaryContainer, 0xFFE8DEF8)
                    : themeColor(com.google.android.material.R.attr.colorSurfaceContainerHigh, 0xFF2B2930));
            chip.setBackground(bg);
            chip.setTextColor(on ? themeColor(com.google.android.material.R.attr.colorOnSecondaryContainer, 0xFF1D192B)
                    : themeColor(com.google.android.material.R.attr.colorOnSurfaceVariant, 0xFFCAC4D0));
            chip.setTypeface(null, on ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        }
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    /** Resolves a layout id by name — 0 when the layout has no such view. */
    private int idOf(String name) {
        try {
            return getResources().getIdentifier(name, "id", getContext().getPackageName());
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /** Applies the search text + category chip to every tile (walks the real view tree). */
    private void applyFilter() {
        try {
            filterHost(this.f1417a, null);
            filterHost(this.b, null);
        } catch (Throwable ignored) {
        }
    }

    /** @return true when at least one tile inside stayed visible. */
    private boolean filterHost(View host, Category sectionCategory) {
        return filterHost(host, sectionCategory, 0);
    }

    private boolean filterHost(View host, Category sectionCategory, int depth) {
        if (!(host instanceof ViewGroup) || depth > 20) return true;
        ViewGroup group = (ViewGroup) host;
        boolean anyVisible = false;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            Object tag = child.getTag();
            // ORDER MATTERS: ek section ke andar heading TextView hoti hai, isliye isTile() use
            // tile samajh leta tha — aur "Layouts"/"Widgets" chip kuch nahi karta tha.
            boolean section = this.categorySections.containsKey(child);
            if (!section && (tag instanceof String || isTile(child))) {
                // a palette tile — its tag is the widget name; fall back to the label text
                // because tiles added by the activity do not always carry a tag
                String name = (tag instanceof String) ? String.valueOf(tag) : labelOf(child);
                name = name.toLowerCase();
                boolean ok = categoryMatches(sectionCategory)
                        && (searchQuery.length() == 0 || name.contains(searchQuery));
                child.setVisibility(ok ? View.VISIBLE : View.GONE);
                if (ok) anyVisible = true;
            } else {
                Category childCategory = sectionCategory;
                if (this.categorySections.containsKey(child)) {
                    childCategory = this.categorySections.get(child);
                }
                boolean childVisible = filterHost(child, childCategory, depth + 1);
                child.setVisibility(childVisible ? View.VISIBLE : View.GONE);
                if (childVisible) anyVisible = true;
            }
        }
        return anyVisible;
    }

    /** A palette row: has a label TextView inside and no tag of its own. */
    private boolean isTile(View v) {
        if (v == null || !(v instanceof ViewGroup)) return false;
        if (v instanceof android.widget.TextView) return false;
        return findLabel(v) != null;
    }

    /** First non-empty TextView text inside the row. */
    private String labelOf(View v) {
        android.widget.TextView tv = findLabel(v);
        if (tv == null || tv.getText() == null) return "";
        return String.valueOf(tv.getText());
    }

    private android.widget.TextView findLabel(View v) {
        return findLabel(v, 0);
    }

    private android.widget.TextView findLabel(View v, int depth) {
        if (v == null || depth > 20) return null;
        if (v instanceof android.widget.TextView) {
            CharSequence cs = ((android.widget.TextView) v).getText();
            if (cs != null && cs.length() > 0) return (android.widget.TextView) v;
            return null;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                android.widget.TextView found = findLabel(g.getChildAt(i), depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private boolean categoryMatches(Category category) {
        if (category == null || filterMode == 0) return true;
        switch (filterMode) {
            case 1: return category.isLayout();
            case 2: return !category.isLayout();
            case 3: return category == Category.wMaterial || category == Category.lMaterial;
            case 4: return category == Category.wBasic;
            default: return true;
        }
    }

    private View sectionFor(Category category) {
        java.util.Iterator<java.util.Map.Entry<View, Category>> it = this.categorySections.entrySet().iterator();
        while (it.hasNext()) {
            java.util.Map.Entry<View, Category> e = it.next();
            if (e.getValue() == category) return e.getKey();
        }
        return null;
    }

    public void setScrollEnabled(boolean z) {
        if (z) {
            this.f.a();
        } else {
            this.f.b();
        }
    }

    public void a() {
        this.f1417a.removeAllViews();
        clearCategories(true);
    }

    public void b() {
        this.b.removeAllViews();
        clearCategories(false);
    }

    /** Drops the remembered section views for one host (they were removed with the host's children). */
    private void clearCategories(boolean layouts) {
        java.util.Iterator<java.util.Map.Entry<Category, LinearLayout>> it =
                this.categoryBoxes.entrySet().iterator();
        while (it.hasNext()) {
            java.util.Map.Entry<Category, LinearLayout> e = it.next();
            if (e.getKey().isLayout() == layouts) {
                it.remove();
            }
        }
        java.util.Iterator<View> sit = this.categorySections.keySet().iterator();
        while (sit.hasNext()) {
            View section = sit.next();
            if (this.categorySections.get(section).isLayout() == layouts) {
                sit.remove();
            }
        }
    }

    /**
     * Resolve a Material 3 theme attribute (e.g. colorPrimary, colorOutlineVariant)
     * into an ARGB color int. Works on Java 7 / API 14+.
     */
    private int themeColor(int attrResId, int fallback) {
        TypedValue tv = new TypedValue();
        if (getContext().getTheme().resolveAttribute(attrResId, tv, true)) {
            if (tv.resourceId != 0) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    return getContext().getColor(tv.resourceId);
                } else {
                    return getContext().getResources().getColor(tv.resourceId);
                }
            }
            return tv.data;
        }
        return fallback;
    }

    /** Header + container for a category, created on first use (same look as the "Widgets" header). */
    private LinearLayout categoryBox(Category category) {
        LinearLayout box = this.categoryBoxes.get(category);
        if (box != null) {
            return box;
        }
        // layout sections live under "Layouts", widget sections under "Widgets"
        LinearLayout content = category.isLayout() ? this.f1417a : this.b;
        if (content == null) {
            return null;
        }
        float dp = getResources().getDisplayMetrics().density;
        int m = (int) (4.0f * dp);

        // Material 3 theme-driven colors (dark theme ke liye automatic)
        int dividerColor = themeColor(
                com.google.android.material.R.attr.colorOutlineVariant,
                0xFF49454F);
        int titleColor = themeColor(
                com.google.android.material.R.attr.colorPrimary,
                0xFFD0BCFF);

        // ----- One section = divider + title + items (kept together so it can be inserted
        //       at its place in the canonical order) -----
        LinearLayout section = new LinearLayout(getContext());
        section.setOrientation(LinearLayout.VERTICAL);

        View divider = new View(getContext());
        divider.setBackgroundColor(dividerColor);
        section.addView(divider, new LinearLayout.LayoutParams(-1, Math.max(1, (int) dp)));

        TextView title = new TextView(getContext());
        title.setTextSize(11.0f);
        title.setTextColor(titleColor);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setLetterSpacing(0.05f);
        title.setText(category.title);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(-2, -2);
        titleParams.setMargins(m, m, m, m);
        section.addView(title, titleParams);

        box = new LinearLayout(getContext());
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, 0, m, m);
        section.addView(box, new LinearLayout.LayoutParams(-1, -2));

        content.addView(section, sectionIndex(content, category), new LinearLayout.LayoutParams(-1, -2));
        this.categorySections.put(section, category);
        this.categoryBoxes.put(category, box);
        return box;
    }

    /** Position that keeps the sections in Category declaration order. */
    private int sectionIndex(LinearLayout host, Category category) {
        int index = 0;
        for (int i = 0; i < host.getChildCount(); i++) {
            Category c = this.categorySections.get(host.getChildAt(i));
            if (c != null && c.ordinal() < category.ordinal()) {
                index = i + 1;
            }
        }
        return index;
    }

    private View moveToCategory(View item, Category category) {
        if (item == null) {
            return null;
        }
        LinearLayout box = categoryBox(category);
        if (box == null) {
            // never leave a tile unattached: fall back to the plain host list
            LinearLayout host = category.isLayout() ? this.f1417a : this.b;
            if (host == null) {
                return item;
            }
            if (item.getParent() instanceof ViewGroup) {
                ((ViewGroup) item.getParent()).removeView(item);
            }
            host.addView(item);
            return item;
        }
        if (item.getParent() instanceof ViewGroup) {
            ((ViewGroup) item.getParent()).removeView(item);
        }
        box.addView(item);
        return item;
    }

    // ------------------------------------------------------------------ category of an entry

    /** Section a layout tile belongs to. */
    static Category categoryOf(a aVar) {
        if (aVar == null) return Category.lContainer;
        switch (aVar) {
            case eScrollHorizontal:
            case eScrollVertical:
            case eNestedScroll:
            case eNestedScrollView:
                return Category.lScroll;

            case eMaterialCard:
            case eTextInputLayout:
            case eMaterialButtonToggleGroup:
            case eSegmentedButton:
            case eChipGroup:
            case eCardView:
            case eMaterialCardView:
                return Category.lMaterial;

            case eAppBarLayout:
            case eDrawerLayout:
            case eCoordinatorLayout:
            case eNavigationRailView:
                return Category.lAppBar;

            case eLinearHorizontal:
            case eLinearVertical:
            case eRelativeLayout:
            case eFrameLayout:
            case eConstraintLayout:
            case eRadioGroup:
            case eLinearLayoutCompat:
                return Category.lContainer;
        }
        return Category.lContainer;
    }

    /** Section a widget tile belongs to. */
    static Category categoryOf(b bVar) {
        if (bVar == null) return Category.wOther;
        switch (bVar) {
            case eButton:
            case eTextView:
            case eEditText:
            case eImageView:
            case eCheckBox:
            case eSwitch:
            case eMaterialButton:
            case eMaterialButtonTonal:
            case eMaterialButtonOutlined:
            case eMaterialButtonText:
            case eMaterialButtonElevated:
            case eRadioButton:
            case eMaterialDivider:
            case eMaterialTextView:
            case eSeekBar:
            case eProgressBar:
            case eImageButton:
            case eSpace:
                return Category.wBasic;

            case eTextInputLayout:
            case eChip:
            case eTextInputEditText:
            case eSlider:
            case ePatternLock:
            case eOTPView:
            case eRangeSlider:
            case eMaterialAutoCompleteTextView:
            case eSearchBar:
            case eSpinner:
            case eInputChip:
            case eFilterChip:
            case eSuggestionChip:
            case eRatingBar:
            case eSearchView:
            case eNumberPicker:
            case eCheckedTextView:
            case eMultiAutoComplete:
            case eAutoCompleteTextView:
                return Category.wInput;

            case eWebView:
            case eLottie:
            case eLinearProgressIndicator:
            case eCircularProgressIndicator:
            case eAdView:
            case eMapView:
            case eVideoView:
            case eCircularProgress:
            case eLinearProgress:
            case eCircleImageView:
            case eShapeableImage:
            case eCodeView:
            case eYoutubePlayer:
            case eBadgeView:
            case eSignInButton:
            case eContentLoadingProgressBar:
            case eShapeableImageView:
                return Category.wDisplay;

            case eSwipeRefresh:
            case eMaterialCheckBox:
            case eMaterialRadioButton:
            case eMaterialSwitch:
            case eSwitchMaterial:
            case eMaterialToolbar:
            case eCollapsingToolbar:
            case eExtendedFab:
            case eFloatingActionButton:
            case eExtendedFloatingActionButton:
            case eToolbar:
                return Category.wMaterial;

            case eRecyclerView:
            case eTabLayout:
            case eBottomNavigationView:
            case eViewPager2:
            case eListView:
            case eCalendarView:
            case eViewPager:
            case eBottomNav:
            case eDatePicker:
            case eTimePicker:
            case eAnalogClock:
            case eDigitalClock:
            case eChronometer:
            case eGridView:
            case eBottomAppBar:
            case eNavigationView:
            case eTabItem:
                return Category.wLists;

            case eSwitchCompat:
            case eAppCompatButton:
            case eAppCompatTextView:
            case eAppCompatEditText:
            case eAppCompatImageView:
            case eAppCompatImageButton:
            case eAppCompatCheckBox:
            case eAppCompatRadioButton:
            case eAppCompatAutoCompleteTextView:
            case eAppCompatMultiAutoCompleteTextView:
            case eAppCompatSpinner:
            case eAppCompatSeekBar:
            case eAppCompatRatingBar:
            case eAppCompatToggleButton:
            case eAppCompatCheckedTextView:
                return Category.wCompat;

            case eCardView:
                return Category.wOther;
        }
        return Category.wOther;
    }

    public View a(Category category, a aVar, String str) {
        return moveToCategory(a(aVar, str), category);
    }

    public View a(Category category, b bVar, String str, String str2, String str3) {
        return moveToCategory(a(bVar, str, str2, str3), category);
    }

    public View a(a aVar, String str) {
        il ilVar;
        switch (aVar) {            case eLinearHorizontal:
                ilVar = new is(getContext());
                break;
            case eLinearVertical:
                ilVar = new it(getContext());
                break;
            case eScrollHorizontal:
                ilVar = new ix(getContext());
                break;
            case eScrollVertical:
                ilVar = new iy(getContext());
                break;
            case eFrameLayout:
                ilVar = new FrameLayoutPaletteItem(getContext());
                break;
            case eRelativeLayout:
                ilVar = new RelativeLayoutPaletteItem(getContext());
                break;
            case eConstraintLayout:
                ilVar = new ConstraintLayoutPaletteItem(getContext());
                break;
            case eNestedScroll:
                ilVar = new NestedScrollPaletteItem(getContext());
                break;
            case eRadioGroup:
                ilVar = new RadioGroupPaletteItem(getContext());
                break;
            case eMaterialCard:
                ilVar = new MaterialCardPaletteItem(getContext());
                break;
            case eTextInputLayout:
                ilVar = new TextInputLayoutPaletteItem(getContext());
                break;
            case eMaterialButtonToggleGroup:
                ilVar = new MaterialButtonToggleGroupPaletteItem(getContext());
                break;
            case eSegmentedButton:
                ilVar = new SegmentedButtonPaletteItem(getContext());
                break;
            case eAppBarLayout:
                ilVar = new AppBarLayoutPaletteItem(getContext());
                break;
            case eDrawerLayout:
                ilVar = new DrawerLayoutPaletteItem(getContext());
                break;
            case eChipGroup:
                ilVar = new ChipGroupPaletteItem(getContext());
                break;
            case eCoordinatorLayout:
                ilVar = new CoordinatorLayoutPaletteItem(getContext());
                break;
            case eCardView:
                ilVar = new CardViewPaletteItem(getContext());
                break;
            case eMaterialCardView:
                ilVar = new MaterialCardViewPaletteItem(getContext());
                break;
            case eNavigationRailView:
                ilVar = new NavigationRailViewPaletteItem(getContext());
                break;
            case eLinearLayoutCompat:
                ilVar = new LinearLayoutCompatPaletteItem(getContext());
                break;
            case eNestedScrollView:
                ilVar = new NestedScrollViewPaletteItem(getContext());
                break;
            default:
                ilVar = null;
                break;
        }
        if (ilVar == null) {
            return null;
        }
        if (str != null && str.length() > 0) {
            ilVar.setTag(str);
        }
        // auto-route into its section — the host activity does not have to know about categories
        return moveToCategory(ilVar, categoryOf(aVar));
    }

    public View a(b bVar, String str, String str2, String str3) {
        il ilVar;
        switch (bVar) {
            case eButton:
                ilVar = new im(getContext());
                break;
            case eEditText:
                ilVar = new ip(getContext());
                break;
            case eTextView:
                ilVar = new jc(getContext());
                break;
            case eCheckBox:
                ilVar = new io(getContext());
                break;
            case eWebView:
                ilVar = new jd(getContext());
                break;
            case eSwitch:
                ilVar = new jb(getContext());
                break;
            case eRecyclerView:
                ilVar = new RecyclerViewPaletteItem(getContext());
                break;
            case eMaterialButton:
                ilVar = new MaterialButtonPaletteItem(getContext());
                break;
            case eMaterialButtonTonal:
                ilVar = new MaterialButtonVariantPaletteItem(getContext(),
                        MaterialButtonVariantPaletteItem.STYLE_TONAL,
                        MaterialButtonVariantPaletteItem.LABEL_TONAL);
                break;
            case eMaterialButtonOutlined:
                ilVar = new MaterialButtonVariantPaletteItem(getContext(),
                        MaterialButtonVariantPaletteItem.STYLE_OUTLINED,
                        MaterialButtonVariantPaletteItem.LABEL_OUTLINED);
                break;
            case eMaterialButtonText:
                ilVar = new MaterialButtonVariantPaletteItem(getContext(),
                        MaterialButtonVariantPaletteItem.STYLE_TEXT,
                        MaterialButtonVariantPaletteItem.LABEL_TEXT);
                break;
            case eMaterialButtonElevated:
                ilVar = new MaterialButtonVariantPaletteItem(getContext(),
                        MaterialButtonVariantPaletteItem.STYLE_ELEVATED,
                        MaterialButtonVariantPaletteItem.LABEL_ELEVATED);
                break;
            case eLinearProgressIndicator:
                ilVar = new LinearProgressIndicatorPaletteItem(getContext());
                break;
            case eCircularProgressIndicator:
                ilVar = new CircularProgressIndicatorPaletteItem(getContext());
                break;
            case eBottomNavigationView:
                ilVar = new BottomNavigationViewPaletteItem(getContext());
                break;
            case eRangeSlider:
                ilVar = new RangeSliderPaletteItem(getContext());
                break;
            case eMaterialAutoCompleteTextView:
                ilVar = new MaterialAutoCompleteTextViewPaletteItem(getContext());
                break;
            case eViewPager2:
                ilVar = new ViewPager2PaletteItem(getContext());
                break;
            case eMaterialTextView:
                ilVar = new MaterialTextViewPaletteItem(getContext());
                break;
            case eSearchBar:
                ilVar = new SearchBarPaletteItem(getContext());
                break;
            case eTextInputLayout:
                ilVar = new TextInputLayoutPaletteItem(getContext());
                break;
            case eChip:
                ilVar = new ChipPaletteItem(getContext());
                break;
            case eTabLayout:
                ilVar = new TabLayoutPaletteItem(getContext());
                break;
            case eLottie:
                ilVar = new LottiePaletteItem(getContext());
                break;
            case eRadioButton:
                ilVar = new RadioButtonPaletteItem(getContext());
                break;
            case eTextInputEditText:
                ilVar = new TextInputEditPaletteItem(getContext());
                break;
            case eSlider:
                ilVar = new SliderPaletteItem(getContext());
                break;
            case eSwipeRefresh:
                ilVar = new SwipeRefreshPaletteItem(getContext());
                break;
            case eMaterialDivider:
                ilVar = new MaterialDividerPaletteItem(getContext());
                break;
            case eBarrier:
                ilVar = new BarrierPaletteItem(getContext());
                break;
            case eFlow:
                ilVar = new FlowPaletteItem(getContext());
                break;
            case eGroup:
                ilVar = new GroupPaletteItem(getContext());
                break;
            case ePatternLock:
                ilVar = new PatternLockPaletteItem(getContext());
                break;
            case eOTPView:
                ilVar = new OTPViewPaletteItem(getContext());
                break;
            case eMaterialCheckBox:
                ilVar = new MaterialCheckBoxPaletteItem(getContext());
                break;
            case eMaterialRadioButton:
                ilVar = new MaterialRadioButtonPaletteItem(getContext());
                break;
            case eMaterialSwitch:
                ilVar = new MaterialSwitchPaletteItem(getContext());
                break;
            case eListView:
                ilVar = new iu(getContext());
                break;
            case eSpinner:
                ilVar = new ja(getContext());
                break;
            case eSeekBar:
                ilVar = new iz(getContext());
                break;
            case eCalendarView:
                ilVar = new in(getContext());
                break;
            case eAdView:
                ilVar = new ik(getContext());
                break;
            case eProgressBar:
                ilVar = new iw(getContext());
                break;
            case eMapView:
                ilVar = new iv(getContext());
                break;
            case eVideoView:
                ilVar = new VideoViewPaletteItem(getContext());
                break;
            case eViewPager:
                ilVar = new ViewPagerPaletteItem(getContext());
                break;
            case eBottomNav:
                ilVar = new BottomNavPaletteItem(getContext());
                break;
            case eCardView:
                ilVar = new CardViewPaletteItem(getContext());
                break;
            case eSwitchMaterial:
                ilVar = new SwitchMaterialPaletteItem(getContext());
                break;
            case eMaterialToolbar:
                ilVar = new MaterialToolbarPaletteItem(getContext());
                break;
            case eCircularProgress:
                ilVar = new CircularProgressPaletteItem(getContext());
                break;
            case eLinearProgress:
                ilVar = new LinearProgressPaletteItem(getContext());
                break;
            case eInputChip:
                ilVar = new InputChipPaletteItem(getContext());
                break;
            case eFilterChip:
                ilVar = new FilterChipPaletteItem(getContext());
                break;
            case eSuggestionChip:
                ilVar = new SuggestionChipPaletteItem(getContext());
                break;
            case eSwitchCompat:
                ilVar = new SwitchCompatPaletteItem(getContext());
                break;
            case eDatePicker:
                ilVar = new DatePickerPaletteItem(getContext());
                break;
            case eTimePicker:
                ilVar = new TimePickerPaletteItem(getContext());
                break;
            case eAnalogClock:
                ilVar = new AnalogClockPaletteItem(getContext());
                break;
            case eDigitalClock:
                ilVar = new DigitalClockPaletteItem(getContext());
                break;
            case eRatingBar:
                ilVar = new RatingBarPaletteItem(getContext());
                break;
            case eSearchView:
                ilVar = new SearchViewPaletteItem(getContext());
                break;
            case eNumberPicker:
                ilVar = new NumberPickerPaletteItem(getContext());
                break;
            case eImageButton:
                ilVar = new ImageButtonPaletteItem(getContext());
                break;
            case eSpace:
                ilVar = new SpacePaletteItem(getContext());
                break;
            case eCheckedTextView:
                ilVar = new CheckedTextViewPaletteItem(getContext());
                break;
            case eChronometer:
                ilVar = new ChronometerPaletteItem(getContext());
                break;
            case eMultiAutoComplete:
                ilVar = new MultiAutoCompletePaletteItem(getContext());
                break;
            case eGridView:
                ilVar = new GridViewPaletteItem(getContext());
                break;
            case eAutoCompleteTextView:
                ilVar = new AutoCompleteTextViewPaletteItem(getContext());
                break;
            case eCollapsingToolbar:
                ilVar = new CollapsingToolbarPaletteItem(getContext());
                break;
            case eCircleImageView:
                ilVar = new CircleImageViewPaletteItem(getContext());
                break;
            case eShapeableImage:
                ilVar = new ShapeableImagePaletteItem(getContext());
                break;
            case eExtendedFab:
                ilVar = new ExtendedFabPaletteItem(getContext());
                break;
            case eCodeView:
                ilVar = new CodeViewPaletteItem(getContext());
                break;
            case eYoutubePlayer:
                ilVar = new YoutubePlayerPaletteItem(getContext());
                break;
            case eBadgeView:
                ilVar = new BadgeViewPaletteItem(getContext());
                break;
            case eSignInButton:
                ilVar = new SignInButtonPaletteItem(getContext());
                break;
            case eFloatingActionButton:
                ilVar = new FloatingActionButtonPaletteItem(getContext());
                break;
            case eExtendedFloatingActionButton:
                ilVar = new ExtendedFloatingActionButtonPaletteItem(getContext());
                break;
            case eContentLoadingProgressBar:
                ilVar = new ContentLoadingProgressBarPaletteItem(getContext());
                break;
            case eBottomAppBar:
                ilVar = new BottomAppBarPaletteItem(getContext());
                break;
            case eNavigationView:
                ilVar = new NavigationViewPaletteItem(getContext());
                break;
            case eShapeableImageView:
                ilVar = new ShapeableImageViewPaletteItem(getContext());
                break;
            case eAppCompatButton:
                ilVar = new AppCompatButtonPaletteItem(getContext());
                break;
            case eAppCompatTextView:
                ilVar = new AppCompatTextViewPaletteItem(getContext());
                break;
            case eAppCompatEditText:
                ilVar = new AppCompatEditTextPaletteItem(getContext());
                break;
            case eAppCompatImageView:
                ilVar = new AppCompatImageViewPaletteItem(getContext());
                break;
            case eAppCompatImageButton:
                ilVar = new AppCompatImageButtonPaletteItem(getContext());
                break;
            case eAppCompatCheckBox:
                ilVar = new AppCompatCheckBoxPaletteItem(getContext());
                break;
            case eAppCompatRadioButton:
                ilVar = new AppCompatRadioButtonPaletteItem(getContext());
                break;
            case eAppCompatAutoCompleteTextView:
                ilVar = new AppCompatAutoCompleteTextViewPaletteItem(getContext());
                break;
            case eAppCompatMultiAutoCompleteTextView:
                ilVar = new AppCompatMultiAutoCompleteTextViewPaletteItem(getContext());
                break;
            case eAppCompatSpinner:
                ilVar = new AppCompatSpinnerPaletteItem(getContext());
                break;
            case eAppCompatSeekBar:
                ilVar = new AppCompatSeekBarPaletteItem(getContext());
                break;
            case eAppCompatRatingBar:
                ilVar = new AppCompatRatingBarPaletteItem(getContext());
                break;
            case eAppCompatToggleButton:
                ilVar = new AppCompatToggleButtonPaletteItem(getContext());
                break;
            case eAppCompatCheckedTextView:
                ilVar = new AppCompatCheckedTextViewPaletteItem(getContext());
                break;
            case eToolbar:
                ilVar = new ToolbarPaletteItem(getContext());
                break;
            case eTabItem:
                ilVar = new TabItemPaletteItem(getContext());
                break;
            case eImageView:
                ilVar = new ir(getContext());
                ((ir) ilVar).setResourceName(str3);
                break;
            default:
                ilVar = null;
                break;
        }
        if (ilVar == null) {
            return null;
        }
        if (str != null && str.length() > 0) {
            ilVar.setTag(str);
        }
        ilVar.setText(str2);
        ilVar.setName(str3);
        return moveToCategory(ilVar, categoryOf(bVar));
    }

    /** normalise params before the first measure pass */
    public void fixTableRows() {
        com.nexusteam.internal.TableRowFix.apply(this);
    }

    public void setLayoutVisible(int i) {
        this.f1417a.setVisibility(i);
        this.c.setVisibility(i);
        this.d.setVisibility(i);
    }

    public void setWidgetVisible(int i) {
        // the category sections live inside this.b, so hiding the host hides them too
        this.b.setVisibility(i);
        this.e.setVisibility(i);
    }

}
