package com.nexusteam.blacklogics.permission;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.nexusteam.blacklogics.R;

import java.util.ArrayList;

/**
 * Material 3 permissions screen.
 *
 * BlackLogics ko sirf ek hi permission chahiye: "All files access" (storage).
 * - Android 11+ : Settings screen khulta hai (Allow access to manage all files)
 * - Android 10 aur neeche : normal READ/WRITE_EXTERNAL_STORAGE dialog
 */
public class PermissionCenterActivity extends AppCompatActivity {

    private static final boolean USE_DYNAMIC_COLORS = true;
    private static final int REQUEST_CODE = 4200;

    private View root;
    private AppBarLayout appBar;
    private RecyclerView recycler;
    private PermAdapter adapter;
    private final ArrayList<Item> items = new ArrayList<Item>();

    private static class Item {
        final String title;
        final String subtitle;
        final int icon;

        Item(String title, String subtitle, int icon) {
            this.title = title;
            this.subtitle = subtitle;
            this.icon = icon;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (USE_DYNAMIC_COLORS) {
            com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        }
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.perm_select_m3);

        root = findViewById(R.id.root);
        appBar = (AppBarLayout) findViewById(R.id.app_bar);
        recycler = (RecyclerView) findViewById(R.id.recycler);

        CollapsingToolbarLayout collapsing =
                (CollapsingToolbarLayout) findViewById(R.id.collapsing);
        if (collapsing != null) collapsing.setTitle(getString(R.string.perm_title));

        TextView note = (TextView) findViewById(R.id.note);
        if (note != null) note.setText(getString(R.string.perm_note));

        MaterialToolbar toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        applyInsets();
        buildItems();

        adapter = new PermAdapter();
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    private void applyInsets() {
        if (root == null) return;
        ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
            @Override
            public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                recycler.setPadding(0, 0, 0, sb.bottom + dp(16));
                return insets;
            }
        });
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    // ------------------------------------------------------------------

    private void buildItems() {
        items.clear();
        items.add(new Item(getString(R.string.perm_storage_title),
                getString(R.string.perm_storage_sub),
                R.drawable.ic_perm_storage));
    }

    /** All files access (API 30+) ya READ/WRITE_EXTERNAL_STORAGE (purane Android). */
    private boolean isGranted() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                return Environment.isExternalStorageManager();
            }
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED
                    && ContextCompat.checkSelfPermission(this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable t) {
            return false;
        }
    }

    private void ask() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Intent i = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                i.addCategory(Intent.CATEGORY_DEFAULT);
                try {
                    startActivity(i);
                } catch (Throwable t) {
                    startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
                }
            } else {
                ActivityCompat.requestPermissions(this, new String[] {
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                }, REQUEST_CODE);
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    // ------------------------------------------------------------------

    private class PermAdapter extends RecyclerView.Adapter<PermAdapter.VH> {

        class VH extends RecyclerView.ViewHolder {
            final ImageView icon;
            final TextView title;
            final TextView subtitle;
            final MaterialButton action;

            VH(View v) {
                super(v);
                icon = (ImageView) v.findViewById(R.id.icon);
                title = (TextView) v.findViewById(R.id.title);
                subtitle = (TextView) v.findViewById(R.id.subtitle);
                action = (MaterialButton) v.findViewById(R.id.action);
            }
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.perm_item_m3, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            final Item it = items.get(position);
            h.icon.setImageResource(it.icon);
            h.title.setText(it.title);
            h.subtitle.setText(it.subtitle);

            boolean granted = isGranted();
            h.action.setText(granted
                    ? getString(R.string.perm_granted) : getString(R.string.perm_grant));
            h.action.setEnabled(!granted);
            h.action.setAlpha(granted ? 0.6f : 1f);

            View.OnClickListener click = new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!isGranted()) {
                        ask();
                        android.widget.Toast.makeText(PermissionCenterActivity.this,
                                getString(R.string.perm_howto),
                                android.widget.Toast.LENGTH_LONG).show();
                    }
                }
            };
            h.action.setOnClickListener(click);
            h.itemView.setOnClickListener(click);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }
    }
}
