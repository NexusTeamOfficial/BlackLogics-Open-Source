package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

public class hc {
    
    private String f251a;
    private String[] b = null;
    
    public hc(String str) {
        this.f251a = str;
        e();
    }
    
    private void e() {
        String v0 = "";
        String v1 = this.f251a;
        switch (v1) {
            case "boolean":
            v0 = "Var.boolean";
            break;
            case "double":
            v0 = "Var.double";
            break;
            case "String":
            v0 = "Var.String";
            break;
            case "Map":
            v0 = "Var.Map";
            break;
            case "ListInt":
            v0 = "List.ListInt";
            break;
            case "ListString":
            v0 = "List.ListString";
            break;
            case "ListMap":
            v0 = "List.ListMap";
            break;
            case "List":
            v0 = "List";
            break;
            case "View":
            v0 = "View";
            break;
            case "TextView":
            v0 = "View.Clickable.TextView";
            break;
            case "Button":
            v0 = "View.Clickable.TextView.Button";
            break;
            case "EditText":
            v0 = "View.Clickable.TextView.EditText";
            break;
            case "ImageView":
            v0 = "View.Clickable.ImageView";
            break;
            case "CheckBox":
            v0 = "View.Clickable.TextView.Button.CompoundButton.CheckBox";
            break;
            case "Spinner":
            v0 = "View.AdapterView.AbsSpinner.Spinner";
            break;
            case "ListView":
            v0 = "View.AdapterView.AbsListView.ListView";
            break;
            case "WebView":
            v0 = "View.AbsoluteLayout.WebView";
            break;
            case "Switch":
            v0 = "View.Clickable.TextView.Button.CompoundButton.Switch";
            break;
            case "SeekBar":
            v0 = "View.SeekBar";
            break;
            case "CalendarView":
            v0 = "View.FrameLayout.CalendarView";
            break;
            case "AdView":
            v0 = "View.AdView";
            break;
            case "MapView":
            v0 = "View.MapView";
            break;
            case "FloatingActionButton":
            v0 = "View.Clickable.FloatingActionButton";
            break;
            case "LinearLayout":
            v0 = "View.Clickable.ViewGroup.LinearLayout";
            break;
            case "RelativeLayout":
            v0 = "View.Clickable.ViewGroup.RelativeLayout";
            break;
            case "ScrollView":
            v0 = "View.ViewGroup.FrameLayout.ScrollView";
            break;
            case "HorizontalScrollView":
            v0 = "View.ViewGroup.FrameLayout.HorizontalScrollView";
            break;
            case "Intent":
            v0 = "Component.Intent";
            break;
            case "SharedPreferences":
            v0 = "Component.SharedPreferences";
            break;
            case "Calendar":
            v0 = "Component.Calendar";
            break;
            case "Vibrator":
            v0 = "Component.Vibrator";
            break;
            case "Timer":
            v0 = "Component.Timer";
            break;
            case "Dialog":
            v0 = "Component.Dialog";
            break;
            case "MediaPlayer":
            v0 = "Component.MediaPlayer";
            break;
            case "SoundPool":
            v0 = "Component.SoundPool";
            break;
            case "ObjectAnimator":
            v0 = "Component.ObjectAnimator";
            break;
            case "FirebaseDB":
            v0 = "Component.FirebaseDB";
            break;
            case "FirebaseAuth":
            v0 = "Component.FirebaseAuth";
            break;
            case "Gyroscope":
            v0 = "Component.Gyroscope";
            break;
            case "FirebaseStorage":
            v0 = "Component.FirebaseStorage";
            break;
            case "Camera":
            v0 = "Component.Camera";
            break;
            case "FilePicker":
            v0 = "Component.FilePicker";
            break;
            case "RequestNetwork":
            v0 = "Component.RequestNetwork";
            break;
            case "ProgressBar":
            v0 = "View.SeekBar.ProgressBar";
            break;
            case "TextToSpeech":
            v0 = "Component.TextToSpeech";
            break;
            case "SpeechToText":
            v0 = "Component.SpeechToText";
            break;
            case "BluetoothConnect":
            v0 = "Component.BluetoothConnect";
            break;
            case "LocationManager":
            v0 = "Component.LocationManager";
            break;
            case "FragmentAdapter":
            v0 = "Component.FragmentAdapter";
            break;
            case "Handler":
            v0 = "Component.Handler";
            break;
            case "Clipboard":
            v0 = "Component.Clipboard";
            break;
            case "InterstitialAd":
            v0 = "Component.InterstitialAd";
            break;
            case "RewardedVideoAd":
            v0 = "Component.RewardedVideoAd";
            break;
            case "ProgressDialog":
            v0 = "Component.ProgressDialog";
            break;
            case "DatePickerDialog":
            v0 = "Component.DatePickerDialog";
            break;
            case "TimePickerDialog":
            v0 = "Component.TimePickerDialog";
            break;
            case "Notification":
            v0 = "Component.Notification";
            break;
            case "FirebasePhoneAuth":
            v0 = "Component.FirebasePhoneAuth";
            break;
            case "FirebaseCloudMessage":
            v0 = "Component.FirebaseCloudMessage";
            break;
            case "FirebaseGoogleLogin":
            v0 = "Component.FirebaseGoogleLogin";
            break;
            case "AsyncTask":
            v0 = "Component.AsyncTask";
            break;
            case "RadioButton":
            v0 = "View.Clickable.TextView.Button.CompoundButton.RadioButton";
            break;
            case "RadioGroup":
            v0 = "View.Clickable.ViewGroup.LinearLayout.RadioGroup";
            break;
            case "VideoView":
            v0 = "View.Clickable.VideoView";
            break;
            case "MaterialButton":
            v0 = "View.Clickable.TextView.Button.MaterialButton";
            break;
            case "MaterialCardView":
            v0 = "View.Clickable.ViewGroup.FrameLayout.CardView.MaterialCardView";
            break;
            case "TextInputLayout":
            v0 = "View.ViewGroup.FrameLayout.TextInputLayout";
            break;
            case "TextInputEditText":
            v0 = "View.Clickable.TextView.EditText.TextInputEditText";
            break;
            case "Chip":
            v0 = "View.Clickable.TextView.Button.CompoundButton.Chip";
            break;
            case "FilterChip":
            v0 = "View.Clickable.TextView.Button.CompoundButton.Chip.FilterChip";
            break;
            case "InputChip":
            v0 = "View.Clickable.TextView.Button.CompoundButton.Chip.InputChip";
            break;
            case "BottomNavigationView":
            v0 = "View.BottomNavigationView";
            break;
            case "TabLayout":
            v0 = "View.TabLayout";
            break;
            case "MaterialSwitch":
            v0 = "View.Clickable.TextView.Button.CompoundButton.MaterialSwitch";
            break;
            case "SwitchMaterial":
            v0 = "View.Clickable.TextView.Button.CompoundButton.SwitchMaterial";
            break;
            case "Slider":
            v0 = "View.Slider";
            break;

            case "ExtendedFloatingActionButton":
            v0 = "View.Clickable.TextView.Button";
            break;
            case "MaterialButtonToggleGroup":
            v0 = "View.ViewGroup";
            break;
            case "SegmentedButton":
            v0 = "View.ViewGroup";
            break;
            case "LinearProgressIndicator":
            v0 = "View.ProgressBar";
            break;
            case "CircularProgressIndicator":
            v0 = "View.ProgressBar";
            break;
            case "ContentLoadingProgressBar":
            v0 = "View.ProgressBar";
            break;
            case "MaterialToolbar":
            v0 = "View.ViewGroup";
            break;
            case "AppBarLayout":
            v0 = "View.ViewGroup";
            break;
            case "BottomAppBar":
            v0 = "View.ViewGroup";
            break;
            case "NavigationView":
            v0 = "View.ViewGroup";
            break;
            case "DrawerLayout":
            v0 = "View.ViewGroup";
            break;
            case "NavigationRailView":
            v0 = "View.ViewGroup";
            break;
            case "MaterialCheckBox":
            v0 = "View.Clickable.TextView.Button.CompoundButton.CheckBox";
            break;
            case "MaterialRadioButton":
            v0 = "View.Clickable.TextView.Button.CompoundButton.RadioButton";
            break;
            case "ChipGroup":
            v0 = "View.ViewGroup";
            break;
            case "RangeSlider":
            v0 = "View.Slider";
            break;
            case "MaterialAutoCompleteTextView":
            v0 = "View.Clickable.TextView.EditText.AutoCompleteTextView";
            break;
            case "SearchView":
            v0 = "View.ViewGroup";
            break;
            case "ShapeableImageView":
            v0 = "View.Clickable.ImageView";
            break;
            case "MaterialDivider":
            v0 = "View";
            break;
            case "AppCompatButton":
            v0 = "View.Clickable.TextView.Button";
            break;
            case "AppCompatTextView":
            v0 = "View.Clickable.TextView";
            break;
            case "AppCompatEditText":
            v0 = "View.Clickable.TextView.EditText";
            break;
            case "AppCompatImageView":
            v0 = "View.Clickable.ImageView";
            break;
            case "AppCompatImageButton":
            v0 = "View.Clickable.ImageView";
            break;
            case "AppCompatCheckBox":
            v0 = "View.Clickable.TextView.Button.CompoundButton.CheckBox";
            break;
            case "AppCompatRadioButton":
            v0 = "View.Clickable.TextView.Button.CompoundButton.RadioButton";
            break;
            case "AppCompatAutoCompleteTextView":
            v0 = "View.Clickable.TextView.EditText.AutoCompleteTextView";
            break;
            case "AppCompatMultiAutoCompleteTextView":
            v0 = "View.Clickable.TextView.EditText.AutoCompleteTextView";
            break;
            case "AppCompatSpinner":
            v0 = "View.Clickable.Spinner";
            break;
            case "AppCompatSeekBar":
            v0 = "View.ProgressBar.SeekBar";
            break;
            case "AppCompatRatingBar":
            v0 = "View.ProgressBar.RatingBar";
            break;
            case "AppCompatToggleButton":
            v0 = "View.Clickable.TextView.Button.CompoundButton.ToggleButton";
            break;
            case "AppCompatCheckedTextView":
            v0 = "View.Clickable.TextView.CheckedTextView";
            break;
            case "SwitchCompat":
            v0 = "View.Clickable.TextView.Button.CompoundButton.Switch";
            break;
            case "Toolbar":
            v0 = "View.ViewGroup";
            break;
            case "LinearLayoutCompat":
            v0 = "View.ViewGroup";
            break;
            case "NestedScrollView":
            v0 = "View.ViewGroup";
            break;
            case "CoordinatorLayout":
            v0 = "View.ViewGroup";
            break;
            case "ViewPager2":
            v0 = "View.ViewGroup";
            break;
            case "MaterialTextView":
            v0 = "View.Clickable.TextView";
            break;
            case "SearchBar":
            v0 = "View.ViewGroup";
            break;
            case "TabItem":
            v0 = "View";
            break;
            case "RecyclerView":
            v0 = "View.RecyclerView";
            break;
            case "ViewPager":
            v0 = "View.ViewPager";
            break;
            case "CardView":
            v0 = "View.Clickable.ViewGroup.FrameLayout.CardView";
            break;
            case "ConstraintLayout":
            v0 = "View.Clickable.ViewGroup.FrameLayout.ConstraintLayout";
            break;
            case "LottieAnimationView":
            v0 = "View.LottieAnimationView";
            break;
            case "FrameLayout":
            v0 = "View.Clickable.ViewGroup.FrameLayout";
            break;
            case "CircleImageView":
            v0 = "View.Clickable.ImageView.CircleImageView";
            break;
            case "CollapsingToolbarLayout":
            v0 = "View.ViewGroup.FrameLayout.CollapsingToolbarLayout";
            break;
            case "SwipeRefreshLayout":
            v0 = "View.ViewGroup.SwipeRefreshLayout";
            break;
            case "GridLayout":
            v0 = "View.Clickable.ViewGroup.GridLayout";
            break;
            case "TableLayout":
            v0 = "View.Clickable.ViewGroup.LinearLayout.TableLayout";
            break;
            case "ImageButton":
            v0 = "View.Clickable.ImageView.ImageButton";
            break;
            case "InputChip":
            case "SuggestionChip":
            v0 = "View.Clickable.TextView.Button.CompoundButton.Chip";
            break;
            case "DatePicker":
            v0 = "View.DatePicker";
            break;
            case "TimePicker":
            v0 = "View.TimePicker";
            break;
            case "AnalogClock":
            v0 = "View.AnalogClock";
            break;
            case "DigitalClock":
            v0 = "View.TextClock.DigitalClock";
            break;
            case "ToggleButton":
            v0 = "View.Clickable.TextView.Button.CompoundButton.ToggleButton";
            break;
            case "RatingBar":
            v0 = "View.RatingBar";
            break;
            case "Space":
            v0 = "View.Space";
            break;
            case "Chronometer":
            v0 = "View.Clickable.TextView.Chronometer";
            break;
            case "Guideline":
            v0 = "View.Guideline";
            break;
            case "Barrier":
            v0 = "View.Barrier";
            break;
            case "Flow":
            v0 = "View.Flow";
            break;
            case "Group":
            v0 = "View.Group";
            break;
            case "TableRow":
            v0 = "View.Clickable.ViewGroup.LinearLayout.TableRow";
            break;
            case "MultiAutoCompleteTextView":
            v0 = "View.Clickable.TextView.EditText.AutoCompleteTextView.MultiAutoCompleteTextView";
            break;
            case "CheckedTextView":
            v0 = "View.Clickable.TextView.CheckedTextView";
            break;
            case "NumberPicker":
            v0 = "View.NumberPicker";
            break;
            case "AutoCompleteTextView":
            v0 = "View.Clickable.TextView.EditText.AutoCompleteTextView";
            break;
            case "GridView":
            v0 = "View.AdapterView.AbsListView.GridView";
            break;
            case "ExpandableListView":
            v0 = "View.AdapterView.AbsListView.ExpandableListView";
            break;
            case "YouTubePlayerView":
            v0 = "View.YouTubePlayerView";
            break;
            case "PatternLockView":
            v0 = "View.PatternLockView";
            break;
            case "OTPView":
            v0 = "View.Clickable.TextView.EditText.OTPView";
            break;
            case "BadgeView":
            v0 = "View.BadgeView";
            break;
            case "CodeView":
            v0 = "View.CodeView";
            break;
            case "ExoPlayerView":
            v0 = "View.PlayerView";
            break;
            case "PlayerView":
            v0 = "View.PlayerView";
            break;
            case "BubbleLayout":
            v0 = "View.Clickable.ViewGroup.FrameLayout.BubbleLayout";
            break;
            case "NativeAdView":
            v0 = "View.ViewGroup.FrameLayout.NativeAdView";
            break;
            case "PagerTabStrip":
            v0 = "View.PagerTabStrip";
            break;
            case "MaterialCalendarView":
            v0 = "View.FrameLayout.CalendarView.MaterialCalendarView";
            break;
            case "OpenStreetMapView":
            v0 = "View.MapView";
            break;
            case "GoogleMapView":
            v0 = "View.MapView";
            break;
            case "SignInButton":
            v0 = "View.Clickable.SignInButton";
            break;
            case "MaterialSlider":
            v0 = "View.SeekBar.Slider";
            break;
            case "HScrollView":
            v0 = "View.ViewGroup.FrameLayout.HorizontalScrollView";
            break;
            case "TextClock":
            v0 = "View.TextClock.DigitalClock";
            break;
            case "WebView2":
            v0 = "View.AbsoluteLayout.WebView.WebView2";
            break;
            case "MotionLayout":
            v0 = "View.Clickable.ViewGroup.ConstraintLayout.MotionLayout";
            break;
            case "MaterialRadioGroup":
            v0 = "View.Clickable.ViewGroup.LinearLayout.RadioGroup.MaterialRadioGroup";
            break;
            case "MaterialSpinner":
            v0 = "View.AdapterView.AbsSpinner.Spinner.MaterialSpinner";
            break;
            case "MapFragment":
            v0 = "View.MapView.MapFragment";
            break;
            case "SupportMapFragment":
            v0 = "View.MapView.SupportMapFragment";
            break;
            case "TextInputEditTextMaterial":
            v0 = "View.Clickable.TextView.EditText.TextInputEditText.TextInputEditTextMaterial";
            break;
            default:
            // Unknown type: treat as plain Component (no View/Clickable events)
            // Real widgets must be registered above with proper hierarchy.
            v0 = "Component";
            break;
        }
        
        this.b = v0.split("\\.");
    }
    
    
    public String a() {
        return this.f251a;
    }
    
