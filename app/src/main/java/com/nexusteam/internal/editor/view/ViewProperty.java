package com.nexusteam.internal.editor.view;

import com.nexusteam.internal.ek;
import com.nexusteam.internal.en;
import com.nexusteam.internal.er;
import com.nexusteam.internal.ViewAttrs;
import com.nexusteam.internal.WidgetAttributes;
import com.nexusteam.internal.fl;
import com.nexusteam.internal.gg;
import com.nexusteam.internal.gh;
import com.nexusteam.internal.gi;
import com.nexusteam.internal.gj;
import com.nexusteam.internal.ha;
import com.nexusteam.internal.jg;
import com.nexusteam.internal.kd;
import com.nexusteam.internal.ke;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.kp;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.lf;
import com.nexusteam.internal.ma;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.content.Intent;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.textfield.TextInputLayout;
import android.util.AttributeSet;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.animation.DecelerateInterpolator;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.internal.beans.ViewBean;
import com.nexusteam.internal.lib.ui.CustomHorizontalScrollView;
import com.nexusteam.blacklogics.R;
import java.util.ArrayList;
import java.util.Iterator;

public class ViewProperty extends LinearLayout implements gi {
    
    private final String f1405a = "see_all";
    public String b;
    public ProjectFileBean c;
    private Spinner d;
    public ArrayList<ViewBean> e = new ArrayList<>();
    public c f;
    private gh g = null;
    private CustomHorizontalScrollView h;
    private LinearLayout i;
    private LinearLayout j;
    private ha k;
    private LinearLayout attrStrip;   // M3 attribute chips (AttributeStrip)
    private b l;
    private View m;
    private ViewEvents n;
    public gg o = null;
    public gj p;

