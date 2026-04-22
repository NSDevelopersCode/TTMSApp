package com.a2z.ttms.fragments;


import static android.content.Context.TELEPHONY_SERVICE;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Handler;
import android.telephony.PhoneStateListener;
import android.telephony.SignalStrength;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.a2z.ttms.MainActivity;
import com.a2z.ttms.MyDialogue;
import com.a2z.ttms.R;
import com.a2z.ttms.controller.ApiController;
import com.a2z.ttms.controller.AppConstants;
import com.a2z.ttms.controller.AppController;
import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.controller.InternetCheck;
import com.a2z.ttms.db.ConnectivityReceiver;
import com.a2z.ttms.db.DBHelper;
import com.a2z.ttms.log.MyLogger;
import com.a2z.ttms.model.OfflineModel;
import com.a2z.ttms.services.BatchProcessor;
import com.a2z.ttms.services.BatchService;
import com.a2z.ttms.services.OfflineTicketService;
import com.a2z.ttms.sp.SP;
import com.a2z.ttms.utils.NetworkUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class FragmentDashboard extends Fragment {
    View view;
    ImageView rl1, rl2, rl3, rl4;
    //        public static ConnectivityReceiver connectivityReceiver;
    public static Context context;
    public static FragmentActivity getActivity;
    String BatchNo = "6";
    String BatchWait = "1";


    @Override
    public void onResume() {
        MainActivity.isDashboard = true;
        ((MainActivity) getActivity()).getData();
        MyLogger.error("FragmentDashboard", "onResume");

        super.onResume();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MainActivity.isDashboard = true;
        MainActivity.isSubmitted = false;

        context = getActivity();
        getActivity = getActivity();
    }

    // Create a BroadcastReceiver for ACTION_FOUND.
    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                // Discovery has found a device. Get the BluetoothDevice
                // object and its info from the Intent.
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                String deviceName = device.getName();
                String deviceHardwareAddress = device.getAddress(); // MAC address
            }
        }
    };


    @Override
    public void onDestroy() {
        super.onDestroy();
//        try {
//            getActivity().unregisterReceiver(connectivityReceiver);
//        } catch (Exception e) {
//            // already registered
//        }


    }

    @Override
    public void onDestroyView() {
        MyLogger.error("onDestroyView", "onDestroyView");
//        try {
//            getActivity().unregisterReceiver(connectivityReceiver);
//
//        } catch (Exception e) {
//
//        }
        super.onDestroyView();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.content_home_challan_js, container, false);

        rl1 = view.findViewById(R.id.rl19);
        rl2 = view.findViewById(R.id.rl29);
        rl3 = view.findViewById(R.id.rl39);
        rl4 = view.findViewById(R.id.rl49);


//       TextView tv2 = view.findViewById(R.id.tv2);
//        batteryLevelTextView = view.findViewById(R.id.battery_level);

        // Get signal strength
//        TelephonyManager telephonyManager = (TelephonyManager) getActivity.getSystemService(TELEPHONY_SERVICE);
//        PhoneStateListener phoneStateListener = new PhoneStateListener() {
//            @Override
//            public void onSignalStrengthsChanged(SignalStrength signalStrength) {
//                super.onSignalStrengthsChanged(signalStrength);
//                // Signal strength is given in dBm
//                int signalDbm = signalStrength.getCdmaDbm();
////                tv1.setText("Signal Strength: " + signalDbm + " dBm");
//            }
//        };
//        telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_SIGNAL_STRENGTHS);
//
//        // Get battery level
//        IntentFilter batteryIntentFilter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
//        Intent batteryStatusIntent =getActivity. registerReceiver(null, batteryIntentFilter);
//        if (batteryStatusIntent != null) {
//            int batteryLevel = batteryStatusIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
//            int batteryScale = batteryStatusIntent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
//            int batteryPercentage = (batteryLevel * 100) / batteryScale;
//            tv1.setText("Battery Level: " + batteryPercentage + "%");
//        }


