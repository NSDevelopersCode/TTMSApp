package com.a2z.ttms;


import static com.a2z.ttms.controller.Constants.TAG;
import static com.a2z.ttms.controller.Constants.sp;

import android.Manifest;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.telephony.PhoneStateListener;
import android.telephony.SignalStrength;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.MenuItem;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.a2z.ttms.R;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.messaging.FirebaseMessaging;
import com.a2z.ttms.blue.PrintFragment2;
import com.a2z.ttms.controller.ApiController;
import com.a2z.ttms.controller.AppConstants;
import com.a2z.ttms.controller.AppController;
import com.a2z.ttms.controller.AppUtils;
import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.controller.InternetCheck;
import com.a2z.ttms.db.DBHelper;
import com.a2z.ttms.fragments.FragmentDashboard;
import com.a2z.ttms.fragments.FragmentDetailSummary;
import com.a2z.ttms.fragments.FragmentForgotPass;
import com.a2z.ttms.fragments.FragmentOfflineChallan;
import com.a2z.ttms.fragments.FragmentPrint;
import com.a2z.ttms.fragments.FragmentReviewChallan;
import com.a2z.ttms.fragments.FragmentSignIn;
import com.a2z.ttms.fragments.FragmentTodaySummary;
import com.a2z.ttms.fragments.FragmentUpdateAvailable;
import com.a2z.ttms.fragments.FragmentVehicleInfo;
import com.a2z.ttms.fragments.FragmentVehicleType;
import com.a2z.ttms.fragments.FragmentViolationInfo;
import com.a2z.ttms.fragments.FragmentViolatorInfo;
import com.a2z.ttms.log.AppLog;
import com.a2z.ttms.log.MyLogger;
import com.a2z.ttms.model.OfflineModel;

import com.a2z.ttms.services.BatchService;
import com.a2z.ttms.sp.SP;
import com.a2z.ttms.utils.NetworkUtils;

import java.util.List;
import java.util.Objects;


public class MainActivity extends FragmentActivity implements NavigationView.OnNavigationItemSelectedListener {

    Fragment fragment;
    ImageView back;
    public static boolean isSubmitted = false;
    public static boolean isDashboard = false;
    public static boolean isWebView = false;
    public static WebView webView;
    public static Intent batchService = null;
    public static Intent serviceIntent = null;
    public static String internet = "";

    public static String fcmToken = "";
    ApiController apiController;
    AppController appController;
    public static DrawerLayout drawer;
    public static Switch switchOfflineOnline;
    public static TextView toName, count;
    public static ImageView imageView;
    private static final int REQUEST_BLUETOOTH_SCAN = 1;
    private static final int REQUEST_BLUETOOTH_CONNECT = 2;
    private static final int REQUEST_READ_PHONE_STATE_PERMISSION = 3;
    private static final int REQUEST_SEND_SMS_PERMISSION = 4;
    TextView tv1;
    TextView tv2;
    TextView tv3;
    int signalThresholdStrong = -70; // Example threshold for strong signal in dBm
    private TelephonyManager telephonyManager;
    private static final int REQUEST_BATTERY_OPTIMIZATIONS = 1;




    public  boolean isAppInstalled(Context context, String packageName) {
        PackageManager packageManager = context.getPackageManager();
        try {
            // Get a list of installed packages
            for (PackageInfo packageInfo : packageManager.getInstalledPackages(0)) {
                if (packageInfo.packageName.equals(packageName)) {
                    return true; // The app is installed
                }
            }
        } catch (Exception e) {
            Log.e("packageInfo003", "Error checking for app: " + packageName, e);
        }
        return false; // The app is not installed
    }
    public  boolean isAppInstalled6(Context context, String packageName) {
        PackageManager packageManager = context.getPackageManager();
        try {
            List<ApplicationInfo> apps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA);
            for (ApplicationInfo appInfo : apps) {
                Log.e("packageInfo003",""+appInfo.packageName);

                if (appInfo.packageName.equals(packageName)) {
                    return true; // The app is installed
                }
            }
        } catch (Exception e) {
            Log.e("packageInfo003", "Error checking for app: " + packageName, e);
        }
        return false; // The app is not installed
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        checkBatteryOptimizations();
        MyLogger.setDebugMode(Constants.isDemo);

