package com.nexusteam.internal;

import com.nexusteam.internal.beans.HistoryViewBean;
import com.nexusteam.internal.beans.ViewBean;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * View-editor undo/redo history manager (per sc_id, keyed by xmlName).
 * Fixed pointer logic to match original Sketchware behaviour.
 */
public class lv {
    private static lv b;

    public String f363a;
    private Map<String, Integer> c = new HashMap<>();          // pointer: next write index / current undo depth
    private Map<String, ArrayList<HistoryViewBean>> d = new HashMap<>();

    public lv(String str) {
        this.f363a = str;
    }

    public static lv a(String str) {
        if (b == null) {
            synchronized (lv.class) {
                if (b == null || !b.f363a.equals(str)) {
                    b = new lv(str);
                }
            }
        }
        return b;
    }

    public static void a() {
        if (b != null) {
            b.f363a = "";
            b.d = null;
            b.c = null;
        }
        b = null;
    }

    /** Truncate future history when a new action is recorded after undo. */
    private void g(String str) {
        if (this.c.containsKey(str)) {
            ArrayList<HistoryViewBean> arrayList = this.d.get(str);
            int intValue = this.c.get(str).intValue();
            if (arrayList != null) {
                for (int size = arrayList.size(); size > intValue; size--) {
                    arrayList.remove(size - 1);
                }
            }
        }
    }

    private void h(String str) {
        if (!this.c.containsKey(str)) {
            b(str);
        }
        this.c.put(str, this.c.get(str).intValue() + 1);
    }

    private void i(String str) {
        if (!this.c.containsKey(str)) {
            b(str);
        }
        int intValue = this.c.get(str).intValue();
        if (intValue != 0) {
            this.c.put(str, intValue - 1);
        }
    }

    private void a(String str, HistoryViewBean historyViewBean) {
        if (!this.d.containsKey(str)) {
            b(str);
        }
        ArrayList<HistoryViewBean> arrayList = this.d.get(str);
        arrayList.add(historyViewBean);
        int max = maxHistoryFor(historyViewBean);
        if (arrayList.size() > max) {
            arrayList.remove(0);
            // pointer stays the same relative to the end; do not increment
        } else {
            h(str);
        }
    }

    /**
     * A snapshot entry holds TWO full copies of the layout (before + after). 50 of those on a
     * 300-widget layout is hundreds of MB — that is what made the editor freeze and then die on
     * big layouts. Keep fewer entries the bigger the layout is.
     */
    private int maxHistoryFor(HistoryViewBean bean) {
        int n = 0;
        try {
            if (bean == null) return 50;
            if (bean.getSnapshotAfter() != null) n = Math.max(n, bean.getSnapshotAfter().size());
            if (bean.getSnapshotBefore() != null) n = Math.max(n, bean.getSnapshotBefore().size());
            if (bean.getAddedData() != null) n = Math.max(n, bean.getAddedData().size());
            if (bean.getRemovedData() != null) n = Math.max(n, bean.getRemovedData().size());
        } catch (Throwable ignored) {}
        if (n > 300) return 6;
        if (n > 150) return 12;
        if (n > 60) return 25;
        return 50;
    }

    public void b(String str) {
        this.d.put(str, new ArrayList<HistoryViewBean>());
        this.c.put(str, 0);
    }

    public void a(String str, ViewBean viewBean) {
        ArrayList<ViewBean> arrayList = new ArrayList<ViewBean>();
        arrayList.add(viewBean);
        a(str, arrayList);
    }

    public void a(String str, ArrayList<ViewBean> arrayList) {
        HistoryViewBean historyViewBean = new HistoryViewBean();
        historyViewBean.actionAdd(arrayList);
        if (!this.d.containsKey(str)) {
            b(str);
        }
        g(str);
        a(str, historyViewBean);
    }

    public void b(String str, ViewBean viewBean) {
        HistoryViewBean historyViewBean = new HistoryViewBean();
        historyViewBean.actionMove(viewBean);
        if (!this.d.containsKey(str)) {
            b(str);
        }
        g(str);
        a(str, historyViewBean);
    }

    public void a(String str, ViewBean viewBean, ViewBean viewBean2) {
        if (viewBean == null || viewBean2 == null) return;
        if (viewBean.isEqual(viewBean2)) return;
        HistoryViewBean historyViewBean = new HistoryViewBean();
        historyViewBean.actionUpdate(viewBean, viewBean2);
        if (!this.d.containsKey(str)) {
            b(str);
        }
        g(str);
        a(str, historyViewBean);
    }

    public void b(String str, ArrayList<ViewBean> arrayList) {
        HistoryViewBean historyViewBean = new HistoryViewBean();
        historyViewBean.actionRemove(arrayList);
        if (!this.d.containsKey(str)) {
            b(str);
        }
        g(str);
        a(str, historyViewBean);
    }

    /**
     * Records one undo step that swaps the whole layout (wrap, duplicate, paste, z-order ...).
     * {@code selectBefore} / {@code selectAfter}: widget id to select after undo / redo.
     */
    public void snapshot(String str, String label, ArrayList<ViewBean> before, ArrayList<ViewBean> after,
                         String selectBefore, String selectAfter) {
        HistoryViewBean historyViewBean = new HistoryViewBean();
        historyViewBean.actionSnapshot(label, before, after, selectBefore, selectAfter);
        if (!this.d.containsKey(str)) {
            b(str);
        }
        g(str);
        a(str, historyViewBean);
    }

    /** canUndo */
    public boolean c(String str) {
        return this.c.containsKey(str) && this.c.get(str).intValue() > 0;
    }

    /**
     * Undo – returns the HistoryViewBean that should be reversed.
     * Original Sketchware logic:
     *   index = pointer - 1;
     *   pointer--;
     *   return list.get(index);
     */
    public HistoryViewBean d(String str) {
        if (!c(str)) {
            return null;
        }
        ArrayList<HistoryViewBean> list = this.d.get(str);
        if (list == null || list.isEmpty()) {
            return null;
        }
        int index = this.c.get(str).intValue() - 1;
        i(str); // decrease pointer
        if (index < 0 || index >= list.size()) {
            return null;
        }
        return list.get(index).clone();
    }

    /** canRedo */
    public boolean e(String str) {
        if (!this.c.containsKey(str)) return false;
        ArrayList<HistoryViewBean> list = this.d.get(str);
        if (list == null) return false;
        return this.c.get(str).intValue() < list.size();
    }

    /**
     * Redo – returns the HistoryViewBean that should be re-applied.
     * Original Sketchware logic:
     *   index = pointer - 1;
     *   pointer++;
     *   return list.get(index + 1);
     */
    public HistoryViewBean f(String str) {
        if (!e(str)) {
            return null;
        }
        ArrayList<HistoryViewBean> list = this.d.get(str);
        if (list == null || list.isEmpty()) {
            return null;
        }
        int index = this.c.get(str).intValue() - 1;
        h(str); // increase pointer
        int redoIndex = index + 1;
        if (redoIndex < 0 || redoIndex >= list.size()) {
            return null;
        }
        return list.get(redoIndex).clone();
    }
}
