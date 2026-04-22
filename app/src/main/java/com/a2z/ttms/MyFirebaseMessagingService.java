package com.a2z.ttms;


import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.a2z.ttms.controller.ApiController;
import com.a2z.ttms.controller.AppController;
import com.a2z.ttms.controller.InternetCheck;
import com.a2z.ttms.sp.SP;

public class MyFirebaseMessagingService extends FirebaseMessagingService {


    private static final String TAG = "MyFirebaseMsgService";

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        Log.d(TAG, "From: " + remoteMessage.getFrom());
        SP sp = new SP();
        // Check if the message contains data payload.
        if (remoteMessage.getData().size() > 0) {
            Log.d(TAG, "Message data payload: " + remoteMessage.getData());
            // Handle the data payload as needed. You can access the data in remoteMessage.getData() map.
        }

        // Check if the message contains notification payload.
        if (remoteMessage.getNotification() != null) {
            Log.d(TAG, "Message Notification Body: " + remoteMessage.getNotification().getBody());
            String ActionType = remoteMessage.getData().get("ActionType");
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    try {
//                        new AppController().getNotification(getApplicationContext(), ActionType, remoteMessage.getNotification().getTitle(), remoteMessage.getNotification().getBody(),remoteMessage);
                    } catch (Exception e) {
                        Toast.makeText(getApplicationContext(), "Exception : checkUpdate " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }
            });
        }
    }


    @Override
    public void onNewToken(String token) {
        Log.d(TAG, "Refreshed token: " + token);
    }
}