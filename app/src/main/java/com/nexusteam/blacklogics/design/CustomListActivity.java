package com.nexusteam.blacklogics.design;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.lib.language.LanguageManager;
import com.nexusteam.internal.manager.EventManager;
import com.nexusteam.internal.manager.ListenerManager;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages the two custom-code stores that EventManager / ListenerManager read:
 *
 *   kind = "events"    -> /storage/emulated/0/.blacklogics/system/events.json
 *   kind = "listeners" -> /storage/emulated/0/.blacklogics/system/listeners.json
 *
 * Tap a card -> edit, long press -> delete, FAB -> create.
 */
public class CustomListActivity extends AppCompatActivity {

    public static final String EXTRA_KIND = "kind";
    public static final String KIND_EVENTS = "events";
    public static final String KIND_LISTENERS = "listeners";

    private static final boolean USE_DYNAMIC_COLORS = true;
    private static final String SYSTEM_DIR = "/storage/emulated/0/.blacklogics/system";
    private static final int GRID_SPAN = 3;

    private final List<Entry> entries = new ArrayList<Entry>();

    private String kind = KIND_EVENTS;
    private CoordinatorLayout root;
    private AppBarLayout appBar;
    private RecyclerView recycler;
    private ExtendedFloatingActionButton fab;
    private View emptyState;
    private GridAdapter adapter;

    static class Entry {
        int index;          // raw position in the json array
        String name = "";
        String subtitle = "";
        int iconRes = 0;
    }

