package com.a2z.ttms.services;


import android.Manifest;
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.a2z.ttms.MainActivity;
import com.a2z.ttms.R;
import com.a2z.ttms.controller.AppController;
import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.controller.InternetCheck;
import com.a2z.ttms.db.DBHelper;
import com.a2z.ttms.log.MyLogger;
import com.a2z.ttms.sp.SP;


public class SmsSendingService extends Service {
    private static final int NOTIFICATION_ID = 1;
    private static final String CHANNEL_ID = "MyForegroundServiceChannel";

    @Override
    public void onCreate() {
        super.onCreate();
//        Context context = this;

        // Create a notification channel for the foreground service notification (required on Android Oreo and above)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Foreground Service Channel",
                    NotificationManager.IMPORTANCE_DEFAULT
            );

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }

        // Build a notification for the foreground service
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Foreground Service")
                .setContentText("Foreground service is running...")
                .setSmallIcon(R.drawable.itp_logo)
                .build();

        // Start the service as a foreground service
        startForeground(NOTIFICATION_ID, notification);


//        Toast.makeText(this, "Back", Toast.LENGTH_SHORT).show();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
            // The SMS permission is already granted
            DBHelper dbHelper = new DBHelper(this);
            if (dbHelper.getNoOfRows12() > 0) {
                SP sp = new SP();
                AppController appController = new AppController();
//                for (int i = 0; i < dbHelper.getNoOfRows12(); i++) {
                String[] array = dbHelper.getTable12().split(",");
                String sms_id = array[0];
                String sms_body = array[1];
                String ticketNo = array[2];
                if (sms_body.length() > 0) {
                    Handler smsHandler = new Handler();
                    Runnable sendSmsRunnable = new Runnable() {
                        @Override
                        public void run() {
                              MyLogger.error("array0012", "sms_id " + sms_id + ", sms_body  " + sms_body + " , ticketNo : " + ticketNo);
                              MyLogger.error("array0012", "AllowOfflineSMS " + sp.loadPreferences(getApplicationContext(), "AllowOfflineSMS"));
                            boolean isAllowed = Boolean.parseBoolean(sp.loadPreferences(getApplicationContext(), "AllowOfflineSMS"));
                            if (isAllowed) {
//                                Toast.makeText(getApplicationContext(), "SendSMS", Toast.LENGTH_SHORT).show();
//                                appController.SendSMS(getApplicationContext(), 1, "+923329930232", sms_body, 01, sms_id);
                                String mobileNo = sp.loadPreferences(getApplicationContext(), "OfflineSMSMobileNo");
                                if (!mobileNo.equals(Constants.empty)) {

//                                    if (!InternetCheck.isInternetAvailable(getApplicationContext())) {
                                        appController.SendSMS(getApplicationContext(), ticketNo, mobileNo, sms_body, ticketNo, 01, sms_id);
//
//                                    }
                                } else {
                                    Toast.makeText(SmsSendingService.this, "Mobile No is missing", Toast.LENGTH_SHORT).show();
                                }
                            } else {
//                                Toast.makeText(getApplicationContext(), "Not allowed OfflineSMS ", Toast.LENGTH_SHORT).show();
                            }
                            stopForeground(NOTIFICATION_ID);
                        }
                    };
                    long delayMillis = 2000; // 1.5 seconds
                    smsHandler.postDelayed(sendSmsRunnable, delayMillis);
                }
//                }
            }
        } else {
            // The SMS permission is not granted, request it
//            ActivityCompat.requestPermissions((Activity) getApplicationContext(), new String[]{Manifest.permission.SEND_SMS}, 1);
//            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.SEND_SMS}, 1);

        }

        // Perform your background tasks here, such as retrieving data from the database and sending SMS
//        BackgroundTask backgroundTask = new BackgroundTask(getApplicationContext());
//        backgroundTask.execute();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Context context = this;
//        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
//            // The SMS permission is already granted
//            DBHelper dbHelper = new DBHelper(context);
//            if (dbHelper.getNoOfRows12() > 0) {
//                SP sp = new SP();
//                AppController appController = new AppController();
////                for (int i = 0; i < dbHelper.getNoOfRows12(); i++) {
//                String[] array = dbHelper.getTable12().split(",");
//                String sms_id = array[0];
//                String sms_body = array[1];
//                if (sms_body.length() > 0) {
//                    Handler smsHandler = new Handler();
//                    Runnable sendSmsRunnable = new Runnable() {
//                        @Override
//                        public void run() {
////                              MyLogger.error("array0012", "" + sms_id + "," + sms_body);
//                            if (sp.loadPreferences(context, "AllowOfflineSMS") == "true") {
//                                Toast.makeText(context, "SendSMS", Toast.LENGTH_SHORT).show();
////                                appController.SendsdSMS(context, 1, "+923329930232", sms_body, 01, sms_id);
////                                appController.SensddSMS(context, 1, sp.loadPreferences(context, "OfflineSMSMobileNo"), sms_body, 01, sms_id);
//                            }else{
//                                Toast.makeText(getApplicationContext(), "Not allowed OfflineSMS ", Toast.LENGTH_SHORT).show();
//                            }
//                        }
//                    };
//                    long delayMillis = 2000; // 1.5 seconds
//                    smsHandler.postDelayed(sendSmsRunnable, delayMillis);
//                }
////                }
//            }
//        } else {
//            // The SMS permission is not granted, request it
//            ActivityCompat.requestPermissions((Activity) getApplicationContext(), new String[]{Manifest.permission.SEND_SMS}, 1);
//        }


        // Implement the logic to send SMS from the database here.
        // Use the SmsDbHelper to retrieve unsent records from smsTable and send them.
        return START_STICKY; // Service will be explicitly started and stopped.
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
//
//    @Override
//    public void onDestroy() {
//        super.onDestroy();
//        // Unregister your BroadcastReceiver here to avoid memory leaks.
//        unregisterReceiver(yourBroadcastReceiver);
//    }
}
