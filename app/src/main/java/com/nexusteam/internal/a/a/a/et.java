/* Decompiler 3170ms, total 5414ms, lines 2706 */
package com.nexusteam.internal;

public class et {
   // BlackLogics built-in view types + BlocksHandler block colors
   private static final java.util.HashMap<String, Integer> BLACKLOGICS_BUILTIN_COLORS = new java.util.HashMap<>();
   private static final java.util.HashMap<String, String> BLACKLOGICS_TYPE_A = new java.util.HashMap<>();
   private static final java.util.HashMap<String, String> BLACKLOGICS_TYPE_B = new java.util.HashMap<>();
   static {
        _initBlocksHandlerColors();
        _initLabels5();
        _initLabels6();
        _initLabels7();
    }

    private static void _initBlocksHandlerColors() {
      BLACKLOGICS_BUILTIN_COLORS.put("setRecyclerViewLayoutParams", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("refreshingList", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("ListViewAddHeader", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("ListViewAddFooter", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("listViewRemoveHeader", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("listViewRemoveFooter", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("progressdialogCreate", 0xFF29A7E4);
      BLACKLOGICS_BUILTIN_COLORS.put("listViewSetSelection", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("EditTextdiableSuggestion", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("EditTextLines", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("EditTextSingleLine", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("EditTextShowError", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("EditTextSelectAll", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("EditTextSetSelection", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("EditTextSetMaxLines", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("EdittextGetselectionStart", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("EdittextGetselectionEnd", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("performClick", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("AsyncTaskExecute", 0xFF29A7E4);
      BLACKLOGICS_BUILTIN_COLORS.put("AsyncTaskPublishProgress", 0xFF29A7E4);
      BLACKLOGICS_BUILTIN_COLORS.put("progressdialogSetCanceledOutside", 0xFF29A7E4);
      BLACKLOGICS_BUILTIN_COLORS.put("datePickerDialogShow", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("timePickerDialogShow", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("imageCrop", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("isConnected", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("customImport", 0xFFEE7D15);
      BLACKLOGICS_BUILTIN_COLORS.put("customImport2", 0xFFEE7D15);
      BLACKLOGICS_BUILTIN_COLORS.put("customToast", 0xFF8A55D7);
      BLACKLOGICS_BUILTIN_COLORS.put("customToastWithIcon", 0xFF8A55D7);
      BLACKLOGICS_BUILTIN_COLORS.put("LightStatusBar", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("hideKeyboard", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("showKeyboard", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("progressdialogSetTitle", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("progressdialogSetMessage", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("progressdialogSetMax", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("progressdialogSetProgress", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("progressdialogSetCancelable", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("progressdialogSetCanceled", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("progressdialogSetStyle", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("progressdialogDismiss", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("progressdialogShow", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("startService", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("stopService", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("sendBroadcast", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("startActivityWithChooser", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("finishAffinity", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("ternaryString", 0xFFE1A928);
      BLACKLOGICS_BUILTIN_COLORS.put("ternaryNumber", 0xFFE1A928);
      BLACKLOGICS_BUILTIN_COLORS.put("forLoopIncrease", 0xFFE1A928);
      BLACKLOGICS_BUILTIN_COLORS.put("notifyDataSetChanged", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("getLastVisiblePosition", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("listscrollparam", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("menuInflater", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("menuAddItem", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("menuAddMenuItem", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("menuAddSubmenu", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("submenuAddItem", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("getAssetFile", 0xFFA1887F);
      BLACKLOGICS_BUILTIN_COLORS.put("renameFile", 0xFFA1887F);
      BLACKLOGICS_BUILTIN_COLORS.put("copyAssetFile", 0xFFA1887F);
      BLACKLOGICS_BUILTIN_COLORS.put("sortListmap", 0xFFCC5B21);
      BLACKLOGICS_BUILTIN_COLORS.put("deleteMapFromListmap", 0xFFCC5B21);
      BLACKLOGICS_BUILTIN_COLORS.put("html", 0xFF5CB721);
      BLACKLOGICS_BUILTIN_COLORS.put("reverse", 0xFF5CB721);
      BLACKLOGICS_BUILTIN_COLORS.put("toHashCode", 0xFF5CB721);
      BLACKLOGICS_BUILTIN_COLORS.put("stringMatches", 0xFF5CB721);
      BLACKLOGICS_BUILTIN_COLORS.put("stringSplitToList", 0xFF5CB721);
      BLACKLOGICS_BUILTIN_COLORS.put("mapContainValue", 0xFFEE7D15);
      BLACKLOGICS_BUILTIN_COLORS.put("getHeight", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("getWidth", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("removeView", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("removeViews", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("addView", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("addViews", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setGravity", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setImageIdentifier", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setImageCustomRes", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("getRating", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setRating", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setNumStars", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setStepSize", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("timepickerSetIs24Hour", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("timepickerSetCurrentHour", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("timepickerSetCurrentMinute", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("timepickerSetHour", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("timepickerSetMinute", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("autoComSetData", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setThreshold", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setTokenizer", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("multiAutoComSetData", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("listSetSelector", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("gridSetCustomViewData", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("gridSetNumColumns", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("gridSetColumnWidth", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("gridSetVerticalSpacing", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("gridSetHorizontalSpacing", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("gridSetStretchMode", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("videoviewSetVideoUri", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("videoviewStart", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("videoviewPause", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("videoviewStop", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("videoviewIsPlaying", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("videoviewCanPause", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("videoviewCanSeekForward", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("videoviewCanSeekBackward", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("videoviewGetDuration", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("videoviewGetCurrentPosition", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("listSetTranscriptMode", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("listSetStackFromBottom", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setElevation", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setTextSize", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setColorFilterView", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setCornerRadiusView", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setGradientBackground", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setStrokeView", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setRadiusAndStrokeView", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("showSnackbar", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("addTab", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setupWithViewPager", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setInlineLabel", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setTabTextColors", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setTabRippleColor", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setSelectedTabIndicatorColor", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setSelectedTabIndicatorHeight", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("returnTitle", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("returnFragment", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("bottomMenuAddItem", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("codeviewSetCode", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("codeviewSetTheme", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("codeviewSetLanguage", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("codeviewApply", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("fabIcon", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("fabSize", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("fabVisibility", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setBgDrawable", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setCardBackgroundColor", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setCardRadius", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setCardElevation", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setPreventCornerOverlap", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setUseCompatPadding", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("spnSetCustomViewData", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("lottieSetAnimationFromAsset", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("lottieSetAnimationFromJson", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("lottieSetAnimationFromUrl", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("lottieSetRepeatCount", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("lottieSetSpeed", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("recyclerSetCustomViewData", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("recyclerSetLayoutManager", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("recyclerSetLayoutManagerHorizontal", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("recyclerSetHasFixedSize", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("recyclerSmoothScrollToPosition", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("recyclerScrollToPositionWithOffset", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("recyclerscrollparam", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("pagerscrollparam", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("pagerSetCustomViewData", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("pagerSetFragmentAdapter", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("pagerGetOffscreenPageLimit", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("pagerSetOffscreenPageLimit", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("pagerGetCurrentItem", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("pagerSetCurrentItem", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("onSwipeRefreshLayout", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setRefreshing", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("viewOnLongClick", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("viewOnTouch", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("checkboxOnChecked", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("checkboxIsChecked", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("getBadgeCount", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setBadgeNumber", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setBadgeString", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setBadgeBackground", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setBadgeTextColor", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setBadgeTextSize", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setCustomLetter", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setBubbleColor", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setBubbleStrokeColor", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setBubbleStrokeWidth", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setBubbleCornerRadius", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setBubbleArrowHeight", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setBubbleArrowWidth", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("setBubbleArrowPosition", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("patternToString", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("patternToMD5", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("patternToSha1", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("patternSetDotCount", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("patternSetNormalStateColor", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("patternSetCorrectStateColor", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("patternSetWrongStateColor", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("patternSetViewMode", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("patternLockClear", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("tilSetBoxBgColor", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("tilSetBoxStrokeColor", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("tilSetBoxBgMode", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("tilSetBoxCornerRadii", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("tilSetError", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("tilSetErrorEnabled", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("tilSetCounterEnabled", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("tilSetCounterMaxLength", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("tilGetCounterMaxLength", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("YTPVLifecycle", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("YTPVSetListener", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("YTPVPlay", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("YTPVPause", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("YTPVLoadVideo", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("YTPVCueVideo", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("YTPVSeekTo", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("dialogFragmentShow", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("bottomSheetShow", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("fragmentDismiss", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("launchApp", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("changeStatebarColour", 0xFF2CA5E2);
      // --- Sketchware Pro parity blocks ---
      BLACKLOGICS_BUILTIN_COLORS.put("listAddAll", 0xFFCC5B22);
      BLACKLOGICS_BUILTIN_COLORS.put("caseNumAnd", 0xFFE1A92A);
      BLACKLOGICS_BUILTIN_COLORS.put("caseStrAnd", 0xFFE1A92A);
      BLACKLOGICS_BUILTIN_COLORS.put("isEmpty", 0xFFE1A92A);
      BLACKLOGICS_BUILTIN_COLORS.put("instanceOfOperator", 0xFFE1A92A);
      BLACKLOGICS_BUILTIN_COLORS.put("strParseInteger", 0xFF5CB722);
      BLACKLOGICS_BUILTIN_COLORS.put("stringSubSingle", 0xFF5CB722);
      BLACKLOGICS_BUILTIN_COLORS.put("checkViewVisibility", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("viewGetChildAt", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("webviewGetProgress", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("fileCanExecute", 0xFFA1887F);
      BLACKLOGICS_BUILTIN_COLORS.put("fileCanRead", 0xFFA1887F);
      BLACKLOGICS_BUILTIN_COLORS.put("fileCanWrite", 0xFFA1887F);
      BLACKLOGICS_BUILTIN_COLORS.put("fileContainsData", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("fileGetName", 0xFFA1887F);
      BLACKLOGICS_BUILTIN_COLORS.put("fileGetParent", 0xFFA1887F);
      BLACKLOGICS_BUILTIN_COLORS.put("fileGetPath", 0xFFA1887F);
      BLACKLOGICS_BUILTIN_COLORS.put("fileIsHidden", 0xFFA1887F);
      BLACKLOGICS_BUILTIN_COLORS.put("fileutilcopydir", 0xFFA1887F);
      BLACKLOGICS_BUILTIN_COLORS.put("intentHasExtra", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("intentRemoveExtra", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("intentSetType", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("bannerAdViewLoadAd", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("rewardedVideoAdLoad", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("rewardedVideoAdShow", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("signInButtonSetColorScheme", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("signInButtonSetSize", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("otpViewGetOTPText", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("otpViewSetFieldCount", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("otpViewSetOTPListener", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("otpViewSetOTPText", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("getResStr", 0xFF5CB722);
      BLACKLOGICS_BUILTIN_COLORS.put("Dialog SetIcon", 0xFF2CA5E2);
      BLACKLOGICS_BUILTIN_COLORS.put("ViewPagerNotifyOnDtatChange", 0xFF4A6CD4);
      BLACKLOGICS_BUILTIN_COLORS.put("returnMap", 0xFFE1A92A);
      BLACKLOGICS_BUILTIN_COLORS.put("returnListStr", 0xFFE1A92A);
      BLACKLOGICS_BUILTIN_COLORS.put("returnListMap", 0xFFE1A92A);
      BLACKLOGICS_BUILTIN_COLORS.put("returnView", 0xFFE1A92A);
      BLACKLOGICS_BUILTIN_COLORS.put("repeatKnownNum", 0xFFE1A92A);
      BLACKLOGICS_BUILTIN_COLORS.put("whileLoop", 0xFFE1A92A);
      BLACKLOGICS_BUILTIN_COLORS.put("tryCatch", 0xFFE1A92A);
      BLACKLOGICS_BUILTIN_COLORS.put("switchStr", 0xFFE1A92A);
      BLACKLOGICS_BUILTIN_COLORS.put("switchNum", 0xFFE1A92A);
      BLACKLOGICS_BUILTIN_COLORS.put("caseStr", 0xFFE1A92A);
      BLACKLOGICS_BUILTIN_COLORS.put("caseNum", 0xFFE1A92A);
      BLACKLOGICS_BUILTIN_COLORS.put("defaultSwitch", 0xFFE1A92A);
      BLACKLOGICS_BUILTIN_COLORS.put("returnString", 0xFFE1A92A);
      BLACKLOGICS_BUILTIN_COLORS.put("returnNumber", 0xFFE1A92A);
      BLACKLOGICS_BUILTIN_COLORS.put("returnBoolean", 0xFFE1A92A);
      BLACKLOGICS_BUILTIN_COLORS.put("reverseList", 0xFFCC5B22);
      BLACKLOGICS_BUILTIN_COLORS.put("shuffleList", 0xFFCC5B22);
      BLACKLOGICS_BUILTIN_COLORS.put("sortList", 0xFFCC5B22);
      BLACKLOGICS_BUILTIN_COLORS.put("sortListnum", 0xFFCC5B22);
      BLACKLOGICS_BUILTIN_COLORS.put("swapInList", 0xFFCC5B22);
      BLACKLOGICS_BUILTIN_COLORS.put("getMapAtPosListmap", 0xFFCC5B22);
      BLACKLOGICS_BUILTIN_COLORS.put("setMapAtPosListmap", 0xFFCC5B22);
      BLACKLOGICS_BUILTIN_COLORS.put("setAtPosListstr", 0xFFCC5B22);
      BLACKLOGICS_BUILTIN_COLORS.put("setAtPosListnum", 0xFFCC5B22);
      BLACKLOGICS_BUILTIN_COLORS.put("GsonListTojsonString", 0xFF5CB722);
      BLACKLOGICS_BUILTIN_COLORS.put("GsonStringToListString", 0xFF5CB722);
      BLACKLOGICS_BUILTIN_COLORS.put("GsonStringToListNumber", 0xFF5CB722);
      BLACKLOGICS_BUILTIN_COLORS.put("hashmapGetNumber", 0xFFEE7D15);
      BLACKLOGICS_BUILTIN_COLORS.put("hashmapPutNumber", 0xFFEE7D15);
      BLACKLOGICS_BUILTIN_COLORS.put("hashmapPutNumber2", 0xFFEE7D15);
      BLACKLOGICS_BUILTIN_COLORS.put("hashmapGetBoolean", 0xFFEE7D15);
      BLACKLOGICS_BUILTIN_COLORS.put("hashmapPutBoolean", 0xFFEE7D15);
      BLACKLOGICS_BUILTIN_COLORS.put("hashmapGetMap", 0xFFEE7D15);
      BLACKLOGICS_BUILTIN_COLORS.put("hashmapPutMap", 0xFFEE7D15);
      BLACKLOGICS_BUILTIN_COLORS.put("hashmapListstr", 0xFFEE7D15);
      BLACKLOGICS_BUILTIN_COLORS.put("hashmapPutListstr", 0xFFEE7D15);
      BLACKLOGICS_BUILTIN_COLORS.put("hashmapGetListmap", 0xFFEE7D15);
      BLACKLOGICS_BUILTIN_COLORS.put("hashmapPutListmap", 0xFFEE7D15);
      BLACKLOGICS_BUILTIN_COLORS.put("asdBoolean", 0xFF5CB722);
      BLACKLOGICS_BUILTIN_COLORS.put("asdNumber", 0xFF5CB722);
      BLACKLOGICS_BUILTIN_COLORS.put("asdString", 0xFF5CB722);
      BLACKLOGICS_BUILTIN_COLORS.put("RepeatKnownNumDescending", 0xFFE1A92A);
      BLACKLOGICS_BUILTIN_COLORS.put("interstitialAdLoad", 0xFF2AA4E2);
      BLACKLOGICS_BUILTIN_COLORS.put("interstitialAdShow", 0xFF2AA4E2);
      BLACKLOGICS_BUILTIN_COLORS.put("interstitialAdIsLoaded", 0xFF2AA4E2);
      BLACKLOGICS_BUILTIN_COLORS.put("interstitialAdRegisterFullScreenContentCallback", 0xFF2AA4E2);
      BLACKLOGICS_BUILTIN_COLORS.put("rewardedAdRegisterFullScreenContentCallback", 0xFF2AA4E2);
      BLACKLOGICS_BUILTIN_COLORS.put("getResString", 0xFF7C83DB);
    }

    private static void _initLabels5() {
      BLACKLOGICS_TYPE_A.put("menuitem", "MenuItem");
      BLACKLOGICS_TYPE_A.put("menu", "Menu");
      BLACKLOGICS_TYPE_A.put("recyclerview", "RecyclerView");
      BLACKLOGICS_TYPE_A.put("gridview", "GridView");
      BLACKLOGICS_TYPE_A.put("expandablelistview", "ExpandableListView");
      BLACKLOGICS_TYPE_A.put("ratingbar", "RatingBar");
      BLACKLOGICS_TYPE_A.put("videoview", "VideoView");
      BLACKLOGICS_TYPE_A.put("tablayout", "TabLayout");
      BLACKLOGICS_TYPE_A.put("viewpager", "ViewPager");
      BLACKLOGICS_TYPE_A.put("viewpager2", "ViewPager2");
      BLACKLOGICS_TYPE_A.put("switchmaterial", "SwitchMaterial");
      BLACKLOGICS_TYPE_A.put("coordinatorlayout", "CoordinatorLayout");
      BLACKLOGICS_TYPE_A.put("constraintlayout", "ConstraintLayout");
      BLACKLOGICS_TYPE_A.put("lottie", "LottieAnimationView");
      BLACKLOGICS_TYPE_A.put("bottomnavigation", "BottomNavigationView");
      BLACKLOGICS_TYPE_A.put("spinner", "Spinner");
      BLACKLOGICS_TYPE_A.put("gridlayout", "GridLayout");
      BLACKLOGICS_TYPE_A.put("linearlayout", "LinearLayout");
      BLACKLOGICS_TYPE_A.put("motionlayout", "MotionLayout");
      BLACKLOGICS_TYPE_A.put("collapsingtoolbarlayout", "CollapsingToolbarLayout");
      BLACKLOGICS_TYPE_A.put("materialswitch", "MaterialSwitch");
      BLACKLOGICS_TYPE_A.put("fragmentadapter", "FragmentAdapter");
      BLACKLOGICS_TYPE_A.put("searchview", "SearchView");
      BLACKLOGICS_TYPE_A.put("adapter", "Adapter");
      BLACKLOGICS_TYPE_A.put("cardview", "CardView");
      BLACKLOGICS_TYPE_A.put("materialcardview", "MaterialCardView");
      BLACKLOGICS_TYPE_A.put("bottomnavigationview", "BottomNavigationView");
      BLACKLOGICS_TYPE_A.put("navigationview", "NavigationView");
      BLACKLOGICS_TYPE_A.put("progressbar", "ProgressBar");
      BLACKLOGICS_TYPE_A.put("seekbar", "SeekBar");
      BLACKLOGICS_TYPE_A.put("switch", "Switch");
      BLACKLOGICS_TYPE_A.put("checkbox", "CheckBox");
      BLACKLOGICS_TYPE_A.put("radiobutton", "RadioButton");
      BLACKLOGICS_TYPE_A.put("togglebutton", "ToggleButton");
      BLACKLOGICS_TYPE_A.put("chip", "Chip");
      BLACKLOGICS_TYPE_A.put("chipgroup", "ChipGroup");
      // naye variable types — block slot me "VarLong" ki jagah sirf "Long" dikhe
      BLACKLOGICS_TYPE_A.put("varint32", "Int");
      BLACKLOGICS_TYPE_A.put("varfloat", "Float");
      BLACKLOGICS_TYPE_A.put("varbyte", "Byte");
      BLACKLOGICS_TYPE_A.put("varshort", "Short");
      BLACKLOGICS_TYPE_A.put("varlong", "Long");
      BLACKLOGICS_TYPE_A.put("varchar", "Char");
      BLACKLOGICS_TYPE_A.put("textinputlayout", "TextInputLayout");
    }

    private static void _initLabels6() {
      BLACKLOGICS_TYPE_A.put("materialbutton", "MaterialButton");
      BLACKLOGICS_TYPE_A.put("lottieanimationview", "LottieAnimationView");
      BLACKLOGICS_TYPE_A.put("circleimageview", "CircleImageView");
      BLACKLOGICS_TYPE_A.put("imagebutton", "ImageButton");
      BLACKLOGICS_TYPE_A.put("nestedscrollview", "NestedScrollView");
      BLACKLOGICS_TYPE_A.put("scrollview", "ScrollView");
      BLACKLOGICS_TYPE_A.put("horizontalscrollview", "HorizontalScrollView");
      BLACKLOGICS_TYPE_A.put("webview", "WebView");
      BLACKLOGICS_TYPE_B.put("varint32", "d");
      BLACKLOGICS_TYPE_B.put("varfloat", "d");
      BLACKLOGICS_TYPE_B.put("varlong", "d");
      BLACKLOGICS_TYPE_B.put("varbyte", "d");
      BLACKLOGICS_TYPE_B.put("varshort", "d");
      BLACKLOGICS_TYPE_B.put("varchar", "s");
      BLACKLOGICS_TYPE_B.put("menuitem", "MenuItem");
      BLACKLOGICS_TYPE_B.put("menu", "Menu");
      BLACKLOGICS_TYPE_B.put("recyclerview", "RecyclerView");
      BLACKLOGICS_TYPE_B.put("gridview", "GridView");
      BLACKLOGICS_TYPE_B.put("expandablelistview", "ExpandableListView");
      BLACKLOGICS_TYPE_B.put("ratingbar", "RatingBar");
      BLACKLOGICS_TYPE_B.put("videoview", "VideoView");
      BLACKLOGICS_TYPE_B.put("tablayout", "TabLayout");
      BLACKLOGICS_TYPE_B.put("viewpager", "ViewPager");
      BLACKLOGICS_TYPE_B.put("viewpager2", "ViewPager2");
      BLACKLOGICS_TYPE_B.put("searchview", "SearchView");
      BLACKLOGICS_TYPE_B.put("adapter", "Adapter");
      BLACKLOGICS_TYPE_B.put("cardview", "CardView");
      BLACKLOGICS_TYPE_B.put("materialcardview", "MaterialCardView");
      BLACKLOGICS_TYPE_B.put("bottomnavigationview", "BottomNavigationView");
      BLACKLOGICS_TYPE_B.put("navigationview", "NavigationView");
      BLACKLOGICS_TYPE_B.put("progressbar", "ProgressBar");
      BLACKLOGICS_TYPE_B.put("seekbar", "SeekBar");
      BLACKLOGICS_TYPE_B.put("switch", "Switch");
      BLACKLOGICS_TYPE_B.put("checkbox", "CheckBox");
      BLACKLOGICS_TYPE_B.put("radiobutton", "RadioButton");
      BLACKLOGICS_TYPE_B.put("togglebutton", "ToggleButton");
      BLACKLOGICS_TYPE_B.put("chip", "Chip");
      BLACKLOGICS_TYPE_B.put("chipgroup", "ChipGroup");
      BLACKLOGICS_TYPE_B.put("textinputlayout", "TextInputLayout");
      BLACKLOGICS_TYPE_B.put("materialbutton", "MaterialButton");
      BLACKLOGICS_TYPE_B.put("lottieanimationview", "LottieAnimationView");
      BLACKLOGICS_TYPE_B.put("circleimageview", "CircleImageView");
      BLACKLOGICS_TYPE_B.put("imagebutton", "ImageButton");
      BLACKLOGICS_TYPE_B.put("nestedscrollview", "NestedScrollView");
      BLACKLOGICS_TYPE_B.put("scrollview", "ScrollView");
      BLACKLOGICS_TYPE_B.put("horizontalscrollview", "HorizontalScrollView");
    }

    private static void _initLabels7() {
      BLACKLOGICS_TYPE_B.put("webview", "WebView");
    }


   private static final java.util.HashMap<String, Integer> LEGACY_BLOCK_COLORS = new java.util.HashMap<>();
   private static final java.util.HashSet<String> LEGACY_THEMED_BLOCKS = new java.util.HashSet<>();
   static {
      putLegacyBlockColorsPart1();
      putLegacyBlockColorsPart2();
      putLegacyBlockColorsPart3();
      putLegacyBlockColorsPart4();
      putLegacyBlockColorsPart5();
      putLegacyBlockColorsPart6();
      putLegacyBlockColorsPart7();
      putLegacyThemedBlocks();
   }

   private static void putLegacyBlockColorsPart1() {
      LEGACY_BLOCK_COLORS.put("webViewLoadUrl", -11899692);
      LEGACY_BLOCK_COLORS.put("mapIsEmpty", -1147626);
      LEGACY_BLOCK_COLORS.put("firebasestorageDownloadFile", -13851166);
      LEGACY_BLOCK_COLORS.put("fileutillistdir", -6190977);
      LEGACY_BLOCK_COLORS.put("bluetoothConnectStartConnectionToUuid", -13851166);
      LEGACY_BLOCK_COLORS.put("calendarViewSetDate", -11899692);
      LEGACY_BLOCK_COLORS.put("fileRemoveData", -13851166);
      LEGACY_BLOCK_COLORS.put("listSetData", -11899692);
      LEGACY_BLOCK_COLORS.put("mapViewSetMarkerVisible", -11899692);
      LEGACY_BLOCK_COLORS.put("stringContains", -10701022);
      LEGACY_BLOCK_COLORS.put("copyToClipboard", -13851166);
      LEGACY_BLOCK_COLORS.put("firebaseauthSignOutUser", -13851166);
      LEGACY_BLOCK_COLORS.put("firebaseStartListen", -13851166);
      LEGACY_BLOCK_COLORS.put("getExternalStorageDir", -6190977);
      LEGACY_BLOCK_COLORS.put("setVarBoolean", -1147626);
      LEGACY_BLOCK_COLORS.put("toNumber", -10701022);
      LEGACY_BLOCK_COLORS.put("objectanimatorSetDuration", -13851166);
      LEGACY_BLOCK_COLORS.put("soundpoolLoad", -13851166);
      LEGACY_BLOCK_COLORS.put("setBitmapFileBrightness", -6190977);
      LEGACY_BLOCK_COLORS.put("setColorFilter", -11899692);
      LEGACY_BLOCK_COLORS.put("listSmoothScrollTo", -11899692);
      LEGACY_BLOCK_COLORS.put("toString", -10701022);
      LEGACY_BLOCK_COLORS.put("mediaplayerPause", -13851166);
      LEGACY_BLOCK_COLORS.put("mediaplayerReset", -13851166);
      LEGACY_BLOCK_COLORS.put("mediaplayerStart", -13851166);
      LEGACY_BLOCK_COLORS.put("mediaplayerSeek", -13851166);
      LEGACY_BLOCK_COLORS.put("isDrawerOpen", -11899692);
      LEGACY_BLOCK_COLORS.put("objectanimatorSetRepeatMode", -13851166);
      LEGACY_BLOCK_COLORS.put("intentSetData", -13851166);
      LEGACY_BLOCK_COLORS.put("setTrackResource", -11899692);
      LEGACY_BLOCK_COLORS.put("speechToTextShutdown", -13851166);
      LEGACY_BLOCK_COLORS.put("stringJoin", -10701022);
      LEGACY_BLOCK_COLORS.put("objectanimatorStart", -13851166);
      LEGACY_BLOCK_COLORS.put("stringIndex", -10701022);
      LEGACY_BLOCK_COLORS.put("startActivity", -13851166);
      LEGACY_BLOCK_COLORS.put("setBgColor", -11899692);
      LEGACY_BLOCK_COLORS.put("dialogCancelButton", -13851166);
      LEGACY_BLOCK_COLORS.put("fileutilisdir", -6190977);
      LEGACY_BLOCK_COLORS.put("mediaplayerIsLooping", -13851166);
      LEGACY_BLOCK_COLORS.put("fileutilwrite", -6190977);
      LEGACY_BLOCK_COLORS.put("dialogDismiss", -13851166);
      LEGACY_BLOCK_COLORS.put("spnSetSelection", -11899692);
      LEGACY_BLOCK_COLORS.put("seekBarGetMax", -11899692);
      LEGACY_BLOCK_COLORS.put("bluetoothConnectIsBluetoothEnabled", -13851166);
      LEGACY_BLOCK_COLORS.put("fileutilmakedir", -6190977);
      LEGACY_BLOCK_COLORS.put("dialogShow", -13851166);
      LEGACY_BLOCK_COLORS.put("getAtListInt", -3384542);
      LEGACY_BLOCK_COLORS.put("getAtListMap", -3384542);
      LEGACY_BLOCK_COLORS.put("getAtListStr", -3384542);
      LEGACY_BLOCK_COLORS.put("decreaseInt", -1147626);
   }

   private static void putLegacyBlockColorsPart2() {
      LEGACY_BLOCK_COLORS.put("calendarSetTime", -13851166);
      LEGACY_BLOCK_COLORS.put("viewOnClick", -11899692);
      LEGACY_BLOCK_COLORS.put("mapViewZoomIn", -11899692);
      LEGACY_BLOCK_COLORS.put("mapViewZoomTo", -11899692);
      LEGACY_BLOCK_COLORS.put("firebaseDelete", -13851166);
      LEGACY_BLOCK_COLORS.put("dialogSetTitle", -13851166);
      LEGACY_BLOCK_COLORS.put("clearList", -3384542);
      LEGACY_BLOCK_COLORS.put("getVar", -3384542);
      LEGACY_BLOCK_COLORS.put("objectanimatorSetValue", -13851166);
      LEGACY_BLOCK_COLORS.put("getLocationX", -11899692);
      LEGACY_BLOCK_COLORS.put("getLocationY", -11899692);
      LEGACY_BLOCK_COLORS.put("bluetoothConnectSendData", -13851166);
      LEGACY_BLOCK_COLORS.put("ifElse", -1988310);
      LEGACY_BLOCK_COLORS.put("gyroscopeStopListen", -13851166);
      LEGACY_BLOCK_COLORS.put("firebaseauthGetUid", -13851166);
      LEGACY_BLOCK_COLORS.put("bluetoothConnectReadyConnectionToUuid", -13851166);
      LEGACY_BLOCK_COLORS.put("toStringFormat", -10701022);
      LEGACY_BLOCK_COLORS.put("objectanimatorSetRepeatCount", -13851166);
      LEGACY_BLOCK_COLORS.put("firebaseauthGetCurrentUser", -13851166);
      LEGACY_BLOCK_COLORS.put("setListMap", -3384542);
      LEGACY_BLOCK_COLORS.put("toLowerCase", -10701022);
      LEGACY_BLOCK_COLORS.put("calnedarViewSetMaxDate", -11899692);
      LEGACY_BLOCK_COLORS.put("webViewGoForward", -11899692);
      LEGACY_BLOCK_COLORS.put("webViewCanGoBack", -11899692);
      LEGACY_BLOCK_COLORS.put("seekBarSetMax", -11899692);
      LEGACY_BLOCK_COLORS.put("mapGet", -1147626);
      LEGACY_BLOCK_COLORS.put("mapPut", -1147626);
      LEGACY_BLOCK_COLORS.put("mathPi", -14435927);
      LEGACY_BLOCK_COLORS.put("resizeBitmapFileRetainRatio", -6190977);
      LEGACY_BLOCK_COLORS.put("mediaplayerGetDuration", -13851166);
      LEGACY_BLOCK_COLORS.put("mathGetDisplayWidth", -14435927);
      LEGACY_BLOCK_COLORS.put("objectanimatorCancel", -13851166);
      LEGACY_BLOCK_COLORS.put("mediaplayerSetLooping", -13851166);
      LEGACY_BLOCK_COLORS.put("insertMapToList", -3384542);
      LEGACY_BLOCK_COLORS.put("soundpoolCreate", -13851166);
      LEGACY_BLOCK_COLORS.put("random", -10701022);
      LEGACY_BLOCK_COLORS.put("repeat", -1988310);
      LEGACY_BLOCK_COLORS.put("listGetCheckedPosition", -11899692);
      LEGACY_BLOCK_COLORS.put("getJpegRotate", -6190977);
      LEGACY_BLOCK_COLORS.put("objectanimatorSetProperty", -13851166);
      LEGACY_BLOCK_COLORS.put("resizeBitmapFileWithRoundedBorder", -6190977);
      LEGACY_BLOCK_COLORS.put("dialogSetMessage", -13851166);
      LEGACY_BLOCK_COLORS.put("finishActivity", -13851166);
      LEGACY_BLOCK_COLORS.put("setVisible", -11899692);
      LEGACY_BLOCK_COLORS.put("timerCancel", -13851166);
      LEGACY_BLOCK_COLORS.put("textToSpeechShutdown", -13851166);
      LEGACY_BLOCK_COLORS.put("strToListMap", -10701022);
      LEGACY_BLOCK_COLORS.put("camerastarttakepicture", -13851166);
      LEGACY_BLOCK_COLORS.put("forever", -1988310);
      LEGACY_BLOCK_COLORS.put("stringReplaceAll", -10701022);
   }

   private static void putLegacyBlockColorsPart3() {
      LEGACY_BLOCK_COLORS.put("intentSetFlags", -13851166);
      LEGACY_BLOCK_COLORS.put("objectanimatorSetInterpolator", -13851166);
      LEGACY_BLOCK_COLORS.put("webViewGetUrl", -11899692);
      LEGACY_BLOCK_COLORS.put("webViewGoBack", -11899692);
      LEGACY_BLOCK_COLORS.put("speechToTextStartListening", -13851166);
      LEGACY_BLOCK_COLORS.put("fileutilcopy", -6190977);
      LEGACY_BLOCK_COLORS.put("fileutilmove", -6190977);
      LEGACY_BLOCK_COLORS.put("fileutilread", -6190977);
      LEGACY_BLOCK_COLORS.put("setChecked", -11899692);
      LEGACY_BLOCK_COLORS.put("spnRefresh", -11899692);
      LEGACY_BLOCK_COLORS.put("webViewClearHistory", -11899692);
      LEGACY_BLOCK_COLORS.put("bluetoothConnectGetRandomUuid", -13851166);
      LEGACY_BLOCK_COLORS.put("setClickable", -11899692);
      LEGACY_BLOCK_COLORS.put("firebaseGetChildren", -13851166);
      LEGACY_BLOCK_COLORS.put("fileSetData", -13851166);
      LEGACY_BLOCK_COLORS.put("toUpperCase", -10701022);
      LEGACY_BLOCK_COLORS.put("mapViewAddMarker", -11899692);
      LEGACY_BLOCK_COLORS.put("webViewSetCacheMode", -11899692);
      LEGACY_BLOCK_COLORS.put("calendarDiff", -13851166);
      LEGACY_BLOCK_COLORS.put("insertListInt", -3384542);
      LEGACY_BLOCK_COLORS.put("insertListMap", -3384542);
      LEGACY_BLOCK_COLORS.put("insertListStr", -3384542);
      LEGACY_BLOCK_COLORS.put("stringEquals", -10701022);
      LEGACY_BLOCK_COLORS.put("intentPutExtra", -13851166);
      LEGACY_BLOCK_COLORS.put("closeDrawer", -11899692);
      LEGACY_BLOCK_COLORS.put("mediaplayerRelease", -13851166);
      LEGACY_BLOCK_COLORS.put("toStringWithDecimal", -10701022);
      LEGACY_BLOCK_COLORS.put("stringSub", -10701022);
      LEGACY_BLOCK_COLORS.put("firebaseauthIsLoggedIn", -13851166);
      LEGACY_BLOCK_COLORS.put("fileutilisexist", -6190977);
      LEGACY_BLOCK_COLORS.put("stringLength", -10701022);
      LEGACY_BLOCK_COLORS.put("containListInt", -3384542);
      LEGACY_BLOCK_COLORS.put("containListMap", -3384542);
      LEGACY_BLOCK_COLORS.put("containListStr", -3384542);
      LEGACY_BLOCK_COLORS.put("webViewZoomIn", -11899692);
      LEGACY_BLOCK_COLORS.put("openDrawer", -11899692);
      LEGACY_BLOCK_COLORS.put("getText", -11899692);
      LEGACY_BLOCK_COLORS.put("vibratorAction", -13851166);
      LEGACY_BLOCK_COLORS.put("firebaseauthResetPassword", -13851166);
      LEGACY_BLOCK_COLORS.put("dialogOkButton", -13851166);
      LEGACY_BLOCK_COLORS.put("bluetoothConnectIsBluetoothActivated", -13851166);
      LEGACY_BLOCK_COLORS.put("firebaseauthCreateUser", -13851166);
      LEGACY_BLOCK_COLORS.put("firebaseGetPushKey", -13851166);
      LEGACY_BLOCK_COLORS.put("%", -10701022);
      LEGACY_BLOCK_COLORS.put("*", -10701022);
      LEGACY_BLOCK_COLORS.put("+", -10701022);
      LEGACY_BLOCK_COLORS.put("-", -10701022);
      LEGACY_BLOCK_COLORS.put("/", -10701022);
      LEGACY_BLOCK_COLORS.put("<", -10701022);
      LEGACY_BLOCK_COLORS.put("=", -10701022);
   }

   private static void putLegacyBlockColorsPart4() {
      LEGACY_BLOCK_COLORS.put(">", -10701022);
      LEGACY_BLOCK_COLORS.put("&&", -10701022);
      LEGACY_BLOCK_COLORS.put("if", -1988310);
      LEGACY_BLOCK_COLORS.put("||", -10701022);
      LEGACY_BLOCK_COLORS.put("not", -10701022);
      LEGACY_BLOCK_COLORS.put("trim", -10701022);
      LEGACY_BLOCK_COLORS.put("stringReverse", -10701022);
      LEGACY_BLOCK_COLORS.put("true", -10701022);
      LEGACY_BLOCK_COLORS.put("calendarFormat", -13851166);
      LEGACY_BLOCK_COLORS.put("resizeBitmapFileToCircle", -6190977);
      LEGACY_BLOCK_COLORS.put("bluetoothConnectActivateBluetooth", -13851166);
      LEGACY_BLOCK_COLORS.put("calendarGetNow", -13851166);
      LEGACY_BLOCK_COLORS.put("setBitmapFileContrast", -6190977);
      LEGACY_BLOCK_COLORS.put("firebasePush", -13851166);
      LEGACY_BLOCK_COLORS.put("break", -1988310);
      LEGACY_BLOCK_COLORS.put("false", -10701022);
      LEGACY_BLOCK_COLORS.put("mathE", -14435927);
      LEGACY_BLOCK_COLORS.put("speechToTextStopListening", -13851166);
      LEGACY_BLOCK_COLORS.put("listSetCustomViewData", -11899692);
      LEGACY_BLOCK_COLORS.put("mapClear", -1147626);
      LEGACY_BLOCK_COLORS.put("cropBitmapFileFromCenter", -6190977);
      LEGACY_BLOCK_COLORS.put("mapToStr", -10701022);
      LEGACY_BLOCK_COLORS.put("setEnable", -11899692);
      LEGACY_BLOCK_COLORS.put("calendarViewGetDate", -11899692);
      LEGACY_BLOCK_COLORS.put("adViewLoadAd", -11899692);
      LEGACY_BLOCK_COLORS.put("bluetoothConnectReadyConnection", -13851166);
      LEGACY_BLOCK_COLORS.put("mapViewMoveCamera", -11899692);
      LEGACY_BLOCK_COLORS.put("textToSpeechSetSpeechRate", -13851166);
      LEGACY_BLOCK_COLORS.put("mathAcos", -14435927);
      LEGACY_BLOCK_COLORS.put("mathAsin", -14435927);
      LEGACY_BLOCK_COLORS.put("mathAtan", -14435927);
      LEGACY_BLOCK_COLORS.put("mathCeil", -14435927);
      LEGACY_BLOCK_COLORS.put("mathSqrt", -14435927);
      LEGACY_BLOCK_COLORS.put("textToSpeechIsSpeaking", -13851166);
      LEGACY_BLOCK_COLORS.put("interstitialadShow", -13851166);
      LEGACY_BLOCK_COLORS.put("soundpoolStreamPlay", -13851166);
      LEGACY_BLOCK_COLORS.put("soundpoolStreamStop", -13851166);
      LEGACY_BLOCK_COLORS.put("spnSetData", -11899692);
      LEGACY_BLOCK_COLORS.put("getEnable", -11899692);
      LEGACY_BLOCK_COLORS.put("getTranslationX", -11899692);
      LEGACY_BLOCK_COLORS.put("getTranslationY", -11899692);
      LEGACY_BLOCK_COLORS.put("calendarAdd", -13851166);
      LEGACY_BLOCK_COLORS.put("calendarSet", -13851166);
      LEGACY_BLOCK_COLORS.put("mapGetAllKeys", -1147626);
      LEGACY_BLOCK_COLORS.put("mapContainKey", -1147626);
      LEGACY_BLOCK_COLORS.put("objectanimatorSetFromTo", -13851166);
      LEGACY_BLOCK_COLORS.put("fileutilGetLastSegmentPath", -6190977);
      LEGACY_BLOCK_COLORS.put("setTextColor", -11899692);
      LEGACY_BLOCK_COLORS.put("resizeBitmapFileToSquare", -6190977);
      LEGACY_BLOCK_COLORS.put("filepickerstartpickfiles", -13851166);
   }

   private static void putLegacyBlockColorsPart5() {
      LEGACY_BLOCK_COLORS.put("mathToDegree", -14435927);
      LEGACY_BLOCK_COLORS.put("progressBarSetIndeterminate", -11899692);
      LEGACY_BLOCK_COLORS.put("webViewClearCache", -11899692);
      LEGACY_BLOCK_COLORS.put("setRotate", -11899692);
      LEGACY_BLOCK_COLORS.put("scaleBitmapFile", -6190977);
      LEGACY_BLOCK_COLORS.put("setScaleX", -11899692);
      LEGACY_BLOCK_COLORS.put("setScaleY", -11899692);
      LEGACY_BLOCK_COLORS.put("listGetCheckedCount", -11899692);
      LEGACY_BLOCK_COLORS.put("getMapInList", -3384542);
      LEGACY_BLOCK_COLORS.put("dialogNeutralButton", -13851166);
      LEGACY_BLOCK_COLORS.put("setVarInt", -1147626);
      LEGACY_BLOCK_COLORS.put("bluetoothConnectStartConnection", -13851166);
      LEGACY_BLOCK_COLORS.put("intentSetAction", -13851166);
      LEGACY_BLOCK_COLORS.put("mathFloor", -14435927);
      LEGACY_BLOCK_COLORS.put("mapViewSetMarkerIcon", -11899692);
      LEGACY_BLOCK_COLORS.put("mapViewSetMarkerInfo", -11899692);
      LEGACY_BLOCK_COLORS.put("mathLog10", -14435927);
      LEGACY_BLOCK_COLORS.put("mathRound", -14435927);
      LEGACY_BLOCK_COLORS.put("textToSpeechSetPitch", -13851166);
      LEGACY_BLOCK_COLORS.put("mapCreateNew", -1147626);
      LEGACY_BLOCK_COLORS.put("increaseInt", -1147626);
      LEGACY_BLOCK_COLORS.put("indexListInt", -3384542);
      LEGACY_BLOCK_COLORS.put("indexListStr", -3384542);
      LEGACY_BLOCK_COLORS.put("getRotate", -11899692);
      LEGACY_BLOCK_COLORS.put("getScaleX", -11899692);
      LEGACY_BLOCK_COLORS.put("getScaleY", -11899692);
      LEGACY_BLOCK_COLORS.put("addMapToList", -3384542);
      LEGACY_BLOCK_COLORS.put("mapSize", -1147626);
      LEGACY_BLOCK_COLORS.put("mathAbs", -14435927);
      LEGACY_BLOCK_COLORS.put("mathCos", -14435927);
      LEGACY_BLOCK_COLORS.put("mathExp", -14435927);
      LEGACY_BLOCK_COLORS.put("mathLog", -14435927);
      LEGACY_BLOCK_COLORS.put("mathMax", -14435927);
      LEGACY_BLOCK_COLORS.put("mathMin", -14435927);
      LEGACY_BLOCK_COLORS.put("mathPow", -14435927);
      LEGACY_BLOCK_COLORS.put("mathSin", -14435927);
      LEGACY_BLOCK_COLORS.put("mathTan", -14435927);
      LEGACY_BLOCK_COLORS.put("setVarString", -1147626);
      LEGACY_BLOCK_COLORS.put("objectanimatorSetTarget", -13851166);
      LEGACY_BLOCK_COLORS.put("calendarGetTime", -13851166);
      LEGACY_BLOCK_COLORS.put("mathToRadian", -14435927);
      LEGACY_BLOCK_COLORS.put("setBgResource", -11899692);
      LEGACY_BLOCK_COLORS.put("gyroscopeStartListen", -13851166);
      LEGACY_BLOCK_COLORS.put("webViewStopLoading", -11899692);
      LEGACY_BLOCK_COLORS.put("setBitmapFileColorFilter", -6190977);
      LEGACY_BLOCK_COLORS.put("mapViewSetMarkerColor", -11899692);
      LEGACY_BLOCK_COLORS.put("mathGetDip", -14435927);
      LEGACY_BLOCK_COLORS.put("fileutildelete", -6190977);
      LEGACY_BLOCK_COLORS.put("setHintTextColor", -11899692);
      LEGACY_BLOCK_COLORS.put("getPackageDataDir", -6190977);
   }

   private static void putLegacyBlockColorsPart6() {
      LEGACY_BLOCK_COLORS.put("requestnetworkSetHeaders", -13851166);
      LEGACY_BLOCK_COLORS.put("setImageUrl", -11899692);
      LEGACY_BLOCK_COLORS.put("firebaseauthSignInUser", -13851166);
      LEGACY_BLOCK_COLORS.put("fileutilEndsWith", -6190977);
      LEGACY_BLOCK_COLORS.put("mapViewZoomOut", -11899692);
      LEGACY_BLOCK_COLORS.put("lengthList", -3384542);
      LEGACY_BLOCK_COLORS.put("setThumbResource", -11899692);
      LEGACY_BLOCK_COLORS.put("stringLastIndex", -10701022);
      LEGACY_BLOCK_COLORS.put("stringReplace", -10701022);
      LEGACY_BLOCK_COLORS.put("firebasestorageDelete", -13851166);
      LEGACY_BLOCK_COLORS.put("firebasestorageUploadFile", -13851166);
      LEGACY_BLOCK_COLORS.put("objectanimatorIsRunning", -13851166);
      LEGACY_BLOCK_COLORS.put("addSourceDirectly", -10701022);
      LEGACY_BLOCK_COLORS.put("mediaplayerCreate", -13851166);
      LEGACY_BLOCK_COLORS.put("intentSetScreen", -13851166);
      LEGACY_BLOCK_COLORS.put("fileutilisfile", -6190977);
      LEGACY_BLOCK_COLORS.put("listMapToStr", -10701022);
      LEGACY_BLOCK_COLORS.put("requestFocus", -11899692);
      LEGACY_BLOCK_COLORS.put("textToSpeechStop", -13851166);
      LEGACY_BLOCK_COLORS.put("spnGetSelection", -11899692);
      LEGACY_BLOCK_COLORS.put("setTranslationX", -11899692);
      LEGACY_BLOCK_COLORS.put("setTranslationY", -11899692);
      LEGACY_BLOCK_COLORS.put("setTypeface", -11899692);
      LEGACY_BLOCK_COLORS.put("fileutillength", -6190977);
      LEGACY_BLOCK_COLORS.put("firebaseauthSignInAnonymously", -13851166);
      LEGACY_BLOCK_COLORS.put("listSetItemChecked", -11899692);
      LEGACY_BLOCK_COLORS.put("stringReplaceFirst", -10701022);
      LEGACY_BLOCK_COLORS.put("setAlpha", -11899692);
      LEGACY_BLOCK_COLORS.put("setImage", -11899692);
      LEGACY_BLOCK_COLORS.put("listRefresh", -11899692);
      LEGACY_BLOCK_COLORS.put("setTitle", -13851166);
      LEGACY_BLOCK_COLORS.put("seekBarSetProgress", -11899692);
      LEGACY_BLOCK_COLORS.put("mapRemoveKey", -1147626);
      LEGACY_BLOCK_COLORS.put("getPublicDir", -6190977);
      LEGACY_BLOCK_COLORS.put("intentGetString", -13851166);
      LEGACY_BLOCK_COLORS.put("seekBarGetProgress", -11899692);
      LEGACY_BLOCK_COLORS.put("listGetCheckedPositions", -11899692);
      LEGACY_BLOCK_COLORS.put("timerAfter", -13851166);
      LEGACY_BLOCK_COLORS.put("requestnetworkStartRequestNetwork", -13851166);
      LEGACY_BLOCK_COLORS.put("timerEvery", -13851166);
      LEGACY_BLOCK_COLORS.put("fileutilStartsWith", -6190977);
      LEGACY_BLOCK_COLORS.put("webViewZoomOut", -11899692);
      LEGACY_BLOCK_COLORS.put("textToSpeechSpeak", -13851166);
      LEGACY_BLOCK_COLORS.put("deleteList", -3384542);
      LEGACY_BLOCK_COLORS.put("strToMap", -10701022);
      LEGACY_BLOCK_COLORS.put("getChecked", -11899692);
      LEGACY_BLOCK_COLORS.put("rotateBitmapFile", -6190977);
      LEGACY_BLOCK_COLORS.put("doToast", -13851166);
      LEGACY_BLOCK_COLORS.put("interstitialadCreate", -13851166);
      LEGACY_BLOCK_COLORS.put("fileGetData", -13851166);
   }

   private static void putLegacyBlockColorsPart7() {
      LEGACY_BLOCK_COLORS.put("mapViewSetMapType", -11899692);
      LEGACY_BLOCK_COLORS.put("locationManagerRemoveUpdates", -13851166);
      LEGACY_BLOCK_COLORS.put("mathGetDisplayHeight", -14435927);
      LEGACY_BLOCK_COLORS.put("webViewCanGoForward", -11899692);
      LEGACY_BLOCK_COLORS.put("mapViewSetMarkerPosition", -11899692);
      LEGACY_BLOCK_COLORS.put("firebaseStopListen", -13851166);
      LEGACY_BLOCK_COLORS.put("requestnetworkSetParams", -13851166);
      LEGACY_BLOCK_COLORS.put("firebaseAdd", -13851166);
      LEGACY_BLOCK_COLORS.put("getAlpha", -11899692);
      LEGACY_BLOCK_COLORS.put("bluetoothConnectStopConnection", -13851166);
      LEGACY_BLOCK_COLORS.put("mediaplayerIsPlaying", -13851166);
      LEGACY_BLOCK_COLORS.put("skewBitmapFile", -6190977);
      LEGACY_BLOCK_COLORS.put("setImageFilePath", -11899692);
      LEGACY_BLOCK_COLORS.put("setHint", -11899692);
      LEGACY_BLOCK_COLORS.put("setText", -11899692);
      LEGACY_BLOCK_COLORS.put("calendarViewSetMinDate", -11899692);
      LEGACY_BLOCK_COLORS.put("interstitialadLoadAd", -13851166);
      LEGACY_BLOCK_COLORS.put("addListInt", -3384542);
      LEGACY_BLOCK_COLORS.put("addListMap", -3384542);
      LEGACY_BLOCK_COLORS.put("addListStr", -3384542);
      LEGACY_BLOCK_COLORS.put("mediaplayerGetCurrent", -13851166);
      LEGACY_BLOCK_COLORS.put("bluetoothConnectGetPairedDevices", -13851166);
      LEGACY_BLOCK_COLORS.put("locationManagerRequestLocationUpdates", -13851166);
   }

   private static void putLegacyThemedBlocks() {
      LEGACY_THEMED_BLOCKS.add("getVar");
   }

   /** Lets extra blocks register their colour (palette + block drawing use this map). */
   public static void registerColor(String opcode, int colour) {
      if (opcode != null) {
         BLACKLOGICS_BUILTIN_COLORS.put(opcode, colour);
      }
   }

   public static int a(String var0, String var1) {
      if (BLACKLOGICS_BUILTIN_COLORS.containsKey(var0)) {
         return BLACKLOGICS_BUILTIN_COLORS.get(var0);
      }
      if (var1.equals("h")) {
         return -3636432;
      }
      Integer color = LEGACY_BLOCK_COLORS.get(var0);
      if (color == null) {
         return -7711273;
      }
      if (LEGACY_THEMED_BLOCKS.contains(var0)) {
         if (var1.equals("v")) {
            return -11899692;
         }
         if (var1.equals("p")) {
            return -13851166;
         }
         if (!var1.equals("l")) {
            return -1147626;
         }
      }
      return color;
   }

   public static String a(int var0) {
      switch(var0) {
      case 1:
         return "List Number";
      case 2:
         return "List String";
      case 3:
         return "List Map";
      default:
         return "";
      }
   }

   public static String a(String var0) {
      if (var0 != null && BLACKLOGICS_TYPE_A.containsKey(var0.toLowerCase())) {
         return BLACKLOGICS_TYPE_A.get(var0.toLowerCase());
      }

      byte var1;
      label192: {
         switch(var0.hashCode()) {
         case -2004438503:
            if (var0.equals("spinner")) {
               var1 = 17;
               break label192;
            }
            break;
         case -1811660373:
            if (var0.equals("soundpool")) {
               var1 = 32;
               break label192;
            }
            break;
         case -1677313857:
            if (var0.equals("requestnetwork")) {
               var1 = 39;
               break label192;
            }
            break;
         case -1673662198:
            if (var0.equals("filepicker")) {
               var1 = 38;
               break label192;
            }
            break;
         case -1558241498:
            if (var0.equals("objectanimator")) {
               var1 = 33;
               break label192;
            }
            break;
         case -1421968056:
            if (var0.equals("adview")) {
               var1 = 20;
               break label192;
            }
            break;
         case -1367751899:
            if (var0.equals("camera")) {
               var1 = 37;
               break label192;
            }
            break;
         case -1332085432:
            if (var0.equals("dialog")) {
               var1 = 30;
               break label192;
            }
            break;
         case -1197746358:
            if (var0.equals("texttospeech")) {
               var1 = 40;
               break label192;
            }
            break;
         case -1183762788:
            if (var0.equals("intent")) {
               var1 = 23;
               break label192;
            }
            break;
         case -1002626734:
            if (var0.equals("textview")) {
               var1 = 10;
               break label192;
            }
            break;
         case -961721768:
            if (var0.equals("locationmanager")) {
               var1 = 43;
               break label192;
            }
            break;
         case -889473228:
            if (var0.equals("switch")) {
               var1 = 19;
               break label192;
            }
            break;
         case -877150592:
            if (var0.equals("imageview")) {
               var1 = 13;
               break label192;
            }
            break;
         case -823676088:
            if (var0.equals("varInt")) {
               var1 = 0;
               break label192;
            }
            break;
         case -823672651:
            if (var0.equals("varMap")) {
               var1 = 3;
               break label192;
            }
            break;
         case -823666294:
            if (var0.equals("varStr")) {
               var1 = 2;
               break label192;
            }
            break;
         case -563351033:
            if (var0.equals("firebase")) {
               var1 = 27;
               break label192;
            }
            break;
         case -351639837:
            if (var0.equals("calendarview")) {
               var1 = 15;
               break label192;
            }
            break;
         case -290065014:
            if (var0.equals("speechtotext")) {
               var1 = 41;
               break label192;
            }
            break;
         case -178324674:
            if (var0.equals("calendar")) {
               var1 = 25;
               break label192;
            }
            break;
         case 3143036:
            if (var0.equals("file")) {
               var1 = 24;
               break label192;
            }
            break;
         case 3322014:
            if (var0.equals("list")) {
               var1 = 8;
               break label192;
            }
            break;
         case 3619493:
            if (var0.equals("view")) {
               var1 = 9;
               break label192;
            }
            break;
         case 62092335:
            if (var0.equals("firebaseauth")) {
               var1 = 28;
               break label192;
            }
            break;
         case 110364485:
            if (var0.equals("timer")) {
               var1 = 26;
               break label192;
            }
            break;
         case 181944945:
            if (var0.equals("listInt")) {
               var1 = 4;
               break label192;
            }
            break;
         case 181948382:
            if (var0.equals("listMap")) {
               var1 = 7;
               break label192;
            }
            break;
         case 181954739:
            if (var0.equals("listStr")) {
               var1 = 6;
               break label192;
            }
            break;
         case 235637425:
            if (var0.equals("varBool")) {
               var1 = 1;
               break label192;
            }
            break;
         case 325741829:
            if (var0.equals("gyroscope")) {
               var1 = 34;
               break label192;
            }
            break;
         case 485199813:
            if (var0.equals("mediaplayer")) {
               var1 = 31;
               break label192;
            }
            break;
         case 690484860:
            if (var0.equals("bluetoothconnect")) {
               var1 = 42;
               break label192;
            }
            break;
         case 837734913:
            if (var0.equals("mapview")) {
               var1 = 22;
               break label192;
            }
            break;
         case 1105738265:
            if (var0.equals("vibrator")) {
               var1 = 29;
               break label192;
            }
            break;
         case 1131540166:
            if (var0.equals("progressbar")) {
               var1 = 21;
               break label192;
            }
            break;
         case 1224424441:
            if (var0.equals("webview")) {
               var1 = 18;
               break label192;
            }
            break;
         case 1322145871:
            if (var0.equals("interstitialad")) {
               var1 = 35;
               break label192;
            }
            break;
         case 1345118376:
            if (var0.equals("listBool")) {
               var1 = 5;
               break label192;
            }
            break;
         case 1346661443:
            if (var0.equals("listview")) {
               var1 = 16;
               break label192;
            }
            break;
         case 1536891843:
            if (var0.equals("checkbox")) {
               var1 = 12;
               break label192;
            }
            break;
         case 1602985527:
            if (var0.equals("edittext")) {
               var1 = 11;
               break label192;
            }
            break;
         case 1719159444:
            if (var0.equals("firebasestorage")) {
               var1 = 36;
               break label192;
            }
            break;
         case 1971813019:
            if (var0.equals("seekbar")) {
               var1 = 14;
               break label192;
            }
         }

         var1 = -1;
      }

      switch(var1) {
      case 0:
         var0 = "Number";
         break;
      case 1:
         var0 = "Boolean";
         break;
      case 2:
         var0 = "String";
         break;
      case 3:
         var0 = "Map";
         break;
      case 4:
         var0 = "List Number";
         break;
      case 5:
         var0 = "List Boolean";
         break;
      case 6:
         var0 = "List String";
         break;
      case 7:
         var0 = "List Map";
         break;
      case 8:
         var0 = "List";
         break;
      case 9:
         var0 = "View";
         break;
      case 10:
         var0 = "TextView";
         break;
      case 11:
         var0 = "EditText";
         break;
      case 12:
         var0 = "CheckBox";
         break;
      case 13:
         var0 = "ImageView";
         break;
      case 14:
         var0 = "SeekBar";
         break;
      case 15:
         var0 = "CalendarView";
         break;
      case 16:
         var0 = "ListView";
         break;
      case 17:
         var0 = "Spinner";
         break;
      case 18:
         var0 = "WebView";
         break;
      case 19:
         var0 = "Switch";
         break;
      case 20:
         var0 = "AdView";
         break;
      case 21:
         var0 = "ProgressBar";
         break;
      case 22:
         var0 = "MapView";
         break;
      case 23:
         var0 = "Intent";
         break;
      case 24:
         var0 = "SharedPreferences";
         break;
      case 25:
         var0 = "Calendar";
         break;
      case 26:
         var0 = "Timer";
         break;
      case 27:
         var0 = "Firebase DB";
         break;
      case 28:
         var0 = "Firebase Auth";
         break;
      case 29:
         var0 = "Vibrator";
         break;
      case 30:
         var0 = "Dialog";
         break;
      case 31:
         var0 = "MediaPlayer";
         break;
      case 32:
         var0 = "SoundPool";
         break;
      case 33:
         var0 = "ObjectAnimator";
         break;
      case 34:
         var0 = "Gyroscope";
         break;
      case 35:
         var0 = "InterstitialAd";
         break;
      case 36:
         var0 = "FirebaseStorage";
         break;
      case 37:
         var0 = "Camera";
         break;
      case 38:
         var0 = "FilePicker";
         break;
      case 39:
         var0 = "RequestNetwork";
         break;
      case 40:
         var0 = "TextToSpeech";
         break;
      case 41:
         var0 = "SpeechToText";
         break;
      case 42:
         var0 = "BluetoothConnect";
         break;
      case 43:
         var0 = "LocationManager";
         break;
      default:
         var0 = "";
      }

      return var0;
   }

   public static String b(int var0) {
      return var0 != 3 ? "" : "Map";
   }

   public static String b(String var0) {
      if (var0 != null && BLACKLOGICS_TYPE_B.containsKey(var0.toLowerCase())) {
         return BLACKLOGICS_TYPE_B.get(var0.toLowerCase());
      }

      byte var1;
      String var2;
      label128: {
         var2 = " ";
         switch(var0.hashCode()) {
         case -2004438503:
            if (var0.equals("spinner")) {
               var1 = 11;
               break label128;
            }
            break;
         case -1811660373:
            if (var0.equals("soundpool")) {
               var1 = 25;
               break label128;
            }
            break;
         case -1677313857:
            if (var0.equals("requestnetwork")) {
               var1 = 31;
               break label128;
            }
            break;
         case -1558241498:
            if (var0.equals("objectanimator")) {
               var1 = 26;
               break label128;
            }
            break;
         case -1421968056:
            if (var0.equals("adview")) {
               var1 = 16;
               break label128;
            }
            break;
         case -1332085432:
            if (var0.equals("dialog")) {
               var1 = 23;
               break label128;
            }
            break;
         case -1197746358:
            if (var0.equals("texttospeech")) {
               var1 = 32;
               break label128;
            }
            break;
         case -1183762788:
            if (var0.equals("intent")) {
               var1 = 18;
               break label128;
            }
            break;
         case -1002626734:
            if (var0.equals("textview")) {
               var1 = 5;
               break label128;
            }
            break;
         case -961721768:
            if (var0.equals("locationmanager")) {
               var1 = 35;
               break label128;
            }
            break;
         case -889473228:
            if (var0.equals("switch")) {
               var1 = 9;
               break label128;
            }
            break;
         case -877150592:
            if (var0.equals("imageview")) {
               var1 = 7;
               break label128;
            }
            break;
         case -823672651:
            if (var0.equals("varMap")) {
               var1 = 0;
               break label128;
            }
            break;
         case -563351033:
            if (var0.equals("firebase")) {
               var1 = 27;
               break label128;
            }
            break;
         case -351639837:
            if (var0.equals("calendarview")) {
               var1 = 14;
               break label128;
            }
            break;
         case -290065014:
            if (var0.equals("speechtotext")) {
               var1 = 33;
               break label128;
            }
            break;
         case -178324674:
            if (var0.equals("calendar")) {
               var1 = 20;
               break label128;
            }
            break;
         case 3143036:
            if (var0.equals("file")) {
               var1 = 19;
               break label128;
            }
            break;
         case 3619493:
            if (var0.equals("view")) {
               var1 = 4;
               break label128;
            }
            break;
         case 62092335:
            if (var0.equals("firebaseauth")) {
               var1 = 28;
               break label128;
            }
            break;
         case 110364485:
            if (var0.equals("timer")) {
               var1 = 22;
               break label128;
            }
            break;
         case 181944945:
            if (var0.equals("listInt")) {
               var1 = 1;
               break label128;
            }
            break;
         case 181948382:
            if (var0.equals("listMap")) {
               var1 = 3;
               break label128;
            }
            break;
         case 181954739:
            if (var0.equals("listStr")) {
               var1 = 2;
               break label128;
            }
            break;
         case 325741829:
            if (var0.equals("gyroscope")) {
               var1 = 30;
               break label128;
            }
            break;
         case 485199813:
            if (var0.equals("mediaplayer")) {
               var1 = 24;
               break label128;
            }
            break;
         case 690484860:
            if (var0.equals("bluetoothconnect")) {
               var1 = 34;
               break label128;
            }
            break;
         case 837734913:
            if (var0.equals("mapview")) {
               var1 = 17;
               break label128;
            }
            break;
         case 1105738265:
            if (var0.equals("vibrator")) {
               var1 = 21;
               break label128;
            }
            break;
         case 1131540166:
            if (var0.equals("progressbar")) {
               var1 = 15;
               break label128;
            }
            break;
         case 1224424441:
            if (var0.equals("webview")) {
               var1 = 12;
               break label128;
            }
            break;
         case 1346661443:
            if (var0.equals("listview")) {
               var1 = 10;
               break label128;
            }
            break;
         case 1536891843:
            if (var0.equals("checkbox")) {
               var1 = 8;
               break label128;
            }
            break;
         case 1602985527:
            if (var0.equals("edittext")) {
               var1 = 6;
               break label128;
            }
            break;
         case 1719159444:
            if (var0.equals("firebasestorage")) {
               var1 = 29;
               break label128;
            }
            break;
         case 1971813019:
            if (var0.equals("seekbar")) {
               var1 = 13;
               break label128;
            }
         }

         var1 = -1;
      }

      switch(var1) {
      case 0:
         var0 = "a";
         break;
      case 1:
      case 2:
      case 3:
         var0 = "l";
         break;
      case 4:
      case 5:
      case 6:
      case 7:
      case 8:
      case 9:
      case 10:
      case 11:
      case 12:
      case 13:
      case 14:
      case 15:
      case 16:
      case 17:
         var0 = "v";
         break;
      case 18:
      case 19:
      case 20:
      case 21:
      case 22:
      case 23:
      case 24:
      case 25:
      case 26:
      case 27:
      case 28:
      case 29:
      case 30:
      case 31:
      case 32:
      case 33:
      case 34:
      case 35:
         var0 = "p";
         break;
      default:
         var0 = var2;
      }

      return var0;
   }
}
