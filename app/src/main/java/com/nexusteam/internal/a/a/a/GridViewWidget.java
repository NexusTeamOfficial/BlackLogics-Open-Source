package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.TextView;

import com.nexusteam.internal.beans.ViewBean;

import java.util.ArrayList;
import java.util.List;

/**
 * Real editor canvas widget for GridView.
 * Default 3 columns, sample items Item 1..6, real BaseAdapter.
 * Java 7 compatible. Selection overlay AFTER super.onDraw.
 */
public class GridViewWidget extends GridView implements hq {

    private ViewBean viewBean;
    private boolean selected;
    private boolean fixed;
    private Paint paint;
    private float dip;
    private Rect rect;
    private SimpleGridAdapter adapter;
    private int itemCount = 6;
    private int listItemLayout = android.R.layout.simple_list_item_1;

    public GridViewWidget(Context context) {
        super(context);
        initialize(context);
    }

    private void initialize(Context context) {
        dip = kp.a(context, 1.0f);
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStrokeWidth(kp.a(context, 2.0f));
        rect = new Rect();
        setDrawingCacheEnabled(true);
        setNumColumns(3);
        setStretchMode(STRETCH_COLUMN_WIDTH);
        setColumnWidth((int) (72 * dip));
        setHorizontalSpacing((int) (4 * dip));
        setVerticalSpacing((int) (4 * dip));
        // Ensure visible on editor canvas even with wrap_content
        setMinimumWidth((int) (120 * dip));
        setMinimumHeight((int) (96 * dip));
        try {
            setBackgroundColor(0xFFF5F5F5);
        } catch (Throwable ignored) {}
        setListItem(android.R.layout.simple_list_item_1);
        setItemCount(6);
    }

    public void setListItem(int layout) {
        this.listItemLayout = layout;
        adapter = new SimpleGridAdapter(layout);
        setAdapter(adapter);
        setItemCount(itemCount);
    }

    public void setItemCount(int count) {
        if (count < 0) {
            count = 0;
        }
        this.itemCount = count;
        if (adapter == null) {
            return;
        }
        List<String> items = new ArrayList<String>();
        for (int i = 1; i <= count; i++) {
            items.add("Item " + i);
        }
        adapter.setItemList(items);
    }

    public void setColumnCount(int columns) {
        // Android GridView.AUTO_FIT == -1
        if (columns == -1) {
            setNumColumns(AUTO_FIT);
        } else {
            if (columns < 1) columns = 1;
            setNumColumns(columns);
        }
        requestLayout();
        invalidate();
    }

    public void setHorizontalSpacingDp(int dp) {
        setHorizontalSpacing((int) (dp * dip));
    }

    public void setVerticalSpacingDp(int dp) {
        setVerticalSpacing((int) (dp * dip));
    }

    public void setStretchModeValue(int mode) {
        // 0=NONE, 1=STRETCH_SPACING, 2=STRETCH_COLUMN_WIDTH, 3=STRETCH_SPACING_UNIFORM
        setStretchMode(mode);
    }

    public void setColumnWidthDp(int dp) {
        setColumnWidth((int) (dp * dip));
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
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        // Prevent collapse to 0 height on editor canvas when height=wrap_content
        int minH = (int) (96 * dip);
        int minW = (int) (120 * dip);
        int hMode = MeasureSpec.getMode(heightMeasureSpec);
        int hSize = MeasureSpec.getSize(heightMeasureSpec);
        if (hMode == MeasureSpec.UNSPECIFIED || (hMode == MeasureSpec.AT_MOST && hSize < minH)) {
            heightMeasureSpec = MeasureSpec.makeMeasureSpec(Math.max(hSize, minH), MeasureSpec.EXACTLY);
        }
        int wMode = MeasureSpec.getMode(widthMeasureSpec);
        int wSize = MeasureSpec.getSize(widthMeasureSpec);
        if (wMode == MeasureSpec.UNSPECIFIED || (wMode == MeasureSpec.AT_MOST && wSize < minW)) {
            widthMeasureSpec = MeasureSpec.makeMeasureSpec(Math.max(wSize, minW), MeasureSpec.AT_MOST);
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        if (getMeasuredHeight() < minH) {
            setMeasuredDimension(Math.max(getMeasuredWidth(), minW), minH);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (selected) {
            paint.setColor(0x9599d5d0);
            rect.set(0, 0, getMeasuredWidth(), getMeasuredHeight());
            canvas.drawRect(rect, paint);
        } else {
            paint.setColor(0x60000000);
            int w = getMeasuredWidth();
            int h = getMeasuredHeight();
            canvas.drawLine(0f, 0f, (float) w, 0f, paint);
            canvas.drawLine(0f, 0f, 0f, (float) h, paint);
            canvas.drawLine((float) w, 0f, (float) w, (float) h, paint);
            canvas.drawLine(0f, (float) h, (float) w, (float) h, paint);
        }
    }

    @Override
    public void setPadding(int left, int top, int right, int bottom) {
        super.setPadding((int) (left * dip), (int) (top * dip),
                (int) (right * dip), (int) (bottom * dip));
    }

    private static class SimpleGridAdapter extends BaseAdapter {

        private final int layout;
        private List<String> dataList;

        public SimpleGridAdapter(int layout) {
            this.layout = layout;
            this.dataList = new ArrayList<String>();
        }

        public void setItemList(List<String> newList) {
            dataList = newList;
            notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return dataList.size();
        }

        @Override
        public Object getItem(int position) {
            return dataList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = convertView;
            if (view == null) {
                view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
            }
            TextView tv = (TextView) view.findViewById(android.R.id.text1);
            if (tv != null) {
                tv.setText(dataList.get(position));
                // Force visible text on editor canvas (dark-theme safe)
                try { tv.setTextColor(0xFF212121); } catch (Throwable ignored) {}
                try { tv.setBackgroundColor(0xFFE3F2FD); } catch (Throwable ignored) {}
                try {
                    int p = (int) (6 * view.getResources().getDisplayMetrics().density);
                    tv.setPadding(p, p, p, p);
                } catch (Throwable ignored) {}
            }
            return view;
        }
    }
}
