package com.nexusteam.internal.beans;

import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.nexusteam.internal.manager.ComponentManager;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.hc;

/**
 * Sketchware Pro compatible ComponentBean.
 * Built-in types: 1..31 (except 29) + AsyncTask(36).
 * Custom types resolved via ComponentManager (same role as SWP ComponentsHandler).
 */
public class ComponentBean extends CollapsibleBean implements Parcelable {

    // ===== Official Sketchware Pro IDs (DO NOT CHANGE) =====
    public static final int COMPONENT_TYPE_INTENT = 1;
    public static final int COMPONENT_TYPE_SHAREDPREF = 2;
    public static final int COMPONENT_TYPE_CALENDAR = 3;
    public static final int COMPONENT_TYPE_VIBRATOR = 4;
    public static final int COMPONENT_TYPE_TIMERTASK = 5;
    public static final int COMPONENT_TYPE_FIREBASE = 6;
    public static final int COMPONENT_TYPE_DIALOG = 7;
    public static final int COMPONENT_TYPE_MEDIAPLAYER = 8;
    public static final int COMPONENT_TYPE_SOUNDPOOL = 9;
    public static final int COMPONENT_TYPE_OBJECTANIMATOR = 10;
    public static final int COMPONENT_TYPE_GYROSCOPE = 11;
    public static final int COMPONENT_TYPE_FIREBASE_AUTH = 12;
    public static final int COMPONENT_TYPE_INTERSTITIAL_AD = 13;
    public static final int COMPONENT_TYPE_FIREBASE_STORAGE = 14;
    public static final int COMPONENT_TYPE_CAMERA = 15;
    public static final int COMPONENT_TYPE_FILE_PICKER = 16;
    public static final int COMPONENT_TYPE_REQUEST_NETWORK = 17;
    public static final int COMPONENT_TYPE_TEXT_TO_SPEECH = 18;
    public static final int COMPONENT_TYPE_SPEECH_TO_TEXT = 19;
    public static final int COMPONENT_TYPE_BLUETOOTH_CONNECT = 20;
    public static final int COMPONENT_TYPE_LOCATION_MANAGER = 21;
    public static final int COMPONENT_TYPE_REWARDED_VIDEO_AD = 22;
    public static final int COMPONENT_TYPE_PROGRESS_DIALOG = 23;
    public static final int COMPONENT_TYPE_DATE_PICKER_DIALOG = 24;
    public static final int COMPONENT_TYPE_TIME_PICKER_DIALOG = 25;
    public static final int COMPONENT_TYPE_NOTIFICATION = 26;
    public static final int COMPONENT_TYPE_FRAGMENT_ADAPTER = 27;
    public static final int COMPONENT_TYPE_FIREBASE_AUTH_PHONE = 28;
    public static final int COMPONENT_TYPE_FIREBASE_CLOUD_MESSAGE = 30;
    public static final int COMPONENT_TYPE_FIREBASE_AUTH_GOOGLE_LOGIN = 31;
    /** Hardcoded as 36 in SWP ComponentsHandler */
    public static final int COMPONENT_TYPE_ASYNC_TASK = 36;

    public static final Parcelable.Creator<ComponentBean> CREATOR = new Parcelable.Creator<ComponentBean>() {
        @Override
        public ComponentBean createFromParcel(Parcel source) {
            return new ComponentBean(source);
        }

        @Override
        public ComponentBean[] newArray(int size) {
            return new ComponentBean[size];
        }
    };

    public hc classInfo;
    private transient Gson gson = new Gson();

    @Expose public String componentId;
    @Expose public String param1;
    @Expose public String param2;
    @Expose public String param3;
    @Expose public int type;

    // BlackLogics / custom-component metadata (not written in SWP parcel)
    @Expose public String name;
    @Expose public String description;
    @Expose public String imports;
    @Expose public String additionalVar;
    @Expose public String icon;
    @Expose public String typeName;
    @Expose public String className;
    @Expose public String buildClass;
    @Expose public String url;
    @Expose public String defineAdditionalVar;
    @Expose public Map<String, Object> properties;
    @Expose public List<String> events;

    public ComponentBean() {
        this.param1 = "";
        this.param2 = "";
        this.param3 = "";
        this.properties = new HashMap<String, Object>();
        this.events = new ArrayList<String>();
    }

