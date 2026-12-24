package com.nexusteam.internal.os.layouteditor;

import android.app.*;
import android.content.*;
import java.io.*;
import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.*;
import com.nexusteam.blacklogics.*;

public class TheBlockLogicsApplication extends Application {


    private Thread.UncaughtExceptionHandler uncaughtExceptionHandler;

    @Override
    public void onCreate() {
        this.uncaughtExceptionHandler = Thread.getDefaultUncaughtExceptionHandler();

        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
                @Override
                public void uncaughtException(Thread thread, Throwable ex) {
                    Intent intent = new Intent(getApplicationContext(), DebugActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);

                    intent.putExtra("error", getStackTrace(ex));

                    PendingIntent pendingIntent = PendingIntent.getActivity(getApplicationContext(), 11111, intent, PendingIntent.FLAG_ONE_SHOT);


                    AlarmManager am = (AlarmManager)getSystemService(Context.ALARM_SERVICE);
                    am.set(AlarmManager.ELAPSED_REALTIME_WAKEUP, 1000, pendingIntent);

                    android.os.Process.killProcess(android.os.Process.myPid());
                    System.exit(2);

                    uncaughtExceptionHandler.uncaughtException(thread, ex);
                }
            });
        super.onCreate();
        com.nexusteam.blacklogics.ui.ChristmasTheme.install(this);

    }


    private String getStackTrace(Throwable th){
        final Writer result = new StringWriter();

        final PrintWriter printWriter = new PrintWriter(result);
        Throwable cause = th;

        while(cause != null){
            cause.printStackTrace(printWriter);
            cause = cause.getCause();
        }
        final String stacktraceAsString = result.toString();
        printWriter.close();

        return stacktraceAsString;
    }
}

