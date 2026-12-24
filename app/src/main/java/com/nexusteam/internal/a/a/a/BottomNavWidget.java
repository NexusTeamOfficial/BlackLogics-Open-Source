package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.nexusteam.internal.beans.ViewBean;

/**
 * Editor canvas widget for BottomNavigationView — exact Sketchware Pro ItemBottomNavigationView pattern.
 * Real BottomNavigationView + sample menu items with icons + intercept. Java 7 compatible.
 *
 * Icons: com.google.android.material:material does NOT ship any home/chat/person drawable
 * (its own res/drawable only has mtrl_* widgets parts like mtrl_ic_cancel, mtrl_ic_error,
 * mtrl_ic_arrow_drop_down), so the sample items use the project's own Material vector icons
 * (res/drawable/ic_home_24.xml, ic_chat_24.xml, ic_person_24.xml) when present, and fall back
 * to a framework android.R.drawable icon so this file always compiles and renders.
 */
public class BottomNavWidget extends BottomNavigationView implements hq {

    private final Paint paint;
    private final Rect rect;
    private final float dip;
    private ViewBean viewBean;
    private boolean selected;
    private boolean fixed;

    public BottomNavWidget(Context context) {
        super(context);
        dip = kp.a(context, 1.0f);
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0x9599d5d0);
        rect = new Rect();

        setDrawingCacheEnabled(true);
        setWillNotDraw(false); 
        setFocusable(false);
        setClickable(false);

        // sample items like SP, now with icons
        Menu menu = getMenu();
        addItem(menu, 1, "Home", "ic_home_24", android.R.drawable.ic_menu_compass);
        addItem(menu, 2, "Chat", "ic_chat_24", android.R.drawable.ic_menu_send);
        addItem(menu, 3, "Profile", "ic_person_24", android.R.drawable.ic_menu_myplaces);
    }

    private void addItem(Menu menu, int id, String title, String iconName, int fallbackIcon) {
        MenuItem item = menu.add(Menu.NONE, id, Menu.NONE, title);
        item.setIcon(iconRes(iconName, fallbackIcon));
    }

    /** Project drawable (Material vector icon) if it exists, else the framework icon. */
    private int iconRes(String name, int fallback) {
        try {
            int res = getResources().getIdentifier(name, "drawable", getContext().getPackageName());
            if (res != 0) {
                return res;
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    @Override
    public ViewBean getBean() {
        return viewBean;
    }

    @Override
    public void setBean(ViewBean viewBean) {
        this.viewBean = viewBean;
    }

    @Override
    public boolean getFixed() {
        return fixed;
    }

    public void setFixed(boolean fixed) {
        this.fixed = fixed;
    }

    public boolean getSelection() {
        return selected;
    }

    @Override
    public void setSelection(boolean selected) {
        this.selected = selected;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (selected) {
            rect.set(0, 0, getMeasuredWidth(), getMeasuredHeight());
            canvas.drawRect(rect, paint);
        }
        super.onDraw(canvas);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        return true;
    }

    @Override
    public void setPadding(int left, int top, int right, int bottom) {
        super.setPadding((int) (left * dip), (int) (top * dip),
                (int) (right * dip), (int) (bottom * dip));
    }
}
