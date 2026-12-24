package com.nexusteam.internal.editor.view;
import com.nexusteam.blacklogics.R;


import com.nexusteam.internal.CanvasZoom;
import com.nexusteam.internal.ek;
import com.nexusteam.internal.en;
import com.nexusteam.internal.fe;
import com.nexusteam.internal.gg;
import com.nexusteam.internal.hm;
import com.nexusteam.internal.hn;
import com.nexusteam.internal.hp;
import com.nexusteam.internal.hq;
import com.nexusteam.internal.hy;
import com.nexusteam.internal.ii;
import com.nexusteam.internal.ik;
import com.nexusteam.internal.il;
import com.nexusteam.internal.iq;
import com.nexusteam.internal.is;
import com.nexusteam.internal.it;
import com.nexusteam.internal.iv;
import com.nexusteam.internal.kd;
import com.nexusteam.internal.ke;
import com.nexusteam.internal.kk;
import com.nexusteam.internal.kp;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.kv;
import com.nexusteam.internal.ky;
import com.nexusteam.internal.lv;
import com.nexusteam.internal.ma;
import com.nexusteam.internal.*;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Vibrator;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.nexusteam.internal.beans.HistoryViewBean;
import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.internal.beans.ProjectResourceBean;
import com.nexusteam.internal.beans.ViewBean;
import com.nexusteam.internal.beans.WidgetCollectionBean;
import com.nexusteam.internal.editor.view.palette.PaletteFavorite;
import com.nexusteam.internal.editor.view.chrome.BlueprintOverlay;
import com.nexusteam.internal.editor.view.chrome.CanvasChrome;
import com.nexusteam.internal.editor.view.chrome.CanvasChromePrefs;
import com.nexusteam.internal.editor.view.chrome.CanvasDeviceProfile;
import com.nexusteam.internal.editor.view.chrome.CanvasSettings;
import com.nexusteam.internal.editor.view.chrome.CanvasUiSpec;
import com.nexusteam.internal.editor.view.chrome.GridOverlay;
import com.nexusteam.internal.editor.view.chrome.MeasureOverlay;
import com.nexusteam.internal.editor.view.ops.SelectionChip;
import com.nexusteam.internal.editor.view.ops.WidgetActions;
import com.nexusteam.internal.editor.view.palette.PaletteWidget;
import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

public class ViewEditor extends RelativeLayout implements View.OnClickListener, View.OnTouchListener {
    private ViewDummy A;
    private ImageView B;
    private ObjectAnimator C;
    private ObjectAnimator D;
    private boolean E = false;
    private boolean F = false;
    private boolean G = false;
    private boolean H = true;
    private FrameLayout I;
    private int[] J = new int[2];
    private hq K;
    private int L = 50;
    private int M = 30;
    private boolean N;
    private hp O;
    private gg P;
    private hm Q;
    private hn R;
    private Tracker S;
    private ProjectFileBean T;
    private boolean U = true;
    private boolean V = false;
    private LinearLayout W;
    /** Canvas chrome: one bar + one settings sheet (device, blueprint, grid, build). */
    private CanvasChrome canvasChrome;
    private BlueprintOverlay blueprintOverlay;
    private GridOverlay gridOverlay;
    private MeasureOverlay measureOverlay;
    /** v8: long-press menu + Wrap chip are served by the owner of the layout data. */
    private WidgetActions widgetActions;
    private SelectionChip selectionChip;
    /** "Drag a widget here" hint, shown while the design has no widget. */
    private TextView emptyHint;
    private CanvasDeviceProfile deviceProfile;
    /** chrome band heights the last fit used — a change triggers one refit pass. */
    private int lastChromeBands = -1;
    /** Box the last fit used. Re-used while the measurement stays inside 2 dp (no jitter). */
    private int lastBoxW = 0;
    private int lastBoxH = 0;
    
    public ViewPane f1388a;
    public b aa;
    public b ab;
    private boolean favoritesLoaded = false;
    private LinearLayout ac;
    private Runnable ad = new Runnable() {
        public void run() {
            ViewEditor.this.l();
        }
    };
    public boolean b = true;
    private String c;
    private String d;
    private final int e = 99;
    private int f = 99;
    // one counter per ViewBean type. 256 entries so the new Material widgets (200..233)
    // also get their own counter — with 128 they all shared `f`, which started at 99 and
    // produced ids like "segmented_button100" for the very first tile.
    private int[] g = new int[256];
    private float h = 0.0f;
    private int i;
    private int j;
    private int k;
    private int l;
    private PaletteWidget m;
    private PaletteFavorite n;
    private LinearLayout o;
    private TextView p;
    private ImageView q;
    private LinearLayout r;
    private TextView s;
    private ImageView veNavIcon;
    private ImageView veMoreIcon;
    private TextView veTime;
    private Vibrator t;
    private View u = null;
    private final Handler v = new Handler();
    private boolean w = false;
    private float x = 0.0f;
    private float y = 0.0f;
    private float scrollLastX = 0.0f;
    private float scrollLastY = 0.0f;
    private int z = 0;
    
    public enum PaletteGroupType {
        ePaletteGroup_basic,
        ePaletteGroup_favorite
    }
    
    public ViewEditor(Context context) {
        super(context);
        a(context);
    }
    
    public ViewEditor(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        a(context);
    }
    
    private void a(Context context) {
        kp.a(context, this, com.nexusteam.blacklogics.R.layout.view_editor_v1);



        this.m = (PaletteWidget) findViewById(com.nexusteam.blacklogics.R.id.palette_widget);
        this.n = (PaletteFavorite) findViewById(com.nexusteam.blacklogics.R.id.palette_favorite);
        this.A = (ViewDummy) findViewById(com.nexusteam.blacklogics.R.id.dummy);
        this.B = (ImageView) findViewById(com.nexusteam.blacklogics.R.id.icon_delete);
        this.I = (FrameLayout) findViewById(com.nexusteam.blacklogics.R.id.shape);
        this.W = (LinearLayout) findViewById(com.nexusteam.blacklogics.R.id.palette_group);
        h();
        updatePaletteForWindow();
        findViewById(com.nexusteam.blacklogics.R.id.btn_editproperties).setOnClickListener(this);
        findViewById(com.nexusteam.blacklogics.R.id.img_close).setOnClickListener(this);
        this.h = kp.a(context, 1.0f);
        this.L = (int) (((float) this.L) * this.h);
        this.M = (int) (((float) this.M) * this.h);
        this.k = getResources().getDisplayMetrics().widthPixels;
        this.l = getResources().getDisplayMetrics().heightPixels;
        this.ac = new LinearLayout(context);
        this.ac.setOrientation(1);
        this.ac.setGravity(17);
        this.ac.setLayoutParams(new FrameLayout.LayoutParams(this.k, this.l));
        this.I.addView(this.ac);
        this.o = new LinearLayout(context);
        this.o.setBackgroundColor(-16743230);
        this.o.setOrientation(0);
        this.o.setGravity(16);
        this.o.setLayoutParams(new FrameLayout.LayoutParams(this.k, (int) (this.h * 25.0f)));
        this.p = new TextView(context);
        this.p.setTextColor(-1);
        this.p.setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
        this.p.setPadding((int) (this.h * 8.0f), 0, 0, 0);
        this.p.setGravity(16);
        this.p.setTextSize(11.0f);
        this.p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        this.o.addView(this.p);
        this.q = new ImageView(context);
        this.q.setImageResource(com.nexusteam.blacklogics.R.drawable.ve_status_icons);
        this.q.setColorFilter(-1);
        this.q.setPadding(0, (int) (this.h * 6.0f), (int) (this.h * 6.0f), (int) (this.h * 6.0f));
        this.q.setLayoutParams(new LinearLayout.LayoutParams(0, -1, 1.0f));
        this.q.setScaleType(ImageView.ScaleType.FIT_END);
        this.o.addView(this.q);
        this.veTime = new TextView(context);
        this.veTime.setTextColor(-1);
        this.veTime.setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
        this.veTime.setPadding(0, 0, (int) (this.h * 8.0f), 0);
        this.veTime.setGravity(16);
        this.veTime.setTextSize(12.0f);
        this.veTime.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        this.veTime.setText(new java.text.SimpleDateFormat("h:mm", java.util.Locale.getDefault()).format(new java.util.Date()));
        this.o.addView(this.veTime);
        this.I.addView(this.o);
        this.r = new LinearLayout(context);
        this.r.setBackgroundColor(-16740915);
        this.r.setOrientation(0);
        this.r.setGravity(16);
        this.r.setLayoutParams(new FrameLayout.LayoutParams(this.k, (int) (this.h * 48.0f)));
        this.veNavIcon = new ImageView(context);
        this.veNavIcon.setImageResource(com.nexusteam.blacklogics.R.drawable.ve_ic_menu);
        this.veNavIcon.setColorFilter(-1);
        LinearLayout.LayoutParams navParams = new LinearLayout.LayoutParams((int) (this.h * 24.0f), (int) (this.h * 24.0f));
        navParams.setMargins((int) (this.h * 16.0f), 0, 0, 0);
        this.veNavIcon.setLayoutParams(navParams);
        this.r.addView(this.veNavIcon);
        this.s = new TextView(context);
        this.s.setTextColor(-1);
        this.s.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.s.setPadding((int) (this.h * 20.0f), 0, 0, 0);
        this.s.setGravity(16);
        this.s.setTextSize(18.0f);
        this.s.setText("Toolbar");
        this.s.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        this.r.addView(this.s);
        this.veMoreIcon = new ImageView(context);
        this.veMoreIcon.setImageResource(com.nexusteam.blacklogics.R.drawable.ve_ic_more);
        this.veMoreIcon.setColorFilter(-1);
        LinearLayout.LayoutParams moreParams = new LinearLayout.LayoutParams((int) (this.h * 24.0f), (int) (this.h * 24.0f));
        moreParams.setMargins(0, 0, (int) (this.h * 12.0f), 0);
        this.veMoreIcon.setLayoutParams(moreParams);
        this.r.addView(this.veMoreIcon);
        this.I.addView(this.r);
        this.f1388a = new ViewPane(getContext());
        this.f1388a.setLayoutParams(new FrameLayout.LayoutParams(this.k, this.l));
        this.I.addView(this.f1388a);
        this.f1388a.setOnTouchListener(this);
        bindZoomModel();
        this.t = (Vibrator) context.getSystemService("vibrator");
        this.N = new kv(context, "P12").a("P12I0", true);
        this.z = ViewConfiguration.get(context).getScaledTouchSlop();
        installCanvasChrome(context);
    }

