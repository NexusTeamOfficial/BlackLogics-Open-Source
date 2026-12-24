package com.nexusteam.internal;

import android.app.Activity;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.nexusteam.blacklogics.R;

/**
 * MaterialAlertDialog wrapper.
 * Custom content is wrapped with horizontal/vertical padding so EditText
 * and other inputs do not overlap title or action buttons.
 *
 * API (unchanged):
 *   a(String)                  → title
 *   b(String)                  → message
 *   a(int)                     → icon res (-1 = none)
 *   a(View)                    → custom content view
 *   a(String, OnClickListener) → positive
 *   b(String, OnClickListener) → negative
 *   c(String, OnClickListener) → neutral (Code Editor)
 *   show() / dismiss()
 */
public class CustomAlertDialog extends Dialog {

    private final Activity activity;

    private String title = "";
    private String message = "";
    private String positiveText = "Yes";
    private String negativeText = "No";
    private String neutralText;
    private int iconRes = -1;
    private View customView;
    private View.OnClickListener positiveListener;
    private View.OnClickListener negativeListener;
    private View.OnClickListener neutralListener;
    private DialogInterface.OnShowListener onShowListener;
    private DialogInterface.OnDismissListener onDismissListener;
    private DialogInterface.OnCancelListener onCancelListener;

    private AlertDialog materialDialog;
    private int styleVariant = 0;

    public CustomAlertDialog(Activity activity) {
        super(activity);
        this.activity = activity;
    }

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
    }

    public void a(String str) {
        this.title = str != null ? str : "";
        if (materialDialog != null) materialDialog.setTitle(this.title);
    }

    public void b(String str) {
        this.message = str != null ? str : "";
        if (materialDialog != null) materialDialog.setMessage(this.message);
    }

    public void a(int i2) {
        this.iconRes = i2;
    }

    public void a(View view) {
        this.customView = view;
    }

    public void a(String str, View.OnClickListener onClickListener) {
        this.positiveText = str != null ? str : "Yes";
        this.positiveListener = onClickListener;
    }

    public void b(String str, View.OnClickListener onClickListener) {
        this.negativeText = str != null ? str : "No";
        this.negativeListener = onClickListener;
    }

    public void c(String str, View.OnClickListener onClickListener) {
        this.neutralText = str;
        this.neutralListener = onClickListener;
    }

    public void c(int style) {
        this.styleVariant = style;
    }

    @Override
    public void setOnShowListener(@Nullable DialogInterface.OnShowListener listener) {
        this.onShowListener = listener;
        if (materialDialog != null) materialDialog.setOnShowListener(listener);
    }

    @Override
    public void setOnDismissListener(@Nullable DialogInterface.OnDismissListener listener) {
        this.onDismissListener = listener;
        if (materialDialog != null) materialDialog.setOnDismissListener(listener);
    }

    @Override
    public void setOnCancelListener(@Nullable DialogInterface.OnCancelListener listener) {
        this.onCancelListener = listener;
        if (materialDialog != null) materialDialog.setOnCancelListener(listener);
    }

    /** dp → px */
    private int dp(int v) {
        return (int) TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, v,
            activity.getResources().getDisplayMetrics());
    }

    /**
     * Wrap custom view so it has clean spacing from Material title / buttons.
     * Also detaches from previous parent and trims huge outer padding that
     * property_popup_* layouts often carry (causes overlap / cut-off).
     */
    private View wrapCustomView(View raw) {
        if (raw == null) return null;

        // Detach if already attached
        try {
            if (raw.getParent() instanceof ViewGroup) {
                ((ViewGroup) raw.getParent()).removeView(raw);
            }
        } catch (Throwable ignored) {}

        // Reduce excessive padding on the inflated layout itself
        try {
            int p = dp(4);
            raw.setPadding(
                Math.min(raw.getPaddingLeft(), p * 2),
                Math.min(raw.getPaddingTop(), p),
                Math.min(raw.getPaddingRight(), p * 2),
                Math.min(raw.getPaddingBottom(), p)
            );
        } catch (Throwable ignored) {}

        // Outer wrapper: Material dialogs expect content inset ~24dp sides
        LinearLayout wrap = new LinearLayout(activity);
        wrap.setOrientation(LinearLayout.VERTICAL);
        int h = dp(20);
        int v = dp(8);
        wrap.setPadding(h, v, h, v);
        wrap.setLayoutParams(new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT);
        wrap.addView(raw, lp);
        return wrap;
    }

    @Override
    public void show() {
        if (activity == null || activity.isFinishing()) return;
        try {
            if (android.os.Build.VERSION.SDK_INT >= 17 && activity.isDestroyed()) return;
        } catch (Throwable ignored) {}

        if (materialDialog != null && materialDialog.isShowing()) return;

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(activity);

        if (title != null && title.length() > 0) builder.setTitle(title);
        if (message != null && message.length() > 0) builder.setMessage(message);

        // Icon often looks odd / causes tight title row — only set if valid
        if (iconRes > 0) {
            try { builder.setIcon(iconRes); } catch (Throwable ignored) {}
        }

        if (customView != null) {
            builder.setView(wrapCustomView(customView));
        }

        if (positiveListener != null) {
            final View.OnClickListener pos = positiveListener;
            builder.setPositiveButton(positiveText, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    pos.onClick(customView != null ? customView : new View(activity));
                }
            });
        }

        if (negativeListener != null) {
            final View.OnClickListener neg = negativeListener;
            builder.setNegativeButton(negativeText, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    neg.onClick(customView != null ? customView : new View(activity));
                }
            });
        }

        if (neutralListener != null && neutralText != null && neutralText.length() > 0) {
            final View.OnClickListener neu = neutralListener;
            builder.setNeutralButton(neutralText, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    neu.onClick(customView != null ? customView : new View(activity));
                }
            });
        }

        builder.setCancelable(true);
        materialDialog = builder.create();

        if (onShowListener != null) materialDialog.setOnShowListener(onShowListener);
        if (onDismissListener != null) materialDialog.setOnDismissListener(onDismissListener);
        if (onCancelListener != null) materialDialog.setOnCancelListener(onCancelListener);

        try {
            materialDialog.show();
        } catch (Throwable t) {
            t.printStackTrace();
            return;
        }

        // After show: ensure content area has min height and buttons aren't cramped
        try {
            final android.view.Window w = materialDialog.getWindow();
            if (w != null && w.getDecorView() != null) {
                // slight extra bottom padding so EditText doesn't sit on button bar
                View content = materialDialog.findViewById(android.R.id.custom);
                if (content == null) {
                    content = materialDialog.findViewById(
                        com.google.android.material.R.id.customPanel);
                }
                if (content != null) {
                    content.setPadding(
                        content.getPaddingLeft(),
                        Math.max(content.getPaddingTop(), dp(4)),
                        content.getPaddingRight(),
                        Math.max(content.getPaddingBottom(), dp(8))
                    );
                }
            }
        } catch (Throwable ignored) {}
    }

    @Override
    public void dismiss() {
        try {
            if (materialDialog != null && materialDialog.isShowing()) materialDialog.dismiss();
        } catch (Throwable ignored) {}
        try {
            if (super.isShowing()) super.dismiss();
        } catch (Throwable ignored) {}
    }

    @Override
    public boolean isShowing() {
        try {
            if (materialDialog != null) return materialDialog.isShowing();
        } catch (Throwable ignored) {}
        try {
            return super.isShowing();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public AlertDialog getMaterialDialog() {
        return materialDialog;
    }
}
