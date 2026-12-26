/* Decompiler 6532ms, total 9328ms, lines 7394 */
package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

import java.util.ArrayList;

public class eu {
	// ========== BlackLogics built-in block specs (Command blocks + BlocksHandler blocks) ==========
	private static final java.util.HashMap<String, String> BLACKLOGICS_BUILTIN_SPECS = new java.util.HashMap<>();
	private static final java.util.HashMap<String, String> BLACKLOGICS_BUILTIN_KEYS = new java.util.HashMap<>();
	private static final java.util.HashMap<String, java.util.ArrayList<String>> BLACKLOGICS_BUILTIN_PARAMS = new java.util.HashMap<>();
	static {
		_initCommandBlocks();
	}

	// Only the Command blocks (Java + XML) are kept from the BlackLogics built-in set.
	private static void _initCommandBlocks() {
		putBuiltin("CommandBlockJava", "command_block_java", "%s", "%d", "%d", "%d", "%m.Command");
		putBuiltin("CommandBlockXML", "command_block_xml", "%s", "%d", "%d", "%d", "%m.Command");
		_initBlocksHandlerBlocks();
	}

	// Blocks taken from BlocksHandler.builtInBlocks() (Command blocks excluded)
	private static void _initBlocksHandlerBlocks() {
		putBuiltin("setRecyclerViewLayoutParams", "set_recycler_view_layout_params", "%m.LayoutParam", "%m.LayoutParam");
		putBuiltin("refreshingList", "refreshing_list", "%m.listview");
		putBuiltin("ListViewAddHeader", "list_view_add_header", "%m.listview", "%m.view", "%s", "%b");
		putBuiltin("ListViewAddFooter", "list_view_add_footer", "%m.listview", "%m.view", "%s", "%b");
		putBuiltin("listViewRemoveHeader", "list_view_remove_header", "%m.listview", "%m.view");
		putBuiltin("listViewRemoveFooter", "list_view_remove_footer", "%m.listview", "%m.view");
		putBuiltin("progressdialogCreate", "progressdialog_create", "%m.progressdialog", "%m.activity");
		putBuiltin("listViewSetSelection", "list_view_set_selection", "%m.listview", "%d");
		putBuiltin("EditTextdiableSuggestion", "edit_textdiable_suggestion", "%m.edittext");
		putBuiltin("EditTextLines", "edit_text_lines", "%m.edittext", "%d");
		putBuiltin("EditTextSingleLine", "edit_text_single_line", "%m.edittext", "%b");
		putBuiltin("EditTextShowError", "edit_text_show_error", "%m.edittext", "%s");
		putBuiltin("EditTextSelectAll", "edit_text_select_all", "%m.edittext");
		putBuiltin("EditTextSetSelection", "edit_text_set_selection", "%m.edittext", "%d", "%d");
		putBuiltin("EditTextSetMaxLines", "edit_text_set_max_lines", "%m.edittext", "%d");
		putBuiltin("EdittextGetselectionStart", "edittext_getselection_start", "%m.edittext");
		putBuiltin("EdittextGetselectionEnd", "edittext_getselection_end", "%m.edittext");
		putBuiltin("performClick", "perform_click", "%m.view");
		putBuiltin("AsyncTaskExecute", "async_task_execute", "%m.asynctask", "%s");
		putBuiltin("AsyncTaskPublishProgress", "async_task_publish_progress", "%d");
		putBuiltin("progressdialogSetCanceledOutside", "progressdialog_set_canceled_outside", "%m.progressdialog", "%b");
		putBuiltin("datePickerDialogShow", "date_picker_dialog_show");
		putBuiltin("timePickerDialogShow", "time_picker_dialog_show", "%m.timepickerdialog");
		putBuiltin("imageCrop", "image_crop", "%s", "%d");
		putBuiltin("isConnected", "is_connected");
		putBuiltin("customImport", "custom_import", "%s.import");
		putBuiltin("customImport2", "custom_import2", "%m.import");
		putBuiltin("customToast", "custom_toast", "%s", "%m.color", "%d", "%m.color", "%d", "%m.gravity_t");
		putBuiltin("customToastWithIcon", "custom_toast_with_icon", "%s", "%m.color", "%d", "%m.color", "%d", "%m.gravity_t", "%m.resource");
		putBuiltin("LightStatusBar", "light_status_bar");
		// --- Sketchware Pro parity blocks ---
		putBuiltin("listAddAll", "list_add_all", "%m.listStr", "%m.list");
		putBuiltin("caseNumAnd", "case_num_and", "%d");
		putBuiltin("caseStrAnd", "case_str_and", "%s");
		putBuiltin("isEmpty", "is_empty", "%s");
		putBuiltin("instanceOfOperator", "instance_of_operator", "%s", "%s");
		putBuiltin("strParseInteger", "str_parse_integer", "%s");
		putBuiltin("stringSubSingle", "string_sub_single", "%s", "%d");
		putBuiltin("checkViewVisibility", "check_view_visibility", "%m.view", "%m.visible");
		putBuiltin("viewGetChildAt", "view_get_child_at", "%m.view", "%d");
		putBuiltin("webviewGetProgress", "webview_get_progress", "%m.webview");
		putBuiltin("fileCanExecute", "file_can_execute", "%m.File");
		putBuiltin("fileCanRead", "file_can_read", "%m.File");
		putBuiltin("fileCanWrite", "file_can_write", "%m.File");
		putBuiltin("fileContainsData", "file_contains_data", "%m.file", "%s");
		putBuiltin("fileGetName", "file_get_name", "%m.File");
		putBuiltin("fileGetParent", "file_get_parent", "%m.File");
		putBuiltin("fileGetPath", "file_get_path", "%m.File");
		putBuiltin("fileIsHidden", "file_is_hidden", "%m.File");
		putBuiltin("fileutilcopydir", "fileutilcopydir", "%s", "%s");
		putBuiltin("intentHasExtra", "intent_has_extra", "%s");
		putBuiltin("intentRemoveExtra", "intent_remove_extra", "%m.intent", "%s");
		putBuiltin("intentSetType", "intent_set_type", "%m.intent", "%s");
		putBuiltin("bannerAdViewLoadAd", "banner_ad_view_load_ad", "%m.adview");
		putBuiltin("rewardedVideoAdLoad", "rewarded_video_ad_load", "%m.videoad", "%m.activity");
		putBuiltin("rewardedVideoAdShow", "rewarded_video_ad_show", "%m.videoad", "%m.activity");
		putBuiltin("signInButtonSetColorScheme", "sign_in_button_set_color_scheme", "%m.signinbutton", "%m.SignButtonColor");
		putBuiltin("signInButtonSetSize", "sign_in_button_set_size", "%m.signinbutton", "%m.SignButtonSize");
		putBuiltin("otpViewGetOTPText", "otp_view_get_o_t_p_text", "%m.otpview");
		putBuiltin("otpViewSetFieldCount", "otp_view_set_field_count", "%m.otpview", "%d");
		putBuiltin("otpViewSetOTPListener", "otp_view_set_o_t_p_listener", "%m.otpview");
		putBuiltin("otpViewSetOTPText", "otp_view_set_o_t_p_text", "%m.otpview", "%s");
		putBuiltin("getResStr", "get_res_str", "%m.string");
		putBuiltin("menuFindItem", "menu_find_item", "%s");
		putBuiltin("menuItemSetEnabled", "menu_item_set_enabled", "%m.menuitem", "%b");
		putBuiltin("menuItemSetVisible", "menu_item_set_visible", "%m.menuitem", "%b");
		putBuiltin("hideKeyboard", "hide_keyboard");
		putBuiltin("showKeyboard", "show_keyboard");
		putBuiltin("progressdialogSetTitle", "progressdialog_set_title", "%m.progressdialog", "%s");
		putBuiltin("progressdialogSetMessage", "progressdialog_set_message", "%m.progressdialog", "%s");
		putBuiltin("progressdialogSetMax", "progressdialog_set_max", "%m.progressdialog", "%d");
		putBuiltin("progressdialogSetProgress", "progressdialog_set_progress", "%m.progressdialog", "%d");
		putBuiltin("progressdialogSetCancelable", "progressdialog_set_cancelable", "%m.progressdialog", "%b");
		putBuiltin("progressdialogSetCanceled", "progressdialog_set_canceled", "%m.progressdialog", "%b");
		putBuiltin("progressdialogSetStyle", "progressdialog_set_style", "%m.progressdialog", "%m.styleprogress");
		putBuiltin("progressdialogDismiss", "progressdialog_dismiss", "%m.progressdialog");
		putBuiltin("progressdialogShow", "progressdialog_show", "%m.progressdialog");
		putBuiltin("startService", "start_service", "%m.activity");
		putBuiltin("stopService", "stop_service", "%m.activity");
		putBuiltin("sendBroadcast", "send_broadcast", "%s");
		putBuiltin("startActivityWithChooser", "start_activity_with_chooser", "%m.intent", "%s");
		putBuiltin("finishAffinity", "finish_affinity");
		putBuiltin("ternaryString", "ternary_string", "%b", "%s", "%s");
		putBuiltin("ternaryNumber", "ternary_number", "%b", "%d", "%d");
		putBuiltin("forLoopIncrease", "for_loop_increase", "%m.varInt", "%d", "%b", "%m.varInt");
		putBuiltin("notifyDataSetChanged", "notify_data_set_changed");
		putBuiltin("getLastVisiblePosition", "get_last_visible_position", "%m.listview");
		putBuiltin("listscrollparam", "listscrollparam", "%m.listscrollparam");
		putBuiltin("menuInflater", "menu_inflater", "%m.menu");
		putBuiltin("menuAddItem", "menu_add_item", "%d", "%s");
		putBuiltin("menuAddMenuItem", "menu_add_menu_item", "%m.menuitem", "%d", "%s", "%m.resource", "%m.menuaction");
		putBuiltin("menuAddSubmenu", "menu_add_submenu", "%m.submenu", "%s");
		putBuiltin("submenuAddItem", "submenu_add_item", "%m.submenu", "%d", "%s");
		putBuiltin("getAssetFile", "get_asset_file", "%m.inputstream", "%s");
		putBuiltin("renameFile", "rename_file", "%s", "%s");
		putBuiltin("copyAssetFile", "copy_asset_file", "%m.inputstream");
		putBuiltin("sortListmap", "sort_listmap", "%m.listMap", "%s", "%b", "%b");
		putBuiltin("deleteMapFromListmap", "delete_map_from_listmap", "%m.varMap", "%m.listMap");
		putBuiltin("html", "html", "%s");
		putBuiltin("reverse", "reverse", "%s");
		putBuiltin("toHashCode", "to_hash_code", "%s");
		putBuiltin("stringMatches", "string_matches", "%s", "%s");
		putBuiltin("stringSplitToList", "string_split_to_list", "%s", "%s", "%m.listStr");
		putBuiltin("mapContainValue", "map_contain_value", "%m.varMap", "%s");
		putBuiltin("getHeight", "get_height", "%m.view");
		putBuiltin("getWidth", "get_width", "%m.view");
		putBuiltin("removeView", "remove_view", "%m.view", "%m.view");
		putBuiltin("removeViews", "remove_views", "%m.view");
		putBuiltin("addView", "add_view", "%m.view", "%m.view");
		putBuiltin("addViews", "add_views", "%m.view", "%m.view", "%d");
		putBuiltin("setGravity", "set_gravity", "%m.view", "%m.gravity_v", "%m.gravity_h");
		putBuiltin("setImageIdentifier", "set_image_identifier", "%m.imageview", "%s");
		putBuiltin("setImageCustomRes", "set_image_custom_res", "%m.imageview", "%m.image");
		putBuiltin("getRating", "get_rating", "%m.ratingbar");
		putBuiltin("setRating", "set_rating", "%m.ratingbar", "%d");
		putBuiltin("setNumStars", "set_num_stars", "%m.ratingbar", "%d");
		putBuiltin("setStepSize", "set_step_size", "%m.ratingbar", "%d");
		putBuiltin("timepickerSetIs24Hour", "timepicker_set_is24_hour", "%m.timepicker", "%b");
		putBuiltin("timepickerSetCurrentHour", "timepicker_set_current_hour", "%m.timepicker", "%d");
		putBuiltin("timepickerSetCurrentMinute", "timepicker_set_current_minute", "%m.timepicker", "%d");
		putBuiltin("timepickerSetHour", "timepicker_set_hour", "%m.timepicker", "%d");
		putBuiltin("timepickerSetMinute", "timepicker_set_minute", "%m.timepicker", "%d");
		putBuiltin("autoComSetData", "auto_com_set_data", "%m.actv", "%m.listStr");
		putBuiltin("setThreshold", "set_threshold", "%m.mactv", "%d");
		putBuiltin("setTokenizer", "set_tokenizer", "%m.mactv");
		putBuiltin("multiAutoComSetData", "multi_auto_com_set_data", "%m.mactv", "%m.listStr");
		putBuiltin("listSetSelector", "list_set_selector", "%m.listview", "%m.color");
		putBuiltin("gridSetCustomViewData", "grid_set_custom_view_data", "%m.gridview", "%m.listMap");
		putBuiltin("gridSetNumColumns", "grid_set_num_columns", "%m.gridview", "%d");
		putBuiltin("gridSetColumnWidth", "grid_set_column_width", "%m.gridview", "%d");
		putBuiltin("gridSetVerticalSpacing", "grid_set_vertical_spacing", "%m.gridview", "%d");
		putBuiltin("gridSetHorizontalSpacing", "grid_set_horizontal_spacing", "%m.gridview", "%d");
		putBuiltin("gridSetStretchMode", "grid_set_stretch_mode", "%m.gridview", "%m.gridstretchmode");
		putBuiltin("videoviewSetVideoUri", "videoview_set_video_uri", "%m.videoview", "%s");
		putBuiltin("videoviewStart", "videoview_start", "%m.videoview");
		putBuiltin("videoviewPause", "videoview_pause", "%m.videoview");
		putBuiltin("videoviewStop", "videoview_stop", "%m.videoview");
		putBuiltin("videoviewIsPlaying", "videoview_is_playing", "%m.videoview");
		putBuiltin("videoviewCanPause", "videoview_can_pause", "%m.videoview");
		putBuiltin("videoviewCanSeekForward", "videoview_can_seek_forward", "%m.videoview");
		putBuiltin("videoviewCanSeekBackward", "videoview_can_seek_backward", "%m.videoview");
		putBuiltin("videoviewGetDuration", "videoview_get_duration", "%m.videoview");
		putBuiltin("videoviewGetCurrentPosition", "videoview_get_current_position", "%m.videoview");
		putBuiltin("listSetTranscriptMode", "list_set_transcript_mode", "%m.listview", "%m.transcriptmode");
		putBuiltin("listSetStackFromBottom", "list_set_stack_from_bottom", "%m.listview", "%b");
		putBuiltin("setElevation", "set_elevation", "%m.view", "%d");
		putBuiltin("setTextSize", "set_text_size", "%m.textview", "%d");
		putBuiltin("setColorFilterView", "set_color_filter_view", "%m.view", "%m.color", "%m.porterduff");
		putBuiltin("setCornerRadiusView", "set_corner_radius_view", "%m.view", "%d", "%m.color");
		putBuiltin("setGradientBackground", "set_gradient_background", "%m.view", "%m.color", "%m.color");
		putBuiltin("setStrokeView", "set_stroke_view", "%m.view", "%d", "%m.color", "%m.color");
		putBuiltin("setRadiusAndStrokeView", "set_radius_and_stroke_view", "%m.view", "%d", "%d", "%m.color", "%m.color");
		putBuiltin("showSnackbar", "show_snackbar", "%m.view", "%s", "%s");
		putBuiltin("addTab", "add_tab", "%m.tablayout", "%s");
		putBuiltin("setupWithViewPager", "setup_with_view_pager", "%m.tablayout", "%m.viewpager");
		putBuiltin("setInlineLabel", "set_inline_label", "%m.tablayout", "%b");
		putBuiltin("setTabTextColors", "set_tab_text_colors", "%m.tablayout", "%m.color", "%m.color");
		putBuiltin("setTabRippleColor", "set_tab_ripple_color", "%m.tablayout", "%m.color");
		putBuiltin("setSelectedTabIndicatorColor", "set_selected_tab_indicator_color", "%m.tablayout", "%m.color");
		putBuiltin("setSelectedTabIndicatorHeight", "set_selected_tab_indicator_height", "%m.tablayout", "%d");
		putBuiltin("returnTitle", "return_title", "%s");
		putBuiltin("returnFragment", "return_fragment", "%m.activity");
		putBuiltin("bottomMenuAddItem", "bottom_menu_add_item", "%m.bottomnavigation", "%d", "%s", "%m.resource");
		putBuiltin("codeviewSetCode", "codeview_set_code", "%m.codeview", "%s");
		putBuiltin("codeviewSetTheme", "codeview_set_theme", "%m.codeview", "%m.cv_theme");
		putBuiltin("codeviewSetLanguage", "codeview_set_language", "%m.codeview", "%m.cv_language");
		putBuiltin("codeviewApply", "codeview_apply", "%m.codeview");
		putBuiltin("fabIcon", "fab_icon", "%m.resource");
		putBuiltin("fabSize", "fab_size", "%m.fabsize");
		putBuiltin("fabVisibility", "fab_visibility", "%m.fabvisible");
		putBuiltin("setBgDrawable", "set_bg_drawable", "%m.view", "%m.drawable");
		putBuiltin("setCardBackgroundColor", "set_card_background_color", "%m.cardview", "%m.color");
		putBuiltin("setCardRadius", "set_card_radius", "%m.cardview", "%d");
		putBuiltin("setCardElevation", "set_card_elevation", "%m.cardview", "%d");
		putBuiltin("setPreventCornerOverlap", "set_prevent_corner_overlap", "%m.cardview", "%b");
		putBuiltin("setUseCompatPadding", "set_use_compat_padding", "%m.cardview", "%b");
		putBuiltin("spnSetCustomViewData", "spn_set_custom_view_data", "%m.spinner", "%m.listMap");
		putBuiltin("lottieSetAnimationFromAsset", "lottie_set_animation_from_asset", "%m.lottie", "%s");
		putBuiltin("lottieSetAnimationFromJson", "lottie_set_animation_from_json", "%m.lottie", "%s");
		putBuiltin("lottieSetAnimationFromUrl", "lottie_set_animation_from_url", "%m.lottie", "%s");
		putBuiltin("lottieSetRepeatCount", "lottie_set_repeat_count", "%m.lottie", "%d");
		putBuiltin("lottieSetSpeed", "lottie_set_speed", "%m.lottie", "%d");
		putBuiltin("recyclerSetCustomViewData", "recycler_set_custom_view_data", "%m.recyclerview", "%m.listMap");
		putBuiltin("recyclerSetLayoutManager", "recycler_set_layout_manager", "%m.recyclerview");
		putBuiltin("recyclerSetLayoutManagerHorizontal", "recycler_set_layout_manager_horizontal", "%m.recyclerview");
		putBuiltin("recyclerSetHasFixedSize", "recycler_set_has_fixed_size", "%m.recyclerview", "%b");
		putBuiltin("recyclerSmoothScrollToPosition", "recycler_smooth_scroll_to_position", "%m.recyclerview", "%d");
		putBuiltin("recyclerScrollToPositionWithOffset", "recycler_scroll_to_position_with_offset", "%m.recyclerview", "%d", "%d");
		putBuiltin("recyclerscrollparam", "recyclerscrollparam", "%m.recyclerscrollparam");
		putBuiltin("pagerscrollparam", "pagerscrollparam", "%m.pagerscrollparam");
		putBuiltin("pagerSetCustomViewData", "pager_set_custom_view_data", "%m.viewpager", "%m.listMap");
		putBuiltin("pagerSetFragmentAdapter", "pager_set_fragment_adapter", "%m.viewpager", "%m.fragmentAdapter", "%d");
		putBuiltin("pagerGetOffscreenPageLimit", "pager_get_offscreen_page_limit", "%m.viewpager");
		putBuiltin("pagerSetOffscreenPageLimit", "pager_set_offscreen_page_limit", "%m.viewpager", "%d");
		putBuiltin("pagerGetCurrentItem", "pager_get_current_item", "%m.viewpager");
		putBuiltin("pagerSetCurrentItem", "pager_set_current_item", "%m.viewpager", "%d");
		putBuiltin("onSwipeRefreshLayout", "on_swipe_refresh_layout", "%m.swiperefreshlayout");
		putBuiltin("setRefreshing", "set_refreshing", "%m.swiperefreshlayout", "%b");
		putBuiltin("viewOnLongClick", "view_on_long_click", "%m.view");
		putBuiltin("viewOnTouch", "view_on_touch", "%m.view");
		putBuiltin("checkboxOnChecked", "checkbox_on_checked", "%m.checkbox");
		putBuiltin("checkboxIsChecked", "checkbox_is_checked");
		putBuiltin("getBadgeCount", "get_badge_count", "%m.badgeview");
		putBuiltin("setBadgeNumber", "set_badge_number", "%m.badgeview", "%d");
		putBuiltin("setBadgeString", "set_badge_string", "%m.badgeview", "%s");
		putBuiltin("setBadgeBackground", "set_badge_background", "%m.badgeview", "%m.color");
		putBuiltin("setBadgeTextColor", "set_badge_text_color", "%m.badgeview", "%m.color");
		putBuiltin("setBadgeTextSize", "set_badge_text_size", "%m.badgeview", "%d");
		putBuiltin("setCustomLetter", "set_custom_letter", "%m.sidebar", "%s.inputOnly");
		putBuiltin("setBubbleColor", "set_bubble_color", "%m.view", "%m.color");
		putBuiltin("setBubbleStrokeColor", "set_bubble_stroke_color", "%m.view", "%m.color");
		putBuiltin("setBubbleStrokeWidth", "set_bubble_stroke_width", "%m.view", "%d");
		putBuiltin("setBubbleCornerRadius", "set_bubble_corner_radius", "%m.view", "%d");
		putBuiltin("setBubbleArrowHeight", "set_bubble_arrow_height", "%m.view", "%d");
		putBuiltin("setBubbleArrowWidth", "set_bubble_arrow_width", "%m.view", "%d");
		putBuiltin("setBubbleArrowPosition", "set_bubble_arrow_position", "%m.view", "%d");
		putBuiltin("patternToString", "pattern_to_string", "%m.patternview", "%m.listStr");
		putBuiltin("patternToMD5", "pattern_to_md5", "%m.patternview", "%m.listStr");
		putBuiltin("patternToSha1", "pattern_to_sha1", "%m.patternview", "%m.listStr");
		putBuiltin("patternSetDotCount", "pattern_set_dot_count", "%m.patternview", "%d");
		putBuiltin("patternSetNormalStateColor", "pattern_set_normal_state_color", "%m.patternview", "%m.color");
		putBuiltin("patternSetCorrectStateColor", "pattern_set_correct_state_color", "%m.patternview", "%m.color");
		putBuiltin("patternSetWrongStateColor", "pattern_set_wrong_state_color", "%m.patternview", "%m.color");
		putBuiltin("patternSetViewMode", "pattern_set_view_mode", "%m.patternview", "%m.patternviewmode");
		putBuiltin("patternLockClear", "pattern_lock_clear", "%m.patternview");
		putBuiltin("tilSetBoxBgColor", "til_set_box_bg_color", "%m.textinputlayout", "%m.color");
		putBuiltin("tilSetBoxStrokeColor", "til_set_box_stroke_color", "%m.textinputlayout", "%m.color");
		putBuiltin("tilSetBoxBgMode", "til_set_box_bg_mode", "%m.textinputlayout", "%m.til_box_mode");
		putBuiltin("tilSetBoxCornerRadii", "til_set_box_corner_radii", "%m.textinputlayout", "%d", "%d", "%d", "%d");
		putBuiltin("tilSetError", "til_set_error", "%m.textinputlayout", "%s");
		putBuiltin("tilSetErrorEnabled", "til_set_error_enabled", "%m.textinputlayout", "%b");
		putBuiltin("tilSetCounterEnabled", "til_set_counter_enabled", "%m.textinputlayout", "%b");
		putBuiltin("tilSetCounterMaxLength", "til_set_counter_max_length", "%m.textinputlayout", "%d");
		putBuiltin("tilGetCounterMaxLength", "til_get_counter_max_length", "%m.textinputlayout");
		putBuiltin("YTPVLifecycle", "ytpvlifecycle", "%m.youtubeview");
		putBuiltin("YTPVSetListener", "ytpvset_listener", "%m.youtubeview", "%s");
		putBuiltin("YTPVPlay", "ytpvplay", "%m.youtubeview");
		putBuiltin("YTPVPause", "ytpvpause", "%m.youtubeview");
		putBuiltin("YTPVLoadVideo", "ytpvload_video", "%m.youtubeview", "%s");
		putBuiltin("YTPVCueVideo", "ytpvcue_video", "%m.youtubeview", "%s");
		putBuiltin("YTPVSeekTo", "ytpvseek_to", "%m.youtubeview", "%d");
		// Dialog / BottomSheet fragment
		putBuiltin("dialogFragmentShow", "dialog_fragment_show", "%s");
		putBuiltin("bottomSheetShow", "bottom_sheet_show", "%s");
		putBuiltin("fragmentDismiss", "fragment_dismiss", "%m.fragment");
		putBuiltin("launchApp", "launch_app", "%m.intent", "%s");
		putBuiltin("changeStatebarColour", "change_statebar_colour", "%m.activity", "%m.color");
		putBuiltin("Dialog SetIcon", "dialog_set_icon", "%m.dialog", "%m.resource_bg");
		putBuiltin("ViewPagerNotifyOnDtatChange", "view_pager_notify_on_dtat_change", "%m.viewpager");
		putBuiltin("returnMap", "return_map", "%m.varMap");
		putBuiltin("returnListStr", "return_list_str", "%m.listStr");
		putBuiltin("returnListMap", "return_list_map", "%m.listMap");
		putBuiltin("returnView", "return_view", "%m.view");
		putBuiltin("repeatKnownNum", "repeat_known_num", "%d", "%s.inputOnly");
		putBuiltin("whileLoop", "while_loop", "%b");
		putBuiltin("tryCatch", "try_catch");
		putBuiltin("switchStr", "switch_str", "%s");
		putBuiltin("switchNum", "switch_num", "%d");
		putBuiltin("caseStr", "case_str", "%s");
		putBuiltin("caseNum", "case_num", "%d");
		putBuiltin("defaultSwitch", "default_switch");
		putBuiltin("returnString", "return_string", "%s");
		putBuiltin("returnNumber", "return_number", "%d");
		putBuiltin("returnBoolean", "return_boolean", "%b");
		putBuiltin("reverseList", "reverse_list", "%m.list");
		putBuiltin("shuffleList", "shuffle_list", "%m.list");
		putBuiltin("sortList", "sort_list", "%m.listStr");
		putBuiltin("sortListnum", "sort_listnum", "%m.listInt");
		putBuiltin("swapInList", "swap_in_list", "%m.list", "%d", "%d");
		putBuiltin("getMapAtPosListmap", "get_map_at_pos_listmap", "%d", "%m.listMap");
		putBuiltin("setMapAtPosListmap", "set_map_at_pos_listmap", "%m.varMap", "%d", "%m.listMap");
		putBuiltin("setAtPosListstr", "set_at_pos_liststr", "%s", "%d", "%m.listStr");
		putBuiltin("setAtPosListnum", "set_at_pos_listnum", "%d", "%d", "%m.listInt");
		putBuiltin("GsonListTojsonString", "gson_list_tojson_string", "%m.list");
		putBuiltin("GsonStringToListString", "gson_string_to_list_string", "%s", "%m.listStr");
		putBuiltin("GsonStringToListNumber", "gson_string_to_list_number", "%s", "%m.listInt");
		putBuiltin("hashmapGetNumber", "hashmap_get_number", "%m.varMap", "%s");
		putBuiltin("hashmapPutNumber", "hashmap_put_number", "%m.varMap", "%s", "%d");
		putBuiltin("hashmapPutNumber2", "hashmap_put_number2", "%m.varMap", "%s", "%d");
		putBuiltin("hashmapGetBoolean", "hashmap_get_boolean", "%m.varMap", "%s");
		putBuiltin("hashmapPutBoolean", "hashmap_put_boolean", "%m.varMap", "%s", "%b");
		putBuiltin("hashmapGetMap", "hashmap_get_map", "%m.varMap", "%s");
		putBuiltin("hashmapPutMap", "hashmap_put_map", "%m.varMap", "%s", "%m.varMap");
		putBuiltin("hashmapListstr", "hashmap_liststr", "%m.varMap", "%s");
		putBuiltin("hashmapPutListstr", "hashmap_put_liststr", "%m.varMap", "%s", "%m.listStr");
		putBuiltin("hashmapGetListmap", "hashmap_get_listmap", "%m.varMap", "%s");
		putBuiltin("hashmapPutListmap", "hashmap_put_listmap", "%m.varMap", "%s", "%m.listMap");
		putBuiltin("asdBoolean", "asd_boolean", "%s.inputOnly");
		putBuiltin("asdNumber", "asd_number", "%s.inputOnly");
		putBuiltin("asdString", "asd_string", "%s.inputOnly");
		putBuiltin("RepeatKnownNumDescending", "repeat_known_num_descending", "%d", "%s.inputOnly");
		putBuiltin("interstitialAdLoad", "interstitial_ad_load", "%m.interstitialad", "%m.activity");
		putBuiltin("interstitialAdShow", "interstitial_ad_show", "%m.interstitialad", "%m.activity");
		putBuiltin("interstitialAdIsLoaded", "interstitial_ad_is_loaded", "%m.interstitialad");
		putBuiltin("interstitialAdRegisterFullScreenContentCallback", "interstitial_ad_register_full_screen_content_callback", "%m.interstitialad");
		putBuiltin("rewardedAdRegisterFullScreenContentCallback", "rewarded_ad_register_full_screen_content_callback", "%m.videoad");
		putBuiltin("getResString", "get_res_string", "%m.ResString");
	}

