package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

import android.content.Context;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

/**
 * Date/time pattern selector property row.
 * Preset dropdown + Custom EditText fallback.
 * Java 7 compatible.
 */
public class gdp extends LinearLayout {

    private static final String[] PRESETS = new String[]{
            "hh:mm a",
            "HH:mm",
            "HH:mm:ss",
            "EEE, MMM d",
            "MMM d, yyyy",
            "yyyy-MM-dd",
            "dd/MM/yyyy",
            "dd/MM/yyyy HH:mm",
            "MM/dd/yyyy HH:mm",
            "Custom…"
    };

    private String key;
    private Spinner spinner;
    private EditText customEdit;
    private TextView label;
    private gi listener;
    private float dip;
    private boolean dark;
    private boolean internalChange;

    public gdp(Context context, boolean darkMode) {
        super(context);
        this.dark = darkMode;
        init(context);
    }

    private void init(Context context) {
        dip = kp.a(context, 1.0f);
        setOrientation(LinearLayout.VERTICAL);
        setPadding((int) (8 * dip), (int) (4 * dip), (int) (8 * dip), (int) (4 * dip));

        label = new TextView(context);
        label.setText(StringResourceManager.a().a(this.getContext(), R.string.ui_format_pattern));
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        label.setTextColor(dark ? 0xFFB0B0B0 : 0xFF666666);
        addView(label, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        spinner = new Spinner(context);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                context, android.R.layout.simple_spinner_item, PRESETS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        customEdit = new EditText(context);
        customEdit.setSingleLine(true);
        customEdit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        customEdit.setHint(StringResourceManager.a().a(this.getContext(), R.string.ui_custom_pattern));
        customEdit.setVisibility(View.GONE);
        if (dark) {
            customEdit.setTextColor(Color.WHITE);
            customEdit.setHintTextColor(0xFF888888);
        }

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (internalChange) return;
                if (position == PRESETS.length - 1) {
                    // Custom
                    customEdit.setVisibility(View.VISIBLE);
                    fireValue(customEdit.getText() != null ? customEdit.getText().toString() : "");
                } else {
                    customEdit.setVisibility(View.GONE);
                    fireValue(PRESETS[position]);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        customEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (internalChange) return;
                if (spinner.getSelectedItemPosition() == PRESETS.length - 1) {
                    fireValue(s != null ? s.toString() : "");
                }
            }
        });

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = (int) (2 * dip);
        addView(spinner, lp);
        addView(customEdit, lp);
    }

    private void fireValue(String value) {
        if (listener != null && key != null) {
            listener.a(key, value != null ? value : "");
        }
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }

    public void setValue(String value) {
        internalChange = true;
        if (value == null) value = "";
        int found = -1;
        for (int i = 0; i < PRESETS.length - 1; i++) {
            if (PRESETS[i].equals(value)) {
                found = i;
                break;
            }
        }
        if (found >= 0) {
            spinner.setSelection(found);
            customEdit.setVisibility(View.GONE);
            customEdit.setText("");
        } else {
            spinner.setSelection(PRESETS.length - 1);
            customEdit.setVisibility(View.VISIBLE);
            customEdit.setText(value);
        }
        internalChange = false;
    }

    public String getValue() {
        int pos = spinner.getSelectedItemPosition();
        if (pos == PRESETS.length - 1) {
            return customEdit.getText() != null ? customEdit.getText().toString() : "";
        }
        if (pos >= 0 && pos < PRESETS.length - 1) {
            return PRESETS[pos];
        }
        return "";
    }

    public void setOrientationItem(int orientation) {
        // no-op
    }

    public void setOnPropertyValueChangeListener(gi listener) {
        this.listener = listener;
    }
}
