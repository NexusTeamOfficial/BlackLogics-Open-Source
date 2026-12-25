package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

import java.util.ArrayList;
import java.util.List;

import android.content.Context;
import android.content.res.Resources;

public class ex {
    
    /**
     * Activity-level events available in Add Event (SWP / BlackLogics style).
     * initializeLogic is always injected separately in LogicListFragment.
     * Imports is a special activity event for import statements (not a lifecycle method).
     */
    public static final String[] f126a = {
            // Special (non-lifecycle)
            "Imports",
            // Core lifecycle
            "onBackPressed",
            "onPostCreate",
            "onStart",
            "onResume",
            "onPause",
            "onStop",
            "onDestroy",
            // Results / permissions / config
            "onActivityResult",
            "onRequestPermissionsResult",
            "onConfigurationChanged",
            "onSaveInstanceState",
            "onRestoreInstanceState",
            "onNewIntent",
            // Menu
            "onCreateOptionsMenu",
            "onOptionsItemSelected",
            "onCreateContextMenu",
            "onContextItemSelected",
            // Memory
            "onTrimMemory",
            "onLowMemory"
    };
    
    public static String[] a() {
        return f126a;
    }
    
    public static String[] a(hc hcVar) {
        if (hcVar == null) return new String[0];
        ArrayList arrayList = new ArrayList();

        // ---- Universal View click / touch / focus (SWP-style) ----
        // Available on all View types so users can attach logic to any widget.
        // display-only widgets do not take click / touch / focus events
        // list widgets have their own events (adapter bind / item click), generic click is noise
        boolean isListWidget = hcVar.a("RecyclerView") || hcVar.a("ListView")
                || hcVar.a("GridView") || hcVar.a("ExpandableListView");
        boolean interactive = !isListWidget
                && !(hcVar.b("Space") || hcVar.b("MaterialDivider") || hcVar.b("TabItem")
                || hcVar.b("Guideline") || hcVar.b("Barrier") || hcVar.b("Flow") || hcVar.b("Group")
                || hcVar.b("AnalogClock") || hcVar.b("DigitalClock") || hcVar.b("Chronometer")
                || hcVar.b("ProgressBar") || hcVar.b("LinearProgressIndicator")
                || hcVar.b("CircularProgressIndicator") || hcVar.b("ContentLoadingProgressBar"));
        if (isListWidget) {
            // adapter bind + item events come from the adapter, not from setOnClickListener
            if (!arrayList.contains("onBindCustomView")) arrayList.add("onBindCustomView");
            if (!arrayList.contains("onItemClicked")) arrayList.add("onItemClicked");
            if (!arrayList.contains("onItemLongClicked")) arrayList.add("onItemLongClicked");
        }
        if (hcVar.a("View") && interactive) {
            if (!arrayList.contains("onClick")) arrayList.add("onClick");
            if (!arrayList.contains("onLongClick")) arrayList.add("onLongClick");
            if (!arrayList.contains("onTouch")) arrayList.add("onTouch");
            if (!arrayList.contains("onFocusChange")) arrayList.add("onFocusChange");
        }
        if (hcVar.a("Clickable") && interactive) {
            if (!arrayList.contains("onClick")) arrayList.add("onClick");
            if (!arrayList.contains("onLongClick")) arrayList.add("onLongClick");
        }

        if (hcVar.a("EditText")) {
            arrayList.add("onTextChanged");
            arrayList.add("beforeTextChanged");
            arrayList.add("afterTextChanged");
            arrayList.add("onEditorAction");
        }
        if (hcVar.a("CompoundButton")) {
            arrayList.add("onCheckedChange");
        }
        if (hcVar.a("RangeSlider")) {
            arrayList.add("onRangeSliderValueChange");
        }
        if (hcVar.a("ChipGroup")) {
            arrayList.add("onChipChecked");
        }
        if (hcVar.a("MaterialButtonToggleGroup") || hcVar.a("SegmentedButton")) {
            arrayList.add("onButtonChecked");
        }
        if (hcVar.b("SeekBar") || hcVar.a("Slider")) {
            arrayList.add("onProgressChanged");
            arrayList.add("onStartTrackingTouch");
            arrayList.add("onStopTrackingTouch");
        }
        if (hcVar.a("Spinner")) {
            arrayList.add("onItemSelected");
            arrayList.add("onNothingSelected");
            // Spinner with a customView (dropdown item layout) gets the same adapter-bind spec as
            // ListView — hf#l() emits the BaseAdapter + setAdapter for it.
            if (!arrayList.contains("onBindCustomView")) arrayList.add("onBindCustomView");
        }
        if (hcVar.a("ListView") || hcVar.a("GridView") || hcVar.a("ExpandableListView")) {
            arrayList.add("onItemClicked");
            arrayList.add("onItemLongClicked");
            arrayList.add("onBindCustomView");
        }
        // RecyclerView: same logical events; codegen uses adapter onBind (not AdapterView)
        if (hcVar.a("RecyclerView")) {
            arrayList.add("onItemClicked");
            arrayList.add("onItemLongClicked");
            arrayList.add("onBindCustomView");
            arrayList.add("onScrolled");
            arrayList.add("onScrollStateChanged");
        }
        if (hcVar.a("WebView")) {
            arrayList.add("onPageStarted");
            arrayList.add("onPageFinished");
            arrayList.add("shouldOverrideUrlLoading");
            arrayList.add("onReceivedError");
            arrayList.add("onWebProgressChanged");
            arrayList.add("onReceivedTitle");
        }
        if (hcVar.a("CalendarView") || hcVar.a("DatePicker")) {
            arrayList.add("onDateChange");
        }
        if (hcVar.a("MapView")) {
            arrayList.add("onMapReady");
            arrayList.add("onMarkerClicked");
        }
        // ---- Material / new widgets ----
        if (hcVar.a("BottomNavigationView")) {
            arrayList.add("onNavigationItemSelected");
        }
        if (hcVar.a("TabLayout")) {
            arrayList.add("onTabSelected");
            arrayList.add("onTabUnselected");
            arrayList.add("onTabReselected");
        }
        if (hcVar.a("SwipeRefreshLayout")) {
            arrayList.add("onRefresh");
        }
        if (hcVar.a("ViewPager") || hcVar.a("ViewPager2")) {
            arrayList.add("onPageSelected");
            arrayList.add("onPageScrolled");
            arrayList.add("onPageScrollStateChanged");
        }
        if (hcVar.a("SearchView")) {
            arrayList.add("onQueryTextSubmit");
            arrayList.add("onQueryTextChange");
        }
        if (hcVar.a("NavigationView")) {
            arrayList.add("onNavigationItemSelected");
        }
        if (hcVar.a("MaterialToolbar") || hcVar.a("Toolbar")) {
            if (!arrayList.contains("onClick")) arrayList.add("onClick");
        }
        if (hcVar.a("TimePicker")) {
            arrayList.add("onTimeChanged");
        }
        if (hcVar.a("RadioGroup")) {
            arrayList.add("onRadioCheckedChanged");
        }
        if (hcVar.a("ScrollView") || hcVar.a("NestedScrollView") || hcVar.a("HorizontalScrollView")) {
            arrayList.add("onScrollChange");
        }
        // ---- Extended / 3rd-party widgets ----
        if (hcVar.a("LottieAnimationView")) {
            arrayList.add("onAnimationStart");
            arrayList.add("onAnimationEnd");
            arrayList.add("onAnimationCancel");
            arrayList.add("onAnimationRepeat");
        }
        if (hcVar.a("YouTubePlayerView")) {
            arrayList.add("onReady");
            arrayList.add("onStateChange");
            arrayList.add("onYouTubeError");
            arrayList.add("onPlaybackQualityChange");
        }
        if (hcVar.a("PatternLockView")) {
            arrayList.add("onPatternDetected");
            arrayList.add("onPatternStart");
            arrayList.add("onPatternCleared");
        }
        if (hcVar.a("OTPView") || hcVar.a("PinView")) {
            arrayList.add("onOTPComplete");
            arrayList.add("onTextChanged");
        }
        if (hcVar.a("CodeView")) {
            if (!arrayList.contains("onClick")) arrayList.add("onClick");
        }
        if (hcVar.a("PlayerView") || hcVar.a("ExoPlayerView")) {
            arrayList.add("onPlayerStateChanged");
            arrayList.add("onIsPlayingChanged");
        }
        if (hcVar.a("RatingBar")) {
            arrayList.add("onRatingChanged");
        }
        if (hcVar.a("NumberPicker")) {
            arrayList.add("onValueChange");
        }
        if (hcVar.a("VideoView")) {
            arrayList.add("onPrepared");
            arrayList.add("onCompletion");
            arrayList.add("onVideoError");
        }
        if (hcVar.a("Chronometer")) {
            arrayList.add("onChronometerTick");
        }
        if (hcVar.a("MaterialCalendarView") || hcVar.a("CalendarView")) {
            if (!arrayList.contains("onDateChange")) arrayList.add("onDateChange");
        }
        if (hcVar.a("CircularProgressIndicator") || hcVar.a("LinearProgressIndicator")) {
            // no special events beyond View
        }
        if (hcVar.a("DrawerLayout")) {
            arrayList.add("onDrawerOpened");
            arrayList.add("onDrawerClosed");
            arrayList.add("onDrawerSlide");
        }
        if (hcVar.a("AppBarLayout")) {
            arrayList.add("onOffsetChanged");
        }
        if (hcVar.a("Chip") || hcVar.a("InputChip") || hcVar.a("FilterChip") || hcVar.a("SuggestionChip")) {
            if (!arrayList.contains("onCheckedChange")) arrayList.add("onCheckedChange");
            if (!arrayList.contains("onClick")) arrayList.add("onClick");
        }
        if (hcVar.a("ExtendedFloatingActionButton") || hcVar.a("FloatingActionButton")) {
            if (!arrayList.contains("onClick")) arrayList.add("onClick");
        }
        if (hcVar.a("SignInButton")) {
            if (!arrayList.contains("onClick")) arrayList.add("onClick");
        }
        if (hcVar.a("AutoCompleteTextView") || hcVar.a("MultiAutoCompleteTextView")) {
            if (!arrayList.contains("onItemSelected")) arrayList.add("onItemSelected");
            if (!arrayList.contains("onItemClicked")) arrayList.add("onItemClicked");
            if (!arrayList.contains("onTextChanged")) arrayList.add("onTextChanged");
        }
        if (hcVar.a("CheckedTextView")) {
            if (!arrayList.contains("onClick")) arrayList.add("onClick");
        }
        if (hcVar.a("ExpandableListView")) {
            arrayList.add("onGroupClick");
            arrayList.add("onChildClick");
            arrayList.add("onGroupExpand");
            arrayList.add("onGroupCollapse");
        }
        // ---- extra widget-specific events (listener wiring added in hg.b) ----
        if (hcVar.a("MaterialToolbar") || hcVar.a("Toolbar") || hcVar.a("BottomAppBar")) {
            arrayList.add("onNavigationClick");
            arrayList.add("onMenuItemClick");
        }
        if (hcVar.a("Chip")) {
            arrayList.add("onCloseIconClick");
        }
        if (hcVar.a("TextInputLayout")) {
            arrayList.add("onEndIconClick");
        }
        if (hcVar.a("SearchView")) {
            arrayList.add("onSearchClose");
        }
        // ---- AdView (banner): same AdListener events as InterstitialAd ----
        if (hcVar.a("AdView")) {
            arrayList.add("onAdLoaded");
            arrayList.add("onAdFailedToLoad");
            arrayList.add("onAdOpened");
            arrayList.add("onAdClicked");
            arrayList.add("onAdClosed");
            arrayList.add("onAdImpression");
        }
        // strict: widgets get their own events only — listeners.json templates were showing
        // up on every widget (RecyclerView pe ScreenRecord/GetWebCode ...).
        addCustomEvents(arrayList, hcVar, true);
        return dedupe(arrayList);
    }
    

