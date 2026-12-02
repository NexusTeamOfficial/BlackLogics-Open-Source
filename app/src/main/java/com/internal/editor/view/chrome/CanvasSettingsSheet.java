package com.nexusteam.internal.editor.view.chrome;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;

/**
 * The Canvas popup — device preview, orientation, preview size, overlays and gestures in one place.
 *
 * <p>v7: ye popup <b>DesignActivity ke ⋮ menu</b> se khulta hai ("Canvas &amp; device"). Canvas ke
 * upar koi bar nahi hai, isliye design ko poori height milti hai. Pehle wala "Build" tab hata diya
 * gaya — build ke apne tools pehle se ⋮ → "Build Settings" me hain, unhe do jagah rakhna hi galat
 * tha.</p>
 *
 * <p>Sab kuch live apply hota hai (popup ke peeche canvas dikhta hai) aur turant save hota hai —
 * koi Apply / Cancel nahi. Switches Material 3 ke {@link MaterialSwitch} hain.</p>
 */
public class CanvasSettingsSheet {

	/** Shown at the bottom of the sheet so a stale copy is obvious. */
	public static final String VERSION = "Canvas chrome v39 · 26 Nov 2026 · modern back press";

	private final Context context;
	private final CanvasChrome chrome;
	private final View anchor;
	private final CanvasUiSpec spec;

	private CanvasSettings draft;
	private BottomSheetDialog dialog;

	private LinearLayout deviceGrid;
	private LinearLayout orientationRow;
	private LinearLayout fitRow;
	private LinearLayout gridStepRow;
	private MaterialSwitch blueprintSwitch;
	private MaterialSwitch idsSwitch;
	private MaterialSwitch gridSwitch;
	private MaterialSwitch rulersSwitch;
	private MaterialSwitch sizeSwitch;
	private MaterialSwitch spacingSwitch;
	private MaterialSwitch touchCheckSwitch;
	private MaterialSwitch wrapChipSwitch;
	private MaterialSwitch safeSwitch;
	private MaterialSwitch touchZoomSwitch;
	private MaterialSwitch nightSwitch;
	private MaterialSwitch animateSwitch;

	public CanvasSettingsSheet(Context context, CanvasChrome chrome, View anchor) {
		this.context = context;
		this.chrome = chrome;
		this.anchor = anchor;
		this.draft = chrome.getSettings().copy();
		this.spec = measureSpec();
	}

	private CanvasUiSpec measureSpec() {
		View root = anchor != null ? anchor.getRootView() : null;
		int widthPx = root != null ? root.getWidth() : 0;
		int heightPx = root != null ? root.getHeight() : 0;
		if (widthPx <= 0 || heightPx <= 0) {
			android.util.DisplayMetrics metrics = context.getResources().getDisplayMetrics();
			widthPx = metrics.widthPixels;
			heightPx = metrics.heightPixels;
		}
		return CanvasUiSpec.ofPixels(widthPx, heightPx, ChromeTheme.density(context));
	}

	// ---------------------------------------------------------------- show

