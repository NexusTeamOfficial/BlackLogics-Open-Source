package com.nexusteam.internal.editor.view.ops;

import android.view.View;

import com.nexusteam.internal.beans.ViewBean;

/** What the view editor asks of whoever owns the layout data (long-press menu, wrap chip). Java 7. */
public interface WidgetActions {

	/** The widget was held still and released: show the action sheet for it. */
	void onWidgetMenuRequested(ViewBean bean);

	/** True when the floating Wrap chip should be shown for this selection. */
	boolean canWrap(ViewBean bean);

	/** The Wrap chip was tapped; {@code chip} is the anchor for the popup. */
	void onWrapChipClicked(ViewBean bean, View chip);

	/** Fill the position attributes the parent understands, so the widget places itself. */
	void onAutoPositionRequested(ViewBean bean);
}
