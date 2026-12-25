package com.nexusteam.blacklogics.block_manager;
import com.google.android.material.color.DynamicColors;
import com.nexusteam.internal.StringResourceManager;
import android.content.Context;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.nexusteam.blacklogics.BlocksManagerDetailsActivity;
import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.file.PaletteMaker;
import com.nexusteam.internal.hl;
import com.nexusteam.internal.kd;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.kp;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.lib.ui.EasyDeleteEditText;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Block Manager - lists the custom block palettes and lets the user create new ones.
 *
 * Uses the internal ecosystem:
 *   - kd  : dialog (title / icon / custom view / positive / negative)
 *   - kp  : view inflation (dialog content + list rows)
 *   - layouts follow the internal screens (@layout/toolbar, card rows, Material 3 surface)
 *   - kq  : string resources (common_word_*)
 *   - ki  : click debounce + keyboard hide
 *   - hl  : colour picker popup (color_picker_reuse), same as the property / logic editor pickers
 *
 * Java 7 style, no lambdas.
 */
public class BlocksManagerActivity extends AppCompatActivity {

	/** Palette ids for custom palettes start after the 9 default ones. */
	private static final int PALETTE_ID_OFFSET = 9;

	private static final String BLOCK_DIR = "/storage/emulated/0/.blacklogics/resources/block/My Block/";
	private static final String PALETTE_PATH = BLOCK_DIR + "palette.json";
	private static final String BLOCK_PATH = BLOCK_DIR + "block.json";

	public interface OnItemClickListener {
		void onItemClick(int position, HashMap<String, Object> item);
	}

	private RecyclerView paletteView;
	private TextView paletteCounter;
	private FloatingActionButton addPalette;