//        new SP().savePreferences(context, "BatchNo", "8");
//        new SP().savePreferences(context, "apiCall", "false");
        try {
            String TOName = "";

            SP sp = new SP();
            String payNowMinutes = sp.loadPreferences(context, "payNowMinutes");
//            if (payNowMinutes == Constants.empty) {
                sp.savePreferences(getActivity(), "payNowMinutes", "15");
//            }

            String AuthUserArray = sp.loadPreferences(getActivity(), "AuthUserArray");
            try {
                JSONArray jsonArray = new JSONArray(AuthUserArray);
                JSONObject tableObject = jsonArray.getJSONObject(0);
                TOName = tableObject.getString("TOName");
            } catch (JSONException e) {
                TOName = "";
                e.printStackTrace();
                MyLogger.error("", e.getMessage());
            }
            MainActivity.toName.setText(TOName);
        } catch (Exception e) {

        }
//        SP sp= new SP();
//              sp  .savePreferences(context, "offlineNo",   "3770");


//        boolean isPingSuccess = NetworkUtils.ping(context);
//        if(!isPingSuccess){
//            Toast.makeText(context, "Ping Error", Toast.LENGTH_SHORT).show();
//        }else {
//
//        }
//          MyLogger.error("isPingSuccess", "isPingSuccess : " + isPingSuccess);

//        connectivityReceiver = new ConnectivityReceiver();
//        try {
//            if (connectivityReceiver != null) {
//                IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
//                getActivity().registerReceiver(connectivityReceiver, filter);
//            }
//        } catch (Exception e) {
//
//        }

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
        } else {
            ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.SEND_SMS}, 1);
        }


        final BluetoothAdapter mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

//        new DBHelper(getActivity()).a();



        if(Constants.isDemo){
//    if (FragmentDashboard.getActivity != null) {
//        ApiController app= new ApiController();
//        app.uploadCancelChallans(getActivity);
//
//    }
//    new DBHelper(context).a();
//    new DBHelper(context).deleteTable15byId(context, "9");

//    SP sp= new SP();
//    sp.savePreferences(context, "reprintMinutes", "1");

//    ApiController apiController = new ApiController();
//    apiController.downloadAllRecord(context, getActivity());
}


        MyLogger.error("FragmentDashboard ", "Offline mode " + new AppController().isOfflineMode(getActivity()));

//        SP sp = new SP();
//        Intent batchService = new Intent(getActivity(), BatchService.class);
//        getActivity().startService(batchService);
//        BatchNo = sp.loadPreferences(context, "BatchNo");
//        BatchWait = sp.loadPreferences(context, "BatchWaitingMinutes");
//        new BatchProcessor().startBatchProcessing(context,Integer.parseInt(BatchNo),Double.parseDouble(BatchWait));

//        Intent serviceIntent = new Intent(getActivity(), OfflineTicketService.class);
//        getActivity().startService(serviceIntent);


        rl1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                MainActivity.isWebView = false;

                ((MainActivity) getActivity()).loadFragment(
                        AppConstants.FragmentNames.violatorInfo, Constants.empty, new OfflineModel()
                );
            }
        });
        rl2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                MainActivity.isWebView = false;

                ((MainActivity) getActivity()).loadFragment(AppConstants.FragmentNames.printAll, Constants.printPayNow, new OfflineModel());


            }
        });
        rl3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                MainActivity.isWebView = false;

                ((MainActivity) context).loadFragment(
                        AppConstants.FragmentNames.todaySummary, Constants.empty, new OfflineModel()
                );



//                boolean isUpdated = new DBHelper(getActivity()).updateJsonObject(context, "23910053745");
//                Log.e("isUpdatedisUpdated",""+isUpdated);

//                if (InternetCheck.isInternetAvailable(getActivity())) {
//                    new ApiController().summaryReport(getActivity(), getActivity());
//                } else {
//                    Toast.makeText(getActivity(), "No Internet", Toast.LENGTH_LONG).show();
//                }


            }
        });
        rl4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                MainActivity.isDashboard = true;
                MainActivity.isWebView = false;

//
//                MyDialogue myDialogue = new MyDialogue();
//                String htmlContent = "<iframe width=\"300\" height=\"615\"\n" +
//                        "src=\"https://www.youtube.com/embed/tgbNymZ7vqY\">\n" +
//                        "</iframe>";
//
//                myDialogue.showCustomDialog(context,getActivity(), htmlContent,Constants.GetSoftwareUpdate);
                try {
                    if (InternetCheck.isInternetAvailable(getActivity())) {
                        new ApiController().GenerateDeposit(getActivity());
                    } else {
                        Toast.makeText(getActivity(), "No Internet Available", Toast.LENGTH_LONG).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(getActivity(), "Exception Issue Challan : " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });

        return view;
    }

}