	// ========== Legacy name -> key/params tables (replaces the huge string switches) ==========
	private static final java.util.HashMap<String, String> LEGACY_ROOT_SPEC_KEYS = new java.util.HashMap<>();
	private static final java.util.HashMap<String, String> LEGACY_BLOCK_KEYS = new java.util.HashMap<>();
	private static final java.util.HashMap<String, String[]> LEGACY_ROOT_SPEC_PARAMS = new java.util.HashMap<>();
	private static final java.util.HashMap<String, String[]> LEGACY_BLOCK_PARAMS = new java.util.HashMap<>();
	static {
		putRootSpecKeysPart1();
		putRootSpecKeysPart2();
		putBlockKeysPart1();
		putBlockKeysPart2();
		putBlockKeysPart3();
		putBlockKeysPart4();
		putBlockKeysPart5();
		putBlockKeysPart6();
		putBlockKeysPart7();
		putRootSpecParamsPart1();
		putBlockParamsPart1();
		putBlockParamsPart2();
		putBlockParamsPart3();
		putBlockParamsPart4();
		putBlockParamsPart5();
		putBlockParamsPart6();
		putBlockParamsPart7();
	}

	private static void putRootSpecKeysPart1() {
		LEGACY_ROOT_SPEC_KEYS.put("onStartTrackingTouch", "on_start_tracking_touch");
		LEGACY_ROOT_SPEC_KEYS.put("onSpeechError", "on_speech_error");
		LEGACY_ROOT_SPEC_KEYS.put("onResponse", "on_response");
		LEGACY_ROOT_SPEC_KEYS.put("onDataReceived", "on_data_received");
		LEGACY_ROOT_SPEC_KEYS.put("onProgressChanged", "on_progress_changed");
		LEGACY_ROOT_SPEC_KEYS.put("onSignInUserComplete", "on_sign_in_user_complete");
		LEGACY_ROOT_SPEC_KEYS.put("onChildMoved", "on_child_moved");
		LEGACY_ROOT_SPEC_KEYS.put("onDataChanged", "on_data_changed");
		LEGACY_ROOT_SPEC_KEYS.put("onDataCancelled", "on_data_cancelled");
		LEGACY_ROOT_SPEC_KEYS.put("onPhoneSignInSuccess", "on_phone_sign_in_success");
		LEGACY_ROOT_SPEC_KEYS.put("onPhoneSignInFailed", "on_phone_sign_in_failed");
		LEGACY_ROOT_SPEC_KEYS.put("onEmailVerificationSent", "on_email_verification_sent");
		LEGACY_ROOT_SPEC_KEYS.put("onUpdateEmailComplete", "on_update_email_complete");
		LEGACY_ROOT_SPEC_KEYS.put("onUpdatePasswordComplete", "on_update_password_complete");
		LEGACY_ROOT_SPEC_KEYS.put("onProfileUpdated", "on_profile_updated");
		LEGACY_ROOT_SPEC_KEYS.put("onUserDeleted", "on_user_deleted");
		LEGACY_ROOT_SPEC_KEYS.put("onUploadFailed", "on_upload_failed");
		LEGACY_ROOT_SPEC_KEYS.put("onDownloadFailed", "on_download_failed");
		LEGACY_ROOT_SPEC_KEYS.put("onDeleteFailed", "on_delete_failed");
		LEGACY_ROOT_SPEC_KEYS.put("onSignInAnonymouslyComplete", "on_sign_in_anonymously_complete");
		LEGACY_ROOT_SPEC_KEYS.put("onCreateUserFailed", "on_create_user_failed");
		LEGACY_ROOT_SPEC_KEYS.put("onSignInFailed", "on_sign_in_failed");
		LEGACY_ROOT_SPEC_KEYS.put("onResetPasswordFailed", "on_reset_password_failed");
		LEGACY_ROOT_SPEC_KEYS.put("onAuthStateChanged", "on_auth_state_changed");
		LEGACY_ROOT_SPEC_KEYS.put("onIdTokenChanged", "on_id_token_changed");
		LEGACY_ROOT_SPEC_KEYS.put("onDestroy", "on_destroy");
		LEGACY_ROOT_SPEC_KEYS.put("onMapReady", "on_map_ready");
		LEGACY_ROOT_SPEC_KEYS.put("onClick", "on_clicked");
		LEGACY_ROOT_SPEC_KEYS.put("onPause", "on_pause");
		LEGACY_ROOT_SPEC_KEYS.put("onStart", "on_start");
		LEGACY_ROOT_SPEC_KEYS.put("onDeleteSuccess", "on_delete_success");
		LEGACY_ROOT_SPEC_KEYS.put("onAnimationEnd", "on_animation_end");
		LEGACY_ROOT_SPEC_KEYS.put("onBackPressed", "on_back_pressed");
		LEGACY_ROOT_SPEC_KEYS.put("onStop", "on_stop");
		LEGACY_ROOT_SPEC_KEYS.put("onDateChange", "on_date_change");
		LEGACY_ROOT_SPEC_KEYS.put("onChildChanged", "on_child_changed");
		LEGACY_ROOT_SPEC_KEYS.put("onLocationChanged", "on_location_changed");
		LEGACY_ROOT_SPEC_KEYS.put("onUploadProgress", "on_upload_progress");
		LEGACY_ROOT_SPEC_KEYS.put("onConnectionStopped", "on_connection_stopped");
		LEGACY_ROOT_SPEC_KEYS.put("onConnectionError", "on_connection_error");
		LEGACY_ROOT_SPEC_KEYS.put("onAnimationStart", "on_animation_start");
		LEGACY_ROOT_SPEC_KEYS.put("onConnected", "on_connected");
		LEGACY_ROOT_SPEC_KEYS.put("onCheckedChange", "on_check_changed");
		LEGACY_ROOT_SPEC_KEYS.put("onResetPasswordEmailSent", "on_reset_password_email_sent");
		LEGACY_ROOT_SPEC_KEYS.put("onItemSelected", "on_item_selected");
		LEGACY_ROOT_SPEC_KEYS.put("onPageFinished", "on_page_finished");
		LEGACY_ROOT_SPEC_KEYS.put("onChildRemoved", "on_child_removed");
		LEGACY_ROOT_SPEC_KEYS.put("initializeLogic", "initialize");
		LEGACY_ROOT_SPEC_KEYS.put("onErrorResponse", "on_error_response");
		LEGACY_ROOT_SPEC_KEYS.put("onUploadSuccess", "on_upload_success");
		LEGACY_ROOT_SPEC_KEYS.put("onAnimationCancel", "on_animation_cancel");
		LEGACY_ROOT_SPEC_KEYS.put("onBindCustomView", "on_bind_custom_view");
		LEGACY_ROOT_SPEC_KEYS.put("onPostCreate", "on_post_created");
		LEGACY_ROOT_SPEC_KEYS.put("onFailure", "on_failure");
		LEGACY_ROOT_SPEC_KEYS.put("onDataSent", "on_data_sent");
		LEGACY_ROOT_SPEC_KEYS.put("onChildAdded", "on_child_added");
		LEGACY_ROOT_SPEC_KEYS.put("onTextChanged", "on_text_changed");
		LEGACY_ROOT_SPEC_KEYS.put("onCancelled", "on_cancelled");
		LEGACY_ROOT_SPEC_KEYS.put("onAdClosed", "on_ad_closed");
		LEGACY_ROOT_SPEC_KEYS.put("onSpeechResult", "on_speech_result");
		LEGACY_ROOT_SPEC_KEYS.put("onItemClicked", "on_item_clicked");
		LEGACY_ROOT_SPEC_KEYS.put("onAdLoaded", "on_ad_loaded");
		LEGACY_ROOT_SPEC_KEYS.put("onSensorChanged", "on_sensor_changed");
		LEGACY_ROOT_SPEC_KEYS.put("onAdOpened", "on_ad_opened");
		LEGACY_ROOT_SPEC_KEYS.put("onPictureTaken", "on_picture_taken");
		LEGACY_ROOT_SPEC_KEYS.put("onDownloadProgress", "on_download_progress");
		LEGACY_ROOT_SPEC_KEYS.put("onPictureTakenCancel", "on_picture_taken_cancel");
		LEGACY_ROOT_SPEC_KEYS.put("onDownloadSuccess", "on_download_success");
		LEGACY_ROOT_SPEC_KEYS.put("onResume", "on_resume");
	}

	private static void putRootSpecKeysPart2() {
		LEGACY_ROOT_SPEC_KEYS.put("onStopTrackingTouch", "on_stop_tracking_touch");
		LEGACY_ROOT_SPEC_KEYS.put("onCreateUserComplete", "on_create_user_complete");
		LEGACY_ROOT_SPEC_KEYS.put("onPageStarted", "on_page_started");
		LEGACY_ROOT_SPEC_KEYS.put("onFilesPickedCancel", "on_files_picked_cancel");
		LEGACY_ROOT_SPEC_KEYS.put("onMarkerClicked", "on_marker_clicked");
		LEGACY_ROOT_SPEC_KEYS.put("onAdFailedToLoad", "on_ad_failed_to_load");
		LEGACY_ROOT_SPEC_KEYS.put("onItemLongClicked", "on_item_long_clicked");
		LEGACY_ROOT_SPEC_KEYS.put("onTabSelected", "on_tab_selected");
		LEGACY_ROOT_SPEC_KEYS.put("onTabUnselected", "on_tab_unselected");
		LEGACY_ROOT_SPEC_KEYS.put("onTabReselected", "on_tab_reselected");
		LEGACY_ROOT_SPEC_KEYS.put("onNavigationItemSelected", "on_navigation_item_selected");
		LEGACY_ROOT_SPEC_KEYS.put("onRefresh", "on_refresh");
		LEGACY_ROOT_SPEC_KEYS.put("onPageSelected", "on_page_selected");
		LEGACY_ROOT_SPEC_KEYS.put("onPageScrolled", "on_page_scrolled");
		LEGACY_ROOT_SPEC_KEYS.put("onPageScrollStateChanged", "on_page_scroll_state_changed");
		LEGACY_ROOT_SPEC_KEYS.put("onQueryTextSubmit", "on_query_text_submit");
		LEGACY_ROOT_SPEC_KEYS.put("onQueryTextChange", "on_query_text_change");
		LEGACY_ROOT_SPEC_KEYS.put("onTimeChanged", "on_time_changed");
		LEGACY_ROOT_SPEC_KEYS.put("onRatingChanged", "on_rating_changed");
		LEGACY_ROOT_SPEC_KEYS.put("onValueChange", "on_value_change");
		LEGACY_ROOT_SPEC_KEYS.put("onScrollChange", "on_scroll_change");
		LEGACY_ROOT_SPEC_KEYS.put("onLongClick", "on_long_click");
		LEGACY_ROOT_SPEC_KEYS.put("onTouch", "on_touch");
		LEGACY_ROOT_SPEC_KEYS.put("onFocusChange", "on_focus_change");
		LEGACY_ROOT_SPEC_KEYS.put("onEditorAction", "on_editor_action");
		LEGACY_ROOT_SPEC_KEYS.put("onScrolled", "on_scrolled");
		LEGACY_ROOT_SPEC_KEYS.put("onScrollStateChanged", "on_scroll_state_changed");
		LEGACY_ROOT_SPEC_KEYS.put("shouldOverrideUrlLoading", "should_override_url_loading");
		LEGACY_ROOT_SPEC_KEYS.put("onNothingSelected", "on_nothing_selected");
		LEGACY_ROOT_SPEC_KEYS.put("beforeTextChanged", "before_text_changed");
		LEGACY_ROOT_SPEC_KEYS.put("afterTextChanged", "after_text_changed");
		LEGACY_ROOT_SPEC_KEYS.put("onDrawerOpened", "on_drawer_opened");
		LEGACY_ROOT_SPEC_KEYS.put("onDrawerClosed", "on_drawer_closed");
		LEGACY_ROOT_SPEC_KEYS.put("onDrawerSlide", "on_drawer_slide");
		LEGACY_ROOT_SPEC_KEYS.put("onOffsetChanged", "on_offset_changed");
		LEGACY_ROOT_SPEC_KEYS.put("onChronometerTick", "on_chronometer_tick");
		LEGACY_ROOT_SPEC_KEYS.put("onPatternDetected", "on_pattern_detected");
		LEGACY_ROOT_SPEC_KEYS.put("onOTPComplete", "on_otp_complete");
		LEGACY_ROOT_SPEC_KEYS.put("onReady", "on_ready");
		LEGACY_ROOT_SPEC_KEYS.put("onStateChange", "on_state_change");
		LEGACY_ROOT_SPEC_KEYS.put("onGroupClick", "on_group_click");
		LEGACY_ROOT_SPEC_KEYS.put("onChildClick", "on_child_click");

		LEGACY_ROOT_SPEC_KEYS.put("onAnimationRepeat", "on_animation_repeat");
		LEGACY_ROOT_SPEC_KEYS.put("onCheckedChanged", "on_checked_changed");
		LEGACY_ROOT_SPEC_KEYS.put("onCompletion", "on_completion");
		LEGACY_ROOT_SPEC_KEYS.put("onGroupExpand", "on_group_expand");
		LEGACY_ROOT_SPEC_KEYS.put("onGroupCollapse", "on_group_collapse");
		LEGACY_ROOT_SPEC_KEYS.put("onIsPlayingChanged", "on_is_playing_changed");
		LEGACY_ROOT_SPEC_KEYS.put("onPatternStart", "on_pattern_start");
		LEGACY_ROOT_SPEC_KEYS.put("onPatternCleared", "on_pattern_cleared");
		LEGACY_ROOT_SPEC_KEYS.put("onPlayerStateChanged", "on_player_state_changed");
		LEGACY_ROOT_SPEC_KEYS.put("onPrepared", "on_prepared");
		LEGACY_ROOT_SPEC_KEYS.put("onFilesPicked", "on_files_picked");

		// Component events (PhoneAuth / FCM / Notification / Rewarded / AsyncTask / Dialog / etc.)
		LEGACY_ROOT_SPEC_KEYS.put("onVerificationCompleted", "on_verification_completed");
		LEGACY_ROOT_SPEC_KEYS.put("onVerificationFailed", "on_verification_failed");
		LEGACY_ROOT_SPEC_KEYS.put("onCodeSent", "on_code_sent");
		LEGACY_ROOT_SPEC_KEYS.put("onCodeAutoRetrievalTimeout", "on_code_auto_retrieval_timeout");
		LEGACY_ROOT_SPEC_KEYS.put("onMessageReceived", "on_message_received");
		LEGACY_ROOT_SPEC_KEYS.put("onNewToken", "on_new_token");
		LEGACY_ROOT_SPEC_KEYS.put("onMessageSent", "on_message_sent");
		LEGACY_ROOT_SPEC_KEYS.put("onSendError", "on_send_error");
		LEGACY_ROOT_SPEC_KEYS.put("onNotificationClicked", "on_notification_clicked");
		LEGACY_ROOT_SPEC_KEYS.put("onNotificationDismissed", "on_notification_dismissed");
		LEGACY_ROOT_SPEC_KEYS.put("onRewarded", "on_rewarded");
		LEGACY_ROOT_SPEC_KEYS.put("onUserEarnedReward", "on_user_earned_reward");
		LEGACY_ROOT_SPEC_KEYS.put("onRewardedVideoAdLoaded", "on_rewarded_video_ad_loaded");
		LEGACY_ROOT_SPEC_KEYS.put("onRewardedVideoAdFailedToLoad", "on_rewarded_video_ad_failed_to_load");
		LEGACY_ROOT_SPEC_KEYS.put("onRewardedVideoAdOpened", "on_rewarded_video_ad_opened");
		LEGACY_ROOT_SPEC_KEYS.put("onRewardedVideoAdClosed", "on_rewarded_video_ad_closed");
		LEGACY_ROOT_SPEC_KEYS.put("onRewardedVideoAdStarted", "on_rewarded_video_ad_started");
		LEGACY_ROOT_SPEC_KEYS.put("onRewardedVideoAdCompleted", "on_rewarded_video_ad_completed");
		LEGACY_ROOT_SPEC_KEYS.put("onPreExecute", "on_pre_execute");
		LEGACY_ROOT_SPEC_KEYS.put("onPostExecute", "on_post_execute");
		LEGACY_ROOT_SPEC_KEYS.put("onProgressUpdate", "on_progress_update");
		LEGACY_ROOT_SPEC_KEYS.put("onBackground", "on_background");
		LEGACY_ROOT_SPEC_KEYS.put("onDialogPositive", "on_dialog_positive");
		LEGACY_ROOT_SPEC_KEYS.put("onDialogNegative", "on_dialog_negative");
		LEGACY_ROOT_SPEC_KEYS.put("onDialogDismiss", "on_dialog_dismiss");
		LEGACY_ROOT_SPEC_KEYS.put("onDialogCancel", "on_dialog_cancel");
		LEGACY_ROOT_SPEC_KEYS.put("onDateSet", "on_date_set");
		LEGACY_ROOT_SPEC_KEYS.put("onTimeSet", "on_time_set");
		LEGACY_ROOT_SPEC_KEYS.put("onSpeechInit", "on_speech_init");
		LEGACY_ROOT_SPEC_KEYS.put("onSpeechDone", "on_speech_done");
		LEGACY_ROOT_SPEC_KEYS.put("onSoundLoaded", "on_sound_loaded");
		LEGACY_ROOT_SPEC_KEYS.put("onTimerTick", "on_timer_tick");
		LEGACY_ROOT_SPEC_KEYS.put("onGoogleSignInSuccess", "on_google_sign_in_success");
		LEGACY_ROOT_SPEC_KEYS.put("onGoogleSignInFailed", "on_google_sign_in_failed");
	}

