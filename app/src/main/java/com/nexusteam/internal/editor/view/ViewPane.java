package com.nexusteam.internal.editor.view;

import com.nexusteam.internal.Cif;
import com.nexusteam.internal.ViewContainers;
import com.nexusteam.internal.hc;
import com.nexusteam.internal.hq;
import com.nexusteam.internal.hr;
import com.nexusteam.internal.hs;
import com.nexusteam.internal.ht;
import com.nexusteam.internal.hu;
import com.nexusteam.internal.hv;
import com.nexusteam.internal.hw;
import com.nexusteam.internal.hx;
import com.nexusteam.internal.hy;
import com.nexusteam.internal.hz;
import com.nexusteam.internal.ia;
import com.nexusteam.internal.ib;
import com.nexusteam.internal.ic;
import com.nexusteam.internal.id;
import com.nexusteam.internal.ie;
import com.nexusteam.internal.ig;
import com.nexusteam.internal.ih;
import com.nexusteam.internal.ii;
import com.nexusteam.internal.ij;
import com.nexusteam.internal.kp;
import com.nexusteam.internal.ks;
import com.nexusteam.internal.mb;
import com.nexusteam.internal.*;
import android.content.Context;
import android.view.ContextThemeWrapper;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.NinePatch;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.NinePatchDrawable;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import android.util.AttributeSet;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.CalendarView;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import com.nexusteam.internal.beans.ProjectResourceBean;
import com.nexusteam.internal.beans.ViewBean;
import com.nexusteam.blacklogics.R;
import java.util.ArrayList;

public class ViewPane extends RelativeLayout {

	/** pinch zoom / two-finger pan (2 fingers), reset with 3 fingers */
	private CanvasZoom canvasZoom;
	
	private ViewGroup f1401a = null;
	private int b = 99;
	private ArrayList<Object[]> c = new ArrayList<>();
	private Object[] d = null;
	private TextView e;
	private mb f;

	/**
	 * Image retries are bounded: the old code re-posted itself on every pass, so an image that
	 * could never be resolved kept a Runnable plus a full resolver lookup (and, before the index
	 * existed, a recursive walk of the whole project) on the UI thread forever. That is what
	 * froze the view editor. 3 attempts, only while the drawable index is still being built.
	 */
	private static final int IMAGE_RETRY_LIMIT = 3;

	/**
	 * SK Pro ka tareeka: design canvas har re-render par wahi image dobara decode karta tha.
	 * Bade project me (1751 views) isse lag aur OOM dono hote hain. SK Pro ke `ViewPane` me
	 * {@code LruCache<String, Bitmap>} hai jiska size {@code maxMemory/8} hota hai — wahi yahan.
	 */
	private static final android.util.LruCache<String, Bitmap> BITMAP_CACHE =
			new android.util.LruCache<String, Bitmap>((int) (Runtime.getRuntime().maxMemory() / 1024) / 8) {
				@Override
				protected int sizeOf(String key, Bitmap bitmap) {
					return bitmap == null ? 0 : bitmap.getByteCount() / 1024;
				}
			};

	/** Cache se bitmap, warna disk se decode karke cache me daal deta hai. */
	private static Bitmap getCachedBitmap(String path) {
		if (path == null) return null;
		String key = path.trim();
		if (key.length() == 0) return null;
		Bitmap cached = BITMAP_CACHE.get(key);
		if (cached != null && !cached.isRecycled()) return cached;
		try {
			Bitmap bmp = BitmapFactory.decodeFile(key);
			if (bmp != null) BITMAP_CACHE.put(key, bmp);
			return bmp;
		} catch (Throwable t) {
			android.util.Log.e("BL_BITMAP", "decode failed: " + key, t);
			return null;
		}
	}

	/** Screen band hone par cache khali karne ke liye. */
	public static void clearBitmapCache() {
		try {
			BITMAP_CACHE.evictAll();
		} catch (Throwable ignore) {
		}
	}
	private final java.util.WeakHashMap<View, Integer> imageRetries = new java.util.WeakHashMap<View, Integer>();
	
	// set by ViewEditor when a drag starts (finger offset inside the dragged widget + raw start point)
	private int grabX = 0;

	// project theme colours (My Project Settings) — painted on the chrome widgets inside the canvas
	private int themePrimary = 0;
	private int themeOnPrimary = -1;

	/** Called by {@code ViewEditor.refreshThemeColors()} whenever the project colours change. */
	public void setThemeColors(int primary, int onPrimary) {
		this.themePrimary = primary;
		this.themeOnPrimary = onPrimary;
		if (primary != 0) {
			try { com.nexusteam.internal.editor.view.ThemeTint.apply(this, primary, onPrimary); } catch (Throwable ignored) {}
		}
	}
	private int grabY = 0;
	private float dragStartX = 0f;
	private float dragStartY = 0f;
	
	public void setDragInfo(int grabX, int grabY, float startX, float startY) {
		this.grabX = grabX;
		this.grabY = grabY;
		this.dragStartX = startX;
		this.dragStartY = startY;
	}
	
	/** Drop into Frame / Relative / Constraint parent: write real position attributes (see PositionalLayout). */
	private void positionOnDrop(ViewBean viewBean, ViewBean parentBean, ViewGroup container, int rawX, int rawY) {
		boolean sameParent = viewBean.preParent != null && viewBean.preParent.equals(viewBean.parent);
		float slop = kp.a(getContext(), 8.0f);
		if (sameParent && Math.abs(rawX - dragStartX) < slop && Math.abs(rawY - dragStartY) < slop) {
			return; // long-press + release without moving: keep the user's rules
		}
		PositionalLayout.placeOnDrop(getContext(), getScaleX(), viewBean, parentBean, container,
		rawX - this.grabX, rawY - this.grabY);
	}
	
	public ViewPane(Context context) {
		super(context);
		a(context);
	}
	
	public ViewPane(Context context, AttributeSet attributeSet) {
		super(context, attributeSet);
		a(context);
	}
	
	private void a(Context context) {
		setBackgroundColor(-1);
		b();
		e();
	}
	
	private void e() {
		this.e = new TextView(getContext());
		this.e.setBackgroundResource(R.drawable.highlight);
		this.e.setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
		this.e.setVisibility(8);
	}
	
	public View a(ViewBean viewBean) {
		View findViewWithTag = findViewWithTag("_fab");
		if (findViewWithTag != null) {
			return findViewWithTag;
		}
		hx hxVar = new hx(getContext());
		hxVar.setTag("_fab");
		hxVar.setLayoutParams(new RelativeLayout.LayoutParams(-2, -2));
		hxVar.setFixed(true);
		if (viewBean == null) {
			ViewBean viewBean2 = new ViewBean("_fab", 16);
			viewBean2.layout.marginLeft = 16;
			viewBean2.layout.marginTop = 16;
			viewBean2.layout.marginRight = 16;
			viewBean2.layout.marginBottom = 16;
			viewBean2.layout.layoutGravity = 85;
			hxVar.setBean(viewBean2);
		} else {
			hxVar.setBean(viewBean);
		}
		addView(hxVar);
		a((View) hxVar, hxVar.getBean());
		return hxVar;
	}
	
	public hx getFab() {
		View findViewWithTag = findViewWithTag("_fab");
		if (findViewWithTag == null) {
			return null;
		}
		return (hx) findViewWithTag;
	}
	
	public void a() {
		View findViewWithTag = findViewWithTag("_fab");
		if (findViewWithTag != null) {
			removeView(findViewWithTag);
		}
	}
	
	public void setResourceManager(mb mbVar) {
		this.f = mbVar;
	}
	
	public mb getResourceManager() {
		return this.f;
	}
	
	public void b() {
		ViewBean viewBean = new ViewBean("root", 0);
		viewBean.layout.width = -1;
		viewBean.layout.height = -1;
		viewBean.layout.orientation = 1;
		viewBean.parentType = 0;
		View d2 = d(viewBean);
		((ia) d2).setFixed(true);
		this.f1401a = (ViewGroup) d2;
		// Theme aware canvas: a hardcoded light grey made every dark-theme preview
		// unreadable (dark text colours on a white sheet).
		this.f1401a.setBackgroundColor(previewScreenColor());
		addView(d2);
	}
	
	/**
	 * Background of the previewed screen. It MUST come from the same (light) context the widgets
	 * are built with. It used to come from the IDE theme: in dark mode that gave a black screen
	 * with black widget text on it (unreadable, and the blueprint looked "empty").
	 */
	private int previewScreenColor() {
		int color = this.nightPreview ? 0xFF1C1B1F : 0xFFFFFFFF;
		try {
			Context ctx = getEditorPreviewContext();
			int c = resolveThemeColor(ctx, com.google.android.material.R.attr.colorSurface, 0);
			if (c != 0) {
				double lum = luminance(c);
				// dark preview wants the dark surface, light preview wants the light one — a
				// mismatch means the theme did not resolve and the hardcoded colour is safer
				boolean usable = this.nightPreview ? (lum < 0.6) : (lum > 0.6);
				if (usable) color = 0xFF000000 | (c & 0x00FFFFFF);
			}
		} catch (Throwable ignored) {
		}
		return color;
	}

