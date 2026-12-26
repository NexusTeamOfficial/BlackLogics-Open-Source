/* Decompiler 668ms, total 1696ms, lines 1234 */
package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

import android.content.Context;
import android.content.res.Resources;
import android.util.Log;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

public class kq {
    // BlackLogics block labels (Command blocks Java + XML + BlocksHandler blocks)
    public static final java.util.HashMap<String, String> BL_PROFESSIONAL_LABELS = new java.util.HashMap<>();
    static {
        putCommandBlockLabels();
        putBlocksHandlerLabels();
    }

    private static void putCommandBlockLabels() {
		BL_PROFESSIONAL_LABELS.put("CommandBlockJava", "Java Command Block reference %s distance %d frontend %d backend %d command %m.Command");
		BL_PROFESSIONAL_LABELS.put("CommandBlockXML", "XML Command Block reference %s distance %d frontend %d backend %d command %m.Command");
    }

    private static void putBlocksHandlerLabels() {
		BL_PROFESSIONAL_LABELS.put("setRecyclerViewLayoutParams", "set RecyclerViewLayoutParams width %m.LayoutParam height %m.LayoutParam");
		BL_PROFESSIONAL_LABELS.put("refreshingList", "%m.listview invalidate views");
		BL_PROFESSIONAL_LABELS.put("ListViewAddHeader", "%m.listview add Header view %m.view data %s selectable? %b");
		BL_PROFESSIONAL_LABELS.put("ListViewAddFooter", "%m.listview add Footer view %m.view data %s selectable? %b");
		BL_PROFESSIONAL_LABELS.put("listViewRemoveHeader", "%m.listview remove Header %m.view");
		BL_PROFESSIONAL_LABELS.put("listViewRemoveFooter", "%m.listview remove Footer %m.view");
		BL_PROFESSIONAL_LABELS.put("progressdialogCreate", "%m.progressdialog Create in %m.activity");
		BL_PROFESSIONAL_LABELS.put("listViewSetSelection", "%m.listview set selection %d");
		BL_PROFESSIONAL_LABELS.put("EditTextdiableSuggestion", "%m.edittext disable suggestions");
		BL_PROFESSIONAL_LABELS.put("EditTextLines", "%m.edittext set lines %d");
		BL_PROFESSIONAL_LABELS.put("EditTextSingleLine", "%m.edittext singleLine? %b");
		BL_PROFESSIONAL_LABELS.put("EditTextShowError", "%m.edittext show error %s");
		BL_PROFESSIONAL_LABELS.put("EditTextSelectAll", "%m.edittext select all text");
		BL_PROFESSIONAL_LABELS.put("EditTextSetSelection", "%m.edittext set selection start %d end %d");
		BL_PROFESSIONAL_LABELS.put("EditTextSetMaxLines", "%m.edittext set max lines %d");
		BL_PROFESSIONAL_LABELS.put("EdittextGetselectionStart", "%m.edittext get selection start");
		BL_PROFESSIONAL_LABELS.put("EdittextGetselectionEnd", "%m.edittext get selection end");
		BL_PROFESSIONAL_LABELS.put("performClick", "%m.view performClick");
		BL_PROFESSIONAL_LABELS.put("AsyncTaskExecute", "%m.asynctask execute message %s");
		BL_PROFESSIONAL_LABELS.put("AsyncTaskPublishProgress", "publish progress %d");
		BL_PROFESSIONAL_LABELS.put("progressdialogSetCanceledOutside", "%m.progressdialog setCancelableWhenTouchOutside %b");
		BL_PROFESSIONAL_LABELS.put("datePickerDialogShow", "DatePickerDialog show");
		BL_PROFESSIONAL_LABELS.put("timePickerDialogShow", "%m.timepickerdialog show");
		BL_PROFESSIONAL_LABELS.put("imageCrop", "CropImageView fromFilePath %s RequestCode %d");
		BL_PROFESSIONAL_LABELS.put("isConnected", "isConnected");
		BL_PROFESSIONAL_LABELS.put("customImport", "import %s.import");
		BL_PROFESSIONAL_LABELS.put("customImport2", "import %m.import");
		BL_PROFESSIONAL_LABELS.put("customToast", "CustomToast %s textColor %m.color textSize %d bgColor %m.color cornerRadius %d gravity %m.gravity_t");
		BL_PROFESSIONAL_LABELS.put("customToastWithIcon", "CustomToastWithIcon %s textColor %m.color textSize %d bgColor %m.color cornerRadius %d gravity %m.gravity_t Icon %m.resource");
		BL_PROFESSIONAL_LABELS.put("LightStatusBar", "LightStatusBar");
		BL_PROFESSIONAL_LABELS.put("hideKeyboard", "Hide keyboard");
		BL_PROFESSIONAL_LABELS.put("showKeyboard", "Show keyboard");
		BL_PROFESSIONAL_LABELS.put("progressdialogSetTitle", "%m.progressdialog setTitle %s");
		BL_PROFESSIONAL_LABELS.put("progressdialogSetMessage", "%m.progressdialog setMessage %s");
		BL_PROFESSIONAL_LABELS.put("progressdialogSetMax", "%m.progressdialog setMax %d");
		BL_PROFESSIONAL_LABELS.put("progressdialogSetProgress", "%m.progressdialog setProgress %d");
		BL_PROFESSIONAL_LABELS.put("progressdialogSetCancelable", "%m.progressdialog setCancelable %b");
		BL_PROFESSIONAL_LABELS.put("progressdialogSetCanceled", "%m.progressdialog setCanceledOnTouchOutside %b");
		BL_PROFESSIONAL_LABELS.put("progressdialogSetStyle", "%m.progressdialog setProgressStyle %m.styleprogress");
		BL_PROFESSIONAL_LABELS.put("progressdialogDismiss", "%m.progressdialog dismiss");
		BL_PROFESSIONAL_LABELS.put("progressdialogShow", "%m.progressdialog show");
		BL_PROFESSIONAL_LABELS.put("startService", "startService %m.activity");
		BL_PROFESSIONAL_LABELS.put("stopService", "stopService %m.activity");
		BL_PROFESSIONAL_LABELS.put("sendBroadcast", "sendBroadcast %s");
		BL_PROFESSIONAL_LABELS.put("startActivityWithChooser", "StartActivity %m.intent with Chooser %s");
		BL_PROFESSIONAL_LABELS.put("finishAffinity", "Finish Affinity");
		BL_PROFESSIONAL_LABELS.put("ternaryString", "%b ? %s : %s");
		BL_PROFESSIONAL_LABELS.put("ternaryNumber", "%b ? %d : %d");
		BL_PROFESSIONAL_LABELS.put("forLoopIncrease", "for %m.varInt = %d; %b; %m.varInt++");
		BL_PROFESSIONAL_LABELS.put("notifyDataSetChanged", "RefreshData");
		BL_PROFESSIONAL_LABELS.put("getLastVisiblePosition", "%m.listview getLastVisiblePosition");
		BL_PROFESSIONAL_LABELS.put("listscrollparam", "%m.listscrollparam");
		BL_PROFESSIONAL_LABELS.put("menuInflater", "Menu get menu from file %m.menu");
		BL_PROFESSIONAL_LABELS.put("menuAddItem", "Menu add id %d title %s");
		BL_PROFESSIONAL_LABELS.put("menuAddMenuItem", "%m.menuitem add id %d title %s icon %m.resource showAsAction %m.menuaction");
		BL_PROFESSIONAL_LABELS.put("menuAddSubmenu", "Menu add %m.submenu title %s;");
		BL_PROFESSIONAL_LABELS.put("submenuAddItem", "%m.submenu add id %d title %s");
		BL_PROFESSIONAL_LABELS.put("getAssetFile", "%m.inputstream getFileFromAsset path %s");
		BL_PROFESSIONAL_LABELS.put("renameFile", "rename file path %s to %s");
		BL_PROFESSIONAL_LABELS.put("copyAssetFile", "%m.inputstream to String");
		BL_PROFESSIONAL_LABELS.put("sortListmap", "sort %m.listMap key %s isNumber %b isAscending %b");
		BL_PROFESSIONAL_LABELS.put("deleteMapFromListmap", "delete %m.varMap of %m.listMap");
		BL_PROFESSIONAL_LABELS.put("html", "html %s");
		BL_PROFESSIONAL_LABELS.put("reverse", "reverse %s");
		BL_PROFESSIONAL_LABELS.put("toHashCode", "toHashCode %s");
		BL_PROFESSIONAL_LABELS.put("stringMatches", "%s matches RegExp %s");
		BL_PROFESSIONAL_LABELS.put("stringSplitToList", "split %s RegExp %s into %m.listStr");
		BL_PROFESSIONAL_LABELS.put("mapContainValue", "%m.varMap contain value %s");
		BL_PROFESSIONAL_LABELS.put("getHeight", "%m.view getHeight");
		BL_PROFESSIONAL_LABELS.put("getWidth", "%m.view getWidth");
		BL_PROFESSIONAL_LABELS.put("removeView", "%m.view removeView %m.view");
		BL_PROFESSIONAL_LABELS.put("removeViews", "%m.view removeAllViews");
		BL_PROFESSIONAL_LABELS.put("addView", "%m.view addView %m.view");
		BL_PROFESSIONAL_LABELS.put("addViews", "%m.view addView %m.view index %d");
		BL_PROFESSIONAL_LABELS.put("setGravity", "%m.view setGravity %m.gravity_v %m.gravity_h");
		BL_PROFESSIONAL_LABELS.put("setImageIdentifier", "%m.imageview set image by name %s");
		BL_PROFESSIONAL_LABELS.put("setImageCustomRes", "%m.imageview setImage %m.image");
		BL_PROFESSIONAL_LABELS.put("getRating", "%m.ratingbar getRating");
		BL_PROFESSIONAL_LABELS.put("setRating", "%m.ratingbar setRating%d");
		BL_PROFESSIONAL_LABELS.put("setNumStars", "%m.ratingbar setNumStars %d");
		BL_PROFESSIONAL_LABELS.put("setStepSize", "%m.ratingbar setStepSize %d");
		BL_PROFESSIONAL_LABELS.put("timepickerSetIs24Hour", "%m.timepicker setIs24Hour %b");
		BL_PROFESSIONAL_LABELS.put("timepickerSetCurrentHour", "%m.timepicker setCurrentHour %d");
		BL_PROFESSIONAL_LABELS.put("timepickerSetCurrentMinute", "%m.timepicker setCurrentMinute%d");
		BL_PROFESSIONAL_LABELS.put("timepickerSetHour", "%m.timepicker setHour %d");
		BL_PROFESSIONAL_LABELS.put("timepickerSetMinute", "%m.timepicker setMinute%d");
		BL_PROFESSIONAL_LABELS.put("autoComSetData", "%m.actv setListData %m.listStr");
		BL_PROFESSIONAL_LABELS.put("setThreshold", "%m.mactv setThreshold %d");
		BL_PROFESSIONAL_LABELS.put("setTokenizer", "%m.mactv CommaTokenizer");
		BL_PROFESSIONAL_LABELS.put("multiAutoComSetData", "%m.mactv setListData %m.listStr");
		BL_PROFESSIONAL_LABELS.put("listSetSelector", "%m.listview setSelector %m.color");
		BL_PROFESSIONAL_LABELS.put("gridSetCustomViewData", "%m.gridview setGridCustomViewData %m.listMap");
		BL_PROFESSIONAL_LABELS.put("gridSetNumColumns", "%m.gridview setNumColumns %d");
		BL_PROFESSIONAL_LABELS.put("gridSetColumnWidth", "%m.gridview setColumnWidth %d");
		BL_PROFESSIONAL_LABELS.put("gridSetVerticalSpacing", "%m.gridview setVerticalSpacing %d");
		BL_PROFESSIONAL_LABELS.put("gridSetHorizontalSpacing", "%m.gridview setHorizontalSpacing %d");
		BL_PROFESSIONAL_LABELS.put("gridSetStretchMode", "%m.gridview setStretchMode %m.gridstretchmode");
		BL_PROFESSIONAL_LABELS.put("videoviewSetVideoUri", "%m.videoview setVideoUri %s");
		BL_PROFESSIONAL_LABELS.put("videoviewStart", "%m.videoview start");
		BL_PROFESSIONAL_LABELS.put("videoviewPause", "%m.videoview pause");
		BL_PROFESSIONAL_LABELS.put("videoviewStop", "%m.videoview stopPlayback");
		BL_PROFESSIONAL_LABELS.put("videoviewIsPlaying", "%m.videoview isPlaying");
		BL_PROFESSIONAL_LABELS.put("videoviewCanPause", "%m.videoview canPause");
		BL_PROFESSIONAL_LABELS.put("videoviewCanSeekForward", "%m.videoview canSeekForward");
		BL_PROFESSIONAL_LABELS.put("videoviewCanSeekBackward", "%m.videoview canSeekBackward");
		BL_PROFESSIONAL_LABELS.put("videoviewGetDuration", "%m.videoview getDuration");
		BL_PROFESSIONAL_LABELS.put("videoviewGetCurrentPosition", "%m.videoview getCurrentPosition");
		BL_PROFESSIONAL_LABELS.put("listSetTranscriptMode", "%m.listview setTranscriptMode %m.transcriptmode");
		BL_PROFESSIONAL_LABELS.put("listSetStackFromBottom", "%m.listview setStackFromBottom %b");
		BL_PROFESSIONAL_LABELS.put("setElevation", "%m.view setElevation %d");
		BL_PROFESSIONAL_LABELS.put("setTextSize", "%m.textview setTextSize %d");
		BL_PROFESSIONAL_LABELS.put("setColorFilterView", "%m.view setColorFilter %m.color with %m.porterduff");
		BL_PROFESSIONAL_LABELS.put("setCornerRadiusView", "%m.view setCornerRadius %d color %m.color");
		BL_PROFESSIONAL_LABELS.put("setGradientBackground", "%m.view setGradientBackground %m.color and %m.color");
		BL_PROFESSIONAL_LABELS.put("setStrokeView", "%m.view setStroke %d strokeColor %m.color bgColor %m.color");
		BL_PROFESSIONAL_LABELS.put("setRadiusAndStrokeView", "%m.view setCornerRadius %d stroke %d strokeColor %m.color bgColor %m.color");
		BL_PROFESSIONAL_LABELS.put("showSnackbar", "%m.view showSnackbar text %s actionText %s onClick");
		BL_PROFESSIONAL_LABELS.put("addTab", "%m.tablayout addTabTitle %s");
		BL_PROFESSIONAL_LABELS.put("setupWithViewPager", "%m.tablayout setupWithViewPager %m.viewpager");
		BL_PROFESSIONAL_LABELS.put("setInlineLabel", "%m.tablayout setInlineLabel %b");
		BL_PROFESSIONAL_LABELS.put("setTabTextColors", "%m.tablayout setTabTextColors Normal %m.color Selected %m.color");
		BL_PROFESSIONAL_LABELS.put("setTabRippleColor", "%m.tablayout setTabRippleColor %m.color");
		BL_PROFESSIONAL_LABELS.put("setSelectedTabIndicatorColor", "%m.tablayout setSelectedTabIndicatorColor %m.color");
		BL_PROFESSIONAL_LABELS.put("setSelectedTabIndicatorHeight", "%m.tablayout setSelectedTabIndicatorHeight %d");
		BL_PROFESSIONAL_LABELS.put("returnTitle", "return Title %s");
		BL_PROFESSIONAL_LABELS.put("returnFragment", "return Fragment %m.activity");
		BL_PROFESSIONAL_LABELS.put("bottomMenuAddItem", "%m.bottomnavigation add item id %d title %s icon %m.resource");
		BL_PROFESSIONAL_LABELS.put("codeviewSetCode", "%m.codeview setCode %s");
		BL_PROFESSIONAL_LABELS.put("codeviewSetTheme", "%m.codeview setTheme %m.cv_theme");
		BL_PROFESSIONAL_LABELS.put("codeviewSetLanguage", "%m.codeview setLanguage %m.cv_language");
		BL_PROFESSIONAL_LABELS.put("codeviewApply", "%m.codeview apply");
		BL_PROFESSIONAL_LABELS.put("fabIcon", "FAB set icon %m.resource");
		BL_PROFESSIONAL_LABELS.put("fabSize", "FAB setSize %m.fabsize");
		BL_PROFESSIONAL_LABELS.put("fabVisibility", "FAB setVisibility %m.fabvisible");
		BL_PROFESSIONAL_LABELS.put("setBgDrawable", "%m.view setBackgroundDrawable %m.drawable");
		BL_PROFESSIONAL_LABELS.put("setCardBackgroundColor", "%m.cardview setCardBackgroundColor %m.color");
		BL_PROFESSIONAL_LABELS.put("setCardRadius", "%m.cardview setCornerRadius %d");
		BL_PROFESSIONAL_LABELS.put("setCardElevation", "%m.cardview setCardElevation %d");
		BL_PROFESSIONAL_LABELS.put("setPreventCornerOverlap", "%m.cardview setPreventCornerOverlap %b");
		BL_PROFESSIONAL_LABELS.put("setUseCompatPadding", "%m.cardview setUseCompatPadding %b");
		BL_PROFESSIONAL_LABELS.put("spnSetCustomViewData", "%m.spinner setSpinnerCustomViewData %m.listMap");
		BL_PROFESSIONAL_LABELS.put("lottieSetAnimationFromAsset", "%m.lottie setAnimationFromAsset %s");
		BL_PROFESSIONAL_LABELS.put("lottieSetAnimationFromJson", "%m.lottie setAnimationFromJson %s");
		BL_PROFESSIONAL_LABELS.put("lottieSetAnimationFromUrl", "%m.lottie setAnimationFromUrl %s");
		BL_PROFESSIONAL_LABELS.put("lottieSetRepeatCount", "%m.lottie setRepeatCount %d");
		BL_PROFESSIONAL_LABELS.put("lottieSetSpeed", "%m.lottie setSpeed %d");
		BL_PROFESSIONAL_LABELS.put("recyclerSetCustomViewData", "%m.recyclerview setRecyclerCustomViewData %m.listMap");
		BL_PROFESSIONAL_LABELS.put("recyclerSetLayoutManager", "%m.recyclerview setLayoutManager");
		BL_PROFESSIONAL_LABELS.put("recyclerSetLayoutManagerHorizontal", "%m.recyclerview set Horizontal LayoutManager");
		BL_PROFESSIONAL_LABELS.put("recyclerSetHasFixedSize", "%m.recyclerview setHasFixedSize %b");
		BL_PROFESSIONAL_LABELS.put("recyclerSmoothScrollToPosition", "%m.recyclerview smoothScrollToPosition %d");
		BL_PROFESSIONAL_LABELS.put("recyclerScrollToPositionWithOffset", "%m.recyclerview scrollToPosition %d offset %d ");
		BL_PROFESSIONAL_LABELS.put("recyclerscrollparam", "%m.recyclerscrollparam");
		BL_PROFESSIONAL_LABELS.put("pagerscrollparam", "%m.pagerscrollparam");
		BL_PROFESSIONAL_LABELS.put("pagerSetCustomViewData", "%m.viewpager setPagerCustomViewData %m.listMap");
		BL_PROFESSIONAL_LABELS.put("pagerSetFragmentAdapter", "%m.viewpager setFragmentAdapter %m.fragmentAdapter TabCount %d");
		BL_PROFESSIONAL_LABELS.put("pagerGetOffscreenPageLimit", "%m.viewpager getOffscreenPageLimit");
		BL_PROFESSIONAL_LABELS.put("pagerSetOffscreenPageLimit", "%m.viewpager setOffscreenPageLimit %d");
		BL_PROFESSIONAL_LABELS.put("pagerGetCurrentItem", "%m.viewpager getCurrentItem");
		BL_PROFESSIONAL_LABELS.put("pagerSetCurrentItem", "%m.viewpager setCurrentItem %d");
		BL_PROFESSIONAL_LABELS.put("onSwipeRefreshLayout", "When %m.swiperefreshlayout refreshed");
		BL_PROFESSIONAL_LABELS.put("setRefreshing", "%m.swiperefreshlayout setRefreshing %b");
		BL_PROFESSIONAL_LABELS.put("viewOnLongClick", "When %m.view long clicked");
		BL_PROFESSIONAL_LABELS.put("viewOnTouch", "When %m.view touched");
		BL_PROFESSIONAL_LABELS.put("checkboxOnChecked", "When %m.checkbox checked");
		BL_PROFESSIONAL_LABELS.put("checkboxIsChecked", "isChecked");
		BL_PROFESSIONAL_LABELS.put("getBadgeCount", "%m.badgeview getBadgeCount");
		BL_PROFESSIONAL_LABELS.put("setBadgeNumber", "%m.badgeview setBadgeNumber %d");
		BL_PROFESSIONAL_LABELS.put("setBadgeString", "%m.badgeview setBadgeString %s");
		BL_PROFESSIONAL_LABELS.put("setBadgeBackground", "%m.badgeview setBadgeBackground %m.color");
		BL_PROFESSIONAL_LABELS.put("setBadgeTextColor", "%m.badgeview setBadgeTextColor %m.color");
		BL_PROFESSIONAL_LABELS.put("setBadgeTextSize", "%m.badgeview setBadgeTextSize %d");
		BL_PROFESSIONAL_LABELS.put("setCustomLetter", "%m.sidebar setCustomLetter String[] %s.inputOnly");
		BL_PROFESSIONAL_LABELS.put("setBubbleColor", "BubbleLayout %m.view setBubbleColor %m.color");
		BL_PROFESSIONAL_LABELS.put("setBubbleStrokeColor", "BubbleLayout %m.view setStrokeColor %m.color");
		BL_PROFESSIONAL_LABELS.put("setBubbleStrokeWidth", "BubbleLayout %m.view setStrokeWidth %d");
		BL_PROFESSIONAL_LABELS.put("setBubbleCornerRadius", "BubbleLayout %m.view setCornerRadius %d");
		BL_PROFESSIONAL_LABELS.put("setBubbleArrowHeight", "BubbleLayout %m.view setArrowHeight %d");
		BL_PROFESSIONAL_LABELS.put("setBubbleArrowWidth", "BubbleLayout %m.view setArrowWidth %d");
		BL_PROFESSIONAL_LABELS.put("setBubbleArrowPosition", "BubbleLayout %m.view setArrowPosition %d");
		BL_PROFESSIONAL_LABELS.put("patternToString", "%m.patternview getPattern from %m.listStr to String ");
		BL_PROFESSIONAL_LABELS.put("patternToMD5", "%m.patternview getPattern from %m.listStr to MD5");
		BL_PROFESSIONAL_LABELS.put("patternToSha1", "%m.patternview getPattern from %m.listStr to SHA1");
		BL_PROFESSIONAL_LABELS.put("patternSetDotCount", "%m.patternview setDotCount %d ");
		BL_PROFESSIONAL_LABELS.put("patternSetNormalStateColor", "%m.patternview setNormalStateColor %m.color");
		BL_PROFESSIONAL_LABELS.put("patternSetCorrectStateColor", "%m.patternview setCorrectStateColor %m.color");
		BL_PROFESSIONAL_LABELS.put("patternSetWrongStateColor", "%m.patternview setWrongStateColor %m.color");
		BL_PROFESSIONAL_LABELS.put("patternSetViewMode", "%m.patternview setViewMode %m.patternviewmode");
		BL_PROFESSIONAL_LABELS.put("patternLockClear", "%m.patternview clearPattern");
		BL_PROFESSIONAL_LABELS.put("tilSetBoxBgColor", "%m.textinputlayout setBoxBackgroundColor %m.color");
		BL_PROFESSIONAL_LABELS.put("tilSetBoxStrokeColor", "%m.textinputlayout setBoxStrokeColor %m.color");
		BL_PROFESSIONAL_LABELS.put("tilSetBoxBgMode", "%m.textinputlayout setBoxBackgroundMode %m.til_box_mode");
		BL_PROFESSIONAL_LABELS.put("tilSetBoxCornerRadii", "%m.textinputlayout setBoxCornerRadius TL %d TR %d BL %d BR %d ");
		BL_PROFESSIONAL_LABELS.put("tilSetError", "%m.textinputlayout setError %s ");
		BL_PROFESSIONAL_LABELS.put("tilSetErrorEnabled", "%m.textinputlayout setErrorEnabled %b ");
		BL_PROFESSIONAL_LABELS.put("tilSetCounterEnabled", "%m.textinputlayout setCounterEnabled %b ");
		BL_PROFESSIONAL_LABELS.put("tilSetCounterMaxLength", "%m.textinputlayout setCounterMaxLength %d ");
		BL_PROFESSIONAL_LABELS.put("tilGetCounterMaxLength", "%m.textinputlayout getCounterMaxLength");
		BL_PROFESSIONAL_LABELS.put("YTPVLifecycle", "%m.youtubeview getLifecycle");
		BL_PROFESSIONAL_LABELS.put("YTPVSetListener", "%m.youtubeview addYouTubePlayerListener VideoID %s");
		BL_PROFESSIONAL_LABELS.put("YTPVPlay", "%m.youtubeview play");
		BL_PROFESSIONAL_LABELS.put("YTPVPause", "%m.youtubeview pause");
		BL_PROFESSIONAL_LABELS.put("YTPVLoadVideo", "%m.youtubeview loadVideo videoId %s");
		BL_PROFESSIONAL_LABELS.put("YTPVCueVideo", "%m.youtubeview cueVideo videoId %s");
		BL_PROFESSIONAL_LABELS.put("YTPVSeekTo", "%m.youtubeview seekTo %d");
		BL_PROFESSIONAL_LABELS.put("dialogFragmentShow", "show DialogFragment %s");
		BL_PROFESSIONAL_LABELS.put("bottomSheetShow", "show BottomSheetDialogFragment %s");
		BL_PROFESSIONAL_LABELS.put("fragmentDismiss", "%m.fragment dismiss");
		BL_PROFESSIONAL_LABELS.put("launchApp", "%m.intent set app package %s");
		BL_PROFESSIONAL_LABELS.put("changeStatebarColour", "%m.activity set statebar color %m.color");
		BL_PROFESSIONAL_LABELS.put("Dialog SetIcon", "%m.dialog setIcon %m.resource_bg");
		// --- Sketchware Pro parity blocks ---
		BL_PROFESSIONAL_LABELS.put("listAddAll", "%m.listStr addAll from %m.list");
		BL_PROFESSIONAL_LABELS.put("caseNumAnd", "case %d and");
		BL_PROFESSIONAL_LABELS.put("caseStrAnd", "case %s and");
		BL_PROFESSIONAL_LABELS.put("isEmpty", "%s isEmpty");
		BL_PROFESSIONAL_LABELS.put("instanceOfOperator", "%s instanceOf %s");
		BL_PROFESSIONAL_LABELS.put("strParseInteger", "parse int %s");
		BL_PROFESSIONAL_LABELS.put("stringSubSingle", "%s subString %d");
		BL_PROFESSIONAL_LABELS.put("checkViewVisibility", "visibility of %m.view equals %m.visible");
		BL_PROFESSIONAL_LABELS.put("viewGetChildAt", "%m.view getChildAt %d");
		BL_PROFESSIONAL_LABELS.put("webviewGetProgress", "%m.webview getProgress");
		BL_PROFESSIONAL_LABELS.put("fileCanExecute", "%m.File canExecute");
		BL_PROFESSIONAL_LABELS.put("fileCanRead", "%m.File canRead");
		BL_PROFESSIONAL_LABELS.put("fileCanWrite", "%m.File canWrite");
		BL_PROFESSIONAL_LABELS.put("fileContainsData", "%m.file contains %s");
		BL_PROFESSIONAL_LABELS.put("fileGetName", "%m.File getName");
		BL_PROFESSIONAL_LABELS.put("fileGetParent", "%m.File getParent");
		BL_PROFESSIONAL_LABELS.put("fileGetPath", "%m.File getPath");
		BL_PROFESSIONAL_LABELS.put("fileIsHidden", "%m.File isHidden");
		BL_PROFESSIONAL_LABELS.put("fileutilcopydir", "copy dir path %s to path %s");
		BL_PROFESSIONAL_LABELS.put("intentHasExtra", "Activity hasExtra key %s");
		BL_PROFESSIONAL_LABELS.put("intentRemoveExtra", "%m.intent removeExtra key %s");
		BL_PROFESSIONAL_LABELS.put("intentSetType", "%m.intent setType %s");
		BL_PROFESSIONAL_LABELS.put("bannerAdViewLoadAd", "%m.adview load");
		BL_PROFESSIONAL_LABELS.put("rewardedVideoAdLoad", "%m.videoad load in %m.activity");
		BL_PROFESSIONAL_LABELS.put("rewardedVideoAdShow", "%m.videoad show in %m.activity");
		BL_PROFESSIONAL_LABELS.put("signInButtonSetColorScheme", "%m.signinbutton setColorScheme %m.SignButtonColor");
		BL_PROFESSIONAL_LABELS.put("signInButtonSetSize", "%m.signinbutton setSize %m.SignButtonSize");
		BL_PROFESSIONAL_LABELS.put("otpViewGetOTPText", "%m.otpview getOTPText");
		BL_PROFESSIONAL_LABELS.put("otpViewSetFieldCount", "%m.otpview setFieldCount %d");
		BL_PROFESSIONAL_LABELS.put("otpViewSetOTPListener", "%m.otpview onOTPEntered -> _otp");
		BL_PROFESSIONAL_LABELS.put("otpViewSetOTPText", "%m.otpview setOTPText %s");
		BL_PROFESSIONAL_LABELS.put("getResStr", "%m.string getResStr");
		BL_PROFESSIONAL_LABELS.put("ViewPagerNotifyOnDtatChange", "%m.viewpager notifyDataSetChanged");
		BL_PROFESSIONAL_LABELS.put("returnMap", "return %m.varMap");
		BL_PROFESSIONAL_LABELS.put("returnListStr", "return %m.listStr");
		BL_PROFESSIONAL_LABELS.put("returnListMap", "return %m.listMap");
		BL_PROFESSIONAL_LABELS.put("returnView", "return %m.view");
		BL_PROFESSIONAL_LABELS.put("repeatKnownNum", "repeat %d: %s.inputOnly ++");
		BL_PROFESSIONAL_LABELS.put("whileLoop", "while %b");
		BL_PROFESSIONAL_LABELS.put("tryCatch", "try");
		BL_PROFESSIONAL_LABELS.put("switchStr", "switch %s");
		BL_PROFESSIONAL_LABELS.put("switchNum", "switch %d");
		BL_PROFESSIONAL_LABELS.put("caseStr", "case %s");
		BL_PROFESSIONAL_LABELS.put("caseNum", "case %d");
		BL_PROFESSIONAL_LABELS.put("defaultSwitch", "default");
		BL_PROFESSIONAL_LABELS.put("returnString", "return %s");
		BL_PROFESSIONAL_LABELS.put("returnNumber", "return %d");
		BL_PROFESSIONAL_LABELS.put("returnBoolean", "return %b");
		BL_PROFESSIONAL_LABELS.put("reverseList", "reverse %m.list");
		BL_PROFESSIONAL_LABELS.put("shuffleList", "shuffle %m.list");
		BL_PROFESSIONAL_LABELS.put("sortList", "sort %m.listStr");
		BL_PROFESSIONAL_LABELS.put("sortListnum", "sort %m.listInt");
		BL_PROFESSIONAL_LABELS.put("swapInList", "swap %m.list position %d with %d");
		BL_PROFESSIONAL_LABELS.put("getMapAtPosListmap", "get Map at %d of %m.listMap");
		BL_PROFESSIONAL_LABELS.put("setMapAtPosListmap", "set %m.varMap at %d of %m.listMap");
		BL_PROFESSIONAL_LABELS.put("setAtPosListstr", "set %s at %d of %m.listStr");
		BL_PROFESSIONAL_LABELS.put("setAtPosListnum", "set %d at %d of %m.listInt");
		BL_PROFESSIONAL_LABELS.put("GsonListTojsonString", "%m.list to JSON String");
		BL_PROFESSIONAL_LABELS.put("GsonStringToListString", "JSON %s to %m.listStr");
		BL_PROFESSIONAL_LABELS.put("GsonStringToListNumber", "JSON %s to %m.listInt");
		BL_PROFESSIONAL_LABELS.put("hashmapGetNumber", "%m.varMap get number key %s");
		BL_PROFESSIONAL_LABELS.put("hashmapPutNumber", "%m.varMap put key %s value int %d");
		BL_PROFESSIONAL_LABELS.put("hashmapPutNumber2", "%m.varMap put key %s value double %d");
		BL_PROFESSIONAL_LABELS.put("hashmapGetBoolean", "%m.varMap get boolean key %s");
		BL_PROFESSIONAL_LABELS.put("hashmapPutBoolean", "%m.varMap put key %s value %b");
		BL_PROFESSIONAL_LABELS.put("hashmapGetMap", "%m.varMap get Map key %s");
		BL_PROFESSIONAL_LABELS.put("hashmapPutMap", "%m.varMap put key %s value %m.varMap");
		BL_PROFESSIONAL_LABELS.put("hashmapListstr", "%m.varMap get List String key %s");
		BL_PROFESSIONAL_LABELS.put("hashmapPutListstr", "%m.varMap put key %s value %m.listStr");
		BL_PROFESSIONAL_LABELS.put("hashmapGetListmap", "%m.varMap get List Map key %s");
		BL_PROFESSIONAL_LABELS.put("hashmapPutListmap", "%m.varMap put key %s value %m.listMap");
		BL_PROFESSIONAL_LABELS.put("asdBoolean", "boolean %s.inputOnly");
		BL_PROFESSIONAL_LABELS.put("asdNumber", "number %s.inputOnly");
		BL_PROFESSIONAL_LABELS.put("asdString", "string %s.inputOnly");
		BL_PROFESSIONAL_LABELS.put("RepeatKnownNumDescending", "repeat %d: %s.inputOnly --");
		BL_PROFESSIONAL_LABELS.put("interstitialAdLoad", "%m.interstitialad load in %m.activity");
		BL_PROFESSIONAL_LABELS.put("interstitialAdShow", "%m.interstitialad show ad in %m.activity");
		BL_PROFESSIONAL_LABELS.put("interstitialAdIsLoaded", "%m.interstitialad is loaded");
		BL_PROFESSIONAL_LABELS.put("interstitialAdRegisterFullScreenContentCallback", "%m.interstitialad register fullscreen content callbacks (This Block isn't needed anymore, please remove it)");
		BL_PROFESSIONAL_LABELS.put("rewardedAdRegisterFullScreenContentCallback", "%m.videoad register fullscreen content callbacks (This Block isn't needed anymore, please remove it)");
		BL_PROFESSIONAL_LABELS.put("getResString", "get String from %m.ResString");
    }