        tv1 = findViewById(R.id.tv1);
        tv2 = findViewById(R.id.tv2);
        tv3 = findViewById(R.id.tv3);
        tv3.setText("Data: Disconnected");

        // Register the battery status receiver
        IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        registerReceiver(batteryStatusReceiver, filter);
        telephonyManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        startNetworkCallback();
        // Start listening for signal strength changes
        telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_SIGNAL_STRENGTHS);


        back = findViewById(R.id.imageviewMenu);
        apiController = new ApiController();
        appController = new AppController();
//        fcm();
        permissions();
        hideKeyboard();
//        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);



        drawer = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);
        SP sp = new SP();

        View headerView = navigationView.getHeaderView(0);
        toName = headerView.findViewById(R.id.toName);
        imageView = headerView.findViewById(R.id.imageView);
        imageView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                if (Constants.isDemo) {
                    boolean b2 = Boolean.parseBoolean(sp.loadPreferences(getApplicationContext(), "isLogAllowed"));
                    MyDialogue myDialogue = new MyDialogue();
                    if (FragmentDashboard.getActivity != null) {
//                        if (b2) {
//                        myDialogue.showCustomDialog(MainActivity.this, FragmentDashboard.getActivity, AppLog.readLog(getApplicationContext()).replace("\n", "<br/>"), 0, true, false);

//                        }
                    }
                }

                return false;
            }
        });
        switchOfflineOnline = headerView.findViewById(R.id.switchOfflineOnline);
        boolean offlineMode = false;
        boolean disableSwitch = true; // Replace this with your actual condition

        switchOfflineOnline.setEnabled(!disableSwitch);
        {
            boolean b = appController.isOfflineMode(getApplicationContext());
            if (b) {
                switchOfflineOnline.setChecked(false);
                if (Constants.isDemo) {
                    switchOfflineOnline.setText("Offline Mode\n"+"Demo");
                }else{
                    switchOfflineOnline.setText("Offline Mode");
                }

                offlineMode = false;
            } else {
                switchOfflineOnline.setChecked(true);
                if (Constants.isDemo) {
                    switchOfflineOnline.setText("Online Mode\n"+"Demo");
                }else{
                    switchOfflineOnline.setText("Online Mode");
                }

                offlineMode = true;

            }
        }

        switchOfflineOnline.setChecked(offlineMode);

        count = headerView.findViewById(R.id.count);
        toName.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                DBHelper dbHelper = new DBHelper(getApplicationContext());
                String s1 = DBHelper.Table1 + " : " + dbHelper.countVehicleCategories() + "\n";
                String s2 = DBHelper.Table2 + " : " + dbHelper.countVehicles() + "\n";
                String s3 = DBHelper.Table3 + " : " + dbHelper.countViolations() + "\n";
                String s4 = DBHelper.Table4 + " : " + dbHelper.countSubViolations() + "\n";
                String s5 = DBHelper.Table5 + " : " + dbHelper.countVehicleViolationsMapping() + "\n";
                String s6 = DBHelper.Table7 + " : " + dbHelper.countOffenderType() + "\n";
                String s7 = DBHelper.Table8 + " : " + dbHelper.countDocType() + "\n";
                String s8 = DBHelper.Table9 + " : " + dbHelper.countTerminals() + "\n";
                String s9 = DBHelper.Table10 + " : " + dbHelper.countVehicleDistricts() + "\n";
                String s10 = DBHelper.Table6 + " : " + dbHelper.getNoOfRows6() + "\n";
                String s11 = DBHelper.Table11 + " : " + dbHelper.getNoOfRows11() + "\n";
                String s12 = DBHelper.Table12 + " : " + dbHelper.getNoOfRows12() + "\n";
                String s13 = DBHelper.Table13 + " : " + dbHelper.getNoOfRows13() + "\n";
                String s14 = "";
                boolean isAllowed = Boolean.parseBoolean(sp.loadPreferences(getApplicationContext(), "AllowOfflineSMS"));
                if (isAllowed) {
                    s14 = "Offline SMS Allowed" + "\n";
                } else {
                    s14 = "Offline SMS Not Allowed" + "\n";
                }

                String s15 = "offlineAmountLimit: " + sp.loadPreferences(getApplicationContext(), "offlineAmountLimit") + "\n";
                String s16 = "totalLimit: " + sp.loadPreferences(getApplicationContext(), "totalLimit") + "\n";
                String s17 = "Batch No: " + sp.loadPreferences(getApplicationContext(), "BatchNo") + "\n";
                String s18 = "Batch Wait: " + sp.loadPreferences(getApplicationContext(), "BatchWaitingMinutes") + "\n";

                String p1 = "Thermal Printer\n";
                String p2 = "HHU Device\n";
                String p = "";
                if (ApplicationUtils.isHHU(getApplicationContext())) {
                    p = p2;
                } else {
                    p = p1;
                }

                String str = p + s1 + s2 + s3 + s4 + s5 + s6 + s7 + s8 + s9 + s10 + s11 + s12 + s13 + s14 + s15 + s16 + s17 + s18;
                MyDialogue myDialogue = new MyDialogue();
                if (FragmentDashboard.getActivity != null) {
                    myDialogue.showCustomDialog(MainActivity.this, FragmentDashboard.getActivity, str, 0, true, false);

                }
                return false;
            }
        });
        toName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
            }
        });

        String isLogin = sp.loadPreferences(getApplicationContext(), "isLogin");
        if (Objects.equals(isLogin, Constants.empty)) {
            loadFragment(AppConstants.FragmentNames.signIn, Constants.empty, new OfflineModel());
        } else if (Objects.equals(isLogin, "true")) {
            loadFragment(AppConstants.FragmentNames.dashboard, Constants.empty, new OfflineModel());
        } else {
            loadFragment(AppConstants.FragmentNames.signIn, Constants.empty, new OfflineModel());
        }

        MyLogger.error("BatchProcessor", "batchService  " + batchService);
        if (batchService == null) {
            batchService = new Intent(MainActivity.this, BatchService.class);
            MyLogger.error("BatchProcessor", "batchService " + batchService);
            MyLogger.error("BatchProcessor", "BatchService Init");
            startService(batchService);
        }

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!drawer.isDrawerOpen(GravityCompat.END)) {
                    updateSwitch();
                    drawer.openDrawer(GravityCompat.END);
                }
            }
        });