	private static void putBlockKeysPart1() {
		LEGACY_BLOCK_KEYS.put("webViewLoadUrl", "webview_load_url");
		LEGACY_BLOCK_KEYS.put("mapIsEmpty", "map_is_empty");
		LEGACY_BLOCK_KEYS.put("firebasestorageDownloadFile", "firebasestorage_download_file");
		LEGACY_BLOCK_KEYS.put("fileutillistdir", "fileutil_list_dir");
		LEGACY_BLOCK_KEYS.put("bluetoothConnectStartConnectionToUuid", "bluetoothconnect_start_connection_to_uuid");
		LEGACY_BLOCK_KEYS.put("calendarViewSetDate", "calendarview_set_date");
		LEGACY_BLOCK_KEYS.put("fileRemoveData", "file_remove_data");
		LEGACY_BLOCK_KEYS.put("listSetData", "list_set_data");
		LEGACY_BLOCK_KEYS.put("mapViewSetMarkerVisible", "mapview_set_marker_visible");
		LEGACY_BLOCK_KEYS.put("stringContains", "string_contains");
		LEGACY_BLOCK_KEYS.put("copyToClipboard", "copy_to_clipboard");
		LEGACY_BLOCK_KEYS.put("firebaseauthSignOutUser", "firebaseauth_signout");
		LEGACY_BLOCK_KEYS.put("firebaseStartListen", "firebase_start_listen");
		LEGACY_BLOCK_KEYS.put("getExternalStorageDir", "get_external_storage_dir");
		LEGACY_BLOCK_KEYS.put("setVarBoolean", "set_var_bool");
		LEGACY_BLOCK_KEYS.put("toNumber", "to_number");
		LEGACY_BLOCK_KEYS.put("objectanimatorSetDuration", "objectanimator_set_duration");
		LEGACY_BLOCK_KEYS.put("soundpoolLoad", "soundpool_load");
		LEGACY_BLOCK_KEYS.put("setBitmapFileBrightness", "set_bitmap_brightness");
		LEGACY_BLOCK_KEYS.put("setColorFilter", "set_color_filter");
		LEGACY_BLOCK_KEYS.put("listSmoothScrollTo", "list_smooth_scrollto");
		LEGACY_BLOCK_KEYS.put("toString", "to_string");
		LEGACY_BLOCK_KEYS.put("mediaplayerPause", "mediaplayer_pause");
		LEGACY_BLOCK_KEYS.put("mediaplayerReset", "mediaplayer_reset");
		LEGACY_BLOCK_KEYS.put("mediaplayerStart", "mediaplayer_start");
		LEGACY_BLOCK_KEYS.put("mediaplayerSeek", "mediaplayer_seek");
		LEGACY_BLOCK_KEYS.put("isDrawerOpen", "is_drawer_open");
		LEGACY_BLOCK_KEYS.put("objectanimatorSetRepeatMode", "objectanimator_set_repeat_mode");
		LEGACY_BLOCK_KEYS.put("intentSetData", "intent_set_data");
		LEGACY_BLOCK_KEYS.put("setTrackResource", "set_track_resource");
		LEGACY_BLOCK_KEYS.put("speechToTextShutdown", "speechtotext_shutdown");
		LEGACY_BLOCK_KEYS.put("stringJoin", "string_join");
		LEGACY_BLOCK_KEYS.put("objectanimatorStart", "objectanimator_start");
		LEGACY_BLOCK_KEYS.put("stringIndex", "string_index");
		LEGACY_BLOCK_KEYS.put("startActivity", "start_activity");
		LEGACY_BLOCK_KEYS.put("setBgColor", "set_bg_color");
		LEGACY_BLOCK_KEYS.put("dialogCancelButton", "dialog_cancel_button");
		LEGACY_BLOCK_KEYS.put("fileutilisdir", "fileutil_is_dir");
		LEGACY_BLOCK_KEYS.put("mediaplayerIsLooping", "mediaplayer_is_looping");
		LEGACY_BLOCK_KEYS.put("fileutilwrite", "fileutil_write");
		LEGACY_BLOCK_KEYS.put("dialogDismiss", "dialog_dismiss");
		LEGACY_BLOCK_KEYS.put("spnSetSelection", "spn_set_selection");
		LEGACY_BLOCK_KEYS.put("seekBarGetMax", "seekbar_get_max");
		LEGACY_BLOCK_KEYS.put("bluetoothConnectIsBluetoothEnabled", "bluetoothconnect_is_bluetooth_enabled");
		LEGACY_BLOCK_KEYS.put("fileutilmakedir", "fileutil_make_dir");
		LEGACY_BLOCK_KEYS.put("dialogShow", "dialog_show");
		LEGACY_BLOCK_KEYS.put("getAtListInt", "get_at_list_int");
		LEGACY_BLOCK_KEYS.put("getAtListMap", "get_at_list_map");
		LEGACY_BLOCK_KEYS.put("getAtListStr", "get_at_list_str");
		LEGACY_BLOCK_KEYS.put("decreaseInt", "decrease_int");
	}

	private static void putBlockKeysPart2() {
		LEGACY_BLOCK_KEYS.put("calendarSetTime", "calendar_set_time");
		LEGACY_BLOCK_KEYS.put("viewOnClick", "view_on_click");
		LEGACY_BLOCK_KEYS.put("mapViewZoomIn", "mapview_zoom_in");
		LEGACY_BLOCK_KEYS.put("mapViewZoomTo", "mapview_zoom_to");
		LEGACY_BLOCK_KEYS.put("firebaseDelete", "firebase_delete");
		LEGACY_BLOCK_KEYS.put("dialogSetTitle", "dialog_set_title");
		LEGACY_BLOCK_KEYS.put("clearList", "clear_list");
		LEGACY_BLOCK_KEYS.put("objectanimatorSetValue", "objectanimator_set_value");
		LEGACY_BLOCK_KEYS.put("getLocationX", "get_location_x");
		LEGACY_BLOCK_KEYS.put("getLocationY", "get_location_y");
		LEGACY_BLOCK_KEYS.put("bluetoothConnectSendData", "bluetoothconnect_send_data");
		LEGACY_BLOCK_KEYS.put("ifElse", "if_else");
		LEGACY_BLOCK_KEYS.put("gyroscopeStopListen", "gyroscope_stop_listen");
		LEGACY_BLOCK_KEYS.put("firebaseauthGetUid", "firebaseauth_get_uid");
		LEGACY_BLOCK_KEYS.put("bluetoothConnectReadyConnectionToUuid", "bluetoothconnect_ready_connection_to_uuid");
		LEGACY_BLOCK_KEYS.put("toStringFormat", "to_string_format");
		LEGACY_BLOCK_KEYS.put("objectanimatorSetRepeatCount", "objectanimator_set_repeat_count");
		LEGACY_BLOCK_KEYS.put("firebaseauthGetCurrentUser", "firebaseauth_get_email");
		LEGACY_BLOCK_KEYS.put("setListMap", "set_at_list_map");
		LEGACY_BLOCK_KEYS.put("toLowerCase", "to_lower_case");
		LEGACY_BLOCK_KEYS.put("calnedarViewSetMaxDate", "calendarview_set_max_date");
		LEGACY_BLOCK_KEYS.put("webViewGoForward", "webview_go_forward");
		LEGACY_BLOCK_KEYS.put("webViewCanGoBack", "webview_can_go_back");
		LEGACY_BLOCK_KEYS.put("seekBarSetMax", "seekbar_set_max");
		LEGACY_BLOCK_KEYS.put("mapGet", "map_get");
		LEGACY_BLOCK_KEYS.put("mapPut", "map_put");
		LEGACY_BLOCK_KEYS.put("mathPi", "math_pi");
		LEGACY_BLOCK_KEYS.put("resizeBitmapFileRetainRatio", "resize_bitmap_ratio");
		LEGACY_BLOCK_KEYS.put("mediaplayerGetDuration", "mediaplayer_get_duration");
		LEGACY_BLOCK_KEYS.put("mathGetDisplayWidth", "math_get_display_width");
		LEGACY_BLOCK_KEYS.put("objectanimatorCancel", "objectanimator_cancel");
		LEGACY_BLOCK_KEYS.put("mediaplayerSetLooping", "mediaplayer_set_looping");
		LEGACY_BLOCK_KEYS.put("insertMapToList", "insert_map_to_list");
		LEGACY_BLOCK_KEYS.put("soundpoolCreate", "soundpool_create");
		LEGACY_BLOCK_KEYS.put("random", "random");
		LEGACY_BLOCK_KEYS.put("repeat", "repeat");
		LEGACY_BLOCK_KEYS.put("listGetCheckedPosition", "list_get_checked_position");
		LEGACY_BLOCK_KEYS.put("getJpegRotate", "get_jpeg_rotate");
		LEGACY_BLOCK_KEYS.put("objectanimatorSetProperty", "objectanimator_set_property");
		LEGACY_BLOCK_KEYS.put("resizeBitmapFileWithRoundedBorder", "resize_bitmap_rounded");
		LEGACY_BLOCK_KEYS.put("dialogSetMessage", "dialog_set_message");
		LEGACY_BLOCK_KEYS.put("finishActivity", "finish_activity");
		LEGACY_BLOCK_KEYS.put("setVisible", "set_visible");
		LEGACY_BLOCK_KEYS.put("timerCancel", "timer_cancel");
		LEGACY_BLOCK_KEYS.put("textToSpeechShutdown", "texttospeech_shutdown");
		LEGACY_BLOCK_KEYS.put("strToListMap", "str_to_list_map");
		LEGACY_BLOCK_KEYS.put("camerastarttakepicture", "camera_start_take_picture");
		LEGACY_BLOCK_KEYS.put("forever", "forever");
		LEGACY_BLOCK_KEYS.put("stringReplaceAll", "string_replace_all");
		LEGACY_BLOCK_KEYS.put("intentSetFlags", "intent_set_flags");
	}

	private static void putBlockKeysPart3() {
		LEGACY_BLOCK_KEYS.put("objectanimatorSetInterpolator", "objectanimator_set_interpolator");
		LEGACY_BLOCK_KEYS.put("webViewGetUrl", "webview_get_url");
		LEGACY_BLOCK_KEYS.put("webViewGoBack", "webview_go_back");
		LEGACY_BLOCK_KEYS.put("speechToTextStartListening", "speechtotext_start_listening");
		LEGACY_BLOCK_KEYS.put("fileutilcopy", "fileutil_copy");
		LEGACY_BLOCK_KEYS.put("fileutilmove", "fileutil_move");
		LEGACY_BLOCK_KEYS.put("fileutilread", "fileutil_read");
		LEGACY_BLOCK_KEYS.put("setChecked", "set_checked");
		LEGACY_BLOCK_KEYS.put("spnRefresh", "spn_refresh");
		LEGACY_BLOCK_KEYS.put("webViewClearHistory", "webview_clear_history");
		LEGACY_BLOCK_KEYS.put("bluetoothConnectGetRandomUuid", "bluetoothconnect_get_random_uuid");
		LEGACY_BLOCK_KEYS.put("setClickable", "set_clickable");
		LEGACY_BLOCK_KEYS.put("firebaseGetChildren", "firebase_get_children");
		LEGACY_BLOCK_KEYS.put("fileSetData", "file_set_data");
		LEGACY_BLOCK_KEYS.put("toUpperCase", "to_upper_case");
		LEGACY_BLOCK_KEYS.put("mapViewAddMarker", "mapview_add_marker");
		LEGACY_BLOCK_KEYS.put("webViewSetCacheMode", "webview_set_cache_mode");
		LEGACY_BLOCK_KEYS.put("calendarDiff", "calendar_diff");
		LEGACY_BLOCK_KEYS.put("insertListInt", "insert_list_int");
		LEGACY_BLOCK_KEYS.put("insertListMap", "insert_list_map");
		LEGACY_BLOCK_KEYS.put("insertListStr", "insert_list_str");
		LEGACY_BLOCK_KEYS.put("stringEquals", "string_equals");
		LEGACY_BLOCK_KEYS.put("intentPutExtra", "intent_put_extra");
		LEGACY_BLOCK_KEYS.put("closeDrawer", "close_drawer");
		LEGACY_BLOCK_KEYS.put("mediaplayerRelease", "mediaplayer_release");
		LEGACY_BLOCK_KEYS.put("toStringWithDecimal", "to_string_with_decimal");
		LEGACY_BLOCK_KEYS.put("stringSub", "string_sub");
		LEGACY_BLOCK_KEYS.put("firebaseauthIsLoggedIn", "firebaseauth_is_logged_in");
		LEGACY_BLOCK_KEYS.put("fileutilisexist", "fileutil_is_exist");
		LEGACY_BLOCK_KEYS.put("stringLength", "string_length");
		LEGACY_BLOCK_KEYS.put("containListInt", "contain_list_int");
		LEGACY_BLOCK_KEYS.put("containListMap", "contain_list_map");
		LEGACY_BLOCK_KEYS.put("containListStr", "contain_list_str");
		LEGACY_BLOCK_KEYS.put("webViewZoomIn", "webview_zoom_in");
		LEGACY_BLOCK_KEYS.put("openDrawer", "open_drawer");
		LEGACY_BLOCK_KEYS.put("getText", "get_text");
		LEGACY_BLOCK_KEYS.put("vibratorAction", "vibrator_action");
		LEGACY_BLOCK_KEYS.put("firebaseauthResetPassword", "firebaseauth_reset_password");
		LEGACY_BLOCK_KEYS.put("dialogOkButton", "dialog_ok_button");
		LEGACY_BLOCK_KEYS.put("bluetoothConnectIsBluetoothActivated", "bluetoothconnect_is_bluetooth_activated");
		LEGACY_BLOCK_KEYS.put("firebaseauthCreateUser", "firebaseauth_create_user");
		LEGACY_BLOCK_KEYS.put("firebaseGetPushKey", "firebase_get_key");
		LEGACY_BLOCK_KEYS.put("%", "rest");
		LEGACY_BLOCK_KEYS.put("*", "times");
		LEGACY_BLOCK_KEYS.put("+", "plus");
		LEGACY_BLOCK_KEYS.put("-", "minus");
		LEGACY_BLOCK_KEYS.put("/", "divide");
		LEGACY_BLOCK_KEYS.put("<", "smaller");
		LEGACY_BLOCK_KEYS.put("=", "equal");
		LEGACY_BLOCK_KEYS.put(">", "bigger");
	}

	private static void putBlockKeysPart4() {
		LEGACY_BLOCK_KEYS.put("&&", "and");
		LEGACY_BLOCK_KEYS.put("if", "if");
		LEGACY_BLOCK_KEYS.put("||", "or");
		LEGACY_BLOCK_KEYS.put("not", "not");
		LEGACY_BLOCK_KEYS.put("else", "else");
		LEGACY_BLOCK_KEYS.put("trim", "trim");
		LEGACY_BLOCK_KEYS.put("true", "true");
		LEGACY_BLOCK_KEYS.put("calendarFormat", "calendar_format");
		LEGACY_BLOCK_KEYS.put("resizeBitmapFileToCircle", "resize_bitmap_circle");
		LEGACY_BLOCK_KEYS.put("bluetoothConnectActivateBluetooth", "bluetoothconnect_activate_bluetooth");
		LEGACY_BLOCK_KEYS.put("calendarGetNow", "calendar_get_now");
		LEGACY_BLOCK_KEYS.put("setBitmapFileContrast", "set_bitmap_contrast");
		LEGACY_BLOCK_KEYS.put("firebasePush", "firebase_push");
		LEGACY_BLOCK_KEYS.put("break", "break");
		LEGACY_BLOCK_KEYS.put("false", "false");
		LEGACY_BLOCK_KEYS.put("mathE", "math_e");
		LEGACY_BLOCK_KEYS.put("speechToTextStopListening", "speechtotext_stop_listening");
		LEGACY_BLOCK_KEYS.put("listSetCustomViewData", "list_set_custom_view_data");
		LEGACY_BLOCK_KEYS.put("mapClear", "map_clear");
		LEGACY_BLOCK_KEYS.put("cropBitmapFileFromCenter", "crop_bitmap_center");
		LEGACY_BLOCK_KEYS.put("mapToStr", "map_to_str");
		LEGACY_BLOCK_KEYS.put("setEnable", "set_enable");
		LEGACY_BLOCK_KEYS.put("calendarViewGetDate", "calendarview_get_date");
		LEGACY_BLOCK_KEYS.put("adViewLoadAd", "adview_load_ad");
		LEGACY_BLOCK_KEYS.put("bluetoothConnectReadyConnection", "bluetoothconnect_ready_connection");
		LEGACY_BLOCK_KEYS.put("mapViewMoveCamera", "mapview_move_camera");
		LEGACY_BLOCK_KEYS.put("textToSpeechSetSpeechRate", "texttospeech_set_speech_rate");
		LEGACY_BLOCK_KEYS.put("mathAcos", "math_acos");
		LEGACY_BLOCK_KEYS.put("mathAsin", "math_asin");
		LEGACY_BLOCK_KEYS.put("mathAtan", "math_atan");
		LEGACY_BLOCK_KEYS.put("mathCeil", "math_ceil");
		LEGACY_BLOCK_KEYS.put("mathSqrt", "math_sqrt");
		LEGACY_BLOCK_KEYS.put("textToSpeechIsSpeaking", "texttospeech_is_speaking");
		LEGACY_BLOCK_KEYS.put("interstitialadShow", "interstitialad_show");
		LEGACY_BLOCK_KEYS.put("soundpoolStreamPlay", "soundpool_stream_play");
		LEGACY_BLOCK_KEYS.put("soundpoolStreamStop", "soundpool_stream_stop");
		LEGACY_BLOCK_KEYS.put("spnSetData", "spn_set_data");
		LEGACY_BLOCK_KEYS.put("getEnable", "get_enable");
		LEGACY_BLOCK_KEYS.put("getTranslationX", "get_translation_x");
		LEGACY_BLOCK_KEYS.put("getTranslationY", "get_translation_y");
		LEGACY_BLOCK_KEYS.put("calendarAdd", "calendar_add");
		LEGACY_BLOCK_KEYS.put("calendarSet", "calendar_set");
		LEGACY_BLOCK_KEYS.put("mapGetAllKeys", "map_get_all_keys");
		LEGACY_BLOCK_KEYS.put("mapContainKey", "map_contain_key");
		LEGACY_BLOCK_KEYS.put("objectanimatorSetFromTo", "objectanimator_set_from_to");
		LEGACY_BLOCK_KEYS.put("fileutilGetLastSegmentPath", "fileutil_get_last_segment_path");
		LEGACY_BLOCK_KEYS.put("setTextColor", "set_text_color");
		LEGACY_BLOCK_KEYS.put("resizeBitmapFileToSquare", "resize_bitmap_square");
		LEGACY_BLOCK_KEYS.put("filepickerstartpickfiles", "file_picker_start_pick_files");
		LEGACY_BLOCK_KEYS.put("mathToDegree", "math_to_degree");
	}