    /** Removes duplicates while keeping the order (events were listed twice). */
    private static String[] dedupe(java.util.ArrayList arrayList) {
        java.util.LinkedHashSet<String> set = new java.util.LinkedHashSet<String>();
        for (int i = 0; i < arrayList.size(); i++) {
            Object o = arrayList.get(i);
            if (o != null) set.add(String.valueOf(o));
        }
        return set.toArray(new String[set.size()]);
    }

    /**
     * Custom events from events.json (EventManager) whose {@code var} matches this class name.
     * This is what makes user-defined component listeners show up for a widget/component.
     */
    private static void addCustomEvents(java.util.ArrayList arrayList, hc hcVar) {
        addCustomEvents(arrayList, hcVar, false);
    }

    /**
     * @param strict true for components: only events.json entries whose {@code var} matches —
     *               listeners.json templates are widget listeners and must not show up on a
     *               component (they used to appear on every component).
     */
    private static void addCustomEvents(java.util.ArrayList arrayList, hc hcVar, boolean strict) {
        try {
            String key = hcVar == null ? "" : hcVar.a();
            java.util.List<com.nexusteam.internal.beans.CustomEventBean> list =
                    com.nexusteam.internal.manager.EventManager.getInstance().getEventsForVar(key);
            for (int i = 0; i < list.size(); i++) {
                com.nexusteam.internal.beans.CustomEventBean b = list.get(i);
                if (b == null || b.name == null || b.name.length() == 0) continue;
                if (strict) {
                    // components: only events.json entries that name this var
                    String v = b.var == null ? "" : b.var.trim();
                    if (v.length() == 0 || !v.equalsIgnoreCase(key)) continue;
                }
                if (!arrayList.contains(b.name)) arrayList.add(b.name);
            }
        } catch (Throwable ignored) {
        }
    }

    /** Custom listener groups (events.json "listener") for this class name. */
    private static void addCustomListeners(java.util.ArrayList arrayList, hc hcVar) {
        try {
            java.util.List<com.nexusteam.internal.beans.CustomEventBean> list =
                    com.nexusteam.internal.manager.EventManager.getInstance()
                            .getEventsForVar(hcVar == null ? "" : hcVar.a());
            for (int i = 0; i < list.size(); i++) {
                com.nexusteam.internal.beans.CustomEventBean b = list.get(i);
                if (b == null || b.listener == null || b.listener.length() == 0) continue;
                if (!arrayList.contains(b.listener)) arrayList.add(b.listener);
            }
        } catch (Throwable ignored) {
        }
    }

