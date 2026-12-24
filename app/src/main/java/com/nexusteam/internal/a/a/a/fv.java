package com.nexusteam.internal;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.cardview.widget.CardView;

import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ProjectLibraryBean;

/**
 * Base library-row CardView used by ManageLibraryActivity.
 *
 * Renders one library entry:
 *   icon     → lib_icon
 *   title    → lib_title
 *   desc     → lib_desc
 *   toggle   → tv_enable  ("ON" / "OFF")
 *
 * The firebase-specific subclass {@link fw} extends this to add three
 * "open in console" buttons.
 *
 * Backward-compat aliases (old obfuscated names):
 *   f163a → context      b → container    c → iconView
 *   d     → titleView    e → descView     f → enableToggle
 */
public class fv extends CardView {

    // Readable field names
    protected Context context;
    protected View container;
    protected ImageView iconView;
    protected TextView titleView;
    protected TextView descView;
    protected TextView enableToggle;

    // ------------------------------------------------------------------
    // Backward-compat aliases (old obfuscated names).
    // Kept so existing subclasses / callers using .b/.c/.d/.e/.f still work.
    // They point to the same instances as the readable names.
    // ------------------------------------------------------------------

    /** @deprecated use {@link #context}. */
    @Deprecated
    protected Context f163a;

    /** @deprecated use {@link #container}. */
    @Deprecated
    protected View b;

    /** @deprecated use {@link #iconView}. */
    @Deprecated
    protected ImageView c;

    /** @deprecated use {@link #titleView}. */
    @Deprecated
    protected TextView d;

    /** @deprecated use {@link #descView}. */
    @Deprecated
    protected TextView e;

    /** @deprecated use {@link #enableToggle}. */
    @Deprecated
    protected TextView f;

    public fv(Context context) {
        super(context);
        this.context = context;
        this.f163a = context;
    }

    /**
     * Inflates the row layout and binds child views.
     * @param layoutResId one of manage_library_common_item / manage_library_firebase_item
     */
    public void a(int layoutResId) {
        kp.a(this.context, this, layoutResId);

        container    = findViewById(R.id.container);
        iconView     = (ImageView) findViewById(R.id.lib_icon);
        titleView    = (TextView) findViewById(R.id.lib_title);
        descView     = (TextView) findViewById(R.id.lib_desc);
        enableToggle = (TextView) findViewById(R.id.tv_enable);

        // Keep deprecated aliases in sync with readable fields.
        b = container;
        c = iconView;
        d = titleView;
        e = descView;
        f = enableToggle;

        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        layoutParams.topMargin    = (int) kp.a(this.context, 4.0f);
        layoutParams.bottomMargin = (int) kp.a(this.context, 4.0f);
        setLayoutParams(layoutParams);
    }

    /**
     * Populates the row from a ProjectLibraryBean.
     */
    public void setData(ProjectLibraryBean library) {
        boolean enabled = ProjectLibraryBean.LIB_USE_Y.equals(library.useYn);

        iconView.setImageResource(
                ProjectLibraryBean.getLibraryIcon(library.libType));
        titleView.setText(
                kq.a().a(getContext(),
                        ProjectLibraryBean.getLibraryResName(library.libType)));
        descView.setText(
                kq.a().a(getContext(),
                        ProjectLibraryBean.getLibraryResDesc(library.libType)));

        enableToggle.setText(enabled ? "ON" : "OFF");
        enableToggle.setSelected(enabled);
    }
}