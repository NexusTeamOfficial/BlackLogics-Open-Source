package com.nexusteam.blacklogics.permission;

import android.Manifest;
import android.content.Context;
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
 * Material 3 permissions screen — BlackLogics ko jo runtime permissions chahiye
 * (Storage, Camera, Microphone, Location, Notifications, Contacts, Phone, SMS, Nearby devices)
 * wo ek-ek card me dikhte hain, "Grant" dabane pe system dialog aata hai.
 *
 * Language selector (LanguageSelectActivity) / AppCompat manager jaisa hi look:
 * CollapsingToolbar + MaterialCardView rows + RecyclerView.
 */
public class PermissionCenterActivity extends AppCompatActivity {

    private static final boolean USE_DYNAMIC_COLORS = true;
    private static final int REQUEST_CODE = 4200;

    private View root;
    private AppBarLayout appBar;
    private RecyclerView recycler;
    private PermAdapter adapter;
    private final ArrayList<Item> items = new ArrayList<Item>();

    /** Ek permission row. */
    private static class Item {
        final String title;
        final String subtitle;
        final int icon;
        final String[] perms;
        final int minSdk;
        final boolean special;   // "All files access" (Settings screen)

        Item(String title, String subtitle, int icon, String[] perms, int minSdk, boolean special) {
            this.title = title;
            this.subtitle = subtitle;
            this.icon = icon;
            this.perms = perms;
            this.minSdk = minSdk;
            this.special = special;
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
        if (collapsing != null) collapsing.setTitle("Permissions");

        TextView note = (TextView) findViewById(R.id.note);
        if (note != null) {
            note.setText("BlackLogics needs these to build, export and manage your projects.");
        }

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
    // Permission list
    // ------------------------------------------------------------------

    private void buildItems() {
        items.clear();

        items.add(new Item("Storage", "Read and write project files on the device",
                R.drawable.ic_perm_storage,
                new String[] {
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                }, 1, false));

        if (Build.VERSION.SDK_INT >= 30) {
            items.add(new Item("All files access", "Full storage access for project folders",
                    R.drawable.ic_perm_storage, new String[0], 30, true));
        }

        items.add(new Item("Camera", "Take photos for icons and app assets",
                R.drawable.ic_perm_camera,
                new String[] { Manifest.permission.CAMERA }, 1, false));

        items.add(new Item("Microphone", "Record audio for sound resources",
                R.drawable.ic_perm_mic,
                new String[] { Manifest.permission.RECORD_AUDIO }, 1, false));

        items.add(new Item("Location", "Used by apps that read the device location",
                R.drawable.ic_perm_location,
                new String[] {
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                }, 1, false));

        if (Build.VERSION.SDK_INT >= 33) {
            items.add(new Item("Notifications", "Build finished and update alerts",
                    R.drawable.ic_perm_notification,
                    new String[] { Manifest.permission.POST_NOTIFICATIONS }, 33, false));
        }

        items.add(new Item("Contacts", "Pick contacts for apps that need them",
                R.drawable.ic_perm_contacts,
                new String[] { Manifest.permission.READ_CONTACTS }, 1, false));

        items.add(new Item("Phone", "Make calls from apps you build",
                R.drawable.ic_perm_phone,
                new String[] { Manifest.permission.CALL_PHONE }, 1, false));

        items.add(new Item("SMS", "Send messages from apps you build",
                R.drawable.ic_perm_sms,
                new String[] { Manifest.permission.SEND_SMS }, 1, false));

        if (Build.VERSION.SDK_INT >= 31) {
            items.add(new Item("Nearby devices", "Connect to Bluetooth devices",
                    R.drawable.ic_perm_bluetooth,
                    new String[] { Manifest.permission.BLUETOOTH_CONNECT,
                            Manifest.permission.BLUETOOTH_SCAN }, 31, false));
        }
    }

    private boolean isGranted(Item it) {
        try {
            if (it.special) {
                if (Build.VERSION.SDK_INT >= 30) {
                    return Environment.isExternalStorageManager();
                }
                return true;
            }
            for (int i = 0; i < it.perms.length; i++) {
                if (ContextCompat.checkSelfPermission(this, it.perms[i])
                        != PackageManager.PERMISSION_GRANTED) {
                    return false;
                }
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private void ask(Item it) {
        try {
            if (it.special) {
                if (Build.VERSION.SDK_INT >= 30) {
                    Intent i = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                            Uri.parse("package:" + getPackageName()));
                    startActivity(i);
                }
                return;
            }
            ActivityCompat.requestPermissions(this, it.perms, REQUEST_CODE);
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
    // Adapter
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

            boolean granted = isGranted(it);
            h.action.setText(granted ? "Granted" : "Grant");
            h.action.setEnabled(!granted);
            h.action.setAlpha(granted ? 0.6f : 1f);

            h.action.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ask(it);
                }
            });
            h.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!isGranted(it)) ask(it);
                }
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }
    }
}
