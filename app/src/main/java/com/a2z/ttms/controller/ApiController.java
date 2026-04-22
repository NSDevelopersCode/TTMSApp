package com.a2z.ttms.controller;

import static android.content.Context.INPUT_METHOD_SERVICE;
import static com.a2z.ttms.controller.AppController.TAG;
import static com.a2z.ttms.fragments.FragmentDashboard.getActivity;

import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

import androidx.fragment.app.FragmentActivity;

import com.a2z.ttms.model.InvalidViolationModel;
import com.a2z.ttms.model.TicketViolationsObject;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.a2z.ttms.ListClass;
import com.a2z.ttms.MainActivity;
import com.a2z.ttms.MyDialogue;
import com.a2z.ttms.R;
import com.a2z.ttms.ReceiptValidator;
import com.a2z.ttms.UploadResponse;
import com.a2z.ttms.adapters.ContactsAdapter;
import com.a2z.ttms.adapters.DetailAdapter;
import com.a2z.ttms.db.DBHelper;
import com.a2z.ttms.fragments.FragmentDashboard;
import com.a2z.ttms.fragments.FragmentDetailSummary;
import com.a2z.ttms.fragments.FragmentOfflineChallan;
import com.a2z.ttms.fragments.FragmentPrint;
import com.a2z.ttms.fragments.FragmentReviewChallan;
import com.a2z.ttms.fragments.FragmentSignIn;
import com.a2z.ttms.fragments.FragmentTodaySummary;
import com.a2z.ttms.fragments.FragmentVehicleInfo;
import com.a2z.ttms.fragments.FragmentVehicleType;
import com.a2z.ttms.log.AppLog;
import com.a2z.ttms.log.MyLogger;
import com.a2z.ttms.model.AuthenticationObject;
import com.a2z.ttms.model.DepositSlipModel;
import com.a2z.ttms.model.DocumentTypeModel;
import com.a2z.ttms.model.KeyValuePair;
import com.a2z.ttms.model.OffenderTypeModel;
import com.a2z.ttms.model.OfflineModel;
import com.a2z.ttms.model.PrintingObject;
import com.a2z.ttms.model.ProductObject;
import com.a2z.ttms.model.SubViolationModel;
import com.a2z.ttms.model.TerminalModel;
import com.a2z.ttms.model.TicketDetailObject;
import com.a2z.ttms.model.VehicleCategoryModal;
import com.a2z.ttms.model.VehicleDistrictModel;
import com.a2z.ttms.model.VehicleModel;
import com.a2z.ttms.model.VehicleViolationMappingModel;
import com.a2z.ttms.model.ViolationModel;
import com.a2z.ttms.model.request.Req3;
import com.a2z.ttms.model.request.Req4;
import com.a2z.ttms.model.request.Req5;
import com.a2z.ttms.model.request.RequestObject1;
import com.a2z.ttms.model.request.RequestObjectTicketIssuance;
import com.a2z.ttms.model.response.Response3;
import com.a2z.ttms.model.TicketObject;
import com.a2z.ttms.sp.SP;
import com.a2z.ttms.utils.NetworkUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ApiController {
    public String userName = "";
    public String password = "";
    public String SPTOID = "";
    public String loginTOID = "";
    public static String offlineNo = "";
    public static String eTicketNo = "";
    public static int LoggedInTO_ID;
    public static int TO_ID;
    public static int IsPayable;
    boolean isStatusTrue = false;
    boolean isUpdateAvailable = false;
    MyDialogue myDialogue = new MyDialogue();
    public static int todayChallans = 0;
    public static int totalAmount = 0;
    public static int paidChallans = 0;
    public static int totalPaidAmount = 0;
    public static int unPaidChallans = 0;
    public static int impounded = 0;
    public static int underAge = 0;
    public static int VIPTickets = 0;
    public static boolean ticketPaymentStatus = false;

    public void uploadChallan(Context getActivity) {
        DBHelper dbHelper = new DBHelper(getActivity);
        MyLogger.error("BatchProcessor", "offlineDataSize: uploadChallan call");
        if (dbHelper.getNoOfRows6() > 0) {
            if (InternetCheck.isInternetAvailable(getActivity)) {
                int offlineDataSize = dbHelper.getNoOfRows6();
                MyLogger.error("BatchProcessor", "offlineDataSize: " + offlineDataSize);
                ListClass.dbIds.clear();
                int n = (int) Math.ceil((double) offlineDataSize / Constants.offlineUploadLimit);
                for (int z = 0; z < n; z++) {
                    ArrayList<OfflineModel> list = dbHelper.getTable6(Constants.offlineUploadLimit, Constants.offlineUploadLimit * z);
                    if (!list.isEmpty()) {
                        String getOfflineDataArray = list.get(0).getOfflineDataArray();
                        String ticketNo = list.get(0).getTicketNo();
                        if (FragmentDashboard.getActivity != null) {
                            OfflineTicketIssuance(getActivity, getOfflineDataArray, ticketNo, false, FragmentDashboard.getActivity);
                        }
                    }
                }
            } else {
                MyLogger.error("BatchProcessor", "offlineDataSize: No Internet");
//                Toast.makeText(getActivity, "No Internet", Toast.LENGTH_SHORT).show();
            }
        } else {
            MyLogger.error("BatchProcessor", "dbHelper.getNoOfRows6() < 0");
        }
//        uploadCancelChallans( getActivity);
    }

    public void uploadCancelChallans(Context getActivity) {
        DBHelper dbHelper = new DBHelper(getActivity);
        MyLogger.error("BatchProcessor", "offlineDataSize: uploadCancelChallans call");
        if (dbHelper.getNoOfRows15() > 0) {
            if (InternetCheck.isInternetAvailable(getActivity)) {
                int offlineDataSize = dbHelper.getNoOfRows15();
                MyLogger.error("BatchProcessor", "offlineDataSize:Cancel " + offlineDataSize);
                ListClass.dbIds.clear();
                int n = (int) Math.ceil((double) offlineDataSize / Constants.offlineUploadLimit);
                for (int z = 0; z < n; z++) {
                    ArrayList<OfflineModel> list = dbHelper.getTable15(Constants.offlineUploadLimit, Constants.offlineUploadLimit * z);
                    Log.e("getOfflineCancelData",""+list.size());
                    if (!list.isEmpty()) {
                        for(int k=0;k<list.size();k++){
                            Log.e("getOfflineCancelDataID",""+list.get(k).id);
                            Log.e("getOfflineCancelDataD",""+list.get(k).getOfflineDataArray());
                        }


                        String getId = list.get(0).getId();
                        String getOfflineDataArray = list.get(0).getOfflineDataArray();
                        if (FragmentDashboard.getActivity != null) {
                            Log.e("jsonObject",""+getId);
                            Log.e("jsonObject",""+getOfflineDataArray);
                            cancelRequests(getActivity, getOfflineDataArray, getId, false, FragmentDashboard.getActivity);
//
                        }
                        }
                    }
                }
            } else {
            Toast.makeText(getActivity, " Cancel Challans: Not Found" , Toast.LENGTH_LONG).show();

            MyLogger.error("BatchProcessor", "Cancel Challans: Not Found");
//                Toast.makeText(getActivity, "No Internet", Toast.LENGTH_SHORT).show();
            }
        }
        public void AuthenticateUser(Context context, FragmentActivity getActivity) {
        String mBluetoothAddress = "";
        String mBluetoothName = "";

        try {
            AppController appController = new AppController();
            appController.mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
            Set<BluetoothDevice> pairedDevices = appController.mBluetoothAdapter.getBondedDevices();

            if (pairedDevices.size() == 1) {
                for (BluetoothDevice device : pairedDevices) {
                    mBluetoothName = device.getName();
                    mBluetoothAddress = device.getAddress();
                    MyLogger.error("", mBluetoothName);
                    MyLogger.error("", mBluetoothAddress);
                }
                SP sp = new SP();
                String offline = sp.loadPreferences(context, "offlineNo");
                String AuthUserArray = sp.loadPreferences(context, "AuthUserArray");
                String isLogin = sp.loadPreferences(context, "isLogin");


                if (isLogin == Constants.empty) {
                    // if user try to login first time and internet is not available
                    if (!InternetCheck.isInternetAvailable(context)) {
                        Toast.makeText(context, "No Internet", Toast.LENGTH_LONG).show();
                        MyLogger.error("jsonString", AuthUserArray);
                    }
                } else {
                    //if user try to login first time and internet is available now
                    MyLogger.error("jsonString", AuthUserArray);
                    if (!InternetCheck.isInternetAvailable(context)) {
                        try {
                            JSONArray jsonArray = new JSONArray(AuthUserArray);
                            JSONObject tableObject = jsonArray.getJSONObject(0);
                            int u = tableObject.getInt("POSUserID");
                            userName = String.valueOf(u);
                            password = tableObject.getString("POSPassword");
                        } catch (JSONException e) {
                            e.printStackTrace();
                            MyLogger.error("JSONException", e.getMessage());
                        }
                    }

                }

                AuthenticationObject auth = new AuthenticationObject(
                        Constants.USER_TYPE_ID,
                        userName,
                        password,
                        Constants.TOKEN_NUMBER,
                        Constants.getDeviceId(context),
                        Constants.APPLICATION_VERSION,
                        context.getString(R.string.app_name),
                        Constants.API_VERSION,
                        MainActivity.fcmToken
                );


                ProductObject product = new ProductObject(Constants.PRODUCT_CODE_ONE, Constants.Authentication);
                Req3 request = new Req3();
                request.setAuthenticationObject(auth);
                request.setProductObject(product);
                String[] mInput = {(mBluetoothAddress), (mBluetoothName)};
                request.setInput1(mInput);


                AppLog.writeToLog(getActivity, "ActionType=>Authentication=> " + Constants.Authentication);
                AppLog.writeToLog(getActivity, "Authentication Request : " + new Gson().toJson(request));

                ProgressDialog progressDialog = new ProgressDialog(context);
                progressDialog.setMessage("Authenticate...");
                progressDialog.setCancelable(false);
                progressDialog.show();
                AppUtils.getAPIService(context).Login(request).enqueue(new Callback<Response3>() {
                    @Override
                    public void onResponse(Call<Response3> call, Response<Response3> response) {


                        if (response.isSuccessful()) {
                            AppLog.writeToLog(getActivity, "Authentication Response : " + new Gson().toJson((response.body().getResponseObject())));
                            Response3.ResponseObject responseObject = response.body().getResponseObject();

                            int DeviceTypeID = responseObject.getDeviceTypeID();

                            boolean IsUpdateAvailable = responseObject.isIsUpdateAvailable();
                            boolean Status = responseObject.isStatus();
                            String StatusDetails = responseObject.getStatusDetails();
//                            boolean HasOfflineMode = response.body().getResponseObject().hasOfflineMode();
                            int getOfflineAmountLimit = response.body().getResponseObject().getOfflineAmountLimit();
                            boolean IsLogoutRequired = responseObject.isLogoutRequired();


                            sp.savePreferences(context, Constants.getOfflineAmountLimit, getOfflineAmountLimit + "");
//                            sp.savePreferences(context, Constants.HasOfflineMode, HasOfflineMode + "");
                            sp.savePreferences(context, "apiCall", "false");
                            sp.savePreferences(context, "DeviceTypeID", DeviceTypeID + "");
                            if (sp.loadPreferences(context, "limitExceed").equals(Constants.empty)) {
                                sp.savePreferences(context, "limitExceed", "Available internet to proceed");
                            }
                            if (sp.loadPreferences(context, "reprintMinutes").equals(Constants.empty)) {
                                sp.savePreferences(context, "reprintMinutes", "0");
                            }


//                                Toast.makeText(context, "Offline Account Limit is Exceeded \n Available internet to proceed", Toast.LENGTH_LONG).show();


//                            if (IsLogoutRequired) {
//                                signOut(getActivity);
//                            }

                            if (Status) {

                                View view2 = getActivity.getCurrentFocus();
                                InputMethodManager imm = (InputMethodManager) context.getSystemService(INPUT_METHOD_SERVICE);
                                if (imm.isAcceptingText()) {
                                    imm.hideSoftInputFromWindow(view2.getWindowToken(), 0);
                                }
                                String outputFromAPI = response.body().getOutput();
                                try {

                                    JsonElement jsonElement = new JsonParser().parse(outputFromAPI);
                                    JsonObject jsonObject = jsonElement.getAsJsonObject();
                                    JsonArray tableArray1 = jsonObject.getAsJsonArray("Table");
                                    sp.savePreferences(context, "AuthUserArray", tableArray1.toString());

                                    JSONArray jsonArray = null;
                                    try {
                                        jsonArray = new JSONArray(sp.loadPreferences(context, "AuthUserArray"));
                                        MyLogger.error("offlineNo: ", "offlineNo" + offlineNo);
                                    } catch (JSONException e) {
                                        Toast.makeText(context, "Exception auth :  " + e.getMessage(), Toast.LENGTH_LONG).show();
                                        MyLogger.error("", e.getMessage());
                                    }
                                    if (offline == Constants.empty) {
                                        //first time login online
                                        offlineNo = jsonArray.getJSONObject(0).getString("LastOfflineTicketNo");
                                        sp.savePreferences(context, "offlineNo", offlineNo);
                                    } else {
                                        // second time online login
                                        String localTicketNo = tableArray1.get(0).getAsJsonObject().get("LastOfflineTicketNo").toString();
                                        String toid = tableArray1.get(0).getAsJsonObject().get("TOID").toString();
                                        String onlineTicketNo = jsonArray.getJSONObject(0).getString("LastOfflineTicketNo");
//                                        int toid = jsonArray.getJSONObject(0).getInt("TOID");
                                        loginTOID = toid;
                                        Log.e("TO_ID00122334", toid);
                                        MyLogger.error("tableArray1", localTicketNo);
                                        MyLogger.error("tableArray1", onlineTicketNo);


                                        try {
                                            JSONArray jArray = new JSONArray(AuthUserArray);
                                            JSONObject tableObject = jArray.getJSONObject(0);
                                            int t = tableObject.getInt("TOID");
                                            SPTOID = String.valueOf(t);
                                        } catch (JSONException e) {
                                            e.printStackTrace();
                                            MyLogger.error("JSONException", e.getMessage());
                                        }

//                                        int   l = jsonArray.getJSONObject(0).getInt("TO_ID");

                                        Log.e("TO_ID00122334", SPTOID);
//                                        Log.e("TO_ID00122334", "" + l);
                                        Log.e("TO_ID00122334", "" + SPTOID.equals(loginTOID));

                                        //check here  if LastOfflineTicketNo is updated or not
                                        if (SPTOID.equals(loginTOID)) {
                                            if (Integer.parseInt(offline) < Integer.parseInt(onlineTicketNo)) {
                                                sp.savePreferences(context, "offlineNo", onlineTicketNo);
                                            }
                                        } else {
                                            sp.savePreferences(context, "offlineNo", onlineTicketNo);

                                        }

                                    }
                                    String OfflineSMSMobileNo = jsonArray.getJSONObject(0).getString("OfflineSMSMobileNo");
                                    String AllowOfflineSMS = jsonArray.getJSONObject(0).getString("AllowOfflineSMS");
                                    String BatchWaitingMinutes = jsonArray.getJSONObject(0).getString("BatchWaitingMinutes");
                                    String OfflineStartDateTime = jsonArray.getJSONObject(0).getString("OfflineStartDateTime");
                                    String OfflineEndDateTime = jsonArray.getJSONObject(0).getString("OfflineEndDateTime");
                                    String BatchNo = jsonArray.getJSONObject(0).getString("BatchNo");
                                    String NoOfDays = jsonArray.getJSONObject(0).getString("NoOfDays");
                                    String reprintMinutes = jsonArray.getJSONObject(0).getString("ReprintMinutes");
                                    sp.savePreferences(context, "reprintMinutes", reprintMinutes);

                                    String NoOfChallans = jsonArray.getJSONObject(0).getString("NoOfChallans");
                                    sp.savePreferences(context, "OfflineSMSMobileNo", OfflineSMSMobileNo);
                                    boolean b1 = sp.loadPreferences(context, "isLogAllowed") == Constants.empty;
                                    if (b1) {
                                        sp.savePreferences(context, "isLogAllowed", "false");
                                    }
                                    sp.savePreferences(context, "AllowOfflineSMS", AllowOfflineSMS);

                                    sp.savePreferences(context, "isLogin", "true");
                                    sp.savePreferences(context, "BatchNo", BatchNo);
                                    sp.savePreferences(context, "BatchWaitingMinutes", BatchWaitingMinutes);

//                                    String startDateString = "08-08-2023 03:56:00";
//                                    String endDateString = "08-08-2025 03:56:30";

                                    String startDateString = OfflineStartDateTime;
                                    String endDateString = OfflineEndDateTime;


                                    appController.saveLastConnectivityDate(context);

                                    sp.savePreferences(context, Constants.NoOfChallans, NoOfChallans);
                                    sp.savePreferences(context, "NoOfDays", NoOfDays);
                                    sp.savePreferences(context, "offlineStartDateTime", startDateString);
                                    sp.savePreferences(context, "offlineEndDateTime", endDateString);


//                                    sp.savePreferences(context, Constants.spIP1, "182.180.76.130");
//                                    sp.savePreferences(context, Constants.spIP2, "58.65.201.16");
//                                    sp.savePreferences(context, Constants.spIP3, "58.65.153.11");


//                                    new SP().savePreferences(context, Constants.isOfflineMode, "false");


//                                    LocalDateTime startDate = LocalDateTime.parse(startDateString, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'hh:mm:ss"));
//                                    LocalDateTime endDate = LocalDateTime.parse(endDateString, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'hh:mm:ss"));
//
//                                    boolean isOfflineMode = false;
//                                    LocalDateTime currentDateTime = LocalDateTime.now();
//                                    isOfflineMode = !(currentDateTime.isEqual(startDate) || (currentDateTime.isAfter(startDate) && currentDateTime.isBefore(endDate)));
//
//                                    if (isOfflineMode) {
//                                        new SP().savePreferences(context, Constants.isOfflineMode, "true");
//                                    } else {
//                                    }

                                    MyLogger.error("OfflineSMSMobileNo", OfflineSMSMobileNo);
                                    MyLogger.error("AllowOfflineSMS", AllowOfflineSMS);

                                    ((MainActivity) context).loadFragment(
                                            AppConstants.FragmentNames.dashboard, Constants.empty, new OfflineModel()
                                    );
                                } catch (Exception e) {
                                    Toast.makeText(context, "Exception: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                }
                                if (IsUpdateAvailable) {
                                    checkUpdate(context, false, false, getActivity, false);
                                }
                            } else {
                                boolean isShowDialog = false;
                                boolean isToast = responseObject.IsToast();
                                if (isToast) {
                                    Toast.makeText(context, StatusDetails, Toast.LENGTH_LONG).show();
                                } else {
                                    isShowDialog = true;
                                    if (isShowDialog) {
                                        myDialogue.showCustomDialog(context, getActivity, StatusDetails, 0, true, true);
                                        isShowDialog = false;
                                    }
                                }
                                MyLogger.error("isShowDialog", "0011 :" + isShowDialog);
                            }


                        } else {

                            try {
                                AppLog.writeToLogException(context, "Response : " + new Gson().toJson((response.errorBody().string())));
                            } catch (IOException e) {
                                MyLogger.error("Unsuccessful Exception", e.getMessage());
                                e.printStackTrace();
                            }
                            System.out.println("Response Code: " + response.code());
                        }

                        if (progressDialog.isShowing()) {
                            progressDialog.dismiss();
                        }
                    }

                    @Override
                    public void onFailure(Call<Response3> call, Throwable t) {

                        if (t instanceof SocketTimeoutException) {
                            MyLogger.error("SocketTimeout001", t.getMessage());
//                            ((MainActivity) getActivity).removeLastFragment();
                        }
                        if (progressDialog.isShowing()) {
                            progressDialog.dismiss();
                        }
                        Toast.makeText(context, "Connection Timeout ", Toast.LENGTH_LONG).show();
//                        new MyDialogue().showCustomDialog(getActivity, getActivity, "Connection Timeout ", 0, true, false);
                        AppLog.writeToLogException(getActivity, "onFailure : " + new Gson().toJson((t.getMessage())));

                        System.out.println("Request Failed: " + t.getMessage());
                    }
                });
            } else {
                mBluetoothAddress = "";
                mBluetoothName = "";
                Toast.makeText(context, "Pair One Printer", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            MyLogger.error(TAG, "Ex: FrPrint: " + e.getMessage());
        }
    }

    public void downloadAllRecord(Context context, FragmentActivity getActivity) {
        DBHelper dbHelper = new DBHelper(context);
        SP sp = new SP();

        Handler handler = new Handler();
        int initialDelay = 0; // Delay before the first update (in milliseconds)
        int delayMillis = 500; // Delay between iterations in milliseconds
        ProgressDialog progressDialog = new ProgressDialog(context);
        if (dbHelper.countOffenderType() == 0) {

            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
            progressDialog.setMessage("Downloading....");
            progressDialog.setCancelable(false);
            progressDialog.show();
        }


        ProgressResponseBody.ProgressListener progressListener = new ProgressResponseBody.ProgressListener() {
            @Override
            public void onProgressUpdate(long bytesRead, long contentLength) {
                Runnable runnable = new Runnable() {
                    final int progress = (int) (bytesRead * 100 / contentLength); // Current progress value

                    @Override
                    public void run() {

                        progressDialog.setProgress(progress);
                        if (progress >= 100) {
                            if (progressDialog.isShowing()) {
                                progressDialog.dismiss();
                            }
                            // Progress is complete
                            // Perform any necessary actions
                        } else {
                            // Schedule the next update
//                                    handler.postDelayed(this, updateInterval);
                        }
                    }
                };
                handler.postDelayed(runnable, initialDelay);
            }
        };


/*        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                if (dbHelper.countVehicleCategories() == 0) {
                    downloadUpdate(context, Constants.GetVehicleCategories, false);
                }
            }
        });
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                if (dbHelper.countVehicles() == 0) {
                    downloadUpdate(context, Constants.GetVehicles, false);
                }
            }
        });
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                if (dbHelper.countViolations() == 0) {
                    downloadUpdate(context, Constants.GetViolations, false);
                }
            }
        });
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                if (dbHelper.countSubViolations() == 0) {
                    downloadUpdate(context, Constants.GetSubViolations, false);
                }

            }
        });
        executorService.execute(new Runnable() {
            @Override
            public void run() {

                if (dbHelper.countVehicleViolationsMapping() == 0) {
                    downloadUpdate(context, Constants.GetVehicleViolationsMapping, false);
                }
            }
        });
        executorService.execute(new Runnable() {
            @Override
            public void run() {

                if (dbHelper.countOffenderType() == 0) {
                    downloadUpdate(context, Constants.GetOffenderType, false);
                }

            }
        });
        executorService.execute(new Runnable() {
            @Override
            public void run() {

                if (dbHelper.countDocType() == 0) {
                    downloadUpdate(context, Constants.GetDocumentType, false);
                }
            }
        });
        executorService.execute(new Runnable() {
            @Override
            public void run() {

                if (dbHelper.countTerminals() == 0) {
                    downloadUpdate(context, Constants.GetTerminal, false);
                }
            }
        });
        executorService.execute(new Runnable() {
            @Override
            public void run() {

                if (dbHelper.countVehicleDistricts() == 0) {
                    downloadUpdate(context, Constants.GetVehicleDistrict, false);
                }
            }
        });
        executorService.execute(new Runnable() {
            @Override
            public void run() {

                if (sp.loadPreferences(context, Constants.documentTaken) == Constants.empty) {
                    downloadUpdate(context, Constants.GetTicketTemplateForOfflineReceiptPrinting, false);
                }
            }
        });
        executorService.execute(new Runnable() {
            @Override
            public void run() {

                if (sp.loadPreferences(context, Constants.cashPaid) == Constants.empty) {
                    downloadUpdate(context, Constants.GetPaymentTicketTemplateForOfflineReceiptPrinting, false);
                }
            }
        });
        executorService.execute(new Runnable() {
            @Override
            public void run() {

                if (sp.loadPreferences(context, Constants.impound) == Constants.empty) {
                    downloadUpdate(context, Constants.GetPaymentTicketTemplateForOfflineReceiptPrintingImpound, false);
                }

            }
        });*/

/*        executorService.execute(new Runnable() {
            @Override
            public void run() {*/

        int c = 0;
        int z = 100;

        if (dbHelper.countOffenderType() == 0) {
            downloadUpdate(context, Constants.GetOffenderType, false, c, getActivity);


            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    progressListener.onProgressUpdate(7, z);
                }
            }, delayMillis);
        }
        if (dbHelper.countVehicleDistricts() == 0) {
            downloadUpdate(context, Constants.GetVehicleDistrict, false, c, getActivity);
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    progressListener.onProgressUpdate(15, z);
                }
            }, delayMillis);
        }

        if (dbHelper.countTerminals() == 0) {
            downloadUpdate(context, Constants.GetTerminal, false, c, getActivity);

            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    progressListener.onProgressUpdate(20, z);
                }
            }, delayMillis);
        }
        if (dbHelper.countVehicleCategories() == 0) {
            downloadUpdate(context, Constants.GetVehicleCategories, false, c, getActivity);

            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    progressListener.onProgressUpdate(25, z);
                }
            }, delayMillis);
        }
        if (dbHelper.countVehicles() == 0) {
            downloadUpdate(context, Constants.GetVehicles, false, c, getActivity);

            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    progressListener.onProgressUpdate(30, z);
                }
            }, delayMillis);
        }
        if (dbHelper.countViolations() == 0) {
            downloadUpdate(context, Constants.GetViolations, false, c, getActivity);

            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    progressListener.onProgressUpdate(35, z);
                }
            }, delayMillis);
        }
        if (dbHelper.countSubViolations() == 0) {
            downloadUpdate(context, Constants.GetSubViolations, false, c, getActivity);

            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    progressListener.onProgressUpdate(40, z);
                }
            }, delayMillis);
        }

        if (dbHelper.countVehicleViolationsMapping() == 0) {
            downloadUpdate(context, Constants.GetVehicleViolationsMapping, false, c, getActivity);

            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    progressListener.onProgressUpdate(50, z);
                }
            }, delayMillis);
        }
        if (dbHelper.countDocType() == 0) {
            downloadUpdate(context, Constants.GetDocumentType, false, c, getActivity);

            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    progressListener.onProgressUpdate(60, z);
                }
            }, delayMillis);
        }

        if (sp.loadPreferences(context, Constants.documentTaken) == Constants.empty) {
            downloadUpdate(context, Constants.GetTicketTemplateForOfflineReceiptPrinting, false, c, getActivity);

            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    progressListener.onProgressUpdate(70, z);
                }
            }, delayMillis);
        }
        if (sp.loadPreferences(context, Constants.cashPaid) == Constants.empty) {
            downloadUpdate(context, Constants.GetPaymentTicketTemplateForOfflineReceiptPrinting, false, c, getActivity);

            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    progressListener.onProgressUpdate(80, z);
                }
            }, delayMillis);
        }
        if (sp.loadPreferences(context, Constants.impound) == Constants.empty) {
            downloadUpdate(context, Constants.GetPaymentTicketTemplateForOfflineReceiptPrintingImpound, false, c, getActivity);
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    progressListener.onProgressUpdate(100, z);
                }
            }, delayMillis);
        }


