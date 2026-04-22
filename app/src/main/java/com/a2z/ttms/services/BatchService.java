package com.a2z.ttms.services;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.PowerManager;
import android.util.Log;
import android.widget.Toast;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.a2z.ttms.R;
import com.a2z.ttms.controller.ApiController;
import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.fragments.FragmentDashboard;
import com.a2z.ttms.log.MyLogger;
import com.a2z.ttms.sp.SP;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class BatchService extends Service {
    Context context;
    private static final String TAG = "BatchServiceTAG";
    //    private Handler handler = new Handler();
//    private Runnable runnable;
    String BatchNo = "5";
    String BatchWait = "2";
    BatchProcessor batchProcessor;
//    private PowerManager.WakeLock wakeLock;

    private static final int NOTIFICATION_ID = 1;
    private static final String CHANNEL_ID = "apiCallChannel";

//    int waitTime = 1;
//    int oneMin = 60000;


    @Override
    public void onCreate() {

        super.onCreate();

        // Create a notification channel for the foreground service notification (required on Android Oreo and above)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "api Call Service Channel",
                    NotificationManager.IMPORTANCE_DEFAULT
            );

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }

        // Build a notification for the foreground service
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("KP TTMS")
                .setContentText("KP TTMS APP is running...")
                .setSmallIcon(R.drawable.itp_logo)
                .build();

        // Start the service as a foreground service
        startForeground(NOTIFICATION_ID, notification);



        batchProcessor= new BatchProcessor();
        context = this;
        Log.d(TAG, "Service onCreate");
        SP sp = new SP();
        try {
            BatchNo = sp.loadPreferences(context, "BatchNo");
            BatchWait = sp.loadPreferences(context, "BatchWaitingMinutes");
            if ((BatchNo.equals(Constants.empty) || BatchWait.equals(Constants.empty))) {
                Toast.makeText(context, "BatchNo /BatchWait is empty ", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(context, "Exception " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
        Log.d(TAG, "BatchNo " + BatchNo);
        Log.d(TAG, "BatchWait " + BatchWait);
//        int permission = ContextCompat.checkSelfPermission(this, Manifest.permission.WAKE_LOCK);
//
//        if (permission == PackageManager.PERMISSION_GRANTED) {
//            PowerManager powerManager = (PowerManager) getSystemService(Context.POWER_SERVICE);
//            wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "YourApp::MyWakelockTag");
//            wakeLock.acquire();
//        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
          MyLogger.error("BatchProcessor","BatchWait (min) "+BatchWait);
        if (!(BatchNo.equals(Constants.empty) && BatchWait.equals(Constants.empty))) {
            batchProcessor.startBatchProcessing(context/*, Integer.parseInt(BatchNo), Double.parseDouble(BatchWait)*/);
        }

//        Log.d(TAG, "Service onStartCommand");
//        if (BatchWait != Constants.empty || BatchNo != Constants.empty) {
//            runnable = new Runnable() {
//                @Override
//                public void run() {
//                    boolean b = Boolean.parseBoolean(new SP().loadPreferences(context, "apiCall"));
//
//                      MyLogger.error(TAG, "boolValue : " + b);
//                    if (!b) {
//                        waitTime = oneMin; //60,000 = 1 min
//                        getMinutes(); // Call your function here
//                          MyLogger.error(TAG, "Wait For ::=> " + waitTime);
//                          MyLogger.error(TAG, "No Call API");
//                    } else {
//                          MyLogger.error(TAG, "apiCalled");
//                        new SP().savePreferences(context, "apiCall", "false");
////                    getMinutes(); // Call your function here
////                    new ApiController().checkUpdate(context, false);
//                    }
//                      MyLogger.error(TAG, "waitTime: " + waitTime);
//
//                    handler.postDelayed(this, waitTime); // Repeat every second (1000 milliseconds)
//                }
//            };
//        }
        // Start the initial execution of the Runnable
//        handler.postDelayed(runnable, 1000);
        // Perform your background tasks here
        return START_STICKY; // Service will be restarted if it's killed by the system
    }

//    public void getMinutes() {
//        SP sp = new SP();
//        Calendar calendar = Calendar.getInstance();
//        SimpleDateFormat dateFormat1 = new SimpleDateFormat("mm");
//        String minutesNow = dateFormat1.format(calendar.getTime());
//        int d = Integer.parseInt(minutesNow) % Integer.parseInt("10");
//
//        if (d == Integer.parseInt(BatchNo)) {
//            new ApiController().checkUpdate(context, false,true, FragmentDashboard.getActivity);
//              MyLogger.error(TAG, "Call Api");
//            sp.savePreferences(context, "apiCall", "true");
//            waitTime = (Integer.parseInt(BatchWait)) * oneMin;
//              MyLogger.error(TAG, "Time Matched : api call wait for ::=> " + waitTime);
//
//        } else {
//            sp.savePreferences(context, "apiCall", "false");
//              MyLogger.error(TAG, "Time Not Matched, No API Call");
//        }
//          MyLogger.error(TAG, "BatchNo ::=> (" + BatchNo + ") Batch Wait ::=> (" + BatchWait + ") minutesNow ::=> " + minutesNow + "%" + "10" + "=" + d + " ( " + d + "::=>" + BatchNo + ")");
//
//
//    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

//    @Override
//    public void onDestroy() {
//        super.onDestroy();
////        batchProcessor.stopBatchProcessing();
//        Log.d(TAG, "Service onDestroy");
//        if (wakeLock != null && wakeLock.isHeld()) {
//            wakeLock.release();
//        }
//    }
}

