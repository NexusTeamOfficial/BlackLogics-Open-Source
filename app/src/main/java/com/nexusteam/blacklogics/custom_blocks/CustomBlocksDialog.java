package com.nexusteam.blacklogics.custom_blocks;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.color.MaterialColors;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.StringResourceManager;
import com.nexusteam.internal.editor.CustomBlockStore;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Material 3 "select custom blocks" dialog.
 *
 * <p>Same public surface as before — {@link #newInstance(String)},
 * {@link OnBlocksSelectedListener}, {@link #setCustomBlocks(List)} and the {@link Block} model —
 * only the UI changed: a real M3 dialog (surface container, 16dp cards, MaterialCheckBox,
 * tonal/filled buttons) and each row shows the block drawn the way the logic editor draws it.
 *
 * <p>Storage is block DNA only, per project:
 * {@code /storage/emulated/0/.blacklogics/data/<sc_id>/custom_blocks/custom_blocks.json}
 * — no parameter values and no external data (collections live elsewhere).
 */
public class CustomBlocksDialog extends DialogFragment {

	private static final String DATA_ROOT = "/storage/emulated/0/.blacklogics/data/";
	/** First custom palette index in the editor (built-ins are 0..8). */
	private static final int PALETTE_BASE = 9;
	private static final String DNA_FILE = "custom_blocks.json";
	/** Legacy file this dialog used to read; still imported if present. */
	private static final String LEGACY_FILE = "cusblock.json";

	private final List<Block> blocks = new ArrayList<>();
	private BlocksAdapter adapter;
	private OnBlocksSelectedListener listener;
	private String sc_id;

	private BlockUtils blockUtils;
	private ToastUtils toastUtils;

	public static CustomBlocksDialog newInstance(String sc_id) {
		CustomBlocksDialog dialog = new CustomBlocksDialog();
		Bundle args = new Bundle();
		args.putString("sc_id", sc_id);
		dialog.setArguments(args);
		return dialog;
	}

	public interface OnBlocksSelectedListener {
		void onBlocksSelected(List<Block> selectedBlocks);
	}

	@Override
	public void onAttach(@NonNull Context context) {
		super.onAttach(context);
		if (!(context instanceof OnBlocksSelectedListener)) {
			throw new ClassCastException(context + " must implement OnBlocksSelectedListener");
		}
		listener = (OnBlocksSelectedListener) context;
		blockUtils = new BlockUtils();
		toastUtils = new ToastUtils(context);
	}

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		if (getArguments() != null) {
			sc_id = getArguments().getString("sc_id");
		}
	}

	@NonNull
	@Override
	public Dialog onCreateDialog(Bundle savedInstanceState) {
		loadBlocks();

		Context ctx = requireContext();
		Dialog dialog = new Dialog(ctx);
		dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
		dialog.setContentView(buildContent(ctx));
		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
			dialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT,
					WindowManager.LayoutParams.WRAP_CONTENT);
		}
		return dialog;
	}

	// ------------------------------------------------------------------
	// M3 shell
	// ------------------------------------------------------------------

	private View buildContent(Context ctx) {
		int surface = MaterialColors.getColor(ctx,
				com.google.android.material.R.attr.colorSurfaceContainerHigh,
				Color.parseColor("#211F26"));
		int onSurface = MaterialColors.getColor(ctx,
				com.google.android.material.R.attr.colorOnSurface,
				Color.parseColor("#E6E1E5"));
		int onSurfaceVariant = MaterialColors.getColor(ctx,
				com.google.android.material.R.attr.colorOnSurfaceVariant,
				Color.parseColor("#CAC4D0"));

		LinearLayout root = new LinearLayout(ctx);
		root.setOrientation(LinearLayout.VERTICAL);
		root.setPadding(dp(ctx, 20), dp(ctx, 16), dp(ctx, 20), dp(ctx, 8));
		GradientDrawable bg = new GradientDrawable();
		bg.setColor(surface);
		bg.setCornerRadius(dp(ctx, 28));
		root.setBackground(bg);

		// ── header: title + count + select all ──
		LinearLayout header = new LinearLayout(ctx);
		header.setOrientation(LinearLayout.HORIZONTAL);
		header.setGravity(Gravity.CENTER_VERTICAL);

		LinearLayout titles = new LinearLayout(ctx);
		titles.setOrientation(LinearLayout.VERTICAL);
		titles.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

		TextView title = new TextView(ctx);
		title.setText(StringResourceManager.a().a(ctx, R.string.ui_select_custom_blocks));
		title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
		title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
		title.setTextColor(onSurface);
		titles.addView(title);

		TextView count = new TextView(ctx);
		count.setText(blocks.size() + " block" + (blocks.size() == 1 ? "" : "s") + " · block DNA only");
		count.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
		count.setTextColor(onSurfaceVariant);
		count.setPadding(0, dp(ctx, 2), 0, 0);
		titles.addView(count);

		header.addView(titles);

		MaterialButton selectAll = new MaterialButton(ctx, null,
				android.R.attr.borderlessButtonStyle);
		selectAll.setText(StringResourceManager.a().a(ctx, R.string.ui_select_all));
		selectAll.setAllCaps(false);
		selectAll.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
		selectAll.setInsetTop(0);
		selectAll.setInsetBottom(0);
		selectAll.setMinHeight(0);
		selectAll.setMinimumHeight(0);
		selectAll.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				boolean anyUnselected = false;
				for (Block b : blocks) {
					if (!b.isSelected) {
						anyUnselected = true;
						break;
					}
				}
				blockUtils.toggleAllBlocksSelection(blocks, anyUnselected);
				adapter.notifyDataSetChanged();
			}
		});
		header.addView(selectAll);
		root.addView(header);

		// ── list ──
		RecyclerView list = new RecyclerView(ctx);
		LinearLayout.LayoutParams listParams = new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
		listParams.topMargin = dp(ctx, 12);
		list.setLayoutParams(listParams);
		list.setLayoutManager(new LinearLayoutManager(ctx));
		list.setClipToPadding(false);
		adapter = new BlocksAdapter(blocks);
		list.setAdapter(adapter);
		root.addView(list);

		// ── footer ──
		LinearLayout footer = new LinearLayout(ctx);
		footer.setOrientation(LinearLayout.HORIZONTAL);
		footer.setGravity(Gravity.END);
		footer.setPadding(0, dp(ctx, 8), 0, 0);

		MaterialButton cancel = new MaterialButton(ctx, null,
				android.R.attr.borderlessButtonStyle);
		cancel.setText(android.R.string.cancel);
		cancel.setAllCaps(false);
		cancel.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				dismiss();
			}
		});
		footer.addView(cancel);

		MaterialButton ok = new MaterialButton(ctx);
		ok.setText(android.R.string.ok);
		ok.setAllCaps(false);
		LinearLayout.LayoutParams okParams = new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
		okParams.leftMargin = dp(ctx, 8);
		ok.setLayoutParams(okParams);
		ok.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				List<Block> selected = blockUtils.getSelectedBlocks(blocks);
				if (selected.isEmpty()) {
					toastUtils.showShort("Please select at least one block.");
					return;
				}
				// Next step: which palette should these blocks go into? (palette.json)
				showPalettePicker(selected);
			}
		});
		footer.addView(ok);
		root.addView(footer);

		return root;
	}

	// ------------------------------------------------------------------
	// Data (unchanged behaviour, block DNA only)
	// ------------------------------------------------------------------

	private void loadBlocks() {
		blocks.clear();
		org.json.JSONArray used = CustomBlockStore.readUsed(sc_id);
		if (used.length() == 0) {
			toastUtils.showShort("No blocks found for this project.");
			return;
		}
		Set<String> blockIds = new HashSet<>();
		for (int i = 0; i < used.length(); i++) {
			JSONObject obj = used.optJSONObject(i);
			if (obj == null) continue;
			Block block = blockUtils.createBlockFromJson(obj);
			if (block.id.isEmpty() || blockIds.contains(block.id)) {
				block.id = blockUtils.generateUniqueId();
			}
			blockIds.add(block.id);
			block.name = blockUtils.getBlockName(block);
			block.isSelected = false;
			if (blockUtils.isValidBlock(block)) {
				blocks.add(block);
			}
		}
		if (blocks.isEmpty()) {
			toastUtils.showShort("No valid blocks found.");
		}
	}

	private JSONArray toEntries(List<Block> selectedBlocks) {
		JSONArray entries = new JSONArray();
		for (Block block : selectedBlocks) {
			try {
				JSONObject obj = new JSONObject();
				obj.put("id", block.id);
				obj.put("type", block.type);
				obj.put("views", block.views);
				obj.put("spec", block.views);
				obj.put("code", block.code);
				obj.put("color", block.color);
				obj.put("tty", block.tty);
				obj.put("name", block.name);
				entries.put(obj);
			} catch (Exception ignore) {
				// one bad entry must not stop the rest
			}
		}
		return entries;
	}

	private boolean importBlocks(List<Block> selectedBlocks) {
		try {
			return CustomBlockStore.upsertProjectBlocks(sc_id, toEntries(selectedBlocks)) > 0;
		} catch (Exception e) {
			toastUtils.showShort("Import error: " + e.getMessage());
			return false;
		}
	}

	/**
	 * Second step: pick the target palette from {@code palette.json}
	 * ({@code [{"color":"#FF9C27B0","name":"Floating New2"}, …]}) — the index in that array is the
	 * {@code palette} value written on each block.
	 */
	private void showPalettePicker(final List<Block> selected) {
		final JSONArray palettes = readPalettes();
		if (palettes.length() == 0) {
			// no palette.json → keep the old behaviour (default custom palette)
			finishImport(selected, -1, "Custom blocks");
			return;
		}

		Context ctx = requireContext();
		Dialog dialog = new Dialog(ctx);
		dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

		LinearLayout root = new LinearLayout(ctx);
		root.setOrientation(LinearLayout.VERTICAL);
		root.setPadding(dp(ctx, 20), dp(ctx, 16), dp(ctx, 20), dp(ctx, 12));
		GradientDrawable bg = new GradientDrawable();
		bg.setColor(MaterialColors.getColor(ctx,
				com.google.android.material.R.attr.colorSurfaceContainerHigh,
				Color.parseColor("#211F26")));
		bg.setCornerRadius(dp(ctx, 28));
		root.setBackground(bg);

		TextView title = new TextView(ctx);
		title.setText("Select palette");
		title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
		title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
		title.setTextColor(MaterialColors.getColor(ctx,
				com.google.android.material.R.attr.colorOnSurface, Color.parseColor("#E6E1E5")));
		root.addView(title);

		TextView hint = new TextView(ctx);
		hint.setText(selected.size() + " block(s) → choose where to add them");
		hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
		hint.setTextColor(MaterialColors.getColor(ctx,
				com.google.android.material.R.attr.colorOnSurfaceVariant, Color.parseColor("#CAC4D0")));
		hint.setPadding(0, dp(ctx, 2), 0, dp(ctx, 8));
		root.addView(hint);

		ScrollView scroll = new ScrollView(ctx);
		final RadioGroup group = new RadioGroup(ctx);
		group.setOrientation(RadioGroup.VERTICAL);
		int screenH = ctx.getResources().getDisplayMetrics().heightPixels;
		int listHeight = Math.min(dp(ctx, 320), (int) (screenH * 0.45f));
		group.setLayoutParams(new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, listHeight));

		for (int i = 0; i < palettes.length(); i++) {
			JSONObject palette = palettes.optJSONObject(i);
			if (palette == null) continue;
			group.addView(buildPaletteRow(ctx, i, palette));
		}
		scroll.addView(group);
		root.addView(scroll);

		// divider so the action row reads as a footer
		View divider = new View(ctx);
		LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 1));
		dividerParams.topMargin = dp(ctx, 8);
		divider.setLayoutParams(dividerParams);
		divider.setBackgroundColor(MaterialColors.getColor(ctx,
				com.google.android.material.R.attr.colorOutlineVariant, Color.parseColor("#44474F")));
		root.addView(divider);

		LinearLayout footer = new LinearLayout(ctx);
		footer.setOrientation(LinearLayout.HORIZONTAL);
		footer.setGravity(Gravity.CENTER_VERTICAL);
		footer.setPadding(0, dp(ctx, 10), 0, 0);

		MaterialButton cancel = new MaterialButton(ctx, null, android.R.attr.borderlessButtonStyle);
		cancel.setText("Cancel");
		cancel.setAllCaps(false);
		cancel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
		cancel.setInsetTop(0);
		cancel.setInsetBottom(0);
		cancel.setMinHeight(0);
		cancel.setMinimumHeight(0);
		cancel.setTextColor(MaterialColors.getColor(ctx,
				com.google.android.material.R.attr.colorPrimary, Color.parseColor("#A8C7FA")));
		cancel.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				dismiss();
			}
		});
		footer.addView(cancel);

		// spacer pushes Done to the end
		View spacer = new View(ctx);
		spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
		footer.addView(spacer);

		final Dialog picker = dialog;
		MaterialButton add = new MaterialButton(ctx);   // filled → always visible
		add.setText("Done");
		add.setAllCaps(false);
		add.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
		add.setInsetTop(0);
		add.setInsetBottom(0);
		add.setMinHeight(0);
		add.setMinimumHeight(0);
		add.setCornerRadius(dp(ctx, 20));
		LinearLayout.LayoutParams addParams = new LinearLayout.LayoutParams(
				dp(ctx, 112), dp(ctx, 44));
		add.setLayoutParams(addParams);
		add.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				int checked = group.getCheckedRadioButtonId();
				if (checked == -1) {
					toastUtils.showShort("Select a palette first.");
					return;
				}
				int arrayIndex = checked - 100;
				JSONObject palette = palettes.optJSONObject(arrayIndex);
				String name = palette == null ? "palette " + arrayIndex
						: palette.optString("name", "palette " + arrayIndex);
				// palette.json[0] is the first custom palette → index 9 in the editor
				int paletteValue = PALETTE_BASE + arrayIndex;
				picker.dismiss();
				finishImport(selected, paletteValue, name);
			}
		});
		footer.addView(add);
		root.addView(footer);

		dialog.setContentView(root);
		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
			dialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT,
					WindowManager.LayoutParams.WRAP_CONTENT);
		}
		dialog.show();
	}

	/** Where the palette list may live — first one that exists wins. */
	private static final String[] PALETTE_CANDIDATES = new String[] {
			"/storage/emulated/0/.blacklogics/resources/block/My Block/palette.json",
			"/storage/emulated/0/.blacklogics/resources/My Block/palette.json",
	};

	/**
	 * Reads {@code palette.json}: {@code [{"color":"#FF9C27B0","name":"Floating New2"}, …]}.
	 * Kept inside the dialog so this file works on its own (no store update needed).
	 */
	private String findPaletteJsonPath() {
		for (int i = 0; i < PALETTE_CANDIDATES.length; i++) {
			try {
				if (new java.io.File(PALETTE_CANDIDATES[i]).exists()) {
					return PALETTE_CANDIDATES[i];
				}
			} catch (Throwable ignore) {
			}
		}
		return null;
	}

	private JSONArray readPalettes() {
		JSONArray out = new JSONArray();
		try {
			String path = findPaletteJsonPath();
			if (path == null) return out;
			String raw = readFileText(path);
			if (raw == null || raw.trim().length() == 0) return out;
			JSONArray parsed = new JSONArray(raw.trim());
			for (int i = 0; i < parsed.length(); i++) {
				JSONObject o = parsed.optJSONObject(i);
				if (o != null) out.put(o);
			}
		} catch (Throwable ignore) {
		}
		return out;
	}

	private String readFileText(String path) {
		java.io.FileInputStream fis = null;
		try {
			java.io.File file = new java.io.File(path);
			fis = new java.io.FileInputStream(file);
			byte[] data = new byte[(int) file.length()];
			fis.read(data);
			return new String(data, "UTF-8");
		} catch (Exception e) {
			return "";
		} finally {
			if (fis != null) {
				try {
					fis.close();
				} catch (Exception ignore) {
				}
			}
		}
	}

	/** One palette row: colour dot + name + radio. */
	private View buildPaletteRow(Context ctx, int index, JSONObject palette) {
		LinearLayout row = new LinearLayout(ctx);
		row.setOrientation(LinearLayout.HORIZONTAL);
		row.setGravity(Gravity.CENTER_VERTICAL);
		row.setPadding(0, dp(ctx, 6), 0, dp(ctx, 6));

		android.widget.RadioButton radio = new android.widget.RadioButton(ctx);
		radio.setId(index + 100);
		row.addView(radio);

		View dot = new View(ctx);
		LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dp(ctx, 16), dp(ctx, 16));
		dotParams.leftMargin = dp(ctx, 4);
		dotParams.rightMargin = dp(ctx, 10);
		dot.setLayoutParams(dotParams);
		GradientDrawable dotBg = new GradientDrawable();
		dotBg.setShape(GradientDrawable.OVAL);
		dotBg.setColor(parseColor(palette.optString("color", ""),
				Color.parseColor("#9E9E9E")));
		dot.setBackground(dotBg);
		row.addView(dot);

		TextView name = new TextView(ctx);
		name.setText(palette.optString("name", "palette " + index));
		name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
		name.setTextColor(MaterialColors.getColor(ctx,
				com.google.android.material.R.attr.colorOnSurface, Color.parseColor("#E6E1E5")));
		name.setLayoutParams(new LinearLayout.LayoutParams(0,
				ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
		row.addView(name);

		final android.widget.RadioButton radioRef = radio;
		row.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				radioRef.setChecked(true);
			}
		});
		return row;
	}

	/** Saves to the project file, then adds the same blocks to the chosen palette. */
	private void finishImport(List<Block> selected, int paletteIndex, String paletteName) {
		JSONArray entries = toEntries(selected);
		if (entries.length() == 0) {
			toastUtils.showShort("Nothing to add.");
			return;
		}
		boolean savedToProject = importBlocks(selected);

		lastAddedCount = 0;
		int added = 0;
		String written = "";
		if (paletteIndex >= 0) {
			written = addToPaletteFiles(entries, paletteIndex);
			added = lastAddedCount;
		}

		String message;
		if (paletteIndex < 0) {
			message = savedToProject ? "Saved to project" : "Could not write the project file";
		} else if (added > 0) {
			message = added + " block(s) added to " + paletteName + " (palette " + paletteIndex + ")\n"
					+ written;
		} else {
			message = "Palette file not writable or blocks already there\n" + written;
		}
		toastUtils.showLong(message);

		if (listener != null) {
			listener.onBlocksSelected(selected);
		}
		dismiss();
	}

	/** Files the editor may read its custom blocks from. */
	private String[] blockJsonTargets() {
		java.util.LinkedHashSet<String> targets = new java.util.LinkedHashSet<String>();
		String palettePath = findPaletteJsonPath();
		if (palettePath != null) {
			int cut = palettePath.lastIndexOf('/');
			if (cut > 0) targets.add(palettePath.substring(0, cut) + "/block.json");
		}
		targets.add("/storage/emulated/0/.blacklogics/resources/block/My Block/block.json");
		return targets.toArray(new String[targets.size()]);
	}

	/** Writes the blocks into every candidate block.json; returns the paths that took them. */
	private String addToPaletteFiles(JSONArray entries, int paletteIndex) {
		StringBuilder ok = new StringBuilder();
		String[] targets = blockJsonTargets();
		for (int i = 0; i < targets.length; i++) {
			try {
				int added = appendToBlockJson(targets[i], entries, paletteIndex);
				if (added > 0) {
					if (ok.length() > 0) ok.append("\n");
					ok.append(targets[i]);
					if (added > lastAddedCount) lastAddedCount = added;
				}
			} catch (Throwable ignore) {
			}
		}
		return ok.toString();
	}

	private int lastAddedCount = 0;

	/** Merge into one block.json: skip duplicates by spec+name, set `palette`. */
	private int appendToBlockJson(String path, JSONArray entries, int paletteIndex) {
		JSONArray main = new JSONArray();
		try {
			String raw = readFileText(path);
			if (raw != null && raw.trim().length() > 0) {
				main = new JSONArray(raw.trim());
			}
		} catch (Throwable ignore) {
		}
		int added = 0;
		for (int i = 0; i < entries.length(); i++) {
			JSONObject src = entries.optJSONObject(i);
			if (src == null) continue;
			String spec = src.optString("views", src.optString("spec", ""));
			String name = src.optString("name", spec);
			boolean exists = false;
			for (int j = 0; j < main.length(); j++) {
				JSONObject o = main.optJSONObject(j);
				if (o == null) continue;
				String oSpec = o.optString("spec", o.optString("views", ""));
				if (spec.equals(oSpec) && name.equals(o.optString("name", ""))) {
					exists = true;
					break;
				}
			}
			if (exists) continue;
			try {
				JSONObject out = new JSONObject();
				out.put("code", src.optString("code", ""));
				out.put("type", src.optString("type", " "));
				out.put("spec", spec);
				out.put("name", name);
				out.put("palette", paletteIndex);
				out.put("color", colorToInt(src.optString("color", "")));
				main.put(out);
				added++;
			} catch (Exception ignore) {
			}
		}
		if (added > 0) {
			lastAddedCount = added;
			writeFileText(path, main.toString());
		}
		return added;
	}

	private int colorToInt(String color) {
		try {
			if (color != null && color.startsWith("#")) {
				return (int) Long.parseLong(color.substring(1), 16);
			}
		} catch (Throwable ignore) {
		}
		return 0;
	}

	private void writeFileText(String path, String content) {
		java.io.FileOutputStream fos = null;
		try {
			java.io.File file = new java.io.File(path);
			java.io.File dir = file.getParentFile();
			if (dir != null && !dir.exists()) dir.mkdirs();
			fos = new java.io.FileOutputStream(file);
			fos.write(content.getBytes("UTF-8"));
		} catch (Exception ignore) {
		} finally {
			if (fos != null) {
				try {
					fos.close();
				} catch (Exception ignore) {
				}
			}
		}
	}

	/** Kept for callers that pre-fill the project's custom blocks. */
	public boolean setCustomBlocks(List<Block> blocksToSave) {
		if (blocksToSave == null || blocksToSave.isEmpty()) {
			return false;
		}
		blocks.clear();
		blocks.addAll(blocksToSave);
		for (Block block : blocks) {
			block.name = blockUtils.getBlockName(block);
		}
		if (adapter != null) {
			adapter.notifyDataSetChanged();
		}
		return importBlocks(blocksToSave);
	}

	// ------------------------------------------------------------------
	// Block preview — drawn the way the logic editor draws a block
	// ------------------------------------------------------------------

	/**
	 * Builds the preview for one row. Always returns a detached view (or null): the logic-editor
	 * factory may return a block that is still attached to its own container.
	 */
	private View buildBlockPreview(Context ctx, Block block) {
		// 1) real block view from the logic editor's palette factory
		try {
			Class<?> factoryClass = Class.forName("com.nexusteam.internal.editor.logic.PaletteBlock");
			Object factory = factoryClass.getConstructor(Context.class).newInstance(ctx);
			Method create = factoryClass.getMethod("a", String.class, String.class, String.class);
			Object created = create.invoke(factory, block.views, block.type, block.code);
			if (created instanceof View) {
				View view = (View) created;
				view.setClickable(false);
				view.setFocusable(false);
				view.setOnTouchListener(null);
				detachFromParent(view);
				return view;
			}
		} catch (Throwable ignore) {
		}

		// 2) fallback chip that still looks like a block
		return buildFallbackChip(ctx, block);
	}

	private View buildFallbackChip(Context ctx, Block block) {
		int color = parseColor(block.color, MaterialColors.getColor(ctx,
				com.google.android.material.R.attr.colorSecondaryContainer,
				Color.parseColor("#4A4458")));
		TextView chip = new TextView(ctx);
		chip.setText(block.name);
		chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
		chip.setTextColor(Color.WHITE);
		chip.setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 10), dp(ctx, 6));
		GradientDrawable bg = new GradientDrawable();
		bg.setColor(color);
		bg.setCornerRadius(dp(ctx, 8));
		chip.setBackground(bg);
		return chip;
	}

	/** Removes `view` from whatever container still holds it. */
	private void detachFromParent(View view) {
		if (view == null) return;
		try {
			android.view.ViewParent parent = view.getParent();
			if (parent instanceof ViewGroup) {
				((ViewGroup) parent).removeView(view);
			}
		} catch (Throwable ignore) {
		}
	}

	private int parseColor(String value, int fallback) {
		try {
			if (value != null && value.startsWith("#")) {
				return Color.parseColor(value);
			}
		} catch (Throwable ignore) {
		}
		return fallback;
	}

	private int dp(Context ctx, float value) {
		return (int) (value * ctx.getResources().getDisplayMetrics().density + 0.5f);
	}

	// ------------------------------------------------------------------
	// Adapter
	// ------------------------------------------------------------------

	private class BlocksAdapter extends RecyclerView.Adapter<BlocksAdapter.ViewHolder> {

		private final List<Block> items;

		BlocksAdapter(List<Block> items) {
			this.items = items;
		}

		@NonNull
		@Override
		public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
			Context ctx = parent.getContext();
			MaterialCardView card = new MaterialCardView(ctx);
			card.setCardBackgroundColor(MaterialColors.getColor(ctx,
					com.google.android.material.R.attr.colorSurfaceContainer,
					Color.parseColor("#211F26")));
			card.setRadius(dp(ctx, 16));
			card.setCardElevation(0f);
			card.setStrokeWidth(0);
			RecyclerView.LayoutParams params = new RecyclerView.LayoutParams(
					ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
			params.bottomMargin = dp(ctx, 8);
			card.setLayoutParams(params);

			LinearLayout row = new LinearLayout(ctx);
			row.setOrientation(LinearLayout.HORIZONTAL);
			row.setGravity(Gravity.CENTER_VERTICAL);
			row.setPadding(dp(ctx, 8), dp(ctx, 10), dp(ctx, 12), dp(ctx, 10));

			MaterialCheckBox box = new MaterialCheckBox(ctx);
			row.addView(box);

			LinearLayout column = new LinearLayout(ctx);
			column.setOrientation(LinearLayout.VERTICAL);
			column.setLayoutParams(new LinearLayout.LayoutParams(0,
					ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

			LinearLayout previewHolder = new LinearLayout(ctx);
			previewHolder.setOrientation(LinearLayout.HORIZONTAL);
			column.addView(previewHolder);

			TextView info = new TextView(ctx);
			info.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
			info.setTextColor(MaterialColors.getColor(ctx,
					com.google.android.material.R.attr.colorOnSurfaceVariant,
					Color.parseColor("#CAC4D0")));
			info.setPadding(0, dp(ctx, 4), 0, 0);
			info.setSingleLine(true);
			info.setEllipsize(TextUtils.TruncateAt.END);
			column.addView(info);

			row.addView(column);
			card.addView(row);
			return new ViewHolder(card, box, previewHolder, info);
		}

		@Override
		public void onBindViewHolder(@NonNull final ViewHolder holder, int position) {
			final Block block = items.get(position);
			Context ctx = holder.itemView.getContext();

			// RecyclerView reuses holders, and the logic-editor factory may hand back a view that
			// is still attached to its own parent — detach before adding or Android throws
			// "The specified child already has a parent".
			holder.previewHolder.removeAllViews();
			View preview = null;
			try {
				preview = buildBlockPreview(ctx, block);
			} catch (Throwable ignore) {
			}
			if (preview != null) {
				detachFromParent(preview);
				try {
					holder.previewHolder.addView(preview);
				} catch (Throwable t) {
					holder.previewHolder.removeAllViews();
					holder.previewHolder.addView(buildFallbackChip(ctx, block));
				}
			} else {
				holder.previewHolder.addView(buildFallbackChip(ctx, block));
			}

			String type = block.type == null || block.type.length() == 0 ? "block" : block.type;
			holder.info.setText(block.name + "  ·  " + type
					+ (block.tty != null && block.tty.length() > 0 ? "  ·  " + block.tty : ""));

			holder.checkBox.setOnCheckedChangeListener(null);
			holder.checkBox.setChecked(block.isSelected);
			holder.checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
				@Override
				public void onCheckedChanged(CompoundButton button, boolean isChecked) {
					block.isSelected = isChecked;
				}
			});
			holder.itemView.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View view) {
					holder.checkBox.setChecked(!holder.checkBox.isChecked());
				}
			});
		}

		@Override
		public int getItemCount() {
			return items.size();
		}

		class ViewHolder extends RecyclerView.ViewHolder {
			final CheckBox checkBox;
			final LinearLayout previewHolder;
			final TextView info;

			ViewHolder(@NonNull View itemView, CheckBox checkBox, LinearLayout previewHolder,
					TextView info) {
				super(itemView);
				this.checkBox = checkBox;
				this.previewHolder = previewHolder;
				this.info = info;
			}
		}
	}

	// ------------------------------------------------------------------
	// Helpers (same names as before)
	// ------------------------------------------------------------------

			private static class BlockUtils {
		Block createBlockFromJson(JSONObject obj) {
			Block block = new Block();
			block.id = obj.optString("id", "");
			block.type = obj.optString("type", "unknown");
			block.views = obj.optString("views", obj.optString("spec", ""));
			block.code = obj.optString("code", "");
			block.color = obj.optString("color", "#2196F3");
			block.tty = obj.optString("tty", "");
			return block;
		}

		String generateUniqueId() {
			return "blk_" + UUID.randomUUID().toString();
		}

		boolean isValidBlock(Block block) {
			return block != null && !"unknown".equals(block.type) && block.name != null
					&& block.name.length() > 0;
		}

		List<Block> getSelectedBlocks(List<Block> blocks) {
			List<Block> selected = new ArrayList<>();
			for (Block block : blocks) {
				if (block.isSelected) {
					selected.add(block);
				}
			}
			return selected;
		}

		void toggleAllBlocksSelection(List<Block> blocks, boolean select) {
			for (Block block : blocks) {
				block.isSelected = select;
			}
		}

		String getBlockName(Block block) {
			if (block.views != null && block.views.trim().length() > 0) {
				StringBuilder out = new StringBuilder();
				for (String part : block.views.trim().split(" ")) {
					if (part.length() == 0 || part.charAt(0) == '%') {
						continue;
					}
					if (out.length() > 0) {
						out.append(' ');
					}
					out.append(part);
				}
				if (out.length() > 0) {
					return out.toString();
				}
			}
			if (block.type != null && block.type.length() > 0) {
				return block.type;
			}
			return "Block";
		}
	}

	private static class ToastUtils {
		private final Context context;

		ToastUtils(Context context) {
			this.context = context;
		}

		void showShort(String message) {
			Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
		}

		void showLong(String message) {
			Toast.makeText(context, message, Toast.LENGTH_LONG).show();
		}
	}

	/** Unchanged model: the block's DNA only. */
	public static class Block {
		public String id;
		public String type;
		public String views;
		public String code;
		public String color;
		public String tty;
		public String name = "";
		public boolean isSelected;
	}
}