	private static void putBlockKeysPart5() {
		LEGACY_BLOCK_KEYS.put("progressBarSetIndeterminate", "progressbar_set_indeterminate");
		LEGACY_BLOCK_KEYS.put("webViewClearCache", "webview_clear_cache");
		LEGACY_BLOCK_KEYS.put("setRotate", "set_rotate");
		LEGACY_BLOCK_KEYS.put("scaleBitmapFile", "scale_bitmap");
		LEGACY_BLOCK_KEYS.put("setScaleX", "set_scale_x");
		LEGACY_BLOCK_KEYS.put("setScaleY", "set_scale_y");
		LEGACY_BLOCK_KEYS.put("listGetCheckedCount", "list_get_checked_count");
		LEGACY_BLOCK_KEYS.put("getMapInList", "get_map_in_list");
		LEGACY_BLOCK_KEYS.put("dialogNeutralButton", "dialog_neutral_button");
		LEGACY_BLOCK_KEYS.put("setVarInt", "set_var_int");
		LEGACY_BLOCK_KEYS.put("bluetoothConnectStartConnection", "bluetoothconnect_start_connection");
		LEGACY_BLOCK_KEYS.put("intentSetAction", "intent_set_action");
		LEGACY_BLOCK_KEYS.put("mathFloor", "math_floor");
		LEGACY_BLOCK_KEYS.put("mapViewSetMarkerIcon", "mapview_set_marker_icon");
		LEGACY_BLOCK_KEYS.put("mapViewSetMarkerInfo", "mapview_set_marker_info");
		LEGACY_BLOCK_KEYS.put("mathLog10", "math_log10");
		LEGACY_BLOCK_KEYS.put("mathRound", "math_round");
		LEGACY_BLOCK_KEYS.put("textToSpeechSetPitch", "texttospeech_set_pitch");
		LEGACY_BLOCK_KEYS.put("mapCreateNew", "map_create_new");
		LEGACY_BLOCK_KEYS.put("increaseInt", "increase_int");
		LEGACY_BLOCK_KEYS.put("indexListInt", "indexof_list_int");
		LEGACY_BLOCK_KEYS.put("indexListStr", "indexof_list_str");
		LEGACY_BLOCK_KEYS.put("getRotate", "get_rotate");
		LEGACY_BLOCK_KEYS.put("getScaleX", "get_scale_x");
		LEGACY_BLOCK_KEYS.put("getScaleY", "get_scale_y");
		LEGACY_BLOCK_KEYS.put("addMapToList", "add_map_to_list");
		LEGACY_BLOCK_KEYS.put("mapSize", "map_size");
		LEGACY_BLOCK_KEYS.put("mathAbs", "math_abs");
		LEGACY_BLOCK_KEYS.put("mathCos", "math_cos");
		LEGACY_BLOCK_KEYS.put("mathExp", "math_exp");
		LEGACY_BLOCK_KEYS.put("mathLog", "math_log");
		LEGACY_BLOCK_KEYS.put("mathMax", "math_max");
		LEGACY_BLOCK_KEYS.put("mathMin", "math_min");
		LEGACY_BLOCK_KEYS.put("mathPow", "math_pow");
		LEGACY_BLOCK_KEYS.put("mathSin", "math_sin");
		LEGACY_BLOCK_KEYS.put("mathTan", "math_tan");
		LEGACY_BLOCK_KEYS.put("setVarString", "set_var_str");
		LEGACY_BLOCK_KEYS.put("objectanimatorSetTarget", "objectanimator_set_target");
		LEGACY_BLOCK_KEYS.put("calendarGetTime", "calendar_get_time");
		LEGACY_BLOCK_KEYS.put("mathToRadian", "math_to_radian");
		LEGACY_BLOCK_KEYS.put("setBgResource", "set_bg_resource");
		LEGACY_BLOCK_KEYS.put("gyroscopeStartListen", "gyroscope_start_listen");
		LEGACY_BLOCK_KEYS.put("webViewStopLoading", "webview_stop_loading");
		LEGACY_BLOCK_KEYS.put("setBitmapFileColorFilter", "set_bitmap_color_filter");
		LEGACY_BLOCK_KEYS.put("mapViewSetMarkerColor", "mapview_set_marker_color");
		LEGACY_BLOCK_KEYS.put("mathGetDip", "math_get_dip");
		LEGACY_BLOCK_KEYS.put("fileutildelete", "fileutil_delete");
		LEGACY_BLOCK_KEYS.put("setHintTextColor", "set_hint_text_color");
		LEGACY_BLOCK_KEYS.put("getPackageDataDir", "get_package_data_dir");
		LEGACY_BLOCK_KEYS.put("requestnetworkSetHeaders", "requestnetwork_set_headers");
	}

	private static void putBlockKeysPart6() {
		LEGACY_BLOCK_KEYS.put("setImageUrl", "set_image_url");
		LEGACY_BLOCK_KEYS.put("firebaseauthSignInUser", "firebaseauth_signin_user");
		LEGACY_BLOCK_KEYS.put("fileutilEndsWith", "fileutil_ends_with");
		LEGACY_BLOCK_KEYS.put("mapViewZoomOut", "mapview_zoom_out");
		LEGACY_BLOCK_KEYS.put("lengthList", "length_list");
		LEGACY_BLOCK_KEYS.put("setThumbResource", "set_thumb_resource");
		LEGACY_BLOCK_KEYS.put("stringLastIndex", "string_last_index");
		LEGACY_BLOCK_KEYS.put("stringReplace", "string_replace");
		LEGACY_BLOCK_KEYS.put("firebasestorageDelete", "firebasestorage_delete");
		LEGACY_BLOCK_KEYS.put("firebasestorageUploadFile", "firebasestorage_upload_file");
		LEGACY_BLOCK_KEYS.put("objectanimatorIsRunning", "objectanimator_is_running");
		LEGACY_BLOCK_KEYS.put("addSourceDirectly", "add_source_directly");
		LEGACY_BLOCK_KEYS.put("mediaplayerCreate", "mediaplayer_create");
		LEGACY_BLOCK_KEYS.put("intentSetScreen", "intent_set_screen");
		LEGACY_BLOCK_KEYS.put("fileutilisfile", "fileutil_is_file");
		LEGACY_BLOCK_KEYS.put("listMapToStr", "list_map_to_str");
		LEGACY_BLOCK_KEYS.put("requestFocus", "request_focus");
		LEGACY_BLOCK_KEYS.put("textToSpeechStop", "texttospeech_stop");
		LEGACY_BLOCK_KEYS.put("spnGetSelection", "spn_get_selection");
		LEGACY_BLOCK_KEYS.put("setTranslationX", "set_translation_x");
		LEGACY_BLOCK_KEYS.put("setTranslationY", "set_translation_y");
		LEGACY_BLOCK_KEYS.put("setTypeface", "set_typeface");
		LEGACY_BLOCK_KEYS.put("fileutillength", "fileutil_length");
		LEGACY_BLOCK_KEYS.put("firebaseauthSignInAnonymously", "firebaseauth_signin_anonymously");
		LEGACY_BLOCK_KEYS.put("listSetItemChecked", "list_set_item_checked");
		LEGACY_BLOCK_KEYS.put("stringReplaceFirst", "string_replace_first");
		LEGACY_BLOCK_KEYS.put("setAlpha", "set_alpha");
		LEGACY_BLOCK_KEYS.put("setImage", "set_image");
		LEGACY_BLOCK_KEYS.put("listRefresh", "list_refresh");
		LEGACY_BLOCK_KEYS.put("setTitle", "set_title");
		LEGACY_BLOCK_KEYS.put("seekBarSetProgress", "seekbar_set_progress");
		LEGACY_BLOCK_KEYS.put("mapRemoveKey", "map_remove_key");
		LEGACY_BLOCK_KEYS.put("getPublicDir", "get_public_dir");
		LEGACY_BLOCK_KEYS.put("intentGetString", "intent_get_string");
		LEGACY_BLOCK_KEYS.put("seekBarGetProgress", "seekbar_get_progress");
		LEGACY_BLOCK_KEYS.put("listGetCheckedPositions", "list_get_checked_positions");
		LEGACY_BLOCK_KEYS.put("timerAfter", "timer_after");
		LEGACY_BLOCK_KEYS.put("requestnetworkStartRequestNetwork", "requestnetwork_start_request_network");
		LEGACY_BLOCK_KEYS.put("timerEvery", "timer_every");
		LEGACY_BLOCK_KEYS.put("fileutilStartsWith", "fileutil_starts_with");
		LEGACY_BLOCK_KEYS.put("webViewZoomOut", "webview_zoom_out");
		LEGACY_BLOCK_KEYS.put("textToSpeechSpeak", "texttospeech_speak");
		LEGACY_BLOCK_KEYS.put("deleteList", "delete_list");
		LEGACY_BLOCK_KEYS.put("strToMap", "str_to_map");
		LEGACY_BLOCK_KEYS.put("getChecked", "get_checked");
		LEGACY_BLOCK_KEYS.put("rotateBitmapFile", "rotate_bitmap");
		LEGACY_BLOCK_KEYS.put("doToast", "do_toast");
		LEGACY_BLOCK_KEYS.put("interstitialadCreate", "interstitialad_create");
		LEGACY_BLOCK_KEYS.put("fileGetData", "file_get_data");
		LEGACY_BLOCK_KEYS.put("mapViewSetMapType", "mapview_set_map_type");
	}

	private static void putBlockKeysPart7() {
		LEGACY_BLOCK_KEYS.put("locationManagerRemoveUpdates", "locationmanager_remove_updates");
		LEGACY_BLOCK_KEYS.put("mathGetDisplayHeight", "math_get_display_height");
		LEGACY_BLOCK_KEYS.put("webViewCanGoForward", "webview_can_go_forward");
		LEGACY_BLOCK_KEYS.put("mapViewSetMarkerPosition", "mapview_set_marker_position");
		LEGACY_BLOCK_KEYS.put("firebaseStopListen", "firebase_stop_listen");
		LEGACY_BLOCK_KEYS.put("requestnetworkSetParams", "requestnetwork_set_params");
		LEGACY_BLOCK_KEYS.put("firebaseAdd", "firebase_add");
		LEGACY_BLOCK_KEYS.put("getAlpha", "get_alpha");
		LEGACY_BLOCK_KEYS.put("bluetoothConnectStopConnection", "bluetoothconnect_stop_connection");
		LEGACY_BLOCK_KEYS.put("mediaplayerIsPlaying", "mediaplayer_is_playing");
		LEGACY_BLOCK_KEYS.put("skewBitmapFile", "skew_bitmap");
		LEGACY_BLOCK_KEYS.put("setImageFilePath", "set_image_file_path");
		LEGACY_BLOCK_KEYS.put("setHint", "set_hint");
		LEGACY_BLOCK_KEYS.put("setText", "set_text");
		LEGACY_BLOCK_KEYS.put("calendarViewSetMinDate", "calendarview_set_min_date");
		LEGACY_BLOCK_KEYS.put("interstitialadLoadAd", "interstitialad_load_ad");
		LEGACY_BLOCK_KEYS.put("addListInt", "add_list_int");
		LEGACY_BLOCK_KEYS.put("addListMap", "add_list_map");
		LEGACY_BLOCK_KEYS.put("addListStr", "add_list_str");
		LEGACY_BLOCK_KEYS.put("mediaplayerGetCurrent", "mediaplayer_get_current");
		LEGACY_BLOCK_KEYS.put("bluetoothConnectGetPairedDevices", "bluetoothconnect_get_paired_devices");
		LEGACY_BLOCK_KEYS.put("locationManagerRequestLocationUpdates", "locationmanager_request_location_updates");
	}