    public ComponentBean(int type) {
        this(type, "");
    }

    public ComponentBean(int type, String componentId) {
        this(type, componentId, "", "");
    }

    public ComponentBean(int type, String componentId, String param1) {
        this(type, componentId, param1, "", "");
    }

    public ComponentBean(int type, String componentId, String param1, String param2) {
        this(type, componentId, param1, param2, "");
    }

    public ComponentBean(int type, String componentId, String param1, String param2, String param3) {
        this.type = type;
        this.componentId = componentId != null ? componentId : "";
        this.param1 = param1 != null ? param1 : "";
        this.param2 = param2 != null ? param2 : "";
        this.param3 = param3 != null ? param3 : "";
        this.properties = new HashMap<String, Object>();
        this.events = new ArrayList<String>();
    }

    public ComponentBean(Parcel parcel) {
        this.type = parcel.readInt();
        this.componentId = parcel.readString();
        this.param1 = parcel.readString();
        this.param2 = parcel.readString();
        this.param3 = parcel.readString();
        this.properties = new HashMap<String, Object>();
        this.events = new ArrayList<String>();
    }

    /** Official built-in only (same rule as SWP). */
    public static boolean isBuiltIn(int type) {
        return (type >= 1 && type <= 31 && type != 29) || type == COMPONENT_TYPE_ASYNC_TASK;
    }

    public static String getComponentDocsUrlByTypeName(int type) {
        switch (type) {
            case COMPONENT_TYPE_INTENT:
                return "https://docs.sketchware.io/docs/component-intent.html";
            case COMPONENT_TYPE_SHAREDPREF:
                return "https://docs.sketchware.io/docs/component-shared-preference.html";
            case COMPONENT_TYPE_CALENDAR:
                return "https://docs.sketchware.io/docs/component-calendar.html";
            case COMPONENT_TYPE_VIBRATOR:
                return "https://docs.sketchware.io/docs/component-vibrator.html";
            case COMPONENT_TYPE_TIMERTASK:
                return "https://docs.sketchware.io/docs/component-timer.html";
            case COMPONENT_TYPE_FIREBASE:
                return "https://docs.sketchware.io/docs/component-firebase-database.html";
            case COMPONENT_TYPE_DIALOG:
                return "https://docs.sketchware.io/docs/component-dialog.html";
            case COMPONENT_TYPE_MEDIAPLAYER:
                return "https://docs.sketchware.io/docs/component-mediaplayer.html";
            case COMPONENT_TYPE_SOUNDPOOL:
                return "https://docs.sketchware.io/docs/component-soundpool.html";
            case COMPONENT_TYPE_OBJECTANIMATOR:
                return "https://docs.sketchware.io/docs/component-object-animator.html";
            case COMPONENT_TYPE_GYROSCOPE:
                return "https://docs.sketchware.io/docs/component-gyroscope.html";
            case COMPONENT_TYPE_FIREBASE_AUTH:
                return "https://docs.sketchware.io/docs/component-firebase-auth.html";
            case COMPONENT_TYPE_FIREBASE_STORAGE:
                return "https://docs.sketchware.io/docs/component-firebase-storage.html";
            case COMPONENT_TYPE_CAMERA:
                return "https://docs.sketchware.io/docs/component-camera.html";
            case COMPONENT_TYPE_FILE_PICKER:
                return "https://docs.sketchware.io/docs/component-filepicker.html";
            case COMPONENT_TYPE_FIREBASE_CLOUD_MESSAGE:
                return "https://sketchware-pro.vercel.app/docs/components/Firebase/cloud-messaging";
            case COMPONENT_TYPE_INTERSTITIAL_AD:
            case COMPONENT_TYPE_REQUEST_NETWORK:
            case COMPONENT_TYPE_TEXT_TO_SPEECH:
            case COMPONENT_TYPE_SPEECH_TO_TEXT:
            case COMPONENT_TYPE_BLUETOOTH_CONNECT:
            case COMPONENT_TYPE_LOCATION_MANAGER:
                return "";
            default:
                return ComponentManager.docs(type);
        }
    }

