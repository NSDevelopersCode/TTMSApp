package com.a2z.ttms.fragments;

import static android.content.Context.INPUT_METHOD_SERVICE;

import static com.a2z.ttms.controller.AppController.TAG;

import android.Manifest;
import android.app.Activity;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GestureDetectorCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.a2z.ttms.BuildConfig;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.a2z.ttms.DateTimeUtils;
import com.a2z.ttms.ListClass;
import com.a2z.ttms.MainActivity;
import com.a2z.ttms.R;
import com.a2z.ttms.ReceiptValidator;
import com.a2z.ttms.blue.BluetoothService;
import com.a2z.ttms.blue.DeviceListActivity;
import com.a2z.ttms.controller.ApiController;
import com.a2z.ttms.controller.AppConstants;
import com.a2z.ttms.controller.AppController;
import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.controller.InternetCheck;
import com.a2z.ttms.controller.ProgressResponseBody;
import com.a2z.ttms.db.DBHelper;
import com.a2z.ttms.log.MyLogger;
import com.a2z.ttms.model.OfflineModel;
import com.a2z.ttms.model.request.RequestObjectTicketIssuance;
import com.a2z.ttms.sp.SP;
import com.a2z.ttms.utils.NetworkUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Objects;
import java.util.Set;

public class FragmentSignIn extends Fragment {
    View view;
    public static FragmentActivity getActivity;
    Context context;
    Button btn1;
    EditText etUserName;
    EditText etPassword;
    LinearLayout llIMEI;
    TextView text;
    TextView forgotPassword;
    TextView btnSync;
    //    private String username = "1000";
//    private String passworD = "1234";
    int i = 11;
    private final String username = "";
    private final String passworD = "";

    ApiController apiController;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MainActivity.isDashboard = true;
        MainActivity.isSubmitted = false;
        context = getActivity();
        getActivity = getActivity();
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_login, container, false);
        getActivity = getActivity();
//        Button crashButton = new Button(getActivity());
//        crashButton.setText("Test Crash");
//        crashButton.setOnClickListener(new View.OnClickListener() {
//            public void onClick(View view) {
//                throw new RuntimeException("Test Crash"); // Force a crash
//            }
//        });
//
//      getActivity().  addContentView(crashButton, new ViewGroup.LayoutParams(
//                ViewGroup.LayoutParams.MATCH_PARENT,
//                ViewGroup.LayoutParams.WRAP_CONTENT));


        MainActivity.drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);

        llIMEI = view.findViewById(R.id.llIMEI);
        text = view.findViewById(R.id.tvText);
        forgotPassword = view.findViewById(R.id.fp);
        btnSync = view.findViewById(R.id.btnSync);
        text.setText("Login with authorize credentials".toUpperCase());
        TextView versionTextView = view.findViewById(R.id.versionTextView);
        try {
            String versionName = BuildConfig.VERSION_NAME;
            versionTextView.setText("Version " + versionName);
        } catch (Exception e) {
            versionTextView.setText(e.getMessage());
        }

        SP sp = new SP();
        String payNowMinutes = sp.loadPreferences(context, "payNowMinutes");
        if (payNowMinutes == Constants.empty) {
            sp.savePreferences(getActivity(), "payNowMinutes", "15");
        }


        forgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ((MainActivity) context).loadFragment(
                        AppConstants.FragmentNames.forgotPassword,
                        Constants.empty, new OfflineModel());
            }
        });
        btnSync.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    if (InternetCheck.isInternetAvailable(getActivity())) {
//                        if (FragmentDashboard.getActivity != null) {
                            apiController.checkUpdate(getActivity(), true, false, getActivity,true);
//                        }
                    } else {
                        Toast.makeText(getActivity(), "No Internet Available", Toast.LENGTH_LONG).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(getActivity(), e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });


//        text.texta
        llIMEI.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {

                try {
                    String str = Constants.getDeviceId(context);
                    text.setText(str);
                } catch (ExceptionInInitializerError e) {
                    MyLogger.error("", e.getMessage());
                }

                return false;
            }
        });

        etUserName = view.findViewById(R.id.username);
        etPassword = view.findViewById(R.id.password);
        etUserName.setText(username);
        etPassword.setText(passworD);
        apiController = new ApiController();

