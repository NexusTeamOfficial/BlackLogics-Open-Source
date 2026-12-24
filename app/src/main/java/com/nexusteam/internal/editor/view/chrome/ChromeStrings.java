package com.nexusteam.internal.editor.view.chrome;

import java.util.Locale;

/**
 * Hindi + English strings for the canvas chrome.
 *
 * <p>The editor ships no {@code values-hi} for the new controls, so the text lives here: the device
 * language picks the variant and a device set to Hindi gets Hindi, everything else English. Kept as
 * plain Java (no R.string ids) so the class compiles even before the resources are merged.</p>
 */
public final class ChromeStrings {

	private static Boolean forceHindi = null;

	private ChromeStrings() {
	}

	/** True when the device language is Hindi. */
	public static boolean hindi() {
		if (forceHindi != null) return forceHindi.booleanValue();
		try {
			String language = Locale.getDefault().getLanguage();
			return language != null && language.toLowerCase(Locale.US).startsWith("hi");
		} catch (Throwable ignored) {
			return false;
		}
	}

	/** Test hook: null = follow the device language. */
	public static void setForceHindi(Boolean value) {
		forceHindi = value;
	}

	/** Picks the Hindi or the English variant of a label. */
	public static String t(String hi, String en) {
		return hindi() ? hi : en;
	}

	// ---- the one bar above the canvas ------------------------------------

	public static String canvas() {
		return t("कैनवास", "Canvas");
	}

	public static String canvasAndBuild() {
		return t("कैनवास और बिल्ड", "Canvas & build");
	}

	public static String gestures() {
		return t("जेस्चर", "Gestures");
	}

	public static String gesturesHint() {
		return t("डिज़ाइन पर उँगली से क्या-क्या चले", "What the fingers do on the design");
	}

	public static String touchZoom() {
		return t("पिंच ज़ूम", "Pinch to zoom");
	}

	public static String touchZoomHint() {
		return t("2 उँगली से ज़ूम और पैन — डिफ़ॉल्ट बंद (विजेट खींचने में दिक्कत होती थी)",
				"Two fingers zoom and pan — off by default (it fought with widget drag)");
	}

	public static String overlays() {
		return t("ओवरले", "Overlays");
	}

	public static String overlaysHint() {
		return t("ब्लूप्रिंट, ग्रिड, रूलर और सेफ़ एरिया",
				"Blueprint, grid, rulers and safe area");
	}

	public static String canvasHint() {
		return t("डिवाइस साइज़, ब्लूप्रिंट, ग्रिड और बिल्ड — सब एक जगह",
				"Device size, blueprint, grid and build — all in one place");
	}

	public static String openCanvasSettings() {
		return t("कैनवास सेटिंग्स खोलें", "Open canvas settings");
	}

	public static String fit() {
		return t("फ़िट", "Fit");
	}

	public static String fitHint() {
		return t("डिज़ाइन को फिर से स्क्रीन में फ़िट करें", "Fit the design back into the canvas");
	}

	// ---- settings sheet --------------------------------------------------

	public static String canvasTab() {
		return t("कैनवास", "Canvas");
	}

	public static String buildTab() {
		return t("बिल्ड", "Build");
	}

	public static String close() {
		return t("बंद करें", "Close");
	}

	public static String devicePreview() {
		return t("डिवाइस प्रीव्यू", "Device preview");
	}

	public static String devicePreviewHint() {
		return t("डिज़ाइन को फ़ोन, टैबलेट और डेस्कटॉप साइज़ में देखें",
				"Check the design on phone, tablet and desktop sizes");
	}

	public static String orientation() {
		return t("दिशा", "Orientation");
	}

	public static String portrait() {
		return t("पोर्ट्रेट", "Portrait");
	}

	public static String landscapeLabel() {
		return t("लैंडस्केप", "Landscape");
	}

	public static String rotate() {
		return t("घुमाएँ", "Rotate");
	}

	public static String rotateHint() {
		return t("लैंडस्केप और पोर्ट्रेट बदलें", "Switch between portrait and landscape");
	}

	public static String moreDevices() {
		return t("और डिवाइस साइज़", "More device sizes");
	}

	public static String moreDevicesHint() {
		return t("दबाकर रखें: सभी साइज़ और कस्टम साइज़",
				"Long-press: all sizes and a custom size");
	}

	public static String pickDevice() {
		return t("डिवाइस साइज़ चुनें", "Choose a device size");
	}

	public static String customSize() {
		return t("कस्टम साइज़", "Custom size");
	}

