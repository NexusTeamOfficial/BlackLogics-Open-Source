package com.nexusteam.internal.editor.view.chrome;

import android.content.Context;
import android.util.AttributeSet;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;

/**
 * v5 ka canvas toolbar row — <b>v6 me sirf compatibility shim</b>.
 *
 * <p>v6 me toolbar nahi hai: canvas ke upar ek slim {@link CanvasBar} hai (ek device chip + Fit
 * chip) aur saare toggle {@link CanvasSettingsSheet} me chale gaye. Purana {@code CanvasToolbar}
 * {@code CanvasChrome} ko ek View samajh kar {@code addView()} karta tha — v6 me {@code CanvasChrome}
 * ek <b>controller</b> hai (ViewGroup nahi), isliye wo file build todti thi
 * ({@code addView(...) not applicable}, {@code getParent() undefined}).</p>
 *
 * <p>Ye class wahi naam aur wahi do methods ({@code setChrome}, {@code getChrome}) rakhti hai taaki
 * purani jagah se koi reference toot na jaye, par andar sirf ek {@link CanvasBar} host karti hai.
 * Nayi jagah par ise use na karo — seedha {@code new CanvasBar(context)} + {@code chrome.attachBar(bar)}
 * chahiye (dekho {@code ViewBuilderFragmentActivity.attachCanvasBar()}).</p>
 *
 * @deprecated v6: use {@link CanvasBar} + {@link CanvasChrome#attachBar(CanvasBar)}.
 */
@Deprecated
public class CanvasToolbar extends HorizontalScrollView {

	private CanvasBar bar;
	private CanvasChrome chrome;

	public CanvasToolbar(Context context) {
		super(context);
		init(context);
	}

	public CanvasToolbar(Context context, AttributeSet attrs) {
		super(context, attrs);
		init(context);
	}

	private void init(Context context) {
		setHorizontalScrollBarEnabled(false);
		setFillViewport(true);
		setOverScrollMode(OVER_SCROLL_NEVER);
		bar = new CanvasBar(context);
		addView(bar, new FrameLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
	}

	/** v5 API. v6 me chrome controller hai, isliye ye sirf bar ko uske saath jodta hai. */
	public void setChrome(CanvasChrome chrome) {
		this.chrome = chrome;
		if (chrome != null) chrome.attachBar(bar);
	}

	public CanvasChrome getChrome() {
		return chrome;
	}

	public CanvasBar getBar() {
		return bar;
	}
}