    public static String[] b(hc hcVar) {
        if (hcVar == null) return new String[0];
    ArrayList arrayList = new ArrayList();

    if (hcVar.a("ObjectAnimator")) {
        arrayList.add("onAnimationStart");
        arrayList.add("onAnimationEnd");
        arrayList.add("onAnimationCancel");
    }
    if (hcVar.a("FirebaseDB")) {
        arrayList.add("onChildAdded");
        arrayList.add("onChildChanged");
        arrayList.add("onChildMoved");
        arrayList.add("onChildRemoved");
        arrayList.add("onCancelled");
        arrayList.add("onDataChanged");
        arrayList.add("onDataCancelled");
    }
    if (hcVar.a("FirebaseAuth")) {
        arrayList.add("onCreateUserComplete");
        arrayList.add("onSignInUserComplete");
        arrayList.add("onSignInAnonymouslyComplete");
        arrayList.add("onResetPasswordEmailSent");
        arrayList.add("onCreateUserFailed");
        arrayList.add("onSignInFailed");
        arrayList.add("onResetPasswordFailed");
        arrayList.add("onAuthStateChanged");
        arrayList.add("onIdTokenChanged");
        arrayList.add("onEmailVerificationSent");
        arrayList.add("onUpdateEmailComplete");
        arrayList.add("onUpdatePasswordComplete");
        arrayList.add("onProfileUpdated");
        arrayList.add("onUserDeleted");
    }
    if (hcVar.a("Gyroscope")) {
        arrayList.add("onSensorChanged");
    }
    if (hcVar.a("InterstitialAd")) {
        arrayList.add("onAdLoaded");
        arrayList.add("onAdFailedToLoad");
        arrayList.add("onAdOpened");
        arrayList.add("onAdClosed");
        arrayList.add("onAdImpression");
    }
    if (hcVar.a("FirebaseStorage")) {
        arrayList.add("onUploadProgress");
        arrayList.add("onDownloadProgress");
        arrayList.add("onUploadSuccess");
        arrayList.add("onDownloadSuccess");
        arrayList.add("onDeleteSuccess");
        arrayList.add("onUploadFailed");
        arrayList.add("onDownloadFailed");
        arrayList.add("onDeleteFailed");
        arrayList.add("onFailure");
    }
    if (hcVar.a("Camera")) {
        arrayList.add("onPictureTaken");
        arrayList.add("onPictureTakenCancel");
    }
    if (hcVar.a("FilePicker")) {
        arrayList.add("onFilesPicked");
        arrayList.add("onFilesPickedCancel");
    }
    if (hcVar.a("RequestNetwork")) {
        arrayList.add("onResponse");
        arrayList.add("onErrorResponse");
    }
    if (hcVar.a("SpeechToText")) {
        arrayList.add("onSpeechResult");
        arrayList.add("onSpeechError");
    }
    if (hcVar.a("BluetoothConnect")) {
        arrayList.add("onConnected");
        arrayList.add("onDataReceived");
        arrayList.add("onDataSent");
        arrayList.add("onConnectionError");
        arrayList.add("onConnectionStopped");
    }
    if (hcVar.a("LocationManager")) {
        arrayList.add("onLocationChanged");
    }
    if (hcVar.a("FragmentAdapter")) {
        arrayList.add("getCount");
        arrayList.add("getItem");
        arrayList.add("getPageTitle");
    }

    // ===== NEW — missing events =====

    if (hcVar.a("Timer")) {
        arrayList.add("onTimerTick");
    }

    if (hcVar.a("Dialog")) {
        arrayList.add("onDialogPositive");
        arrayList.add("onDialogNegative");
        arrayList.add("onDialogDismiss");
    }

    if (hcVar.a("MediaPlayer")) {
        arrayList.add("onPrepared");
        arrayList.add("onCompletion");
        arrayList.add("onBufferingUpdate");
        arrayList.add("onMediaError");
        arrayList.add("onSeekComplete");
    }

    if (hcVar.a("SoundPool")) {
        arrayList.add("onSoundLoaded");
    }

    if (hcVar.a("TextToSpeech")) {
        arrayList.add("onSpeechInit");
        arrayList.add("onSpeechDone");
    }

    if (hcVar.a("ProgressDialog")) {
        arrayList.add("onDialogDismiss");
        arrayList.add("onDialogCancel");
    }

    if (hcVar.a("DatePickerDialog")) {
        arrayList.add("onDateSet");
    }

    if (hcVar.a("TimePickerDialog")) {
        arrayList.add("onTimeSet");
    }

    if (hcVar.a("Notification")) {
        arrayList.add("onNotificationClicked");
        arrayList.add("onNotificationDismissed");
    }

    if (hcVar.a("RewardedVideoAd")) {
        arrayList.add("onRewarded");
        arrayList.add("onRewardedVideoAdLoaded");
        arrayList.add("onRewardedVideoAdFailedToLoad");
        arrayList.add("onRewardedVideoAdOpened");
        arrayList.add("onRewardedVideoAdClosed");
        arrayList.add("onRewardedVideoAdStarted");
        arrayList.add("onRewardedVideoAdCompleted");
    }

    if (hcVar.a("FirebasePhoneAuth")) {
        arrayList.add("onVerificationCompleted");
        arrayList.add("onVerificationFailed");
        arrayList.add("onCodeSent");
        arrayList.add("onCodeAutoRetrievalTimeout");
        arrayList.add("onPhoneSignInSuccess");
        arrayList.add("onPhoneSignInFailed");
    }

    if (hcVar.a("FirebaseCloudMessage")) {
        arrayList.add("onMessageReceived");
        arrayList.add("onNewToken");
        arrayList.add("onMessageSent");
        arrayList.add("onSendError");
    }

    if (hcVar.a("FirebaseGoogleLogin")) {
        arrayList.add("onGoogleSignInSuccess");
        arrayList.add("onGoogleSignInFailed");
    }

    if (hcVar.a("AsyncTask")) {
        arrayList.add("onPreExecute");
        arrayList.add("onPostExecute");
        arrayList.add("onProgressUpdate");
        arrayList.add("onBackground");
    }

    addCustomEvents(arrayList, hcVar, true);
    return dedupe(arrayList);
}
    