    private static kq a;
    private HashMap<String, String> b;
    private HashMap<String, String> c;
    private String d = fe.g();
    private boolean e;
    private final String f = "block";
    private final String g = "root_spec";
    
    private kq() {
        if (this.b == null) {
            this.b = new HashMap();
        }
        
        if (this.c == null) {
            this.c = new HashMap();
        }
        
    }
    
    public static kq a() {
        if (a == null) {
            synchronized(kq.class){}
            
            Throwable var10000;
            boolean var10001;
            label191: {
                label190: {
                    try {
                        if (a != null) {
                            break label190;
                        }
                    } catch (Throwable var20) {
                        var10000 = var20;
                        var10001 = false;
                        break label191;
                    }
                    
                    try {
                        kq var0 = new kq();
                        a = var0;
                    } catch (Throwable var19) {
                        var10000 = var19;
                        var10001 = false;
                        break label191;
                    }
                }
                
                label184:
                try {
                    return a;
                } catch (Throwable var18) {
                    var10000 = var18;
                    var10001 = false;
                    break label184;
                }
            }
            
            while(true) {
                Throwable var21 = var10000;
                
                try {
                    throw var21;
                } catch (Throwable var17) {
                    var10000 = var17;
                    var10001 = false;
                    continue;
                }
            }
        } else {
            return a;
        }
    }
    
