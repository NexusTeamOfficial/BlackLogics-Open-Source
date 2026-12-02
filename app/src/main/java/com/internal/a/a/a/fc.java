package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

import com.android.sdklib.internal.project.ProjectProperties;

public class fc {

    public static final String[] f132a = {"Intent", "SharedPreferences", "Calendar", "Vibrator", "Timer", "SoundPool", "MediaPlayer", "Dialog", "ObjectAnimator", "Firebase DB", "Interstitial Ad", "Firebase Storage", "Camera", "FilePicker", "RequestNetwork", "TextToSpeech", "SpeechToText", "BluetoothConnect", "LocationManager"};
    public static final String[] b = {"abstract", "boolean", "break", "byte", "case", "catch", "char", "class", "const", "continue", "default", "do", "double", "else", "extends", "final", "finally", "float", "for", "goto", "if", "implements", "import", "instanceof", "int", "interface", "long", "native", "new", "null", ProjectProperties.PROPERTY_PACKAGE, "private", "protected", "public", "return", "short", "static", "super", "switch", "synchronized", "this", "throw", "throws", "transient", "try", "void", "volatile", "while", "Activity", "View", "EditText", "onCreate", "onClick", "LinearLayout", "TextView", "ImageView", "Button", "ArrayList", "String", "Intent", "SharedPreferences", "Calendar", "true", "false", "none", "SeekBar", "Switch", "root", "R", "CalendarView", "gyroscope", "FirebaseDatabase", "DatabaseReference", "FirebaseStorage", "StorageReference", "File", "AdView", "RequestNetwork", "NetworkRequest", "RequestNetworkController", "ProgressBar", "TextToSpeech", "SpeechRecognizer", "BluetoothConnect", "BluetoothController", "GoogleMapController", "MapView", "GoogleMap", "LocationListener", "LocationManager"};
    public static final String[] c = {"ACTION_DIAL", "ACTION_CALL", "ACTION_VIEW"};
    public static final String[] d = {"SINGLE_TOP", "CLEAR_TOP"};
    public static final String[] e = {"YEAR", "MONTH", "DAY_OF_MONTH", "HOUR", "MINUTE", "SECOND"};
    public static final String[] f = {"MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"};
    public static final String[] g = {"VISIBLE", "INVISIBLE", "GONE"};
    public static final String[] h = {"LOAD_DEFAULT", "LOAD_CACHE_ELSE_NETWORK", "LOAD_NO_CACHE", "LOAD_CACHE_ONLY"};
    public static final String[] i = {"rotation", "translationX", "translationY", "alpha", "scaleX", "scaleY"};
    public static final String[] j = {"RESTART", "REVERSE"};
    public static final String[] k = {"Linear", "Accelerate", "Decelerate", "AccelerateDecelerate", "Bounce"};
    public static final String[] l = {"DIRECTORY_MUSIC", "DIRECTORY_PODCASTS", "DIRECTORY_RINGTONES", "DIRECTORY_ALARMS", "DIRECTORY_NOTIFICATIONS", "DIRECTORY_PICTURES", "DIRECTORY_MOVIES", "DIRECTORY_DOWNLOADS", "DIRECTORY_DCIM", "DIRECTORY_DOCUMENT"};
    public static final String[] m = {"onCreate", "setContentView", "initialize", "initializeLogic", "getRandom", "showMessage", "getDip", "getDisplayWidthPixels", "getDisplayHeightPixels"};
    public static final String[] n = {"GET", "POST", "PUT", "DELETE"};
    public static final String[] o = {"REQUEST_PARAM", "REQUEST_BODY"};
    public static final String[] p = {"GPS_PROVIDER", "NETWORK_PROVIDER"};
    public static final String[] q = {"MAP_TYPE_NONE", "MAP_TYPE_NORMAL", "MAP_TYPE_SATELLITE", "MAP_TYPE_TERRAIN", "MAP_TYPE_HYBRID"};
    public static final String[] r = {"HUE_RED", "HUE_ORANGE", "HUE_YELLOW", "HUE_GREEN", "HUE_CYAN", "HUE_AZURE", "HUE_BLUE", "HUE_VIOLET", "HUE_MAGENTA", "HUE_ROSE"};
    public static final String[] s = {"HORIZONTAL", "VERTICAL"};
    public static final String[] t = {"insert","add","replace","find-replace","find-replace-first","find-replace-all"};
    public static final String[] LayoutParam = {"MATCH_PARENT", "WRAP_CONTENT"};
    public static String[] a() { return c; }
    public static String[] b() { return d; }
    public static final String[] c() { return m; }
    public static String[] commandMenu() { return t; }

    // ---- fixed value menus used by the Material 3 blocks ----
    public static final String[] progressStyle = {"STYLE_SPINNER", "STYLE_HORIZONTAL"};
    public static final String[] scaleType = {"CENTER", "CENTER_CROP", "CENTER_INSIDE", "FIT_CENTER", "FIT_END", "FIT_START", "FIT_XY", "MATRIX"};
    public static final String[] inputType = {"text", "number", "numberDecimal", "phone", "textPassword", "textEmailAddress", "textMultiLine", "textUri"};
    public static final String[] orientation = {"HORIZONTAL", "VERTICAL"};
    public static final String[] textStyle = {"NORMAL", "BOLD", "ITALIC", "BOLD_ITALIC"};
    public static final String[] labelVisibility = {"LABEL_VISIBILITY_AUTO", "LABEL_VISIBILITY_SELECTED", "LABEL_VISIBILITY_LABELED", "LABEL_VISIBILITY_UNLABELED"};
    public static final String[] tabMode = {"MODE_SCROLLABLE", "MODE_FIXED", "MODE_AUTO"};
    public static final String[] tabGravity = {"GRAVITY_FILL", "GRAVITY_CENTER", "GRAVITY_START"};
    public static final String[] boxBackground = {"MODE_NONE", "MODE_FILLED", "MODE_OUTLINE"};
    public static final String[] fabAlignment = {"MODE_END", "MODE_CENTER"};

    /** name -> values, so a spec token like %m.progressstyle resolves without extra code. */
    public static String[] menuValues(String name) {
        if (name == null) return null;
        String n = name.toLowerCase().replace(" ", "").trim();
        if (n.equals("progressstyle")) return progressStyle;
        if (n.equals("scaletype")) return scaleType;
        if (n.equals("inputtype")) return inputType;
        if (n.equals("orientation")) return orientation;
        if (n.equals("textstyle")) return textStyle;
        if (n.equals("labelvisibility") || n.equals("labelvisibilitymode")) return labelVisibility;
        if (n.equals("tabmode")) return tabMode;
        if (n.equals("tabgravity")) return tabGravity;
        if (n.equals("boxbackground") || n.equals("boxbackgroundmode")) return boxBackground;
        if (n.equals("fabalignment") || n.equals("fabalignmentmode")) return fabAlignment;
        if (n.equals("visible") || n.equals("visibility")) return g;
        if (n.equals("gravity")) return g;
        if (n.equals("method")) return n.equals("method") ? n_() : null;
        return null;
    }

    private static String[] n_() { return n; }
}