    public static String[] c(hc hcVar) {
        if (hcVar == null) return new String[0];
        ArrayList arrayList = new ArrayList();
        // Wahi rule jo ex.a(hc) (Add Event list) me hai: display-only widgets pe click / touch /
        // focus events offered nahi hote, isliye codegen me bhi unke listener wrappers nahi banne
        // chahiye (Space, ProgressBar, Divider, Chronometer, Group/Barrier/Guideline ...).
        // List widgets ke apne events (adapter / item click) neeche alag se add hote hain.
        boolean isListWidget = hcVar.a("RecyclerView") || hcVar.a("ListView")
                || hcVar.a("GridView") || hcVar.a("ExpandableListView");
        boolean interactive = !isListWidget
                && !(hcVar.b("Space") || hcVar.b("MaterialDivider") || hcVar.b("TabItem")
                || hcVar.b("Guideline") || hcVar.b("Barrier") || hcVar.b("Flow") || hcVar.b("Group")
                || hcVar.b("AnalogClock") || hcVar.b("DigitalClock") || hcVar.b("Chronometer")
                || hcVar.b("ProgressBar") || hcVar.b("LinearProgressIndicator")
                || hcVar.b("CircularProgressIndicator") || hcVar.b("ContentLoadingProgressBar"));
        if (interactive && (hcVar.a("View") || hcVar.a("Clickable"))) {
            arrayList.add("onClickListener");
            arrayList.add("onLongClickListener");
            arrayList.add("onTouchListener");
            arrayList.add("onFocusChangeListener");
        }
        if (hcVar.a("EditText")) {
            arrayList.add("onTextChangedListener");
            arrayList.add("onEditorActionListener");
        }
        if (hcVar.a("CompoundButton")) {
            arrayList.add("onCheckChangedListener");
        }
        if (hcVar.b("SeekBar") || hcVar.a("Slider")) {
            arrayList.add("onSeekBarChangeListener");
        }
        if (hcVar.a("Spinner")) {
            arrayList.add("onItemSelectedListener");
        }
        if (hcVar.a("ListView") || hcVar.a("GridView") || hcVar.a("ExpandableListView")) {
            arrayList.add("onItemClickListener");
            arrayList.add("onItemLongClickListener");
        }
        if (hcVar.a("RecyclerView")) {
            arrayList.add("recyclerItemClickListener");
            arrayList.add("recyclerItemLongClickListener");
            arrayList.add("recyclerScrollListener");
        }
        if (hcVar.a("WebView")) {
            arrayList.add("webViewClient");
        }
        if (hcVar.a("CalendarView") || hcVar.a("MaterialCalendarView") || hcVar.a("DatePicker")) {
            arrayList.add("onDateChangeListener");
        }
        if (hcVar.a("MapView")) {
            arrayList.add("onMapReadyCallback");
            // Add Event list me "onMarkerClicked" bhi offered hai — is listener ke bina wo event
            // kabhi generate nahi hota tha (attach match hi nahi karta).
            arrayList.add("onMapMarkerClickListener");
        }
        if (hcVar.a("TabLayout")) {
            arrayList.add("onTabSelectedListener");
        }
        if (hcVar.a("BottomNavigationView") || hcVar.a("NavigationView")) {
            arrayList.add("onNavigationItemSelectedListener");
        }
        if (hcVar.a("SwipeRefreshLayout")) {
            arrayList.add("onRefreshListener");
        }
        if (hcVar.a("ViewPager") || hcVar.a("ViewPager2")) {
            arrayList.add("onPageChangeListener");
        }
        if (hcVar.a("SearchView")) {
            arrayList.add("onQueryTextListener");
        }
        if (hcVar.a("RatingBar")) {
            arrayList.add("onRatingBarChangeListener");
        }
        if (hcVar.a("NumberPicker")) {
            arrayList.add("onValueChangeListener");
        }
        if (hcVar.a("TimePicker")) {
            arrayList.add("onTimeChangedListener");
        }
        if (hcVar.a("Chronometer")) {
            arrayList.add("onChronometerTickListener");
        }
        if (hcVar.a("DrawerLayout")) {
            arrayList.add("onDrawerListener");
        }
        if (hcVar.a("AppBarLayout")) {
            arrayList.add("onOffsetChangedListener");
        }
        if (hcVar.a("PatternLockView")) {
            arrayList.add("onPatternLockListener");
        }
        if (hcVar.a("OTPView") || hcVar.a("PinView")) {
            arrayList.add("onOTPCompleteListener");
        }
        if (hcVar.a("YouTubePlayerView")) {
            arrayList.add("onYouTubePlayerListener");
        }
        if (hcVar.a("RadioGroup")) {
            arrayList.add("onCheckedChangeListener");
        }
        if (hcVar.a("VideoView")) {
            arrayList.add("onPreparedListener");
            arrayList.add("onCompletionListener");
        }
        if (hcVar.a("ExpandableListView")) {
            arrayList.add("onGroupClickListener");
            arrayList.add("onChildClickListener");
        }
        if (hcVar.a("ScrollView") || hcVar.a("NestedScrollView") || hcVar.a("HorizontalScrollView")) {
            arrayList.add("onScrollChangeListener");
        }
        if (hcVar.a("ObjectAnimator")) {
            arrayList.add("animatorListener");
        }
        if (hcVar.a("FirebaseDB")) {
            arrayList.add("childEventListener");
            arrayList.add("dbValueListener");
        }
        if (hcVar.a("FirebaseAuth")) {
            arrayList.add("authCompleteListener");
            arrayList.add("authAnonSignInCompleteListener");
            arrayList.add("authCreateUserFailedListener");
            arrayList.add("authSignInFailedListener");
            arrayList.add("authResetPasswordFailedListener");
            arrayList.add("authStateListener");
            arrayList.add("authIdTokenListener");
            arrayList.add("authVerifyEmailListener");
            arrayList.add("authUpdateEmailListener");
            arrayList.add("authUpdatePasswordListener");
            arrayList.add("authProfileUpdatedListener");
            arrayList.add("authUserDeletedListener");
        }
        if (hcVar.a("Gyroscope")) {
            arrayList.add("sensorEventListener");
        }
        if (hcVar.a("InterstitialAd")) {
            arrayList.add("adListener");
        }
        if (hcVar.a("FirebaseStorage")) {
            arrayList.add("storageListener");
            arrayList.add("storageUploadFailedListener");
            arrayList.add("storageDownloadFailedListener");
            arrayList.add("storageDeleteFailedListener");
        }
        if (hcVar.a("RequestNetwork")) {
            arrayList.add("requestNetworkListener");
        }
        if (hcVar.a("SpeechToText")) {
            arrayList.add("recognitionListener");
        }
        if (hcVar.a("BluetoothConnect")) {
            arrayList.add("bluetoothConnectionListener");
        }
        if (hcVar.a("LocationManager")) {
            arrayList.add("locationListener");
        }
        if (hcVar.a("ScrollView") || hcVar.a("NestedScrollView") || hcVar.a("HorizontalScrollView")) {
            arrayList.add("onScrollChangeListener");
        }
        // ---- listeners that previously had events listed but no wiring ----
        if (hcVar.a("AdView")) {
            arrayList.add("adViewListener");
        }
        if (hcVar.a("VideoView")) {
            arrayList.add("onVideoErrorListener");
        }
        if (hcVar.a("ExpandableListView")) {
            arrayList.add("onGroupExpandListener");
            arrayList.add("onGroupCollapseListener");
        }
        if (hcVar.a("LottieAnimationView")) {
            arrayList.add("lottieAnimatorListener");
        }
        if (hcVar.a("RadioGroup")) {
            arrayList.add("onRadioGroupCheckedListener");
        }
        if (hcVar.a("AutoCompleteTextView")) {
            if (!arrayList.contains("onItemClickListener")) arrayList.add("onItemClickListener");
            if (!arrayList.contains("onItemSelectedListener")) arrayList.add("onItemSelectedListener");
        }
        if (hcVar.a("WebView")) {
            arrayList.add("webChromeClient");
        }
        if (hcVar.a("MaterialToolbar") || hcVar.a("Toolbar") || hcVar.a("BottomAppBar")) {
            arrayList.add("onNavigationClickListener");
            arrayList.add("onMenuItemClickListener");
        }
        if (hcVar.a("Chip")) {
            arrayList.add("onCloseIconClickListener");
        }
        if (hcVar.a("TextInputLayout")) {
            arrayList.add("onEndIconClickListener");
        }
        if (hcVar.a("SearchView")) {
            arrayList.add("onSearchCloseListener");
        }
        if (hcVar.a("PlayerView") || hcVar.a("ExoPlayerView")) {
            arrayList.add("playerListener");
        }

        // ── Component listeners (were only in ex.b / UI, missing here → no codegen) ──
        if (hcVar.a("FirebaseGoogleLogin")) {
            arrayList.add("googleSignInListener");
        }
        if (hcVar.a("FirebaseAuth")) {
            if (!arrayList.contains("authCompleteListener")) arrayList.add("authCompleteListener");
        }
        if (hcVar.a("FirebasePhoneAuth")) {
            arrayList.add("phoneAuthListener");
            arrayList.add("phoneSignInListener");
        }
        if (hcVar.a("FirebaseCloudMessage")) {
            arrayList.add("fcmListener");
        }
        if (hcVar.a("Timer")) {
            arrayList.add("timerTaskListener");
        }
        if (hcVar.a("Dialog") || hcVar.a("ProgressDialog")) {
            arrayList.add("dialogListener");
        }
        if (hcVar.a("MediaPlayer")) {
            arrayList.add("mediaPlayerListener");
        }
        if (hcVar.a("SoundPool")) {
            arrayList.add("soundPoolListener");
        }
        if (hcVar.a("TextToSpeech")) {
            arrayList.add("ttsListener");
        }
        if (hcVar.a("DatePickerDialog")) {
            arrayList.add("datePickerListener");
        }
        if (hcVar.a("TimePickerDialog")) {
            arrayList.add("timePickerListener");
        }
        if (hcVar.a("Notification")) {
            arrayList.add("notificationListener");
        }
        if (hcVar.a("RewardedVideoAd")) {
            arrayList.add("rewardedAdListener");
        }
        if (hcVar.a("AsyncTask")) {
            arrayList.add("asyncTaskListener");
        }
        // FragmentAdapter methods are generated in hf.m(), not as listeners

        addCustomListeners(arrayList, hcVar);
    return dedupe(arrayList);
    }
    