	private static void putRootSpecParamsPart1() {
		LEGACY_ROOT_SPEC_PARAMS.put("onSpeechError", new String[]{"%s.errorMessage"});
		LEGACY_ROOT_SPEC_PARAMS.put("onResponse", new String[]{"%s.tag", "%s.response"});
		LEGACY_ROOT_SPEC_PARAMS.put("onDataReceived", new String[]{"%s.tag", "%s.data"});
		LEGACY_ROOT_SPEC_PARAMS.put("onProgressChanged", new String[]{"%d.progressValue"});
		LEGACY_ROOT_SPEC_PARAMS.put("onSignInUserComplete", new String[]{"%b.success", "%s.errorMessage"});
		LEGACY_ROOT_SPEC_PARAMS.put("onChildMoved", new String[]{"%s.childKey", "%m.varMap.childValue"});
		LEGACY_ROOT_SPEC_PARAMS.put("onDataChanged", new String[]{"%s.key", "%m.varMap.value"});
		LEGACY_ROOT_SPEC_PARAMS.put("onDataCancelled", new String[]{"%s.errorMessage", "%d.errorCode"});
		LEGACY_ROOT_SPEC_PARAMS.put("onPhoneSignInSuccess", new String[]{"%b.success", "%s.errorMessage"});
		LEGACY_ROOT_SPEC_PARAMS.put("onPhoneSignInFailed", new String[]{"%b.success", "%s.errorMessage"});
		LEGACY_ROOT_SPEC_PARAMS.put("onEmailVerificationSent", new String[]{"%b.success", "%s.errorMessage"});
		LEGACY_ROOT_SPEC_PARAMS.put("onUpdateEmailComplete", new String[]{"%b.success", "%s.errorMessage"});
		LEGACY_ROOT_SPEC_PARAMS.put("onUpdatePasswordComplete", new String[]{"%b.success", "%s.errorMessage"});
		LEGACY_ROOT_SPEC_PARAMS.put("onProfileUpdated", new String[]{"%b.success", "%s.errorMessage"});
		LEGACY_ROOT_SPEC_PARAMS.put("onUserDeleted", new String[]{"%b.success", "%s.errorMessage"});
		LEGACY_ROOT_SPEC_PARAMS.put("onUploadFailed", new String[]{"%s.errorMessage"});
		LEGACY_ROOT_SPEC_PARAMS.put("onDownloadFailed", new String[]{"%s.errorMessage"});
		LEGACY_ROOT_SPEC_PARAMS.put("onDeleteFailed", new String[]{"%s.errorMessage"});
		LEGACY_ROOT_SPEC_PARAMS.put("onSignInAnonymouslyComplete", new String[]{"%b.success", "%s.errorMessage", "%s.uid"});
		LEGACY_ROOT_SPEC_PARAMS.put("onCreateUserFailed", new String[]{"%s.errorMessage"});
		LEGACY_ROOT_SPEC_PARAMS.put("onSignInFailed", new String[]{"%s.errorMessage"});
		LEGACY_ROOT_SPEC_PARAMS.put("onResetPasswordFailed", new String[]{"%s.errorMessage"});
		LEGACY_ROOT_SPEC_PARAMS.put("onAuthStateChanged", new String[]{"%b.isLoggedIn", "%s.uid", "%s.email"});
		LEGACY_ROOT_SPEC_PARAMS.put("onIdTokenChanged", new String[]{"%b.isLoggedIn", "%s.uid", "%s.email"});
		LEGACY_ROOT_SPEC_PARAMS.put("onDateChange", new String[]{"%d.year", "%d.month", "%d.day"});
		LEGACY_ROOT_SPEC_PARAMS.put("onChildChanged", new String[]{"%s.childKey", "%m.varMap.childValue"});
		LEGACY_ROOT_SPEC_PARAMS.put("onLocationChanged", new String[]{"%d.lat", "%d.lng", "%d.acc"});
		LEGACY_ROOT_SPEC_PARAMS.put("onUploadProgress", new String[]{"%d.progressValue"});
		LEGACY_ROOT_SPEC_PARAMS.put("onConnectionStopped", new String[]{"%s.tag"});
		LEGACY_ROOT_SPEC_PARAMS.put("onConnectionError", new String[]{"%s.tag", "%s.connectionState", "%s.errorMessage"});
		LEGACY_ROOT_SPEC_PARAMS.put("onConnected", new String[]{"%s.tag", "%m.varMap.deviceData"});
		LEGACY_ROOT_SPEC_PARAMS.put("onCheckedChange", new String[]{"%b.isChecked"});
		LEGACY_ROOT_SPEC_PARAMS.put("onResetPasswordEmailSent", new String[]{"%b.success"});
		LEGACY_ROOT_SPEC_PARAMS.put("onItemSelected", new String[]{"%d.position"});
		LEGACY_ROOT_SPEC_PARAMS.put("onPageFinished", new String[]{"%s.url"});
		LEGACY_ROOT_SPEC_PARAMS.put("onChildRemoved", new String[]{"%s.childKey", "%m.varMap.childValue"});
		LEGACY_ROOT_SPEC_PARAMS.put("onErrorResponse", new String[]{"%s.tag", "%s.message"});
		LEGACY_ROOT_SPEC_PARAMS.put("onUploadSuccess", new String[]{"%s.downloadUrl"});
		LEGACY_ROOT_SPEC_PARAMS.put("onBindCustomView", new String[]{"%m.listMap.data", "%d.position"});
		LEGACY_ROOT_SPEC_PARAMS.put("onFailure", new String[]{"%s.message"});
		LEGACY_ROOT_SPEC_PARAMS.put("onDataSent", new String[]{"%s.tag", "%s.data"});
		LEGACY_ROOT_SPEC_PARAMS.put("onChildAdded", new String[]{"%s.childKey", "%m.varMap.childValue"});
		LEGACY_ROOT_SPEC_PARAMS.put("onTextChanged", new String[]{"%s.charSeq"});
		LEGACY_ROOT_SPEC_PARAMS.put("onCancelled", new String[]{"%d.errorCode", "%s.errorMessage"});
		LEGACY_ROOT_SPEC_PARAMS.put("onSpeechResult", new String[]{"%s.result"});
		LEGACY_ROOT_SPEC_PARAMS.put("onItemClicked", new String[]{"%d.position"});
		LEGACY_ROOT_SPEC_PARAMS.put("onSensorChanged", new String[]{"%d.x", "%d.y", "%d.z"});
		LEGACY_ROOT_SPEC_PARAMS.put("onPictureTaken", new String[]{"%s.filePath"});
		LEGACY_ROOT_SPEC_PARAMS.put("onDownloadProgress", new String[]{"%d.progressValue"});
		LEGACY_ROOT_SPEC_PARAMS.put("onDownloadSuccess", new String[]{"%d.totalByteCount"});
		LEGACY_ROOT_SPEC_PARAMS.put("onCreateUserComplete", new String[]{"%b.success", "%s.errorMessage"});
		LEGACY_ROOT_SPEC_PARAMS.put("onPageStarted", new String[]{"%s.url"});
		LEGACY_ROOT_SPEC_PARAMS.put("onMarkerClicked", new String[]{"%s.id"});
		LEGACY_ROOT_SPEC_PARAMS.put("onAdFailedToLoad", new String[]{"%d.errorCode"});
		LEGACY_ROOT_SPEC_PARAMS.put("onItemLongClicked", new String[]{"%d.position"});
		// TabLayout / Material / extended event params (%d / %s / %b style)
		LEGACY_ROOT_SPEC_PARAMS.put("onTabSelected", new String[]{"%d.position"});
		LEGACY_ROOT_SPEC_PARAMS.put("onTabUnselected", new String[]{"%d.position"});
		LEGACY_ROOT_SPEC_PARAMS.put("onTabReselected", new String[]{"%d.position"});
		LEGACY_ROOT_SPEC_PARAMS.put("onNavigationItemSelected", new String[]{"%d.itemId"});
		LEGACY_ROOT_SPEC_PARAMS.put("onRefresh", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onPageSelected", new String[]{"%d.position"});
		LEGACY_ROOT_SPEC_PARAMS.put("onPageScrolled", new String[]{"%d.position", "%d.positionOffset", "%d.positionOffsetPixels"});
		LEGACY_ROOT_SPEC_PARAMS.put("onPageScrollStateChanged", new String[]{"%d.state"});
		LEGACY_ROOT_SPEC_PARAMS.put("onQueryTextSubmit", new String[]{"%s.query"});
		LEGACY_ROOT_SPEC_PARAMS.put("onQueryTextChange", new String[]{"%s.newText"});
		LEGACY_ROOT_SPEC_PARAMS.put("onTimeChanged", new String[]{"%d.hourOfDay", "%d.minute"});
		LEGACY_ROOT_SPEC_PARAMS.put("onRatingChanged", new String[]{"%d.rating", "%b.fromUser"});
		LEGACY_ROOT_SPEC_PARAMS.put("onValueChange", new String[]{"%d.oldVal", "%d.newVal"});
		LEGACY_ROOT_SPEC_PARAMS.put("onScrollChange", new String[]{"%d.scrollX", "%d.scrollY", "%d.oldScrollX", "%d.oldScrollY"});
		LEGACY_ROOT_SPEC_PARAMS.put("onLongClick", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onTouch", new String[]{"%d.action"});
		LEGACY_ROOT_SPEC_PARAMS.put("onFocusChange", new String[]{"%b.hasFocus"});
		LEGACY_ROOT_SPEC_PARAMS.put("onEditorAction", new String[]{"%d.actionId"});
		LEGACY_ROOT_SPEC_PARAMS.put("onScrolled", new String[]{"%d.dx", "%d.dy"});
		LEGACY_ROOT_SPEC_PARAMS.put("onScrollStateChanged", new String[]{"%d.scrollState"});
		LEGACY_ROOT_SPEC_PARAMS.put("shouldOverrideUrlLoading", new String[]{"%s.url"});
		LEGACY_ROOT_SPEC_PARAMS.put("onNothingSelected", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("beforeTextChanged", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("afterTextChanged", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onDrawerOpened", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onDrawerClosed", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onDrawerSlide", new String[]{"%d.slideOffset"});
		LEGACY_ROOT_SPEC_PARAMS.put("onOffsetChanged", new String[]{"%d.verticalOffset"});
		LEGACY_ROOT_SPEC_PARAMS.put("onChronometerTick", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onPatternDetected", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onOTPComplete", new String[]{"%s.otp"});
		LEGACY_ROOT_SPEC_PARAMS.put("onReady", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onStateChange", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onGroupClick", new String[]{"%d.groupPosition"});
		LEGACY_ROOT_SPEC_PARAMS.put("onChildClick", new String[]{"%d.groupPosition", "%d.childPosition"});
		LEGACY_ROOT_SPEC_PARAMS.put("onGroupExpand", new String[]{"%d.groupPosition"});
		LEGACY_ROOT_SPEC_PARAMS.put("onGroupCollapse", new String[]{"%d.groupPosition"});

		LEGACY_ROOT_SPEC_PARAMS.put("onAnimationStart", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onAnimationEnd", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onAnimationCancel", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onAnimationRepeat", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onCheckedChanged", new String[]{"%b.isChecked"});
		LEGACY_ROOT_SPEC_PARAMS.put("onCompletion", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onPrepared", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onPatternStart", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onPatternCleared", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onIsPlayingChanged", new String[]{"%b.isPlaying"});
		LEGACY_ROOT_SPEC_PARAMS.put("onPlayerStateChanged", new String[]{"%d.playbackState"});
		LEGACY_ROOT_SPEC_PARAMS.put("onStartTrackingTouch", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onStopTrackingTouch", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onClick", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onMapReady", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onFilesPicked", new String[]{"%m.listStr.filePath"});

		// Component event root params (must match names used in generated Java / hb variable extraction)
		LEGACY_ROOT_SPEC_PARAMS.put("onVerificationCompleted", new String[]{"%s.smsCode"});
		LEGACY_ROOT_SPEC_PARAMS.put("onVerificationFailed", new String[]{"%s.errorMessage"});
		LEGACY_ROOT_SPEC_PARAMS.put("onCodeSent", new String[]{"%s.verificationId"});
		LEGACY_ROOT_SPEC_PARAMS.put("onCodeAutoRetrievalTimeout", new String[]{"%s.verificationId"});
		LEGACY_ROOT_SPEC_PARAMS.put("onMessageReceived", new String[]{"%s.from", "%m.map.data"});
		LEGACY_ROOT_SPEC_PARAMS.put("onNewToken", new String[]{"%s.token"});
		LEGACY_ROOT_SPEC_PARAMS.put("onMessageSent", new String[]{"%s.msgId"});
		LEGACY_ROOT_SPEC_PARAMS.put("onSendError", new String[]{"%s.msgId", "%s.errorMessage"});
		LEGACY_ROOT_SPEC_PARAMS.put("onNotificationClicked", new String[]{"%s.action"});
		LEGACY_ROOT_SPEC_PARAMS.put("onNotificationDismissed", new String[]{"%s.action"});
		LEGACY_ROOT_SPEC_PARAMS.put("onRewarded", new String[]{"%d.rewardAmount", "%s.rewardType"});
		LEGACY_ROOT_SPEC_PARAMS.put("onUserEarnedReward", new String[]{"%d.rewardAmount", "%s.rewardType"});
		LEGACY_ROOT_SPEC_PARAMS.put("onRewardedVideoAdLoaded", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onRewardedVideoAdFailedToLoad", new String[]{"%d.errorCode", "%s.errorMessage"});
		LEGACY_ROOT_SPEC_PARAMS.put("onRewardedVideoAdOpened", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onRewardedVideoAdClosed", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onRewardedVideoAdStarted", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onRewardedVideoAdCompleted", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onPreExecute", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onPostExecute", new String[]{"%s.result"});
		LEGACY_ROOT_SPEC_PARAMS.put("onProgressUpdate", new String[]{"%d.progress"});
		LEGACY_ROOT_SPEC_PARAMS.put("onBackground", new String[]{"%s.param"});
		LEGACY_ROOT_SPEC_PARAMS.put("onDialogPositive", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onDialogNegative", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onDialogDismiss", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onDialogCancel", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onDateSet", new String[]{"%d.year", "%d.month", "%d.day"});
		LEGACY_ROOT_SPEC_PARAMS.put("onTimeSet", new String[]{"%d.hour", "%d.minute"});
		LEGACY_ROOT_SPEC_PARAMS.put("onSpeechInit", new String[]{"%d.status"});
		LEGACY_ROOT_SPEC_PARAMS.put("onSpeechDone", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onSoundLoaded", new String[]{"%d.sampleId", "%d.status"});
		// these three callbacks DO declare a value but the logic editor offered no parameter for it
		LEGACY_ROOT_SPEC_PARAMS.put("onBufferingUpdate", new String[]{"%d.percent"});
		LEGACY_ROOT_SPEC_PARAMS.put("onMediaError", new String[]{"%d.what", "%d.extra"});
		LEGACY_ROOT_SPEC_PARAMS.put("onSpeechDone", new String[]{"%s.utteranceId"});
		LEGACY_ROOT_SPEC_PARAMS.put("onTimerTick", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onGoogleSignInSuccess", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onGoogleSignInFailed", new String[]{"%s.errorMessage"});
	}

	private static void putBlockParamsPart1() {
		LEGACY_BLOCK_PARAMS.put("webViewLoadUrl", new String[]{"%m.webview", "%s.url"});
		LEGACY_BLOCK_PARAMS.put("mapIsEmpty", new String[]{"%m.varMap"});
		LEGACY_BLOCK_PARAMS.put("firebasestorageDownloadFile", new String[]{"%m.firebasestorage", "%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("fileutillistdir", new String[]{"%s", "%m.listStr"});
		LEGACY_BLOCK_PARAMS.put("bluetoothConnectStartConnectionToUuid", new String[]{"%m.bluetoothconnect", "%s", "%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("calendarViewSetDate", new String[]{"%m.calendarview", "%d"});
		LEGACY_BLOCK_PARAMS.put("fileRemoveData", new String[]{"%m.file", "%s"});
		LEGACY_BLOCK_PARAMS.put("listSetData", new String[]{"%m.listview", "%m.listStr"});
		LEGACY_BLOCK_PARAMS.put("mapViewSetMarkerVisible", new String[]{"%m.mapview", "%s", "%b"});
		LEGACY_BLOCK_PARAMS.put("stringContains", new String[]{"%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("copyToClipboard", new String[]{"%s"});
		LEGACY_BLOCK_PARAMS.put("firebaseauthSignOutUser", new String[]{});
		LEGACY_BLOCK_PARAMS.put("firebaseStartListen", new String[]{"%m.firebase"});
		LEGACY_BLOCK_PARAMS.put("getExternalStorageDir", new String[]{});
		LEGACY_BLOCK_PARAMS.put("setVarBoolean", new String[]{"%m.varBool", "%b"});
		LEGACY_BLOCK_PARAMS.put("toNumber", new String[]{"%s"});
		LEGACY_BLOCK_PARAMS.put("objectanimatorSetDuration", new String[]{"%m.objectanimator", "%d"});
		LEGACY_BLOCK_PARAMS.put("soundpoolLoad", new String[]{"%m.soundpool", "%m.sound"});
		LEGACY_BLOCK_PARAMS.put("setBitmapFileBrightness", new String[]{"%s", "%s", "%d"});
		LEGACY_BLOCK_PARAMS.put("setColorFilter", new String[]{"%m.imageview", "%m.color"});
		LEGACY_BLOCK_PARAMS.put("listSmoothScrollTo", new String[]{"%m.listview", "%d"});
		LEGACY_BLOCK_PARAMS.put("toString", new String[]{"%d"});
		LEGACY_BLOCK_PARAMS.put("mediaplayerPause", new String[]{"%m.mediaplayer"});
		LEGACY_BLOCK_PARAMS.put("mediaplayerReset", new String[]{"%m.mediaplayer"});
		LEGACY_BLOCK_PARAMS.put("mediaplayerStart", new String[]{"%m.mediaplayer"});
		LEGACY_BLOCK_PARAMS.put("mediaplayerSeek", new String[]{"%m.mediaplayer", "%d"});
		LEGACY_BLOCK_PARAMS.put("isDrawerOpen", new String[]{});
		LEGACY_BLOCK_PARAMS.put("objectanimatorSetRepeatMode", new String[]{"%m.objectanimator", "%m.aniRepeatMode"});
		LEGACY_BLOCK_PARAMS.put("intentSetData", new String[]{"%m.intent", "%s.intentData"});
		LEGACY_BLOCK_PARAMS.put("setTrackResource", new String[]{"%m.switch", "%m.resource"});
		LEGACY_BLOCK_PARAMS.put("speechToTextShutdown", new String[]{"%m.speechtotext"});
		LEGACY_BLOCK_PARAMS.put("stringJoin", new String[]{"%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("objectanimatorStart", new String[]{"%m.objectanimator"});
		LEGACY_BLOCK_PARAMS.put("stringIndex", new String[]{"%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("startActivity", new String[]{"%m.intent"});
		LEGACY_BLOCK_PARAMS.put("setBgColor", new String[]{"%m.view", "%m.color"});
		LEGACY_BLOCK_PARAMS.put("dialogCancelButton", new String[]{"%m.dialog", "%s"});
		LEGACY_BLOCK_PARAMS.put("fileutilisdir", new String[]{"%s"});
		LEGACY_BLOCK_PARAMS.put("mediaplayerIsLooping", new String[]{"%m.mediaplayer"});
		LEGACY_BLOCK_PARAMS.put("fileutilwrite", new String[]{"%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("dialogDismiss", new String[]{"%m.dialog"});
		LEGACY_BLOCK_PARAMS.put("spnSetSelection", new String[]{"%m.spinner", "%d"});
		LEGACY_BLOCK_PARAMS.put("seekBarGetMax", new String[]{"%m.seekbar"});
		LEGACY_BLOCK_PARAMS.put("bluetoothConnectIsBluetoothEnabled", new String[]{"%m.bluetoothconnect"});
		LEGACY_BLOCK_PARAMS.put("fileutilmakedir", new String[]{"%s"});
		LEGACY_BLOCK_PARAMS.put("dialogShow", new String[]{"%m.dialog"});
		LEGACY_BLOCK_PARAMS.put("getAtListInt", new String[]{"%d", "%m.listInt"});
		LEGACY_BLOCK_PARAMS.put("getAtListMap", new String[]{"%d", "%s", "%m.listMap"});
		LEGACY_BLOCK_PARAMS.put("getAtListStr", new String[]{"%d", "%m.listStr"});
		LEGACY_BLOCK_PARAMS.put("decreaseInt", new String[]{"%m.varInt"});
	}

	private static void putBlockParamsPart2() {
		LEGACY_BLOCK_PARAMS.put("calendarSetTime", new String[]{"%m.calendar", "%d"});
		LEGACY_BLOCK_PARAMS.put("viewOnClick", new String[]{"%m.view"});
		LEGACY_BLOCK_PARAMS.put("mapViewZoomIn", new String[]{"%m.mapview"});
		LEGACY_BLOCK_PARAMS.put("mapViewZoomTo", new String[]{"%m.mapview", "%d"});
		LEGACY_BLOCK_PARAMS.put("firebaseDelete", new String[]{"%m.firebase", "%s"});
		LEGACY_BLOCK_PARAMS.put("dialogSetTitle", new String[]{"%m.dialog", "%s"});
		LEGACY_BLOCK_PARAMS.put("clearList", new String[]{"%m.listMap"});
		LEGACY_BLOCK_PARAMS.put("objectanimatorSetValue", new String[]{"%m.objectanimator", "%d"});
		LEGACY_BLOCK_PARAMS.put("getLocationX", new String[]{"%m.view"});
		LEGACY_BLOCK_PARAMS.put("getLocationY", new String[]{"%m.view"});
		LEGACY_BLOCK_PARAMS.put("bluetoothConnectSendData", new String[]{"%m.bluetoothconnect", "%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("ifElse", new String[]{"%b"});
		LEGACY_BLOCK_PARAMS.put("gyroscopeStopListen", new String[]{"%m.gyroscope"});
		LEGACY_BLOCK_PARAMS.put("firebaseauthGetUid", new String[]{});
		LEGACY_BLOCK_PARAMS.put("bluetoothConnectReadyConnectionToUuid", new String[]{"%m.bluetoothconnect", "%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("toStringFormat", new String[]{"%d", "%s"});
		LEGACY_BLOCK_PARAMS.put("objectanimatorSetRepeatCount", new String[]{"%m.objectanimator", "%d"});
		LEGACY_BLOCK_PARAMS.put("firebaseauthGetCurrentUser", new String[]{});
		LEGACY_BLOCK_PARAMS.put("setListMap", new String[]{"%s", "%s", "%d", "%m.listMap"});
		LEGACY_BLOCK_PARAMS.put("toLowerCase", new String[]{"%s"});
		LEGACY_BLOCK_PARAMS.put("calnedarViewSetMaxDate", new String[]{"%m.calendarview", "%d"});
		LEGACY_BLOCK_PARAMS.put("webViewGoForward", new String[]{"%m.webview"});
		LEGACY_BLOCK_PARAMS.put("webViewCanGoBack", new String[]{"%m.webview"});
		LEGACY_BLOCK_PARAMS.put("seekBarSetMax", new String[]{"%m.seekbar", "%d"});
		LEGACY_BLOCK_PARAMS.put("mapGet", new String[]{"%m.varMap", "%s"});
		LEGACY_BLOCK_PARAMS.put("mapPut", new String[]{"%m.varMap", "%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("mathPi", new String[]{});
		LEGACY_BLOCK_PARAMS.put("resizeBitmapFileRetainRatio", new String[]{"%s", "%s", "%d"});
		LEGACY_BLOCK_PARAMS.put("mediaplayerGetDuration", new String[]{"%m.mediaplayer"});
		LEGACY_BLOCK_PARAMS.put("mathGetDisplayWidth", new String[]{});
		LEGACY_BLOCK_PARAMS.put("objectanimatorCancel", new String[]{"%m.objectanimator"});
		LEGACY_BLOCK_PARAMS.put("mediaplayerSetLooping", new String[]{"%m.mediaplayer", "%b"});
		LEGACY_BLOCK_PARAMS.put("insertMapToList", new String[]{"%m.varMap", "%d", "%m.listMap"});
		LEGACY_BLOCK_PARAMS.put("soundpoolCreate", new String[]{"%m.soundpool", "%d"});
		LEGACY_BLOCK_PARAMS.put("random", new String[]{"%d", "%d"});
		LEGACY_BLOCK_PARAMS.put("repeat", new String[]{"%d"});
		LEGACY_BLOCK_PARAMS.put("listGetCheckedPosition", new String[]{"%m.listview"});
		LEGACY_BLOCK_PARAMS.put("getJpegRotate", new String[]{"%s"});
		LEGACY_BLOCK_PARAMS.put("objectanimatorSetProperty", new String[]{"%m.objectanimator", "%m.animatorproperty"});
		LEGACY_BLOCK_PARAMS.put("resizeBitmapFileWithRoundedBorder", new String[]{"%s", "%s", "%d"});
		LEGACY_BLOCK_PARAMS.put("dialogSetMessage", new String[]{"%m.dialog", "%s"});
		LEGACY_BLOCK_PARAMS.put("finishActivity", new String[]{});
		LEGACY_BLOCK_PARAMS.put("setVisible", new String[]{"%m.view", "%m.visible"});
		LEGACY_BLOCK_PARAMS.put("timerCancel", new String[]{"%m.timer"});
		LEGACY_BLOCK_PARAMS.put("textToSpeechShutdown", new String[]{"%m.texttospeech"});
		LEGACY_BLOCK_PARAMS.put("strToListMap", new String[]{"%s", "%m.listMap"});
		LEGACY_BLOCK_PARAMS.put("camerastarttakepicture", new String[]{"%m.camera"});
		LEGACY_BLOCK_PARAMS.put("forever", new String[]{});
		LEGACY_BLOCK_PARAMS.put("stringReplaceAll", new String[]{"%s", "%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("intentSetFlags", new String[]{"%m.intent", "%m.intentFlags"});
	}

	private static void putBlockParamsPart3() {
		LEGACY_BLOCK_PARAMS.put("objectanimatorSetInterpolator", new String[]{"%m.objectanimator", "%m.aniInterpolator"});
		LEGACY_BLOCK_PARAMS.put("webViewGetUrl", new String[]{"%m.webview"});
		LEGACY_BLOCK_PARAMS.put("webViewGoBack", new String[]{"%m.webview"});
		LEGACY_BLOCK_PARAMS.put("speechToTextStartListening", new String[]{"%m.speechtotext"});
		LEGACY_BLOCK_PARAMS.put("fileutilcopy", new String[]{"%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("fileutilmove", new String[]{"%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("fileutilread", new String[]{"%s"});
		LEGACY_BLOCK_PARAMS.put("setChecked", new String[]{"%m.checkbox", "%b"});
		LEGACY_BLOCK_PARAMS.put("spnRefresh", new String[]{"%m.spinner"});
		LEGACY_BLOCK_PARAMS.put("webViewClearHistory", new String[]{"%m.webview"});
		LEGACY_BLOCK_PARAMS.put("bluetoothConnectGetRandomUuid", new String[]{"%m.bluetoothconnect"});
		LEGACY_BLOCK_PARAMS.put("setClickable", new String[]{"%m.view", "%b"});
		LEGACY_BLOCK_PARAMS.put("firebaseGetChildren", new String[]{"%m.firebase", "%m.listMap"});
		LEGACY_BLOCK_PARAMS.put("fileSetData", new String[]{"%m.file", "%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("toUpperCase", new String[]{"%s"});
		LEGACY_BLOCK_PARAMS.put("mapViewAddMarker", new String[]{"%m.mapview", "%s", "%d", "%d"});
		LEGACY_BLOCK_PARAMS.put("webViewSetCacheMode", new String[]{"%m.webview", "%m.cacheMode"});
		LEGACY_BLOCK_PARAMS.put("calendarDiff", new String[]{"%m.calendar", "%m.calendar"});
		LEGACY_BLOCK_PARAMS.put("insertListInt", new String[]{"%d", "%d", "%m.listInt"});
		LEGACY_BLOCK_PARAMS.put("insertListMap", new String[]{"%s", "%s", "%d", "%m.listMap"});
		LEGACY_BLOCK_PARAMS.put("insertListStr", new String[]{"%s", "%d", "%m.listStr"});
		LEGACY_BLOCK_PARAMS.put("stringEquals", new String[]{"%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("intentPutExtra", new String[]{"%m.intent", "%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("closeDrawer", new String[]{});
		LEGACY_BLOCK_PARAMS.put("mediaplayerRelease", new String[]{"%m.mediaplayer"});
		LEGACY_BLOCK_PARAMS.put("toStringWithDecimal", new String[]{"%d"});
		LEGACY_BLOCK_PARAMS.put("stringSub", new String[]{"%s", "%d", "%d"});
		LEGACY_BLOCK_PARAMS.put("firebaseauthIsLoggedIn", new String[]{});
		LEGACY_BLOCK_PARAMS.put("fileutilisexist", new String[]{"%s"});
		LEGACY_BLOCK_PARAMS.put("stringLength", new String[]{"%s"});
		LEGACY_BLOCK_PARAMS.put("containListInt", new String[]{"%m.listInt", "%d"});
		LEGACY_BLOCK_PARAMS.put("containListMap", new String[]{"%m.listMap", "%d", "%s"});
		LEGACY_BLOCK_PARAMS.put("containListStr", new String[]{"%m.listStr", "%s"});
		LEGACY_BLOCK_PARAMS.put("webViewZoomIn", new String[]{"%m.webview"});
		LEGACY_BLOCK_PARAMS.put("openDrawer", new String[]{});
		LEGACY_BLOCK_PARAMS.put("getText", new String[]{"%m.textview"});
		LEGACY_BLOCK_PARAMS.put("vibratorAction", new String[]{"%m.vibrator", "%d"});
		LEGACY_BLOCK_PARAMS.put("firebaseauthResetPassword", new String[]{"%m.firebaseauth", "%s"});
		LEGACY_BLOCK_PARAMS.put("dialogOkButton", new String[]{"%m.dialog", "%s"});
		LEGACY_BLOCK_PARAMS.put("bluetoothConnectIsBluetoothActivated", new String[]{"%m.bluetoothconnect"});
		LEGACY_BLOCK_PARAMS.put("firebaseauthCreateUser", new String[]{"%m.firebaseauth", "%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("firebaseGetPushKey", new String[]{"%m.firebase"});
		LEGACY_BLOCK_PARAMS.put("%", new String[]{"%d", "%d"});
		LEGACY_BLOCK_PARAMS.put("*", new String[]{"%d", "%d"});
		LEGACY_BLOCK_PARAMS.put("+", new String[]{"%d", "%d"});
		LEGACY_BLOCK_PARAMS.put("-", new String[]{"%d", "%d"});
		LEGACY_BLOCK_PARAMS.put("/", new String[]{"%d", "%d"});
		LEGACY_BLOCK_PARAMS.put("<", new String[]{"%d", "%d"});
		LEGACY_BLOCK_PARAMS.put("=", new String[]{"%d", "%d"});
		LEGACY_BLOCK_PARAMS.put(">", new String[]{"%d", "%d"});
	}

	private static void putBlockParamsPart4() {
		LEGACY_BLOCK_PARAMS.put("&&", new String[]{"%b", "%b"});
		LEGACY_BLOCK_PARAMS.put("if", new String[]{"%b"});
		LEGACY_BLOCK_PARAMS.put("||", new String[]{"%b", "%b"});
		LEGACY_BLOCK_PARAMS.put("not", new String[]{"%b"});
		LEGACY_BLOCK_PARAMS.put("else", new String[]{});
		LEGACY_BLOCK_PARAMS.put("trim", new String[]{"%s"});
		LEGACY_BLOCK_PARAMS.put("true", new String[]{});
		LEGACY_BLOCK_PARAMS.put("calendarFormat", new String[]{"%m.calendar", "%s"});
		LEGACY_BLOCK_PARAMS.put("resizeBitmapFileToCircle", new String[]{"%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("bluetoothConnectActivateBluetooth", new String[]{"%m.bluetoothconnect"});
		LEGACY_BLOCK_PARAMS.put("calendarGetNow", new String[]{"%m.calendar"});
		LEGACY_BLOCK_PARAMS.put("setBitmapFileContrast", new String[]{"%s", "%s", "%d"});
		LEGACY_BLOCK_PARAMS.put("firebasePush", new String[]{"%m.firebase", "%m.varMap"});
		LEGACY_BLOCK_PARAMS.put("break", new String[]{});
		LEGACY_BLOCK_PARAMS.put("false", new String[]{});
		LEGACY_BLOCK_PARAMS.put("mathE", new String[]{});
		LEGACY_BLOCK_PARAMS.put("speechToTextStopListening", new String[]{"%m.speechtotext"});
		LEGACY_BLOCK_PARAMS.put("listSetCustomViewData", new String[]{"%m.listview", "%m.listMap"});
		LEGACY_BLOCK_PARAMS.put("mapClear", new String[]{"%m.varMap"});
		LEGACY_BLOCK_PARAMS.put("cropBitmapFileFromCenter", new String[]{"%s", "%s", "%d", "%d"});
		LEGACY_BLOCK_PARAMS.put("mapToStr", new String[]{"%m.varMap"});
		LEGACY_BLOCK_PARAMS.put("setEnable", new String[]{"%m.view", "%b"});
		LEGACY_BLOCK_PARAMS.put("calendarViewGetDate", new String[]{"%m.calendarview"});
		LEGACY_BLOCK_PARAMS.put("adViewLoadAd", new String[]{"%m.adview"});
		LEGACY_BLOCK_PARAMS.put("bluetoothConnectReadyConnection", new String[]{"%m.bluetoothconnect", "%s"});
		LEGACY_BLOCK_PARAMS.put("mapViewMoveCamera", new String[]{"%m.mapview", "%d", "%d"});
		LEGACY_BLOCK_PARAMS.put("textToSpeechSetSpeechRate", new String[]{"%m.texttospeech", "%d"});
		LEGACY_BLOCK_PARAMS.put("mathAcos", new String[]{"%d"});
		LEGACY_BLOCK_PARAMS.put("mathAsin", new String[]{"%d"});
		LEGACY_BLOCK_PARAMS.put("mathAtan", new String[]{"%d"});
		LEGACY_BLOCK_PARAMS.put("mathCeil", new String[]{"%d"});
		LEGACY_BLOCK_PARAMS.put("mathSqrt", new String[]{"%d"});
		LEGACY_BLOCK_PARAMS.put("textToSpeechIsSpeaking", new String[]{"%m.texttospeech"});
		LEGACY_BLOCK_PARAMS.put("interstitialadShow", new String[]{"%m.interstitialad"});
		LEGACY_BLOCK_PARAMS.put("soundpoolStreamPlay", new String[]{"%m.soundpool", "%d", "%d"});
		LEGACY_BLOCK_PARAMS.put("soundpoolStreamStop", new String[]{"%m.soundpool", "%d"});
		LEGACY_BLOCK_PARAMS.put("spnSetData", new String[]{"%m.spinner", "%m.listStr"});
		LEGACY_BLOCK_PARAMS.put("getEnable", new String[]{"%m.view"});
		LEGACY_BLOCK_PARAMS.put("getTranslationX", new String[]{"%m.view"});
		LEGACY_BLOCK_PARAMS.put("getTranslationY", new String[]{"%m.view"});
		LEGACY_BLOCK_PARAMS.put("calendarAdd", new String[]{"%m.calendar", "%m.calendarField", "%d"});
		LEGACY_BLOCK_PARAMS.put("calendarSet", new String[]{"%m.calendar", "%m.calendarField", "%d"});
		LEGACY_BLOCK_PARAMS.put("mapGetAllKeys", new String[]{"%m.varMap", "%m.listStr"});
		LEGACY_BLOCK_PARAMS.put("mapContainKey", new String[]{"%m.varMap", "%s"});
		LEGACY_BLOCK_PARAMS.put("objectanimatorSetFromTo", new String[]{"%m.objectanimator", "%d", "%d"});
		LEGACY_BLOCK_PARAMS.put("fileutilGetLastSegmentPath", new String[]{"%s"});
		LEGACY_BLOCK_PARAMS.put("setTextColor", new String[]{"%m.textview", "%m.color"});
		LEGACY_BLOCK_PARAMS.put("resizeBitmapFileToSquare", new String[]{"%s", "%s", "%d"});
		LEGACY_BLOCK_PARAMS.put("filepickerstartpickfiles", new String[]{"%m.filepicker"});
		LEGACY_BLOCK_PARAMS.put("mathToDegree", new String[]{"%d"});
	}

	private static void putBlockParamsPart5() {
		LEGACY_BLOCK_PARAMS.put("progressBarSetIndeterminate", new String[]{"%m.progressbar", "%b"});
		LEGACY_BLOCK_PARAMS.put("webViewClearCache", new String[]{"%m.webview"});
		LEGACY_BLOCK_PARAMS.put("setRotate", new String[]{"%m.view", "%d"});
		LEGACY_BLOCK_PARAMS.put("scaleBitmapFile", new String[]{"%s", "%s", "%d", "%d"});
		LEGACY_BLOCK_PARAMS.put("setScaleX", new String[]{"%m.view", "%d"});
		LEGACY_BLOCK_PARAMS.put("setScaleY", new String[]{"%m.view", "%d"});
		LEGACY_BLOCK_PARAMS.put("listGetCheckedCount", new String[]{"%m.listview"});
		LEGACY_BLOCK_PARAMS.put("getMapInList", new String[]{"%d", "%m.listMap", "%m.varMap"});
		LEGACY_BLOCK_PARAMS.put("dialogNeutralButton", new String[]{"%m.dialog", "%s"});
		LEGACY_BLOCK_PARAMS.put("setVarInt", new String[]{"%m.varInt", "%d"});
		LEGACY_BLOCK_PARAMS.put("bluetoothConnectStartConnection", new String[]{"%m.bluetoothconnect", "%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("intentSetAction", new String[]{"%m.intent", "%m.intentAction"});
		LEGACY_BLOCK_PARAMS.put("mathFloor", new String[]{"%d"});
		LEGACY_BLOCK_PARAMS.put("mapViewSetMarkerIcon", new String[]{"%m.mapview", "%s", "%m.resource"});
		LEGACY_BLOCK_PARAMS.put("mapViewSetMarkerInfo", new String[]{"%m.mapview", "%s", "%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("mathLog10", new String[]{"%d"});
		LEGACY_BLOCK_PARAMS.put("mathRound", new String[]{"%d"});
		LEGACY_BLOCK_PARAMS.put("textToSpeechSetPitch", new String[]{"%m.texttospeech", "%d"});
		LEGACY_BLOCK_PARAMS.put("mapCreateNew", new String[]{"%m.varMap"});
		LEGACY_BLOCK_PARAMS.put("increaseInt", new String[]{"%m.varInt"});
		LEGACY_BLOCK_PARAMS.put("indexListInt", new String[]{"%d", "%m.listInt"});
		LEGACY_BLOCK_PARAMS.put("indexListStr", new String[]{"%s", "%m.listStr"});
		LEGACY_BLOCK_PARAMS.put("getRotate", new String[]{"%m.view"});
		LEGACY_BLOCK_PARAMS.put("getScaleX", new String[]{"%m.view"});
		LEGACY_BLOCK_PARAMS.put("getScaleY", new String[]{"%m.view"});
		LEGACY_BLOCK_PARAMS.put("addMapToList", new String[]{"%m.varMap", "%m.listMap"});
		LEGACY_BLOCK_PARAMS.put("mapSize", new String[]{"%m.varMap"});
		LEGACY_BLOCK_PARAMS.put("mathAbs", new String[]{"%d"});
		LEGACY_BLOCK_PARAMS.put("mathCos", new String[]{"%d"});
		LEGACY_BLOCK_PARAMS.put("mathExp", new String[]{"%d"});
		LEGACY_BLOCK_PARAMS.put("mathLog", new String[]{"%d"});
		LEGACY_BLOCK_PARAMS.put("mathMax", new String[]{"%d", "%d"});
		LEGACY_BLOCK_PARAMS.put("mathMin", new String[]{"%d", "%d"});
		LEGACY_BLOCK_PARAMS.put("mathPow", new String[]{"%d", "%d"});
		LEGACY_BLOCK_PARAMS.put("mathSin", new String[]{"%d"});
		LEGACY_BLOCK_PARAMS.put("mathTan", new String[]{"%d"});
		LEGACY_BLOCK_PARAMS.put("setVarString", new String[]{"%m.varStr", "%s"});
		LEGACY_BLOCK_PARAMS.put("objectanimatorSetTarget", new String[]{"%m.objectanimator", "%m.view"});
		LEGACY_BLOCK_PARAMS.put("calendarGetTime", new String[]{"%m.calendar"});
		LEGACY_BLOCK_PARAMS.put("mathToRadian", new String[]{"%d"});
		LEGACY_BLOCK_PARAMS.put("setBgResource", new String[]{"%m.view", "%m.resource_bg"});
		LEGACY_BLOCK_PARAMS.put("gyroscopeStartListen", new String[]{"%m.gyroscope"});
		LEGACY_BLOCK_PARAMS.put("webViewStopLoading", new String[]{"%m.webview"});
		LEGACY_BLOCK_PARAMS.put("setBitmapFileColorFilter", new String[]{"%s", "%s", "%m.color"});
		LEGACY_BLOCK_PARAMS.put("mapViewSetMarkerColor", new String[]{"%m.mapview", "%s", "%m.markerColor", "%d"});
		LEGACY_BLOCK_PARAMS.put("mathGetDip", new String[]{"%d"});
		LEGACY_BLOCK_PARAMS.put("fileutildelete", new String[]{"%s"});
		LEGACY_BLOCK_PARAMS.put("setHintTextColor", new String[]{"%m.edittext", "%m.color"});
		LEGACY_BLOCK_PARAMS.put("getPackageDataDir", new String[]{});
		LEGACY_BLOCK_PARAMS.put("requestnetworkSetHeaders", new String[]{"%m.requestnetwork", "%m.varMap"});
	}

	private static void putBlockParamsPart6() {
		LEGACY_BLOCK_PARAMS.put("setImageUrl", new String[]{"%m.imageview", "%s"});
		LEGACY_BLOCK_PARAMS.put("firebaseauthSignInUser", new String[]{"%m.firebaseauth", "%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("fileutilEndsWith", new String[]{"%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("mapViewZoomOut", new String[]{"%m.mapview"});
		LEGACY_BLOCK_PARAMS.put("lengthList", new String[]{"%m.listMap"});
		LEGACY_BLOCK_PARAMS.put("setThumbResource", new String[]{"%m.switch", "%m.resource"});
		LEGACY_BLOCK_PARAMS.put("stringLastIndex", new String[]{"%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("stringReplace", new String[]{"%s", "%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("firebasestorageDelete", new String[]{"%m.firebasestorage", "%s"});
		LEGACY_BLOCK_PARAMS.put("firebasestorageUploadFile", new String[]{"%m.firebasestorage", "%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("objectanimatorIsRunning", new String[]{"%m.objectanimator"});
		LEGACY_BLOCK_PARAMS.put("addSourceDirectly", new String[]{"%s.inputOnly"});
		LEGACY_BLOCK_PARAMS.put("mediaplayerCreate", new String[]{"%m.mediaplayer", "%m.sound"});
		LEGACY_BLOCK_PARAMS.put("intentSetScreen", new String[]{"%m.intent", "%m.activity"});
		LEGACY_BLOCK_PARAMS.put("fileutilisfile", new String[]{"%s"});
		LEGACY_BLOCK_PARAMS.put("listMapToStr", new String[]{"%m.listMap"});
		LEGACY_BLOCK_PARAMS.put("requestFocus", new String[]{"%m.view"});
		LEGACY_BLOCK_PARAMS.put("textToSpeechStop", new String[]{"%m.texttospeech"});
		LEGACY_BLOCK_PARAMS.put("spnGetSelection", new String[]{"%m.spinner"});
		LEGACY_BLOCK_PARAMS.put("setTranslationX", new String[]{"%m.view", "%d"});
		LEGACY_BLOCK_PARAMS.put("setTranslationY", new String[]{"%m.view", "%d"});
		LEGACY_BLOCK_PARAMS.put("setTypeface", new String[]{"%m.textview", "%m.font", "%m.typeface"});
		LEGACY_BLOCK_PARAMS.put("fileutillength", new String[]{"%s"});
		LEGACY_BLOCK_PARAMS.put("firebaseauthSignInAnonymously", new String[]{"%m.firebaseauth"});
		LEGACY_BLOCK_PARAMS.put("listSetItemChecked", new String[]{"%m.listview", "%d", "%b"});
		LEGACY_BLOCK_PARAMS.put("stringReplaceFirst", new String[]{"%s", "%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("setAlpha", new String[]{"%m.view", "%d"});
		LEGACY_BLOCK_PARAMS.put("setImage", new String[]{"%m.imageview", "%m.resource"});
		LEGACY_BLOCK_PARAMS.put("listRefresh", new String[]{"%m.listview"});
		LEGACY_BLOCK_PARAMS.put("setTitle", new String[]{"%s"});
		LEGACY_BLOCK_PARAMS.put("seekBarSetProgress", new String[]{"%m.seekbar", "%d"});
		LEGACY_BLOCK_PARAMS.put("mapRemoveKey", new String[]{"%m.varMap", "%s"});
		LEGACY_BLOCK_PARAMS.put("getPublicDir", new String[]{"%m.directoryType"});
		LEGACY_BLOCK_PARAMS.put("intentGetString", new String[]{"%s"});
		LEGACY_BLOCK_PARAMS.put("seekBarGetProgress", new String[]{"%m.seekbar"});
		LEGACY_BLOCK_PARAMS.put("listGetCheckedPositions", new String[]{"%m.listview", "%m.listInt"});
		LEGACY_BLOCK_PARAMS.put("timerAfter", new String[]{"%m.timer", "%d"});
		LEGACY_BLOCK_PARAMS.put("requestnetworkStartRequestNetwork", new String[]{"%m.requestnetwork", "%m.method", "%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("timerEvery", new String[]{"%m.timer", "%d", "%d"});
		LEGACY_BLOCK_PARAMS.put("fileutilStartsWith", new String[]{"%s", "%s"});
		LEGACY_BLOCK_PARAMS.put("webViewZoomOut", new String[]{"%m.webview"});
		LEGACY_BLOCK_PARAMS.put("textToSpeechSpeak", new String[]{"%m.texttospeech", "%s"});
		LEGACY_BLOCK_PARAMS.put("deleteList", new String[]{"%d", "%m.listMap"});
		LEGACY_BLOCK_PARAMS.put("strToMap", new String[]{"%s", "%m.varMap"});
		LEGACY_BLOCK_PARAMS.put("getChecked", new String[]{"%m.checkbox"});
		LEGACY_BLOCK_PARAMS.put("rotateBitmapFile", new String[]{"%s", "%s", "%d"});
		LEGACY_BLOCK_PARAMS.put("doToast", new String[]{"%s"});
		LEGACY_BLOCK_PARAMS.put("interstitialadCreate", new String[]{"%m.interstitialad"});
		LEGACY_BLOCK_PARAMS.put("fileGetData", new String[]{"%m.file", "%s"});
		LEGACY_BLOCK_PARAMS.put("mapViewSetMapType", new String[]{"%m.mapview", "%m.mapType"});
	}

	private static void putBlockParamsPart7() {
		LEGACY_BLOCK_PARAMS.put("locationManagerRemoveUpdates", new String[]{"%m.locationmanager"});
		LEGACY_BLOCK_PARAMS.put("mathGetDisplayHeight", new String[]{});
		LEGACY_BLOCK_PARAMS.put("webViewCanGoForward", new String[]{"%m.webview"});
		LEGACY_BLOCK_PARAMS.put("mapViewSetMarkerPosition", new String[]{"%m.mapview", "%s", "%d", "%d"});
		LEGACY_BLOCK_PARAMS.put("firebaseStopListen", new String[]{"%m.firebase"});
		LEGACY_BLOCK_PARAMS.put("requestnetworkSetParams", new String[]{"%m.requestnetwork", "%m.varMap", "%m.requestType"});
		LEGACY_BLOCK_PARAMS.put("firebaseAdd", new String[]{"%m.firebase", "%s", "%m.varMap"});
		LEGACY_BLOCK_PARAMS.put("getAlpha", new String[]{"%m.view"});
		LEGACY_BLOCK_PARAMS.put("bluetoothConnectStopConnection", new String[]{"%m.bluetoothconnect", "%s"});
		LEGACY_BLOCK_PARAMS.put("mediaplayerIsPlaying", new String[]{"%m.mediaplayer"});
		LEGACY_BLOCK_PARAMS.put("skewBitmapFile", new String[]{"%s", "%s", "%d", "%d"});
		LEGACY_BLOCK_PARAMS.put("setImageFilePath", new String[]{"%m.imageview", "%s"});
		LEGACY_BLOCK_PARAMS.put("setHint", new String[]{"%m.edittext", "%s"});
		LEGACY_BLOCK_PARAMS.put("setText", new String[]{"%m.textview", "%s"});
		LEGACY_BLOCK_PARAMS.put("calendarViewSetMinDate", new String[]{"%m.calendarview", "%d"});
		LEGACY_BLOCK_PARAMS.put("interstitialadLoadAd", new String[]{"%m.interstitialad"});
		LEGACY_BLOCK_PARAMS.put("addListInt", new String[]{"%d", "%m.listInt"});
		LEGACY_BLOCK_PARAMS.put("addListMap", new String[]{"%s", "%s", "%m.listMap"});
		LEGACY_BLOCK_PARAMS.put("addListStr", new String[]{"%s", "%m.listStr"});
		LEGACY_BLOCK_PARAMS.put("mediaplayerGetCurrent", new String[]{"%m.mediaplayer"});
		LEGACY_BLOCK_PARAMS.put("bluetoothConnectGetPairedDevices", new String[]{"%m.bluetoothconnect", "%m.listMap"});
		LEGACY_BLOCK_PARAMS.put("locationManagerRequestLocationUpdates", new String[]{"%m.locationmanager", "%m.providerType", "%d", "%d"});
	}

	// ========== Sketchware Pro extra blocks (added) ==========
	// ========== Sketchware Pro extra blocks (added) ==========

	// ========== Signatures aligned 1:1 with Sketchware Pro (restore-project support) ==========

	private static void putBuiltin(String opcode, String key, String... params) {
		BLACKLOGICS_BUILTIN_KEYS.put(opcode, key);
		BLACKLOGICS_BUILTIN_SPECS.put(opcode, key);
		java.util.ArrayList<String> list = new java.util.ArrayList<>();
		if (params != null) {
			for (String p : params) list.add(p);
		}
		BLACKLOGICS_BUILTIN_PARAMS.put(opcode, list);
	}
	
	/** Lets extra blocks register their spec (opcode -> spec template). */
	public static void registerSpec(String opcode, String spec) {
		if (opcode != null && spec != null) {
			BLACKLOGICS_BUILTIN_SPECS.put(opcode, spec);
		}
	}

	/**
	 * Slot types of a spec registered by an extra block (NewBlocks), in template order:
	 * {@code %s} text, {@code %d} number, {@code %b} boolean, {@code %m.x} component.
	 * Without this the editor falls back to a plain string slot for every slot.
	 */
	public static void registerParams(String opcode, java.util.List<String> params) {
		if (opcode == null || params == null) return;
		BLACKLOGICS_BUILTIN_PARAMS.put(opcode, new java.util.ArrayList<String>(params));
	}

	public static String a(String var0) {
		
		if (BLACKLOGICS_BUILTIN_SPECS.containsKey(var0)) {
			return BLACKLOGICS_BUILTIN_SPECS.get(var0);
		}
		String var1 = LEGACY_ROOT_SPEC_KEYS.get(var0);
		if (var1 != null) return var1;
		// custom event from events.json -> its headerSpec is the root block label
		try {
			String hs = com.nexusteam.internal.manager.EventManager.getHeaderSpec(var0);
			if (hs != null && hs.length() > 0) return hs;
		} catch (Throwable ignored) {}
		return "";
	}
	
	public static String b(String var0) {
		
		if (BLACKLOGICS_BUILTIN_KEYS.containsKey(var0)) {
			return BLACKLOGICS_BUILTIN_KEYS.get(var0);
		}
		String var1 = LEGACY_BLOCK_KEYS.get(var0);
		return var1 != null ? var1 : "";
	}
	
	public static ArrayList<String> c(String var0) {
		ArrayList<String> var2 = new ArrayList<>();
		String[] var1 = LEGACY_ROOT_SPEC_PARAMS.get(var0);
		if (var1 != null) {
			java.util.Collections.addAll(var2, var1);
		}
		if (var2.isEmpty()) {
			// custom event from events.json -> parameters ("String _name, int _count" or "%s")
			try {
				com.nexusteam.internal.beans.CustomEventBean b =
						com.nexusteam.internal.manager.EventManager.getInstance().findByName(var0);
				if (b != null && b.parameters != null && b.parameters.trim().length() > 0) {
					String[] parts = b.parameters.split(",");
					for (int i = 0; i < parts.length; i++) {
						String t = parts[i].trim();
						if (t.length() == 0) continue;
						int sp = t.lastIndexOf(' ');
						if (sp > 0 && sp + 1 < t.length()) t = t.substring(sp + 1).trim();
						if (t.length() > 0 && !var2.contains(t)) var2.add(t);
					}
				}
			} catch (Throwable ignored) {}
		}
		return var2;
	}
	
	/**
	 * Built-in root (event) labels. strings.xml me root_spec_<key>_head/_body_N/_tail na hone
	 * par bhi event ka proper naam dikhe, isliye full label yahan rakha hai. Label ke slot
	 * tokens (%b.x / %s.x) LEGACY_ROOT_SPEC_PARAMS ke bilkul usi order me hone chahiye.
	 */
	private static final java.util.HashMap<String, String> ROOT_LABELS = new java.util.HashMap<>();
	static {
		ROOT_LABELS.put("onCreateUserComplete", "Firebase Auth create user complete success %b.success error %s.errorMessage");
		ROOT_LABELS.put("onSignInUserComplete", "Firebase Auth sign in complete success %b.success error %s.errorMessage");
		ROOT_LABELS.put("onSignInAnonymouslyComplete", "Firebase Auth sign in anonymously complete success %b.success error %s.errorMessage uid %s.uid");
		ROOT_LABELS.put("onResetPasswordEmailSent", "Firebase Auth reset password email sent success %b.success");
		ROOT_LABELS.put("onCreateUserFailed", "Firebase Auth create user failed error %s.errorMessage");
		ROOT_LABELS.put("onSignInFailed", "Firebase Auth sign in failed error %s.errorMessage");
		ROOT_LABELS.put("onResetPasswordFailed", "Firebase Auth reset password failed error %s.errorMessage");
		ROOT_LABELS.put("onAuthStateChanged", "Firebase Auth state changed logged in %b.isLoggedIn uid %s.uid email %s.email");
		ROOT_LABELS.put("onIdTokenChanged", "Firebase Auth id token changed logged in %b.isLoggedIn uid %s.uid email %s.email");
		ROOT_LABELS.put("onChildMoved", "Firebase DB child moved key %s.childKey value %m.varMap.childValue");
		ROOT_LABELS.put("onDataChanged", "Firebase DB data changed key %s.key value %m.varMap.value");
		ROOT_LABELS.put("onDataCancelled", "Firebase DB data cancelled error %s.errorMessage code %d.errorCode");
		ROOT_LABELS.put("onPhoneSignInSuccess", "Firebase Phone sign in complete success %b.success error %s.errorMessage");
		ROOT_LABELS.put("onPhoneSignInFailed", "Firebase Phone sign in failed success %b.success error %s.errorMessage");
		ROOT_LABELS.put("onEmailVerificationSent", "Firebase Auth verification email sent success %b.success error %s.errorMessage");
		ROOT_LABELS.put("onUpdateEmailComplete", "Firebase Auth email updated success %b.success error %s.errorMessage");
		ROOT_LABELS.put("onUpdatePasswordComplete", "Firebase Auth password updated success %b.success error %s.errorMessage");
		ROOT_LABELS.put("onProfileUpdated", "Firebase Auth profile updated success %b.success error %s.errorMessage");
		ROOT_LABELS.put("onUserDeleted", "Firebase Auth user deleted success %b.success error %s.errorMessage");
		ROOT_LABELS.put("onUploadFailed", "Firebase Storage upload failed error %s.errorMessage");
		ROOT_LABELS.put("onDownloadFailed", "Firebase Storage download failed error %s.errorMessage");
		ROOT_LABELS.put("onDeleteFailed", "Firebase Storage delete failed error %s.errorMessage");
	}


	/** Localized root/event labels: key = "<lang>|<eventName>". */
	private static final java.util.HashMap<String, String> ROOT_LABELS_I18N = new java.util.HashMap<>();
	static {
		putRootLabelsI18n();
	}

	private static void putRootLabelsI18n() {
		ROOT_LABELS_I18N.put("hi|onCreateUserComplete", "फायरबेस ऑथ क्रिएट यूज़र पूर्ण सफलता %b.success त्रुटि %s.errorMessage");
		ROOT_LABELS_I18N.put("hi|onSignInUserComplete", "फायरबेस ऑथ साइन इन पूर्ण सफलता %b.success त्रुटि %s.errorMessage");
		ROOT_LABELS_I18N.put("hi|onSignInAnonymouslyComplete", "फायरबेस ऑथ साइन इन अनॉनिमस रूप से पूर्ण सफलता %b.success त्रुटि %s.errorMessage uid %s.uid");
		ROOT_LABELS_I18N.put("hi|onResetPasswordEmailSent", "फायरबेस ऑथ पासवर्ड रीसेट ईमेल भेजा पूर्ण सफलता %b.success");
		ROOT_LABELS_I18N.put("hi|onCreateUserFailed", "फायरबेस ऑथ क्रिएट यूज़र विफल त्रुटि %s.errorMessage");
		ROOT_LABELS_I18N.put("hi|onSignInFailed", "फायरबेस ऑथ साइन इन विफल त्रुटि %s.errorMessage");
		ROOT_LABELS_I18N.put("hi|onResetPasswordFailed", "फायरबेस ऑथ पासवर्ड रीसेट विफल त्रुटि %s.errorMessage");
		ROOT_LABELS_I18N.put("hi|onAuthStateChanged", "फायरबेस ऑथ स्टेट बदला लॉग इन %b.isLoggedIn uid %s.uid ईमेल %s.email");
		ROOT_LABELS_I18N.put("hi|onIdTokenChanged", "फायरबेस ऑथ आईडी टोकन बदला लॉग इन %b.isLoggedIn uid %s.uid ईमेल %s.email");
		ROOT_LABELS_I18N.put("gu|onCreateUserComplete", "Firebase Auth યુઝર બનાવો સંપૂર્ણ સફળતા %b.success ભૂલ %s.errorMessage");
		ROOT_LABELS_I18N.put("gu|onSignInUserComplete", "Firebase Auth સાઇન ઇન સંપૂર્ણ સફળતા %b.success ભૂલ %s.errorMessage");
		ROOT_LABELS_I18N.put("gu|onSignInAnonymouslyComplete", "Firebase Auth અનામી રીતે સાઇન ઇન સંપૂર્ણ સફળતા %b.success ભૂલ %s.errorMessage uid %s.uid");
		ROOT_LABELS_I18N.put("gu|onResetPasswordEmailSent", "Firebase Auth પાસવર્ડ રીસેટ ઇમેઇલ મોકલવામાં સફળતા %b.success");
		ROOT_LABELS_I18N.put("gu|onCreateUserFailed", "Firebase Auth યુઝર બનાવવામાં નિષ્ફળ ભૂલ %s.errorMessage");
		ROOT_LABELS_I18N.put("gu|onSignInFailed", "Firebase Auth સાઇન ઇન કરવામાં નિષ્ફળ ભૂલ %s.errorMessage");
		ROOT_LABELS_I18N.put("gu|onResetPasswordFailed", "Firebase Auth પાસવર્ડ રીસેટ કરવામાં નિષ્ફળ ભૂલ %s.errorMessage");
		ROOT_LABELS_I18N.put("gu|onAuthStateChanged", "Firebase Auth સ્થિતિ બદલાઈ લૉગ ઇન %b.isLoggedIn uid %s.uid ઇમેઇલ %s.email");
		ROOT_LABELS_I18N.put("gu|onIdTokenChanged", "Firebase Auth આઇડી ટોકન બદલાયું લૉગ ઇન %b.isLoggedIn uid %s.uid ઇમેઇલ %s.email");
		ROOT_LABELS_I18N.put("mr|onCreateUserComplete", "फायरबेस ऑथ क्रिएट युझर कम्प्लीट सक्सेस %b.success एरर %s.errorMessage");
		ROOT_LABELS_I18N.put("mr|onSignInUserComplete", "फायरबेस ऑथ साइन इन कम्प्लीट सक्सेस %b.success एरर %s.errorMessage");
		ROOT_LABELS_I18N.put("mr|onSignInAnonymouslyComplete", "फायरबेस ऑथ साइन इन अ‍ॅनोनिमसली कम्प्लीट सक्सेस %b.success एरर %s.errorMessage युआयडी %s.uid");
		ROOT_LABELS_I18N.put("mr|onResetPasswordEmailSent", "फायरबेस ऑथ रिसेट पासवर्ड ईमेल सेंट सक्सेस %b.success");
		ROOT_LABELS_I18N.put("mr|onCreateUserFailed", "फायरबेस ऑथ क्रिएट युझर फेल्ड एरर %s.errorMessage");
		ROOT_LABELS_I18N.put("mr|onSignInFailed", "फायरबेस ऑथ साइन इन फेल्ड एरर %s.errorMessage");
		ROOT_LABELS_I18N.put("mr|onResetPasswordFailed", "फायरबेस ऑथ रिसेट पासवर्ड फेल्ड एरर %s.errorMessage");
		ROOT_LABELS_I18N.put("mr|onAuthStateChanged", "फायरबेस ऑथ स्टेट चेंज्ड लॉग्ड इन %b.isLoggedIn युआयडी %s.uid ईमेल %s.email");
		ROOT_LABELS_I18N.put("mr|onIdTokenChanged", "फायरबेस ऑथ आयडी टोकन चेंज्ड लॉग्ड इन %b.isLoggedIn युआयडी %s.uid ईमेल %s.email");
		ROOT_LABELS_I18N.put("ahr|onCreateUserComplete", "Firebase Auth यूजर बनला पूरा जाला सफल %b.success गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("ahr|onSignInUserComplete", "Firebase Auth साइन इन पूरा जाला सफल %b.success गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("ahr|onSignInAnonymouslyComplete", "Firebase Auth बिना नावाने साइन इन पूरा जाला सफल %b.success गलती %s.errorMessage uid %s.uid");
		ROOT_LABELS_I18N.put("ahr|onResetPasswordEmailSent", "Firebase Auth पासवर्ड रीसेट ईमेल धाडला सफल %b.success");
		ROOT_LABELS_I18N.put("ahr|onCreateUserFailed", "Firebase Auth यूजर बनला फेल गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("ahr|onSignInFailed", "Firebase Auth साइन इन फेल गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("ahr|onResetPasswordFailed", "Firebase Auth पासवर्ड रीसेट फेल गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("ahr|onAuthStateChanged", "Firebase Auth स्टेट बदलला लॉग इन %b.isLoggedIn uid %s.uid ईमेल %s.email");
		ROOT_LABELS_I18N.put("ahr|onIdTokenChanged", "Firebase Auth आईडी टोकन बदलला लॉग इन %b.isLoggedIn uid %s.uid ईमेल %s.email");
		ROOT_LABELS_I18N.put("bgc|onCreateUserComplete", "Firebase Auth यूजर बण ग्या पूरा हो ग्या सफल %b.success गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("bgc|onSignInUserComplete", "Firebase Auth साइन इन पूरा हो ग्या सफल %b.success गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("bgc|onSignInAnonymouslyComplete", "Firebase Auth बिना नाम साइन इन पूरा हो ग्या सफल %b.success गलती %s.errorMessage uid %s.uid");
		ROOT_LABELS_I18N.put("bgc|onResetPasswordEmailSent", "Firebase Auth पासवर्ड रीसेट ईमेल भेज दिया सफल %b.success");
		ROOT_LABELS_I18N.put("bgc|onCreateUserFailed", "Firebase Auth यूजर बणाण फेल गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("bgc|onSignInFailed", "Firebase Auth साइन इन फेल गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("bgc|onResetPasswordFailed", "Firebase Auth पासवर्ड रीसेट फेल गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("bgc|onAuthStateChanged", "Firebase Auth हालत बदली लॉग इन %b.isLoggedIn uid %s.uid ईमेल %s.email");
		ROOT_LABELS_I18N.put("bgc|onIdTokenChanged", "Firebase Auth आईडी टोकन बदली लॉग इन %b.isLoggedIn uid %s.uid ईमेल %s.email");
		ROOT_LABELS_I18N.put("ta|onCreateUserComplete", "Firebase Auth பயனர் உருவாக்கப்பட்டது முழு வெற்றி %b.success பிழை %s.errorMessage");
		ROOT_LABELS_I18N.put("ta|onSignInUserComplete", "Firebase Auth உள்நுழைவு முழு வெற்றி %b.success பிழை %s.errorMessage");
		ROOT_LABELS_I18N.put("ta|onSignInAnonymouslyComplete", "Firebase Auth பெயரில்லாமல் உள்நுழைவு முழு வெற்றி %b.success பிழை %s.errorMessage uid %s.uid");
		ROOT_LABELS_I18N.put("ta|onResetPasswordEmailSent", "Firebase Auth கடவுச்சொல்லை மீட்டமைக்க மின்னஞ்சல் அனுப்பப்பட்டது வெற்றி %b.success");
		ROOT_LABELS_I18N.put("ta|onCreateUserFailed", "Firebase Auth பயனர் உருவாக்கம் தோல்வியடைந்தது பிழை %s.errorMessage");
		ROOT_LABELS_I18N.put("ta|onSignInFailed", "Firebase Auth உள்நுழைவு தோல்வியடைந்தது பிழை %s.errorMessage");
		ROOT_LABELS_I18N.put("ta|onResetPasswordFailed", "Firebase Auth கடவுச்சொல்லை மீட்டமைத்தல் தோல்வியடைந்தது பிழை %s.errorMessage");
		ROOT_LABELS_I18N.put("ta|onAuthStateChanged", "Firebase Auth நிலை மாறியது உள்நுழைந்துள்ளது %b.isLoggedIn uid %s.uid மின்னஞ்சல் %s.email");
		ROOT_LABELS_I18N.put("ta|onIdTokenChanged", "Firebase Auth ஐடி டோக்கன் மாறியது உள்நுழைந்துள்ளது %b.isLoggedIn uid %s.uid மின்னஞ்சல் %s.email");
		ROOT_LABELS_I18N.put("te|onCreateUserComplete", "Firebase Auth క్రియేట్ యూజర్ కంప్లీట్ సక్సెస్ %b.success ఎర్రర్ %s.errorMessage");
		ROOT_LABELS_I18N.put("te|onSignInUserComplete", "Firebase Auth సైన్ ఇన్ కంప్లీట్ సక్సెస్ %b.success ఎర్రర్ %s.errorMessage");
		ROOT_LABELS_I18N.put("te|onSignInAnonymouslyComplete", "Firebase Auth అనానిమస్ గా సైన్ ఇన్ కంప్లీట్ సక్సెస్ %b.success ఎర్రర్ %s.errorMessage uid %s.uid");
		ROOT_LABELS_I18N.put("te|onResetPasswordEmailSent", "Firebase Auth రీసెట్ పాస్‌వర్డ్ ఈమెయిల్ సెంట్ సక్సెస్ %b.success");
		ROOT_LABELS_I18N.put("te|onCreateUserFailed", "Firebase Auth క్రియేట్ యూజర్ ఫెయిల్డ్ ఎర్రర్ %s.errorMessage");
		ROOT_LABELS_I18N.put("te|onSignInFailed", "Firebase Auth సైన్ ఇన్ ఫెయిల్డ్ ఎర్రర్ %s.errorMessage");
		ROOT_LABELS_I18N.put("te|onResetPasswordFailed", "Firebase Auth రీసెట్ పాస్‌వర్డ్ ఫెయిల్డ్ ఎర్రర్ %s.errorMessage");
		ROOT_LABELS_I18N.put("te|onAuthStateChanged", "Firebase Auth స్టేట్ చేంజ్డ్ లాగ్డ్ ఇన్ %b.isLoggedIn uid %s.uid ఈమెయిల్ %s.email");
		ROOT_LABELS_I18N.put("te|onIdTokenChanged", "Firebase Auth ఐడి టోకెన్ చేంజ్డ్ లాగ్డ్ ఇన్ %b.isLoggedIn uid %s.uid ఈమెయిల్ %s.email");
		ROOT_LABELS_I18N.put("ml|onCreateUserComplete", "Firebase Auth യൂസർ സൃഷ്ടിച്ചത് പൂർത്തിയായി വിജയിച്ചു %b.success എറർ %s.errorMessage");
		ROOT_LABELS_I18N.put("ml|onSignInUserComplete", "Firebase Auth സൈൻ ഇൻ പൂർത്തിയായി വിജയിച്ചു %b.success എറർ %s.errorMessage");
		ROOT_LABELS_I18N.put("ml|onSignInAnonymouslyComplete", "Firebase Auth അജ്ഞാതമായി സൈൻ ഇൻ പൂർത്തിയായി വിജയിച്ചു %b.success എറർ %s.errorMessage uid %s.uid");
		ROOT_LABELS_I18N.put("ml|onResetPasswordEmailSent", "Firebase Auth പാസ്‌വേഡ് റീസെറ്റ് ചെയ്യാനുള്ള ഇമെയിൽ അയച്ചു വിജയിച്ചു %b.success");
		ROOT_LABELS_I18N.put("ml|onCreateUserFailed", "Firebase Auth യൂസർ സൃഷ്ടിക്കുന്നത് പരാജയപ്പെട്ടു എറർ %s.errorMessage");
		ROOT_LABELS_I18N.put("ml|onSignInFailed", "Firebase Auth സൈൻ ഇൻ പരാജയപ്പെട്ടു എറർ %s.errorMessage");
		ROOT_LABELS_I18N.put("ml|onResetPasswordFailed", "Firebase Auth പാസ്‌വേഡ് റീസെറ്റ് ചെയ്യുന്നത് പരാജയപ്പെട്ടു എറർ %s.errorMessage");
		ROOT_LABELS_I18N.put("ml|onAuthStateChanged", "Firebase Auth സ്റ്റേറ്റ് മാറി ലോഗിൻ ആയി %b.isLoggedIn uid %s.uid email %s.email");
		ROOT_LABELS_I18N.put("ml|onIdTokenChanged", "Firebase Auth ഐഡി ടോക്കൺ മാറി ലോഗിൻ ആയി %b.isLoggedIn uid %s.uid email %s.email");
		ROOT_LABELS_I18N.put("as|onCreateUserComplete", "ফায়াৰবেচ অথ ইউজাৰ সৃষ্টি সম্পূৰ্ণ সফলতা %b.success ত্ৰুটি %s.errorMessage");
		ROOT_LABELS_I18N.put("as|onSignInUserComplete", "ফায়াৰবেচ অথ ছাইন ইন সম্পূৰ্ণ সফলতা %b.success ত্ৰুটি %s.errorMessage");
		ROOT_LABELS_I18N.put("as|onSignInAnonymouslyComplete", "ফায়াৰবেচ অথ বেনামীভাৱে ছাইন ইন সম্পূৰ্ণ সফলতা %b.success ত্ৰুটি %s.errorMessage ইউআইডি %s.uid");
		ROOT_LABELS_I18N.put("as|onResetPasswordEmailSent", "ফায়াৰবেচ অথ পাছৱৰ্ড ৰিছেট ইমেইল প্ৰেৰণ সফলতা %b.success");
		ROOT_LABELS_I18N.put("as|onCreateUserFailed", "ফায়াৰবেচ অথ ইউজাৰ সৃষ্টি বিফল ত্ৰুটি %s.errorMessage");
		ROOT_LABELS_I18N.put("as|onSignInFailed", "ফায়াৰবেচ অথ ছাইন ইন বিফল ত্ৰুটি %s.errorMessage");
		ROOT_LABELS_I18N.put("as|onResetPasswordFailed", "ফায়াৰবেচ অথ পাছৱৰ্ড ৰিছেট বিফল ত্ৰুটি %s.errorMessage");
		ROOT_LABELS_I18N.put("as|onAuthStateChanged", "ফায়াৰবেচ অথ অৱস্থা পৰিৱৰ্তিত লগ ইন %b.isLoggedIn ইউআইডি %s.uid ইমেইল %s.email");
		ROOT_LABELS_I18N.put("as|onIdTokenChanged", "ফায়াৰবেচ অথ আইডি টোকেন পৰিৱৰ্তিত লগ ইন %b.isLoggedIn ইউআইডি %s.uid ইমেইল %s.email");
		ROOT_LABELS_I18N.put("hi|onChildMoved", "Firebase DB चाइल्ड मूव्ड की %s.childKey वैल्यू %m.varMap.childValue");
		ROOT_LABELS_I18N.put("hi|onUploadFailed", "Firebase स्टोरेज अपलोड फ़ेलड एरर %s.errorMessage");
		ROOT_LABELS_I18N.put("hi|onDownloadFailed", "Firebase स्टोरेज डाउनलोड फ़ेलड एरर %s.errorMessage");
		ROOT_LABELS_I18N.put("hi|onDeleteFailed", "Firebase स्टोरेज डिलीट फ़ेलड एरर %s.errorMessage");
		ROOT_LABELS_I18N.put("hi|onEmailVerificationSent", "Firebase ऑथ वेरिफिकेशन ईमेल सेंट सक्सेस %b.success एरर %s.errorMessage");
		ROOT_LABELS_I18N.put("hi|onUpdateEmailComplete", "Firebase ऑथ ईमेल अपडेटेड सक्सेस %b.success एरर %s.errorMessage");
		ROOT_LABELS_I18N.put("hi|onUpdatePasswordComplete", "Firebase ऑथ पासवर्ड अपडेटेड सक्सेस %b.success एरर %s.errorMessage");
		ROOT_LABELS_I18N.put("hi|onProfileUpdated", "Firebase ऑथ प्रोफ़ाइल अपडेटेड सक्सेस %b.success एरर %s.errorMessage");
		ROOT_LABELS_I18N.put("hi|onUserDeleted", "Firebase ऑथ यूज़र डिलीटेड सक्सेस %b.success एरर %s.errorMessage");
		ROOT_LABELS_I18N.put("gu|onChildMoved", "ફાયરબેઝ ડીબી ચાઇલ્ડ મૂવ્ડ કી %s.childKey વેલ્યુ %m.varMap.childValue");
		ROOT_LABELS_I18N.put("gu|onUploadFailed", "ફાયરબેઝ સ્ટોરેજ અપલોડ ફેલ થયું એરર %s.errorMessage");
		ROOT_LABELS_I18N.put("gu|onDownloadFailed", "ફાયરબેઝ સ્ટોરેજ ડાઉનલોડ ફેલ થયું એરર %s.errorMessage");
		ROOT_LABELS_I18N.put("gu|onDeleteFailed", "ફાયરબેઝ સ્ટોરેજ ડિલીટ ફેલ થયું એરર %s.errorMessage");
		ROOT_LABELS_I18N.put("gu|onEmailVerificationSent", "ફાયરબેઝ ઓથ વેરિફિકેશન ઇમેઇલ મોકલેલ સફળ %b.success એરર %s.errorMessage");
		ROOT_LABELS_I18N.put("gu|onUpdateEmailComplete", "ફાયરબેઝ ઓથ ઇમેઇલ અપડેટેડ સફળ %b.success એરર %s.errorMessage");
		ROOT_LABELS_I18N.put("gu|onUpdatePasswordComplete", "ફાયરબેઝ ઓથ પાસવર્ડ અપડેટેડ સફળ %b.success એરર %s.errorMessage");
		ROOT_LABELS_I18N.put("gu|onProfileUpdated", "ફાયરબેઝ ઓથ પ્રોફાઇલ અપડેટેડ સફળ %b.success એરર %s.errorMessage");
		ROOT_LABELS_I18N.put("gu|onUserDeleted", "ફાયરબેઝ ઓથ યુઝર ડિલીટ થયેલ સફળ %b.success એરર %s.errorMessage");
		ROOT_LABELS_I18N.put("mr|onChildMoved", "फायरबेस डीबी चाईल्ड मूव्हड की %s.childKey व्हॅल्यू %m.varMap.childValue");
		ROOT_LABELS_I18N.put("mr|onUploadFailed", "फायरबेस स्टोरेज अपलोड फेलड एरर %s.errorMessage");
		ROOT_LABELS_I18N.put("mr|onDownloadFailed", "फायरबेस स्टोरेज डाउनलोड फेलड एरर %s.errorMessage");
		ROOT_LABELS_I18N.put("mr|onDeleteFailed", "फायरबेस स्टोरेज डिलीट फेलड एरर %s.errorMessage");
		ROOT_LABELS_I18N.put("mr|onEmailVerificationSent", "फायरबेस ऑथ व्हेरिफिकेशन ईमेल सेंट सक्सेस %b.success एरर %s.errorMessage");
		ROOT_LABELS_I18N.put("mr|onUpdateEmailComplete", "फायरबेस ऑथ ईमेल अपडेटेड सक्सेस %b.success एरर %s.errorMessage");
		ROOT_LABELS_I18N.put("mr|onUpdatePasswordComplete", "फायरबेस ऑथ पासवर्ड अपडेटेड सक्सेस %b.success एरर %s.errorMessage");
		ROOT_LABELS_I18N.put("mr|onProfileUpdated", "फायरबेस ऑथ प्रोफाइल अपडेटेड सक्सेस %b.success एरर %s.errorMessage");
		ROOT_LABELS_I18N.put("mr|onUserDeleted", "फायरबेस ऑथ युजर डिलीटेड सक्सेस %b.success एरर %s.errorMessage");
		ROOT_LABELS_I18N.put("ta|onChildMoved", "Firebase DB சைல்ட் நகர்ந்தது key %s.childKey value %m.varMap.childValue");
		ROOT_LABELS_I18N.put("ta|onUploadFailed", "Firebase Storage பதிவேற்றம் தோல்வி பிழை %s.errorMessage");
		ROOT_LABELS_I18N.put("ta|onDownloadFailed", "Firebase Storage பதிவிறக்கம் தோல்வி பிழை %s.errorMessage");
		ROOT_LABELS_I18N.put("ta|onDeleteFailed", "Firebase Storage நீக்கம் தோல்வி பிழை %s.errorMessage");
		ROOT_LABELS_I18N.put("ta|onEmailVerificationSent", "Firebase Auth சரிபார்ப்பு மின்னஞ்சல் அனுப்பப்பட்டது வெற்றி %b.success பிழை %s.errorMessage");
		ROOT_LABELS_I18N.put("ta|onUpdateEmailComplete", "Firebase Auth மின்னஞ்சல் புதுப்பிக்கப்பட்டது வெற்றி %b.success பிழை %s.errorMessage");
		ROOT_LABELS_I18N.put("ta|onUpdatePasswordComplete", "Firebase Auth கடவுச்சொல் புதுப்பிக்கப்பட்டது வெற்றி %b.success பிழை %s.errorMessage");
		ROOT_LABELS_I18N.put("ta|onProfileUpdated", "Firebase Auth சுயவிவரம் புதுப்பிக்கப்பட்டது வெற்றி %b.success பிழை %s.errorMessage");
		ROOT_LABELS_I18N.put("ta|onUserDeleted", "Firebase Auth பயனர் நீக்கப்பட்டது வெற்றி %b.success பிழை %s.errorMessage");
		ROOT_LABELS_I18N.put("te|onChildMoved", "ఫైర్‌బేస్ డిబి చైల్డ్ మూవ్డ్ కీ %s.childKey వాల్యూ %m.varMap.childValue");
		ROOT_LABELS_I18N.put("te|onUploadFailed", "ఫైర్‌బేస్ స్టోరేజ్ అప్‌లోడ్ ఫెయిల్డ్ ఎర్రర్ %s.errorMessage");
		ROOT_LABELS_I18N.put("te|onDownloadFailed", "ఫైర్‌బేస్ స్టోరేజ్ డౌన్‌లోడ్ ఫెయిల్డ్ ఎర్రర్ %s.errorMessage");
		ROOT_LABELS_I18N.put("te|onDeleteFailed", "ఫైర్‌బేస్ స్టోరేజ్ డిలీట్ ఫెయిల్డ్ ఎర్రర్ %s.errorMessage");
		ROOT_LABELS_I18N.put("te|onEmailVerificationSent", "ఫైర్‌బేస్ ఆత్ వెరిఫికేషన్ ఈమెయిల్ సెంట్ సక్సెస్ %b.success ఎర్రర్ %s.errorMessage");
		ROOT_LABELS_I18N.put("te|onUpdateEmailComplete", "ఫైర్‌బేస్ ఆత్ ఈమెయిల్ అప్‌డేటెడ్ సక్సెస్ %b.success ఎర్రర్ %s.errorMessage");
		ROOT_LABELS_I18N.put("te|onUpdatePasswordComplete", "ఫైర్‌బేస్ ఆత్ పాస్‌వర్డ్ అప్‌డేటెడ్ సక్సెస్ %b.success ఎర్రర్ %s.errorMessage");
		ROOT_LABELS_I18N.put("te|onProfileUpdated", "ఫైర్‌బేస్ ఆత్ ప్రొఫైల్ అప్‌డేటెడ్ సక్సెస్ %b.success ఎర్రర్ %s.errorMessage");
		ROOT_LABELS_I18N.put("te|onUserDeleted", "ఫైర్‌బేస్ ఆత్ యూజర్ డిలీటెడ్ సక్సెస్ %b.success ఎర్రర్ %s.errorMessage");
		ROOT_LABELS_I18N.put("ml|onChildMoved", "Firebase DB ചൈൽഡ് മൂവ്ഡ് കീ %s.childKey വാല്യൂ %m.varMap.childValue");
		ROOT_LABELS_I18N.put("ml|onUploadFailed", "Firebase സ്റ്റോറേജ് അപ്‌ലോഡ് പരാജയപ്പെട്ടു എറർ %s.errorMessage");
		ROOT_LABELS_I18N.put("ml|onDownloadFailed", "Firebase സ്റ്റോറേജ് ഡൗൺലോഡ് പരാജയപ്പെട്ടു എറർ %s.errorMessage");
		ROOT_LABELS_I18N.put("ml|onDeleteFailed", "Firebase സ്റ്റോറേജ് ഡിലീറ്റ് പരാജയപ്പെട്ടു എറർ %s.errorMessage");
		ROOT_LABELS_I18N.put("ml|onEmailVerificationSent", "Firebase Auth വെരിഫിക്കേഷൻ ഇമെയിൽ അയച്ചു വിജയകരമായി %b.success എറർ %s.errorMessage");
		ROOT_LABELS_I18N.put("ml|onUpdateEmailComplete", "Firebase Auth ഇമെയിൽ അപ്‌ഡേറ്റ് ചെയ്തു വിജയകരമായി %b.success എറർ %s.errorMessage");
		ROOT_LABELS_I18N.put("ml|onUpdatePasswordComplete", "Firebase Auth പാസ്‌വേഡ് അപ്‌ഡേറ്റ് ചെയ്തു വിജയകരമായി %b.success എറർ %s.errorMessage");
		ROOT_LABELS_I18N.put("ml|onProfileUpdated", "Firebase Auth പ്രൊഫൈൽ അപ്‌ഡേറ്റ് ചെയ്തു വിജയകരമായി %b.success എറർ %s.errorMessage");
		ROOT_LABELS_I18N.put("ml|onUserDeleted", "Firebase Auth യൂസർ ഡിലീറ്റ് ചെയ്തു വിജയകരമായി %b.success എറർ %s.errorMessage");
		ROOT_LABELS_I18N.put("as|onChildMoved", "Firebase DB চাইল্ড মুভড কী %s.childKey ভেল্যু %m.varMap.childValue");
		ROOT_LABELS_I18N.put("as|onUploadFailed", "Firebase Storage আপলোড ফেইলড এৰৰ %s.errorMessage");
		ROOT_LABELS_I18N.put("as|onDownloadFailed", "Firebase Storage ডাউনলোড ফেইলড এৰৰ %s.errorMessage");
		ROOT_LABELS_I18N.put("as|onDeleteFailed", "Firebase Storage ডিলিট ফেইলড এৰৰ %s.errorMessage");
		ROOT_LABELS_I18N.put("as|onEmailVerificationSent", "Firebase Auth ভেৰিফিকেচন ইমেইল চেন্ট সাকচেছ %b.success এৰৰ %s.errorMessage");
		ROOT_LABELS_I18N.put("as|onUpdateEmailComplete", "Firebase Auth ইমেইল আপডেটড সাকচেছ %b.success এৰৰ %s.errorMessage");
		ROOT_LABELS_I18N.put("as|onUpdatePasswordComplete", "Firebase Auth পাছৱৰ্ড আপডেটড সাকচেছ %b.success এৰৰ %s.errorMessage");
		ROOT_LABELS_I18N.put("as|onProfileUpdated", "Firebase Auth প্ৰফাইল আপডেটড সাকচেছ %b.success এৰৰ %s.errorMessage");
		ROOT_LABELS_I18N.put("as|onUserDeleted", "Firebase Auth ইউজাৰ ডিলিটেড সাকচেছ %b.success এৰৰ %s.errorMessage");
		ROOT_LABELS_I18N.put("bn|onChildMoved", "Firebase DB চাইল্ড সরানো হয়েছে key %s.childKey value %m.varMap.childValue");
		ROOT_LABELS_I18N.put("bn|onUploadFailed", "Firebase Storage আপলোড ব্যর্থ ত্রুটি %s.errorMessage");
		ROOT_LABELS_I18N.put("bn|onDownloadFailed", "Firebase Storage ডাউনলোড ব্যর্থ ত্রুটি %s.errorMessage");
		ROOT_LABELS_I18N.put("bn|onDeleteFailed", "Firebase Storage ডিলিট ব্যর্থ ত্রুটি %s.errorMessage");
		ROOT_LABELS_I18N.put("bn|onEmailVerificationSent", "Firebase Auth ভেরিফিকেশন ইমেইল পাঠানো সফল %b.success ত্রুটি %s.errorMessage");
		ROOT_LABELS_I18N.put("bn|onUpdateEmailComplete", "Firebase Auth ইমেইল আপডেট সফল %b.success ত্রুটি %s.errorMessage");
		ROOT_LABELS_I18N.put("bn|onUpdatePasswordComplete", "Firebase Auth পাসওয়ার্ড আপডেট সফল %b.success ত্রুটি %s.errorMessage");
		ROOT_LABELS_I18N.put("bn|onProfileUpdated", "Firebase Auth প্রোফাইল আপডেট সফল %b.success ত্রুটি %s.errorMessage");
		ROOT_LABELS_I18N.put("bn|onUserDeleted", "Firebase Auth ইউজার ডিলিট সফল %b.success ত্রুটি %s.errorMessage");
		ROOT_LABELS_I18N.put("ahr|onChildMoved", "Firebase DB चाइल्ड हालला की %s.childKey व्हॅल्यू %m.varMap.childValue");
		ROOT_LABELS_I18N.put("ahr|onUploadFailed", "Firebase Storage अपलोड फेल गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("ahr|onDownloadFailed", "Firebase Storage डाउनलोड फेल गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("ahr|onDeleteFailed", "Firebase Storage डिलीट फेल गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("ahr|onEmailVerificationSent", "Firebase Auth व्हेरिफिकेशन ईमेल धाडला सफल %b.success गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("ahr|onUpdateEmailComplete", "Firebase Auth ईमेल बदलला सफल %b.success गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("ahr|onUpdatePasswordComplete", "Firebase Auth पासवर्ड बदलला सफल %b.success गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("ahr|onProfileUpdated", "Firebase Auth प्रोफाइल बदलला सफल %b.success गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("ahr|onUserDeleted", "Firebase Auth यूजर डिलीट जाला सफल %b.success गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("bgc|onChildMoved", "Firebase DB चाइल्ड हिल ग्या की %s.childKey वैल्यू %m.varMap.childValue");
		ROOT_LABELS_I18N.put("bgc|onUploadFailed", "Firebase Storage अपलोड फेल गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("bgc|onDownloadFailed", "Firebase Storage डाउनलोड फेल गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("bgc|onDeleteFailed", "Firebase Storage डिलीट फेल गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("bgc|onEmailVerificationSent", "Firebase Auth वेरिफिकेशन ईमेल भेज दिया सफल %b.success गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("bgc|onUpdateEmailComplete", "Firebase Auth ईमेल बदल ग्या सफल %b.success गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("bgc|onUpdatePasswordComplete", "Firebase Auth पासवर्ड बदल ग्या सफल %b.success गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("bgc|onProfileUpdated", "Firebase Auth प्रोफाइल बदल ग्या सफल %b.success गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("bgc|onUserDeleted", "Firebase Auth यूजर डिलीट हो ग्या सफल %b.success गलती %s.errorMessage");
		ROOT_LABELS_I18N.put("bn|onCreateUserComplete", "Firebase Auth ইউজার তৈরি সম্পূর্ণ সফল %b.success ত্রুটি %s.errorMessage");
		ROOT_LABELS_I18N.put("bn|onSignInUserComplete", "Firebase Auth সাইন ইন সম্পূর্ণ সফল %b.success ত্রুটি %s.errorMessage");
		ROOT_LABELS_I18N.put("bn|onSignInAnonymouslyComplete", "Firebase Auth বেনামে সাইন ইন সম্পূর্ণ সফল %b.success ত্রুটি %s.errorMessage uid %s.uid");
		ROOT_LABELS_I18N.put("bn|onResetPasswordEmailSent", "Firebase Auth পাসওয়ার্ড রিসেট ইমেইল পাঠানো সফল %b.success");
		ROOT_LABELS_I18N.put("bn|onCreateUserFailed", "Firebase Auth ইউজার তৈরি ব্যর্থ ত্রুটি %s.errorMessage");
		ROOT_LABELS_I18N.put("bn|onSignInFailed", "Firebase Auth সাইন ইন ব্যর্থ ত্রুটি %s.errorMessage");
		ROOT_LABELS_I18N.put("bn|onResetPasswordFailed", "Firebase Auth পাসওয়ার্ড রিসেট ব্যর্থ ত্রুটি %s.errorMessage");
		ROOT_LABELS_I18N.put("bn|onAuthStateChanged", "Firebase Auth স্টেট পরিবর্তিত লগ ইন %b.isLoggedIn uid %s.uid ইমেইল %s.email");
		ROOT_LABELS_I18N.put("bn|onIdTokenChanged", "Firebase Auth আইডি টোকেন পরিবর্তিত লগ ইন %b.isLoggedIn uid %s.uid ইমেইল %s.email");
	}

	/** Label language override; null/empty = device locale. */
	private static String rootLabelLang = null;

	/**
	 * Label language force karne ke liye, e.g. eu.setRootLabelLanguage("ahr").
	 * Ahirani (ahr) aur Haryanvi (bgc) ke Android locale codes nahi hote, isliye
	 * un dono ke liye ye setter hi ekmatra raasta hai.
	 */
	public static void setRootLabelLanguage(String var0) {
		rootLabelLang = var0;
	}

	/** Root/event label: pehle device locale (ya setRootLabelLanguage), phir English, phir "". */
	public static String e(String var0) {
		String var1 = rootLabelLang;
		if (var1 == null || var1.length() == 0) {
			var1 = java.util.Locale.getDefault().getLanguage();
		}
		String var2 = ROOT_LABELS_I18N.get(var1 + "|" + var0);
		if (var2 != null && var2.length() > 0) return var2;
		String var3 = ROOT_LABELS.get(var0);
		return var3 != null ? var3 : "";
	}

	public static ArrayList<String> d(String var0) {
		
		if (BLACKLOGICS_BUILTIN_PARAMS.containsKey(var0)) {
			return new ArrayList<String>(BLACKLOGICS_BUILTIN_PARAMS.get(var0));
		}
		String[] var1 = LEGACY_BLOCK_PARAMS.get(var0);
		if (var1 == null) {
			return null;
		}
		return new ArrayList<String>(java.util.Arrays.asList(var1));
	}

	/**
	 * Specs for the widget events that had none, so the logic editor gets their parameters
	 * (_group / _checkedIds / _item / _view ...). Param names match the generated @Override.
	 */
	static {
		putRootSpecParamsPart8();
		putRootSpecKeysPart8();
	}

	private static void putRootSpecParamsPart8() {
		// Logic editor sirf "%b.name" / "%d.name" / "%s.name" / "%m.name" token ko slot banata hai
		// (LogicEditorActivity me kx.d() + charAt(1) check). Pehle yahan "_view" jaise raw naam
		// the — wo socket nahi banate the, block me plain text " _view" chipak jata tha.
		LEGACY_ROOT_SPEC_PARAMS.put("onChipChecked", new String[]{"%m.group", "%m.checkedIds"});
		LEGACY_ROOT_SPEC_PARAMS.put("onButtonChecked", new String[]{"%m.group", "%d.checkedId", "%b.isChecked"});
		LEGACY_ROOT_SPEC_PARAMS.put("onRadioCheckedChanged", new String[]{"%m.group", "%d.checkedId"});
		LEGACY_ROOT_SPEC_PARAMS.put("onRangeSliderValueChange", new String[]{"%m.slider", "%d.value", "%b.fromUser"});
		LEGACY_ROOT_SPEC_PARAMS.put("onCloseIconClick", new String[]{"%m.view"});
		LEGACY_ROOT_SPEC_PARAMS.put("onEndIconClick", new String[]{"%m.view"});
		LEGACY_ROOT_SPEC_PARAMS.put("onNavigationClick", new String[]{"%m.view"});
		LEGACY_ROOT_SPEC_PARAMS.put("onMenuItemClick", new String[]{"%m.item"});
		LEGACY_ROOT_SPEC_PARAMS.put("onReceivedError", new String[]{"%m.view", "%d.errorCode", "%s.description", "%s.failingUrl"});
		LEGACY_ROOT_SPEC_PARAMS.put("onReceivedTitle", new String[]{"%m.view", "%s.title"});
		LEGACY_ROOT_SPEC_PARAMS.put("onWebProgressChanged", new String[]{"%m.view", "%d.newProgress"});
		LEGACY_ROOT_SPEC_PARAMS.put("onVideoError", new String[]{"%m.mp", "%d.what", "%d.extra"});
		LEGACY_ROOT_SPEC_PARAMS.put("onPlaybackQualityChange", new String[]{"%m.youTubePlayer", "%s.playbackQuality"});
		LEGACY_ROOT_SPEC_PARAMS.put("onYouTubeError", new String[]{"%m.youTubePlayer", "%s.error"});
		LEGACY_ROOT_SPEC_PARAMS.put("onSearchClose", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onAdClicked", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onAdImpression", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onAdLoaded", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onAdOpened", new String[]{});
		LEGACY_ROOT_SPEC_PARAMS.put("onAdClosed", new String[]{});
	}

	private static void putRootSpecKeysPart8() {
		LEGACY_ROOT_SPEC_KEYS.put("onChipChecked", "on_chip_checked");
		LEGACY_ROOT_SPEC_KEYS.put("onButtonChecked", "on_button_checked");
		LEGACY_ROOT_SPEC_KEYS.put("onRadioCheckedChanged", "on_radio_checked_changed");
		LEGACY_ROOT_SPEC_KEYS.put("onRangeSliderValueChange", "on_range_slider_value_change");
		LEGACY_ROOT_SPEC_KEYS.put("onCloseIconClick", "on_close_icon_click");
		LEGACY_ROOT_SPEC_KEYS.put("onEndIconClick", "on_end_icon_click");
		LEGACY_ROOT_SPEC_KEYS.put("onNavigationClick", "on_navigation_click");
		LEGACY_ROOT_SPEC_KEYS.put("onMenuItemClick", "on_menu_item_click");
		LEGACY_ROOT_SPEC_KEYS.put("onReceivedError", "on_received_error");
		LEGACY_ROOT_SPEC_KEYS.put("onReceivedTitle", "on_received_title");
		LEGACY_ROOT_SPEC_KEYS.put("onWebProgressChanged", "on_web_progress_changed");
		LEGACY_ROOT_SPEC_KEYS.put("onVideoError", "on_video_error");
		LEGACY_ROOT_SPEC_KEYS.put("onPlaybackQualityChange", "on_playback_quality_change");
		LEGACY_ROOT_SPEC_KEYS.put("onYouTubeError", "on_you_tube_error");
		LEGACY_ROOT_SPEC_KEYS.put("onSearchClose", "on_search_close");
		LEGACY_ROOT_SPEC_KEYS.put("onAdClicked", "on_ad_clicked");
		LEGACY_ROOT_SPEC_KEYS.put("onAdImpression", "on_ad_impression");
		LEGACY_ROOT_SPEC_KEYS.put("onAdLoaded", "on_ad_loaded");
		LEGACY_ROOT_SPEC_KEYS.put("onAdOpened", "on_ad_opened");
		LEGACY_ROOT_SPEC_KEYS.put("onAdClosed", "on_ad_closed");
	}
}
