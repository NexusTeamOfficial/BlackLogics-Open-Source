package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nexusteam.internal.beans.ViewBean;

import java.util.ArrayList;
import java.util.List;

/**
 * Editor canvas widget for RecyclerView — exact Sketchware Pro ItemRecyclerView pattern.
 * Real RecyclerView + simple adapter with sample items. Java 7 compatible.
 */
public class RecyclerViewWidget extends RecyclerView implements hq {

    private final Paint paint;
    private final Rect rect;
    private final float dip;
    private ViewBean viewBean;
    private boolean selected;
    private boolean fixed;
    private SimpleAdapter adapter;

    public RecyclerViewWidget(Context context) {
        super(context);
        setMinimumWidth((int) kp.a(context, 32.0f));
        setMinimumHeight((int) kp.a(context, 32.0f));
        dip = kp.a(context, 1.0f);
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStrokeWidth(kp.a(context, 2.0f));
        rect = new Rect();
        setDrawingCacheEnabled(true);
        setSaveEnabled(false);
        setLayoutManager(new LinearLayoutManager(context));
        setListItem(android.R.layout.simple_list_item_1);
    }

    public void setListItem(int layout) {
        adapter = new SimpleAdapter(layout);
        setAdapter(adapter);
        setItemCount(3);
    }

    public void setItemCount(int count) {
        List<String> items = new ArrayList<String>();
        for (int i = 1; i <= count; i++) {
            items.add("Recycler item " + i);
        }
        adapter.setItemList(items);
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
    public void onDraw(Canvas canvas) {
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
        super.onDraw(canvas);
    }

    @Override
    public void setPadding(int left, int top, int right, int bottom) {
        super.setPadding((int) (left * dip), (int) (top * dip),
                (int) (right * dip), (int) (bottom * dip));
    }

    private static class SimpleAdapter extends RecyclerView.Adapter<SimpleAdapter.ViewHolder> {

        private final int layout;
        private List<String> dataList;

        public SimpleAdapter(int layout) {
            this.layout = layout;
            this.dataList = new ArrayList<String>();
        }

        public void setItemList(List<String> newList) {
            dataList = newList;
            notifyDataSetChanged();
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            holder.bind(dataList.get(position));
        }

        @Override
        public int getItemCount() {
            return dataList.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            private final TextView textView;

            ViewHolder(View view) {
                super(view);
                textView = (TextView) itemView.findViewById(android.R.id.text1);
            }

            void bind(String itemText) {
                if (textView != null) {
                    textView.setText(itemText);
                }
            }
        }
    }
}
