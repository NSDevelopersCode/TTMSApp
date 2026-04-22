package com.a2z.ttms.db;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;
import android.widget.Toast;

import com.google.gson.JsonObject;
import com.a2z.ttms.ListClass;
import com.a2z.ttms.MainActivity;
import com.a2z.ttms.controller.ApiController;
import com.a2z.ttms.controller.AppController;
import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.controller.InternetCheck;
import com.a2z.ttms.fragments.FragmentVehicleType;
import com.a2z.ttms.model.AuthenticationObject;
import com.a2z.ttms.model.OfflineModel;
import com.a2z.ttms.model.ProductObject;
import com.a2z.ttms.model.TicketObject;
import com.a2z.ttms.model.TicketViolationsObject;
import com.a2z.ttms.model.request.Req4;
import com.a2z.ttms.model.request.RequestObjectTicketIssuance;
import com.a2z.ttms.sp.SP;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ConnectivityReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {

        ConnectivityManager connectivityManager =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if (connectivityManager != null) {
            NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
            if (activeNetworkInfo != null && activeNetworkInfo.isConnected()) {
                MainActivity.  internet="Status: Connected";
//                tv2.setText("");
            } else {
                MainActivity.  internet="Status: Disconnected";
//                tv2.setText("Status: Disconnected");
            }
        }
//        if (InternetCheck.isInternetAvailable(context)) {
//            MainActivity.internet = "Data : Connected";
//        } else {
//            MainActivity.internet = "Data : Disconnected";
//        }
      /*  if (InternetCheck.isInternetAvailable(context)) {
            ApiController apiController = new ApiController();
            DBHelper dbHelper = new DBHelper(context);
            int offlineDataSize = dbHelper.getNoOfRows6();
              MyLogger.error("offlineDataSize", "offlineDataSize: " + offlineDataSize);
            ListClass.dbIds.clear();

            int n = (int) Math.ceil((double) offlineDataSize / Constants.offlineUploadLimit);
            for (int z = 0; z < n; z++) {
                ArrayList<OfflineModel> list = dbHelper.getTable6(Constants.offlineUploadLimit, Constants.offlineUploadLimit * z);
                String getOfflineDataArray = list.get(0).getOfflineDataArray();
                apiController.OfflineTicketIssuance(context, getOfflineDataArray, false);
            }
        }*/
    }
}
