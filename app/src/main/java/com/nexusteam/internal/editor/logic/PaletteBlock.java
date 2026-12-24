package com.nexusteam.internal.editor.logic;
import com.nexusteam.blacklogics.R;

import com.nexusteam.internal.DebugLog;
import com.nexusteam.internal.fm;
import com.nexusteam.internal.fo;
import com.nexusteam.internal.kp;
import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.nexusteam.internal.lib.ui.CustomHorizontalScrollView;
import com.nexusteam.internal.lib.ui.CustomScrollView;

public class PaletteBlock extends LinearLayout {
    
    public CustomScrollView f1116a;
    public CustomHorizontalScrollView b;
    public LinearLayout c;
    public PaletteSelector d;
    private Context e;
    private android.widget.EditText search;
    private SearchListener searchListener;
    private boolean appending, showingAll;

    /** all = true: append every category; false: reload the selected one. */
    public interface SearchListener {
        void onSearch(boolean all);
    }

    public void setSearchListener(SearchListener listener) {
        this.searchListener = listener;
    }
    private float f = 0.0f;
    private boolean creatingFm = false;
    
    public PaletteBlock(Context context) {
        super(context);
        a(context);
    }
    
    public PaletteBlock(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        a(context);
    }
    
    private void a(Context context) {
        this.e = context;
        kp.a(context, this, R.layout.palette_block);
        this.d = (PaletteSelector) findViewById(R.id.palette_selector);
        this.f1116a = (CustomScrollView) findViewById(R.id.scv);
        this.b = (CustomHorizontalScrollView) findViewById(R.id.hscv);
        this.c = (LinearLayout) findViewById(R.id.block_builder);
        this.search = (android.widget.EditText) findViewById(R.id.et_block_search);
        this.search.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence t, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence t, int start, int before, int count) {
                String query = t.toString().trim().toLowerCase(java.util.Locale.ROOT);
                boolean all = query.length() > 0;
                if (!appending && searchListener != null && all != showingAll) {
                    showingAll = all;
                    appending = true;
                    try {
                        c.removeAllViews();
                        searchListener.onSearch(all);
                    } finally {
                        appending = false;
                    }
                }
                filter(query);
            }

