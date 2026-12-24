package com.nexusteam.internal;

import android.content.Context;

import com.nexusteam.blacklogics.R;

import java.util.HashMap;
import java.util.Map;

/**
 * Resolves palette icons by name.
 *
 * <p>Every {@code *PaletteItem} asks here for its icon. The old behaviour was "look up a drawable
 * with that name, else fall back to a stock box glyph" — the stock box glyphs are what made every
 * row look like a white square. This class now answers with a proper Material 3 outlined glyph for
 * each known name, so the whole palette gets real icons without touching the 56 item classes.
 *
 * <p>Signature is unchanged: {@link #res(Context, String, int)}.
 */
public final class PaletteIcons {

	private static final Map<String, Integer> M3 = new HashMap<>();

	static {
		// layouts
		M3.put("widget_linear_horizontal", R.drawable.ve_ic_linear_h);
		M3.put("widget_linear_vertical", R.drawable.ve_ic_linear_v);
		M3.put("widget_relative_layout", R.drawable.ve_ic_relative);
		M3.put("widget_frame_layout", R.drawable.ve_ic_frame);
		M3.put("widget_constraint_layout", R.drawable.ve_ic_constraint);
		M3.put("widget_scrollview", R.drawable.ve_ic_scroll_v);
		M3.put("widget_nested_scroll", R.drawable.ve_ic_scroll_v);
		M3.put("widget_view_pager", R.drawable.ve_ic_pager);
		M3.put("widget_recycler_view", R.drawable.ve_ic_list);
		M3.put("widget_list_view", R.drawable.ve_ic_list);
		M3.put("widget_tab_layout", R.drawable.ve_ic_tabs);
		M3.put("widget_bottom_nav", R.drawable.ve_ic_bottom_nav);

		// text / input
		M3.put("widget_text_view", R.drawable.ve_ic_text);
		M3.put("widget_textview", R.drawable.ve_ic_text);
		M3.put("widget_edittext", R.drawable.ve_ic_input);
		M3.put("widget_text_input_edit", R.drawable.ve_ic_input);
		M3.put("widget_text_input_layout", R.drawable.ve_ic_input);

		// actions
		M3.put("widget_button", R.drawable.ve_ic_button);
		M3.put("widget_material_button", R.drawable.ve_ic_button);
		M3.put("widget_chip", R.drawable.ve_ic_chip);
		M3.put("widget_switch", R.drawable.ve_ic_switch);
		M3.put("widget_switch_material", R.drawable.ve_ic_switch);
		M3.put("widget_checkbox", R.drawable.ve_ic_checkbox);
		M3.put("widget_material_check_box", R.drawable.ve_ic_checkbox);
		M3.put("widget_radio_button", R.drawable.ve_ic_radio);
		M3.put("widget_radio_group", R.drawable.ve_ic_radio);
		M3.put("widget_seekbar", R.drawable.ve_ic_slider);
		M3.put("widget_slider", R.drawable.ve_ic_slider);

		// progress
		M3.put("widget_linear_progress", R.drawable.ve_ic_progress_linear);
		M3.put("widget_circular_progress", R.drawable.ve_ic_progress_circular);

		// containers / media
		M3.put("widget_material_card", R.drawable.ve_ic_card);
		M3.put("widget_card_view", R.drawable.ve_ic_card);
		M3.put("widget_material_toolbar", R.drawable.ve_ic_toolbar);
		M3.put("widget_calendar", R.drawable.ve_ic_calendar);
		M3.put("widget_imageview", R.drawable.ve_ic_image);
		M3.put("widget_video_view", R.drawable.ve_ic_video);
		M3.put("widget_lottie", R.drawable.ve_ic_play_circle);

		// ---- Material 3 / AndroidX set (these 46 keys had no glyph, so every one of those
		// tiles fell back to the same checkbox box — that is why so many widgets looked
		// identical in the palette, e.g. MaterialAutoCompleteTextView next to Lottie) ----
		M3.put("widget_app_bar_layout", R.drawable.ve_ic_toolbar);
		M3.put("widget_bottom_app_bar", R.drawable.ve_ic_bottom_nav);
		M3.put("widget_bottom_navigation_view", R.drawable.ve_ic_bottom_nav);
		M3.put("widget_chip_group", R.drawable.ve_ic_chip);
		M3.put("widget_circular_progress_indicator", R.drawable.ve_ic_progress_circular);
		M3.put("widget_content_loading_progress_bar", R.drawable.ve_ic_progress_circular);
		M3.put("widget_coordinator_layout", R.drawable.ve_ic_frame);
		M3.put("widget_drawer_layout", R.drawable.ve_ic_frame);
		M3.put("widget_extended_floating_action_button", R.drawable.ve_ic_button);
		M3.put("widget_floating_action_button", R.drawable.ve_ic_button);
		M3.put("widget_linear_layout_compat", R.drawable.ve_ic_linear_v);
		M3.put("widget_linear_progress_indicator", R.drawable.ve_ic_progress_linear);
		M3.put("widget_material_auto_complete_text_view", R.drawable.ve_ic_input);
		M3.put("widget_material_button_toggle_group", R.drawable.ve_ic_button);
		M3.put("widget_material_card_view", R.drawable.ve_ic_card);
		M3.put("widget_material_divider", R.drawable.ve_ic_linear_h);
		M3.put("widget_material_radio_button", R.drawable.ve_ic_radio);
		M3.put("widget_material_switch", R.drawable.ve_ic_switch);
		M3.put("widget_material_text_view", R.drawable.ve_ic_text);
		M3.put("widget_navigation_rail_view", R.drawable.ve_ic_menu);
		M3.put("widget_navigation_view", R.drawable.ve_ic_menu);
		M3.put("widget_nested_scroll_view", R.drawable.ve_ic_scroll_v);
		M3.put("widget_range_slider", R.drawable.ve_ic_slider);
		M3.put("widget_search_bar", R.drawable.ve_ic_input);
		M3.put("widget_search_view", R.drawable.ve_ic_input);
		M3.put("widget_segmented_button", R.drawable.ve_ic_button);
		M3.put("widget_shapeable_image_view", R.drawable.ve_ic_image);
		M3.put("widget_switch_compat", R.drawable.ve_ic_switch);
		M3.put("widget_tab_item", R.drawable.ve_ic_tabs);
		M3.put("widget_text_input_edit_text", R.drawable.ve_ic_input);
		M3.put("widget_toolbar", R.drawable.ve_ic_toolbar);
		M3.put("widget_view_pager2", R.drawable.ve_ic_pager);

		// ---- AppCompat (legacy) set ----
		M3.put("widget_app_compat_auto_complete_text_view", R.drawable.ve_ic_input);
		M3.put("widget_app_compat_button", R.drawable.ve_ic_button);
		M3.put("widget_app_compat_check_box", R.drawable.ve_ic_checkbox);
		M3.put("widget_app_compat_checked_text_view", R.drawable.ve_ic_checkbox);
		M3.put("widget_app_compat_edit_text", R.drawable.ve_ic_input);
		M3.put("widget_app_compat_image_button", R.drawable.ve_ic_image);
		M3.put("widget_app_compat_image_view", R.drawable.ve_ic_image);
		M3.put("widget_app_compat_multi_auto_complete_text_view", R.drawable.ve_ic_input);
		M3.put("widget_app_compat_radio_button", R.drawable.ve_ic_radio);
		M3.put("widget_app_compat_rating_bar", R.drawable.ve_ic_slider);
		M3.put("widget_app_compat_seek_bar", R.drawable.ve_ic_slider);
		M3.put("widget_app_compat_spinner", R.drawable.ve_ic_menu);
		M3.put("widget_app_compat_text_view", R.drawable.ve_ic_text);
		M3.put("widget_app_compat_toggle_button", R.drawable.ve_ic_switch);
	}

	private PaletteIcons() {
	}

	public static int res(Context context, String name, int fallback) {
		Integer m3 = name == null ? null : M3.get(name);
		if (m3 != null && m3.intValue() != 0) {
			return m3.intValue();
		}
		int id = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
		return id != 0 ? id : fallback;
	}
}