//        String packageName = "com.etea.profile"; // Replace with the package name of the app you want to check
//        boolean isAppInstalled = isAppInstalled(getApplicationContext(),packageName);
//
//        if (isAppInstalled) {
//            // The app is installed
//            Toast.makeText(this, "App is installed", Toast.LENGTH_SHORT).show();
//        } else {
//            // The app is not installed
//            Toast.makeText(this, "App is not installed", Toast.LENGTH_SHORT).show();
//        }
    }


    public void updateSwitch() {
        boolean b = appController.isOfflineMode(getApplicationContext());
        if (b) {
            MainActivity.switchOfflineOnline.setChecked(false);
            if (Constants.isDemo) {
                switchOfflineOnline.setText("Offline Mode\n"+"Demo");
            }else{
                switchOfflineOnline.setText("Offline Mode");
            }

        } else {
            MainActivity.switchOfflineOnline.setChecked(true);
            if (Constants.isDemo) {
                switchOfflineOnline.setText("Online Mode\n"+"Demo");
            }else{
                switchOfflineOnline.setText("Online Mode");
            }
        }
    }

    protected void setFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.mainLinearLayout, fragment);
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commit();
    }


    @Override
    public void onBackPressed() {
        try {
            if (drawer.isDrawerOpen(GravityCompat.END)) {
                drawer.closeDrawer(GravityCompat.END);
            } else {
                if (isSubmitted) {
                    finish();
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent); // Start the launcher activity to reopen the app
                    isSubmitted = false;
                    appController.clearSP(getApplicationContext());
                    appController.clearAllLists();
                }
                try {
                    if (appController.mService != null) {
                        appController.mService.stop();
                    }
                } catch (Exception e) {
                    MyLogger.error("onBackPressed", "Exception1 " + e.getMessage());
                }

                if (isDashboard) {
                    finish();
                } else {
                    if (isWebView) {
                        if (webView.canGoBack()) {
                            webView.goBack();
                        } else {
                            isWebView = false;
                            super.onBackPressed();
                        }
                    } else {
                        super.onBackPressed();
                    }
                }
            }
        } catch (Exception e) {
            MyLogger.error("onBackPressed", "Exception2 " + e.getMessage());
        }

    }

    @Override
    protected void onPause() {
        super.onPause();
//        finish();  // This closes the app when it's minimized

        if (batteryStatusReceiver != null) {
            unregisterReceiver(batteryStatusReceiver);
            batteryStatusReceiver = null; // Set it to null to indicate it's unregistered
        }
    }

    @Override
    protected void onStop() {




        if (batteryStatusReceiver != null) {
            unregisterReceiver(batteryStatusReceiver);
            batteryStatusReceiver = null; // Set it to null to indicate it's unregistered
        }
        super.onStop();
    }

    @SuppressWarnings("StatementWithEmptyBody")
    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        // Handle navigation view item clicks here.
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            FragmentManager fragmentManager = getSupportFragmentManager();
            fragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
            loadFragment(AppConstants.FragmentNames.dashboard, Constants.empty, new OfflineModel());
            MainActivity.isDashboard = true;
            MainActivity.isWebView = false;
        } else if (id == R.id.nav_issue_challan) {
            MainActivity.isDashboard = false;
            MainActivity.isWebView = false;

            try {
                if (InternetCheck.isInternetAvailable(getApplicationContext())) {
                    boolean isPingSuccess = NetworkUtils.ping(MainActivity.this);
                    if (isPingSuccess) {
                        apiController.GenerateDeposit(MainActivity.this);
                    }

                } else {
                    Toast.makeText(getApplicationContext(), "No Internet Available", Toast.LENGTH_LONG).show();
                }
            } catch (Exception e) {
                Toast.makeText(getApplicationContext(), "Exception Issue Challan : " + e.getMessage(), Toast.LENGTH_LONG).show();
            }

        } else if (id == R.id.nav_my_challan) {
            int getRows = new DBHelper(getApplicationContext()).getNoOfRows6();
            MyLogger.error("offline Challan Count : ", "" + getRows);
            if (getRows > 0) {
                MainActivity.isDashboard = false;
                MainActivity.isWebView = false;

                ListClass.depositSlipList.clear();
                loadFragment(AppConstants.FragmentNames.offlineTickets, Constants.empty, new OfflineModel());
            } else {
                Toast.makeText(this, "No Record Found", Toast.LENGTH_SHORT).show();
            }
        }
        if (id == R.id.reports) {
            MainActivity.isDashboard = true;
            if (!isWebView) {
                if (InternetCheck.isInternetAvailable(getApplicationContext())) {
                    loadFragment(AppConstants.FragmentNames.printAll, Constants.printWebView, new OfflineModel());
                } else {
                    Toast.makeText(this, "No Internet", Toast.LENGTH_SHORT).show();
                }
            }
        }
        if (id == R.id.nav_pay) {
            MainActivity.isDashboard = false;
            MainActivity.isWebView = false;
            loadFragment(AppConstants.FragmentNames.printAll, Constants.printPayNow, new OfflineModel());

        } else if (id == R.id.nav_history) {
            Intent intent = new Intent();
            intent.setAction(Settings.ACTION_BLUETOOTH_SETTINGS);

            PackageManager packageManager = getPackageManager();
            if (intent.resolveActivity(packageManager) != null) {
                startActivity(intent);
            } else {
                Toast.makeText(this, "No Bluetooth Found", Toast.LENGTH_LONG).show();
            }
        } else if (id == R.id.nav_test) {
            MainActivity.isDashboard = false;
            MainActivity.isWebView = false;
            loadFragment(AppConstants.FragmentNames.printAll, Constants.printTest, new OfflineModel());
        } else if (id == R.id.nav_density) {
            MainActivity.isDashboard = false;
            MainActivity.isWebView = false;
            showCustomDialog();


        } else if (id == R.id.nav_sync) {
            try {
                if (InternetCheck.isInternetAvailable(getApplicationContext())) {
//                    boolean isPingSuccess = NetworkUtils.ping(this);
//                    if (isPingSuccess) {
                        MainActivity.isDashboard = true;
                        MainActivity.isWebView = true;
                        if (FragmentDashboard.getActivity != null) {
                            apiController.checkUpdate(MainActivity.this, true, false, FragmentDashboard.getActivity, false);
                            apiController.uploadChallan(FragmentDashboard.getActivity);
//                            apiController.uploadCancelChallans(FragmentDashboard.getActivity);
//
                        }
//                    }
                } else {
                    Toast.makeText(getApplicationContext(), "No Internet Available", Toast.LENGTH_LONG).show();
                }
            } catch (Exception e) {
                Log.e("Exception090",""+e.getMessage());
                Toast.makeText(getApplicationContext(), "Sync Button Exception: "+e.getMessage(), Toast.LENGTH_LONG).show();
            }
        } else if (id == R.id.nav_sign_out) {
            new SP().savePreferences(getApplicationContext(), "isLogin", "false");
            new SP().savePreferences(getApplicationContext(), "apiCall", "false");
            MainActivity.isDashboard = true;
            MainActivity.isWebView = false;

            finish();
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent); // Start the launcher activity to reopen the app
        }

        DrawerLayout drawer = findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.END);
        return true;
    }

    private void showCustomDialog() {
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_custom2, null);

        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(this);
        alertDialogBuilder.setView(dialogView);
        alertDialogBuilder.setTitle("Choose Printer Density");

        final AlertDialog alertDialog = alertDialogBuilder.create();

        RadioGroup radioGroup = dialogView.findViewById(R.id.radioGroup);