    public static String getComponentName(Context context, int type) {
        switch (type) {
            case COMPONENT_TYPE_INTENT: return "Intent";
            case COMPONENT_TYPE_SHAREDPREF: return "SharedPreferences";
            case COMPONENT_TYPE_CALENDAR: return "Calendar";
            case COMPONENT_TYPE_VIBRATOR: return "Vibrator";
            case COMPONENT_TYPE_TIMERTASK: return "Timer";
            case COMPONENT_TYPE_FIREBASE: return "Firebase DB";
            case COMPONENT_TYPE_DIALOG: return "Dialog";
            case COMPONENT_TYPE_MEDIAPLAYER: return "MediaPlayer";
            case COMPONENT_TYPE_SOUNDPOOL: return "SoundPool";
            case COMPONENT_TYPE_OBJECTANIMATOR: return "ObjectAnimator";
            case COMPONENT_TYPE_GYROSCOPE: return "Gyroscope";
            case COMPONENT_TYPE_FIREBASE_AUTH: return "Firebase Auth";
            case COMPONENT_TYPE_INTERSTITIAL_AD: return "Interstitial Ad";
            case COMPONENT_TYPE_FIREBASE_STORAGE: return "Firebase Storage";
            case COMPONENT_TYPE_CAMERA: return "Camera";
            case COMPONENT_TYPE_FILE_PICKER: return "FilePicker";
            case COMPONENT_TYPE_REQUEST_NETWORK: return "RequestNetwork";
            case COMPONENT_TYPE_TEXT_TO_SPEECH: return "TextToSpeech";
            case COMPONENT_TYPE_SPEECH_TO_TEXT: return "SpeechToText";
            case COMPONENT_TYPE_BLUETOOTH_CONNECT: return "BluetoothConnect";
            case COMPONENT_TYPE_LOCATION_MANAGER: return "LocationManager";
            case COMPONENT_TYPE_REWARDED_VIDEO_AD: return "RewardedVideoAd";
            case COMPONENT_TYPE_PROGRESS_DIALOG: return "ProgressDialog";
            case COMPONENT_TYPE_DATE_PICKER_DIALOG: return "DatePickerDialog";
            case COMPONENT_TYPE_TIME_PICKER_DIALOG: return "TimePickerDialog";
            case COMPONENT_TYPE_NOTIFICATION: return "Notification";
            case COMPONENT_TYPE_FRAGMENT_ADAPTER: return "FragmentAdapter";
            case COMPONENT_TYPE_FIREBASE_AUTH_PHONE: return "PhoneAuth";
            case COMPONENT_TYPE_FIREBASE_CLOUD_MESSAGE: return "Cloud Message";
            case COMPONENT_TYPE_FIREBASE_AUTH_GOOGLE_LOGIN: return "Google Login";
            case COMPONENT_TYPE_ASYNC_TASK: return "AsyncTask";
            default:
                return ComponentManager.name(type);
        }
    }

