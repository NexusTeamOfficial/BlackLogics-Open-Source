package com.nexusteam.internal.beans;

import android.os.Parcel;
import android.os.Parcelable;
import com.google.gson.annotations.Expose;
import com.nexusteam.internal.jo;

/**
 * Independent XML attribute fields of a view (same idea as LayoutBean / TextBean): one public field
 * per attribute, written into the layout XML by hj. null = not set (and not stored in the JSON).
 * Access by attribute name with get("app:cornerRadius") / set("app:cornerRadius", "12dp").
 */
public class WidgetAttrBean extends jo implements Parcelable {

    public static final Parcelable.Creator<WidgetAttrBean> CREATOR = new Parcelable.Creator<WidgetAttrBean>() {
        public WidgetAttrBean createFromParcel(Parcel parcel) {
            return new WidgetAttrBean(parcel);
        }

        public WidgetAttrBean[] newArray(int i) {
            return new WidgetAttrBean[i];
        }
    };

    /** every attribute name handled by this bean (order = field order) */
    public static final String[] NAMES = {
        "app:cornerRadius",
        "app:backgroundTint",
        "app:strokeColor",
        "app:strokeWidth",
        "app:chipBackgroundColor",
        "app:chipStrokeColor",
        "app:chipCornerRadius",
        "app:thumbTint",
        "app:trackTint",
        "app:indicatorColor",
        "app:trackColor",
        "app:itemIconTint",
        "app:itemTextColor",
        "app:tabIndicatorColor",
        "android:elevation",
        "app:iconTint",
        "app:rippleColor",
        "app:chipIconVisible",
        "app:closeIconVisible",
        "android:checkable",
        "app:buttonTint",
        "app:trackThickness",
        "app:indicatorSize",
        "app:itemIconSize",
        "app:labelVisibilityMode",
        "app:tabSelectedTextColor",
        "app:tabMode",
        "app:tabGravity",
        "app:tabIndicatorHeight",
        "app:haloColor",
        "app:boxStrokeColor",
        "app:hintTextColor",
        "app:boxBackgroundMode",
        "app:boxStrokeWidth",
        "app:helperText",
        "app:counterEnabled",
        "app:title",
        "app:subtitle",
        "app:titleTextColor",
        "app:subtitleTextColor",
        "app:navigationIconTint",
        "android:calendarViewShown",
        "android:spinnersShown",
        "android:timePickerMode",
        "android:format12Hour",
        "android:format24Hour",
        "android:timeZone",
        "app:lottie_fileName",
        "app:lottie_autoPlay",
        "app:lottie_loop",
        "app:lottie_speed",
        "app:layoutManager",
        "android:nestedScrollingEnabled",
        "app:userInputEnabled",
        "app:cardBackgroundColor",
        "app:cardUseCompatPadding",
        "app:cardPreventCornerOverlap",
        "app:contentPadding",
        "app:checkedIconTint",
        "app:icon",
        "app:iconGravity",
        "app:iconPadding",
        "app:iconSize",
        "app:insetTop",
        "app:insetBottom",
        "app:chipStrokeWidth",
        "app:chipMinHeight",
        "app:chipIcon",
        "app:chipIconTint",
        "app:closeIcon",
        "app:closeIconTint",
        "app:checkedIconVisible",
        "app:showText",
        "app:switchPadding",
        "android:textOn",
        "android:textOff",
        "app:thumbIcon",
        "app:thumbIconTint",
        "app:trackDecorationTint",
        "app:trackColorActive",
        "app:trackColorInactive",
        "app:thumbColor",
        "app:tickColorActive",
        "app:tickColorInactive",
        "app:trackHeight",
        "app:thumbRadius",
        "app:haloRadius",
        "app:thumbElevation",
        "android:stepSize",
        "app:labelBehavior",
        "app:tickVisible",
        "app:trackCornerRadius",
        "app:showAnimationBehavior",
        "app:hideAnimationBehavior",
        "app:indicatorInset",
        "app:indicatorDirectionCircular",
        "app:indeterminateAnimationType",
        "app:indicatorDirectionLinear",
        "app:itemRippleColor",
        "app:menu",
        "app:itemBackground",
        "app:tabTextColor",
        "app:tabIconTint",
        "app:tabRippleColor",
        "app:tabIndicatorGravity",
        "app:tabIndicatorFullWidth",
        "app:tabInlineLabel",
        "app:tabUnboundedRipple",
        "app:tabBackground",
        "app:boxBackgroundColor",
        "app:boxCornerRadiusTopStart",
        "app:boxCornerRadiusTopEnd",
        "app:boxCornerRadiusBottomStart",
        "app:boxCornerRadiusBottomEnd",
        "app:hintEnabled",
        "app:helperTextTextColor",
        "app:errorEnabled",
        "app:counterMaxLength",
        "app:endIconMode",
        "app:endIconTint",
        "app:startIconDrawable",
        "app:startIconTint",
        "app:prefixText",
        "app:suffixText",
        "app:placeholderText",
        "app:expandedHintEnabled",
        "app:navigationIcon",
        "app:titleCentered",
        "app:subtitleCentered",
        "app:titleMarginStart",
        "app:useMaterialThemeColors",
        "app:checkedState",
        "app:errorShown",
        "android:orientation",
        "app:spanCount",
        "app:reverseLayout",
        "android:clipToPadding",
        "android:overScrollMode",
        "android:scrollbars",
        "tools:listitem",
        "app:lottie_rawRes",
        "app:lottie_url",
        "app:lottie_repeatCount",
        "app:lottie_repeatMode",
        "app:lottie_progress",
        "app:lottie_scale",
        "app:lottie_colorFilter",
        "app:lottie_renderMode",
        "android:fillViewport",
        "android:fadeScrollbars",
        "android:clipChildren",
        "android:checkedButton",
        "app:singleSelection",
        "app:selectionRequired",
        "app:singleLine",
        "app:chipSpacing",
        "app:chipSpacingHorizontal",
        "app:chipSpacingVertical",
        "app:tint",
        "android:tint",
        "app:civ_border_width",
        "app:civ_border_color",
        "app:civ_border_overlay",
        "app:civ_circle_background_color",
        "app:shapeAppearanceOverlay",
        "app:headerLayout",
        "app:itemShapeFillColor",
        "app:itemHorizontalPadding",
        "app:itemIconPadding",
        "app:queryHint",
        "app:iconifiedByDefault",
        "app:searchIcon",
        "app:defaultQueryHint",
        "app:queryBackground",
        "app:expandedTitleTextColor",
        "app:collapsedTitleTextColor",
        "app:contentScrim",
        "app:statusBarScrim",
        "app:expandedTitleGravity",
        "app:titleEnabled",
        "app:scrimAnimationDuration",
        "android:columnCount",
        "android:rowCount",
        "android:useDefaultMargins",
        "android:alignmentMode",
        "android:stretchColumns",
        "android:shrinkColumns",
        "android:collapseColumns",
        "app:fabAlignmentMode",
        "app:fabAnimationMode",
        "app:hideOnScroll",
        "app:fabCradleMargin",
        "app:fabCradleRoundedCornerRadius",
        "app:fabCradleVerticalOffset",
        "android:datePickerMode",
        "android:dial",
        "android:hand_hour",
        "android:hand_minute",
        "android:disabledAlpha",
        "android:isIndicator",
        "android:minWidth",
        "android:minHeight",
        "android:contentDescription",
        "android:focusable",
        "android:visibility"
    ,
        "android:numColumns",
        "android:columnWidth",
        "android:horizontalSpacing",
        "android:verticalSpacing",
        "android:stretchMode",
        "android:completionThreshold",
        "android:dropDownWidth",
        "app:buttonSize",
        "app:colorScheme",
        "app:checkedIcon",
        "app:chipIconSize"};

    /**
     * Catch-all: jo attribute name {@link #NAMES} me nahi hai (naya / doosre fork ka) wo
     * yahan store hota hai. BeanExtras adapter ise view file me wapas likhta hai aur
     * hj ise layout XML me emit karta hai. Isse koi attribute lost nahi hota.
     */
    public java.util.HashMap<String, String> extras;

    @Expose
    public String cornerRadius;
    @Expose
    public String backgroundTint;
    @Expose
    public String strokeColor;
    @Expose
    public String strokeWidth;
    @Expose
    public String chipBackgroundColor;
    @Expose
    public String chipStrokeColor;
    @Expose
    public String chipCornerRadius;
    @Expose
    public String thumbTint;
    @Expose
    public String trackTint;
    @Expose
    public String indicatorColor;
    @Expose
    public String trackColor;
    @Expose
    public String itemIconTint;
    @Expose
    public String itemTextColor;
    @Expose
    public String tabIndicatorColor;
    @Expose
    public String elevation;
    @Expose
    public String iconTint;
    @Expose
    public String rippleColor;
    @Expose
    public String chipIconVisible;
    @Expose
    public String closeIconVisible;
    @Expose
    public String checkable;
    @Expose
    public String buttonTint;
    @Expose
    public String trackThickness;
    @Expose
    public String indicatorSize;
    @Expose
    public String itemIconSize;
    @Expose
    public String labelVisibilityMode;
    @Expose
    public String tabSelectedTextColor;
    @Expose
    public String tabMode;
    @Expose
    public String tabGravity;
    @Expose
    public String tabIndicatorHeight;
    @Expose
    public String haloColor;
    @Expose
    public String boxStrokeColor;
    @Expose
    public String hintTextColor;
    @Expose
    public String boxBackgroundMode;
    @Expose
    public String boxStrokeWidth;
    @Expose
    public String helperText;
    @Expose
    public String counterEnabled;
    @Expose
    public String title;
    @Expose
    public String subtitle;
    @Expose
    public String titleTextColor;
    @Expose
    public String subtitleTextColor;
    @Expose
    public String navigationIconTint;
    @Expose
    public String calendarViewShown;
    @Expose
    public String spinnersShown;
    @Expose
    public String timePickerMode;
    @Expose
    public String format12Hour;
    @Expose
    public String format24Hour;
    @Expose
    public String timeZone;
    @Expose
    public String lottie_fileName;
    @Expose
    public String lottie_autoPlay;
    @Expose
    public String lottie_loop;
    @Expose
    public String lottie_speed;
    @Expose
    public String layoutManager;
    @Expose
    public String nestedScrollingEnabled;
    @Expose
    public String userInputEnabled;
    @Expose
    public String cardBackgroundColor;
    @Expose
    public String cardUseCompatPadding;
    @Expose
    public String cardPreventCornerOverlap;
    @Expose
    public String contentPadding;
    @Expose
    public String checkedIconTint;
    @Expose
    public String icon;
    @Expose
    public String iconGravity;
    @Expose
    public String iconPadding;
    @Expose
    public String iconSize;
    @Expose
    public String insetTop;
    @Expose
    public String insetBottom;
    @Expose
    public String chipStrokeWidth;
    @Expose
    public String chipMinHeight;
    @Expose
    public String chipIcon;
    @Expose
    public String chipIconTint;
    @Expose
    public String closeIcon;
    @Expose
    public String closeIconTint;
    @Expose
    public String checkedIconVisible;
    @Expose
    public String showText;
    @Expose
    public String switchPadding;
    @Expose
    public String textOn;
    @Expose
    public String textOff;
    @Expose
    public String thumbIcon;
    @Expose
    public String thumbIconTint;
    @Expose
    public String trackDecorationTint;
    @Expose
    public String trackColorActive;
    @Expose
    public String trackColorInactive;
    @Expose
    public String thumbColor;
    @Expose
    public String tickColorActive;
    @Expose
    public String tickColorInactive;
    @Expose
    public String trackHeight;
    @Expose
    public String thumbRadius;
    @Expose
    public String haloRadius;
    @Expose
    public String thumbElevation;
    @Expose
    public String stepSize;
    @Expose
    public String labelBehavior;
    @Expose
    public String tickVisible;
    @Expose
    public String trackCornerRadius;
    @Expose
    public String showAnimationBehavior;
    @Expose
    public String hideAnimationBehavior;
    @Expose
    public String indicatorInset;
    @Expose
    public String indicatorDirectionCircular;
    @Expose
    public String indeterminateAnimationType;
    @Expose
    public String indicatorDirectionLinear;
    @Expose
    public String itemRippleColor;
    @Expose
    public String menu;
    @Expose
    public String itemBackground;
    @Expose
    public String tabTextColor;
    @Expose
    public String tabIconTint;
    @Expose
    public String tabRippleColor;
    @Expose
    public String tabIndicatorGravity;
    @Expose
    public String tabIndicatorFullWidth;
    @Expose
    public String tabInlineLabel;
    @Expose
    public String tabUnboundedRipple;
    @Expose
    public String tabBackground;
    @Expose
    public String boxBackgroundColor;
    @Expose
    public String boxCornerRadiusTopStart;
    @Expose
    public String boxCornerRadiusTopEnd;
    @Expose
    public String boxCornerRadiusBottomStart;
    @Expose
    public String boxCornerRadiusBottomEnd;
    @Expose
    public String hintEnabled;
    @Expose
    public String helperTextTextColor;
    @Expose
    public String errorEnabled;
    @Expose
    public String counterMaxLength;
    @Expose
    public String endIconMode;
    @Expose
    public String endIconTint;
    @Expose
    public String startIconDrawable;
    @Expose
    public String startIconTint;
    @Expose
    public String prefixText;
    @Expose
    public String suffixText;
    @Expose
    public String placeholderText;
    @Expose
    public String expandedHintEnabled;
    @Expose
    public String navigationIcon;
    @Expose
    public String titleCentered;
    @Expose
    public String subtitleCentered;
    @Expose
    public String titleMarginStart;
    @Expose
    public String useMaterialThemeColors;
    @Expose
    public String checkedState;
    @Expose
    public String errorShown;
    @Expose
    public String orientation;
    @Expose
    public String spanCount;
    @Expose
    public String reverseLayout;
    @Expose
    public String clipToPadding;
    @Expose
    public String overScrollMode;
    @Expose
    public String scrollbars;
    @Expose
    public String listitem;
    @Expose
    public String lottie_rawRes;
    @Expose
    public String lottie_url;
    @Expose
    public String lottie_repeatCount;
    @Expose
    public String lottie_repeatMode;
    @Expose
    public String lottie_progress;
    @Expose
    public String lottie_scale;
    @Expose
    public String lottie_colorFilter;
    @Expose
    public String lottie_renderMode;
    @Expose
    public String fillViewport;
    @Expose
    public String fadeScrollbars;
    @Expose
    public String clipChildren;
    @Expose
    public String checkedButton;
    @Expose
    public String singleSelection;
    @Expose
    public String selectionRequired;
    @Expose
    public String singleLine;
    @Expose
    public String chipSpacing;
    @Expose
    public String chipSpacingHorizontal;
    @Expose
    public String chipSpacingVertical;
    @Expose
    public String appTint;
    @Expose
    public String androidTint;
    @Expose
    public String civ_border_width;
    @Expose
    public String civ_border_color;
    @Expose
    public String civ_border_overlay;
    @Expose
    public String civ_circle_background_color;
    @Expose
    public String shapeAppearanceOverlay;
    @Expose
    public String headerLayout;
    @Expose
    public String itemShapeFillColor;
    @Expose
    public String itemHorizontalPadding;
    @Expose
    public String itemIconPadding;
    @Expose
    public String queryHint;
    @Expose
    public String iconifiedByDefault;
    @Expose
    public String searchIcon;
    @Expose
    public String defaultQueryHint;
    @Expose
    public String queryBackground;
    @Expose
    public String expandedTitleTextColor;
    @Expose
    public String collapsedTitleTextColor;
    @Expose
    public String contentScrim;
    @Expose
    public String statusBarScrim;
    @Expose
    public String expandedTitleGravity;
    @Expose
    public String titleEnabled;
    @Expose
    public String scrimAnimationDuration;
    @Expose
    public String columnCount;
    @Expose
    public String rowCount;
    @Expose
    public String useDefaultMargins;
    @Expose
    public String alignmentMode;
    @Expose
    public String stretchColumns;
    @Expose
    public String shrinkColumns;
    @Expose
    public String collapseColumns;
    @Expose
    public String fabAlignmentMode;
    @Expose
    public String fabAnimationMode;
    @Expose
    public String hideOnScroll;
    @Expose
    public String fabCradleMargin;
    @Expose
    public String fabCradleRoundedCornerRadius;
    @Expose
    public String fabCradleVerticalOffset;
    @Expose
    public String datePickerMode;
    @Expose
    public String dial;
    @Expose
    public String hand_hour;
    @Expose
    public String hand_minute;
    @Expose
    public String disabledAlpha;
    @Expose
    public String isIndicator;
    @Expose
    public String minWidth;
    @Expose
    public String minHeight;
    @Expose
    public String contentDescription;
    @Expose
    public String focusable;
    @Expose
    public String visibility;

