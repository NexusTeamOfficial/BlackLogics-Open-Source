package coyamo.visualxml.lib.proxy;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;

import org.xmlpull.v1.XmlPullParser;

import java.util.HashMap;
import java.util.Map;

import coyamo.visualxml.lib.parser.AndroidXmlParser;
import coyamo.visualxml.lib.utils.MessageArray;
import coyamo.visualxml.lib.utils.Utils;

@SuppressLint("RtlHardcoded")
public class ProxyAttributeSet {

    private static Map<String, Map<String, String>> enumMap = new HashMap<>();

    private static Map<String, Map<String, Integer>> flagMap = new HashMap<>();

    static {
        Map<String, String> orientationMap = new HashMap<>();
        enumMap.put("orientation", orientationMap);
        orientationMap.put("vertical", "1");
        orientationMap.put("horizontal", "0");


        Map<String, String> layoutMap = new HashMap<>();
        enumMap.put("layout_width", layoutMap);
        enumMap.put("layout_height", layoutMap);
        layoutMap.put("fill_parent", String.valueOf(ViewGroup.LayoutParams.MATCH_PARENT));
        layoutMap.put("match_parent", String.valueOf(ViewGroup.LayoutParams.MATCH_PARENT));
        layoutMap.put("wrap_content", String.valueOf(ViewGroup.LayoutParams.WRAP_CONTENT));

        Map<String, String> importantForAccessibilityMap = new HashMap<>();
        enumMap.put("importantForAccessibility", importantForAccessibilityMap);
        importantForAccessibilityMap.put("auto", String.valueOf(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO));
        importantForAccessibilityMap.put("yes", String.valueOf(View.IMPORTANT_FOR_ACCESSIBILITY_YES));
        importantForAccessibilityMap.put("no", String.valueOf(View.IMPORTANT_FOR_ACCESSIBILITY_NO));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            importantForAccessibilityMap.put("noHideDescendants", String.valueOf(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS));
        }


        Map<String, String> verticalScrollbarPositionMap = new HashMap<>();
        enumMap.put("verticalScrollbarPosition", verticalScrollbarPositionMap);
        verticalScrollbarPositionMap.put("defaultPosition", String.valueOf(View.SCROLLBAR_POSITION_DEFAULT));
        verticalScrollbarPositionMap.put("left", String.valueOf(View.SCROLLBAR_POSITION_LEFT));
        verticalScrollbarPositionMap.put("right", String.valueOf(View.SCROLLBAR_POSITION_RIGHT));


        Map<String, String> typefaceMap = new HashMap<>();
        enumMap.put("typeface", typefaceMap);
        typefaceMap.put("sans", "SANS_SERIF");
        typefaceMap.put("serif", "SERIF");
        typefaceMap.put("monospace", "MONOSPACE");
        typefaceMap.put("normal", "DEFAULT");

        Map<String, String> ellipsizeMap = new HashMap<>();
        enumMap.put("ellipsize", ellipsizeMap);
        ellipsizeMap.put("none", "END_SMALL");
        ellipsizeMap.put("start", "START");
        ellipsizeMap.put("middle", "MIDDLE");
        ellipsizeMap.put("end", "END");
        ellipsizeMap.put("marquee", "MARQUEE");