    /**
     * "See All" chip -> full property ACTIVITY. Routed through {@link #o} (gg) so the host
     * decides what to open; falls back to a direct Intent when no listener is attached.
     */
    private final com.nexusteam.internal.AttributeStrip.OnSeeAll seeAllHandler =
            new com.nexusteam.internal.AttributeStrip.OnSeeAll() {
                public void onSeeAll(ViewBean bean) {
                    try {
                        if (ViewProperty.this.o != null) {
                            ViewProperty.this.o.a("see_all", bean);
                            return;
                        }
                    } catch (Throwable ignored) {
                    }
                    try {
                        Context ctx = getContext();
                        if (ctx instanceof Activity && ViewProperty.this.b != null
                                && ViewProperty.this.c != null) {
                            Intent intent = new Intent(ctx,
                                    com.nexusteam.internal.editor.PropertyActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                            intent.putExtra("sc_id", ViewProperty.this.b);
                            intent.putExtra("bean", bean);
                            intent.putExtra("project_file", ViewProperty.this.c);
                            ((Activity) ctx).startActivity(intent);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            };
    private LinearLayout q;
    public int r;
    private ImageView s;
    public ObjectAnimator t;
    public ObjectAnimator u;
    public boolean v = true;

    /**
     * The id the editor asked for last. bindPropertyData() loads the widget list on a background
     * thread, so the "select this id" call used to arrive BEFORE the list and silently did nothing
     * — the panel then kept showing the previous widget. The id is remembered and re-applied as
     * soon as the new list lands.
     */
    private String pendingId;
    
    /**
     * A property row changed a value (gi). The row already wrote it into the bean; the canvas has
     * to be told, otherwise the preview keeps showing the old value. This method used to be empty,
     * so every value that came through this path was saved but never drawn.
     */
    public void a(String str, Object obj) {
        try {
            if (obj instanceof ViewBean) {
                ViewBean bean = (ViewBean) obj;
                try { ViewAttrs.persist(bean); } catch (Throwable ignored) {}
                if (this.p != null) {
                    this.p.a(bean);       // persist + refreshWidget + history, same as a row change
                }
                b();                       // redraw the rows of the panel
            }
        } catch (Throwable ignored) {
        }
    }
    
    public ViewProperty(Context context) {
        super(context);
        a(context);
    }
    
    public ViewProperty(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        a(context);
    }
    
    private void a(Context context) {
        kp.a(context, this, R.layout.view_property);
        this.q = (LinearLayout) findViewById(R.id.layout_property_group);
        this.q.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
            }
        });
        this.h = (CustomHorizontalScrollView) findViewById(R.id.hcv_property);
        this.m = findViewById(R.id.property_layout);
        this.i = (LinearLayout) findViewById(R.id.property_contents);
        this.j = (LinearLayout) findViewById(R.id.layout_property_see_all);
        this.n = (ViewEvents) findViewById(R.id.view_event);
        this.h.setOnScrollChangedListener(new CustomHorizontalScrollView.a() {
            public void a(int i, int i2, int i3, int i4) {
                if (Math.abs(i - i3) <= 5) {
                    return;
                }
                if (i > i3) {
                    if (ViewProperty.this.v) {
                        boolean unused = ViewProperty.this.v = false;
                        ViewProperty.this.d();
                        ViewProperty.this.u.start();
                    }
                } else if (!ViewProperty.this.v) {
                    boolean unused2 = ViewProperty.this.v = true;
                    ViewProperty.this.d();
                    ViewProperty.this.t.start();
                }
            }
        });
        this.s = (ImageView) findViewById(R.id.img_save);
        this.s.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                if (!ki.a()) {
                    ViewProperty.this.f();
                }
            }
        });
        this.d = (Spinner) findViewById(R.id.spn_widget);
        this.f = new c(context, this.e);
        this.d.setAdapter(this.f);
        this.d.setSelection(0);
        this.d.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
            
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long j) {
                ViewProperty.this.f.a(i);
                ViewProperty.this.b((ViewBean) ViewProperty.this.e.get(i));
            }
        });
        e();
        c();
        this.k = new ha(getContext());
        this.k.setOrientation(0);
        com.nexusteam.internal.SafeAdd.add(this.i, this.k);
        applyBottomInset();
        normalizeHeights();
    }
    
    /**
     * Panel window ke bottom par aligned hai aur app edge-to-edge chalti hai, isliye uski
     * aakhri row (Event tab ki 88dp row) nav bar ke neeche chhup jati thi. Bottom padding me
     * nav bar ki height daal dete hain, taaki content nav bar ke upar rahe.
     */
    private void applyBottomInset() {
        try {
            if (android.os.Build.VERSION.SDK_INT >= 20) {
                setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                    @Override
                    public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                        try {
                            int bottom = insets.getSystemWindowInsetBottom();
                            if (bottom > 0) {
                                applyBottomPad(bottom);
                            }
                        } catch (Throwable ignored) {
                        }
                        return insets;
                    }
                });
                requestApplyInsets();
            }
            // Fallback: agar parent insets consume kar leta hai to resource wali height
            applyBottomPad(navBarHeightPx());
        } catch (Throwable ignored) {
        }
    }
    
    private void applyBottomPad(int px) {
        if (px <= 0 || getPaddingBottom() == px) {
            return;
        }
        setPadding(getPaddingLeft(), getPaddingTop(), getPaddingRight(), px);
    }
    
    private int navBarHeightPx() {
        try {
            int id = getResources().getIdentifier("navigation_bar_height", "dimen", "android");
            if (id > 0) {
                return getResources().getDimensionPixelSize(id);
            }
        } catch (Throwable ignored) {
        }
        return dp(48);
    }
    
    /**
     * Basic / Recent tab ke containers ka height wrap_content kar deta hai.
     * view_property layout me inme se kisi ka height match_parent tha, isliye Basic/Recent
     * tap karte hi panel poori screen bhar leta tha (Event tab theek dikhta tha).
     */
    private void normalizeHeights() {
        wrapHeight(this.m);   // property_layout
        wrapHeight(this.i);   // property_contents
        wrapHeight(this.h);   // hcv_property (horizontal scroll)
        wrapHeight(this.k);   // rows container (ha)
        wrapHeight(this.j);   // see-all row
        wrapHeight(this.n);   // view_event
    }
    
    private void wrapHeight(View v) {
        if (v == null) {
            return;
        }
        try {
            ViewGroup.LayoutParams lp = v.getLayoutParams();
            if (lp != null && lp.height != ViewGroup.LayoutParams.WRAP_CONTENT) {
                lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                v.setLayoutParams(lp);
            }
            v.setMinimumHeight(0);
        } catch (Throwable ignored) {
        }
    }
    
    /** Panel ki max height: screen ka 45%. Isse zyada badh kar editor cover nahi hoga. */
    private int maxPanelHeightPx() {
        try {
            return Math.round(getResources().getDisplayMetrics().heightPixels * 0.45f);
        } catch (Throwable t) {
            return dp(320);
        }
    }
    
    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        // view_property.xml me root/hcv/contents ka height ab wrap_content hai, isliye panel
        // apne content jitna hi banta hai. Yahan sirf safety cap: panel screen ke 45% se bada
        // nahi hoga, taaki Basic/Recent kabhi bhi editor ko poora cover na kare.
        int mode = MeasureSpec.getMode(heightMeasureSpec);
        if (mode != MeasureSpec.EXACTLY) {
            int limit = maxPanelHeightPx();
            int size = MeasureSpec.getSize(heightMeasureSpec);
            if (size <= 0 || size > limit) {
                size = limit;
            }
            heightMeasureSpec = MeasureSpec.makeMeasureSpec(size, MeasureSpec.AT_MOST);
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }
    
    private void c() {
        if (this.t == null) {
            this.t = ObjectAnimator.ofFloat(this.j, View.TRANSLATION_Y, new float[]{0.0f});
            this.t.setDuration(400);
            this.t.setInterpolator(new DecelerateInterpolator());
        }
        if (this.u == null) {
            this.u = ObjectAnimator.ofFloat(this.j, View.TRANSLATION_Y, new float[]{kp.a(getContext(), 84.0f)});
            this.u.setDuration(200);
            this.u.setInterpolator(new DecelerateInterpolator());
        }
    }
    
    public void d() {
        if (this.t.isRunning()) {
            this.t.cancel();
        }
        if (this.u.isRunning()) {
            this.u.cancel();
        }
    }
    
    public void setOnPropertyValueChangedListener(gj gjVar) {
        this.p = gjVar;
        this.k.setOnPropertyValueChangedListener(new gj() {
            public void a(ViewBean viewBean) {
                if (ViewProperty.this.p != null) {
                    ViewProperty.this.p.a(viewBean);
                }
            }
        });
    }
    
    public void a(String str, ProjectFileBean projectFileBean) {
        this.b = str;
        this.c = projectFileBean;
    }
    
    public void setOnPropertyListener(gg ggVar) {
        this.o = ggVar;
    }
    
    public void setOnEventClickListener(fl flVar) {
        this.n.setOnEventClickListener(flVar);
    }
    
    public void a(String str) {
        this.pendingId = str;
        selectById(str);
    }

    /** Selects the spinner row of this id and repaints the panel. No-op while the id is not in the list yet. */
    private void selectById(String str) {
        if (str == null || str.length() == 0) return;
        for (int i2 = 0; i2 < this.e.size(); i2++) {
            ViewBean bean = this.e.get(i2);
            if (bean == null || !str.equals(bean.id)) continue;
            this.f.a(i2);                      // adapter index first: b() reads it
            if (this.d.getSelectedItemPosition() != i2) {
                this.d.setSelection(i2);       // fires onItemSelected -> repaint
            } else {
                b();                           // same position: setSelection is a no-op, repaint anyway
            }
            return;
        }
    }
    
    public void a(ArrayList<ViewBean> arrayList, ViewBean viewBean) {
        this.e.clear();
        Iterator<ViewBean> it = arrayList.iterator();
        while (it.hasNext()) {
            this.e.add(it.next());
        }
        if (viewBean != null) {
            this.e.add(0, viewBean);
        }
        this.f.notifyDataSetChanged();
        // the list arrived AFTER the editor asked for an id -> select it now (this is the fix for
        // "naya widget daala par property me purane widget ki id dikh rahi hai")
        selectById(this.pendingId);
    }
    
    public void setOnPropertyTargetChangeListener(gh ghVar) {
        this.g = ghVar;
    }
    
    private void e() {
        a(0, R.string.property_group_basic);
        a(1, R.string.property_group_event);
        a(2, R.string.property_group_recent);
    }
    
    private void a(int i2, int i3) {
        a aVar = new a(getContext());
        aVar.a(i2, i3);
        aVar.setTag(Integer.valueOf(i2));
        com.nexusteam.internal.SafeAdd.add(this.q, aVar);
    }
    
    public void a() {
        if (this.k != null) {
            this.k.a();
        }
    }
    
    public void b(ViewBean viewBean) {
        if (this.g != null) {
            this.g.a(viewBean.id);
        }
        if ("_fab".equals(viewBean.id)) {
            this.s.setVisibility(8);
        } else {
            this.s.setVisibility(0);
        }
        this.k.setProjectFileBean(this.c);
        b();
    }
    
    public void b() {
        // tab switch par Basic/Recent ka content full screen na ho
        normalizeHeights();
        for (int i2 = 0; i2 < this.q.getChildCount(); i2++) {
            a aVar = (a) this.q.getChildAt(i2);
            boolean tabSelected = this.r == ((Integer) aVar.getTag()).intValue();
            aVar.setSelected(tabSelected);
            aVar.setTabSelected(tabSelected);
        }
        if (this.f.a() < this.e.size()) {
            ViewBean viewBean = this.e.get(this.f.a());
            // Tab 0 = Basic, 1 = Event, 2 = Recent (see e()). Har branch me dono rows ki
            // visibility set hoti hai: pehle "Recent" ke baad "Event" tap karne par dono rows
            // visible reh jaati thi aur event row panel ke neeche se kat jaati thi.
            if (this.r == 0) {
                this.n.setVisibility(8);
                this.m.setVisibility(0);
                this.j.setVisibility(0);
                this.k.a(this.b, viewBean);
                a(viewBean);
            } else if (this.r == 1) {
                this.j.setVisibility(8);
                this.m.setVisibility(8);
                this.n.setVisibility(0);
                this.n.a(this.b, this.c, viewBean);
            } else {
                this.n.setVisibility(8);
                this.j.setVisibility(8);
                this.m.setVisibility(0);
                this.k.a(viewBean);
            }
        }
    }
    
    public void a(ViewBean viewBean) {
        if (this.l == null) {
            this.l = new b(getContext());
            this.l.a("see_all", R.drawable.color_more_96, R.string.common_word_see_all);
            this.l.a(viewBean);
            com.nexusteam.internal.SafeAdd.add(this.j, this.l);
        } else {
            this.l.a(viewBean);
        }
        // The strip's fixed tiles (text / text_size / text_style / text_color / Button tint …)
        // come from the layout XML and were shown for EVERY widget — a RecyclerView used to
        // offer text attributes. Hide them; the per-widget rows come from ha (classInfo based).
        bindAttributeStrip(viewBean);
        hideLayoutTiles();
        addAttributeTiles(viewBean);
        tidyPanel();
    }

    /**
     * The tile row used to keep the scroll position of the PREVIOUS widget (a short row for the new
     * widget then showed as a big blank gap with one tile far to the right) and an empty chip strip
     * still held its width. Back to the start, strip collapsed when it has nothing.
     */
    private void tidyPanel() {
        try {
            if (this.attrStrip != null) {
                this.attrStrip.setVisibility(this.attrStrip.getChildCount() == 0 ? View.GONE : View.VISIBLE);
            }
            if (this.i != null) this.i.setMinimumWidth(0);
            if (this.h != null) {
                this.h.post(new Runnable() {
                    @Override public void run() {
                        try { ViewProperty.this.h.scrollTo(0, 0); } catch (Throwable ignored) {}
                    }
                });
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Material You attribute chips for the selected widget — per-type list, tap opens the
     * bottom sheet editor (switch / colour swatches / dp slider / text).
     */
    private void bindAttributeStrip(final ViewBean viewBean) {
        if (this.i == null || viewBean == null) return;
        try {
            if (this.attrStrip == null) {
                this.attrStrip = new LinearLayout(getContext());
                this.attrStrip.setOrientation(LinearLayout.HORIZONTAL);
                this.attrStrip.setPadding(0, 0, (int) kp.a(getContext(), 4.0f), 0);
                com.nexusteam.internal.SafeAdd.add(this.i, this.attrStrip, 0);
            }
            com.nexusteam.internal.AttributeStrip.bind(this.attrStrip, viewBean,
                    new com.nexusteam.internal.AttributeStrip.OnChange() {
                        public void onChanged(ViewBean bean) {
                            // refresh the chips + repaint the canvas
                            try {
                                com.nexusteam.internal.AttributeStrip.bind(
                                        ViewProperty.this.attrStrip, bean, this,
                                        shownRowKeys(), seeAllHandler);
                            } catch (Throwable ignored) {
                            }
                            // `o` (gg) opens the property ACTIVITY — that is why a chip change
                            // looked like it did nothing. A value change must go through the
                            // value-changed listener (persist + refreshWidget + history).
                            try {
                                if (ViewProperty.this.p != null) {
                                    ViewProperty.this.p.a(bean);
                                }
                            } catch (Throwable ignored) {
                            }
                        }
                    }, shownRowKeys(), seeAllHandler);
        } catch (Throwable ignored) {
        }
    }

    /** Rows the property panel (ha) really shows: the strip must not repeat them as chips. */
    private java.util.Set<String> shownRowKeys() {
        try {
            return this.k == null ? null : this.k.shownRowKeys();
        } catch (Throwable t) {
            return null;
        }
    }

    /** Hides the generic attribute tiles baked into the strip layout. */
    private void hideLayoutTiles() {
        try {
            if (this.i == null) return;
            for (int i = 0; i < this.i.getChildCount(); i++) {
                View child = this.i.getChildAt(i);
                if (child == null || child == this.k || child == this.attrStrip) continue;   // keep our own rows
                child.setVisibility(View.GONE);
            }
        } catch (Throwable ignore) {
        }
    }

    /**
     * Material 3 widgets (type 200+) have no hand written rows yet. Nothing is added to the
     * panel — the "See All" tile opens a floating attribute list instead, so the tiles can
     * never overlap.
     */
    /**
     * The "See All" tile goes straight to the full property screen.
     * The floating AttributePopup overlay is no longer used anywhere in this panel.
     */
    private void addAttributeTiles(final ViewBean bean) {
        if (bean == null || this.l == null) return;
        try {
            this.l.setOnClickListener(new View.OnClickListener() {
                public void onClick(View view) {
                    if (ViewProperty.this.o != null && ViewProperty.this.c != null) {
                        ViewProperty.this.o.a(ViewProperty.this.c.getXmlName(), bean);
                    }
                }
            });
        } catch (Throwable ignore) {
        }
    }

    private void fixTableRows() {
        com.nexusteam.internal.TableRowFix.apply(this);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    public void f() {
        Context context = getContext();
        Activity activity = null;
        if (context instanceof Activity) {
            activity = (Activity) context;
        } else if (getRootView().getContext() instanceof Activity) {
            activity = (Activity) getRootView().getContext();
        }
        
        if (activity == null) {
            ke.b(getContext(), "Cannot open save dialog — invalid context", 0).show();
            return;
        }
        
        final kd kdVar = new kd(activity);
        kdVar.a(kq.a().a(getContext(), R.string.view_widget_favorites_save_title));
        kdVar.a(R.drawable.ic_bookmark_red_48dp);
        View a2 = kp.a(getContext(), R.layout.property_popup_save_to_favorite);
        ((TextView) a2.findViewById(R.id.tv_favorites_guide)).setText(kq.a().a(getContext(), R.string.view_widget_favorites_save_guide_new));
        final EditText editText = (EditText) a2.findViewById(R.id.ed_input);
        editText.setPrivateImeOptions("defaultInputmode=english;");
        editText.setLines(1);
        editText.setInputType(524289);
        editText.setImeOptions(6);
        final lf lfVar = new lf(getContext(), (TextInputLayout) a2.findViewById(R.id.ti_input), en.f().h());
        kdVar.a(a2);
        kdVar.a(kq.a().a(getContext(), R.string.common_word_save), new View.OnClickListener() {
            public void onClick(View view) {
                if (!ki.a() && lfVar.a()) {
                    String obj = editText.getText().toString();
                    ArrayList<ViewBean> a2 = ma.a(ViewProperty.this.b).a(ViewProperty.this.c.getXmlName(), (ViewBean) ViewProperty.this.e.get(ViewProperty.this.f.a()));
                    Iterator<ViewBean> it = a2.iterator();
                    while (it.hasNext()) {
                        ViewBean next = it.next();
                        String str = next.layout.backgroundResource;
                        String str2 = next.image.resName;
                        if (str != null && !str.equals("NONE") && ma.c(ViewProperty.this.b).h(str) && !ek.f().a(str)) {
                            try {
                                ek.f().a(ViewProperty.this.b, ma.c(ViewProperty.this.b).k(str));
                            } catch (Exception e) {
                                e.printStackTrace();
                                ke.b(ViewProperty.this.getContext(), (CharSequence) e.getMessage(), 0).show();
                            }
                        }
                        if (str2 != null && !str2.equals("default_image") && !str2.equals("NONE") && ma.c(ViewProperty.this.b).h(str2) && !ek.f().a(str2)) {
                            try {
                                ek.f().a(ViewProperty.this.b, ma.c(ViewProperty.this.b).k(str2));
                            } catch (Exception e2) {
                                ke.b(ViewProperty.this.getContext(), (CharSequence) e2.getMessage(), 0).show();
                            }
                        }
                    }
                    try {
                        en.f().a(obj, a2, true);
                        if (ViewProperty.this.o != null) {
                            ViewProperty.this.o.a();
                        }
                        ke.a(ViewProperty.this.getContext(), (CharSequence) kq.a().a(ViewProperty.this.getContext(), R.string.common_message_complete_save), 0).show();
                        kdVar.dismiss();
                    } catch (Exception unused) {
                        ke.a(ViewProperty.this.getContext(), (CharSequence) "duplicated name!!", 0).show();
                    }
                }
            }
        });
        kdVar.b(kq.a().a(getContext(), R.string.common_word_cancel), new View.OnClickListener() {
            public void onClick(View view) {
                kdVar.dismiss();
            }
        });
        kdVar.show();
    }
    
    class c extends BaseAdapter {
        
        Context f1415a;
        int b;
        ArrayList<ViewBean> c;
        
        public long getItemId(int i) {
            return (long) i;
        }
        
        public c(Context context, ArrayList<ViewBean> arrayList) {
            this.f1415a = context;
            this.c = arrayList;
        }
        
        public void a(int i) {
            this.b = i;
        }
        
        public int a() {
            return this.b;
        }
        
        public int getCount() {
            if (this.c == null) {
                return 0;
            }
            return this.c.size();
        }
        
        public Object getItem(int i) {
            return this.c.get(i);
        }
        
        private er a(int i, View view, ViewGroup viewGroup, boolean z, boolean z2) {
            er erVar;
            if (view != null) {
                erVar = (er) view;
            } else {
                erVar = new er(this.f1415a);
                erVar.setTextSize(R.dimen.text_size_body_small);
            }
            erVar.setDropDown(z2);
            ViewBean viewBean = this.c.get(i);
            erVar.a(ViewBean.getViewTypeResId(viewBean.type), viewBean.id, z);
            return erVar;
        }
        
        public View getView(int i, View view, ViewGroup viewGroup) {
            return a(i, view, viewGroup, false, false);
        }
        
        public View getDropDownView(int i, View view, ViewGroup viewGroup) {
            return a(i, view, viewGroup, this.b == i, true);
        }
    }
    
    class b extends LinearLayout implements View.OnClickListener {
        
        String f1414a;
        View b;
        ImageView c;
        TextView d;
        TextView e;
        ViewBean f;
        
        public b(Context context) {
            super(context);
            a(context);
        }
        
        private void a(Context context) {
            kp.a(context, this, R.layout.property_grid_item);
            this.b = findViewById(R.id.property_menu_item);
            this.c = (ImageView) findViewById(R.id.img_icon);
            this.d = (TextView) findViewById(R.id.tv_title);
            this.e = (TextView) findViewById(R.id.tv_sub_title);
        }
        
        public void a(String str, int i, int i2) {
            this.b.setVisibility(0);
            this.f1414a = str;
            this.c.setImageResource(i);
            this.d.setText(kq.a().a(getContext(), i2));
            this.d.setTextColor(MaterialColors.getColor(this, com.google.android.material.R.attr.colorPrimary, -27365));
            setOnClickListener(this);
        }
        
        public void a(ViewBean viewBean) {
            this.f = viewBean;
        }
        
        public void onClick(View view) {
            if (ViewProperty.this.o != null) {
                ViewProperty.this.o.a(ViewProperty.this.c.getXmlName(), this.f);
            }
        }
    }
    
    /** Property tab (Basic / Event / Recent): Material 3 pill, colors come from the theme. */
    class a extends LinearLayout implements View.OnClickListener {

        int f1413a;
        View b;
        TextView c;

        public a(Context context) {
            super(context);
            a(context);
        }

        private int dp(int v) {
            return Math.round(v * getResources().getDisplayMetrics().density);
        }

        private void a(Context context) {
            this.b = this;
            setGravity(Gravity.CENTER);
            setPadding(dp(14), 0, dp(14), 0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, dp(28));
            lp.setMargins(dp(2), 0, dp(2), 0);
            setLayoutParams(lp);

            this.c = new TextView(context);
            this.c.setTextSize(12.0f);
            this.c.setSingleLine(true);
            this.c.setGravity(Gravity.CENTER);
            addView(this.c);
            setTabSelected(false);
        }

        public void setTabSelected(boolean selected) {
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(14));
            if (selected) {
                bg.setColor(MaterialColors.getColor(this,
                        com.google.android.material.R.attr.colorSecondaryContainer, Color.LTGRAY));
                this.c.setTextColor(MaterialColors.getColor(this,
                        com.google.android.material.R.attr.colorOnSecondaryContainer, Color.BLACK));
            } else {
                bg.setColor(Color.TRANSPARENT);
                this.c.setTextColor(MaterialColors.getColor(this,
                        com.google.android.material.R.attr.colorOnSurfaceVariant, Color.DKGRAY));
            }
            setBackground(bg);
        }

        public void a(int i, int i2) {
            this.f1413a = i;
            setTag(Integer.valueOf(i));
            this.c.setText(kq.a().a(getContext(), i2));
            setOnClickListener(this);
        }

        public void onClick(View view) {
            int unused = ViewProperty.this.r = ((Integer) view.getTag()).intValue();
            ViewProperty.this.b();
        }
    }
}
