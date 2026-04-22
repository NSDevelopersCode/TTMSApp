package com.a2z.ttms.services;

import android.content.Context;
import android.os.Handler;
import android.util.Log;

import com.a2z.ttms.controller.ApiController;
import com.a2z.ttms.controller.AppController;
import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.fragments.FragmentDashboard;
import com.a2z.ttms.log.MyLogger;
import com.a2z.ttms.sp.SP;

public class BatchProcessor {

    private static final int MINUTE_IN_MILLIS = 60 * 1000;
    String BatchNo = "5";
    String BatchWait = "2";
//    private static final int BATCH_NO_RANGE = 10;
    public String Tag = "BatchProcessor";
    private final Handler handler = new Handler();
//    SP sp= new
    private final Runnable batchRunnable = new Runnable() {
        @Override
        public void run() {
            double currentMinutes = (int) (System.currentTimeMillis() / MINUTE_IN_MILLIS) % batchWait;
              MyLogger.error(Tag, "minutesNow : " + currentMinutes + ": BATCH_NO " + batchNo % batchWait);
            if (currentMinutes == batchNo % batchWait) {
//            if (currentMinutes % batchWait==0) {
                // Call your API here
                  MyLogger.error(Tag, "minutesNow and BATCH_NO Matched CALL API");
                  MyLogger.error(Tag, "now wait for " + batchWait + " minutes");
                if (Constants.getDeviceId(context) != "") {
                    ApiController apiController= new ApiController();
                    if(FragmentDashboard.getActivity!=null){
                        apiController.checkUpdate(context, false, true, FragmentDashboard.getActivity,false);
                        apiController.uploadChallan(context);
                    }

                }
                // Recall the same method after BatchWait
                handler.postDelayed(batchRunnable, (long) (batchWait * MINUTE_IN_MILLIS));
                  MyLogger.error(Tag, "Recall the same method after " + batchWait + " minutes");
            } else {
                // Recall the same method after 1 minute
                  MyLogger.error(Tag, "Recall the same method after 1 minute");
                handler.postDelayed(batchRunnable, MINUTE_IN_MILLIS);
            }
        }
    };

    private int batchNo;
    private double batchWait;
    Context context;

    public void startBatchProcessing(Context context) {
        SP sp = new SP();
        BatchNo = sp.loadPreferences(context, "BatchNo");
        BatchWait = sp.loadPreferences(context, "BatchWaitingMinutes");

        this.batchNo =  Integer.parseInt(BatchNo);
        this.batchWait = Double.parseDouble(BatchWait);
        this.context = context;
        batchRunnable.run();
    }

    public void stopBatchProcessing() {
          MyLogger.error(Tag, "stopBatchProcessing Call");
        if (batchRunnable != null) {
            handler.removeCallbacks(batchRunnable);

        }
    }
}