        Map<String, String> textDirectionMap = new HashMap<>();
        enumMap.put("textDirection", textDirectionMap);
        textDirectionMap.put("inherit", String.valueOf(View.TEXT_DIRECTION_INHERIT));
        textDirectionMap.put("firstStrong", String.valueOf(View.TEXT_DIRECTION_FIRST_STRONG));
        textDirectionMap.put("anyRtl", String.valueOf(View.TEXT_DIRECTION_ANY_RTL));
        textDirectionMap.put("ltr", String.valueOf(View.TEXT_DIRECTION_LTR));
        textDirectionMap.put("rtl", String.valueOf(View.TEXT_DIRECTION_RTL));
        textDirectionMap.put("locale", String.valueOf(View.TEXT_DIRECTION_LOCALE));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            textDirectionMap.put("firstStrongLtr", String.valueOf(View.TEXT_DIRECTION_FIRST_STRONG_LTR));
            textDirectionMap.put("firstStrongRtl", String.valueOf(View.TEXT_DIRECTION_FIRST_STRONG_RTL));

        }


        Map<String, String> alignmentModeMap = new HashMap<>();
        enumMap.put("alignmentMode", alignmentModeMap);
        alignmentModeMap.put("alignBounds", "0");
        alignmentModeMap.put("alignMargins", "1");


        Map<String, String> scaleTypeMap = new HashMap<>();
        enumMap.put("scaleType", scaleTypeMap);
        scaleTypeMap.put("matrix", "MATRIX");
        scaleTypeMap.put("fitXY", "FIT_XY");
        scaleTypeMap.put("fitStart", "FIT_START");
        scaleTypeMap.put("fitCenter", "FIT_CENTER");
        scaleTypeMap.put("fitEnd", "FIT_END");
        scaleTypeMap.put("center", "CENTER");
        scaleTypeMap.put("centerCrop", "CENTER_CROP");
        scaleTypeMap.put("centerInside", "CENTER_INSIDE");

        Map<String, String> scrollbarStyleMap = new HashMap<>();
        enumMap.put("scrollbarStyle", scrollbarStyleMap);
        scrollbarStyleMap.put("insideOverlay", String.valueOf(View.SCROLLBARS_INSIDE_OVERLAY));
        scrollbarStyleMap.put("insideInset", String.valueOf(View.SCROLLBARS_INSIDE_INSET));
        scrollbarStyleMap.put("outsideOverlay", String.valueOf(View.SCROLLBARS_OUTSIDE_OVERLAY));
        scrollbarStyleMap.put("outsideInset", String.valueOf(View.SCROLLBARS_OUTSIDE_INSET));

        Map<String, String> overScrollModeMap = new HashMap<>();
        enumMap.put("overScrollMode", overScrollModeMap);
        overScrollModeMap.put("always", String.valueOf(View.OVER_SCROLL_ALWAYS));
        overScrollModeMap.put("ifContentScrolls", String.valueOf(View.OVER_SCROLL_IF_CONTENT_SCROLLS));
        overScrollModeMap.put("never", String.valueOf(View.OVER_SCROLL_NEVER));

        Map<String, String> layoutDirectionMap = new HashMap<>();
        enumMap.put("layoutDirection", layoutDirectionMap);
        layoutDirectionMap.put("ltr", String.valueOf(View.LAYOUT_DIRECTION_LTR));
        layoutDirectionMap.put("rtl", String.valueOf(View.LAYOUT_DIRECTION_RTL));
        layoutDirectionMap.put("inherit", String.valueOf(View.LAYOUT_DIRECTION_INHERIT));
        layoutDirectionMap.put("locale", String.valueOf(View.LAYOUT_DIRECTION_LOCALE));

        Map<String, String> layerTypeMap = new HashMap<>();
        enumMap.put("layerType", layerTypeMap);
        layerTypeMap.put("none", String.valueOf(View.LAYER_TYPE_NONE));
        layerTypeMap.put("software", String.valueOf(View.LAYER_TYPE_SOFTWARE));
        layerTypeMap.put("hardware", String.valueOf(View.LAYER_TYPE_HARDWARE));


        Map<String, String> drawingCacheQualityMap = new HashMap<>();
        enumMap.put("drawingCacheQuality", drawingCacheQualityMap);
        drawingCacheQualityMap.put("auto", String.valueOf(View.DRAWING_CACHE_QUALITY_AUTO));
        drawingCacheQualityMap.put("low", String.valueOf(View.DRAWING_CACHE_QUALITY_LOW));
        drawingCacheQualityMap.put("high", String.valueOf(View.DRAWING_CACHE_QUALITY_HIGH));

        Map<String, String> visibilityMap = new HashMap<>();
        enumMap.put("visibility", visibilityMap);
        visibilityMap.put("visible", String.valueOf(View.VISIBLE));
        visibilityMap.put("invisible", String.valueOf(View.INVISIBLE));
        visibilityMap.put("gone", String.valueOf(View.GONE));

    }






    static {

        Map<String, Integer> textStyleMap = new HashMap<>();
        flagMap.put("textStyle", textStyleMap);
        textStyleMap.put("normal", 0);
        textStyleMap.put("bold", 1);
        textStyleMap.put("italic", 2);

        Map<String, Integer> inputTypeMap = new HashMap<>();
        flagMap.put("inputType", inputTypeMap);
        inputTypeMap.put("none", 0x00000000);
        inputTypeMap.put("text", 0x00000001);
        inputTypeMap.put("textCapCharacters", 0x00001001);
        inputTypeMap.put("textCapWords", 0x00002001);
        inputTypeMap.put("textCapSentences", 0x00004001);
        inputTypeMap.put("textAutoCorrect", 0x00008001);
        inputTypeMap.put("textAutoComplete", 0x00010001);
        inputTypeMap.put("textMultiLine", 0x00020001);
        inputTypeMap.put("textImeMultiLine", 0x00040001);
        inputTypeMap.put("textNoSuggestions", 0x00080001);
        inputTypeMap.put("textUri", 0x00000011);
        inputTypeMap.put("textEmailAddress", 0x00000021);
        inputTypeMap.put("textEmailSubject", 0x00000031);
        inputTypeMap.put("textShortMessage", 0x00000041);
        inputTypeMap.put("textLongMessage", 0x00000051);
        inputTypeMap.put("textPersonName", 0x00000061);
        inputTypeMap.put("textPostalAddress", 0x00000071);
        inputTypeMap.put("textPassword", 0x00000081);
        inputTypeMap.put("textVisiblePassword", 0x00000091);
        inputTypeMap.put("textWebEditText", 0x000000a1);
        inputTypeMap.put("textFilter", 0x000000b1);
        inputTypeMap.put("textPhonetic", 0x000000c1);
        inputTypeMap.put("textWebEmailAddress", 0x000000d1);
        inputTypeMap.put("textWebPassword", 0x000000e1);
        inputTypeMap.put("number", 0x00000002);
        inputTypeMap.put("numberSigned", 0x00001002);
        inputTypeMap.put("numberDecimal", 0x00002002);
        inputTypeMap.put("numberPassword", 0x00000012);
        inputTypeMap.put("phone", 0x00000003);
        inputTypeMap.put("datetime", 0x00000004);
        inputTypeMap.put("date", 0x00000014);
        inputTypeMap.put("time", 0x00000024);

        Map<String, Integer> scrollbarsMap = new HashMap<>();
        flagMap.put("scrollbars", scrollbarsMap);
        scrollbarsMap.put("none", 0x00000000);
        scrollbarsMap.put("horizontal", 0x00001000);
        scrollbarsMap.put("vertical", 0x00002000);

        Map<String, Integer> fadingEdgeMap = new HashMap<>();
        flagMap.put("fadingEdge", fadingEdgeMap);
        flagMap.put("requiresFadingEdge", fadingEdgeMap);
        fadingEdgeMap.put("none", 0x00000000);
        fadingEdgeMap.put("horizontal", 0x00001000);
        fadingEdgeMap.put("vertical", 0x00002000);

        Map<String, Integer> gravityMap = new HashMap<>();
        flagMap.put("gravity", gravityMap);
        flagMap.put("layout_gravity", gravityMap);
        flagMap.put("foregroundGravity", gravityMap);
        gravityMap.put("top", Gravity.TOP);
        gravityMap.put("bottom", Gravity.BOTTOM);
        gravityMap.put("left", Gravity.LEFT);
        gravityMap.put("right", Gravity.RIGHT);
        gravityMap.put("center_vertical", Gravity.CENTER_VERTICAL);
        gravityMap.put("fill_vertical", Gravity.FILL_VERTICAL);
        gravityMap.put("center_horizontal", Gravity.CENTER_HORIZONTAL);
        gravityMap.put("fill_horizontal", Gravity.FILL_HORIZONTAL);
        gravityMap.put("center", Gravity.CENTER);
        gravityMap.put("fill", Gravity.FILL);
        gravityMap.put("clip_vertical", Gravity.CLIP_VERTICAL);
        gravityMap.put("clip_horizontal", Gravity.CLIP_HORIZONTAL);
        gravityMap.put("start", Gravity.START);
        gravityMap.put("end", Gravity.END);
    }

    private MessageArray debug = MessageArray.getInstanse();
    private XmlPullParser mParser;
    private Context ctx;
    private ProxyResources resource;


    public ProxyAttributeSet(XmlPullParser parser, Context ctx) {
        this.ctx = ctx;
        mParser = parser;
        resource = ProxyResources.getInstance();
    }

	public void setTo(final View v) {

        if (hasAttribute("id")) {
            resource.registerViewId(v, getAttributeValue(AndroidXmlParser.ANDROID_NS, "id"));
        }

        if (!hasAttribute("layout_width")) {
            Utils.setField(v.getLayoutParams(), "width", -2);
            if (!mParser.getName().equals("include"))
                debug.logE(mParser.getLineNumber() + "行 " + mParser.getColumnNumber() + "列：" + mParser.getName() + " layout_width 不能忽略，已经自动设置为wrap_content。");

        }
        if (!hasAttribute("layout_height")) {
            Utils.setField(v.getLayoutParams(), "height", -2);
            if (!mParser.getName().equals("include"))
                debug.logE(mParser.getLineNumber() + "行 " + mParser.getColumnNumber() + "列：" + mParser.getName() + " layout_height 不能忽略，已经自动设置为wrap_content。");

        }

		for (int i = 0; i < getAttributeCount(); i++) {
			String name = getAttributeName(i);
			final String value = getAttributeValue(i);
			if (mParser.getAttributeNamespace(i).equals(AndroidXmlParser.ANDROID_NS)) {
				if (applyAttrGroup0(v, name, value)) continue;
				if (applyAttrGroup1(v, name, value)) continue;
				if (applyAttrGroup2(v, name, value)) continue;
				if (applyAttrGroup3(v, name, value)) continue;
				if (applyAttrGroup4(v, name, value)) continue;
				if (applyAttrGroup5(v, name, value)) continue;
				if (applyAttrGroup6(v, name, value)) continue;
				if (applyAttrGroup7(v, name, value)) continue;
			}
		}
	}

	private boolean applyAttrGroup0(final View v, String name, final String value) {
		switch (name) {
                    case "layout_centerInParent":
                        if (Boolean.parseBoolean(value))
                            Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class}, RelativeLayout.CENTER_IN_PARENT);
                        return true;
                    case "layout_centerVertical":
                        if (Boolean.parseBoolean(value))
                            Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class}, RelativeLayout.CENTER_VERTICAL);
                        return true;
                    case "layout_centerHorizontal":
                        if (Boolean.parseBoolean(value))
                            Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class}, RelativeLayout.CENTER_HORIZONTAL);
                        return true;
                    case "layout_alignEnd":
                        Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class, int.class}, RelativeLayout.ALIGN_END, resource.getId(value));
                        return true;
                    case "layout_alignStart":
                        Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class, int.class}, RelativeLayout.ALIGN_START, resource.getId(value));
                        return true;
                    case "layout_alignLeft":
                        Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class, int.class}, RelativeLayout.ALIGN_LEFT, resource.getId(value));
                        return true;
                    case "layout_alignRight":
                        Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class, int.class}, RelativeLayout.ALIGN_RIGHT, resource.getId(value));
                        return true;
                    case "layout_alignTop":
                        Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class, int.class}, RelativeLayout.ALIGN_TOP, resource.getId(value));
                        return true;
                    case "layout_alignBottom":
                        Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class, int.class}, RelativeLayout.ALIGN_BOTTOM, resource.getId(value));
                        return true;
                    case "layout_alignBaseline":
                        Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class, int.class}, RelativeLayout.ALIGN_BASELINE, resource.getId(value));
                        return true;
                    case "layout_toRightOf":
                        Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class, int.class}, RelativeLayout.RIGHT_OF, resource.getId(value));
                        return true;
                    case "layout_toLeftOf":
                        Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class, int.class}, RelativeLayout.LEFT_OF, resource.getId(value));
                        return true;
                    case "layout_toStartOf":
                        Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class, int.class}, RelativeLayout.START_OF, resource.getId(value));
                        return true;
                    case "layout_toEndOf":
                        Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class, int.class}, RelativeLayout.END_OF, resource.getId(value));
                        return true;
                    case "layout_above":
                        Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class, int.class}, RelativeLayout.ABOVE, resource.getId(value));
                        return true;
                    case "layout_below":
                        Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class, int.class}, RelativeLayout.BELOW, resource.getId(value));
                        return true;
                    case "layout_alignParentRight":
                        if (Boolean.parseBoolean(value))
                            Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class}, RelativeLayout.ALIGN_PARENT_RIGHT);
                        return true;
                    case "layout_alignParentBottom":
                        if (Boolean.parseBoolean(value))
                            Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class}, RelativeLayout.ALIGN_PARENT_BOTTOM);
                        return true;
                    case "layout_alignParentEnd":
                        if (Boolean.parseBoolean(value))
                            Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class}, RelativeLayout.ALIGN_PARENT_END);
                        return true;
                    case "layout_alignParentLeft":
                        if (Boolean.parseBoolean(value))
                            Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class}, RelativeLayout.ALIGN_PARENT_LEFT);
                        return true;
                    case "layout_alignParentStart":
                        if (Boolean.parseBoolean(value))
                            Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class}, RelativeLayout.ALIGN_PARENT_START);
                        return true;
                    case "layout_alignParentTop":
                        if (Boolean.parseBoolean(value))
                            Utils.invoke(v.getLayoutParams(), "addRule", new Class[]{int.class}, RelativeLayout.ALIGN_PARENT_TOP);
                        return true;
                    case "layout_margin":
                        int layout_margin = Integer.parseInt(value);
                        Utils.invoke(v.getLayoutParams(), "setMargins", new Class[]{int.class, int.class, int.class, int.class}, layout_margin, layout_margin, layout_margin, layout_margin);
                        return true;
                    case "layout_marginStart":
                        if (!hasAttribute("layout_margin"))
                            Utils.invoke(v.getLayoutParams(), "setMarginStart", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "layout_marginEnd":
                        if (!hasAttribute("layout_margin"))
                            Utils.invoke(v.getLayoutParams(), "setMarginEnd", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
		default:
			return false;
		}
	}

	private boolean applyAttrGroup1(final View v, String name, final String value) {
		switch (name) {
                    case "layout_marginBottom":
                        if (!hasAttribute("layout_margin"))
                            Utils.setField(v.getLayoutParams(), "bottomMargin", Integer.parseInt(value));
                        return true;
                    case "layout_marginTop":
                        if (!hasAttribute("layout_margin"))
                            Utils.setField(v.getLayoutParams(), "topMargin", Integer.parseInt(value));
                        return true;
                    case "layout_marginLeft":
                        if (!hasAttribute("layout_margin"))
                            Utils.setField(v.getLayoutParams(), "leftMargin", Integer.parseInt(value));
                        return true;
                    case "layout_marginRight":
                        if (!hasAttribute("layout_margin"))
                            Utils.setField(v.getLayoutParams(), "rightMargin", Integer.parseInt(value));
                        return true;
                    case "layout_width":
                        Utils.setField(v.getLayoutParams(), "width", Integer.parseInt(value));
                        return true;
                    case "layout_height":
                        Utils.setField(v.getLayoutParams(), "height", Integer.parseInt(value));
                        return true;
                    case "layout_weight":
                        Utils.setField(v.getLayoutParams(), "weight", Float.parseFloat(value));
                        return true;
                    case "id":
                        return true;
                    case "src":
                        Utils.invoke(v, "setImageDrawable", new Class[]{Drawable.class}, resource.getDrawable(value));
                        return true;
                    case "visibility":
                        Utils.invoke(v, "setVisibility", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "text":
                        Utils.invoke(v, "setText", new Class[]{CharSequence.class}, resource.getString(value));
                        return true;
                    case "elevation":
                        Utils.invoke(v, "setElevation", new Class[]{float.class}, Float.parseFloat(value));
                        return true;
                    case "gravity":
                        Utils.invoke(v, "setGravity", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "orientation":
                        Utils.invoke(v, "setOrientation", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "width":
                        Utils.invoke(v, "setWidth", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "height":
                        Utils.invoke(v, "setHeight", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "maxEms":
                        Utils.invoke(v, "setMaxEms", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "ems":
                        Utils.invoke(v, "setEms", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "hint":
                        Utils.invoke(v, "setHint", new Class[]{CharSequence.class}, resource.getString(value));
                        return true;
                    case "lines":
                        Utils.invoke(v, "setLines", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "maxLines":
                        Utils.invoke(v, "setMaxLines", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "maxWidth":
                        Utils.invoke(v, "setMaxWidth", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "minEms":
                        Utils.invoke(v, "setMinEms", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "minHeight":
                        Utils.invoke(v, "setMinHeight", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "minLines":
                        Utils.invoke(v, "setMinLines", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
		default:
			return false;
		}
	}

	private boolean applyAttrGroup2(final View v, String name, final String value) {
		switch (name) {
                    case "minWidth":
                        Utils.invoke(v, "setMinWidth", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "maxHeight":
                        Utils.invoke(v, "setMaxHeight", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "singleLine":
                        Utils.invoke(v, "setSingleLine", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "textColor":
                        Utils.invoke(v, "setTextColor", new Class[]{int.class}, resource.getColor(value));
                        return true;
                    case "textColorHighlight":
                        Utils.invoke(v, "setHighlightColor", new Class[]{int.class}, resource.getColor(value));
                        return true;
                    case "textColorHint":
                        Utils.invoke(v, "setHintTextColor", new Class[]{int.class}, resource.getColor(value));
                        return true;
                    case "textColorLink":
                        Utils.invoke(v, "setLinkTextColor", new Class[]{int.class}, resource.getColor(value));
                        return true;
                    case "textScaleX":
                        Utils.invoke(v, "setTextScaleX", new Class[]{float.class}, Float.parseFloat(value));
                        return true;
                    case "textIsSelectable":
                        Utils.invoke(v, "setTextIsSelectable", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "textSize":
                        Utils.invoke(v, "setTextSize", new Class[]{int.class, float.class}, TypedValue.COMPLEX_UNIT_PX, Float.parseFloat(value));
                        return true;
                    case "padding": {
                        int p = Integer.parseInt(value);
                        Utils.invoke(v, "setPadding", new Class[]{int.class, int.class, int.class, int.class}, p, p, p, p);
                        return true;
                    }
                    case "paddingLeft": {
                        if (hasAttribute("padding")) return true;
                        int top = (int) Utils.invoke(v, "getPaddingTop", null);
                        int right = (int) Utils.invoke(v, "getPaddingRight", null);
                        int bottom = (int) Utils.invoke(v, "getPaddingBottom", null);
                        Utils.invoke(v, "setPadding", new Class[]{int.class, int.class, int.class, int.class}, Integer.parseInt(value), top, right, bottom);
                        return true;
                    }
                    case "paddingStart": {
                        if (hasAttribute("padding")) return true;
                        int top = (int) Utils.invoke(v, "getPaddingTop", null);
                        int bottom = (int) Utils.invoke(v, "getPaddingBottom", null);
                        int end = (int) Utils.invoke(v, "getPaddingEnd", null);
                        Utils.invoke(v, "setPaddingRelative", new Class[]{int.class, int.class, int.class, int.class}, Integer.parseInt(value), top, end, bottom);
                        return true;
                    }
                    case "paddingRight": {
                        if (hasAttribute("padding")) return true;
                        int left = (int) Utils.invoke(v, "getPaddingLeft", null);
                        int top = (int) Utils.invoke(v, "getPaddingTop", null);
                        int bottom = (int) Utils.invoke(v, "getPaddingBottom", null);
                        Utils.invoke(v, "setPadding", new Class[]{int.class, int.class, int.class, int.class}, left, top, Integer.parseInt(value), bottom);
                        return true;
                    }
                    case "paddingEnd": {
                        if (hasAttribute("padding")) return true;
                        int top = (int) Utils.invoke(v, "getPaddingTop", null);
                        int bottom = (int) Utils.invoke(v, "getPaddingBottom", null);
                        int start = (int) Utils.invoke(v, "getPaddingStart", null);
                        Utils.invoke(v, "setPaddingRelative", new Class[]{int.class, int.class, int.class, int.class}, start, top, Integer.parseInt(value), bottom);
                        return true;
                    }
                    case "paddingTop": {
                        if (hasAttribute("padding")) return true;
                        int left = (int) Utils.invoke(v, "getPaddingLeft", null);
                        int right = (int) Utils.invoke(v, "getPaddingRight", null);
                        int bottom = (int) Utils.invoke(v, "getPaddingBottom", null);
                        Utils.invoke(v, "setPadding", new Class[]{int.class, int.class, int.class, int.class}, left, Integer.parseInt(value), right, bottom);
                        return true;
                    }
                    case "paddingBottom": {
                        if (hasAttribute("padding")) return true;
                        int left = (int) Utils.invoke(v, "getPaddingLeft", null);
                        int top = (int) Utils.invoke(v, "getPaddingTop", null);
                        int right = (int) Utils.invoke(v, "getPaddingRight", null);
                        Utils.invoke(v, "setPadding", new Class[]{int.class, int.class, int.class, int.class}, left, top, right, Integer.parseInt(value));
                        return true;
                    }
                    case "rotation":
                        Utils.invoke(v, "setRotation", new Class[]{float.class}, Float.parseFloat(value));
                        return true;
                    case "rotationX":
                        Utils.invoke(v, "setRotationX", new Class[]{float.class}, Float.parseFloat(value));
                        return true;
                    case "rotationY":
                        Utils.invoke(v, "setRotationY", new Class[]{float.class}, Float.parseFloat(value));
                        return true;
                    case "scaleX":
                        Utils.invoke(v, "setScaleX", new Class[]{float.class}, Float.parseFloat(value));
                        return true;
                    case "scaleY":
                        Utils.invoke(v, "setScaleY", new Class[]{float.class}, Float.parseFloat(value));
                        return true;
                    case "shadowColor": {
                        int color = resource.getColor(value);
                        float dx = (float) Utils.invoke(v, "getShadowDx", null);
                        float dy = (float) Utils.invoke(v, "getShadowDy", null);
                        float r = (float) Utils.invoke(v, "getShadowRadius", null);
                        Utils.invoke(v, "setShadowLayer", new Class[]{float.class, float.class, float.class, int.class}, r, dx, dy, color);
                        return true;
                    }

                    case "shadowDx": {
                        int color = (int) Utils.invoke(v, "getShadowColor", null);
                        float dx = Float.parseFloat(value);
                        float dy = (float) Utils.invoke(v, "getShadowDy", null);
                        float r = (float) Utils.invoke(v, "getShadowRadius", null);
                        Utils.invoke(v, "setShadowLayer", new Class[]{float.class, float.class, float.class, int.class}, r, dx, dy, color);
                        return true;
                    }

                    case "shadowDy": {
                        int color = (int) Utils.invoke(v, "getShadowColor", null);
                        float dx = (float) Utils.invoke(v, "getShadowDx", null);
                        float dy = Float.parseFloat(value);
                        float r = (float) Utils.invoke(v, "getShadowRadius", null);
                        Utils.invoke(v, "setShadowLayer", new Class[]{float.class, float.class, float.class, int.class}, r, dx, dy, color);
                        return true;
                    }
		default:
			return false;
		}
	}

	private boolean applyAttrGroup3(final View v, String name, final String value) {
		switch (name) {
                    case "shadowRadius": {
                        int color = (int) Utils.invoke(v, "getShadowColor", null);
                        float dx = (float) Utils.invoke(v, "getShadowDx", null);
                        float dy = (float) Utils.invoke(v, "getShadowDy", null);
                        float r = Float.parseFloat(value);
                        Utils.invoke(v, "setShadowLayer", new Class[]{float.class, float.class, float.class, int.class}, r, dx, dy, color);
                        return true;
                    }
                    case "translationX":
                        Utils.invoke(v, "setTranslationX", new Class[]{float.class}, Float.parseFloat(value));
                        return true;
                    case "translationY":
                        Utils.invoke(v, "setTranslationY", new Class[]{float.class}, Float.parseFloat(value));
                        return true;
                    case "translationZ":
                        Utils.invoke(v, "setTranslationY", new Class[]{float.class}, Float.parseFloat(value));
                        return true;

                    case "typeface": {
                        Typeface tf = (Typeface) Utils.getFiledValueFromClass(Typeface.class, value);
                        Utils.invoke(v, "setTypeface", new Class[]{Typeface.class}, tf);
                        return true;
                    }
                    case "ellipsize":
                        Utils.invoke(v, "setEllipsize", new Class[]{TextUtils.TruncateAt.class}, TextUtils.TruncateAt.valueOf(value));
                        return true;
                    case "inputType":
                        Utils.invoke(v, "setInputType", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "textAlignment":
                        Utils.invoke(v, "setTextAlignment", new Class[]{int.class}, Integer.valueOf(value));
                        return true;
                    case "adjustViewBounds":
                        Utils.invoke(v, "setAdjustViewBounds", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "baseLine":
                        Utils.invoke(v, "setBaseline", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "scaleType":
                        Utils.invoke(v, "setScaleType", new Class[]{ImageView.ScaleType.class}, ImageView.ScaleType.valueOf(value));
                        return true;
                    case "checked":
                        Utils.invoke(v, "setChecked", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "textOff": {
                        Utils.invoke(v, "setTextOff", new Class[]{CharSequence.class}, resource.getString(value));
                        boolean b = (boolean) Utils.invoke(v, "isChecked", null);
                        Utils.invoke(v, "setChecked", new Class[]{boolean.class}, b);
                        return true;
                    }
                    case "textOn": {
                        Utils.invoke(v, "setTextOn", new Class[]{CharSequence.class}, resource.getString(value));
                        boolean b = (boolean) Utils.invoke(v, "isChecked", null);
                        Utils.invoke(v, "setChecked", new Class[]{boolean.class}, b);
                        return true;
                    }
                    case "enabled":
                        if (!Boolean.parseBoolean(value))
                            Utils.invoke(v, "setEnabled", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "switchMinWidth":
                        Utils.invoke(v, "setSwitchMinWidth", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "switchPadding":
                        Utils.invoke(v, "setSwitchPadding", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "thumbTextPadding":
                        Utils.invoke(v, "setThumbTextPadding", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "clipChildren":
                        Utils.invoke(v, "setClipChildren", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "calendarViewShown":
                        Utils.invoke(v, "setCalendarViewShown", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "clipToPadding":
                        Utils.invoke(v, "setClipToPadding", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "measureAllChildren":
                        Utils.invoke(v, "setMeasureAllChildren", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "spinnersShown":
                        Utils.invoke(v, "setSpinnersShown", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "setClipChildren":
                        Utils.invoke(v, "setClipChildren", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "baselineAlignBottom":
                        Utils.invoke(v, "setBaselineAlignBottom", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
		default:
			return false;
		}
	}

	private boolean applyAttrGroup4(final View v, String name, final String value) {
		switch (name) {
                    case "cropToPadding":
                        Utils.invoke(v, "setCropToPadding", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "baselineAligned":
                        Utils.invoke(v, "setBaselineAligned", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "baselineAlignedChildIndex":
                        Utils.invoke(v, "setBaselineAlignedChildIndex", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "weightSum":
                        Utils.invoke(v, "setWeightSum", new Class[]{float.class}, Float.parseFloat(value));
                        return true;
                    case "indeterminate":
                        Utils.invoke(v, "setIndeterminate", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "indeterminateDrawable":
                        Utils.invoke(v, "setIndeterminateDrawable", new Class[]{Drawable.class}, resource.getDrawable(value));
                        return true;
                    case "indeterminateOnly":


                        return true;
                    case "progressDrawable":
                        Utils.invoke(v, "setProgressDrawable", new Class[]{Drawable.class}, resource.getDrawable(value));
                        return true;
                    case "numStars":
                        Utils.invoke(v, "setNumStars", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "rating":
                        Utils.invoke(v, "setRating", new Class[]{float.class}, Float.parseFloat(value));
                        return true;
                    case "isIndicator":
                        Utils.invoke(v, "setIsIndicator", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "stepSize":
                        Utils.invoke(v, "setStepSize", new Class[]{float.class}, Float.parseFloat(value));
                        return true;
                    case "progress":
                        Utils.invoke(v, "setProgress", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "min":
                        Utils.invoke(v, "setMin", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "max":
                        Utils.invoke(v, "setMax", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "fillViewport":
                        Utils.invoke(v, "setFillViewport", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "alignmentMode":
                        Utils.invoke(v, "setAlignmentMode", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "columnCount":
                        Utils.invoke(v, "setColumnCount", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "columnOrderPreserved":
                        Utils.invoke(v, "setColumnOrderPreserved", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "rowCount":
                        Utils.invoke(v, "setRowCount", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "rowOrderPreserved":
                        Utils.invoke(v, "setRowOrderPreserved", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "setUseDefaultMargins":
                        Utils.invoke(v, "setFillViewport", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "measureWithLargestChild":
                        Utils.invoke(v, "setMeasureWithLargestChildEnabled", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "textStyle": {
                        int style = Integer.parseInt(value);
                        Typeface tf = (Typeface) Utils.invoke(v, "getTypeface", null);
                        Utils.invoke(v, "setTypeface", new Class[]{Typeface.class, int.class}, tf, style);
                        return true;
                    }
                    case "textAppearance": {
                        int attrid = resource.getRes(value);
                        Utils.invoke(v, "setTextAppearance", new Class[]{Context.class, int.class}, ctx, attrid);
                        return true;
                    }


		default:
			return false;
		}
	}

	private boolean applyAttrGroup5(final View v, String name, final String value) {
		switch (name) {
                    case "alpha":
                        Utils.invoke(v, "setAlpha", new Class[]{float.class}, Float.parseFloat(value));
                        return true;
                    case "background":
                        Utils.invoke(v, "setBackgroundDrawable", new Class[]{Drawable.class}, resource.getDrawable(value));
                        return true;
                    case "clickable":
                        Utils.invoke(v, "setClickable", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "contentDescription":
                        Utils.invoke(v, "setContentDescription", new Class[]{CharSequence.class}, value);
                        return true;
                    case "drawingCacheQuality":
                        Utils.invoke(v, "setDrawingCacheQuality", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "duplicateParentState":
                        Utils.invoke(v, "setDuplicateParentStateEnabled", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "fadeScrollbars":
                        Utils.invoke(v, "setScrollbarFadingEnabled", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "fadingEdge":
                    case "requiresFadingEdge": {


                        Utils.invoke(v, "setHorizontalFadingEdgeEnabled", new Class[]{boolean.class}, false);
                        Utils.invoke(v, "setVerticalFadingEdgeEnabled", new Class[]{boolean.class}, false);
                        switch (Integer.parseInt(value)) {
                            case 0x00000000:
                                return true;
                            case 0x00001000:
                                Utils.invoke(v, "setHorizontalFadingEdgeEnabled", new Class[]{boolean.class}, true);
                                return true;
                            case 0x00002000:
                                Utils.invoke(v, "setVerticalFadingEdgeEnabled", new Class[]{boolean.class}, true);
                                return true;
                            case 0x00003000:
                                Utils.invoke(v, "setHorizontalFadingEdgeEnabled", new Class[]{boolean.class}, true);
                                Utils.invoke(v, "setVerticalFadingEdgeEnabled", new Class[]{boolean.class}, true);
                                return true;
                        }
                        return true;
                    }

                    case "fadingEdgeLength":
                        Utils.invoke(v, "setFadingEdgeLength", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "filterTouchesWhenObscured":
                        Utils.invoke(v, "setFilterTouchesWhenObscured", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "fitsSystemWindows":
                        Utils.invoke(v, "setFitsSystemWindows", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "focusable":
                        Utils.invoke(v, "setFocusable", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "focusableInTouchMode":
                        Utils.invoke(v, "setFocusableInTouchMode", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "foreground":
                        Utils.invoke(v, "setForeground", new Class[]{Drawable.class}, resource.getDrawable(value));
                        return true;
                    case "foregroundGravity":
                        Utils.invoke(v, "setForegroundGravity", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "hapticFeedbackEnabled":
                        Utils.invoke(v, "setHapticFeedbackEnabled", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "importantForAccessibility":
                        Utils.invoke(v, "setImportantForAccessibility", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "isScrollContainer":
                        Utils.invoke(v, "setScrollContainer", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "keepScreenOn":
                        Utils.invoke(v, "setKeepScreenOn", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "labelFor":
                        Utils.invoke(v, "setLabelFor", new Class[]{int.class}, resource.getId(value));
                        return true;
                    case "layerType":
                        Utils.invoke(v, "setLayerType", new Class[]{int.class, Paint.class}, resource.getId(value), null);
                        return true;
                    case "layoutDirection":
                        Utils.invoke(v, "setLayoutDirection", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "layout_gravity":
                        Utils.setField(v.getLayoutParams(), "gravity", Integer.parseInt(value));
                        return true;
                    case "longClickable":
                        Utils.invoke(v, "setLongClickable", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
		default:
			return false;
		}
	}

	private boolean applyAttrGroup6(final View v, String name, final String value) {
		switch (name) {
                    case "nextFocusDown":
                        Utils.invoke(v, "setNextFocusDownId", new Class[]{int.class}, resource.getId(value));
                        return true;
                    case "nextFocusForward":
                        Utils.invoke(v, "setNextFocusForwardId", new Class[]{int.class}, resource.getId(value));
                        return true;
                    case "nextFocusLeft":
                        Utils.invoke(v, "setNextFocusLeftId", new Class[]{int.class}, resource.getId(value));
                        return true;
                    case "nextFocusRight":
                        Utils.invoke(v, "setNextFocusRightId", new Class[]{int.class}, resource.getId(value));
                        return true;
                    case "nextFocusUp":
                        Utils.invoke(v, "setNextFocusUpId", new Class[]{int.class}, resource.getId(value));
                        return true;
                    case "onClick":

                        return true;
                    case "overScrollMode":
                        Utils.invoke(v, "setOverScrollMode", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "saveEnabled":
                        Utils.invoke(v, "setSaveEnabled", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "scrollX":
                        Utils.invoke(v, "setScrollX", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "scrollY":
                        Utils.invoke(v, "setScrollY", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "scrollbarAlwaysDrawHorizontalTrack":

                        return true;
                    case "scrollbarAlwaysDrawVerticalTrack":

                        return true;
                    case "scrollbarDefaultDelayBeforeFade":
                        Utils.invoke(v, "setScrollBarDefaultDelayBeforeFade", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "scrollbarFadeDuration":
                        Utils.invoke(v, "setScrollBarFadeDuration", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "scrollbarSize":
                        Utils.invoke(v, "setScrollBarSize", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "scrollbarStyle":
                        Utils.invoke(v, "setScrollBarStyle", new Class[]{int.class}, Integer.parseInt(value));
                        return true;
                    case "scrollbarThumbHorizontal":
                        Utils.invoke(v, "setHorizontalScrollbarThumbDrawable", new Class[]{Drawable.class}, resource.getDrawable(value));
                        return true;
                    case "scrollbarThumbVertical":
                        Utils.invoke(v, "setVerticalScrollbarThumbDrawable", new Class[]{Drawable.class}, resource.getDrawable(value));
                        return true;
                    case "scrollbarTrackHorizontal":
                        Utils.invoke(v, "setHorizontalScrollbarTrackDrawable", new Class[]{Drawable.class}, resource.getDrawable(value));
                        return true;
                    case "scrollbarTrackVertical":
                        Utils.invoke(v, "setVerticalScrollbarTrackDrawable", new Class[]{Drawable.class}, resource.getDrawable(value));
                        return true;
                    case "scrollbars":
                        Utils.invoke(v, "setHorizontalScrollBarEnabled", new Class[]{boolean.class}, false);
                        Utils.invoke(v, "setVerticalScrollBarEnabled", new Class[]{boolean.class}, false);
                        switch (Integer.parseInt(value)) {
                            case 0x00000000:
                                return true;
                            case 0x00001000:
                                Utils.invoke(v, "setHorizontalScrollBarEnabled", new Class[]{boolean.class}, true);
                                return true;
                            case 0x00002000:
                                Utils.invoke(v, "setVerticalScrollBarEnabled", new Class[]{boolean.class}, true);
                                return true;
                            case 0x00003000:
                                Utils.invoke(v, "setHorizontalScrollBarEnabled", new Class[]{boolean.class}, true);
                                Utils.invoke(v, "setVerticalScrollBarEnabled", new Class[]{boolean.class}, true);
                                return true;
                        }
                        return true;
                    case "soundEffectsEnabled":
                        Utils.invoke(v, "setSoundEffectsEnabled", new Class[]{boolean.class}, Boolean.parseBoolean(value));
                        return true;
                    case "style":

                        return true;
                    case "tag":

                        return true;
                    case "textDirection":
                        Utils.invoke(v, "setTextDirection", new Class[]{int.class}, Integer.parseInt(value));
                        return true;

		default:
			return false;
		}
	}

	private boolean applyAttrGroup7(final View v, String name, final String value) {
		switch (name) {
                    case "transformPivotX":
                        Utils.invoke(v, "setPivotX", new Class[]{float.class}, Float.parseFloat(value));
                        return true;
                    case "transformPivotY":
                        Utils.invoke(v, "setPivotY", new Class[]{float.class}, Float.parseFloat(value));
                        return true;
                    case "verticalScrollbarPosition":
                        Utils.invoke(v, "setVerticalScrollbarPosition", new Class[]{int.class}, Integer.parseInt(value));


		default:
			return false;
		}
	}


    private String parseRowAttributeValue(@NonNull String name, String value) {


        switch (name) {

            case "layout":
            case "src":
            case "textAppearance":
            case "measureWithLargestChild":
            case "columnCount":
            case "columnOrderPreserved":
            case "rowCount":
            case "rowOrderPreserved":
            case "useDefaultMargins":
            case "fillViewport":
            case "progress":
            case "min":
            case "max":
            case "indeterminate":
            case "indeterminateDrawable":
            case "indeterminateOnly":
            case "progressDrawable":
            case "numStars":
            case "rating":
            case "isIndicator":
            case "stepSize":
            case "baselineAligned":
            case "baselineAlignedChildIndex":
            case "weightSum":
            case "baselineAlignBottom":
            case "cropToPadding":
            case "setClipChildren":
            case "clipChildren":
            case "calendarViewShown":
            case "clipToPadding":
            case "measureAllChildren":
            case "spinnersShown":
            case "enabled":
            case "textOff":
            case "textOn":
            case "adjustViewBounds":
            case "shadowColor":
            case "shadowDx":
            case "shadowDy":
            case "shadowRadius":
            case "singleLine":
            case "textColor":
            case "textColorHighlight":
            case "textColorHint":
            case "textColorLink":
            case "textScaleX":
            case "textIsSelectable":
            case "checked":
            case "maxEms":
            case "ems":
            case "hint":
            case "lines":
            case "maxLines":
            case "minEms":
            case "minLines":
            case "layout_centerInParent":
            case "layout_centerVertical":
            case "layout_centerHorizontal":
            case "layout_alignEnd":
            case "layout_alignStart":
            case "layout_alignLeft":
            case "layout_alignRight":
            case "layout_alignTop":
            case "layout_alignBottom":
            case "layout_align":
            case "layout_below":
            case "layout_above":
            case "layout_toRightOf":
            case "layout_toLeftOf":
            case "layout_toStartOf":
            case "layout_toEndOf":
            case "layout_alignParentRight":
            case "layout_alignParentBottom":
            case "layout_alignParentEnd":
            case "layout_alignParentLeft":
            case "layout_alignParentStart":
            case "layout_alignParentTop":
            case "text":
            case "alpha":
            case "background":
            case "clickable":
            case "contentDescription":
            case "duplicateParentState":
            case "fadeScrollbars":
            case "filterTouchesWhenObscured":
            case "fitsSystemWindows":
            case "focusable":
            case "focusableInTouchMode":
            case "foreground":
            case "hapticFeedbackEnabled":
            case "id":
            case "isScrollContainer":
            case "keepScreenOn":
            case "longClickable":
            case "layout_weight":
            case "nextFocusDown":
            case "nextFocusForward":
            case "nextFocusLeft":
            case "nextFocusRight":
            case "nextFocusUp":
            case "onClick":
            case "rotation":
            case "rotationX":
            case "rotationY":
            case "saveEnabled":
            case "scaleX":
            case "scaleY":
            case "scrollX":
            case "scrollY":
            case "scrollbarAlwaysDrawHorizontalTrack":
            case "scrollbarAlwaysDrawVerticalTrack":
            case "scrollbarDefaultDelayBeforeFade":
            case "scrollbarFadeDuration":
            case "labelFor":
            case "scrollbarThumbHorizontal":
            case "scrollbarThumbVertical":
            case "scrollbarTrackHorizontal":
            case "scrollbarTrackVertical":
            case "soundEffectsEnabled":
            case "style":
            case "tag":
            case "targetApi":
            case "theme":
                return value;


            case "alignmentMode":
            case "scaleType":
            case "ellipsize":
            case "typeface":
            case "orientation":
            case "drawingCacheQuality":
            case "layerType":
            case "layoutDirection":
            case "overScrollMode":
            case "scrollbarStyle":
            case "textAlignment":
            case "textDirection":
            case "verticalScrollbarPosition":
            case "visibility":
            case "importantForAccessibility":
                return parseEnum(name, value);
            case "layout_gravity":
            case "fadingEdge":
            case "foregroundGravity":
            case "requiresFadingEdge":
            case "scrollbars":
            case "gravity":
            case "inputType":
            case "textStyle":
                return parseFlag(name, value);
            case "fadingEdgeLength":
            case "layout_margin":
            case "minHeight":
            case "minWidth":
            case "padding":
            case "scrollbarSize":
                return toIntString(parseUnitString2Px(value));


            case "transformPivotX":
            case "transformPivotY":
            case "translationX":
            case "translationY":
            case "switchMinWidth":
            case "switchPadding":
            case "thumbTextPadding":
            case "baseLine":
            case "translationZ":
            case "paddingLeft":
            case "paddingStart":
            case "paddingRight":
            case "paddingEnd":
            case "paddingTop":
            case "paddingBottom":
            case "layout_marginBottom":
            case "layout_marginLeft":
            case "layout_marginStart":
            case "layout_marginEnd":
            case "layout_marginTop":
            case "layout_marginRight":
            case "elevation":
            case "width":
            case "height":
            case "maxWidth":
            case "maxHeight":
            case "textSize":
                return parseUnitString2Px(value);
            case "layout_height":
            case "layout_width": {
                String va = parseEnum(name, value, null);
                if (va == null) {
                    return toIntString(parseUnitString2Px(value));
                }
                return va;

            }

        }
        debug.logW(mParser.getLineNumber() + "行 " + mParser.getColumnNumber() + "列：没有解析的属性 " + name + " ，请检查属性是否存在（或解析器没有正确处理）。");
        return value;
    }

    private String parseEnum(String name, String value) {
        return parseEnum(name, value, value);
    }

    private String parseEnum(String name, String value, String def) {
        Map<String, String> map = enumMap.get(name);
        assert map != null;
        if (map.containsKey(value))
            return map.get(value);
        return def;
    }

    private String parseFlag(String name, String value) {

        Map<String, Integer> map = flagMap.get(name);
        assert map != null;
        if (!value.contains("|")) {
            return String.valueOf(map.get(value));
        }

        int flag = -1;
        String[] flags = value.split("\\|");
        for (String f : flags) {
            if (!f.trim().isEmpty()) {
                int v = map.get(f);
                if (flag == -1) {
                    flag = v;
                } else {
                    flag |= v;
                }
            } else {
                debug.logE(value + "格式错误");
            }
        }
        return String.valueOf(flag);
    }

    private String parseUnitString2Px(String unitString) {

        String[] suffixs = {"sp", "dp", "dip", "pt", "px", "mm", "in"};
        unitString = unitString.trim();
        int lastIndex = -1;
        for (String suffix : suffixs) {
            if (unitString.endsWith(suffix)) {
                lastIndex = unitString.length() - suffix.length();
                try {
                    float v = Float.parseFloat(unitString.substring(0, lastIndex));
                    switch (suffix) {
                        case "sp":
                            return String.valueOf(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, ctx.getResources().getDisplayMetrics()));
                        case "dp":
                        case "dip":
                            return String.valueOf(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, ctx.getResources().getDisplayMetrics()));
                        case "pt":
                            return String.valueOf(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_PT, v, ctx.getResources().getDisplayMetrics()));
                        case "px":
                            return String.valueOf(v);
                        case "mm":
                            return String.valueOf(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_MM, v, ctx.getResources().getDisplayMetrics()));
                        case "in":
                            return String.valueOf(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_IN, v, ctx.getResources().getDisplayMetrics()));
                    }

                } catch (Exception e) {

                }
                break;
            }
        }
        debug.logE(mParser.getLineNumber() + "行 " + mParser.getColumnNumber() + "列：" + unitString + " 不是单位数字！");

        return null;
    }

    private int getAttributeCount() {
        return mParser.getAttributeCount();
    }

    public String getAttributeNamespace(int index) {
        return mParser.getAttributeNamespace(index);
    }

    private String getAttributeName(int index) {
        return mParser.getAttributeName(index);
    }

    private String getAttributeValue(int index) {

        return parseRowAttributeValue(getAttributeName(index), mParser.getAttributeValue(index));
    }

    private String getAttributeValue(String namespace, String name) {

        return parseRowAttributeValue(name, mParser.getAttributeValue(namespace, name));
    }

    public String getPositionDescription() {
        return mParser.getPositionDescription();
    }

    private boolean hasAttribute(String name) {
        return mParser.getAttributeValue(AndroidXmlParser.ANDROID_NS, name) != null;
    }

    private String toIntString(String str) {
        if (str.contains(".")) return str.substring(0, str.lastIndexOf("."));
        return str;
    }
}