    public WidgetAttrBean() {
    }

    public WidgetAttrBean(Parcel parcel) {
        this.cornerRadius = parcel.readString();
        this.backgroundTint = parcel.readString();
        this.strokeColor = parcel.readString();
        this.strokeWidth = parcel.readString();
        this.chipBackgroundColor = parcel.readString();
        this.chipStrokeColor = parcel.readString();
        this.chipCornerRadius = parcel.readString();
        this.thumbTint = parcel.readString();
        this.trackTint = parcel.readString();
        this.indicatorColor = parcel.readString();
        this.trackColor = parcel.readString();
        this.itemIconTint = parcel.readString();
        this.itemTextColor = parcel.readString();
        this.tabIndicatorColor = parcel.readString();
        this.elevation = parcel.readString();
        this.iconTint = parcel.readString();
        this.rippleColor = parcel.readString();
        this.chipIconVisible = parcel.readString();
        this.closeIconVisible = parcel.readString();
        this.checkable = parcel.readString();
        this.buttonTint = parcel.readString();
        this.trackThickness = parcel.readString();
        this.indicatorSize = parcel.readString();
        this.itemIconSize = parcel.readString();
        this.labelVisibilityMode = parcel.readString();
        this.tabSelectedTextColor = parcel.readString();
        this.tabMode = parcel.readString();
        this.tabGravity = parcel.readString();
        this.tabIndicatorHeight = parcel.readString();
        this.haloColor = parcel.readString();
        this.boxStrokeColor = parcel.readString();
        this.hintTextColor = parcel.readString();
        this.boxBackgroundMode = parcel.readString();
        this.boxStrokeWidth = parcel.readString();
        this.helperText = parcel.readString();
        this.counterEnabled = parcel.readString();
        this.title = parcel.readString();
        this.subtitle = parcel.readString();
        this.titleTextColor = parcel.readString();
        this.subtitleTextColor = parcel.readString();
        this.navigationIconTint = parcel.readString();
        this.calendarViewShown = parcel.readString();
        this.spinnersShown = parcel.readString();
        this.timePickerMode = parcel.readString();
        this.format12Hour = parcel.readString();
        this.format24Hour = parcel.readString();
        this.timeZone = parcel.readString();
        this.lottie_fileName = parcel.readString();
        this.lottie_autoPlay = parcel.readString();
        this.lottie_loop = parcel.readString();
        this.lottie_speed = parcel.readString();
        this.layoutManager = parcel.readString();
        this.nestedScrollingEnabled = parcel.readString();
        this.userInputEnabled = parcel.readString();
        this.cardBackgroundColor = parcel.readString();
        this.cardUseCompatPadding = parcel.readString();
        this.cardPreventCornerOverlap = parcel.readString();
        this.contentPadding = parcel.readString();
        this.checkedIconTint = parcel.readString();
        this.icon = parcel.readString();
        this.iconGravity = parcel.readString();
        this.iconPadding = parcel.readString();
        this.iconSize = parcel.readString();
        this.insetTop = parcel.readString();
        this.insetBottom = parcel.readString();
        this.chipStrokeWidth = parcel.readString();
        this.chipMinHeight = parcel.readString();
        this.chipIcon = parcel.readString();
        this.chipIconTint = parcel.readString();
        this.closeIcon = parcel.readString();
        this.closeIconTint = parcel.readString();
        this.checkedIconVisible = parcel.readString();
        this.showText = parcel.readString();
        this.switchPadding = parcel.readString();
        this.textOn = parcel.readString();
        this.textOff = parcel.readString();
        this.thumbIcon = parcel.readString();
        this.thumbIconTint = parcel.readString();
        this.trackDecorationTint = parcel.readString();
        this.trackColorActive = parcel.readString();
        this.trackColorInactive = parcel.readString();
        this.thumbColor = parcel.readString();
        this.tickColorActive = parcel.readString();
        this.tickColorInactive = parcel.readString();
        this.trackHeight = parcel.readString();
        this.thumbRadius = parcel.readString();
        this.haloRadius = parcel.readString();
        this.thumbElevation = parcel.readString();
        this.stepSize = parcel.readString();
        this.labelBehavior = parcel.readString();
        this.tickVisible = parcel.readString();
        this.trackCornerRadius = parcel.readString();
        this.showAnimationBehavior = parcel.readString();
        this.hideAnimationBehavior = parcel.readString();
        this.indicatorInset = parcel.readString();
        this.indicatorDirectionCircular = parcel.readString();
        this.indeterminateAnimationType = parcel.readString();
        this.indicatorDirectionLinear = parcel.readString();
        this.itemRippleColor = parcel.readString();
        this.menu = parcel.readString();
        this.itemBackground = parcel.readString();
        this.tabTextColor = parcel.readString();
        this.tabIconTint = parcel.readString();
        this.tabRippleColor = parcel.readString();
        this.tabIndicatorGravity = parcel.readString();
        this.tabIndicatorFullWidth = parcel.readString();
        this.tabInlineLabel = parcel.readString();
        this.tabUnboundedRipple = parcel.readString();
        this.tabBackground = parcel.readString();
        this.boxBackgroundColor = parcel.readString();
        this.boxCornerRadiusTopStart = parcel.readString();
        this.boxCornerRadiusTopEnd = parcel.readString();
        this.boxCornerRadiusBottomStart = parcel.readString();
        this.boxCornerRadiusBottomEnd = parcel.readString();
        this.hintEnabled = parcel.readString();
        this.helperTextTextColor = parcel.readString();
        this.errorEnabled = parcel.readString();
        this.counterMaxLength = parcel.readString();
        this.endIconMode = parcel.readString();
        this.endIconTint = parcel.readString();
        this.startIconDrawable = parcel.readString();
        this.startIconTint = parcel.readString();
        this.prefixText = parcel.readString();
        this.suffixText = parcel.readString();
        this.placeholderText = parcel.readString();
        this.expandedHintEnabled = parcel.readString();
        this.navigationIcon = parcel.readString();
        this.titleCentered = parcel.readString();
        this.subtitleCentered = parcel.readString();
        this.titleMarginStart = parcel.readString();
        this.useMaterialThemeColors = parcel.readString();
        this.checkedState = parcel.readString();
        this.errorShown = parcel.readString();
        this.orientation = parcel.readString();
        this.spanCount = parcel.readString();
        this.reverseLayout = parcel.readString();
        this.clipToPadding = parcel.readString();
        this.overScrollMode = parcel.readString();
        this.scrollbars = parcel.readString();
        this.listitem = parcel.readString();
        this.lottie_rawRes = parcel.readString();
        this.lottie_url = parcel.readString();
        this.lottie_repeatCount = parcel.readString();
        this.lottie_repeatMode = parcel.readString();
        this.lottie_progress = parcel.readString();
        this.lottie_scale = parcel.readString();
        this.lottie_colorFilter = parcel.readString();
        this.lottie_renderMode = parcel.readString();
        this.fillViewport = parcel.readString();
        this.fadeScrollbars = parcel.readString();
        this.clipChildren = parcel.readString();
        this.checkedButton = parcel.readString();
        this.singleSelection = parcel.readString();
        this.selectionRequired = parcel.readString();
        this.singleLine = parcel.readString();
        this.chipSpacing = parcel.readString();
        this.chipSpacingHorizontal = parcel.readString();
        this.chipSpacingVertical = parcel.readString();
        this.appTint = parcel.readString();
        this.androidTint = parcel.readString();
        this.civ_border_width = parcel.readString();
        this.civ_border_color = parcel.readString();
        this.civ_border_overlay = parcel.readString();
        this.civ_circle_background_color = parcel.readString();
        this.shapeAppearanceOverlay = parcel.readString();
        this.headerLayout = parcel.readString();
        this.itemShapeFillColor = parcel.readString();
        this.itemHorizontalPadding = parcel.readString();
        this.itemIconPadding = parcel.readString();
        this.queryHint = parcel.readString();
        this.iconifiedByDefault = parcel.readString();
        this.searchIcon = parcel.readString();
        this.defaultQueryHint = parcel.readString();
        this.queryBackground = parcel.readString();
        this.expandedTitleTextColor = parcel.readString();
        this.collapsedTitleTextColor = parcel.readString();
        this.contentScrim = parcel.readString();
        this.statusBarScrim = parcel.readString();
        this.expandedTitleGravity = parcel.readString();
        this.titleEnabled = parcel.readString();
        this.scrimAnimationDuration = parcel.readString();
        this.columnCount = parcel.readString();
        this.rowCount = parcel.readString();
        this.useDefaultMargins = parcel.readString();
        this.alignmentMode = parcel.readString();
        this.stretchColumns = parcel.readString();
        this.shrinkColumns = parcel.readString();
        this.collapseColumns = parcel.readString();
        this.fabAlignmentMode = parcel.readString();
        this.fabAnimationMode = parcel.readString();
        this.hideOnScroll = parcel.readString();
        this.fabCradleMargin = parcel.readString();
        this.fabCradleRoundedCornerRadius = parcel.readString();
        this.fabCradleVerticalOffset = parcel.readString();
        this.datePickerMode = parcel.readString();
        this.dial = parcel.readString();
        this.hand_hour = parcel.readString();
        this.hand_minute = parcel.readString();
        this.disabledAlpha = parcel.readString();
        this.isIndicator = parcel.readString();
        this.minWidth = parcel.readString();
        this.minHeight = parcel.readString();
        this.contentDescription = parcel.readString();
        this.focusable = parcel.readString();
        this.visibility = parcel.readString();
    }

    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(this.cornerRadius);
        parcel.writeString(this.backgroundTint);
        parcel.writeString(this.strokeColor);
        parcel.writeString(this.strokeWidth);
        parcel.writeString(this.chipBackgroundColor);
        parcel.writeString(this.chipStrokeColor);
        parcel.writeString(this.chipCornerRadius);
        parcel.writeString(this.thumbTint);
        parcel.writeString(this.trackTint);
        parcel.writeString(this.indicatorColor);
        parcel.writeString(this.trackColor);
        parcel.writeString(this.itemIconTint);
        parcel.writeString(this.itemTextColor);
        parcel.writeString(this.tabIndicatorColor);
        parcel.writeString(this.elevation);
        parcel.writeString(this.iconTint);
        parcel.writeString(this.rippleColor);
        parcel.writeString(this.chipIconVisible);
        parcel.writeString(this.closeIconVisible);
        parcel.writeString(this.checkable);
        parcel.writeString(this.buttonTint);
        parcel.writeString(this.trackThickness);
        parcel.writeString(this.indicatorSize);
        parcel.writeString(this.itemIconSize);
        parcel.writeString(this.labelVisibilityMode);
        parcel.writeString(this.tabSelectedTextColor);
        parcel.writeString(this.tabMode);
        parcel.writeString(this.tabGravity);
        parcel.writeString(this.tabIndicatorHeight);
        parcel.writeString(this.haloColor);
        parcel.writeString(this.boxStrokeColor);
        parcel.writeString(this.hintTextColor);
        parcel.writeString(this.boxBackgroundMode);
        parcel.writeString(this.boxStrokeWidth);
        parcel.writeString(this.helperText);
        parcel.writeString(this.counterEnabled);
        parcel.writeString(this.title);
        parcel.writeString(this.subtitle);
        parcel.writeString(this.titleTextColor);
        parcel.writeString(this.subtitleTextColor);
        parcel.writeString(this.navigationIconTint);
        parcel.writeString(this.calendarViewShown);
        parcel.writeString(this.spinnersShown);
        parcel.writeString(this.timePickerMode);
        parcel.writeString(this.format12Hour);
        parcel.writeString(this.format24Hour);
        parcel.writeString(this.timeZone);
        parcel.writeString(this.lottie_fileName);
        parcel.writeString(this.lottie_autoPlay);
        parcel.writeString(this.lottie_loop);
        parcel.writeString(this.lottie_speed);
        parcel.writeString(this.layoutManager);
        parcel.writeString(this.nestedScrollingEnabled);
        parcel.writeString(this.userInputEnabled);
        parcel.writeString(this.cardBackgroundColor);
        parcel.writeString(this.cardUseCompatPadding);
        parcel.writeString(this.cardPreventCornerOverlap);
        parcel.writeString(this.contentPadding);
        parcel.writeString(this.checkedIconTint);
        parcel.writeString(this.icon);
        parcel.writeString(this.iconGravity);
        parcel.writeString(this.iconPadding);
        parcel.writeString(this.iconSize);
        parcel.writeString(this.insetTop);
        parcel.writeString(this.insetBottom);
        parcel.writeString(this.chipStrokeWidth);
        parcel.writeString(this.chipMinHeight);
        parcel.writeString(this.chipIcon);
        parcel.writeString(this.chipIconTint);
        parcel.writeString(this.closeIcon);
        parcel.writeString(this.closeIconTint);
        parcel.writeString(this.checkedIconVisible);
        parcel.writeString(this.showText);
        parcel.writeString(this.switchPadding);
        parcel.writeString(this.textOn);
        parcel.writeString(this.textOff);
        parcel.writeString(this.thumbIcon);
        parcel.writeString(this.thumbIconTint);
        parcel.writeString(this.trackDecorationTint);
        parcel.writeString(this.trackColorActive);
        parcel.writeString(this.trackColorInactive);
        parcel.writeString(this.thumbColor);
        parcel.writeString(this.tickColorActive);
        parcel.writeString(this.tickColorInactive);
        parcel.writeString(this.trackHeight);
        parcel.writeString(this.thumbRadius);
        parcel.writeString(this.haloRadius);
        parcel.writeString(this.thumbElevation);
        parcel.writeString(this.stepSize);
        parcel.writeString(this.labelBehavior);
        parcel.writeString(this.tickVisible);
        parcel.writeString(this.trackCornerRadius);
        parcel.writeString(this.showAnimationBehavior);
        parcel.writeString(this.hideAnimationBehavior);
        parcel.writeString(this.indicatorInset);
        parcel.writeString(this.indicatorDirectionCircular);
        parcel.writeString(this.indeterminateAnimationType);
        parcel.writeString(this.indicatorDirectionLinear);
        parcel.writeString(this.itemRippleColor);
        parcel.writeString(this.menu);
        parcel.writeString(this.itemBackground);
        parcel.writeString(this.tabTextColor);
        parcel.writeString(this.tabIconTint);
        parcel.writeString(this.tabRippleColor);
        parcel.writeString(this.tabIndicatorGravity);
        parcel.writeString(this.tabIndicatorFullWidth);
        parcel.writeString(this.tabInlineLabel);
        parcel.writeString(this.tabUnboundedRipple);
        parcel.writeString(this.tabBackground);
        parcel.writeString(this.boxBackgroundColor);
        parcel.writeString(this.boxCornerRadiusTopStart);
        parcel.writeString(this.boxCornerRadiusTopEnd);
        parcel.writeString(this.boxCornerRadiusBottomStart);
        parcel.writeString(this.boxCornerRadiusBottomEnd);
        parcel.writeString(this.hintEnabled);
        parcel.writeString(this.helperTextTextColor);
        parcel.writeString(this.errorEnabled);
        parcel.writeString(this.counterMaxLength);
        parcel.writeString(this.endIconMode);
        parcel.writeString(this.endIconTint);
        parcel.writeString(this.startIconDrawable);
        parcel.writeString(this.startIconTint);
        parcel.writeString(this.prefixText);
        parcel.writeString(this.suffixText);
        parcel.writeString(this.placeholderText);
        parcel.writeString(this.expandedHintEnabled);
        parcel.writeString(this.navigationIcon);
        parcel.writeString(this.titleCentered);
        parcel.writeString(this.subtitleCentered);
        parcel.writeString(this.titleMarginStart);
        parcel.writeString(this.useMaterialThemeColors);
        parcel.writeString(this.checkedState);
        parcel.writeString(this.errorShown);
        parcel.writeString(this.orientation);
        parcel.writeString(this.spanCount);
        parcel.writeString(this.reverseLayout);
        parcel.writeString(this.clipToPadding);
        parcel.writeString(this.overScrollMode);
        parcel.writeString(this.scrollbars);
        parcel.writeString(this.listitem);
        parcel.writeString(this.lottie_rawRes);
        parcel.writeString(this.lottie_url);
        parcel.writeString(this.lottie_repeatCount);
        parcel.writeString(this.lottie_repeatMode);
        parcel.writeString(this.lottie_progress);
        parcel.writeString(this.lottie_scale);
        parcel.writeString(this.lottie_colorFilter);
        parcel.writeString(this.lottie_renderMode);
        parcel.writeString(this.fillViewport);
        parcel.writeString(this.fadeScrollbars);
        parcel.writeString(this.clipChildren);
        parcel.writeString(this.checkedButton);
        parcel.writeString(this.singleSelection);
        parcel.writeString(this.selectionRequired);
        parcel.writeString(this.singleLine);
        parcel.writeString(this.chipSpacing);
        parcel.writeString(this.chipSpacingHorizontal);
        parcel.writeString(this.chipSpacingVertical);
        parcel.writeString(this.appTint);
        parcel.writeString(this.androidTint);
        parcel.writeString(this.civ_border_width);
        parcel.writeString(this.civ_border_color);
        parcel.writeString(this.civ_border_overlay);
        parcel.writeString(this.civ_circle_background_color);
        parcel.writeString(this.shapeAppearanceOverlay);
        parcel.writeString(this.headerLayout);
        parcel.writeString(this.itemShapeFillColor);
        parcel.writeString(this.itemHorizontalPadding);
        parcel.writeString(this.itemIconPadding);
        parcel.writeString(this.queryHint);
        parcel.writeString(this.iconifiedByDefault);
        parcel.writeString(this.searchIcon);
        parcel.writeString(this.defaultQueryHint);
        parcel.writeString(this.queryBackground);
        parcel.writeString(this.expandedTitleTextColor);
        parcel.writeString(this.collapsedTitleTextColor);
        parcel.writeString(this.contentScrim);
        parcel.writeString(this.statusBarScrim);
        parcel.writeString(this.expandedTitleGravity);
        parcel.writeString(this.titleEnabled);
        parcel.writeString(this.scrimAnimationDuration);
        parcel.writeString(this.columnCount);
        parcel.writeString(this.rowCount);
        parcel.writeString(this.useDefaultMargins);
        parcel.writeString(this.alignmentMode);
        parcel.writeString(this.stretchColumns);
        parcel.writeString(this.shrinkColumns);
        parcel.writeString(this.collapseColumns);
        parcel.writeString(this.fabAlignmentMode);
        parcel.writeString(this.fabAnimationMode);
        parcel.writeString(this.hideOnScroll);
        parcel.writeString(this.fabCradleMargin);
        parcel.writeString(this.fabCradleRoundedCornerRadius);
        parcel.writeString(this.fabCradleVerticalOffset);
        parcel.writeString(this.datePickerMode);
        parcel.writeString(this.dial);
        parcel.writeString(this.hand_hour);
        parcel.writeString(this.hand_minute);
        parcel.writeString(this.disabledAlpha);
        parcel.writeString(this.isIndicator);
        parcel.writeString(this.minWidth);
        parcel.writeString(this.minHeight);
        parcel.writeString(this.contentDescription);
        parcel.writeString(this.focusable);
        parcel.writeString(this.visibility);
    }

    public int describeContents() {
        return 0;
    }

    public static Parcelable.Creator<WidgetAttrBean> getCreator() {
        return CREATOR;
    }

    public void copy(WidgetAttrBean o) {
        if (o == null) {
            clear();
            return;
        }
        this.cornerRadius = o.cornerRadius;
        this.backgroundTint = o.backgroundTint;
        this.strokeColor = o.strokeColor;
        this.strokeWidth = o.strokeWidth;
        this.chipBackgroundColor = o.chipBackgroundColor;
        this.chipStrokeColor = o.chipStrokeColor;
        this.chipCornerRadius = o.chipCornerRadius;
        this.thumbTint = o.thumbTint;
        this.trackTint = o.trackTint;
        this.indicatorColor = o.indicatorColor;
        this.trackColor = o.trackColor;
        this.itemIconTint = o.itemIconTint;
        this.itemTextColor = o.itemTextColor;
        this.tabIndicatorColor = o.tabIndicatorColor;
        this.elevation = o.elevation;
        this.iconTint = o.iconTint;
        this.rippleColor = o.rippleColor;
        this.chipIconVisible = o.chipIconVisible;
        this.closeIconVisible = o.closeIconVisible;
        this.checkable = o.checkable;
        this.buttonTint = o.buttonTint;
        this.trackThickness = o.trackThickness;
        this.indicatorSize = o.indicatorSize;
        this.itemIconSize = o.itemIconSize;
        this.labelVisibilityMode = o.labelVisibilityMode;
        this.tabSelectedTextColor = o.tabSelectedTextColor;
        this.tabMode = o.tabMode;
        this.tabGravity = o.tabGravity;
        this.tabIndicatorHeight = o.tabIndicatorHeight;
        this.haloColor = o.haloColor;
        this.boxStrokeColor = o.boxStrokeColor;
        this.hintTextColor = o.hintTextColor;
        this.boxBackgroundMode = o.boxBackgroundMode;
        this.boxStrokeWidth = o.boxStrokeWidth;
        this.helperText = o.helperText;
        this.counterEnabled = o.counterEnabled;
        this.title = o.title;
        this.subtitle = o.subtitle;
        this.titleTextColor = o.titleTextColor;
        this.subtitleTextColor = o.subtitleTextColor;
        this.navigationIconTint = o.navigationIconTint;
        this.calendarViewShown = o.calendarViewShown;
        this.spinnersShown = o.spinnersShown;
        this.timePickerMode = o.timePickerMode;
        this.format12Hour = o.format12Hour;
        this.format24Hour = o.format24Hour;
        this.timeZone = o.timeZone;
        this.lottie_fileName = o.lottie_fileName;
        this.lottie_autoPlay = o.lottie_autoPlay;
        this.lottie_loop = o.lottie_loop;
        this.lottie_speed = o.lottie_speed;
        this.layoutManager = o.layoutManager;
        this.nestedScrollingEnabled = o.nestedScrollingEnabled;
        this.userInputEnabled = o.userInputEnabled;
        this.cardBackgroundColor = o.cardBackgroundColor;
        this.cardUseCompatPadding = o.cardUseCompatPadding;
        this.cardPreventCornerOverlap = o.cardPreventCornerOverlap;
        this.contentPadding = o.contentPadding;
        this.checkedIconTint = o.checkedIconTint;
        this.icon = o.icon;
        this.iconGravity = o.iconGravity;
        this.iconPadding = o.iconPadding;
        this.iconSize = o.iconSize;
        this.insetTop = o.insetTop;
        this.insetBottom = o.insetBottom;
        this.chipStrokeWidth = o.chipStrokeWidth;
        this.chipMinHeight = o.chipMinHeight;
        this.chipIcon = o.chipIcon;
        this.chipIconTint = o.chipIconTint;
        this.closeIcon = o.closeIcon;
        this.closeIconTint = o.closeIconTint;
        this.checkedIconVisible = o.checkedIconVisible;
        this.showText = o.showText;
        this.switchPadding = o.switchPadding;
        this.textOn = o.textOn;
        this.textOff = o.textOff;
        this.thumbIcon = o.thumbIcon;
        this.thumbIconTint = o.thumbIconTint;
        this.trackDecorationTint = o.trackDecorationTint;
        this.trackColorActive = o.trackColorActive;
        this.trackColorInactive = o.trackColorInactive;
        this.thumbColor = o.thumbColor;
        this.tickColorActive = o.tickColorActive;
        this.tickColorInactive = o.tickColorInactive;
        this.trackHeight = o.trackHeight;
        this.thumbRadius = o.thumbRadius;
        this.haloRadius = o.haloRadius;
        this.thumbElevation = o.thumbElevation;
        this.stepSize = o.stepSize;
        this.labelBehavior = o.labelBehavior;
        this.tickVisible = o.tickVisible;
        this.trackCornerRadius = o.trackCornerRadius;
        this.showAnimationBehavior = o.showAnimationBehavior;
        this.hideAnimationBehavior = o.hideAnimationBehavior;
        this.indicatorInset = o.indicatorInset;
        this.indicatorDirectionCircular = o.indicatorDirectionCircular;
        this.indeterminateAnimationType = o.indeterminateAnimationType;
        this.indicatorDirectionLinear = o.indicatorDirectionLinear;
        this.itemRippleColor = o.itemRippleColor;
        this.menu = o.menu;
        this.itemBackground = o.itemBackground;
        this.tabTextColor = o.tabTextColor;
        this.tabIconTint = o.tabIconTint;
        this.tabRippleColor = o.tabRippleColor;
        this.tabIndicatorGravity = o.tabIndicatorGravity;
        this.tabIndicatorFullWidth = o.tabIndicatorFullWidth;
        this.tabInlineLabel = o.tabInlineLabel;
        this.tabUnboundedRipple = o.tabUnboundedRipple;
        this.tabBackground = o.tabBackground;
        this.boxBackgroundColor = o.boxBackgroundColor;
        this.boxCornerRadiusTopStart = o.boxCornerRadiusTopStart;
        this.boxCornerRadiusTopEnd = o.boxCornerRadiusTopEnd;
        this.boxCornerRadiusBottomStart = o.boxCornerRadiusBottomStart;
        this.boxCornerRadiusBottomEnd = o.boxCornerRadiusBottomEnd;
        this.hintEnabled = o.hintEnabled;
        this.helperTextTextColor = o.helperTextTextColor;
        this.errorEnabled = o.errorEnabled;
        this.counterMaxLength = o.counterMaxLength;
        this.endIconMode = o.endIconMode;
        this.endIconTint = o.endIconTint;
        this.startIconDrawable = o.startIconDrawable;
        this.startIconTint = o.startIconTint;
        this.prefixText = o.prefixText;
        this.suffixText = o.suffixText;
        this.placeholderText = o.placeholderText;
        this.expandedHintEnabled = o.expandedHintEnabled;
        this.navigationIcon = o.navigationIcon;
        this.titleCentered = o.titleCentered;
        this.subtitleCentered = o.subtitleCentered;
        this.titleMarginStart = o.titleMarginStart;
        this.useMaterialThemeColors = o.useMaterialThemeColors;
        this.checkedState = o.checkedState;
        this.errorShown = o.errorShown;
        this.orientation = o.orientation;
        this.spanCount = o.spanCount;
        this.reverseLayout = o.reverseLayout;
        this.clipToPadding = o.clipToPadding;
        this.overScrollMode = o.overScrollMode;
        this.scrollbars = o.scrollbars;
        this.listitem = o.listitem;
        this.lottie_rawRes = o.lottie_rawRes;
        this.lottie_url = o.lottie_url;
        this.lottie_repeatCount = o.lottie_repeatCount;
        this.lottie_repeatMode = o.lottie_repeatMode;
        this.lottie_progress = o.lottie_progress;
        this.lottie_scale = o.lottie_scale;
        this.lottie_colorFilter = o.lottie_colorFilter;
        this.lottie_renderMode = o.lottie_renderMode;
        this.fillViewport = o.fillViewport;
        this.fadeScrollbars = o.fadeScrollbars;
        this.clipChildren = o.clipChildren;
        this.checkedButton = o.checkedButton;
        this.singleSelection = o.singleSelection;
        this.selectionRequired = o.selectionRequired;
        this.singleLine = o.singleLine;
        this.chipSpacing = o.chipSpacing;
        this.chipSpacingHorizontal = o.chipSpacingHorizontal;
        this.chipSpacingVertical = o.chipSpacingVertical;
        this.appTint = o.appTint;
        this.androidTint = o.androidTint;
        this.civ_border_width = o.civ_border_width;
        this.civ_border_color = o.civ_border_color;
        this.civ_border_overlay = o.civ_border_overlay;
        this.civ_circle_background_color = o.civ_circle_background_color;
        this.shapeAppearanceOverlay = o.shapeAppearanceOverlay;
        this.headerLayout = o.headerLayout;
        this.itemShapeFillColor = o.itemShapeFillColor;
        this.itemHorizontalPadding = o.itemHorizontalPadding;
        this.itemIconPadding = o.itemIconPadding;
        this.queryHint = o.queryHint;
        this.iconifiedByDefault = o.iconifiedByDefault;
        this.searchIcon = o.searchIcon;
        this.defaultQueryHint = o.defaultQueryHint;
        this.queryBackground = o.queryBackground;
        this.expandedTitleTextColor = o.expandedTitleTextColor;
        this.collapsedTitleTextColor = o.collapsedTitleTextColor;
        this.contentScrim = o.contentScrim;
        this.statusBarScrim = o.statusBarScrim;
        this.expandedTitleGravity = o.expandedTitleGravity;
        this.titleEnabled = o.titleEnabled;
        this.scrimAnimationDuration = o.scrimAnimationDuration;
        this.columnCount = o.columnCount;
        this.rowCount = o.rowCount;
        this.useDefaultMargins = o.useDefaultMargins;
        this.alignmentMode = o.alignmentMode;
        this.stretchColumns = o.stretchColumns;
        this.shrinkColumns = o.shrinkColumns;
        this.collapseColumns = o.collapseColumns;
        this.fabAlignmentMode = o.fabAlignmentMode;
        this.fabAnimationMode = o.fabAnimationMode;
        this.hideOnScroll = o.hideOnScroll;
        this.fabCradleMargin = o.fabCradleMargin;
        this.fabCradleRoundedCornerRadius = o.fabCradleRoundedCornerRadius;
        this.fabCradleVerticalOffset = o.fabCradleVerticalOffset;
        this.datePickerMode = o.datePickerMode;
        this.dial = o.dial;
        this.hand_hour = o.hand_hour;
        this.hand_minute = o.hand_minute;
        this.disabledAlpha = o.disabledAlpha;
        this.isIndicator = o.isIndicator;
        this.minWidth = o.minWidth;
        this.minHeight = o.minHeight;
        this.contentDescription = o.contentDescription;
        this.focusable = o.focusable;
        this.visibility = o.visibility;
    }

    public void clear() {
        this.cornerRadius = null;
        this.backgroundTint = null;
        this.strokeColor = null;
        this.strokeWidth = null;
        this.chipBackgroundColor = null;
        this.chipStrokeColor = null;
        this.chipCornerRadius = null;
        this.thumbTint = null;
        this.trackTint = null;
        this.indicatorColor = null;
        this.trackColor = null;
        this.itemIconTint = null;
        this.itemTextColor = null;
        this.tabIndicatorColor = null;
        this.elevation = null;
        this.iconTint = null;
        this.rippleColor = null;
        this.chipIconVisible = null;
        this.closeIconVisible = null;
        this.checkable = null;
        this.buttonTint = null;
        this.trackThickness = null;
        this.indicatorSize = null;
        this.itemIconSize = null;
        this.labelVisibilityMode = null;
        this.tabSelectedTextColor = null;
        this.tabMode = null;
        this.tabGravity = null;
        this.tabIndicatorHeight = null;
        this.haloColor = null;
        this.boxStrokeColor = null;
        this.hintTextColor = null;
        this.boxBackgroundMode = null;
        this.boxStrokeWidth = null;
        this.helperText = null;
        this.counterEnabled = null;
        this.title = null;
        this.subtitle = null;
        this.titleTextColor = null;
        this.subtitleTextColor = null;
        this.navigationIconTint = null;
        this.calendarViewShown = null;
        this.spinnersShown = null;
        this.timePickerMode = null;
        this.format12Hour = null;
        this.format24Hour = null;
        this.timeZone = null;
        this.lottie_fileName = null;
        this.lottie_autoPlay = null;
        this.lottie_loop = null;
        this.lottie_speed = null;
        this.layoutManager = null;
        this.nestedScrollingEnabled = null;
        this.userInputEnabled = null;
        this.cardBackgroundColor = null;
        this.cardUseCompatPadding = null;
        this.cardPreventCornerOverlap = null;
        this.contentPadding = null;
        this.checkedIconTint = null;
        this.icon = null;
        this.iconGravity = null;
        this.iconPadding = null;
        this.iconSize = null;
        this.insetTop = null;
        this.insetBottom = null;
        this.chipStrokeWidth = null;
        this.chipMinHeight = null;
        this.chipIcon = null;
        this.chipIconTint = null;
        this.closeIcon = null;
        this.closeIconTint = null;
        this.checkedIconVisible = null;
        this.showText = null;
        this.switchPadding = null;
        this.textOn = null;
        this.textOff = null;
        this.thumbIcon = null;
        this.thumbIconTint = null;
        this.trackDecorationTint = null;
        this.trackColorActive = null;
        this.trackColorInactive = null;
        this.thumbColor = null;
        this.tickColorActive = null;
        this.tickColorInactive = null;
        this.trackHeight = null;
        this.thumbRadius = null;
        this.haloRadius = null;
        this.thumbElevation = null;
        this.stepSize = null;
        this.labelBehavior = null;
        this.tickVisible = null;
        this.trackCornerRadius = null;
        this.showAnimationBehavior = null;
        this.hideAnimationBehavior = null;
        this.indicatorInset = null;
        this.indicatorDirectionCircular = null;
        this.indeterminateAnimationType = null;
        this.indicatorDirectionLinear = null;
        this.itemRippleColor = null;
        this.menu = null;
        this.itemBackground = null;
        this.tabTextColor = null;
        this.tabIconTint = null;
        this.tabRippleColor = null;
        this.tabIndicatorGravity = null;
        this.tabIndicatorFullWidth = null;
        this.tabInlineLabel = null;
        this.tabUnboundedRipple = null;
        this.tabBackground = null;
        this.boxBackgroundColor = null;
        this.boxCornerRadiusTopStart = null;
        this.boxCornerRadiusTopEnd = null;
        this.boxCornerRadiusBottomStart = null;
        this.boxCornerRadiusBottomEnd = null;
        this.hintEnabled = null;
        this.helperTextTextColor = null;
        this.errorEnabled = null;
        this.counterMaxLength = null;
        this.endIconMode = null;
        this.endIconTint = null;
        this.startIconDrawable = null;
        this.startIconTint = null;
        this.prefixText = null;
        this.suffixText = null;
        this.placeholderText = null;
        this.expandedHintEnabled = null;
        this.navigationIcon = null;
        this.titleCentered = null;
        this.subtitleCentered = null;
        this.titleMarginStart = null;
        this.useMaterialThemeColors = null;
        this.checkedState = null;
        this.errorShown = null;
        this.orientation = null;
        this.spanCount = null;
        this.reverseLayout = null;
        this.clipToPadding = null;
        this.overScrollMode = null;
        this.scrollbars = null;
        this.listitem = null;
        this.lottie_rawRes = null;
        this.lottie_url = null;
        this.lottie_repeatCount = null;
        this.lottie_repeatMode = null;
        this.lottie_progress = null;
        this.lottie_scale = null;
        this.lottie_colorFilter = null;
        this.lottie_renderMode = null;
        this.fillViewport = null;
        this.fadeScrollbars = null;
        this.clipChildren = null;
        this.checkedButton = null;
        this.singleSelection = null;
        this.selectionRequired = null;
        this.singleLine = null;
        this.chipSpacing = null;
        this.chipSpacingHorizontal = null;
        this.chipSpacingVertical = null;
        this.appTint = null;
        this.androidTint = null;
        this.civ_border_width = null;
        this.civ_border_color = null;
        this.civ_border_overlay = null;
        this.civ_circle_background_color = null;
        this.shapeAppearanceOverlay = null;
        this.headerLayout = null;
        this.itemShapeFillColor = null;
        this.itemHorizontalPadding = null;
        this.itemIconPadding = null;
        this.queryHint = null;
        this.iconifiedByDefault = null;
        this.searchIcon = null;
        this.defaultQueryHint = null;
        this.queryBackground = null;
        this.expandedTitleTextColor = null;
        this.collapsedTitleTextColor = null;
        this.contentScrim = null;
        this.statusBarScrim = null;
        this.expandedTitleGravity = null;
        this.titleEnabled = null;
        this.scrimAnimationDuration = null;
        this.columnCount = null;
        this.rowCount = null;
        this.useDefaultMargins = null;
        this.alignmentMode = null;
        this.stretchColumns = null;
        this.shrinkColumns = null;
        this.collapseColumns = null;
        this.fabAlignmentMode = null;
        this.fabAnimationMode = null;
        this.hideOnScroll = null;
        this.fabCradleMargin = null;
        this.fabCradleRoundedCornerRadius = null;
        this.fabCradleVerticalOffset = null;
        this.datePickerMode = null;
        this.dial = null;
        this.hand_hour = null;
        this.hand_minute = null;
        this.disabledAlpha = null;
        this.isIndicator = null;
        this.minWidth = null;
        this.minHeight = null;
        this.contentDescription = null;
        this.focusable = null;
        this.visibility = null;
    }

    private static boolean eq(String a, String b) {
        if (a == null || a.length() == 0) {
            return b == null || b.length() == 0;
        }
        return a.equals(b);
    }

    public boolean isEqual(WidgetAttrBean o) {
        if (o == null) {
            return isEmpty();
        }
        if (!eq(this.cornerRadius, o.cornerRadius)) {
            return false;
        }
        if (!eq(this.backgroundTint, o.backgroundTint)) {
            return false;
        }
        if (!eq(this.strokeColor, o.strokeColor)) {
            return false;
        }
        if (!eq(this.strokeWidth, o.strokeWidth)) {
            return false;
        }
        if (!eq(this.chipBackgroundColor, o.chipBackgroundColor)) {
            return false;
        }
        if (!eq(this.chipStrokeColor, o.chipStrokeColor)) {
            return false;
        }
        if (!eq(this.chipCornerRadius, o.chipCornerRadius)) {
            return false;
        }
        if (!eq(this.thumbTint, o.thumbTint)) {
            return false;
        }
        if (!eq(this.trackTint, o.trackTint)) {
            return false;
        }
        if (!eq(this.indicatorColor, o.indicatorColor)) {
            return false;
        }
        if (!eq(this.trackColor, o.trackColor)) {
            return false;
        }
        if (!eq(this.itemIconTint, o.itemIconTint)) {
            return false;
        }
        if (!eq(this.itemTextColor, o.itemTextColor)) {
            return false;
        }
        if (!eq(this.tabIndicatorColor, o.tabIndicatorColor)) {
            return false;
        }
        if (!eq(this.elevation, o.elevation)) {
            return false;
        }
        if (!eq(this.iconTint, o.iconTint)) {
            return false;
        }
        if (!eq(this.rippleColor, o.rippleColor)) {
            return false;
        }
        if (!eq(this.chipIconVisible, o.chipIconVisible)) {
            return false;
        }
        if (!eq(this.closeIconVisible, o.closeIconVisible)) {
            return false;
        }
        if (!eq(this.checkable, o.checkable)) {
            return false;
        }
        if (!eq(this.buttonTint, o.buttonTint)) {
            return false;
        }
        if (!eq(this.trackThickness, o.trackThickness)) {
            return false;
        }
        if (!eq(this.indicatorSize, o.indicatorSize)) {
            return false;
        }
        if (!eq(this.itemIconSize, o.itemIconSize)) {
            return false;
        }
        if (!eq(this.labelVisibilityMode, o.labelVisibilityMode)) {
            return false;
        }
        if (!eq(this.tabSelectedTextColor, o.tabSelectedTextColor)) {
            return false;
        }
        if (!eq(this.tabMode, o.tabMode)) {
            return false;
        }
        if (!eq(this.tabGravity, o.tabGravity)) {
            return false;
        }
        if (!eq(this.tabIndicatorHeight, o.tabIndicatorHeight)) {
            return false;
        }
        if (!eq(this.haloColor, o.haloColor)) {
            return false;
        }
        if (!eq(this.boxStrokeColor, o.boxStrokeColor)) {
            return false;
        }
        if (!eq(this.hintTextColor, o.hintTextColor)) {
            return false;
        }
        if (!eq(this.boxBackgroundMode, o.boxBackgroundMode)) {
            return false;
        }
        if (!eq(this.boxStrokeWidth, o.boxStrokeWidth)) {
            return false;
        }
        if (!eq(this.helperText, o.helperText)) {
            return false;
        }
        if (!eq(this.counterEnabled, o.counterEnabled)) {
            return false;
        }
        if (!eq(this.title, o.title)) {
            return false;
        }
        if (!eq(this.subtitle, o.subtitle)) {
            return false;
        }
        if (!eq(this.titleTextColor, o.titleTextColor)) {
            return false;
        }
        if (!eq(this.subtitleTextColor, o.subtitleTextColor)) {
            return false;
        }
        if (!eq(this.navigationIconTint, o.navigationIconTint)) {
            return false;
        }
        if (!eq(this.calendarViewShown, o.calendarViewShown)) {
            return false;
        }
        if (!eq(this.spinnersShown, o.spinnersShown)) {
            return false;
        }
        if (!eq(this.timePickerMode, o.timePickerMode)) {
            return false;
        }
        if (!eq(this.format12Hour, o.format12Hour)) {
            return false;
        }
        if (!eq(this.format24Hour, o.format24Hour)) {
            return false;
        }
        if (!eq(this.timeZone, o.timeZone)) {
            return false;
        }
        if (!eq(this.lottie_fileName, o.lottie_fileName)) {
            return false;
        }
        if (!eq(this.lottie_autoPlay, o.lottie_autoPlay)) {
            return false;
        }
        if (!eq(this.lottie_loop, o.lottie_loop)) {
            return false;
        }
        if (!eq(this.lottie_speed, o.lottie_speed)) {
            return false;
        }
        if (!eq(this.layoutManager, o.layoutManager)) {
            return false;
        }
        if (!eq(this.nestedScrollingEnabled, o.nestedScrollingEnabled)) {
            return false;
        }
        if (!eq(this.userInputEnabled, o.userInputEnabled)) {
            return false;
        }
        if (!eq(this.cardBackgroundColor, o.cardBackgroundColor)) {
            return false;
        }
        if (!eq(this.cardUseCompatPadding, o.cardUseCompatPadding)) {
            return false;
        }
        if (!eq(this.cardPreventCornerOverlap, o.cardPreventCornerOverlap)) {
            return false;
        }
        if (!eq(this.contentPadding, o.contentPadding)) {
            return false;
        }
        if (!eq(this.checkedIconTint, o.checkedIconTint)) {
            return false;
        }
        if (!eq(this.icon, o.icon)) {
            return false;
        }
        if (!eq(this.iconGravity, o.iconGravity)) {
            return false;
        }
        if (!eq(this.iconPadding, o.iconPadding)) {
            return false;
        }
        if (!eq(this.iconSize, o.iconSize)) {
            return false;
        }
        if (!eq(this.insetTop, o.insetTop)) {
            return false;
        }
        if (!eq(this.insetBottom, o.insetBottom)) {
            return false;
        }
        if (!eq(this.chipStrokeWidth, o.chipStrokeWidth)) {
            return false;
        }
        if (!eq(this.chipMinHeight, o.chipMinHeight)) {
            return false;
        }
        if (!eq(this.chipIcon, o.chipIcon)) {
            return false;
        }
        if (!eq(this.chipIconTint, o.chipIconTint)) {
            return false;
        }
        if (!eq(this.closeIcon, o.closeIcon)) {
            return false;
        }
        if (!eq(this.closeIconTint, o.closeIconTint)) {
            return false;
        }
        if (!eq(this.checkedIconVisible, o.checkedIconVisible)) {
            return false;
        }
        if (!eq(this.showText, o.showText)) {
            return false;
        }
        if (!eq(this.switchPadding, o.switchPadding)) {
            return false;
        }
        if (!eq(this.textOn, o.textOn)) {
            return false;
        }
        if (!eq(this.textOff, o.textOff)) {
            return false;
        }
        if (!eq(this.thumbIcon, o.thumbIcon)) {
            return false;
        }
        if (!eq(this.thumbIconTint, o.thumbIconTint)) {
            return false;
        }
        if (!eq(this.trackDecorationTint, o.trackDecorationTint)) {
            return false;
        }
        if (!eq(this.trackColorActive, o.trackColorActive)) {
            return false;
        }
        if (!eq(this.trackColorInactive, o.trackColorInactive)) {
            return false;
        }
        if (!eq(this.thumbColor, o.thumbColor)) {
            return false;
        }
        if (!eq(this.tickColorActive, o.tickColorActive)) {
            return false;
        }
        if (!eq(this.tickColorInactive, o.tickColorInactive)) {
            return false;
        }
        if (!eq(this.trackHeight, o.trackHeight)) {
            return false;
        }
        if (!eq(this.thumbRadius, o.thumbRadius)) {
            return false;
        }
        if (!eq(this.haloRadius, o.haloRadius)) {
            return false;
        }
        if (!eq(this.thumbElevation, o.thumbElevation)) {
            return false;
        }
        if (!eq(this.stepSize, o.stepSize)) {
            return false;
        }
        if (!eq(this.labelBehavior, o.labelBehavior)) {
            return false;
        }
        if (!eq(this.tickVisible, o.tickVisible)) {
            return false;
        }
        if (!eq(this.trackCornerRadius, o.trackCornerRadius)) {
            return false;
        }
        if (!eq(this.showAnimationBehavior, o.showAnimationBehavior)) {
            return false;
        }
        if (!eq(this.hideAnimationBehavior, o.hideAnimationBehavior)) {
            return false;
        }
        if (!eq(this.indicatorInset, o.indicatorInset)) {
            return false;
        }
        if (!eq(this.indicatorDirectionCircular, o.indicatorDirectionCircular)) {
            return false;
        }
        if (!eq(this.indeterminateAnimationType, o.indeterminateAnimationType)) {
            return false;
        }
        if (!eq(this.indicatorDirectionLinear, o.indicatorDirectionLinear)) {
            return false;
        }
        if (!eq(this.itemRippleColor, o.itemRippleColor)) {
            return false;
        }
        if (!eq(this.menu, o.menu)) {
            return false;
        }
        if (!eq(this.itemBackground, o.itemBackground)) {
            return false;
        }
        if (!eq(this.tabTextColor, o.tabTextColor)) {
            return false;
        }
        if (!eq(this.tabIconTint, o.tabIconTint)) {
            return false;
        }
        if (!eq(this.tabRippleColor, o.tabRippleColor)) {
            return false;
        }
        if (!eq(this.tabIndicatorGravity, o.tabIndicatorGravity)) {
            return false;
        }
        if (!eq(this.tabIndicatorFullWidth, o.tabIndicatorFullWidth)) {
            return false;
        }
        if (!eq(this.tabInlineLabel, o.tabInlineLabel)) {
            return false;
        }
        if (!eq(this.tabUnboundedRipple, o.tabUnboundedRipple)) {
            return false;
        }
        if (!eq(this.tabBackground, o.tabBackground)) {
            return false;
        }
        if (!eq(this.boxBackgroundColor, o.boxBackgroundColor)) {
            return false;
        }
        if (!eq(this.boxCornerRadiusTopStart, o.boxCornerRadiusTopStart)) {
            return false;
        }
        if (!eq(this.boxCornerRadiusTopEnd, o.boxCornerRadiusTopEnd)) {
            return false;
        }
        if (!eq(this.boxCornerRadiusBottomStart, o.boxCornerRadiusBottomStart)) {
            return false;
        }
        if (!eq(this.boxCornerRadiusBottomEnd, o.boxCornerRadiusBottomEnd)) {
            return false;
        }
        if (!eq(this.hintEnabled, o.hintEnabled)) {
            return false;
        }
        if (!eq(this.helperTextTextColor, o.helperTextTextColor)) {
            return false;
        }
        if (!eq(this.errorEnabled, o.errorEnabled)) {
            return false;
        }
        if (!eq(this.counterMaxLength, o.counterMaxLength)) {
            return false;
        }
        if (!eq(this.endIconMode, o.endIconMode)) {
            return false;
        }
        if (!eq(this.endIconTint, o.endIconTint)) {
            return false;
        }
        if (!eq(this.startIconDrawable, o.startIconDrawable)) {
            return false;
        }
        if (!eq(this.startIconTint, o.startIconTint)) {
            return false;
        }
        if (!eq(this.prefixText, o.prefixText)) {
            return false;
        }
        if (!eq(this.suffixText, o.suffixText)) {
            return false;
        }
        if (!eq(this.placeholderText, o.placeholderText)) {
            return false;
        }
        if (!eq(this.expandedHintEnabled, o.expandedHintEnabled)) {
            return false;
        }
        if (!eq(this.navigationIcon, o.navigationIcon)) {
            return false;
        }
        if (!eq(this.titleCentered, o.titleCentered)) {
            return false;
        }
        if (!eq(this.subtitleCentered, o.subtitleCentered)) {
            return false;
        }
        if (!eq(this.titleMarginStart, o.titleMarginStart)) {
            return false;
        }
        if (!eq(this.useMaterialThemeColors, o.useMaterialThemeColors)) {
            return false;
        }
        if (!eq(this.checkedState, o.checkedState)) {
            return false;
        }
        if (!eq(this.errorShown, o.errorShown)) {
            return false;
        }
        if (!eq(this.orientation, o.orientation)) {
            return false;
        }
        if (!eq(this.spanCount, o.spanCount)) {
            return false;
        }
        if (!eq(this.reverseLayout, o.reverseLayout)) {
            return false;
        }
        if (!eq(this.clipToPadding, o.clipToPadding)) {
            return false;
        }
        if (!eq(this.overScrollMode, o.overScrollMode)) {
            return false;
        }
        if (!eq(this.scrollbars, o.scrollbars)) {
            return false;
        }
        if (!eq(this.listitem, o.listitem)) {
            return false;
        }
        if (!eq(this.lottie_rawRes, o.lottie_rawRes)) {
            return false;
        }
        if (!eq(this.lottie_url, o.lottie_url)) {
            return false;
        }
        if (!eq(this.lottie_repeatCount, o.lottie_repeatCount)) {
            return false;
        }
        if (!eq(this.lottie_repeatMode, o.lottie_repeatMode)) {
            return false;
        }
        if (!eq(this.lottie_progress, o.lottie_progress)) {
            return false;
        }
        if (!eq(this.lottie_scale, o.lottie_scale)) {
            return false;
        }
        if (!eq(this.lottie_colorFilter, o.lottie_colorFilter)) {
            return false;
        }
        if (!eq(this.lottie_renderMode, o.lottie_renderMode)) {
            return false;
        }
        if (!eq(this.fillViewport, o.fillViewport)) {
            return false;
        }
        if (!eq(this.fadeScrollbars, o.fadeScrollbars)) {
            return false;
        }
        if (!eq(this.clipChildren, o.clipChildren)) {
            return false;
        }
        if (!eq(this.checkedButton, o.checkedButton)) {
            return false;
        }
        if (!eq(this.singleSelection, o.singleSelection)) {
            return false;
        }
        if (!eq(this.selectionRequired, o.selectionRequired)) {
            return false;
        }
        if (!eq(this.singleLine, o.singleLine)) {
            return false;
        }
        if (!eq(this.chipSpacing, o.chipSpacing)) {
            return false;
        }
        if (!eq(this.chipSpacingHorizontal, o.chipSpacingHorizontal)) {
            return false;
        }
        if (!eq(this.chipSpacingVertical, o.chipSpacingVertical)) {
            return false;
        }
        if (!eq(this.appTint, o.appTint)) {
            return false;
        }
        if (!eq(this.androidTint, o.androidTint)) {
            return false;
        }
        if (!eq(this.civ_border_width, o.civ_border_width)) {
            return false;
        }
        if (!eq(this.civ_border_color, o.civ_border_color)) {
            return false;
        }
        if (!eq(this.civ_border_overlay, o.civ_border_overlay)) {
            return false;
        }
        if (!eq(this.civ_circle_background_color, o.civ_circle_background_color)) {
            return false;
        }
        if (!eq(this.shapeAppearanceOverlay, o.shapeAppearanceOverlay)) {
            return false;
        }
        if (!eq(this.headerLayout, o.headerLayout)) {
            return false;
        }
        if (!eq(this.itemShapeFillColor, o.itemShapeFillColor)) {
            return false;
        }
        if (!eq(this.itemHorizontalPadding, o.itemHorizontalPadding)) {
            return false;
        }
        if (!eq(this.itemIconPadding, o.itemIconPadding)) {
            return false;
        }
        if (!eq(this.queryHint, o.queryHint)) {
            return false;
        }
        if (!eq(this.iconifiedByDefault, o.iconifiedByDefault)) {
            return false;
        }
        if (!eq(this.searchIcon, o.searchIcon)) {
            return false;
        }
        if (!eq(this.defaultQueryHint, o.defaultQueryHint)) {
            return false;
        }
        if (!eq(this.queryBackground, o.queryBackground)) {
            return false;
        }
        if (!eq(this.expandedTitleTextColor, o.expandedTitleTextColor)) {
            return false;
        }
        if (!eq(this.collapsedTitleTextColor, o.collapsedTitleTextColor)) {
            return false;
        }
        if (!eq(this.contentScrim, o.contentScrim)) {
            return false;
        }
        if (!eq(this.statusBarScrim, o.statusBarScrim)) {
            return false;
        }
        if (!eq(this.expandedTitleGravity, o.expandedTitleGravity)) {
            return false;
        }
        if (!eq(this.titleEnabled, o.titleEnabled)) {
            return false;
        }
        if (!eq(this.scrimAnimationDuration, o.scrimAnimationDuration)) {
            return false;
        }
        if (!eq(this.columnCount, o.columnCount)) {
            return false;
        }
        if (!eq(this.rowCount, o.rowCount)) {
            return false;
        }
        if (!eq(this.useDefaultMargins, o.useDefaultMargins)) {
            return false;
        }
        if (!eq(this.alignmentMode, o.alignmentMode)) {
            return false;
        }
        if (!eq(this.stretchColumns, o.stretchColumns)) {
            return false;
        }
        if (!eq(this.shrinkColumns, o.shrinkColumns)) {
            return false;
        }
        if (!eq(this.collapseColumns, o.collapseColumns)) {
            return false;
        }
        if (!eq(this.fabAlignmentMode, o.fabAlignmentMode)) {
            return false;
        }
        if (!eq(this.fabAnimationMode, o.fabAnimationMode)) {
            return false;
        }
        if (!eq(this.hideOnScroll, o.hideOnScroll)) {
            return false;
        }
        if (!eq(this.fabCradleMargin, o.fabCradleMargin)) {
            return false;
        }
        if (!eq(this.fabCradleRoundedCornerRadius, o.fabCradleRoundedCornerRadius)) {
            return false;
        }
        if (!eq(this.fabCradleVerticalOffset, o.fabCradleVerticalOffset)) {
            return false;
        }
        if (!eq(this.datePickerMode, o.datePickerMode)) {
            return false;
        }
        if (!eq(this.dial, o.dial)) {
            return false;
        }
        if (!eq(this.hand_hour, o.hand_hour)) {
            return false;
        }
        if (!eq(this.hand_minute, o.hand_minute)) {
            return false;
        }
        if (!eq(this.disabledAlpha, o.disabledAlpha)) {
            return false;
        }
        if (!eq(this.isIndicator, o.isIndicator)) {
            return false;
        }
        if (!eq(this.minWidth, o.minWidth)) {
            return false;
        }
        if (!eq(this.minHeight, o.minHeight)) {
            return false;
        }
        if (!eq(this.contentDescription, o.contentDescription)) {
            return false;
        }
        if (!eq(this.focusable, o.focusable)) {
            return false;
        }
        if (!eq(this.visibility, o.visibility)) {
            return false;
        }
        return true;
    }

    // ---- attrs that used to live only in the attrs map ----
    @Expose
    public String numColumns;
    @Expose
    public String columnWidth;
    @Expose
    public String horizontalSpacing;
    @Expose
    public String verticalSpacing;
    @Expose
    public String stretchMode;
    @Expose
    public String completionThreshold;
    @Expose
    public String dropDownWidth;
    @Expose
    public String buttonSize;
    @Expose
    public String colorScheme;
    @Expose
    public String checkedIcon;
    @Expose
    public String chipIconSize;

    public boolean isEmpty() {
        if (this.cornerRadius != null && this.cornerRadius.length() > 0) {
            return false;
        }
        if (this.backgroundTint != null && this.backgroundTint.length() > 0) {
            return false;
        }
        if (this.strokeColor != null && this.strokeColor.length() > 0) {
            return false;
        }
        if (this.strokeWidth != null && this.strokeWidth.length() > 0) {
            return false;
        }
        if (this.chipBackgroundColor != null && this.chipBackgroundColor.length() > 0) {
            return false;
        }
        if (this.chipStrokeColor != null && this.chipStrokeColor.length() > 0) {
            return false;
        }
        if (this.chipCornerRadius != null && this.chipCornerRadius.length() > 0) {
            return false;
        }
        if (this.thumbTint != null && this.thumbTint.length() > 0) {
            return false;
        }
        if (this.trackTint != null && this.trackTint.length() > 0) {
            return false;
        }
        if (this.indicatorColor != null && this.indicatorColor.length() > 0) {
            return false;
        }
        if (this.trackColor != null && this.trackColor.length() > 0) {
            return false;
        }
        if (this.itemIconTint != null && this.itemIconTint.length() > 0) {
            return false;
        }
        if (this.itemTextColor != null && this.itemTextColor.length() > 0) {
            return false;
        }
        if (this.tabIndicatorColor != null && this.tabIndicatorColor.length() > 0) {
            return false;
        }
        if (this.elevation != null && this.elevation.length() > 0) {
            return false;
        }
        if (this.iconTint != null && this.iconTint.length() > 0) {
            return false;
        }
        if (this.rippleColor != null && this.rippleColor.length() > 0) {
            return false;
        }
        if (this.chipIconVisible != null && this.chipIconVisible.length() > 0) {
            return false;
        }
        if (this.closeIconVisible != null && this.closeIconVisible.length() > 0) {
            return false;
        }
        if (this.checkable != null && this.checkable.length() > 0) {
            return false;
        }
        if (this.buttonTint != null && this.buttonTint.length() > 0) {
            return false;
        }
        if (this.trackThickness != null && this.trackThickness.length() > 0) {
            return false;
        }
        if (this.indicatorSize != null && this.indicatorSize.length() > 0) {
            return false;
        }
        if (this.itemIconSize != null && this.itemIconSize.length() > 0) {
            return false;
        }
        if (this.labelVisibilityMode != null && this.labelVisibilityMode.length() > 0) {
            return false;
        }
        if (this.tabSelectedTextColor != null && this.tabSelectedTextColor.length() > 0) {
            return false;
        }
        if (this.tabMode != null && this.tabMode.length() > 0) {
            return false;
        }
        if (this.tabGravity != null && this.tabGravity.length() > 0) {
            return false;
        }
        if (this.tabIndicatorHeight != null && this.tabIndicatorHeight.length() > 0) {
            return false;
        }
        if (this.haloColor != null && this.haloColor.length() > 0) {
            return false;
        }
        if (this.boxStrokeColor != null && this.boxStrokeColor.length() > 0) {
            return false;
        }
        if (this.hintTextColor != null && this.hintTextColor.length() > 0) {
            return false;
        }
        if (this.boxBackgroundMode != null && this.boxBackgroundMode.length() > 0) {
            return false;
        }
        if (this.boxStrokeWidth != null && this.boxStrokeWidth.length() > 0) {
            return false;
        }
        if (this.helperText != null && this.helperText.length() > 0) {
            return false;
        }
        if (this.counterEnabled != null && this.counterEnabled.length() > 0) {
            return false;
        }
        if (this.title != null && this.title.length() > 0) {
            return false;
        }
        if (this.subtitle != null && this.subtitle.length() > 0) {
            return false;
        }
        if (this.titleTextColor != null && this.titleTextColor.length() > 0) {
            return false;
        }
        if (this.subtitleTextColor != null && this.subtitleTextColor.length() > 0) {
            return false;
        }
        if (this.navigationIconTint != null && this.navigationIconTint.length() > 0) {
            return false;
        }
        if (this.calendarViewShown != null && this.calendarViewShown.length() > 0) {
            return false;
        }
        if (this.spinnersShown != null && this.spinnersShown.length() > 0) {
            return false;
        }
        if (this.timePickerMode != null && this.timePickerMode.length() > 0) {
            return false;
        }
        if (this.format12Hour != null && this.format12Hour.length() > 0) {
            return false;
        }
        if (this.format24Hour != null && this.format24Hour.length() > 0) {
            return false;
        }
        if (this.timeZone != null && this.timeZone.length() > 0) {
            return false;
        }
        if (this.lottie_fileName != null && this.lottie_fileName.length() > 0) {
            return false;
        }
        if (this.lottie_autoPlay != null && this.lottie_autoPlay.length() > 0) {
            return false;
        }
        if (this.lottie_loop != null && this.lottie_loop.length() > 0) {
            return false;
        }
        if (this.lottie_speed != null && this.lottie_speed.length() > 0) {
            return false;
        }
        if (this.layoutManager != null && this.layoutManager.length() > 0) {
            return false;
        }
        if (this.nestedScrollingEnabled != null && this.nestedScrollingEnabled.length() > 0) {
            return false;
        }
        if (this.userInputEnabled != null && this.userInputEnabled.length() > 0) {
            return false;
        }
        if (this.cardBackgroundColor != null && this.cardBackgroundColor.length() > 0) {
            return false;
        }
        if (this.cardUseCompatPadding != null && this.cardUseCompatPadding.length() > 0) {
            return false;
        }
        if (this.cardPreventCornerOverlap != null && this.cardPreventCornerOverlap.length() > 0) {
            return false;
        }
        if (this.contentPadding != null && this.contentPadding.length() > 0) {
            return false;
        }
        if (this.checkedIconTint != null && this.checkedIconTint.length() > 0) {
            return false;
        }
        if (this.icon != null && this.icon.length() > 0) {
            return false;
        }
        if (this.iconGravity != null && this.iconGravity.length() > 0) {
            return false;
        }
        if (this.iconPadding != null && this.iconPadding.length() > 0) {
            return false;
        }
        if (this.iconSize != null && this.iconSize.length() > 0) {
            return false;
        }
        if (this.insetTop != null && this.insetTop.length() > 0) {
            return false;
        }
        if (this.insetBottom != null && this.insetBottom.length() > 0) {
            return false;
        }
        if (this.chipStrokeWidth != null && this.chipStrokeWidth.length() > 0) {
            return false;
        }
        if (this.chipMinHeight != null && this.chipMinHeight.length() > 0) {
            return false;
        }
        if (this.chipIcon != null && this.chipIcon.length() > 0) {
            return false;
        }
        if (this.chipIconTint != null && this.chipIconTint.length() > 0) {
            return false;
        }
        if (this.closeIcon != null && this.closeIcon.length() > 0) {
            return false;
        }
        if (this.closeIconTint != null && this.closeIconTint.length() > 0) {
            return false;
        }
        if (this.checkedIconVisible != null && this.checkedIconVisible.length() > 0) {
            return false;
        }
        if (this.showText != null && this.showText.length() > 0) {
            return false;
        }
        if (this.switchPadding != null && this.switchPadding.length() > 0) {
            return false;
        }
        if (this.textOn != null && this.textOn.length() > 0) {
            return false;
        }
        if (this.textOff != null && this.textOff.length() > 0) {
            return false;
        }
        if (this.thumbIcon != null && this.thumbIcon.length() > 0) {
            return false;
        }
        if (this.thumbIconTint != null && this.thumbIconTint.length() > 0) {
            return false;
        }
        if (this.trackDecorationTint != null && this.trackDecorationTint.length() > 0) {
            return false;
        }
        if (this.trackColorActive != null && this.trackColorActive.length() > 0) {
            return false;
        }
        if (this.trackColorInactive != null && this.trackColorInactive.length() > 0) {
            return false;
        }
        if (this.thumbColor != null && this.thumbColor.length() > 0) {
            return false;
        }
        if (this.tickColorActive != null && this.tickColorActive.length() > 0) {
            return false;
        }
        if (this.tickColorInactive != null && this.tickColorInactive.length() > 0) {
            return false;
        }
        if (this.trackHeight != null && this.trackHeight.length() > 0) {
            return false;
        }
        if (this.thumbRadius != null && this.thumbRadius.length() > 0) {
            return false;
        }
        if (this.haloRadius != null && this.haloRadius.length() > 0) {
            return false;
        }
        if (this.thumbElevation != null && this.thumbElevation.length() > 0) {
            return false;
        }
        if (this.stepSize != null && this.stepSize.length() > 0) {
            return false;
        }
        if (this.labelBehavior != null && this.labelBehavior.length() > 0) {
            return false;
        }
        if (this.tickVisible != null && this.tickVisible.length() > 0) {
            return false;
        }
        if (this.trackCornerRadius != null && this.trackCornerRadius.length() > 0) {
            return false;
        }
        if (this.showAnimationBehavior != null && this.showAnimationBehavior.length() > 0) {
            return false;
        }
        if (this.hideAnimationBehavior != null && this.hideAnimationBehavior.length() > 0) {
            return false;
        }
        if (this.indicatorInset != null && this.indicatorInset.length() > 0) {
            return false;
        }
        if (this.indicatorDirectionCircular != null && this.indicatorDirectionCircular.length() > 0) {
            return false;
        }
        if (this.indeterminateAnimationType != null && this.indeterminateAnimationType.length() > 0) {
            return false;
        }
        if (this.indicatorDirectionLinear != null && this.indicatorDirectionLinear.length() > 0) {
            return false;
        }
        if (this.itemRippleColor != null && this.itemRippleColor.length() > 0) {
            return false;
        }
        if (this.menu != null && this.menu.length() > 0) {
            return false;
        }
        if (this.itemBackground != null && this.itemBackground.length() > 0) {
            return false;
        }
        if (this.tabTextColor != null && this.tabTextColor.length() > 0) {
            return false;
        }
        if (this.tabIconTint != null && this.tabIconTint.length() > 0) {
            return false;
        }
        if (this.tabRippleColor != null && this.tabRippleColor.length() > 0) {
            return false;
        }
        if (this.tabIndicatorGravity != null && this.tabIndicatorGravity.length() > 0) {
            return false;
        }
        if (this.tabIndicatorFullWidth != null && this.tabIndicatorFullWidth.length() > 0) {
            return false;
        }
        if (this.tabInlineLabel != null && this.tabInlineLabel.length() > 0) {
            return false;
        }
        if (this.tabUnboundedRipple != null && this.tabUnboundedRipple.length() > 0) {
            return false;
        }
        if (this.tabBackground != null && this.tabBackground.length() > 0) {
            return false;
        }
        if (this.boxBackgroundColor != null && this.boxBackgroundColor.length() > 0) {
            return false;
        }
        if (this.boxCornerRadiusTopStart != null && this.boxCornerRadiusTopStart.length() > 0) {
            return false;
        }
        if (this.boxCornerRadiusTopEnd != null && this.boxCornerRadiusTopEnd.length() > 0) {
            return false;
        }
        if (this.boxCornerRadiusBottomStart != null && this.boxCornerRadiusBottomStart.length() > 0) {
            return false;
        }
        if (this.boxCornerRadiusBottomEnd != null && this.boxCornerRadiusBottomEnd.length() > 0) {
            return false;
        }
        if (this.hintEnabled != null && this.hintEnabled.length() > 0) {
            return false;
        }
        if (this.helperTextTextColor != null && this.helperTextTextColor.length() > 0) {
            return false;
        }
        if (this.errorEnabled != null && this.errorEnabled.length() > 0) {
            return false;
        }
        if (this.counterMaxLength != null && this.counterMaxLength.length() > 0) {
            return false;
        }
        if (this.endIconMode != null && this.endIconMode.length() > 0) {
            return false;
        }
        if (this.endIconTint != null && this.endIconTint.length() > 0) {
            return false;
        }
        if (this.startIconDrawable != null && this.startIconDrawable.length() > 0) {
            return false;
        }
        if (this.startIconTint != null && this.startIconTint.length() > 0) {
            return false;
        }
        if (this.prefixText != null && this.prefixText.length() > 0) {
            return false;
        }
        if (this.suffixText != null && this.suffixText.length() > 0) {
            return false;
        }
        if (this.placeholderText != null && this.placeholderText.length() > 0) {
            return false;
        }
        if (this.expandedHintEnabled != null && this.expandedHintEnabled.length() > 0) {
            return false;
        }
        if (this.navigationIcon != null && this.navigationIcon.length() > 0) {
            return false;
        }
        if (this.titleCentered != null && this.titleCentered.length() > 0) {
            return false;
        }
        if (this.subtitleCentered != null && this.subtitleCentered.length() > 0) {
            return false;
        }
        if (this.titleMarginStart != null && this.titleMarginStart.length() > 0) {
            return false;
        }
        if (this.useMaterialThemeColors != null && this.useMaterialThemeColors.length() > 0) {
            return false;
        }
        if (this.checkedState != null && this.checkedState.length() > 0) {
            return false;
        }
        if (this.errorShown != null && this.errorShown.length() > 0) {
            return false;
        }
        if (this.orientation != null && this.orientation.length() > 0) {
            return false;
        }
        if (this.spanCount != null && this.spanCount.length() > 0) {
            return false;
        }
        if (this.reverseLayout != null && this.reverseLayout.length() > 0) {
            return false;
        }
        if (this.clipToPadding != null && this.clipToPadding.length() > 0) {
            return false;
        }
        if (this.overScrollMode != null && this.overScrollMode.length() > 0) {
            return false;
        }
        if (this.scrollbars != null && this.scrollbars.length() > 0) {
            return false;
        }
        if (this.listitem != null && this.listitem.length() > 0) {
            return false;
        }
        if (this.lottie_rawRes != null && this.lottie_rawRes.length() > 0) {
            return false;
        }
        if (this.lottie_url != null && this.lottie_url.length() > 0) {
            return false;
        }
        if (this.lottie_repeatCount != null && this.lottie_repeatCount.length() > 0) {
            return false;
        }
        if (this.lottie_repeatMode != null && this.lottie_repeatMode.length() > 0) {
            return false;
        }
        if (this.lottie_progress != null && this.lottie_progress.length() > 0) {
            return false;
        }
        if (this.lottie_scale != null && this.lottie_scale.length() > 0) {
            return false;
        }
        if (this.lottie_colorFilter != null && this.lottie_colorFilter.length() > 0) {
            return false;
        }
        if (this.lottie_renderMode != null && this.lottie_renderMode.length() > 0) {
            return false;
        }
        if (this.fillViewport != null && this.fillViewport.length() > 0) {
            return false;
        }
        if (this.fadeScrollbars != null && this.fadeScrollbars.length() > 0) {
            return false;
        }
        if (this.clipChildren != null && this.clipChildren.length() > 0) {
            return false;
        }
        if (this.checkedButton != null && this.checkedButton.length() > 0) {
            return false;
        }
        if (this.singleSelection != null && this.singleSelection.length() > 0) {
            return false;
        }
        if (this.selectionRequired != null && this.selectionRequired.length() > 0) {
            return false;
        }
        if (this.singleLine != null && this.singleLine.length() > 0) {
            return false;
        }
        if (this.chipSpacing != null && this.chipSpacing.length() > 0) {
            return false;
        }
        if (this.chipSpacingHorizontal != null && this.chipSpacingHorizontal.length() > 0) {
            return false;
        }
        if (this.chipSpacingVertical != null && this.chipSpacingVertical.length() > 0) {
            return false;
        }
        if (this.appTint != null && this.appTint.length() > 0) {
            return false;
        }
        if (this.androidTint != null && this.androidTint.length() > 0) {
            return false;
        }
        if (this.civ_border_width != null && this.civ_border_width.length() > 0) {
            return false;
        }
        if (this.civ_border_color != null && this.civ_border_color.length() > 0) {
            return false;
        }
        if (this.civ_border_overlay != null && this.civ_border_overlay.length() > 0) {
            return false;
        }
        if (this.civ_circle_background_color != null && this.civ_circle_background_color.length() > 0) {
            return false;
        }
        if (this.shapeAppearanceOverlay != null && this.shapeAppearanceOverlay.length() > 0) {
            return false;
        }
        if (this.headerLayout != null && this.headerLayout.length() > 0) {
            return false;
        }
        if (this.itemShapeFillColor != null && this.itemShapeFillColor.length() > 0) {
            return false;
        }
        if (this.itemHorizontalPadding != null && this.itemHorizontalPadding.length() > 0) {
            return false;
        }
        if (this.itemIconPadding != null && this.itemIconPadding.length() > 0) {
            return false;
        }
        if (this.queryHint != null && this.queryHint.length() > 0) {
            return false;
        }
        if (this.iconifiedByDefault != null && this.iconifiedByDefault.length() > 0) {
            return false;
        }
        if (this.searchIcon != null && this.searchIcon.length() > 0) {
            return false;
        }
        if (this.defaultQueryHint != null && this.defaultQueryHint.length() > 0) {
            return false;
        }
        if (this.queryBackground != null && this.queryBackground.length() > 0) {
            return false;
        }
        if (this.expandedTitleTextColor != null && this.expandedTitleTextColor.length() > 0) {
            return false;
        }
        if (this.collapsedTitleTextColor != null && this.collapsedTitleTextColor.length() > 0) {
            return false;
        }
        if (this.contentScrim != null && this.contentScrim.length() > 0) {
            return false;
        }
        if (this.statusBarScrim != null && this.statusBarScrim.length() > 0) {
            return false;
        }
        if (this.expandedTitleGravity != null && this.expandedTitleGravity.length() > 0) {
            return false;
        }
        if (this.titleEnabled != null && this.titleEnabled.length() > 0) {
            return false;
        }
        if (this.scrimAnimationDuration != null && this.scrimAnimationDuration.length() > 0) {
            return false;
        }
        if (this.columnCount != null && this.columnCount.length() > 0) {
            return false;
        }
        if (this.rowCount != null && this.rowCount.length() > 0) {
            return false;
        }
        if (this.useDefaultMargins != null && this.useDefaultMargins.length() > 0) {
            return false;
        }
        if (this.alignmentMode != null && this.alignmentMode.length() > 0) {
            return false;
        }
        if (this.stretchColumns != null && this.stretchColumns.length() > 0) {
            return false;
        }
        if (this.shrinkColumns != null && this.shrinkColumns.length() > 0) {
            return false;
        }
        if (this.collapseColumns != null && this.collapseColumns.length() > 0) {
            return false;
        }
        if (this.fabAlignmentMode != null && this.fabAlignmentMode.length() > 0) {
            return false;
        }
        if (this.fabAnimationMode != null && this.fabAnimationMode.length() > 0) {
            return false;
        }
        if (this.hideOnScroll != null && this.hideOnScroll.length() > 0) {
            return false;
        }
        if (this.fabCradleMargin != null && this.fabCradleMargin.length() > 0) {
            return false;
        }
        if (this.fabCradleRoundedCornerRadius != null && this.fabCradleRoundedCornerRadius.length() > 0) {
            return false;
        }
        if (this.fabCradleVerticalOffset != null && this.fabCradleVerticalOffset.length() > 0) {
            return false;
        }
        if (this.datePickerMode != null && this.datePickerMode.length() > 0) {
            return false;
        }
        if (this.dial != null && this.dial.length() > 0) {
            return false;
        }
        if (this.hand_hour != null && this.hand_hour.length() > 0) {
            return false;
        }
        if (this.hand_minute != null && this.hand_minute.length() > 0) {
            return false;
        }
        if (this.disabledAlpha != null && this.disabledAlpha.length() > 0) {
            return false;
        }
        if (this.isIndicator != null && this.isIndicator.length() > 0) {
            return false;
        }
        if (this.minWidth != null && this.minWidth.length() > 0) {
            return false;
        }
        if (this.minHeight != null && this.minHeight.length() > 0) {
            return false;
        }
        if (this.contentDescription != null && this.contentDescription.length() > 0) {
            return false;
        }
        if (this.focusable != null && this.focusable.length() > 0) {
            return false;
        }
        if (this.visibility != null && this.visibility.length() > 0) {
            return false;
        }
        return true;
    }

    /** value of an attribute ("" when not set / unknown name) */
	public String get(String name) {
		{
			String _r = getAttr_p0(name);
			if (_r != null) return _r;
		}
		{
			String _r = getAttr_p1(name);
			if (_r != null) return _r;
		}
		{
			String _r = getAttr_p2(name);
			if (_r != null) return _r;
		}
		{
			String _r = getAttr_p3(name);
			if (_r != null) return _r;
		}
		{
			String _r = getAttr_p4(name);
			if (_r != null) return _r;
		}
		{
			String _r = getAttr_p5(name);
			if (_r != null) return _r;
		}
		// unknown name -> extras map
		try {
			if (this.extras != null && name != null) return this.extras.get(name);
		} catch (Throwable ignored) {
		}
		return null;
	}

	private String getAttr_p0(String name) {
		String v = null;
		switch (name) {
            case "app:cornerRadius":
                v = this.cornerRadius;
                return v;
            case "app:backgroundTint":
                v = this.backgroundTint;
                return v;
            case "app:strokeColor":
                v = this.strokeColor;
                return v;
            case "app:strokeWidth":
                v = this.strokeWidth;
                return v;
            case "app:chipBackgroundColor":
                v = this.chipBackgroundColor;
                return v;
            case "app:chipStrokeColor":
                v = this.chipStrokeColor;
                return v;
            case "app:chipCornerRadius":
                v = this.chipCornerRadius;
                return v;
            case "app:thumbTint":
                v = this.thumbTint;
                return v;
            case "app:trackTint":
                v = this.trackTint;
                return v;
            case "app:indicatorColor":
                v = this.indicatorColor;
                return v;
            case "app:trackColor":
                v = this.trackColor;
                return v;
            case "app:itemIconTint":
                v = this.itemIconTint;
                return v;
            case "app:itemTextColor":
                v = this.itemTextColor;
                return v;
            case "app:tabIndicatorColor":
                v = this.tabIndicatorColor;
                return v;
            case "android:elevation":
                v = this.elevation;
                return v;
            case "app:iconTint":
                v = this.iconTint;
                return v;
            case "app:rippleColor":
                v = this.rippleColor;
                return v;
            case "app:chipIconVisible":
                v = this.chipIconVisible;
                return v;
            case "app:closeIconVisible":
                v = this.closeIconVisible;
                return v;
            case "android:checkable":
                v = this.checkable;
                return v;
            case "app:buttonTint":
                v = this.buttonTint;
                return v;
            case "app:trackThickness":
                v = this.trackThickness;
                return v;
            case "app:indicatorSize":
                v = this.indicatorSize;
                return v;
            case "app:itemIconSize":
                v = this.itemIconSize;
                return v;
            case "app:labelVisibilityMode":
                v = this.labelVisibilityMode;
                return v;
            case "app:tabSelectedTextColor":
                v = this.tabSelectedTextColor;
                return v;
            case "app:tabMode":
                v = this.tabMode;
                return v;
            case "app:tabGravity":
                v = this.tabGravity;
                return v;
            case "app:tabIndicatorHeight":
                v = this.tabIndicatorHeight;
                return v;
            case "app:haloColor":
                v = this.haloColor;
                return v;
            case "app:boxStrokeColor":
                v = this.boxStrokeColor;
                return v;
            case "app:hintTextColor":
                v = this.hintTextColor;
                return v;
            case "app:boxBackgroundMode":
                v = this.boxBackgroundMode;
                return v;
            case "app:boxStrokeWidth":
                v = this.boxStrokeWidth;
                return v;
            case "app:helperText":
                v = this.helperText;
                return v;
            case "app:counterEnabled":
                v = this.counterEnabled;
                return v;
            case "app:title":
                v = this.title;
                return v;
            case "app:subtitle":
                v = this.subtitle;
                return v;
            case "app:titleTextColor":
                v = this.titleTextColor;
                return v;
            case "app:subtitleTextColor":
                v = this.subtitleTextColor;
                return v;
		default:
			return null;
		}
	}

	private String getAttr_p1(String name) {
		String v = null;
		switch (name) {
            case "app:navigationIconTint":
                v = this.navigationIconTint;
                return v;
            case "android:calendarViewShown":
                v = this.calendarViewShown;
                return v;
            case "android:spinnersShown":
                v = this.spinnersShown;
                return v;
            case "android:timePickerMode":
                v = this.timePickerMode;
                return v;
            case "android:format12Hour":
                v = this.format12Hour;
                return v;
            case "android:format24Hour":
                v = this.format24Hour;
                return v;
            case "android:timeZone":
                v = this.timeZone;
                return v;
            case "app:lottie_fileName":
                v = this.lottie_fileName;
                return v;
            case "app:lottie_autoPlay":
                v = this.lottie_autoPlay;
                return v;
            case "app:lottie_loop":
                v = this.lottie_loop;
                return v;
            case "app:lottie_speed":
                v = this.lottie_speed;
                return v;
            case "app:layoutManager":
                v = this.layoutManager;
                return v;
            case "android:nestedScrollingEnabled":
                v = this.nestedScrollingEnabled;
                return v;
            case "app:userInputEnabled":
                v = this.userInputEnabled;
                return v;
            case "app:cardBackgroundColor":
                v = this.cardBackgroundColor;
                return v;
            case "app:cardUseCompatPadding":
                v = this.cardUseCompatPadding;
                return v;
            case "app:cardPreventCornerOverlap":
                v = this.cardPreventCornerOverlap;
                return v;
            case "app:contentPadding":
                v = this.contentPadding;
                return v;
            case "app:checkedIconTint":
                v = this.checkedIconTint;
                return v;
            case "app:icon":
                v = this.icon;
                return v;
            case "app:iconGravity":
                v = this.iconGravity;
                return v;
            case "app:iconPadding":
                v = this.iconPadding;
                return v;
            case "app:iconSize":
                v = this.iconSize;
                return v;
            case "app:insetTop":
                v = this.insetTop;
                return v;
            case "app:insetBottom":
                v = this.insetBottom;
                return v;
            case "app:chipStrokeWidth":
                v = this.chipStrokeWidth;
                return v;
            case "app:chipMinHeight":
                v = this.chipMinHeight;
                return v;
            case "app:chipIcon":
                v = this.chipIcon;
                return v;
            case "app:chipIconTint":
                v = this.chipIconTint;
                return v;
            case "app:closeIcon":
                v = this.closeIcon;
                return v;
            case "app:closeIconTint":
                v = this.closeIconTint;
                return v;
            case "app:checkedIconVisible":
                v = this.checkedIconVisible;
                return v;
            case "app:showText":
                v = this.showText;
                return v;
            case "app:switchPadding":
                v = this.switchPadding;
                return v;
            case "android:textOn":
                v = this.textOn;
                return v;
            case "android:textOff":
                v = this.textOff;
                return v;
            case "app:thumbIcon":
                v = this.thumbIcon;
                return v;
            case "app:thumbIconTint":
                v = this.thumbIconTint;
                return v;
            case "app:trackDecorationTint":
                v = this.trackDecorationTint;
                return v;
            case "app:trackColorActive":
                v = this.trackColorActive;
                return v;
		default:
			return null;
		}
	}

	private String getAttr_p2(String name) {
		String v = null;
		switch (name) {
            case "app:trackColorInactive":
                v = this.trackColorInactive;
                return v;
            case "app:thumbColor":
                v = this.thumbColor;
                return v;
            case "app:tickColorActive":
                v = this.tickColorActive;
                return v;
            case "app:tickColorInactive":
                v = this.tickColorInactive;
                return v;
            case "app:trackHeight":
                v = this.trackHeight;
                return v;
            case "app:thumbRadius":
                v = this.thumbRadius;
                return v;
            case "app:haloRadius":
                v = this.haloRadius;
                return v;
            case "app:thumbElevation":
                v = this.thumbElevation;
                return v;
            case "android:stepSize":
                v = this.stepSize;
                return v;
            case "app:labelBehavior":
                v = this.labelBehavior;
                return v;
            case "app:tickVisible":
                v = this.tickVisible;
                return v;
            case "app:trackCornerRadius":
                v = this.trackCornerRadius;
                return v;
            case "app:showAnimationBehavior":
                v = this.showAnimationBehavior;
                return v;
            case "app:hideAnimationBehavior":
                v = this.hideAnimationBehavior;
                return v;
            case "app:indicatorInset":
                v = this.indicatorInset;
                return v;
            case "app:indicatorDirectionCircular":
                v = this.indicatorDirectionCircular;
                return v;
            case "app:indeterminateAnimationType":
                v = this.indeterminateAnimationType;
                return v;
            case "app:indicatorDirectionLinear":
                v = this.indicatorDirectionLinear;
                return v;
            case "app:itemRippleColor":
                v = this.itemRippleColor;
                return v;
            case "app:menu":
                v = this.menu;
                return v;
            case "app:itemBackground":
                v = this.itemBackground;
                return v;
            case "app:tabTextColor":
                v = this.tabTextColor;
                return v;
            case "app:tabIconTint":
                v = this.tabIconTint;
                return v;
            case "app:tabRippleColor":
                v = this.tabRippleColor;
                return v;
            case "app:tabIndicatorGravity":
                v = this.tabIndicatorGravity;
                return v;
            case "app:tabIndicatorFullWidth":
                v = this.tabIndicatorFullWidth;
                return v;
            case "app:tabInlineLabel":
                v = this.tabInlineLabel;
                return v;
            case "app:tabUnboundedRipple":
                v = this.tabUnboundedRipple;
                return v;
            case "app:tabBackground":
                v = this.tabBackground;
                return v;
            case "app:boxBackgroundColor":
                v = this.boxBackgroundColor;
                return v;
            case "app:boxCornerRadiusTopStart":
                v = this.boxCornerRadiusTopStart;
                return v;
            case "app:boxCornerRadiusTopEnd":
                v = this.boxCornerRadiusTopEnd;
                return v;
            case "app:boxCornerRadiusBottomStart":
                v = this.boxCornerRadiusBottomStart;
                return v;
            case "app:boxCornerRadiusBottomEnd":
                v = this.boxCornerRadiusBottomEnd;
                return v;
            case "app:hintEnabled":
                v = this.hintEnabled;
                return v;
            case "app:helperTextTextColor":
                v = this.helperTextTextColor;
                return v;
            case "app:errorEnabled":
                v = this.errorEnabled;
                return v;
            case "app:counterMaxLength":
                v = this.counterMaxLength;
                return v;
            case "app:endIconMode":
                v = this.endIconMode;
                return v;
            case "app:endIconTint":
                v = this.endIconTint;
                return v;
		default:
			return null;
		}
	}

	private String getAttr_p3(String name) {
		String v = null;
		switch (name) {
            case "app:startIconDrawable":
                v = this.startIconDrawable;
                return v;
            case "app:startIconTint":
                v = this.startIconTint;
                return v;
            case "app:prefixText":
                v = this.prefixText;
                return v;
            case "app:suffixText":
                v = this.suffixText;
                return v;
            case "app:placeholderText":
                v = this.placeholderText;
                return v;
            case "app:expandedHintEnabled":
                v = this.expandedHintEnabled;
                return v;
            case "app:navigationIcon":
                v = this.navigationIcon;
                return v;
            case "app:titleCentered":
                v = this.titleCentered;
                return v;
            case "app:subtitleCentered":
                v = this.subtitleCentered;
                return v;
            case "app:titleMarginStart":
                v = this.titleMarginStart;
                return v;
            case "app:useMaterialThemeColors":
                v = this.useMaterialThemeColors;
                return v;
            case "app:checkedState":
                v = this.checkedState;
                return v;
            case "app:errorShown":
                v = this.errorShown;
                return v;
            case "android:orientation":
                v = this.orientation;
                return v;
            case "app:spanCount":
                v = this.spanCount;
                return v;
            case "app:reverseLayout":
                v = this.reverseLayout;
                return v;
            case "android:clipToPadding":
                v = this.clipToPadding;
                return v;
            case "android:overScrollMode":
                v = this.overScrollMode;
                return v;
            case "android:scrollbars":
                v = this.scrollbars;
                return v;
            case "tools:listitem":
                v = this.listitem;
                return v;
            case "app:lottie_rawRes":
                v = this.lottie_rawRes;
                return v;
            case "app:lottie_url":
                v = this.lottie_url;
                return v;
            case "app:lottie_repeatCount":
                v = this.lottie_repeatCount;
                return v;
            case "app:lottie_repeatMode":
                v = this.lottie_repeatMode;
                return v;
            case "app:lottie_progress":
                v = this.lottie_progress;
                return v;
            case "app:lottie_scale":
                v = this.lottie_scale;
                return v;
            case "app:lottie_colorFilter":
                v = this.lottie_colorFilter;
                return v;
            case "app:lottie_renderMode":
                v = this.lottie_renderMode;
                return v;
            case "android:fillViewport":
                v = this.fillViewport;
                return v;
            case "android:fadeScrollbars":
                v = this.fadeScrollbars;
                return v;
            case "android:clipChildren":
                v = this.clipChildren;
                return v;
            case "android:checkedButton":
                v = this.checkedButton;
                return v;
            case "app:singleSelection":
                v = this.singleSelection;
                return v;
            case "app:selectionRequired":
                v = this.selectionRequired;
                return v;
            case "app:singleLine":
                v = this.singleLine;
                return v;
            case "app:chipSpacing":
                v = this.chipSpacing;
                return v;
            case "app:chipSpacingHorizontal":
                v = this.chipSpacingHorizontal;
                return v;
            case "app:chipSpacingVertical":
                v = this.chipSpacingVertical;
                return v;
            case "app:tint":
                v = this.appTint;
                return v;
            case "android:tint":
                v = this.androidTint;
                return v;
		default:
			return null;
		}
	}

	private String getAttr_p4(String name) {
		String v = null;
		switch (name) {
            case "app:civ_border_width":
                v = this.civ_border_width;
                return v;
            case "app:civ_border_color":
                v = this.civ_border_color;
                return v;
            case "app:civ_border_overlay":
                v = this.civ_border_overlay;
                return v;
            case "app:civ_circle_background_color":
                v = this.civ_circle_background_color;
                return v;
            case "app:shapeAppearanceOverlay":
                v = this.shapeAppearanceOverlay;
                return v;
            case "app:headerLayout":
                v = this.headerLayout;
                return v;
            case "app:itemShapeFillColor":
                v = this.itemShapeFillColor;
                return v;
            case "app:itemHorizontalPadding":
                v = this.itemHorizontalPadding;
                return v;
            case "app:itemIconPadding":
                v = this.itemIconPadding;
                return v;
            case "app:queryHint":
                v = this.queryHint;
                return v;
            case "app:iconifiedByDefault":
                v = this.iconifiedByDefault;
                return v;
            case "app:searchIcon":
                v = this.searchIcon;
                return v;
            case "app:defaultQueryHint":
                v = this.defaultQueryHint;
                return v;
            case "app:queryBackground":
                v = this.queryBackground;
                return v;
            case "app:expandedTitleTextColor":
                v = this.expandedTitleTextColor;
                return v;
            case "app:collapsedTitleTextColor":
                v = this.collapsedTitleTextColor;
                return v;
            case "app:contentScrim":
                v = this.contentScrim;
                return v;
            case "app:statusBarScrim":
                v = this.statusBarScrim;
                return v;
            case "app:expandedTitleGravity":
                v = this.expandedTitleGravity;
                return v;
            case "app:titleEnabled":
                v = this.titleEnabled;
                return v;
            case "app:scrimAnimationDuration":
                v = this.scrimAnimationDuration;
                return v;
            case "android:columnCount":
                v = this.columnCount;
                return v;
            case "android:rowCount":
                v = this.rowCount;
                return v;
            case "android:useDefaultMargins":
                v = this.useDefaultMargins;
                return v;
            case "android:alignmentMode":
                v = this.alignmentMode;
                return v;
            case "android:stretchColumns":
                v = this.stretchColumns;
                return v;
            case "android:shrinkColumns":
                v = this.shrinkColumns;
                return v;
            case "android:collapseColumns":
                v = this.collapseColumns;
                return v;
            case "app:fabAlignmentMode":
                v = this.fabAlignmentMode;
                return v;
            case "app:fabAnimationMode":
                v = this.fabAnimationMode;
                return v;
            case "app:hideOnScroll":
                v = this.hideOnScroll;
                return v;
            case "app:fabCradleMargin":
                v = this.fabCradleMargin;
                return v;
            case "app:fabCradleRoundedCornerRadius":
                v = this.fabCradleRoundedCornerRadius;
                return v;
            case "app:fabCradleVerticalOffset":
                v = this.fabCradleVerticalOffset;
                return v;
            case "android:datePickerMode":
                v = this.datePickerMode;
                return v;
            case "android:dial":
                v = this.dial;
                return v;
            case "android:hand_hour":
                v = this.hand_hour;
                return v;
            case "android:hand_minute":
                v = this.hand_minute;
                return v;
            case "android:disabledAlpha":
                v = this.disabledAlpha;
                return v;
            case "android:isIndicator":
                v = this.isIndicator;
                return v;
		default:
			return null;
		}
	}

	private String getAttr_p5(String name) {
		String v = null;
		switch (name) {
            case "android:minWidth":
                v = this.minWidth;
                return v;
            case "android:minHeight":
                v = this.minHeight;
                return v;
            case "android:contentDescription":
                v = this.contentDescription;
                return v;
            case "android:focusable":
                v = this.focusable;
                return v;
            case "android:visibility":
                v = this.visibility;
                return v;
            case "android:numColumns":
                v = this.numColumns;
                return v;
            case "android:columnWidth":
                v = this.columnWidth;
                return v;
            case "android:horizontalSpacing":
                v = this.horizontalSpacing;
                return v;
            case "android:verticalSpacing":
                v = this.verticalSpacing;
                return v;
            case "android:stretchMode":
                v = this.stretchMode;
                return v;
            case "android:completionThreshold":
                v = this.completionThreshold;
                return v;
            case "android:dropDownWidth":
                v = this.dropDownWidth;
                return v;
            case "app:buttonSize":
                v = this.buttonSize;
                return v;
            case "app:colorScheme":
                v = this.colorScheme;
                return v;
            case "app:checkedIcon":
                v = this.checkedIcon;
                return v;
            case "app:chipIconSize":
                v = this.chipIconSize;
                return v;
            default:
                return v;
		}
	}


    /** sets an attribute; empty value clears it. Returns false for an unknown name. */
	public boolean set(String name, String value) {
		if (setAttr_p0(name, value)) return true;
		if (setAttr_p1(name, value)) return true;
		if (setAttr_p2(name, value)) return true;
		if (setAttr_p3(name, value)) return true;
		if (setAttr_p4(name, value)) return true;
		if (setAttr_p5(name, value)) return true;
		// unknown attribute name -> extras map (kuch bhi drop na ho)
		try {
			if (name != null && name.length() > 0) {
				if (this.extras == null) this.extras = new java.util.HashMap<String, String>();
				if (value == null || value.length() == 0) {
					this.extras.remove(name);
				} else {
					this.extras.put(name, value);
				}
				return true;
			}
		} catch (Throwable ignored) {
		}
		return false;
	}

	private boolean setAttr_p0(String name, String value) {
		String v = value;
		switch (name) {
            case "app:cornerRadius":
                this.cornerRadius = v;
                return true;
            case "app:backgroundTint":
                this.backgroundTint = v;
                return true;
            case "app:strokeColor":
                this.strokeColor = v;
                return true;
            case "app:strokeWidth":
                this.strokeWidth = v;
                return true;
            case "app:chipBackgroundColor":
                this.chipBackgroundColor = v;
                return true;
            case "app:chipStrokeColor":
                this.chipStrokeColor = v;
                return true;
            case "app:chipCornerRadius":
                this.chipCornerRadius = v;
                return true;
            case "app:thumbTint":
                this.thumbTint = v;
                return true;
            case "app:trackTint":
                this.trackTint = v;
                return true;
            case "app:indicatorColor":
                this.indicatorColor = v;
                return true;
            case "app:trackColor":
                this.trackColor = v;
                return true;
            case "app:itemIconTint":
                this.itemIconTint = v;
                return true;
            case "app:itemTextColor":
                this.itemTextColor = v;
                return true;
            case "app:tabIndicatorColor":
                this.tabIndicatorColor = v;
                return true;
            case "android:elevation":
                this.elevation = v;
                return true;
            case "app:iconTint":
                this.iconTint = v;
                return true;
            case "app:rippleColor":
                this.rippleColor = v;
                return true;
            case "app:chipIconVisible":
                this.chipIconVisible = v;
                return true;
            case "app:closeIconVisible":
                this.closeIconVisible = v;
                return true;
            case "android:checkable":
                this.checkable = v;
                return true;
            case "app:buttonTint":
                this.buttonTint = v;
                return true;
            case "app:trackThickness":
                this.trackThickness = v;
                return true;
            case "app:indicatorSize":
                this.indicatorSize = v;
                return true;
            case "app:itemIconSize":
                this.itemIconSize = v;
                return true;
            case "app:labelVisibilityMode":
                this.labelVisibilityMode = v;
                return true;
            case "app:tabSelectedTextColor":
                this.tabSelectedTextColor = v;
                return true;
            case "app:tabMode":
                this.tabMode = v;
                return true;
            case "app:tabGravity":
                this.tabGravity = v;
                return true;
            case "app:tabIndicatorHeight":
                this.tabIndicatorHeight = v;
                return true;
            case "app:haloColor":
                this.haloColor = v;
                return true;
            case "app:boxStrokeColor":
                this.boxStrokeColor = v;
                return true;
            case "app:hintTextColor":
                this.hintTextColor = v;
                return true;
            case "app:boxBackgroundMode":
                this.boxBackgroundMode = v;
                return true;
            case "app:boxStrokeWidth":
                this.boxStrokeWidth = v;
                return true;
            case "app:helperText":
                this.helperText = v;
                return true;
            case "app:counterEnabled":
                this.counterEnabled = v;
                return true;
            case "app:title":
                this.title = v;
                return true;
            case "app:subtitle":
                this.subtitle = v;
                return true;
            case "app:titleTextColor":
                this.titleTextColor = v;
                return true;
            case "app:subtitleTextColor":
                this.subtitleTextColor = v;
                return true;
		default:
			return false;
		}
	}

	private boolean setAttr_p1(String name, String value) {
		String v = value;
		switch (name) {
            case "app:navigationIconTint":
                this.navigationIconTint = v;
                return true;
            case "android:calendarViewShown":
                this.calendarViewShown = v;
                return true;
            case "android:spinnersShown":
                this.spinnersShown = v;
                return true;
            case "android:timePickerMode":
                this.timePickerMode = v;
                return true;
            case "android:format12Hour":
                this.format12Hour = v;
                return true;
            case "android:format24Hour":
                this.format24Hour = v;
                return true;
            case "android:timeZone":
                this.timeZone = v;
                return true;
            case "app:lottie_fileName":
                this.lottie_fileName = v;
                return true;
            case "app:lottie_autoPlay":
                this.lottie_autoPlay = v;
                return true;
            case "app:lottie_loop":
                this.lottie_loop = v;
                return true;
            case "app:lottie_speed":
                this.lottie_speed = v;
                return true;
            case "app:layoutManager":
                this.layoutManager = v;
                return true;
            case "android:nestedScrollingEnabled":
                this.nestedScrollingEnabled = v;
                return true;
            case "app:userInputEnabled":
                this.userInputEnabled = v;
                return true;
            case "app:cardBackgroundColor":
                this.cardBackgroundColor = v;
                return true;
            case "app:cardUseCompatPadding":
                this.cardUseCompatPadding = v;
                return true;
            case "app:cardPreventCornerOverlap":
                this.cardPreventCornerOverlap = v;
                return true;
            case "app:contentPadding":
                this.contentPadding = v;
                return true;
            case "app:checkedIconTint":
                this.checkedIconTint = v;
                return true;
            case "app:icon":
                this.icon = v;
                return true;
            case "app:iconGravity":
                this.iconGravity = v;
                return true;
            case "app:iconPadding":
                this.iconPadding = v;
                return true;
            case "app:iconSize":
                this.iconSize = v;
                return true;
            case "app:insetTop":
                this.insetTop = v;
                return true;
            case "app:insetBottom":
                this.insetBottom = v;
                return true;
            case "app:chipStrokeWidth":
                this.chipStrokeWidth = v;
                return true;
            case "app:chipMinHeight":
                this.chipMinHeight = v;
                return true;
            case "app:chipIcon":
                this.chipIcon = v;
                return true;
            case "app:chipIconTint":
                this.chipIconTint = v;
                return true;
            case "app:closeIcon":
                this.closeIcon = v;
                return true;
            case "app:closeIconTint":
                this.closeIconTint = v;
                return true;
            case "app:checkedIconVisible":
                this.checkedIconVisible = v;
                return true;
            case "app:showText":
                this.showText = v;
                return true;
            case "app:switchPadding":
                this.switchPadding = v;
                return true;
            case "android:textOn":
                this.textOn = v;
                return true;
            case "android:textOff":
                this.textOff = v;
                return true;
            case "app:thumbIcon":
                this.thumbIcon = v;
                return true;
            case "app:thumbIconTint":
                this.thumbIconTint = v;
                return true;
            case "app:trackDecorationTint":
                this.trackDecorationTint = v;
                return true;
            case "app:trackColorActive":
                this.trackColorActive = v;
                return true;
		default:
			return false;
		}
	}

	private boolean setAttr_p2(String name, String value) {
		String v = value;
		switch (name) {
            case "app:trackColorInactive":
                this.trackColorInactive = v;
                return true;
            case "app:thumbColor":
                this.thumbColor = v;
                return true;
            case "app:tickColorActive":
                this.tickColorActive = v;
                return true;
            case "app:tickColorInactive":
                this.tickColorInactive = v;
                return true;
            case "app:trackHeight":
                this.trackHeight = v;
                return true;
            case "app:thumbRadius":
                this.thumbRadius = v;
                return true;
            case "app:haloRadius":
                this.haloRadius = v;
                return true;
            case "app:thumbElevation":
                this.thumbElevation = v;
                return true;
            case "android:stepSize":
                this.stepSize = v;
                return true;
            case "app:labelBehavior":
                this.labelBehavior = v;
                return true;
            case "app:tickVisible":
                this.tickVisible = v;
                return true;
            case "app:trackCornerRadius":
                this.trackCornerRadius = v;
                return true;
            case "app:showAnimationBehavior":
                this.showAnimationBehavior = v;
                return true;
            case "app:hideAnimationBehavior":
                this.hideAnimationBehavior = v;
                return true;
            case "app:indicatorInset":
                this.indicatorInset = v;
                return true;
            case "app:indicatorDirectionCircular":
                this.indicatorDirectionCircular = v;
                return true;
            case "app:indeterminateAnimationType":
                this.indeterminateAnimationType = v;
                return true;
            case "app:indicatorDirectionLinear":
                this.indicatorDirectionLinear = v;
                return true;
            case "app:itemRippleColor":
                this.itemRippleColor = v;
                return true;
            case "app:menu":
                this.menu = v;
                return true;
            case "app:itemBackground":
                this.itemBackground = v;
                return true;
            case "app:tabTextColor":
                this.tabTextColor = v;
                return true;
            case "app:tabIconTint":
                this.tabIconTint = v;
                return true;
            case "app:tabRippleColor":
                this.tabRippleColor = v;
                return true;
            case "app:tabIndicatorGravity":
                this.tabIndicatorGravity = v;
                return true;
            case "app:tabIndicatorFullWidth":
                this.tabIndicatorFullWidth = v;
                return true;
            case "app:tabInlineLabel":
                this.tabInlineLabel = v;
                return true;
            case "app:tabUnboundedRipple":
                this.tabUnboundedRipple = v;
                return true;
            case "app:tabBackground":
                this.tabBackground = v;
                return true;
            case "app:boxBackgroundColor":
                this.boxBackgroundColor = v;
                return true;
            case "app:boxCornerRadiusTopStart":
                this.boxCornerRadiusTopStart = v;
                return true;
            case "app:boxCornerRadiusTopEnd":
                this.boxCornerRadiusTopEnd = v;
                return true;
            case "app:boxCornerRadiusBottomStart":
                this.boxCornerRadiusBottomStart = v;
                return true;
            case "app:boxCornerRadiusBottomEnd":
                this.boxCornerRadiusBottomEnd = v;
                return true;
            case "app:hintEnabled":
                this.hintEnabled = v;
                return true;
            case "app:helperTextTextColor":
                this.helperTextTextColor = v;
                return true;
            case "app:errorEnabled":
                this.errorEnabled = v;
                return true;
            case "app:counterMaxLength":
                this.counterMaxLength = v;
                return true;
            case "app:endIconMode":
                this.endIconMode = v;
                return true;
            case "app:endIconTint":
                this.endIconTint = v;
                return true;
		default:
			return false;
		}
	}

	private boolean setAttr_p3(String name, String value) {
		String v = value;
		switch (name) {
            case "app:startIconDrawable":
                this.startIconDrawable = v;
                return true;
            case "app:startIconTint":
                this.startIconTint = v;
                return true;
            case "app:prefixText":
                this.prefixText = v;
                return true;
            case "app:suffixText":
                this.suffixText = v;
                return true;
            case "app:placeholderText":
                this.placeholderText = v;
                return true;
            case "app:expandedHintEnabled":
                this.expandedHintEnabled = v;
                return true;
            case "app:navigationIcon":
                this.navigationIcon = v;
                return true;
            case "app:titleCentered":
                this.titleCentered = v;
                return true;
            case "app:subtitleCentered":
                this.subtitleCentered = v;
                return true;
            case "app:titleMarginStart":
                this.titleMarginStart = v;
                return true;
            case "app:useMaterialThemeColors":
                this.useMaterialThemeColors = v;
                return true;
            case "app:checkedState":
                this.checkedState = v;
                return true;
            case "app:errorShown":
                this.errorShown = v;
                return true;
            case "android:orientation":
                this.orientation = v;
                return true;
            case "app:spanCount":
                this.spanCount = v;
                return true;
            case "app:reverseLayout":
                this.reverseLayout = v;
                return true;
            case "android:clipToPadding":
                this.clipToPadding = v;
                return true;
            case "android:overScrollMode":
                this.overScrollMode = v;
                return true;
            case "android:scrollbars":
                this.scrollbars = v;
                return true;
            case "tools:listitem":
                this.listitem = v;
                return true;
            case "app:lottie_rawRes":
                this.lottie_rawRes = v;
                return true;
            case "app:lottie_url":
                this.lottie_url = v;
                return true;
            case "app:lottie_repeatCount":
                this.lottie_repeatCount = v;
                return true;
            case "app:lottie_repeatMode":
                this.lottie_repeatMode = v;
                return true;
            case "app:lottie_progress":
                this.lottie_progress = v;
                return true;
            case "app:lottie_scale":
                this.lottie_scale = v;
                return true;
            case "app:lottie_colorFilter":
                this.lottie_colorFilter = v;
                return true;
            case "app:lottie_renderMode":
                this.lottie_renderMode = v;
                return true;
            case "android:fillViewport":
                this.fillViewport = v;
                return true;
            case "android:fadeScrollbars":
                this.fadeScrollbars = v;
                return true;
            case "android:clipChildren":
                this.clipChildren = v;
                return true;
            case "android:checkedButton":
                this.checkedButton = v;
                return true;
            case "app:singleSelection":
                this.singleSelection = v;
                return true;
            case "app:selectionRequired":
                this.selectionRequired = v;
                return true;
            case "app:singleLine":
                this.singleLine = v;
                return true;
            case "app:chipSpacing":
                this.chipSpacing = v;
                return true;
            case "app:chipSpacingHorizontal":
                this.chipSpacingHorizontal = v;
                return true;
            case "app:chipSpacingVertical":
                this.chipSpacingVertical = v;
                return true;
            case "app:tint":
                this.appTint = v;
                return true;
            case "android:tint":
                this.androidTint = v;
                return true;
		default:
			return false;
		}
	}

	private boolean setAttr_p4(String name, String value) {
		String v = value;
		switch (name) {
            case "app:civ_border_width":
                this.civ_border_width = v;
                return true;
            case "app:civ_border_color":
                this.civ_border_color = v;
                return true;
            case "app:civ_border_overlay":
                this.civ_border_overlay = v;
                return true;
            case "app:civ_circle_background_color":
                this.civ_circle_background_color = v;
                return true;
            case "app:shapeAppearanceOverlay":
                this.shapeAppearanceOverlay = v;
                return true;
            case "app:headerLayout":
                this.headerLayout = v;
                return true;
            case "app:itemShapeFillColor":
                this.itemShapeFillColor = v;
                return true;
            case "app:itemHorizontalPadding":
                this.itemHorizontalPadding = v;
                return true;
            case "app:itemIconPadding":
                this.itemIconPadding = v;
                return true;
            case "app:queryHint":
                this.queryHint = v;
                return true;
            case "app:iconifiedByDefault":
                this.iconifiedByDefault = v;
                return true;
            case "app:searchIcon":
                this.searchIcon = v;
                return true;
            case "app:defaultQueryHint":
                this.defaultQueryHint = v;
                return true;
            case "app:queryBackground":
                this.queryBackground = v;
                return true;
            case "app:expandedTitleTextColor":
                this.expandedTitleTextColor = v;
                return true;
            case "app:collapsedTitleTextColor":
                this.collapsedTitleTextColor = v;
                return true;
            case "app:contentScrim":
                this.contentScrim = v;
                return true;
            case "app:statusBarScrim":
                this.statusBarScrim = v;
                return true;
            case "app:expandedTitleGravity":
                this.expandedTitleGravity = v;
                return true;
            case "app:titleEnabled":
                this.titleEnabled = v;
                return true;
            case "app:scrimAnimationDuration":
                this.scrimAnimationDuration = v;
                return true;
            case "android:columnCount":
                this.columnCount = v;
                return true;
            case "android:rowCount":
                this.rowCount = v;
                return true;
            case "android:useDefaultMargins":
                this.useDefaultMargins = v;
                return true;
            case "android:alignmentMode":
                this.alignmentMode = v;
                return true;
            case "android:stretchColumns":
                this.stretchColumns = v;
                return true;
            case "android:shrinkColumns":
                this.shrinkColumns = v;
                return true;
            case "android:collapseColumns":
                this.collapseColumns = v;
                return true;
            case "app:fabAlignmentMode":
                this.fabAlignmentMode = v;
                return true;
            case "app:fabAnimationMode":
                this.fabAnimationMode = v;
                return true;
            case "app:hideOnScroll":
                this.hideOnScroll = v;
                return true;
            case "app:fabCradleMargin":
                this.fabCradleMargin = v;
                return true;
            case "app:fabCradleRoundedCornerRadius":
                this.fabCradleRoundedCornerRadius = v;
                return true;
            case "app:fabCradleVerticalOffset":
                this.fabCradleVerticalOffset = v;
                return true;
            case "android:datePickerMode":
                this.datePickerMode = v;
                return true;
            case "android:dial":
                this.dial = v;
                return true;
            case "android:hand_hour":
                this.hand_hour = v;
                return true;
            case "android:hand_minute":
                this.hand_minute = v;
                return true;
            case "android:disabledAlpha":
                this.disabledAlpha = v;
                return true;
            case "android:isIndicator":
                this.isIndicator = v;
                return true;
		default:
			return false;
		}
	}

	private boolean setAttr_p5(String name, String value) {
		String v = value;
		switch (name) {
            case "android:minWidth":
                this.minWidth = v;
                return true;
            case "android:minHeight":
                this.minHeight = v;
                return true;
            case "android:contentDescription":
                this.contentDescription = v;
                return true;
            case "android:focusable":
                this.focusable = v;
                return true;
            case "android:visibility":
                this.visibility = v;
                return true;
            case "android:numColumns":
                this.numColumns = v;
                return true;
            case "android:columnWidth":
                this.columnWidth = v;
                return true;
            case "android:horizontalSpacing":
                this.horizontalSpacing = v;
                return true;
            case "android:verticalSpacing":
                this.verticalSpacing = v;
                return true;
            case "android:stretchMode":
                this.stretchMode = v;
                return true;
            case "android:completionThreshold":
                this.completionThreshold = v;
                return true;
            case "android:dropDownWidth":
                this.dropDownWidth = v;
                return true;
            case "app:buttonSize":
                this.buttonSize = v;
                return true;
            case "app:colorScheme":
                this.colorScheme = v;
                return true;
            case "app:checkedIcon":
                this.checkedIcon = v;
                return true;
            case "app:chipIconSize":
                this.chipIconSize = v;
                return true;
            default:
                return false;
		}
	}

}
