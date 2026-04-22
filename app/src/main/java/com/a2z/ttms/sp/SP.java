package com.a2z.ttms.sp;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.log.AppLog;
import com.a2z.ttms.log.MyLogger;

public class SP {
    public boolean savePreferences(Context context, String key, String value) {
        SharedPreferences sharedPreferences = getPreferences(context);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key, value);
//        AppLog.writeToLog(context, "SharedPref=>Save=>Key=> " + key + " : Value=> " + value);
        return editor.commit();
    }

    public String loadPreferences(Context context, String key) {
        try {
            SharedPreferences sharedPreferences = getPreferences(context);
            String strSavedMemo = sharedPreferences.getString(key, Constants.empty);
//            AppLog.writeToLog(context, "SharedPref=>Load=>Key=> " + key);
            return strSavedMemo;
        } catch (NullPointerException nullPointerException) {
              MyLogger.error("", ">======>" + nullPointerException);
            return null;
        }
    }


    public boolean clear(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(Constants.sp, MODE_PRIVATE);
        SharedPreferences.Editor edit = sharedPreferences.edit();
        return edit.clear().commit();

    }

    public boolean clearPreference(Context context, String key) {

        SharedPreferences sharedPreferences = context.getSharedPreferences(Constants.sp, MODE_PRIVATE);
        SharedPreferences.Editor edit = sharedPreferences.edit();
//        AppLog.writeToLog(context, "SharedPref=>Clear=>Key=> " + key);
        return edit.remove(key).commit();
//        editor.apply();

    }

    public SharedPreferences getPreferences(Context context) {
        return context.getSharedPreferences(Constants.sp, MODE_PRIVATE);
    }
}