//        radioGroup.check();
        RadioButton radioButtonOption1 = dialogView.findViewById(R.id.radioButtonOption1);
        RadioButton radioButtonOption2 = dialogView.findViewById(R.id.radioButtonOption2);
        RadioButton radioButtonOption3 = dialogView.findViewById(R.id.radioButtonOption3);
        RadioButton radioButtonOption4 = dialogView.findViewById(R.id.radioButtonOption4);
        String density = new SP().loadPreferences(getApplicationContext(), "density");
        Log.e("density001", density);
        if (density.equals(Constants.empty)) {
            new SP().savePreferences(getApplicationContext(), "density", "10");
            radioButtonOption1.setChecked(true);
        } else if (density.equals("10")) {
            new SP().savePreferences(getApplicationContext(), "density", "10");
            radioButtonOption1.setChecked(true);
        } else if (density.equals("20")) {
            new SP().savePreferences(getApplicationContext(), "density", "20");
            radioButtonOption2.setChecked(true);
        } else if (density.equals("30")) {
            new SP().savePreferences(getApplicationContext(), "density", "30");
            radioButtonOption3.setChecked(true);
        } else if (density.equals("40")) {
            new SP().savePreferences(getApplicationContext(), "density", "40");
            radioButtonOption4.setChecked(true);
        }

        Button buttonOK = dialogView.findViewById(R.id.buttonOK);

        buttonOK.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Handle the selection
                if (radioButtonOption1.isChecked()) {
                    new SP().savePreferences(getApplicationContext(), "density", "10");
                    // Option 1 selected
                } else if (radioButtonOption2.isChecked()) {
                    new SP().savePreferences(getApplicationContext(), "density", "20");
                    // Option 2 selected
                } else if (radioButtonOption3.isChecked()) {
                    new SP().savePreferences(getApplicationContext(), "density", "30");
                    // Option 3 selected
                } else if (radioButtonOption4.isChecked()) {
                    new SP().savePreferences(getApplicationContext(), "density", "40");
                    // Option 4 selected
                }

                alertDialog.dismiss();
            }
        });

        alertDialog.show();
    }

    public void getData() {
        if (getIntent().getExtras() != null && getIntent().getExtras().containsKey("title")) {
            String value = getIntent().getStringExtra("ActionType");
            String title = getIntent().getStringExtra("title");
            String body = getIntent().getStringExtra("body");
            MyLogger.error("dataPayload001", value);
//            new AppController().getNotification(this, value, title, body);
        }
    }


    public void removeLastFragment() {
        FragmentManager fragmentManager = getSupportFragmentManager();
        if (fragmentManager.getBackStackEntryCount() > 0) {
            fragmentManager.popBackStack();
        }
    }

    public void loadFragment(AppConstants.FragmentNames name, String screenName, OfflineModel model) {

        switch (name) {
            case dashboard:
                fragment = new FragmentDashboard();
                setFragment(fragment);
                break;
            case vehicleInfo:
                fragment = new FragmentVehicleInfo();
                setFragment(fragment);
                break;
            case vehicleType:
                fragment = new FragmentVehicleType();
                setFragment(fragment);
                break;
            case violationInfo:
                fragment = new FragmentViolationInfo();
                setFragment(fragment);
                break;
            case violatorInfo:
                fragment = new FragmentViolatorInfo();
                setFragment(fragment);
                break;
            case signIn:
                fragment = new FragmentSignIn();
                setFragment(fragment);
                break;
            case detail:
                fragment = new FragmentDetailSummary();
                setFragment(fragment);
                break;
            case print:
                fragment = new FragmentReviewChallan();
                setFragment(fragment);
                break;
            case updateAvailable:
                fragment = new FragmentUpdateAvailable();
                setFragment(fragment);
                break;
            case printAll:
                fragment = new FragmentPrint(screenName, model);
                setFragment(fragment);
                break;
            case todaySummary:
                fragment = new FragmentTodaySummary();
                setFragment(fragment);
                break;
            case forgotPassword:
                fragment = new FragmentForgotPass();
                setFragment(fragment);
                break;

            case offlineTickets:
                fragment = new FragmentOfflineChallan();
                setFragment(fragment);
                break;
            case te:
                fragment = new PrintFragment2();
                setFragment(fragment);
                break;

        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case REQUEST_SEND_SMS_PERMISSION:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // Permission granted, you can now send SMS
                } else {
                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
                        // Request SMS send permission
                        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.SEND_SMS}, REQUEST_SEND_SMS_PERMISSION);
                    }
                    // Permission denied, handle accordingly (e.g., show a message or disable SMS functionality)
                }
                break;

            case REQUEST_READ_PHONE_STATE_PERMISSION:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // Permission granted, you can now read phone state
                } else {
                    // Permission denied, handle accordingly (e.g., show a message or disable phone state-related functionality)
                }
                break;

            case REQUEST_BLUETOOTH_SCAN:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // Permission granted, you can now read phone state
                } else {
                    // Permission denied, handle accordingly (e.g., show a message or disable phone state-related functionality)
                }
                break;

            case REQUEST_BLUETOOTH_CONNECT:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // Permission granted, you can now read phone state
                } else {
                    // Permission denied, handle accordingly (e.g., show a message or disable phone state-related functionality)
                }
                break;

            // Add more cases if you have other permissions to handle

        }
    }

    private void checkBatteryOptimizations() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            String packageName = getPackageName();
            PowerManager powerManager = (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (powerManager != null && !powerManager.isIgnoringBatteryOptimizations(packageName)) {
                // The permission is not granted, request it at runtime
                Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                intent.setData(Uri.parse("package:" + packageName));
                startActivityForResult(intent, REQUEST_BATTERY_OPTIMIZATIONS);
            }
        }
    }

    private void updateConnectionStatus() {
        ConnectivityManager connectivityManager =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        if (connectivityManager != null) {
            NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
            if (activeNetworkInfo != null && activeNetworkInfo.isConnected()) {
                internet = "Status: Connected";
//                tv2.setText("");
            } else {
                internet = "Status: Disconnected";
//                tv2.setText("Status: Disconnected");
            }
        }
    }

    private void updateSignalStrengthText(int signalDbm) {
        String signalStrengthText = "Signal Strength: " + signalDbm + " dBm";

//        if (InternetCheck.isInternetAvailable(getApplicationContext())) {
//            internet = "Data : Connected";
//        } else {
//            internet = "Data : Disconnected";
//        }
        if (signalDbm >= signalThresholdStrong) {
            // Display that the signal is strong
            tv2.setText("Signal: Good");
        } else {
            // Display that the signal is weak
            tv2.setText("Signal : Normal");
        }

        int signalStrengthValue = Math.min(100, Math.max(0, signalDbm + 140));
//        tv2.setText(signalStrengthText);

        // Update the ProgressBar
//        signalStrengthBar.setProgress(signalStrengthValue);


    }

    public void showAlert(String str) {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(getApplicationContext());
        // Setting Dialog Title
        alertDialog.setTitle("Alert");
        // Setting Dialog Message
        alertDialog.setMessage(str);
        // On pressing Settings button
        alertDialog.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
//                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
//                getApplicationContext().startActivity(intent);
            }
        });
        // on pressing cancel button
        alertDialog.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        // Showing Alert Message
        alertDialog.show();
    }

    private final PhoneStateListener phoneStateListener = new PhoneStateListener() {
        @Override
        public void onSignalStrengthsChanged(SignalStrength signalStrength) {
            super.onSignalStrengthsChanged(signalStrength);

            // Get signal strength in dBm
            int signalDbm = signalStrength.getCdmaDbm();

            // Update UI with real-time signal strength
            updateSignalStrengthText(signalDbm);
        }
    };
    private BroadcastReceiver batteryStatusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            boolean isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL;

            int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            int batteryPercentage = (level * 100) / scale;

            String batteryStatus;
            if (isCharging) {
                int chargePlug = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1);
                boolean usbCharge = chargePlug == BatteryManager.BATTERY_PLUGGED_USB;
                boolean acCharge = chargePlug == BatteryManager.BATTERY_PLUGGED_AC;

                if (usbCharge) {
                    batteryStatus = batteryPercentage + "%";
                } else if (acCharge) {
                    batteryStatus = batteryPercentage + "%";
                } else {
                    batteryStatus = batteryPercentage + "%";
                }
            } else {
                batteryStatus = batteryPercentage + "%";
            }

            tv1.setText(batteryStatus);
        }
    };

    private void startNetworkCallback() {
        ConnectivityManager connectivityManager =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        if (connectivityManager != null) {
            connectivityManager.registerDefaultNetworkCallback(new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(@NonNull Network network) {
                    runOnUiThread(() -> tv3.setText("Data: Connected"));
                }

                @Override
                public void onLost(@NonNull Network network) {
                    runOnUiThread(() -> tv3.setText("Data: Disconnected"));
                }

                @Override
                public void onCapabilitiesChanged(
                        @NonNull Network network, @NonNull NetworkCapabilities networkCapabilities) {
//                  MyLogger.error("",""+network);
                    // This method will be called when the network capabilities change,
                    // which includes changes like switching from mobile data to Wi-Fi.
                }
            });
        }
    }

    public void fcm() {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Log.w("FCM Token", "Fetching FCM registration token failed", task.getException());
                        return;
                    }

                    // Get the token and use it as needed
                    String token = task.getResult();
                    fcmToken = token;
                    Log.d("FCMToken", token);
                });


        FirebaseMessaging.getInstance().subscribeToTopic("TTMSTopic")
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "Subscribed to topic successfully");
                    } else {
                        MyLogger.error("Failed to subscribe to topic", task.getException().toString());
                    }
                });

    }

    public void permissions() {
        // Check if SMS send permission is granted
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            // Request SMS send permission
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.SEND_SMS}, REQUEST_SEND_SMS_PERMISSION);
        }
        // Check if Bluetooth permission is granted
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH) != PackageManager.PERMISSION_GRANTED) {
            // Request Bluetooth permission
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH}, REQUEST_BLUETOOTH_CONNECT);
        }
// Check if location permission is granted
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // Request location permission
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 5);
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            // Request location permission
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 6);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            // Request location permission
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 7);
        }
    }

    public void hideKeyboard() {

        View rootView = findViewById(R.id.mainLinearLayout);
        rootView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                if (imm.isAcceptingText()) {
                    imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                }
                return false;
            }
        });
    }

}