	public static String customWidth() {
		return t("चौड़ाई (dp)", "Width (dp)");
	}

	public static String customHeight() {
		return t("ऊँचाई (dp)", "Height (dp)");
	}

	public static String apply() {
		return t("लागू करें", "Apply");
	}

	public static String cancel() {
		return t("रद्द करें", "Cancel");
	}

	public static String done() {
		return t("ठीक है", "Done");
	}

	public static String previewScale() {
		return t("प्रीव्यू साइज़", "Preview size");
	}

	public static String previewScaleHint() {
		return t("फ़ोन पर फ़िट बहुत छोटा लगे तो 'पढ़ने लायक' चुनें",
				"If Fit looks too small on a phone, pick Readable");
	}

	public static String readable() {
		return t("पढ़ने लायक", "Readable");
	}

	// ---- toggles ---------------------------------------------------------

	public static String blueprint() {
		return t("ब्लूप्रिंट", "Blueprint");
	}

	public static String blueprintHint() {
		return t("सिर्फ़ आउटलाइन और view id दिखाएँ — रंग और इमेज छिप जाते हैं",
				"Show outlines and view ids only — colours and images are hidden");
	}

	public static String showIds() {
		return t("View id दिखाएँ", "Show view ids");
	}

	public static String showIdsHint() {
		return t("हर विजेट के कोने में उसका id", "The id in the corner of every widget");
	}

	public static String grid() {
		return t("ग्रिड", "Grid");
	}

	public static String gridHint() {
		return t("डिज़ाइन पर हल्की ग्रिड लाइनें", "Faint grid lines over the design");
	}

	public static String gridStep() {
		return t("ग्रिड साइज़", "Grid size");
	}

	public static String rulers() {
		return t("रूलर", "Rulers");
	}

	public static String rulersHint() {
		return t("ऊपर और बाईं तरफ़ dp माप", "dp scale along the top and the left");
	}

	public static String safeArea() {
		return t("सेफ़ एरिया गाइड", "Safe-area guides");
	}

	public static String safeAreaHint() {
		return t("स्टेटस बार और नेविगेशन बार की पट्टी", "Status-bar and navigation-bar bands");
	}

	public static String actDuplicate() {
		return t("डुप्लिकेट", "Duplicate");
	}

	public static String actCopy() {
		return t("कॉपी", "Copy");
	}

	public static String actCut() {
		return t("कट", "Cut");
	}

	public static String actPasteInside() {
		return t("पेस्ट (अंदर)", "Paste inside");
	}

	public static String actPasteAfter() {
		return t("पेस्ट (बाद में)", "Paste after");
	}

	public static String actDelete() {
		return t("डिलीट", "Delete");
	}

	public static String actWrap() {
		return t("लेआउट में लपेटें", "Wrap in layout");
	}

	public static String actFront() {
		return t("सबसे आगे", "Bring to front");
	}

	public static String actBack() {
		return t("सबसे पीछे", "Send to back");
	}

	public static String actEditId() {
		return t("ID बदलें", "Edit ID");
	}

	public static String actAutoPosition() {
		return t("ऑटो पोज़िशन", "Auto position");
	}

	public static String actAutoPositionNone() {
		return t("पोज़िशन पहले से सेट है", "Position attributes are already set");
	}

	public static String wrapLinearV() {
		return t("Linear (V)", "Linear (V)");
	}

	public static String wrapLinearH() {
		return t("Linear (H)", "Linear (H)");
	}

	public static String wrapFrame() {
		return t("Frame", "Frame");
	}

	public static String wrapConstraint() {
		return t("Constraint", "Constraint");
	}

	public static String wrapTitle() {
		return t("इसे लपेटें", "Wrap in");
	}

	public static String wrapChip() {
		return t("Wrap", "Wrap");
	}

	public static String menuDone() {
		return t("हो गया", "Done");
	}

	public static String toastCopied() {
		return t("कॉपी हुआ", "Copied");
	}

	public static String toastNothingToPaste() {
		return t("पेस्ट करने के लिए कुछ नहीं", "Nothing to paste");
	}

	public static String toastCannotPaste() {
		return t("यहाँ पेस्ट नहीं हो सकता", "Cannot paste here");
	}

	public static String toastCannotWrap() {
		return t("इसे लपेट नहीं सकते", "Cannot wrap this");
	}

	public static String selectionTools() {
		return t("सिलेक्शन टूल", "Selection tools");
	}

	public static String selectionToolsHint() {
		return t("चुने हुए विजेट के पास तैरते शॉर्टकट", "Shortcuts floating next to the selected widget");
	}

