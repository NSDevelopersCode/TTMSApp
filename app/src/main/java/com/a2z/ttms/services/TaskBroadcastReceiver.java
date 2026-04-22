package com.a2z.ttms.services;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.sp.SP;

//public class TaskBroadcastReceiver extends BroadcastReceiver {
//    @Override
//    public void onReceive(Context context, Intent intent) {
//        // Code to execute when the scheduled task starts and ends
//        // This method will be called when the scheduled time is reached.
//
//
//        String action = intent.getAction();
//        if (action != null) {
//            switch (action) {
//                case "ACTION_SET_OFFLINE":
////                    isOfflineMode = true;
//                    new SP().savePreferences(context, Constants.isOfflineMode, "true");
//                    Toast.makeText(context, "ACTION_SET_OFFLINE", Toast.LENGTH_SHORT).show();
//                    break;
//                case "ACTION_SET_ONLINE":
////                    isOfflineMode = false;
//                    new SP().savePreferences(context, Constants.isOfflineMode, "false");
//                    Toast.makeText(context, "ACTION_SET_ONLINE", Toast.LENGTH_SHORT).show();
//                    break;
//            }
//        }
//    }
//
//}