	public void show() {
		dialog = new BottomSheetDialog(context);
		LinearLayout root = new LinearLayout(context);
		root.setOrientation(LinearLayout.VERTICAL);
		root.setBackgroundColor(ChromeTheme.surface(context));

		root.addView(dragHandle(), new LinearLayout.LayoutParams(dp(36), dp(4)));

		LinearLayout header = new LinearLayout(context);
		header.setOrientation(LinearLayout.HORIZONTAL);
		header.setGravity(Gravity.CENTER_VERTICAL);
		header.setPadding(dp(20), dp(8), dp(8), dp(2));
		TextView title = new TextView(context);
		title.setText(ChromeStrings.canvas());
		title.setTextSize(TypedValue.COMPLEX_UNIT_SP, spec.titleSp());
		title.setTextColor(ChromeTheme.onSurface(context));
		header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
		TextView done = new TextView(context);
		done.setText(ChromeStrings.done());
		done.setTextSize(TypedValue.COMPLEX_UNIT_SP, spec.bodySp());
		done.setTextColor(ChromeTheme.primary(context));
		done.setContentDescription(ChromeStrings.close());
		done.setPadding(dp(14), dp(12), dp(14), dp(12));
		done.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				dismiss();
			}
		});
		header.addView(done);
		root.addView(header, new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

		final ScrollView scroll = new ScrollView(context);
		scroll.setFillViewport(false);
		scroll.setClipToPadding(false);
		LinearLayout content = new LinearLayout(context);
		content.setOrientation(LinearLayout.VERTICAL);
		content.setPadding(dp(20), 0, dp(20), dp(16));
		buildContent(content);

		TextView stamp = new TextView(context);
		stamp.setText(VERSION);
		stamp.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
		stamp.setTextColor(ChromeTheme.onSurfaceVariant(context));
		stamp.setAlpha(0.7f);
		stamp.setPadding(0, dp(20), 0, dp(4));
		content.addView(stamp);

		scroll.addView(content, new ScrollView.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
		root.addView(scroll, new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

		dialog.setContentView(root);
		dialog.show();

		int maxPx = Math.round(context.getResources().getDisplayMetrics().heightPixels
				* spec.sheetMaxHeightFraction());
		capHeight(scroll, content, maxPx);
		refreshUi();
	}

	public void dismiss() {
		try {
			if (dialog != null) dialog.dismiss();
		} catch (Throwable ignored) {
		}
		dialog = null;
	}

	/** Content jitna hai utni hi sheet — chhoti list par badi khaali sheet nahi banti. */
	private void capHeight(final ScrollView scroll, final View content, final int maxPx) {
		scroll.post(new Runnable() {
			@Override
			public void run() {
				int contentHeight = content.getHeight();
				if (contentHeight <= 0) return;
				int target = Math.min(contentHeight, maxPx);
				ViewGroup.LayoutParams params = scroll.getLayoutParams();
				if (params != null && params.height != target) {
					params.height = target;
					scroll.setLayoutParams(params);
				}
			}
		});
	}

	// ---------------------------------------------------------------- content

	private void buildContent(LinearLayout parent) {
		addSectionHeader(parent, ChromeStrings.devicePreview(), ChromeStrings.devicePreviewHint());
		deviceGrid = new LinearLayout(context);
		deviceGrid.setOrientation(LinearLayout.VERTICAL);
		parent.addView(deviceGrid);

		addSectionHeader(parent, ChromeStrings.orientation(), ChromeStrings.rotateHint());
		orientationRow = new LinearLayout(context);
		orientationRow.setOrientation(LinearLayout.HORIZONTAL);
		parent.addView(orientationRow);

		addSectionHeader(parent, ChromeStrings.previewScale(), ChromeStrings.previewScaleHint());
		fitRow = new LinearLayout(context);
		fitRow.setOrientation(LinearLayout.HORIZONTAL);
		parent.addView(fitRow);

		addSectionHeader(parent, ChromeStrings.previewLook(), ChromeStrings.previewLookHint());
		nightSwitch = addSwitchRow(parent, ChromeStrings.nightPreview(),
				ChromeStrings.nightPreviewHint(), draft.nightPreview,
				new CompoundButton.OnCheckedChangeListener() {
					@Override
					public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
						draft.nightPreview = isChecked;
						applyDraft();
					}
				});

		animateSwitch = addSwitchRow(parent, ChromeStrings.animatePreview(),
				ChromeStrings.animatePreviewHint(), draft.animatePreview,
				new CompoundButton.OnCheckedChangeListener() {
					@Override
					public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
						draft.animatePreview = isChecked;
						applyDraft();
					}
				});

		parent.addView(actionRow(ChromeGlyphView.GLYPH_PLAY, ChromeStrings.playAnimation(),
				ChromeStrings.playAnimationHint(), new View.OnClickListener() {
					@Override
					public void onClick(View v) {
						// sheet pehle band, warna animation uske peeche chhup jaati hai
						dismiss();
						if (chrome.listenerForSheet() != null) {
							chrome.listenerForSheet().onPlayAnimation();
						}
					}
				}));

		addSectionHeader(parent, ChromeStrings.overlays(), ChromeStrings.overlaysHint());
		blueprintSwitch = addSwitchRow(parent, ChromeStrings.blueprint(),
				ChromeStrings.blueprintHint(), draft.blueprint,
				new CompoundButton.OnCheckedChangeListener() {
					@Override
					public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
						draft.blueprint = isChecked;
						applyDraft();
					}
				});

		idsSwitch = addSwitchRow(parent, ChromeStrings.showIds(), ChromeStrings.showIdsHint(),
				draft.showIds, new CompoundButton.OnCheckedChangeListener() {
					@Override
					public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
						draft.showIds = isChecked;
						applyDraft();
					}
				});

		gridSwitch = addSwitchRow(parent, ChromeStrings.grid(), ChromeStrings.gridHint(),
				draft.grid, new CompoundButton.OnCheckedChangeListener() {
					@Override
					public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
						draft.grid = isChecked;
						applyDraft();
					}
				});

		gridStepRow = new LinearLayout(context);
		gridStepRow.setOrientation(LinearLayout.HORIZONTAL);
		gridStepRow.setPadding(0, 0, 0, dp(6));
		parent.addView(gridStepRow);

		rulersSwitch = addSwitchRow(parent, ChromeStrings.rulers(), ChromeStrings.rulersHint(),
				draft.rulers, new CompoundButton.OnCheckedChangeListener() {
					@Override
					public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
						draft.rulers = isChecked;
						applyDraft();
					}
				});

		safeSwitch = addSwitchRow(parent, ChromeStrings.safeArea(), ChromeStrings.safeAreaHint(),
				draft.safeArea, new CompoundButton.OnCheckedChangeListener() {
					@Override
					public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
						draft.safeArea = isChecked;
						applyDraft();
					}
				});

		addSectionHeader(parent, ChromeStrings.measure(), ChromeStrings.measureHint());
		sizeSwitch = addSwitchRow(parent, ChromeStrings.sizeLabels(), ChromeStrings.sizeLabelsHint(),
				draft.sizeLabels, new CompoundButton.OnCheckedChangeListener() {
					@Override
					public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
						draft.sizeLabels = isChecked;
						applyDraft();
					}
				});

		spacingSwitch = addSwitchRow(parent, ChromeStrings.spacing(), ChromeStrings.spacingHint(),
				draft.spacing, new CompoundButton.OnCheckedChangeListener() {
					@Override
					public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
						draft.spacing = isChecked;
						applyDraft();
					}
				});

		touchCheckSwitch = addSwitchRow(parent, ChromeStrings.touchCheck(), ChromeStrings.touchCheckHint(),
				draft.touchCheck, new CompoundButton.OnCheckedChangeListener() {
					@Override
					public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
						draft.touchCheck = isChecked;
						applyDraft();
					}
				});

		addSectionHeader(parent, ChromeStrings.selectionTools(), ChromeStrings.selectionToolsHint());
		wrapChipSwitch = addSwitchRow(parent, ChromeStrings.wrapChipRow(), ChromeStrings.wrapChipRowHint(),
				draft.wrapChip, new CompoundButton.OnCheckedChangeListener() {
					@Override
					public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
						draft.wrapChip = isChecked;
						applyDraft();
					}
				});

		addSectionHeader(parent, ChromeStrings.gestures(), ChromeStrings.gesturesHint());
		touchZoomSwitch = addSwitchRow(parent, ChromeStrings.touchZoom(),
				ChromeStrings.touchZoomHint(), draft.touchZoom,
				new CompoundButton.OnCheckedChangeListener() {
					@Override
					public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
						draft.touchZoom = isChecked;
						applyDraft();
					}
				});

		// bar hata hai, isliye "wapas fit" ka ek raasta yahan chahiye (mouse wheel se zoom karne par)
		parent.addView(actionRow(ChromeGlyphView.GLYPH_FIT, ChromeStrings.fitToScreen(),
				ChromeStrings.fitHint(), new View.OnClickListener() {
					@Override
					public void onClick(View v) {
						if (chrome.listenerForSheet() != null) {
							chrome.listenerForSheet().onFitRequested();
						}
					}
				}));

		parent.addView(actionRow(ChromeGlyphView.GLYPH_LAYERS, ChromeStrings.resetCanvas(),
				ChromeStrings.resetCanvasHint(), new View.OnClickListener() {
					@Override
					public void onClick(View v) {
						draft = chrome.getSettings().resetOptions();
						applyDraft();
						toast(ChromeStrings.canvasReset());
					}
				}));
	}

	// ---------------------------------------------------------------- device grid

	private void rebuildDeviceGrid() {
		if (deviceGrid == null) return;
		deviceGrid.removeAllViews();
		CanvasDeviceProfile[] presets = CanvasDeviceProfile.all();
		int columns = Math.max(2, spec.deviceGridColumns());
		LinearLayout row = null;
		int inRow = 0;
		for (int i = 0; i < presets.length; i++) {
			if (row == null || inRow == columns) {
				row = gridRow();
				deviceGrid.addView(row);
				inRow = 0;
			}
			row.addView(deviceCell(presets[i]));
			inRow++;
		}
		if (row == null || inRow == columns) {
			row = gridRow();
			deviceGrid.addView(row);
		}
		row.addView(customCell());
	}

	private LinearLayout gridRow() {
		LinearLayout row = new LinearLayout(context);
		row.setOrientation(LinearLayout.HORIZONTAL);
		return row;
	}

	private View deviceCell(final CanvasDeviceProfile profile) {
		boolean selected = !profile.isCustom() && isSelected(profile);
		LinearLayout cell = cell(selected);
		ChromeGlyphView glyph = new ChromeGlyphView(context);
		glyph.setGlyph(ChromeGlyphView.forKind(profile.kind()));
		glyph.setGlyphColor(selected ? ChromeTheme.onSecondaryContainer(context)
				: ChromeTheme.onSurfaceVariant(context));
		cell.addView(glyph, new LinearLayout.LayoutParams(dp(22), dp(22)));

		cell.addView(cellName(profile.shortLabel(ChromeStrings.hindi()), selected));
		cell.addView(cellSize(profile.isAuto() ? ChromeStrings.t("यह डिवाइस", "this device")
				: profile.widthDp() + " × " + profile.heightDp()));

		cell.setContentDescription(profile.label(ChromeStrings.hindi()) + ", "
				+ (selected ? ChromeStrings.selected() : ""));
		cell.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				draft.withProfile(profile);
				applyDraft();
			}
		});
		return cell;
	}

	private View customCell() {
		boolean selected = draft.isCustomFrame();
		LinearLayout cell = cell(selected);
		ChromeGlyphView glyph = new ChromeGlyphView(context);
		glyph.setGlyph(ChromeGlyphView.GLYPH_GEAR);
		glyph.setGlyphColor(selected ? ChromeTheme.onSecondaryContainer(context)
				: ChromeTheme.onSurfaceVariant(context));
		cell.addView(glyph, new LinearLayout.LayoutParams(dp(22), dp(22)));
		cell.addView(cellName(ChromeStrings.customSize(), selected));
		cell.addView(cellSize(draft.customWidthDp + " × " + draft.customHeightDp));
		cell.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				showCustomSizeDialog();
			}
		});
		return cell;
	}

	private LinearLayout cell(boolean selected) {
		LinearLayout cell = new LinearLayout(context);
		cell.setOrientation(LinearLayout.VERTICAL);
		cell.setGravity(Gravity.CENTER);
		cell.setPadding(dp(6), dp(8), dp(6), dp(8));
		cell.setClickable(true);
		cell.setFocusable(true);
		cell.setBackground(selected
				? ChromeTheme.pill(context, com.google.android.material.R.attr.colorSecondaryContainer,
						0, 14f)
				: ChromeTheme.pill(context, com.google.android.material.R.attr.colorSurfaceContainerHigh,
						com.google.android.material.R.attr.colorOutlineVariant, 14f));
		LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(84), 1f);
		params.leftMargin = dp(3);
		params.rightMargin = dp(3);
		params.bottomMargin = dp(6);
		cell.setLayoutParams(params);
		return cell;
	}

	private TextView cellName(String text, boolean selected) {
		TextView name = new TextView(context);
		name.setText(text);
		name.setTextSize(TypedValue.COMPLEX_UNIT_SP, spec.captionSp());
		name.setTextColor(selected ? ChromeTheme.onSecondaryContainer(context)
				: ChromeTheme.onSurface(context));
		name.setGravity(Gravity.CENTER);
		name.setSingleLine(true);
		name.setEllipsize(android.text.TextUtils.TruncateAt.END);
		LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
		params.topMargin = dp(4);
		name.setLayoutParams(params);
		return name;
	}

	private TextView cellSize(String text) {
		TextView size = new TextView(context);
		size.setText(text);
		size.setTextSize(TypedValue.COMPLEX_UNIT_SP, spec.captionSp() - 1f);
		size.setTextColor(ChromeTheme.onSurfaceVariant(context));
		size.setGravity(Gravity.CENTER);
		size.setSingleLine(true);
		size.setEllipsize(android.text.TextUtils.TruncateAt.END);
		return size;
	}

	private boolean isSelected(CanvasDeviceProfile profile) {
		if (profile == null) return false;
		return profile.persistId().equals(draft.profile().persistId());
	}

	// ---------------------------------------------------------------- segmented rows

	private void rebuildOrientation() {
		if (orientationRow == null) return;
		orientationRow.removeAllViews();
		final boolean landscape = draft.isLandscape();
		orientationRow.addView(segment(ChromeStrings.portrait(), !landscape,
				new View.OnClickListener() {
					@Override
					public void onClick(View v) {
						draft.withLandscape(false);
						applyDraft();
					}
				}));
		orientationRow.addView(segment(ChromeStrings.landscapeLabel(), landscape,
				new View.OnClickListener() {
					@Override
					public void onClick(View v) {
						draft.withLandscape(true);
						applyDraft();
					}
				}));
	}

	private void rebuildFitRow() {
		if (fitRow == null) return;
		fitRow.removeAllViews();
		fitRow.addView(segment(ChromeStrings.fit(), draft.fitMode == CanvasSettings.FIT_MODE_FIT,
				new View.OnClickListener() {
					@Override
					public void onClick(View v) {
						draft.fitMode = CanvasSettings.FIT_MODE_FIT;
						applyDraft();
					}
				}));
		fitRow.addView(segment(ChromeStrings.readable(),
				draft.fitMode == CanvasSettings.FIT_MODE_READABLE,
				new View.OnClickListener() {
					@Override
					public void onClick(View v) {
						draft.fitMode = CanvasSettings.FIT_MODE_READABLE;
						applyDraft();
					}
				}));
	}

	private void rebuildGridStep() {
		if (gridStepRow == null) return;
		gridStepRow.removeAllViews();
		final int[] steps = new int[]{4, 8, 16};
		for (int i = 0; i < steps.length; i++) {
			final int step = steps[i];
			TextView chip = segment(step + " dp", draft.gridStepDp == step,
					new View.OnClickListener() {
						@Override
						public void onClick(View v) {
							draft.gridStepDp = step;
							draft.grid = true;
							applyDraft();
						}
					});
			chip.setEnabled(draft.grid);
			chip.setAlpha(draft.grid ? 1f : 0.45f);
			gridStepRow.addView(chip);
		}
	}

	private TextView segment(String label, boolean selected, View.OnClickListener listener) {
		TextView view = new TextView(context);
		view.setText(label);
		view.setGravity(Gravity.CENTER);
		view.setTextSize(TypedValue.COMPLEX_UNIT_SP, spec.bodySp());
		view.setTextColor(selected ? ChromeTheme.onSecondaryContainer(context)
				: ChromeTheme.onSurfaceVariant(context));
		view.setBackground(selected
				? ChromeTheme.pill(context, com.google.android.material.R.attr.colorSecondaryContainer,
						0, 14f)
				: ChromeTheme.pill(context, com.google.android.material.R.attr.colorSurfaceContainerHigh,
						com.google.android.material.R.attr.colorOutlineVariant, 14f));
		view.setClickable(true);
		view.setFocusable(true);
		view.setOnClickListener(listener);
		LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
				dp(spec.chipHeightDp()), 1f);
		params.leftMargin = dp(3);
		params.rightMargin = dp(3);
		params.topMargin = dp(4);
		view.setLayoutParams(params);
		return view;
	}

	// ---------------------------------------------------------------- rows

	private void addSectionHeader(LinearLayout parent, String title, String hint) {
		if (parent.getChildCount() > 0) {
			View divider = new View(context);
			divider.setBackgroundColor(ChromeTheme.outlineVariant(context));
			LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
					ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1)));
			dividerParams.topMargin = dp(spec.sectionGapDp());
			parent.addView(divider, dividerParams);
		}
		TextView header = new TextView(context);
		header.setText(title);
		header.setTextSize(TypedValue.COMPLEX_UNIT_SP, spec.bodySp() + 1f);
		header.setTextColor(ChromeTheme.primary(context));
		header.setPadding(0, parent.getChildCount() > 1 ? dp(10) : dp(6), 0, dp(2));
		parent.addView(header);

		if (hint != null && hint.length() > 0) {
			TextView sub = new TextView(context);
			sub.setText(hint);
			sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, spec.captionSp());
			sub.setTextColor(ChromeTheme.onSurfaceVariant(context));
			sub.setPadding(0, 0, 0, dp(6));
			parent.addView(sub);
		}
	}

	/** Material 3 switch — pehle SwitchCompat tha, ab poore editor me ek hi tarah ka switch. */
	private MaterialSwitch addSwitchRow(LinearLayout parent, String title, String hint,
			boolean checked, CompoundButton.OnCheckedChangeListener listener) {
		LinearLayout row = new LinearLayout(context);
		row.setOrientation(LinearLayout.HORIZONTAL);
		row.setGravity(Gravity.CENTER_VERTICAL);
		row.setMinimumHeight(dp(spec.touchTargetDp()));
		row.setPadding(0, dp(8), 0, dp(8));

		LinearLayout texts = new LinearLayout(context);
		texts.setOrientation(LinearLayout.VERTICAL);
		TextView name = new TextView(context);
		name.setText(title);
		name.setTextSize(TypedValue.COMPLEX_UNIT_SP, spec.bodySp());
		name.setTextColor(ChromeTheme.onSurface(context));
		texts.addView(name);
		TextView sub = new TextView(context);
		sub.setText(hint);
		sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, spec.captionSp());
		sub.setTextColor(ChromeTheme.onSurfaceVariant(context));
		sub.setMaxLines(2);
		sub.setEllipsize(android.text.TextUtils.TruncateAt.END);
		texts.addView(sub);
		row.addView(texts, new LinearLayout.LayoutParams(0,
				ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

		MaterialSwitch toggle = new MaterialSwitch(context);
		toggle.setChecked(checked);
		toggle.setContentDescription(title);
		toggle.setOnCheckedChangeListener(listener);
		LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
		toggleParams.leftMargin = dp(12);
		row.addView(toggle, toggleParams);

		parent.addView(row);
		return toggle;
	}

	private LinearLayout actionRow(int glyph, String title, String hint,
			View.OnClickListener listener) {
		LinearLayout row = new LinearLayout(context);
		row.setOrientation(LinearLayout.HORIZONTAL);
		row.setGravity(Gravity.CENTER_VERTICAL);
		row.setMinimumHeight(dp(56));
		row.setPadding(dp(14), dp(12), dp(14), dp(12));
		row.setClickable(true);
		row.setFocusable(true);
		row.setBackground(ChromeTheme.pill(context,
				com.google.android.material.R.attr.colorSurfaceContainerHigh,
				com.google.android.material.R.attr.colorOutlineVariant, 14f));
		row.setOnClickListener(listener);

		ChromeGlyphView icon = new ChromeGlyphView(context);
		icon.setGlyph(glyph);
		icon.setGlyphColor(ChromeTheme.onSurface(context));
		row.addView(icon, new LinearLayout.LayoutParams(dp(20), dp(20)));

		LinearLayout texts = new LinearLayout(context);
		texts.setOrientation(LinearLayout.VERTICAL);
		TextView name = new TextView(context);
		name.setText(title);
		name.setTextSize(TypedValue.COMPLEX_UNIT_SP, spec.bodySp());
		name.setTextColor(ChromeTheme.onSurface(context));
		texts.addView(name);
		TextView sub = new TextView(context);
		sub.setText(hint);
		sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, spec.captionSp());
		sub.setTextColor(ChromeTheme.onSurfaceVariant(context));
		sub.setMaxLines(1);
		sub.setEllipsize(android.text.TextUtils.TruncateAt.END);
		texts.addView(sub);
		LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0,
				ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
		textParams.leftMargin = dp(12);
		row.addView(texts, textParams);

		LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
		params.topMargin = dp(12);
		row.setLayoutParams(params);
		return row;
	}

	private View dragHandle() {
		View handle = new View(context);
		GradientDrawable drawable = new GradientDrawable();
		drawable.setCornerRadius(dp(2));
		drawable.setColor(ChromeTheme.outlineVariant(context));
		handle.setBackground(drawable);
		LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(36), dp(4));
		params.gravity = Gravity.CENTER_HORIZONTAL;
		params.topMargin = dp(8);
		params.bottomMargin = dp(4);
		handle.setLayoutParams(params);
		return handle;
	}

	// ---------------------------------------------------------------- dialogs

	private void showCustomSizeDialog() {
		LinearLayout content = new LinearLayout(context);
		content.setOrientation(LinearLayout.VERTICAL);
		content.setPadding(dp(20), dp(8), dp(20), 0);

		final EditText width = new EditText(context);
		width.setInputType(InputType.TYPE_CLASS_NUMBER);
		width.setHint(ChromeStrings.customWidth());
		width.setText(String.valueOf(draft.customWidthDp));
		width.setSingleLine(true);
		content.addView(width);

		final EditText height = new EditText(context);
		height.setInputType(InputType.TYPE_CLASS_NUMBER);
		height.setHint(ChromeStrings.customHeight());
		height.setText(String.valueOf(draft.customHeightDp));
		height.setSingleLine(true);
		content.addView(height);

		new MaterialAlertDialogBuilder(context)
				.setTitle(ChromeStrings.customSize())
				.setView(content)
				.setNegativeButton(ChromeStrings.cancel(), null)
				.setPositiveButton(ChromeStrings.apply(),
						new android.content.DialogInterface.OnClickListener() {
							@Override
							public void onClick(android.content.DialogInterface d, int which) {
								draft.withProfile(CanvasDeviceProfile.custom(
										readNumber(width.getText().toString(), draft.customWidthDp),
										readNumber(height.getText().toString(), draft.customHeightDp)));
								applyDraft();
							}
						})
				.show();
	}

	private int readNumber(String value, int fallback) {
		try {
			return Integer.parseInt(value.trim());
		} catch (Throwable ignored) {
			return fallback;
		}
	}

	private void toast(String message) {
		try {
			android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show();
		} catch (Throwable ignored) {
		}
	}

	// ---------------------------------------------------------------- apply

	private void applyDraft() {
		chrome.apply(draft, true);
		refreshUi();
	}

	private void refreshUi() {
		rebuildDeviceGrid();
		rebuildOrientation();
		rebuildFitRow();
		rebuildGridStep();
		setSwitch(blueprintSwitch, draft.blueprint);
		setSwitch(idsSwitch, draft.showIds);
		setSwitch(gridSwitch, draft.grid);
		setSwitch(rulersSwitch, draft.rulers);
		setSwitch(safeSwitch, draft.safeArea);
		setSwitch(sizeSwitch, draft.sizeLabels);
		setSwitch(spacingSwitch, draft.spacing);
		setSwitch(touchCheckSwitch, draft.touchCheck);
		setSwitch(wrapChipSwitch, draft.wrapChip);
		setSwitch(touchZoomSwitch, draft.touchZoom);
		setSwitch(nightSwitch, draft.nightPreview);
		setSwitch(animateSwitch, draft.animatePreview);
	}

	private void setSwitch(MaterialSwitch toggle, boolean checked) {
		if (toggle == null) return;
		// setChecked sirf tab notify karta hai jab value sach me badle — draft me pehle se nayi value
		// hai, isliye ye applyDraft() me wapas nahi jaata
		if (toggle.isChecked() != checked) toggle.setChecked(checked);
	}

	private int dp(int value) {
		return ChromeTheme.dp(context, value);
	}
}