    public static String getComponentTypeName(int type) {
        switch (type) {
            case COMPONENT_TYPE_INTENT: return "Intent";
            case COMPONENT_TYPE_SHAREDPREF: return "File";
            case COMPONENT_TYPE_CALENDAR: return "Calendar";
            case COMPONENT_TYPE_VIBRATOR: return "Vibrator";
            case COMPONENT_TYPE_TIMERTASK: return "Timer";
            case COMPONENT_TYPE_FIREBASE: return "FirebaseDB";
            case COMPONENT_TYPE_DIALOG: return "Dialog";
            case COMPONENT_TYPE_MEDIAPLAYER: return "MediaPlayer";
            case COMPONENT_TYPE_SOUNDPOOL: return "SoundPool";
            case COMPONENT_TYPE_OBJECTANIMATOR: return "ObjectAnimator";
            case COMPONENT_TYPE_GYROSCOPE: return "Gyroscope";
            case COMPONENT_TYPE_FIREBASE_AUTH: return "FirebaseAuth";
            case COMPONENT_TYPE_INTERSTITIAL_AD: return "InterstitialAd";
            case COMPONENT_TYPE_FIREBASE_STORAGE: return "FirebaseStorage";
            case COMPONENT_TYPE_CAMERA: return "Camera";
            case COMPONENT_TYPE_FILE_PICKER: return "FilePicker";
            case COMPONENT_TYPE_REQUEST_NETWORK: return "RequestNetwork";
            case COMPONENT_TYPE_TEXT_TO_SPEECH: return "TextToSpeech";
            case COMPONENT_TYPE_SPEECH_TO_TEXT: return "SpeechToText";
            case COMPONENT_TYPE_BLUETOOTH_CONNECT: return "BluetoothConnect";
            case COMPONENT_TYPE_LOCATION_MANAGER: return "LocationManager";
            case COMPONENT_TYPE_REWARDED_VIDEO_AD: return "RewardedVideoAd";
            case COMPONENT_TYPE_PROGRESS_DIALOG: return "ProgressDialog";
            case COMPONENT_TYPE_DATE_PICKER_DIALOG: return "DatePickerDialog";
            case COMPONENT_TYPE_TIME_PICKER_DIALOG: return "TimePickerDialog";
            case COMPONENT_TYPE_NOTIFICATION: return "Notification";
            case COMPONENT_TYPE_FRAGMENT_ADAPTER: return "FragmentAdapter";
            case COMPONENT_TYPE_FIREBASE_AUTH_PHONE: return "FirebasePhoneAuth";
            case COMPONENT_TYPE_FIREBASE_CLOUD_MESSAGE: return "FirebaseCloudMessage";
            case COMPONENT_TYPE_FIREBASE_AUTH_GOOGLE_LOGIN: return "FirebaseGoogleLogin";
            case COMPONENT_TYPE_ASYNC_TASK: return "AsyncTask";
            default:
                return ComponentManager.typeName(type);
        }
    }

    public static int getComponentTypeByTypeName(String typeName) {
        if (typeName == null) return -1;
        switch (typeName) {
            case "Intent": return COMPONENT_TYPE_INTENT;
            case "File": return COMPONENT_TYPE_SHAREDPREF;
            case "Calendar": return COMPONENT_TYPE_CALENDAR;
            case "Vibrator": return COMPONENT_TYPE_VIBRATOR;
            case "Timer": return COMPONENT_TYPE_TIMERTASK;
            case "FirebaseDB": return COMPONENT_TYPE_FIREBASE;
            case "Dialog": return COMPONENT_TYPE_DIALOG;
            case "MediaPlayer": return COMPONENT_TYPE_MEDIAPLAYER;
            case "SoundPool": return COMPONENT_TYPE_SOUNDPOOL;
            case "ObjectAnimator": return COMPONENT_TYPE_OBJECTANIMATOR;
            case "Gyroscope": return COMPONENT_TYPE_GYROSCOPE;
            case "FirebaseAuth": return COMPONENT_TYPE_FIREBASE_AUTH;
            case "InterstitialAd": return COMPONENT_TYPE_INTERSTITIAL_AD;
            case "FirebaseStorage": return COMPONENT_TYPE_FIREBASE_STORAGE;
            case "Camera": return COMPONENT_TYPE_CAMERA;
            case "FilePicker": return COMPONENT_TYPE_FILE_PICKER;
            case "RequestNetwork": return COMPONENT_TYPE_REQUEST_NETWORK;
            case "TextToSpeech": return COMPONENT_TYPE_TEXT_TO_SPEECH;
            case "SpeechToText": return COMPONENT_TYPE_SPEECH_TO_TEXT;
            case "BluetoothConnect": return COMPONENT_TYPE_BLUETOOTH_CONNECT;
            case "LocationManager": return COMPONENT_TYPE_LOCATION_MANAGER;
            case "RewardedVideoAd": return COMPONENT_TYPE_REWARDED_VIDEO_AD;
            case "ProgressDialog": return COMPONENT_TYPE_PROGRESS_DIALOG;
            case "DatePickerDialog": return COMPONENT_TYPE_DATE_PICKER_DIALOG;
            case "TimePickerDialog": return COMPONENT_TYPE_TIME_PICKER_DIALOG;
            case "Notification": return COMPONENT_TYPE_NOTIFICATION;
            case "FragmentAdapter": return COMPONENT_TYPE_FRAGMENT_ADAPTER;
            case "FirebasePhoneAuth": return COMPONENT_TYPE_FIREBASE_AUTH_PHONE;
            case "FirebaseCloudMessage": return COMPONENT_TYPE_FIREBASE_CLOUD_MESSAGE;
            case "FirebaseGoogleLogin": return COMPONENT_TYPE_FIREBASE_AUTH_GOOGLE_LOGIN;
            case "AsyncTask": return COMPONENT_TYPE_ASYNC_TASK;
            default:
                return ComponentManager.id(typeName);
        }
    }

