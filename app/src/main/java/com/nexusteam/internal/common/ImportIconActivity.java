package com.nexusteam.internal.common;

import com.google.android.material.color.DynamicColors;
import com.nexusteam.internal.fc;
import com.nexusteam.internal.fe;
import com.nexusteam.internal.hl;
import com.nexusteam.internal.jq;
import com.nexusteam.internal.kh;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.lo;
import com.nexusteam.internal.lc;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Picture;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.LruCache;
import android.util.Pair;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.caverock.androidsvg.SVG;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.lib.base.BaseAppCompatActivity;
import com.nexusteam.blacklogics.lib.language.LanguageManager;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Locale;

/**
* Import Icon screen, redesigned in Material 3 (Java 7, no lambdas).
*
* What changed:
*  - Collapsing-free app bar with live icon count, always-visible search (no dialog)
*  - Style chips (Outlined / Filled / Rounded / Sharp) + color chip in one scrolling row
*  - Tap an icon -> modal bottom sheet: big preview, live name validation,
*    quick color swatches + custom picker, Import button (no select-then-import step)
*  - Smart preview tile: very light / very dark icon colors get a contrasting tile
*  - Empty states, keyboard hides on scroll / search action, edge-to-edge insets
*
* Untouched: the SVG/PNG renderer, bitmap cache, PNG export, icon pack extraction,
* async tasks (jq) and the result extras (iconName, iconPath, iconStyle, iconColor).
*/
public class ImportIconActivity extends BaseAppCompatActivity {
	
	private static final String[] STYLE_FOLDERS = {
		"outlined", "filled", "rounded", "sharp"
	};
	
	private static final int[] SWATCHES = {
		0xFF9E9E9E, 0xFF000000, 0xFFFFFFFF, 0xFFF44336, 0xFFE91E63, 0xFF9C27B0,
		0xFF3F51B5, 0xFF2196F3, 0xFF009688, 0xFF4CAF50, 0xFFFFC107, 0xFFFF9800
	};
	
	private static final int SEARCH_DELAY_MS = 150;
	
	// ---- screen views
	private View root;
	private AppBarLayout appBar;
	private MaterialToolbar toolbar;
	private TextInputEditText searchEdit;
	private com.google.android.material.chip.ChipGroup chipGroup;
	private Chip chipColor;
	private RecyclerView recyclerView;
	private View emptyState;
	private TextView emptyTitle;
	private TextView emptyMessage;
	
	// ---- bottom sheet (only one at a time)
	private BottomSheetDialog sheetDialog;
	private ImageView sheetPreview;
	private MaterialCardView sheetPreviewCard;
	private TextView sheetSubtitle;
	private LinearLayout sheetSwatches;
	private String sheetIconPath;
	
	// ---- data
	private ArrayList<String> existingNames;
	private IconAdapter adapter;
	private final ArrayList<Pair<String, String>> iconList = new ArrayList<Pair<String, String>>();
	private final ArrayList<Pair<String, String>> filteredList = new ArrayList<Pair<String, String>>();
	
	private int selectedStyle = 0;
	private int selectedColor = 0xFF9E9E9E;
	private String currentQuery = "";
	private String pendingQuery = "";
	private boolean loaded = false;
	
	private final Handler handler = new Handler(Looper.getMainLooper());
	private final Runnable searchRunnable = new Runnable() {
		@Override
		public void run() {
			currentQuery = pendingQuery;
			applyFilter(currentQuery);
		}
	};
	
	// Cache: key = "path#color#size" -> Bitmap
	private final LruCache<String, Bitmap> iconCache = new LruCache<String, Bitmap>(64 * 1024 * 1024) {
		@Override
		protected int sizeOf(String key, Bitmap bitmap) {
			return bitmap.getByteCount();
		}
	};
	