	public static String wrapChipRow() {
		return t("Wrap चिप", "Wrap chip");
	}

	public static String wrapChipRowHint() {
		return t("चुने विजेट के कोने पर एक-टैप में लेआउट में लपेटें", "One tap on the selection to wrap it in a layout");
	}

	public static String measure() {
		return t("माप और जाँच", "Measure & check");
	}

	public static String measureHint() {
		return t("साइज़, मार्जिन/पैडिंग और छोटे टच टारगेट", "Sizes, margin / padding and small touch targets");
	}

	public static String sizeLabels() {
		return t("साइज़ लेबल", "Size labels");
	}

	public static String sizeLabelsHint() {
		return t("हर विजेट पर उसका dp साइज़", "Each widget's size in dp");
	}

	public static String spacing() {
		return t("मार्जिन / पैडिंग", "Margin / padding");
	}

	public static String spacingHint() {
		return t("मार्जिन नारंगी, पैडिंग हरा", "Margin in orange, padding in green");
	}

	public static String touchCheck() {
		return t("छोटे टच टारगेट", "Small touch targets");
	}

	public static String touchCheckHint() {
		return t("बटन वगैरह 48dp से छोटे हों तो लाल निशान", "Red outline on buttons and the like under 48dp");
	}

	public static String resetCanvas() {
		return t("कैनवास रीसेट करें", "Reset canvas");
	}

	public static String resetCanvasHint() {
		return t("सारे टॉगल डिफ़ॉल्ट पर, डिवाइस वही रहेगा",
				"All toggles back to default; the device stays the same");
	}

	public static String canvasReset() {
		return t("कैनवास रीसेट हो गया", "Canvas reset");
	}

	// ---- build tab -------------------------------------------------------

	public static String run() {
		return t("रन", "Run");
	}

	public static String runHint() {
		return t("ऐप को कंपाइल और टेस्ट करें", "Compile and test the app");
	}

	public static String tools() {
		return t("बिल्ड टूल्स", "Build tools");
	}

	public static String toolsHint() {
		return t("बिल्ड सेटिंग्स, लास्ट एरर, सोर्स कोड",
				"Build settings, last error, source code");
	}

	public static String shortcuts() {
		return t("कीबोर्ड शॉर्टकट", "Keyboard shortcuts");
	}

	public static String shortcutsHint() {
		return t("PC / एमुलेटर पर काम आते हैं", "Handy on a PC or emulator");
	}

	public static String shortcutsTitle() {
		return t("कीबोर्ड शॉर्टकट", "Keyboard shortcuts");
	}

	// ---- misc ------------------------------------------------------------

	public static String selected() {
		return t("चुना गया", "selected");
	}

	public static String zoom() {
		return t("ज़ूम", "Zoom");
	}

	public static String zoomHint() {
		return t("दो उँगली से पिंच करें, तीन उँगली से फ़िट पर वापस",
				"Pinch with two fingers, three fingers to fit again");
	}

	public static String fitToScreen() {
		return t("स्क्रीन में फ़िट करें", "Fit to screen");
	}

	public static String emptyCanvasHint() {
		return t("बाईं तरफ़ से विजेट खींच कर यहाँ छोड़ें",
				"Drag a widget from the palette and drop it here");
	}

	// ---- preview theme + motion (v28) ------------------------------------

	public static String previewLook() {
		return t("प्रीव्यू रूप", "Preview look");
	}

	public static String previewLookHint() {
		return t("ऐप जैसा दिखे — थीम और मोशन", "How the app looks and moves");
	}

	public static String nightPreview() {
		return t("डार्क थीम प्रीव्यू", "Dark theme preview");
	}

	public static String nightPreviewHint() {
		return t("डिज़ाइन को नाइट (डार्क) पैलेट में दिखाएँ", "Draw the design in the night palette");
	}

	public static String animatePreview() {
		return t("एनिमेशन प्रीव्यू", "Animate preview");
	}

	public static String animatePreviewHint() {
		return t("विजेट छोड़ने और स्क्रीन खुलने पर एंटर एनिमेशन चले",
				"Play the enter animation when a widget lands or the screen loads");
	}

	public static String playAnimation() {
		return t("एनिमेशन चलाएँ", "Play animation");
	}

	public static String playAnimationHint() {
		return t("पूरी स्क्रीन का एंटर एनिमेशन दोबारा देखें",
				"Replay the screen's entrance animation");
	}

	public static String on() {
		return t("चालू", "On");
	}

	public static String off() {
		return t("बंद", "Off");
	}
}
