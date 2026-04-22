package com.a2z.ttms.services;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;

import com.a2z.ttms.ListClass;
import com.a2z.ttms.controller.ApiController;
import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.controller.InternetCheck;
import com.a2z.ttms.db.DBHelper;
import com.a2z.ttms.model.OfflineModel;
import com.a2z.ttms.utils.NetworkUtils;

import java.util.ArrayList;


public class OfflineTicketService extends Service {
    Context context;
    private static final String TAG = "OfflineTicketService";
    private final Handler handler = new Handler();
    private Runnable runnable;


    @Override
    public void onCreate() {
        super.onCreate();
        context = this;
        Log.d(TAG, "OfflineTicketService onCreate");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "OfflineTicketService onStartCommand");

        runnable = new Runnable() {
            @Override
            public void run() {
//                if (InternetCheck.isInternetAvailable(context)) {
//                      MyLogger.error("OfflineTicketService : ","Internet Available");
//                    ApiController apiController = new ApiController();
//                    DBHelper dbHelper = new DBHelper(context);
//                    int offlineDataSize = dbHelper.getNoOfRows6();
//                      MyLogger.error("OfflineTicketService", "offlineDataSize: " + offlineDataSize);
//                    ListClass.dbIds.clear();
//
//                    int n = (int) Math.ceil((double) offlineDataSize / Constants.offlineUploadLimit);
//                    for (int z = 0; z < n; z++) {
//                        ArrayList<OfflineModel> list = dbHelper.getTable6(Constants.offlineUploadLimit, Constants.offlineUploadLimit * z);
//                        String getOfflineDataArray = list.get(0).getOfflineDataArray();
//                        boolean isPingSuccess = NetworkUtils.ping(context);
//                        if (isPingSuccess) {
//                            apiController.OfflineTicketIssuance(context, getOfflineDataArray, false,null);
//
//                        }
//                    }
//                }else{
//                      MyLogger.error("OfflineTicketService : ","No Internet");
//                }
//                handler.postDelayed(this, 1000); // Repeat every second (1000 milliseconds)
            }
        };

        // Start the initial execution of the Runnable
        handler.postDelayed(runnable, 1000);


        return START_STICKY; // Service will be restarted if it's killed by the system
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "OfflineTicketService onDestroy");
    }
}