            @Override
            public void afterTextChanged(android.text.Editable t) {
            }
        });
        this.f = kp.a(this.e, 1.0f);
    }
    
    public void setMinWidth(int i) {
        this.f1116a.setMinimumWidth(i - ((int) (this.f * 5.0f)));
        this.b.setMinimumWidth(i - ((int) (this.f * 5.0f)));
        getLayoutParams().width = i;
    }
    
    public void setDragEnabled(boolean z) {
        if (z) {
            this.f1116a.a();
            this.b.a();
            return;
        }
        this.f1116a.b();
        this.b.b();
    }
    
    public void setUseScroll(boolean z) {
        this.f1116a.setUseScroll(z);
        this.b.setUseScroll(z);
    }
    
    public fo a(String str, String str2, String str3) {
        if (creatingFm) {
            DebugLog.e(e, "PaletteBlock", "⚠️ Recursive fm creation prevented: " + str2);
            fm emptyFm = new fm(this.e, -999, "temp", "s", "getArg");
            emptyFm.setBlockType(1);
            return emptyFm;
        }
        creatingFm = true;
        try {
            // gap between palette blocks (same as the 4-arg variant)
            View gap = new View(this.e);
            gap.setLayoutParams(new LinearLayout.LayoutParams(-1, (int) (this.f * 8.0f)));
            this.c.addView(gap);
            fm fmVar = new fm(this.e, -1, str, str2, str3);
            fmVar.setBlockType(1);
            this.c.addView(fmVar);
            return fmVar;
        } finally {
            creatingFm = false;
        }
    }
    
    
    
    public fo a(String str, String str2, String str3, String str4) {
        try {
            View view = new View(this.e);
            view.setLayoutParams(new LinearLayout.LayoutParams(-1, (int) (this.f * 8.0f)));
            this.c.addView(view);
            fm fmVar = new fm(this.e, -1, str, str2, str3, str4);
            fmVar.setBlockType(1);
            this.c.addView(fmVar);
            return fmVar;
        } catch(Exception ez) {
            DebugLog.e(e, "Failed str str2 str3 stré", ez.getMessage());
            View v = new View(this.e);
            return null;
        }
    }
    
    public TextView a(String str) {
        TextView textView = new TextView(this.e);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, (int) (this.f * 40.0f));
        params.topMargin = (int) (this.f * 8.0f);
        textView.setLayoutParams(params);
        android.graphics.drawable.GradientDrawable pill = new android.graphics.drawable.GradientDrawable();
        pill.setCornerRadius(this.f * 20.0f);
        pill.setColor(com.google.android.material.color.MaterialColors.getColor(this, com.google.android.material.R.attr.colorSecondaryContainer));
        textView.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(com.google.android.material.color.MaterialColors.getColor(this, com.google.android.material.R.attr.colorOutlineVariant)), pill, null));
        textView.setText(str);
        textView.setTextSize(12.0f);
        textView.setTextColor(com.google.android.material.color.MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSecondaryContainer));
        textView.setTypeface(android.graphics.Typeface.create("sans-serif-medium", 0));
        textView.setGravity(17);
        textView.setPadding((int) (this.f * 16.0f), 0, (int) (this.f * 16.0f), 0);
        this.c.addView(textView);
        return textView;
    }

    public void a(String str, int i) {
        TextView textView = new TextView(this.e);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, (int) (this.f * 24.0f));
        params.topMargin = (int) (this.f * 16.0f);
        textView.setLayoutParams(params);
        android.graphics.drawable.GradientDrawable dot = new android.graphics.drawable.GradientDrawable();
        dot.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        dot.setColor(i);
        dot.setBounds(0, 0, (int) (this.f * 8.0f), (int) (this.f * 8.0f));
        textView.setCompoundDrawables(dot, null, null, null);
        textView.setCompoundDrawablePadding((int) (this.f * 8.0f));
        textView.setText(str);
        textView.setTextColor(com.google.android.material.color.MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurfaceVariant));
        textView.setTextSize(12.0f);
        textView.setTypeface(null, android.graphics.Typeface.BOLD);
        textView.setGravity(19);
        textView.setPadding((int) (this.f * 4.0f), 0, (int) (this.f * 4.0f), 0);
        this.c.addView(textView);
    }

    public void a() {
        if (this.appending) return;
        this.showingAll = false;
        this.appending = true;
        this.search.setText("");
        this.appending = false;
        this.c.removeAllViews();
    }

    /** Shows only the blocks that match the query; headers, buttons and gaps follow. */
    private void filter(String query) {
        boolean all = query.length() == 0;
        View gap = null;
        for (int n = 0; n < this.c.getChildCount(); n++) {
            View child = this.c.getChildAt(n);
            if (child.getClass() == View.class) {
                gap = child;
                gap.setVisibility(all ? View.VISIBLE : View.GONE);
                continue;
            }
            boolean show = all;
            if (!show && child instanceof fm) {
                StringBuilder text = new StringBuilder();
                if (((fm) child).b != null) text.append(((fm) child).b).append(' ');
                collectText(child, text);
                show = text.toString().toLowerCase(java.util.Locale.ROOT).contains(query);
            }
            child.setVisibility(show ? View.VISIBLE : View.GONE);
            if (show && gap != null) gap.setVisibility(View.VISIBLE);
            gap = null;
        }
    }

    private void collectText(View view, StringBuilder out) {
        if (view instanceof TextView) {
            out.append(((TextView) view).getText()).append(' ');
        } else if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int n = 0; n < group.getChildCount(); n++) {
                collectText(group.getChildAt(n), out);
            }
        }
    }
}
