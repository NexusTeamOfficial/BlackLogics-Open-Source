package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

import android.content.Context;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TimeZone;

/**
 * Timezone selector property row.
 * Searchable AutoCompleteTextView populated from TimeZone.getAvailableIDs().
 * Java 7 compatible.
 */
public class gtz extends LinearLayout {

    private String key;
    private AutoCompleteTextView actv;
    private TextView label;
    private gi listener;
    private float dip;
    private boolean dark;

    public gtz(Context context, boolean darkMode) {
        super(context);
        this.dark = darkMode;
        init(context);
    }

    private void init(Context context) {
        dip = kp.a(context, 1.0f);
        setOrientation(LinearLayout.VERTICAL);
        setPadding((int) (8 * dip), (int) (4 * dip), (int) (8 * dip), (int) (4 * dip));

        label = new TextView(context);
        label.setText(StringResourceManager.a().a(this.getContext(), R.string.ui_time_zone));
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        label.setTextColor(dark ? 0xFFB0B0B0 : 0xFF666666);
        addView(label, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        actv = new AutoCompleteTextView(context);
        actv.setSingleLine(true);
        actv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        actv.setHint(StringResourceManager.a().a(this.getContext(), R.string.ui_e_g_asia_kolkata));
        actv.setThreshold(1);
        if (dark) {
            actv.setTextColor(Color.WHITE);
            actv.setHintTextColor(0xFF888888);
        }

        // populate all timezones
        String[] ids = TimeZone.getAvailableIDs();
        List<String> list = new ArrayList<String>();
        for (int i = 0; i < ids.length; i++) {
            list.add(ids[i]);
        }
        // put common ones first for convenience
        list.remove("Asia/Kolkata");
        list.remove("UTC");
        list.remove("America/New_York");
        list.remove("Europe/London");
        list.remove("Asia/Tokyo");
        list.add(0, "Asia/Tokyo");
        list.add(0, "Europe/London");
        list.add(0, "America/New_York");
        list.add(0, "UTC");
        list.add(0, "Asia/Kolkata");

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                context, android.R.layout.simple_dropdown_item_1line, list);
        actv.setAdapter(adapter);

        actv.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (listener != null && key != null) {
                    listener.a(key, s != null ? s.toString() : "");
                }
            }
        });

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = (int) (2 * dip);
        addView(actv, lp);
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }

    public void setValue(String value) {
        if (actv != null) {
            actv.setText(value != null ? value : "");
        }
    }

    public String getValue() {
        if (actv != null) {
            return actv.getText() != null ? actv.getText().toString() : "";
        }
        return "";
    }

    public void setOrientationItem(int orientation) {
        // no-op for now; matches other row classes signature
    }

    public void setOnPropertyValueChangeListener(gi listener) {
        this.listener = listener;
    }
}