    private HashMap<String, String> b(String path) {
        HashMap<String, String> map = new HashMap<>();
        InputStreamReader reader = null;
        FileInputStream fis = null;
        try {
            File file = new File(path);
            if (!file.exists()) return map;
            
            XmlPullParser parser = XmlPullParserFactory.newInstance().newPullParser();
            fis = new FileInputStream(file);
            reader = new InputStreamReader(fis, "UTF-8");
            parser.setInput(reader);
            
            int eventType = parser.getEventType();
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG && "string".equals(parser.getName())) {
                    String key = parser.getAttributeValue(null, "name");
                    String value = parser.nextText();
                    map.put(key, value);
                }
                eventType = parser.next();
            }
            e = true; // <-- Boolean
            if (fis != null) fis.close();
            if (reader != null) reader.close();
        } catch (Exception ex) {
            e = false; // <-- Boolean
            try {
                if (fis != null) fis.close();
            } catch (Exception ignored) {}
            try {
                if (reader != null) reader.close();
            } catch (Exception ignored) {}
        } catch (Throwable t) {
            try {
                if (fis != null) fis.close();
            } catch (Exception ignored) {}
            try {
                if (reader != null) reader.close();
            } catch (Exception ignored) {}
            throw t;
        }
        return map;
    }
    
    public String a(Context var1, int var2) {
        return this.a(var1.getResources(), var2);
    }
    
    public String a(Context var1, int var2, Object... var3) {
        return this.a(var1.getResources(), var2, var3);
    }
    
    public String a(Context var1, String var2) {
        if (this.b == null) {
            this.b = new HashMap();
        }
        
        if (this.b.isEmpty()) {
            this.e = false;
            this.b = this.a(this.d);
        }
        
        if (this.c == null) {
            this.c = new HashMap();
        }
        
        if (this.c.isEmpty()) {
            this.b(var1);
        }
        
        var2 = (String)this.c.get(var2);
        String var3 = var2;
        if (var2 == null) {
            var3 = "";
        }
        
        return var3;
    }
    
    public String a(Context var1, String var2, String var3) {
        if (this.b == null) {
            this.b = new HashMap();
        }
        
        boolean var5 = this.b.isEmpty();
        byte var4 = 0;
        if (var5) {
            this.e = false;
            this.b = this.a(this.d);
        }
        
        if (this.c == null) {
            this.c = new HashMap();
        }
        
        if (this.c.isEmpty()) {
            this.b(var1);
        }
        
        label159: {
            switch(var3.hashCode()) {
                case -2117913147:
                if (var3.equals("onStartTrackingTouch")) {
                    var4 = 9;
                    break label159;
                }
                break;
                case -2067423513:
                if (var3.equals("onSpeechError")) {
                    var4 = 33;
                    break label159;
                }
                break;
                case -1865337024:
                if (var3.equals("onResponse")) {
                    var4 = 30;
                    break label159;
                }
                break;
                case -1809154262:
                if (var3.equals("onDataReceived")) {
                    var4 = 35;
                    break label159;
                }
                break;
                case -1779618840:
                if (var3.equals("onProgressChanged")) {
                    var4 = 8;
                    break label159;
                }
                break;
                case -1358405466:
                if (var3.equals("onMapReady")) {
                    var4 = 39;
                    break label159;
                }
                break;
                case -1351902487:
                if (var3.equals("onClick")) {
                    break label159;
                }
                break;
                case -1215328199:
                if (var3.equals("onDeleteSuccess")) {
                    var4 = 24;
                    break label159;
                }
                break;
                case -1153785290:
                if (var3.equals("onAnimationEnd")) {
                    var4 = 12;
                    break label159;
                }
                break;
                case -891988931:
                if (var3.equals("onDateChange")) {
                    var4 = 15;
                    break label159;
                }
                break;
                case -837428873:
                if (var3.equals("onChildChanged")) {
                    var4 = 17;
                    break label159;
                }
                break;
                case -821066400:
                if (var3.equals("onLocationChanged")) {
                    var4 = 41;
                    break label159;
                }
                break;
                case -749253875:
                if (var3.equals("onUploadProgress")) {
                    var4 = 20;
                    break label159;
                }
                break;
                case -732782352:
                if (var3.equals("onConnectionStopped")) {
                    var4 = 38;
                    break label159;
                }
                break;
                case -719893013:
                if (var3.equals("onConnectionError")) {
                    var4 = 37;
                    break label159;
                }
                break;
                case -672992515:
                if (var3.equals("onAnimationStart")) {
                    var4 = 11;
                    break label159;
                }
                break;
                case -609996822:
                if (var3.equals("onConnected")) {
                    var4 = 34;
                    break label159;
                }
                break;
                case -584901992:
                if (var3.equals("onCheckedChange")) {
                    var4 = 1;
                    break label159;
                }
                break;
                case -507667891:
                if (var3.equals("onItemSelected")) {
                    var4 = 2;
                    break label159;
                }
                break;
                case -505277536:
                if (var3.equals("onPageFinished")) {
                    var4 = 7;
                    break label159;
                }
                break;
                case -484536541:
                if (var3.equals("onChildRemoved")) {
                    var4 = 18;
                    break label159;
                }
                break;
                case -376002870:
                if (var3.equals("onErrorResponse")) {
                    var4 = 31;
                    break label159;
                }
                break;
                case 80616227:
                if (var3.equals("onUploadSuccess")) {
                    var4 = 22;
                    break label159;
                }
                break;
                case 136827711:
                if (var3.equals("onAnimationCancel")) {
                    var4 = 13;
                    break label159;
                }
                break;
                case 162093458:
                if (var3.equals("onBindCustomView")) {
                    var4 = 14;
                    break label159;
                }
                break;
                case 249705131:
                if (var3.equals("onFailure")) {
                    var4 = 25;
                    break label159;
                }
                break;
                case 264008033:
                if (var3.equals("onDataSent")) {
                    var4 = 36;
                    break label159;
                }
                break;
                case 372583555:
                if (var3.equals("onChildAdded")) {
                    var4 = 16;
                    break label159;
                }
                break;
                case 378110312:
                if (var3.equals("onTextChanged")) {
                    var4 = 5;
                    break label159;
                }
                break;
                case 445802034:
                if (var3.equals("onCancelled")) {
                    var4 = 19;
                    break label159;
                }
                break;
                case 694589214:
                if (var3.equals("onSpeechResult")) {
                    var4 = 32;
                    break label159;
                }
                break;
                case 805710389:
                if (var3.equals("onItemClicked")) {
                    var4 = 3;
                    break label159;
                }
                break;
                case 1170737640:
                if (var3.equals("onPictureTaken")) {
                    var4 = 26;
                    break label159;
                }
                break;
                case 1348442836:
                if (var3.equals("onDownloadProgress")) {
                    var4 = 21;
                    break label159;
                }
                break;
                case 1348605570:
                if (var3.equals("onPictureTakenCancel")) {
                    var4 = 27;
                    break label159;
                }
                break;
                case 1395209852:
                if (var3.equals("onDownloadSuccess")) {
                    var4 = 23;
                    break label159;
                }
                break;
                case 1586033095:
                if (var3.equals("onStopTrackingTouch")) {
                    var4 = 10;
                    break label159;
                }
                break;
                case 1710477203:
                if (var3.equals("onPageStarted")) {
                    var4 = 6;
                    break label159;
                }
                break;
                case 1757061906:
                if (var3.equals("onFilesPickedCancel")) {
                    var4 = 29;
                    break label159;
                }
                break;
                case 1803231982:
                if (var3.equals("onMarkerClicked")) {
                    var4 = 40;
                    break label159;
                }
                break;
                case 1979400473:
                if (var3.equals("onItemLongClicked")) {
                    var4 = 4;
                    break label159;
                }
                break;
                case 2087273080:
                if (var3.equals("onFilesPicked")) {
                    var4 = 28;
                    break label159;
                }
            }
            
            var4 = -1;
        }
        
        // Any known root event (including TabLayout / Material extras) uses "when <id> <event> <params>"
        String var6 = (String)this.c.get(var3);
        if (var6 == null) {
            var6 = "";
        }
        // Ensure %x.param tokens from eu.c() are present even if resource string omitted them
        try {
            java.util.ArrayList<String> rp = eu.c(var3);
            if (rp != null) {
                for (int ri = 0; ri < rp.size(); ri++) {
                    String tok = rp.get(ri);
                    if (tok != null && tok.length() > 0 && (var6 == null || !var6.contains(tok))) {
                        var6 = (var6 == null || var6.length() == 0) ? (var3 + " " + tok) : (var6 + " " + tok);
                    }
                }
            }
        } catch (Throwable ignore) {}
        if (var4 >= 0 || (this.c != null && this.c.containsKey(var3))) {
            StringBuilder var8 = new StringBuilder();
            var8.append(this.a(var1, R.string.root_spec_common_when));
            var8.append(" ");
            var8.append(var2);
            var8.append(" ");
            var8.append(var6);
            return var8.toString();
        }
        // Unknown event but we may still have params — return bare event+params
        if (var6 != null && var6.length() > 0) return var6;
        return var6;
    }
    
    public String a(Context var1, String var2, ArrayList<String> var3) {
        int var4 = var3.size();
        boolean var8 = true;
        byte var7 = 0;
        if (var4 > 1) {
            var4 = var3.size() - 1;
        } else {
            var4 = 0;
        }
        
        if (this.b == null) {
            this.b = new HashMap();
        }
        
        if (this.b.isEmpty()) {
            this.e = false;
            this.b = this.a(this.d);
        }
        
        boolean var5;
        int var6;
        StringBuilder var9;
        StringBuilder var11;
        String var12;
        String var17;
        String var18;
        label99: {
            var11 = new StringBuilder(1024);
            var9 = new StringBuilder();
            var9.append(var2);
            var9.append("_head");
            var17 = var9.toString();
            StringBuilder var10 = new StringBuilder();
            var10.append(var2);
            var10.append("_tail");
            var12 = var10.toString();
            if (this.b != null && this.b.containsKey(var17) && this.b.containsKey(var12)) {
                var6 = 0;
                
                do {
                    var5 = var8;
                    if (var6 >= var4) {
                        break label99;
                    }
                    
                    var10 = new StringBuilder();
                    var10.append(var2);
                    var10.append("_body_");
                    ++var6;
                    var10.append(var6);
                    var18 = var10.toString();
                } while(this.b.containsKey(var18));
            }
            
            var5 = false;
        }
        
        if (var5) {
            var17 = (String)this.b.get(var17);
        } else {
            try {
                var17 = var1.getResources().getString(var1.getResources().getIdentifier(var17, "string", var1.getPackageName()));
            } catch (Exception var15) {
                var17 = "";
            }
        }
        
        var18 = var17;
        if (var17 == null) {
            var18 = "";
        }
        
        var11.append(var18);
        var6 = var7;
        if (var3.size() > 0) {
            if (var11.length() > 0) {
                var11.append(" ");
            }
            
            var11.append((String)var3.get(0));
            var6 = var7;
        }
        
        for(; var6 < var4; var11.append((String)var3.get(var6))) {
            var9 = new StringBuilder();
            var9.append(var2);
            var9.append("_body_");
            ++var6;
            var9.append(var6);
            var17 = var9.toString();
            if (var5) {
                var17 = (String)this.b.get(var17);
            } else {
                try {
                    var17 = var1.getResources().getString(var1.getResources().getIdentifier(var17, "string", var1.getPackageName()));
                } catch (Exception var14) {
                    var17 = "";
                }
            }
            
            var18 = var17;
            if (var17 == null) {
                var18 = "";
            }
            
            if (var18.length() > 0) {
                var11.append(" ");
            }
            
            var11.append(var18);
            if (var11.length() > 0) {
                var11.append(" ");
            }
        }
        
        String var16;
        if (var5) {
            var16 = (String)this.b.get(var12);
        } else {
            try {
                var16 = var1.getResources().getString(var1.getResources().getIdentifier(var12, "string", var1.getPackageName()));
            } catch (Exception var13) {
                var16 = "";
            }
        }
        
        var2 = var16;
        if (var16 == null) {
            var2 = "";
        }
        
        if (var11.length() > 0 && var2.length() > 0) {
            var11.append(" ");
        }
        
        var11.append(var2);
        return var11.toString();
    }
    
    public String a(Resources var1, int var2) {
        String var3 = var1.getResourceEntryName(var2);
        if (this.b == null) {
            this.b = new HashMap();
        }
        
        try {
            if (this.b.isEmpty()) {
                this.e = false;
                this.b = this.a(this.d);
            }
            
            if (this.b.containsKey(var3) && this.b.get(var3) != null && ((String)this.b.get(var3)).length() > 0) {
                var3 = ((String)this.b.get(var3)).replaceAll("\\\\\\'", "'").replaceAll("\\\\\\\"", "\"").replaceAll("\\\\n", "\\\n");
                return var3;
            }
        } catch (Exception var4) {
            return var1.getString(var2);
        }
        
        return var1.getString(var2);
    }
    
    public String a(Resources var1, int var2, Object... var3) {
        String var12 = var1.getResourceEntryName(var2);
        if (this.b == null) {
            this.b = new HashMap();
        }
        
        boolean var8 = this.b.isEmpty();
        int var4 = 0;
        if (var8) {
            this.e = false;
            this.b = this.a(this.d);
        }
        
        String var9;
        label111: {
            Exception var10000;
            label99: {
                boolean var10001;
                try {
                    if (!this.b.containsKey(var12) || this.b.get(var12) == null || ((String)this.b.get(var12)).length() <= 0) {
                        return var1.getString(var2, var3);
                    }
                } catch (Exception var20) {
                    var10000 = var20;
                    var10001 = false;
                    break label99;
                }
                
                try {
                    var9 = ((String)this.b.get(var12)).replaceAll("\\\\\\'", "'").replaceAll("\\\\\\\"", "\"").replaceAll("\\\\n", "\\\n");
                } catch (Exception var19) {
                    var10000 = var19;
                    var10001 = false;
                    break label99;
                }
                
                int var7;
                try {
                    var7 = var3.length;
                } catch (Exception var18) {
                    var10000 = var18;
                    var10001 = false;
                    break label99;
                }
                
                int var5;
                String var10;
                for(var5 = 0; var4 < var7; var9 = var10) {
                    Object var11 = var3[var4];
                    int var6 = var5;
                    var10 = var9;
                    
                    label102: {
                        try {
                            if (!var9.contains("%")) {
                                break label102;
                            }
                        } catch (Exception var17) {
                            var10000 = var17;
                            var10001 = false;
                            break label99;
                        }
                        
                        String var22;
                        try {
                            var22 = var11.toString();
                        } catch (Exception var15) {
                            var10000 = var15;
                            var10001 = false;
                            break label99;
                        }
                        
                        var10 = var22;
                        
                        label71: {
                            try {
                                if (!var22.equals("\\n")) {
                                    break label71;
                                }
                            } catch (Exception var16) {
                                var10000 = var16;
                                var10001 = false;
                                break label99;
                            }
                            
                            var10 = "\\\\n";
                        }
                        
                        try {
                            var10 = var9.replaceFirst("%s", var10);
                        } catch (Exception var14) {
                            var10000 = var14;
                            var10001 = false;
                            break label99;
                        }
                        
                        var6 = var5 + 1;
                    }
                    
                    ++var4;
                    var5 = var6;
                }
                
                try {
                    if (var5 != var3.length) {
                        return var1.getString(var2, var3);
                    }
                    
                    var8 = var9.contains("%");
                    break label111;
                } catch (Exception var13) {
                    var10000 = var13;
                    var10001 = false;
                }
            }
            
            Exception var23 = var10000;
            StringBuilder var21 = new StringBuilder();
            var21.append("Faild to load (");
            var21.append(var12);
            var21.append(")");
            Log.e("ERROR", var21.toString(), var23);
            return var1.getString(var2, var3);
        }
        
        if (!var8) {
            return var9;
        } else {
            return var1.getString(var2, var3);
        }
    }
    
    public HashMap<String, String> a(String var1) {
        HashMap var2 = new HashMap();
        kk var4 = new kk();
        lb var3 = new lb();
        if (!(new File(var1)).exists()) {
            return var2;
        } else {
            HashMap var8;
            HashMap var10;
            try {
                byte[] var11 = var4.f(var1);
                byte[] var9 = var3.b(var11);
                var10 = this.a(var9);
            } catch (Exception var7) {
                var8 = var2;
                return var8;
            }
            
            
            var8 = var10;
            return var8;
        }
    }
    
    public HashMap<String, String> a(byte[] bytes) {
        HashMap<String, String> map = new HashMap<>();
        InputStreamReader reader = null;
        ByteArrayInputStream bais = null;
        try {
            XmlPullParser parser = XmlPullParserFactory.newInstance().newPullParser();
            bais = new ByteArrayInputStream(bytes);
            reader = new InputStreamReader(bais, "UTF-8");
            parser.setInput(reader);
            
            int eventType = parser.getEventType();
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG && "string".equals(parser.getName())) {
                    String key = parser.getAttributeValue(null, "name");
                    String value = parser.nextText();
                    map.put(key, value);
                }
                eventType = parser.next();
            }
            e = true; // <-- changed from 1 to true
            if (bais != null) bais.close();
            if (reader != null) reader.close();
        } catch (Exception ex) {
            e = false; // <-- changed from 0 to false
            try {
                if (bais != null) bais.close();
            } catch (Exception ignored) {}
            try {
                if (reader != null) reader.close();
            } catch (Exception ignored) {}
        } catch (Throwable t) {
            try {
                if (bais != null) bais.close();
            } catch (Exception ignored) {}
            try {
                if (reader != null) reader.close();
            } catch (Exception ignored) {}
            throw t;
        }
        return map;
    }
    
    
    public boolean a(Context var1) {
        if (this.b == null) {
            this.b = new HashMap();
        }
        
        if (this.b != null) {
            this.b.clear();
        }
        
        this.b = this.a(this.d);
        this.b(var1);
        boolean var2;
        if (!this.b.isEmpty() && this.e) {
            var2 = true;
        } else {
            var2 = false;
        }
        
        return var2;
    }
    
    public void b() {
        if (this.b != null) {
            this.b.clear();
            this.b = null;
        }
        
        if (this.c != null) {
            this.c.clear();
            this.c = null;
        }
        
    }
    
    protected void b(Context var1) {
        this.c = new HashMap();
        this.registerRootSpecs(var1);
        this.registerViewAndMapBlocks(var1);
        this.registerListAndLoopBlocks(var1);
        this.registerConditionAndOperatorBlocks(var1);
        this.registerStringAndNumberBlocks(var1);
        this.registerActivityMenuAndHelperBlocks(var1);
        this.registerMathBlocks(var1);
        this.registerViewPropertyBlocks(var1);
        this.registerVideoChipAndTextWidgetBlocks(var1);
        this.registerWebCalendarAndMapBlocks(var1);
        this.registerIntentAndFileBlocks(var1);
        this.registerDialogMediaAndAnimationBlocks(var1);
        this.registerFirebaseAndSensorBlocks(var1);
        this.registerCameraAndFileUtilBlocks(var1);
        this.registerToastAndImageBlocks(var1);
        this.registerSpeechBlocks(var1);
        this.registerBluetoothAndLocationBlocks(var1);
        this.registerBlocksHandlerBlocks(var1);
    }


    private void registerRootSpecs(Context var1) {
        this.c(var1, "initializeLogic");
        this.c(var1, "onBackPressed");
        this.c(var1, "onPostCreate");
        this.c(var1, "onStart");
        this.c(var1, "onStop");
        this.c(var1, "onDestroy");
        this.c(var1, "onResume");
        this.c(var1, "onPause");
        this.c(var1, "moreBlock");
        this.c(var1, "onClick");
        this.c(var1, "onCheckedChange");
        this.c(var1, "onItemSelected");
        this.c(var1, "onItemClicked");
        this.c(var1, "onItemLongClicked");
        this.c(var1, "onTabSelected");
        this.c(var1, "onTabUnselected");
        this.c(var1, "onTabReselected");
        this.c(var1, "onNavigationItemSelected");
        this.c(var1, "onRefresh");
        this.c(var1, "onPageSelected");
        this.c(var1, "onPageScrolled");
        this.c(var1, "onPageScrollStateChanged");
        this.c(var1, "onQueryTextSubmit");
        this.c(var1, "onQueryTextChange");
        this.c(var1, "onTimeChanged");
        this.c(var1, "onRatingChanged");
        this.c(var1, "onValueChange");
        this.c(var1, "onScrollChange");
        this.c(var1, "onLongClick");
        this.c(var1, "onTouch");
        this.c(var1, "onFocusChange");
        this.c(var1, "onEditorAction");
        this.c(var1, "onScrolled");
        this.c(var1, "onScrollStateChanged");
        this.c(var1, "shouldOverrideUrlLoading");
        this.c(var1, "onNothingSelected");
        this.c(var1, "beforeTextChanged");
        this.c(var1, "afterTextChanged");
        this.c(var1, "onDrawerOpened");
        this.c(var1, "onDrawerClosed");
        this.c(var1, "onDrawerSlide");
        this.c(var1, "onOffsetChanged");
        this.c(var1, "onChronometerTick");
        this.c(var1, "onPatternDetected");
        this.c(var1, "onOTPComplete");
        this.c(var1, "onReady");
        this.c(var1, "onStateChange");
        this.c(var1, "onGroupClick");
        this.c(var1, "onChildClick");
        this.c(var1, "onGroupExpand");
        this.c(var1, "onGroupCollapse");
        this.c(var1, "onAnimationRepeat");
        this.c(var1, "onCheckedChanged");
        this.c(var1, "onCompletion");
        this.c(var1, "onPrepared");
        this.c(var1, "onPatternStart");
        this.c(var1, "onPatternCleared");
        this.c(var1, "onPlayerStateChanged");
        this.c(var1, "onIsPlayingChanged");
        this.c(var1, "onTextChanged");
        this.c(var1, "onPageStarted");
        this.c(var1, "onPageFinished");
        this.c(var1, "onProgressChanged");
        this.c(var1, "onStartTrackingTouch");
        this.c(var1, "onStopTrackingTouch");
        this.c(var1, "onAnimationStart");
        this.c(var1, "onAnimationEnd");
        this.c(var1, "onAnimationCancel");
        this.c(var1, "onBindCustomView");
        this.c(var1, "onDateChange");
        this.c(var1, "onChildAdded");
        this.c(var1, "onChildChanged");
        this.c(var1, "onChildRemoved");
        this.c(var1, "onCancelled");
        this.c(var1, "onSensorChanged");
        this.c(var1, "onCreateUserComplete");
        this.c(var1, "onSignInUserComplete");
        this.c(var1, "onResetPasswordEmailSent");
        this.c(var1, "onUploadProgress");
        this.c(var1, "onDownloadProgress");
        this.c(var1, "onUploadSuccess");
        this.c(var1, "onDownloadSuccess");
        this.c(var1, "onDeleteSuccess");
        this.c(var1, "onFailure");
        this.c(var1, "onPictureTaken");
        this.c(var1, "onPictureTakenCancel");
        this.c(var1, "onFilesPicked");
        this.c(var1, "onFilesPickedCancel");
        this.c(var1, "onAdLoaded");
        this.c(var1, "onAdFailedToLoad");
        this.c(var1, "onAdOpened");
        this.c(var1, "onAdClosed");
        this.c(var1, "onResponse");
        this.c(var1, "onErrorResponse");
        this.c(var1, "onSpeechResult");
        this.c(var1, "onSpeechError");
        this.c(var1, "onConnected");
        this.c(var1, "onDataReceived");
        this.c(var1, "onDataSent");
        this.c(var1, "onConnectionError");
        this.c(var1, "onConnectionStopped");
        this.c(var1, "onMapReady");
        this.c(var1, "onMarkerClicked");
        this.c(var1, "onLocationChanged");
    }

    private void registerViewAndMapBlocks(Context var1) {
        this.b(var1, "viewOnClick");
        this.b(var1, "setVarBoolean");
        this.b(var1, "setVarInt");
        this.b(var1, "increaseInt");
        this.b(var1, "decreaseInt");
        this.b(var1, "setVarString");
        this.b(var1, "mapCreateNew");
        this.b(var1, "mapPut");
        this.b(var1, "mapGet");
        this.b(var1, "mapContainKey");
        this.b(var1, "mapRemoveKey");
        this.b(var1, "mapSize");
        this.b(var1, "mapClear");
        this.b(var1, "mapIsEmpty");
        this.b(var1, "mapGetAllKeys");
    }

    private void registerListAndLoopBlocks(Context var1) {
        this.b(var1, "addListInt");
        this.b(var1, "insertListInt");
        this.b(var1, "deleteList");
        this.b(var1, "getAtListInt");
        this.b(var1, "indexListInt");
        this.b(var1, "lengthList");
        this.b(var1, "containListInt");
        this.b(var1, "clearList");
        this.b(var1, "addListStr");
        this.b(var1, "insertListStr");
        this.b(var1, "getAtListStr");
        this.b(var1, "indexListStr");
        this.b(var1, "containListStr");
        this.b(var1, "addListMap");
        this.b(var1, "insertListMap");
        this.b(var1, "getAtListMap");
        this.b(var1, "setListMap");
        this.b(var1, "containListMap");
        this.b(var1, "addMapToList");
        this.b(var1, "insertMapToList");
        this.b(var1, "getMapInList");
        this.b(var1, "repeat");
        this.b(var1, "forever");
        this.b(var1, "break");
    }

    private void registerConditionAndOperatorBlocks(Context var1) {
        this.b(var1, "if");
        this.b(var1, "ifElse");
        this.b(var1, "else");
        this.b(var1, "true");
        this.b(var1, "false");
        this.b(var1, "<");
        this.b(var1, "=");
        this.b(var1, ">");
        this.b(var1, "&&");
        this.b(var1, "||");
        this.b(var1, "not");
        this.b(var1, "+");
        this.b(var1, "-");
        this.b(var1, "*");
        this.b(var1, "/");
        this.b(var1, "%");
        this.b(var1, "random");
    }

    private void registerStringAndNumberBlocks(Context var1) {
        this.b(var1, "stringLength");
        this.b(var1, "stringJoin");
        this.b(var1, "stringIndex");
        this.b(var1, "stringLastIndex");
        this.b(var1, "stringSub");
        this.b(var1, "stringEquals");
        this.b(var1, "stringContains");
        this.b(var1, "stringReplace");
        this.b(var1, "stringReplaceFirst");
        this.b(var1, "stringReplaceAll");
        this.b(var1, "toNumber");
        this.b(var1, "trim");
        this.b(var1, "toUpperCase");
        this.b(var1, "toLowerCase");
        this.b(var1, "toString");
        this.b(var1, "toStringWithDecimal");
        this.b(var1, "toStringFormat");
        this.b(var1, "addSourceDirectly");
    }


    private void registerActivityMenuAndHelperBlocks(Context var1) {
        this.b(var1, "mapToStr");
        this.b(var1, "strToMap");
        this.b(var1, "listMapToStr");
        this.b(var1, "strToListMap");
    }

    private void registerMathBlocks(Context var1) {
        this.b(var1, "mathGetDip");
        this.b(var1, "mathGetDisplayWidth");
        this.b(var1, "mathGetDisplayHeight");
        this.b(var1, "mathPi");
        this.b(var1, "mathE");
        this.b(var1, "mathPow");
        this.b(var1, "mathMin");
        this.b(var1, "mathMax");
        this.b(var1, "mathSqrt");
        this.b(var1, "mathAbs");
        this.b(var1, "mathRound");
        this.b(var1, "mathCeil");
        this.b(var1, "mathFloor");
        this.b(var1, "mathSin");
        this.b(var1, "mathCos");
        this.b(var1, "mathTan");
        this.b(var1, "mathAsin");
        this.b(var1, "mathAcos");
        this.b(var1, "mathAtan");
        this.b(var1, "mathExp");
        this.b(var1, "mathLog");
        this.b(var1, "mathLog10");
        this.b(var1, "mathToRadian");
        this.b(var1, "mathToDegree");
    }

    private void registerViewPropertyBlocks(Context var1) {
        this.b(var1, "isDrawerOpen");
        this.b(var1, "openDrawer");
        this.b(var1, "closeDrawer");
        this.b(var1, "viewOnClick");
        this.b(var1, "setEnable");
        this.b(var1, "getEnable");
        this.b(var1, "setVisible");
        this.b(var1, "setClickable");
        this.b(var1, "setText");
        this.b(var1, "setTypeface");
        this.b(var1, "getText");
        this.b(var1, "setBgColor");
        this.b(var1, "setBgResource");
        this.b(var1, "setTextColor");
        this.b(var1, "setHint");
        this.b(var1, "setHintTextColor");
        this.b(var1, "setImage");
        this.b(var1, "setColorFilter");
        this.b(var1, "requestFocus");
        this.b(var1, "setRotate");
        this.b(var1, "getRotate");
        this.b(var1, "setAlpha");
        this.b(var1, "getAlpha");
        this.b(var1, "setTranslationX");
        this.b(var1, "getTranslationX");
        this.b(var1, "setTranslationY");
        this.b(var1, "getTranslationY");
        this.b(var1, "setScaleX");
        this.b(var1, "getScaleX");
        this.b(var1, "setScaleY");
        this.b(var1, "getScaleY");
        this.b(var1, "getLocationX");
        this.b(var1, "getLocationY");
        this.b(var1, "setChecked");
        this.b(var1, "getChecked");
        this.b(var1, "setThumbResource");
        this.b(var1, "setTrackResource");
    }

    private void registerVideoChipAndTextWidgetBlocks(Context var1) {
        this.b(var1, "spnSetData");
        this.b(var1, "spnRefresh");
        this.b(var1, "spnSetSelection");
        this.b(var1, "spnGetSelection");
    }

    private void registerWebCalendarAndMapBlocks(Context var1) {
        this.b(var1, "webViewLoadUrl");
        this.b(var1, "webViewGetUrl");
        this.b(var1, "webViewSetCacheMode");
        this.b(var1, "webViewCanGoBack");
        this.b(var1, "webViewCanGoForward");
        this.b(var1, "webViewGoBack");
        this.b(var1, "webViewGoForward");
        this.b(var1, "webViewClearCache");
        this.b(var1, "webViewClearHistory");
        this.b(var1, "webViewStopLoading");
        this.b(var1, "webViewZoomIn");
        this.b(var1, "webViewZoomOut");
        this.b(var1, "calendarViewGetDate");
        this.b(var1, "calendarViewSetDate");
        this.b(var1, "calendarViewSetMinDate");
        this.b(var1, "calnedarViewSetMaxDate");
        this.b(var1, "adViewLoadAd");
        this.b(var1, "mapViewSetMapType");
        this.b(var1, "mapViewMoveCamera");
        this.b(var1, "mapViewZoomTo");
        this.b(var1, "mapViewZoomIn");
        this.b(var1, "mapViewZoomOut");
        this.b(var1, "mapViewAddMarker");
        this.b(var1, "mapViewSetMarkerInfo");
        this.b(var1, "mapViewSetMarkerPosition");
        this.b(var1, "mapViewSetMarkerColor");
        this.b(var1, "mapViewSetMarkerIcon");
        this.b(var1, "mapViewSetMarkerVisible");
    }

    private void registerIntentAndFileBlocks(Context var1) {
        this.b(var1, "intentSetAction");
        this.b(var1, "intentSetData");
        this.b(var1, "intentSetScreen");
        this.b(var1, "intentPutExtra");
        this.b(var1, "intentSetFlags");
        this.b(var1, "startActivity");
        this.b(var1, "intentGetString");
        this.b(var1, "finishActivity");
        this.b(var1, "fileGetData");
        this.b(var1, "fileSetData");
        this.b(var1, "fileRemoveData");
        this.b(var1, "calendarGetNow");
        this.b(var1, "calendarAdd");
        this.b(var1, "calendarSet");
        this.b(var1, "calendarFormat");
        this.b(var1, "calendarDiff");
        this.b(var1, "calendarGetTime");
        this.b(var1, "calendarSetTime");
        this.b(var1, "vibratorAction");
        this.b(var1, "timerAfter");
        this.b(var1, "timerEvery");
        this.b(var1, "timerCancel");
    }

    private void registerDialogMediaAndAnimationBlocks(Context var1) {
        this.b(var1, "dialogSetTitle");
        this.b(var1, "dialogSetMessage");
        this.b(var1, "dialogOkButton");
        this.b(var1, "dialogCancelButton");
        this.b(var1, "dialogNeutralButton");
        this.b(var1, "dialogShow");
        this.b(var1, "mediaplayerCreate");
        this.b(var1, "mediaplayerStart");
        this.b(var1, "mediaplayerPause");
        this.b(var1, "mediaplayerSeek");
        this.b(var1, "mediaplayerGetCurrent");
        this.b(var1, "mediaplayerGetDuration");
        this.b(var1, "mediaplayerIsPlaying");
        this.b(var1, "mediaplayerSetLooping");
        this.b(var1, "mediaplayerIsLooping");
        this.b(var1, "mediaplayerReset");
        this.b(var1, "mediaplayerRelease");
        this.b(var1, "soundpoolCreate");
        this.b(var1, "soundpoolLoad");
        this.b(var1, "soundpoolStreamPlay");
        this.b(var1, "soundpoolStreamStop");
        this.b(var1, "objectanimatorSetTarget");
        this.b(var1, "objectanimatorSetProperty");
        this.b(var1, "objectanimatorSetValue");
        this.b(var1, "objectanimatorSetFromTo");
        this.b(var1, "objectanimatorSetDuration");
        this.b(var1, "objectanimatorSetRepeatMode");
        this.b(var1, "objectanimatorSetRepeatCount");
        this.b(var1, "objectanimatorSetInterpolator");
        this.b(var1, "objectanimatorStart");
        this.b(var1, "objectanimatorCancel");
        this.b(var1, "objectanimatorIsRunning");
    }

    private void registerFirebaseAndSensorBlocks(Context var1) {
        this.b(var1, "firebaseAdd");
        this.b(var1, "firebasePush");
        this.b(var1, "firebaseGetPushKey");
        this.b(var1, "firebaseDelete");
        this.b(var1, "firebaseGetChildren");
        this.b(var1, "firebaseauthCreateUser");
        this.b(var1, "firebaseauthSignInUser");
        this.b(var1, "firebaseauthSignInAnonymously");
        this.b(var1, "firebaseauthIsLoggedIn");
        this.b(var1, "firebaseauthGetCurrentUser");
        this.b(var1, "firebaseauthGetUid");
        this.b(var1, "firebaseauthResetPassword");
        this.b(var1, "firebaseauthSignOutUser");
        this.b(var1, "firebaseStartListen");
        this.b(var1, "firebaseStopListen");
        this.b(var1, "gyroscopeStartListen");
        this.b(var1, "gyroscopeStopListen");
        this.b(var1, "interstitialadCreate");
        this.b(var1, "interstitialadLoadAd");
        this.b(var1, "interstitialadShow");
        this.b(var1, "firebasestorageUploadFile");
        this.b(var1, "firebasestorageDownloadFile");
        this.b(var1, "firebasestorageDelete");
    }

    private void registerCameraAndFileUtilBlocks(Context var1) {
        this.b(var1, "camerastarttakepicture");
        this.b(var1, "filepickerstartpickfiles");
        this.b(var1, "requestnetworkSetParams");
        this.b(var1, "requestnetworkSetHeaders");
        this.b(var1, "requestnetworkStartRequestNetwork");
        this.b(var1, "fileutildelete");
        this.b(var1, "fileutilcopy");
        this.b(var1, "fileutilwrite");
        this.b(var1, "fileutilread");
        this.b(var1, "fileutilmove");
        this.b(var1, "fileutilisexist");
        this.b(var1, "fileutilmakedir");
        this.b(var1, "fileutillistdir");
        this.b(var1, "fileutilisdir");
        this.b(var1, "fileutilisfile");
        this.b(var1, "fileutillength");
        this.b(var1, "fileutilStartsWith");
        this.b(var1, "fileutilEndsWith");
        this.b(var1, "fileutilGetLastSegmentPath");
    }

    private void registerToastAndImageBlocks(Context var1) {
        this.b(var1, "doToast");
        this.b(var1, "copyToClipboard");
        this.b(var1, "setTitle");
        this.b(var1, "seekBarGetMax");
        this.b(var1, "getExternalStorageDir");
        this.b(var1, "getPackageDataDir");
        this.b(var1, "getPublicDir");
        this.b(var1, "resizeBitmapFileRetainRatio");
        this.b(var1, "resizeBitmapFileToSquare");
        this.b(var1, "resizeBitmapFileToCircle");
        this.b(var1, "resizeBitmapFileWithRoundedBorder");
        this.b(var1, "cropBitmapFileFromCenter");
        this.b(var1, "rotateBitmapFile");
        this.b(var1, "scaleBitmapFile");
        this.b(var1, "skewBitmapFile");
        this.b(var1, "setBitmapFileColorFilter");
        this.b(var1, "setBitmapFileBrightness");
        this.b(var1, "setBitmapFileContrast");
        this.b(var1, "setImageFilePath");
        this.b(var1, "setImageUrl");
        this.b(var1, "getJpegRotate");
    }

    private void registerSpeechBlocks(Context var1) {
        this.b(var1, "textToSpeechSetPitch");
        this.b(var1, "textToSpeechSetSpeechRate");
        this.b(var1, "textToSpeechSpeak");
        this.b(var1, "textToSpeechIsSpeaking");
        this.b(var1, "textToSpeechStop");
        this.b(var1, "textToSpeechShutdown");
        this.b(var1, "speechToTextStartListening");
        this.b(var1, "speechToTextStopListening");
        this.b(var1, "speechToTextShutdown");
    }


    private void registerBluetoothAndLocationBlocks(Context var1) {
        this.b(var1, "bluetoothConnectReadyConnection");
        this.b(var1, "bluetoothConnectReadyConnectionToUuid");
        this.b(var1, "bluetoothConnectStartConnection");
        this.b(var1, "bluetoothConnectStartConnectionToUuid");
        this.b(var1, "bluetoothConnectStopConnection");
        this.b(var1, "bluetoothConnectSendData");
        this.b(var1, "bluetoothConnectIsBluetoothEnabled");
        this.b(var1, "bluetoothConnectIsBluetoothActivated");
        this.b(var1, "bluetoothConnectActivateBluetooth");
        this.b(var1, "bluetoothConnectGetPairedDevices");
        this.b(var1, "bluetoothConnectGetRandomUuid");
        this.b(var1, "locationManagerRequestLocationUpdates");
        this.b(var1, "locationManagerRemoveUpdates");
    }
    
    private void registerBlocksHandlerBlocks(Context var1) {
        this.b(var1, "setRecyclerViewLayoutParams");
        this.b(var1, "refreshingList");
        this.b(var1, "ListViewAddHeader");
        this.b(var1, "ListViewAddFooter");
        this.b(var1, "listViewRemoveHeader");
        this.b(var1, "listViewRemoveFooter");
        this.b(var1, "progressdialogCreate");
        this.b(var1, "listViewSetSelection");
        this.b(var1, "EditTextdiableSuggestion");
        this.b(var1, "EditTextLines");
        this.b(var1, "EditTextSingleLine");
        this.b(var1, "EditTextShowError");
        this.b(var1, "EditTextSelectAll");
        this.b(var1, "EditTextSetSelection");
        this.b(var1, "EditTextSetMaxLines");
        this.b(var1, "EdittextGetselectionStart");
        this.b(var1, "EdittextGetselectionEnd");
        this.b(var1, "performClick");
        this.b(var1, "AsyncTaskExecute");
        this.b(var1, "AsyncTaskPublishProgress");
        this.b(var1, "progressdialogSetCanceledOutside");
        this.b(var1, "datePickerDialogShow");
        this.b(var1, "timePickerDialogShow");
        this.b(var1, "imageCrop");
        this.b(var1, "isConnected");
        this.b(var1, "customImport");
        this.b(var1, "customImport2");
        this.b(var1, "customToast");
        this.b(var1, "customToastWithIcon");
        this.b(var1, "LightStatusBar");
        this.b(var1, "hideKeyboard");
        this.b(var1, "showKeyboard");
        this.b(var1, "progressdialogSetTitle");
        this.b(var1, "progressdialogSetMessage");
        this.b(var1, "progressdialogSetMax");
        this.b(var1, "progressdialogSetProgress");
        this.b(var1, "progressdialogSetCancelable");
        this.b(var1, "progressdialogSetCanceled");
        this.b(var1, "progressdialogSetStyle");
        this.b(var1, "progressdialogDismiss");
        this.b(var1, "progressdialogShow");
        this.b(var1, "startService");
        this.b(var1, "stopService");
        this.b(var1, "sendBroadcast");
        this.b(var1, "startActivityWithChooser");
        this.b(var1, "finishAffinity");
        this.b(var1, "ternaryString");
        this.b(var1, "ternaryNumber");
        this.b(var1, "forLoopIncrease");
        this.b(var1, "notifyDataSetChanged");
        this.b(var1, "getLastVisiblePosition");
        this.b(var1, "listscrollparam");
        this.b(var1, "menuInflater");
        this.b(var1, "menuAddItem");
        this.b(var1, "menuAddMenuItem");
        this.b(var1, "menuAddSubmenu");
        this.b(var1, "submenuAddItem");
        this.b(var1, "getAssetFile");
        this.b(var1, "renameFile");
        this.b(var1, "copyAssetFile");
        this.b(var1, "sortListmap");
        this.b(var1, "deleteMapFromListmap");
        this.b(var1, "html");
        this.b(var1, "reverse");
        this.b(var1, "toHashCode");
        this.b(var1, "stringMatches");
        this.b(var1, "stringSplitToList");
        this.b(var1, "mapContainValue");
        this.b(var1, "getHeight");
        this.b(var1, "getWidth");
        this.b(var1, "removeView");
        this.b(var1, "removeViews");
        this.b(var1, "addView");
        this.b(var1, "addViews");
        this.b(var1, "setGravity");
        this.b(var1, "setImageIdentifier");
        this.b(var1, "setImageCustomRes");
        this.b(var1, "getRating");
        this.b(var1, "setRating");
        this.b(var1, "setNumStars");
        this.b(var1, "setStepSize");
        this.b(var1, "timepickerSetIs24Hour");
        this.b(var1, "timepickerSetCurrentHour");
        this.b(var1, "timepickerSetCurrentMinute");
        this.b(var1, "timepickerSetHour");
        this.b(var1, "timepickerSetMinute");
        this.b(var1, "autoComSetData");
        this.b(var1, "setThreshold");
        this.b(var1, "setTokenizer");
        this.b(var1, "multiAutoComSetData");
        this.b(var1, "listSetSelector");
        this.b(var1, "gridSetCustomViewData");
        this.b(var1, "gridSetNumColumns");
        this.b(var1, "gridSetColumnWidth");
        this.b(var1, "gridSetVerticalSpacing");
        this.b(var1, "gridSetHorizontalSpacing");
        this.b(var1, "gridSetStretchMode");
        this.b(var1, "videoviewSetVideoUri");
        this.b(var1, "videoviewStart");
        this.b(var1, "videoviewPause");
        this.b(var1, "videoviewStop");
        this.b(var1, "videoviewIsPlaying");
        this.b(var1, "videoviewCanPause");
        this.b(var1, "videoviewCanSeekForward");
        this.b(var1, "videoviewCanSeekBackward");
        this.b(var1, "videoviewGetDuration");
        this.b(var1, "videoviewGetCurrentPosition");
        this.b(var1, "listSetTranscriptMode");
        this.b(var1, "listSetStackFromBottom");
        this.b(var1, "setElevation");
        this.b(var1, "setTextSize");
        this.b(var1, "setColorFilterView");
        this.b(var1, "setCornerRadiusView");
        this.b(var1, "setGradientBackground");
        this.b(var1, "setStrokeView");
        this.b(var1, "setRadiusAndStrokeView");
        this.b(var1, "showSnackbar");
        this.b(var1, "addTab");
        this.b(var1, "setupWithViewPager");
        this.b(var1, "setInlineLabel");
        this.b(var1, "setTabTextColors");
        this.b(var1, "setTabRippleColor");
        this.b(var1, "setSelectedTabIndicatorColor");
        this.b(var1, "setSelectedTabIndicatorHeight");
        this.b(var1, "returnTitle");
        this.b(var1, "returnFragment");
        this.b(var1, "bottomMenuAddItem");
        this.b(var1, "codeviewSetCode");
        this.b(var1, "codeviewSetTheme");
        this.b(var1, "codeviewSetLanguage");
        this.b(var1, "codeviewApply");
        this.b(var1, "fabIcon");
        this.b(var1, "fabSize");
        this.b(var1, "fabVisibility");
        this.b(var1, "setBgDrawable");
        this.b(var1, "setCardBackgroundColor");
        this.b(var1, "setCardRadius");
        this.b(var1, "setCardElevation");
        this.b(var1, "setPreventCornerOverlap");
        this.b(var1, "setUseCompatPadding");
        this.b(var1, "spnSetCustomViewData");
        this.b(var1, "lottieSetAnimationFromAsset");
        this.b(var1, "lottieSetAnimationFromJson");
        this.b(var1, "lottieSetAnimationFromUrl");
        this.b(var1, "lottieSetRepeatCount");
        this.b(var1, "lottieSetSpeed");
        this.b(var1, "recyclerSetCustomViewData");
        this.b(var1, "recyclerSetLayoutManager");
        this.b(var1, "recyclerSetLayoutManagerHorizontal");
        this.b(var1, "recyclerSetHasFixedSize");
        this.b(var1, "recyclerSmoothScrollToPosition");
        this.b(var1, "recyclerScrollToPositionWithOffset");
        this.b(var1, "recyclerscrollparam");
        this.b(var1, "pagerscrollparam");
        this.b(var1, "pagerSetCustomViewData");
        this.b(var1, "pagerSetFragmentAdapter");
        this.b(var1, "pagerGetOffscreenPageLimit");
        this.b(var1, "pagerSetOffscreenPageLimit");
        this.b(var1, "pagerGetCurrentItem");
        this.b(var1, "pagerSetCurrentItem");
        this.b(var1, "onSwipeRefreshLayout");
        this.b(var1, "setRefreshing");
        this.b(var1, "viewOnLongClick");
        this.b(var1, "viewOnTouch");
        this.b(var1, "checkboxOnChecked");
        this.b(var1, "checkboxIsChecked");
        this.b(var1, "getBadgeCount");
        this.b(var1, "setBadgeNumber");
        this.b(var1, "setBadgeString");
        this.b(var1, "setBadgeBackground");
        this.b(var1, "setBadgeTextColor");
        this.b(var1, "setBadgeTextSize");
        this.b(var1, "setCustomLetter");
        this.b(var1, "setBubbleColor");
        this.b(var1, "setBubbleStrokeColor");
        this.b(var1, "setBubbleStrokeWidth");
        this.b(var1, "setBubbleCornerRadius");
        this.b(var1, "setBubbleArrowHeight");
        this.b(var1, "setBubbleArrowWidth");
        this.b(var1, "setBubbleArrowPosition");
        this.b(var1, "patternToString");
        this.b(var1, "patternToMD5");
        this.b(var1, "patternToSha1");
        this.b(var1, "patternSetDotCount");
        this.b(var1, "patternSetNormalStateColor");
        this.b(var1, "patternSetCorrectStateColor");
        this.b(var1, "patternSetWrongStateColor");
        this.b(var1, "patternSetViewMode");
        this.b(var1, "patternLockClear");
        this.b(var1, "tilSetBoxBgColor");
        this.b(var1, "tilSetBoxStrokeColor");
        this.b(var1, "tilSetBoxBgMode");
        this.b(var1, "tilSetBoxCornerRadii");
        this.b(var1, "tilSetError");
        this.b(var1, "tilSetErrorEnabled");
        this.b(var1, "tilSetCounterEnabled");
        this.b(var1, "tilSetCounterMaxLength");
        this.b(var1, "tilGetCounterMaxLength");
        this.b(var1, "YTPVLifecycle");
        this.b(var1, "YTPVSetListener");
        this.b(var1, "launchApp");
        this.b(var1, "changeStatebarColour");
        this.b(var1, "Dialog SetIcon");
        this.b(var1, "ViewPagerNotifyOnDtatChange");
        this.b(var1, "returnMap");
        this.b(var1, "returnListStr");
        this.b(var1, "returnListMap");
        this.b(var1, "returnView");
        this.b(var1, "repeatKnownNum");
        this.b(var1, "whileLoop");
        this.b(var1, "tryCatch");
        this.b(var1, "switchStr");
        this.b(var1, "switchNum");
        this.b(var1, "caseStr");
        this.b(var1, "caseNum");
        this.b(var1, "defaultSwitch");
        this.b(var1, "returnString");
        this.b(var1, "returnNumber");
        this.b(var1, "returnBoolean");
        this.b(var1, "reverseList");
        this.b(var1, "shuffleList");
        this.b(var1, "sortList");
        this.b(var1, "sortListnum");
        this.b(var1, "swapInList");
        this.b(var1, "getMapAtPosListmap");
        this.b(var1, "setMapAtPosListmap");
        this.b(var1, "setAtPosListstr");
        this.b(var1, "setAtPosListnum");
        this.b(var1, "GsonListTojsonString");
        this.b(var1, "GsonStringToListString");
        this.b(var1, "GsonStringToListNumber");
        this.b(var1, "hashmapGetNumber");
        this.b(var1, "hashmapPutNumber");
        this.b(var1, "hashmapPutNumber2");
        this.b(var1, "hashmapGetBoolean");
        this.b(var1, "hashmapPutBoolean");
        this.b(var1, "hashmapGetMap");
        this.b(var1, "hashmapPutMap");
        this.b(var1, "hashmapListstr");
        this.b(var1, "hashmapPutListstr");
        this.b(var1, "hashmapGetListmap");
        this.b(var1, "hashmapPutListmap");
        this.b(var1, "asdBoolean");
        this.b(var1, "asdNumber");
        this.b(var1, "asdString");
        this.b(var1, "RepeatKnownNumDescending");
        this.b(var1, "interstitialAdLoad");
        this.b(var1, "interstitialAdShow");
        this.b(var1, "interstitialAdIsLoaded");
        this.b(var1, "interstitialAdRegisterFullScreenContentCallback");
        this.b(var1, "rewardedAdRegisterFullScreenContentCallback");
        this.b(var1, "getResString");
    }

    protected void b(Context var1, String var2) {
        // 1) Prefer localized string bl_spec_<opcode> for multi-language support
        if (BL_PROFESSIONAL_LABELS.containsKey(var2)) {
            try {
                int resId = var1.getResources().getIdentifier(
                        "bl_spec_" + var2, "string", var1.getPackageName());
                if (resId != 0) {
                    String localized = var1.getString(resId);
                    if (localized != null && localized.length() > 0) {
                        this.c.put(var2, localized);
                        return;
                    }
                }
            } catch (Exception ignored) {
            }
            this.c.put(var2, BL_PROFESSIONAL_LABELS.get(var2));
            return;
        }
        // 2) Default resource-based assembly
        StringBuilder var3 = new StringBuilder();
        var3.append("block_");
        var3.append(eu.b(var2));
        String var5 = var3.toString();
        ArrayList var4 = eu.d(var2);
        if (var4 == null) {
            var4 = new ArrayList();
        }
        String label = this.a(var1, var5, var4);
        if (label == null || label.trim().length() == 0) {
            StringBuilder fb = new StringBuilder(var2);
            for (int i = 0; i < var4.size(); i++) {
                fb.append(" ").append(var4.get(i));
            }
            label = fb.toString();
        }
        this.c.put(var2, label);
    }
    
    protected void c(Context var1, String var2) {
        // Ek hi string wala label: root_label_<specKey>. Ise strings.xml me daalna aasan hai
        // (head/body/tail split karne ki zarurat nahi) aur yahi sabse pehle check hota hai.
        try {
            String _key = eu.a(var2);
            if (_key != null && _key.length() > 0) {
                int _id = var1.getResources().getIdentifier("root_label_" + _key, "string", var1.getPackageName());
                if (_id != 0) {
                    String _single = var1.getString(_id);
                    if (_single != null && _single.trim().length() > 0) {
                        this.c.put(var2, _single);
                        return;
                    }
                }
            }
        } catch (Throwable ignore) {
        }
        StringBuilder var3 = new StringBuilder();
        var3.append("root_spec_");
        var3.append(eu.a(var2));
        String var5 = var3.toString();
        ArrayList var4 = eu.c(var2);
        String var6 = this.a(var1, var5, var4);
        if (var6 == null || var6.trim().length() == 0) {
            // strings.xml me root_spec_<key>_head/_tail nahi hai -> built-in proper label
            // (eu.ROOT_LABELS), warna event ka technical naam hi dikhta tha.
            String _builtin = eu.e(var2);
            if (_builtin != null && _builtin.length() > 0) var6 = _builtin;
        }
        if (var6 == null || var6.trim().length() == 0) {
            // still nothing -> fall back to "eventName params"
            StringBuilder fb = new StringBuilder(var2);
            for (int i = 0; i < var4.size(); i++) {
                fb.append(" ").append(var4.get(i));
            }
            var6 = fb.toString();
        }
        this.c.put(var2, var6);
    }
}
