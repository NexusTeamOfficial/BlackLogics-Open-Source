package %PACKAGE_NAME%;

import android.content.Context;
import android.content.Intent;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Reads this app's own logcat and broadcasts every line to the BlackLogics Logcat viewer.
 *
 * Usage:
 * - BlackLogger.startLogging()   begin logging (safe to call more than once)
 * - BlackLogger.stopLogging()    stop logging
 * - BlackLogger.broadcastLog(s)  send a manual log line
 *
 * Fixes over the old version:
 * - a finished Thread can't be start()ed again, so every start creates a fresh thread
 * - isRunning is set before the thread starts (no double start race)
 * - null lines are never broadcast
 * - "logcat -c" is awaited before reading
 * - stopLogging() destroys the logcat process so the thread really ends
 */
public class BlackLogger {

    /** Same action BlackLogger always used. The viewer accepts this and the nexusteam one. */
    public static final String ACTION = "com.besome.blacklogics.ACTION_NEW_BLACKLOG";

    private static final Object LOCK = new Object();
    private static volatile boolean isRunning = false;
    private static Process logcatProcess;

    public static void startLogging() {
        synchronized (LOCK) {
            if (isRunning) {
                broadcastLog("Logger already running");
                return;
            }
            isRunning = true;
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                readLoop();
            }
        }, "BlackLogger").start();
    }

    public static void stopLogging() {
        synchronized (LOCK) {
            if (!isRunning) {
                broadcastLog("Logger not running");
                return;
            }
            isRunning = false;
            if (logcatProcess != null) logcatProcess.destroy();
        }
        broadcastLog("Stopping logger by user request.");
    }

    private static void readLoop() {
        BufferedReader reader = null;
        try {
            Process clear = Runtime.getRuntime().exec("logcat -c");
            clear.waitFor();

            Process process = Runtime.getRuntime().exec("logcat -v threadtime");
            synchronized (LOCK) {
                logcatProcess = process;
            }
            reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while (isRunning && (line = reader.readLine()) != null) {
                broadcastLog(line);
            }
            process.destroy();
        } catch (IOException e) {
            broadcastLog(String.valueOf(e.getMessage()));
        } catch (InterruptedException e) {
            broadcastLog("Logger interrupted.");
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException ignored) {
                }
            }
        }

        boolean restart;
        synchronized (LOCK) {
            restart = isRunning;     // stream ended without stopLogging() => it was killed
            isRunning = false;
            logcatProcess = null;
        }
        if (restart) {
            broadcastLog("Logger got killed. Restarting.");
            startLogging();
        } else {
            broadcastLog("Logger stopped.");
        }
    }

    public static void broadcastLog(String log) {
        if (log == null) return;
        Context context = BlackApplication.getContext();
        if (context == null) return;

        Intent intent = new Intent();
        intent.setAction(ACTION);
        intent.putExtra("log", log);
        intent.putExtra("packageName", context.getPackageName());
        context.sendBroadcast(intent);
    }
}
