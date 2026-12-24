package com.nexusteam.sdk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ComponentEventCodeGenerator
 * ===========================
 * Generates the Java {@code @Override} method bodies (and the listener
 * registration snippet) for EVERY component event that {@code ex} offers in the
 * Add-Event picker.
 *
 * <p>Division of labour (measured against the shipped hg/hf/hd):</p>
 * <ul>
 *   <li>{@code hg.b(event, logic)} already generates 127 of the 147 events that
 *       {@code ex.a(hc)} offers, with its own parameter names. Because hg asks
 *       {@link #supports(String)} FIRST, this class must decline those — see
 *       {@link #isHandledByHg(String)}. Otherwise it would silently replace
 *       hg's templates and rename hg's variables in already saved logic.</li>
 *   <li>{@code hd} inlines 4 result-based events (Camera, FilePicker) into the
 *       {@code _handleActivityResult()} switch — see
 *       {@link #isActivityResultEvent(String)}.</li>
 *   <li>What is left — 15 component events (Timer, Dialog/ProgressDialog,
 *       MediaPlayer buffering/error/seek, TTS, DatePickerDialog, Notification,
 *       Google login) — is what this class generates.</li>
 * </ul>
 *
 * <p>Usage from {@code hg.b(eventName, logic)}:</p>
 * <pre>
 *   String code = ComponentEventCodeGenerator.generate(eventName, logic);
 *   if (code.length() == 0) { ...existing hg switch... }
 * </pre>
 *
 * <p>Two levels of API:</p>
 * <ul>
 *   <li>{@link #generate(String, String)} + {@link #attachListener(String, String, String)}
 *       — one event at a time (same contract as before, drop-in).</li>
 *   <li>{@link #attachListenerFamily(String, String, Map)} — ONE anonymous class
 *       carrying every configured event of a listener family. Use this when the
 *       user has added more than one event to the same widget (TextWatcher,
 *       SeekBar, ViewPager, DrawerLayout, SensorEventListener, ...), otherwise
 *       the second {@code setXxxListener()} call replaces the first.</li>
 * </ul>
 *
 * <p>{@link #needsVerification()} returns the events whose listener interface
 * lives in a library/wrapper class that is not part of the Android SDK — check
 * those signatures against the version pinned in the project before shipping.</p>
 */
public final class ComponentEventCodeGenerator {

    private static final String NL = "\r\n";

    /** Register wraps the whole family methods block (one shared interface). */
    public static final int MODE_MULTI = 0;
    /** Register declares its own signature(s) and only the body is substituted. */
    public static final int MODE_BODY = 1;
    /** Register wraps this single event's method (each event has its own setter). */
    public static final int MODE_SINGLE = 2;
    /** Register wraps the generated fragment as-is (no method signature in it). */
    public static final int MODE_FRAGMENT = 3;

    // =====================================================================
    // Model
    // =====================================================================

    /** One generated method of a listener family. */
    public static final class MethodSpec {
        public final String event;
        public final String family;
        /** Complete {@code @Override} method; {@code %s} is the user logic. */
        public final String signature;
        /** Body used when this method must exist but the user configured nothing. */
        public final String stub;
        /** Per-event registration, overrides the family one when not null. */
        public final String register;

        MethodSpec(String event, String family, String signature, String stub, String register) {
            this.event = event;
            this.family = family;
            this.signature = signature;
            this.stub = stub;
            this.register = register;
        }
    }

    /** A listener interface (or a set of setters sharing one anonymous class). */
    public static final class FamilySpec {
        public final String key;
        public final String imports;
        public final String register;
        public final List<MethodSpec> methods = new ArrayList<MethodSpec>();
        public boolean verify;
        /** One of {@link #MODE_MULTI}, {@link #MODE_BODY}, {@link #MODE_SINGLE}. */
        public int mode = MODE_MULTI;
        /**
         * {@code true} when {@link #register} declares the method signature(s)
         * itself and only {@code %2$s} (the body) has to be substituted.
         * {@code false} when {@code %2$s} is the whole methods block.
         */
        public boolean bodyLevel;

        FamilySpec(String key, String imports, String register) {
            this.key = key;
            this.imports = imports;
            this.register = register;
        }
    }

    // =====================================================================
    // What hg already generates (measured, not guessed)
    // =====================================================================

    /**
     * Events that {@code com.nexusteam.internal.hg#b(String, String)} already
     * turns into a method with its own parameter names ({@code _param1},
     * {@code _progressValue}, ...). Verified by running that method for every
     * event in {@code ex}.
     *
     * <p>hg.b() asks {@link #supports(String)} FIRST and uses our output when it
     * is non-empty, so claiming these events here would silently replace hg's
     * proven templates (and rename its variables, breaking saved logic). We
     * therefore decline them and let hg do its job.</p>
     */
    private static final String[] HG_NATIVE_ARRAY = {
            "onAccuracyChanged", "onAdClicked", "onAdClosed", "onAdFailedToLoad",
            "onAdImpression", "onAdLoaded", "onAdOpened", "onAnimationCancel",
            "onAnimationEnd", "onAnimationRepeat", "onAnimationStart", "onBackground",
            "onBindCustomView", "onButtonChecked", "onCancelled", "onCheckedChange",
            "onChildAdded", "onChildChanged", "onChildClick", "onChildMoved",
            "onChildRemoved", "onChipChecked", "onChronometerTick", "onClick",
            "onCloseIconClick", "onCodeAutoRetrievalTimeout", "onCodeSent", "onCompletion",
            "onConnected", "onConnectionError", "onConnectionStopped", "onCreateUserComplete",
            "onDataReceived", "onDataSent", "onDateChange", "onDeleteSuccess",
            "onDownloadProgress", "onDownloadSuccess", "onDrawerClosed", "onDrawerOpened",
            "onDrawerSlide", "onEditorAction", "onEndIconClick", "onErrorResponse",
            "onFailure", "onFocusChange", "onGroupClick", "onGroupCollapse",
            "onGroupExpand", "onIsPlayingChanged", "onItemClicked", "onItemLongClicked",
            "onItemSelected", "onLocationChanged", "onLongClick", "onMapReady",
            "onMarkerClicked", "onMenuItemClick", "onMessageReceived", "onMessageSent",
            "onNavigationClick", "onNavigationItemSelected", "onNewToken", "onNothingSelected",
            "onOTPComplete", "onOffsetChanged", "onPageFinished", "onPageScrollStateChanged",
            "onPageScrolled", "onPageSelected", "onPageStarted", "onPatternCleared",
            "onPatternDetected", "onPatternStart", "onPlaybackQualityChange", "onPlayerStateChanged",
            "onPostExecute", "onPreExecute", "onPrepared", "onProgressChanged",
            "onProgressUpdate", "onQueryTextChange", "onQueryTextSubmit", "onRadioCheckedChanged",
            "onRangeSliderValueChange", "onRatingChanged", "onReady", "onReceivedError",
            "onReceivedTitle", "onRefresh", "onResetPasswordEmailSent", "onResponse",
            "onRewarded", "onRewardedVideoAdClosed", "onRewardedVideoAdCompleted", "onRewardedVideoAdFailedToLoad",
            "onRewardedVideoAdLoaded", "onRewardedVideoAdOpened", "onRewardedVideoAdStarted", "onScrollChange",
            "onScrollStateChanged", "onScrolled", "onSearchClose", "onSendError",
            "onSensorChanged", "onSignInUserComplete", "onSoundLoaded", "onSpeechError",
            "onSpeechResult", "onStartTrackingTouch", "onStateChange", "onStopTrackingTouch",
            "onTabReselected", "onTabSelected", "onTabUnselected", "onTextChanged",
            "onTimeChanged", "onTimeSet", "onTouch", "onUploadProgress",
            "onUploadSuccess", "onValueChange", "onVerificationCompleted", "onVerificationFailed",
            "onVideoError", "onWebProgressChanged", "onYouTubeError",
    };

    /**
     * Result-based events. {@code hd.b#a(int, id, ok, cancel)} inlines the user
     * logic into the {@code _handleActivityResult()} switch
     * ({@code case REQ_CD_<ID>:}) through
     * {@code hg.a(requestCode, id, successBody, cancelBody)} — there is no
     * method for them. The body sees {@code _filePath}:
     * Camera (request code 15) = {@code String _filePath = _file_<id>.getAbsolutePath();}
     * FilePicker (request code 16) = {@code ArrayList<String> _filePath} from the
     * ClipData / data Uri. Never emit a method for these.
     */
    private static final Set<String> ACTIVITY_RESULT_EVENTS = new LinkedHashSet<String>();

    private static final Set<String> HG_NATIVE = new LinkedHashSet<String>();

    static {
        for (int i = 0; i < HG_NATIVE_ARRAY.length; i++) {
            HG_NATIVE.add(HG_NATIVE_ARRAY[i]);
        }
        ACTIVITY_RESULT_EVENTS.add("onPictureTaken");
        ACTIVITY_RESULT_EVENTS.add("onPictureTakenCancel");
        ACTIVITY_RESULT_EVENTS.add("onFilesPicked");
        ACTIVITY_RESULT_EVENTS.add("onFilesPickedCancel");
    }

    private static final Map<String, FamilySpec> FAMILIES = new LinkedHashMap<String, FamilySpec>();
    private static final Map<String, MethodSpec> EVENTS = new LinkedHashMap<String, MethodSpec>();
    private static final Map<String, String> ALIASES = new LinkedHashMap<String, String>();
    private static final Set<String> NEEDS_VERIFY = new LinkedHashSet<String>();

    // =====================================================================
    // Registry builders
    // =====================================================================

    private static FamilySpec family(String key, String imports, String register) {
        FamilySpec f = new FamilySpec(key, imports, register);
        FAMILIES.put(key, f);
        return f;
    }

    private static FamilySpec familyV(String key, String imports, String register) {
        FamilySpec f = family(key, imports, register);
        f.verify = true;
        return f;
    }

    /** Marks a family whose register template writes the method signature itself. */
    private static FamilySpec bodyLevel(FamilySpec f) {
        f.bodyLevel = true;
        f.mode = MODE_BODY;
        return f;
    }

    /** Marks a family where every event has its own setter / listener interface. */
    private static FamilySpec single(FamilySpec f) {
        f.mode = MODE_SINGLE;
        return f;
    }

    /** Marks a family whose generated code is a fragment, not a method. */
    private static FamilySpec fragment(FamilySpec f) {
        f.mode = MODE_FRAGMENT;
        return f;
    }

    private static void event(FamilySpec f, String name, String signature, String stub) {
        event(f, name, signature, stub, null);
    }

    private static void event(FamilySpec f, String name, String signature, String stub, String register) {
        MethodSpec s = new MethodSpec(name, f.key, signature, stub, register);
        f.methods.add(s);
        EVENTS.put(name, s);
        if (f.verify) {
            NEEDS_VERIFY.add(name);
        }
    }

    /** Builds a method whose user logic comes last (void callbacks). */
    private static String method(String declaration) {
        return method(declaration, "");
    }

    /** Builds a method whose user logic comes first, followed by {@code post}. */
    private static String method(String declaration, String post) {
        StringBuilder sb = new StringBuilder();
        sb.append("@Override").append(NL);
        sb.append(declaration).append(" {").append(NL);
        sb.append("%s");
        if (post != null && post.length() > 0) {
            sb.append(NL).append(post);
        }
        sb.append(NL).append("}");
        return sb.toString();
    }

    /** Builds a method whose unpacking lines come BEFORE the user logic. */
    private static String methodPre(String declaration, String pre) {
        StringBuilder sb = new StringBuilder();
        sb.append("@Override").append(NL);
        sb.append(declaration).append(" {").append(NL);
        if (pre != null && pre.length() > 0) {
            sb.append(pre).append(NL);
        }
        sb.append("%s").append(NL).append("}");
        return sb.toString();
    }

    private static void alias(String from, String to) {
        ALIASES.put(from, to);
    }

    // =====================================================================
    // The table — one block per component family, in the same order as ex.java
    // =====================================================================

    static {
        // ---------------- View: click / long click / touch / focus --------
        FamilySpec click = family("view_click",
                "import android.view.View;",
                "%1$s.setOnClickListener(new View.OnClickListener() {" + NL + "%2$s" + NL + "});");
        event(click, "onClick", method("public void onClick(View _v)"), "");

        FamilySpec longClick = family("view_long_click",
                "import android.view.View;",
                "%1$s.setOnLongClickListener(new View.OnLongClickListener() {" + NL + "%2$s" + NL + "});");
        event(longClick, "onLongClick", method("public boolean onLongClick(View _v)", "return false;"), "return false;");

        FamilySpec touch = family("view_touch",
                "import android.view.MotionEvent;" + NL + "import android.view.View;",
                "%1$s.setOnTouchListener(new View.OnTouchListener() {" + NL + "%2$s" + NL + "});");
        event(touch, "onTouch", method("public boolean onTouch(View _v, MotionEvent _event)", "return false;"), "return false;");

        FamilySpec focus = family("view_focus",
                "import android.view.View;",
                "%1$s.setOnFocusChangeListener(new View.OnFocusChangeListener() {" + NL + "%2$s" + NL + "});");
        event(focus, "onFocusChange", method("public void onFocusChange(View _v, boolean _hasFocus)"), "");

        // ---------------- EditText ---------------------------------------
        FamilySpec textWatcher = family("text_watcher",
                "import android.text.Editable;" + NL + "import android.text.TextWatcher;",
                "%1$s.addTextChangedListener(new TextWatcher() {" + NL + "%2$s" + NL + "});");
        event(textWatcher, "beforeTextChanged",
                method("public void beforeTextChanged(CharSequence _s, int _start, int _count, int _after)"), "");
        event(textWatcher, "onTextChanged",
                method("public void onTextChanged(CharSequence _s, int _start, int _before, int _count)"), "");
        event(textWatcher, "afterTextChanged", method("public void afterTextChanged(Editable _s)"), "");

        FamilySpec editorAction = family("editor_action",
                "import android.view.KeyEvent;" + NL + "import android.widget.TextView;",
                "%1$s.setOnEditorActionListener(new TextView.OnEditorActionListener() {" + NL + "%2$s" + NL + "});");
        event(editorAction, "onEditorAction",
                method("public boolean onEditorAction(TextView _v, int _actionId, KeyEvent _event)", "return false;"),
                "return false;");

        // ---------------- Checkable --------------------------------------
        FamilySpec compound = family("compound_checked",
                "import android.widget.CompoundButton;",
                "%1$s.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {" + NL + "%2$s" + NL + "});");
        event(compound, "onCheckedChange",
                method("public void onCheckedChanged(CompoundButton _button, boolean _isChecked)"), "");

        FamilySpec radioGroup = family("radio_group_checked",
                "import android.widget.RadioGroup;",
                "%1$s.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {" + NL + "%2$s" + NL + "});");
        event(radioGroup, "onRadioCheckedChanged",
                method("public void onCheckedChanged(RadioGroup _group, int _checkedId)"), "");

        // ---------------- SeekBar / Slider / Rating ----------------------
        FamilySpec seekBar = family("seek_bar",
                "import android.widget.SeekBar;",
                "%1$s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {" + NL + "%2$s" + NL + "});");
        event(seekBar, "onProgressChanged",
                method("public void onProgressChanged(SeekBar _seekBar, int _progress, boolean _fromUser)"), "");
        event(seekBar, "onStartTrackingTouch",
                method("public void onStartTrackingTouch(SeekBar _seekBar)"), "");
        event(seekBar, "onStopTrackingTouch",
                method("public void onStopTrackingTouch(SeekBar _seekBar)"), "");

        FamilySpec rating = family("rating_bar",
                "import android.widget.RatingBar;",
                "%1$s.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {" + NL + "%2$s" + NL + "});");
        event(rating, "onRatingChanged",
                method("public void onRatingChanged(RatingBar _ratingBar, float _rating, boolean _fromUser)"), "");

        FamilySpec rangeSlider = family("range_slider",
                "import com.google.android.material.slider.RangeSlider;",
                "%1$s.addOnChangeListener(new RangeSlider.OnChangeListener() {" + NL + "%2$s" + NL + "});");
        event(rangeSlider, "onRangeSliderValueChange",
                method("public void onValueChange(RangeSlider _slider, float _value, boolean _fromUser)"), "");

        FamilySpec numberPicker = family("number_picker",
                "import android.widget.NumberPicker;",
                "%1$s.setOnValueChangedListener(new NumberPicker.OnValueChangeListener() {" + NL + "%2$s" + NL + "});");
        event(numberPicker, "onValueChange",
                method("public void onValueChange(NumberPicker _picker, int _oldValue, int _newValue)"), "");

        // ---------------- AdapterView ------------------------------------
        String adapterImports = "import android.view.View;" + NL + "import android.widget.AdapterView;";

        FamilySpec itemSelected = family("item_selected", adapterImports,
                "%1$s.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {" + NL + "%2$s" + NL + "});");
        event(itemSelected, "onItemSelected",
                method("public void onItemSelected(AdapterView<?> _parent, View _v, int _position, long _id)"), "");
        event(itemSelected, "onNothingSelected",
                method("public void onNothingSelected(AdapterView<?> _parent)"), "");

        FamilySpec itemClick = family("item_click", adapterImports,
                "%1$s.setOnItemClickListener(new AdapterView.OnItemClickListener() {" + NL + "%2$s" + NL + "});");
        event(itemClick, "onItemClicked",
                method("public void onItemClick(AdapterView<?> _parent, View _v, int _position, long _id)"), "");

        FamilySpec itemLongClick = family("item_long_click", adapterImports,
                "%1$s.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {" + NL + "%2$s" + NL + "});");
        event(itemLongClick, "onItemLongClicked",
                method("public boolean onItemLongClick(AdapterView<?> _parent, View _v, int _position, long _id)",
                        "return false;"), "return false;");

        // ---------------- ExpandableListView -----------------------------
        String expImports = "import android.view.View;" + NL + "import android.widget.ExpandableListView;";

        FamilySpec groupClick = family("group_click", expImports,
                "%1$s.setOnGroupClickListener(new ExpandableListView.OnGroupClickListener() {" + NL + "%2$s" + NL + "});");
        event(groupClick, "onGroupClick",
                method("public boolean onGroupClick(ExpandableListView _parent, View _v, int _groupPosition, long _id)",
                        "return false;"), "return false;");

        FamilySpec childClick = family("child_click", expImports,
                "%1$s.setOnChildClickListener(new ExpandableListView.OnChildClickListener() {" + NL + "%2$s" + NL + "});");
        event(childClick, "onChildClick",
                method("public boolean onChildClick(ExpandableListView _parent, View _v, int _groupPosition, int _childPosition, long _id)",
                        "return false;"), "return false;");

        FamilySpec groupExpand = family("group_expand", expImports,
                "%1$s.setOnGroupExpandListener(new ExpandableListView.OnGroupExpandListener() {" + NL + "%2$s" + NL + "});");
        event(groupExpand, "onGroupExpand",
                method("public void onGroupExpand(int _groupPosition)"), "");

        FamilySpec groupCollapse = family("group_collapse", expImports,
                "%1$s.setOnGroupCollapseListener(new ExpandableListView.OnGroupCollapseListener() {" + NL + "%2$s" + NL + "});");
        event(groupCollapse, "onGroupCollapse",
                method("public void onGroupCollapse(int _groupPosition)"), "");

        // ---------------- RecyclerView -----------------------------------
        FamilySpec recyclerScroll = family("recycler_scroll",
                "import androidx.recyclerview.widget.RecyclerView;",
                "%1$s.addOnScrollListener(new RecyclerView.OnScrollListener() {" + NL + "%2$s" + NL + "});");
        event(recyclerScroll, "onScrolled",
                method("public void onScrolled(RecyclerView _recyclerView, int _dx, int _dy)"), "");
        event(recyclerScroll, "onScrollStateChanged",
                method("public void onScrollStateChanged(RecyclerView _recyclerView, int _newState)"), "");

        FamilySpec scrollChange = family("view_scroll_change",
                "import android.view.View;",
                "%1$s.setOnScrollChangeListener(new View.OnScrollChangeListener() {" + NL + "%2$s" + NL + "});");
        event(scrollChange, "onScrollChange",
                method("public void onScrollChange(View _v, int _scrollX, int _scrollY, int _oldScrollX, int _oldScrollY)"), "");

        // ---------------- WebView ----------------------------------------
        FamilySpec webViewClient = family("web_view_client",
                "import android.graphics.Bitmap;" + NL
                        + "import android.webkit.WebResourceError;" + NL
                        + "import android.webkit.WebResourceRequest;" + NL
                        + "import android.webkit.WebView;",
                "%1$s.setWebViewClient(new WebViewClient() {" + NL + "%2$s" + NL + "});");
        event(webViewClient, "onPageStarted",
                method("public void onPageStarted(WebView _view, String _url, Bitmap _favicon)"), "");
        event(webViewClient, "onPageFinished",
                method("public void onPageFinished(WebView _view, String _url)"), "");
        event(webViewClient, "shouldOverrideUrlLoading",
                method("public boolean shouldOverrideUrlLoading(WebView _view, WebResourceRequest _request)", "return false;"),
                "return false;");
        event(webViewClient, "onReceivedError",
                method("public void onReceivedError(WebView _view, WebResourceRequest _request, WebResourceError _error)"), "");

        FamilySpec webChrome = family("web_chrome_client",
                "import android.webkit.WebChromeClient;" + NL + "import android.webkit.WebView;",
                "%1$s.setWebChromeClient(new WebChromeClient() {" + NL + "%2$s" + NL + "});");
        event(webChrome, "onWebProgressChanged",
                method("public void onProgressChanged(WebView _view, int _newProgress)"), "");
        event(webChrome, "onReceivedTitle",
                method("public void onReceivedTitle(WebView _view, String _title)"), "");

        // ---------------- Date / Time ------------------------------------
        // CalendarView and DatePicker expose different listener interfaces for the
        // same "onDateChange" event, so the registration is guarded by instanceof.
        String dateChangeRegister =
                "if (%1$s instanceof CalendarView) {" + NL
                        + "    ((CalendarView) %1$s).setOnDateChangeListener(new CalendarView.OnDateChangeListener() {" + NL
                        + "        @Override" + NL
                        + "        public void onSelectedDayChange(CalendarView _view, int _year, int _month, int _dayOfMonth) {" + NL
                        + "%2$s" + NL
                        + "        }" + NL
                        + "    });" + NL
                        + "} else if (%1$s instanceof DatePicker) {" + NL
                        + "    ((DatePicker) %1$s).setOnDateChangedListener(new DatePicker.OnDateChangedListener() {" + NL
                        + "        @Override" + NL
                        + "        public void onDateChanged(DatePicker _view, int _year, int _monthOfYear, int _dayOfMonth) {" + NL
                        + "%2$s" + NL
                        + "        }" + NL
                        + "    });" + NL
                        + "}";
        FamilySpec dateChange = bodyLevel(family("date_change",
                "import android.widget.CalendarView;" + NL + "import android.widget.DatePicker;",
                dateChangeRegister));
        event(dateChange, "onDateChange",
                method("public void onSelectedDayChange(CalendarView _view, int _year, int _month, int _dayOfMonth)"), "");

        FamilySpec timeChange = family("time_change",
                "import android.widget.TimePicker;",
                "%1$s.setOnTimeChangedListener(new TimePicker.OnTimeChangedListener() {" + NL + "%2$s" + NL + "});");
        event(timeChange, "onTimeChanged",
                method("public void onTimeChanged(TimePicker _view, int _hourOfDay, int _minute)"), "");

        // ---------------- Maps -------------------------------------------
        FamilySpec mapReady = familyV("map_ready",
                "import com.google.android.gms.maps.GoogleMap;" + NL
                        + "import com.google.android.gms.maps.OnMapReadyCallback;",
                "%1$s.getMapAsync(new OnMapReadyCallback() {" + NL + "%2$s" + NL + "});");
        event(mapReady, "onMapReady", method("public void onMapReady(GoogleMap _googleMap)"), "");

        String markerRegister =
                "%1$s.getMapAsync(new OnMapReadyCallback() {" + NL
                        + "    @Override" + NL
                        + "    public void onMapReady(GoogleMap _map) {" + NL
                        + "        _map.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {" + NL
                        + "            @Override" + NL
                        + "            public boolean onMarkerClick(Marker _marker) {" + NL
                        + "%2$s" + NL
                        + "            }" + NL
                        + "        });" + NL
                        + "    }" + NL
                        + "});";
        FamilySpec markerClick = bodyLevel(familyV("map_marker_click",
                "import com.google.android.gms.maps.GoogleMap;" + NL
                        + "import com.google.android.gms.maps.OnMapReadyCallback;" + NL
                        + "import com.google.android.gms.maps.model.Marker;",
                markerRegister));
        event(markerClick, "onMarkerClicked",
                method("public boolean onMarkerClick(Marker _marker)", "return false;"), "return false;");

        // ---------------- Navigation -------------------------------------
        String navSelectRegister =
                "if (%1$s instanceof NavigationBarView) {" + NL
                        + "    ((NavigationBarView) %1$s).setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {" + NL
                        + "        @Override" + NL
                        + "        public boolean onNavigationItemSelected(MenuItem _item) {" + NL
                        + "%2$s" + NL
                        + "        }" + NL
                        + "    });" + NL
                        + "} else if (%1$s instanceof NavigationView) {" + NL
                        + "    ((NavigationView) %1$s).setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {" + NL
                        + "        @Override" + NL
                        + "        public boolean onNavigationItemSelected(MenuItem _item) {" + NL
                        + "%2$s" + NL
                        + "        }" + NL
                        + "    });" + NL
                        + "}";
        FamilySpec navSelect = bodyLevel(family("nav_item_selected",
                "import android.view.MenuItem;" + NL
                        + "import com.google.android.material.navigation.NavigationBarView;" + NL
                        + "import com.google.android.material.navigation.NavigationView;",
                navSelectRegister));
        event(navSelect, "onNavigationItemSelected",
                method("public boolean onNavigationItemSelected(MenuItem _item)", "return false;"), "return false;");

        FamilySpec tabs = family("tab_layout",
                "import com.google.android.material.tabs.TabLayout;",
                "%1$s.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {" + NL + "%2$s" + NL + "});");
        event(tabs, "onTabSelected", method("public void onTabSelected(TabLayout.Tab _tab)"), "");
        event(tabs, "onTabUnselected", method("public void onTabUnselected(TabLayout.Tab _tab)"), "");
        event(tabs, "onTabReselected", method("public void onTabReselected(TabLayout.Tab _tab)"), "");

        FamilySpec drawer = family("drawer_layout",
                "import android.view.View;" + NL + "import androidx.drawerlayout.widget.DrawerLayout;",
                "%1$s.addDrawerListener(new DrawerLayout.DrawerListener() {" + NL + "%2$s" + NL + "});");
        event(drawer, "onDrawerSlide",
                method("public void onDrawerSlide(View _drawerView, float _slideOffset)"), "");
        event(drawer, "onDrawerOpened", method("public void onDrawerOpened(View _drawerView)"), "");
        event(drawer, "onDrawerClosed", method("public void onDrawerClosed(View _drawerView)"), "");
        event(drawer, "onDrawerStateChanged",
                method("public void onDrawerStateChanged(int _newState)"), "");

        FamilySpec appBarOffset = family("appbar_offset",
                "import com.google.android.material.appbar.AppBarLayout;",
                "%1$s.addOnOffsetChangedListener(new AppBarLayout.OnOffsetChangedListener() {" + NL + "%2$s" + NL + "});");
        event(appBarOffset, "onOffsetChanged",
                method("public void onOffsetChanged(AppBarLayout _appBarLayout, int _verticalOffset)"), "");

        // ---------------- Toolbar / Chip / TextInput ---------------------
        FamilySpec toolbarNav = family("toolbar_nav_click",
                "import android.view.View;",
                "%1$s.setNavigationOnClickListener(new View.OnClickListener() {" + NL + "%2$s" + NL + "});");
        event(toolbarNav, "onNavigationClick", method("public void onClick(View _v)"), "");

        FamilySpec toolbarMenu = family("toolbar_menu_click",
                "import android.view.MenuItem;" + NL + "import androidx.appcompat.widget.Toolbar;",
                "%1$s.setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {" + NL + "%2$s" + NL + "});");
        event(toolbarMenu, "onMenuItemClick",
                method("public boolean onMenuItemClick(MenuItem _item)", "return false;"), "return false;");

        FamilySpec chipClose = family("chip_close_click",
                "import android.view.View;" + NL + "import com.google.android.material.chip.Chip;",
                "%1$s.setOnCloseIconClickListener(new View.OnClickListener() {" + NL + "%2$s" + NL + "});");
        event(chipClose, "onCloseIconClick", method("public void onClick(View _v)"), "");

        FamilySpec endIcon = family("text_input_end_icon",
                "import android.view.View;" + NL + "import com.google.android.material.textfield.TextInputLayout;",
                "%1$s.setEndIconOnClickListener(new View.OnClickListener() {" + NL + "%2$s" + NL + "});");
        event(endIcon, "onEndIconClick", method("public void onClick(View _v)"), "");

        FamilySpec chipGroup = family("chip_group",
                "import com.google.android.material.chip.ChipGroup;",
                "%1$s.setOnCheckedChangeListener(new ChipGroup.OnCheckedChangeListener() {" + NL + "%2$s" + NL + "});");
        event(chipGroup, "onChipChecked",
                method("public void onCheckedChanged(ChipGroup _group, int _checkedId)"), "");

        FamilySpec toggleGroup = family("toggle_group",
                "import com.google.android.material.button.MaterialButtonToggleGroup;",
                "%1$s.addOnButtonCheckedListener(new MaterialButtonToggleGroup.OnButtonCheckedListener() {" + NL + "%2$s" + NL + "});");
        event(toggleGroup, "onButtonChecked",
                method("public void onButtonChecked(MaterialButtonToggleGroup _group, int _checkedId, boolean _isChecked)"), "");

        // ---------------- SearchView -------------------------------------
        FamilySpec searchQuery = family("search_query",
                "import android.widget.SearchView;",
                "%1$s.setOnQueryTextListener(new SearchView.OnQueryTextListener() {" + NL + "%2$s" + NL + "});");
        event(searchQuery, "onQueryTextSubmit",
                method("public boolean onQueryTextSubmit(String _query)", "return false;"), "return false;");
        event(searchQuery, "onQueryTextChange",
                method("public boolean onQueryTextChange(String _newText)", "return false;"), "return false;");

        FamilySpec searchClose = family("search_close",
                "import android.widget.SearchView;",
                "%1$s.setOnCloseListener(new SearchView.OnCloseListener() {" + NL + "%2$s" + NL + "});");
        event(searchClose, "onSearchClose",
                method("public boolean onSearchClose()", "return false;"), "return false;");

        // ---------------- SwipeRefresh / ViewPager -----------------------
        FamilySpec swipeRefresh = family("swipe_refresh",
                "import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;",
                "%1$s.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {" + NL + "%2$s" + NL + "});");
        event(swipeRefresh, "onRefresh", method("public void onRefresh()"), "");

        FamilySpec viewPager = family("view_pager",
                "import androidx.viewpager.widget.ViewPager;",
                "%1$s.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {" + NL + "%2$s" + NL + "});");
        event(viewPager, "onPageSelected", method("public void onPageSelected(int _position)"), "");
        event(viewPager, "onPageScrolled",
                method("public void onPageScrolled(int _position, float _positionOffset, int _positionOffsetPixels)"), "");
        event(viewPager, "onPageScrollStateChanged",
                method("public void onPageScrollStateChanged(int _state)"), "");

        // ---------------- Animator / Chronometer -------------------------
        FamilySpec animator = family("animator",
                "import android.animation.Animator;",
                "%1$s.addListener(new Animator.AnimatorListener() {" + NL + "%2$s" + NL + "});");
        event(animator, "onAnimationStart", method("public void onAnimationStart(Animator _animation)"), "");
        event(animator, "onAnimationEnd", method("public void onAnimationEnd(Animator _animation)"), "");
        event(animator, "onAnimationCancel", method("public void onAnimationCancel(Animator _animation)"), "");
        event(animator, "onAnimationRepeat", method("public void onAnimationRepeat(Animator _animation)"), "");

        FamilySpec chronometer = family("chronometer",
                "import android.widget.Chronometer;",
                "%1$s.setOnChronometerTickListener(new Chronometer.OnChronometerTickListener() {" + NL + "%2$s" + NL + "});");
        event(chronometer, "onChronometerTick", method("public void onChronometerTick(Chronometer _chronometer)"), "");

        // ---------------- Timer ------------------------------------------
        FamilySpec timer = family("timer_task",
                "import java.util.TimerTask;",
                "%1$s.scheduleAtFixedRate(new TimerTask() {" + NL + "%2$s" + NL + "}, 0, 1000);");
        event(timer, "onTimerTick", method("public void run()"), "");

        // ---------------- Dialog / ProgressDialog ------------------------
        String dialogImports = "import android.content.DialogInterface;";
        FamilySpec dialog = single(family("dialog", dialogImports, ""));
        event(dialog, "onDialogPositive",
                method("public void onClick(DialogInterface _dialog, int _which)"), "",
                "%1$s.setPositiveButton(\"OK\", new DialogInterface.OnClickListener() {" + NL + "%2$s" + NL + "});");
        event(dialog, "onDialogNegative",
                method("public void onClick(DialogInterface _dialog, int _which)"), "",
                "%1$s.setNegativeButton(\"CANCEL\", new DialogInterface.OnClickListener() {" + NL + "%2$s" + NL + "});");
        event(dialog, "onDialogDismiss",
                method("public void onDismiss(DialogInterface _dialog)"), "",
                "%1$s.setOnDismissListener(new DialogInterface.OnDismissListener() {" + NL + "%2$s" + NL + "});");
        event(dialog, "onDialogCancel",
                method("public void onCancel(DialogInterface _dialog)"), "",
                "%1$s.setOnCancelListener(new DialogInterface.OnCancelListener() {" + NL + "%2$s" + NL + "});");

        // ---------------- MediaPlayer ------------------------------------
        String mpImports = "import android.media.MediaPlayer;";
        FamilySpec mediaPlayer = single(family("media_player", mpImports, ""));
        event(mediaPlayer, "onPrepared",
                method("public void onPrepared(MediaPlayer _mp)"), "",
                "%1$s.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {" + NL + "%2$s" + NL + "});");
        event(mediaPlayer, "onCompletion",
                method("public void onCompletion(MediaPlayer _mp)"), "",
                "%1$s.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {" + NL + "%2$s" + NL + "});");
        event(mediaPlayer, "onBufferingUpdate",
                "@Override" + NL + "public void onBufferingUpdate(MediaPlayer _mp, int _percent) {" + NL
                        + "final int _percentValue = _percent;" + NL + "%s" + NL + "}", "",
                "%1$s.setOnBufferingUpdateListener(new MediaPlayer.OnBufferingUpdateListener() {" + NL + "%2$s" + NL + "});");
        event(mediaPlayer, "onMediaError",
                "@Override" + NL + "public boolean onError(MediaPlayer _mp, int _what, int _extra) {" + NL
                        + "final int _whatCode = _what;" + NL + "final int _extraCode = _extra;" + NL
                        + "%s" + NL + "return false;" + NL + "}", "return false;",
                "%1$s.setOnErrorListener(new MediaPlayer.OnErrorListener() {" + NL + "%2$s" + NL + "});");
        event(mediaPlayer, "onSeekComplete",
                method("public void onSeekComplete(MediaPlayer _mp)"), "",
                "%1$s.setOnSeekCompleteListener(new MediaPlayer.OnSeekCompleteListener() {" + NL + "%2$s" + NL + "});");

        // ---------------- VideoView --------------------------------------
        String videoImports = "import android.media.MediaPlayer;";
        FamilySpec videoView = single(family("video_view", videoImports, ""));
        event(videoView, "onVideoError",
                method("public boolean onError(MediaPlayer _mp, int _what, int _extra)", "return false;"), "return false;",
                "%1$s.setOnErrorListener(new MediaPlayer.OnErrorListener() {" + NL + "%2$s" + NL + "});");

        // ---------------- SoundPool --------------------------------------
        FamilySpec soundPool = family("sound_pool",
                "import android.media.SoundPool;",
                "%1$s.setOnLoadCompleteListener(new SoundPool.OnLoadCompleteListener() {" + NL + "%2$s" + NL + "});");
        event(soundPool, "onSoundLoaded",
                "@Override" + NL + "public void onLoadComplete(SoundPool _soundPool, int _sampleId, int _status) {" + NL
                        + "final int _sample = _sampleId;" + NL + "final int _loadStatus = _status;" + NL + "%s" + NL + "}", "");

        // ---------------- TextToSpeech -----------------------------------
        FamilySpec tts = single(family("tts", "import android.speech.tts.TextToSpeech;", ""));
        event(tts, "onSpeechInit",
                "@Override" + NL + "public void onInit(int _status) {" + NL
                        + "final int _initStatus = _status;" + NL + "%s" + NL + "}", "",
                "%1$s = new TextToSpeech(getApplicationContext(), new TextToSpeech.OnInitListener() {" + NL + "%2$s" + NL + "});");
        event(tts, "onSpeechDone",
                method("public void onDone(String _utteranceId)"), "",
                "%1$s.setOnUtteranceCompletedListener(new TextToSpeech.OnUtteranceCompletedListener() {" + NL + "%2$s" + NL + "});");

        // ---------------- Speech to text (wrapper) -----------------------
        FamilySpec speechToText = familyV("speech_to_text",
                "import android.os.Bundle;" + NL + "import android.speech.RecognitionListener;",
                "%1$s.setRecognitionListener(new RecognitionListener() {" + NL + "%2$s" + NL + "});");
        event(speechToText, "onSpeechResult", method("public void onResults(Bundle _results)"), "");
        event(speechToText, "onSpeechError", method("public void onError(int _errorCode)"), "");

        // ---------------- DatePickerDialog / TimePickerDialog ------------
        FamilySpec datePickerDialog = family("date_picker_dialog",
                "import android.app.DatePickerDialog;" + NL + "import android.widget.DatePicker;",
                "%1$s.setOnDateSetListener(new DatePickerDialog.OnDateSetListener() {" + NL + "%2$s" + NL + "});");
        event(datePickerDialog, "onDateSet",
                "@Override" + NL + "public void onDateSet(DatePicker _view, int _year, int _month, int _dayOfMonth) {" + NL
                        + "final int _y = _year;" + NL + "final int _m = _month;" + NL + "final int _d = _dayOfMonth;" + NL
                        + "%s" + NL + "}", "");

        FamilySpec timePickerDialog = family("time_picker_dialog",
                "import android.app.TimePickerDialog;" + NL + "import android.widget.TimePicker;",
                "%1$s.setOnTimeSetListener(new TimePickerDialog.OnTimeSetListener() {" + NL + "%2$s" + NL + "});");
        event(timePickerDialog, "onTimeSet",
                "@Override" + NL + "public void onTimeSet(TimePicker _view, int _hourOfDay, int _minute) {" + NL
                        + "final int _h = _hourOfDay;" + NL + "final int _min = _minute;" + NL + "%s" + NL + "}", "");

        // ---------------- Notification (BroadcastReceiver) ---------------
        // Two separate receivers: a BroadcastReceiver has a single onReceive(),
        // so both events in one anonymous class would collide.
        String receiverImports = "import android.content.BroadcastReceiver;" + NL
                + "import android.content.Context;" + NL
                + "import android.content.Intent;";
        FamilySpec notificationClick = family("notification_clicked", receiverImports, "");
        event(notificationClick, "onNotificationClicked",
                methodPre("public void onReceive(Context _context, Intent _intent)",
                        "final String _action = _intent.getAction();"), "");

        FamilySpec notificationDismiss = family("notification_dismissed", receiverImports, "");
        event(notificationDismiss, "onNotificationDismissed",
                methodPre("public void onReceive(Context _context, Intent _intent)",
                        "final String _action = _intent.getAction();"), "");

        // ---------------- AdMob ------------------------------------------
        String adImports = "import com.google.android.gms.ads.AdError;" + NL
                + "import com.google.android.gms.ads.LoadAdError;" + NL
                + "import androidx.annotation.NonNull;";
        FamilySpec adView = family("ad_view", adImports,
                "%1$s.setAdListener(new com.google.android.gms.ads.AdListener() {" + NL + "%2$s" + NL + "});");
        event(adView, "onAdLoaded", method("public void onAdLoaded()"), "");
        event(adView, "onAdFailedToLoad",
                methodPre("public void onAdFailedToLoad(@NonNull LoadAdError _adError)",
                        "final int _errorCode = _adError.getCode();" + NL
                                + "final String _errorMessage = _adError.getMessage();"), "");
        event(adView, "onAdOpened", method("public void onAdOpened()"), "");
        event(adView, "onAdClicked", method("public void onAdClicked()"), "");
        event(adView, "onAdClosed", method("public void onAdClosed()"), "");
        event(adView, "onAdImpression", method("public void onAdImpression()"), "");

        FamilySpec interstitial = family("interstitial_ad", adImports,
                "%1$s.setFullScreenContentCallback(new com.google.android.gms.ads.FullScreenContentCallback() {" + NL + "%2$s" + NL + "});");
        event(interstitial, "onAdShowedFullScreenContent",
                method("public void onAdShowedFullScreenContent()"), "");
        event(interstitial, "onAdDismissedFullScreenContent",
                method("public void onAdDismissedFullScreenContent()"), "");
        event(interstitial, "onAdFailedToShowFullScreenContent",
                methodPre("public void onAdFailedToShowFullScreenContent(@NonNull AdError _adError)",
                        "final int _errorCode = _adError.getCode();" + NL
                                + "final String _errorMessage = _adError.getMessage();"), "");

        // ---------------- RewardedVideoAd --------------------------------
        String rewardedImports = "import com.google.android.gms.ads.rewarded.RewardItem;" + NL
                + "import com.google.android.gms.ads.rewarded.RewardedAd;" + NL
                + "import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;" + NL
                + "import com.google.android.gms.ads.OnUserEarnedRewardListener;" + NL
                + "import com.google.android.gms.ads.FullScreenContentCallback;" + NL
                + "import com.google.android.gms.ads.AdError;" + NL
                + "import com.google.android.gms.ads.LoadAdError;" + NL
                + "import androidx.annotation.NonNull;";
        FamilySpec rewarded = single(family("rewarded_ad", rewardedImports, ""));
        event(rewarded, "onRewarded",
                "@Override" + NL + "public void onUserEarnedReward(@NonNull com.google.android.gms.ads.rewarded.RewardItem _rewardItem) {" + NL
                        + "final int _rewardAmount = _rewardItem.getAmount();" + NL
                        + "final String _rewardType = _rewardItem.getType();" + NL + "%s" + NL + "}", "",
                "%1$s.setOnUserEarnedRewardListener(new OnUserEarnedRewardListener() {" + NL + "%2$s" + NL + "});");
        event(rewarded, "onRewardedVideoAdLoaded",
                "@Override" + NL + "public void onAdLoaded(@NonNull com.google.android.gms.ads.rewarded.RewardedAd _ad) {" + NL + "%s" + NL + "}", "",
                "%1$s.setRewardedAdLoadCallback(new RewardedAdLoadCallback() {" + NL + "%2$s" + NL + "});");
        event(rewarded, "onRewardedVideoAdFailedToLoad",
                "@Override" + NL + "public void onAdFailedToLoad(@NonNull com.google.android.gms.ads.LoadAdError _adError) {" + NL
                        + "final int _errorCode = _adError.getCode();" + NL
                        + "final String _errorMessage = _adError.getMessage();" + NL + "%s" + NL + "}", "",
                "%1$s.setRewardedAdLoadCallback(new RewardedAdLoadCallback() {" + NL + "%2$s" + NL + "});");

        FamilySpec rewardedFullscreen = family("rewarded_fullscreen", rewardedImports,
                "%1$s.setFullScreenContentCallback(new FullScreenContentCallback() {" + NL + "%2$s" + NL + "});");
        event(rewardedFullscreen, "onRewardedVideoAdOpened",
                "@Override" + NL + "public void onAdShowedFullScreenContent() {" + NL + "%s" + NL + "}", "");
        event(rewardedFullscreen, "onRewardedVideoAdClosed",
                "@Override" + NL + "public void onAdDismissedFullScreenContent() {" + NL + "%s" + NL + "}", "");
        event(rewardedFullscreen, "onRewardedVideoAdStarted",
                "@Override" + NL + "public void onAdImpression() {" + NL + "%s" + NL + "}", "");
        // AdMob 25.x has no "completed" callback: hg.buildRewardedListener() merges this body into onUserEarnedReward
        event(rewarded, "onRewardedVideoAdCompleted",
                "public void onRewardedVideoAdCompleted() {" + NL + "%s" + NL + "}", "", "");

        // ---------------- Firebase PhoneAuth -----------------------------
        String phoneAuthImports = "import com.google.firebase.auth.PhoneAuthCredential;" + NL
                + "import com.google.firebase.auth.PhoneAuthProvider;" + NL
                + "import com.google.firebase.FirebaseException;" + NL
                + "import androidx.annotation.NonNull;";
        FamilySpec phoneAuth = family("phone_auth", phoneAuthImports, "");
        event(phoneAuth, "onVerificationCompleted",
                "@Override" + NL + "public void onVerificationCompleted(@NonNull PhoneAuthCredential _credential) {" + NL
                        + "final String _smsCode = _credential.getSmsCode();" + NL + "%s" + NL + "}", "",
                "%1$s = new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {" + NL + "%2$s" + NL + "};");
        event(phoneAuth, "onVerificationFailed",
                "@Override" + NL + "public void onVerificationFailed(@NonNull FirebaseException _e) {" + NL
                        + "final String _errorMessage = _e.getMessage();" + NL + "%s" + NL + "}", "",
                "%1$s = new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {" + NL + "%2$s" + NL + "};");
        event(phoneAuth, "onCodeSent",
                "@Override" + NL + "public void onCodeSent(@NonNull String _verificationId, @NonNull PhoneAuthProvider.ForceResendingToken _token) {" + NL
                        + "final String _vId = _verificationId;" + NL + "%s" + NL + "}", "",
                "%1$s = new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {" + NL + "%2$s" + NL + "};");
        event(phoneAuth, "onCodeAutoRetrievalTimeout",
                "@Override" + NL + "public void onCodeAutoRetrievalTimeout(@NonNull String _verificationId) {" + NL
                        + "final String _vId = _verificationId;" + NL + "%s" + NL + "}", "",
                "%1$s = new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {" + NL + "%2$s" + NL + "};");

        // ---------------- Firebase Cloud Messaging -----------------------
        String fcmImports = "import com.google.firebase.messaging.RemoteMessage;" + NL
                + "import java.util.Map;" + NL
                + "import androidx.annotation.NonNull;";
        FamilySpec fcm = family("fcm", fcmImports, "");
        event(fcm, "onMessageReceived",
                "@Override" + NL + "public void onMessageReceived(@NonNull RemoteMessage _remoteMessage) {" + NL
                        + "final String _from = _remoteMessage.getFrom();" + NL
                        + "final Map<String, String> _data = _remoteMessage.getData();" + NL + "%s" + NL + "}", "",
                "");
        event(fcm, "onNewToken",
                "@Override" + NL + "public void onNewToken(@NonNull String _token) {" + NL
                        + "final String _newToken = _token;" + NL + "%s" + NL + "}", "",
                "");
        event(fcm, "onMessageSent",
                "@Override" + NL + "public void onMessageSent(@NonNull String _msgId) {" + NL
                        + "final String _messageId = _msgId;" + NL + "%s" + NL + "}", "",
                "");
        event(fcm, "onSendError",
                "@Override" + NL + "public void onSendError(@NonNull String _msgId, @NonNull Exception _exception) {" + NL
                        + "final String _messageId = _msgId;" + NL
                        + "final String _errorMessage = _exception.getMessage();" + NL + "%s" + NL + "}", "",
                "");

        // ---------------- Firebase Google login --------------------------
        String googleImports = "import com.google.android.gms.tasks.Task;" + NL
                + "import com.google.firebase.auth.AuthResult;" + NL
                + "import androidx.annotation.NonNull;";
        FamilySpec googleLogin = fragment(family("google_sign_in", googleImports, ""));
        event(googleLogin, "onGoogleSignInSuccess",
                "if (_task.isSuccessful()) {" + NL + "final boolean _success = true;" + NL
                        + "final String _errorMessage = \"\";" + NL + "%s" + NL + "}", "",
                "_%1$s_sign_in_listener = new com.google.android.gms.tasks.OnCompleteListener<com.google.firebase.auth.AuthResult>() {" + NL
                        + "@Override" + NL
                        + "public void onComplete(@NonNull com.google.android.gms.tasks.Task<com.google.firebase.auth.AuthResult> _task) {" + NL
                        + "%2$s" + NL + "}" + NL + "};");
        event(googleLogin, "onGoogleSignInFailed",
                "if (!_task.isSuccessful()) {" + NL + "final boolean _success = false;" + NL
                        + "final String _errorMessage = _task.getException() != null ? _task.getException().getMessage() : \"\";" + NL
                        + "%s" + NL + "}", "",
                "_%1$s_sign_in_listener = new com.google.android.gms.tasks.OnCompleteListener<com.google.firebase.auth.AuthResult>() {" + NL
                        + "@Override" + NL
                        + "public void onComplete(@NonNull com.google.android.gms.tasks.Task<com.google.firebase.auth.AuthResult> _task) {" + NL
                        + "%2$s" + NL + "}" + NL + "};");

        // ---------------- Firebase Auth (wrapper) ------------------------
        FamilySpec firebaseAuth = familyV("firebase_auth",
                "import com.google.android.gms.tasks.Task;" + NL
                        + "import com.google.android.gms.tasks.OnCompleteListener;" + NL
                        + "import com.google.firebase.auth.AuthResult;" + NL
                        + "import androidx.annotation.NonNull;",
                "");
        event(firebaseAuth, "onCreateUserComplete",
                method("public void onCreateUserComplete(boolean _success, String _errorMessage)"), "");
        event(firebaseAuth, "onSignInUserComplete",
                method("public void onSignInUserComplete(boolean _success, String _errorMessage)"), "");
        event(firebaseAuth, "onResetPasswordEmailSent",
                method("public void onResetPasswordEmailSent(boolean _success, String _errorMessage)"), "");

        // ---------------- Firebase Realtime DB ---------------------------
        FamilySpec firebaseDb = familyV("firebase_db",
                "import com.google.firebase.database.DataSnapshot;" + NL
                        + "import com.google.firebase.database.DatabaseError;" + NL
                        + "import com.google.firebase.database.ChildEventListener;" + NL
                        + "import androidx.annotation.NonNull;",
                "%1$s.addChildEventListener(new ChildEventListener() {" + NL + "%2$s" + NL + "});");
        event(firebaseDb, "onChildAdded",
                method("public void onChildAdded(@NonNull DataSnapshot _snapshot, String _previousChildName)"), "");
        event(firebaseDb, "onChildChanged",
                method("public void onChildChanged(@NonNull DataSnapshot _snapshot, String _previousChildName)"), "");
        event(firebaseDb, "onChildRemoved",
                method("public void onChildRemoved(@NonNull DataSnapshot _snapshot)"), "");
        event(firebaseDb, "onChildMoved",
                method("public void onChildMoved(@NonNull DataSnapshot _snapshot, String _previousChildName)"), "");
        event(firebaseDb, "onCancelled",
                methodPre("public void onCancelled(@NonNull DatabaseError _error)",
                        "final int _errorCode = _error.getCode();" + NL
                                + "final String _errorMessage = _error.getMessage();"), "");

        // ---------------- Firebase Storage (wrapper) ---------------------
        FamilySpec storage = familyV("firebase_storage",
                "import com.google.android.gms.tasks.OnCompleteListener;" + NL
                        + "import com.google.android.gms.tasks.OnFailureListener;" + NL
                        + "import com.google.android.gms.tasks.OnProgressListener;" + NL
                        + "import com.google.android.gms.tasks.OnSuccessListener;" + NL
                        + "import com.google.firebase.storage.UploadTask;" + NL
                        + "import com.google.firebase.storage.FileDownloadTask;" + NL
                        + "import androidx.annotation.NonNull;",
                "");
        event(storage, "onUploadProgress",
                method("public void onUploadProgress(long _bytesTransferred, long _totalByteCount)"), "");
        event(storage, "onDownloadProgress",
                method("public void onDownloadProgress(long _bytesTransferred, long _totalByteCount)"), "");
        event(storage, "onUploadSuccess",
                method("public void onUploadSuccess(String _downloadUrl)"), "");
        event(storage, "onDownloadSuccess",
                method("public void onDownloadSuccess(String _localFilePath)"), "");
        event(storage, "onDeleteSuccess",
                method("public void onDeleteSuccess()"), "");
        event(storage, "onFailure",
                method("public void onFailure(String _errorMessage)"), "");

        // ---------------- AsyncTask --------------------------------------
        FamilySpec asyncTask = family("async_task", "import android.os.AsyncTask;", "");
        event(asyncTask, "onPreExecute", method("protected void onPreExecute()"), "",
                "");
        event(asyncTask, "onPostExecute",
                "@Override" + NL + "protected void onPostExecute(String _result) {" + NL
                        + "final String _res = _result;" + NL + "%s" + NL + "}", "",
                "");
        event(asyncTask, "onProgressUpdate",
                "@Override" + NL + "protected void onProgressUpdate(String... _values) {" + NL
                        + "final String _value = _values.length > 0 ? _values[0] : \"\";" + NL + "%s" + NL + "}", "",
                "");
        event(asyncTask, "onBackground",
                "@Override" + NL + "protected String doInBackground(String... _params) {" + NL
                        + "final String _param = _params.length > 0 ? _params[0] : \"\";" + NL
                        + "%s" + NL + "return \"\";" + NL + "}", "return \"\";",
                "");

        // ---------------- List adapter bind ------------------------------
        FamilySpec adapterBind = family("adapter_bind", "", "");
        event(adapterBind, "onBindCustomView",
                "@Override" + NL + "public View getView(int _position, View _convertView, ViewGroup _parent) {" + NL
                        + "%s" + NL + "return _convertView;" + NL + "}", "return _convertView;");

        // ---------------- Pattern lock (library) -------------------------
        FamilySpec patternLock = familyV("pattern_lock",
                "import com.andrognito.patternlockview.PatternLockView;" + NL
                        + "import com.andrognito.patternlockview.listener.PatternLockViewListener;",
                "%1$s.addPatternLockListener(new PatternLockViewListener() {" + NL + "%2$s" + NL + "});");
        event(patternLock, "onPatternStart", method("public void onStarted()"), "");
        event(patternLock, "onPatternDetected",
                method("public void onComplete(java.util.List<PatternLockView.Dot> _pattern)"), "");
        event(patternLock, "onPatternCleared", method("public void onCleared()"), "");

        // ---------------- OTP view (wrapper) -----------------------------
        FamilySpec otp = bodyLevel(familyV("otp_view",
                "import android.text.Editable;" + NL + "import android.text.TextWatcher;",
                "%1$s.addTextChangedListener(new TextWatcher() {" + NL
                        + "    @Override public void beforeTextChanged(CharSequence _s, int _start, int _count, int _after) { }" + NL
                        + "    @Override public void onTextChanged(CharSequence _s, int _start, int _before, int _count) { }" + NL
                        + "    @Override" + NL
                        + "    public void afterTextChanged(Editable _s) {" + NL
                        + "        final String _otp = _s == null ? \"\" : _s.toString();" + NL
                        + "        if (_otp.length() >= 4) {" + NL
                        + "%2$s" + NL
                        + "        }" + NL
                        + "    }" + NL
                        + "});"));
        event(otp, "onOTPComplete", method("public void onOTPComplete(String _otp)"), "");

        // ---------------- YouTube player (library) -----------------------
        FamilySpec youtube = familyV("youtube_player",
                "import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants;" + NL
                        + "import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer;" + NL
                        + "import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener;",
                "%1$s.addYouTubePlayerListener(new AbstractYouTubePlayerListener() {" + NL + "%2$s" + NL + "});");
        event(youtube, "onReady", method("public void onReady(YouTubePlayer _youTubePlayer)"), "");
        event(youtube, "onStateChange",
                method("public void onStateChange(YouTubePlayer _youTubePlayer, PlayerConstants.PlayerState _state)"), "");
        event(youtube, "onPlaybackQualityChange",
                method("public void onPlaybackQualityChange(YouTubePlayer _youTubePlayer, PlayerConstants.PlaybackQuality _quality)"), "");
        event(youtube, "onYouTubeError",
                method("public void onError(YouTubePlayer _youTubePlayer, PlayerConstants.PlayerError _error)"), "");

        // ---------------- ExoPlayer / PlayerView (library) ---------------
        FamilySpec exoPlayer = familyV("exo_player",
                "import androidx.media3.common.Player;",
                "%1$s.getPlayer().addListener(new Player.Listener() {" + NL + "%2$s" + NL + "});");
        event(exoPlayer, "onPlayerStateChanged",
                method("public void onPlaybackStateChanged(int _playbackState)"), "");
        event(exoPlayer, "onIsPlayingChanged",
                method("public void onIsPlayingChanged(boolean _isPlaying)"), "");

        // ---------------- Camera / FilePicker (result based) -------------
        FamilySpec camera = familyV("camera", "import android.graphics.Bitmap;", "");
        event(camera, "onPictureTaken",
                method("public void onPictureTaken(Bitmap _photo, String _filePath)"), "");
        event(camera, "onPictureTakenCancel", method("public void onPictureTakenCancel()"), "");

        FamilySpec filePicker = familyV("file_picker", "", "");
        event(filePicker, "onFilesPicked",
                method("public void onFilesPicked(java.util.List<String> _paths)"), "");
        event(filePicker, "onFilesPickedCancel", method("public void onFilesPickedCancel()"), "");

        // ---------------- RequestNetwork / Volley (wrapper) --------------
        FamilySpec requestNetwork = familyV("request_network",
                "import com.android.volley.Response;" + NL + "import com.android.volley.VolleyError;",
                "");
        event(requestNetwork, "onResponse", method("public void onResponse(String _response)"), "");
        event(requestNetwork, "onErrorResponse",
                methodPre("public void onErrorResponse(VolleyError _error)",
                        "final String _errorMessage = _error == null ? \"\" : _error.getMessage();"), "");

        // ---------------- Bluetooth (wrapper) ----------------------------
        FamilySpec bluetooth = familyV("bluetooth", "", "");
        event(bluetooth, "onConnected", method("public void onConnected(String _deviceName)"), "");
        event(bluetooth, "onDataReceived", method("public void onDataReceived(String _data)"), "");
        event(bluetooth, "onDataSent", method("public void onDataSent(String _data)"), "");
        event(bluetooth, "onConnectionError", method("public void onConnectionError(String _errorMessage)"), "");
        event(bluetooth, "onConnectionStopped", method("public void onConnectionStopped()"), "");

        // ---------------- Location (wrapper) -----------------------------
        FamilySpec location = familyV("location",
                "import android.location.Location;",
                "%1$s.requestLocationUpdates(android.location.LocationManager.GPS_PROVIDER, 0L, 0f, new android.location.LocationListener() {" + NL + "%2$s" + NL + "});");
        event(location, "onLocationChanged",
                methodPre("public void onLocationChanged(Location _location)",
                        "final double _lat = _location.getLatitude();" + NL
                                + "final double _lng = _location.getLongitude();"), "");

        // ---------------- Sensors (wrapper) ------------------------------
        FamilySpec sensor = familyV("sensor",
                "import android.hardware.Sensor;" + NL + "import android.hardware.SensorEvent;" + NL
                        + "import android.hardware.SensorEventListener;",
                "");
        event(sensor, "onSensorChanged",
                methodPre("public void onSensorChanged(SensorEvent _event)",
                        "final float _x = _event.values[0];" + NL
                                + "final float _y = _event.values[1];" + NL
                                + "final float _z = _event.values[2];"), "");
        event(sensor, "onAccuracyChanged",
                method("public void onAccuracyChanged(Sensor _sensor, int _accuracy)"), "");

        // ================= Aliases (ex lists both spellings) =============
        alias("onClickListener", "onClick");
        alias("onLongClickListener", "onLongClick");
        alias("onTouchListener", "onTouch");
        alias("onFocusChangeListener", "onFocusChange");
        alias("onTextChangedListener", "onTextChanged");
        alias("onEditorActionListener", "onEditorAction");
        alias("onCheckedChanged", "onCheckedChange");
        alias("onCheckChangedListener", "onCheckedChange");
        alias("onCheckedChangeListener", "onRadioCheckedChanged");
        alias("onRadioGroupCheckedListener", "onRadioCheckedChanged");
        alias("onSeekBarChangeListener", "onProgressChanged");
        alias("onRatingBarChangeListener", "onRatingChanged");
        alias("onItemSelectedListener", "onItemSelected");
        alias("onItemClickListener", "onItemClicked");
        alias("onItemLongClickListener", "onItemLongClicked");
        alias("onGroupClickListener", "onGroupClick");
        alias("onChildClickListener", "onChildClick");
        alias("onGroupExpandListener", "onGroupExpand");
        alias("onGroupCollapseListener", "onGroupCollapse");
        alias("recyclerScrollListener", "onScrolled");
        alias("recyclerItemClickListener", "onItemClicked");
        alias("recyclerItemLongClickListener", "onItemLongClicked");
        alias("webViewClient", "onPageStarted");
        alias("webChromeClient", "onWebProgressChanged");
        alias("onDateChangeListener", "onDateChange");
        alias("onMapReadyCallback", "onMapReady");
        alias("onNavigationItemSelectedListener", "onNavigationItemSelected");
        alias("onTabSelectedListener", "onTabSelected");
        alias("onRefreshListener", "onRefresh");
        alias("onPageChangeListener", "onPageSelected");
        alias("onQueryTextListener", "onQueryTextChange");
        alias("onSearchCloseListener", "onSearchClose");
        alias("onTimeChangedListener", "onTimeChanged");
        alias("onScrollChangeListener", "onScrollChange");
        alias("onValueChangeListener", "onValueChange");
        alias("onDrawerListener", "onDrawerOpened");
        alias("onOffsetChangedListener", "onOffsetChanged");
        alias("animatorListener", "onAnimationStart");
        alias("lottieAnimatorListener", "onAnimationStart");
        alias("onChronometerTickListener", "onChronometerTick");
        alias("onNavigationClickListener", "onNavigationClick");
        alias("onMenuItemClickListener", "onMenuItemClick");
        alias("onCloseIconClickListener", "onCloseIconClick");
        alias("onEndIconClickListener", "onEndIconClick");
        alias("onVideoErrorListener", "onVideoError");
        alias("onPreparedListener", "onPrepared");
        alias("onCompletionListener", "onCompletion");
        alias("playerListener", "onPlayerStateChanged");
        alias("onYouTubePlayerListener", "onReady");
        alias("onPatternLockListener", "onPatternDetected");
        alias("onOTPCompleteListener", "onOTPComplete");
        alias("timerTaskListener", "onTimerTick");
        alias("dialogListener", "onDialogPositive");
        alias("mediaPlayerListener", "onPrepared");
        alias("soundPoolListener", "onSoundLoaded");
        alias("ttsListener", "onSpeechInit");
        alias("datePickerListener", "onDateSet");
        alias("timePickerListener", "onTimeSet");
        alias("notificationListener", "onNotificationClicked");
        alias("rewardedAdListener", "onRewarded");
        alias("adViewListener", "onAdLoaded");
        alias("adListener", "onAdLoaded");
        alias("asyncTaskListener", "onPreExecute");
        alias("childEventListener", "onChildAdded");
        alias("authCompleteListener", "onSignInUserComplete");
        alias("storageListener", "onUploadProgress");
        alias("requestNetworkListener", "onResponse");
        alias("recognitionListener", "onSpeechResult");
        alias("bluetoothConnectionListener", "onConnected");
        alias("locationListener", "onLocationChanged");
        alias("sensorEventListener", "onSensorChanged");
        alias("googleSignInListener", "onGoogleSignInSuccess");
        alias("phoneAuthListener", "onVerificationCompleted");
        alias("fcmListener", "onMessageReceived");
    }

    // =====================================================================
    // Public API
    // =====================================================================

    /** Resolves an alias ({@code onItemClickListener}) to its canonical event. */
    public static String canonical(String eventName) {
        if (eventName == null) {
            return null;
        }
        String mapped = ALIASES.get(eventName);
        return mapped != null ? mapped : eventName;
    }

    /**
     * Returns {@code true} if this generator has a template for the event.
     * Callers should use this before {@link #generate(String, String)} to
     * decide whether to fall back to the default {@code hg.b()} handler.
     */
    public static boolean supports(String eventName) {
        String e = canonical(eventName);
        if (e == null || !EVENTS.containsKey(e)) {
            return false;
        }
        // hg already generates these itself, and hd inlines the result-based ones.
        return !HG_NATIVE.contains(e) && !ACTIVITY_RESULT_EVENTS.contains(e);
    }

    /** {@code true} when hg.b() already generates this event on its own. */
    public static boolean isHandledByHg(String eventName) {
        String e = canonical(eventName);
        return e != null && HG_NATIVE.contains(e);
    }

    /** {@code true} for the events hd inlines into the activity-result switch. */
    public static boolean isActivityResultEvent(String eventName) {
        String e = canonical(eventName);
        return e != null && ACTIVITY_RESULT_EVENTS.contains(e);
    }

    /**
     * Builds the full {@code @Override} method body for a component event.
     *
     * @param eventName event identifier (e.g. {@code "onDateSet"})
     * @param logic     user logic body to embed inside the method
     * @return generated method string, or {@code ""} if eventName is not handled here
     */
    public static String generate(String eventName, String logic) {
        if (!supports(eventName)) {
            return "";
        }
        MethodSpec spec = EVENTS.get(canonical(eventName));
        if (spec == null) {
            return "";
        }
        String body = logic == null ? "" : logic;
        return String.format(spec.signature, body);
    }

    /**
     * Returns the Java import lines required by the generated code for
     * {@code eventName}. Caller should union these into the activity's
     * import list.
     *
     * @return import block (may be empty), never {@code null}
     */
    public static String requiredImports(String eventName) {
        if (!supports(eventName)) {
            return "";
        }
        MethodSpec spec = EVENTS.get(canonical(eventName));
        if (spec == null) {
            return "";
        }
        String imports = FAMILIES.get(spec.family).imports;
        if (imports == null || imports.length() == 0) {
            return "";
        }
        return imports + NL;
    }

    /**
     * Builds the listener-registration snippet for a single event.
     *
     * @param eventName    event identifier
     * @param fieldName    Java field name of the component instance
     * @param listenerBody the generated {@code @Override} method body
     * @return attach code, or {@code ""} when the event needs no registration
     *         (adapter bind, camera/file results, ...)
     */
    public static String attachListener(String eventName, String fieldName, String listenerBody) {
        if (eventName == null || fieldName == null || !supports(eventName)) {
            return "";
        }
        MethodSpec spec = EVENTS.get(canonical(eventName));
        if (spec == null) {
            return "";
        }
        FamilySpec family = FAMILIES.get(spec.family);
        String register = spec.register != null ? spec.register : family.register;
        if (register == null || register.length() == 0) {
            return "";
        }
        if (family.mode == MODE_FRAGMENT) {
            // the generated code is already a fragment (if (...) { ... })
            return String.format(register, fieldName, listenerBody == null ? "" : listenerBody);
        }
        String body = bodyOf(spec, listenerBody);
        // An event with no logic registers nothing: the user adds the listener from his own
        // blocks. Emitting an empty anonymous class only produced dead code
        // (setPositiveButton("OK", new OnClickListener() { ... }) and friends).
        if (isBlank(body)) {
            return "";
        }
        if (family.mode == MODE_BODY) {
            // the template declares its own method signature(s)
            return String.format(register, fieldName, body);
        }
        if (family.mode == MODE_SINGLE) {
            // one setter per event, wrapping only this method
            return String.format(register, fieldName, String.format(spec.signature, body));
        }
        Map<String, String> bodies = new LinkedHashMap<String, String>();
        bodies.put(spec.event, body);
        return String.format(register, fieldName, buildMethods(family, bodies));
    }

    /**
     * Builds ONE registration snippet carrying every configured event of the
     * same listener family. Use this when a widget has more than one event of
     * the same listener (TextWatcher, SeekBar, ViewPager, DrawerLayout,
     * SensorEventListener, ...) so the second setter does not replace the first.
     *
     * @param familyKey family key from {@link #familyOf(String)}
     * @param fieldName Java field name of the component instance
     * @param bodies    event name -> user logic body
     */
    public static String attachListenerFamily(String familyKey, String fieldName, Map<String, String> bodies) {
        FamilySpec family = FAMILIES.get(familyKey);
        if (family == null || fieldName == null) {
            return "";
        }
        Map<String, String> normalised = new LinkedHashMap<String, String>();
        if (bodies != null) {
            for (Map.Entry<String, String> e : bodies.entrySet()) {
                String key = canonical(e.getKey());
                if (key != null) {
                    normalised.put(key, e.getValue() == null ? "" : e.getValue());
                }
            }
        }
        if (family.mode == MODE_FRAGMENT) {
            StringBuilder sb = new StringBuilder();
            String register = family.register;
            for (int i = 0; i < family.methods.size(); i++) {
                MethodSpec m = family.methods.get(i);
                if (!normalised.containsKey(m.event)) {
                    continue;
                }
                if (register == null || register.length() == 0) {
                    register = m.register;
                }
                if (sb.length() > 0) {
                    sb.append(NL);
                }
                sb.append(String.format(m.signature, normalised.get(m.event)));
            }
            if (register == null || register.length() == 0 || sb.length() == 0) {
                return "";
            }
            return String.format(register, fieldName, sb.toString());
        }
        if (family.mode == MODE_SINGLE) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < family.methods.size(); i++) {
                MethodSpec m = family.methods.get(i);
                if (!normalised.containsKey(m.event)) {
                    continue;
                }
                // an event the user left empty gets no listener at all
                if (isBlank(normalised.get(m.event))) {
                    continue;
                }
                String register = m.register != null ? m.register : family.register;
                if (register == null || register.length() == 0) {
                    continue;
                }
                if (sb.length() > 0) {
                    sb.append(NL);
                }
                sb.append(String.format(register, fieldName,
                        String.format(m.signature, normalised.get(m.event))));
            }
            return sb.toString();
        }
        if (family.register == null || family.register.length() == 0) {
            return "";
        }
        if (family.mode == MODE_BODY) {
            // template carries its own signature: use the first configured body
            String body = normalised.isEmpty() ? "" : normalised.values().iterator().next();
            return String.format(family.register, fieldName, body);
        }
        return String.format(family.register, fieldName, buildMethods(family, normalised));
    }

    /**
     * Wires a whole generated methods block (what {@code hg.b(listenerName, field, block)}
     * receives from {@code hd}) into the right listener registration.
     *
     * <p>hg's own 3-arg switch only knows a handful of listener names; this is
     * the fallback for the rest, so the method is not left dangling.</p>
     *
     * @param name         listener name ({@code dialogListener}) or event name
     * @param fieldName    Java field name of the component
     * @param methodsBlock one or more generated methods
     * @return registration code, or {@code ""} when nothing could be wired
     */
    public static String attachListenerBlock(String name, String fieldName, String methodsBlock) {
        if (name == null || fieldName == null || methodsBlock == null || methodsBlock.length() == 0) {
            return "";
        }
        List<String> methods = splitMethods(methodsBlock);
        if (methods.isEmpty()) {
            return "";
        }
        List<FamilySpec> candidates = new ArrayList<FamilySpec>();
        FamilySpec preferred = familyFor(name);
        if (preferred != null) {
            candidates.add(preferred);
            // rewarded ads share one component between two listener families
            if ("rewarded_ad".equals(preferred.key)) {
                FamilySpec full = FAMILIES.get("rewarded_fullscreen");
                if (full != null) {
                    candidates.add(full);
                }
            }
        } else {
            for (int i = 0; i < methods.size(); i++) {
                FamilySpec f = familyOwning(methodName(methods.get(i)));
                if (f != null && !candidates.contains(f)) {
                    candidates.add(f);
                }
            }
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < candidates.size(); i++) {
            String wired = wireFamily(candidates.get(i), fieldName, methods);
            if (wired.length() > 0) {
                if (out.length() > 0) {
                    out.append(NL);
                }
                out.append(wired);
            }
        }
        return out.toString();
    }

    /** Family behind a listener name ({@code dialogListener}) or an event name. */
    public static FamilySpec familyFor(String name) {
        String canon = canonical(name);
        if (canon == null) {
            return null;
        }
        MethodSpec spec = EVENTS.get(canon);
        return spec == null ? null : FAMILIES.get(spec.family);
    }

    private static FamilySpec familyOwning(String methodName) {
        if (methodName == null) {
            return null;
        }
        for (FamilySpec f : FAMILIES.values()) {
            for (int i = 0; i < f.methods.size(); i++) {
                if (methodName.equals(methodNameOf(f.methods.get(i)))) {
                    return f;
                }
            }
        }
        return null;
    }

    /**
     * Firebase Auth / Storage ke liye SW-style wrapper.
     *
     * hg in events ke liye raw callback method banata hai — method ka naam event ka naam nahi,
     * listener interface ka callback naam hota hai:
     *   onCreateUserComplete  -> onComplete(Task<AuthResult> _param1)
     *   onUploadProgress      -> onProgress(UploadTask.TaskSnapshot _param1)
     *   onUploadSuccess       -> onSuccess(UploadTask.TaskSnapshot _param1)
     *   onDeleteSuccess       -> onSuccess(Object _param1)
     *   onFailure             -> onFailure(Exception _param1)
     *
     * Pehle yahan method ko event naam ("onCreateUserComplete") se dhoondha jaata tha, jo kabhi
     * match nahi hota tha — isliye poora Auth/Storage event code chup-chaap drop ho jata tha
     * aur hg ke declare kiye listener fields (`_auth_create_user_listener` etc.) kabhi assign
     * hi nahi hote the. Ab match callback signature se hota hai aur user ka method seedha
     * listener assignment ke andar jaata hai (SW style):
     *
     *   _auth_create_user_listener = new OnCompleteListener<AuthResult>() { &lt;method&gt; };
     */
    private static String buildFirebaseWrapper(FamilySpec family, String fieldName, List<String> methods) {
        StringBuilder out = new StringBuilder();
        boolean[] used = new boolean[methods.size()];
        for (int i = 0; i < family.methods.size(); i++) {
            MethodSpec m = family.methods.get(i);
            String[] callback = firebaseCallback(family.key, m.event);
            if (callback == null) {
                continue;
            }
            String found = takeCallbackMethod(methods, used, callback[0], callback[1]);
            if (found == null) {
                continue;
            }
            String suffix = firebaseListenerSuffix(family.key, m.event);
            String type = firebaseListenerType(family.key, m.event);
            if (suffix == null || type == null) {
                continue;
            }
            if (out.length() > 0) {
                out.append(NL).append(NL);
            }
            out.append("_").append(fieldName).append(suffix)
                    .append(" = new ").append(type).append("() {").append(NL)
                    .append(found).append(NL)
                    .append("};");
        }
        return out.toString();
    }

    /**
     * Generated callback method ka naam aur declaration prefix (naam + parameter list ka shuru).
     * Prefix se ek hi callback naam ke overloads alag hote hain: onSuccess(UploadTask.TaskSnapshot)
     * vs onSuccess(FileDownloadTask.TaskSnapshot) vs onSuccess(Object), aur
     * onComplete(Task&lt;AuthResult&gt;) vs onComplete(Task&lt;Void&gt;).
     */
    private static String[] firebaseCallback(String familyKey, String event) {
        if ("firebase_auth".equals(familyKey)) {
            if ("onCreateUserComplete".equals(event) || "onSignInUserComplete".equals(event)) {
                return new String[]{"onComplete", "onComplete(Task<AuthResult>"};
            }
            if ("onResetPasswordEmailSent".equals(event)) {
                return new String[]{"onComplete", "onComplete(Task<Void>"};
            }
            return null;
        }
        if ("firebase_storage".equals(familyKey)) {
            if ("onUploadProgress".equals(event)) {
                return new String[]{"onProgress", "onProgress(UploadTask.TaskSnapshot"};
            }
            if ("onDownloadProgress".equals(event)) {
                return new String[]{"onProgress", "onProgress(FileDownloadTask.TaskSnapshot"};
            }
            if ("onUploadSuccess".equals(event)) {
                return new String[]{"onSuccess", "onSuccess(UploadTask.TaskSnapshot"};
            }
            if ("onDownloadSuccess".equals(event)) {
                return new String[]{"onSuccess", "onSuccess(FileDownloadTask.TaskSnapshot"};
            }
            if ("onDeleteSuccess".equals(event)) {
                return new String[]{"onSuccess", "onSuccess(Object"};
            }
            if ("onFailure".equals(event)) {
                return new String[]{"onFailure", "onFailure(Exception"};
            }
            return null;
        }
        return null;
    }

    /** hg ke declare kiye listener field ka suffix ({@code _<id><suffix>}). */
    private static String firebaseListenerSuffix(String familyKey, String event) {
        if ("firebase_auth".equals(familyKey)) {
            if ("onCreateUserComplete".equals(event)) {
                return "_create_user_listener";
            }
            if ("onSignInUserComplete".equals(event)) {
                return "_sign_in_listener";
            }
            if ("onResetPasswordEmailSent".equals(event)) {
                return "_reset_password_listener";
            }
            return null;
        }
        if ("firebase_storage".equals(familyKey)) {
            if ("onUploadProgress".equals(event)) {
                return "_upload_progress_listener";
            }
            if ("onDownloadProgress".equals(event)) {
                return "_download_progress_listener";
            }
            if ("onUploadSuccess".equals(event)) {
                return "_upload_success_listener";
            }
            if ("onDownloadSuccess".equals(event)) {
                return "_download_success_listener";
            }
            if ("onDeleteSuccess".equals(event)) {
                return "_delete_success_listener";
            }
            if ("onFailure".equals(event)) {
                return "_failure_listener";
            }
            return null;
        }
        return null;
    }

    /** Listener interface jo hg us field ke liye declare karta hai. */
    private static String firebaseListenerType(String familyKey, String event) {
        if ("firebase_auth".equals(familyKey)) {
            if ("onResetPasswordEmailSent".equals(event)) {
                return "OnCompleteListener<Void>";
            }
            return "OnCompleteListener<AuthResult>";
        }
        if ("firebase_storage".equals(familyKey)) {
            if ("onUploadProgress".equals(event)) {
                return "OnProgressListener<UploadTask.TaskSnapshot>";
            }
            if ("onDownloadProgress".equals(event)) {
                return "OnProgressListener<FileDownloadTask.TaskSnapshot>";
            }
            if ("onUploadSuccess".equals(event)) {
                return "OnSuccessListener<UploadTask.TaskSnapshot>";
            }
            if ("onDownloadSuccess".equals(event)) {
                return "OnSuccessListener<FileDownloadTask.TaskSnapshot>";
            }
            if ("onDeleteSuccess".equals(event)) {
                return "OnSuccessListener";
            }
            if ("onFailure".equals(event)) {
                return "OnFailureListener";
            }
            return null;
        }
        return null;
    }

    /**
     * Agla aisa method jo callback naam aur declaration prefix se match kare. Overloads
     * (onSuccess(UploadTask.TaskSnapshot) / onSuccess(Object)) isi se alag hote hain, isliye
     * sirf naam se match karna galat method utha leta hai.
     */
    private static String takeCallbackMethod(List<String> methods, boolean[] used,
                                             String name, String declarationPrefix) {
        for (int i = 0; i < methods.size(); i++) {
            if (used[i]) {
                continue;
            }
            String method = methods.get(i);
            if (!name.equals(methodName(method))) {
                continue;
            }
            if (declarationPrefix != null && method.indexOf(declarationPrefix) < 0) {
                continue;
            }
            used[i] = true;
            return method;
        }
        return null;
    }

    private static String wireFamily(FamilySpec family, String fieldName, List<String> methods) {
        // Firebase Auth / Storage: SW-style. hg already declares the listener fields
        // (private OnCompleteListener<AuthResult> _<id>_sign_in_listener; etc.) and the
        // blocks attach them, par koi unhe ASSIGN nahi karta tha aur event methods bhi
        // call nahi hote the. Yahan dono cheezein generate hoti hain.
        if (family != null && ("firebase_auth".equals(family.key) || "firebase_storage".equals(family.key))) {
            return buildFirebaseWrapper(family, fieldName, methods);
        }
        if (family.mode == MODE_BODY || family.mode == MODE_FRAGMENT) {
            // these registers declare their own signatures; nothing to wrap here
            return "";
        }
        if (family.mode == MODE_SINGLE) {
            StringBuilder out = new StringBuilder();
            boolean[] used = new boolean[methods.size()];
            for (int i = 0; i < family.methods.size(); i++) {
                MethodSpec m = family.methods.get(i);
                String found = takeMethod(methods, used, methodNameOf(m));
                if (found == null) {
                    continue;
                }
                // empty method body: the block was added but nothing is inside it, so do not
                // register a listener that does nothing (that is what put OK/CANCEL and the
                // empty dismiss/cancel listeners into every dialog)
                if (isBlank(bodyOf(found))) {
                    continue;
                }
                String register = m.register != null ? m.register : family.register;
                if (register == null || register.length() == 0) {
                    continue;
                }
                if (out.length() > 0) {
                    out.append(NL);
                }
                out.append(String.format(register, fieldName, found));
            }
            return out.toString();
        }
        if (family.register == null || family.register.length() == 0) {
            // firebase_auth / firebase_storage jaise families ka koi listener template nahi hai
            // (register = ""). Pehle yahan "" return hota tha, isliye Auth/Storage ke event
            // blocks chup-chaap drop ho jate the aur code generate nahi hota tha.
            // Ab user ke add kiye hue methods seedha class body me emit hote hain.
            StringBuilder plain = new StringBuilder();
            boolean[] usedPlain = new boolean[methods.size()];
            for (int i = 0; i < family.methods.size(); i++) {
                MethodSpec m = family.methods.get(i);
                String foundPlain = takeMethod(methods, usedPlain, methodNameOf(m));
                if (foundPlain == null) {
                    continue;
                }
                if (plain.length() > 0) {
                    plain.append(NL);
                }
                plain.append(foundPlain);
            }
            return plain.toString();
        }
        StringBuilder body = new StringBuilder();
        boolean any = false;
        boolean[] used = new boolean[methods.size()];
        for (int i = 0; i < family.methods.size(); i++) {
            MethodSpec m = family.methods.get(i);
            String found = takeMethod(methods, used, methodNameOf(m));
            if (found == null && m.stub == null) {
                continue;
            }
            if (body.length() > 0) {
                body.append(NL);
            }
            body.append(found != null ? found : String.format(m.signature, m.stub));
            any = true;
        }
        return any ? String.format(family.register, fieldName, body.toString()) : "";
    }

    /** Takes the next unconsumed method with this name (dialog has two onClick methods). */
    private static String takeMethod(List<String> methods, boolean[] used, String name) {
        if (name == null) {
            return null;
        }
        for (int i = 0; i < methods.size(); i++) {
            if (!used[i] && name.equals(methodName(methods.get(i)))) {
                used[i] = true;
                return methods.get(i);
            }
        }
        return null;
    }

    private static String findMethod(List<String> methods, String name) {
        if (name == null) {
            return null;
        }
        for (int i = 0; i < methods.size(); i++) {
            if (name.equals(methodName(methods.get(i)))) {
                return methods.get(i);
            }
        }
        return null;
    }

    /** Java method name of a generated method's declaration line. */
    private static String methodNameOf(MethodSpec spec) {
        return methodName(spec.signature);
    }

    private static String methodName(String method) {
        if (method == null) {
            return null;
        }
        int paren = method.indexOf('(');
        if (paren < 0) {
            return null;
        }
        int i = paren - 1;
        while (i >= 0 && Character.isWhitespace(method.charAt(i))) {
            i--;
        }
        int end = i + 1;
        while (i >= 0 && (Character.isJavaIdentifierPart(method.charAt(i)))) {
            i--;
        }
        return method.substring(i + 1, end);
    }

    /** Splits a methods block into individual full methods (brace matched). */
    private static List<String> splitMethods(String block) {
        List<String> out = new ArrayList<String>();
        int i = 0;
        int n = block.length();
        while (i < n) {
            int at = block.indexOf("@Override", i);
            int pub = block.indexOf("public ", i);
            int pro = block.indexOf("protected ", i);
            int start = -1;
            if (at >= 0) start = at;
            if (pub >= 0 && (start < 0 || pub < start)) start = pub;
            if (pro >= 0 && (start < 0 || pro < start)) start = pro;
            if (start < 0) {
                break;
            }
            int brace = block.indexOf('{', start);
            if (brace < 0) {
                break;
            }
            int depth = 0;
            int end = -1;
            for (int j = brace; j < n; j++) {
                char c = block.charAt(j);
                if (c == '{') {
                    depth++;
                } else if (c == '}') {
                    depth--;
                    if (depth == 0) {
                        end = j;
                        break;
                    }
                }
            }
            if (end < 0) {
                break;
            }
            out.add(block.substring(start, end + 1).trim());
            i = end + 1;
        }
        return out;
    }

    /** Family key of an event (used with {@link #attachListenerFamily}). */
    public static String familyOf(String eventName) {
        MethodSpec spec = EVENTS.get(canonical(eventName));
        return spec == null ? "" : spec.family;
    }

    /** Events this generator is responsible for (hg does not generate them). */
    public static List<String> allEvents() {
        List<String> out = new ArrayList<String>();
        for (String e : EVENTS.keySet()) {
            if (supports(e)) {
                out.add(e);
            }
        }
        return Collections.unmodifiableList(out);
    }

    /** The whole table, including the events hg generates itself. */
    public static List<String> allTemplates() {
        return Collections.unmodifiableList(new ArrayList<String>(EVENTS.keySet()));
    }

    /** Every alias accepted by {@link #canonical(String)}. */
    public static Set<String> aliases() {
        return Collections.unmodifiableSet(new LinkedHashSet<String>(ALIASES.keySet()));
    }

    /**
     * Events whose listener lives in a third-party / app-internal wrapper.
     * Confirm the signature against the library version pinned in the project.
     */
    public static Set<String> needsVerification() {
        Set<String> out = new LinkedHashSet<String>();
        for (String e : NEEDS_VERIFY) {
            if (supports(e)) {
                out.add(e);
            }
        }
        return Collections.unmodifiableSet(out);
    }

    // =====================================================================
    // Internals
    // =====================================================================

    /** True when a user-logic body has nothing in it (only whitespace / comments). */
    private static boolean isBlank(String body) {
        if (body == null) {
            return true;
        }
        String t = body.trim();
        if (t.length() == 0) {
            return true;
        }
        // a body made only of comment lines does nothing either
        String[] lines = t.split("\\r?\\n");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.length() > 0 && !line.startsWith("//")) {
                return false;
            }
        }
        return true;
    }

    private static String buildMethods(FamilySpec family, Map<String, String> bodies) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < family.methods.size(); i++) {
            MethodSpec m = family.methods.get(i);
            String body = bodies.containsKey(m.event) ? bodies.get(m.event) : m.stub;
            if (i > 0) {
                sb.append(NL);
            }
            sb.append(String.format(m.signature, body));
        }
        return sb.toString();
    }

    /**
     * Recovers the user logic from an already generated method by cutting the
     * template's fixed prefix/suffix. This keeps the template's own unpacking
     * lines (final int _y = _year; ...) from being emitted twice.
     */
    private static String bodyOf(MethodSpec spec, String generated) {
        if (generated == null || generated.length() == 0) {
            return "";
        }
        String sig = spec.signature;
        int at = sig.indexOf("%s");
        if (at < 0) {
            return generated;
        }
        String prefix = sig.substring(0, at);
        String suffix = sig.substring(at + 2);
        if (generated.length() >= prefix.length() + suffix.length()
                && generated.startsWith(prefix) && generated.endsWith(suffix)) {
            return generated.substring(prefix.length(), generated.length() - suffix.length());
        }
        return bodyOf(generated);
    }

    /** Extracts the body of a generated method (text between the outer braces). */
    private static String bodyOf(String method) {
        if (method == null || method.length() == 0) {
            return "";
        }
        int open = method.indexOf('{');
        int close = method.lastIndexOf('}');
        if (open < 0 || close <= open) {
            return method;
        }
        String body = method.substring(open + 1, close);
        if (body.startsWith(NL)) {
            body = body.substring(NL.length());
        } else if (body.startsWith("\n")) {
            body = body.substring(1);
        }
        if (body.endsWith(NL)) {
            body = body.substring(0, body.length() - NL.length());
        } else if (body.endsWith("\n")) {
            body = body.substring(0, body.length() - 1);
        }
        return body;
    }
}