    static String fileNameFor(String kind) {
        return KIND_LISTENERS.equals(kind) ? "listeners.json" : "events.json";
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageManager.apply(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        String requested = getIntent().getStringExtra(EXTRA_KIND);
        if (KIND_LISTENERS.equals(requested)) kind = KIND_LISTENERS;

        setContentView(R.layout.cus_list_m3);

        root = (CoordinatorLayout) findViewById(R.id.root);
        appBar = (AppBarLayout) findViewById(R.id.app_bar);
        recycler = (RecyclerView) findViewById(R.id.recycler);
        fab = (ExtendedFloatingActionButton) findViewById(R.id.fab);
        emptyState = findViewById(R.id.empty_state);

        MaterialToolbar toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        toolbar.setTitle(KIND_LISTENERS.equals(kind)
                ? R.string.cus_listeners_title
                : R.string.cus_events_title);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        ImageView emptyIcon = (ImageView) findViewById(R.id.empty_icon);
        if (emptyIcon != null) {
            emptyIcon.setImageResource(KIND_LISTENERS.equals(kind)
                    ? R.drawable.ic_cus_listener
                    : R.drawable.ic_cus_event);
        }

        ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v,
                                                          @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                recycler.setPadding(dp(12) + sb.left, dp(8), dp(12) + sb.right,
                        dp(96) + sb.bottom);
                CoordinatorLayout.LayoutParams lp =
                        (CoordinatorLayout.LayoutParams) fab.getLayoutParams();
                lp.bottomMargin = dp(16) + sb.bottom;
                lp.rightMargin = dp(16) + sb.right;
                lp.leftMargin = dp(16) + sb.left;
                fab.setLayoutParams(lp);
                return insets;
            }
        });

        recycler.setLayoutManager(new GridLayoutManager(this, GRID_SPAN));
        recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                if (dy > 4) fab.shrink();
                else if (dy < -4) fab.extend();
            }
        });

        adapter = new GridAdapter();
        recycler.setAdapter(adapter);

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openEditor(-1);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    // ------------------------------------------------------------------ data

    private void load() {
        entries.clear();

        JsonArray array = readArray();
        if (array != null) {
            for (int i = 0; i < array.size(); i++) {
                try {
                    JsonObject o = array.get(i).getAsJsonObject();
                    Entry e = new Entry();
                    e.index = i;
                    e.name = stringOf(o, "name");
                    if (e.name.length() == 0) continue;

                    String var = stringOf(o, "var");
                    String listener = stringOf(o, "listener");
                    e.subtitle = var.length() > 0 ? var : listener;

                    if (KIND_LISTENERS.equals(kind)) {
                        e.iconRes = R.drawable.ic_cus_listener;
                    } else {
                        e.iconRes = intOf(o, "icon", 0);
                        if (e.iconRes == 0) e.iconRes = R.drawable.ic_cus_event;
                    }
                    entries.add(e);
                } catch (Exception ignored) {
                }
            }
        }

        adapter.notifyDataSetChanged();

        boolean empty = entries.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        recycler.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    static int intOf(JsonObject o, String key, int def) {
        try {
            if (o.has(key) && !o.get(key).isJsonNull()) return o.get(key).getAsInt();
        } catch (Exception ignored) {
        }
        return def;
    }

    static String stringOf(JsonObject o, String key) {
        try {
            if (o.has(key) && !o.get(key).isJsonNull()) return o.get(key).getAsString();
        } catch (Exception ignored) {
        }
        return "";
    }

    private File storeFile() {
        File dir = new File(SYSTEM_DIR);
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, fileNameFor(kind));
    }

    /** null when the file exists but cannot be parsed — never overwrite that. */
    JsonArray readArray() {
        File f = storeFile();
        if (!f.exists()) return new JsonArray();

        InputStreamReader reader = null;
        try {
            reader = new InputStreamReader(new FileInputStream(f), "UTF-8");
            JsonElement parsed = new JsonParser().parse(reader);
            if (parsed != null && parsed.isJsonArray()) return parsed.getAsJsonArray();
        } catch (Exception e) {
            return null;
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Exception ignored) {
                }
            }
        }
        return null;
    }

    boolean writeArray(JsonArray array) {
        OutputStreamWriter writer = null;
        try {
            writer = new OutputStreamWriter(new FileOutputStream(storeFile()), "UTF-8");
            writer.write(new Gson().toJson(array));
            writer.flush();
            return true;
        } catch (Exception e) {
            return false;
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private boolean deleteAt(int index) {
        JsonArray array = readArray();
        if (array == null || index < 0 || index >= array.size()) return false;
        array.remove(index);
        return writeArray(array);
    }

    // ------------------------------------------------------------------ actions

    private void openEditor(int index) {
        Intent intent = new Intent(getApplicationContext(), CustomEditorActivity.class);
        intent.putExtra(EXTRA_KIND, kind);
        intent.putExtra(CustomEditorActivity.EXTRA_INDEX, index);
        startActivity(intent);
    }

    private void confirmDelete(final Entry entry) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.cus_delete_title)
                .setMessage(getString(R.string.cus_delete_msg, entry.name))
                .setNegativeButton(R.string.common_word_cancel, null)
                .setPositiveButton(R.string.common_word_delete,
                        new android.content.DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(android.content.DialogInterface d, int w) {
                                if (deleteAt(entry.index)) {
                                    refreshManagers();
                                    load();
                                    Snackbar.make(root, R.string.cus_deleted,
                                            Snackbar.LENGTH_SHORT).show();
                                } else {
                                    Snackbar.make(root, R.string.cus_save_fail,
                                            Snackbar.LENGTH_LONG).show();
                                }
                            }
                        })
                .show();
    }

    private void refreshManagers() {
        try {
            if (KIND_LISTENERS.equals(kind)) ListenerManager.getInstance().refresh();
            else EventManager.getInstance().refresh();
        } catch (Throwable ignored) {
        }
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    // ================================================================== adapter

    class GridAdapter extends RecyclerView.Adapter<GridAdapter.VH> {

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.cus_item_grid_m3, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            final Entry entry = entries.get(position);

            try {
                h.icon.setImageResource(entry.iconRes);
            } catch (Exception e) {
                h.icon.setImageResource(R.drawable.ic_cus_icon);
            }

            h.name.setText(entry.name);
            h.subtitle.setText(entry.subtitle);

            h.cell.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openEditor(entry.index);
                }
            });

            h.cell.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    confirmDelete(entry);
                    return true;
                }
            });
        }

        @Override
        public int getItemCount() {
            return entries.size();
        }

        class VH extends RecyclerView.ViewHolder {
            final View cell;
            final ImageView icon;
            final TextView name;
            final TextView subtitle;

            VH(View v) {
                super(v);
                cell = v.findViewById(R.id.cell);
                icon = (ImageView) v.findViewById(R.id.icon);
                name = (TextView) v.findViewById(R.id.name);
                subtitle = (TextView) v.findViewById(R.id.subtitle);
            }
        }
    }
}