    public static int getDescStrResource(int type) {
        switch (type) {
            case COMPONENT_TYPE_INTENT: return R.string.component_description_intent;
            case COMPONENT_TYPE_SHAREDPREF: return R.string.component_description_file;
            case COMPONENT_TYPE_CALENDAR: return R.string.component_description_calendar;
            case COMPONENT_TYPE_VIBRATOR: return R.string.component_description_vibrator;
            case COMPONENT_TYPE_TIMERTASK: return R.string.component_description_timer;
            case COMPONENT_TYPE_FIREBASE: return R.string.design_library_firebase_description_about_firebase;
            case COMPONENT_TYPE_DIALOG: return R.string.component_description_dialog;
            case COMPONENT_TYPE_MEDIAPLAYER: return R.string.component_description_mediaplayer;
            case COMPONENT_TYPE_SOUNDPOOL: return R.string.component_description_soundpool;
            case COMPONENT_TYPE_OBJECTANIMATOR: return R.string.component_description_objectanimator;
            case COMPONENT_TYPE_GYROSCOPE: return R.string.component_description_gyrosope;
            case COMPONENT_TYPE_FIREBASE_AUTH: return R.string.component_description_firebase_auth;
            case COMPONENT_TYPE_INTERSTITIAL_AD: return R.string.component_description_interstitial_ad;
            case COMPONENT_TYPE_FIREBASE_STORAGE: return R.string.component_description_firebase_storage;
            case COMPONENT_TYPE_CAMERA: return R.string.component_description_camera;
            case COMPONENT_TYPE_FILE_PICKER: return R.string.component_description_file_picker;
            case COMPONENT_TYPE_REQUEST_NETWORK: return R.string.component_description_request_network;
            case COMPONENT_TYPE_TEXT_TO_SPEECH: return R.string.component_description_text_to_speech;
            case COMPONENT_TYPE_SPEECH_TO_TEXT: return R.string.component_description_speech_to_text;
            case COMPONENT_TYPE_BLUETOOTH_CONNECT: return R.string.component_description_bluetooth_connect;
            case COMPONENT_TYPE_LOCATION_MANAGER: return R.string.component_description_location_manager;
            default:
                return 0;
        }
    }

    public static int getIconResource(int type) {
        switch (type) {
            case COMPONENT_TYPE_INTENT: return R.drawable.widget_intent;
            case COMPONENT_TYPE_SHAREDPREF: return R.drawable.widget_shared_preference;
            case COMPONENT_TYPE_CALENDAR: return R.drawable.widget_calendar;
            case COMPONENT_TYPE_VIBRATOR: return R.drawable.widget_vibrator;
            case COMPONENT_TYPE_TIMERTASK: return R.drawable.widget_timer;
            case COMPONENT_TYPE_FIREBASE: return R.drawable.widget_firebase;
            case COMPONENT_TYPE_DIALOG: return R.drawable.widget_alertdialog;
            case COMPONENT_TYPE_MEDIAPLAYER: return R.drawable.widget_mediaplayer;
            case COMPONENT_TYPE_SOUNDPOOL: return R.drawable.widget_soundpool;
            case COMPONENT_TYPE_OBJECTANIMATOR: return R.drawable.widget_objectanimator;
            case COMPONENT_TYPE_GYROSCOPE: return R.drawable.widget_gyroscope;
            case COMPONENT_TYPE_FIREBASE_AUTH: return R.drawable.widget_firebase;
            case COMPONENT_TYPE_INTERSTITIAL_AD: return R.drawable.widget_admob;
            case COMPONENT_TYPE_FIREBASE_STORAGE: return R.drawable.widget_firebase;
            case COMPONENT_TYPE_CAMERA: return R.drawable.widget_camera;
            case COMPONENT_TYPE_FILE_PICKER: return R.drawable.widget_file;
            case COMPONENT_TYPE_REQUEST_NETWORK: return R.drawable.widget_network_request;
            case COMPONENT_TYPE_TEXT_TO_SPEECH: return R.drawable.widget_text_to_speech;
            case COMPONENT_TYPE_SPEECH_TO_TEXT: return R.drawable.widget_speech_to_text;
            case COMPONENT_TYPE_BLUETOOTH_CONNECT: return R.drawable.widget_bluetooth;
            case COMPONENT_TYPE_LOCATION_MANAGER: return R.drawable.widget_location;
            case COMPONENT_TYPE_REWARDED_VIDEO_AD: return R.drawable.widget_admob;
            case COMPONENT_TYPE_PROGRESS_DIALOG: return R.drawable.widget_module;
            case COMPONENT_TYPE_DATE_PICKER_DIALOG: return R.drawable.widget_calendar;
            case COMPONENT_TYPE_TIME_PICKER_DIALOG: return R.drawable.widget_timer;
            case COMPONENT_TYPE_NOTIFICATION: return R.drawable.widget_module;
            case COMPONENT_TYPE_FRAGMENT_ADAPTER: return R.drawable.widget_module;
            case COMPONENT_TYPE_FIREBASE_AUTH_PHONE: return R.drawable.widget_firebase;
            case COMPONENT_TYPE_FIREBASE_CLOUD_MESSAGE: return R.drawable.widget_firebase;
            case COMPONENT_TYPE_FIREBASE_AUTH_GOOGLE_LOGIN: return R.drawable.widget_firebase;
            case COMPONENT_TYPE_ASYNC_TASK: return R.drawable.widget_timer;
            default:
                return ComponentManager.icon(type);
        }
    }