    public boolean a(hc hcVar) {
        return a(hcVar.f251a);
    }
    
    /**
     * AndroidX / Material base classes that the chains above do not carry.
     *
     * <p>Many AndroidX widgets only say "View.ViewGroup" (LinearLayoutCompat, AppBarLayout,
     * NestedScrollView, CoordinatorLayout ...) and the Material ones stop at their own class name.
     * So {@code a("LinearLayout")} was false for a LinearLayoutCompat: the property panel skipped
     * every LinearLayout row (orientation / weightSum / gravity) and ViewPane never called
     * setOrientation() on the canvas widget. One table fixes every check that uses
     * {@link #a(String)} (panel rows, canvas apply, attribute strip) for all widgets at once.</p>
     */
    private static final java.util.HashMap<String, String[]> BASES =
            new java.util.HashMap<String, String[]>();

    private static void base(String widget, String... parents) {
        BASES.put(widget, parents);
    }

    static {
        // ---- containers --------------------------------------------------
        base("LinearLayoutCompat", "LinearLayout");
        base("AppBarLayout", "LinearLayout");
        base("SearchBar", "LinearLayout");
        base("NestedScrollView", "ScrollView", "FrameLayout");
        base("NavigationView", "FrameLayout");
        // ---- spinner -----------------------------------------------------
        base("AppCompatSpinner", "AbsSpinner", "Spinner", "AdapterView");
        base("MaterialSpinner", "AbsSpinner", "Spinner", "AdapterView");
        // ---- compound buttons --------------------------------------------
        base("SwitchMaterial", "SwitchCompat", "Switch", "CompoundButton");
        base("MaterialSwitch", "Switch", "SwitchCompat", "CompoundButton");
        base("SwitchCompat", "Switch");
        base("MaterialCheckBox", "AppCompatCheckBox", "CheckBox");
        base("MaterialRadioButton", "AppCompatRadioButton", "RadioButton");
        base("MaterialButton", "AppCompatButton", "Button");
        base("AppCompatButton", "Button");
        base("AppCompatCheckedTextView", "CheckedTextView");
        // ---- text / edit -------------------------------------------------
        base("MaterialTextView", "AppCompatTextView");
        base("TextInputEditText", "AppCompatEditText");
        base("TextInputEditTextMaterial", "TextInputEditText", "AppCompatEditText");
        base("MaterialAutoCompleteTextView", "AppCompatAutoCompleteTextView", "AutoCompleteTextView");
        base("AppCompatMultiAutoCompleteTextView", "MultiAutoCompleteTextView");
        // ---- images / bars -----------------------------------------------
        base("AppCompatImageButton", "ImageButton");
        base("ShapeableImageView", "AppCompatImageView");
        base("MaterialToolbar", "Toolbar");
    }

    public boolean a(String str) {
        if (str == null) {
            return false;
        }
        if (str.equals(this.f251a)) {
            return true;
        }
        for (String equals : this.b) {
            if (equals.equals(str)) {
                return true;
            }
        }
        String[] parents = BASES.get(this.f251a);
        if (parents != null) {
            for (int i = 0; i < parents.length; i++) {
                if (parents[i].equals(str)) {
                    return true;
                }
            }
        }
        return false;
    }
    
    public boolean b(String str) {
        return this.f251a.equals(str);
    }
    
    public boolean b() {
        return a("Var");
    }
    
    public boolean c() {
        return a("List");
    }
    
    public boolean d() {
        return a("View");
    }
}