//        ((MainActivity) context).loadFragment(AppConstants.FragmentNames.dashboard, Constants.empty, new OfflineModel());

//        if (progressDialog.isShowing()) {
//            progressDialog.dismiss();
//        }
/*
            }
        });*/

      /*  executorService.execute(new Runnable() {
            @Override
            public void run() {
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }

            }
        });
        executorService.shutdown();*/
    }

    public ArrayList<PrintingObject> ElectronicTicketIssuance(Context context, FragmentActivity getActivity, AppController appController, double latitude, double longitude) {
        FragmentReviewChallan.btn2.setVisibility(View.GONE);


        ProgressDialog progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);

        progressDialog.show();

        SP sp = new SP();
//        boolean isOfflineMode = Boolean.parseBoolean(sp.loadPreferences(context, Constants.isOfflineMode));
        boolean isOfflineMode = appController.isOfflineMode(getActivity);


        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String currentDateTime = dateFormat1.format(calendar.getTime());
        String ticketNo = "";
        String ticketNo2 = "";
        ProductObject product;

        if (isOfflineMode) {

            DBHelper dbHelper = new DBHelper(context);
            ticketNo = ListClass.offlineTicketNoList.get(0);
            ticketNo2 = ListClass.offlineTicketNoList.get(1);
            boolean isValid = false;
//                                        if(true){
            while (!isValid) {
                if (dbHelper.getNoOfRows6() > 0) {
                    if (dbHelper.checkTicketNo(ticketNo)) {
                        isValid = true;

                    } else {

                        new SP().savePreferences(context, "offlineNo", ticketNo2);
                        AppController.getOfflineTicketNo(context);
                        ticketNo = ListClass.offlineTicketNoList.get(0);
                        ticketNo2 = ListClass.offlineTicketNoList.get(1);

                    }
                } else {
                    isValid = true;
                }
            }
            product = new ProductObject(Constants.PRODUCT_CODE_ONE, Constants.OfflineTicket);
        } else {
            ticketNo = "onlineTicket1";
            product = new ProductObject(Constants.PRODUCT_CODE_ONE, Constants.ElectronicTicket);
        }

        String jsonString = sp.loadPreferences(context, "AuthUserArray");
        String posUserId = "";
        String posPassword = "";
        int toid = 0;
        int districtId = 0;
        int boxId = 0;
        int documentCellId = 0;
        int dutyPointId = 0;

        try {
            JSONArray jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject tableObject = jsonArray.getJSONObject(i);

                toid = tableObject.getInt("TOID");
                districtId = tableObject.getInt("District_ID");
                dutyPointId = tableObject.getInt("DutyPoint_ID");
                documentCellId = tableObject.getInt("DocumentCell_ID");
                boxId = tableObject.getInt("Box_ID");
                posUserId = tableObject.getString("POSUserID");
                posPassword = tableObject.getString("POSPassword");
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        AuthenticationObject auth = new AuthenticationObject(
                Constants.USER_TYPE_ID,
                posUserId,
                posPassword,
                Constants.TOKEN_NUMBER,
                Constants.getDeviceId(context),
                Constants.APPLICATION_VERSION,
                context.getString(R.string.app_name),
                Constants.API_VERSION, MainActivity.fcmToken);
        ListClass.ticketObjectList.clear();


        TicketObject ticketObject = new TicketObject(
                districtId,
                toid,
                dutyPointId,
                boxId,
                documentCellId,
                ListClass.fragment2.get(0).getTicketActionID(),
                ListClass.fragment2.get(0).getDocumentTypeId(),
                FragmentVehicleType.VehicleType_ID,
                FragmentVehicleType.VehicleCategory_ID,
                currentDateTime,
                0,
                0,
                ListClass.fragment1.get(0).getStrName(),
                ListClass.fragment1.get(0).getIsMale(),
                ListClass.fragment1.get(0).getIsDriverSelf(),
                ListClass.fragment1.get(0).getIsUnderAge(),
                ListClass.fragment1.get(0).getStrCNIC(),
                ListClass.fragment1.get(0).getStrMobile(),
                ListClass.fragment1.get(0).getOffenderTypeId(),
                ListClass.fragment2.get(0).getIsVehicleRegistered(),
                ListClass.fragment2.get(0).getVehicleNo(),
                ListClass.fragment2.get(0).getDocNo(),
                ticketNo,
                ListClass.fragment1.get(0).getIsPakistani(),
                ListClass.fragment1.get(0).getStrComments(),
                ListClass.fragment2.get(0).getVehicleDistrictId(),
                ListClass.fragment2.get(0).getDistrictTerminalId(),
                ListClass.fragment1.get(0).getLicenseNo(),
                String.valueOf(latitude),
                String.valueOf(longitude),
                sp.loadPreferences(context, Constants.spTerminalName),
                "",
                ListClass.fragment2.get(0).getDocName(),
                false
        );

        ListClass.ticketObjectList.add(ticketObject);

        RequestObjectTicketIssuance request = new RequestObjectTicketIssuance();

        request.setAuthenticationObject(auth);
        request.setProductObject(product);
        request.setTicketObject(ListClass.ticketObjectList);
        request.setTicketViolationsObject(ListClass.violationsObjectsList);

        AppLog.writeToLog(getActivity, "ActionType=>ElectronicTicket: " + Constants.ElectronicTicket);
        AppLog.writeToLog(getActivity, "ElectronicTicket Request : " + new Gson().toJson(request));
        if (!isOfflineMode) {
            if (InternetCheck.isInternetAvailable(context)) {
                boolean isPingSuccess = NetworkUtils.ping(context);
                if (isPingSuccess) {

                    AppUtils.getAPIService(context).IssueChallan(request).enqueue(new Callback<Response3>() {
                        @Override
                        public void onResponse(Call<Response3> call, Response<Response3> response) {


                            if (progressDialog.isShowing()) {
                                progressDialog.dismiss();
                            }
                            if (response.isSuccessful()) {
                                String ou = response.body().getOutput();
                                AppLog.writeToLog(getActivity, "ElectronicTicket Response : " + new Gson().toJson((response.body().getResponseObject())));
                                int DeviceTypeID = response.body().getResponseObject().getDeviceTypeID();
                                boolean IsUpdateAvailable = response.body().getResponseObject().isIsUpdateAvailable();
                                boolean Status = response.body().getResponseObject().isStatus();
                                String StatusDetails = response.body().getResponseObject().getStatusDetails();
                                sp.savePreferences(context, "DeviceTypeID", DeviceTypeID + "");
//                            boolean HasOfflineMode = response.body().getResponseObject().hasOfflineMode();
                                int getOfflineAmountLimit = response.body().getResponseObject().getOfflineAmountLimit();
                                boolean IsLogoutRequired = response.body().getResponseObject().isLogoutRequired();
                                sp.savePreferences(context, Constants.isLogoutRequired, IsLogoutRequired + "");

                                sp.savePreferences(context, Constants.getOfflineAmountLimit, getOfflineAmountLimit + "");
//                            sp.savePreferences(context, Constants.HasOfflineMode, HasOfflineMode + "");
                                if (IsLogoutRequired) {
                                    new MyDialogue().showCustomDialog(getActivity, getActivity, "Your account is blocked. Contact focal person.", 0, true, false);
                                    FragmentReviewChallan.btn2.setVisibility(View.VISIBLE);

//                                    signOut(getActivity);

//                                    if(!(isLogout.equals(Constants.empty))||isLogout.equals("true")){
//                                        apiController.ElectronicTicketIssuance(context, getActivity(), appController, latitude, longitude);
//                                    }else{
////                        Toast.makeText(getActivity(), "Your account is blocked. Contact focal person.", Toast.LENGTH_SHORT).show();
//                                    }

                                } else {
                                    try {
                                        if (Status) {
                                            FragmentReviewChallan.btn2.setVisibility(View.GONE);
                                            if (IsUpdateAvailable) {
                                                checkUpdate(context, false, false, getActivity, false);
                                            } else {
                                                Toast.makeText(context, StatusDetails, Toast.LENGTH_LONG).show();
                                            }
                                            String output = response.body().getOutput();
                                            JsonElement outputElement = null;
                                            JsonArray tableArray = null;
                                            if (output != null) {
                                                outputElement = new JsonParser().parse(output);
                                                tableArray = outputElement.getAsJsonArray();
                                            } else {
                                                Toast.makeText(context, "Output is null ", Toast.LENGTH_LONG).show();
                                                MyLogger.error("", "Output is null ");
                                            }
                                            ListClass.printingListPrintOnly.clear();
                                            eTicketNo = tableArray.get(4).getAsJsonObject().get("Data").getAsString();
                                            MyLogger.error("ticOnline", tableArray.get(4).getAsJsonObject().get("Data").getAsString());
                                            try {
                                                for (int i = 0; i < tableArray.size(); i++) {
                                                    JsonObject tableObject = tableArray.get(i).getAsJsonObject();
                                                    int FontSize = tableObject.get("FontSize").getAsInt();
                                                    int DeviceType = tableObject.get("DeviceType").getAsInt();
                                                    int DataType = tableObject.get("DataType").getAsInt();
                                                    boolean IsBold = tableObject.get("IsBold").getAsBoolean();
                                                    boolean Beep = tableObject.get("Beep").getAsBoolean();
                                                    String Data = tableObject.get("Data").getAsString();
                                                    int DelayInMilli = tableObject.get("DelayInMilli").getAsInt();
                                                    int TextAlignment = tableObject.get("TextAlignment").getAsInt();

                                                    PrintingObject printingObject = new PrintingObject();
                                                    printingObject.setDeviceType(DeviceType);
                                                    printingObject.setDataType(DataType);
                                                    printingObject.setData(Data);
                                                    printingObject.setBold(IsBold);
                                                    printingObject.setBeep(Beep);
                                                    printingObject.setFontSize(FontSize);
                                                    printingObject.setDelayInMilli(DelayInMilli);
                                                    printingObject.setTextAlignment(TextAlignment);

                                                    ListClass.printingListPrintOnly.add(printingObject);
                                                }
                                                appController.clearAllLists();
                                                ((MainActivity) getActivity).loadFragment(AppConstants.FragmentNames.printAll, Constants.printGenerateChallan, new OfflineModel());

                                            } catch (UnsupportedOperationException e) {
                                                MyLogger.error("Exception Unsupported", e.getMessage());

                                            }
                                        } else {
                                            FragmentReviewChallan.btn2.setVisibility(View.VISIBLE);
                                            boolean isToast = response.body().getResponseObject().IsToast();
                                            if (isToast) {
                                                Toast.makeText(context, StatusDetails, Toast.LENGTH_LONG).show();
                                            } else {
                                                myDialogue.showCustomDialog(context, getActivity, StatusDetails, 0, true, false);
                                            }
//                                        Toast.makeText(context, StatusDetails, Toast.LENGTH_LONG).show();
                                        }

                                    } catch (Exception e) {
                                        Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                                    }
                                }

                            } else {
                                try {
                                    AppLog.writeToLogException(context, "Response : " + new Gson().toJson((response.errorBody().string())));
                                } catch (IOException e) {
                                    MyLogger.error("Unsuccessful Exception", e.getMessage());
                                    e.printStackTrace();
                                }
                                System.out.println("Response Code: " + response.code());
                            }
                        }

                        @Override
                        public void onFailure(Call<Response3> call, Throwable t) {
                            if (t instanceof SocketTimeoutException) {
                                MyLogger.error("SocketTimeout001", t.getMessage());
                                ((MainActivity) getActivity).removeLastFragment();
                            }
                            if (progressDialog.isShowing()) {
                                progressDialog.dismiss();
                            }
                            FragmentReviewChallan.btn2.setVisibility(View.VISIBLE);
//                            Toast.makeText(context, "Connection Timeout ", Toast.LENGTH_LONG).show();
                            new MyDialogue().showCustomDialog(getActivity, getActivity, "Connection Timeout ", 0, true, false);
                            System.out.println("Request Failed: " + t.getMessage());
                            AppLog.writeToLogException(getActivity, "onFailure : " + new Gson().toJson((t.getMessage())));

                        }
                    });
                }

            } else {
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
                FragmentReviewChallan.btn2.setVisibility(View.VISIBLE);
                Toast.makeText(context, "Online Mode : Enable Internet To Proceed", Toast.LENGTH_LONG).show();
            }
        } else {
            if (progressDialog.isShowing()) {
                progressDialog.dismiss();
            }
            FragmentReviewChallan.btn2.setVisibility(View.VISIBLE);
//            AppController appController = new AppController();
//
//            SP sp= new SP();
            int diff = appController.dateDifference(context);

            String NoOfDays = sp.loadPreferences(context, Constants.NoOfDays);
            if (NoOfDays.equals(Constants.empty)) {
                sp.savePreferences(context, Constants.NoOfDays, "100");
                NoOfDays = sp.loadPreferences(context, Constants.NoOfDays);
            }

            String NoOfChallans = sp.loadPreferences(context, Constants.NoOfChallans);
            if (NoOfChallans.equals(Constants.empty)) {
                sp.savePreferences(context, Constants.NoOfChallans, "100");
                NoOfChallans = sp.loadPreferences(context, Constants.NoOfChallans);
            }
            DBHelper dbHelper = new DBHelper(context);
            Log.e("NoOfChallans", NoOfChallans);
            Log.e("NoOfChallans", "" + dbHelper.getNoOfRows6());

            if (!(dbHelper.getNoOfRows6() < Integer.parseInt(NoOfChallans))) {

                new MyDialogue().showCustomDialog(getActivity, getActivity,
                        "No Of Challans limit exceeded", 0,
                        true, false);
            } else {

                int days = Integer.parseInt(NoOfDays);
                Log.e("DateDifference", "" + diff);
                Log.e("DateDifference", "" + days);
                if (diff <= days) {
                    if (!(sp.loadPreferences(context, Constants.isLogoutRequired).equals(Constants.empty))) {
                        if (sp.loadPreferences(context, Constants.isLogoutRequired).equals("true")) {
                            new MyDialogue().showCustomDialog(getActivity, getActivity, "Your account is blocked. Contact focal person.", 0, true, false);
                            FragmentReviewChallan.btn2.setVisibility(View.VISIBLE);
//                    Toast.makeText(context, "Not allowed isLogoutRequired =true", Toast.LENGTH_SHORT).show();
                            MyLogger.error("", "Not allowed");
                            if (progressDialog.isShowing()) {
                                progressDialog.dismiss();
                            }
                            FragmentReviewChallan.btn2.setVisibility(View.VISIBLE);
                        } else {


                            //check here

                            int ticketAmount = 0;
                            for (int k = 0; k < ListClass.violationsObjectsList.size(); k++) {
                                ticketAmount += Integer.parseInt(ListClass.violationsObjectsList.get(k).getViolationAmount());
                            }

                            String vTypeId = FragmentVehicleType.VehicleType_ID + "";
                            String mobileNo = ListClass.fragment1.get(0).getStrMobile();
                            String offenderName = ListClass.fragment1.get(0).getStrName();
                            String vehicleNo = ListClass.fragment2.get(0).getVehicleNo();

                            String lastVehicleType_ID = sp.loadPreferences(context, Constants.lastVehicleType_ID);
                            String lastMobileNo = sp.loadPreferences(context, Constants.lastMobileNo);
                            String lastOffenderName = sp.loadPreferences(context, Constants.lastOffenderName);
                            String lastVehicleNo = sp.loadPreferences(context, Constants.lastVehicleNo);
                            String last_ticketAmount = sp.loadPreferences(context, Constants.lastTicketAmount);

//            if (!(lastVehicleType_ID.equals(Constants.empty) ||
//                    lastMobileNo.equals(Constants.empty)
//                    || lastOffenderName.equals(Constants.empty) ||
//                    lastVehicleNo.equals(Constants.empty) ||
//                    lastticketAmount.equals(Constants.empty))) {


                            if (!(lastVehicleType_ID.equals(vTypeId) && lastMobileNo.equals(mobileNo) && lastOffenderName.equals(offenderName)
                                    && lastVehicleNo.equals(vehicleNo) && last_ticketAmount.equals(ticketAmount + ""))) {

                                MyLogger.error("OfflineChallan001 ", "Change, Process Challan");

                                Gson gson = new Gson();
                                String jsonString2 = gson.toJson(request);
                                String AuthUserArray = sp.loadPreferences(context, "AuthUserArray");
                                int _TO_ID_ = 0;
                                String _TOName_ = "";
                                String DistrictName = "";
                                String _VehicleNumber_ = "";
                                String _OffenderName_ = "";
                                String _ServiceCharges_ = "17";
                                try {
                                    JSONArray jsonArray = new JSONArray(AuthUserArray);

                                    JSONObject tableObject = jsonArray.getJSONObject(0);
                                    _TO_ID_ = tableObject.getInt("TOID");
                                    _TOName_ = tableObject.getString("TOName");
                                    DistrictName = tableObject.getString("DistrictName");

                                    _VehicleNumber_ = ListClass.fragment2.get(0).getVehicleNo();
                                    _OffenderName_ = ListClass.fragment1.get(0).getStrName();
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }

                                if (sp.loadPreferences(context, Constants.totalLimit).equals(Constants.empty)) {
                                    sp.savePreferences(context, Constants.totalLimit, "0");
                                }
                                {
                                    int remainingLimit = Integer.parseInt(sp.loadPreferences(context, Constants.totalLimit));
                                    int offlineLimit = Integer.parseInt(sp.loadPreferences(context, Constants.getOfflineAmountLimit));
                                    remainingLimit += FragmentReviewChallan.total;


                                    if (remainingLimit <= offlineLimit) {
                                        sp.savePreferences(context, Constants.totalLimit, String.valueOf(remainingLimit));
                                        MyLogger.error("checkLimit", "You have the limit");
                                        OfflineModel model = new OfflineModel();
                                        Date date = new Date(); // get the current date

                                        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss"); // specify the date format you want
                                        String dateString = dateFormat.format(date); // convert the date to a string in the specified format
                                        MyLogger.error("date", dateString);

                                        model.setTokenNumber(ticketNo);
                                        model.setOfflineDataArray(jsonString2);
                                        model.setOfflineDataArrayDateTime(dateString);
                                        String violationCode = "";
                                        int total = 0;
                                        for (int k = 0; k < ListClass.violationsObjectsList.size(); k++) {
                                            total += Integer.parseInt(ListClass.violationsObjectsList.get(k).getViolationAmount());
                                            if (violationCode != "") {
                                                violationCode += ",";
                                            }
                                            violationCode += (ListClass.violationsObjectsList.get(k).getSubViolationCode());
//                                            if (ListClass.violationsObjectsList.get(k).getSubViolation_ID() != 0) {
//                                                violationCode += ("." + ListClass.violationsObjectsList.get(k).getSubViolation_ID());
//                                            }


//                                            violationCode += (ListClass.violationsObjectsList.get(k).getSubViolation_ID());
//                                            if (ListClass.violationsObjectsList.get(k).getSubViolation_ID() != 0) {
//                                                violationCode += ("." + ListClass.violationsObjectsList.get(k).getSubViolation_ID());
//                                            }
                                        }
                                        model.setViolationCodes(violationCode);

                                        int paid = FragmentVehicleInfo.ticketAction_ID;

                                        String smsBody = "";
                                        try {


                                            if (paid == Constants.PAID) {
                                                String receiptDataOffline = new SP().loadPreferences(context, Constants.cashPaid);
                                                JSONArray jsonArray = new JSONArray(receiptDataOffline);
                                                MyLogger.error("jsonArrayL", "" + jsonArray.length());
//                                  MyLogger.error("",""+jsonArray.length());
                                                // Iterate over the elements
                                                ListClass.printingListOffline.clear();
                                                eTicketNo = ticketNo;
                                                for (int i = 0; i < jsonArray.length(); i++) {
                                                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                                                    int DeviceType = jsonObject.getInt("DeviceType");
                                                    int dataType = jsonObject.getInt("DataType");
                                                    int fontSize = jsonObject.getInt("FontSize");
                                                    boolean isBold = jsonObject.getBoolean("IsBold");
                                                    int textAlignment = jsonObject.getInt("TextAlignment");
                                                    int delayInMilli = jsonObject.getInt("DelayInMilli");
                                                    boolean beep = jsonObject.getBoolean("Beep");
                                                    int t = 0;
                                                    t = total + Integer.parseInt(_ServiceCharges_);
                                                    String data = "";
                                                    if (dataType == 2) {
                                                        data = jsonObject.getString("Data")
                                                                .replace("_DistrictName_", DistrictName)
                                                                .replace("_TicketNo_", ticketNo)
                                                                .replace("_OffenderName_", _OffenderName_)
                                                                .replace("_VehicleNumber_", _VehicleNumber_)
                                                                .replace("_ViolationsCodes_", violationCode)
                                                                .replace("_TicketAmount_", total + "")
                                                                .replace("_ServiceCharges_", _ServiceCharges_)
                                                                .replace("_TOName_", _TOName_)
                                                                .replace("_UserID_", posUserId)
                                                                .replace("_TotalAmount_", t + "")
                                                                .replace("_TempPaid_", "1")
                                                                .replace("_DocumentNumber_", ListClass.fragment2.get(0).getDocNo())

                                                                .replace("_POSIssuanceDateTime_", currentDateTime)
                                                                .replace("_TO_ID_", String.valueOf(_TO_ID_))
                                                                .replace("_DutyPoint_ID_", String.valueOf(dutyPointId))
                                                                .replace("_District_ID_", String.valueOf(districtId))
                                                                .replace("_TicketAction_ID_", String.valueOf(ListClass.fragment2.get(0).getTicketActionID()))
                                                                .replace("_DocumentCell_ID_", String.valueOf(documentCellId))
                                                                .replace("_Box_ID_", String.valueOf(boxId))
                                                                .replace("_DocumentType_ID_", String.valueOf(ListClass.fragment2.get(0).getDocumentTypeId()))
                                                                .replace("_VehicleType_ID_", String.valueOf(FragmentVehicleType.VehicleType_ID))
                                                                .replace("_VehicleCategory_ID_", String.valueOf(FragmentVehicleType.VehicleCategory_ID))
                                                                .replace("_OffenderType_ID_", String.valueOf(ListClass.fragment1.get(0).getOffenderTypeId()))
                                                                .replace("_ApplicationVersion_", String.valueOf(Constants.APPLICATION_VERSION))
                                                                .replace("_ApplicationName_", context.getString(R.string.app_name))
                                                                .replace("_LicenseNo_", ListClass.fragment1.get(0).getLicenseNo())
                                                                .replace("_DistrictTerminal_ID_", String.valueOf(ListClass.fragment2.get(0).getDistrictTerminalId()))
                                                                .replace("_VehicleDistrict_ID_", String.valueOf(ListClass.fragment2.get(0).getVehicleDistrictId()))
                                                                .replace("_Date_", dateString) + ContactsAdapter.QrCode;
                                                        smsBody = "";
                                                        smsBody = data;
                                                        smsBody = ReceiptValidator.md5(smsBody);
                                                        MyLogger.error("data001", "data : " + i + " : " + smsBody);

                                                    } else {
                                                        data = jsonObject.getString("Data")
                                                                .replace("_DistrictName_", DistrictName)
                                                                .replace("_TicketNo_", ticketNo)
                                                                .replace("_OffenderName_", _OffenderName_)
                                                                .replace("_VehicleNumber_", _VehicleNumber_)
                                                                .replace("_ViolationsCodes_", violationCode)
                                                                .replace("_TicketAmount_", total + "")
                                                                .replace("_ServiceCharges_", _ServiceCharges_)
                                                                .replace("_TOName_", _TOName_)
                                                                .replace("_UserID_", posUserId)
                                                                .replace("_TotalAmount_", t + "")
                                                                .replace("_POSIssuanceDateTime_", currentDateTime)
                                                                .replace("_TO_ID_", String.valueOf(_TO_ID_))
                                                                .replace("_DutyPoint_ID_", String.valueOf(dutyPointId))
                                                                .replace("_District_ID_", String.valueOf(districtId))
                                                                .replace("_TempPaid_", "1")
                                                                .replace("_DocumentNumber_", ListClass.fragment2.get(0).getDocNo())

                                                                .replace("_TicketAction_ID_", String.valueOf(ListClass.fragment2.get(0).getTicketActionID()))
                                                                .replace("_DocumentCell_ID_", String.valueOf(documentCellId))
                                                                .replace("_Box_ID_", String.valueOf(boxId))
                                                                .replace("_DocumentType_ID_", String.valueOf(ListClass.fragment2.get(0).getDocumentTypeId()))
                                                                .replace("_VehicleType_ID_", String.valueOf(FragmentVehicleType.VehicleType_ID))
                                                                .replace("_VehicleCategory_ID_", String.valueOf(FragmentVehicleType.VehicleCategory_ID))
                                                                .replace("_OffenderType_ID_", String.valueOf(ListClass.fragment1.get(0).getOffenderTypeId()))
                                                                .replace("_ApplicationVersion_", String.valueOf(Constants.APPLICATION_VERSION))
                                                                .replace("_ApplicationName_", context.getString(R.string.app_name))
                                                                .replace("_LicenseNo_", ListClass.fragment1.get(0).getLicenseNo())
                                                                .replace("_DistrictTerminal_ID_", String.valueOf(ListClass.fragment2.get(0).getDistrictTerminalId()))
                                                                .replace("_VehicleDistrict_ID_", String.valueOf(ListClass.fragment2.get(0).getVehicleDistrictId()))
                                                                .replace("_Date_", dateString);
                                                    }
                                                    MyLogger.error(TAG, "onClick: " + data);

                                                    PrintingObject printingObject = new PrintingObject();
                                                    printingObject.setDeviceType(DeviceType);
                                                    printingObject.setDataType(dataType);

                                                    printingObject.setData(data);
                                                    printingObject.setBold(isBold);
                                                    printingObject.setBeep(beep);
                                                    printingObject.setFontSize(fontSize);
                                                    printingObject.setDelayInMilli(delayInMilli);
                                                    printingObject.setTextAlignment(textAlignment);

                                                    ListClass.printingListOffline.add(printingObject);
                                                }
                                            } else if (paid == Constants.UNPAID) {
                                                //long string
                                                String receiptDataOffline = new SP().loadPreferences(context, Constants.documentTaken);

                                                JSONArray jsonArray = new JSONArray(receiptDataOffline);
                                                // Iterate over the elements
                                                ListClass.printingListOffline.clear();
                                                eTicketNo = ticketNo;
                                                for (int i = 0; i < jsonArray.length(); i++) {
                                                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                                                    int DeviceType = jsonObject.getInt("DeviceType");
                                                    int dataType = jsonObject.getInt("DataType");
                                                    int fontSize = jsonObject.getInt("FontSize");
                                                    boolean isBold = jsonObject.getBoolean("IsBold");
                                                    int textAlignment = jsonObject.getInt("TextAlignment");
                                                    int delayInMilli = jsonObject.getInt("DelayInMilli");
                                                    boolean beep = jsonObject.getBoolean("Beep");
                                                    int t = 0;
                                                    t = total + Integer.parseInt(_ServiceCharges_);
                                                    String data = "";
                                                    if (dataType == 2) {
                                                        data = jsonObject.getString("Data")
                                                                .replace("_DistrictName_", DistrictName)
                                                                .replace("_TicketNo_", ticketNo)
                                                                .replace("_OffenderName_", _OffenderName_)
                                                                .replace("_VehicleNumber_", _VehicleNumber_)
                                                                .replace("_TicketAmount_", total + "")
                                                                .replace("_ServiceCharges_", _ServiceCharges_)
                                                                .replace("_TempPaid_", "0")
                                                                .replace("_TOName_", _TOName_)
                                                                .replace("_DocumentName_", ListClass.fragment2.get(0).getDocName())
                                                                .replace("_DocumentNumber_", ListClass.fragment2.get(0).getDocNo())
                                                                .replace("_UserID_", posUserId)
                                                                .replace("_TotalAmount_", t + "")
                                                                .replace("_ViolationsCodes_", violationCode)

                                                                .replace("_POSIssuanceDateTime_", currentDateTime)
                                                                .replace("_TO_ID_", String.valueOf(_TO_ID_))
                                                                .replace("_DutyPoint_ID_", String.valueOf(dutyPointId))
                                                                .replace("_District_ID_", String.valueOf(districtId))
                                                                .replace("_TicketAction_ID_", String.valueOf(ListClass.fragment2.get(0).getTicketActionID()))
                                                                .replace("_DocumentCell_ID_", String.valueOf(documentCellId))
                                                                .replace("_Box_ID_", String.valueOf(boxId))
                                                                .replace("_DocumentType_ID_", String.valueOf(ListClass.fragment2.get(0).getDocumentTypeId()))
                                                                .replace("_VehicleType_ID_", String.valueOf(FragmentVehicleType.VehicleType_ID))
                                                                .replace("_VehicleCategory_ID_", String.valueOf(FragmentVehicleType.VehicleCategory_ID))
                                                                .replace("_OffenderType_ID_", String.valueOf(ListClass.fragment1.get(0).getOffenderTypeId()))
                                                                .replace("_ApplicationVersion_", String.valueOf(Constants.APPLICATION_VERSION))
                                                                .replace("_ApplicationName_", context.getString(R.string.app_name))
                                                                .replace("_LicenseNo_", ListClass.fragment1.get(0).getLicenseNo())
                                                                .replace("_DistrictTerminal_ID_", String.valueOf(ListClass.fragment2.get(0).getDistrictTerminalId()))
                                                                .replace("_VehicleDistrict_ID_", String.valueOf(ListClass.fragment2.get(0).getVehicleDistrictId()))
                                                                .replace("_Date_", dateString) + ContactsAdapter.QrCode;
                                                        smsBody = "";
                                                        smsBody = data;
                                                        smsBody = ReceiptValidator.md5(smsBody);
                                                        MyLogger.error("data001", "data : " + i + " : " + smsBody);
                                                    } else {
                                                        data = jsonObject.getString("Data")
                                                                .replace("_DistrictName_", DistrictName)
                                                                .replace("_TicketNo_", ticketNo)
                                                                .replace("_OffenderName_", _OffenderName_)
                                                                .replace("_VehicleNumber_", _VehicleNumber_)
                                                                .replace("_TicketAmount_", total + "")
                                                                .replace("_ServiceCharges_", _ServiceCharges_)
                                                                .replace("_TOName_", _TOName_)
                                                                .replace("_DocumentName_", ListClass.fragment2.get(0).getDocName())
                                                                .replace("_DocumentNumber_", ListClass.fragment2.get(0).getDocNo())
                                                                .replace("_UserID_", posUserId)
                                                                .replace("_TotalAmount_", t + "")
                                                                .replace("_ViolationsCodes_", violationCode)
                                                                .replace("_TempPaid_", "0")
                                                                .replace("_POSIssuanceDateTime_", currentDateTime)
                                                                .replace("_TO_ID_", String.valueOf(_TO_ID_))
                                                                .replace("_DutyPoint_ID_", String.valueOf(dutyPointId))
                                                                .replace("_District_ID_", String.valueOf(districtId))
                                                                .replace("_TicketAction_ID_", String.valueOf(ListClass.fragment2.get(0).getTicketActionID()))
                                                                .replace("_DocumentCell_ID_", String.valueOf(documentCellId))
                                                                .replace("_Box_ID_", String.valueOf(boxId))
                                                                .replace("_DocumentType_ID_", String.valueOf(ListClass.fragment2.get(0).getDocumentTypeId()))
                                                                .replace("_VehicleType_ID_", String.valueOf(FragmentVehicleType.VehicleType_ID))
                                                                .replace("_VehicleCategory_ID_", String.valueOf(FragmentVehicleType.VehicleCategory_ID))
                                                                .replace("_OffenderType_ID_", String.valueOf(ListClass.fragment1.get(0).getOffenderTypeId()))
                                                                .replace("_ApplicationVersion_", String.valueOf(Constants.APPLICATION_VERSION))
                                                                .replace("_ApplicationName_", context.getString(R.string.app_name))
                                                                .replace("_LicenseNo_", ListClass.fragment1.get(0).getLicenseNo())
                                                                .replace("_DistrictTerminal_ID_", String.valueOf(ListClass.fragment2.get(0).getDistrictTerminalId()))
                                                                .replace("_VehicleDistrict_ID_", String.valueOf(ListClass.fragment2.get(0).getVehicleDistrictId()))
                                                                .replace("_Date_", dateString);
                                                    }

                                                    MyLogger.error(TAG, "onClick: " + data);

                                                    PrintingObject printingObject = new PrintingObject();
                                                    printingObject.setDeviceType(DeviceType);
                                                    printingObject.setDataType(dataType);

                                                    printingObject.setData(data);
                                                    printingObject.setBold(isBold);
                                                    printingObject.setBeep(beep);
                                                    printingObject.setFontSize(fontSize);
                                                    printingObject.setDelayInMilli(delayInMilli);
                                                    printingObject.setTextAlignment(textAlignment);

                                                    ListClass.printingListOffline.add(printingObject);
                                                }
                                            } else if (paid == Constants.ImPound) {
                                                //long string
                                                String receiptDataOffline = new SP().loadPreferences(context, Constants.impound);

                                                JSONArray jsonArray = new JSONArray(receiptDataOffline);
                                                // Iterate over the elements
                                                ListClass.printingListOffline.clear();
                                                eTicketNo = ticketNo;
                                                for (int i = 0; i < jsonArray.length(); i++) {
                                                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                                                    int DeviceType = jsonObject.getInt("DeviceType");
                                                    int dataType = jsonObject.getInt("DataType");
                                                    int fontSize = jsonObject.getInt("FontSize");
                                                    boolean isBold = jsonObject.getBoolean("IsBold");
                                                    int textAlignment = jsonObject.getInt("TextAlignment");
                                                    int delayInMilli = jsonObject.getInt("DelayInMilli");
                                                    boolean beep = jsonObject.getBoolean("Beep");
                                                    int t = 0;
                                                    t = total + Integer.parseInt(_ServiceCharges_);
                                                    String data = "";
                                                    if (dataType == 2) {

                                                        data = jsonObject.getString("Data")
                                                                .replace("_DistrictName_", DistrictName)
                                                                .replace("_TicketNo_", ticketNo)
                                                                .replace("_OffenderName_", _OffenderName_)
                                                                .replace("_VehicleNumber_", _VehicleNumber_)
                                                                .replace("_TerminalName_", FragmentVehicleInfo.terminalName)
                                                                .replace("_ViolationsCodes_", violationCode)
                                                                .replace("_TicketAmount_", total + "")
                                                                .replace("_ServiceCharges_", _ServiceCharges_)
                                                                .replace("_TOName_", _TOName_)
                                                                .replace("_DocumentName_", ListClass.fragment2.get(0).getDocNo())
                                                                .replace("_UserID_", posUserId)
                                                                .replace("_TotalAmount_", t + "")
                                                                .replace("_DocumentNumber_", ListClass.fragment2.get(0).getDocNo())

                                                                .replace("_ViolationsCodes_", violationCode)
                                                                .replace("_TempPaid_", "0")
                                                                .replace("_POSIssuanceDateTime_", currentDateTime)
                                                                .replace("_TO_ID_", String.valueOf(_TO_ID_))
                                                                .replace("_DutyPoint_ID_", String.valueOf(dutyPointId))
                                                                .replace("_District_ID_", String.valueOf(districtId))
                                                                .replace("_TicketAction_ID_", String.valueOf(ListClass.fragment2.get(0).getTicketActionID()))
                                                                .replace("_DocumentCell_ID_", String.valueOf(documentCellId))
                                                                .replace("_Box_ID_", String.valueOf(boxId))
                                                                .replace("_DocumentType_ID_", String.valueOf(ListClass.fragment2.get(0).getDocumentTypeId()))
                                                                .replace("_VehicleType_ID_", String.valueOf(FragmentVehicleType.VehicleType_ID))
                                                                .replace("_VehicleCategory_ID_", String.valueOf(FragmentVehicleType.VehicleCategory_ID))
                                                                .replace("_OffenderType_ID_", String.valueOf(ListClass.fragment1.get(0).getOffenderTypeId()))
                                                                .replace("_ApplicationVersion_", String.valueOf(Constants.APPLICATION_VERSION))
                                                                .replace("_ApplicationName_", context.getString(R.string.app_name))
                                                                .replace("_LicenseNo_", ListClass.fragment1.get(0).getLicenseNo())
                                                                .replace("_DistrictTerminal_ID_", String.valueOf(ListClass.fragment2.get(0).getDistrictTerminalId()))
                                                                .replace("_VehicleDistrict_ID_", String.valueOf(ListClass.fragment2.get(0).getVehicleDistrictId()))

                                                                .replace("_Date_", dateString) + ContactsAdapter.QrCode;

                                                        smsBody = "";
                                                        smsBody = data;
                                                        smsBody = ReceiptValidator.md5(smsBody);
                                                        MyLogger.error("data001", "data : " + i + " : " + smsBody);


                                                    } else {
                                                        data = jsonObject.getString("Data")
                                                                .replace("_DistrictName_", DistrictName)
                                                                .replace("_TicketNo_", ticketNo)
                                                                .replace("_OffenderName_", _OffenderName_)
                                                                .replace("_VehicleNumber_", _VehicleNumber_)
                                                                .replace("_TerminalName_", FragmentVehicleInfo.terminalName)
                                                                .replace("_ViolationsCodes_", violationCode)
                                                                .replace("_TicketAmount_", total + "")
                                                                .replace("_ServiceCharges_", _ServiceCharges_)
                                                                .replace("_TOName_", _TOName_)
                                                                .replace("_DocumentName_", ListClass.fragment2.get(0).getDocNo())
                                                                .replace("_UserID_", posUserId)
                                                                .replace("_TotalAmount_", t + "")
                                                                .replace("_ViolationsCodes_", violationCode)
                                                                .replace("_TempPaid_", "0")
                                                                .replace("_DocumentNumber_", ListClass.fragment2.get(0).getDocNo())

                                                                .replace("_POSIssuanceDateTime_", currentDateTime)
                                                                .replace("_TO_ID_", String.valueOf(_TO_ID_))
                                                                .replace("_DutyPoint_ID_", String.valueOf(dutyPointId))
                                                                .replace("_District_ID_", String.valueOf(districtId))
                                                                .replace("_TicketAction_ID_", String.valueOf(ListClass.fragment2.get(0).getTicketActionID()))
                                                                .replace("_DocumentCell_ID_", String.valueOf(documentCellId))
                                                                .replace("_Box_ID_", String.valueOf(boxId))
                                                                .replace("_DocumentType_ID_", String.valueOf(ListClass.fragment2.get(0).getDocumentTypeId()))
                                                                .replace("_VehicleType_ID_", String.valueOf(FragmentVehicleType.VehicleType_ID))
                                                                .replace("_VehicleCategory_ID_", String.valueOf(FragmentVehicleType.VehicleCategory_ID))
                                                                .replace("_OffenderType_ID_", String.valueOf(ListClass.fragment1.get(0).getOffenderTypeId()))
                                                                .replace("_ApplicationVersion_", String.valueOf(Constants.APPLICATION_VERSION))
                                                                .replace("_ApplicationName_", context.getString(R.string.app_name))
                                                                .replace("_LicenseNo_", ListClass.fragment1.get(0).getLicenseNo())
                                                                .replace("_DistrictTerminal_ID_", String.valueOf(ListClass.fragment2.get(0).getDistrictTerminalId()))
                                                                .replace("_VehicleDistrict_ID_", String.valueOf(ListClass.fragment2.get(0).getVehicleDistrictId()))

                                                                .replace("_Date_", dateString);
                                                    }
                                                    MyLogger.error(TAG, "onClick: " + data);

                                                    PrintingObject printingObject = new PrintingObject();
                                                    printingObject.setDeviceType(DeviceType);
                                                    printingObject.setDataType(dataType);

                                                    printingObject.setData(data);
                                                    printingObject.setBold(isBold);
                                                    printingObject.setBeep(beep);
                                                    printingObject.setFontSize(fontSize);
                                                    printingObject.setDelayInMilli(delayInMilli);
                                                    printingObject.setTextAlignment(textAlignment);

                                                    ListClass.printingListOffline.add(printingObject);
                                                }
                                            }
//                                            boolean isValid = false;
////                                        if(true){
//                                            while (isValid) {
//                                                if (dbHelper.getNoOfRows6() > 0) {
//
//
//                                                    if (dbHelper.checkTicketNo( ticketNo)) {
//                                                        AppController.getOfflineTicketNo();

                                            ((MainActivity) getActivity).loadFragment(AppConstants.FragmentNames.printAll, Constants.offlinePrintChallan, model);
//                                                    } else {
//                                                    }
//                                                } else {
//                                                    isValid = true;
//                                                }
//                                            }

//                                        }else{

//                                        }

                                        } catch (JSONException e) {
                                            Toast.makeText(context, "Exception : " + e.getMessage(), Toast.LENGTH_LONG).show();
                                            MyLogger.error(TAG, "Exception: " + e.getMessage());
                                        }

                                        model.setTicketNo(ticketNo);
                                        model.setSmsBody(smsBody);
                                        MyLogger.error("ContactsAdapterQrCode", smsBody);
                                        // ticket paid means insert record here and update ticket no
                                        if (ticketNo != "" && !(jsonString2.isEmpty())) {

                                            boolean isUpdated = new DBHelper(context).insertTable6(context, model);
                                            new SP().savePreferences(context, "offlineNo", ListClass.offlineTicketNoList.get(1));

                                            if (isUpdated) {
//                                        AppLog.writeToLog(getActivity, ticketNo + " is saved in local sqlite");
                                                sp.savePreferences(context, Constants.lastVehicleType_ID, FragmentVehicleType.VehicleType_ID + "");
                                                sp.savePreferences(context, Constants.lastMobileNo, ListClass.fragment1.get(0).getStrMobile());
                                                sp.savePreferences(context, Constants.lastOffenderName, ListClass.fragment1.get(0).getStrName());
                                                sp.savePreferences(context, Constants.lastVehicleNo, ListClass.fragment2.get(0).getVehicleNo());
                                                sp.savePreferences(context, Constants.lastTicketAmount, total + "");


                                            }
                                        }


                                    } else {
                                        MyLogger.error("checkLimit", "Limit Exceeded");
                                        FragmentReviewChallan.btn2.setVisibility(View.VISIBLE);
//                                Toast.makeText(context, "Offline Account Limit is Exceeded \n Available internet to proceed", Toast.LENGTH_LONG).show();
                                        String str = sp.loadPreferences(context, "limitExceed");

                                        Toast.makeText(context, str, Toast.LENGTH_LONG).show();
                                    }
                                }
//            } else {
//                Toast.makeText(context, "Can not pay challan offline", Toast.LENGTH_LONG).show();
//            }
                                if (progressDialog.isShowing()) {
                                    progressDialog.dismiss();
                                }
                            } else {
                                Toast.makeText(context, "Record Already saved, RePrint", Toast.LENGTH_LONG).show();
                                MyLogger.error("OfflineChallan001 ", "Record Already saved RePrint");
                                if (progressDialog.isShowing()) {
                                    progressDialog.dismiss();
                                }
                                FragmentReviewChallan.btn2.setVisibility(View.VISIBLE);
                            }
                        }
                    }
                } else {
                    new MyDialogue().showCustomDialog(getActivity, getActivity, "Connect with internet first", 0,
                            true, false);
                }
            }
        }
        return ListClass.printingListOffline;
    }

    public ArrayList<PrintingObject> GenerateDeposit(Context context) {
        SP sp = new SP();
        String jsonString = sp.loadPreferences(context, "AuthUserArray");
        String posUserId = "";
        String posPassword = "";


        JSONArray jsonArray = null;
        try {
            jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject tableObject = jsonArray.getJSONObject(i);
                posUserId = tableObject.getString("POSUserID");
                posPassword = tableObject.getString("POSPassword");
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        AuthenticationObject auth = new AuthenticationObject(
                Constants.USER_TYPE_ID,
                posUserId,
                posPassword,
                Constants.TOKEN_NUMBER,
                Constants.getDeviceId(context),
                Constants.APPLICATION_VERSION,
                context.getString(R.string.app_name),
                Constants.API_VERSION, MainActivity.fcmToken);
        ProductObject product = new ProductObject(Constants.PRODUCT_CODE_ONE, Constants.GenerateDeposit);
        RequestObject1 request = new RequestObject1(auth, product);

        ProgressDialog progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        AppLog.writeToLog(context, "GenerateDeposit: " + Constants.GenerateDeposit);
        AppLog.writeToLog(context, "Request : " + new Gson().toJson(request));
        AppUtils.getAPIService(context).DepositSlip(request).enqueue(new Callback<Response3>() {
            @Override
            public void onResponse(Call<Response3> call, Response<Response3> response) {


                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }

                if (response.isSuccessful()) {
                    Response3.ResponseObject responseObject = response.body().getResponseObject();
                    String output = response.body().getOutput();
                    AppLog.writeToLog(context, "Response : " + new Gson().toJson((response.body().getResponseObject())));
                    int DeviceTypeID = responseObject.getDeviceTypeID();
                    sp.savePreferences(context, "DeviceTypeID", DeviceTypeID + "");
                    boolean IsUpdateAvailable = responseObject.isIsUpdateAvailable();
                    boolean Status = responseObject.isStatus();
                    String StatusDetails = responseObject.getStatusDetails();
//                    boolean HasOfflineMode = response.body().getResponseObject().hasOfflineMode();
                    int getOfflineAmountLimit = response.body().getResponseObject().getOfflineAmountLimit();
                    boolean IsLogoutRequired = response.body().getResponseObject().isLogoutRequired();
                    sp.savePreferences(context, Constants.isLogoutRequired, IsLogoutRequired + "");

                    if (IsUpdateAvailable) {
                        if (getActivity != null) {
                            checkUpdate(context, false, false, getActivity, false);
                        }
                    }

                    uploadChallan(getActivity);


//                    if (IsLogoutRequired) {
//
//                        signOut(getActivity[0]);
//                    }
                    sp.savePreferences(context, Constants.getOfflineAmountLimit, getOfflineAmountLimit + "");
//                    sp.savePreferences(context, Constants.HasOfflineMode, HasOfflineMode + "");
                    if (Status) {
                        try {
                            JsonElement outputElement = null;
                            JsonArray tableArray = null;
                            if (output != null) {
                                outputElement = new JsonParser().parse(output);
                                JsonObject jsonObject = outputElement.getAsJsonObject();
                                tableArray = jsonObject.getAsJsonArray("Table");
                            }

                            ListClass.depositSlipList.clear();
                            try {
                                for (int i = 0; i < tableArray.size(); i++) {
                                    JsonObject tableObject = tableArray.get(i).getAsJsonObject();
                                    int DepositSlip_ID = tableObject.get("DepositSlip_ID").getAsInt();
                                    long TicketNo = tableObject.get("TicketNo").getAsLong();
                                    int Amount = tableObject.get("Amount").getAsInt();
                                    int ServiceCharges = tableObject.get("ServiceCharges").getAsInt();
                                    int ChallanAmount = tableObject.get("ChallanAmount").getAsInt();
                                    int TotalServiceCharges = tableObject.get("TotalServiceCharges").getAsInt();
                                    int NoOfTickets = tableObject.get("NoOfTickets").getAsInt();
                                    int TotalAmount = tableObject.get("TotalAmount").getAsInt();

                                    DepositSlipModel model = new DepositSlipModel();
                                    model.setDepositSlip_ID(DepositSlip_ID);
                                    model.setTicketNo(TicketNo);
                                    model.setAmount(Amount);
                                    model.setServiceCharges(ServiceCharges);
                                    model.setChallanAmount(ChallanAmount);
                                    model.setTotalServiceCharges(TotalServiceCharges);
                                    model.setNoOfTickets(NoOfTickets);
                                    model.setTotalAmount(TotalAmount);

                                    ListClass.depositSlipList.add(model);
                                }
                            } catch (UnsupportedOperationException e) {
                                MyLogger.error("Exception Unsupported", e.getMessage());

                            }
                            ((MainActivity) context).loadFragment(
                                    AppConstants.FragmentNames.printAll, Constants.printDepositSlip, new OfflineModel()
                            );

                        } catch (Exception e) {
                            Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    } else {
                        boolean isToast = response.body().getResponseObject().IsToast();
                        if (isToast) {
                            Toast.makeText(context, StatusDetails, Toast.LENGTH_LONG).show();
                        } else {
                            if (getActivity != null) {
                                myDialogue.showCustomDialog(context, getActivity, StatusDetails, 0, true, false);

                            }
                        }
//                        Toast.makeText(context, "Error : " + StatusDetails, Toast.LENGTH_LONG).show();
                    }

                } else {
                    try {
                        AppLog.writeToLogException(context, "Response : " + new Gson().toJson((response.errorBody().string())));
                    } catch (IOException e) {
                        MyLogger.error("Unsuccessful Exception", e.getMessage());
                        e.printStackTrace();
                    }
                    System.out.println("Response Code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Response3> call, Throwable t) {

                if (t instanceof SocketTimeoutException) {
                    MyLogger.error("SocketTimeout001", t.getMessage());
//                    ((MainActivity) context).removeLastFragment();
                }
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
                MyLogger.error("request failed", t.getMessage());
                if (getActivity != null) {
                    new MyDialogue().showCustomDialog(context, getActivity, "Connection Timeout ", 0, true, false);
                } else {
                    Toast.makeText(context, "Connection Timeout", Toast.LENGTH_SHORT).show();
                }
                AppLog.writeToLogException(context, "onFailure : " + new Gson().toJson((t.getMessage())));


            }
        });

        return ListClass.printingList;
    }

    public ArrayList<PrintingObject> DepositSlip(Context context, boolean isPrint, AppController appController, FragmentActivity... getActivity) {
        SP sp = new SP();
        String jsonString = sp.loadPreferences(context, "AuthUserArray");
        String posUserId = "";
        String posPassword = "";


        JSONArray jsonArray = null;
        try {
            jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject tableObject = jsonArray.getJSONObject(i);
                posUserId = tableObject.getString("POSUserID");
                posPassword = tableObject.getString("POSPassword");
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        AuthenticationObject auth = new AuthenticationObject(
                Constants.USER_TYPE_ID,
                posUserId,
                posPassword,
                Constants.TOKEN_NUMBER,
                Constants.getDeviceId(context),
                Constants.APPLICATION_VERSION,
                context.getString(R.string.app_name),
                Constants.API_VERSION, MainActivity.fcmToken);
        ProductObject product = new ProductObject(Constants.PRODUCT_CODE_ONE, Constants.GenerateDepositSlip);
        RequestObject1 request = new RequestObject1(auth, product);

//        if(!isPrint){
//        ProgressDialog progressDialog = new ProgressDialog(context);
//        progressDialog.setMessage("Loading...");
//        progressDialog.setCancelable(false);
//        progressDialog.show();
//        }

//        ProgressDialog finalProgressDialog = progressDialog;

        AppLog.writeToLog(context, "GenerateDepositSlip: " + Constants.GenerateDepositSlip);
        AppLog.writeToLog(context, "Request : " + new Gson().toJson(request));
        try {
            Call<Response3> call = AppUtils.getAPIService(context).DepositSlip(request);
            Response<Response3> response = call.execute();
            if (response.isSuccessful()) {
                Response3.ResponseObject responseObject = response.body().getResponseObject();
                String output = response.body().getOutput();
                AppLog.writeToLog(context, "Response : " + new Gson().toJson((response.body().getResponseObject())));
                int DeviceTypeID = responseObject.getDeviceTypeID();
                sp.savePreferences(context, "DeviceTypeID", DeviceTypeID + "");
                boolean IsUpdateAvailable = responseObject.isIsUpdateAvailable();
                boolean Status = responseObject.isStatus();
                String StatusDetails = responseObject.getStatusDetails();
//                    boolean HasOfflineMode = response.body().getResponseObject().hasOfflineMode();
                int getOfflineAmountLimit = response.body().getResponseObject().getOfflineAmountLimit();
                boolean IsLogoutRequired = response.body().getResponseObject().isLogoutRequired();
                sp.savePreferences(context, Constants.isLogoutRequired, IsLogoutRequired + "");

//                    if (IsLogoutRequired) {
//                        signOut(getActivity[0]);
//                    }
                if (IsUpdateAvailable) {
                    if (FragmentDashboard.getActivity != null) {
                        checkUpdate(context, false, false, FragmentDashboard.getActivity, false);

                    }
                }

                sp.savePreferences(context, Constants.getOfflineAmountLimit, getOfflineAmountLimit + "");
//                    sp.savePreferences(context, Constants.HasOfflineMode, HasOfflineMode + "");
                if (Status) {
                    try {

                        JsonElement outputElement = new JsonParser().parse(output);
                        JsonArray tableArray = outputElement.getAsJsonArray();
                        ListClass.printingDepositList.clear();
                        try {
                            for (int i = 0; i < tableArray.size(); i++) {
                                JsonObject tableObject = tableArray.get(i).getAsJsonObject();
                                int FontSize = tableObject.get("FontSize").getAsInt();
                                int DeviceType = tableObject.get("DeviceType").getAsInt();
                                int DataType = tableObject.get("DataType").getAsInt();
                                boolean IsBold = tableObject.get("IsBold").getAsBoolean();
                                boolean Beep = tableObject.get("Beep").getAsBoolean();
                                String Data = tableObject.get("Data").getAsString();
                                int DelayInMilli = tableObject.get("DelayInMilli").getAsInt();
                                int TextAlignment = tableObject.get("TextAlignment").getAsInt();

                                PrintingObject printingObject = new PrintingObject();
                                printingObject.setDeviceType(DeviceType);
                                printingObject.setDataType(DataType);

                                printingObject.setData(Data);
                                printingObject.setBold(IsBold);
                                printingObject.setBeep(Beep);
                                printingObject.setFontSize(FontSize);
                                printingObject.setDelayInMilli(DelayInMilli);
                                printingObject.setTextAlignment(TextAlignment);

                                ListClass.printingDepositList.add(printingObject);
                            }
                        } catch (UnsupportedOperationException e) {
                            MyLogger.error("Exception Unsupported", e.getMessage());

                        }
                        MyLogger.error("", "" + ListClass.printingDepositList.size());

                    } catch (Exception e) {
                        Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                    }

                } else {
                    boolean isToast = response.body().getResponseObject().IsToast();
                    if (isToast) {
                        Toast.makeText(context, StatusDetails, Toast.LENGTH_LONG).show();
                    } else {
                        myDialogue.showCustomDialog(context, getActivity[0], StatusDetails, 0, true, false);
                    }
//                        Toast.makeText(context, "Error : " + StatusDetails, Toast.LENGTH_LONG).show();
                }


            } else {
                try {
                    AppLog.writeToLogException(context, "Response : " + new Gson().toJson((response.errorBody().string())));
                } catch (IOException e) {
                    MyLogger.error("Unsuccessful Exception", e.getMessage());
                    e.printStackTrace();
                }
                System.out.println("Response Code: " + response.code());
            }
        } catch (IOException e) {
            e.printStackTrace();
            // Handle IOException
        }

//        AppUtils.getAPIService(context).DepositSlip(request).enqueue(new Callback<Response3>() {
//            @Override
//            public void onResponse(Call<Response3> call, Response<Response3> response) {
//
//
////                if (progressDialog.isShowing()) {
////                    progressDialog.dismiss();
////                }
//                if (response.isSuccessful()) {
//                    Response3.ResponseObject responseObject = response.body().getResponseObject();
//                    String output = response.body().getOutput();
//                    AppLog.writeToLog(context, "Response : " + new Gson().toJson((response.body().getResponseObject())));
//                    int DeviceTypeID = responseObject.getDeviceTypeID();
//                    sp.savePreferences(context, "DeviceTypeID", DeviceTypeID + "");
//                    boolean IsUpdateAvailable = responseObject.isIsUpdateAvailable();
//                    boolean Status = responseObject.isStatus();
//                    String StatusDetails = responseObject.getStatusDetails();
////                    boolean HasOfflineMode = response.body().getResponseObject().hasOfflineMode();
//                    int getOfflineAmountLimit = response.body().getResponseObject().getOfflineAmountLimit();
//                    boolean IsLogoutRequired = response.body().getResponseObject().isLogoutRequired();
//                    sp.savePreferences(context, Constants.isLogoutRequired, IsLogoutRequired + "");
//
////                    if (IsLogoutRequired) {
////                        signOut(getActivity[0]);
////                    }
//                    if (IsUpdateAvailable) {
//                        if (FragmentDashboard.getActivity != null) {
//                            checkUpdate(context, false, false, FragmentDashboard.getActivity, false);
//
//                        }
//                    }
//
//                    sp.savePreferences(context, Constants.getOfflineAmountLimit, getOfflineAmountLimit + "");
////                    sp.savePreferences(context, Constants.HasOfflineMode, HasOfflineMode + "");
//                    if (Status) {
//                        try {
//
//                            JsonElement outputElement = new JsonParser().parse(output);
//                            JsonArray tableArray = outputElement.getAsJsonArray();
//                            ListClass.printingDepositList.clear();
//                            try {
//                                for (int i = 0; i < tableArray.size(); i++) {
//                                    JsonObject tableObject = tableArray.get(i).getAsJsonObject();
//                                    int FontSize = tableObject.get("FontSize").getAsInt();
//                                    int DeviceType = tableObject.get("DeviceType").getAsInt();
//                                    int DataType = tableObject.get("DataType").getAsInt();
//                                    boolean IsBold = tableObject.get("IsBold").getAsBoolean();
//                                    boolean Beep = tableObject.get("Beep").getAsBoolean();
//                                    String Data = tableObject.get("Data").getAsString();
//                                    int DelayInMilli = tableObject.get("DelayInMilli").getAsInt();
//                                    int TextAlignment = tableObject.get("TextAlignment").getAsInt();
//
//                                    PrintingObject printingObject = new PrintingObject();
//                                    printingObject.setDeviceType(DeviceType);
//                                    printingObject.setDataType(DataType);
//
//                                    printingObject.setData(Data);
//                                    printingObject.setBold(IsBold);
//                                    printingObject.setBeep(Beep);
//                                    printingObject.setFontSize(FontSize);
//                                    printingObject.setDelayInMilli(DelayInMilli);
//                                    printingObject.setTextAlignment(TextAlignment);
//
//                                    ListClass.printingDepositList.add(printingObject);
//                                }
//                            } catch (UnsupportedOperationException e) {
//                                MyLogger.error("Exception Unsupported", "" + e.getMessage());
//
//                            }
//                            MyLogger.error("", "" + ListClass.printingDepositList.size());
//
//                        } catch (Exception e) {
//                            Toast.makeText(context, "" + e.getMessage(), Toast.LENGTH_LONG).show();
//                        }
//
//                    } else {
//                        boolean isToast = response.body().getResponseObject().isToast();
//                        if (isToast) {
//                            Toast.makeText(context, StatusDetails, Toast.LENGTH_LONG).show();
//                        } else {
//                            myDialogue.showCustomDialog(context, getActivity[0], StatusDetails, 0, true, false);
//                        }
////                        Toast.makeText(context, "Error : " + StatusDetails, Toast.LENGTH_LONG).show();
//                    }
//
//
//                } else {
//                    try {
//                        AppLog.writeToLogException(context, "Response : " + new Gson().toJson((response.errorBody().string())));
//                    } catch (IOException e) {
//                        MyLogger.error("Unsuccessful Exception", "" + e.getMessage());
//                        e.printStackTrace();
//                    }
//                    System.out.println("Response Code: " + response.code());
//                }
//            }
//
//            @Override
//            public void onFailure(Call<Response3> call, Throwable t) {
//
//                if (t instanceof SocketTimeoutException) {
//                    MyLogger.error("SocketTimeout001", "" + t.getMessage());
////                    new MyDialogue().showCustomDialog(getActivity[0], getActivity[0], "Connection Timeout ", 0, true,false);
//
////                    ((MainActivity) context).removeLastFragment();
//                }
////                if (progressDialog.isShowing()) {
////                    progressDialog.dismiss();
////                }
//                new MyDialogue().showCustomDialog(getActivity[0], getActivity[0], "Connection Timeout ", 0, true, false);
//                AppLog.writeToLogException(context, "onFailure : " + new Gson().toJson((t.getMessage())));
//
////                Toast.makeText(context, "" + t.getMessage(), Toast.LENGTH_SHORT).show();
//                MyLogger.error("Request Failed: ", t.getMessage());
//            }
//        });

        return ListClass.printingDepositList;
    }

    public void OfflineTicketIssuance(Context context, String getOfflineDataArray, String ticketNo, boolean isLogout, FragmentActivity getActivity) {
        SP sp = new SP();
        Req4 request = new Req4();
        try {
            JSONObject offlineDataObject = new JSONObject(getOfflineDataArray);
            String AuthenticationObject = offlineDataObject.getJSONObject("AuthenticationObject").toString();
            // ProductObject is change from local database because in local db action type is saved as 1 we need 2
            ProductObject ProductObject = new ProductObject(Constants.PRODUCT_CODE_ONE, Constants.OfflineTicket);
            AuthenticationObject authenticationObject = new Gson().fromJson(AuthenticationObject, AuthenticationObject.class);
            request.setAuthenticationObject(authenticationObject);
            request.setProductObject(ProductObject);
            request.setTicketObject(ListClass.ticketObjectListOffline);
            request.setTicketViolationsObject(ListClass.violationsObjectsListOffline);

        } catch (JSONException e) {
            Toast.makeText(context, "Exception offline Request" + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }

        MyLogger.error("upload", "1 " + ListClass.ticketObjectListOffline.size());
        MyLogger.error("upload", "2 " + ListClass.violationsObjectsListOffline.size());
        MyLogger.error("upload", "3 " + ListClass.dbIds.size());
//        ProgressDialog progressDialog = new ProgressDialog(context);
//        progressDialog.setMessage("Uploading...");
//        progressDialog.show();

        AppLog.writeToLog(context, "OfflineTicketIssuance: " + Constants.OfflineTicket);
        AppLog.writeToLog(context, "Request : " + new Gson().toJson(request));

        AppUtils.getAPIService(context).OfflineTicket(request).enqueue(new Callback<Response3>() {
            @Override
            public void onResponse(Call<Response3> call, Response<Response3> response) {


//                if (progressDialog.isShowing()) {
//                    progressDialog.dismiss();
//                }

                if (response.isSuccessful()) {
                    AppLog.writeToLog(getActivity, "Response : " + new Gson().toJson((response.body().getResponseObject())));
                    String jsonString = new Gson().toJson(response.body());
                    System.out.println("jsonObject: " + jsonString);
                    Response3.ResponseObject responseObject = response.body().getResponseObject();
                    String output = response.body().getOutput();

                    int DeviceTypeID = responseObject.getDeviceTypeID();
                    sp.savePreferences(context, "DeviceTypeID", DeviceTypeID + "");
                    boolean IsUpdateAvailable = responseObject.isIsUpdateAvailable();
                    boolean Status = responseObject.isStatus();
                    String StatusDetails = responseObject.getStatusDetails();

//                    boolean HasOfflineMode = response.body().getResponseObject().hasOfflineMode();
                    int getOfflineAmountLimit = response.body().getResponseObject().getOfflineAmountLimit();

                    sp.savePreferences(context, Constants.getOfflineAmountLimit, getOfflineAmountLimit + "");

                    boolean IsLogoutRequired = response.body().getResponseObject().isLogoutRequired();
                    sp.savePreferences(context, Constants.isLogoutRequired, IsLogoutRequired + "");

//                        sp.savePreferences(context, Constants.HasOfflineMode, HasOfflineMode + "");
//                    if (IsLogoutRequired) {
//                        signOut(getActivity);
//                    }


//                    sp.savePreferences(context, Constants.HasOfflineMode, HasOfflineMode + "");

                    if (IsUpdateAvailable) {
                        checkUpdate(context, false, false, getActivity, false);

//                        checkUpdate(context, false);
                    }
                    if (Status) {
//                        AppLog.writeToLog(getActivity, getOfflineDataArray + " Status is true from api ticket is uploaded");
                        try {
                            UploadResponse uploadResponse = new UploadResponse();
                            uploadResponse.status = true;
                            uploadResponse.dbIds = ListClass.dbIds;
                            ListClass.uploadResponseList.add(uploadResponse);
                            JsonElement outputElement = null;
                            JsonArray tableArray = null;
                            if (FragmentOfflineChallan.myAdapter != null) {
                                FragmentOfflineChallan.myAdapter.updateData(ListClass.depositSlipList);

                            }

                            if (output != null) {
                                outputElement = new JsonParser().parse(output);
                                JsonObject jsonObject = outputElement.getAsJsonObject();
                                tableArray = jsonObject.getAsJsonArray("Table");
                            }

                            for (int i = 0; i < tableArray.size(); i++) {
                                JsonObject tableObject = tableArray.get(i).getAsJsonObject();
                                long TicketNo = tableObject.get("TicketNo").getAsLong();
//                                new DBHelper(context).deleteUploadedSMS(TicketNo + "");
                                String dateTime = tableObject.get("CurrentDateTime").getAsString();
                                new DBHelper(context).deleteTable6byId(context, String.valueOf(TicketNo), dateTime);

//                                new DBHelper(context).insertTable13(context, "Send this sms to Given Mob No");
                            }
                            sp.clearPreference(context, Constants.totalLimit);
                            if (isLogout) {
                                if (new DBHelper(context).getNoOfRows6() <= 0) {
                                    new SP().savePreferences(context, "AuthUserArray", Constants.empty);
                                    new SP().savePreferences(context, "isLogin", Constants.empty);
                                    MainActivity.isDashboard = true;
                                    FragmentDashboard.getActivity.finish();
                                    Intent intent = new Intent(context, MainActivity.class);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                    context.startActivity(intent); // Start the launcher activity to reopen the app
                                } else {
                                    MyLogger.error("isLogout True ", "data size is not 0");
                                }
                            }
                        } catch (Exception e) {
                            System.out.println("ApiController: Exception : " + e.getMessage());

                            Toast.makeText(context, "Exception :  deleteTable6byId " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    } else {
                        boolean isToast = response.body().getResponseObject().IsToast();
                        if (isToast) {
                            Toast.makeText(context, "Status false " + StatusDetails, Toast.LENGTH_LONG).show();
                        } else {
                            if (getActivity != null) {
                                myDialogue.showCustomDialog(context, getActivity, StatusDetails, 0, true, false);

                            }
                        }
                        System.out.println("StatusDetails: false : " + StatusDetails);
//                        Toast.makeText(context, "Status false " + StatusDetails, Toast.LENGTH_LONG).show();
                    }
                } else {
                    try {
                        Toast.makeText(context, "response unsuccessful message: " + response.errorBody().string(), Toast.LENGTH_LONG).show();
                        AppLog.writeToLogException(getActivity, "Response : " + new Gson().toJson((response.errorBody().string())));
                        System.out.println("Response Code: " + response.errorBody().string());
                        System.out.println("Response Code: " + response.errorBody().string());
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    System.out.println("Response Code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Response3> call, Throwable t) {
//                if (progressDialog.isShowing()) {
//                    progressDialog.dismiss();
//                }
                if (t instanceof SocketTimeoutException) {
                    MyLogger.error("SocketTimeout001", t.getMessage());
//                    ((MainActivity) context).removeLastFragment();
                }
                AppLog.writeToLogException(getActivity, "onFailure : " + new Gson().toJson((t.getMessage())));

                System.out.println("Request Failed: " + t.getMessage());
            }
        });

    }



    public void cancelRequests(Context context, String getOfflineDataArray, String id, boolean isLogout, FragmentActivity getActivity) {
        SP sp = new SP();
        RequestObjectTicketIssuance request = new RequestObjectTicketIssuance();
        try {
            JSONObject offlineDataObject = new JSONObject(getOfflineDataArray);
            String AuthenticationObject = offlineDataObject.getJSONObject("AuthenticationObject").toString();
            // ProductObject is change from local database because in local db action type is saved as 1 we need 2
            ProductObject ProductObject = new ProductObject(Constants.PRODUCT_CODE_ONE, Constants.cancelTicket);
            AuthenticationObject authenticationObject = new Gson().fromJson(AuthenticationObject, AuthenticationObject.class);


            JSONArray TicketObjectArray = offlineDataObject.getJSONArray("TicketObject");

            String ticketNo1 = "";
            ListClass.violationsObjectsListCancel.clear();
            ListClass.ticketObjectCancelTickets.clear();
            for (int l = 0; l < TicketObjectArray.length(); l++) {
                TicketObject c = new Gson().fromJson(TicketObjectArray.get(l).toString(), TicketObject.class);
                ticketNo1= c.TicketNo;
                c.Box_ID=Integer.parseInt(id);
                System.out.println("ticketNo1: " + ticketNo1);

                ListClass.ticketObjectCancelTickets.add(c);
            }
            JSONArray TicketViolationsObjectArray = offlineDataObject.getJSONArray("TicketViolationsObject");

            for (int l = 0; l < TicketViolationsObjectArray.length(); l++) {
                TicketViolationsObject d = new Gson().fromJson(TicketViolationsObjectArray.get(l).toString(), TicketViolationsObject.class);
                MyLogger.error("TicketNo 012: ", d.getViolationAmount());
                MyLogger.error("TicketNo 012: ", "" + d.getTicketNo());
                d.setTicketNo(Long.parseLong(ticketNo1));
                Log.e("ticketNo1001",ticketNo1);
//                Total += Integer.parseInt(d.getViolationAmount());
                ListClass.violationsObjectsListCancel.add(d);


            }

            request.setAuthenticationObject(authenticationObject);
            request.setProductObject(ProductObject);
            request.setTicketObject(ListClass.ticketObjectCancelTickets);
            request.setTicketViolationsObject(ListClass.violationsObjectsListCancel);
            System.out.println("request: " + request);

        } catch (JSONException e) {
            Toast.makeText(context, "Exception offline Request" + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }

        System.out.println("jsonObject:request " + new Gson().toJson(request));
        AppUtils.getAPIService(context).CancelRequest(request).enqueue(new Callback<Response3>() {
            @Override
            public void onResponse(Call<Response3> call, Response<Response3> response) {

                if (response.isSuccessful()) {

                    String jsonString = new Gson().toJson(response.body());
                    System.out.println("jsonObject2: " + jsonString);
                    Response3.ResponseObject responseObject = response.body().getResponseObject();
                    String output = response.body().getOutput();

                    int DeviceTypeID = responseObject.getDeviceTypeID();
                    sp.savePreferences(context, "DeviceTypeID", DeviceTypeID + "");
                    boolean IsUpdateAvailable = responseObject.isIsUpdateAvailable();
                    boolean Status = responseObject.isStatus();
                    String StatusDetails = responseObject.getStatusDetails();

                    int getOfflineAmountLimit = response.body().getResponseObject().getOfflineAmountLimit();
                    sp.savePreferences(context, Constants.getOfflineAmountLimit, getOfflineAmountLimit + "");
                    boolean IsLogoutRequired = response.body().getResponseObject().isLogoutRequired();
                    sp.savePreferences(context, Constants.isLogoutRequired, IsLogoutRequired + "");

                    if (IsUpdateAvailable) {
                        checkUpdate(context, false, false, getActivity, false);
                    }
                    if (Status) {

//                        Toast.makeText(context,   StatusDetails, Toast.LENGTH_LONG).show();

                        Log.e("StatusDetails",StatusDetails);
                        try {
                            ArrayList<Response3.ResponseObject.TableItem> Table = responseObject.getTable();
                            if (Table != null && !Table.isEmpty()) {
                                for (Response3.ResponseObject.TableItem tableItem : Table) {
                                    int boxId = tableItem.getBox_ID();
                                    System.out.println("jsonBox_ID: " + boxId);
                                    Toast.makeText(context, " :  boxId " + boxId, Toast.LENGTH_LONG).show();

                                    new DBHelper(context).deleteTable15byId(context, String.valueOf(boxId)); // Convert int to String
                                }
                            } else {
                                System.out.println("Table is null or empty");
                            }
                            sp.clearPreference(context, Constants.totalLimit);
                            if (isLogout) {
                                if (new DBHelper(context).getNoOfRows15() <= 0) {
                                    new SP().savePreferences(context, "AuthUserArray", Constants.empty);
                                    new SP().savePreferences(context, "isLogin", Constants.empty);
                                    MainActivity.isDashboard = true;
                                    FragmentDashboard.getActivity.finish();
                                    Intent intent = new Intent(context, MainActivity.class);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                    context.startActivity(intent); // Start the launcher activity to reopen the app
                                } else {
                                    MyLogger.error("isLogout True ", "data size is not 0");
                                }
                            }
                        } catch (Exception e) {
                            System.out.println("ApiController: Exception : " + e.getMessage());

                            Toast.makeText(context, "Exception :  deleteTable6byId " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    } else {
                        boolean isToast = response.body().getResponseObject().IsToast();
                        if (isToast) {
                            Toast.makeText(context, "Status false " + StatusDetails, Toast.LENGTH_LONG).show();
                        } else {
                            if (getActivity != null) {
                                myDialogue.showCustomDialog(context, getActivity, StatusDetails, 0, true, false);

                            }
                        }
                        System.out.println("StatusDetails: false : " + StatusDetails);
//                        Toast.makeText(context, "Status false " + StatusDetails, Toast.LENGTH_LONG).show();
                    }
                } else {
                    try {
                        Toast.makeText(context, "response unsuccessful message: " + response.errorBody().string(), Toast.LENGTH_LONG).show();
                        AppLog.writeToLogException(getActivity, "Response : " + new Gson().toJson((response.errorBody().string())));
                        System.out.println("Response Code: " + response.errorBody().string());
                        System.out.println("Response Code: " + response.errorBody().string());
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    System.out.println("Response Code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Response3> call, Throwable t) {
//                if (progressDialog.isShowing()) {
//                    progressDialog.dismiss();
//                }
                if (t instanceof SocketTimeoutException) {
                    MyLogger.error("SocketTimeout001", t.getMessage());
//                    ((MainActivity) context).removeLastFragment();
                }
                AppLog.writeToLogException(getActivity, "onFailure : " + new Gson().toJson((t.getMessage())));

                System.out.println("Request Failed: " + t.getMessage());
            }
        });

    }

    public boolean checkUpdate(Context context, boolean isMsgShow, boolean isBackground, FragmentActivity getActivity, Boolean IsShowFromLogin) {
        MyLogger.error("BatchProcessor", "checkUpdateCall");
        SP sp = new SP();
        String jsonString = sp.loadPreferences(context, "AuthUserArray");
        String posUserId = "";
        String posPassword = "";

        JSONArray jsonArray = null;
        try {
            jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject tableObject = jsonArray.getJSONObject(i);
                posUserId = tableObject.getString("POSUserID");
                posPassword = tableObject.getString("POSPassword");
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        AuthenticationObject auth = new AuthenticationObject(
                Constants.USER_TYPE_ID,
                posUserId,
                posPassword,
                Constants.TOKEN_NUMBER,
                Constants.getDeviceId(context),
                Constants.APPLICATION_VERSION,
                context.getString(R.string.app_name),
                Constants.API_VERSION, MainActivity.fcmToken);
        ProductObject product = new ProductObject(Constants.PRODUCT_CODE_ONE, Constants.CheckUpdates);

        Req3 request = new Req3();
        request.setAuthenticationObject(auth);
        request.setProductObject(product);
//        ProgressDialog progressDialog = new ProgressDialog(context);
//        if (!isBackground) {
////            if (!((Activity) context).isFinishing()) {
//                //show dialog
//
//                progressDialog.setMessage("Loading...");
//                progressDialog.setCancelable(false);
//                progressDialog.show();
////            }
//        }
        if (InternetCheck.isInternetAvailable(context)) {
            boolean isPingSuccess = NetworkUtils.ping(context);
            if (isPingSuccess) {

                AppLog.writeToLog(context, "CheckUpdates: " + Constants.CheckUpdates);
                AppLog.writeToLog(context, "Request : " + new Gson().toJson(request));
                AppUtils.getAPIService(context).CheckUpdates(request).enqueue(new Callback<Response3>() {
                    @Override
                    public void onResponse(Call<Response3> call, Response<Response3> response) {


                        if (response.isSuccessful()) {

                            try {
                                new AppController().saveLastConnectivityDate(context);
                                AppLog.writeToLog(getActivity, "Response : " + new Gson().toJson((response.body().getResponseObject())));
                                String jsonString = new Gson().toJson(response.body().getResponseObject());
                                Response3.ResponseObject responseObject = response.body().getResponseObject();

                                int DeviceTypeID = response.body().getResponseObject().getDeviceTypeID();
                                sp.savePreferences(context, "DeviceTypeID", DeviceTypeID + "");
                                boolean IsUpdateAvailable = response.body().getResponseObject().isIsUpdateAvailable();
                                boolean Status = response.body().getResponseObject().isStatus();
                                boolean IsLogoutRequired = response.body().getResponseObject().isLogoutRequired();
                                String StatusDetails = response.body().getResponseObject().getStatusDetails();
                                String output = response.body().getOutput();
//                        boolean HasOfflineMode = response.body().getResponseObject().hasOfflineMode();
                                int getOfflineAmountLimit = response.body().getResponseObject().getOfflineAmountLimit();

                                sp.savePreferences(context, Constants.isLogoutRequired, IsLogoutRequired + "");
                                sp.savePreferences(context, Constants.getOfflineAmountLimit, getOfflineAmountLimit + "");
//                        sp.savePreferences(context, Constants.HasOfflineMode, HasOfflineMode + "");
                                if (Status) {
                                    isUpdateAvailable = true;
                                    JsonElement outputElement = null;
                                    JsonArray tableArray = null;
                                    if (output != null) {
                                        outputElement = new JsonParser().parse(output);
                                        JsonObject jsonObject = outputElement.getAsJsonObject();
                                        tableArray = jsonObject.getAsJsonArray("Table");
                                    }
                                    ListClass.printingList.clear();
                                    for (int i = 0; i < tableArray.size(); i++) {
                                        JsonObject tableObject = tableArray.getAsJsonArray().get(i).getAsJsonObject();
                                        int DeviceUpdateType_ID = tableObject.get("DeviceUpdateType_ID").getAsInt();
                                        String UpdateType = tableObject.get("UpdateType").getAsString();

                                        switch (DeviceUpdateType_ID) {
                                            case Constants.GetSoftwareUpdate:
                                                MyLogger.error("", "");

                                                downloadUpdate(context, Constants.GetSoftwareUpdate, true, 0);
//                                        acknowledgeUpdate(context, Constants.GetSoftwareUpdate, "0");
                                                break;
                                            case Constants.GetVehicleCategories:
//                                        new DBHelper(context).deleteTable(DBHelper.Table1);
                                                downloadUpdate(context, Constants.GetVehicleCategories, true, 0);
                                                break;
                                            case Constants.GetVehicles:
//                                        new DBHelper(context).deleteTable(DBHelper.Table2);
                                                downloadUpdate(context, Constants.GetVehicles, true, 0);
                                                break;
                                            case Constants.GetViolations:
//                                        new DBHelper(context).deleteTable(DBHelper.Table3);
                                                downloadUpdate(context, Constants.GetViolations, true, 0);
                                                break;
                                            case Constants.GetSubViolations:
//                                        new DBHelper(context).deleteTable(DBHelper.Table4);
                                                downloadUpdate(context, Constants.GetSubViolations, true, 0);
                                                break;
                                            case Constants.GetVehicleViolationsMapping:
//                                        new DBHelper(context).deleteTable(DBHelper.Table5);
                                                downloadUpdate(context, Constants.GetVehicleViolationsMapping, true, 0);
                                                break;

                                            case Constants.GetTicketTemplateForOfflineReceiptPrinting:
                                                downloadUpdate(context, Constants.GetTicketTemplateForOfflineReceiptPrinting, true, 0);
                                                break;
                                            case Constants.GetPaymentTicketTemplateForOfflineReceiptPrinting:
                                                downloadUpdate(context, Constants.GetPaymentTicketTemplateForOfflineReceiptPrinting, true, 0);
                                                break;
                                            case Constants.GetPaymentTicketTemplateForOfflineReceiptPrintingImpound:
                                                downloadUpdate(context, Constants.GetPaymentTicketTemplateForOfflineReceiptPrintingImpound, true, 0);
                                                break;
                                            case Constants.GetShowMessageToTrafficOfficer:
                                                downloadUpdate(context, Constants.GetShowMessageToTrafficOfficer, true, 0, getActivity);
                                                break;
                                            case Constants.GetOffenderType:
//                                        new DBHelper(context).deleteTable(DBHelper.Table7);

                                                downloadUpdate(context, Constants.GetOffenderType, true, 0);
                                                break;
                                            case Constants.GetDocumentType:
//                                        new DBHelper(context).deleteTable(DBHelper.Table8);

                                                downloadUpdate(context, Constants.GetDocumentType, true, 0);
                                                break;
                                            case Constants.GetTerminal:
//                                        new DBHelper(context).deleteTable(DBHelper.Table9);

                                                downloadUpdate(context, Constants.GetTerminal, true, 0);
                                                break;
                                            case Constants.GetVehicleDistrict:
//                                        new DBHelper(context).deleteTable(DBHelper.Table10);
                                                downloadUpdate(context, Constants.GetVehicleDistrict, true, 0);
                                                break;

                                            case Constants.GetOfflineMode:
                                                downloadUpdate(context, Constants.GetOfflineMode, true, 0);
                                                break;
                                            case Constants.GetExecuteBoolQuery:
                                                downloadUpdate(context, Constants.GetExecuteBoolQuery, true, 0);
                                                break;
                                            case Constants.GetExecuteDataTableQuery:
                                                downloadUpdate(context, Constants.GetExecuteDataTableQuery, true, 0);
                                                break;

                                            case Constants.GetSharedPreference:
                                                downloadUpdate(context, Constants.GetSharedPreference, true, 0);
                                                break;

                                            case Constants.SetSharedPreference:
                                                downloadUpdate(context, Constants.SetSharedPreference, true, 0);
                                                break;

                                            case Constants.GetInvalidViolations:
                                                downloadUpdate(context, Constants.GetInvalidViolations, true, 0);
                                                break;
                                        }
                                    }
//                            if (isMsgShow) {
//
//                                MainActivity.isDashboard = true;
////                                context.finish();
//                                Intent intent = new Intent(context, MainActivity.class);
//                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
////                                getActivity[0].unregisterReceiver(FragmentDashboard.connectivityReceiver);
//                                context.startActivity(intent); // Start the launcher activity to reopen the app
//                            }
                                } else {
                                    isUpdateAvailable = false;
                                    if (isMsgShow) {
                                        boolean isToast = response.body().getResponseObject().IsToast();
                                        if (isToast) {
                                            Toast.makeText(context, "Message : " + StatusDetails, Toast.LENGTH_LONG).show();
                                        } else {
                                            myDialogue.showCustomDialog(context, getActivity, StatusDetails, 0, true, IsShowFromLogin);
                                        }

                                    }
                                }

                            } catch (Exception e) {
                                Toast.makeText(context, "Exception checkUpdate : " + e.getMessage(), Toast.LENGTH_LONG).show();
                                System.out.println("Response Code: " + e.getMessage());
                            }
                        } else {
                            try {
                                AppLog.writeToLogException(getActivity, "Response : " + new Gson().toJson((response.errorBody().string())));
                                Toast.makeText(context, "Response Unsuccessful: " + response.errorBody().string(), Toast.LENGTH_LONG).show();
                                System.out.println("Response Unsuccessful: " + response.errorBody().string());
                            } catch (IOException e) {
                                MyLogger.error("Unsuccessful Exception", e.getMessage());
                                e.printStackTrace();
                            }
                            Toast.makeText(context, "checkUpdate response.code() : " + response.code(), Toast.LENGTH_LONG).show();
                            System.out.println("Response Code: " + response.code());
                        }
//                        if (!isBackground) {
////                            if (progressDialog.isShowing()) {
////                                progressDialog.dismiss();
////                            }
//                        }
                    }

                    @Override
                    public void onFailure(Call<Response3> call, Throwable t) {
//                        if (!isBackground) {
//                        }
                        if (t instanceof SocketTimeoutException) {
                            MyLogger.error("SocketTimeout001", t.getMessage());
//                            ((MainActivity) context).removeLastFragment();
                        }
//                        if (progressDialog.isShowing()) {
//                            progressDialog.dismiss();
//                        }

                        if (getActivity != null) {

                            new MyDialogue().showCustomDialog(context, getActivity, "Connection Timeout ", 0, true, IsShowFromLogin);

                        } else {
                            Toast.makeText(context, "Connection Timeout ", Toast.LENGTH_LONG).show();
                        }
                        AppLog.writeToLogException(getActivity, "onFailure : " + new Gson().toJson((t.getMessage())));

                        System.out.println("Request Failed: " + t.getMessage());
                    }
                });
            }
        }

        return isUpdateAvailable;
    }

    public void downloadUpdate(Context context, int inputValue, boolean isUpdate, int cc, FragmentActivity... getActivity) {
        AppController appController = new AppController();
        String ACTION_SET_OFFLINE = "ACTION_SET_OFFLINE";
        String ACTION_SET_ONLINE = "ACTION_SET_ONLINE";
        int REQUEST_CODE_OFFLINE = 100;
        int REQUEST_CODE_ONLINE = 101;


        int z = 100;
        SP sp = new SP();
        String jsonString = sp.loadPreferences(context, "AuthUserArray");
        String posUserId = "";
        String posPassword = "";

        JSONArray jsonArray = null;
        try {
            jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject tableObject = jsonArray.getJSONObject(i);
                posUserId = tableObject.getString("POSUserID");
                posPassword = tableObject.getString("POSPassword");
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        AuthenticationObject auth = new AuthenticationObject(
                Constants.USER_TYPE_ID,
                posUserId,
                posPassword,
                Constants.TOKEN_NUMBER,
                Constants.getDeviceId(context),
                Constants.APPLICATION_VERSION,
                context.getString(R.string.app_name),
                Constants.API_VERSION, MainActivity.fcmToken);
        ProductObject product = new ProductObject(Constants.PRODUCT_CODE_ONE, Constants.DownloadUpdates);
        String[] a = {String.valueOf(inputValue)};
        Req3 request = new Req3();
        request.setAuthenticationObject(auth);
        request.setProductObject(product);
        request.setInput1(a);
        boolean isPingSuccess = NetworkUtils.ping(context);
        if (isPingSuccess) {

            AppLog.writeToLog(context, "DownloadUpdates: " + Constants.DownloadUpdates);
            AppLog.writeToLog(context, "Request : " + new Gson().toJson(request));
            AppUtils.getAPIService(context).DownloadUpdates(request).enqueue(new Callback<Response3>() {

                @Override
                public void onResponse(Call<Response3> call, Response<Response3> response) {


                    if (response.isSuccessful()) {
                        AppLog.writeToLog(context, "Response : " + new Gson().toJson((response.body().getResponseObject())));
                        try {
                            boolean Status = response.body().getResponseObject().isStatus();
                            String StatusDetails = response.body().getResponseObject().getStatusDetails();
//                        boolean HasOfflineMode = response.body().getResponseObject().hasOfflineMode();
                            int getOfflineAmountLimit = response.body().getResponseObject().getOfflineAmountLimit();
                            boolean isUpdated = false;
                            DBHelper dbHelper = new DBHelper(context);
                            sp.savePreferences(context, Constants.getOfflineAmountLimit, getOfflineAmountLimit + "");
//                        sp.savePreferences(context, Constants.HasOfflineMode, HasOfflineMode + "");
//                        int c = cc;

                            if (Status) {
                                String output = response.body().getOutput();
                                JsonElement jsonElement = new JsonParser().parse(output);
                                JsonObject jsonObject = jsonElement.getAsJsonObject();
                                JsonArray tableArray = jsonObject.getAsJsonArray("Table");
                                Log.e("asd", tableArray.toString());
                                Log.e("asd", "" + inputValue);
                                switch (inputValue) {
                                    case Constants.GetSoftwareUpdate:
                                        if (isUpdate) {
                                            MyLogger.error("SoftwareUpdate", "isUpdated : Available ");
                                            // need to show dialogue here
                                            acknowledgeUpdate(context, inputValue, "0", "");
                                        }
                                        break;
                                    case Constants.GetVehicleCategories:
                                        ListClass.categoryList.clear();
                                        for (int i = 0; i < tableArray.size(); i++) {
                                            JsonObject tableObject = tableArray.get(i).getAsJsonObject();
                                            String VehicleCategory = tableObject.get("VehicleCategory").getAsString();
                                            String VehicleCategoryID = tableObject.get("VehicleCategoryID").getAsString();
//                                            String VehicleCategoryType_ID = tableObject.get("VehicleCategoryType_ID").getAsString();
                                            VehicleCategoryModal model = new VehicleCategoryModal();
                                            model.setVehicleCategoryID(VehicleCategoryID);
//                                            model.setVehicleCategoryType_ID(VehicleCategoryType_ID);
                                            model.setVehicleCategory(VehicleCategory);
                                            ListClass.categoryList.add(model);

                                        }
                                        isUpdated = dbHelper.insertTable1(context, ListClass.categoryList);
                                        MyLogger.error(DBHelper.Table1, "isUpdated : " + isUpdated + " Count : " + dbHelper.countVehicleCategories());

                                        if (isUpdated) {
                                            if (isUpdate) {
                                                if (dbHelper.countVehicleCategories() > 0) {
                                                    acknowledgeUpdate(context, inputValue, "0", "");
                                                }

                                            }
                                        }

                                        break;
                                    case Constants.GetVehicles:
                                        ListClass.vehicleList.clear();
                                        for (int i = 0; i < tableArray.size(); i++) {
                                            JsonObject tableObject = tableArray.get(i).getAsJsonObject();
                                            String VehicleTypeID = tableObject.get("VehicleTypeID").getAsString();
                                            String VehicleCategory_ID = tableObject.get("VehicleCategory_ID").getAsString();
                                            String VehicleType = tableObject.get("VehicleType").getAsString();
                                            String VehicleTypeUrdu = tableObject.get("VehicleTypeUrdu").getAsString();

                                            VehicleModel model = new VehicleModel();
                                            model.setVehicleTypeID(VehicleTypeID);
                                            model.setVehicleCategory_ID(VehicleCategory_ID);
                                            model.setVehicleType(VehicleType);
                                            model.setVehicleTypeUrdu(VehicleTypeUrdu);
                                            ListClass.vehicleList.add(model);
                                        }
                                        isUpdated = dbHelper.insertTable2(context, ListClass.vehicleList);
                                        MyLogger.error(DBHelper.Table2, "isUpdated : " + isUpdated + " Count : " + dbHelper.countVehicles());

                                        if (isUpdated) {
                                            if (isUpdate) {
                                                if (dbHelper.countVehicles() > 0) {
                                                    acknowledgeUpdate(context, inputValue, "0", "");
                                                }
                                            }
                                        }
                                        break;
                                    case Constants.GetViolations:
                                        ListClass.violationList.clear();
                                        for (int i = 0; i < tableArray.size(); i++) {
                                            JsonObject tableObject = tableArray.get(i).getAsJsonObject();
                                            String ViolationID = tableObject.get("ViolationID").getAsString();
                                            String ViolationDetails = tableObject.get("ViolationDetails").getAsString();
                                            String ViolationDetailsUrdu = tableObject.get("ViolationDetailsUrdu").getAsString();

                                            ViolationModel model = new ViolationModel();
                                            model.setViolationID(ViolationID);
                                            model.setViolationDetails(ViolationDetails);
                                            model.setViolationDetailsUrdu(ViolationDetailsUrdu);
                                            ListClass.violationList.add(model);
                                        }
                                        isUpdated = dbHelper.insertTable3(context, ListClass.violationList);
                                        MyLogger.error(DBHelper.Table3, "isUpdated : " + isUpdated + " Count : " + dbHelper.countViolations());
                                        if (isUpdated) {
                                            if (isUpdate) {
                                                if (dbHelper.countViolations() > 0) {
                                                    acknowledgeUpdate(context, inputValue, "0", "");
                                                }
                                            }
                                        }
                                        break;
                                    case Constants.GetSubViolations:
                                        ListClass.subViolationList.clear();
                                        for (int i = 0; i < tableArray.size(); i++) {
                                            JsonObject tableObject = tableArray.get(i).getAsJsonObject();
                                            String SubViolationID = tableObject.get("SubViolationID").getAsString();
                                            String Violation_ID = tableObject.get("Violation_ID").getAsString();
                                            String SubViolationCode = tableObject.get("SubViolationCode").getAsString();
                                            String SubViolation = tableObject.get("SubViolation").getAsString();
                                            String SubViolationUrdu = tableObject.get("SubViolationUrdu").getAsString();
                                            SubViolationModel model = new SubViolationModel();
                                            model.setViolation_ID(Violation_ID);
                                            model.setSubViolationID(SubViolationID);
                                            model.setSubViolationCode(SubViolationCode);
                                            model.setSubViolation(SubViolation);
                                            model.setSubViolationUrdu(SubViolationUrdu);
                                            ListClass.subViolationList.add(model);
                                        }

                                        isUpdated = dbHelper.insertTable4(context, ListClass.subViolationList);
                                        MyLogger.error(DBHelper.Table4, "isUpdated : " + isUpdated + " Count : " + dbHelper.countSubViolations());
                                        if (isUpdated) {
                                            if (isUpdate) {
                                                if (dbHelper.countSubViolations() > 0) {
                                                    acknowledgeUpdate(context, inputValue, "0", "");
                                                }
                                            }
                                        }


                                        break;
                                    case Constants.GetVehicleViolationsMapping:
                                        ListClass.mappingList.clear();
                                        for (int i = 0; i < tableArray.size(); i++) {
                                            JsonObject tableObject = tableArray.get(i).getAsJsonObject();
//
                                            int ViolationMappingID = tableObject.get("ViolationMappingID").getAsInt();
                                            String VehicleCategory_ID = tableObject.get("VehicleCategory_ID").getAsString();
                                            String Violation_ID = tableObject.get("Violation_ID").getAsString();
                                            String SubViolation_ID = tableObject.get("SubViolation_ID").getAsString();
                                            String Amount = tableObject.get("Amount").getAsString();
                                            String EffectedDatetime = tableObject.get("EffectedDatetime").getAsString();
                                            String IsActive = tableObject.get("IsActive").getAsString();
                                            VehicleViolationMappingModel model = new VehicleViolationMappingModel();

                                            model.setViolationMappingID(ViolationMappingID + "");

                                            model.setSubViolation_ID(SubViolation_ID);
                                            model.setViolation_ID_Table5(Violation_ID);
                                            model.setVehicleCategory_ID_Table5(VehicleCategory_ID);
                                            model.setAmount(Amount);
                                            model.setIsActive(IsActive);
                                            model.setEffectedDatetime(EffectedDatetime);
                                            ListClass.mappingList.add(model);
                                        }
                                        isUpdated = dbHelper.insertTable5(context, ListClass.mappingList);
                                        MyLogger.error(DBHelper.Table5, "isUpdated : " + isUpdated + " Count : " + dbHelper.countVehicleViolationsMapping());
                                        if (isUpdated) {
                                            if (isUpdate) {
                                                if (dbHelper.countVehicleViolationsMapping() > 0) {
                                                    acknowledgeUpdate(context, inputValue, "0", "");
                                                }
                                            }
                                        }
                                        break;


                                    case Constants.GetOffenderType:
                                        ListClass.offenderList.clear();
                                        for (int i = 0; i < tableArray.size(); i++) {
                                            JsonObject tableObject = tableArray.get(i).getAsJsonObject();
                                            String OffenderTypeId = tableObject.get("OffenderTypeID").getAsString();
                                            String OffenderType = tableObject.get("OffenderType").getAsString();
                                            OffenderTypeModel model = new OffenderTypeModel();
                                            model.setOffenderTypeId(OffenderTypeId);
                                            model.setOffenderType(OffenderType);
                                            ListClass.offenderList.add(model);
                                        }
                                        isUpdated = dbHelper.insertTable7(context, ListClass.offenderList);
                                        MyLogger.error(DBHelper.Table7, "isUpdated : " + isUpdated + " Count : " + dbHelper.countOffenderType());

                                        if (isUpdated) {
                                            if (isUpdate) {
                                                if (dbHelper.countOffenderType() > 0) {
                                                    acknowledgeUpdate(context, inputValue, "0", "");
                                                }
                                            }
                                        }


                                        break;
                                    case Constants.GetDocumentType:
                                        ListClass.documentList.clear();
                                        for (int i = 0; i < tableArray.size(); i++) {
                                            JsonObject tableObject = tableArray.get(i).getAsJsonObject();
                                            String DocumentTypeId = tableObject.get("DocumentTypeID").getAsString();
                                            String DocumentTypeName = tableObject.get("DocumentName").getAsString();


                                            DocumentTypeModel model = new DocumentTypeModel();
                                            model.setDocumentTypeId(DocumentTypeId);
                                            model.setDocumentTypeName(DocumentTypeName);
                                            ListClass.documentList.add(model);
                                        }
                                        isUpdated = dbHelper.insertTable8(context, ListClass.documentList);
                                        MyLogger.error(DBHelper.Table8, "isUpdated : " + isUpdated + " Count : " + dbHelper.countDocType());
                                        if (isUpdated) {
                                            if (isUpdate) {
                                                if (dbHelper.countDocType() > 0) {
                                                    acknowledgeUpdate(context, inputValue, "0", "");
                                                }
                                            }
                                        }


                                        break;
                                    case Constants.GetTerminal:
                                        ListClass.terminalList.clear();
                                        for (int i = 0; i < tableArray.size(); i++) {
                                            JsonObject tableObject = tableArray.get(i).getAsJsonObject();
                                            String DistrictTerminalID = tableObject.get("DistrictTerminalID").getAsString();
                                            String TerminalName = tableObject.get("TerminalName").getAsString();
                                            String District_ID = tableObject.get("District_ID").getAsString();


                                            TerminalModel model = new TerminalModel();
                                            model.setDistrictTerminalId(DistrictTerminalID);
                                            model.setDistrictId(District_ID);
                                            model.setTerminalName(TerminalName);
                                            ListClass.terminalList.add(model);
                                        }
                                        isUpdated = dbHelper.insertTable9(context, ListClass.terminalList);
                                        MyLogger.error(DBHelper.Table9, "isUpdated : " + isUpdated + " Count : " + dbHelper.countTerminals());

                                        if (isUpdated) {
                                            if (isUpdate) {
                                                if (dbHelper.countTerminals() > 0) {
                                                    acknowledgeUpdate(context, inputValue, "0", "");
                                                }
                                            }
                                        }
                                        break;

                                    case Constants.GetVehicleDistrict:
                                        ListClass.vehicleDistrictList.clear();
                                        for (int i = 0; i < tableArray.size(); i++) {
                                            JsonObject tableObject = tableArray.get(i).getAsJsonObject();
                                            String DistrictId = tableObject.get("VehicleDistrictID").getAsString();
                                            String TerminalName = tableObject.get("DistrictName").getAsString();

                                            VehicleDistrictModel model = new VehicleDistrictModel();
                                            model.setDistrictId(DistrictId);
                                            model.setTerminalName(TerminalName);
                                            ListClass.vehicleDistrictList.add(model);
                                        }
                                        isUpdated = dbHelper.insertTable10(context, ListClass.vehicleDistrictList);
                                        MyLogger.error(DBHelper.Table10, "isUpdated : " + isUpdated + " Count : " + dbHelper.countVehicleDistricts());

                                        if (isUpdated) {
                                            if (isUpdate) {
                                                if (dbHelper.countVehicleDistricts() > 0) {
                                                    acknowledgeUpdate(context, inputValue, "0", "");
                                                }
                                            }
                                        }
                                        break;


                                        case Constants.GetInvalidViolations:
                                        ListClass.InvalidViolationList.clear();
                                        for (int i = 0; i < tableArray.size(); i++) {
                                            JsonObject tableObject = tableArray.get(i).getAsJsonObject();


                                            String InvalidViolationID = tableObject.get("InvalidViolationID").getAsString();
                                            String VehicleType_ID = tableObject.get("VehicleType_ID").getAsString();
                                            String Violation_ID = tableObject.get("Violation_ID").getAsString();
                                            String SubViolation_ID = tableObject.get("SubViolation_ID").getAsString();

                                            InvalidViolationModel model = new InvalidViolationModel();
                                            model.setInvalidViolationID(InvalidViolationID);
                                            model.setSubViolation_ID(SubViolation_ID);
                                            model.setViolation_ID(Violation_ID);
                                            model.setVehicleType_ID(VehicleType_ID);

                                            ListClass.InvalidViolationList.add(model);



                                            //
                                        }
//                                        isUpdated = dbHelper.insertTable14(context, ListClass.vehicleDistrictList);
                                        isUpdated = dbHelper.insertTable14(context,ListClass.InvalidViolationList );
//                                        MyLogger.error(DBHelper.Table10, "isUpdated : " + isUpdated + " Count : " + dbHelper.countVehicleDistricts());

                                        if (isUpdated) {
                                            if (isUpdate) {
                                                if (dbHelper.countInvalidViolations() > 0) {
                                                    acknowledgeUpdate(context, inputValue, "0", "");
                                                }
                                            }
                                        }
                                        break;

                                    case Constants.GetTicketTemplateForOfflineReceiptPrinting:
                                        JsonElement jsonElement2 = new JsonParser().parse(tableArray.get(0).toString());
                                        JsonObject jsonObject2 = jsonElement2.getAsJsonObject();
                                        String receiptData = jsonObject2.get("ReceiptData").getAsString();
                                        receiptData = receiptData.replace("\\\"", "\"").replace("\\\\", "\\");
                                        String receiptData2 = receiptData.substring(1, receiptData.length() - 1);
                                        new SP().savePreferences(context, Constants.documentTaken, receiptData2);
                                        if (isUpdate) {
                                            acknowledgeUpdate(context, inputValue, "0", "");
                                        }

                                        break;
                                    case Constants.GetPaymentTicketTemplateForOfflineReceiptPrinting:
                                        //means paid

                                        JsonElement jsonElement3 = new JsonParser().parse(tableArray.get(0).toString());
                                        JsonObject jsonObject3 = jsonElement3.getAsJsonObject();
                                        String receiptData3 = jsonObject3.get("ReceiptData").getAsString();
                                        receiptData3 = receiptData3.replace("\\\"", "\"").replace("\\\\", "\\");
                                        String messageData = receiptData3.substring(1, receiptData3.length() - 1);
                                        new SP().savePreferences(context, Constants.cashPaid, messageData);
                                        if (isUpdate) {
                                            acknowledgeUpdate(context, inputValue, "0", "");
                                        }
                                        break;

                                    case Constants.GetPaymentTicketTemplateForOfflineReceiptPrintingImpound:
                                        //means impound

                                        JsonElement jsonElement9 = new JsonParser().parse(tableArray.get(0).toString());
                                        JsonObject jsonObject9 = jsonElement9.getAsJsonObject();
                                        String receiptData9 = jsonObject9.get("ReceiptData").getAsString();
                                        receiptData9 = receiptData9.replace("\\\"", "\"").replace("\\\\", "\\");
                                        String messageData9 = receiptData9.substring(1, receiptData9.length() - 1);
                                        new SP().savePreferences(context, Constants.impound, messageData9);
                                        if (isUpdate) {
                                            acknowledgeUpdate(context, inputValue, "0", "");
                                        }
                                        break;
                                    case Constants.GetShowMessageToTrafficOfficer:
                                        JsonElement jsonElement4 = new JsonParser().parse(tableArray.toString());
                                        JsonArray jsonElement42 = jsonElement4.getAsJsonArray();
                                        JSONArray jsonArray2 = new JSONArray(jsonElement42.toString());
//                                    for (int i = 0; i < jsonArray2.length(); i++) {
                                        JSONObject tableObject = jsonArray2.getJSONObject(0);
                                        String DeviceMessage = tableObject.getString("DeviceMessage");
                                        int DeviceMessageId = tableObject.getInt("DeviceMessageID");
                                        MyLogger.error("DeviceMessage002211", DeviceMessage);
//                                        String str= "Remember that ISBSG provides various datasets, including different versions and subsets,Remember that ISBSG provides various datasets, including different versions and subsets,Remember that ISBSG provides various datasets, including different versions and subsets,Remember that ISBSG provides various datasets, including different versions and subsets,Remember that ISBSG provides various datasets, including different versions and subsets,Remember that ISBSG provides various datasets, including different versions and subsets,Remember that ISBSG provides various datasets, including different versions and subsets,Remember that ISBSG provides various datasets, including different versions and subsets,Remember that ISBSG provides various datasets, including different versions and subsets,Remember that ISBSG provides various datasets, including different versions and subsets,Remember that ISBSG provides various datasets, including different versions and subsets, so you can choose the one that aligns best with your research objectives. Additionally, it's essential to thoroughly understand the structure and documentation of the ISBSG dataset to ensure its proper use in your researchRemember that ISBSG provides various datasets, including different versions and subsets, so you can choose the one that aligns best with your research objectives. Additionally, it's essential to thoroughly understand the structure and documentation of the ISBSG dataset to ensure its proper use in your researchRemember that ISBSG provides various datasets, including different versions and subsets, so you can choose the one that aligns best with your research objectives. Additionally, it's essential to thoroughly understand the structure and documentation of the ISBSG dataset to ensure its proper use in your research";
                                        if (FragmentDashboard.getActivity != null) {
                                            FragmentDashboard.getActivity.runOnUiThread(new Runnable() {
                                                @Override
                                                public void run() {
                                                    myDialogue.showCustomDialog(FragmentDashboard.getActivity, FragmentDashboard.getActivity, DeviceMessage, DeviceMessageId, false, false);

                                                    // Perform UI-related operations here
                                                }
                                            });

                                        }

//                                        myDialogue.showCustomDialog(context, getActivity[0], str, DeviceMessageId, false, false);

                                        break;
                                    case Constants.GetSharedPreference:

                                        JsonElement je1 = new JsonParser().parse(tableArray.get(0).toString());
                                        JsonObject jo1 = je1.getAsJsonObject();
                                        String Request1 = jo1.get("Request").getAsString();
                                        String POSScriptID1 = jo1.get("POSScriptID").getAsString();
                                        receiptData9 = Request1.replace("\\\"", "\"").replace("\\\\", "\\");

                                        String[] parts = receiptData9.split("\\|");
                                        JSONArray jsonArray1 = new JSONArray();
                                        for (String mKey : parts) {
                                            MyLogger.error("receiptData90012", mKey);
                                            SP sp = new SP();
                                            String mValue = sp.loadPreferences(context, mKey);
                                            MyLogger.error("GetSharedPs", mValue);

                                            JSONObject offlineStartDateTime = new JSONObject();
                                            try {
                                                offlineStartDateTime.put("Key", mKey);
                                                offlineStartDateTime.put("Value", mValue);
                                                jsonArray1.put(offlineStartDateTime);
                                            } catch (JSONException e) {
                                                e.printStackTrace();
                                            }
                                        }
                                        MyLogger.error("jsonArray1001", "" + jsonArray1);
                                        if (isUpdate) {
                                            acknowledgeUpdate(context, inputValue, POSScriptID1, jsonArray1.toString());
                                        }

//                                      MyLogger.error("receiptData90012", " executeQuery " + dbHelper.executeQuery(parts));

//                                    if (isUpdate) {
//                                        acknowledgeUpdate(context, inputValue, POSScriptID1);
//                                    }


//                                    String key = Constants.isOfflineMode;
//                                    String getSharedPreference = appController.getSharedPreference(context, key);
//                                    Toast.makeText(context, "Response from getSharedPreference: " + getSharedPreference, Toast.LENGTH_LONG).show();

//                                    if (isUpdate) {
//                                        acknowledgeUpdate(context, inputValue);
//                                    }
                                        break;
                                    case Constants.SetSharedPreference:
                                        ArrayList<Boolean> booleans = new ArrayList<Boolean>();
                                        String s = tableArray.get(0).toString();
//                                        Log.e("asdasdasdasdsad001",""+s);
                                        JsonElement je = new JsonParser().parse(tableArray.get(0).toString());
//                                        Log.e("asdasdasdasdsad001",""+je);
                                        JsonObject jo = je.getAsJsonObject();
//                                        Log.e("asdasdasdasdsad001",""+jo);
                                        String Request = jo.get("Request").getAsString();
//                                        Log.e("asdasdasdasdsad001",""+Request.toString());
                                        String POSScriptID = jo.get("POSScriptID").getAsString();
                                        receiptData9 = Request.replace("\\\"", "\"").replace("\\\\", "\\");
                                        Log.e("asdasdasdasdsad001", receiptData9);
                                        JsonElement jsonElement01 = new JsonParser().parse(receiptData9);

                                        Log.e("asdasdasdasdsad001", jsonElement01.toString());
                                        if (jsonElement01.isJsonArray()) {
                                            JsonArray jsonArray = jsonElement01.getAsJsonArray();
                                            Gson gson = new Gson();
                                            booleans.clear();
                                            for (JsonElement element : jsonArray) {
                                                KeyValuePair keyValuePair = gson.fromJson(element, KeyValuePair.class);
                                                String key1 = keyValuePair.getKey();
                                                String value1 = keyValuePair.getValue();
                                                boolean setSharedPreference = sp.savePreferences(context, key1, value1);
                                                booleans.add(setSharedPreference);
                                            }
                                        } else {
                                            Log.e("asdasdasdasdsad001", "Error here");
                                        }
                                        if (isUpdate) {
                                            acknowledgeUpdate(context, inputValue, POSScriptID, booleans.toString());
//                                            acknowledgeUpdate(context, inputValue, POSScriptID, booleans.toString(), getActivity[0]);
                                        }
                                        break;

                                    case Constants.GetExecuteBoolQuery:

                                        JsonElement je11 = new JsonParser().parse(tableArray.get(0).toString());
                                        JsonObject jo11 = je11.getAsJsonObject();
                                        String Request11 = jo11.get("Request").getAsString();
                                        String POSScriptID11 = jo11.get("POSScriptID").getAsString();
                                        receiptData9 = Request11.replace("\\\"", "\"").replace("\\\\", "\\");

                                        String[] parts11 = receiptData9.split("\\|");
                                        for (String part : parts11) {
                                            MyLogger.error("receiptData90012", part);
                                        }
                                        MyLogger.error("receiptData90012", " executeQuery " + dbHelper.executeQuery(parts11));

//                                    if (dbHelper.executeQuery(parts11)) {
                                        if (isUpdate) {
                                            acknowledgeUpdate(context, inputValue, POSScriptID11, dbHelper.executeQuery(parts11));
                                        }
//                                    }
                                        break;

                                    case Constants.GetExecuteDataTableQuery:
                                        String POSScriptID2 = "";
                                        JsonElement je2 = new JsonParser().parse(tableArray.get(0).toString());
                                        JsonObject jo2 = je2.getAsJsonObject();
                                        String Request2 = jo2.get("Request").getAsString();
                                        POSScriptID2 = jo2.get("POSScriptID").getAsString();
                                        receiptData9 = Request2.replace("\\\"", "\"").replace("\\\\", "\\");
                                        MyLogger.error("receiptData90012", POSScriptID2);

                                        String[] parts2 = receiptData9.split("\\|");
//                                          MyLogger.error("receiptData90012", "" + receiptData9);
                                        for (String part : parts2) {
                                            MyLogger.error("receiptData90012", part);
                                        }
//                                        String[] s = {"SELECT * FROM OfflineData", "select * from Offender", "select * from Vehicle"};
                                        String DbSelect = dbHelper.getJsonDataFromQueries(context, parts2);
                                        MyLogger.error("receiptData9001211 ", DbSelect);

                                        if (isUpdate) {
                                            if (!POSScriptID2.isEmpty()) {
                                                acknowledgeUpdate(context, inputValue, POSScriptID2, DbSelect);
                                            }
                                        }
                                        break;

//                                case Constants.GetOfflineMode:
//                                    String givenDateTimeStat = "2023-08-08 10:16:00";
//                                    String givenDateTimeEnd = "2023-08-08 10:17:00";
//                                    long startMillis = appController.convertDateStringToMillis(givenDateTimeStat);
//                                    long endMillis = appController.convertDateStringToMillis(givenDateTimeEnd);
//                                    if (startMillis != 0) {
//                                        appController.scheduleTask(context, startMillis, ACTION_SET_OFFLINE, REQUEST_CODE_OFFLINE);
//                                        appController.scheduleTask(context, endMillis, ACTION_SET_ONLINE, REQUEST_CODE_ONLINE);
//                                        break;
//
//                                    }
//                            progressListener.onProgressUpdate(c, z);
//                              MyLogger.error("percentWise", "" + c);
//                            Toast.makeText(context, "" + c, Toast.LENGTH_SHORT).show();
//                            if (progressDialog.isShowing()) {
//                                progressDialog.dismiss();
//                            }
                                }
                            } else {
                                boolean isToast = response.body().getResponseObject().IsToast();
                                if (isToast) {
                                    Toast.makeText(context, "Message : " + StatusDetails, Toast.LENGTH_LONG).show();
                                } else {
                                    myDialogue.showCustomDialog(context, getActivity[0], StatusDetails, 0, true, false);
                                }
//                            Toast.makeText(context, "asd: " + StatusDetails, Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            MyLogger.error("Exception", e.getMessage());
                            Log.e("error00022233", e.getMessage());
                            Toast.makeText(context, "Exception : DownloadUpdate " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }


                    } else {
                        try {
                            AppLog.writeToLogException(context, "Response : " + new Gson().toJson((response.errorBody().string())));
                        } catch (IOException e) {
                            MyLogger.error("Unsuccessful Exception", e.getMessage());
                            e.printStackTrace();
                        }
                        System.out.println("Response Code: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<Response3> call, Throwable t) {
                    System.out.println("Request Failed: " + t.getMessage());
                    if (t instanceof SocketTimeoutException) {
                        MyLogger.error("SocketTimeout001", t.getMessage());
//                        ((MainActivity) context).removeLastFragment();
                    }
                    AppLog.writeToLogException(context, "onFailure : " + new Gson().toJson((t.getMessage())));

                }

            });
        }

    }

    public boolean forgotPassword(Context context, String cnic, String mobileNo, FragmentActivity getActivity) {
        SP sp = new SP();
        String jsonString = sp.loadPreferences(context, "AuthUserArray");
        String posUserId = "";
        String posPassword = "";

        JSONArray jsonArray = null;
        try {
            jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject tableObject = jsonArray.getJSONObject(i);
                posUserId = tableObject.getString("POSUserID");
                posPassword = tableObject.getString("POSPassword");
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        AuthenticationObject auth = new AuthenticationObject(
                Constants.USER_TYPE_ID,
                posUserId,
                posPassword,
                Constants.TOKEN_NUMBER,
                Constants.getDeviceId(context),
                Constants.APPLICATION_VERSION,
                context.getString(R.string.app_name),
                Constants.API_VERSION, MainActivity.fcmToken);
        ProductObject product = new ProductObject(Constants.PRODUCT_CODE_ONE, Constants.forgotPass);
        String[] a = {String.valueOf(cnic), String.valueOf(mobileNo)};
//        String[] b = {String.valueOf(queryResponse)};
        Req3 request = new Req3();
        request.setAuthenticationObject(auth);
        request.setProductObject(product);
        request.setInput1(a);
//        request.setInput2(b);
        boolean isPingSuccess = NetworkUtils.ping(context);
        if (isPingSuccess) {

            AppLog.writeToLog(context, "forgot password: " + Constants.forgotPass);
            AppLog.writeToLog(context, "Request : " + new Gson().toJson(request));

            ProgressDialog progressDialog = new ProgressDialog(context);
            progressDialog.setMessage("Authenticate...");
            progressDialog.setCancelable(false);
            progressDialog.show();

            AppUtils.getAPIService(context).ForgotPassword(request).enqueue(new Callback<Response3>() {
                @Override
                public void onResponse(Call<Response3> call, Response<Response3> response) {
//                    AppLog.writeToLog(context, "Response : " + new Gson().toJson((response.body().getResponseObject())));
                    if (progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }
                    if (response.isSuccessful()) {

                        try {
                            AppLog.writeToLog(context, "Response : " + new Gson().toJson((response.body().getResponseObject())));
                            String jsonString = new Gson().toJson(response.body().getResponseObject());
                            Response3.ResponseObject responseObject = response.body().getResponseObject();

                            int DeviceTypeID = response.body().getResponseObject().getDeviceTypeID();
                            sp.savePreferences(context, "DeviceTypeID", DeviceTypeID + "");
                            boolean IsUpdateAvailable = response.body().getResponseObject().isIsUpdateAvailable();
                            boolean Status = response.body().getResponseObject().isStatus();
                            String StatusDetails = response.body().getResponseObject().getStatusDetails();

//                        boolean HasOfflineMode = response.body().getResponseObject().hasOfflineMode();
                            int getOfflineAmountLimit = response.body().getResponseObject().getOfflineAmountLimit();

                            boolean IsLogoutRequired = response.body().getResponseObject().isLogoutRequired();
                            sp.savePreferences(context, Constants.isLogoutRequired, IsLogoutRequired + "");
                            sp.savePreferences(context, Constants.getOfflineAmountLimit, getOfflineAmountLimit + "");

                            if (FragmentSignIn.getActivity != null) {
                                myDialogue.showCustomDialog(context, FragmentSignIn.getActivity, StatusDetails, 0, true, true);
                            } else {
                                Toast.makeText(context, StatusDetails, Toast.LENGTH_SHORT).show();
                            }
////                        sp.savePreferences(context, Constants.HasOfflineMode, HasOfflineMode + "");
//                            if (Status) {
//                                isStatusTrue = true;
////                            Toast.makeText(context, "Ack", Toast.LENGTH_LONG).show();
//                            } else {
//                                isStatusTrue = false;
//                                boolean isToast = response.body().getResponseObject().isToast();
//                                if (isToast) {
//                                    Toast.makeText(context, "Ack : " + StatusDetails, Toast.LENGTH_LONG).show();
//                                } else {
//                                    if (FragmentDashboard.getActivity != null) {
//                                        myDialogue.showCustomDialog(context, FragmentDashboard.getActivity, StatusDetails, 0, true, false);
//                                    }
//                                }
//
//
//                            }

//                        System.out.println("jsonObjectACk: inputValue " + inputValue);
//                        System.out.println("jsonObjectACk: Status " + Status);
                        } catch (Exception e) {
                            Toast.makeText(context, "Exception : Forgot Password: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    } else {
                        try {
                            AppLog.writeToLogException(context, "Response : " + new Gson().toJson((response.errorBody().string())));
                        } catch (IOException e) {
                            MyLogger.error("Unsuccessful Exception", e.getMessage());
                            e.printStackTrace();
                        }
//                        try {
//                            Toast.makeText(context, "Response Code : " + response.errorBody().string(), Toast.LENGTH_LONG).show();
////                            System.out.println("Response Code: " + response.errorBody().string());
//                        } catch (IOException e) {
//                              MyLogger.error("error2", "" + e.getMessage());
//                            e.printStackTrace();
//                        }
                        Toast.makeText(context, "Forgot Password Response Code : " + response.code(), Toast.LENGTH_LONG).show();
                        System.out.println("Response Code: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<Response3> call, Throwable t) {
                    System.out.println("Request Failed: " + t.getMessage());
                    if (t instanceof SocketTimeoutException) {
                        MyLogger.error("SocketTimeout001", t.getMessage());
//                        ((MainActivity) context).removeLastFragment();
                    }
                    if (progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }
                    AppLog.writeToLogException(context, "onFailure : " + new Gson().toJson((t.getMessage())));

                }
            });
        }

        return isStatusTrue;
    }

    public boolean acknowledgeUpdate(Context context, int inputValue, String POSScriptID, String queryResponse) {
        SP sp = new SP();
        String jsonString = sp.loadPreferences(context, "AuthUserArray");
        String posUserId = "";
        String posPassword = "";

        JSONArray jsonArray = null;
        try {
            jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject tableObject = jsonArray.getJSONObject(i);
                posUserId = tableObject.getString("POSUserID");
                posPassword = tableObject.getString("POSPassword");
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        AuthenticationObject auth = new AuthenticationObject(
                Constants.USER_TYPE_ID,
                posUserId,
                posPassword,
                Constants.TOKEN_NUMBER,
                Constants.getDeviceId(context),
                Constants.APPLICATION_VERSION,
                context.getString(R.string.app_name),
                Constants.API_VERSION, MainActivity.fcmToken);
        ProductObject product = new ProductObject(Constants.PRODUCT_CODE_ONE, Constants.AckUpdate);
        String[] a = {String.valueOf(inputValue), POSScriptID};
        String[] b = {String.valueOf(queryResponse)};
        Req3 request = new Req3();
        request.setAuthenticationObject(auth);
        request.setProductObject(product);
        request.setInput1(a);
        request.setInput2(b);
        boolean isPingSuccess = NetworkUtils.ping(context);
        if (isPingSuccess) {

            AppLog.writeToLog(context, "acknowledgeUpdate: " + Constants.AckUpdate);
            AppLog.writeToLog(context, "Request : " + new Gson().toJson(request));
            AppUtils.getAPIService(context).AckUpdate(request).enqueue(new Callback<Response3>() {
                @Override
                public void onResponse(Call<Response3> call, Response<Response3> response) {


                    if (response.isSuccessful()) {
                        try {
                            AppLog.writeToLog(context, "Response : " + new Gson().toJson((response.body().getResponseObject())));
                            String jsonString = new Gson().toJson(response.body().getResponseObject());
                            Response3.ResponseObject responseObject = response.body().getResponseObject();

                            int DeviceTypeID = response.body().getResponseObject().getDeviceTypeID();
                            sp.savePreferences(context, "DeviceTypeID", DeviceTypeID + "");
                            boolean IsUpdateAvailable = response.body().getResponseObject().isIsUpdateAvailable();
                            boolean Status = response.body().getResponseObject().isStatus();
                            String StatusDetails = response.body().getResponseObject().getStatusDetails();

//                        boolean HasOfflineMode = response.body().getResponseObject().hasOfflineMode();
                            int getOfflineAmountLimit = response.body().getResponseObject().getOfflineAmountLimit();

                            boolean IsLogoutRequired = response.body().getResponseObject().isLogoutRequired();
                            sp.savePreferences(context, Constants.isLogoutRequired, IsLogoutRequired + "");
//                            if (IsUpdateAvailable) {
//                                checkUpdate(context, false, false, getActivity, false);
//                            }

                            sp.savePreferences(context, Constants.getOfflineAmountLimit, getOfflineAmountLimit + "");
//                        sp.savePreferences(context, Constants.HasOfflineMode, HasOfflineMode + "");
                            if (Status) {
                                isStatusTrue = true;
//                            Toast.makeText(context, "Ack", Toast.LENGTH_LONG).show();
                            } else {
                                isStatusTrue = false;
                                boolean isToast = response.body().getResponseObject().IsToast();
                                if (isToast) {
                                    Toast.makeText(context, "Ack : " + StatusDetails, Toast.LENGTH_LONG).show();
                                } else {
                                    if (getActivity != null) {
                                        myDialogue.showCustomDialog(context, getActivity, StatusDetails, 0, true, false);
                                    }
                                }


                            }

//                        System.out.println("jsonObjectACk: inputValue " + inputValue);
//                        System.out.println("jsonObjectACk: Status " + Status);
                        } catch (Exception e) {
                            Toast.makeText(context, "ACK1: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    } else {
                        try {
                            Toast.makeText(context, "ACK2: " + response.errorBody().string(), Toast.LENGTH_LONG).show();
                            System.out.println("Response Code: " + response.errorBody().string());
                            AppLog.writeToLogException(context, "Response : " + new Gson().toJson((response.errorBody().string())));
                        } catch (IOException e) {
                            MyLogger.error("error2", e.getMessage());
                            e.printStackTrace();
                        }
                        Toast.makeText(context, "ACK3: " + response.code(), Toast.LENGTH_LONG).show();
                        System.out.println("Response Code: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<Response3> call, Throwable t) {
                    System.out.println("Request Failed: " + t.getMessage());
                    if (t instanceof SocketTimeoutException) {
                        MyLogger.error("SocketTimeout001", t.getMessage());
//                        ((MainActivity) context).removeLastFragment();
                    }
                    AppLog.writeToLogException(context, "onFailure : " + new Gson().toJson((t.getMessage())));

                }
            });
        }

        return isStatusTrue;
    }

    public ArrayList<PrintingObject> ticketPaymentAsync(Context context, String
            ticketNo, FragmentActivity getActivity) {
        SP sp = new SP();
        String jsonString = sp.loadPreferences(context, "AuthUserArray");
        String posUserId = "";
        String posPassword = "";

        JSONArray jsonArray = null;
        try {
            jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject tableObject = jsonArray.getJSONObject(i);
                posUserId = tableObject.getString("POSUserID");
                posPassword = tableObject.getString("POSPassword");
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        AuthenticationObject auth = new AuthenticationObject(
                Constants.USER_TYPE_ID,
                posUserId,
                posPassword,
                Constants.TOKEN_NUMBER,
                Constants.getDeviceId(context),
                Constants.APPLICATION_VERSION,
                context.getString(R.string.app_name),
                Constants.API_VERSION, MainActivity.fcmToken);
        ProductObject product = new ProductObject(Constants.PRODUCT_CODE_ONE, Constants.TOTicketPayment);
        String[] a = {ticketNo, "0"};

        Req5 request = new Req5();
        request.setAuthenticationObject(auth);
        request.setProductObject(product);

        request.setInput1(a);
//        ProgressDialog progressDialog = new ProgressDialog(context);
//        progressDialog.setMessage("Loading...");
//        progressDialog.setCancelable(false);
//        progressDialog.show();

        AppLog.writeToLog(context, "ticketPayment: " + Constants.TOTicketPayment);
        AppLog.writeToLog(context, "Request : " + new Gson().toJson(request));

        Call<Response3> call = AppUtils.getAPIService(context).TOTicketPayment(request);
        try {
            Response<Response3> response = call.execute();
            if (response.isSuccessful()) {
                try {
                    AppLog.writeToLog(getActivity, "Response : " + new Gson().toJson((response.body().getResponseObject())));

                    int DeviceTypeID = response.body().getResponseObject().getDeviceTypeID();
                    sp.savePreferences(context, "DeviceTypeID", DeviceTypeID + "");

                    boolean IsUpdateAvailable = response.body().getResponseObject().isIsUpdateAvailable();

                    ticketPaymentStatus = response.body().getResponseObject().isStatus();
                    String StatusDetails = response.body().getResponseObject().getStatusDetails();
                    int getOfflineAmountLimit = response.body().getResponseObject().getOfflineAmountLimit();
                    boolean IsLogoutRequired = response.body().getResponseObject().isLogoutRequired();
                    sp.savePreferences(context, Constants.isLogoutRequired, IsLogoutRequired + "");
                    sp.savePreferences(context, Constants.getOfflineAmountLimit, getOfflineAmountLimit + "");
//                    if (IsUpdateAvailable) {
//                        checkUpdate(context, false, false, getActivity, false);
//                    }
                    String output = "";
                    ListClass.printingList0.clear();
                    if (ticketPaymentStatus) {

                        JsonArray tableArray = null;
                        output = response.body().getOutput();
                        JsonElement outputElement = null;

                        if (output != null) {
                            outputElement = new JsonParser().parse(output);
                            tableArray = outputElement.getAsJsonArray();
                        } else {
                            MyLogger.error("", "Output is null ");
                        }
                        ListClass.printingList0.clear();
                        Log.e("ListCleared", "List after clear: " + ListClass.printingList0.size());
                        try {
                            for (int i = 0; i < tableArray.size(); i++) {
                                JsonObject tableObject = tableArray.get(i).getAsJsonObject();
                                int FontSize = tableObject.get("FontSize").getAsInt();
                                int DeviceType = tableObject.get("DeviceType").getAsInt();
                                int DataType = tableObject.get("DataType").getAsInt();
                                boolean IsBold = tableObject.get("IsBold").getAsBoolean();
                                boolean Beep = tableObject.get("Beep").getAsBoolean();
                                String Data = tableObject.get("Data").getAsString();
                                int DelayInMilli = tableObject.get("DelayInMilli").getAsInt();
                                int TextAlignment = tableObject.get("TextAlignment").getAsInt();

                                PrintingObject printingObject = new PrintingObject();
                                printingObject.setDeviceType(DeviceType);
                                printingObject.setDataType(DataType);
                                printingObject.setData(Data);
                                printingObject.setBold(IsBold);
                                printingObject.setBeep(Beep);
                                printingObject.setFontSize(FontSize);
                                printingObject.setDelayInMilli(DelayInMilli);
                                printingObject.setTextAlignment(TextAlignment);

                                MyLogger.error("", Data);
                                MyLogger.error("", FontSize + "");
                                ListClass.printingList0.add(printingObject);
                            }
//                            if (InternetCheck.isInternetAvailable(context)) {
//                                ticketDetails(context, ticketNo, getActivity, appController);
//                            } else {
//                                getActivity.runOnUiThread(() -> Toast.makeText(context, "No Internet", Toast.LENGTH_LONG).show());
//                            }
                        } catch (UnsupportedOperationException e) {
                            MyLogger.error("Exception Unsupported", e.getMessage());
                        }
                    } else {
                        boolean isToast = response.body().getResponseObject().IsToast();
                        if (isToast) {
                            getActivity.runOnUiThread(() -> Toast.makeText(context, StatusDetails, Toast.LENGTH_LONG).show());
                        } else {
                            myDialogue.showCustomDialog(context, getActivity, StatusDetails, 0, true, false);
                        }
                    }
                } catch (Exception e) {
                    Log.e("Exception001 ", e.getMessage());
                    getActivity.runOnUiThread(() -> Toast.makeText(context, "Exception : " + e.getMessage(), Toast.LENGTH_LONG).show());

                }
            } else {
                try {
                    getActivity.runOnUiThread(() -> Toast.makeText(context, "response Fail :error : " + response.errorBody(), Toast.LENGTH_LONG).show());
                    System.out.println("Response Code: " + response.errorBody().string());
                    AppLog.writeToLogException(context, "Response : " + new Gson().toJson((response.errorBody().string())));

                } catch (IOException e) {
                    getActivity.runOnUiThread(() -> Toast.makeText(context, "Exception: " + e.getMessage(), Toast.LENGTH_LONG).show());

                    e.printStackTrace();
                }
                getActivity.runOnUiThread(() -> Toast.makeText(context, "Error Status Code: " + response.code(), Toast.LENGTH_LONG).show());
                System.out.println("Response Code: " + response.code());
            }
        } catch (IOException e) {
            e.printStackTrace();
            // Handle IOException
        }

//        AppUtils.getAPIService(context).TOTicketPayment(request).enqueue(new Callback<Response3>() {
//            @Override
//            public void onResponse(Call<Response3> call, Response<Response3> response) {
//                if (response.isSuccessful()) {
//                    try {
//                        AppLog.writeToLog(getActivity, "Response : " + new Gson().toJson((response.body().getResponseObject())));
//                        int DeviceTypeID = response.body().getResponseObject().getDeviceTypeID();
//                        sp.savePreferences(context, "DeviceTypeID", DeviceTypeID + "");
//                        boolean IsUpdateAvailable = response.body().getResponseObject().isIsUpdateAvailable();
//                        ticketPaymentStatus = response.body().getResponseObject().isStatus();
//                        String StatusDetails = response.body().getResponseObject().getStatusDetails();
//                        int getOfflineAmountLimit = response.body().getResponseObject().getOfflineAmountLimit();
//                        boolean IsLogoutRequired = response.body().getResponseObject().isLogoutRequired();
//                        sp.savePreferences(context, Constants.isLogoutRequired, IsLogoutRequired + "");
//                        sp.savePreferences(context, Constants.getOfflineAmountLimit, getOfflineAmountLimit + "");
//                        if (IsUpdateAvailable) {
//                            checkUpdate(context, false, false, getActivity, false);
//                        }
//                        String output = "";
//                        if (ticketPaymentStatus) {
//
//                            JsonArray tableArray = null;
//                            output = response.body().getOutput();
//                            JsonElement outputElement = null;
//
//                            if (output != null) {
//                                outputElement = new JsonParser().parse(output);
//                                tableArray = outputElement.getAsJsonArray();
//                            } else {
//                                MyLogger.error("", "Output is null ");
//                            }
//                            ListClass.printingList0.clear();
//                            try {
//                                for (int i = 0; i < tableArray.size(); i++) {
//                                    JsonObject tableObject = tableArray.get(i).getAsJsonObject();
//                                    int FontSize = tableObject.get("FontSize").getAsInt();
//                                    int DeviceType = tableObject.get("DeviceType").getAsInt();
//                                    int DataType = tableObject.get("DataType").getAsInt();
//                                    boolean IsBold = tableObject.get("IsBold").getAsBoolean();
//                                    boolean Beep = tableObject.get("Beep").getAsBoolean();
//                                    String Data = tableObject.get("Data").getAsString();
//                                    int DelayInMilli = tableObject.get("DelayInMilli").getAsInt();
//                                    int TextAlignment = tableObject.get("TextAlignment").getAsInt();
//
//                                    PrintingObject printingObject = new PrintingObject();
//                                    printingObject.setDeviceType(DeviceType);
//                                    printingObject.setDataType(DataType);
//                                    printingObject.setData(Data);
//                                    printingObject.setBold(IsBold);
//                                    printingObject.setBeep(Beep);
//                                    printingObject.setFontSize(FontSize);
//                                    printingObject.setDelayInMilli(DelayInMilli);
//                                    printingObject.setTextAlignment(TextAlignment);
//
//                                    MyLogger.error("", Data);
//                                    MyLogger.error("", FontSize + "");
//                                    ListClass.printingList0.add(printingObject);
//                                }
//                                if (InternetCheck.isInternetAvailable(context)) {
//                                    ticketDetails(context, ticketNo, getActivity, appController);
//                                } else {
//                                    Toast.makeText(context, "No Internet", Toast.LENGTH_LONG).show();
//                                }
//                            } catch (UnsupportedOperationException e) {
//                                MyLogger.error("Exception Unsupported", "" + e.getMessage());
//                            }
//                        } else {
//                            boolean isToast = response.body().getResponseObject().isToast();
//                            if (isToast) {
//                                Toast.makeText(context, StatusDetails, Toast.LENGTH_LONG).show();
//                            } else {
//                                myDialogue.showCustomDialog(context, getActivity, StatusDetails, 0, true, false);
//                            }
//                        }
//                    } catch (Exception e) {
//                        Toast.makeText(context, "Exception : " + e.getMessage(), Toast.LENGTH_LONG).show();
//                    }
//                } else {
//                    try {
//                        Toast.makeText(context, "response Fail :error : " + response.errorBody().string(), Toast.LENGTH_LONG).show();
//                        System.out.println("Response Code: " + response.errorBody().string());
//                        AppLog.writeToLogException(context, "Response : " + new Gson().toJson((response.errorBody().string())));
//
//                    } catch (IOException e) {
//                        Toast.makeText(context, "Exception: " + e.getMessage(), Toast.LENGTH_LONG).show();
//                        e.printStackTrace();
//                    }
//                    Toast.makeText(context, "Error Status Code: " + response.code(), Toast.LENGTH_LONG).show();
//                    System.out.println("Response Code: " + response.code());
//                }
////                if (progressDialog.isShowing()) {
////                    progressDialog.dismiss();
////                }
//            }
//
//            @Override
//            public void onFailure(Call<Response3> call, Throwable t) {
//                if (t instanceof SocketTimeoutException) {
//                    MyLogger.error("SocketTimeout001", "" + t.getMessage());
//                }
////                if (progressDialog.isShowing()) {
////                    progressDialog.dismiss();
////                }
//                AppLog.writeToLogException(getActivity, "onFailure : " + new Gson().toJson((t.getMessage())));
//                new MyDialogue().showCustomDialog(getActivity, getActivity, "Connection Timeout ", 0, true, false);
//                System.out.println("Request Failed: " + t.getMessage());
//            }
//        });

        Log.e("ReturningList", "List contents: " + new Gson().toJson(ListClass.printingList0));

        return ListClass.printingList0;
    }


//    public ArrayList<PrintingObject> ticketPayment(Context context, String
//            ticketNo, FragmentActivity getActivity, AppController appController, String from) {
//        SP sp = new SP();
//        String jsonString = sp.loadPreferences(context, "AuthUserArray");
//        String posUserId = "";
//        String posPassword = "";
//
//        JSONArray jsonArray = null;
//        try {
//            jsonArray = new JSONArray(jsonString);
//            for (int i = 0; i < jsonArray.length(); i++) {
//                JSONObject tableObject = jsonArray.getJSONObject(i);
//                posUserId = tableObject.getString("POSUserID");
//                posPassword = tableObject.getString("POSPassword");
//            }
//        } catch (JSONException e) {
//            e.printStackTrace();
//        }
//
//        AuthenticationObject auth = new AuthenticationObject(
//                Constants.USER_TYPE_ID,
//                posUserId,
//                posPassword,
//                Constants.TOKEN_NUMBER,
//                Constants.getDeviceId(context),
//                Constants.APPLICATION_VERSION,
//                context.getString(R.string.app_name),
//                Constants.API_VERSION, MainActivity.fcmToken);
//        ProductObject product = new ProductObject(Constants.PRODUCT_CODE_ONE, Constants.TOTicketPayment);
//        String[] a = {ticketNo, "0"};
//
//        Req5 request = new Req5();
//        request.setAuthenticationObject(auth);
//        request.setProductObject(product);
//
//        request.setInput1(a);
//        ProgressDialog progressDialog = new ProgressDialog(context);
//        progressDialog.setMessage("Loading...");
//        progressDialog.setCancelable(false);
//        progressDialog.show();
//
//        AppLog.writeToLog(context, "ticketPayment: " + Constants.TOTicketPayment);
//        AppLog.writeToLog(context, "Request : " + new Gson().toJson(request));
//        AppUtils.getAPIService(context).TOTicketPayment(request).enqueue(new Callback<Response3>() {
//            @Override
//            public void onResponse(Call<Response3> call, Response<Response3> response) {
//                if (response.isSuccessful()) {
//                    try {
//                        AppLog.writeToLog(getActivity, "Response : " + new Gson().toJson((response.body().getResponseObject())));
//                        int DeviceTypeID = response.body().getResponseObject().getDeviceTypeID();
//                        sp.savePreferences(context, "DeviceTypeID", DeviceTypeID + "");
//                        boolean IsUpdateAvailable = response.body().getResponseObject().isIsUpdateAvailable();
//                        ticketPaymentStatus = response.body().getResponseObject().isStatus();
//                        String StatusDetails = response.body().getResponseObject().getStatusDetails();
//                        int getOfflineAmountLimit = response.body().getResponseObject().getOfflineAmountLimit();
//                        boolean IsLogoutRequired = response.body().getResponseObject().isLogoutRequired();
//                        sp.savePreferences(context, Constants.isLogoutRequired, IsLogoutRequired + "");
//                        sp.savePreferences(context, Constants.getOfflineAmountLimit, getOfflineAmountLimit + "");
//                        if (IsUpdateAvailable) {
//                            checkUpdate(context, false, false, getActivity, false);
//                        }
//                        String output = "";
//                        if (ticketPaymentStatus) {
//
//                            JsonArray tableArray = null;
//                            output = response.body().getOutput();
//                            JsonElement outputElement = null;
//
//                            if (output != null) {
//                                outputElement = new JsonParser().parse(output);
//                                tableArray = outputElement.getAsJsonArray();
//                            } else {
//                                MyLogger.error("", "Output is null ");
//                            }
//                            ListClass.printingList0.clear();
//                            try {
//                                for (int i = 0; i < tableArray.size(); i++) {
//                                    JsonObject tableObject = tableArray.get(i).getAsJsonObject();
//                                    int FontSize = tableObject.get("FontSize").getAsInt();
//                                    int DeviceType = tableObject.get("DeviceType").getAsInt();
//                                    int DataType = tableObject.get("DataType").getAsInt();
//                                    boolean IsBold = tableObject.get("IsBold").getAsBoolean();
//                                    boolean Beep = tableObject.get("Beep").getAsBoolean();
//                                    String Data = tableObject.get("Data").getAsString();
//                                    int DelayInMilli = tableObject.get("DelayInMilli").getAsInt();
//                                    int TextAlignment = tableObject.get("TextAlignment").getAsInt();
//
//                                    PrintingObject printingObject = new PrintingObject();
//                                    printingObject.setDeviceType(DeviceType);
//                                    printingObject.setDataType(DataType);
//                                    printingObject.setData(Data);
//                                    printingObject.setBold(IsBold);
//                                    printingObject.setBeep(Beep);
//                                    printingObject.setFontSize(FontSize);
//                                    printingObject.setDelayInMilli(DelayInMilli);
//                                    printingObject.setTextAlignment(TextAlignment);
//
//                                    MyLogger.error("", Data);
//                                    MyLogger.error("", FontSize + "");
//                                    ListClass.printingList0.add(printingObject);
//                                }
//                                if (InternetCheck.isInternetAvailable(context)) {
//                                    ticketDetails(context, ticketNo, getActivity, appController);
//                                } else {
//                                    Toast.makeText(context, "No Internet", Toast.LENGTH_LONG).show();
//                                }
//                            } catch (UnsupportedOperationException e) {
//                                MyLogger.error("Exception Unsupported", e.getMessage());
//                            }
//                        } else {
//                            boolean isToast = response.body().getResponseObject().isToast();
//                            if (isToast) {
//                                Toast.makeText(context, StatusDetails, Toast.LENGTH_LONG).show();
//                            } else {
//                                myDialogue.showCustomDialog(context, getActivity, StatusDetails, 0, true, false);
//                            }
//                        }
//                    } catch (Exception e) {
//                        Toast.makeText(context, "Exception : " + e.getMessage(), Toast.LENGTH_LONG).show();
//                    }
//                } else {
//                    try {
//                        Toast.makeText(context, "response Fail :error : " + response.errorBody().string(), Toast.LENGTH_LONG).show();
//                        System.out.println("Response Code: " + response.errorBody().string());
//                        AppLog.writeToLogException(context, "Response : " + new Gson().toJson((response.errorBody().string())));
//
//                    } catch (IOException e) {
//                        Toast.makeText(context, "Exception: " + e.getMessage(), Toast.LENGTH_LONG).show();
//                        e.printStackTrace();
//                    }
//                    Toast.makeText(context, "Error Status Code: " + response.code(), Toast.LENGTH_LONG).show();
//                    System.out.println("Response Code: " + response.code());
//                }
//                if (progressDialog.isShowing()) {
//                    progressDialog.dismiss();
//                }
//            }
//
//            @Override
//            public void onFailure(Call<Response3> call, Throwable t) {
//                if (t instanceof SocketTimeoutException) {
//                    MyLogger.error("SocketTimeout001", t.getMessage());
//                }
//                if (progressDialog.isShowing()) {
//                    progressDialog.dismiss();
//                }
//                AppLog.writeToLogException(getActivity, "onFailure : " + new Gson().toJson((t.getMessage())));
//                new MyDialogue().showCustomDialog(getActivity, getActivity, "Connection Timeout ", 0, true, false);
//                System.out.println("Request Failed: " + t.getMessage());
//            }
//        });
//        return ListClass.printingList0;
//    }

    public ArrayList<PrintingObject> rePrint(Context context, FragmentActivity
            getActivity, String ticketNo) {
        SP sp = new SP();
        String jsonString = sp.loadPreferences(context, "AuthUserArray");
        String posUserId = "";
        String posPassword = "";


        JSONArray jsonArray = null;
        try {
            jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject tableObject = jsonArray.getJSONObject(i);
                posUserId = tableObject.getString("POSUserID");
                posPassword = tableObject.getString("POSPassword");
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        AuthenticationObject auth = new AuthenticationObject(
                Constants.USER_TYPE_ID,
                posUserId,
                posPassword,
                Constants.TOKEN_NUMBER,
                Constants.getDeviceId(context),
                Constants.APPLICATION_VERSION,
                context.getString(R.string.app_name),
                Constants.API_VERSION, MainActivity.fcmToken);
        ProductObject product = new ProductObject(Constants.PRODUCT_CODE_ONE, Constants.RePrint);
        String[] a = {ticketNo, "0"};


        Req5 request = new Req5();
        request.setAuthenticationObject(auth);
        request.setProductObject(product);
        request.setInput1(a);

        ProgressDialog progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        AppLog.writeToLog(context, "RePrint: " + Constants.RePrint);
        AppLog.writeToLog(context, "Request : " + new Gson().toJson(request));
        AppUtils.getAPIService(context).TOTicketPayment(request).enqueue(new Callback<Response3>() {
            @Override
            public void onResponse(Call<Response3> call, Response<Response3> response) {


                if (response.isSuccessful()) {
                    try {
                        AppLog.writeToLog(getActivity, "Response : " + new Gson().toJson((response.body().getResponseObject())));
                        String jsonString = new Gson().toJson(response.body().getResponseObject());
                        Response3.ResponseObject responseObject = response.body().getResponseObject();

                        int DeviceTypeID = response.body().getResponseObject().getDeviceTypeID();
                        sp.savePreferences(context, "DeviceTypeID", DeviceTypeID + "");
                        boolean IsUpdateAvailable = response.body().getResponseObject().isIsUpdateAvailable();
                        boolean Status = response.body().getResponseObject().isStatus();
                        String StatusDetails = response.body().getResponseObject().getStatusDetails();
//                        boolean HasOfflineMode = response.body().getResponseObject().hasOfflineMode();
                        int getOfflineAmountLimit = response.body().getResponseObject().getOfflineAmountLimit();
                        boolean IsLogoutRequired = response.body().getResponseObject().isLogoutRequired();
                        sp.savePreferences(context, Constants.isLogoutRequired, IsLogoutRequired + "");
                        sp.savePreferences(context, Constants.getOfflineAmountLimit, getOfflineAmountLimit + "");
//                        sp.savePreferences(context, Constants.HasOfflineMode, HasOfflineMode + "");
//                        if (IsLogoutRequired) {
//                            signOut(getActivity);
//                        }
                        if (IsUpdateAvailable) {
                            checkUpdate(context, false, false, getActivity, false);
                        }
                        String output = "";
                        if (Status) {

                            JsonArray tableArray = null;
                            output = response.body().getOutput();
                            JsonElement outputElement = null;
                            if (output != null) {
                                outputElement = new JsonParser().parse(output);
                                tableArray = outputElement.getAsJsonArray();
                            } else {
                                MyLogger.error("", "Output is null ");
                            }
                            ListClass.printingListRePrint.clear();
//                            ListClass.printingList2.clear();
                            try {
                                for (int i = 0; i < tableArray.size(); i++) {
                                    JsonObject tableObject = tableArray.get(i).getAsJsonObject();
                                    int FontSize = tableObject.get("FontSize").getAsInt();
                                    int DeviceType = tableObject.get("DeviceType").getAsInt();
                                    int DataType = tableObject.get("DataType").getAsInt();
                                    boolean IsBold = tableObject.get("IsBold").getAsBoolean();
                                    boolean Beep = tableObject.get("Beep").getAsBoolean();
                                    String Data = tableObject.get("Data").getAsString();
                                    int DelayInMilli = tableObject.get("DelayInMilli").getAsInt();
                                    int TextAlignment = tableObject.get("TextAlignment").getAsInt();

                                    PrintingObject printingObject = new PrintingObject();
                                    printingObject.setDeviceType(DeviceType);
                                    printingObject.setDataType(DataType);

                                    printingObject.setData(Data);
                                    printingObject.setBold(IsBold);
                                    printingObject.setBeep(Beep);
                                    printingObject.setFontSize(FontSize);
                                    printingObject.setDelayInMilli(DelayInMilli);
                                    printingObject.setTextAlignment(TextAlignment);
                                    MyLogger.error("", Data);
                                    MyLogger.error("", FontSize + "");
                                    ListClass.printingListRePrint.add(printingObject);
                                }
                            } catch (UnsupportedOperationException e) {
                                MyLogger.error("Exception Unsupported", e.getMessage());

                            }
//
                            ((MainActivity) context).loadFragment(AppConstants.FragmentNames.printAll, Constants.printTodaySummary, new OfflineModel());

                        } else {
                            boolean isToast = response.body().getResponseObject().IsToast();
                            if (isToast) {
                                Toast.makeText(context, StatusDetails, Toast.LENGTH_LONG).show();
                            } else {
                                myDialogue.showCustomDialog(context, getActivity, StatusDetails, 0, true, false);
                            }
//                            Toast.makeText(context, StatusDetails, Toast.LENGTH_LONG).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(context, "Exception : " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    try {
                        Toast.makeText(context, "response Fail :error : " + response.errorBody().string(), Toast.LENGTH_LONG).show();
                        System.out.println("Response Code: " + response.errorBody().string());
                        AppLog.writeToLogException(context, "Response : " + new Gson().toJson((response.errorBody().string())));

                    } catch (IOException e) {
                        Toast.makeText(context, "Exception: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        AppLog.writeToLogException(context, "Response : IOException " + e.getMessage());
                    }
                    Toast.makeText(context, "Error Status Code: " + response.code(), Toast.LENGTH_LONG).show();
                    System.out.println("Response Code: " + response.code());
                }
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<Response3> call, Throwable t) {
//                if (progressDialog.isShowing()) {
//                    progressDialog.dismiss();
//                }
                if (t instanceof SocketTimeoutException) {
                    MyLogger.error("SocketTimeout001", t.getMessage());
//                    ((MainActivity) getActivity).removeLastFragment();
                }

                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
                AppLog.writeToLogException(getActivity, "onFailure : " + new Gson().toJson((t.getMessage())));

//                Toast.makeText(context, "Connection Timeout ", Toast.LENGTH_SHORT).show();
                new MyDialogue().showCustomDialog(getActivity, getActivity, "Connection Timeout ", 0, true, false);
                System.out.println("Request Failed: " + t.getMessage());
            }
        });
        return ListClass.printingListRePrint;
//        return ListClass.printingList0;
    }

    public ArrayList<PrintingObject> rePrintCount(Context context, FragmentActivity
            getActivity, String ticketNo) {
        SP sp = new SP();
        String jsonString = sp.loadPreferences(context, "AuthUserArray");
        String posUserId = "";
        String posPassword = "";


        JSONArray jsonArray = null;
        try {
            jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject tableObject = jsonArray.getJSONObject(i);
                posUserId = tableObject.getString("POSUserID");
                posPassword = tableObject.getString("POSPassword");
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        AuthenticationObject auth = new AuthenticationObject(
                Constants.USER_TYPE_ID,
                posUserId,
                posPassword,
                Constants.TOKEN_NUMBER,
                Constants.getDeviceId(context),
                Constants.APPLICATION_VERSION,
                context.getString(R.string.app_name),
                Constants.API_VERSION, MainActivity.fcmToken);
        ProductObject product = new ProductObject(Constants.PRODUCT_CODE_ONE, Constants.reprintCount);
        String[] a = {ticketNo, "0"};


        Req5 request = new Req5();
        request.setAuthenticationObject(auth);
        request.setProductObject(product);
        request.setInput1(a);

        ProgressDialog progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
//        progressDialog.show();

        AppLog.writeToLog(context, "RePrint: " + Constants.RePrint);
        AppLog.writeToLog(context, "Request : " + new Gson().toJson(request));
        AppUtils.getAPIService(context).TOTicketPayment(request).enqueue(new Callback<Response3>() {
            @Override
            public void onResponse(Call<Response3> call, Response<Response3> response) {


                if (response.isSuccessful()) {
                    try {
                        AppLog.writeToLog(getActivity, "Response : " + new Gson().toJson((response.body().getResponseObject())));
                        String jsonString = new Gson().toJson(response.body().getResponseObject());
                        Response3.ResponseObject responseObject = response.body().getResponseObject();

                        int DeviceTypeID = response.body().getResponseObject().getDeviceTypeID();
                        sp.savePreferences(context, "DeviceTypeID", DeviceTypeID + "");
                        boolean IsUpdateAvailable = response.body().getResponseObject().isIsUpdateAvailable();
                        boolean Status = response.body().getResponseObject().isStatus();
                        String StatusDetails = response.body().getResponseObject().getStatusDetails();
//                        boolean HasOfflineMode = response.body().getResponseObject().hasOfflineMode();
                        int getOfflineAmountLimit = response.body().getResponseObject().getOfflineAmountLimit();
                        boolean IsLogoutRequired = response.body().getResponseObject().isLogoutRequired();
                        sp.savePreferences(context, Constants.isLogoutRequired, IsLogoutRequired + "");
                        sp.savePreferences(context, Constants.getOfflineAmountLimit, getOfflineAmountLimit + "");
//                        sp.savePreferences(context, Constants.HasOfflineMode, HasOfflineMode + "");
//                        if (IsLogoutRequired) {
//                            signOut(getActivity);
//                        }
                        if (IsUpdateAvailable) {
                            checkUpdate(context, false, false, getActivity, false);
                        }
                        if (Status) {
                            ((MainActivity) context).loadFragment(AppConstants.FragmentNames.printAll, Constants.printTodaySummary, new OfflineModel());
                        } else {
                            boolean isToast = response.body().getResponseObject().IsToast();
                            if (isToast) {
                                Toast.makeText(context, StatusDetails, Toast.LENGTH_LONG).show();
                            } else {
                                myDialogue.showCustomDialog(context, getActivity, StatusDetails, 0, true, false);
                            }
//                            Toast.makeText(context, StatusDetails, Toast.LENGTH_LONG).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(context, "Exception : 1: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    try {
                        Toast.makeText(context, "response Fail :error : " + response.errorBody().string(), Toast.LENGTH_LONG).show();
                        System.out.println("Response Code: " + response.errorBody().string());
                        AppLog.writeToLogException(context, "Response : " + new Gson().toJson((response.errorBody().string())));

                    } catch (IOException e) {
                        Toast.makeText(context, "Exception: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        AppLog.writeToLogException(context, "Response : IOException " + e.getMessage());
                    }
                    Toast.makeText(context, "Error Status Code: " + response.code(), Toast.LENGTH_LONG).show();
                    System.out.println("Response Code: " + response.code());
                }
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<Response3> call, Throwable t) {
//                if (progressDialog.isShowing()) {
//                    progressDialog.dismiss();
//                }
                if (t instanceof SocketTimeoutException) {
                    MyLogger.error("SocketTimeout001", t.getMessage());
//                    ((MainActivity) getActivity).removeLastFragment();
                }

                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
                AppLog.writeToLogException(getActivity, "onFailure : " + new Gson().toJson((t.getMessage())));

//                Toast.makeText(context, "Connection Timeout ", Toast.LENGTH_SHORT).show();
                new MyDialogue().showCustomDialog(getActivity, getActivity, "Connection Timeout ", 0, true, false);
                System.out.println("Request Failed: " + t.getMessage());
            }
        });
        return ListClass.printingListRePrint;
//        return ListClass.printingList0;
    }

    public void summaryReport(Context context, FragmentActivity getActivity) {
        SP sp = new SP();
        String jsonString = sp.loadPreferences(context, "AuthUserArray");
        String posUserId = "";
        String posPassword = "";


        JSONArray jsonArray = null;
        try {
            jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject tableObject = jsonArray.getJSONObject(i);
                posUserId = tableObject.getString("POSUserID");
                posPassword = tableObject.getString("POSPassword");
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        AuthenticationObject auth = new AuthenticationObject(
                Constants.USER_TYPE_ID,
                posUserId,
                posPassword,
                Constants.TOKEN_NUMBER,
                Constants.getDeviceId(context),
                Constants.APPLICATION_VERSION,
                context.getString(R.string.app_name),
                Constants.API_VERSION, MainActivity.fcmToken);
        ProductObject product = new ProductObject(Constants.PRODUCT_CODE_ONE, Constants.TodaySummaryReport);

        Req5 request = new Req5();
        request.setAuthenticationObject(auth);
        request.setProductObject(product);


        ProgressDialog progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        AppLog.writeToLog(context, "TodaySummaryReport: " + Constants.TodaySummaryReport);
        AppLog.writeToLog(context, "Request : " + new Gson().toJson(request));
        AppUtils.getAPIService(context).TodaySummaryReport(request).enqueue(new Callback<Response3>() {
            @Override
            public void onResponse(Call<Response3> call, Response<Response3> response) {


                if (response.isSuccessful()) {

                    try {
                        AppLog.writeToLog(getActivity, "Response : " + new Gson().toJson((response.body().getResponseObject())));
                        String jsonString = new Gson().toJson(response.body().getResponseObject());
                        Response3.ResponseObject responseObject = response.body().getResponseObject();

                        int DeviceTypeID = response.body().getResponseObject().getDeviceTypeID();
                        sp.savePreferences(context, "DeviceTypeID", DeviceTypeID + "");
                        boolean IsUpdateAvailable = response.body().getResponseObject().isIsUpdateAvailable();
                        boolean Status = response.body().getResponseObject().isStatus();
                        String StatusDetails = response.body().getResponseObject().getStatusDetails();
//                        boolean HasOfflineMode = response.body().getResponseObject().hasOfflineMode();
                        int getOfflineAmountLimit = response.body().getResponseObject().getOfflineAmountLimit();
                        boolean IsLogoutRequired = response.body().getResponseObject().isLogoutRequired();
                        sp.savePreferences(context, Constants.isLogoutRequired, IsLogoutRequired + "");

                        sp.savePreferences(context, Constants.getOfflineAmountLimit, getOfflineAmountLimit + "");
//                        sp.savePreferences(context, Constants.HasOfflineMode, HasOfflineMode + "");
//                        if (IsLogoutRequired) {
//                            signOut(getActivity);
//                        }

                        if (IsUpdateAvailable) {
                            checkUpdate(context, false, false, getActivity, false);
                        }
                        String output = "";
                        if (Status) {
                            JsonArray tableArray = null;
                            output = response.body().getOutput();
                            JsonElement outputElement = null;

                            if (output != null) {
                                outputElement = new JsonParser().parse(output);
                                JsonObject jsonObject = outputElement.getAsJsonObject();
                                tableArray = jsonObject.getAsJsonArray("Table");
                            } else {
                                Toast.makeText(getActivity, "Output is empty", Toast.LENGTH_LONG).show();
                                MyLogger.error("", "Output is null ");
                            }
                            try {
                                for (int i = 0; i < tableArray.size(); i++) {
                                    JsonObject tableObject = tableArray.get(i).getAsJsonObject();

                                    todayChallans = tableObject.get("ToDayChllans").getAsInt();
                                    totalAmount = tableObject.get("TotalAmount").getAsInt();
                                    paidChallans = tableObject.get("PaidChallans").getAsInt();
                                    totalPaidAmount = tableObject.get("TotalPaidAmount").getAsInt();
                                    unPaidChallans = tableObject.get("UnPaidChallans").getAsInt();
                                    impounded = tableObject.get("Impounded").getAsInt();
                                    underAge = tableObject.get("UnderAge").getAsInt();
                                    VIPTickets = tableObject.get("VIPTickets").getAsInt();

                                    FragmentTodaySummary.tv1.setText(todayChallans + "");
                                    FragmentTodaySummary.tv2.setText(paidChallans + "");
                                    FragmentTodaySummary.tv3.setText(unPaidChallans + "");
                                    FragmentTodaySummary.tv4.setText(totalAmount + "");
                                    FragmentTodaySummary.tv5.setText(totalPaidAmount + "");
                                    FragmentTodaySummary.tv6.setText(impounded + "");
                                    FragmentTodaySummary.tv7.setText(underAge + "");
                                    FragmentTodaySummary.tv8.setText(VIPTickets + "");
                                }
                            } catch (UnsupportedOperationException e) {
                                MyLogger.error("Exception Unsupported", e.getMessage());

                            }
//                            ((MainActivity) context).loadFragment(
//                                    AppConstants.FragmentNames.todaySummary, Constants.empty, new OfflineModel()
//                            );
                        } else {
                            boolean isToast = response.body().getResponseObject().IsToast();
                            if (isToast) {
                                Toast.makeText(context, StatusDetails, Toast.LENGTH_LONG).show();
                            } else {
                                myDialogue.showCustomDialog(context, getActivity, StatusDetails, 0, true, false);
                            }
//                            Toast.makeText(context, StatusDetails, Toast.LENGTH_LONG).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(context, "Exception : " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    try {
                        AppLog.writeToLogException(context, "Response : " + new Gson().toJson((response.errorBody().string())));
                        Toast.makeText(context, "response Fail :error : " + response.errorBody().string(), Toast.LENGTH_LONG).show();
                        System.out.println("Response Code: " + response.errorBody().string());
                    } catch (IOException e) {
                        Toast.makeText(context, "Exception: " + e.getMessage(), Toast.LENGTH_LONG).show();

                        MyLogger.error("error2", e.getMessage());
                        e.printStackTrace();
                    }
                    Toast.makeText(context, "Error Status Code: " + response.code(), Toast.LENGTH_LONG).show();
                    System.out.println("Response Code: " + response.code());
                }
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<Response3> call, Throwable t) {
//                if (progressDialog.isShowing()) {
//                    progressDialog.dismiss();
//                }
                if (t instanceof SocketTimeoutException) {
                    MyLogger.error("SocketTimeout001", t.getMessage());
//                    ((MainActivity) getActivity).removeLastFragment();
                }
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
//                Toast.makeText(context, "Connection Timeout ", Toast.LENGTH_SHORT).show();
                new MyDialogue().showCustomDialog(getActivity, getActivity, "Connection Timeout ", 0, true, false);
                System.out.println("Request Failed: " + t.getMessage());
                AppLog.writeToLogException(getActivity, "onFailure : " + new Gson().toJson((t.getMessage())));

            }

        });

    }

    public void summaryDetailReport(Context context, FragmentActivity getActivity) {
        SP sp = new SP();
        String jsonString = sp.loadPreferences(context, "AuthUserArray");
        String posUserId = "";
        String posPassword = "";


        JSONArray jsonArray = null;
        try {
            jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject tableObject = jsonArray.getJSONObject(i);
                posUserId = tableObject.getString("POSUserID");
                posPassword = tableObject.getString("POSPassword");
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        AuthenticationObject auth = new AuthenticationObject(
                Constants.USER_TYPE_ID,
                posUserId,
                posPassword,
                Constants.TOKEN_NUMBER,
                Constants.getDeviceId(context),
                Constants.APPLICATION_VERSION,
                context.getString(R.string.app_name),
                Constants.API_VERSION, MainActivity.fcmToken);
        ProductObject product = new ProductObject(Constants.PRODUCT_CODE_ONE, Constants.TodaySummaryDetailReport);

        Req5 request = new Req5();
        request.setAuthenticationObject(auth);
        request.setProductObject(product);


        ProgressDialog progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        AppLog.writeToLog(context, "TodaySummaryDetailReport: " + Constants.TodaySummaryDetailReport);
        AppLog.writeToLog(context, "Request : " + new Gson().toJson(request));
        AppUtils.getAPIService(context).TodaySummaryReport(request).enqueue(new Callback<Response3>() {
            @Override
            public void onResponse(Call<Response3> call, Response<Response3> response) {


                if (response.isSuccessful()) {
                    AppLog.writeToLog(getActivity, "Response : " + new Gson().toJson((response.body().getResponseObject())));
                    String jsonString = new Gson().toJson(response.body().getResponseObject());
                    Response3.ResponseObject responseObject = response.body().getResponseObject();
                    int DeviceTypeID = response.body().getResponseObject().getDeviceTypeID();
                    sp.savePreferences(context, "DeviceTypeID", DeviceTypeID + "");
                    boolean IsUpdateAvailable = response.body().getResponseObject().isIsUpdateAvailable();
                    boolean Status = response.body().getResponseObject().isStatus();
                    String StatusDetails = response.body().getResponseObject().getStatusDetails();
//                    boolean HasOfflineMode = response.body().getResponseObject().hasOfflineMode();
                    int getOfflineAmountLimit = response.body().getResponseObject().getOfflineAmountLimit();
                    boolean IsLogoutRequired = response.body().getResponseObject().isLogoutRequired();
                    sp.savePreferences(context, Constants.isLogoutRequired, IsLogoutRequired + "");


                    sp.savePreferences(context, Constants.getOfflineAmountLimit, getOfflineAmountLimit + "");
//                    sp.savePreferences(context, Constants.HasOfflineMode, HasOfflineMode + "");
//                    if (IsLogoutRequired) {
//                        signOut(getActivity);
//                    }
                    if (IsUpdateAvailable) {
                        checkUpdate(context, false, false, getActivity, false);
                    }
                    String output = "";
                    if (Status) {


                        JsonArray tableArray = null;
                        output = response.body().getOutput();
                        JsonElement outputElement = null;

                        if (output != null) {
                            outputElement = new JsonParser().parse(output);
                            JsonObject jsonObject = outputElement.getAsJsonObject();
                            tableArray = jsonObject.getAsJsonArray("Table");
                        } else {
                            Toast.makeText(context, "Output is empty", Toast.LENGTH_LONG).show();
                            MyLogger.error("", "Output is null ");
                        }
                        ListClass.ticketDetailObject.clear();
                        try {


                            for (int i = 0; i < tableArray.size(); i++) {
                                JsonObject tableObject = tableArray.get(i).getAsJsonObject();
                                TicketDetailObject object = new TicketDetailObject();
                                String IssuanceDateTime = "";
                                String TOName = "";
                                String DistrictName = "";
                                String TicketNo = "";
                                String LicenseNo = "";
                                String CNIC = "";
                                String MobileNumber = "";
                                String IsUnderAge = "";
                                String OffenderType = "";
                                String OffenderName = "";
                                String VehicleType = "";
                                String VehicleNumber = "";
                                String DocumentNumber = "";
                                String DocumentName = "";
                                String TerminalName = "";
                                int TicketAction_ID = 0;
                                String TicketStatus = "";
                                String TicketAmount = "";
                                String InfoMessage = "";
                                int IsPrintable = 0;


                                TOName = tableObject.get("TOName").getAsString();
                                IssuanceDateTime = tableObject.get("IssuanceDateTime").getAsString();
                                DistrictName = tableObject.get("DistrictName").getAsString();
                                TicketNo = tableObject.get("TicketNo").getAsString();
                                LicenseNo = tableObject.get("LicenseNo").getAsString();
                                CNIC = tableObject.get("CNIC").getAsString();
                                MobileNumber = tableObject.get("MobileNumber").getAsString();
                                IsUnderAge = tableObject.get("IsUnderAge").getAsString();
                                OffenderType = tableObject.get("OffenderType").getAsString();
                                OffenderName = tableObject.get("OffenderName").getAsString();
                                VehicleType = tableObject.get("VehicleType").getAsString();
                                VehicleNumber = tableObject.get("VehicleNumber").getAsString();
                                DocumentNumber = tableObject.get("DocumentNumber").getAsString();

                                TicketAction_ID = tableObject.get("TicketAction_ID").getAsInt();
                                TicketStatus = tableObject.get("TicketStatus").getAsString();
                                TicketAmount = tableObject.get("TicketAmount").getAsString();
                                InfoMessage = tableObject.get("InfoMessage").getAsString();
                                IsPrintable = tableObject.get("IsPrintable").getAsInt();

                                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
//
                                Date date = null;
                                try {
                                    date = dateFormat.parse(IssuanceDateTime);
                                } catch (ParseException e) {
                                    e.printStackTrace();
                                }
                                SimpleDateFormat formatter = new SimpleDateFormat("dd MMM yyyy hh:mm:ss aa");

                                if (TicketAction_ID == 1) {
                                    object.setStr1("License No");
                                    object.setStr2("");
                                    object.setDocumentName("");
                                }

                                if (TicketAction_ID == 2) {
                                    DocumentName = tableObject.get("DocumentName").getAsString();
                                    object.setDocumentName(DocumentName);
                                    object.setStr1("Document No");
                                    object.setStr2("Document Type");
                                }


                                if (TicketAction_ID == 3) {
                                    TerminalName = tableObject.get("TerminalName").getAsString();
                                    DocumentNumber = TerminalName;
                                    object.setDocumentNumber(TerminalName);
                                    object.setStr1("Terminal Name");
                                    object.setStr2("");
                                }


                                object.setDocumentNumber(DocumentNumber);
                                object.setIssuanceDateTime(formatter.format(date));
                                object.setTOName(TOName);
                                object.setDistrictName(DistrictName);
                                object.setCNIC(CNIC);
                                object.setTicketNo(TicketNo);
                                object.setLicenseNo(LicenseNo);
                                object.setMobileNumber(MobileNumber);
                                object.setIsUnderAge(IsUnderAge);
                                object.setOffenderType(OffenderType);
                                object.setOffenderName(OffenderName);
                                object.setVehicleType(VehicleType);
                                object.setVehicleNumber(VehicleNumber);
                                object.setDocumentName(DocumentName);
                                object.setTerminalName(TerminalName);
                                object.setTicketAction_ID(TicketAction_ID + "");
                                object.setTicketStatus(TicketStatus);
                                object.setTicketAmount(TicketAmount);
                                object.setInfoMessage(InfoMessage);
                                object.setIsPrintable(IsPrintable + "");
                                ListClass.ticketDetailObject.add(object);
                            }
                        } catch (UnsupportedOperationException e) {
                            MyLogger.error("Exception Unsupported", e.getMessage());

                        }
                        DetailAdapter adapter = new DetailAdapter(getActivity, getActivity, ListClass.ticketDetailObject);
                        FragmentDetailSummary.listView.setAdapter(adapter);

                    } else {
                        boolean isToast = response.body().getResponseObject().IsToast();
                        if (isToast) {
                            Toast.makeText(context, StatusDetails, Toast.LENGTH_LONG).show();
                        } else {
                            myDialogue.showCustomDialog(context, getActivity, StatusDetails, 0, true, false);
                        }
//                        Toast.makeText(context, StatusDetails, Toast.LENGTH_LONG).show();
                    }
                } else {
                    try {
                        AppLog.writeToLogException(context, "Response : " + new Gson().toJson((response.errorBody().string())));
                        Toast.makeText(context, "response Fail :error : " + response.errorBody().string(), Toast.LENGTH_LONG).show();
                        System.out.println("Response Code: " + response.errorBody().string());
                    } catch (IOException e) {
                        Toast.makeText(context, "Exception: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                    Toast.makeText(context, "Error Status Code: " + response.code(), Toast.LENGTH_LONG).show();
                    System.out.println("Response Code: " + response.code());
                }
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<Response3> call, Throwable t) {
//                if (progressDialog.isShowing()) {
//                    progressDialog.dismiss();
//                }
                if (t instanceof SocketTimeoutException) {
                    MyLogger.error("SocketTimeout001", t.getMessage());
//                    ((MainActivity) getActivity).removeLastFragment();
                }

                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
                AppLog.writeToLogException(getActivity, "onFailure : " + new Gson().toJson((t.getMessage())));

//                Toast.makeText(context, "Connection Timeout ", Toast.LENGTH_SHORT).show();
                new MyDialogue().showCustomDialog(getActivity, getActivity, "Connection Timeout ", 0, true, false);
                System.out.println("Request Failed: " + t.getMessage());
            }
        });

    }

    public void ticketDetails(Context context, String ticketNo, FragmentActivity getActivity, AppController appController) {

        ProgressDialog progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        SP sp = new SP();
        String jsonString = sp.loadPreferences(context, "AuthUserArray");
        String posUserId = "";
        String posPassword = "";

        JSONArray jsonArray = null;
        try {
            jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject tableObject = jsonArray.getJSONObject(i);
                LoggedInTO_ID = tableObject.getInt("TOID");
                posUserId = tableObject.getString("POSUserID");
                posPassword = tableObject.getString("POSPassword");
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        AuthenticationObject auth = new AuthenticationObject(
                Constants.USER_TYPE_ID,
                posUserId,
                posPassword,
                Constants.TOKEN_NUMBER,
                Constants.getDeviceId(context),
                Constants.APPLICATION_VERSION,
                context.getString(R.string.app_name),
                Constants.API_VERSION, MainActivity.fcmToken);
        ProductObject product = new ProductObject(Constants.PRODUCT_CODE_ONE, Constants.TicketDetails);
        MyLogger.error("ticketNo001", ticketNo);
        String[] a = {ticketNo, "0"};

        Req5 request = new Req5();
        request.setAuthenticationObject(auth);
        request.setProductObject(product);

        request.setInput1(a);

        AppLog.writeToLog(context, "TicketDetails: " + Constants.TicketDetails);
        AppLog.writeToLog(context, "Request : " + new Gson().toJson(request));
        AppUtils.getAPIService(context).TicketDetail(request).enqueue(new Callback<Response3>() {
            @Override
            public void onResponse(Call<Response3> call, Response<Response3> response) {
                if (response.isSuccessful()) {
                    AppLog.writeToLog(getActivity, "Response : " + new Gson().toJson((response.body().getResponseObject())));
                    try {
                        int DeviceTypeID = response.body().getResponseObject().getDeviceTypeID();
                        sp.savePreferences(context, "DeviceTypeID", DeviceTypeID + "");
                        boolean IsUpdateAvailable = response.body().getResponseObject().isIsUpdateAvailable();
                        boolean Status = response.body().getResponseObject().isStatus();
                        String StatusDetails = response.body().getResponseObject().getStatusDetails();
                        int getOfflineAmountLimit = response.body().getResponseObject().getOfflineAmountLimit();

                        boolean IsLogoutRequired = response.body().getResponseObject().isLogoutRequired();
                        sp.savePreferences(context, Constants.isLogoutRequired, IsLogoutRequired + "");
                        sp.savePreferences(context, Constants.getOfflineAmountLimit, getOfflineAmountLimit + "");

                        if (IsUpdateAvailable) {
                            checkUpdate(context, false, false, getActivity, false);
                        }
                        if (Status) {

                            JsonArray tableArray = null;
                            String output = response.body().getOutput();
                            JsonElement outputElement = null;

                            if (output != null) {

                                outputElement = new JsonParser().parse(output);
                                JsonObject jsonObject = outputElement.getAsJsonObject();
                                tableArray = jsonObject.getAsJsonArray("Table");
                            } else {
                                FragmentPrint.table.setVisibility(View.GONE);
                                MyLogger.error("", "Output is null ");
                            }
                            try {
                                for (int i = 0; i < tableArray.size(); i++) {
                                    JsonObject tableObject = tableArray.get(i).getAsJsonObject();
                                    TO_ID = tableObject.get("TO_ID").getAsInt();
                                    int TicketActionID = tableObject.get("TicketAction_ID").getAsInt();
                                    String OffenderName = tableObject.get("OffenderName").getAsString();
                                    String MobileNumber = tableObject.get("MobileNumber").getAsString();
                                    String VehicleNumber = tableObject.get("VehicleNumber").getAsString();
                                    String TicketAmount = tableObject.get("TicketAmount").getAsString();
                                    String DocumentNumber = tableObject.get("DocumentNumber").getAsString();
                                    String DocumentName = tableObject.get("DocumentName").getAsString();
                                    String DistrictName = tableObject.get("DistrictName").getAsString();
                                    String TOName = tableObject.get("TOName").getAsString();

                                    String IssuanceDateTime = tableObject.get("IssuanceDateTime").getAsString();
                                    String TicketStatus = tableObject.get("TicketStatus").getAsString();
                                    String InfoColor = tableObject.get("InfoColor").getAsString();
                                    String InfoMessage = tableObject.get("InfoMessage").getAsString();
                                    String LicenseNo = tableObject.get("LicenseNo").getAsString();
                                    IsPayable = tableObject.get("IsPayable").getAsInt();
                                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");

                                    Date date = null;
                                    try {
                                        date = dateFormat.parse(IssuanceDateTime);
                                    } catch (ParseException e) {
                                        e.printStackTrace();
                                    }
                                    SimpleDateFormat formatter = new SimpleDateFormat("dd MMM yyyy hh:mm aa");

                                    System.out.println("Date :" + formatter.format(date));
                                    try {

                                        FragmentPrint.strTicketNo = FragmentPrint.etTicketNo.getText().toString();
                                        FragmentPrint.etTicketNo.getText().clear();
                                        FragmentPrint.table.setVisibility(View.VISIBLE);
                                        FragmentPrint.text.setVisibility(View.VISIBLE);
                                        FragmentPrint.text2.setVisibility(View.VISIBLE);

                                        if (TicketActionID == 1) {
                                            FragmentPrint.tv6.setVisibility(View.GONE);
                                            FragmentPrint.tv7.setVisibility(View.GONE);
                                            FragmentPrint.tv11.setVisibility(View.GONE);
                                            FragmentPrint.tv12.setVisibility(View.GONE);
                                            FragmentPrint.tv13.setText("Doc Status");

                                        }

                                        if (TicketActionID == 2) {
                                            FragmentPrint.tv11.setVisibility(View.VISIBLE);
                                            FragmentPrint.tv12.setVisibility(View.VISIBLE);
                                            FragmentPrint.tv6.setVisibility(View.VISIBLE);
                                            FragmentPrint.tv7.setVisibility(View.VISIBLE);
                                            FragmentPrint.tv6.setText(DocumentNumber);
                                            FragmentPrint.tv7.setText(DocumentName);
                                            FragmentPrint.tv13.setText("Doc Status");
                                        }


                                        if (TicketActionID == 3) {
                                            String TerminalName = tableObject.get("TerminalName").getAsString();
                                            FragmentPrint.tv7.setText("");
                                            FragmentPrint.tv11.setVisibility(View.VISIBLE);
                                            FragmentPrint.tv12.setVisibility(View.GONE);
                                            FragmentPrint.tv6.setVisibility(View.VISIBLE);
                                            FragmentPrint.tv7.setVisibility(View.GONE);
                                            FragmentPrint.tv6.setText(TerminalName);
                                            FragmentPrint.tv11.setText("Terminal");
                                            FragmentPrint.tv13.setText("Vehicle Status");
                                        }

                                        if (InfoColor.trim().equals("green")) {
                                            FragmentPrint.text2.setText(InfoMessage);
                                            FragmentPrint.text2.setTextColor(getActivity.getColor(R.color.Green));
                                            FragmentPrint.text.setTextColor(getActivity.getColor(R.color.Green));
                                        }
                                        if (InfoColor.trim().equals("red")) {
                                            FragmentPrint.text2.setText(InfoMessage);
                                            FragmentPrint.text2.setTextColor(getActivity.getColor(R.color.red));
                                            FragmentPrint.text.setTextColor(getActivity.getColor(R.color.red));
                                        }


                                        FragmentPrint.text.setText(TicketStatus);
                                        FragmentPrint.tv1.setText(TOName);
                                        FragmentPrint.tv2.setText(OffenderName);
                                        FragmentPrint.tv3.setText(MobileNumber);
                                        FragmentPrint.tv4.setText(VehicleNumber);
                                        FragmentPrint.tv5.setText(TicketAmount);
                                        FragmentPrint.tv8.setText(DistrictName);
                                        FragmentPrint.tv9.setText(LicenseNo);
                                        FragmentPrint.tv10.setText(formatter.format(date));
                                        FragmentPrint.text1.setText(ticketNo);
                                        if (IsPayable == 1) {
                                            FragmentPrint.btnPayNow.setVisibility(View.VISIBLE);
                                        } else {
                                            FragmentPrint.btnPayNow.setVisibility(View.GONE);
                                        }
                                    } catch (Exception e) {
                                        FragmentPrint.btnPayNow.setVisibility(View.GONE);
                                        FragmentPrint.table.setVisibility(View.GONE);
                                        MyLogger.error("ExceptionInAssignValues", e.getMessage());
                                    }
                                    View view = getActivity.getCurrentFocus();
                                    if (view != null) {
                                        InputMethodManager imm = (InputMethodManager) getActivity.getSystemService(Context.INPUT_METHOD_SERVICE);
                                        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
                                    }
                                }
                            } catch (UnsupportedOperationException e) {
                                MyLogger.error("Exception Unsupported", e.getMessage());
                            }
                        } else {
                            boolean isToast = response.body().getResponseObject().IsToast();
                            if (isToast) {
                                Toast.makeText(context, StatusDetails, Toast.LENGTH_LONG).show();
                            } else {
                                myDialogue.showCustomDialog(context, getActivity, StatusDetails, 0, true, false);
                            }
                            FragmentPrint.table.setVisibility(View.GONE);
                            FragmentPrint.btnPayNow.setVisibility(View.GONE);
                        }
                    } catch (Exception e) {
                        Toast.makeText(context, "Exception : " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    try {
                        AppLog.writeToLogException(context, "Response : " + new Gson().toJson((response.errorBody().string())));

                        Toast.makeText(context, "response Fail :error : " + response.errorBody().string(), Toast.LENGTH_LONG).show();
                        System.out.println("Response Code: " + response.errorBody().string());
                    } catch (IOException e) {
                        Toast.makeText(context, "Exception: " + e.getMessage(), Toast.LENGTH_LONG).show();

                        MyLogger.error("error2", e.getMessage());
                        e.printStackTrace();
                    }
                    Toast.makeText(context, "Error Status Code: " + response.code(), Toast.LENGTH_LONG).show();
                    System.out.println("Response Code: " + response.code());
                }
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<Response3> call, Throwable t) {
                if (t instanceof SocketTimeoutException) {
                    MyLogger.error("SocketTimeout001", t.getMessage());
                }
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
                AppLog.writeToLogException(getActivity, "onFailure : " + new Gson().toJson((t.getMessage())));
                new MyDialogue().showCustomDialog(getActivity, getActivity, "Connection Timeout ", 0, true, false);
                System.out.println("Request Failed: " + t.getMessage());
            }
        });

    }

    public boolean forgotPassword2(Context context) {
//                        Response3 response3= new Response3();
//                response3.setActionType(Constants.forgotPass);
        AppUtils.getAPIService(context).ForgotPassword(ApiRequests(context, Constants.forgotPass)).enqueue(commonCallback);
        return isStatusTrue;
    }

    public Req3 ApiRequests(Context context, int ActionType) {
        Req3 request = new Req3();
        SP sp = new SP();
        switch (ActionType) {
            case Constants.forgotPass:
//                Response3 response3= new Response3();
//                response3.setActionType(Constants.forgotPass);
                String jsonString = sp.loadPreferences(context, "AuthUserArray");
                String posUserId = "";
                String posPassword = "";

                JSONArray jsonArray = null;
                try {
                    jsonArray = new JSONArray(jsonString);
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject tableObject = jsonArray.getJSONObject(i);
                        posUserId = tableObject.getString("POSUserID");
                        posPassword = tableObject.getString("POSPassword");
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }

                AuthenticationObject auth = new AuthenticationObject(
                        Constants.USER_TYPE_ID,
                        posUserId,
                        posPassword,
                        Constants.TOKEN_NUMBER,
                        Constants.getDeviceId(context),
                        Constants.APPLICATION_VERSION,
                        context.getString(R.string.app_name),
                        Constants.API_VERSION, MainActivity.fcmToken);
                ProductObject product = new ProductObject(Constants.PRODUCT_CODE_ONE, Constants.forgotPass);
//                String[] a = {String.valueOf(cnic), String.valueOf(mobileNo)};
                String[] a = {"", ""};

                request.setAuthenticationObject(auth);
                request.setProductObject(product);
                request.setInput1(a);
                AppLog.writeToLog(context, "forgot password: " + Constants.forgotPass);
                AppLog.writeToLog(context, "Request : " + new Gson().toJson(request));
        }


        return request;
    }

    Callback<Response3> commonCallback = new Callback<Response3>() {
        @Override
        public void onResponse(Call<Response3> call, Response<Response3> response) {
            // Handle the response here
            if (response.isSuccessful()) {
                int ActionType = response.body().getActionType();
                MyLogger.error("ActionType ", "" + ActionType);
                switch (ActionType) {
                    case Constants.forgotPass:
                }
//                try {
//                    AppLog.writeToLog(context, "Response : " + new Gson().toJson((response.body().getResponseObject())));
//                    String jsonString = new Gson().toJson(response.body().getResponseObject());
//                    Response3.ResponseObject responseObject = response.body().getResponseObject();
//
//                    int DeviceTypeID = response.body().getResponseObject().getDeviceTypeID();
//                    boolean IsUpdateAvailable = response.body().getResponseObject().isIsUpdateAvailable();
//                    boolean Status = response.body().getResponseObject().isStatus();
//                    String StatusDetails = response.body().getResponseObject().getStatusDetails();
//
////                        boolean HasOfflineMode = response.body().getResponseObject().hasOfflineMode();
//                    int getOfflineAmountLimit = response.body().getResponseObject().getOfflineAmountLimit();
//
//                    boolean IsLogoutRequired = response.body().getResponseObject().isLogoutRequired();
//                    sp.savePreferences(context, Constants.isLogoutRequired, IsLogoutRequired + "");
//                    sp.savePreferences(context, Constants.getOfflineAmountLimit, getOfflineAmountLimit + "");
//
////                            if (getActivity != null) {
////                                myDialogue.showCustomDialog(context, getActivity, StatusDetails, 0, true, false);
////                            }else{
//                    Toast.makeText(context, "" + StatusDetails, Toast.LENGTH_SHORT).show();
////                            }
//////                        sp.savePreferences(context, Constants.HasOfflineMode, HasOfflineMode + "");
////                            if (Status) {
////                                isStatusTrue = true;
//////                            Toast.makeText(context, "Ack", Toast.LENGTH_LONG).show();
////                            } else {
////                                isStatusTrue = false;
////                                boolean isToast = response.body().getResponseObject().isToast();
////                                if (isToast) {
////                                    Toast.makeText(context, "Ack : " + StatusDetails, Toast.LENGTH_LONG).show();
////                                } else {
////                                    if (FragmentDashboard.getActivity != null) {
////                                        myDialogue.showCustomDialog(context, FragmentDashboard.getActivity, StatusDetails, 0, true, false);
////                                    }
////                                }
////
////
////                            }
//
////                        System.out.println("jsonObjectACk: inputValue " + inputValue);
////                        System.out.println("jsonObjectACk: Status " + Status);
//                } catch (Exception e) {
//                    Toast.makeText(context, "Exception : Forgot Password: " + e.getMessage(), Toast.LENGTH_LONG).show();
//                }
            } else {
//                try {
//                    AppLog.writeToLog(context, "Response : " + new Gson().toJson((response.errorBody().string())));
//                } catch (IOException e) {
//                    MyLogger.error("Unsuccessful Exception", "" + e.getMessage());
//                    e.printStackTrace();
//                }
//                Toast.makeText(context, "Forgot Password Response Code : " + response.code(), Toast.LENGTH_LONG).show();
                System.out.println("Response Code: " + response.code());
            }
        }

        @Override
        public void onFailure(Call<Response3> call, Throwable t) {
            // Handle the failure here
        }
    };

    public void signOut(FragmentActivity getActivity) {
        DBHelper dbHelper = new DBHelper(getActivity);

        if (dbHelper.getNoOfRows6() > 0) {
            uploadChallan(getActivity);
//            if (InternetCheck.isInternetAvailable(getActivity)) {
//                int offlineDataSize = dbHelper.getNoOfRows6();
//                Log.e("OfflineTicketService", "offlineDataSize: " + offlineDataSize);
//                ListClass.dbIds.clear();
//                int n = (int) Math.ceil((double) offlineDataSize / Constants.offlineUploadLimit);
//                for (int z = 0; z < n; z++) {
//                    ArrayList<OfflineModel> list = dbHelper.getTable6(Constants.offlineUploadLimit, Constants.offlineUploadLimit * z);
//                    String getOfflineDataArray = list.get(0).getOfflineDataArray();
//                    boolean isPingSuccess = NetworkUtils.ping(getActivity);
//                    if (isPingSuccess) {
//                        OfflineTicketIssuance(getActivity, getOfflineDataArray, true, getActivity);
//                    }
//                }
//            } else {
//                Toast.makeText(getActivity, "No Internet", Toast.LENGTH_SHORT).show();
//
//            }
        } else {
            new SP().savePreferences(getActivity, "AuthUserArray", Constants.empty);
            new SP().savePreferences(getActivity, "isLogin", "false");
            new SP().savePreferences(getActivity, "apiCall", "false");
            MainActivity.isDashboard = false;
            MainActivity.isWebView = false;
            getActivity.finish();
            Intent intent = new Intent(getActivity, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            getActivity.startActivity(intent); // Start the launcher activity to reopen the app
        }
    }
}
