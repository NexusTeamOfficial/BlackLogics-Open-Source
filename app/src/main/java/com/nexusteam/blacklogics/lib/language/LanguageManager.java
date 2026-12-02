package com.nexusteam.blacklogics.lib.language;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import com.nexusteam.blacklogics.utils.LocaleHelper;

public class LanguageManager {

    private static final String PREF_NAME = "LANG";
    private static final String KEY_LANG = "lang";

    public static void setLanguage(Context context, String lang) {
        SharedPreferences sp =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        // Must use commit() — changeLanguage() kills the process immediately after.
        // apply() is async and the write often never reaches disk before Process.killProcess.
        sp.edit().putString(KEY_LANG, lang).commit();
    }

    public static String getLanguage(Context context) {
        SharedPreferences sp =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getString(KEY_LANG, "en");
    }

    public static Context apply(Context context) {
        String lang = getLanguage(context);
        return LocaleHelper.setLocale(context, lang);
    }

    public static void changeLanguage(Context context, String lang) {
        // Persist synchronously before killing the process
        setLanguage(context, lang);

        Intent intent = context.getPackageManager()
                .getLaunchIntentForPackage(context.getPackageName());

        if (intent != null) {
            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TASK
            );
            context.startActivity(intent);
        }

        // Give the system a moment to schedule the new task, then kill
        try {
            Thread.sleep(80);
        } catch (InterruptedException ignored) {}
        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(0);
    }
}
