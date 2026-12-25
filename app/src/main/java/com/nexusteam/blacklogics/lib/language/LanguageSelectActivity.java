package com.nexusteam.blacklogics.lib.language;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.color.DynamicColors;
import com.nexusteam.blacklogics.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Full-screen language picker.
 *
 * <p>One Material You card per language: a round badge with the native initial, the native name,
 * the English name, and a tick on the active one. Tapping a row hands the code to
 * {@link LanguageManager#changeLanguage(Context, String)} — the same call the settings dialog
 * used, so nothing about how the language is stored or applied changes here.</p>
 *
 * <p>Language codes: en, hi, mr, gu, ahr (Khandeshi), ta, te, ml, as, bgc (Haryanvi).</p>
 */
public class LanguageSelectActivity extends AppCompatActivity {

    /** Set false to always use the static palette. */
    private static final boolean USE_DYNAMIC_COLORS = true;

    /** code, native name, English name — order is the display order. */
    private static final String[][] LANGUAGES = {
            {"en", "English", "English"},
            {"hi", "\u0939\u093f\u0928\u094d\u0926\u0940", "Hindi"},
            {"mr", "\u092e\u0930\u093e\u0920\u0940", "Marathi"},
            {"gu", "\u0a97\u0ac1\u0a9c\u0ab0\u0abe\u0aa4\u0ac0", "Gujarati"},
            {"ahr", "\u0916\u093e\u0928\u094d\u0926\u0947\u0936\u0940", "Khandeshi"},
            {"ta", "\u0ba4\u0bae\u0bbf\u0bb4\u0bcd", "Tamil"},
            {"te", "\u0c24\u0c46\u0c32\u0c41\u0c17\u0c41", "Telugu"},
            {"ml", "\u0d2e\u0d32\u0d2f\u0d3e\u0c33\u0c02", "Malayalam"},
            {"as", "\u0985\u09b8\u09ae\u09c0\u09af\u09bc\u09be", "Assamese"},
            {"bgc", "\u0939\u0930\u093f\u092f\u093e\u0923\u0935\u0940", "Haryanvi"},
    };

    private View root;
    private AppBarLayout appBar;
    private View vscroll;
    private RecyclerView recycler;
    private LangAdapter adapter;
    private int selected = 0;

    @Override
    protected void onCreate(Bundle bundle) {
        if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(bundle);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.lang_select_m3);
        applyInsets();

        MaterialToolbar toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    finish();
                }
            });
        }

        this.recycler = (RecyclerView) findViewById(R.id.recycler);
        if (this.recycler != null) {
            this.recycler.setLayoutManager(
                    new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
            this.adapter = new LangAdapter();
            this.recycler.setAdapter(this.adapter);
        }

        this.selected = indexOf(LanguageManager.getLanguage(this));
    }

    private void applyInsets() {
        this.root = findViewById(R.id.root);
        this.appBar = (AppBarLayout) findViewById(R.id.app_bar);
        this.vscroll = findViewById(R.id.recycler);
        if (this.root == null || this.appBar == null || this.vscroll == null) return;

        ViewCompat.setOnApplyWindowInsetsListener(this.root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v,
                                                          @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                vscroll.setPadding(0, 0, 0, sb.bottom);
                return insets;
            }
        });
    }

    private int indexOf(String code) {
        if (code == null) return 0;
        for (int i = 0; i < LANGUAGES.length; i++) {
            if (LANGUAGES[i][0].equals(code)) return i;
        }
        return 0;
    }

    private void applyLanguage(int index) {
        if (index < 0 || index >= LANGUAGES.length) return;
        String code = LANGUAGES[index][0];
        String current = LanguageManager.getLanguage(this);
        if (!code.equals(current)) {
            try {
                LanguageManager.changeLanguage(this, code);
            } catch (Throwable ignored) {
            }
        }
        this.selected = index;
        if (this.adapter != null) this.adapter.notifyDataSetChanged();
        setResult(RESULT_OK);
    }

    // ------------------------------------------------------------------ adapter

    class LangAdapter extends RecyclerView.Adapter<LangAdapter.Holder> {

        @Override
        public Holder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new Holder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.lang_item_m3, parent, false));
        }

        @Override
        public void onBindViewHolder(Holder holder, int position) {
            final int index = position;
            String code = LANGUAGES[index][0];
            String nativeName = LANGUAGES[index][1];
            String englishName = LANGUAGES[index][2];

            holder.badge.setText(nativeName.substring(0, 1));
            holder.nativeName.setText(nativeName);
            holder.englishName.setText(englishName);
            holder.check.setVisibility(index == selected ? View.VISIBLE : View.GONE);
            holder.card.setSelected(index == selected);

            holder.card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    applyLanguage(index);
                }
            });
        }

        @Override
        public int getItemCount() {
            return LANGUAGES.length;
        }

        class Holder extends RecyclerView.ViewHolder {

            final View card;
            final TextView badge;
            final TextView nativeName;
            final TextView englishName;
            final ImageView check;

            Holder(View view) {
                super(view);
                this.card = view.findViewById(R.id.lang_card);
                this.badge = (TextView) view.findViewById(R.id.badge);
                this.nativeName = (TextView) view.findViewById(R.id.name_native);
                this.englishName = (TextView) view.findViewById(R.id.name_english);
                this.check = (ImageView) view.findViewById(R.id.check);
            }
        }
    }
}