    // ================= canvas chrome (device preview / zoom / blueprint / run) =================

    /**
     * v6: installs the chrome state + the three canvas overlays (grid/rulers, blueprint, empty hint)
     * inside the {@code shape} frame. No control is drawn on top of the design any more — the bar
     * and the settings sheet are added by the host activity (see CanvasBar / CanvasSettingsSheet).
     */
    private void installCanvasChrome(Context context) {
        if (canvasChrome != null || this.I == null) return;
        this.canvasChrome = new CanvasChrome(context);
        this.deviceProfile = this.canvasChrome.getProfile();

        // grid / rulers / safe area first, blueprint on top of it
        this.gridOverlay = new GridOverlay(context);
        this.gridOverlay.setPaneProvider(new GridOverlay.PaneProvider() {
            public View pane() {
                return ViewEditor.this.f1388a;
            }
        });
        this.I.addView(this.gridOverlay, new FrameLayout.LayoutParams(-1, -1));

        this.blueprintOverlay = new BlueprintOverlay(context);
        this.blueprintOverlay.setPaneProvider(new BlueprintOverlay.PaneProvider() {
            public View pane() {
                return ViewEditor.this.f1388a;
            }
        });
        this.I.addView(this.blueprintOverlay, new FrameLayout.LayoutParams(-1, -1));

        // size labels / margin+padding / small touch targets, above the blueprint
        this.measureOverlay = new MeasureOverlay(context);
        this.measureOverlay.setPaneProvider(new MeasureOverlay.PaneProvider() {
            public View pane() {
                return ViewEditor.this.f1388a;
            }
        });
        this.I.addView(this.measureOverlay, new FrameLayout.LayoutParams(-1, -1));

        // floating "Wrap" chip on the selected widget (off until Canvas settings turn it on)
        this.selectionChip = new SelectionChip(context);
        this.I.addView(this.selectionChip, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                android.view.Gravity.TOP | android.view.Gravity.LEFT));

        this.emptyHint = new TextView(context);
        this.emptyHint.setText(com.nexusteam.internal.editor.view.chrome.ChromeStrings.emptyCanvasHint());
        this.emptyHint.setTextSize(12.0f);
        this.emptyHint.setGravity(android.view.Gravity.CENTER);
        this.emptyHint.setTextColor(themeColor(com.google.android.material.R.attr.colorOnSurfaceVariant, 0xFFCAC4D0));
        this.emptyHint.setPadding(dp(24), dp(12), dp(24), dp(12));
        this.emptyHint.setVisibility(View.GONE);
        FrameLayout.LayoutParams hintParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintParams.gravity = android.view.Gravity.CENTER;
        this.I.addView(this.emptyHint, hintParams);

