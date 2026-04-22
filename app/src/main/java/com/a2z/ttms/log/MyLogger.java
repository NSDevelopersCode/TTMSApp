package com.a2z.ttms.log;

import android.util.Log;

public class MyLogger {
    private static final String TAG = "KP-TTMS-APK :"; // Customize your TAG here
    private static boolean debugMode = true; // Set this to true to enable debug mode

    // Log error messages
    public static void error(String key ,String value) {
        if (debugMode) {
            Log.e(TAG,key+"=> "+ value);
        }
    }

    // Log info messages
    public static void info(String message) {
        if (debugMode) {
            Log.i(TAG, message);
        }
    }

    // Toggle debug mode
    public static void setDebugMode(boolean enableDebug) {
        debugMode = enableDebug;
    }
}
