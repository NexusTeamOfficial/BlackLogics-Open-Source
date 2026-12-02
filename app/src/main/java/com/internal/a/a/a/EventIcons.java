package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

import java.util.HashMap;
import java.util.Map;

/**
 * Material 3 style vector glyph for every event name.
 *
 * <p>Before this, every event row asked {@code ex.b(name)} for a drawable and most names fell
 * back to the same "click" icon — so the whole event list looked identical. This class draws a
 * distinct 24x24 vector glyph per event family in code (Path + Canvas), so it is resolution
 * independent and needs no drawable resource.</p>
 */
public final class EventIcons {

	/** M3 on-surface-variant. */
	public static final int DEFAULT_COLOR = 0xFF49454F;

	private static final Map<String, String> FAMILY = new HashMap<String, String>();

	private static void m(String family, String... names) {
		for (int i = 0; i < names.length; i++) FAMILY.put(names[i], family);
	}

	static {
		m("tap", "onClick", "onNavigationClick", "onMenuItemClick", "onEndIconClick",
				"onCloseIconClick", "onClickListener", "onNavigationClickListener",
				"onMenuItemClickListener", "onEndIconClickListener", "onCloseIconClickListener",
				"onChipChecked", "onButtonChecked", "onAdClicked", "onNotificationClicked",
				"onMarkerClicked", "onRewardedVideoAdClicked");
		m("tap_long", "onLongClick", "onLongClickListener", "onItemLongClicked",
				"onItemLongClickListener");
		m("touch", "onTouch", "onTouchListener");
		m("focus", "onFocusChange", "onFocusChangeListener");
		m("text", "onTextChanged", "beforeTextChanged", "afterTextChanged", "onEditorAction",
				"onQueryTextChange", "onQueryTextSubmit", "onTextChangedListener",
				"onEditorActionListener", "onQueryTextListener", "onSearchClose",
				"onSearchCloseListener", "onOTPComplete", "onOTPCompleteListener");
		m("check", "onCheckedChange", "onCheckedChanged", "onCheckChanged",
				"onCheckChangedListener", "onCheckedChangeListener");
		m("list", "onItemSelected", "onNothingSelected", "onItemClicked", "onChildClick",
				"onChildClickListener", "onGroupClick", "onGroupClickListener",
				"onBindCustomView", "onItemClickListener", "onItemSelectedListener",
				"onGroupCollapse", "onGroupExpand", "onGroupCollapseListener",
				"onGroupExpandListener");
		m("slider", "onProgressChanged", "onStartTrackingTouch", "onStopTrackingTouch",
				"onValueChange", "onValueChangeListener", "onRatingChanged",
				"onRangeSliderValueChange", "onSeekBarChangeListener",
				"onRatingBarChangeListener", "onSliderChangeListener");
		m("pages", "onPageSelected", "onPageScrolled", "onPageScrollStateChanged",
				"onPageChangeListener");
		m("tabs", "onTabSelected", "onTabUnselected", "onTabReselected",
				"onTabSelectedListener");
		m("refresh", "onRefresh", "onRefreshListener");
		m("nav", "onNavigationItemSelected", "onNavigationItemSelectedListener");
		m("offset", "onOffsetChanged", "onOffsetChangedListener");
		m("scroll", "onScrolled", "onScrollStateChanged", "onScrollChange",
				"onScrollChangeListener");
		m("clock", "onTimeChanged", "onTimeSet", "onDateChange", "onDateSet",
				"onTimeChangedListener", "onDateChangeListener", "onChronometerTick",
				"onChronometerTickListener", "onTimerTick");
		m("web", "onPageStarted", "onPageFinished", "onReceivedError", "onReceivedTitle",
				"onWebProgressChanged", "shouldOverrideUrlLoading");
		m("cloud", "onChildAdded", "onChildChanged", "onChildRemoved", "onChildMoved",
				"onCancelled", "onDataReceived", "onDataSent", "onResponse",
				"onErrorResponse", "onUploadProgress", "onDownloadProgress",
				"onUploadSuccess", "onDeleteSuccess", "onConnected", "onConnectionError",
				"onConnectionStopped");
		m("life", "initializeLogic", "Imports", "onCreate", "onStart", "onResume", "onPause",
				"onStop", "onDestroy", "onPostCreate", "onBackPressed", "onNewIntent",
				"onSaveInstanceState", "onRestoreInstanceState", "onConfigurationChanged",
				"onActivityResult", "onRequestPermissionsResult", "onTrimMemory",
				"onLowMemory", "onCreateOptionsMenu", "onOptionsItemSelected",
				"onCreateContextMenu", "onContextItemSelected");
		m("anim", "onAnimationStart", "onAnimationEnd", "onAnimationCancel",
				"onAnimationRepeat");
		m("speech", "onSpeechResult", "onSpeechError", "onSpeechDone", "onSpeechInit");
		m("media", "onPrepared", "onCompletion", "onBufferingUpdate", "onSeekComplete",
				"onVideoError", "onMediaError", "onPlayerStateChanged", "onIsPlayingChanged",
				"onPlaybackQualityChange", "onYouTubeError", "onYouTubePlayerListener",
				"onPreparedListener", "onCompletionListener", "onVideoErrorListener");
		m("pattern", "onPatternDetected", "onPatternStart", "onPatternCleared",
				"onPatternLockListener");
		m("sensor", "onSensorChanged", "onAccuracyChanged", "onLocationChanged");
		m("key", "onCodeSent", "onVerificationCompleted", "onVerificationFailed",
				"onCodeAutoRetrievalTimeout");
		m("fire", "onRewarded", "onRewardedVideoAdLoaded", "onRewardedVideoAdFailedToLoad",
				"onRewardedVideoAdOpened", "onRewardedVideoAdClosed",
				"onRewardedVideoAdStarted", "onRewardedVideoAdCompleted", "onAdLoaded",
				"onAdFailedToLoad", "onAdOpened", "onAdClosed", "onAdImpression");
		m("file", "onFilesPicked", "onFilesPickedCancel", "onPictureTaken",
				"onPictureTakenCancel");
		m("drawer", "onDrawerOpened", "onDrawerClosed", "onDrawerSlide", "onDrawerListener");
	}