    public static Parcelable.Creator<ComponentBean> getCreator() {
        return CREATOR;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    /** SWP-compatible: only type + componentId + param1/2/3 */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.type);
        dest.writeString(this.componentId != null ? this.componentId : "");
        dest.writeString(this.param1 != null ? this.param1 : "");
        dest.writeString(this.param2 != null ? this.param2 : "");
        dest.writeString(this.param3 != null ? this.param3 : "");
    }

    public Map<String, Object> getProperties() {
        if (this.properties != null && !this.properties.isEmpty()) {
            return this.properties;
        }
        if (this.param3 != null && !this.param3.isEmpty() && this.param3.contains("{")) {
            try {
                Type t = new TypeToken<Map<String, Object>>(){}.getType();
                Map<String, Object> props = gson.fromJson(this.param3, t);
                if (props != null && !props.isEmpty()) {
                    this.properties = props;
                    return this.properties;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        if (this.properties == null) {
            this.properties = new HashMap<String, Object>();
        }
        return this.properties;
    }

    public void setProperties(Map<String, Object> properties) {
        this.properties = properties;
        if (properties != null && !properties.isEmpty()) {
            try {
                this.param3 = gson.toJson(properties);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void copy(ComponentBean other) {
        this.type = other.type;
        this.componentId = other.componentId;
        this.param1 = other.param1;
        this.param2 = other.param2;
        this.param3 = other.param3;
        this.name = other.name;
        this.description = other.description;
        this.imports = other.imports;
        this.additionalVar = other.additionalVar;
        this.defineAdditionalVar = other.defineAdditionalVar;
        this.icon = other.icon;
        this.typeName = other.typeName;
        this.className = other.className;
        this.buildClass = other.buildClass;
        this.url = other.url;
        this.properties = other.properties;
        this.events = other.events;
    }

    public void clearClassInfo() {
        this.classInfo = null;
    }

    protected void buildClassInfo() {
        String tn = getComponentTypeName(this.type);
        if (tn == null || tn.isEmpty()) {
            tn = ComponentManager.getBuildClassById(this.type);
        }
        if (tn == null || tn.isEmpty()) {
            if (this.typeName != null && !this.typeName.isEmpty()) tn = this.typeName;
            else if (this.className != null && !this.className.isEmpty()) tn = this.className;
            else if (this.name != null && !this.name.isEmpty()) tn = this.name;
            else tn = "Component";
        }
        if (this.type == COMPONENT_TYPE_SHAREDPREF) {
            tn = "SharedPreferences";
        }
        this.classInfo = new hc(tn);
    }

    public hc getClassInfo() {
        if (this.classInfo == null) {
            buildClassInfo();
        }
        return this.classInfo;
    }
}