        this.canvasChrome.bind(this);
        this.canvasChrome.setListener(new CanvasChrome.Listener() {
            public void onRun() {
                runFromCanvas();
            }

            public void onTools() {
                openBuildTools();
            }

            public void onProfileChanged(CanvasDeviceProfile profile) {
                // the chrome already persisted the frame; just take it and re-fit once
                ViewEditor.this.deviceProfile = profile;
                applyCanvasSettings(canvasChrome.getSettings());
            }

            public void onBlueprintChanged(boolean active) {
                applyCanvasSettings(canvasChrome.getSettings());
            }

            public void onSettingsChanged(CanvasSettings settings) {
                applyCanvasSettings(settings);
            }

            public void onFitRequested() {
                if (f1388a != null) f1388a.resetZoom();
                a();
            }

            public void onPlayAnimation() {
                playPreviewAnimation();
            }
        });
        // the bar itself is added by ViewBuilderFragmentActivity above the editor card
        this.canvasChrome.applyProfile(this.deviceProfile, false);
        applyCanvasSettings(this.canvasChrome.getSettings());
    }

    /**
     * One place where a settings change (sheet, shortcut or restore) reaches the canvas: overlays,
     * frame profile and a fresh fit. Never calls back into the chrome, so no loop.
     */
    private void applyCanvasSettings(CanvasSettings settings) {
        if (settings == null) return;
        if (this.blueprintOverlay != null) {
            this.blueprintOverlay.setActive(settings.blueprint);
            this.blueprintOverlay.setShowIds(settings.showIds);
        }
        if (this.measureOverlay != null) {
            this.measureOverlay.setModes(settings.sizeLabels, settings.spacing, settings.touchCheck);
        }
        if (this.selectionChip != null) {
            this.selectionChip.setFeatureEnabled(settings.wrapChip);
            this.selectionChip.bringToFront();   // the measure overlay brings itself to the front too
        }
        if (this.gridOverlay != null) {
            this.gridOverlay.setProfile(getDeviceProfile());
            this.gridOverlay.setSettings(settings);
        }
        // frame hamesha settings se — isliye "desktop apply nahi hua" wali race nahi bachti
        CanvasDeviceProfile fromSettings = settings.profile();
        if (fromSettings != null) {
            this.deviceProfile = fromSettings;
            CanvasChromePrefs.saveProfile(getContext(), fromSettings);
        }
        // v28: preview look — dark palette (rebuilds the widgets in a night context) + motion
        if (this.f1388a != null) {
            this.animatePreview = settings.animatePreview;
            this.f1388a.setAnimatePreview(settings.animatePreview);
            if (this.f1388a.setNightPreview(settings.nightPreview)) {
                applyPreviewLookColours(settings.nightPreview);
                reloadCanvasForPreviewTheme();
            }
        }
        updateEmptyHint();
        a();
    }

    public GridOverlay getGridOverlay() {
        return this.gridOverlay;
    }

    /** Window size class of the editor: phone, tablet or desktop emulator window. */
    public CanvasUiSpec canvasSpec() {
        return CanvasUiSpec.ofPixels(Math.max(1, getWidth()), Math.max(1, getHeight()),
                getResources().getDisplayMetrics().density);
    }

    /** Palette rail width for the current window — narrow on a phone, wide on a tablet. */
    private void updatePaletteForWindow() {
        try {
            View palette = findViewById(com.nexusteam.blacklogics.R.id.layout_palette);
            if (palette == null) return;
            int width = dp(canvasSpec().paletteWidthDp());
            ViewGroup.LayoutParams params = palette.getLayoutParams();
            if (params != null && params.width != width) {
                params.width = width;
                palette.setLayoutParams(params);
            }
        } catch (Throwable ignored) {
        }
    }

    /** The "drag a widget here" hint disappears as soon as the design has a widget. */
    private void updateEmptyHint() {
        if (this.emptyHint == null) return;
        boolean show = this.canvasChrome != null
                && this.canvasChrome.getSettings().hints
                && this.f1388a != null
                && this.f1388a.getChildCount() == 0;
        this.emptyHint.setVisibility(show ? View.VISIBLE : View.GONE);
        if (show) this.emptyHint.bringToFront();
    }

    // ================= v28: preview look (dark theme + animation) =================

    private boolean animatePreview = false;

    /** Canvas settings → "Animate preview": widgets animate in when they land. */
    public void setAnimatePreview(boolean on) {
        this.animatePreview = on;
        if (this.f1388a != null) this.f1388a.setAnimatePreview(on);
    }

    public boolean isAnimatePreview() {
        return this.animatePreview;
    }

    /** Canvas settings → "Play animation": replay the entrance of the whole screen. */
    public void playPreviewAnimation() {
        if (this.f1388a == null) return;
        android.view.ViewGroup root = this.f1388a.getRoot();
        if (root == null) return;
        this.f1388a.bringToFront();
        com.nexusteam.internal.editor.view.PreviewAnimation.screen(root);
    }

    /**
     * The widgets are real Material views, so their colours are resolved from the theme they were
     * BUILT with — a night preview can only be honest if they are built again. This clears the
     * canvas and puts every saved widget back through {@code ViewPane}, exactly like the activity's
     * own reload, but without touching the history (the XML did not change).
     */
    private void reloadCanvasForPreviewTheme() {
        if (this.f1388a == null || this.c == null || this.d == null) return;
        try {
            ArrayList<ViewBean> beans = ma.a(this.c).a(this.d);
            if (beans == null || beans.isEmpty()) {
                this.f1388a.requestLayout();
                this.f1388a.invalidate();
                return;
            }
            d();                 // clear the canvas + drop the selection
            a(lw.a(beans));      // every widget again, now in the other theme
            e();
            if (this.T != null && this.T.hasActivityOption(8)) {
                d(ma.a(this.c).d(this.d));
            }
            applyPreviewBorders();
            if (this.animatePreview) {
                android.view.ViewGroup root = this.f1388a.getRoot();
                if (root != null) PreviewAnimation.screen(root);
            }
            a();
        } catch (Throwable t) {
            android.util.Log.e("ViewEditor", "night preview reload failed", t);
        }
    }

    /** Switches the preview frame (phone / tablet / desktop / custom) and re-fits the canvas. */
    public void setDeviceProfile(CanvasDeviceProfile profile) {
        this.deviceProfile = profile == null ? CanvasDeviceProfile.auto() : profile;
        CanvasChromePrefs.saveProfile(getContext(), this.deviceProfile);
        if (this.canvasChrome != null) this.canvasChrome.applyProfile(this.deviceProfile, false);
        a();
    }

    public CanvasDeviceProfile getDeviceProfile() {
        return this.deviceProfile == null ? CanvasDeviceProfile.auto() : this.deviceProfile;
    }

    public CanvasChrome getCanvasChrome() {
        return this.canvasChrome;
    }

    public BlueprintOverlay getBlueprintOverlay() {
        return this.blueprintOverlay;
    }

    /** Reuses the RUN button of the control panel, so build + save + ads stay in one place. */
    private void runFromCanvas() {
        try {
            View run = findViewById(com.nexusteam.blacklogics.R.id.execute_button);
            if (run != null) {
                run.performClick();
                return;
            }
        } catch (Throwable ignored) {
        }
        Activity activity = activityOf(getContext());
        if (activity != null) {
            View run = activity.findViewById(com.nexusteam.blacklogics.R.id.execute_button);
            if (run != null) run.performClick();
        }
    }

    /** Opens the same build-tools popup the project-detail button opens. */
    private void openBuildTools() {
        try {
            View tools = findViewById(com.nexusteam.blacklogics.R.id.project_detail);
            if (tools == null) {
                Activity activity = activityOf(getContext());
                if (activity != null) tools = activity.findViewById(com.nexusteam.blacklogics.R.id.project_detail);
            }
            if (tools != null) tools.performClick();
        } catch (Throwable ignored) {
        }
    }

    private static Activity activityOf(Context context) {
        // ContextWrapper is written out fully qualified: this file does not import it
        Context current = context;
        while (current instanceof android.content.ContextWrapper) {
            if (current instanceof Activity) return (Activity) current;
            current = ((android.content.ContextWrapper) current).getBaseContext();
        }
        return current instanceof Activity ? (Activity) current : null;
    }

    /** Width of the canvas area (the {@code shape} frame that excludes the palette). */
    private int canvasAvailableWidth() {
        int width = this.I != null ? this.I.getWidth() : 0;
        return stableBox(width, this.k - getResources().getDimensionPixelSize(com.nexusteam.blacklogics.R.dimen.ve_palette_width), true);
    }

    /** Height of the canvas area, before the fit. */
    private int canvasAvailableHeight() {
        int height = this.I != null ? this.I.getHeight() : 0;
        return stableBox(height,
                (((this.l - ((int) (this.h * 25.0f))) - ((int) (this.h * 44.0f))) - ((int) (this.h * 48.0f))) - ((int) (this.h * 48.0f)),
                false);
    }

    /**
     * One box per fit. Two things made the frame change size on its own ("chhota-bada hota
     * rehta hai"):
     * <ul>
     *   <li>the box was read live from {@code shape}; a canvas that wraps its content grows
     *       with the frame it holds, so every pass measured a different box (fit feeding
     *       itself). It is now clamped to the editor's own size.</li>
     *   <li>sub-2dp measurement noise changed the fit scale. A box within 2dp of the last one
     *       keeps the previous value, so the frame stays exactly where it was.</li>
     * </ul>
     */
    private int stableBox(int measured, int fallback, boolean isWidth) {
        int box = measured;
        int limit = isWidth ? getWidth() : getHeight();
        if (box <= 0 || (limit > 0 && box > limit)) box = limit > 0 ? limit : fallback;
        if (box <= 0) box = fallback;
        if (box <= 0) box = 1;
        int last = isWidth ? this.lastBoxW : this.lastBoxH;
        if (last > 0 && Math.abs(box - last) <= dp(2)) box = last;
        if (isWidth) {
            this.lastBoxW = box;
        } else {
            this.lastBoxH = box;
        }
        return box;
    }

    /** Frame metrics: the selected device profile, or this phone when the profile is Auto. */
    private void applyDeviceMetrics() {
        float density = this.h > 0.0f ? this.h : getResources().getDisplayMetrics().density;
        CanvasDeviceProfile profile = this.deviceProfile;
        if (profile == null || profile.isAuto()) {
            this.k = getResources().getDisplayMetrics().widthPixels;
            this.l = getResources().getDisplayMetrics().heightPixels;
        } else {
            this.k = Math.max(1, profile.widthPx(density));
            this.l = Math.max(1, profile.heightPx(density));
        }
    }

    private float frameDensity() {
        return this.h > 0.0f ? this.h : getResources().getDisplayMetrics().density;
    }

    /** Status-bar strip height of the previewed frame. */
    private int frameStatusBarHeight() {
        CanvasDeviceProfile profile = this.deviceProfile;
        if (profile == null || profile.isAuto()) return ky.h(getContext());
        return profile.statusBarPx(frameDensity());
    }

    /** App-toolbar strip height of the previewed frame. */
    private int frameToolbarHeight() {
        CanvasDeviceProfile profile = this.deviceProfile;
        if (profile == null || profile.isAuto()) return ky.g(getContext());
        return profile.toolbarPx(frameDensity());
    }
    
    /**
     * v6: the zoom pill is gone. Zoom is a gesture (two fingers on the canvas, mouse wheel on a
     * desktop) and the only visible control is the "Fit" chip the canvas bar shows while the frame
     * is away from its fit scale — see CanvasBar. A percentage label nobody reads, three buttons and
     * a floating pill over the design were the least useful 48dp of the editor.
     */

    /**
     * Connects the zoom model (two-finger pinch, mouse wheel) to the frame fit. Called once the
     * ViewPane exists: every zoom / pan / reset re-runs a(), which scales and positions the whole
     * device frame — status bar, toolbar and design together.
     *
     * <p>v6: this method lives here on purpose. The zoom PILL was removed, the zoom MODEL was not:
     * without it a pinch would change the scale and nothing on screen would move.</p>
     */
    private void bindZoomModel() {
        try {
            if (f1388a == null || f1388a.getCanvasZoom() == null) return;
            f1388a.getCanvasZoom().setOnChanged(new Runnable() {
                public void run() {
                    a();
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    /** Resolves a Material 3 theme attribute to an ARGB colour (fallback for old themes). */
    private int themeColor(int attrResId, int fallback) {
        try {
            android.util.TypedValue tv = new android.util.TypedValue();
            if (getContext().getTheme().resolveAttribute(attrResId, tv, true)) {
                if (tv.resourceId != 0) {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                        return getContext().getColor(tv.resourceId);
                    }
                    return getContext().getResources().getColor(tv.resourceId);
                }
                return tv.data;
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    public void h() {
        this.aa = new b(getContext());
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -1);
        layoutParams.weight = 1.0f;
        this.aa.setLayoutParams(layoutParams);
        this.aa.a(PaletteGroupType.ePaletteGroup_basic);
        this.aa.setSelected(true);
        this.aa.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                ViewEditor.this.a(PaletteGroupType.ePaletteGroup_basic);
            }
        });
        this.ab = new b(getContext());
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -1);
        layoutParams2.weight = 1.0f;
        this.ab.setLayoutParams(layoutParams2);
        this.ab.a(PaletteGroupType.ePaletteGroup_favorite);
        this.ab.setSelected(false);
        this.ab.animate().scaleX(0.9f).scaleY(0.9f).alpha(0.6f).start();
        this.ab.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                ViewEditor.this.a(PaletteGroupType.ePaletteGroup_favorite);
            }
        });
        this.W.removeAllViews();
        this.W.addView(this.aa);
        this.W.addView(this.ab);
        this.a(PaletteGroupType.ePaletteGroup_basic);
    }

    /**
     * Switches the palette group. One place for the whole switch (tab click, tab's own
     * OnClickListener, restore after a reload) so the group can never stay stuck.
     */
    public void a(PaletteGroupType groupType) {
        if (groupType == null) groupType = PaletteGroupType.ePaletteGroup_basic;
        boolean favorite = groupType == PaletteGroupType.ePaletteGroup_favorite;
        if (favorite) {
            j();
        } else {
            i();
        }
        if (this.aa != null) {
            this.aa.animate().scaleX(favorite ? 0.9f : 1.0f).scaleY(favorite ? 0.9f : 1.0f)
                    .alpha(favorite ? 0.6f : 1.0f).start();
            this.aa.setSelected(!favorite);
        }
        if (this.ab != null) {
            this.ab.animate().scaleX(favorite ? 1.0f : 0.9f).scaleY(favorite ? 1.0f : 0.9f)
                    .alpha(favorite ? 1.0f : 0.6f).start();
            this.ab.setSelected(favorite);
        }
    }
    
    public void i() {
        this.m.setVisibility(0);
        this.n.setVisibility(8);
        this.m.requestLayout();
        this.m.invalidate();
    }
    
    public void j() {
        this.m.setVisibility(8);
        this.n.setVisibility(0);
        // first switch: fill the group, otherwise the panel looks empty and "nothing changed"
        if (!this.favoritesLoaded) {
            this.favoritesLoaded = true;
            try {
                setFavoriteData(en.f().g());
            } catch (Throwable ignored) {
            }
        }
        this.n.requestLayout();
        this.n.invalidate();
    }
    
    public void a(String str) {
        hq a2 = this.f1388a.a(str);
        if (a2 != null && this.K != a2) {
            if (this.K != null) {
                this.K.setSelection(false);
                DesignTimeSelection.apply((View) this.K, false);
            }
            a2.setSelection(true);
            DesignTimeSelection.apply((View) a2, true);
            this.K = a2;
            updateSelectionChip();
        }
    }
    
    public void a() {
        if (this.U) {
            this.r.setVisibility(0);
        } else {
            this.r.setVisibility(8);
        }
        if (this.V) {
            this.o.setVisibility(8);
        } else {
            this.o.setVisibility(0);
        }
        this.f1388a.setVisibility(0);
        applyDeviceMetrics();
        // Free space of the canvas area (the `shape` frame, palette excluded).
        int availW = canvasAvailableWidth();
        int availH = canvasAvailableHeight();
        this.i = (int) (this.h * 8.0f);
        this.j = (int) (this.h * 8.0f);
        this.ac.setBackgroundResource(com.nexusteam.blacklogics.R.drawable.ve_pane_bg);

        // the chrome keeps its own bands free, so the frame never starts under the device
        // switcher or ends under the RUN bar / properties panel
        int bandTop = chromeBandTop();
        // extra empty gap under the frame (screenshot jaisa): ~56dp + the 8dp box margin
        int bandBottom = chromeBandBottom() + (int) (this.h * 56.0f);
        int bandTotal = bandTop + bandBottom;
        if (availH - (this.j * 2) - bandTotal <= 0) {
            bandTop = 0;
            bandBottom = 0;
            bandTotal = 0;
        }
        int boxW = Math.max(1, availW - (this.i * 2));
        int boxH = Math.max(1, availH - (this.j * 2) - bandTotal);

        // 1) FIT: the real device (k x l px, status bar + toolbar + design) fully inside the box.
        //    The design keeps the exact device height now: the old code cut 16px + the bands
        //    from the logical height, so the preview was never the true device size.
        float fit = Math.min(((float) boxW) / ((float) this.k), ((float) boxH) / ((float) this.l));

        // 1b) PREVIEW SIZE (Canvas > Preview size): "Readable" keeps the frame at least half size on
        //     a small phone and lets the user pan, instead of showing a 28% thumbnail nobody can read.
        float base = fit;
        CanvasSettings settings = this.canvasChrome == null ? null : this.canvasChrome.getSettings();
        if (settings != null && settings.fitMode == CanvasSettings.FIT_MODE_READABLE) {
            // "Readable" keeps the frame at least half size — but only when the user can PAN.
            // With pinch-to-zoom off (the default) a cropped frame can never be seen in full:
            // that is the "editor pura nahi aa raha" case on a tall (vertical) device.
            if (settings.touchZoom) {
                base = Math.max(fit, Math.min(1.0f, 0.5f));
                // never wider than the box — horizontal cropping has no way back
                float maxByWidth = boxW / (float) this.k;
                if (maxByWidth > 0f && base > maxByWidth) base = maxByWidth;
            }
        }

        // 2) USER ZOOM / PAN on top of fit (model lives in CanvasZoom, applied to the WHOLE frame)
        CanvasZoom zoom = this.f1388a.getCanvasZoom();
        float z = zoom == null ? 1.0f : zoom.getScale();
        float scale = base * z;
        // one size per fit: a 0.5 % step stops the frame flipping between two almost equal
        // scales when the box is measured again (that read as "design apne aap chhota-bada
        // ho raha hai"). 0.5 % is not visible, the jump between two values was.
        scale = Math.round(scale * 200.0f) / 200.0f;
        if (scale < 0.05f) scale = 0.05f;

        int h2 = frameStatusBarHeight();
        int g2 = frameToolbarHeight();
        boolean showStatus = this.o.getVisibility() == 0;
        boolean showToolbar = this.r.getVisibility() == 0;
        int paneH = this.l - (showStatus ? h2 : 0) - (showToolbar ? g2 : 0);
        if (paneH < 1) paneH = 1;

        float frameW = ((float) this.k) * scale;
        float frameH = ((float) this.l) * scale;

        // centre of the box; pan is clamped so at least 25% of the frame stays reachable
        float cx = this.i + boxW / 2.0f;
        float cy = this.j + bandTop + boxH / 2.0f;
        float tx = zoom == null ? 0.0f : zoom.getTx();
        float ty = zoom == null ? 0.0f : zoom.getTy();
        float maxX = (frameW + boxW) / 2.0f - Math.min(frameW, boxW) * 0.25f;
        float maxY = (frameH + boxH) / 2.0f - Math.min(frameH, boxH) * 0.25f;
        if (frameW <= boxW) { maxX = 0.0f; }
        if (frameH <= boxH) { maxY = 0.0f; }
        tx = Math.max(-maxX, Math.min(maxX, tx));
        ty = Math.max(-maxY, Math.min(maxY, ty));
        if (zoom != null) zoom.setPan(tx, ty);

        float left = cx - frameW / 2.0f + tx;
        float top = cy - frameH / 2.0f + ty;

        // device bezel / card behind the frame: same rect as the frame
        placeScaled(this.ac, this.k, this.l, scale, left, top);

        float y = top;
        if (showStatus) {
            placeScaled(this.o, this.k, h2, scale, left, y);
            y += h2 * scale;
        }
        if (showToolbar) {
            placeScaled(this.r, this.k, g2, scale, left, y);
            y += g2 * scale;
        }
        placeScaled(this.f1388a, this.k, paneH, scale, left, y);
        this.b = false;
        // the bar only needs to know whether the frame is away from fit (Fit chip on / off)
        if (this.canvasChrome != null) this.canvasChrome.onScaleChanged(scale, base);
        if (this.blueprintOverlay != null) this.blueprintOverlay.invalidate();
        if (this.gridOverlay != null) this.gridOverlay.invalidate();
        updateEmptyHint();
    }
    
    /**
     * Sizes {@code v} to w x h px, scales it by {@code scale} around its centre and puts its
     * VISIBLE top-left corner at (visLeft, visTop) — the one place all frame parts are placed.
     */
    private void placeScaled(View v, int w, int h, float scale, float visLeft, float visTop) {
        android.view.ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp == null || lp.width != w || lp.height != h) {
            v.setLayoutParams(new FrameLayout.LayoutParams(w, h));
        }
        v.setPivotX(w / 2.0f);
        v.setPivotY(h / 2.0f);
        v.setScaleX(scale);
        v.setScaleY(scale);
        v.setX(visLeft - (w - w * scale) / 2.0f);
        v.setY(visTop - (h - h * scale) / 2.0f);
    }


    public void b() {
        this.g = new int[256];
    }
    
    public void a(String str, ProjectFileBean projectFileBean) {
        this.c = str;
        this.T = projectFileBean;
        this.d = projectFileBean.getXmlName();
        if (projectFileBean.fileType == 2) {
            this.p.setText(projectFileBean.fileName.substring(1));
        } else {
            this.p.setText(projectFileBean.getXmlName());
        }
        e();
        if (projectFileBean.fileType == 0) {
            this.U = projectFileBean.hasActivityOption(1);
            this.V = projectFileBean.hasActivityOption(2);
            if (projectFileBean.hasActivityOption(8)) {
                d(ma.a(str).d(projectFileBean.getXmlName()));
            }
        } else {
            this.U = false;
            this.V = false;
        }
        this.b = true;
        refreshThemeColors();
    }
    
    public ProjectFileBean getProjectFile() {
        return this.T;
    }

    /**
     * Paints the Material 3 four-side border on every container inside the design surface so the
     * user can see each view group in the preview. Preview only — the saved XML is untouched.
     */
    public void applyPreviewBorders() {
        try {
            if (this.f1388a != null && this.f1388a.getRoot() != null) {
                com.nexusteam.internal.editor.view.PreviewBorders.applyAll(this.f1388a.getRoot());
            }
        } catch (Throwable ignore) {
        }
    }

    /**
     * Re-applies a changed ProjectFileBean (options / preset / name) WITHOUT rebuilding the editor:
     * toolbar + status bar visibility, title, colors and layout. Widgets are reloaded by the caller.
     */
    public void refreshProjectFile(ProjectFileBean projectFileBean) {
        if (projectFileBean == null) return;
        applyPreviewBorders();
        this.T = projectFileBean;
        this.d = projectFileBean.getXmlName();
        if (projectFileBean.fileType == 2) {
            this.p.setText(projectFileBean.fileName.substring(1));
        } else {
            this.p.setText(projectFileBean.getXmlName());
        }
        if (projectFileBean.fileType == 0) {
            this.U = projectFileBean.hasActivityOption(1);
            this.V = projectFileBean.hasActivityOption(2);
        } else {
            this.U = false;
            this.V = false;
        }
        refreshThemeColors();
        this.b = true;      // onLayout() -> a() applies visibility + positions
        requestLayout();
        invalidate();
    }

    /** Status bar / toolbar colors from ResourceManager (+ Material theme), same as the exported app. */
    public void refreshThemeColors() {
        if (this.c == null) return;
        try {
            java.util.Map<String, String> colors = EditorThemeColors.load(getContext(), this.c);
            applyThemeColors(colors);
            applyCanvasThemeColors(colors);
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    /**
     * Same project colours on the widgets INSIDE the canvas (Toolbar / AppBarLayout), so a colour
     * picked in My Project Settings shows up in the design preview too — not only in the exported
     * app. See {@link ThemeTint}.
     */
    private void applyCanvasThemeColors(java.util.Map<String, String> colors) {
        if (this.f1388a == null) return;
        int primary = EditorThemeColors.parse(
                colors == null ? null : colors.get("colorPrimary"), EditorThemeColors.DEFAULT_TOOLBAR);
        int onPrimary = EditorThemeColors.onColorFor(primary);
        try { this.f1388a.setThemeColors(primary, onPrimary); } catch (Throwable ignored) {}
    }

    /** colorPrimary -> toolbar, colorPrimaryDark -> status bar, colorOnPrimary -> toolbar title. */
    public void applyThemeColors(java.util.Map<String, String> colors) {
        if (colors == null || colors.isEmpty() || this.o == null || this.r == null) return;
        boolean hasPrimary = colors.get("colorPrimary") != null;
        int primary = EditorThemeColors.parse(colors.get("colorPrimary"), EditorThemeColors.DEFAULT_TOOLBAR);
        int dark;
        if (colors.get("colorPrimaryDark") != null) {
            dark = EditorThemeColors.parse(colors.get("colorPrimaryDark"), EditorThemeColors.DEFAULT_STATUS_BAR);
        } else if (hasPrimary) {
            dark = EditorThemeColors.darken(primary, 0.85f);
        } else {
            dark = EditorThemeColors.DEFAULT_STATUS_BAR;
        }
        int onPrimary = colors.get("colorOnPrimary") != null
                ? EditorThemeColors.parse(colors.get("colorOnPrimary"), EditorThemeColors.onColorFor(primary))
                : EditorThemeColors.onColorFor(primary);
        this.r.setBackgroundColor(primary);
        this.o.setBackgroundColor(dark);
        if (this.s != null) this.s.setTextColor(onPrimary);
        if (this.p != null) this.p.setTextColor(EditorThemeColors.onColorFor(dark));
        if (this.q != null) this.q.setColorFilter(EditorThemeColors.onColorFor(dark));
        if (this.veTime != null) this.veTime.setTextColor(EditorThemeColors.onColorFor(dark));
        if (this.veNavIcon != null) this.veNavIcon.setColorFilter(onPrimary);
        if (this.veMoreIcon != null) this.veMoreIcon.setColorFilter(onPrimary);
        // dark preview: the frame's status bar / toolbar strips are part of the preview too
        if (isNightPreview()) applyPreviewLookColours(true);
    }

    private boolean isNightPreview() {
        try {
            return this.canvasChrome != null && this.canvasChrome.getSettings().nightPreview;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * The fake status bar + app bar of the device frame. Night preview paints them with the dark
     * surface so the frame does not stay a bright strip above a dark design; switching back
     * restores the colours from My Project Settings.
     */
    private void applyPreviewLookColours(boolean night) {
        if (this.o == null || this.r == null) return;
        try {
            if (!night) {
                refreshThemeColors();
                return;
            }
            final int surface = 0xFF1C1B1F;
            final int onSurface = 0xFFE6E1E5;
            this.o.setBackgroundColor(surface);   // status bar strip
            this.r.setBackgroundColor(surface);   // app bar strip
            if (this.s != null) this.s.setTextColor(onSurface);
            if (this.p != null) this.p.setTextColor(onSurface);
            if (this.q != null) this.q.setColorFilter(onSurface);
            if (this.veTime != null) this.veTime.setTextColor(onSurface);
            if (this.veNavIcon != null) this.veNavIcon.setColorFilter(onSurface);
            if (this.veMoreIcon != null) this.veMoreIcon.setColorFilter(onSurface);
        } catch (Throwable ignored) {
        }
    }
    
    public void a(PaletteWidget.a aVar, String str) {
        View a2 = this.m.a(aVar, str);
        a2.setClickable(true);
        a2.setOnTouchListener(this);
    }
    
    public void c() {
        this.m.a();
        this.m.b();
    }
    
    public void a(PaletteWidget.b bVar, String str, String str2, String str3) {
        View a2 = this.m.a(bVar, str, str2, str3);
        a2.setClickable(true);
        a2.setOnTouchListener(this);
    }

    /** Layout item inside an extra palette category (AndroidX / Material / Third party). */
    public void a(PaletteWidget.Category category, PaletteWidget.a aVar, String str) {
        View a2 = this.m.a(category, aVar, str);
        a2.setClickable(true);
        a2.setOnTouchListener(this);
    }

    /** Widget item inside an extra palette category (AndroidX / Material / Third party). */
    public void a(PaletteWidget.Category category, PaletteWidget.b bVar, String str, String str2, String str3) {
        View a2 = this.m.a(category, bVar, str, str2, str3);
        a2.setClickable(true);
        a2.setOnTouchListener(this);
    }
    
    public boolean a(View view) {
        return view instanceof il;
    }
    
    public void k() {
        this.n.a();
    }
    
    private void a(String str, ArrayList<ViewBean> arrayList) {
        View a2 = this.n.a(str, arrayList);
        a2.setClickable(true);
        a2.setOnTouchListener(this);
    }
    
    public void setFavoriteData(ArrayList<WidgetCollectionBean> arrayList) {
        k();
        if (arrayList == null) arrayList = new ArrayList<WidgetCollectionBean>();
        Iterator<WidgetCollectionBean> it = arrayList.iterator();
        while (it.hasNext()) {
            WidgetCollectionBean next = it.next();
            a(next.name, next.widgets);
        }
    }
    
    public void setPaletteLayoutVisible(int i2) {
        this.m.setLayoutVisible(i2);
    }
    
    private String a(int i2) {
        String a2 = fe.a(i2);
        if (a2 == null || a2.length() == 0) {
            a2 = "view";
        }
        ArrayList<ViewBean> existing = null;
        try {
            if (this.c != null && this.d != null) {
                lw data = ma.a(this.c);
                if (data != null) existing = data.a(this.d);
            }
        } catch (Throwable ignore) {}
        if (existing == null) existing = new ArrayList<>();

        // Prefer type-based counter when type is in range
        int startNum;
        boolean useTypeCounter = (i2 >= 0 && i2 < this.g.length);
        if (useTypeCounter) {
            startNum = this.g[i2] + 1;
        } else {
            startNum = ++this.f;
        }

        String candidate = a2 + startNum;
        int safety = 0;
        while (safety++ < 5000) {
            boolean clash = false;
            for (ViewBean vb : existing) {
                if (vb != null && candidate.equals(vb.id)) {
                    clash = true;
                    break;
                }
            }
            if (!clash) {
                if (useTypeCounter) {
                    this.g[i2] = startNum;
                } else {
                    this.f = startNum;
                }
                return candidate;
            }
            startNum++;
            candidate = a2 + startNum;
        }
        // absolute fallback
        return a2 + System.currentTimeMillis();
    }
    
    public void onClick(View view) {
        int id = view.getId();
        if (id == com.nexusteam.blacklogics.R.id.btn_editproperties) {
            o();
        } else if (id == com.nexusteam.blacklogics.R.id.img_close) {
        }
    }
    
    public hq a(ArrayList<ViewBean> arrayList, boolean z2) {
        if (z2) {
            lv.a(this.c).a(this.T.getXmlName(), arrayList);
            if (this.R != null) {
                this.R.a();
            }
        }
        hq hqVar = null;
        Iterator<ViewBean> it = arrayList.iterator();
        while (it.hasNext()) {
            ViewBean next = it.next();
            if (arrayList.indexOf(next) == 0) {
                hqVar = a(next);
            } else {
                a(next);
            }
        }
        return hqVar;
    }
    
    public void b(ArrayList<ViewBean> arrayList, boolean z2) {
        if (z2) {
            lv.a(this.c).b(this.T.getXmlName(), arrayList);
            if (this.R != null) {
                this.R.a();
            }
        }
        int size = arrayList.size();
        while (true) {
            size--;
            if (size >= 0) {
                b(arrayList.get(size));
            } else {
                return;
            }
        }
    }
    
    public hq a(ViewBean viewBean, boolean z2) {
        if (z2) {
            lv.a(this.c).a(this.T.getXmlName(), viewBean);
            if (this.R != null) {
                this.R.a();
            }
        }
        return a(viewBean);
    }
    
    public hq b(ViewBean viewBean, boolean z2) {
        if (z2) {
            lv.a(this.c).b(this.T.getXmlName(), viewBean);
            if (this.R != null) {
                this.R.a();
            }
        }
        return this.f1388a.f(viewBean);
    }
    
    private boolean e(ViewBean viewBean) {
        if (this.T.fileType != 1) {
            return (this.T.fileType == 2 && (viewBean.type == 0 || viewBean.type == 12 || viewBean.type == 2 || viewBean.type == 4 || viewBean.type == 5 || viewBean.type == 3 || viewBean.type == 6 || viewBean.type == 11 || viewBean.type == 13 || viewBean.type == 14 || viewBean.type == 8)) ? false : true;
        }
        if (viewBean.type == 0 || viewBean.type == 4 || viewBean.type == 5 || viewBean.type == 3 || viewBean.type == 6 || viewBean.type == 11 || viewBean.type == 13 || viewBean.type == 14 || viewBean.type == 8) {
            return false;
        }
        return true;
    }
    
    public hq a(ViewBean viewBean) {
        View d2 = this.f1388a.d(viewBean);
        this.f1388a.a(d2);
        String a2 = fe.a(viewBean.type);
        if (viewBean.id.indexOf(a2) == 0 && viewBean.id.length() > a2.length()) {
            try {
                int intValue = Integer.valueOf(viewBean.id.substring(a2.length())).intValue();
                if (viewBean.type >= 0 && viewBean.type < this.g.length
                        && this.g[viewBean.type] < intValue) {
                    this.g[viewBean.type] = intValue;
                }
            } catch (NumberFormatException unused) {
            }
        }
        d2.setOnTouchListener(this);
        return (hq) d2;
    }
    
    /** Light refresh after a resource scan: widgets keep their place, selection and panel stay open. */
    public void refreshResourceLooks(java.util.List<ViewBean> beans) {
        try { this.f1388a.refreshResourceLooks(beans); } catch (Throwable ignored) {}
    }

    public void b(ViewBean viewBean) {
        this.f1388a.e(viewBean);



        
    }
    
    public hq c(ViewBean viewBean) {
        hq g2 = this.f1388a.g(viewBean);
        this.O.a();
        this.O.a(viewBean.id);
        return g2;
    }
    
    public void d() {
        this.f1388a.c();
        b();
        f();
    }
    
    public void a(ArrayList<ViewBean> arrayList) {
        if (arrayList != null && arrayList.size() > 0) {
            Iterator<ViewBean> it = arrayList.iterator();
            while (it.hasNext()) {
                a(it.next());
            }
        }
    }
    
    public void e() {
        this.f1388a.a();
    }
    
    public void d(ViewBean viewBean) {
        this.f1388a.a(viewBean).setOnTouchListener(this);
    }
    
    public void f() {
        if (this.K != null) {
            this.K.setSelection(false);
            DesignTimeSelection.apply((View) this.K, false);
            this.K = null;
        }
        updateSelectionChip();
        if (this.O != null) {
            this.O.a(false, "");
        }
    }
    
    public void a(hq hqVar, boolean z2) {
        if (this.K != null) {
            this.K.setSelection(false);
            DesignTimeSelection.apply((View) this.K, false);
        }
        this.K = hqVar;
        this.K.setSelection(true);
        DesignTimeSelection.apply((View) this.K, true);
        updateSelectionChip();
        if (this.O != null) {
            this.O.a(z2, this.K.getBean().id);
        }
    }
    
    public void l() {
        boolean z2;
        boolean z3;
        if (this.u != null) {
            if (a(this.u)) {
                if (this.u instanceof iq) {
                    iq iqVar = (iq) this.u;
                    Iterator<ViewBean> it = iqVar.getData().iterator();
                    while (true) {
                        if (it.hasNext()) {
                            if (it.next().type == 17) {
                                z2 = true;
                                break;
                            }
                        } else {
                            z2 = false;
                            break;
                        }
                    }
                    if (!z2 || this.Q.c()) {
                        Iterator<ViewBean> it2 = iqVar.getData().iterator();
                        while (true) {
                            if (it2.hasNext()) {
                                if (it2.next().type == 18) {
                                    z3 = true;
                                    break;
                                }
                            } else {
                                z3 = false;
                                break;
                            }
                        }
                        if (z3 && !this.Q.d()) {
                            ke.b(getContext(), (CharSequence) kq.a().a(getContext(), com.nexusteam.blacklogics.R.string.design_library_guide_setup_first), 0).show();
                            return;
                        }
                    } else {
                        ke.b(getContext(), (CharSequence) kq.a().a(getContext(), com.nexusteam.blacklogics.R.string.design_library_guide_setup_first), 0).show();
                        return;
                    }
                } else if ((this.u instanceof ik) && !this.Q.c()) {
                    ke.b(getContext(), (CharSequence) kq.a().a(getContext(), com.nexusteam.blacklogics.R.string.design_library_guide_setup_first), 0).show();
                    return;
                } else if ((this.u instanceof iv) && !this.Q.d()) {
                    ke.b(getContext(), (CharSequence) kq.a().a(getContext(), com.nexusteam.blacklogics.R.string.design_library_guide_setup_first), 0).show();
                    return;
                }
            }
            this.m.setScrollEnabled(false);
            this.n.setScrollEnabled(false);
            if (this.Q != null) {
                this.Q.a();
            }
            if (this.N) {
                this.t.vibrate(100);
            }
            this.w = true;
            chipDragging(true);

            // Grab offset = finger position relative to the dragged view's top-left (screen coords).
            // Critical for free-position parents (CardView / MaterialCard / Frame / Constraint etc.).
            // Without this, grabX/grabY stay 0 and placeOnDrop treats raw finger as top-left → wrong locate.
            int grabX = 0;
            int grabY = 0;
            if (this.u != null) {
                int[] loc = new int[2];
                this.u.getLocationOnScreen(loc);
                grabX = Math.round(this.x - loc[0]);
                grabY = Math.round(this.y - loc[1]);
                // Clamp so we never go wildly negative if location is stale
                if (grabX < 0) grabX = 0;
                if (grabY < 0) grabY = 0;
                int vw = this.u.getWidth();
                int vh = this.u.getHeight();
                if (vw > 0 && grabX > vw) grabX = vw / 2;
                if (vh > 0 && grabY > vh) grabY = vh / 2;
            }
            this.f1388a.setDragInfo(grabX, grabY, this.x, this.y);
            this.f1388a.setDraggedView(this.u);

            this.A.a(this.u);
            this.A.bringToFront();
            f();
            this.A.a(this.u, this.x, this.y, this.x, this.y);
            this.A.a(this.J);
            if (!a(this.u)) {
                this.u.setVisibility(8);
                a(true);
                this.f1388a.b(((hq) this.u).getBean());
            } else if (this.u instanceof iq) {
                a(true);
                this.f1388a.b((ViewBean) null);
            } else {
                a(false);
                this.f1388a.b((ViewBean) null);
            }
            if (a(this.x, this.y)) {
                this.A.setAllow(true);
                int i2 = this.L;
                int i3 = this.M;
                if (!a(this.u)) {
                    i2 = this.u.getWidth();
                    i3 = this.u.getHeight();
                } else {
                    if (this.u instanceof is) {
                        i2 = -1;
                    }
                    if (this.u instanceof it) {
                        i3 = -1;
                    }
                }
                this.f1388a.a((int) this.x, (int) this.y, i2, i3);
                return;
            }
            this.A.setAllow(false);
            this.f1388a.a(true);
        }
    }
    
    private boolean b(View view) {
        ViewParent parent = view.getParent();
        while (parent != null && parent != this) {
            if ((parent instanceof ii) || (parent instanceof hy)) {
                return true;
            }
            parent = parent.getParent();
        }
        return false;
    }
    
    
    // ---------------- 2-finger pinch zoom + pan on the canvas ----------------
    private boolean zoomGesture = false;

    /**
     * Second finger down on the canvas (and no widget drag running) = zoom gesture. The widget
     * under the first finger gets ACTION_CANCEL, so a pinch can never start a drag or a drop.
     */
    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        try {
            CanvasZoom zoom = touchZoomEnabled() && this.f1388a != null
                    ? this.f1388a.getCanvasZoom() : null;
            if (zoom != null && ev.getActionMasked() == MotionEvent.ACTION_POINTER_DOWN
                    && ev.getPointerCount() >= 2
                    && !(this.A != null && this.A.getAllow())
                    && pointerInsideCanvas(ev)) {
                this.zoomGesture = true;
                zoom.onTouch(ev);
                return true;
            }
        } catch (Throwable ignored) {
        }
        return super.onInterceptTouchEvent(ev);
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        if (this.zoomGesture) {
            CanvasZoom zoom = this.f1388a == null ? null : this.f1388a.getCanvasZoom();
            if (zoom != null) zoom.onTouch(ev);
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                this.zoomGesture = false;
            }
            return true;
        }
        return super.onTouchEvent(ev);
    }

    /** Two-finger zoom / pan is a user setting (Canvas popup) and off by default. */
    private boolean touchZoomEnabled() {
        return this.canvasChrome != null && this.canvasChrome.getSettings().touchZoom;
    }

    private boolean pointerInsideCanvas(MotionEvent ev) {
        if (this.I == null) return false;
        int[] loc = new int[2];
        this.I.getLocationOnScreen(loc);
        float x = ev.getRawX();
        float y = ev.getRawY();
        return x >= loc[0] && x <= loc[0] + this.I.getWidth()
                && y >= loc[1] && y <= loc[1] + this.I.getHeight();
    }

    /**
     * Mouse-wheel zoom for emulator / PC users: wheel up = zoom in, wheel down = zoom out.
     * Touch devices never send ACTION_SCROLL here, so nothing changes for them.
     */
    @Override
    public boolean onGenericMotionEvent(MotionEvent event) {
        if (event != null && event.getActionMasked() == MotionEvent.ACTION_SCROLL
                && (event.getSource() & android.view.InputDevice.SOURCE_CLASS_POINTER) != 0) {
            float vertical = event.getAxisValue(MotionEvent.AXIS_VSCROLL);
            if (vertical != 0.0f && this.f1388a != null && this.f1388a.getCanvasZoom() != null) {
                if (vertical > 0.0f) {
                    this.f1388a.getCanvasZoom().zoomIn();
                } else {
                    this.f1388a.getCanvasZoom().zoomOut();
                }
                return true;
            }
        }
        return super.onGenericMotionEvent(event);
    }

    /**
     * Keyboard shortcuts (emulator / Chromebook): Ctrl 0 = fit, and the chrome adds Ctrl B (blueprint),
     * Ctrl G (grid), Ctrl R (rotate), Ctrl K (canvas sheet), F5 (run). Zoom itself is the mouse wheel
     * here and a pinch on touch screens — there is no zoom button to press any more.
     */
    @Override
    public boolean dispatchKeyEvent(android.view.KeyEvent event) {
        if (handleCanvasKey(event)) return true;
        return super.dispatchKeyEvent(event);
    }

    /** Entry point used by the host activity so shortcuts work even when the canvas has no focus. */
    public boolean handleCanvasKey(android.view.KeyEvent event) {
        if (event == null || event.getAction() != android.view.KeyEvent.ACTION_DOWN) return false;
        boolean ctrl = (event.getMetaState() & android.view.KeyEvent.META_CTRL_ON) != 0
                || (event.getMetaState() & android.view.KeyEvent.META_META_ON) != 0;
        int key = event.getKeyCode();
        if (ctrl && (key == android.view.KeyEvent.KEYCODE_0 || key == android.view.KeyEvent.KEYCODE_NUMPAD_0)) {
            if (this.f1388a != null) this.f1388a.resetZoom();
            return true;
        }
        if (this.canvasChrome != null && this.canvasChrome.handleKeyEvent(event)) return true;
        return false;
    }

    public boolean onTouch(View view, MotionEvent motionEvent) {
        if (this.canvasChrome != null) this.canvasChrome.onCanvasTouch(motionEvent);
        int actionMasked = motionEvent.getActionMasked();
        if (motionEvent.getPointerId(motionEvent.getActionIndex()) > 0) {
            return true;
        }
        if (view == this.f1388a) {
            if (actionMasked == 0) {
                f();
                this.u = null;
            }
            return true;
        }
        if (actionMasked != 8) {
            switch (actionMasked) {
                case 0:
                this.w = false;
                chipDragging(false);
                this.x = motionEvent.getRawX();
                this.y = motionEvent.getRawY();
                this.scrollLastX = this.x;
                this.scrollLastY = this.y;
                this.u = view;
                if ((view instanceof hq) && ((hq) view).getFixed()) {
                    return true;
                }
                if (b(view) && this.Q != null) {
                    this.Q.a();
                }
                this.v.postDelayed(this.ad, (long) (ViewConfiguration.getLongPressTimeout() / 2));
                return true;
                case 1:
                if (!this.w) {
                    if (this.u instanceof hq) {
                        a((hq) this.u, true);
                    }
                    if (this.Q != null) {
                        this.Q.b();
                    }
                    this.A.setDummyVisibility(8);
                    this.u = null;
                    this.f1388a.d();
                    this.v.removeCallbacks(this.ad);
                    return true;
                }
                if (this.A.getAllow()) {
                    if (this.G && (this.u instanceof hq)) {
                        ArrayList<ViewBean> a2 = ma.a(this.c).a(this.d, ((hq) this.u).getBean());
                        for (int size = a2.size() - 1; size >= 0; size--) {
                            ma.a(this.c).a(this.T, a2.get(size));
                        }
                        b(a2, true);
                    } else if (!this.G || !(this.u instanceof iq)) {
                        this.f1388a.a(false);
                        if (this.u instanceof iq) {
                            iq iqVar = (iq) this.u;
                            ArrayList arrayList = new ArrayList();
                            kk kkVar = new kk();
                            boolean z2 = false;
                            for (int i2 = 0; i2 < iqVar.getData().size(); i2++) {
                                ViewBean viewBean = iqVar.getData().get(i2);
                                if (e(viewBean)) {
                                    arrayList.add(viewBean.clone());
                                    String str = viewBean.layout.backgroundResource;
                                    String str2 = viewBean.image.resName;
                                    if (!ma.c(this.c).h(str) && ek.f().a(str)) {
                                        ProjectResourceBean b2 = ek.f().b(str);
                                        try {
                                            kkVar.a(fe.w() + File.separator + "image" + File.separator + "data" + File.separator + b2.resFullName, fe.r() + File.separator + this.c + File.separator + b2.resFullName);
                                        } catch (Exception e2) {
                                            e2.printStackTrace();
                                        }
                                        ma.c(this.c).f373a.add(b2);
                                        z2 = true;
                                    }
                                    if (!ma.c(this.c).h(str2) && ek.f().a(str2)) {
                                        ProjectResourceBean b3 = ek.f().b(str2);
                                        try {
                                            kkVar.a(fe.w() + File.separator + "image" + File.separator + "data" + File.separator + b3.resFullName, fe.r() + File.separator + this.c + File.separator + b3.resFullName);
                                        } catch (Exception e3) {
                                            e3.printStackTrace();
                                        }
                                        ma.c(this.c).f373a.add(b3);
                                        z2 = true;
                                    }
                                }
                            }
                            if (z2) {
                                ke.a(getContext(), (CharSequence) kq.a().a(getContext(), com.nexusteam.blacklogics.R.string.view_widget_favorites_image_auto_added), 0).show();
                            }
                            if (arrayList.size() > 0) {
                                HashMap hashMap = new HashMap();
                                this.f1388a.a((ViewBean) arrayList.get(0), (int) motionEvent.getRawX(), (int) motionEvent.getRawY());
                                Iterator it = arrayList.iterator();
                                while (it.hasNext()) {
                                    ViewBean viewBean2 = (ViewBean) it.next();
                                    if (ma.a(this.c).n(this.T.getXmlName(), viewBean2.id)) {
                                        hashMap.put(viewBean2.id, a(viewBean2.type));
                                    } else {
                                        hashMap.put(viewBean2.id, viewBean2.id);
                                    }
                                    viewBean2.id = (String) hashMap.get(viewBean2.id);
                                    if (!(arrayList.indexOf(viewBean2) == 0 || viewBean2.parent == null || viewBean2.parent.length() <= 0)) {
                                        viewBean2.parent = (String) hashMap.get(viewBean2.parent);
                                    }
                                    ma.a(this.c).b(this.d, viewBean2);
                                }
                                a(a((ArrayList<ViewBean>) arrayList, true), true);
                            }
                        } else if (this.u instanceof il) {
                            ViewBean bean = ((il) this.u).getBean();
                            bean.id = a(bean.type);
                            this.f1388a.a(bean, (int) motionEvent.getRawX(), (int) motionEvent.getRawY());
                            ma.a(this.c).b(this.d, bean);
                            if (bean.type == 3 && this.T.fileType == 0) {
                                ma.a(this.c).a(this.T.getJavaName(), 1, bean.type, bean.id, "onClick");
                            }
                            a(a(bean, true), true);
                        } else if (this.u instanceof hq) {
                            ViewBean bean2 = ((hq) this.u).getBean();
                            this.f1388a.a(bean2, (int) motionEvent.getRawX(), (int) motionEvent.getRawY());
                            a(b(bean2, true), true);
                        }
                    } else {
                        b(((iq) this.u).getName());
                    }
                } else if (this.u instanceof hq) {
                    ViewBean bean2 = ((hq) this.u).getBean();
                    if (this.widgetActions != null
                            && Math.abs(this.x - motionEvent.getRawX()) < ((float) this.z)
                            && Math.abs(this.y - motionEvent.getRawY()) < ((float) this.z)) {
                        // held still and released: select quietly (no property panel) and offer the menu
                        a((hq) this.u, false);
                        final ViewBean menuBean = bean2;
                        this.v.post(new Runnable() {
                            public void run() {
                                if (ViewEditor.this.widgetActions != null) {
                                    ViewEditor.this.widgetActions.onWidgetMenuRequested(menuBean);
                                }
                            }
                        });
                    } else {
                        a((hq) this.u, true);
                    }
                }
                
                this.m.setScrollEnabled(true);
                this.n.setScrollEnabled(true);
                if (this.Q != null) {
                    this.Q.b();
                }
                a(false);
                this.A.setDummyVisibility(8);
                this.u = null;
                this.f1388a.d();
                this.v.removeCallbacks(this.ad);
                this.w = false;
                chipDragging(false);
                this.A.setAllow(false);
                return true;
                case 2:
                if (this.w) {
                    this.v.removeCallbacks(this.ad);
                    this.A.a(view, motionEvent.getRawX(), motionEvent.getRawY(), this.x, this.y);
                    if (b(motionEvent.getRawX(), motionEvent.getRawY())) {
                        this.A.setAllow(true);
                        b(true);
                        return true;
                    }
                    if (this.G) {
                        b(false);
                    }
                    if (a(motionEvent.getRawX(), motionEvent.getRawY())) {
                        this.A.setAllow(true);
                        int i3 = this.L;
                        int i4 = this.M;
                        if (!a(this.u)) {
                            i3 = this.u.getWidth();
                            i4 = this.u.getHeight();
                        } else {
                            if (this.u instanceof is) {
                                i3 = -1;
                            }
                            if (this.u instanceof it) {
                                i4 = -1;
                            }
                        }
                        this.f1388a.a((int) motionEvent.getRawX(), (int) motionEvent.getRawY(), i3, i4);
                    } else {
                        this.A.setAllow(false);
                        this.f1388a.a(true);
                    }
                    return true;
                } else if (Math.abs(this.x - motionEvent.getRawX()) < ((float) this.z) && Math.abs(this.y - motionEvent.getRawY()) < ((float) this.z)) {
                    return true;
                } else {
                    // finger moved past the slop before the long-press drag started = a swipe:
                    // scroll the nearest NestedScrollView / ScrollView / HorizontalScrollView
                    // under the finger (this canvas used to swallow every touch, nothing scrolled).
                    this.u = null;
                    this.v.removeCallbacks(this.ad);
                    try {
                        float rawX = motionEvent.getRawX();
                        float rawY = motionEvent.getRawY();
                        float dx = this.scrollLastX - rawX;
                        float dy = this.scrollLastY - rawY;
                        float sx = this.f1388a != null && this.f1388a.getScaleX() > 0f ? this.f1388a.getScaleX() : 1f;
                        float sy = this.f1388a != null && this.f1388a.getScaleY() > 0f ? this.f1388a.getScaleY() : 1f;
                        boolean vertical = Math.abs(dy) >= Math.abs(dx);
                        View sv = findScrollableAncestor(view, vertical, vertical ? dy : dx);
                        if (sv == null) {
                            // other axis may still work (e.g. horizontal swipe on a vertical-only list)
                            vertical = !vertical;
                            sv = findScrollableAncestor(view, vertical, vertical ? dy : dx);
                        }
                        if (sv != null) {
                            if (vertical) sv.scrollBy(0, Math.round(dy / sy));
                            else sv.scrollBy(Math.round(dx / sx), 0);
                        }
                        this.scrollLastX = rawX;
                        this.scrollLastY = rawY;
                    } catch (Throwable ignored) {
                    }
                    return true;
                }
                case 3:
                break;
                default:
                return true;
            }
        }
        this.m.setScrollEnabled(true);
        this.n.setScrollEnabled(true);
        if (this.Q != null) {
            this.Q.b();
        }
        a(false);
        this.A.setDummyVisibility(8);
        this.f1388a.d();
        this.v.removeCallbacks(this.ad);
        this.w = false;
        chipDragging(false);
        return true;
    }
    
    /** Nearest scroll container (self or ancestor) that can still scroll in the swipe direction. */
    private View findScrollableAncestor(View start, boolean vertical, float delta) {
        View v = start;
        int dir = delta > 0f ? 1 : -1;
        while (v != null && v != this) {
            boolean isScroll = vertical
                    ? (v instanceof androidx.core.widget.NestedScrollView || v instanceof android.widget.ScrollView)
                    : (v instanceof android.widget.HorizontalScrollView);
            if (isScroll) {
                boolean can = vertical ? v.canScrollVertically(dir) : v.canScrollHorizontally(dir);
                if (can) return v;
            }
            ViewParent parent = v.getParent();
            v = (parent instanceof View) ? (View) parent : null;
        }
        return null;
    }

    private boolean a(float f2, float f3) {
        int[] iArr = new int[2];
        this.f1388a.getLocationOnScreen(iArr);
        if (f2 <= ((float) iArr[0]) || f2 >= ((float) iArr[0]) + (((float) this.f1388a.getWidth()) * this.f1388a.getScaleX()) || f3 <= ((float) iArr[1]) || f3 >= ((float) iArr[1]) + (((float) this.f1388a.getHeight()) * this.f1388a.getScaleY())) {
            return false;
        }
        return true;
    }
    
    private void b(final String str) {
        final kd kdVar = new kd((Activity) getContext());
        kdVar.a(kq.a().a(getContext(), com.nexusteam.blacklogics.R.string.view_widget_favorites_delete_title));
        kdVar.a(com.nexusteam.blacklogics.R.drawable.high_priority_96_red);
        kdVar.b(kq.a().a(getContext(), com.nexusteam.blacklogics.R.string.view_widget_favorites_delete_message));
        kdVar.a(kq.a().a(getContext(), com.nexusteam.blacklogics.R.string.common_word_delete), new View.OnClickListener() {
            public void onClick(View view) {
                en.f().a(str, true);
                ViewEditor.this.setFavoriteData(en.f().g());
                kdVar.dismiss();
            }
        });
        kdVar.b(kq.a().a(getContext(), com.nexusteam.blacklogics.R.string.common_word_cancel), new View.OnClickListener() {
            public void onClick(View view) {
                kdVar.dismiss();
            }
        });
        kdVar.show();
    }
    
    private void m() {
        this.C = ObjectAnimator.ofFloat(this.B, "TranslationY", new float[]{0.0f});
        this.C.setDuration(500);
        this.C.setInterpolator(new DecelerateInterpolator());
        this.D = ObjectAnimator.ofFloat(this.B, "TranslationY", new float[]{(float) this.B.getHeight()});
        this.D.setDuration(300);
        this.D.setInterpolator(new DecelerateInterpolator());
        this.E = true;
    }
    
    private void n() {
        if (this.C.isRunning()) {
            this.C.cancel();
        }
        if (this.D.isRunning()) {
            this.D.cancel();
        }
    }
    
    private void a(boolean z2) {
        this.B.bringToFront();
        if (!this.E) {
            m();
        }
        if (this.F != z2) {
            this.F = z2;
            n();
            if (z2) {
                this.C.start();
            } else {
                this.D.start();
            }
        }
    }
    
    private boolean b(float f2, float f3) {
        int[] iArr = new int[2];
        this.B.getLocationOnScreen(iArr);
        if (f2 <= ((float) iArr[0]) || f2 >= ((float) (iArr[0] + this.B.getWidth())) || f3 <= ((float) iArr[1]) || f3 >= ((float) (iArr[1] + this.B.getHeight()))) {
            return false;
        }
        return true;
    }
    
    private void b(boolean z2) {
        if (this.G != z2) {
            this.G = z2;
            if (this.G) {
                this.B.setImageResource(com.nexusteam.blacklogics.R.drawable.ve_delete_active);
            } else {
                this.B.setImageResource(com.nexusteam.blacklogics.R.drawable.ve_delete_idle);
            }
        }
    }
    
    // ---------------------------------------------------------------- v8: widget actions

    /** Long-press menu and Wrap chip are answered by {@code actions} (null = old behaviour). */
    public void setWidgetActions(WidgetActions actions) {
        this.widgetActions = actions;
        if (this.selectionChip != null) {
            this.selectionChip.setActions(actions);
            updateSelectionChip();
        }
    }

    /** The selected widget's view, or null. */
    public View getSelectedView() {
        return this.K instanceof View ? (View) this.K : null;
    }

    /** The selected widget's bean, or null. */
    public ViewBean getSelectedBean() {
        return this.K == null ? null : this.K.getBean();
    }

    private void updateSelectionChip() {
        if (this.selectionChip == null) return;
        if (this.K instanceof View && this.K.getBean() != null) {
            this.selectionChip.setSelection((View) this.K, this.K.getBean());
        } else {
            this.selectionChip.setSelection(null, null);
        }
    }

    private void chipDragging(boolean dragging) {
        if (this.selectionChip != null) this.selectionChip.setDragging(dragging);
    }

    /**
     * Deletes the widget and everything inside it, exactly like dropping it on the trash: events and
     * blocks of the removed widgets are cleaned up and ONE undoable "remove" history entry is added.
     */
    public void deleteWidget(ViewBean bean) {
        if (bean == null || this.T == null || this.c == null) return;
        ArrayList<ViewBean> removed = ma.a(this.c).a(this.d, bean);
        for (int size = removed.size() - 1; size >= 0; size--) {
            ma.a(this.c).a(this.T, removed.get(size));
        }
        b(removed, true);
        f();
    }

    public void setOnPropertyClickListener(gg ggVar) {
        this.P = ggVar;
    }
    
    public void setOnWidgetSelectedListener(hp hpVar) {
        this.O = hpVar;
    }
    
    public void setOnDraggingListener(hm hmVar) {
        this.Q = hmVar;
    }
    
    public void setOnHistoryChangeListener(hn hnVar) {
        this.R = hnVar;
    }
    
    private void o() {
        if (this.P != null) {
            this.P.a(this.d, this.K.getBean());
        }
    }
    
    public void onLayout(boolean z2, int i2, int i3, int i4, int i5) {
        super.onLayout(z2, i2, i3, i4, i5);
        if (this.b) {
            a();
            return;
        }
        updatePaletteForWindow();
        // the chrome only knows its band heights after its first measure, so refit once
        if (this.canvasChrome != null) {
            int bands = chromeBandTop() + chromeBandBottom();
            if (bands != this.lastChromeBands) {
                this.lastChromeBands = bands;
                this.b = true;
                requestLayout();
            }
        }
    }

    private int chromeBandTop() {
        return this.canvasChrome == null ? 0 : this.canvasChrome.getTopBandHeight();
    }

    /**
     * v7: the properties panel does NOT shrink the design any more.
     *
     * <p>Pehle panel khulte hi {@code getBottomReserved()} fit me jud jaata tha, isliye widget select
     * karte hi poora frame chhota ho jaata tha (aur har tap par layout hilti thi). Ab frame apni
     * jagah par rehta hai aur panel uske upar slide hota hai — design ka size constant.</p>
     */
    private int chromeBandBottom() {
        if (this.canvasChrome == null) return 0;
        return this.canvasChrome.getBottomBandHeight();
    }
    
    public void g() {
        this.f1388a.setResourceManager(ma.c(this.c));
    }

    /**
     * Redo – same logic as original GraphicEditorFragment.j()
     */
    public void redo() {
        if (this.T == null || this.c == null) return;
        try {
            HistoryViewBean history = lv.a(this.c).f(this.T.getXmlName());
            if (history == null) {
                if (this.R != null) this.R.a();
                return;
            }
            int actionType = history.getActionType();
            if (actionType == 0) {
                Iterator<ViewBean> it = history.getAddedData().iterator();
                while (it.hasNext()) {
                    ma.a(this.c).b(this.T.getXmlName(), it.next());
                }
                a(a(history.getAddedData(), false), false);
            } else if (actionType == 1) {
                ViewBean prev = history.getPrevUpdateData();
                ViewBean curr = history.getCurrentUpdateData();
                if (!prev.id.equals(curr.id)) {
                    curr.preId = prev.id;
                }
                if ("_fab".equals(curr.id)) {
                    ma.a(this.c).d(this.T.getXmlName()).copy(curr);
                } else {
                    ma.a(this.c).e(this.T.getXmlName(), prev.id).copy(curr);
                }
                a(c(curr), false);
            } else if (actionType == 2) {
                Iterator<ViewBean> it2 = history.getRemovedData().iterator();
                while (it2.hasNext()) {
                    ma.a(this.c).a(this.T, it2.next());
                }
                b(history.getRemovedData(), false);
                f();
            } else if (actionType == 3) {
                ViewBean moved = history.getMovedData();
                ViewBean bean = ma.a(this.c).e(this.T.getXmlName(), moved.id);
                bean.copy(moved);
                a(b(bean, false), false);
            }
            if (this.R != null) this.R.a();
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    /**
     * Undo – same logic as original GraphicEditorFragment.k()
     */
    public void undo() {
        if (this.T == null || this.c == null) return;
        try {
            HistoryViewBean history = lv.a(this.c).d(this.T.getXmlName());
            if (history == null) {
                if (this.R != null) this.R.a();
                return;
            }
            int actionType = history.getActionType();
            if (actionType == 0) {
                Iterator<ViewBean> it = history.getAddedData().iterator();
                while (it.hasNext()) {
                    ma.a(this.c).a(this.T, it.next());
                }
                b(history.getAddedData(), false);
                f();
            } else if (actionType == 1) {
                ViewBean prev = history.getPrevUpdateData();
                ViewBean curr = history.getCurrentUpdateData();
                if (!prev.id.equals(curr.id)) {
                    prev.preId = curr.id;
                }
                if ("_fab".equals(curr.id)) {
                    ma.a(this.c).d(this.T.getXmlName()).copy(prev);
                } else {
                    ma.a(this.c).e(this.T.getXmlName(), curr.id).copy(prev);
                }
                a(c(prev), false);
            } else if (actionType == 2) {
                Iterator<ViewBean> it2 = history.getRemovedData().iterator();
                while (it2.hasNext()) {
                    ma.a(this.c).b(this.T.getXmlName(), it2.next());
                }
                a(a(history.getRemovedData(), false), false);
            } else if (actionType == 3) {
                ViewBean moved = history.getMovedData();
                ViewBean bean = ma.a(this.c).e(this.T.getXmlName(), moved.id);
                bean.preIndex = moved.index;
                bean.index = moved.preIndex;
                bean.parent = moved.preParent;
                bean.preParent = moved.parent;
                a(b(bean, false), false);
            }
            if (this.R != null) this.R.a();
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    public boolean canUndo() {
        if (this.T == null || this.c == null) return false;
        try {
            return lv.a(this.c).c(this.T.getXmlName());
        } catch (Throwable t) {
            return false;
        }
    }

    public boolean canRedo() {
        if (this.T == null || this.c == null) return false;
        try {
            return lv.a(this.c).e(this.T.getXmlName());
        } catch (Throwable t) {
            return false;
        }
    }
    
    class b extends LinearLayout implements View.OnClickListener {
        
        PaletteGroupType f1395a;
        View b;
        ImageView c;
        
        public void onClick(View view) {
            // a() installs this listener too; keep the switch here as well so the group always
            // changes even if the outer listener is replaced.
            ViewEditor.this.a(this.f1395a);
        }
        
        public b(Context context) {
            super(context);
            a(context);
        }
        
        private void a(Context context) {
            kp.a(context, this, com.nexusteam.blacklogics.R.layout.palette_group_item);
            this.b = findViewById(com.nexusteam.blacklogics.R.id.group_item);
            this.c = (ImageView) findViewById(com.nexusteam.blacklogics.R.id.img_group);
            // The inflated row sits on top of this LinearLayout and used to eat the tap,
            // so the group never switched. Put the same listener on every layer.
            setClickable(true);
            setFocusable(true);
            if (this.b != null) this.b.setOnClickListener(this);
            if (this.c != null) this.c.setOnClickListener(this);
        }
        
        public void a(PaletteGroupType aVar) {
            this.f1395a = aVar;
            if (aVar == PaletteGroupType.ePaletteGroup_basic) {
                this.c.setImageResource(com.nexusteam.blacklogics.R.drawable.selector_palette_tab_ic_sketchware);
            } else {
                this.c.setImageResource(com.nexusteam.blacklogics.R.drawable.selector_palette_tab_ic_bookmark);
            }
            setOnClickListener(this);
        }
    }
}