	/** Resolves a Material 3 theme attribute to an ARGB colour. */
	private int themeColor(int attrResId, int fallback) {
		try {
			android.util.TypedValue tv = new android.util.TypedValue();
			if (getContext().getTheme().resolveAttribute(attrResId, tv, true)) {
				if (tv.resourceId != 0) {
					if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
						return getContext().getColor(tv.resourceId);
					}
					return getContext().getResources().getColor(tv.resourceId);
				}
				return tv.data;
			}
		} catch (Throwable ignored) {
		}
		return fallback;
	}

	public ViewGroup getRoot() {
		return this.f1401a;
	}
	
	public hq a(String str) {
		View view;
		if (str.charAt(0) == '_') {
			view = findViewWithTag(str);
		} else {
			view = this.f1401a.findViewWithTag(str);
		}
		if (view != null && (view instanceof hq)) {
			return (hq) view;
		}
		return null;
	}
	
	public void c() {
		this.f1401a.removeAllViews();
	}
	
	public void a(ViewBean viewBean, int i, int i2) {
		if (this.d != null) {
			View view = (View) this.d[1];
			// a ChipGroup only takes chips, a toggle group only MaterialButtons, a
			// TextInputLayout only an EditText — otherwise the generated XML is invalid
			if (isContainerWidget(view) && !(view instanceof ia)
					&& ViewContainers.allowedChild(beanTypeOf(view), viewBean.type)) {
				ViewBean parentBean = ((hq) view).getBean();
				viewBean.preIndex = viewBean.index;
				viewBean.index = ((Integer) this.d[2]).intValue();
				viewBean.preParent = viewBean.parent;
				viewBean.parent = view.getTag().toString();
				viewBean.parentType = parentBean.type;
				positionOnDrop(viewBean, parentBean, (ViewGroup) view, i, i2);
				if (parentBean.type == 12 || parentBean.type == 45) {
					viewBean.layout.height = -2;
				} else if (parentBean.type == 2) {
					viewBean.layout.width = -2;
				} else if (parentBean.type == 42 || parentBean.type == 30) {
					viewBean.layout.width = -1; // Sketchware Pro: a widget dropped into a CardView is match_parent wide
				}
				// A segmented button IS a MaterialButtonToggleGroup whose segments use the outlined
				// button style (Material has no "SegmentedButton" class). Give the dropped button
				// that style, so the canvas and the exported XML both show real segments.
				if (parentBean.type == 203 && viewBean.type == 29 && styleOf(viewBean) == null) {
					if (viewBean.attrs == null) {
						viewBean.attrs = new java.util.LinkedHashMap<String, String>();
					}
					viewBean.attrs.put("style", "@style/Widget.Material3.Button.OutlinedButton");
				}
			} else if (view instanceof LinearLayout
					&& ViewContainers.allowedChild(beanTypeOf(view), viewBean.type)) {
				PositionalLayout.clearPositionAttrs(viewBean);
				viewBean.preIndex = viewBean.index;
				viewBean.index = ((Integer) this.d[2]).intValue();
				viewBean.preParent = viewBean.parent;
				viewBean.parent = view.getTag().toString();
				viewBean.parentType = 0;
			} else if (view instanceof ii) {
				PositionalLayout.clearPositionAttrs(viewBean);
				viewBean.preIndex = viewBean.index;
				viewBean.index = ((Integer) this.d[2]).intValue();
				viewBean.preParent = viewBean.parent;
				viewBean.parent = view.getTag().toString();
				viewBean.parentType = 12;
				viewBean.layout.height = -2;
			} else if (view instanceof hy) {
				PositionalLayout.clearPositionAttrs(viewBean);
				viewBean.preIndex = viewBean.index;
				viewBean.index = ((Integer) this.d[2]).intValue();
				viewBean.preParent = viewBean.parent;
				viewBean.parent = view.getTag().toString();
				viewBean.parentType = 2;
				viewBean.layout.width = -2;
			}
		} else {
			PositionalLayout.clearPositionAttrs(viewBean);
			viewBean.preIndex = viewBean.index;
			viewBean.preParent = viewBean.parent;
			viewBean.parent = "root";
			viewBean.parentType = 0;
			viewBean.index = -1;
		}
	}
	
	/** The style attribute of a bean (null when it has none). */
	private static String styleOf(ViewBean bean) {
		try {
			if (bean == null || bean.attrs == null) return null;
			String style = bean.attrs.get("style");
			if (style == null) style = bean.attrs.get("app:style");
			return style == null || style.length() == 0 ? null : style;
		} catch (Throwable ignored) {
			return null;
		}
	}

	/** ViewBean type of a canvas view, -1 when it is not an editor widget. */
	private static int beanTypeOf(View view) {
		try {
			if (view instanceof hq) {
				ViewBean bean = ((hq) view).getBean();
				if (bean != null) return bean.type;
			}
		} catch (Throwable ignored) {
		}
		return -1;
	}

	/** ViewBean type of whatever is being dragged (palette tile or canvas widget). */
	private int draggedType() {
		try {
			if (this.draggedView instanceof il) {
				ViewBean bean = ((il) this.draggedView).getBean();
				if (bean != null) return bean.type;
			}
			if (this.draggedView instanceof hq) {
				ViewBean bean = ((hq) this.draggedView).getBean();
				if (bean != null) return bean.type;
			}
		} catch (Throwable ignored) {
		}
		return -1;
	}

	/** The view the finger is dragging (set by ViewEditor when a drag starts). */
	public void setDraggedView(View view) {
		this.draggedView = view;
	}

	/** LayoutParams for the drag ghost box, picked from the container it is hovering over. */
	private static ViewGroup.LayoutParams ghostParams(ViewGroup parent, int w, int h) {
		if (parent instanceof android.widget.TableRow) {
			return new android.widget.TableRow.LayoutParams(w, h);
		}
		if (parent instanceof androidx.constraintlayout.widget.ConstraintLayout) {
			return new androidx.constraintlayout.widget.ConstraintLayout.LayoutParams(w, h);
		}
		if (parent instanceof com.google.android.material.appbar.AppBarLayout) {
			return new com.google.android.material.appbar.AppBarLayout.LayoutParams(w, h);
		}
		if (parent instanceof com.google.android.material.appbar.CollapsingToolbarLayout) {
			return new com.google.android.material.appbar.CollapsingToolbarLayout.LayoutParams(w, h);
		}
		if (parent instanceof androidx.coordinatorlayout.widget.CoordinatorLayout) {
			return new androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams(w, h);
		}
		if (parent instanceof androidx.appcompat.widget.Toolbar) {
			return new androidx.appcompat.widget.Toolbar.LayoutParams(w, h);
		}
		// TextInputLayout LinearLayout ka subclass hai, par apne andar child ko FrameLayout me
		// rakhta hai. Agar hum LinearLayout.LayoutParams dete hain to onMeasure par crash:
		// ClassCastException: LinearLayout$LayoutParams cannot be cast to FrameLayout$LayoutParams
		if (parent instanceof com.google.android.material.textfield.TextInputLayout) {
			return new FrameLayout.LayoutParams(w, h);
		}
		if (parent instanceof LinearLayout) {
			return new LinearLayout.LayoutParams(w, h);
		}
		if (parent instanceof RelativeLayout) {
			return new RelativeLayout.LayoutParams(w, h);
		}
		// FrameLayout and every other ViewGroup (FlowLayout, DrawerLayout, CoordinatorLayout ...)
		return new FrameLayout.LayoutParams(w, h);
	}
	
	public void a(boolean z) {
		hideGhost(this.e);
		hideGhost(this.ghostButton);
		if (z) {
			this.d = null;
		}
	}

	private void hideGhost(View ghost) {
		if (ghost == null) return;
		try {
			ghost.setVisibility(8);
			ViewParent parent = ghost.getParent();
			if (parent != null) {
				((ViewGroup) parent).removeView(ghost);
			}
		} catch (Throwable ignored) {
		}
	}
	
	public void a(int i, int i2, int i3, int i4) {
		Object[] a2 = a(i, i2);
		if (a2 == null) {
			a(true);
			return;
		}
		ViewGroup viewGroup = (ViewGroup) a2[1];
		if (!ViewContainers.allowedChild(beanTypeOf(viewGroup), draggedType())) {
			// this container does not accept the dragged widget — no drop highlight
			a(true);
			return;
		}
		int kind = PositionalLayout.previewKind(viewGroup);
		// A ToggleGroup / SegmentedButton throws for anything that is not a MaterialButton, so the
		// normal ghost (a TextView) was rejected and the drop SHADOW never showed. Use a ghost the
		// container really accepts.
		final View ghost = ghostFor(viewGroup);
		if (this.d != a2) {
			a(true);
			try {
				com.nexusteam.internal.SafeAdd.add(viewGroup, ghost, ((Integer) a2[2]).intValue());
				// params class must match the REAL parent, otherwise the next measure pass throws
				// (ConstraintLayout / RelativeLayout cast their children's params)
				ghost.setLayoutParams(ghostParams(viewGroup, i3, i4));
				ghost.setVisibility(0);
				this.d = a2;
			} catch (IllegalArgumentException | UnsupportedOperationException ex) {
				// restricted parent (TabLayout, etc.) — do not crash the editor
				a(true);
			}
		}
		if (kind != PositionalLayout.K_NONE && ghost.getParent() == viewGroup) {
			// free-position parent: the ghost box follows the finger
			PositionalLayout.movePreview(ghost, viewGroup, getScaleX(), i - this.grabX, i2 - this.grabY, i3, i4);
		}
	}

	/** A drop ghost this container will accept (ToggleGroup: only MaterialButton). */
	private View ghostFor(ViewGroup parent) {
		if (parent instanceof com.google.android.material.button.MaterialButtonToggleGroup) {
			if (this.ghostButton == null) {
				try {
					com.google.android.material.button.MaterialButton button =
							new com.google.android.material.button.MaterialButton(parent.getContext());
					button.setBackgroundResource(R.drawable.highlight);
					button.setClickable(false);
					button.setFocusable(false);
					button.setVisibility(8);
					button.setTag("_ghost");
					this.ghostButton = button;
				} catch (Throwable ignored) {
					return this.e;
				}
			}
			return this.ghostButton;
		}
		return this.e;
	}
	
	public void b(ViewBean viewBean) {
		this.d = null;
		c(viewBean);
		((hr) this.f1401a).setChildScrollEnabled(false);
	}
	
	public void d() {
		a(true);
		this.c = new ArrayList<>();
		((hr) this.f1401a).setChildScrollEnabled(true);
		// root layout container also shows where it is
		PreviewBorders.apply(this.f1401a);
	}
	
	public Object[] a(int i, int i2) {
		Object[] objArr = null;
		int i3 = -1;
		for (int i4 = 0; i4 < this.c.size(); i4++) {
			Object[] objArr2 = this.c.get(i4);
			Rect rect = (Rect) objArr2[0];
			if (i >= rect.left && i < rect.right && i2 >= rect.top && i2 < rect.bottom && i3 < ((Integer) objArr2[3]).intValue()) {
				i3 = ((Integer) objArr2[3]).intValue();
				objArr = objArr2;
			}
		}
		return containerFor(objArr, draggedType());
	}

	/**
	 * The deepest hit under the finger is often a plain widget — a MaterialButton inside a
	 * ToggleGroup, a TextView inside a Card — and a plain widget is not a drop target, so the drop
	 * silently fell back to the root ("drop into the group barely works"). Walk up to the nearest
	 * container and use ITS entry instead.
	 */
	private Object[] containerFor(Object[] hit, int draggedType) {
		if (hit == null) return null;
		View view = (View) hit[1];
		// the hit IS a container that accepts this widget: keep its own entry / insert index
		if (view instanceof ViewGroup && isContainerWidget(view)
				&& ViewContainers.allowedChild(beanTypeOf(view), draggedType)) {
			return hit;
		}
		View current = view;
		while (current != null && current != this.f1401a) {
			// walk up past containers that do not take this widget (a Toolbar, a BottomAppBar …)
			if (current != view && current instanceof ViewGroup && isContainerWidget(current)
					&& ViewContainers.allowedChild(beanTypeOf(current), draggedType)) {
				for (int i = 0; i < this.c.size(); i++) {
					Object[] entry = this.c.get(i);
					if (entry[1] == current) return entry;
				}
				// not registered (single-child container that already has a child): append
				return new Object[]{hit[0], current, Integer.valueOf(-1), hit[3]};
			}
			ViewParent parent = current.getParent();
			current = (parent instanceof View) ? (View) parent : null;
		}
		return hit;
	}
	
	public void c(ViewBean viewBean) {
		a(viewBean, (ia) this.f1401a);
	}
	
	
	private void a(ViewBean viewBean, ia layout) {
		int[] location = new int[2];
		layout.getLocationOnScreen(location);
		
		int gravity = layout.getLayoutGravity();
		int horizontalGravity = gravity & 7;
		int verticalGravity = gravity & 112;
		
		int left = location[0];
		int top = location[1];
		
		int right = (int) (left + layout.getWidth() * getScaleX());
		int bottom = (int) (top + layout.getHeight() * getScaleY());
		
		Rect layoutRect = new Rect(left, top, right, bottom);
		int index = b(layout);
		a(layoutRect, layout, -1, index);
		
		int startX = (int) (location[0] + layout.getPaddingLeft() * getScaleX());
		int startY = (int) (location[1] + layout.getPaddingTop() * getScaleY());
		
		int childCount = layout.getChildCount();
		int lastRight = startX;
		int lastBottom = startY;
		int order = 0;
		
		for (int i = 0; i < childCount; i++) {
			View child = layout.getChildAt(i);
			if (child == null) continue;
			if (child.getTag() == null) continue;
			
			
			if (viewBean != null && viewBean.id != null &&
			viewBean.id.equals(child.getTag())) {
				continue;
			}
			
			if (child.getVisibility() != View.VISIBLE) continue;
			
			int[] childLocation = new int[2];
			child.getLocationOnScreen(childLocation);
			
			if (layout.getOrientation() == LinearLayout.HORIZONTAL) {
				LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) child.getLayoutParams();
				int leftMargin = lp.leftMargin;
				int rightMargin = lp.rightMargin;
				
				if (horizontalGravity == Gravity.LEFT) {
					if (i == 0) {
						int leftX = (int) (childLocation[0] - leftMargin * getScaleX());
						int topY = location[1];
						int bottomY = (int) (topY + layout.getMeasuredHeight() * getScaleY());
						Rect rect = new Rect(lastRight, topY, leftX, bottomY);
						a(rect, layout, 0, b(layout) + 1);
					}
					int w = (int) ((leftMargin + child.getMeasuredWidth() + rightMargin) * getScaleX());
					int newRight = lastRight + w;
					int topY = location[1];
					int bottomY = (int) (topY + layout.getMeasuredHeight() * getScaleY());
					Rect rect = new Rect(lastRight, topY, newRight, bottomY);
					a(rect, layout, order++, b(layout) + 1);
					lastRight = newRight;
				} else if (horizontalGravity == Gravity.RIGHT) {
					int leftX = (int) (childLocation[0] - leftMargin * getScaleX());
					int topY = location[1];
					int bottomY = (int) (topY + layout.getMeasuredHeight() * getScaleY());
					Rect rect = new Rect(lastRight, topY, leftX, bottomY);
					a(rect, layout, order++, b(layout) + 1);
					lastRight = (int) (childLocation[0]
					+ (child.getMeasuredWidth() + rightMargin) * getScaleX());
				} else {
					int w = (int) ((leftMargin + child.getMeasuredWidth() + rightMargin) * getScaleX());
					int newRight = lastRight + w;
					int topY = location[1];
					int bottomY = (int) (topY + layout.getMeasuredHeight() * getScaleY());
					Rect rect = new Rect(lastRight, topY, newRight, bottomY);
					a(rect, layout, order++, b(layout) + 1);
					lastRight = newRight;
				}
				
			} else {
				
				LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) child.getLayoutParams();
				int topMargin = lp.topMargin;
				int bottomMargin = lp.bottomMargin;
				
				if (verticalGravity == Gravity.TOP) {
					if (i == 0) {
						int childTop = (int) (childLocation[1] - topMargin * getScaleY());
						int leftX = location[0];
						int rightX = (int) (leftX + layout.getMeasuredWidth() * getScaleX());
						Rect rect = new Rect(leftX, lastBottom, rightX, childTop);
						a(rect, layout, 0, b(layout) + 1);
					}
					int h = (int) ((topMargin + child.getMeasuredHeight() + bottomMargin) * getScaleY());
					int newBottom = lastBottom + h;
					int leftX = location[0];
					int rightX = (int) (leftX + layout.getMeasuredWidth() * getScaleX());
					Rect rect = new Rect(leftX, lastBottom, rightX, newBottom);
					a(rect, layout, order++, b(layout) + 1);
					lastBottom = newBottom;
				} else if (verticalGravity == Gravity.BOTTOM) {
					int childTop = (int) (childLocation[1] - topMargin * getScaleY());
					int leftX = location[0];
					int rightX = (int) (leftX + layout.getMeasuredWidth() * getScaleX());
					Rect rect = new Rect(leftX, lastBottom, rightX, childTop);
					a(rect, layout, order++, b(layout) + 1);
					lastBottom = (int) (childLocation[1]
					+ (child.getMeasuredHeight() + bottomMargin) * getScaleY());
				} else {
					int h = (int) ((topMargin + child.getMeasuredHeight() + bottomMargin) * getScaleY());
					int newBottom = lastBottom + h;
					int leftX = location[0];
					int rightX = (int) (leftX + layout.getMeasuredWidth() * getScaleX());
					Rect rect = new Rect(leftX, lastBottom, rightX, newBottom);
					a(rect, layout, order++, b(layout) + 1);
					lastBottom = newBottom;
				}
			}
			
			
			if (child instanceof ia) {
				a(viewBean, (ia) child);
			} else if (isContainerWidget(child)) {
				a(viewBean, (ViewGroup) child);
			}
		}
	}
	
	
	private void a(ViewBean viewBean, ViewGroup viewGroup) {
		int childCount = viewGroup.getChildCount();
		int i = 0;
		for (int i2 = 0; i2 < childCount; i2++) {
			View childAt = viewGroup.getChildAt(i2);
			if (!(childAt == null || childAt.getTag() == null || ((viewBean != null && viewBean.id != null && childAt.getTag().equals(viewBean.id)) || childAt.getVisibility() != 0))) {
				i++;
				if (childAt instanceof ia) {
					a(viewBean, (ia) childAt);
				} else if (isContainerWidget(childAt)) {
					a(viewBean, (ViewGroup) childAt);
				}
			}
		}
		if (i < 1 || !isSingleChildContainer(viewGroup)) {
			int[] iArr = new int[2];
			viewGroup.getLocationOnScreen(iArr);
			int i3 = iArr[0];
			int i4 = iArr[1];
			a(new Rect(i3, i4, ((int) (((float) viewGroup.getWidth()) * getScaleX())) + i3, ((int) (((float) viewGroup.getHeight()) * getScaleY())) + i4), (View) viewGroup, -1, b((View) viewGroup));
		}
	}
	
	/**
* Any editor widget that is a ViewGroup and whose ViewBean type is a container in
* ViewBeanXmlRegistry is a nested drop target (Linear, scroll views, cards, FrameLayout ...).
*/	
	private static boolean isContainerWidget(View view) {
		if (!(view instanceof ViewGroup) || !(view instanceof hq)) {
			return false;
		}
		ViewBean bean = ((hq) view).getBean();
		return bean != null && ViewBeanXmlRegistry.isContainer(bean.type);
	}
	
	/** Containers that hold exactly one child (scroll views); everything else accepts more drops. */
	private static boolean isSingleChildContainer(View view) {
    if (!(view instanceof hq)) return false;
    ViewBean bean = ((hq) view).getBean();
    return bean != null && (bean.type == 2 || bean.type == 12 || bean.type == 45
    || bean.type == 42 || bean.type == 30
    || bean.type == 59
    || bean.type == 31);   // TextInputLayout holds exactly one EditText
}
	
	private int b(View view) {
		int i = 0;
		while (view != null && view != this.f1401a) {
			i++;
			view = (View) view.getParent();
		}
		return i * 2;
	}
	
	private void a(Rect rect, View view, int i, int i2) {
		this.c.add(new Object[]{rect, view, Integer.valueOf(i), Integer.valueOf(i2)});
	}
	
	public View d(ViewBean viewBean) {
		View view = null;
		try {
			// A Material button variant must be chosen in the CONSTRUCTOR (defStyleAttr) — that is
			// the only way the library itself gives the real style: background, stroke, text colour,
			// ripple. MaterialButton has no runtime "setStyle" variant in Material 1.14.
			if (viewBean.type == 29) {
				view = MaterialButtonWidget.createForBean(getEditorPreviewContext(), viewBean);
			}
			if (view == null) view = createWidgetForType(viewBean.type);
		} catch (Throwable t) {
			android.util.Log.e("ViewPane", "create type=" + viewBean.type + " failed", t);
			view = null;
		}
		if (view == null) {
			try {
				view = new ia(getContext());
			} catch (Throwable t2) {
				view = new android.widget.LinearLayout(getContext());
			}
		}
		int i = this.b + 1;
		this.b = i;
		view.setId(i);
		view.setTag(viewBean.id);
		try {
			if (view instanceof hq) {
				((hq) view).setBean(viewBean);
			}
			a(view, viewBean);
		} catch (Throwable t) {
			android.util.Log.e("ViewPane", "apply attrs type=" + viewBean.type, t);
		}
		return view;
	}
	
	/**
	 * The context every canvas widget is BUILT with. Light is the app's own theme with night forced
	 * off (a DayNight IDE theme would otherwise paint white text on the white design). Dark is the
	 * same theme with night forced on when it really resolves dark, otherwise Material 3 Dark —
	 * that way "Dark theme preview" always gives a readable night palette, even for a light-only
	 * app theme.
	 */
	private Context getEditorPreviewContext() {
		if (this.editorPreviewCtx != null) return this.editorPreviewCtx;
		Context base = getContext();
		try {
			this.editorPreviewCtx = buildPreviewContext(base, this.nightPreview);
		} catch (Throwable t) {
			this.editorPreviewCtx = base;
		}
		return this.editorPreviewCtx;
	}

	private static Context buildPreviewContext(Context base, boolean night) {
		int mode = night
				? android.content.res.Configuration.UI_MODE_NIGHT_YES
				: android.content.res.Configuration.UI_MODE_NIGHT_NO;
		int appTheme = appThemeId();
		// themeId 0 means "no override" — that would silently fall back to the IDE theme
		Context app = themedContext(base, appTheme != 0 ? appTheme : lightThemeId(), mode);
		if (!night) return app;
		// AppTheme is Theme.Material3.Light (not DayNight), so night=YES does NOT darken it.
		// The app ships a real dark theme next to it (AppTheme.Dark, parent Theme.Material3.Dark):
		// use THAT, so the dark preview shows the project's own dark colours instead of the
		// library's default palette.
		int darkApp = appDarkThemeId();
		if (darkApp != 0) {
			Context darkAppCtx = themedContext(base, darkApp, mode);
			if (isDarkSurface(darkAppCtx)) return darkAppCtx;
		}
		if (isDarkSurface(app)) return app;              // DayNight app theme: it already switched
		return themedContext(base, darkThemeId(), mode); // no dark theme at all: Material 3 Dark
	}

	/** The app's own dark theme ({@code AppTheme.Dark} → {@code R.style.AppTheme_Dark}), 0 if none. */
	private static int appDarkThemeId() {
		try {
			Class<?> rStyle = Class.forName("com.nexusteam.blacklogics.R$style");
			return ((Integer) rStyle.getField("AppTheme_Dark").get(null)).intValue();
		} catch (Throwable ignored) {
			return 0;
		}
	}

	/** A theme wrapper with the night flag forced, so the palette does not depend on the IDE theme. */
	private static Context themedContext(Context base, int themeId, int nightMode) {
		ContextThemeWrapper wrapper = new ContextThemeWrapper(base, themeId);
		try {
			android.content.res.Configuration cfg =
					new android.content.res.Configuration(base.getResources().getConfiguration());
			cfg.uiMode = (cfg.uiMode & ~android.content.res.Configuration.UI_MODE_NIGHT_MASK) | nightMode;
			wrapper.applyOverrideConfiguration(cfg);
		} catch (Throwable ignored) {
		}
		return wrapper;
	}

	/** True when the theme of this context resolves a dark colorSurface. */
	private static boolean isDarkSurface(Context ctx) {
		int color = resolveThemeColor(ctx, com.google.android.material.R.attr.colorSurface, 0);
		if (color == 0) return false;
		return luminance(color) < 0.5;
	}

	private static double luminance(int color) {
		int r = (color >> 16) & 0xFF;
		int g = (color >> 8) & 0xFF;
		int b = color & 0xFF;
		return (0.299 * r + 0.587 * g + 0.114 * b) / 255.0;
	}

	private static int resolveThemeColor(Context ctx, int attrResId, int fallback) {
		try {
			android.util.TypedValue tv = new android.util.TypedValue();
			if (!ctx.getTheme().resolveAttribute(attrResId, tv, true)) return fallback;
			if (tv.resourceId != 0) {
				if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
					return ctx.getColor(tv.resourceId);
				}
				return ctx.getResources().getColor(tv.resourceId);
			}
			return tv.data;
		} catch (Throwable ignored) {
			return fallback;
		}
	}

	/**
	 * The app's own theme (AppTheme, a Material 3 theme in this project), by reflection so a renamed
	 * style never breaks the build. 0 when there is none — the caller falls back to Material.
	 */
	private static int appThemeId() {
		try {
			Class<?> rStyle = Class.forName("com.nexusteam.blacklogics.R$style");
			return ((Integer) rStyle.getField("AppTheme").get(null)).intValue();
		} catch (Throwable ignored) {
			return 0;
		}
	}

	/** Material 3 Light → MaterialComponents Light → platform light. */
	private static int lightThemeId() {
		try {
			Class<?> rStyle = Class.forName("com.google.android.material.R$style");
			int themeId = ((Integer) rStyle.getField("Theme_Material3_Light").get(null)).intValue();
			if (themeId != 0) return themeId;
		} catch (Throwable ignored) {
		}
		try {
			return com.google.android.material.R.style.Theme_MaterialComponents_Light;
		} catch (Throwable ignored) {
		}
		return android.R.style.Theme_DeviceDefault_Light;
	}

	/** Material 3 Dark → MaterialComponents Dark → platform dark. */
	private static int darkThemeId() {
		try {
			Class<?> rStyle = Class.forName("com.google.android.material.R$style");
			int themeId = ((Integer) rStyle.getField("Theme_Material3_Dark").get(null)).intValue();
			if (themeId != 0) return themeId;
		} catch (Throwable ignored) {
		}
		// There is no "Theme.MaterialComponents.Dark": the base Theme.MaterialComponents IS the
		// dark theme (Light is the suffix), and there is no android Theme_DeviceDefault_Dark
		// either — Theme.DeviceDefault is already the dark one.
		try {
			return com.google.android.material.R.style.Theme_MaterialComponents;
		} catch (Throwable ignored) {
		}
		return android.R.style.Theme_DeviceDefault;
	}

	/** Night preview on/off. @return true when the value really changed (the caller rebuilds). */
	public boolean setNightPreview(boolean night) {
		if (this.nightPreview == night) return false;
		this.nightPreview = night;
		com.nexusteam.internal.ResourceResolver.setNightMode(night);   // values-night + dark ?attr palette
		this.editorPreviewCtx = null;                       // next widget gets the other palette
		if (this.f1401a != null) {
			this.f1401a.setBackgroundColor(previewScreenColor());
			this.f1401a.invalidate();
		}
		return true;
	}

	public boolean isNightPreview() {
		return this.nightPreview;
	}

	/** Canvas settings → "Animate preview": a widget fades in when it lands on the canvas. */
	public void setAnimatePreview(boolean on) {
		boolean changed = this.animatePreview != on;
		this.animatePreview = on;
		com.nexusteam.internal.ResourceResolver.setAnimationEnabled(on);
		if (changed) {
			try { refreshPreviewAnimations(this, on); } catch (Throwable ignored) {}
		}
	}

	/** Lottie / animated-vector already on the canvas start or stop right away. */
	private static void refreshPreviewAnimations(View v, boolean on) {
		if (v instanceof com.airbnb.lottie.LottieAnimationView) {
			com.airbnb.lottie.LottieAnimationView la = (com.airbnb.lottie.LottieAnimationView) v;
			if (on) {
				try { la.playAnimation(); } catch (Throwable ignored) {}
			} else {
				try { la.cancelAnimation(); la.setProgress(0.35f); } catch (Throwable ignored) {}
			}
		} else if (v instanceof ImageView) {
			v.invalidate();   // VectorXmlDrawable checks the switch on every draw
		}
		if (v instanceof ViewGroup) {
			ViewGroup g = (ViewGroup) v;
			for (int i = 0; i < g.getChildCount(); i++) refreshPreviewAnimations(g.getChildAt(i), on);
		}
	}

	public boolean isAnimatePreview() {
		return this.animatePreview;
	}

	private Context editorPreviewCtx;
	private boolean nightPreview = false;
	private boolean animatePreview = false;

	private View draggedView;
	/** Ghost used when the hovered container only accepts MaterialButtons (ToggleGroup). */
	private View ghostButton;
	
	/** Factory: every registered type must return a non-null hq View. */
	private View createWidgetForType(int type) {
		Context ctx = getEditorPreviewContext();
		switch (type) {
			case 200: return new FloatingActionButtonWidget(ctx); // FloatingActionButton
			case 201: return new ExtendedFloatingActionButtonWidget(ctx); // ExtendedFloatingActionButton
			case 202: return new MaterialButtonToggleGroupWidget(ctx); // MaterialButtonToggleGroup
			case 203: return new SegmentedButtonWidget(ctx); // SegmentedButton
			case 204: return new LinearProgressIndicatorWidget(ctx); // LinearProgressIndicator
			case 205: return new CircularProgressIndicatorWidget(ctx); // CircularProgressIndicator
			case 206: return new ContentLoadingProgressBarWidget(ctx); // ContentLoadingProgressBar
			case 207: return new AppBarLayoutWidget(ctx); // AppBarLayout
			case 208: return new DrawerLayoutWidget(ctx); // DrawerLayout
			case 209: return new NavigationRailViewWidget(ctx); // NavigationRailView
			case 210: return new MaterialCheckBoxWidget(ctx); // MaterialCheckBox
			case 211: return new MaterialRadioButtonWidget(ctx); // MaterialRadioButton
			case 212: return new MaterialSwitchWidget(ctx); // MaterialSwitch
			case 213: return new RangeSliderWidget(ctx); // RangeSlider
			case 214: return new MaterialAutoCompleteTextViewWidget(ctx); // MaterialAutoCompleteTextView
			case 215: return new MaterialDividerWidget(ctx); // MaterialDivider
			case 216: return new AppCompatButtonWidget(ctx); // AppCompatButton
			case 217: return new AppCompatTextViewWidget(ctx); // AppCompatTextView
			case 218: return new AppCompatEditTextWidget(ctx); // AppCompatEditText
			case 219: return new AppCompatImageViewWidget(ctx); // AppCompatImageView
			case 220: return new AppCompatImageButtonWidget(ctx); // AppCompatImageButton
			case 221: return new AppCompatCheckBoxWidget(ctx); // AppCompatCheckBox
			case 222: return new AppCompatRadioButtonWidget(ctx); // AppCompatRadioButton
			case 223: return new AppCompatAutoCompleteTextViewWidget(ctx); // AppCompatAutoCompleteTextView
			case 224: return new AppCompatMultiAutoCompleteTextViewWidget(ctx); // AppCompatMultiAutoCompleteTextView
			case 225: return new AppCompatSpinnerWidget(ctx); // AppCompatSpinner
			case 226: return new AppCompatSeekBarWidget(ctx); // AppCompatSeekBar
			case 227: return new AppCompatRatingBarWidget(ctx); // AppCompatRatingBar
			case 228: return new AppCompatToggleButtonWidget(ctx); // AppCompatToggleButton
			case 229: return new AppCompatCheckedTextViewWidget(ctx); // AppCompatCheckedTextView
			case 230: return new ToolbarWidget(ctx); // Toolbar
			case 231: return new LinearLayoutCompatWidget(ctx); // LinearLayoutCompat
			case 232: return new MaterialTextViewWidget(ctx); // MaterialTextView
			case 233: return new SearchBarWidget(ctx); // SearchBar
			case 0: return new ia(ctx);
			case 1: return new RelativeLayoutWidget(ctx);
			case 2: return new hy(ctx);
			case 3: return new ht(ctx);
			case 4: return new ih(ctx);
			case 5: return new hw(ctx);
			case 6: return new hz(ctx);
			case 7: return new ij(ctx);
			case 8: return new ProgressBarWidget(ctx); // ProgressBar
			case 9: return new ib(ctx);
			case 10: return new Cif(ctx);
			case 11: return new MaterialCheckBoxWidget(ctx);
			case 12: return new ii(ctx);
			case 13: return new ig(ctx);
			case 14: return new ie(ctx);
			case 15: return new hu(ctx);
			case 16: return new MaterialButtonWidget(ctx); // FAB often mapped; fallback button look
			case 17: return new hs(ctx);
			case 18: return new ic(ctx);
			case 19: return new RadioButtonWidget(ctx);
			case 20: return new RadioGroupWidget(ctx);
			case 21: return new RadioButtonWidget(ctx); // ToggleButton → radio-like preview
			case 22: return new RatingBarWidget(ctx);
			case 23: return new NumberPickerWidget(ctx);
			case 24: return new VideoViewWidget(ctx);
			case 25: return new GridViewWidget(ctx);
			case 26: return new AutoCompleteTextViewWidget(ctx);
			case 27: return new DatePickerWidget(ctx);
			case 28: return new TimePickerWidget(ctx);
			case 29: return new MaterialButtonWidget(ctx);
			case 30: return new MaterialCardWidget(ctx);
			case 31: return new TextInputLayoutWidget(ctx);
			case 32: return new TextInputEditWidget(ctx);
			case 33: return new ChipWidget(ctx);
			case 34: return new ChipGroupWidget(ctx); // ChipGroup (a real container: accepts Chips)
			case 35: return new BottomNavWidget(ctx);
			case 36: return new TabLayoutWidget(ctx);
			case 37: return new SwitchMaterialWidget(ctx);
			case 38: return new SliderWidget(ctx);
			case 39: return new RecyclerViewWidget(ctx);
			case 40: return new ViewPagerWidget(ctx);
			case 41: return new ViewPagerWidget(ctx);
			case 42: return new CardViewWidget(ctx);
			case 43: return new ConstraintLayoutWidget(ctx);
			case 44: return new CoordinatorLayoutWidget(ctx); // real CoordinatorLayout
			case 45: return new NestedScrollWidget(ctx);
			case 46: return new LottieWidget(ctx);
			case 47: return new CircleImageViewWidget(ctx);
			case 48: return new NavigationViewWidget(ctx); // real NavigationView
			case 49: return new SearchViewWidget(ctx);
			case 50: return new FrameLayoutWidget(ctx);
			case 51: return new FrameLayoutWidget(ctx);
			case 52: return new FrameLayoutWidget(ctx);
			case 53: return new ImageButtonWidget(ctx);
			case 54: return new ib(ctx); // ExpandableListView -> list preview
			case 55: return new CollapsingToolbarWidget(ctx); // fixed: was wrongly MaterialButton
			case 56: return new ConstraintLayoutWidget(ctx); // MotionLayout is a ConstraintLayout subclass
			case 57: return new ij(ctx); // WebView2 -> WebView preview
			case 58: return new MaterialToolbarWidget(ctx);
			case 59: return new SwipeRefreshWidget(ctx);
			case 60: return new ShapeableImageWidget(ctx);
			case 61: return new CircularProgressWidget(ctx);
			case 62: return new LinearProgressWidget(ctx);
			case 63: return new ChipWidget(ctx);
			case 64: return new ChipWidget(ctx);
			case 65: return new ChipWidget(ctx);
			case 66: return new BottomAppBarWidget(ctx); // real BottomAppBar (a Toolbar)
			case 67: return new SliderWidget(ctx); // MaterialSlider
			case 68: return new PatternLockWidget(ctx); // PatternLockView
			case 69: return new CodeViewWidget(ctx); // CodeView (palette type 69)
			case 70: return new OTPViewWidget(ctx);
			case 71: return new FrameLayoutWidget(ctx); // BubbleLayout is a FrameLayout subclass
			case 72: return new BadgeViewWidget(ctx);
			case 73: return new YoutubePlayerWidget(ctx); // proper YouTube player preview
			case 75: return new hs(ctx); // NativeAdView -> ad view preview
			case 76: return new TabLayoutWidget(ctx);
			case 77: return new TabItemWidget(ctx); // TabItem (not a View — tab label preview)
			case 78: return new hu(ctx); // MaterialCalendarView -> calendar preview
			case 81: return new Cif(ctx); // MaterialSpinner -> spinner preview
			case 82: return new ic(ctx); // MapFragment -> map preview
			case 83: return new ic(ctx); // SupportMapFragment -> map preview
			case 84: return new ic(ctx);
			case 85: return new ic(ctx);
			case 90: return new Cif(ctx); // MaterialSpinner -> spinner preview
			case 91: return new RadioGroupWidget(ctx);
			case 92: return new MaterialCheckBoxWidget(ctx);
			case 93: return new SwitchMaterialWidget(ctx);
			case 94: return new TextInputEditWidget(ctx);
			case 95: return new FrameLayoutWidget(ctx);
			case 96: return new FrameLayoutWidget(ctx);
			case 97: return new SpaceWidget(ctx);
			case 98: return new SpaceWidget(ctx);
			case 100: return new AnalogClockWidget(ctx);
			case 101: return new DigitalClockWidget(ctx);
			case 102: return new SpaceWidget(ctx);
			case 103: return new GenericViewWidget(ctx);
			case 104: return new AppBarLayoutWidget(ctx); // AppBarLayout (legacy number)
			case 105: return new FrameLayoutWidget(ctx);
			case 106: return new ChronometerWidget(ctx);
			case 107: return new ExtendedFabWidget(ctx);
			case 108: return new SpaceWidget(ctx);
			case 109: return new TableRowWidget(ctx);
			case 110: return new MultiAutoCompleteWidget(ctx);
			case 111: return new CheckedTextViewWidget(ctx);
			case 112: return new MaterialDividerWidget(ctx);
			case 113: return new SignInButtonWidget(ctx);
			default:
			return new ia(ctx);
		}
	}
	public void fixTableRows() {
		com.nexusteam.internal.TableRowFix.apply(this);
	}

	public void a(View view) {
		ViewBean bean = ((hq) view).getBean();
		// never keep two canvas views with the same id (stale copy after undo/redo or reload)
		View existing = this.f1401a.findViewWithTag(bean.id);
		if (existing != null && existing != view && existing.getParent() instanceof ViewGroup) {
			((ViewGroup) existing.getParent()).removeView(existing);
		}
		ViewGroup viewGroup = (ViewGroup) this.f1401a.findViewWithTag(bean.parent);
		if (viewGroup == null) {
			// A Sketchware project leaves the root bean's parent empty ("" or its own id), so the
			// lookup found nothing and addView() hit a NullPointerException — the whole canvas
			// reload died and the design screen stayed empty even though the beans were there.
			// Such a bean IS the root: attach it to the canvas container.
			viewGroup = this.f1401a;
			bean.parent = "root";
			bean.parentType = 0;
		}
		// The view was built before it had a parent, so its LayoutParams may be the wrong class
		// for the real parent (a Toolbar child moved into a CollapsingToolbarLayout used to keep
		// Toolbar.LayoutParams and crash onMeasure with "Toolbar$LayoutParams cannot be cast to
		// FrameLayout$LayoutParams"). Rebuild them BEFORE addView.
		try {
			if (PositionalLayout.needsParamFix(viewGroup, view)) {
				ViewLayoutHelper.apply(view, bean, viewGroup);
			}
		} catch (Throwable ignored) {
		}
		try {
			// a TableRow only accepts TableRow.LayoutParams — a plain addView crashes with
			// "LinearLayout$LayoutParams cannot be cast to TableRow$LayoutParams"
			if (viewGroup instanceof android.widget.TableRow) {
				viewGroup.addView(view, bean.index,
						new android.widget.TableRow.LayoutParams(-1, -2));
			} else if (viewGroup instanceof android.widget.LinearLayout
					&& view.getLayoutParams() != null
					&& !(view.getLayoutParams() instanceof android.widget.LinearLayout.LayoutParams)) {
				viewGroup.addView(view, bean.index,
						new android.widget.LinearLayout.LayoutParams(-1, -2));
			} else {
				viewGroup.addView(view, bean.index);
			}
		} catch (IllegalArgumentException | UnsupportedOperationException | IndexOutOfBoundsException ex) {
			// restricted parents (TabLayout only accepts TabItem, etc.) or a stale index:
			// try once more at the end, then give up instead of crashing
			try {
				viewGroup.addView(view);
			} catch (Throwable ignore) {
			}
			return;
		} catch (ClassCastException ex) {
			// last resort: never let a layout-params mismatch crash the editor
			try {
				viewGroup.addView(view);
			} catch (Throwable ignore) {
			}
			return;
		}
		com.nexusteam.internal.TableRowFix.apply(this);
		ViewBean parentBean = (viewGroup instanceof hq) ? ((hq) viewGroup).getBean() : null;
		boolean cardParent = parentBean != null && (parentBean.type == 42 || parentBean.type == 30);
		// The view was built before it had a parent, so its LayoutParams are rebuilt here for the
		// REAL parent. This used to happen only for positional (relative/constraint) parents, so a
		// layout_gravity / layout_weight / layout_below attribute did nothing inside a Linear or
		// Frame layout. ViewLayoutHelper handles every kind — including the gravity attribute —
		// so the widget positions itself from its attributes without dragging.
		boolean layoutParent = viewGroup instanceof android.widget.LinearLayout
				|| viewGroup instanceof android.widget.FrameLayout
				|| viewGroup instanceof android.widget.RelativeLayout
				|| viewGroup instanceof androidx.constraintlayout.widget.ConstraintLayout
				|| viewGroup instanceof androidx.coordinatorlayout.widget.CoordinatorLayout
				|| viewGroup instanceof androidx.appcompat.widget.Toolbar;
		if (layoutParent) {
			try {
				ViewLayoutHelper.apply(view, bean, viewGroup);
			} catch (Throwable t) {
				try { b(view, bean); } catch (Throwable ignored) {}
			}
		} else if (PositionalLayout.kindFor(viewGroup, -1) != PositionalLayout.K_NONE || cardParent) {
			b(view, bean);
		}
		if (viewGroup instanceof hr) {
			((hr) viewGroup).a();
		}
		// every container shows where it is (scroll containers in red), and the parent is no
		// longer "empty" now that this child landed in it
		PreviewBorders.applyDeep(view);
		PreviewBorders.apply(viewGroup);
		// nothing inside a canvas widget may consume the tap: Material widgets ship clickable
		// children (TabLayout TabView, Chip close icon, Spinner arrow), and such a child swallowed
		// the tap before ViewEditor.onTouch ran, so the widget could not be selected any more.
		try { DesignTimeHelper.hardenTree(view); } catch (Throwable ignored) {}
		// project theme colours on the widget that just landed (Toolbar / AppBarLayout ...)
		if (themePrimary != 0) {
			try { com.nexusteam.internal.editor.view.ThemeTint.apply(view, themePrimary, themeOnPrimary); } catch (Throwable ignored) {}
		}
		// "Animate preview": the widget lands with the small fade + rise a real app shows
		if (this.animatePreview) {
			try { PreviewAnimation.enter(view); } catch (Throwable ignored) {}
		}
	}
	
	/**
	 * Re-applies the look of every widget IN PLACE (drawables / colours / styles that were not ready
	 * while the resources were still being scanned). Nothing is rebuilt: the canvas, the selection and the
	 * property panel stay exactly as they are - reloadWidgets() used to slide the panel away and drop the
	 * selection ~1 s after every scan, which looked like the chips "vanishing" and left a blank gap.
	 */
	public void refreshResourceLooks(java.util.List<ViewBean> beans) {
		if (beans == null || this.f1401a == null) return;
		for (int i = 0; i < beans.size(); i++) {
			ViewBean vb = beans.get(i);
			try {
				if (vb == null || vb.id == null) continue;
				View v = this.f1401a.findViewWithTag(vb.id);
				if (v == null) continue;
				if (v instanceof ImageView || v instanceof TextView
						|| v instanceof com.google.android.material.card.MaterialCardView) {
					a(v, vb);
					v.invalidate();
				}
			} catch (Throwable ignored) {}
		}
		invalidate();
	}

	public void e(ViewBean viewBean) {
		ViewGroup viewGroup = (ViewGroup) this.f1401a.findViewWithTag(viewBean.parent);
		viewGroup.removeView(this.f1401a.findViewWithTag(viewBean.id));
		if (viewGroup instanceof hr) {
			((hr) viewGroup).a();
		}
		PreviewBorders.apply(viewGroup);
	}
	
	public hq f(ViewBean viewBean) {
		View findViewWithTag = this.f1401a.findViewWithTag(viewBean.id);
		if (viewBean.id.charAt(0) == '_') {
			findViewWithTag = findViewWithTag(viewBean.id);
		}
		if (viewBean.preParent != null && viewBean.preParent.length() > 0 && !viewBean.parent.equals(viewBean.preParent)) {
			ViewGroup viewGroup = (ViewGroup) this.f1401a.findViewWithTag(viewBean.preParent);
			viewGroup.removeView(findViewWithTag);
			// not every ViewGroup is an hr container (ChipGroup, TextInputLayout, Toolbar ...):
			// the old unguarded cast crashed the editor when a widget moved out of one
			if (viewGroup instanceof hr) {
				((hr) viewGroup).a();
			}
			a(findViewWithTag);
		} else if (viewBean.index != viewBean.preIndex) {
			((ViewGroup) this.f1401a.findViewWithTag(viewBean.parent)).removeView(findViewWithTag);
			a(findViewWithTag);
		}
		viewBean.preId = "";
		viewBean.preIndex = -1;
		viewBean.preParent = "";
		viewBean.preParentType = -1;
		findViewWithTag.setVisibility(0);
		return (hq) findViewWithTag;
	}
	
	public hq g(ViewBean viewBean) {
		View view;
		if (viewBean.preId != null && viewBean.preId.length() > 0 && !viewBean.preId.equals(viewBean.id)) {
			this.f1401a.findViewWithTag(viewBean.preId).setTag(viewBean.id);
			viewBean.preId = "";
		}
		if (viewBean.id.charAt(0) == '_') {
			view = findViewWithTag(viewBean.id);
		} else {
			view = this.f1401a.findViewWithTag(viewBean.id);
		}
		// Sketchware-Pro style: hydrate inject→attrs before applying LayoutParams
		try { ViewAttrs.hydrate(viewBean); } catch (Throwable ignored) {}
		a(view, viewBean);
		PreviewBorders.applyDeep(view);
		// Force progress / material widgets to re-apply attrs after layout size change
		try {
			if (view instanceof CircularProgressWidget) {
				((CircularProgressWidget) view).setBean(viewBean);
			} else if (view instanceof LinearProgressWidget) {
				((LinearProgressWidget) view).setBean(viewBean);
			} else if (view instanceof MaterialDividerWidget) {
				((MaterialDividerWidget) view).setBean(viewBean);
			} else if (view instanceof ShapeableImageWidget) {
				((ShapeableImageWidget) view).setBean(viewBean);
			} else if (view instanceof SignInButtonWidget) {
				((SignInButtonWidget) view).setBean(viewBean);
			} else if (view instanceof MaterialButtonWidget) {
				((MaterialButtonWidget) view).setBean(viewBean);
			} else if (view instanceof TextInputLayoutWidget) {
				((TextInputLayoutWidget) view).setBean(viewBean);
			} else if (view instanceof YoutubePlayerWidget) {
				((YoutubePlayerWidget) view).setBean(viewBean);
			} else if (view instanceof CollapsingToolbarWidget) {
				((CollapsingToolbarWidget) view).setBean(viewBean);
			} else if (view instanceof BadgeViewWidget) {
				((BadgeViewWidget) view).setBean(viewBean);
			} else if (view instanceof LottieWidget) {
				((LottieWidget) view).setBean(viewBean);
			} else if (view instanceof CodeViewWidget) {
				((CodeViewWidget) view).setBean(viewBean);
			} else if (view instanceof PatternLockWidget) {
				((PatternLockWidget) view).setBean(viewBean);
			} else if (view instanceof OTPViewWidget) {
				((OTPViewWidget) view).setBean(viewBean);
			} else if (view instanceof CircleImageViewWidget) {
				((CircleImageViewWidget) view).setBean(viewBean);
			}
		} catch (Throwable ignored) {}
		// SP-style updateRelative / updateRelativeParentViews:
		// After ANY property change, if parent is Relative or Constraint, re-apply rules
		// on this child AND all siblings (sibling id refs depend on each other).
		try {
			if (view != null && view.getParent() instanceof ViewGroup) {
				ViewGroup parent = (ViewGroup) view.getParent();
				int kind = PositionalLayout.kindFor(parent, viewBean.parentType);
				// Also trust stored parentType when real parent kind is ambiguous
				if (kind == PositionalLayout.K_NONE) {
					if (viewBean.parentType == 1) kind = PositionalLayout.K_REL;
					else if (viewBean.parentType == 43 || viewBean.parentType == 56) kind = PositionalLayout.K_CON;
				}
				if (kind == PositionalLayout.K_REL || kind == PositionalLayout.K_CON) {
					// ensure this view id is stable before rules
					if (viewBean.id != null) {
						view.setId(PositionalLayout.idFor(viewBean.id));
					}
					ViewLayoutHelper.apply(view, viewBean, parent);
					if (kind == PositionalLayout.K_REL) {
						ViewLayoutHelper.refreshRelativeChildren(parent);
					} else {
						ViewLayoutHelper.refreshConstraintChildren(parent);
					}
				}
				parent.requestLayout();
				parent.invalidate();
				view.requestLayout();
				view.invalidate();
			}
		} catch (Throwable ignored) {}
		return (hq) view;
	}
	
	/**
	 * Per-widget canvas setup. Wrapped so one bad widget (complex nested layout, odd attribute)
	 * can never take the whole editor down — it just renders without the extra decoration.
	 */
	private void a(View view, ViewBean viewBean) {
		try {
			aInner(view, viewBean);
		} catch (Throwable t) {
			android.util.Log.e("ViewPane", "setup failed for " + (viewBean == null ? "?" : viewBean.id), t);
		}
		// Image goes on LAST and outside the try above: an exception in any look pass used to
		// leave the widget with no image at all (the row showed an empty rectangle).
		try {
			if (view instanceof ImageView
					&& !(view instanceof com.google.android.material.floatingactionbutton.FloatingActionButton)) {
				applyImageLast((ImageView) view, viewBean);
				ensureImageVisible((ImageView) view, viewBean);
			}
		} catch (Throwable ignored) {}
	}

	/**
	 * Whatever an earlier look pass (style, theme attr, tint, alpha) did to the ImageView, the preview
	 * must show its image: a leftover tint / colour filter / image alpha paints it invisible (the
	 * selection fill still shows, so the widget looks "blank"). Only an attribute written on the view
	 * itself may tint it. The post() logs the reason when the view is STILL empty, so a logcat line
	 * (tag ImageBlank) names the cause instead of guessing.
	 */
	private void ensureImageVisible(final ImageView iv, final ViewBean bean) {
		if (iv == null || bean == null) return;
		try {
			if (!anyAttr(bean, "app:tint", "android:tint")) {
				iv.setImageTintList(null);
				iv.clearColorFilter();
			}
			iv.setImageAlpha(255);
			android.graphics.drawable.Drawable d = iv.getDrawable();
			String resName = bean.image == null ? "" : String.valueOf(bean.image.resName).trim();
			boolean hasImage = resName.length() > 0 && !"NONE".equalsIgnoreCase(resName);
			if (d == null && hasImage) {
				// the project HAS an image: a miss here means the resource index is not ready yet.
				// Bounded retry - never replace it with the placeholder, and never loop for ever.
				scheduleImageRetry(iv, bean, 400L);
			} else if (d == null) {
				int did = getContext().getResources().getIdentifier("default_image", "drawable", getContext().getPackageName());
				iv.setImageResource(did != 0 ? did : R.drawable.default_image);
			}
			if (iv.getVisibility() != View.VISIBLE) iv.setVisibility(View.VISIBLE);
		} catch (Throwable t) {
			android.util.Log.w("ImageBlank", "sanity pass failed for " + bean.id, t);
		}
		iv.post(new Runnable() {
			@Override public void run() {
				try {
					android.graphics.drawable.Drawable d = iv.getDrawable();
					boolean bad = d == null || iv.getWidth() <= 0 || iv.getHeight() <= 0 || iv.getAlpha() <= 0f
							|| iv.getImageAlpha() <= 0 || d.getAlpha() <= 0 || iv.getImageTintList() != null
							|| (d.getBounds().width() <= 0 && d.getBounds().height() <= 0);
					if (bad) {
						android.util.Log.w("ImageBlank", bean.id + " res=" + (bean.image == null ? "?" : bean.image.resName)
								+ " drawable=" + d + " size=" + iv.getWidth() + "x" + iv.getHeight()
								+ " alpha=" + iv.getAlpha() + " imageAlpha=" + iv.getImageAlpha()
								+ " drawableAlpha=" + (d == null ? -1 : d.getAlpha())
								+ " tint=" + iv.getImageTintList() + " bounds=" + (d == null ? "-" : d.getBounds().toShortString())
								+ " visibility=" + iv.getVisibility());
					}
				} catch (Throwable ignored) {}
			}
		});
	}

	/**
	 * Final image pass with a full fallback chain, so the canvas always shows the project image,
	 * the app drawable, the file on disk or default_image — never an empty rectangle.
	 */
	private void applyImageLast(ImageView iv, ViewBean bean) {
		if (iv == null || bean == null || bean.image == null) return;
		String res = bean.image.resName == null ? "" : bean.image.resName.trim();
		// a name saved in lower case must still find the project resource ("heartview" -> "heartView")
		res = com.nexusteam.internal.ResourceResolver.projectResourceName(res);
		if ("NONE".equalsIgnoreCase(res)) {
			iv.setImageDrawable(null);
			return;
		}
		if (res.length() == 0 || "default_image".equals(res)) {
			// tools:src="@drawable/x" = a preview-only image for a view that has no real src yet
			String toolsSrc = attrOfLocal(bean, "tools:src");
			if (toolsSrc != null && toolsSrc.trim().length() > 0 && !hasAttrLocal(bean, "android:src")) {
				String nm = toolsSrc.trim();
				int sl = nm.lastIndexOf('/');
				if (sl >= 0) nm = nm.substring(sl + 1);
				try {
					android.graphics.drawable.Drawable td =
							com.nexusteam.internal.ResourceResolver.resolveDrawableOrNull(getContext(), nm);
					if (td != null) { iv.setImageDrawable(td); return; }
				} catch (Throwable ignored) {}
			}
			int did = getContext().getResources().getIdentifier("default_image", "drawable", getContext().getPackageName());
			iv.setImageResource(did != 0 ? did : R.drawable.default_image);
			return;
		}
		// 1) project drawable: png / jpg file or a vector / shape / selector xml
		try {
			android.graphics.drawable.Drawable d = resolveProjectDrawable(res);
			if (d != null) {
				if (d instanceof com.nexusteam.internal.ResourceResolver.VectorXmlDrawable) {
					((com.nexusteam.internal.ResourceResolver.VectorXmlDrawable) d).resetAnimation();
				}
				iv.setImageDrawable(d);
				return;
			}
		} catch (Throwable ignored) {}
		// 2) the app's own drawable (a project file may also be an app resource)
		try {
			int rid = getContext().getResources().getIdentifier(res, "drawable", getContext().getPackageName());
			if (rid != 0) { iv.setImageResource(rid); return; }
		} catch (Throwable ignored) {}
		// 3) the file on disk, decoded directly
		try {
			String path = this.f.b(res);
			if (path != null && path.trim().length() > 0) {
				android.graphics.Bitmap bmp = getCachedBitmap(path);
				if (bmp != null) { iv.setImageBitmap(bmp); return; }
			}
		} catch (Throwable ignored) {}
		// 4) nothing matched. While the drawable index is still being built this is not a real miss
		//    (that is what happens right after switching screens), so keep whatever is already shown
		//    and retry a bounded number of times. Once the index exists the miss is final and the
		//    widget gets the placeholder, so a stale image can never stick to it.
		if (iv.getDrawable() != null && !"default_image".equals(res)
				&& !com.nexusteam.internal.ResourceResolver.isIndexReady()) {
			scheduleImageRetry(iv, bean, 350L);
			return;
		}
		try {
			int did = getContext().getResources().getIdentifier("default_image", "drawable", getContext().getPackageName());
			iv.setImageResource(did != 0 ? did : R.drawable.default_image);
		} catch (Throwable ignored) {}
	}

	/**
	 * One bounded retry for an image whose resource was not ready yet. A miss while the index is
	 * being built is not a real miss, so the image is re-applied a few times with a delay; once the
	 * index exists a miss is final and the caller falls back to default_image instead of re-posting
	 * itself forever (that endless chain of Runnables is what hung the view editor).
	 */
	private void scheduleImageRetry(final ImageView iv, final ViewBean bean, long delay) {
		if (iv == null || bean == null) return;
		try {
			if (com.nexusteam.internal.ResourceResolver.isIndexReady()) return; // real miss
		} catch (Throwable ignored) {}
		Integer seen = imageRetries.get(iv);
		int used = seen == null ? 0 : seen.intValue();
		if (used >= IMAGE_RETRY_LIMIT) return;
		imageRetries.put(iv, Integer.valueOf(used + 1));
		iv.postDelayed(new Runnable() {
			@Override public void run() {
				try {
					if (iv.getContext() != null) applyImageLast(iv, bean);
				} catch (Throwable ignored) {}
			}
		}, delay);
	}

	/**
	 * Project drawable with a synchronous rescue: a miss while the resolver index is still being
	 * built is not a real miss, so build it once and look again.
	 */
	private android.graphics.drawable.Drawable resolveProjectDrawable(String res) {
		try {
			android.graphics.drawable.Drawable d =
					com.nexusteam.internal.ResourceResolver.resolveDrawableOrNull(getContext(), res);
			if (d != null) return d;
		} catch (Throwable ignored) {}
		try {
			if (!com.nexusteam.internal.ResourceResolver.isIndexReady()) {
				com.nexusteam.internal.ResourceResolver.loadAllNow();
				return com.nexusteam.internal.ResourceResolver.resolveDrawableOrNull(getContext(), res);
			}
		} catch (Throwable ignored) {}
		return null;
	}

	private static final String[] REL_KEYS = new String[]{
			"android:layout_alignParentStart", "android:layout_alignParentLeft",
			"android:layout_alignParentEnd", "android:layout_alignParentRight",
			"android:layout_alignParentTop", "android:layout_alignParentBottom",
			"android:layout_centerInParent", "android:layout_centerHorizontal",
			"android:layout_centerVertical", "android:layout_above", "android:layout_below",
			"android:layout_toLeftOf", "android:layout_toRightOf", "android:layout_toStartOf",
			"android:layout_toEndOf", "android:layout_alignLeft", "android:layout_alignStart",
			"android:layout_alignRight", "android:layout_alignEnd", "android:layout_alignTop",
			"android:layout_alignBottom", "android:layout_alignBaseline"
	};
	private static final int[] REL_RULES = new int[]{
			RelativeLayout.ALIGN_PARENT_START, RelativeLayout.ALIGN_PARENT_LEFT,
			RelativeLayout.ALIGN_PARENT_END, RelativeLayout.ALIGN_PARENT_RIGHT,
			RelativeLayout.ALIGN_PARENT_TOP, RelativeLayout.ALIGN_PARENT_BOTTOM,
			RelativeLayout.CENTER_IN_PARENT, RelativeLayout.CENTER_HORIZONTAL,
			RelativeLayout.CENTER_VERTICAL, RelativeLayout.ABOVE, RelativeLayout.BELOW,
			RelativeLayout.LEFT_OF, RelativeLayout.RIGHT_OF, RelativeLayout.START_OF,
			RelativeLayout.END_OF, RelativeLayout.ALIGN_LEFT, RelativeLayout.ALIGN_START,
			RelativeLayout.ALIGN_RIGHT, RelativeLayout.ALIGN_END, RelativeLayout.ALIGN_TOP,
			RelativeLayout.ALIGN_BOTTOM, RelativeLayout.ALIGN_BASELINE
	};

	/**
	 * Bean me stored layout attributes (parentAttributes + attrs) ko view par lagata hai:
	 * RelativeLayout ke rules aur FrameLayout ka layout_gravity.
	 * ConstraintLayout ke app:layout_constraint* abhi chhode hue hain (ConstraintSet chahiye).
	 */
	private void applyParentAttributes(View view, ViewBean bean) {
		if (view == null || bean == null) return;
		try {
			if (view.getParent() instanceof com.google.android.material.textfield.TextInputLayout) {
				return;   // TextInputLayout apne child ke params khud manage karta hai
			}
		} catch (Throwable ignored) {
		}
		java.util.LinkedHashMap<String, String> src = new java.util.LinkedHashMap<String, String>();
		try {
			if (bean.parentAttributes != null) src.putAll(bean.parentAttributes);
		} catch (Throwable ignored) {
		}
		try {
			if (bean.attrs != null) {
				for (java.util.Map.Entry<String, String> e : bean.attrs.entrySet()) {
					if (e.getKey() != null && !src.containsKey(e.getKey())) src.put(e.getKey(), e.getValue());
				}
			}
		} catch (Throwable ignored) {
		}
		if (src.isEmpty()) return;

		android.view.ViewGroup.LayoutParams raw = view.getLayoutParams();
		if (raw instanceof RelativeLayout.LayoutParams) {
			RelativeLayout.LayoutParams lp = (RelativeLayout.LayoutParams) raw;
			for (int i = 0; i < REL_KEYS.length; i++) {
				String v = src.get(REL_KEYS[i]);
				if (v == null) continue;
				String val = v.trim();
				if (val.length() == 0 || "false".equalsIgnoreCase(val)) continue;
				int rule = REL_RULES[i];
				if ("true".equalsIgnoreCase(val)) {
					lp.addRule(rule);
				} else {
					String id = val;
					int slash = id.indexOf('/');
					if (slash >= 0) id = id.substring(slash + 1);
					if (id.startsWith("@id/")) id = id.substring(4);
					if (id.length() == 0 || "parent".equals(id)) continue;
					lp.addRule(rule, PositionalLayout.idFor(id));
				}
			}
			view.setLayoutParams(lp);
		} else if (raw instanceof FrameLayout.LayoutParams) {
			String g = src.get("android:layout_gravity");
			if (g != null && g.trim().length() > 0) {
				FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) raw;
				lp.gravity = gravityOf(g.trim());
				view.setLayoutParams(lp);
			}
		}
	}

	/** "center|bottom" / "center_vertical" jaisi value ko Gravity int me badalta hai. */
	private static int gravityOf(String value) {
		int out = 0;
		String v = value.toLowerCase(java.util.Locale.US);
		if (v.contains("center_vertical")) out |= android.view.Gravity.CENTER_VERTICAL;
		if (v.contains("center_horizontal")) out |= android.view.Gravity.CENTER_HORIZONTAL;
		if (v.equals("center") || (v.contains("center") && !v.contains("center_"))) out |= android.view.Gravity.CENTER;
		if (v.contains("top")) out |= android.view.Gravity.TOP;
		if (v.contains("bottom")) out |= android.view.Gravity.BOTTOM;
		if (v.contains("left") || v.contains("start")) out |= android.view.Gravity.START;
		if (v.contains("right") || v.contains("end")) out |= android.view.Gravity.END;
		if (v.contains("fill_horizontal")) out |= android.view.Gravity.FILL_HORIZONTAL;
		if (v.contains("fill_vertical")) out |= android.view.Gravity.FILL_VERTICAL;
		return out;
	}

	private void aInner(View view, ViewBean viewBean) {
		boolean z = true;
		if (view != null && viewBean != null && viewBean.id != null) {
			// stable id: Relative rules / Constraint targets point to this number, independent of creation order
			view.setId(PositionalLayout.idFor(viewBean.id));
		}
		if (viewBean.id.charAt(0) == '_') {
			RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-2, -2);
			layoutParams.leftMargin = (int) kp.a(getContext(), (float) viewBean.layout.marginLeft);
			layoutParams.topMargin = (int) kp.a(getContext(), (float) viewBean.layout.marginTop);
			layoutParams.rightMargin = (int) kp.a(getContext(), (float) viewBean.layout.marginRight);
			layoutParams.bottomMargin = (int) kp.a(getContext(), (float) viewBean.layout.marginBottom);
			int i = viewBean.layout.layoutGravity;
			if ((i & 3) == 3) {
				layoutParams.addRule(9);
			}
			if ((i & 48) == 48) {
				layoutParams.addRule(10);
			}
			if ((i & 5) == 5) {
				layoutParams.addRule(11);
			}
			if ((i & 80) == 80) {
				layoutParams.addRule(12);
			}
			if ((i & 1) == 1) {
				layoutParams.addRule(14);
			}
			if ((i & 16) == 16) {
				layoutParams.addRule(15);
			}
			if ((i & 17) == 17) {
				layoutParams.addRule(13);
			}
			view.setLayoutParams(layoutParams);
			// RelativeLayout / FrameLayout ke jo attributes bean me hain (layout_below,
			// alignParent*, centerInParent, layout_gravity ...) unhe canvas par bhi lagao —
			// pehle sirf XML me jaate the, isliye design me galat dikhta tha.
			try { applyParentAttributes(view, viewBean); } catch (Throwable ignored) {}
			if (view.getParent() instanceof android.widget.TableRow) {
				// TableRow children may only carry TableRow.LayoutParams
				view.setLayoutParams(new android.widget.TableRow.LayoutParams(-2, -2));
			}
			if (viewBean.getClassInfo().b("FloatingActionButton") && viewBean.image != null && viewBean.image.resName != null && viewBean.image.resName.length() > 0) {
				try {
					Bitmap decodeFile = getCachedBitmap(this.f.b(viewBean.image.resName));
					int round = Math.round(getResources().getDisplayMetrics().density / 2.0f);
					((FloatingActionButton) view).setImageBitmap(Bitmap.createScaledBitmap(decodeFile, decodeFile.getWidth() * round, decodeFile.getHeight() * round, true));
				} catch (Exception unused) {
				}
			}
			view.setRotation((float) viewBean.image.rotate);
			view.setAlpha(viewBean.alpha);
			view.setTranslationX(kp.a(getContext(), viewBean.translationX));
			view.setTranslationY(kp.a(getContext(), viewBean.translationY));
			view.setScaleX(viewBean.scaleX);
			view.setScaleY(viewBean.scaleY);
			view.setVisibility(0);
			try { ViewAttrs.applyAttrs(view, viewBean); } catch (Throwable ignored) {}
			try { DesignTimeValues.apply(view, viewBean); } catch (Throwable ignored) {}
			return;
		}
		b(view, viewBean);
		view.setRotation((float) viewBean.image.rotate);
		view.setAlpha(viewBean.alpha);
		view.setTranslationX(kp.a(getContext(), viewBean.translationX));
		view.setTranslationY(kp.a(getContext(), viewBean.translationY));
		view.setScaleX(viewBean.scaleX);
		view.setScaleY(viewBean.scaleY);
		if (viewBean.layout.backgroundResource != null && !(view instanceof com.google.android.material.button.MaterialButton)) {
			try {
				if (this.f.a(viewBean.layout.backgroundResource) == ProjectResourceBean.PROJECT_RES_TYPE_RESOURCE) {
					view.setBackgroundResource(getContext().getResources().getIdentifier(viewBean.layout.backgroundResource, "drawable", getContext().getPackageName()));
				} else {
					String b2 = this.f.b(viewBean.layout.backgroundResource);
					if (b2.endsWith(".9.png")) {
						Bitmap a2 = ks.a(b2);
						byte[] ninePatchChunk = a2.getNinePatchChunk();
						if (NinePatch.isNinePatchChunk(ninePatchChunk)) {
							view.setBackground(new NinePatchDrawable(getResources(), a2, ninePatchChunk, new Rect(), (String) null));
						} else {
							view.setBackground(new BitmapDrawable(getResources(), b2));
						}
					} else {
						// png/jpg/webp or a VECTOR / shape .xml from files/resource
						android.graphics.drawable.Drawable project =
								com.nexusteam.internal.ResourceResolver.resolveDrawableOrNull(getContext(), viewBean.layout.backgroundResource);
						if (project != null) {
							view.setBackground(project);
						} else if (b2 != null && b2.trim().length() > 0) {
							// an empty path made BitmapFactory throw FileNotFoundException ":"
							// (9x per layout in logcat) and left the widget with no background
							Bitmap decodeFile2 = getCachedBitmap(b2);
							if (decodeFile2 != null) {
								int round2 = Math.round(getResources().getDisplayMetrics().density / 2.0f);
								view.setBackground(new BitmapDrawable(getResources(), Bitmap.createScaledBitmap(decodeFile2, decodeFile2.getWidth() * round2, decodeFile2.getHeight() * round2, true)));
							}
						}
					}
				}
			} catch (Exception e2) {
				Log.e("DEBUG", e2.getMessage(), e2);
			}
		}
		hc classInfo = viewBean.getClassInfo();
		if (classInfo.a("LinearLayout") && view instanceof LinearLayout) {
			LinearLayout linearLayout = (LinearLayout) view;
			linearLayout.setOrientation(viewBean.layout.orientation);
			linearLayout.setWeightSum((float) viewBean.layout.weightSum);
			if (view instanceof ia) {
				((ia) view).setLayoutGravity(viewBean.layout.gravity);
			}
		}
		if (classInfo.a("TextView")) {
			TextView textView = (TextView) view;
			a(textView, viewBean);   // ab safe hai
			
			// gravity: Chip / Button / Switch etc. special handling already hai
			if (!classInfo.b("Button") && !classInfo.b("Switch") && !classInfo.a("MaterialButton")
			&& !classInfo.a("Chip") && !classInfo.a("InputChip")
			&& !classInfo.a("FilterChip") && !classInfo.a("SuggestionChip")
			&& !classInfo.a("MaterialSwitch") && !classInfo.a("SwitchMaterial")) {
				textView.setGravity(viewBean.layout.gravity);
			} else if (viewBean.layout.gravity == 0) {
				textView.setGravity(17);
			} else {
				textView.setGravity(viewBean.layout.gravity);
			}
		}
		if (classInfo.a("EditText")) {
			a((EditText) view, viewBean);
		}
		try { applyCardVariant(view, viewBean); } catch (Throwable ignored) {}
		try { applyChipAndInputVariant(view, viewBean); } catch (Throwable ignored) {}
		try { applyMaterialWidgetLooks(view, viewBean); } catch (Throwable ignored) {}
		try { applyProjectStyle(view, viewBean); } catch (Throwable ignored) {}
		// a(...) + instanceof: AppCompatImageView / CircleImageView / ShapeableImageView are
		// ImageView subclasses and b("ImageView") (exact name) skipped every one of them, so their
		// image and scaleType never reached the canvas.
		if (classInfo.a("ImageView") && view instanceof ImageView) {
			String imgRes = viewBean.image == null || viewBean.image.resName == null
					|| viewBean.image.resName.length() == 0 ? "default_image" : viewBean.image.resName;
			if (this.f.a(imgRes) == ProjectResourceBean.PROJECT_RES_TYPE_RESOURCE
					&& getContext().getResources().getIdentifier(imgRes, "drawable", getContext().getPackageName()) != 0) {
				((ImageView) view).setImageResource(getContext().getResources().getIdentifier(imgRes, "drawable", getContext().getPackageName()));
			} else if (imgRes.equals("default_image")) {
				((ImageView) view).setImageResource(R.drawable.default_image);
			} else {
				// project drawable: png/jpg/webp or a VECTOR / shape .xml under files/resource
				android.graphics.drawable.Drawable project =
						com.nexusteam.internal.ResourceResolver.resolveDrawableOrNull(getContext(), imgRes);
				if (project != null) {
					((ImageView) view).setImageDrawable(project);
					// park an animated vector on its first frame; a live preview restarts it from there
					if (project instanceof com.nexusteam.internal.ResourceResolver.VectorXmlDrawable) {
						((com.nexusteam.internal.ResourceResolver.VectorXmlDrawable) project).resetAnimation();
					}
				} else {
					String imgPath = null;
					try { imgPath = this.f.b(imgRes); } catch (Throwable ignored) {}
					boolean shown = false;
					if (imgPath != null && imgPath.trim().length() > 0) {
						try {
							Bitmap decodeFile3 = getCachedBitmap(imgPath);
							if (decodeFile3 != null) {
								int round3 = Math.round(getResources().getDisplayMetrics().density / 2.0f);
								((ImageView) view).setImageBitmap(Bitmap.createScaledBitmap(decodeFile3, decodeFile3.getWidth() * round3, decodeFile3.getHeight() * round3, true));
								shown = true;
							}
						} catch (Exception ignored) {}
					}
					if (!shown) {
						// Only stamp the placeholder once the drawable index really exists. Doing it
						// while the scan is still running is what turned a project image into
						// default_image for good after switching to another activity and back.
						if (com.nexusteam.internal.ResourceResolver.isIndexReady()) {
							((ImageView) view).setImageResource(R.drawable.default_image);
						}
					}
				}
			}
			String scaleType = viewBean.image == null ? null : viewBean.image.scaleType;
			if (scaleType == null || scaleType.length() == 0) scaleType = ImageView.ScaleType.CENTER.name();
			try {
				((ImageView) view).setScaleType(ImageView.ScaleType.valueOf(scaleType));
			} catch (Throwable ignored) {}
			// A tint left over from a style / an earlier pass paints the preview image invisible
			// (white on white) — only an attribute written on the view itself may tint it.
			if (!anyAttr(viewBean, "app:tint", "android:tint")) {
				try {
					((ImageView) view).setImageTintList(null);
					((ImageView) view).clearColorFilter();
				} catch (Throwable ignored) {}
			}
			try {
				String tintRef = attrOfLocal(viewBean, "app:tint");
				if (tintRef == null || tintRef.length() == 0) tintRef = attrOfLocal(viewBean, "android:tint");
				if (tintRef != null && tintRef.length() > 0) {
					int tc = com.nexusteam.internal.ResourceResolver.resolveColor(tintRef, Integer.MIN_VALUE);
					if (tc != Integer.MIN_VALUE) ((ImageView) view).setColorFilter(tc, android.graphics.PorterDuff.Mode.SRC_IN);
				}
			} catch (Throwable ignored) {}
		}
		if (classInfo.a("CompoundButton") && view instanceof CompoundButton) {
			CompoundButton compoundButton = (CompoundButton) view;
			if (viewBean.checked == 0) {
				z = false;
			}
			compoundButton.setChecked(z);
		}
		// SeekBar / ProgressBar / RatingBar / NumberPicker values (progress, max, indeterminate,
		// progressStyle, rating ...) are applied by real type in DesignTimeValues.apply() at the
		// end of this method. The old code here used class-name strings and cast the ProgressBar
		// preview to the legacy `id` class — that threw a ClassCastException the caller swallowed,
		// so a ProgressBar got none of its values and kept animating on the canvas.
		if (view instanceof SeekBar) {
			SeekBar seekBar = (SeekBar) view;
			seekBar.setProgress(viewBean.progress);
			seekBar.setMax(viewBean.max);
		}
		if (view instanceof android.widget.CalendarView) {
			((android.widget.CalendarView) view).setFirstDayOfWeek(viewBean.firstDayOfWeek);
		}
		if (classInfo.b("AdView")) {
			((hs) view).setAdSize(viewBean.adSize);
		}
		
		// ---- Real widget attribute apply (Shapeable / Progress / ExtendedFAB / GridView / MultiAuto / SignIn) ----
		if (classInfo.a("ShapeableImageView") || (view instanceof ShapeableImageWidget)) {
			ShapeableImageWidget sv = (ShapeableImageWidget) view;
			String cr = attrOfLocal(viewBean, "app:cornerRadius");
			if (cr != null && cr.length() > 0) {
				sv.setCornerRadius(parseDpLocal(cr, 8f));
			}
			String sw = attrOfLocal(viewBean, "app:strokeWidth");
			if (sw != null && sw.length() > 0) {
				sv.setStrokeWidth(parseDpLocal(sw, 0f));
			}
			String sc = attrOfLocal(viewBean, "app:strokeColor");
			if (sc != null && sc.length() > 0) {
				sv.setStrokeColor(parseColorLocal(sc));
			}
		}
		
		// Circular / Linear Material progress — size + colors from attrs
		if (view instanceof CircularProgressWidget) {
			// setBean already applies; force re-apply after layout attrs
			((CircularProgressWidget) view).setBean(viewBean);
		}
		if (view instanceof LinearProgressWidget) {
			((LinearProgressWidget) view).setBean(viewBean);
		}
		if (view instanceof MaterialDividerWidget) {
			((MaterialDividerWidget) view).setBean(viewBean);
		}
		if (view instanceof TextInputLayoutWidget) {
			((TextInputLayoutWidget) view).setBean(viewBean);
		}
		if (view instanceof SignInButtonWidget) {
			((SignInButtonWidget) view).setBean(viewBean);
		}
		
		if (classInfo.a("ExtendedFloatingActionButton") || (view instanceof ExtendedFabWidget)) {
			ExtendedFabWidget fab = (ExtendedFabWidget) view;
			String it = attrOfLocal(viewBean, "app:iconTint");
			if (it != null && it.length() > 0) {
				fab.setIconTintColor(parseColorLocal(it));
			}
			String bt = attrOfLocal(viewBean, "app:backgroundTint");
			if (bt != null && bt.length() > 0) {
				fab.setBackgroundTintColor(parseColorLocal(bt));
			}
			String rc = attrOfLocal(viewBean, "app:rippleColor");
			if (rc != null && rc.length() > 0) {
				fab.setRippleColorValue(parseColorLocal(rc));
			}
			String sc2 = attrOfLocal(viewBean, "app:strokeColor");
			if (sc2 != null && sc2.length() > 0) {
				fab.setStrokeColorValue(parseColorLocal(sc2));
			}
			String sw2 = attrOfLocal(viewBean, "app:strokeWidth");
			if (sw2 != null && sw2.length() > 0) {
				try { fab.setStrokeWidthDp(parseDpLocal(sw2, 0f)); } catch (Exception ignored) {}
			}
			String cr2 = attrOfLocal(viewBean, "app:cornerRadius");
			if (cr2 != null && cr2.length() > 0) {
				try { fab.setCornerRadiusDp(parseDpLocal(cr2, 0f)); } catch (Exception ignored) {}
			}
		}
		
		if (classInfo.a("GridView") || (view instanceof GridViewWidget)) {
			try {
				GridViewWidget gv = (GridViewWidget) view;
				String nc = attrOfLocal(viewBean, "android:numColumns");
				if (nc != null && nc.length() > 0) {
					if ("auto_fit".equalsIgnoreCase(nc.trim()) || "autofit".equalsIgnoreCase(nc.trim())) {
						gv.setColumnCount(-1); // GridView.AUTO_FIT
					} else {
						try {
							gv.setColumnCount(Integer.parseInt(nc.trim().replace("dp", "").trim()));
						} catch (NumberFormatException ignored) {}
					}
				}
				String hs = attrOfLocal(viewBean, "android:horizontalSpacing");
				if (hs != null && hs.length() > 0) {
					gv.setHorizontalSpacingDp((int) parseDpLocal(hs, 0f));
				}
				String vs = attrOfLocal(viewBean, "android:verticalSpacing");
				if (vs != null && vs.length() > 0) {
					gv.setVerticalSpacingDp((int) parseDpLocal(vs, 0f));
				}
				// stretchMode: Android constants 0=NONE 1=SPACING 2=COLUMN_WIDTH 3=SPACING_UNIFORM
				String sm = attrOfLocal(viewBean, "android:stretchMode");
				if (sm != null && sm.length() > 0) {
					int mode = 0;
					String s = sm.trim();
					if ("columnWidth".equalsIgnoreCase(s) || "2".equals(s)) mode = 2;
					else if ("spacingWidth".equalsIgnoreCase(s) || "1".equals(s)) mode = 1;
					else if ("spacingWidthUniform".equalsIgnoreCase(s) || "3".equals(s)) mode = 3;
					else if ("none".equalsIgnoreCase(s) || "0".equals(s)) mode = 0;
					gv.setStretchModeValue(mode);
				}
				String cw = attrOfLocal(viewBean, "android:columnWidth");
				if (cw != null && cw.length() > 0) {
					String c = cw.trim();
					if (!"match_parent".equalsIgnoreCase(c) && !"wrap_content".equalsIgnoreCase(c)) {
						gv.setColumnWidthDp((int) parseDpLocal(c, 72f));
					}
				}
			} catch (Throwable ignored) {}
		}
		
		if (classInfo.a("MultiAutoCompleteTextView") || (view instanceof MultiAutoCompleteWidget)) {
			MultiAutoCompleteWidget mac = (MultiAutoCompleteWidget) view;
			String th = attrOfLocal(viewBean, "android:completionThreshold");
			if (th != null && th.length() > 0) {
				try { mac.setCompletionThreshold(Integer.parseInt(th)); } catch (NumberFormatException ignored) {}
			}
		}
		
		if (classInfo.a("SignInButton") || (view instanceof SignInButtonWidget)) {
			SignInButtonWidget sib = (SignInButtonWidget) view;
			String bs = attrOfLocal(viewBean, "app:buttonSize");
			if (bs != null && bs.length() > 0) {
				int size = 1; // WIDE default
				if ("standard".equalsIgnoreCase(bs) || "0".equals(bs)) size = 0;
				else if ("icon_only".equalsIgnoreCase(bs) || "2".equals(bs)) size = 2;
				else if ("wide".equalsIgnoreCase(bs) || "1".equals(bs)) size = 1;
				sib.setButtonSize(size);
			}
			String cs = attrOfLocal(viewBean, "app:colorScheme");
			if (cs != null && cs.length() > 0) {
				int scheme = 1; // LIGHT default
				if ("dark".equalsIgnoreCase(cs) || "0".equals(cs)) scheme = 0;
				else if ("auto".equalsIgnoreCase(cs) || "2".equals(cs)) scheme = 2;
				else if ("light".equalsIgnoreCase(cs) || "1".equals(cs)) scheme = 1;
				sib.setColorSchemeValue(scheme);
			}
		}
		
		view.setVisibility(0);
		// named attributes (chip / tab / nav / toolbar / switch / elevation ...) onto the real view
		try { ViewAttrs.applyAttrs(view, viewBean); } catch (Throwable ignored) {}
		// bean values (progress / max / indeterminate / progressStyle / checked / rating / hint ...)
		// for every widget, applied by real type — see DesignTimeValues
		try { DesignTimeValues.apply(view, viewBean); } catch (Throwable ignored) {}
	}
	
	/** Local attr reader (mirrors ha.attrOf — checks attr bean, attrs map, inject). */
	/** style="@style/..." and android:textAppearance / ?attr/textAppearance... on the canvas.
	 *  Anything written directly on the view (textSize / textColor / textStyle ...) still wins. */
	private void applyTextStyleRefs(TextView textView, ViewBean bean) {
		String styleRef = attrOfLocal(bean, "style");
		String appRef = attrOfLocal(bean, "android:textAppearance");
		if (appRef == null || appRef.length() == 0) appRef = attrOfLocal(bean, "app:textAppearance");
		if ((styleRef == null || styleRef.length() == 0) && (appRef == null || appRef.length() == 0)) return;
		com.nexusteam.internal.ResourceResolver.TextStyle ts =
				com.nexusteam.internal.ResourceResolver.resolveTextStyle(styleRef, appRef);
		if (ts == null || ts.isEmpty()) return;
		if (ts.sizeSp != null && !hasAttrLocal(bean, "android:textSize")) {
			textView.setTextSize(ts.sizeSp.floatValue());
		}
		if (ts.color != null && !hasAttrLocal(bean, "android:textColor")) {
			textView.setTextColor(ts.color.intValue());
		}
		int face = bean.text.textType;
		if (ts.face != null && !hasAttrLocal(bean, "android:textStyle")) face = ts.face.intValue();
		if (ts.family != null && !hasAttrLocal(bean, "android:fontFamily")) {
			textView.setTypeface(Typeface.create(ts.family, face));
		} else if (ts.face != null && !hasAttrLocal(bean, "android:textStyle")) {
			textView.setTypeface((Typeface) null, face);
		}
		if (ts.letterSpacing != null && !hasAttrLocal(bean, "android:letterSpacing")
				&& android.os.Build.VERSION.SDK_INT >= 21) {
			textView.setLetterSpacing(ts.letterSpacing.floatValue());
		}
		if (ts.allCaps != null && !hasAttrLocal(bean, "android:textAllCaps")) {
			textView.setAllCaps(ts.allCaps.booleanValue());
		}
	}

	/**
	 * A plain colour background. On a MaterialButton setBackgroundColor() replaces its shape drawable
	 * ("overwritten background"), which later crashes MaterialButtonToggleGroup - use the tint there.
	 */
	private static void paintBackgroundColor(View view, int color) {
		if (view instanceof com.google.android.material.button.MaterialButton) {
			((com.google.android.material.button.MaterialButton) view)
					.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
		} else {
			view.setBackgroundColor(color);
		}
	}

	private static int pal(String attr, int fallback) {
		return com.nexusteam.internal.ResourceResolver.resolveColor("?attr/" + attr, fallback);
	}

	private static android.content.res.ColorStateList tintOf(int color) {
		return android.content.res.ColorStateList.valueOf(color);
	}

	private static boolean anyAttr(ViewBean bean, String... keys) {
		for (int i = 0; i < keys.length; i++) if (hasAttrLocal(bean, keys[i])) return true;
		return false;
	}

	/** Same text look as applyTextStyleRefs, for a TextView the widget creates itself (no ViewBean of its own). */
	private static void paintTextStyle(TextView tv, com.nexusteam.internal.ResourceResolver.TextStyle ts) {
		if (tv == null || ts == null || ts.isEmpty()) return;
		if (ts.sizeSp != null) tv.setTextSize(ts.sizeSp.floatValue());
		if (ts.color != null) tv.setTextColor(ts.color.intValue());
		if (ts.family != null) {
			tv.setTypeface(Typeface.create(ts.family, ts.face == null ? 0 : ts.face.intValue()));
		} else if (ts.face != null) {
			tv.setTypeface((Typeface) null, ts.face.intValue());
		}
		if (ts.letterSpacing != null && android.os.Build.VERSION.SDK_INT >= 21) tv.setLetterSpacing(ts.letterSpacing.floatValue());
		if (ts.allCaps != null) tv.setAllCaps(ts.allCaps.booleanValue());
	}

	/** First TextView under {@code root} whose text equals {@code text} (a Toolbar's own title / subtitle view). */
	private static TextView findTextView(View root, CharSequence text) {
		if (root == null || text == null || text.length() == 0) return null;
		if (root instanceof TextView && text.toString().contentEquals(((TextView) root).getText())) return (TextView) root;
		if (root instanceof ViewGroup) {
			ViewGroup g = (ViewGroup) root;
			for (int i = 0; i < g.getChildCount(); i++) {
				TextView t = findTextView(g.getChildAt(i), text);
				if (t != null) return t;
			}
		}
		return null;
	}

	private static int m2(String attr, int fallback) {
		return com.nexusteam.internal.ResourceResolver.resolveThemeColorM2(attr, fallback);
	}

	/** TextInputLayout's floating hint is drawn by Material itself (no TextView): size / colour / font go in through its helper. */
	private static void applyHintAppearance(com.google.android.material.textfield.TextInputLayout til,
			com.nexusteam.internal.ResourceResolver.TextStyle ts) {
		if (til == null || ts == null || ts.isEmpty()) return;
		try {
			if (ts.color != null) til.setHintTextColor(tintOf(ts.color.intValue()));
		} catch (Throwable ignored) {}
		try {
			java.lang.reflect.Field f = com.google.android.material.textfield.TextInputLayout.class.getDeclaredField("collapsingTextHelper");
			f.setAccessible(true);
			Object helper = f.get(til);
			if (helper == null) return;
			if (ts.sizeSp != null) {
				float px = android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,
						ts.sizeSp.floatValue(), til.getResources().getDisplayMetrics());
				callHelper(helper, "setCollapsedTextSize", float.class, Float.valueOf(px));
			}
			if (ts.family != null || ts.face != null) {
				Typeface tf = ts.family != null
						? Typeface.create(ts.family, ts.face == null ? 0 : ts.face.intValue())
						: Typeface.defaultFromStyle(ts.face.intValue());
				callHelper(helper, "setCollapsedTypeface", Typeface.class, tf);
			}
			til.requestLayout();
			til.invalidate();
		} catch (Throwable ignored) {}
	}

	private static void callHelper(Object target, String method, Class<?> type, Object arg) {
		try {
			java.lang.reflect.Method m;
			try {
				m = target.getClass().getMethod(method, type);
			} catch (NoSuchMethodException e) {
				m = target.getClass().getDeclaredMethod(method, type);
				m.setAccessible(true);
			}
			m.invoke(target, arg);
		} catch (Throwable ignored) {}
	}

	/**
	 * Material Components (M2) styles: Widget.MaterialComponents.Button[.OutlinedButton|.TextButton|.UnelevatedButton],
	 * .Chip.Action|Choice|Entry|Filter, .CardView, .FloatingActionButton. Palette = project theme, else the M2 baseline.
	 */
	private void applyMaterialComponentsLooks(View view, ViewBean bean, String s) {
		if (s.indexOf("materialcomponents") < 0) return;
		float density = view.getResources().getDisplayMetrics().density;
		int primary = m2("colorPrimary", 0xFF6200EE);
		int onPrimary = m2("colorOnPrimary", 0xFFFFFFFF);
		int surface = m2("colorSurface", 0xFFFFFFFF);
		int onSurface = m2("colorOnSurface", 0xFF000000);

		if (view instanceof com.google.android.material.button.MaterialButton
				&& !(view instanceof com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton)
				&& s.indexOf("button") >= 0) {
			com.google.android.material.button.MaterialButton b = (com.google.android.material.button.MaterialButton) view;
			boolean outlined = s.indexOf("outlinedbutton") >= 0;
			boolean text = s.indexOf("textbutton") >= 0;
			boolean explicitBg = anyAttr(bean, "app:backgroundTint", "android:backgroundTint", "android:background");
			if (outlined || text) {
				if (!explicitBg) b.setBackgroundTintList(tintOf(android.graphics.Color.TRANSPARENT));
				if (!anyAttr(bean, "android:textColor")) b.setTextColor(primary);
				if (outlined) {
					if (!anyAttr(bean, "app:strokeWidth")) b.setStrokeWidth(Math.round(density));
					if (!anyAttr(bean, "app:strokeColor")) b.setStrokeColor(tintOf((onSurface & 0x00FFFFFF) | 0x1F000000));
				}
				b.setElevation(0f);
			} else {
				if (!explicitBg) b.setBackgroundTintList(tintOf(primary));
				if (!anyAttr(bean, "android:textColor")) b.setTextColor(onPrimary);
				if (s.indexOf("unelevated") >= 0) b.setElevation(0f);
			}
		}

		if (view instanceof com.google.android.material.chip.Chip && s.indexOf("chip") >= 0) {
			com.google.android.material.chip.Chip chip = (com.google.android.material.chip.Chip) view;
			if (!anyAttr(bean, "app:chipBackgroundColor")) {
				chip.setChipBackgroundColor(tintOf(androidx.core.graphics.ColorUtils.compositeColors(
						(onSurface & 0x00FFFFFF) | 0x1F000000, surface)));
			}
			chip.setChipStrokeWidth(0f);
			if (!anyAttr(bean, "android:textColor")) chip.setTextColor((onSurface & 0x00FFFFFF) | 0xDE000000);
		}

		if (view instanceof com.google.android.material.card.MaterialCardView && s.indexOf("cardview") >= 0) {
			com.google.android.material.card.MaterialCardView card = (com.google.android.material.card.MaterialCardView) view;
			if (!anyAttr(bean, "app:cardBackgroundColor", "android:background")) card.setCardBackgroundColor(surface);
			if (!anyAttr(bean, "app:cardElevation")) card.setCardElevation(density);
		}

		boolean fabFamily = view instanceof com.google.android.material.floatingactionbutton.FloatingActionButton
				|| view instanceof com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
		if (fabFamily && s.indexOf("floatingactionbutton") >= 0) {
			// M2 baseline FAB is colourSecondary; the .Surface / .Primary variants swap container + icon.
			// ExtendedFloatingActionButton is a MaterialButton, so it was never covered here before.
			int bg, fg;
			if (s.indexOf("surface") >= 0) { bg = m2("colorSurface", 0xFFFFFFFF); fg = m2("colorPrimary", 0xFF6200EE); }
			else if (s.indexOf("primary") >= 0) { bg = m2("colorPrimary", 0xFF6200EE); fg = m2("colorOnPrimary", 0xFFFFFFFF); }
			else { bg = m2("colorSecondary", 0xFF03DAC6); fg = m2("colorOnSecondary", 0xFF000000); }
			if (!anyAttr(bean, "app:backgroundTint", "android:backgroundTint")) {
				view.setBackgroundTintList(tintOf(bg));
			}
			if (view instanceof com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton) {
				if (!anyAttr(bean, "android:textColor")) ((TextView) view).setTextColor(fg);
				try { ((com.google.android.material.button.MaterialButton) view).setIconTint(tintOf(fg)); } catch (Throwable ignored) {}
			} else if (!anyAttr(bean, "app:tint", "android:tint")) {
				((android.widget.ImageView) view).setImageTintList(tintOf(fg));
			}
		}
	}

	/**
	 * A project style ({@code style="@style/App.Toolbar"} declared in styles.xml) sets exactly what the
	 * real XML sets, but the canvas only painted the Material built-in style names — a custom style
	 * showed no background, text colour or tint at all. Only attributes NOT written on the view itself
	 * are taken from the style, so a direct attribute still wins.
	 */
	private void applyProjectStyle(View view, ViewBean bean) {
		String style = attrOfLocal(bean, "style");
		if (style.length() == 0) return;
		float density = view.getResources().getDisplayMetrics().density;
		String v;

		// ---- any view
		v = styleOrAttr(bean, style, "android:background");
		if (v != null) {
			int c = colorOfStyle(v);
			if (c != 0) paintBackgroundColor(view, c);
			else if (!(view instanceof com.google.android.material.button.MaterialButton)) {
				// @drawable/… / @color/… that resolves to a shape or vector, not a plain colour
				android.graphics.drawable.Drawable d =
						com.nexusteam.internal.ResourceResolver.resolveDrawableOrNull(view.getContext(), v);
				if (d != null) view.setBackground(d);
			}
		}
		v = styleOrAttr(bean, style, "app:backgroundTint", "android:backgroundTint");
		if (v != null) {
			int c = colorOfStyle(v);
			if (c != 0) {
				try { view.setBackgroundTintList(tintOf(c)); } catch (Throwable ignored) {}
			}
		}
		v = styleOrAttr(bean, style, "app:elevation", "android:elevation");
		if (v != null) {
			float dp = parseDpLocal(v, -1f);
			if (dp >= 0f) view.setElevation(dp * density);
		}

		// ---- text
		if (view instanceof TextView) {
			TextView tv = (TextView) view;
			v = styleOrAttr(bean, style, "android:textColor");
			if (v != null) {
				int c = colorOfStyle(v);
				if (c != 0) tv.setTextColor(c);
			}
			v = styleOrAttr(bean, style, "android:textSize");
			if (v != null) {
				float sp = parseDpLocal(v, -1f);   // "16sp" -> 16
				if (sp > 0f) tv.setTextSize(sp);
			}
		}

		// ---- ImageView tint is NOT taken from a style: a tint meant for an icon (often white)
		// painted preview images invisible, so only app:tint / android:tint on the view may tint it.

		// ---- MaterialCardView
		if (view instanceof com.google.android.material.card.MaterialCardView) {
			com.google.android.material.card.MaterialCardView card =
					(com.google.android.material.card.MaterialCardView) view;
			v = styleOrAttr(bean, style, "app:cardBackgroundColor");
			if (v != null) {
				int c = colorOfStyle(v);
				if (c != 0) card.setCardBackgroundColor(c);
			}
			v = styleOrAttr(bean, style, "app:cardElevation");
			if (v != null) {
				float dp = parseDpLocal(v, -1f);
				if (dp >= 0f) card.setCardElevation(dp * density);
			}
			v = styleOrAttr(bean, style, "app:strokeColor");
			if (v != null) {
				int c = colorOfStyle(v);
				if (c != 0) card.setStrokeColor(c);
			}
			v = styleOrAttr(bean, style, "app:strokeWidth");
			if (v != null) {
				float dp = parseDpLocal(v, -1f);
				if (dp >= 0f) card.setStrokeWidth(Math.round(dp * density));
			}
			v = styleOrAttr(bean, style, "app:cornerRadius");
			if (v != null) {
				float dp = parseDpLocal(v, -1f);
				if (dp >= 0f) card.setRadius(Math.round(dp * density));
			}
		}

		// ---- TabLayout
		if (view instanceof com.google.android.material.tabs.TabLayout) {
			com.google.android.material.tabs.TabLayout tl = (com.google.android.material.tabs.TabLayout) view;
			String normal = styleOrAttr(bean, style, "app:tabTextColor");
			String sel = styleOrAttr(bean, style, "app:tabSelectedTextColor");
			if (normal != null || sel != null) {
				// TabLayout has only setTabTextColors(int, int) / (ColorStateList), never two state lists
				int nColor = normal != null ? colorOfStyle(normal) : 0;
				int sColor = sel != null ? colorOfStyle(sel) : 0;
				if (nColor != 0 || sColor != 0) {
					android.content.res.ColorStateList cur = tl.getTabTextColors();
					int curN = cur != null ? cur.getDefaultColor() : pal("colorOnSurfaceVariant", 0xFF49454F);
					int curS = cur != null
							? cur.getColorForState(new int[]{android.R.attr.state_selected}, curN)
							: pal("colorPrimary", 0xFF6750A4);
					tl.setTabTextColors(nColor != 0 ? nColor : curN, sColor != 0 ? sColor : curS);
				}
			}
			v = styleOrAttr(bean, style, "app:tabIndicatorColor");
			if (v != null) {
				int c = colorOfStyle(v);
				if (c != 0) tl.setSelectedTabIndicatorColor(c);
			}
		}

		// ---- Switch
		if (view instanceof androidx.appcompat.widget.SwitchCompat) {
			androidx.appcompat.widget.SwitchCompat sw = (androidx.appcompat.widget.SwitchCompat) view;
			v = styleOrAttr(bean, style, "app:thumbTint", "android:thumbTint");
			if (v != null) {
				int c = colorOfStyle(v);
				if (c != 0) sw.setThumbTintList(tintOf(c));
			}
			v = styleOrAttr(bean, style, "app:trackTint", "android:trackTint");
			if (v != null) {
				int c = colorOfStyle(v);
				if (c != 0) sw.setTrackTintList(tintOf(c));
			}
		}

		// ---- Slider / RangeSlider
		// BaseSlider is package-private in the Material jar this project builds against ("the type is not
		// visible"), so the colours go in by reflection instead of a typed cast.
		if (isSlider(view)) {
			v = styleOrAttr(bean, style, "app:thumbColor");
			if (v != null) {
				int c = colorOfStyle(v);
				if (c != 0) sliderTint(view, "setThumbTintList", c);
			}
			v = styleOrAttr(bean, style, "app:trackColorActive");
			if (v != null) {
				int c = colorOfStyle(v);
				if (c != 0) sliderTint(view, "setTrackActiveTintList", c);
			}
			v = styleOrAttr(bean, style, "app:trackColorInactive");
			if (v != null) {
				int c = colorOfStyle(v);
				if (c != 0) sliderTint(view, "setTrackInactiveTintList", c);
			}
			v = styleOrAttr(bean, style, "app:haloColor");
			if (v != null) {
				int c = colorOfStyle(v);
				if (c != 0) sliderTint(view, "setHaloTintList", c);
			}
		}

		// ---- Chip
		if (view instanceof com.google.android.material.chip.Chip) {
			com.google.android.material.chip.Chip chip = (com.google.android.material.chip.Chip) view;
			v = styleOrAttr(bean, style, "app:chipBackgroundColor");
			if (v != null) {
				int c = colorOfStyle(v);
				if (c != 0) chip.setChipBackgroundColor(tintOf(c));
			}
			v = styleOrAttr(bean, style, "app:chipStrokeColor");
			if (v != null) {
				int c = colorOfStyle(v);
				if (c != 0) chip.setChipStrokeColor(tintOf(c));
			}
			v = styleOrAttr(bean, style, "app:chipStrokeWidth");
			if (v != null) {
				float dp = parseDpLocal(v, -1f);
				if (dp >= 0f) chip.setChipStrokeWidth(dp * density);
			}
		}

		// ---- TextInputLayout: box + the text appearances Material draws itself
		if (view instanceof com.google.android.material.textfield.TextInputLayout) {
			com.google.android.material.textfield.TextInputLayout til =
					(com.google.android.material.textfield.TextInputLayout) view;
			v = styleOrAttr(bean, style, "app:boxStrokeColor");
			if (v != null) {
				int c = colorOfStyle(v);
				if (c != 0) til.setBoxStrokeColor(c);
			}
			v = styleOrAttr(bean, style, "app:boxBackgroundMode");
			if (v != null) {
				String m = v.toLowerCase(java.util.Locale.US);
				if (m.indexOf("outline") >= 0) til.setBoxBackgroundMode(com.google.android.material.textfield.TextInputLayout.BOX_BACKGROUND_OUTLINE);
				else if (m.indexOf("filled") >= 0) til.setBoxBackgroundMode(com.google.android.material.textfield.TextInputLayout.BOX_BACKGROUND_FILLED);
				else if (m.indexOf("none") >= 0) til.setBoxBackgroundMode(com.google.android.material.textfield.TextInputLayout.BOX_BACKGROUND_NONE);
			}
			v = styleOrAttr(bean, style, "app:hintTextAppearance");
			if (v != null) applyHintAppearance(til, com.nexusteam.internal.ResourceResolver.resolveTextStyle(null, v));
			String[][] pairs = new String[][]{
					{"app:helperTextTextAppearance", "helper"},
					{"app:errorTextAppearance", "error"},
					{"app:counterTextAppearance", "counter"}};
			for (int i = 0; i < pairs.length; i++) {
				String ref = styleOrAttr(bean, style, pairs[i][0]);
				if (ref == null) continue;
				int id = "helper".equals(pairs[i][1]) ? com.google.android.material.R.id.textinput_helper_text
						: ("error".equals(pairs[i][1]) ? com.google.android.material.R.id.textinput_error
						: com.google.android.material.R.id.textinput_counter);
				View tv = view.findViewById(id);
				if (tv instanceof TextView) {
					paintTextStyle((TextView) tv, com.nexusteam.internal.ResourceResolver.resolveTextStyle(null, ref));
				}
			}
		}

		// ---- Toolbar
		if (view instanceof androidx.appcompat.widget.Toolbar) {
			androidx.appcompat.widget.Toolbar tb = (androidx.appcompat.widget.Toolbar) view;
			v = styleOrAttr(bean, style, "app:titleTextColor");
			if (v != null) {
				int c = colorOfStyle(v);
				if (c != 0) tb.setTitleTextColor(c);
			}
			v = styleOrAttr(bean, style, "app:subtitleTextColor");
			if (v != null) {
				int c = colorOfStyle(v);
				if (c != 0) tb.setSubtitleTextColor(c);
			}
			v = styleOrAttr(bean, style, "app:titleTextAppearance");
			if (v != null) {
				paintTextStyle(findTextView(tb, tb.getTitle()),
						com.nexusteam.internal.ResourceResolver.resolveTextStyle(null, v));
			}
			v = styleOrAttr(bean, style, "app:subtitleTextAppearance");
			if (v != null) {
				paintTextStyle(findTextView(tb, tb.getSubtitle()),
						com.nexusteam.internal.ResourceResolver.resolveTextStyle(null, v));
			}
		}
	}

	/** Style item for the first key the view itself does not write (a direct attribute wins). */
	private static String styleOrAttr(ViewBean bean, String style, String... keys) {
		for (int i = 0; i < keys.length; i++) if (hasAttrLocal(bean, keys[i])) return null;
		for (int i = 0; i < keys.length; i++) {
			String v = com.nexusteam.internal.ResourceResolver.styleItem(style, keys[i]);
			if (v != null && v.length() > 0) return v;
		}
		return null;
	}

	/** A style value as a colour; 0 when it is not one (drawable / selector / attr we cannot resolve). */
	private static int colorOfStyle(String v) {
		return com.nexusteam.internal.ResourceResolver.resolveColor(v, 0);
	}

	/** {@code fg} when it is readable on {@code bg}, else black / white by the background's luminance. */
	private static int readableOn(int bg, int fg) {
		double lb = luminance(bg), lf = luminance(fg);
		if (Math.abs(lb - lf) >= 0.30) return fg;
		return lb > 0.5 ? 0xFF1D1B20 : 0xFFF5EFF7;
	}

	/** How many preview tabs this canvas added to each TabLayout (no Tab.setTag: old Material jars). */
	private static final java.util.WeakHashMap<View, Integer> PREVIEW_TABS =
			new java.util.WeakHashMap<View, Integer>();

	/**
	 * Fake "Tab 1 / Tab 2 / Tab 3" so an empty TabLayout is not a blank strip in the canvas. The count is
	 * remembered per view, so the fakes are taken out again as soon as the widget has real tabs.
	 */
	private static void previewTabs(com.google.android.material.tabs.TabLayout tl) {
		try {
			Integer added = PREVIEW_TABS.get(tl);
			if (added != null) {
				int n = added.intValue();
				// the fakes were added first, so they are the first n tabs; real tabs stay
				for (int i = 0; i < n && tl.getTabCount() > 0; i++) tl.removeTabAt(0);
				PREVIEW_TABS.remove(tl);
			}
			if (tl.getTabCount() == 0) {   // real TabItem children win
				for (int i = 1; i <= 3; i++) tl.addTab(tl.newTab().setText("Tab " + i));
				PREVIEW_TABS.put(tl, Integer.valueOf(3));
			}
			// ALWAYS, fake tabs and real ones alike: the tab views must not swallow the tap. This
			// used to run only after the fakes were added, so a TabLayout that already had tabs
			// (a restored project) kept Material's clickable TabView and a tap on a tab did nothing
			// at all in the canvas — no selection, no drag, no property panel.
			for (int i = 0; i < tl.getChildCount(); i++) disableClicks(tl.getChildAt(i));
		} catch (Throwable ignored) {}
	}

	/** Canvas only: nothing inside a previewed widget may handle the tap itself. */
	private static void disableClicks(View v) {
		if (v == null) return;
		try {
			v.setClickable(false);
			v.setLongClickable(false);
			v.setFocusable(false);
			if (v instanceof android.view.ViewGroup) {
				android.view.ViewGroup g = (android.view.ViewGroup) v;
				for (int i = 0; i < g.getChildCount(); i++) disableClicks(g.getChildAt(i));
			}
		} catch (Throwable ignored) {}
	}

	/** Slider / RangeSlider without naming BaseSlider, which is package-private in this Material jar. */
	private static boolean isSlider(View view) {
		if (view == null) return false;
		for (Class<?> k = view.getClass(); k != null; k = k.getSuperclass()) {
			if ("com.google.android.material.slider.BaseSlider".equals(k.getName())) return true;
		}
		return false;
	}

	/** Calls one of BaseSlider's colour setters on a Slider / RangeSlider (thumb, tracks, halo). */
	private static void sliderTint(View view, String setter, int color) {
		if (view == null) return;
		java.lang.reflect.Method m = null;
		for (Class<?> k = view.getClass(); k != null && m == null; k = k.getSuperclass()) {
			try {
				m = k.getDeclaredMethod(setter, android.content.res.ColorStateList.class);
			} catch (Throwable ignored) {
				m = null;
			}
		}
		if (m == null) return;
		try {
			m.setAccessible(true);
			m.invoke(view, tintOf(color));
		} catch (Throwable ignored) {}
	}

	/**
	 * Looks that come from a style / the theme palette for FAB, Slider, Switch, TabLayout and
	 * Toolbar, plus textAppearance for a Toolbar's title and a TextInputLayout's helper / error /
	 * counter text. Anything written directly on the view (app:backgroundTint, app:tabTextColor ...) wins.
	 * Colours go through ResourceResolver, so they follow the project theme and the night preview.
	 */
	private void applyMaterialWidgetLooks(View view, ViewBean bean) {
		String raw = attrOfLocal(bean, "style");
		String s = raw == null ? "" : raw.toLowerCase(java.util.Locale.US);
		boolean m2Style = s.indexOf("materialcomponents") >= 0;

		// ---- FloatingActionButton / ExtendedFloatingActionButton: container colours
		boolean fab = view instanceof com.google.android.material.floatingactionbutton.FloatingActionButton;
		boolean extFab = view instanceof com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
		if ((fab || extFab) && !m2Style && !anyAttr(bean, "app:backgroundTint", "android:backgroundTint")) {
			int bg, fg;
			if (s.indexOf("surface") >= 0) { bg = pal("colorSurfaceContainerHigh", 0xFFECE6F0); fg = pal("colorPrimary", 0xFF6750A4); }
			else if (s.indexOf("secondary") >= 0) { bg = pal("colorSecondaryContainer", 0xFFE8DEF8); fg = pal("colorOnSecondaryContainer", 0xFF1D192B); }
			else if (s.indexOf("tertiary") >= 0) { bg = pal("colorTertiaryContainer", 0xFFFFD8E4); fg = pal("colorOnTertiaryContainer", 0xFF31111D); }
			else { bg = pal("colorPrimaryContainer", 0xFFEADDFF); fg = pal("colorOnPrimaryContainer", 0xFF21005D); }
			((View) view).setBackgroundTintList(tintOf(bg));
			if (fab && !anyAttr(bean, "app:tint", "android:tint")) {
				((android.widget.ImageView) view).setImageTintList(tintOf(fg));
			}
			if (extFab) {
				TextView t = (TextView) view;
				if (!anyAttr(bean, "android:textColor")) t.setTextColor(fg);
				try { ((com.google.android.material.button.MaterialButton) view).setIconTint(tintOf(fg)); } catch (Throwable ignored) {}
			}
		}

		// ---- Slider / RangeSlider
		// BaseSlider is package-private in this project's Material jar ("the type is not visible"),
		// so the colours go in by reflection instead of a typed cast.
		if (isSlider(view)) {
			int primary = pal("colorPrimary", 0xFF6750A4);
			if (!anyAttr(bean, "app:thumbColor")) sliderTint(view, "setThumbTintList", primary);
			if (!anyAttr(bean, "app:trackColorActive", "app:trackColor")) sliderTint(view, "setTrackActiveTintList", primary);
			// M3 slider token: the inactive track is secondaryContainer (not surfaceContainerHighest)
			if (!anyAttr(bean, "app:trackColorInactive", "app:trackColor")) {
				sliderTint(view, "setTrackInactiveTintList", pal("colorSecondaryContainer", 0xFFE8DEF8));
			}
			// M3 halo is 16% of the primary, not 20%
			if (!anyAttr(bean, "app:haloColor")) sliderTint(view, "setHaloTintList", (primary & 0x00FFFFFF) | 0x29000000);
		}

		// ---- Switch (MaterialSwitch / SwitchMaterial / SwitchCompat)
		if (view instanceof androidx.appcompat.widget.SwitchCompat) {
			androidx.appcompat.widget.SwitchCompat sw = (androidx.appcompat.widget.SwitchCompat) view;
			int[][] st = new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}};
			try {
				if (!anyAttr(bean, "app:thumbTint", "android:thumbTint")) {
					sw.setThumbTintList(new android.content.res.ColorStateList(st, new int[]{
							pal("colorOnPrimary", 0xFFFFFFFF), pal("colorOutline", 0xFF79747E)}));
				}
				if (!anyAttr(bean, "app:trackTint", "android:trackTint")) {
					sw.setTrackTintList(new android.content.res.ColorStateList(st, new int[]{
							pal("colorPrimary", 0xFF6750A4), pal("colorSurfaceContainerHighest", 0xFFE6E0E9)}));
				}
			} catch (Throwable ignored) {}
		}

		// ---- TabLayout: Widget.Material3.TabLayout (primary, default) / .Secondary / .OnSurface
		// .Secondary keeps the primary indicator and only moves the selected text to onSurface;
		// .OnSurface paints the indicator in onSurface too. (Both used to collapse into onSurface.)
		if (view instanceof com.google.android.material.tabs.TabLayout) {
			com.google.android.material.tabs.TabLayout tl = (com.google.android.material.tabs.TabLayout) view;
			int primary = pal("colorPrimary", 0xFF6750A4);
			boolean onSurface = s.indexOf("onsurface") >= 0;
			boolean secondary = !onSurface && s.indexOf("secondary") >= 0;
			int selected = (onSurface || secondary) ? pal("colorOnSurface", 0xFF1D1B20) : primary;
			if (!anyAttr(bean, "app:tabTextColor", "app:tabSelectedTextColor")) {
				tl.setTabTextColors(pal("colorOnSurfaceVariant", 0xFF49454F), selected);
			}
			if (!anyAttr(bean, "app:tabIndicatorColor")) {
				tl.setSelectedTabIndicatorColor(onSurface ? selected : primary);
			}
			// Sketchware Pro's tabMode / tabGravity were ignored in the canvas, so a restored
			// app:tabMode="scrollable" TabLayout looked like a fixed one.
			try {
				String mode = attrOfLocal(bean, "app:tabMode");
				if ("fixed".equalsIgnoreCase(mode)) tl.setTabMode(com.google.android.material.tabs.TabLayout.MODE_FIXED);
				else if ("scrollable".equalsIgnoreCase(mode)) tl.setTabMode(com.google.android.material.tabs.TabLayout.MODE_SCROLLABLE);
				String tabGravity = attrOfLocal(bean, "app:tabGravity");
				if ("center".equalsIgnoreCase(tabGravity)) {
					tl.setTabGravity(com.google.android.material.tabs.TabLayout.GRAVITY_CENTER);
				} else if ("start".equalsIgnoreCase(tabGravity)) {
					tl.setTabGravity(com.google.android.material.tabs.TabLayout.GRAVITY_START);
				} else if ("fill".equalsIgnoreCase(tabGravity)) {
					tl.setTabGravity(com.google.android.material.tabs.TabLayout.GRAVITY_FILL);
				}
			} catch (Throwable ignored) {}
			// an empty TabLayout is a blank strip in the canvas: show Tab 1 / 2 / 3 until real tabs exist
			previewTabs(tl);
		}

		// ---- Toolbar: Widget.Material3.Toolbar.Surface / .OnSurface, MaterialComponents Toolbar.Primary / .Surface
		if (view instanceof androidx.appcompat.widget.Toolbar) {
			androidx.appcompat.widget.Toolbar tb = (androidx.appcompat.widget.Toolbar) view;
			// app:title / app:subtitle never reached the canvas Toolbar: the preview showed an empty
			// bar, so the title / subtitle colour and textAppearance had nothing to paint.
			String titleText = attrOfLocal(bean, "app:title");
			if (titleText.length() > 0) {
				CharSequence curTitle = tb.getTitle();
				if (!titleText.contentEquals(curTitle == null ? "" : curTitle)) {
					tb.setTitle(com.nexusteam.internal.ResourceResolver.resolveString(titleText));
				}
			}
			String subtitleText = attrOfLocal(bean, "app:subtitle");
			if (subtitleText.length() > 0) {
				CharSequence curSub = tb.getSubtitle();
				if (!subtitleText.contentEquals(curSub == null ? "" : curSub)) {
					tb.setSubtitle(com.nexusteam.internal.ResourceResolver.resolveString(subtitleText));
				}
			}
			if (s.indexOf("toolbar") >= 0) {
				int bg = 0, fg = 0;
				boolean set = true;
				if (s.indexOf("primary") >= 0) { bg = pal("colorPrimary", 0xFF6750A4); fg = pal("colorOnPrimary", 0xFFFFFFFF); }
				else if (s.indexOf("onsurface") >= 0) { bg = pal("colorOnSurface", 0xFF1D1B20); fg = pal("colorSurface", 0xFFFEF7FF); }
				else if (s.indexOf("surface") >= 0) { bg = pal("colorSurface", 0xFFFEF7FF); fg = pal("colorOnSurface", 0xFF1D1B20); }
				// no style at all: the M3 default bar is surface with an onSurface title
				else { bg = pal("colorSurface", 0xFFFEF7FF); fg = pal("colorOnSurface", 0xFF1D1B20); }
				if (set) {
					if (!anyAttr(bean, "android:background")) tb.setBackgroundColor(bg);
					// a title in the bar's own tone is invisible (dark theme on a dark bar)
					int titleFg = readableOn(bg, fg);
					if (!anyAttr(bean, "app:titleTextColor")) tb.setTitleTextColor(titleFg);
					if (!anyAttr(bean, "app:subtitleTextColor")) tb.setSubtitleTextColor(titleFg);
				}
			}
			String titleApp = attrOfLocal(bean, "app:titleTextAppearance");
			if (titleApp != null && titleApp.length() > 0) {
				paintTextStyle(findTextView(tb, tb.getTitle()),
						com.nexusteam.internal.ResourceResolver.resolveTextStyle(null, titleApp));
			}
			String subApp = attrOfLocal(bean, "app:subtitleTextAppearance");
			if (subApp != null && subApp.length() > 0) {
				paintTextStyle(findTextView(tb, tb.getSubtitle()),
						com.nexusteam.internal.ResourceResolver.resolveTextStyle(null, subApp));
			}
		}

		// ---- TextInputLayout hint / helper / error / counter / prefix / suffix / placeholder text appearance
		if (view instanceof com.google.android.material.textfield.TextInputLayout) {
			com.google.android.material.textfield.TextInputLayout til0 = (com.google.android.material.textfield.TextInputLayout) view;
			String hintApp = attrOfLocal(bean, "app:hintTextAppearance");
			if (hintApp != null && hintApp.length() > 0) {
				applyHintAppearance(til0, com.nexusteam.internal.ResourceResolver.resolveTextStyle(null, hintApp));
			}
			String[][] pairs = new String[][]{
					{"app:helperTextTextAppearance", "helper"},
					{"app:errorTextAppearance", "error"},
					{"app:counterTextAppearance", "counter"},
					{"app:prefixTextAppearance", "prefix"},
					{"app:suffixTextAppearance", "suffix"},
					{"app:placeholderTextAppearance", "placeholder"}};
			for (int i = 0; i < pairs.length; i++) {
				String ref = attrOfLocal(bean, pairs[i][0]);
				if (ref == null || ref.length() == 0) continue;
				int id = 0;
				if ("helper".equals(pairs[i][1])) id = com.google.android.material.R.id.textinput_helper_text;
				else if ("error".equals(pairs[i][1])) id = com.google.android.material.R.id.textinput_error;
				else if ("prefix".equals(pairs[i][1])) id = com.google.android.material.R.id.textinput_prefix_text;
				else if ("suffix".equals(pairs[i][1])) id = com.google.android.material.R.id.textinput_suffix_text;
				else if ("placeholder".equals(pairs[i][1])) id = com.google.android.material.R.id.textinput_placeholder;
				else id = com.google.android.material.R.id.textinput_counter;
				View tv = view.findViewById(id);
				if (tv instanceof TextView) {
					paintTextStyle((TextView) tv, com.nexusteam.internal.ResourceResolver.resolveTextStyle(null, ref));
				}
			}
		}

		applyMaterialComponentsLooks(view, bean, s);
	}

	/**
	 * Chip style="Widget.Material3.Chip.Assist|Filter|Input|Suggestion[.Elevated]" and
	 * TextInputLayout style="...TextInputLayout.OutlinedBox|FilledBox" - the look the style gives.
	 * Values written directly on the view (app:chipBackgroundColor, app:boxBackgroundMode ...) win.
	 */
	private void applyChipAndInputVariant(View view, ViewBean bean) {
		String style = attrOfLocal(bean, "style");
		String s = style == null ? "" : style.toLowerCase(java.util.Locale.US);
		float density = view.getResources().getDisplayMetrics().density;
		if (view instanceof com.google.android.material.chip.Chip && s.indexOf("chip") >= 0) {
			com.google.android.material.chip.Chip chip = (com.google.android.material.chip.Chip) view;
			boolean explicitBg = hasAttrLocal(bean, "app:chipBackgroundColor");
			if (s.indexOf("elevated") >= 0) {
				if (!explicitBg) chip.setChipBackgroundColor(android.content.res.ColorStateList.valueOf(
						com.nexusteam.internal.ResourceResolver.resolveColor("?attr/colorSurfaceContainerLow", 0xFFF7F2FA)));
				chip.setChipStrokeWidth(0f);
			} else if (s.indexOf("material3.chip") >= 0) {
				if (!explicitBg) chip.setChipBackgroundColor(android.content.res.ColorStateList.valueOf(android.graphics.Color.TRANSPARENT));
				if (!hasAttrLocal(bean, "app:chipStrokeColor")) {
					chip.setChipStrokeColor(android.content.res.ColorStateList.valueOf(
							com.nexusteam.internal.ResourceResolver.resolveColor("?attr/colorOutline", 0xFF79747E)));
				}
				if (!hasAttrLocal(bean, "app:chipStrokeWidth")) chip.setChipStrokeWidth(density);
			}
			if (!hasAttrLocal(bean, "android:textColor")) {
				chip.setTextColor(com.nexusteam.internal.ResourceResolver.resolveColor("?attr/colorOnSurfaceVariant", 0xFF49454F));
			}
		}
		if (view instanceof com.google.android.material.textfield.TextInputLayout && !hasAttrLocal(bean, "app:boxBackgroundMode")) {
			com.google.android.material.textfield.TextInputLayout til = (com.google.android.material.textfield.TextInputLayout) view;
			if (s.indexOf("outlinedbox") >= 0) {
				til.setBoxBackgroundMode(com.google.android.material.textfield.TextInputLayout.BOX_BACKGROUND_OUTLINE);
			} else if (s.indexOf("filledbox") >= 0) {
				til.setBoxBackgroundMode(com.google.android.material.textfield.TextInputLayout.BOX_BACKGROUND_FILLED);
			}
		}
	}

	/** MaterialCardView style="@style/Widget.Material3.CardView.Outlined|Filled|Elevated" (+ night colours). */
	private void applyCardVariant(View view, ViewBean bean) {
		if (!(view instanceof com.google.android.material.card.MaterialCardView)) return;
		com.google.android.material.card.MaterialCardView card = (com.google.android.material.card.MaterialCardView) view;
		String style = attrOfLocal(bean, "style");
		String s = style == null ? "" : style.toLowerCase(java.util.Locale.US);
		boolean explicitBg = hasAttrLocal(bean, "app:cardBackgroundColor") || hasAttrLocal(bean, "android:background");
		float density = view.getResources().getDisplayMetrics().density;
		int outlineVariant = com.nexusteam.internal.ResourceResolver.resolveColor("?attr/colorOutlineVariant", 0xFFCAC4D0);
		if (s.indexOf("outlined") >= 0) {
			if (!explicitBg) card.setCardBackgroundColor(com.nexusteam.internal.ResourceResolver.resolveColor("?attr/colorSurface", 0xFFFEF7FF));
			card.setStrokeWidth(Math.round(density));
			card.setStrokeColor(outlineVariant);
			card.setCardElevation(0f);
		} else if (s.indexOf("filled") >= 0) {
			if (!explicitBg) card.setCardBackgroundColor(com.nexusteam.internal.ResourceResolver.resolveColor("?attr/colorSurfaceContainerHighest", 0xFFE6E0E9));
			card.setCardElevation(0f);
		} else if (s.indexOf("elevated") >= 0) {
			if (!explicitBg) card.setCardBackgroundColor(com.nexusteam.internal.ResourceResolver.resolveColor("?attr/colorSurfaceContainerLow", 0xFFF7F2FA));
			card.setCardElevation(density);
		} else if (this.nightPreview && !explicitBg) {
			card.setCardBackgroundColor(com.nexusteam.internal.ResourceResolver.resolveColor("?attr/colorSurfaceContainerLow", 0xFF1D1B20));
		}
	}

	private static boolean hasAttrLocal(ViewBean bean, String key) {
		String v = attrOfLocal(bean, key);
		return v != null && v.length() > 0;
	}

	private static String attrOfLocal(ViewBean bean, String key) {
		if (bean == null || key == null) return "";
		try {
			if (bean.attr != null) {
				String fromAttr = bean.attr.get(key);
				if (fromAttr != null && fromAttr.length() > 0) return fromAttr;
			}
		} catch (Throwable ignored) {}
		try {
			if (bean.attrs != null) {
				String v = bean.attrs.get(key);
				if (v != null && v.length() > 0) return v;
			}
		} catch (Throwable ignored) {}
		try {
			String inject = bean.inject;
			if (inject != null && inject.length() > 0) {
				String[] parts = inject.replace('\n', ';').split(";");
				for (int i = 0; i < parts.length; i++) {
					String p = parts[i].trim();
					int eq = p.indexOf('=');
					if (eq <= 0) continue;
					String k = p.substring(0, eq).trim();
					if (key.equals(k)) {
						String val = p.substring(eq + 1).trim();
						if (val.length() >= 2
						&& ((val.charAt(0) == '"' && val.charAt(val.length() - 1) == '"')
						|| (val.charAt(0) == '\'' && val.charAt(val.length() - 1) == '\''))) {
							val = val.substring(1, val.length() - 1);
						}
						return val;
					}
				}
			}
		} catch (Throwable ignored) {}
		return "";
	}
	
	/** Parse dimension like "8", "8dp", "8.0dp" → float dp value. */
	private static float parseDpLocal(String v, float def) {
		if (v == null) return def;
		try {
			String s = v.trim().toLowerCase().replace("dp", "").replace("px", "").replace("sp", "").trim();
			if (s.length() == 0) return def;
			return Float.parseFloat(s);
		} catch (Exception e) {
			return def;
		}
	}
	
	private static int parseColorLocal(String v) {
		if (v == null || v.length() == 0) return 0;
		try {
			String s = v.trim();
			if (s.startsWith("#")) {
				long l = Long.parseLong(s.substring(1), 16);
				if (s.length() <= 7) {
					return (int) (0xFF000000L | l);
				}
				return (int) l;
			}
			return Integer.parseInt(s);
		} catch (Exception e) {
			return 0;
		}
	}
	
	private void b(View view, ViewBean viewBean) {
		int i = viewBean.layout.width;
		int i2 = viewBean.layout.height;
		if (i > 0) {
			i = (int) kp.a(getContext(), (float) viewBean.layout.width);
		}
		if (i2 > 0) {
			i2 = (int) kp.a(getContext(), (float) viewBean.layout.height);
		}
		// Don't paint opaque black / full-transparent defaults over Material widgets —
		// only apply when user actually set a background color (alpha > 0).
		int bg = viewBean.layout.backgroundColor;
		int alpha = (bg >> 24) & 0xFF;
		// LayoutBean default is 16777215 (0x00FFFFFF) = transparent → leave theme drawable
		if (alpha != 0 && bg != 0 && bg != 16777215) {
			paintBackgroundColor(view, bg);
		}
		ViewGroup realParent = view.getParent() instanceof ViewGroup ? (ViewGroup) view.getParent() : null;
		int realKind = realParent != null ? PositionalLayout.kindFor(realParent, -1) : PositionalLayout.K_NONE;
		// TableRow is a LinearLayout subclass: it looks linear but only accepts
		// TableRow.LayoutParams — giving it LinearLayout params crashes the measure pass.
		boolean rowParent = realParent instanceof android.widget.TableRow
				|| (realParent == null && viewBean.parentType == 109);
		if (viewBean.id.equals("root")) {
			LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(i, i2);
			layoutParams.leftMargin = (int) kp.a(getContext(), (float) viewBean.layout.marginLeft);
			layoutParams.topMargin = (int) kp.a(getContext(), (float) viewBean.layout.marginTop);
			layoutParams.rightMargin = (int) kp.a(getContext(), (float) viewBean.layout.marginRight);
			layoutParams.bottomMargin = (int) kp.a(getContext(), (float) viewBean.layout.marginBottom);
			view.setPadding(viewBean.layout.paddingLeft, viewBean.layout.paddingTop, viewBean.layout.paddingRight, viewBean.layout.paddingBottom);
			view.setLayoutParams(layoutParams);
		} else if (rowParent
		|| (realKind == PositionalLayout.K_NONE
		&& (viewBean.parentType == 0 || ViewBeanXmlRegistry.isLinearLike(viewBean.parentType)
			// any LinearLayout based parent (ProgressBar / AdView previews, custom widgets)
			// casts its children to LinearLayout.LayoutParams in onMeasure
			|| (realParent instanceof LinearLayout
				&& !(realParent instanceof com.google.android.material.textfield.TextInputLayout))))) {
			LinearLayout.LayoutParams layoutParams2 = rowParent
					? new android.widget.TableRow.LayoutParams(i, i2)
					: new LinearLayout.LayoutParams(i, i2);
			layoutParams2.leftMargin = (int) kp.a(getContext(), (float) viewBean.layout.marginLeft);
			layoutParams2.topMargin = (int) kp.a(getContext(), (float) viewBean.layout.marginTop);
			layoutParams2.rightMargin = (int) kp.a(getContext(), (float) viewBean.layout.marginRight);
			layoutParams2.bottomMargin = (int) kp.a(getContext(), (float) viewBean.layout.marginBottom);
			view.setPadding(viewBean.layout.paddingLeft, viewBean.layout.paddingTop, viewBean.layout.paddingRight, viewBean.layout.paddingBottom);
			if (viewBean.layout.layoutGravity != 0) {
				layoutParams2.gravity = viewBean.layout.layoutGravity;
			}
			layoutParams2.weight = (float) viewBean.layout.weight;
			view.setLayoutParams(layoutParams2);
		} else {
			// FrameLayout / RelativeLayout / ConstraintLayout / others: LayoutParams of the REAL parent
			int kind = realParent != null ? realKind : PositionalLayout.kindFor(null, viewBean.parentType);
			view.setPadding(viewBean.layout.paddingLeft, viewBean.layout.paddingTop,
			viewBean.layout.paddingRight, viewBean.layout.paddingBottom);
			view.setLayoutParams(PositionalLayout.buildParams(getContext(), kind, viewBean, i, i2));
		}
		// Critical: width/height change must re-measure immediately (else widget shows empty gap)
		try {
			if (view.getLayoutParams() != null) {
				ViewGroup.LayoutParams lp = view.getLayoutParams();
				// Sketchware 0 = match constraint in some paths; avoid 0x0 collapse on non-constraint parents
				if (!(view.getParent() instanceof androidx.constraintlayout.widget.ConstraintLayout)) {
					if (lp.width == 0) lp.width = ViewGroup.LayoutParams.WRAP_CONTENT;
					if (lp.height == 0) lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
				}
			}
			view.setVisibility(View.VISIBLE);
			view.requestLayout();
			view.invalidate();
			if (view.getParent() instanceof View) {
				((View) view.getParent()).requestLayout();
				((View) view.getParent()).invalidate();
			}
			// progress widgets: plain requestLayout is enough (no forceLayoutRefresh dep)
			if (view instanceof CircularProgressWidget || view instanceof LinearProgressWidget) {
				view.requestLayout();
				view.invalidate();
			}
		} catch (Throwable ignored) {}
	}
	
	private void a(TextView textView, ViewBean viewBean) {
		if (textView == null || viewBean == null) return;
		
		String str = viewBean.text.text;
		// The canvas shows the VALUE, the bean keeps the reference:
		// "@string/card_expiry" and the escaped "\\@string/card_expiry" both render the string text,
		// so the generated XML still carries @string/... while the preview is readable.
		try { str = com.nexusteam.internal.ResourceResolver.resolveString(str); } catch (Throwable ignored) {}
		if (str != null && str.length() > 0 && str.indexOf("\\n") >= 0) {
			str = str.replaceAll("\\\\n", "\n");
		}
		textView.setText(str);
		textView.setTypeface((Typeface) null, viewBean.text.textType);
		textView.setTextColor(viewBean.text.textColor);
		if (this.nightPreview && viewBean.text.textColor == 0xFF000000 && !hasAttrLocal(viewBean, "android:textColor")) {
			textView.setTextColor(com.nexusteam.internal.ResourceResolver.resolveColor("?attr/colorOnSurface", 0xFFE6E0E9));
		}
		textView.setTextSize((float) viewBean.text.textSize);
		try { applyTextStyleRefs(textView, viewBean); } catch (Throwable ignored) {}
		
		// Chip / MaterialChip does NOT support multi-line or setSingleLine
		boolean isChip = false;
		try {
			isChip = textView instanceof com.google.android.material.chip.Chip
			|| (viewBean.getClassInfo() != null && (
			viewBean.getClassInfo().a("Chip")
			|| viewBean.getClassInfo().a("InputChip")
			|| viewBean.getClassInfo().a("FilterChip")
			|| viewBean.getClassInfo().a("SuggestionChip")));
		} catch (Throwable ignored) {}
		
		if (!isChip) {
			try {
				textView.setLines(viewBean.text.line);
				textView.setSingleLine(viewBean.text.singleLine != 0);
			} catch (UnsupportedOperationException ignored) {
				// some TextView subclasses (Chip etc.) reject these
			}
		}
	}
	
	private void a(EditText editText, ViewBean viewBean) {
		editText.setHint(viewBean.text.hint);
		editText.setHintTextColor(viewBean.text.hintColor);
	}
	
	public void updateWidgetPosition(ViewBean bean, int x, int y) {
		View v = d(bean);
		if (v != null) {
			v.setX(x - (v.getWidth() / 2f));
			v.setY(y - (v.getHeight() / 2f));
			v.requestLayout();
		}
	}
	

	/**
	 * Zoom/pan MODEL only (v5). ViewEditor.a() applies it to the whole device frame, so the
	 * status bar, toolbar, design, drag &amp; drop and the blueprint all stay in sync.
	 */
	public CanvasZoom getCanvasZoom() {
		if (this.canvasZoom == null) {
			this.canvasZoom = new CanvasZoom(this);
		}
		return this.canvasZoom;
	}

	public void resetZoom() {
		if (this.canvasZoom != null) this.canvasZoom.reset();
	}
}