    public static String[] a(String listenerName) {
        List<String> eventMethods = new ArrayList<>();

        // ---- Listeners added in c(hc) that had NO mapping (so no event code was generated) ----
        switch (listenerName) {
            // ── Component event method maps (must match EventBean.eventName) ──
            case "googleSignInListener":
                return new String[]{"onGoogleSignInSuccess", "onGoogleSignInFailed"};
            case "phoneAuthListener":
                return new String[]{"onVerificationCompleted", "onVerificationFailed", "onCodeSent", "onCodeAutoRetrievalTimeout"};
            case "phoneSignInListener":
                return new String[]{"onPhoneSignInSuccess", "onPhoneSignInFailed"};
            case "fcmListener":
                return new String[]{"onMessageReceived", "onNewToken", "onMessageSent", "onSendError"};
            case "timerTaskListener":
                return new String[]{"onTimerTick"};
            case "dialogListener":
                return new String[]{"onDialogPositive", "onDialogNegative", "onDialogDismiss", "onDialogCancel"};
            case "mediaPlayerListener":
                return new String[]{"onPrepared", "onCompletion", "onBufferingUpdate", "onMediaError", "onSeekComplete"};
            case "soundPoolListener":
                return new String[]{"onSoundLoaded"};
            case "ttsListener":
                return new String[]{"onSpeechInit", "onSpeechDone"};
            case "datePickerListener":
                return new String[]{"onDateSet"};
            case "timePickerListener":
                return new String[]{"onTimeSet"};
            case "notificationListener":
                return new String[]{"onNotificationClicked", "onNotificationDismissed"};
            case "rewardedAdListener":
                return new String[]{"onRewarded", "onRewardedVideoAdLoaded", "onRewardedVideoAdFailedToLoad", "onRewardedVideoAdOpened", "onRewardedVideoAdClosed", "onRewardedVideoAdStarted", "onRewardedVideoAdCompleted"};
            case "asyncTaskListener":
                return new String[]{"onPreExecute", "onPostExecute", "onProgressUpdate", "onBackground"};
            // authCompleteListener: kept below (original Sketchware mapping)

            case "onCheckedChangeListener":
                return new String[]{"onCheckedChanged"};
            case "onChildClickListener":
                return new String[]{"onChildClick"};
            case "onGroupClickListener":
                return new String[]{"onGroupClick"};
            case "onGroupExpandListener":
                return new String[]{"onGroupExpand"};
            case "onGroupCollapseListener":
                return new String[]{"onGroupCollapse"};
            case "webChromeClient":
                return new String[]{"onWebProgressChanged", "onReceivedTitle"};
            case "onNavigationClickListener":
                return new String[]{"onNavigationClick"};
            case "onMenuItemClickListener":
                return new String[]{"onMenuItemClick"};
            case "onCloseIconClickListener":
                return new String[]{"onCloseIconClick"};
            case "onEndIconClickListener":
                return new String[]{"onEndIconClick"};
            case "onSearchCloseListener":
                return new String[]{"onSearchClose"};
            case "playerListener":
                return new String[]{"onPlayerStateChanged", "onIsPlayingChanged"};
            case "adViewListener":
                return new String[]{"onAdLoaded", "onAdFailedToLoad", "onAdOpened", "onAdClicked", "onAdClosed", "onAdImpression"};
            case "onVideoErrorListener":
                return new String[]{"onVideoError"};
            case "lottieAnimatorListener":
                return new String[]{"onAnimationStart", "onAnimationEnd", "onAnimationCancel", "onAnimationRepeat"};
            case "onRadioGroupCheckedListener":
                return new String[]{"onRadioCheckedChanged"};
            case "onChronometerTickListener":
                return new String[]{"onChronometerTick"};
            case "onCompletionListener":
                return new String[]{"onCompletion"};
            case "onPreparedListener":
                return new String[]{"onPrepared"};
            case "onDrawerListener":
                return new String[]{"onDrawerOpened", "onDrawerClosed", "onDrawerSlide"};
            case "onNavigationItemSelectedListener":
                return new String[]{"onNavigationItemSelected"};
            case "onOTPCompleteListener":
                return new String[]{"onOTPComplete"};
            case "onOffsetChangedListener":
                return new String[]{"onOffsetChanged"};
            case "onPageChangeListener":
                return new String[]{"onPageSelected", "onPageScrolled", "onPageScrollStateChanged"};
            case "onPatternLockListener":
                return new String[]{"onPatternStart", "onPatternDetected", "onPatternCleared"};
            case "onQueryTextListener":
                return new String[]{"onQueryTextSubmit", "onQueryTextChange"};
            case "onRatingBarChangeListener":
                return new String[]{"onRatingChanged"};
            case "onRefreshListener":
                return new String[]{"onRefresh"};
            case "onTabSelectedListener":
                return new String[]{"onTabSelected", "onTabUnselected", "onTabReselected"};
            case "onTimeChangedListener":
                return new String[]{"onTimeChanged"};
            case "onValueChangeListener":
                return new String[]{"onValueChange"};
            case "onYouTubePlayerListener":
                return new String[]{"onReady", "onStateChange", "onYouTubeError", "onPlaybackQualityChange"};
            case "recyclerItemClickListener":
                return new String[]{"onItemClicked"};
            case "recyclerItemLongClickListener":
                return new String[]{"onItemLongClicked"};
            case "recyclerScrollListener":
                return new String[]{"onScrolled", "onScrollStateChanged"};
            case "authCompleteListener":
                return new String[]{"onCreateUserComplete", "onSignInUserComplete", "onResetPasswordEmailSent"};
            case "authAnonSignInCompleteListener":
                return new String[]{"onSignInAnonymouslyComplete"};
            case "authCreateUserFailedListener":
                return new String[]{"onCreateUserFailed"};
            case "authSignInFailedListener":
                return new String[]{"onSignInFailed"};
            case "authResetPasswordFailedListener":
                return new String[]{"onResetPasswordFailed"};
            case "authStateListener":
                return new String[]{"onAuthStateChanged"};
            case "authIdTokenListener":
                return new String[]{"onIdTokenChanged"};
            case "authVerifyEmailListener":
                return new String[]{"onEmailVerificationSent"};
            case "authUpdateEmailListener":
                return new String[]{"onUpdateEmailComplete"};
            case "authUpdatePasswordListener":
                return new String[]{"onUpdatePasswordComplete"};
            case "authProfileUpdatedListener":
                return new String[]{"onProfileUpdated"};
            case "authUserDeletedListener":
                return new String[]{"onUserDeleted"};
            case "requestNetworkListener":
                return new String[]{"onResponse", "onErrorResponse"};
            case "storageListener":
                return new String[]{"onUploadProgress", "onDownloadProgress", "onUploadSuccess",
                        "onDownloadSuccess", "onDeleteSuccess", "onFailure"};
            case "storageUploadFailedListener":
                return new String[]{"onUploadFailed"};
            case "storageDownloadFailedListener":
                return new String[]{"onDownloadFailed"};
            case "storageDeleteFailedListener":
                return new String[]{"onDeleteFailed"};
            default:
                break;
        }

        int p0 = -1; 
        
        switch (listenerName) {
            case "dbValueListener":
                return new String[]{"onDataChanged", "onDataCancelled"};
            case "childEventListener": p0 = 0xa; break;
            case "onUploadProgressListener": p0 = 0x10; break;
            case "onCheckChangedListener": p0 = 0x2; break;
            case "authResetEmailSent": p0 = 0xe; break;
            case "locationListener": p0 = 0x1b; break;
            case "bluetoothConnectionListener": p0 = 0x18; break;
            case "onDateChangeListener": p0 = 0x8; break;
            case "onUploadSuccessListener": p0 = 0x12; break;
            case "onItemLongClickListener": p0 = 0x6; break;
            case "onSeekBarChangeListener": p0 = 0x3; break;
            case "authSignInUserComplete": p0 = 0xd; break;
            case "onItemClickListener": p0 = 0x5; break;
            case "animatorListener": p0 = 0x9; break;
            case "onMapReadyCallback": p0 = 0x19; break;
            case "onItemSelectedListener": p0 = 0x4; break;
            case "requestListener": p0 = 0x16; break;
            case "webViewClient": p0 = 0x7; break;
            case "authCreateUserComplete": p0 = 0xc; break;
            case "adListener": p0 = 0xf; break;
            case "onMapMarkerClickListener": p0 = 0x1a; break;
            case "onDownloadProgressListener": p0 = 0x11; break;
            case "onFailureListener": p0 = 0x15; break;
            case "recognitionListener": p0 = 0x17; break;
            case "onDownloadSuccessListener": p0 = 0x13; break;
            case "onDeleteSuccessListener": p0 = 0x14; break;
            case "onTextChangedListener": p0 = 0x1; break;
            case "sensorEventListener": p0 = 0xb; break;
            case "onClickListener": p0 = 0x0; break;
            case "onLongClickListener": p0 = 0x1c; break;
            case "onTouchListener": p0 = 0x1d; break;
            case "onFocusChangeListener": p0 = 0x1e; break;
            case "onEditorActionListener": p0 = 0x1f; break;
            case "onScrollChangeListener": p0 = 0x20; break;
        }
        
        switch (p0) {
            case 0x0: eventMethods.add("onClick"); break;
            case 0x1: 
            eventMethods.add("onTextChanged");
            eventMethods.add("beforeTextChanged");
            eventMethods.add("afterTextChanged");
            break;
            case 0x2: eventMethods.add("onCheckedChange"); break;
            case 0x3: 
            eventMethods.add("onProgressChanged");
            eventMethods.add("onStartTrackingTouch");
            eventMethods.add("onStopTrackingTouch");
            break;
            case 0x4: 
            eventMethods.add("onItemSelected");
            eventMethods.add("onNothingSelected");
            break;
            case 0x5: eventMethods.add("onItemClicked"); break;
            case 0x6: eventMethods.add("onItemLongClicked"); break;
            case 0x7: 
            eventMethods.add("onPageStarted");
            eventMethods.add("onPageFinished");
            eventMethods.add("shouldOverrideUrlLoading");
            eventMethods.add("onReceivedError");
            break;
            case 0x8: eventMethods.add("onDateChange"); break;
            case 0x9: 
            eventMethods.add("onAnimationStart");
            eventMethods.add("onAnimationEnd");
            eventMethods.add("onAnimationCancel");
            eventMethods.add("onAnimationRepeat");
            break;
            case 0xa: 
            eventMethods.add("onChildAdded");
            eventMethods.add("onChildChanged");
            eventMethods.add("onChildMoved");
            eventMethods.add("onChildRemoved");
            eventMethods.add("onCancelled");
            break;
            case 0xb: 
            eventMethods.add("onSensorChanged");
            eventMethods.add("onAccuracyChanged");
            break;
            case 0xc: eventMethods.add("onCreateUserComplete"); break;
            case 0xd: eventMethods.add("onSignInUserComplete"); break;
            case 0xe: eventMethods.add("onResetPasswordEmailSent"); break;
            case 0xf: 
            eventMethods.add("onAdLoaded");
            eventMethods.add("onAdFailedToLoad");
            eventMethods.add("onAdOpened");
            eventMethods.add("onAdClosed");
            break;
            case 0x10: eventMethods.add("onUploadProgress"); break;
            case 0x11: eventMethods.add("onDownloadProgress"); break;
            case 0x12: eventMethods.add("onUploadSuccess"); break;
            case 0x13: eventMethods.add("onDownloadSuccess"); break;
            case 0x14: eventMethods.add("onDeleteSuccess"); break;
            case 0x15: eventMethods.add("onFailure"); break;
            case 0x16: 
            eventMethods.add("onResponse");
            eventMethods.add("onErrorResponse");
            break;
            case 0x17: 
            eventMethods.add("onSpeechResult");
            eventMethods.add("onSpeechError");
            break;
            case 0x18: 
            eventMethods.add("onConnected");
            eventMethods.add("onDataReceived");
            eventMethods.add("onDataSent");
            eventMethods.add("onConnectionError");
            eventMethods.add("onConnectionStopped");
            break;
            case 0x19: eventMethods.add("onMapReady"); break;
            case 0x1a: eventMethods.add("onMarkerClicked"); break;
            case 0x1b: eventMethods.add("onLocationChanged"); break;
            case 0x1c: eventMethods.add("onLongClick"); break;
            case 0x1d: eventMethods.add("onTouch"); break;
            case 0x1e: eventMethods.add("onFocusChange"); break;
            case 0x1f: eventMethods.add("onEditorAction"); break;
            case 0x20: eventMethods.add("onScrollChange"); break;
            default: break;
        }
        
        return eventMethods.toArray(new String[0]);
    }
    
    
    public static String a(String paramString, Context paramContext) {
        String str = "";
        int i = paramString.hashCode();
        int index = -1;
        switch (i) {
            case 0x7c694278:
            if (paramString.equals("onFilesPicked")) index = 0x2d; break;
            case 0x75fb4119:
            if (paramString.equals("onItemLongClicked")) index = 0xf; break;
            case 0x6e9c1c20:
            if (paramString.equals("onAdFailedToLoad")) index = 0x22; break;
            case 0x6b7b22ee:
            if (paramString.equals("onMarkerClicked")) index = 0x39; break;
            case 0x6a7a6638:
            if (paramString.equals("moreBlock")) index = 0xa; break;
            case 0x68baa312:
            if (paramString.equals("onFilesPickedCancel")) index = 0x2e; break;
            case 0x65f3cf93:
            if (paramString.equals("onPageStarted")) index = 0x8; break;
            case 0x65a871a9:
            if (paramString.equals("onCreateUserComplete")) index = 0x1e; break;
            case 0x6160917f:
            if (paramString.equals("onStopTrackingTouch")) index = 0x13; break;
            case 0x5e88f1c7:
            if (paramString.equals("onResume")) index = 6; break;
            case 0x57429eec:
            if (paramString.equals("onDownloadSuccess")) index = 0x28; break;
            case 0x5329367c:
            if (paramString.equals("onPictureTakenCancel")) index = 0x2c; break;
            case 0x50621682:
            if (paramString.equals("onDownloadProgress")) index = 0x26; break;
            case 0x505f9ad4:
            if (paramString.equals("onPictureTaken")) index = 0x2b; break;
            case 0x45c809e8:
            if (paramString.equals("onAdOpened")) index = 0x23; break;
            case 0x3883fd6b:
            if (paramString.equals("onSensorChanged")) index = 0x1d; break;
            case 0x3379c5fb:
            if (paramString.equals("onAdLoaded")) index = 0x21; break;
            case 0x30062a35:
            if (paramString.equals("onItemClicked")) index = 0xe; break;
            case 0x2966971e:
            if (paramString.equals("onSpeechResult")) index = 0x31; break;
            case 0x23d6166e:
            if (paramString.equals("onAdClosed")) index = 0x24; break;
            case 0x1a926632:
            if (paramString.equals("onCancelled")) index = 0x1c; break;
            case 0x16898168:
            if (paramString.equals("onTextChanged")) index = 0x10; break;
            case 0x16352c83:
            if (paramString.equals("onChildAdded")) index = 0x19; break;
            case 0xfbc7161:
            if (paramString.equals("onDataSent")) index = 0x35; break;
            case 0xee232ab:
            if (paramString.equals("onFailure")) index = 0x2a; break;
            case 0xc2f8cfb:
            if (paramString.equals("onPostCreate")) index = 2; break;
            case 0x9a95992:
            if (paramString.equals("onBindCustomView")) index = 0x17; break;
            case 0x827d33f:
            if (paramString.equals("onAnimationCancel")) index = 0x16; break;
            case 0x4ce1b23:
            if (paramString.equals("onUploadSuccess")) index = 0x27; break;
            case -0x16695936:
            if (paramString.equals("onErrorResponse")) index = 0x30; break;
            case -0x17281252:
            if (paramString.equals("initializeLogic")) index = 0; break;
            case -0x1ce170dd:
            if (paramString.equals("onChildRemoved")) index = 0x1b; break;
            case -0x1e1dec60:
            if (paramString.equals("onPageFinished")) index = 9; break;
            case -0x1e4265b3:
            if (paramString.equals("onItemSelected")) index = 0xd; break;
            case -0x1ff677d7:
            if (paramString.equals("onResetPasswordEmailSent")) index = 0x20; break;
            case -0x22dce568:
            if (paramString.equals("onCheckedChange")) index = 0xc; break;
            case -0x245bd016:
            if (paramString.equals("onConnected")) index = 0x33; break;
            case -0x281d0d03:
            if (paramString.equals("onAnimationStart")) index = 0x14; break;
            case -0x2ae8b215:
            if (paramString.equals("onConnectionError")) index = 0x36; break;
            case -0x2bad5f10:
            if (paramString.equals("onConnectionStopped")) index = 0x37; break;
            case -0x2ca8b4f3:
            if (paramString.equals("onUploadProgress")) index = 0x25; break;
            case -0x30f07aa0:
            if (paramString.equals("onLocationChanged")) index = 0x3a; break;
            case -0x31ea2689:
            if (paramString.equals("onChildChanged")) index = 0x1a; break;
            case -0x352aabc3:
            if (paramString.equals("onDateChange")) index = 0x18; break;
            case -0x3c607d7f:
            if (paramString.equals("onStop")) index = 4; break;
            case -0x423c3a24:
            if (paramString.equals("onBackPressed")) index = 1; break;
            case -0x44c55dca:
            if (paramString.equals("onAnimationEnd")) index = 0x15; break;
            case -0x48706fc7:
            if (paramString.equals("onDeleteSuccess")) index = 0x29; break;
            case -0x4faf663d:
            if (paramString.equals("onStart")) index = 3; break;
            case -0x4fe204a9:
            if (paramString.equals("onPause")) index = 7; break;
            case -0x50946517:
            if (paramString.equals("onClick")) index = 0xb; break;
            case -0x50f79f5a:
            if (paramString.equals("onMapReady")) index = 0x38; break;
            case -0x53865ee5:
            if (paramString.equals("onDestroy")) index = 5; break;
            case -0x65d79cbb:
            if (paramString.equals("onSignInUserComplete")) index = 0x1f; break;
            case -0x6a12d418:
            if (paramString.equals("onProgressChanged")) index = 0x11; break;
            case -0x6bd580d6:
            if (paramString.equals("onDataReceived")) index = 0x34; break;
            case -0x6f2ec8c0:
            if (paramString.equals("onResponse")) index = 0x2f; break;
            case -0x7b3a6119:
            if (paramString.equals("onSpeechError")) index = 0x32; break;
            case -0x7d9d66b5:
            if (paramString.equals("onStartTrackingTouch")) index = 0x12; break;
            case -0x7e3cca3b:
        }
        
        Resources localResources = paramContext.getResources();
        switch (index) {
            case 0x3a: return kq.a().a(localResources, R.string.event_on_location_changed);
            case 0x39: return kq.a().a(localResources, R.string.event_on_marker_clicked);
            case 0x38: return kq.a().a(localResources, R.string.event_on_map_ready);
            case 0x37: return kq.a().a(localResources, R.string.event_on_connection_stopped);
            case 0x36: return kq.a().a(localResources, R.string.event_on_connection_error);
            case 0x35: return kq.a().a(localResources, R.string.event_on_data_sent);
            case 0x34: return kq.a().a(localResources, R.string.event_on_data_received);
            case 0x33: return kq.a().a(localResources, R.string.event_on_connected);
            case 0x32: return kq.a().a(localResources, R.string.event_on_speech_error);
            case 0x31: return kq.a().a(localResources, R.string.event_on_speech_result);
            case 0x30: return kq.a().a(localResources, R.string.event_on_error_response);
            case 0x2f: return kq.a().a(localResources, R.string.event_on_response);
            case 0x2e: return kq.a().a(localResources, R.string.event_onfilespickedcancel);
            case 0x2d: return kq.a().a(localResources, R.string.event_onfilespicked);
            case 0x2c: return kq.a().a(localResources, R.string.event_onpicturetakencancel);
            case 0x2b: return kq.a().a(localResources, R.string.event_onpicturetaken);
            case 0x2a: return kq.a().a(localResources, R.string.event_onfailure);
            case 0x29: return kq.a().a(localResources, R.string.event_ondeletesuccess);
            case 0x28: return kq.a().a(localResources, R.string.event_ondownloadsuccess);
            case 0x27: return kq.a().a(localResources, R.string.event_onuploadsuccess);
            case 0x26: return kq.a().a(localResources, R.string.event_ondownloadprogress);
            case 0x25: return kq.a().a(localResources, R.string.event_onuploadprogress);
            case 0x24: return kq.a().a(localResources, R.string.event_onadclosed);
            case 0x23: return kq.a().a(localResources, R.string.event_onadopened);
            case 0x22: return kq.a().a(localResources, R.string.event_onadfailedtoload);
            case 0x21: return kq.a().a(localResources, R.string.event_onadloaded);
            case 0x20: return kq.a().a(localResources, R.string.event_onresetpasswordemailsent);
            case 0x1f: return kq.a().a(localResources, R.string.event_onsigninusercomplete);
            case 0x1e: return kq.a().a(localResources, R.string.event_oncreateusercomplete);
            case 0x1d: return kq.a().a(localResources, R.string.event_onsensorchanged);
            case 0x1c: return kq.a().a(localResources, R.string.event_oncancelled);
            case 0x1b: return kq.a().a(localResources, R.string.event_onchildremoved);
            case 0x1a: return kq.a().a(localResources, R.string.event_onchildchanged);
            case 0x19: return kq.a().a(localResources, R.string.event_onchildadded);
            case 0x18: return kq.a().a(localResources, R.string.event_ondatechange);
            case 0x17: return kq.a().a(localResources, R.string.event_onbindcustomview);
            case 0x16: return kq.a().a(localResources, R.string.event_onanimationcancel);
            case 0x15: return kq.a().a(localResources, R.string.event_onanimationend);
            case 0x14: return kq.a().a(localResources, R.string.event_onanimationstart);
            case 0x13: return kq.a().a(localResources, R.string.event_onstoptrackingtouch);
            case 0x12: return kq.a().a(localResources, R.string.event_onstarttrackingtouch);
            case 0x11: return kq.a().a(localResources, R.string.event_onprogresschanged);
            case 0x10: return kq.a().a(localResources, R.string.event_ontextchanged);
            case 0xf:  return kq.a().a(localResources, R.string.event_onitemlongclicked);
            case 0xe:  return kq.a().a(localResources, R.string.event_onitemclicked);
            case 0xd:  return kq.a().a(localResources, R.string.event_onitemselected);
            case 0xc:  return kq.a().a(localResources, R.string.event_oncheckchanged);
            case 0xb:  return kq.a().a(localResources, R.string.event_onclick);
            case 0xa:  return kq.a().a(localResources, R.string.event_definefunc);
            case 9:    return kq.a().a(localResources, R.string.event_onpagefinished);
            case 8:    return kq.a().a(localResources, R.string.event_onpagestarted);
            case 7:    return kq.a().a(localResources, R.string.event_onpause);
            case 6:    return kq.a().a(localResources, R.string.event_onresume);
            case 5:    return kq.a().a(localResources, R.string.event_ondestroy);
            case 4:    return kq.a().a(localResources, R.string.event_onstop);
            case 3:    return kq.a().a(localResources, R.string.event_onstart);
            case 2:    return kq.a().a(localResources, R.string.event_onpostcreated);
            case 1:    return kq.a().a(localResources, R.string.event_onbackpressed);
            case 0:    return kq.a().a(localResources, R.string.event_initialize);
            default:   return (str != null && str.length() > 0) ? str : paramString;
        }
    } 
    public static int b(String eventName) {
        switch (eventName) {

            case "initializeLogic":
            case "Imports":
            case "onActivityResult":
            case "onRequestPermissionsResult":
            case "onConfigurationChanged":
            case "onSaveInstanceState":
            case "onRestoreInstanceState":
            case "onNewIntent":
            case "onCreateOptionsMenu":
            case "onOptionsItemSelected":
            case "onCreateContextMenu":
            case "onContextItemSelected":
            case "onTrimMemory":
            case "onLowMemory":
            case "onBackPressed":
            case "onPostCreate":
            case "onStart":
            case "onResume":
            case "onPause":
            case "onStop":
            case "onDestroy":
            return R.drawable.event_on_click_48dp;
            

            case "onClick":                     return R.drawable.event_on_click_48dp;
            case "onNavigationItemSelected":  return R.drawable.event_on_click_48dp;
            case "onTabSelected":
            case "onTabUnselected":
            case "onTabReselected":           return R.drawable.event_on_click_48dp;
            case "onRefresh":                 return R.drawable.event_on_click_48dp;
            case "onPageSelected":
            case "onPageScrolled":
            case "onPageScrollStateChanged":  return R.drawable.event_on_click_48dp;
            case "onQueryTextSubmit":
            case "onQueryTextChange":         return R.drawable.event_on_click_48dp;
            case "onTimeChanged":             return R.drawable.event_on_click_48dp;
            case "onCheckedChanged":          return R.drawable.event_on_click_48dp;
            case "onCheckChanged":              return R.drawable.event_on_check_changed_48dp;
            case "onItemSelected":              return R.drawable.event_on_item_selected_48dp;
            case "onItemClicked":               return R.drawable.event_on_item_clicked_48dp;
            case "onItemLongClicked":           return R.drawable.event_on_item_long_clicked_48dp;
            case "onTextChanged":               return R.drawable.event_on_text_changed_48dp;
            case "onStartTrackingTouch":        return R.drawable.event_on_start_tracking_touch_48dp;
            case "onStopTrackingTouch":         return R.drawable.event_on_stop_tracking_touch_48dp;
            case "onProgressChanged":           return R.drawable.event_on_progress_changed_48dp;
            

            case "onPageStarted":               return R.drawable.event_on_page_started_48dp;
            case "onPageFinished":              return R.drawable.event_on_page_finished_48dp;
            

            case "onAnimationStart":            return R.drawable.event_on_animation_start_48dp;
            case "onAnimationEnd":              return R.drawable.event_on_animation_end_48dp;
            case "onAnimationCancel":           return R.drawable.event_on_animation_cancel_48dp;
            case "onAnimationRepeat":           return R.drawable.event_animation_repeat_48dp;
            

            case "onBindCustomView":            return R.drawable.event_on_bind_custom_view_48dp;
            

            case "onDateChange":                return R.drawable.event_on_date_changed_48dp;
            

            case "onChildAdded":                return R.drawable.event_on_child_added_48dp;
            case "onChildChanged":              return R.drawable.event_on_child_changed_48dp;
            case "onChildMoved":                return R.drawable.event_on_child_moved_48dp;
            case "onChildRemoved":              return R.drawable.event_on_child_removed_48dp;
            case "onCancelled":                 return R.drawable.event_on_cancelled_48dp;
            

            case "onCreateUserComplete":        return R.drawable.event_on_create_user_complete_48dp;
            case "onSignInUserComplete":        return R.drawable.event_on_signin_complete_48dp;
            case "onResetPasswordEmailSent":    return R.drawable.event_on_reset_password_email_sent_48dp;
            case "onSignInAnonymouslyComplete": return R.drawable.event_auth_anonymous_48dp;
            case "onAuthStateChanged":          return R.drawable.event_auth_state_changed_48dp;
            case "onIdTokenChanged":            return R.drawable.event_auth_id_token_changed_48dp;
            case "onCreateUserFailed":          return R.drawable.event_auth_failed_48dp;
            case "onSignInFailed":              return R.drawable.event_auth_failed_48dp;
            case "onResetPasswordFailed":       return R.drawable.event_auth_failed_48dp;
            case "onUploadFailed":              return R.drawable.event_storage_upload_failed_48dp;
            case "onDownloadFailed":            return R.drawable.event_storage_download_failed_48dp;
            case "onDeleteFailed":              return R.drawable.event_storage_delete_failed_48dp;
            case "onEmailVerificationSent":     return R.drawable.event_auth_email_verified_48dp;
            case "onUpdateEmailComplete":       return R.drawable.event_auth_email_updated_48dp;
            case "onUpdatePasswordComplete":    return R.drawable.event_auth_password_updated_48dp;
            case "onProfileUpdated":            return R.drawable.event_auth_profile_updated_48dp;
            case "onUserDeleted":               return R.drawable.event_auth_user_deleted_48dp;
            case "onDataChanged":               return R.drawable.event_db_data_changed_48dp;
            case "onDataCancelled":             return R.drawable.event_db_data_cancelled_48dp;
            case "onPhoneSignInSuccess":        return R.drawable.event_phone_signin_success_48dp;
            case "onPhoneSignInFailed":         return R.drawable.event_phone_signin_failed_48dp;
            

            case "onSensorChanged":             return R.drawable.event_on_sensor_changed_48dp;
            case "onAccuracyChanged":           return R.drawable.event_on_accuracy_changed_48dp;
            

            case "onAdLoaded":                  return R.drawable.event_on_ad_loaded;
            case "onAdFailedToLoad":            return R.drawable.event_on_ad_failed_to_load;
            case "onAdOpened":                  return R.drawable.event_on_ad_opened;
            case "onAdClosed":                  return R.drawable.event_on_ad_closed;
            

            case "onUploadProgress":            return R.drawable.event_on_upload_progress_48dp;
            case "onDownloadProgress":          return R.drawable.event_on_download_progress_48dp;
            case "onUploadSuccess":             return R.drawable.event_on_upload_success_48dp;
            case "onDownloadSuccess":           return R.drawable.event_on_download_success_48dp;
            case "onDeleteSuccess":             return R.drawable.event_on_click_48dp;
            case "onFailure":                   return R.drawable.event_on_click_48dp;
            

            case "onPictureTaken":              return R.drawable.event_on_picture_taken_48dp;
            case "onPictureTakenCancel":        return R.drawable.event_on_picture_taken_cancel_48dp;
            case "onFilesPicked":               return R.drawable.event_on_file_picked_48dp;
            case "onFilesPickedCancel":         return R.drawable.event_on_file_picked_cancel_48dp;
            

            case "onResponse":                  return R.drawable.event_on_response_48dp;
            case "onErrorResponse":             return R.drawable.event_on_error_response_48dp;
            

            case "onSpeechResult":              return R.drawable.event_on_speech_result;
            case "onSpeechError":               return R.drawable.event_on_speech_error;
            

            case "onConnected":                 return R.drawable.event_on_connected_96;
            case "onDataReceived":              return R.drawable.event_on_data_received_96;
            case "onDataSent":                  return R.drawable.event_on_data_sent_96;
            case "onConnectionError":           return R.drawable.event_on_connection_error_96;
            case "onConnectionStopped":         return R.drawable.event_on_connection_stopped_96;
            

            case "onLocationChanged":           return R.drawable.event_on_location_changed_96;
            case "onMapReady":                  return R.drawable.event_on_map_ready_96;
            case "onMarkerClicked":             return R.drawable.event_on_marker_clicked_96;
            
            default:
            return R.drawable.event_on_click_48dp;
        }
    }
}