	private EventIcons() {
	}

	public static Drawable get(Context context, String eventName) {
		String family = FAMILY.get(eventName);
		return new Glyph(family == null ? "dot" : family, DEFAULT_COLOR);
	}

	/** Tinted variant (used when the row is selected). */
	public static Drawable get(Context context, String eventName, int color) {
		String family = FAMILY.get(eventName);
		return new Glyph(family == null ? "dot" : family, color);
	}

	/**
	 * Draws one glyph inside a 24x24 box, scaled to the drawable bounds.
	 * Stroke based, so it stays sharp at every size.
	 */
	public static final class Glyph extends Drawable {

		private final String family;
		private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
		private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
		private final Path path = new Path();
		private int color;

		Glyph(String family, int color) {
			this.family = family;
			this.color = color;
			stroke.setStyle(Paint.Style.STROKE);
			stroke.setStrokeWidth(1.7f);
			stroke.setStrokeCap(Paint.Cap.ROUND);
			stroke.setStrokeJoin(Paint.Join.ROUND);
			stroke.setColor(color);
			fill.setStyle(Paint.Style.FILL);
			fill.setColor(color);
		}

		@Override
		public void draw(Canvas canvas) {
			Rect b = getBounds();
			if (b.width() <= 0 || b.height() <= 0) return;
			canvas.save();
			float s = Math.min(b.width(), b.height()) / 24.0f;
			canvas.translate(b.left + (b.width() - 24 * s) / 2f, b.top + (b.height() - 24 * s) / 2f);
			canvas.scale(s, s);

			if ("tap".equals(family)) {
				canvas.drawCircle(12, 12, 3.2f, fill);
				canvas.drawCircle(12, 12, 7.0f, stroke);
				canvas.drawCircle(12, 12, 10.4f, stroke);
			} else if ("tap_long".equals(family)) {
				canvas.drawCircle(10, 13, 2.8f, fill);
				canvas.drawCircle(10, 13, 6.4f, stroke);
				canvas.drawCircle(17.5f, 7.0f, 3.4f, stroke);
				canvas.drawLine(17.5f, 5.0f, 17.5f, 7.2f, stroke);
				canvas.drawLine(17.5f, 7.2f, 19.0f, 8.4f, stroke);
			} else if ("touch".equals(family)) {
				path.reset();
				path.moveTo(8.5f, 20.0f);
				path.lineTo(8.5f, 12.5f);
				path.lineTo(6.2f, 12.5f);
				path.lineTo(4.5f, 15.0f);
				path.lineTo(9.0f, 20.5f);
				path.lineTo(15.5f, 20.5f);
				path.lineTo(17.5f, 14.5f);
				path.lineTo(11.0f, 14.5f);
				path.lineTo(11.0f, 6.5f);
				canvas.drawPath(path, stroke);
			} else if ("focus".equals(family)) {
				canvas.drawCircle(12, 12, 7.0f, stroke);
				canvas.drawCircle(12, 12, 2.2f, fill);
				canvas.drawLine(12, 1.5f, 12, 5.0f, stroke);
				canvas.drawLine(12, 19.0f, 12, 22.5f, stroke);
				canvas.drawLine(1.5f, 12, 5.0f, 12, stroke);
				canvas.drawLine(19.0f, 12, 22.5f, 12, stroke);
			} else if ("text".equals(family)) {
				canvas.drawLine(5.5f, 6.0f, 15.5f, 6.0f, stroke);
				canvas.drawLine(10.5f, 6.0f, 10.5f, 18.5f, stroke);
				canvas.drawLine(17.5f, 9.0f, 17.5f, 18.5f, stroke);
				canvas.drawLine(7.5f, 18.5f, 13.5f, 18.5f, stroke);
			} else if ("check".equals(family)) {
				canvas.drawRect(4.0f, 4.0f, 20.0f, 20.0f, stroke);
				path.reset();
				path.moveTo(8.0f, 12.3f);
				path.lineTo(11.0f, 15.3f);
				path.lineTo(16.5f, 9.2f);
				canvas.drawPath(path, stroke);
			} else if ("list".equals(family)) {
				canvas.drawCircle(6.0f, 7.0f, 1.4f, fill);
				canvas.drawCircle(6.0f, 12.0f, 1.4f, fill);
				canvas.drawCircle(6.0f, 17.0f, 1.4f, fill);
				canvas.drawLine(9.5f, 7.0f, 19.5f, 7.0f, stroke);
				canvas.drawLine(9.5f, 12.0f, 19.5f, 12.0f, stroke);
				canvas.drawLine(9.5f, 17.0f, 19.5f, 17.0f, stroke);
			} else if ("slider".equals(family)) {
				canvas.drawLine(4.0f, 12.0f, 20.0f, 12.0f, stroke);
				canvas.drawCircle(15.0f, 12.0f, 3.2f, fill);
				canvas.drawCircle(15.0f, 12.0f, 3.2f, stroke);
			} else if ("pages".equals(family)) {
				canvas.drawRect(4.0f, 6.0f, 13.0f, 18.0f, stroke);
				canvas.drawRect(11.0f, 9.0f, 20.0f, 21.0f, stroke);
			} else if ("tabs".equals(family)) {
				canvas.drawLine(4.0f, 16.0f, 20.0f, 16.0f, stroke);
				canvas.drawLine(7.0f, 16.0f, 7.0f, 20.0f, stroke);
				canvas.drawLine(12.0f, 16.0f, 12.0f, 20.0f, stroke);
				canvas.drawLine(17.0f, 16.0f, 17.0f, 20.0f, stroke);
				canvas.drawLine(5.0f, 8.0f, 13.0f, 8.0f, stroke);
			} else if ("refresh".equals(family)) {
				path.reset();
				path.addArc(new RectF(4, 4, 20, 20), 40f, 250f);
				canvas.drawPath(path, stroke);
				path.reset();
				path.moveTo(16.0f, 3.5f);
				path.lineTo(19.5f, 6.0f);
				path.lineTo(16.0f, 8.5f);
				canvas.drawPath(path, stroke);
			} else if ("nav".equals(family)) {
				canvas.drawLine(4.0f, 7.0f, 20.0f, 7.0f, stroke);
				canvas.drawLine(4.0f, 12.0f, 20.0f, 12.0f, stroke);
				canvas.drawLine(4.0f, 17.0f, 14.0f, 17.0f, stroke);
			} else if ("offset".equals(family)) {
				canvas.drawLine(12.0f, 3.0f, 12.0f, 21.0f, stroke);
				path.reset();
				path.moveTo(8.5f, 6.5f); path.lineTo(12.0f, 3.0f); path.lineTo(15.5f, 6.5f);
				canvas.drawPath(path, stroke);
				path.reset();
				path.moveTo(8.5f, 17.5f); path.lineTo(12.0f, 21.0f); path.lineTo(15.5f, 17.5f);
				canvas.drawPath(path, stroke);
			} else if ("scroll".equals(family)) {
				canvas.drawRect(7.0f, 3.0f, 17.0f, 21.0f, stroke);
				canvas.drawLine(10.0f, 8.0f, 14.0f, 8.0f, stroke);
				canvas.drawLine(10.0f, 12.0f, 14.0f, 12.0f, stroke);
				canvas.drawLine(10.0f, 16.0f, 14.0f, 16.0f, stroke);
			} else if ("clock".equals(family)) {
				canvas.drawCircle(12, 12, 8.0f, stroke);
				canvas.drawLine(12, 7.0f, 12, 12.0f, stroke);
				canvas.drawLine(12, 12.0f, 16.0f, 14.0f, stroke);
			} else if ("web".equals(family)) {
				canvas.drawCircle(12, 12, 8.0f, stroke);
				canvas.drawLine(4.0f, 12.0f, 20.0f, 12.0f, stroke);
				path.reset();
				path.addArc(new RectF(7, 4, 17, 20), 90f, 180f);
				canvas.drawPath(path, stroke);
				path.reset();
				path.addArc(new RectF(7, 4, 17, 20), 270f, 180f);
				canvas.drawPath(path, stroke);
			} else if ("cloud".equals(family)) {
				path.reset();
				path.addCircle(9.5f, 14.0f, 4.2f, Path.Direction.CW);
				path.addCircle(14.5f, 13.0f, 5.0f, Path.Direction.CW);
				path.addCircle(16.0f, 16.0f, 3.2f, Path.Direction.CW);
				canvas.drawPath(path, stroke);
			} else if ("life".equals(family)) {
				path.reset();
				path.moveTo(8.5f, 5.0f);
				path.lineTo(19.0f, 12.0f);
				path.lineTo(8.5f, 19.0f);
				path.close();
				canvas.drawPath(path, stroke);
			} else if ("anim".equals(family)) {
				path.reset();
				path.addArc(new RectF(3, 6, 15, 18), 200f, 140f);
				canvas.drawPath(path, stroke);
				path.reset();
				path.addArc(new RectF(9, 6, 21, 18), 200f, 140f);
				canvas.drawPath(path, stroke);
				canvas.drawCircle(18.0f, 8.0f, 1.6f, fill);
			} else if ("speech".equals(family)) {
				canvas.drawRoundRect(4.0f, 6.0f, 20.0f, 16.0f, 3f, 3f, stroke);
				canvas.drawLine(9.0f, 19.0f, 12.0f, 16.0f, stroke);
				canvas.drawLine(8.5f, 11.0f, 8.5f, 12.5f, stroke);
				canvas.drawLine(12.0f, 9.5f, 12.0f, 12.5f, stroke);
				canvas.drawLine(15.5f, 11.0f, 15.5f, 12.5f, stroke);
			} else if ("media".equals(family)) {
				canvas.drawRect(4.0f, 6.0f, 20.0f, 18.0f, stroke);
				path.reset();
				path.moveTo(10.0f, 9.0f);
				path.lineTo(16.0f, 12.0f);
				path.lineTo(10.0f, 15.0f);
				path.close();
				canvas.drawPath(path, stroke);
			} else if ("pattern".equals(family)) {
				for (int r = 0; r < 3; r++) {
					for (int c = 0; c < 3; c++) {
						canvas.drawCircle(7.0f + c * 5.0f, 7.0f + r * 5.0f, 1.5f, fill);
					}
				}
			} else if ("sensor".equals(family)) {
				canvas.drawCircle(12, 12, 2.4f, fill);
				path.reset();
				path.addArc(new RectF(4, 4, 20, 20), 200f, 140f);
				canvas.drawPath(path, stroke);
				path.reset();
				path.addArc(new RectF(1, 1, 23, 23), 200f, 140f);
				canvas.drawPath(path, stroke);
			} else if ("key".equals(family)) {
				canvas.drawCircle(8.0f, 12.0f, 3.6f, stroke);
				canvas.drawLine(11.5f, 12.0f, 20.0f, 12.0f, stroke);
				canvas.drawLine(17.0f, 12.0f, 17.0f, 15.5f, stroke);
				canvas.drawLine(20.0f, 12.0f, 20.0f, 14.5f, stroke);
			} else if ("fire".equals(family)) {
				path.reset();
				path.moveTo(12.0f, 3.0f);
				path.cubicTo(16.5f, 8.0f, 18.5f, 10.5f, 18.5f, 14.0f);
				path.cubicTo(18.5f, 17.6f, 15.6f, 20.5f, 12.0f, 20.5f);
				path.cubicTo(8.4f, 20.5f, 5.5f, 17.6f, 5.5f, 14.0f);
				path.cubicTo(5.5f, 10.5f, 7.5f, 8.0f, 12.0f, 3.0f);
				canvas.drawPath(path, stroke);
			} else if ("file".equals(family)) {
				path.reset();
				path.moveTo(6.0f, 3.5f);
				path.lineTo(14.0f, 3.5f);
				path.lineTo(18.5f, 8.0f);
				path.lineTo(18.5f, 20.5f);
				path.lineTo(6.0f, 20.5f);
				path.close();
				canvas.drawPath(path, stroke);
				canvas.drawLine(14.0f, 3.5f, 14.0f, 8.0f, stroke);
				canvas.drawLine(14.0f, 8.0f, 18.5f, 8.0f, stroke);
			} else if ("drawer".equals(family)) {
				canvas.drawRect(4.0f, 4.0f, 20.0f, 20.0f, stroke);
				canvas.drawLine(10.0f, 4.0f, 10.0f, 20.0f, stroke);
				canvas.drawLine(13.0f, 9.0f, 17.5f, 9.0f, stroke);
				canvas.drawLine(13.0f, 12.0f, 17.5f, 12.0f, stroke);
			} else {
				canvas.drawCircle(12, 12, 3.0f, fill);
				canvas.drawCircle(12, 12, 8.0f, stroke);
			}
			canvas.restore();
		}

		@Override
		public void setAlpha(int alpha) {
			stroke.setAlpha(alpha);
			fill.setAlpha(alpha);
			invalidateSelf();
		}

		@Override
		public void setColorFilter(ColorFilter colorFilter) {
			stroke.setColorFilter(colorFilter);
			fill.setColorFilter(colorFilter);
			invalidateSelf();
		}

		@Override
		public int getOpacity() {
			return PixelFormat.TRANSLUCENT;
		}

		@Override
		public int getIntrinsicWidth() {
			return (int) (24 * 1.5f);
		}

		@Override
		public int getIntrinsicHeight() {
			return (int) (24 * 1.5f);
		}
	}
}