	// ---------------------------------------------------------------
	//  LIFECYCLE
	// ---------------------------------------------------------------
	@Override
	public void onCreate(Bundle savedInstanceState) {
		com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
		super.onCreate(savedInstanceState);
		setContentView(R.layout.import_icon);
		
		existingNames = getIntent().getStringArrayListExtra("imageNames");
		if (existingNames == null) {
			existingNames = new ArrayList<String>();
		}
		
		WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
		boolean night = isNight();
		WindowInsetsControllerCompat bars = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
		bars.setAppearanceLightStatusBars(!night);
		bars.setAppearanceLightNavigationBars(!night);
		
		root = findViewById(R.id.root);
		appBar = (AppBarLayout) findViewById(R.id.app_bar);
		toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
		searchEdit = (TextInputEditText) findViewById(R.id.search_edit);
		chipGroup = (com.google.android.material.chip.ChipGroup) findViewById(R.id.chip_group);
		chipColor = (Chip) findViewById(R.id.chip_color);
		recyclerView = (RecyclerView) findViewById(R.id.image_list);
		emptyState = findViewById(R.id.empty_state);
		emptyTitle = (TextView) findViewById(R.id.empty_title);
		emptyMessage = (TextView) findViewById(R.id.empty_message);
		
		setSupportActionBar(toolbar);
		toolbar.setNavigationOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				if (ki.a()) return;
				setResult(RESULT_CANCELED);
				finish();
			}
		});
		
		recyclerView.setHasFixedSize(true);
		recyclerView.setLayoutManager(new GridLayoutManager(this, calculateSpanCount()));
		adapter = new IconAdapter();
		recyclerView.setAdapter(adapter);
		recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
			@Override
			public void onScrollStateChanged(@NonNull RecyclerView rv, int newState) {
				if (newState == RecyclerView.SCROLL_STATE_DRAGGING && searchEdit.hasFocus()) {
					hideKeyboard();
				}
			}
		});
		
		ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
			@NonNull
			@Override
			public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat insets) {
				Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
				| WindowInsetsCompat.Type.displayCutout());
				appBar.setPadding(sb.left, sb.top, sb.right, 0);
				recyclerView.setPadding(sb.left + dp(8), dp(4), sb.right + dp(8), dp(16) + sb.bottom);
				return insets;
			}
		});
		
		// style chips
		View.OnClickListener chipClick = new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				int id = v.getId();
				int style = selectedStyle;
				if (id == R.id.chip_outlined) style = 0;
				else if (id == R.id.chip_filled) style = 1;
				else if (id == R.id.chip_rounded) style = 2;
				else if (id == R.id.chip_sharp) style = 3;
				if (style == selectedStyle) return;
				selectedStyle = style;
				reloadIcons();
			}
		};
		int count = chipGroup.getChildCount();
		for (int i = 0; i < count; i++) {
			chipGroup.getChildAt(i).setOnClickListener(chipClick);
		}
		
		chipColor.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				openColorPicker(getWindow().getDecorView());
			}
		});
		
		// search (inline, debounced)
		searchEdit.addTextChangedListener(new TextWatcher() {
			@Override
			public void beforeTextChanged(CharSequence s, int start, int count, int after) {
			}
			
			@Override
			public void onTextChanged(CharSequence s, int start, int before, int count) {
			}
			
			@Override
			public void afterTextChanged(Editable s) {
				pendingQuery = s.toString().trim().toLowerCase(Locale.US);
				handler.removeCallbacks(searchRunnable);
				handler.postDelayed(searchRunnable, SEARCH_DELAY_MS);
			}
		});
		searchEdit.setOnEditorActionListener(new TextView.OnEditorActionListener() {
			@Override
			public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
				if (actionId == EditorInfo.IME_ACTION_SEARCH) {
					hideKeyboard();
					return true;
				}
				return false;
			}
		});
		
		updateColorUi();
		updateSubtitle();
		updateEmpty();
		
		handler.postDelayed(new Runnable() {
			@Override
			public void run() {
				new ExtractIconsTask(ImportIconActivity.this).execute();
			}
		}, 200L);
	}
	
	@Override
	public void onDestroy() {
		handler.removeCallbacksAndMessages(null);
		if (sheetDialog != null) {
			sheetDialog.setOnDismissListener(null);
			sheetDialog.dismiss();
			sheetDialog = null;
		}
		super.onDestroy();
	}
	
	@Override
	protected void attachBaseContext(Context newBase) {
		super.attachBaseContext(LanguageManager.apply(newBase));
	}
	
	@Override
	public void applyOverrideConfiguration(Configuration overrideConfiguration) {
		if (overrideConfiguration != null) {
			int uiMode = overrideConfiguration.uiMode;
			overrideConfiguration.setTo(getBaseContext().getResources().getConfiguration());
			overrideConfiguration.uiMode = uiMode;
		}
		super.applyOverrideConfiguration(overrideConfiguration);
	}
	
	
	private void hideKeyboard() {
		WindowCompat.getInsetsController(getWindow(), searchEdit).hide(WindowInsetsCompat.Type.ime());
		searchEdit.clearFocus();
	}
	
	// ---------------------------------------------------------------
	//  COLOR
	// ---------------------------------------------------------------
	private void openColorPicker(View anchor) {
		View pickerView = LayoutInflater.from(this).inflate(R.layout.color_picker_reuse, null);
		hl picker = new hl(pickerView, this, selectedColor, true, true);
		picker.a(new hl.b() {
			@Override
			public void a(int color) {
				selectedColor = color;
				updateColorUi();
				if (sheetDialog != null && sheetDialog.isShowing()) {
					updateSheetColor();          // grid refreshes when the sheet closes
				} else {
					refreshGridColors();
				}
			}
		});
		picker.showAtLocation(anchor, Gravity.CENTER, 0, 0);
	}
	
	/** Clear cache so the new color renders fresh bitmaps, then rebind everything. */
	private void refreshGridColors() {
		iconCache.evictAll();
		adapter.notifyDataSetChanged();
	}
	
	private void updateColorUi() {
		GradientDrawable dot = new GradientDrawable();
		dot.setShape(GradientDrawable.OVAL);
		dot.setColor(selectedColor);
		dot.setStroke(dp(1), MaterialColors.getColor(this,
		com.google.android.material.R.attr.colorOutline, Color.GRAY));
		dot.setSize(dp(18), dp(18));
		chipColor.setChipIcon(dot);
		chipColor.setChipIconVisible(true);
		chipColor.setChipIconSize(dp(18));
		chipColor.setText(hex(selectedColor));
	}
	
	private static String hex(int color) {
		return String.format(Locale.US, "#%06X", (0xFFFFFF & color));
	}
	
	/** Tile behind icons: flips to a contrasting tile for very light / very dark icon colors. */
	private int tileColor() {
		double lum = ColorUtils.calculateLuminance(selectedColor);
		boolean night = isNight();
		if (lum > 0.8 && !night) return 0xFF3A3C42;
		if (lum < 0.12 && night) return 0xFFE3E1E8;
		return MaterialColors.getColor(this,
		com.google.android.material.R.attr.colorSurfaceContainerHighest, 0xFFE6E0E9);
	}
	
	private boolean isNight() {
		return (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
		== Configuration.UI_MODE_NIGHT_YES;
	}
	
	private int dp(int v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}
	
	// ---------------------------------------------------------------
	//  CORE FIX: render icon as tinted Bitmap (works for SVG + PNG)
	// ---------------------------------------------------------------
	private Bitmap renderIconBitmap(String path, int tintColor, int sizePx) {
		if (path == null || path.length() == 0) return null;
		if (sizePx <= 0) sizePx = 96;
		
		File file = new File(path);
		if (!file.exists() || !file.isFile()) {
			android.util.Log.e("ImportIcon", "File missing: " + path);
			return null;
		}
		
		String lower = path.toLowerCase(Locale.US);
		boolean isSvg = lower.endsWith(".svg");
		
		try {
			if (isSvg) {
				return renderSvgToBitmap(path, tintColor, sizePx);
			} else {
				// PNG / JPG — decode + optional tint
				Bitmap src = null;
				try {
					src = kh.a(path, 1);
				} catch (Throwable ignored) {}
				if (src == null) {
					try {
						src = android.graphics.BitmapFactory.decodeFile(path);
					} catch (Throwable ignored) {}
				}
				if (src == null) return null;
				Bitmap scaled = Bitmap.createScaledBitmap(src, sizePx, sizePx, true);
				if (scaled != src) {
					try { src.recycle(); } catch (Throwable ignored) {}
				}
				if (tintColor != 0) {
					Bitmap tinted = applyTint(scaled, tintColor, sizePx);
					if (tinted != scaled) {
						try { scaled.recycle(); } catch (Throwable ignored) {}
					}
					return tinted;
				}
				return scaled;
			}
		} catch (Throwable t) {
			android.util.Log.e("ImportIcon", "renderIconBitmap failed: " + path, t);
			return null;
		}
	}
	
	/** Robust SVG → Bitmap using AndroidSVG (viewBox / missing size safe). */
	private Bitmap renderSvgToBitmap(String path, int tintColor, int sizePx) {
		FileInputStream fis = null;
		try {
			fis = new FileInputStream(path);
			SVG svg = SVG.getFromInputStream(fis);
			if (svg == null) {
				android.util.Log.e("ImportIcon", "SVG parse null: " + path);
				return null;
			}
			
			// Ensure document has a size — many Material SVGs only set viewBox
			float docW = svg.getDocumentWidth();
			float docH = svg.getDocumentHeight();
			if (docW <= 0 || Float.isNaN(docW)) {
				try {
					// viewBox width
					if (svg.getDocumentViewBox() != null) {
						docW = svg.getDocumentViewBox().width();
						docH = svg.getDocumentViewBox().height();
					}
				} catch (Throwable ignored) {}
			}
			if (docW <= 0 || Float.isNaN(docW)) docW = 24f;
			if (docH <= 0 || Float.isNaN(docH)) docH = 24f;
			
			svg.setDocumentWidth(sizePx);
			svg.setDocumentHeight(sizePx);
			
			Bitmap bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
			Canvas canvas = new Canvas(bmp);
			canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);
			
			try {
				// Preferred: renderToPicture then draw
				Picture picture = svg.renderToPicture(sizePx, sizePx);
				if (picture != null && picture.getWidth() > 0) {
					canvas.drawPicture(picture);
				} else {
					svg.renderToCanvas(canvas);
				}
			} catch (Throwable t1) {
				try {
					svg.renderToCanvas(canvas);
				} catch (Throwable t2) {
					android.util.Log.e("ImportIcon", "SVG renderToCanvas failed", t2);
					try { bmp.recycle(); } catch (Throwable ignored) {}
					return null;
				}
			}
			
			// If still fully transparent, try without size override
			if (isBitmapEmpty(bmp)) {
				try { bmp.recycle(); } catch (Throwable ignored) {}
				bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
				Canvas c2 = new Canvas(bmp);
				svg.setDocumentWidth(docW);
				svg.setDocumentHeight(docH);
				// scale canvas to fit
				float scale = Math.min(sizePx / docW, sizePx / docH);
				c2.scale(scale, scale);
				svg.renderToCanvas(c2);
			}
			
			if (tintColor != 0) {
				Bitmap tinted = applyTint(bmp, tintColor, sizePx);
				if (tinted != bmp) {
					try { bmp.recycle(); } catch (Throwable ignored) {}
				}
				return tinted;
			}
			return bmp;
		} catch (Throwable t) {
			android.util.Log.e("ImportIcon", "renderSvgToBitmap: " + path, t);
			return null;
		} finally {
			if (fis != null) {
				try { fis.close(); } catch (Throwable ignored) {}
			}
		}
	}
	
	private static boolean isBitmapEmpty(Bitmap bmp) {
		if (bmp == null || bmp.isRecycled()) return true;
		try {
			// sample a few pixels — if all alpha 0, empty
			int w = bmp.getWidth();
			int h = bmp.getHeight();
			int[] samples = new int[] {
				bmp.getPixel(w / 2, h / 2),
				bmp.getPixel(w / 4, h / 4),
				bmp.getPixel(3 * w / 4, 3 * h / 4)
			};
			for (int i = 0; i < samples.length; i++) {
				if (((samples[i] >> 24) & 0xFF) > 8) return false;
			}
			return true;
		} catch (Throwable t) {
			return false;
		}
	}
	
	private static Bitmap applyTint(Bitmap src, int tintColor, int sizePx) {
		if (src == null) return null;
		Bitmap tinted = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(tinted);
		Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
		paint.setColorFilter(new PorterDuffColorFilter(tintColor, PorterDuff.Mode.SRC_IN));
		c.drawBitmap(src, 0, 0, paint);
		return tinted;
	}
	
	/**
* Grid icon loader — uses cached tinted bitmap.
*/	
	private void loadIconInto(ImageView imageView, String path, int tintColor) {
		if (imageView == null || path == null) {
			if (imageView != null) imageView.setImageDrawable(null);
			return;
		}
		final int gridSize = 96;
		String key = path + "#" + tintColor + "#" + gridSize;
		
		Bitmap cached = iconCache.get(key);
		if (cached != null && !cached.isRecycled()) {
			imageView.setImageBitmap(cached);
			imageView.setColorFilter(null);
			return;
		}
		
		Bitmap bmp = renderIconBitmap(path, tintColor, gridSize);
		if (bmp != null) {
			iconCache.put(key, bmp);
			imageView.setImageBitmap(bmp);
			imageView.setColorFilter(null);
		} else {
			imageView.setImageDrawable(null);
		}
	}
	
	// ---------------------------------------------------------------
	//  PNG EXPORT — same rendering path, guaranteed tinted
	// ---------------------------------------------------------------
	private String convertToPngForImport(String srcPath, String iconName, int tintColor) {
		if (srcPath == null) return null;
		try {
			File outDir = new File(getCacheDir(), "import_icons");
			if (!outDir.exists()) outDir.mkdirs();
			String safe = iconName != null ? iconName : "icon";
			safe = safe.replaceAll("[^a-zA-Z0-9_]", "_");
			if (safe.length() == 0) safe = "icon";
			File outFile = new File(outDir, safe + "_" + Integer.toHexString(tintColor) + ".png");
			
			int exportSize = 192;
			Bitmap bmp = renderIconBitmap(srcPath, tintColor, exportSize);
			if (bmp == null) {
				android.util.Log.e("ImportIcon", "convertToPng: render returned null for " + srcPath);
				// Do NOT return SVG path — Glide cannot decode SVG in Image Manager
				return null;
			}
			
			FileOutputStream fos = new FileOutputStream(outFile);
			try {
				bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
				fos.flush();
			} finally {
				fos.close();
			}
			if (!bmp.isRecycled()) bmp.recycle();
			
			if (!outFile.exists() || outFile.length() < 32) {
				android.util.Log.e("ImportIcon", "convertToPng: output invalid");
				return null;
			}
			android.util.Log.i("ImportIcon", "Exported PNG: " + outFile.getAbsolutePath()
			+ " (" + outFile.length() + " bytes)");
			return outFile.getAbsolutePath();
		} catch (Exception e) {
			android.util.Log.e("ImportIcon", "convertToPng failed", e);
			return null;
		}
	}
	
	// ---------------------------------------------------------------
	//  BOTTOM SHEET  (preview + name + color + import)
	// ---------------------------------------------------------------
	private void showIconSheet(int position) {
		if (position < 0 || position >= filteredList.size()) {
			Toast.makeText(this, R.string.ii_select_first, Toast.LENGTH_SHORT).show();
			return;
		}
		hideKeyboard();
		
		final Pair<String, String> item = filteredList.get(position);
		final String iconPath = item.second;
		final int colorAtOpen = selectedColor;
		
		View view = LayoutInflater.from(this).inflate(R.layout.import_icon_sheet, null);
		sheetPreview = (ImageView) view.findViewById(R.id.sheet_preview);
		sheetPreviewCard = (MaterialCardView) view.findViewById(R.id.sheet_preview_card);
		sheetSubtitle = (TextView) view.findViewById(R.id.sheet_subtitle);
		sheetSwatches = (LinearLayout) view.findViewById(R.id.sheet_swatches);
		final TextInputLayout nameLayout = (TextInputLayout) view.findViewById(R.id.sheet_name_layout);
		final TextInputEditText nameEdit = (TextInputEditText) view.findViewById(R.id.sheet_name_edit);
		final MaterialButton btnImport = (MaterialButton) view.findViewById(R.id.sheet_import);
		MaterialButton btnCancel = (MaterialButton) view.findViewById(R.id.sheet_cancel);
		sheetIconPath = iconPath;
		
		final BottomSheetDialog dialog = new BottomSheetDialog(this);
		sheetDialog = dialog;
		dialog.setContentView(view);
		dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
		dialog.getBehavior().setSkipCollapsed(true);
		dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
			@Override
			public void onDismiss(DialogInterface d) {
				sheetDialog = null;
				if (selectedColor != colorAtOpen) refreshGridColors();
			}
		});
		
		buildSwatches(dialog);
		updateSheetColor();
		
		// live name validation
		final lo validator = new lo(getApplicationContext(), nameLayout, fc.b, existingNames);
		nameEdit.addTextChangedListener(new TextWatcher() {
			@Override
			public void beforeTextChanged(CharSequence s, int start, int count, int after) {
			}
			
			@Override
			public void onTextChanged(CharSequence s, int start, int before, int count) {
			}
			
			@Override
			public void afterTextChanged(Editable s) {
				String error = validateName(s.toString().trim());
				nameLayout.setError(error);
				btnImport.setEnabled(error == null);
			}
		});
		nameEdit.setText(uniqueName(defaultNameFor(item.first)));
		nameEdit.setSelection(nameEdit.getText().length());
		
		btnCancel.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				dialog.dismiss();
			}
		});
		
		btnImport.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				if (ki.a()) return;
				String name = (nameEdit.getText() != null) ? nameEdit.getText().toString().trim() : "";
				if (validateName(name) != null) return;
				
				try {
					if (!validator.a()) {
						Toast.makeText(ImportIconActivity.this,
						R.string.ii_validator_warning, Toast.LENGTH_SHORT).show();
					}
				} catch (Exception ignored) {
				}
				
				String pngPath = convertToPngForImport(iconPath, name, selectedColor);
				if (pngPath == null || pngPath.length() == 0) {
					Toast.makeText(ImportIconActivity.this,
					R.string.ii_convert_failed, Toast.LENGTH_SHORT).show();
					return;
				}
				
				Intent result = new Intent();
				result.putExtra("iconName", name);
				result.putExtra("iconPath", pngPath);
				result.putExtra("iconStyle", STYLE_FOLDERS[selectedStyle]);
				result.putExtra("iconColor", selectedColor);
				setResult(RESULT_OK, result);
				dialog.dismiss();
				finish();
			}
		});
		
		dialog.show();
		nameEdit.requestFocus();
	}
	
	private void buildSwatches(final BottomSheetDialog dialog) {
		sheetSwatches.removeAllViews();
		int outline = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOutline, Color.GRAY);
		
		for (int i = 0; i < SWATCHES.length; i++) {
			final int color = SWATCHES[i];
			FrameLayout cell = new FrameLayout(this);
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(40), dp(40));
			lp.rightMargin = dp(10);
			cell.setLayoutParams(lp);
			
			GradientDrawable bg = new GradientDrawable();
			bg.setShape(GradientDrawable.OVAL);
			bg.setColor(color);
			bg.setStroke(dp(1), outline);
			cell.setBackground(bg);
			cell.setTag(Integer.valueOf(color));
			cell.setContentDescription(hex(color));
			
			ImageView check = new ImageView(this);
			check.setImageResource(R.drawable.ic_ii_check);
			check.setColorFilter(ColorUtils.calculateLuminance(color) > 0.5 ? Color.BLACK : Color.WHITE);
			check.setLayoutParams(new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
			check.setVisibility(View.INVISIBLE);
			cell.addView(check);
			
			cell.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					selectedColor = color;
					updateColorUi();
					updateSheetColor();
				}
			});
			sheetSwatches.addView(cell);
		}
		
		// custom color
		FrameLayout custom = new FrameLayout(this);
		LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(dp(40), dp(40));
		custom.setLayoutParams(clp);
		GradientDrawable cbg = new GradientDrawable();
		cbg.setShape(GradientDrawable.OVAL);
		cbg.setColor(Color.TRANSPARENT);
		cbg.setStroke(dp(1), outline);
		custom.setBackground(cbg);
		custom.setContentDescription(getString(R.string.ii_custom_color));
		ImageView palette = new ImageView(this);
		palette.setImageResource(R.drawable.ic_ii_palette);
		palette.setColorFilter(MaterialColors.getColor(this,
		com.google.android.material.R.attr.colorOnSurfaceVariant, Color.GRAY));
		palette.setLayoutParams(new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
		custom.addView(palette);
		custom.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				openColorPicker(dialog.getWindow().getDecorView());
			}
		});
		sheetSwatches.addView(custom);
	}
	
	private void updateSheetColor() {
		if (sheetPreview == null) return;
		Bitmap bmp = renderIconBitmap(sheetIconPath, selectedColor, 192);
		if (bmp != null) {
			sheetPreview.setImageBitmap(bmp);
		} else {
			sheetPreview.setImageDrawable(null);
		}
		sheetPreviewCard.setCardBackgroundColor(tileColor());
		String[] labels = getResources().getStringArray(R.array.ii_style_labels);
		sheetSubtitle.setText(labels[selectedStyle] + " \u00B7 " + hex(selectedColor));
		
		for (int i = 0; i < sheetSwatches.getChildCount(); i++) {
			View cell = sheetSwatches.getChildAt(i);
			Object tag = cell.getTag();
			if (tag instanceof Integer && cell instanceof FrameLayout) {
				boolean on = ((Integer) tag).intValue() == selectedColor;
				((FrameLayout) cell).getChildAt(0).setVisibility(on ? View.VISIBLE : View.INVISIBLE);
			}
		}
	}
	
	private String defaultNameFor(String rawName) {
		String raw = String.valueOf(rawName).toLowerCase(Locale.US);
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < raw.length(); i++) {
			char c = raw.charAt(i);
			if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_') sb.append(c);
			else sb.append('_');
		}
		String name = sb.toString();
		if (name.length() == 0) name = "icon";
		if (name.charAt(0) >= '0' && name.charAt(0) <= '9') name = "icon_" + name;
		return name;
	}
	
	/** If the default name is taken, suggest name_1, name_2, ... */
	private String uniqueName(String base) {
		if (!nameExists(base)) return base;
		for (int i = 1; i < 1000; i++) {
			String candidate = base + "_" + i;
			if (!nameExists(candidate)) return candidate;
		}
		return base;
	}
	
	private boolean nameExists(String name) {
		for (int i = 0; i < existingNames.size(); i++) {
			Object n = existingNames.get(i);
			if (n != null && name.equalsIgnoreCase(String.valueOf(n))) return true;
		}
		return false;
	}
	
	/** Returns an error message, or null when the name is fine. */
	private String validateName(String name) {
		if (name.length() == 0) return getString(R.string.ii_err_empty);
		char c0 = name.charAt(0);
		if (c0 >= '0' && c0 <= '9') return getString(R.string.ii_err_digit);
		for (int i = 0; i < name.length(); i++) {
			char c = name.charAt(i);
			boolean ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
			|| (c >= '0' && c <= '9') || c == '_';
			if (!ok) return getString(R.string.ii_err_chars);
		}
		if (nameExists(name)) return getString(R.string.ii_err_exists);
		return null;
	}
	
	// ---------------------------------------------------------------
	//  LOAD / FILTER
	// ---------------------------------------------------------------
	private void reloadIcons() {
		new LoadIconsTask(getApplicationContext()).execute();
	}
	
	private void refreshIconList() {
		iconList.clear();
		String styleFolder = STYLE_FOLDERS[selectedStyle];
		String dirPath = fe.p() + File.separator + "material3_icon_pack" + File.separator + styleFolder;
		File dir = new File(dirPath);
		
		if (!dir.exists() || !dir.isDirectory()) {
			dirPath = fe.p() + File.separator + "icon_black";
			dir = new File(dirPath);
		}
		
		String[] files = dir.list();
		if (files == null) return;
		
		for (int i = 0; i < files.length; i++) {
			String fileName = files[i];
			String lower = fileName.toLowerCase(Locale.US);
			if (!lower.endsWith(".svg") && !lower.endsWith(".png")) continue;
			String base = fileName;
			int dot = fileName.lastIndexOf('.');
			if (dot > 0) base = fileName.substring(0, dot);
			iconList.add(new Pair<String, String>(base, dirPath + File.separator + fileName));
		}
		
		Collections.sort(iconList, new Comparator<Pair<String, String>>() {
			@Override
			public int compare(Pair<String, String> a, Pair<String, String> b) {
				return a.first.compareToIgnoreCase(b.first);
			}
		});
	}
	
	private void applyFilter(String query) {
		filteredList.clear();
		if (query == null || query.length() == 0) {
			filteredList.addAll(iconList);
		} else {
			for (int i = 0; i < iconList.size(); i++) {
				Pair<String, String> p = iconList.get(i);
				if (p.first.toLowerCase(Locale.US).contains(query)) {
					filteredList.add(p);
				}
			}
		}
		adapter.notifyDataSetChanged();
		recyclerView.scrollToPosition(0);
		updateSubtitle();
		updateEmpty();
	}
	
	private void updateSubtitle() {
		String sub;
		if (currentQuery.length() == 0) {
			sub = getString(R.string.ii_count_all, filteredList.size());
		} else {
			sub = getString(R.string.ii_count_filtered, filteredList.size(), iconList.size());
		}
		if (getSupportActionBar() != null) getSupportActionBar().setSubtitle(sub);
	}
	
	private void updateEmpty() {
		boolean empty = loaded && filteredList.isEmpty();
		emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
		if (!empty) return;
		if (iconList.isEmpty()) {
			emptyTitle.setText(R.string.ii_empty_pack_title);
			emptyMessage.setText(R.string.ii_empty_pack_msg);
		} else {
			emptyTitle.setText(R.string.ii_empty_search_title);
			emptyMessage.setText(getString(R.string.ii_empty_search_msg, currentQuery));
		}
	}
	
	private boolean isAlreadyImported() {
		File dir = new File(fe.p() + File.separator + "material3_icon_pack");
		if (!dir.exists() || !dir.isDirectory()) return false;
		String[] list = dir.list();
		return list != null && list.length > 0;
	}
	
	private void extractIconPack() throws Throwable {
		lc.a(this, "icon" + File.separator + "material3_icon_pack.zip", fe.p());
	}
	
	private int calculateSpanCount() {
		int widthDp = (int) (getResources().getDisplayMetrics().widthPixels
		/ getResources().getDisplayMetrics().density);
		int span = widthDp / 72;
		if (span < 4) span = 4;
		return span;
	}
	
	@Override
	public void onConfigurationChanged(Configuration newConfig) {
		super.onConfigurationChanged(newConfig);
		if (recyclerView.getLayoutManager() instanceof GridLayoutManager) {
			((GridLayoutManager) recyclerView.getLayoutManager())
			.setSpanCount(calculateSpanCount());
		}
	}
	
	// ---------------------------------------------------------------
	//  ASYNC TASKS
	// ---------------------------------------------------------------
	class ExtractIconsTask extends jq {
		ExtractIconsTask(Context ctx) {
			super(ctx);
			ImportIconActivity.this.a(this);
		}
		
		@Override
		public void a() {
			publishProgress("Preparing...");
			if (!isAlreadyImported()) {
				try {
					extractIconPack();
				} catch (Throwable t) {
					a(t.getMessage() != null ? t.getMessage() : t.toString());
				}
			}
		}
		
		@Override
		public void b() {
			reloadIcons();
		}
		
		@Override
		public void a(String msg) {
		}
	}
	
	class LoadIconsTask extends jq {
		LoadIconsTask(Context ctx) {
			super(ctx);
			ImportIconActivity.this.a(this);
		}
		
		@Override
		public void a() {
			publishProgress("Loading...");
			refreshIconList();
		}
		
		@Override
		public void b() {
			loaded = true;
			applyFilter(currentQuery);
		}
		
		@Override
		public void a(String msg) {
		}
	}
	
	// ---------------------------------------------------------------
	//  ADAPTER
	// ---------------------------------------------------------------
	class IconAdapter extends RecyclerView.Adapter<IconAdapter.VH> {
		
		@NonNull
		@Override
		public VH onCreateViewHolder(@NonNull ViewGroup parent, int type) {
			View v = LayoutInflater.from(parent.getContext())
			.inflate(R.layout.import_icon_list_item, parent, false);
			return new VH(v);
		}
		
		@Override
		public void onBindViewHolder(@NonNull VH h, int pos) {
			Pair<String, String> item = filteredList.get(pos);
			h.card.setCardBackgroundColor(tileColor());
			h.name.setText(item.first);
			h.icon.setColorFilter(null);
			loadIconInto(h.icon, item.second, selectedColor);
		}
		
		@Override
		public int getItemCount() {
			return filteredList.size();
		}
		
		class VH extends RecyclerView.ViewHolder {
			final MaterialCardView card;
			final ImageView icon;
			final TextView name;
			
			VH(View v) {
				super(v);
				card = (MaterialCardView) v.findViewById(R.id.card_icon);
				icon = (ImageView) v.findViewById(R.id.img);
				name = (TextView) v.findViewById(R.id.tv_icon_name);
				
				card.setOnClickListener(new View.OnClickListener() {
					@Override
					public void onClick(View view) {
						if (ki.a()) return;
						int p = getAdapterPosition();
						if (p != RecyclerView.NO_POSITION) showIconSheet(p);
					}
				});
			}
		}
	}
}