	private ArrayList<HashMap<String, Object>> paletteList = new ArrayList<>();
	private PaletteViewAdapter adapter;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
		super.onCreate(savedInstanceState);
		setContentView(R.layout.blocks_manager);
		initialize();
		initializeLogic();
	}

	private void initialize() {
		paletteView = (RecyclerView) findViewById(R.id.paletteView);
		paletteCounter = (TextView) findViewById(R.id.paletteCounter);
		addPalette = (FloatingActionButton) findViewById(R.id.add_palette);
	}

	private void initializeLogic() {
		Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		findViewById(R.id.layout_main_logo).setVisibility(View.GONE);
		getSupportActionBar().setTitle(StringResourceManager.a().a((Context) this, R.string.ui_block_manager));
		getSupportActionBar().setHomeButtonEnabled(true);
		getSupportActionBar().setDisplayHomeAsUpEnabled(true);
		toolbar.setNavigationOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				if (ki.a()) return;
				onBackPressed();
			}
		});

		paletteView.setLayoutManager(new LinearLayoutManager(this));
		adapter = new PaletteViewAdapter(paletteList);
		paletteView.setAdapter(adapter);
		paletteView.addOnScrollListener(new RecyclerView.OnScrollListener() {
			@Override
			public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
				if (dy > 4) {
					addPalette.hide();
				} else if (dy < -4) {
					addPalette.show();
				}
			}
		});

		adapter.setOnItemClickListener(new OnItemClickListener() {
			@Override
			public void onItemClick(int position, HashMap<String, Object> item) {
				Intent intent = new Intent(BlocksManagerActivity.this, BlocksManagerDetailsActivity.class);
				intent.putExtra("paletteIndex", String.valueOf(position + PALETTE_ID_OFFSET));
				startActivity(intent);
			}
		});

		addPalette.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				if (ki.a()) return;
				showCreatePaletteDialog();
			}
		});

		loadPalettesFromJson();
	}

	// ------------------------------------------------------------------
	// Create palette dialog (kd)
	// ------------------------------------------------------------------

	private void showCreatePaletteDialog() {
		final kd dialog = new kd(this);

		View content = kp.a(this, R.layout.dialog_create_palette);
		final EasyDeleteEditText nameContainer = (EasyDeleteEditText) content.findViewById(R.id.palette_name_input);
		final EasyDeleteEditText hexContainer = (EasyDeleteEditText) content.findViewById(R.id.color_hex_input);
		final EditText paletteNameInput = nameContainer.getEditText();
		final EditText colorHexInput = hexContainer.getEditText();

		nameContainer.setHint(StringResourceManager.a().a((Context) this, R.string.ui_palette_name));
		paletteNameInput.setSingleLine(true);
		paletteNameInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);

		hexContainer.setHint(StringResourceManager.a().a((Context) this, R.string.ui_color_rrggbb));
		colorHexInput.setSingleLine(true);
		colorHexInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
				| InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
		ImageView colorPickerIcon = (ImageView) content.findViewById(R.id.color_picker_icon);

		colorHexInput.addTextChangedListener(new TextWatcher() {
			private boolean isUpdating = false;

			@Override
			public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

			@Override
			public void onTextChanged(CharSequence s, int start, int before, int count) {}

			@Override
			public void afterTextChanged(Editable s) {
				if (isUpdating) return;

				String hex = s.toString().replaceAll("[^0-9A-Fa-f]", "");
				if (hex.length() > 6) {
					hex = hex.substring(0, 6);
				}
				String fixed = "#" + hex.toUpperCase();

				if (!fixed.equals(s.toString())) {
					isUpdating = true;
					s.replace(0, s.length(), fixed);
					isUpdating = false;
				}
			}
		});

		colorPickerIcon.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				if (ki.a()) return;
				showColorPicker(v, colorHexInput);
			}
		});

		dialog.a(R.drawable.more_block_96dp);
		dialog.a(StringResourceManager.a().a((Context) this, R.string.ui_create_palette));
		dialog.a(content);

		// Real click is attached in the show listener (below) so a failed validation does not close the dialog.
		dialog.a(kq.a().a(getApplicationContext(), R.string.common_word_save), new View.OnClickListener() {
			@Override
			public void onClick(View view) {}
		});
		dialog.b(kq.a().a(getApplicationContext(), R.string.common_word_cancel), new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				ki.a(BlocksManagerActivity.this, paletteNameInput);
			}
		});

		dialog.setOnShowListener(new DialogInterface.OnShowListener() {
			@Override
			public void onShow(DialogInterface di) {
				AlertDialog alert = (AlertDialog) di;

				alert.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
					@Override
					public void onClick(View v) {
						if (ki.a()) return;
						if (savePalette(nameContainer, hexContainer)) {
							ki.a(BlocksManagerActivity.this, paletteNameInput);
							dialog.dismiss();
						}
					}
				});

				paletteNameInput.requestFocus();
				if (alert.getWindow() != null) {
					alert.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
				}
			}
		});

		dialog.show();
	}

	/**
	 * Internal colour picker (hl). The anchor must be a view that lives inside the kd dialog,
	 * so the popup is attached to the dialog window and shows above it.
	 */
	private void showColorPicker(View anchor, final EditText colorHexInput) {
		int initial = 0;
		try {
			String current = colorHexInput.getText().toString();
			if (current.length() == 7) {
				initial = Color.parseColor(current);
			}
		} catch (Exception ignored) {}

		View picker = kp.a(this, R.layout.color_picker_reuse);
		picker.setAnimation(AnimationUtils.loadAnimation(this, R.anim.abc_fade_in));

		// no transparent / "none" groups, a palette needs a solid colour
		hl popup = new hl(picker, this, initial, false, false);
		popup.a(new hl.b() {
			@Override
			public void a(int color) {
				colorHexInput.setText(String.format("#%06X", 0xFFFFFF & color));
			}
		});
		popup.setAnimationStyle(R.anim.abc_fade_in);
		popup.showAtLocation(anchor, 17, 0, 0);
	}

	/** Validates the inputs and writes the palette. Returns true when saved. */
	private boolean savePalette(EasyDeleteEditText nameContainer, EasyDeleteEditText hexContainer) {
		nameContainer.getTextInputLayout().setError(null);
		hexContainer.getTextInputLayout().setError(null);

		String paletteName = nameContainer.getEditText().getText().toString().trim();
		String colorHex = hexContainer.getEditText().getText().toString();

		if (paletteName.length() == 0) {
			nameContainer.getTextInputLayout().setError(StringResourceManager.a().a((Context) this, R.string.ui_palette_name_is_required));
			return false;
		}

		// "#ABC" -> "#AABBCC" (Color.parseColor does not understand 3 digit hex)
		if (colorHex.length() == 4) {
			StringBuilder full = new StringBuilder("#");
			for (int i = 1; i < 4; i++) {
				full.append(colorHex.charAt(i)).append(colorHex.charAt(i));
			}
			colorHex = full.toString();
		}

		if (colorHex.length() != 7) {
			hexContainer.getTextInputLayout().setError(StringResourceManager.a().a((Context) this, R.string.ui_hex_code_must_be_3_or));
			return false;
		}

		PaletteMaker maker = new PaletteMaker(PALETTE_PATH);
		maker.addPalette(paletteName, colorHex);

		loadPalettesFromJson();
		return true;
	}

	// ------------------------------------------------------------------
	// Data
	// ------------------------------------------------------------------

	private String readText(File file) {
		if (!file.exists()) return null;
		BufferedReader reader = null;
		try {
			reader = new BufferedReader(new FileReader(file));
			StringBuilder sb = new StringBuilder();
			String line;
			while ((line = reader.readLine()) != null) {
				sb.append(line);
			}
			return sb.toString();
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		} finally {
			if (reader != null) {
				try {
					reader.close();
				} catch (Exception ignored) {}
			}
		}
	}

	private void loadPalettesFromJson() {
		paletteList.clear();

		// blocks per palette id
		HashMap<String, Integer> blockCounts = new HashMap<>();
		String blockJson = readText(new File(BLOCK_PATH));
		if (blockJson != null) {
			try {
				JSONArray blocks = new JSONArray(blockJson);
				for (int i = 0; i < blocks.length(); i++) {
					String paletteId = blocks.getJSONObject(i).getString("palette");
					Integer old = blockCounts.get(paletteId);
					blockCounts.put(paletteId, old == null ? 1 : old + 1);
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		String paletteJson = readText(new File(PALETTE_PATH));
		if (paletteJson != null) {
			try {
				JSONArray palettes = new JSONArray(paletteJson);
				for (int i = 0; i < palettes.length(); i++) {
					JSONObject paletteObj = palettes.getJSONObject(i);

					HashMap<String, Object> paletteMap = new HashMap<>();
					paletteMap.put("name", paletteObj.getString("name"));
					paletteMap.put("color", paletteObj.getString("color"));

					Integer count = blockCounts.get(String.valueOf(i + PALETTE_ID_OFFSET));
					paletteMap.put("count", count == null ? 0 : count);

					paletteList.add(paletteMap);
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		paletteCounter.setText(StringResourceManager.a().a((Context) this, R.string.ui_palettes, paletteList.size()));
		adapter.notifyDataSetChanged();
	}

	// ------------------------------------------------------------------
	// Adapter (row inflated with kp)
	// ------------------------------------------------------------------

	public class PaletteViewAdapter extends RecyclerView.Adapter<PaletteViewAdapter.ViewHolder> {

		private ArrayList<HashMap<String, Object>> data;
		private OnItemClickListener listener;

		public PaletteViewAdapter(ArrayList<HashMap<String, Object>> arr) {
			data = arr;
		}

		public void setOnItemClickListener(OnItemClickListener listener) {
			this.listener = listener;
		}

		@Override
		public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
			return new ViewHolder(kp.a(parent.getContext(), parent, R.layout.block_manager_view, false));
		}

		@Override
		public void onBindViewHolder(final ViewHolder holder, int position) {
			final HashMap<String, Object> item = data.get(position);

			holder.paletteName.setText(item.get("name").toString());
			holder.paletteCounter.setText(StringResourceManager.a().a(BlocksManagerActivity.this, R.string.ui_blocks, item.get("count").toString()));

			try {
				holder.paletteColor.setBackgroundColor(Color.parseColor(item.get("color").toString()));
			} catch (Exception e) {
				e.printStackTrace();
			}

			holder.itemView.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					if (ki.a()) return;
					int pos = holder.getAdapterPosition();
					if (listener != null && pos != RecyclerView.NO_POSITION) {
						listener.onItemClick(pos, data.get(pos));
					}
				}
			});
		}

		@Override
		public int getItemCount() {
			return data.size();
		}

		public class ViewHolder extends RecyclerView.ViewHolder {
			final TextView paletteName;
			final TextView paletteCounter;
			final View paletteColor;

			public ViewHolder(View itemView) {
				super(itemView);
				paletteColor = itemView.findViewById(R.id.paletteColor);
				paletteName = (TextView) itemView.findViewById(R.id.paletteName);
				paletteCounter = (TextView) itemView.findViewById(R.id.paletteCounter);
			}
		}
	}

	@Deprecated
	public void showMessage(String _s) {
		Toast.makeText(getApplicationContext(), _s, Toast.LENGTH_SHORT).show();
	}

	@Override
	protected void onResume() {
		super.onResume();
		if (adapter != null) loadPalettesFromJson();
	}
}