//        Intent serverIntent = new Intent(context, DeviceListActivity.class);
//        startActivityForResult(serverIntent, Constants.REQUEST_CONNECT_DEVICE);
//        ApiController apiController = new ApiController();

        btn1 = view.findViewById(R.id.login);
        btn1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                ReceiptValidator.validateOfflineReceipt("abcabbcabc");


//                String string_to_be_converted_to_MD5 = "Shakeel Shafiq";
//                String MD5_Hash_String = ReceiptValidator.md5(string_to_be_converted_to_MD5);
//                System.out.println(MD5_Hash_String);


                apiController.userName = etUserName.getText().toString();
                apiController.password = etPassword.getText().toString();

                if (InternetCheck.isInternetAvailable(context)) {
                    if (!(etUserName.getText().toString().isEmpty() || etPassword.getText().toString().isEmpty())) {

                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE)
                                != PackageManager.PERMISSION_GRANTED) {
                            // Permission is not granted, request it
                            ActivityCompat.requestPermissions((Activity) context,
                                    new String[]{Manifest.permission.READ_PHONE_STATE},
                                    1);
                        } else {
                            String strDeviceId = Constants.getDeviceId(context);
                            if (strDeviceId.trim().equals(Constants.empty)) {
                                Toast.makeText(getActivity(), "Device Id Missing", Toast.LENGTH_SHORT).show();
                            } else {
//                                boolean isPingSuccess = NetworkUtils.ping(context);
//                                if (isPingSuccess) {
//                                    apiController.AuthenticateUser(context, getActivity());
//                                }
                                apiController.AuthenticateUser(context, getActivity());
                            }

                        }
                    } else {
                        Toast.makeText(getActivity(), "Enter User Name and Password", Toast.LENGTH_LONG).show();
                    }
                } else {

                    boolean b = new AppController().isOfflineMode(getActivity());
                    if (b) {
                        String AuthUserArray = new SP().loadPreferences(context, "AuthUserArray");
//                    Objects.equals(AuthUserArray, new String(Constants.empty));

                        boolean isAlreadyLogin = Objects.equals(AuthUserArray, "empty");
                        if (isAlreadyLogin) {
                            if (!InternetCheck.isInternetAvailable(context)) {
                                Toast.makeText(getActivity(), "No Internet", Toast.LENGTH_LONG).show();
                            }
                        } else {
                            MyLogger.error("jsonStringx", AuthUserArray);
                            try {
                                JSONArray jsonArray = new JSONArray(AuthUserArray);
                                JSONObject tableObject = jsonArray.getJSONObject(0);
                                int POSUserID = tableObject.getInt("POSUserID");
                                String POSPassword = tableObject.getString("POSPassword");
                                boolean pass = true;
                                boolean id = true;
                                try {
                                    pass = Integer.parseInt(etPassword.getText().toString()) != Integer.parseInt(POSPassword);
                                    id = Integer.parseInt(etUserName.getText().toString()) != POSUserID;
                                } catch (Exception e) {
                                    pass = true;
                                    id = true;
                                    Toast.makeText(getActivity(), e.getMessage(), Toast.LENGTH_LONG).show();
                                }
                                if (id) {
                                    Toast.makeText(getActivity(), "Incorrect Username", Toast.LENGTH_LONG).show();
                                } else if (pass) {
                                    Toast.makeText(getActivity(), "Incorrect password", Toast.LENGTH_LONG).show();
                                } else {
                                    MyLogger.error("jsonString", AuthUserArray);
                                    new SP().savePreferences(context, "isLogin", "true");
                                    ((MainActivity) context).loadFragment(AppConstants.FragmentNames.dashboard, Constants.empty, new OfflineModel());
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }
                    } else {
                        Toast.makeText(getActivity(), "Internet not available", Toast.LENGTH_LONG).show();
                    }
                }
            }
        });

        return view;
    }

}
