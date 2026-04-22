package com.a2z.ttms.fragments;

import static android.app.Activity.RESULT_OK;
import static android.content.Context.LOCATION_SERVICE;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static com.a2z.ttms.controller.AppController.TAG;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.location.LocationManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.provider.MediaStore;
import android.text.SpannableStringBuilder;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.webkit.ValueCallback;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TableLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.a2z.ttms.ApplicationUtils;
import com.a2z.ttms.ListClass;
import com.a2z.ttms.MainActivity;
import com.a2z.ttms.R;
import com.a2z.ttms.ReceiptValidator;
import com.a2z.ttms.adapters.ContactsAdapter;
import com.a2z.ttms.adapters.DetailAdapter;
import com.a2z.ttms.adapters.MyAdapter;
import com.a2z.ttms.adapters.ReviewAdapter;
import com.a2z.ttms.blue.BluetoothService;
import com.a2z.ttms.blue.DeviceListActivity;
import com.a2z.ttms.blue.PrinterCommand;
import com.a2z.ttms.controller.ApiController;
import com.a2z.ttms.controller.AppConstants;
import com.a2z.ttms.controller.AppController;
import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.controller.InternetCheck;
import com.a2z.ttms.db.DBHelper;
import com.a2z.ttms.location.GPSTracker;
import com.a2z.ttms.log.MyLogger;
import com.a2z.ttms.model.DepositSlipModel;
import com.a2z.ttms.model.OfflineModel;
import com.a2z.ttms.model.PrintingObject;
import com.a2z.ttms.model.TicketObject;
import com.a2z.ttms.model.TicketViolationsObject;
import com.a2z.ttms.model.request.RequestObjectTicketIssuance;
import com.a2z.ttms.services.BatchProcessor;
import com.a2z.ttms.services.BatchService;
import com.a2z.ttms.services.SmsSendingService;
import com.a2z.ttms.sp.SP;
import com.a2z.ttms.utils.NetworkUtils;
import com.pos.sdk.DeviceManager;
import com.pos.sdk.DevicesFactory;
import com.pos.sdk.callback.ResultCallback;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.DocumentType;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class FragmentPrint extends Fragment {

    String screenName;
    OfflineModel offlineModel;

    public FragmentPrint(String ScreenName, OfflineModel Model) {
        screenName = ScreenName;
        offlineModel = Model;
    }

    private ProgressDialog progressDialog;
    int Total = 0;
    String TOName = "";
    String TicketNo;
    int TicketActionID;
    int OffenderType_ID;

    public String userName = "";
    public String password = "";

    String OffenderName = "";
    String MobileNumber = "";
    String VehicleNumber = "";
    String LicenseNo = "";
    String DocumentName = "";
    String DocumentNumber = "";
    String TerminalName = "";

    int DocumentType_ID;
    int DistrictTerminal_ID;
    int VehicleDistrict_ID;
    int VehicleType_ID;
    int VehicleCategory_ID;
    int DutyPoint_ID;
    int District_ID;
    int documentCellId;
    int boxId;
    String POSIssuanceDateTime = "";
    String DistrictName = "";
    public int IsPayable;
    public String ticketStatus;
    public String DocStatus;
    public String InfoColor;
    public String InfoMessage;
    boolean printDirect = false;
    ArrayList<PrintingObject> printingList = new ArrayList<>();


    private static final int REQUEST_ENABLE_BLUETOOTH = 2;
    private static final int REQUEST_BLUETOOTH_PERMISSION = 2;
    /******************************************************************************************************/
    private static final String TAG = "FragmentPrint";
    private static final boolean DEBUG = true;

    // Message types sent from the BluetoothService Handler
    public static final int MESSAGE_STATE_CHANGE = 1;
    public static final int MESSAGE_READ = 2;
    public static final int MESSAGE_WRITE = 3;
    public static final int MESSAGE_DEVICE_NAME = 4;
    public static final int MESSAGE_TOAST = 5;
    public static final int MESSAGE_CONNECTION_LOST = 6;
    public static final int MESSAGE_UNABLE_CONNECT = 7;

    /*******************************************************************************************************/
    // Key names received from the BluetoothService Handler
    public static final String DEVICE_NAME = "device_name";
    public static final String TOAST = "toast";

    // Intent request codes
    private static final int REQUEST_CONNECT_DEVICE = 1;
    private static final int REQUEST_ENABLE_BT = 2;
    private static final int REQUEST_CHOSE_BMP = 3;
    private static final int REQUEST_CAMER = 4;

    /*********************************************************************************/

    public static String EXTRA_DEVICE_ADDRESS = "device_address";
    private TextView mTitle;
    private String deviceAddress = "";
    private TextView subTitle;
    ImageView backButton;
    ImageView imageView;
    ImageView imageviewMenu;
    private ProgressBar progressBar;

    public static ListView detailList;
    public static TableLayout table;
    public static TextView t;
    public static TextView text;
    public static TextView text1;
    public static TextView text2;
    public static TextView tv, tv1, tv2, tv3, tv4;
    public static TextView tv5;
    public static TextView tv6;
    public static TextView tv7;
    public static TextView tv8;
    public static TextView tv9;
    public static TextView tv10;
    public static TextView tv11;
    public static TextView tv12;
    public static TextView tv13;
    public static EditText etTicketNo;
    public static String strTicketNo;
    View view;
    Context context;
    ImageView btnSearch;
    public static Button btn1;
    public static Button btn2;
    public static Button btnPrint;
    public static ImageView btnPayNow;
    AppController appController;
    ApiController apiController;
    boolean isPrintHit = false;
    Button btn3;
    ListView lv;

    public boolean selectPrinter() {
        boolean b = false;
        try {
            if (ApplicationUtils.isHHU(context)) {
                Log.e("printingListSize09", printingList.size() + "");

                MyLogger.error("printingList", "" + printingList);
                if (!printingList.isEmpty()) {
                    b = true;
                    appController.ProcessPrinting(context, getActivity(), printingList);
                }
            } else {
                try {
                    b = true;
                    new printerConnect(getActivity()).execute();
                } catch (Exception e) {
                    Log.e("PrinterConnectException", e.getMessage());
                    Toast.makeText(getActivity(), e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        } catch (Exception e) {
            b = false;
            Toast.makeText(getActivity(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
        return b;
    }

//    public class depSlip extends AsyncTask<String, Void, String> {
//        Context context;
//
//        public depSlip(Context c) {
//            context = c;
//        }
//
//        @Override
//        protected String doInBackground(String... s) {
//            printingList = (apiController.DepositSlip(context, false, appController, getActivity()));
//            return "";
//        }
//
//        @Override
//        protected void onPostExecute(String s) {
//            if (!printingList.isEmpty()) {
//                selectPrinter();
//            } else {
//                Toast.makeText(context, "Issue 0 here", Toast.LENGTH_SHORT).show();
//            }
//            super.onPostExecute(s);
//        }
//    }


    public class DepSlip {
        private Context context;
        private ExecutorService executorService;
        private Handler mainHandler;
        private ProgressDialog progressDialog;

        public DepSlip(Context context) {
            this.context = context;
            this.executorService = Executors.newSingleThreadExecutor();
            this.mainHandler = new Handler(Looper.getMainLooper());
        }

        public void executeTask() {
            // Show ProgressDialog before starting the task
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    progressDialog = new ProgressDialog(context);
                    progressDialog.setMessage("Loading...");
                    progressDialog.setCancelable(false);
                    progressDialog.show();
                }
            });

            executorService.execute(new Runnable() {
                @Override
                public void run() {
                    // Background work (doInBackground equivalent)
                    Log.e("printingListSize09", printingList.size() + "");

                    printingList = apiController.DepositSlip(context, false, appController, getActivity());
                    Log.e("printingListSize09", printingList.size() + "");

                    // After background work (onPostExecute equivalent)
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            // Dismiss the progress dialog after work is done
                            if (progressDialog.isShowing()) {
                                progressDialog.dismiss();
                            }
                            Log.e("printingListSize09", printingList.size() + "");

                            if (!printingList.isEmpty()) {
                                selectPrinter();
                            } else {
                                Toast.makeText(context, "Issue 0 here", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                }
            });
        }
    }

//    public class DepSlip1 {
//        private Context context;
//        private ExecutorService executorService;
//        private Handler mainHandler;
//
//        public DepSlip1(Context context) {
//            this.context = context;
//            this.executorService = Executors.newSingleThreadExecutor(); // You can choose other Executors based on your needs
//            this.mainHandler = new Handler(Looper.getMainLooper());
//        }
//
//        public void executeTask() {
//            executorService.execute(new Runnable() {
//                @Override
//                public void run() {
//                    // Background work (doInBackground equivalent)
//                     printingList = apiController.DepositSlip(context, false, appController, getActivity());
//
//                    // After background work (onPostExecute equivalent)
//                    mainHandler.post(new Runnable() {
//                        @Override
//                        public void run() {
//                            if (!printingList.isEmpty()) {
//                                selectPrinter();
//                            } else {
//                                Toast.makeText(context, "Issue 0 here", Toast.LENGTH_SHORT).show();
//                            }
//                        }
//                    });
//                }
//            });
//        }
//    }

    public class AsyncTicketPayment extends AsyncTask<String, Void, String> {
        Context context;
        String strTicketNo;
//        ArrayList<PrintingObject> printingList = new ArrayList<>();

        public AsyncTicketPayment(Context c, String ticketNo) {
            context = c;
            strTicketNo = ticketNo;
        }

        @Override
        protected String doInBackground(String... s) {
            printingList = (apiController.ticketPaymentAsync(context, strTicketNo, getActivity()));
            return "";
        }

        @Override
        protected void onPostExecute(String s) {
            if (printingList.size() > 0) {
                selectPrinter();
            } else {
                Toast.makeText(context, "printingList is not filled", Toast.LENGTH_SHORT).show();
            }
            super.onPostExecute(s);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.frag_print, container, false);
        appController = new AppController();
        apiController = new ApiController();
        try {
            switch (screenName) {
                case Constants.offlinePrintChallan: {
                    view = inflater.inflate(R.layout.fragment_final, container, false);
                    MainActivity.isSubmitted = true;

                    lv = view.findViewById(R.id.list_review_challan_info);
                    subTitle = view.findViewById(R.id.sub_title);
                    subTitle.setText("e-Challan ID : " + ApiController.eTicketNo);
                    btn1 = view.findViewById(R.id.btn1);
                    btn2 = view.findViewById(R.id.btn002);
                    btn3 = view.findViewById(R.id.btn3);
                    Intent serviceIntent = new Intent(context, SmsSendingService.class);
                    if (!InternetCheck.isInternetAvailable(getActivity())) {
                        SP sp = new SP();
                        if (!sp.loadPreferences(getActivity(), "AllowOfflineSMS").isEmpty()) {
                            boolean isAllowed = Boolean.parseBoolean(sp.loadPreferences(getActivity(), "AllowOfflineSMS"));
                            if (isAllowed) {
                                context.startService(serviceIntent);
                            }
                        }
                    }

                    isPrintHit = false;

                    ReviewAdapter adapter = new ReviewAdapter(getActivity(), ListClass.violationsObjectsList);
                    lv.setAdapter(adapter);


                    btn1.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            isPrintHit = false;
                            appController.clearAndNavigate(getActivity());
                        }

                    });
                    btn2.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            isPrintHit = true;
                            printingList = (ListClass.printingListOffline);
                            SpannableStringBuilder builder4 = new SpannableStringBuilder();
                            for (PrintingObject item : printingList) {
                                builder4.append(item.getData() + "\n");
                                MyLogger.error("builder491 ", "" + item.getDeviceType());
                            }

                            MyLogger.error("builder4", "" + builder4);
//                        subTitle.setText(builder4);
                            selectPrinter();
                            context.stopService(serviceIntent);
                        }
                    });


                    btn3.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            isPrintHit = false;
                            if (InternetCheck.isInternetAvailable(context)) {
                                Log.e("eTicketNo", "" + ApiController.eTicketNo);

                                strTicketNo = ApiController.eTicketNo;
//                                new AsyncTicketPayment(context, strTicketNo).execute();
//                                printingList = (apiController.ticketPayment(context, ApiController.eTicketNo, getActivity(), appController, Constants.printGenerateChallan));
//                                selectPrinter();
                            } else {
                                Toast.makeText(context, "No Internet", Toast.LENGTH_LONG).show();
                            }
                            context.stopService(serviceIntent);

                        }
                    });


                    mTitle = view.findViewById(R.id.tv05);
                    tv2 = view.findViewById(R.id.txt_violator_name);
                    tv3 = view.findViewById(R.id.txt_violator_cnic);
                    tv4 = view.findViewById(R.id.txt_mobile);
                    tv5 = view.findViewById(R.id.txt_reg);
                    tv6 = view.findViewById(R.id.txt_zone);
                    tv7 = view.findViewById(R.id.txt_total_payable);
                    tv8 = view.findViewById(R.id.txt_documentType);
                    tv9 = view.findViewById(R.id.document_type);
                    lv = view.findViewById(R.id.list_review_challan_info);
                    backButton = view.findViewById(R.id.iv_back_icon);
                    imageviewMenu = view.findViewById(R.id.imageviewMenu);
                    backButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            appController.clearAndNavigate(getActivity());

                        }
                    });
                    imageviewMenu.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if (!MainActivity.drawer.isDrawerOpen(GravityCompat.END)) {
                                ((MainActivity) getActivity()).updateSwitch();
                                ((MainActivity) getActivity()).updateSwitch();
                                MainActivity.drawer.openDrawer(GravityCompat.END);
                            }

                        }
                    });

                    ListClass.violationsObjectsList.clear();
                    ListClass.violationsObjectsList.addAll(FragmentReviewChallan.list);
                    ReviewAdapter reviewAdapter = new ReviewAdapter(getActivity(), ListClass.violationsObjectsList);
                    lv.setAdapter(reviewAdapter);
                    int total = 0;
                    String violationCode = "";

                    for (int k = 0; k < ListClass.violationsObjectsList.size(); k++) {
                        total += Integer.parseInt(ListClass.violationsObjectsList.get(k).getViolationAmount());
                        if (violationCode != "") {
                            violationCode += ",";
                        }
                        violationCode += (ListClass.violationsObjectsList.get(k).getViolation_ID());
                        if (ListClass.violationsObjectsList.get(k).getSubViolation_ID() != 0) {

                            violationCode += ("." + ListClass.violationsObjectsList.get(k).getSubViolation_ID());
                        }
                    }
                    try {

                        tv2.setText(ListClass.fragment1.get(0).getStrName());
                        tv3.setText(ListClass.fragment1.get(0).getStrCNIC());
                        tv4.setText(ListClass.fragment1.get(0).getStrMobile());
                        tv5.setText(ListClass.fragment2.get(0).getVehicleNo());
                        tv6.setText("");

                        tv7.setText(FragmentReviewChallan.total + "");

                        tv8.setText(ListClass.fragment2.get(0).getDocumentType());

                        if (ListClass.fragment2.get(0).getTicketActionID() == 1) {
                            tv8.setVisibility(View.GONE);
                            tv9.setVisibility(View.GONE);
                        } else if (ListClass.fragment2.get(0).getTicketActionID() == 2) {
                            tv9.setText("Document Name: ");
                        } else if (ListClass.fragment2.get(0).getTicketActionID() == 3) {
                            tv8.setText(ListClass.fragment2.get(0).getTerminalName());
                            tv9.setText("Terminal Name: ");
                        }

//
                        if (ListClass.fragment2.get(0).getTicketActionID() == 2) {
                            btn3.setVisibility(View.VISIBLE);

                        } else {
                            btn3.setVisibility(View.GONE);
                        }
                        boolean b = appController.isOfflineMode(getActivity());

                        if (b) {
                            btn3.setVisibility(View.GONE);
                        }

                        btn3.setVisibility(View.GONE);

                    } catch (Exception e) {
                        MyLogger.error("", e.getMessage());

                    }
                }
                break;
                case Constants.printGenerateChallan: {
                    view = inflater.inflate(R.layout.fragment_final, container, false);
                    MainActivity.isSubmitted = true;

                    lv = view.findViewById(R.id.list_review_challan_info);
                    subTitle = view.findViewById(R.id.sub_title);
                    subTitle.setText("e-Challan ID : " + ApiController.eTicketNo);
                    btn1 = view.findViewById(R.id.btn1);
                    btn2 = view.findViewById(R.id.btn002);
                    btn3 = view.findViewById(R.id.btn3);
                    isPrintHit = false;


                    ReviewAdapter adapter = new ReviewAdapter(getActivity(), ListClass.violationsObjectsList);
                    lv.setAdapter(adapter);


                    btn1.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            isPrintHit = false;
                            appController.clearAndNavigate(getActivity());

                        }

                    });
                    btn2.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            isPrintHit = true;
//                        printingList.clear();
                            printingList = (ListClass.printingListPrintOnly);
                            SpannableStringBuilder builder4 = new SpannableStringBuilder();

                            for (PrintingObject item : printingList) {
                                builder4.append(item.getData() + "\n");
                            }

//                        subTitle.setText(builder4);
//
//                            try {
//                                new printerConnect(getActivity()).execute();
//                            } catch (Exception e) {
//                                Toast.makeText(getActivity(), "" + e.getMessage(), Toast.LENGTH_LONG).show();
//                            }

                            selectPrinter();

                        }
                    });
                    btn3.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            isPrintHit = false;


                            if (InternetCheck.isInternetAvailable(context)) {
                                strTicketNo = ApiController.eTicketNo;
                                new AsyncTicketPayment(context, strTicketNo).execute();

//                                Log.e("eTicketNo-1", "" + ApiController.eTicketNo);
//
//                                for (PrintingObject printingObject : printingList) {
//                                    Log.e("data00009999", "before: " + printingObject.getData());
//                                }
//
////                                printingList = apiController.ticketPayment(context, ApiController.eTicketNo, getActivity(), appController, Constants.printGenerateChallan);
//
//                                // Polling loop to wait for printingList to be populated
//                                int attempts = 0;
//                                int maxAttempts = 20; // Limit to avoid infinite loop
//                                long sleepDuration = 2000; // Sleep for 500ms between checks
//                                printingList = apiController.ticketPayment(context, ApiController.eTicketNo, getActivity(), appController, Constants.printGenerateChallan);
//                                Log.e("data00009999", "Initial printingList: " + new Gson().toJson(printingList));
//// ... polling loop ...
//                                try { Thread.sleep(sleepDuration);
//                                } catch (InterruptedException e) {
//                                    Log.e("data00009999", "Sleep interrupted: " + e.getMessage());
//                                    Thread.currentThread().interrupt(); // Restore interrupted status
////                                    break;
//                                }// Pause execution
//
//                                while ((printingList == null || printingList.isEmpty()) && attempts < maxAttempts) {
//                                        attempts++;
//                                }
//
//                                if (printingList != null && !printingList.isEmpty()) {
//                                    for (PrintingObject printingObject : printingList) {
//                                        Log.e("data00009999", "After: " + printingObject.getData());
//                                    }
//                                    selectPrinter();
//                                } else {
//                                    Log.e("data00009999", "Error: printingList is still null or empty after " + maxAttempts + " attempts");
//                                }
//                                Log.e("data00009999", "Final printingList: " + new Gson().toJson(printingList));

                            } else {
                                Toast.makeText(context, "No Internet", Toast.LENGTH_LONG).show();
                            }

                            //call api here
//                            if (InternetCheck.isInternetAvailable(context)) {
//                                Log.e("eTicketNo-1",""+ApiController.eTicketNo);
//
//                                for (PrintingObject printingObject : printingList) {
//                                    Log.e("data00009999","before: "+printingObject.getData());
//                                }
//
//
////                            printingList.clear();
//                                printingList = (apiController.ticketPayment(context, ApiController.eTicketNo, getActivity(), appController, Constants.printGenerateChallan));
//
//
//
//                                if (printingList != null && !printingList.isEmpty()) {
//                                    for (PrintingObject printingObject : printingList) {
//                                        Log.e("data00009999", "After: " + printingObject.getData());
//                                    }
//                                    selectPrinter();
//                                } else {
//                                    Log.e("data00009999", "Error: printingList is null or empty");
//                                }
//
//
//
//
//
////                                Log.e("ticketPaymentResult", "List size: " + (printingList != null ? printingList.size() : "null"));
////
////                                for (PrintingObject printingObject : printingList) {
////                                    Log.e("data00009999","After: "+printingObject.getData());
////                                }
////                                selectPrinter();
//  } else {
//                                Toast.makeText(context, "No Internet", Toast.LENGTH_LONG).show();
//                            }


                        }
                    });


                    mTitle = view.findViewById(R.id.tv05);
                    tv2 = view.findViewById(R.id.txt_violator_name);
                    tv3 = view.findViewById(R.id.txt_violator_cnic);
                    tv4 = view.findViewById(R.id.txt_mobile);
                    tv5 = view.findViewById(R.id.txt_reg);
                    tv6 = view.findViewById(R.id.txt_zone);
                    tv7 = view.findViewById(R.id.txt_total_payable);
                    tv8 = view.findViewById(R.id.txt_documentType);
                    tv9 = view.findViewById(R.id.document_type);
                    lv = view.findViewById(R.id.list_review_challan_info);
                    backButton = view.findViewById(R.id.iv_back_icon);
                    imageviewMenu = view.findViewById(R.id.imageviewMenu);
                    backButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            appController.clearAndNavigate(getActivity());

                        }
                    });
                    imageviewMenu.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if (!MainActivity.drawer.isDrawerOpen(GravityCompat.END)) {
                                ((MainActivity) getActivity()).updateSwitch();

                                MainActivity.drawer.openDrawer(GravityCompat.END);
                            }

                        }
                    });

                    ListClass.violationsObjectsList.clear();
                    ListClass.violationsObjectsList.addAll(FragmentReviewChallan.list);
                    ReviewAdapter reviewAdapter = new ReviewAdapter(getActivity(), ListClass.violationsObjectsList);
                    lv.setAdapter(reviewAdapter);
                    int total = 0;
                    String violationCode = "";

                    for (int k = 0; k < ListClass.violationsObjectsList.size(); k++) {
                        total += Integer.parseInt(ListClass.violationsObjectsList.get(k).getViolationAmount());
                        if (violationCode != "") {
                            violationCode += ",";
                        }
                        violationCode += (ListClass.violationsObjectsList.get(k).getViolation_ID());
                        if (ListClass.violationsObjectsList.get(k).getSubViolation_ID() != 0) {

                            violationCode += ("." + ListClass.violationsObjectsList.get(k).getSubViolation_ID());
                        }
                    }
                    try {

                        tv2.setText(ListClass.fragment1.get(0).getStrName());
                        tv3.setText(ListClass.fragment1.get(0).getStrCNIC());
                        tv4.setText(ListClass.fragment1.get(0).getStrMobile());
                        tv5.setText(ListClass.fragment2.get(0).getVehicleNo());
                        tv6.setText("");

                        tv7.setText(FragmentReviewChallan.total + "");

                        tv8.setText(ListClass.fragment2.get(0).getDocumentType());

                        if (ListClass.fragment2.get(0).getTicketActionID() == 1) {
                            tv8.setVisibility(View.GONE);
                            tv9.setVisibility(View.GONE);
                        } else if (ListClass.fragment2.get(0).getTicketActionID() == 2) {
                            tv9.setText("Document Name: ");
                        } else if (ListClass.fragment2.get(0).getTicketActionID() == 3) {
                            tv8.setText(ListClass.fragment2.get(0).getTerminalName());
                            tv9.setText("Terminal Name: ");
                        }


                        if (ListClass.fragment2.get(0).getTicketActionID() == 2) {
                            btn3.setVisibility(View.VISIBLE);
                        } else {
                            btn3.setVisibility(View.GONE);
                        }
                        boolean b = appController.isOfflineMode(getActivity());

                        if (b) {
                            btn3.setVisibility(View.GONE);
                        }

                        btn3.setVisibility(View.GONE);

                    } catch (Exception e) {
                        MyLogger.error("", e.getMessage());

                    }
                }
                break;
                case Constants.printPayNow: {
                    view = inflater.inflate(R.layout.fragment_fragment_payment_js, container, false);

                    table = view.findViewById(R.id.table);
                    text1 = view.findViewById(R.id.txt_SargentName3431);
                    text = view.findViewById(R.id.txt_status_payment);
                    text2 = view.findViewById(R.id.txt_handoverstatus);
                    tv1 = view.findViewById(R.id.txt_SargentName343);
                    tv2 = view.findViewById(R.id.txt_ViolatorName);
                    tv3 = view.findViewById(R.id.txt_ViolatorMobile);
                    tv4 = view.findViewById(R.id.txt_RegNo343);
                    tv5 = view.findViewById(R.id.amount353);
                    tv6 = view.findViewById(R.id.txt_DocNo343);
                    tv7 = view.findViewById(R.id.txt_DocType343);
                    tv8 = view.findViewById(R.id.txt_pStation3434);
                    tv9 = view.findViewById(R.id.txt_hnd_V);
                    tv10 = view.findViewById(R.id.datee);
                    tv11 = view.findViewById(R.id.DocNo343);
                    tv12 = view.findViewById(R.id.DocType343);
                    tv13 = view.findViewById(R.id.docStatus);
                    etTicketNo = view.findViewById(R.id.eticketSearch);

                    btnSearch = view.findViewById(R.id.btn);
                    btnPayNow = view.findViewById(R.id.btnPayNow);

                    mTitle = view.findViewById(R.id.title);
                    MainActivity.isSubmitted = false;
                    printDirect = false;

                    backButton = view.findViewById(R.id.iv_back_icon);
                    imageviewMenu = view.findViewById(R.id.imageviewMenu);
                    backButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            getActivity().getSupportFragmentManager().popBackStack();

                        }
                    });
                    imageviewMenu.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if (!MainActivity.drawer.isDrawerOpen(GravityCompat.END)) {
                                ((MainActivity) getActivity()).updateSwitch();
                                MainActivity.drawer.openDrawer(GravityCompat.END);
                            }

                        }
                    });

                    table.setVisibility(View.GONE);
                    btnPayNow.setVisibility(View.GONE);

                    btnSearch.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            String ticketNo = etTicketNo.getText().toString();
                            Total = 0;
                            if (ticketNo.isEmpty()) {
                                Toast.makeText(getActivity(), "Enter Ticket No", Toast.LENGTH_LONG).show();
                            } else {
                                SP sp = new SP();
                                if (InternetCheck.isInternetAvailable(context)) {
                                    apiController.ticketDetails(context, ticketNo, getActivity(), appController);
                                } else {
                                    ArrayList<OfflineModel> getData = new DBHelper(getActivity()).getOfflineData(ticketNo);
                                    if (getData.size() > 0) {
                                        RequestObjectTicketIssuance c = new Gson().fromJson(getData.get(0).getOfflineDataArray(), RequestObjectTicketIssuance.class);
                                        TOName = "";
                                        OffenderName = c.getTicketObject().get(0).OffenderName;
                                        MobileNumber = c.getTicketObject().get(0).MobileNumber;
                                        VehicleNumber = c.getTicketObject().get(0).VehicleNumber;
                                        DocumentNumber = c.getTicketObject().get(0).DocumentNumber;
                                        TerminalName = c.getTicketObject().get(0).TerminalName;
                                        LicenseNo = c.getTicketObject().get(0).LicenseNo;
                                        DocumentName = c.getTicketObject().get(0).DocumentName;
                                        POSIssuanceDateTime = c.getTicketObject().get(0).POSIssuanceDateTime;

                                        DocumentType_ID = c.getTicketObject().get(0).DocumentType_ID;
                                        DistrictTerminal_ID = c.getTicketObject().get(0).DistrictTerminal_ID;
                                        VehicleDistrict_ID = c.getTicketObject().get(0).VehicleDistrict_ID;
                                        VehicleType_ID = c.getTicketObject().get(0).VehicleType_ID;
                                        VehicleCategory_ID = c.getTicketObject().get(0).VehicleCategory_ID;
                                        DutyPoint_ID = c.getTicketObject().get(0).DutyPoint_ID;
                                        District_ID = c.getTicketObject().get(0).District_ID;
                                        documentCellId = c.getTicketObject().get(0).DocumentCell_ID;
                                        boxId = c.getTicketObject().get(0).Box_ID;

                                        DistrictName = "";
                                        for (int k = 0; k < c.getTicketViolationsObject().size(); k++) {
                                            MyLogger.error("AMount ", c.getTicketViolationsObject().get(k).getViolationAmount());
                                            Total += Integer.parseInt(c.getTicketViolationsObject().get(k).getViolationAmount());
                                        }

                                        TicketActionID = c.getTicketObject().get(0).TicketAction_ID;
                                        OffenderType_ID = c.getTicketObject().get(0).OffenderType_ID;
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
                                            IsPayable = 0;
                                            ticketStatus = Constants.ticketStatusPaid;
                                            DocStatus = Constants.DocStatusHandOver;
                                            InfoColor = "green";
                                            InfoMessage = "";
                                        }

                                        if (TicketActionID == 2) {
                                            FragmentPrint.tv11.setVisibility(View.VISIBLE);
                                            FragmentPrint.tv12.setVisibility(View.VISIBLE);
                                            FragmentPrint.tv6.setVisibility(View.VISIBLE);
                                            FragmentPrint.tv7.setVisibility(View.VISIBLE);
                                            FragmentPrint.tv6.setText(DocumentNumber);
                                            FragmentPrint.tv7.setText(DocumentName);
                                            FragmentPrint.tv13.setText("Doc Status");
                                            IsPayable = 1;
                                            ticketStatus = Constants.ticketStatusUnPaid;
                                            DocStatus = Constants.DocStatusDocTaken;

                                            InfoColor = "red";
                                            InfoMessage = "";
                                        }


                                        if (TicketActionID == 3) {
//                                            String TerminalName = tableObject.get("TerminalName").getAsString();
                                            FragmentPrint.tv7.setText("");
                                            FragmentPrint.tv11.setVisibility(View.VISIBLE);
                                            FragmentPrint.tv12.setVisibility(View.GONE);
                                            FragmentPrint.tv6.setVisibility(View.VISIBLE);
                                            FragmentPrint.tv7.setVisibility(View.GONE);
                                            FragmentPrint.tv6.setText(TerminalName);
                                            FragmentPrint.tv11.setText("Terminal");
                                            FragmentPrint.tv13.setText("Vehicle Status");
                                            IsPayable = 0;
                                            ticketStatus = Constants.ticketStatusUnPaid;
                                            DocStatus = "";
                                            InfoColor = "red";
                                            InfoMessage = "Vehicle Impounded.";

                                            FragmentPrint.text2.setText(InfoMessage);
                                        }

                                        if (InfoColor.trim().equals("green")) {
                                            FragmentPrint.text2.setText(InfoMessage);
                                            FragmentPrint.text2.setTextColor(getActivity().getColor(R.color.Green));
                                            FragmentPrint.text.setTextColor(getActivity().getColor(R.color.Green));
                                        }
                                        if (InfoColor.trim().equals("red")) {
                                            FragmentPrint.text2.setText(InfoMessage);
                                            FragmentPrint.text2.setTextColor(getActivity().getColor(R.color.red));
                                            FragmentPrint.text.setTextColor(getActivity().getColor(R.color.red));
                                        }

                                        try {
                                            String AuthUserArray = sp.loadPreferences(getActivity(), "AuthUserArray");
                                            try {
                                                JSONArray jsonArray = new JSONArray(AuthUserArray);
                                                JSONObject tableObject = jsonArray.getJSONObject(0);
                                                TOName = tableObject.getString("TOName");
                                                DistrictName = tableObject.getString("DistrictName");
                                            } catch (JSONException e) {
                                                TOName = "";
                                                e.printStackTrace();
                                                MyLogger.error("", e.getMessage());
                                            }
                                            MainActivity.toName.setText(TOName);
                                        } catch (Exception e) {

                                        }


                                        FragmentPrint.text.setText(ticketStatus);
                                        FragmentPrint.text2.setText(DocStatus);
                                        FragmentPrint.tv1.setText(TOName);

                                        FragmentPrint.tv2.setText(OffenderName);
                                        FragmentPrint.tv3.setText(MobileNumber);
                                        FragmentPrint.tv4.setText(VehicleNumber);
                                        FragmentPrint.tv5.setText(Total + "");
                                        FragmentPrint.tv8.setText(DistrictName);
                                        FragmentPrint.tv9.setText(LicenseNo);
                                        FragmentPrint.tv10.setText(POSIssuanceDateTime);
                                        FragmentPrint.text1.setText(ticketNo);

                                        if (IsPayable == 1) {
                                            FragmentPrint.btnPayNow.setVisibility(View.VISIBLE);
                                        } else {
                                            FragmentPrint.btnPayNow.setVisibility(View.GONE);
                                        }

                                        boolean b = appController.isOfflineMode(getActivity());

                                        if (b) {
                                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

                                            Date date = null;
                                            try {
                                                date = sdf.parse(POSIssuanceDateTime);
                                            } catch (ParseException e) {
                                                throw new RuntimeException(e);
                                            }

                                            String payNowMinutes = sp.loadPreferences(getActivity(), "payNowMinutes");

                                            Calendar calendar = Calendar.getInstance();
                                            calendar.setTime(date);
                                            calendar.add(Calendar.MINUTE, Integer.parseInt(payNowMinutes));

                                            String result = sdf.format(calendar.getTime());
                                            System.out.println("Original111: " + POSIssuanceDateTime);
                                            System.out.println("Updated11111: " + result);

                                            Date now = new Date();
                                            Date updatedDate = calendar.getTime();
                                            System.out.println("Original: " + POSIssuanceDateTime);
                                            System.out.println("Updated (+15 min): " + sdf.format(updatedDate));
                                            System.out.println("Current: " + sdf.format(now));
                                            if (now.after(updatedDate)) {
                                                btnPayNow.setVisibility(View.GONE);
                                            } else {
                                                if (IsPayable == 1) {
                                                    FragmentPrint.btnPayNow.setVisibility(View.VISIBLE);
                                                } else {
                                                    FragmentPrint.btnPayNow.setVisibility(View.GONE);
                                                }
                                            }
                                        }


                                        View view1 = getActivity().getCurrentFocus();
                                        if (view1 != null) {
                                            InputMethodManager imm = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
                                            imm.hideSoftInputFromWindow(view1.getWindowToken(), 0);
                                        }
                                    } else {
                                        Toast.makeText(getActivity(), "No Record Found", Toast.LENGTH_SHORT).show();
                                    }
                                }


                            }
                        }
                    });

                    btnPayNow.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Date date = new Date(); // get the current date
                            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss"); // specify the date format you want
                            String dateString = dateFormat.format(date); // convert the date to a string in the specified format
                            MyLogger.error("date", dateString);

                            {
                                if (InternetCheck.isInternetAvailable(context)) {
                                    if (ApiController.TO_ID == ApiController.LoggedInTO_ID) {
                                        MyLogger.error("printingBtnPayNow", printingList.size() + "");
                                        new AsyncTicketPayment(context, strTicketNo).execute();
//                                        printingList = (apiController.ticketPaymentAsync(context, strTicketNo, getActivity(), appController, Constants.printPayNow));
//                                        printingList = (apiController.ticketPayment(context, strTicketNo, getActivity(), appController, Constants.printPayNow));
//                                        printingList = (ListClass.printingList0);
//                                        MyLogger.error("printingBtnPayNow2", printingList.size() + "");
//                                        if (!strTicketNo.isEmpty()) {
//                                            selectPrinter();
//                                        }
                                    } else {
                                        Toast.makeText(getActivity(), "You Can Only Pay Your Own Ticket", Toast.LENGTH_LONG).show();
                                    }
                                } else {
                                    boolean isUpdated = new DBHelper(getActivity()).updateJsonObject(context, strTicketNo);
                                    if (isUpdated) {
                                        try {
                                            {
                                                FragmentPrint.btnPayNow.setVisibility(View.GONE);
                                                ArrayList<OfflineModel> getData = new DBHelper(getActivity()).getOfflineData(strTicketNo);
                                                if (getData.size() > 0) {
                                                    RequestObjectTicketIssuance c = new Gson().fromJson(getData.get(0).getOfflineDataArray(), RequestObjectTicketIssuance.class);
                                                    TOName = "";
                                                    int TicketActionID = c.getTicketObject().get(0).TicketAction_ID;
                                                    TicketNo = c.getTicketObject().get(0).TicketNo;
                                                    OffenderName = c.getTicketObject().get(0).OffenderName;
                                                    MobileNumber = c.getTicketObject().get(0).MobileNumber;
                                                    VehicleNumber = c.getTicketObject().get(0).VehicleNumber;

                                                    if (TicketActionID == 1) {
                                                        FragmentPrint.tv6.setVisibility(View.GONE);
                                                        FragmentPrint.tv7.setVisibility(View.GONE);
                                                        FragmentPrint.tv11.setVisibility(View.GONE);
                                                        FragmentPrint.tv12.setVisibility(View.GONE);
                                                        FragmentPrint.tv13.setText("Doc Status");
                                                        IsPayable = 0;
                                                        ticketStatus = Constants.ticketStatusPaid;
                                                        DocStatus = Constants.DocStatusHandOver;
                                                        InfoColor = "green";
                                                        InfoMessage = "";

                                                        FragmentPrint.text.setText(ticketStatus);

                                                        if (InfoColor.trim().equals("green")) {
                                                            FragmentPrint.text2.setText(InfoMessage);
                                                            FragmentPrint.text2.setTextColor(getActivity().getColor(R.color.Green));
                                                            FragmentPrint.text.setTextColor(getActivity().getColor(R.color.Green));
                                                        }
                                                        if (InfoColor.trim().equals("red")) {
                                                            FragmentPrint.text2.setText(InfoMessage);
                                                            FragmentPrint.text2.setTextColor(getActivity().getColor(R.color.red));
                                                            FragmentPrint.text.setTextColor(getActivity().getColor(R.color.red));
                                                        }

                                                    }
                                                }

                                                String receiptDataOffline = new SP().loadPreferences(context, Constants.cashPaid);
                                                JSONArray jsonArray = new JSONArray(receiptDataOffline);
                                                // Iterate over the elements
                                                ListClass.printingListOffline.clear();
//                                           eTicketNo = ticketNo;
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
                                                    String AuthUserArray = new SP().loadPreferences(context, "AuthUserArray");
                                                    int _TO_ID_ = 0;
                                                    String posUserId = "";
                                                    String _TOName_ = "";
                                                    String DistrictName = "";

                                                    String _VehicleNumber_ = "";
                                                    String _OffenderName_ = "";
                                                    String _ServiceCharges_ = "17";
                                                    try {
                                                        JSONArray jsonArray1 = new JSONArray(AuthUserArray);

                                                        JSONObject tableObject = jsonArray1.getJSONObject(0);
                                                        _TO_ID_ = tableObject.getInt("TOID");
                                                        _TOName_ = tableObject.getString("TOName");
                                                        posUserId = tableObject.getString("POSUserID");

                                                        DistrictName = tableObject.getString("DistrictName");

//
                                                    } catch (JSONException e) {
                                                        e.printStackTrace();
                                                    }
                                                    String violationCode = "";

                                                    for (int k = 0; k < ListClass.violationsObjectsList.size(); k++) {
//                                                        total += Integer.parseInt(ListClass.violationsObjectsList.get(k).getViolationAmount());
                                                        if (violationCode != "") {
                                                            violationCode += ",";
                                                        }
                                                        violationCode += (ListClass.violationsObjectsList.get(k).getViolation_ID());
                                                        if (ListClass.violationsObjectsList.get(k).getSubViolation_ID() != 0) {
                                                            violationCode += ("." + ListClass.violationsObjectsList.get(k).getSubViolation_ID());
                                                        }
                                                    }
                                                    t = Total + Integer.parseInt(_ServiceCharges_);
                                                    String data = "";
                                                    if (dataType == 2) {
                                                        data = jsonObject.getString("Data")
                                                                .replace("_DistrictName_", DistrictName)
                                                                .replace("_TicketNo_", TicketNo)
                                                                .replace("_OffenderName_", OffenderName)
                                                                .replace("_VehicleNumber_", VehicleNumber)
                                                                .replace("_ViolationsCodes_", getData.get(0).getViolationCodes())
                                                                .replace("_TicketAmount_", Total + "")
                                                                .replace("_ServiceCharges_", _ServiceCharges_)
                                                                .replace("_TOName_", _TOName_)
                                                                .replace("_UserID_", posUserId)
                                                                .replace("_TotalAmount_", t + "")
                                                                .replace("_TempPaid_", "1")
                                                                .replace("_DocumentNumber_", DocumentNumber)

                                                                .replace("_POSIssuanceDateTime_", getData.get(0).getOfflineDataArrayDateTime())
                                                                .replace("_TO_ID_", String.valueOf(_TO_ID_))
                                                                .replace("_DutyPoint_ID_", String.valueOf(DutyPoint_ID))
                                                                .replace("_District_ID_", String.valueOf(District_ID))
                                                                .replace("_TicketAction_ID_", TicketActionID + "")
                                                                .replace("_DocumentCell_ID_", String.valueOf(documentCellId))
                                                                .replace("_Box_ID_", String.valueOf(boxId))
                                                                .replace("_DocumentType_ID_", String.valueOf(DocumentType_ID))
                                                                .replace("_VehicleType_ID_", String.valueOf(VehicleType_ID))
                                                                .replace("_VehicleCategory_ID_", String.valueOf(VehicleCategory_ID))
                                                                .replace("_OffenderType_ID_", String.valueOf(OffenderType_ID))
                                                                .replace("_ApplicationVersion_", String.valueOf(Constants.APPLICATION_VERSION))
                                                                .replace("_ApplicationName_", context.getString(R.string.app_name))
                                                                .replace("_LicenseNo_", LicenseNo)
                                                                .replace("_DistrictTerminal_ID_", String.valueOf(DistrictTerminal_ID))
                                                                .replace("_VehicleDistrict_ID_", String.valueOf(VehicleDistrict_ID))
                                                                .replace("_Date_", dateString) + ContactsAdapter.QrCode;

                                                    } else {
                                                        data = jsonObject.getString("Data")
                                                                .replace("_DistrictName_", DistrictName)
                                                                .replace("_TicketNo_", TicketNo)
                                                                .replace("_OffenderName_", OffenderName)
                                                                .replace("_VehicleNumber_", VehicleNumber)
                                                                .replace("_ViolationsCodes_", getData.get(0).getViolationCodes())
                                                                .replace("_TicketAmount_", Total + "")
                                                                .replace("_ServiceCharges_", _ServiceCharges_)
                                                                .replace("_TOName_", _TOName_)
                                                                .replace("_UserID_", posUserId)
                                                                .replace("_TotalAmount_", t + "")
                                                                .replace("_TempPaid_", "1")
                                                                .replace("_DocumentNumber_", DocumentNumber)

                                                                .replace("_POSIssuanceDateTime_", getData.get(0).getOfflineDataArrayDateTime())
                                                                .replace("_TO_ID_", String.valueOf(_TO_ID_))
                                                                .replace("_DutyPoint_ID_", String.valueOf(DutyPoint_ID))
                                                                .replace("_District_ID_", String.valueOf(District_ID))
                                                                .replace("_TicketAction_ID_", TicketActionID + "")
                                                                .replace("_DocumentCell_ID_", String.valueOf(documentCellId))
                                                                .replace("_Box_ID_", String.valueOf(boxId))
                                                                .replace("_DocumentType_ID_", String.valueOf(DocumentType_ID))
                                                                .replace("_VehicleType_ID_", String.valueOf(VehicleType_ID))
                                                                .replace("_VehicleCategory_ID_", String.valueOf(VehicleCategory_ID))
                                                                .replace("_OffenderType_ID_", String.valueOf(OffenderType_ID))
                                                                .replace("_ApplicationVersion_", String.valueOf(Constants.APPLICATION_VERSION))
                                                                .replace("_ApplicationName_", context.getString(R.string.app_name))
                                                                .replace("_LicenseNo_", LicenseNo)
                                                                .replace("_DistrictTerminal_ID_", String.valueOf(DistrictTerminal_ID))
                                                                .replace("_VehicleDistrict_ID_", String.valueOf(VehicleDistrict_ID))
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
                                                printingList = ListClass.printingListOffline;
                                            }
                                        } catch (JSONException e) {
                                            Toast.makeText(context, "Exception : " + e.getMessage(), Toast.LENGTH_LONG).show();
                                            MyLogger.error(TAG, "Exception: " + e.getMessage());
                                        }

                                        selectPrinter();

//                                        try {
//                                            new printerConnect(getActivity()).execute();
//                                        } catch (Exception e) {
//                                            Toast.makeText(getActivity(), "" + e.getMessage(), Toast.LENGTH_LONG).show();
//                                        }
                                    }
                                    View view1 = getActivity().getCurrentFocus();
                                    if (view1 != null) {
                                        InputMethodManager imm = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
                                        imm.hideSoftInputFromWindow(view1.getWindowToken(), 0);
                                    }
//                                    Toast.makeText(context, "No Internet", Toast.LENGTH_LONG).show();
                                }


                            }
                        }
                    });


                }
                break;
                case Constants.printTodaySummary: {
                    view = inflater.inflate(R.layout.frag_print, container, false);
                    mTitle = view.findViewById(R.id.title);

                    subTitle = view.findViewById(R.id.tv05);
                    MainActivity.isSubmitted = false;

                    printDirect = false;
//                printingList.clear();
                    printingList = (ListClass.printingListRePrint);

                    SpannableStringBuilder builder3 = new SpannableStringBuilder();

                    for (PrintingObject item : printingList) {
                        builder3.append(item.getData() + "\n");
                    }

                    subTitle.setText(builder3);
//                    subTitle.setText(printingList.get());

                    btn1 = view.findViewById(R.id.btn1);
                    btn2 = view.findViewById(R.id.btn2);


                    btn1.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            appController.clearAndNavigate(getActivity());
                        }

                    });
                    btn2.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            DBHelper dbHelper = new DBHelper(context);
                            boolean b = selectPrinter();
                            if (b) {
                                if (dbHelper.getNoOfRows6() > 0) {
                                    boolean isUpdated = new DBHelper(getActivity()).updateJsonObjectIsReprint(context, FragmentDetailSummary.ticketNo);
//                                    boolean isUpdated = new DBHelper(getActivity()).updateJsonObjectIsReprint(context, FragmentDetailSummary.TicketNo);
                                    Log.e("isUpdatedisUpdated", "" + isUpdated);
                                }
//                                Log.e("Tick00122", FragmentDetailSummary.ticketNo);


                                if (InternetCheck.isInternetAvailable(context)) {
                                    Log.e("", "" + FragmentDetailSummary.ticketNo);
                                    if (FragmentDetailSummary.ticketNo == null) {
                                        Toast.makeText(getActivity(), "Invalid Ticket No", Toast.LENGTH_LONG).show();

                                    } else {
                                        new ApiController().rePrintCount(context, getActivity(), FragmentDetailSummary.ticketNo);

                                    }
                                } else {
                                    Toast.makeText(getActivity(), "No Internet", Toast.LENGTH_LONG).show();
                                }
                            }
                        }
                    });
                    backButton = view.findViewById(R.id.iv_back_icon);
                    imageviewMenu = view.findViewById(R.id.imageviewMenu);
                    backButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            getActivity().getSupportFragmentManager().popBackStack();

                        }
                    });
                    imageviewMenu.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if (!MainActivity.drawer.isDrawerOpen(GravityCompat.END)) {
                                ((MainActivity) getActivity()).updateSwitch();
                                MainActivity.drawer.openDrawer(GravityCompat.END);
                            }

                        }
                    });

                }
                break;

                case Constants.printOfflineQR: {

                    view = inflater.inflate(R.layout.frag_print, container, false);
                    imageView = view.findViewById(R.id.imageView3);
                    mTitle = view.findViewById(R.id.title);
                    subTitle = view.findViewById(R.id.tv05);
                    MainActivity.isSubmitted = false;
                    printDirect = false;

                    String getTicket = ListClass.depositSlipList.get(FragmentOfflineChallan.lineNo).getTicketNo() + "";
                    String printData = ListClass.depositSlipList.get(FragmentOfflineChallan.lineNo).getOfflineChallan();
                    String POSIssuanceDateTime = "";
                    String TicketNo = "";
                    String OffenderName = "";
                    String VehicleNumber = "";
                    String DocumentNumber = "";
                    String LicenseNo = "";
                    int TO_ID = 0;
                    int TicketAction_ID = 0;
                    int DocumentType_ID = 0;
                    int VehicleType_ID = 0;
                    int VehicleCategory_ID = 0;
                    int OffenderType_ID = 0;
                    int VehicleDistrict_ID = 0;
                    int DistrictTerminal_ID = 0;
                    String ApplicationVersion = String.valueOf(Constants.APPLICATION_VERSION);
                    String violationMapping_ID = "";
                    String TicketAmount = "";
                    String TempPaid = "";


                    try {
                        JSONObject offlineDataObject = new JSONObject(printData);

                        JSONArray TicketObjectArray = offlineDataObject.getJSONArray("TicketObject");


                        for (int l = 0; l < TicketObjectArray.length(); l++) {
                            TicketObject c = new Gson().fromJson(TicketObjectArray.get(l).toString(), TicketObject.class);
                            POSIssuanceDateTime = c.POSIssuanceDateTime;
                            TicketNo = c.TicketNo;
                            TO_ID = c.TO_ID;
                            TicketAction_ID = c.TicketAction_ID;
                            DocumentType_ID = c.DocumentType_ID;
                            VehicleType_ID = c.VehicleType_ID;
                            VehicleCategory_ID = c.VehicleCategory_ID;
                            OffenderType_ID = c.OffenderType_ID;
                            OffenderName = c.OffenderName;
                            VehicleNumber = c.VehicleNumber;
                            DocumentNumber = c.DocumentNumber;
                            VehicleDistrict_ID = c.VehicleDistrict_ID;
                            DistrictTerminal_ID = c.DistrictTerminal_ID;
                            LicenseNo = c.LicenseNo;
                            if (TicketAction_ID == Constants.PAID) {
                                TempPaid = "1";
                            }
                            if (TicketAction_ID == Constants.UNPAID) {
                                TempPaid = "0";
                            }
                            if (TicketAction_ID == Constants.ImPound) {
                                TempPaid = "0";
                            }
//                            ListClass.ticketObjectListOffline.add(c);
                        }
                        JSONArray TicketViolationsObjectArray = offlineDataObject.getJSONArray("TicketViolationsObject");
                        int Total = 0;
                        String ticketNo = "";


                        for (int l = 0; l < TicketViolationsObjectArray.length(); l++) {
                            TicketViolationsObject d = new Gson().fromJson(TicketViolationsObjectArray.get(l).toString(), TicketViolationsObject.class);
                            violationMapping_ID += d.getViolationMapping_ID() + "|";

                            MyLogger.error("TicketNo 1234: ", d.getViolationAmount());
                            MyLogger.error("TicketNo 1234: ", "" + d.getTicketNo());
                            MyLogger.error("TicketNo 1234: ", violationMapping_ID);

                            Total += Integer.parseInt(d.getViolationAmount());
//                            ListClass.violationsObjectsListOffline.add(d);
                            ticketNo = String.valueOf(d.getTicketNo());


                        }
                        TicketAmount = Total + "";
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    String tilt = "`";
                    String offlineTicketQrCode = POSIssuanceDateTime + tilt + TicketNo + tilt + TO_ID + tilt + TicketAction_ID + tilt + DocumentType_ID + tilt + VehicleType_ID + tilt + VehicleCategory_ID + tilt +
                            OffenderType_ID + tilt + OffenderName + tilt + VehicleNumber + tilt + DocumentNumber + tilt + VehicleDistrict_ID + tilt + DistrictTerminal_ID +
                            tilt + LicenseNo + tilt + TicketAmount + tilt + ApplicationVersion + tilt + TempPaid + tilt + violationMapping_ID;
                    Log.e("offlineTicketQrCo", offlineTicketQrCode);
                    ListClass.printingList.clear();

                    // qrcode print
                    PrintingObject printingObject = new PrintingObject();
                    printingObject.setDeviceType(ApplicationUtils.isHHU(context) ? 2 : 1);
//                    printingObject.setDeviceType(Integer.parseInt(DeviceTypeID));
                    printingObject.setDataType(2);
                    printingObject.setData(ReceiptValidator.md5(offlineTicketQrCode));
                    printingObject.setBold(false);
                    printingObject.setBeep(false);
                    printingObject.setFontSize(384);
                    printingObject.setDelayInMilli(0);
                    printingObject.setTextAlignment(2);
                    //ticket print

                    PrintingObject printingObject2 = new PrintingObject();
                    printingObject2.setDeviceType(ApplicationUtils.isHHU(context) ? 2 : 1);
//                    printingObject.setDeviceType(Integer.parseInt(DeviceTypeID));
                    printingObject2.setDataType(1);
                    printingObject2.setData(getTicket + "\n\n");
                    printingObject2.setBold(false);
                    printingObject2.setBeep(false);
                    printingObject2.setFontSize(40);
                    printingObject2.setDelayInMilli(0);
                    printingObject2.setTextAlignment(2);


                    ListClass.printingList.add(printingObject);
                    ListClass.printingList.add(printingObject2);
                    printingList = (ListClass.printingList);

                    SpannableStringBuilder builder2 = new SpannableStringBuilder();

                    for (PrintingObject item : printingList) {
                        builder2.append(item.getData() + "\n");
                    }
                    QRCodeWriter writer = new QRCodeWriter();
                    try {
                        BitMatrix bitMatrix = writer.encode(ReceiptValidator.md5(offlineTicketQrCode), BarcodeFormat.QR_CODE, 1000, 1000);
                        int width = bitMatrix.getWidth();
                        int height = bitMatrix.getHeight();
                        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);

                        for (int x = 0; x < width; x++) {
                            for (int y = 0; y < height; y++) {
                                bitmap.setPixel(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
                            }
                        }

                        imageView.setImageBitmap(bitmap);
                    } catch (WriterException e) {
                        e.printStackTrace();
                    }
//                    Log.e("print00112", ListClass.depositSlipList.get(FragmentOfflineChallan.lineNo).getTicketNo() + "");
//                    Log.e("print00112", ListClass.depositSlipList.get(FragmentOfflineChallan.lineNo).getOfflineChallan() + "");
//                    subTitle.setText(ReceiptValidator.md5(printData));
                    subTitle.setText(getTicket);

                    btn1 = view.findViewById(R.id.btn1);
                    btn2 = view.findViewById(R.id.btn2);


                    btn1.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
//                            ((MainActivity) context).loadFragment(AppConstants.FragmentNames.te, Constants.empty, new OfflineModel());
                            appController.clearAndNavigate(getActivity());

                        }

                    });
                    btn2.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            selectPrinter();
                        }
                    });
                    backButton = view.findViewById(R.id.iv_back_icon);
                    imageviewMenu = view.findViewById(R.id.imageviewMenu);
                    backButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            getActivity().getSupportFragmentManager().popBackStack();

                        }
                    });
                    imageviewMenu.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if (!MainActivity.drawer.isDrawerOpen(GravityCompat.END)) {
                                ((MainActivity) getActivity()).updateSwitch();
                                MainActivity.drawer.openDrawer(GravityCompat.END);
                            }

                        }
                    });

                }
                break;


                case Constants.printDepositSlip: {


                    view = inflater.inflate(R.layout.fragment_deposit_challan, container, false);
                    MainActivity.isSubmitted = false;
                    detailList = view.findViewById(R.id.detailList);
                    mTitle = view.findViewById(R.id.batchClose);
                    tv = view.findViewById(R.id.payment_Id);
                    tv1 = view.findViewById(R.id.ChallanCount);
                    tv2 = view.findViewById(R.id.total_challanAmount);
                    tv3 = view.findViewById(R.id.txt_fee);
                    tv4 = view.findViewById(R.id.GrandTotal);
                    try {
                        appController.releasePrinter();

                        MyAdapter myAdapter = new MyAdapter(getActivity(), ListClass.depositSlipList);
                        FragmentPrint.detailList.setAdapter(myAdapter);
                        tv.setText(ListClass.depositSlipList.get(0).getDepositSlip_ID() + "");

                        tv1.setText(ListClass.depositSlipList.get(0).getNoOfTickets() + "");
                        tv2.setText(ListClass.depositSlipList.get(0).getChallanAmount() + "");
                        tv3.setText(ListClass.depositSlipList.get(0).getTotalServiceCharges() + "");
                        tv4.setText(ListClass.depositSlipList.get(0).getTotalAmount() + "");
                    } catch (Exception e) {
                        MyLogger.error("Exception", e.getMessage());
                    }


                    printDirect = false;
//                printingList.clear();
                    printingList = (ListClass.printingDepositList);

                    btn1 = view.findViewById(R.id.btn1);
                    btn2 = view.findViewById(R.id.btn2);


                    btn1.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            appController.clearAndNavigate(getActivity());
                        }

                    });
                    btn2.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            btn2.setEnabled(false); // Disable button immediately

                            try {
                                if (InternetCheck.isInternetAvailable(context)) {
                                    Log.e("printingList001", "" + printingList.size());

                                    new DepSlip(context).executeTask();
                                    btn2.setEnabled(true); // Disable button immediately

                                    Log.e("printingList001", "" + printingList.size());
                                } else {
                                    Toast.makeText(context, "No Internet", Toast.LENGTH_LONG).show();
                                    btn2.setEnabled(true); // Re-enable button in case of failure
                                }
                            } catch (Exception e) {
                                Toast.makeText(getActivity(), e.getMessage(), Toast.LENGTH_LONG).show();
                                btn2.setEnabled(true); // Ensure button is re-enabled on error
                            }
                        }
                    });

//                    btn2.setOnClickListener(new View.OnClickListener() {
//                        @Override
//                        public void onClick(View view) {
//
//                            try {
//                                if (InternetCheck.isInternetAvailable(context)) {
//                                    Log.e("printingList001", "" + printingList.size());
////                                    printingList = (apiController.DepositSlip(context, false, appController, getActivity()));
//                                    new DepSlip(context).executeTask();
////                                    new depSlip(context).execute();
//                                    Log.e("printingList001", "" + printingList.size());
//
//                                } else {
//                                    Toast.makeText(context, "No Internet", Toast.LENGTH_LONG).show();
//                                }
//
//                            } catch (Exception e) {
//                                Toast.makeText(getActivity(), e.getMessage(), Toast.LENGTH_LONG).show();
//                            }
//                        }
//                    });
                    backButton = view.findViewById(R.id.iv_back_icon);
                    imageviewMenu = view.findViewById(R.id.imageviewMenu);
                    backButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            getActivity().getSupportFragmentManager().popBackStack();

                        }
                    });
                    imageviewMenu.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if (!MainActivity.drawer.isDrawerOpen(GravityCompat.END)) {
                                ((MainActivity) getActivity()).updateSwitch();
                                MainActivity.drawer.openDrawer(GravityCompat.END);
                            }

                        }
                    });
                }
                break;
                case Constants.printTest: {
                    view = inflater.inflate(R.layout.frag_print, container, false);
                    mTitle = view.findViewById(R.id.title);
                    subTitle = view.findViewById(R.id.tv05);
                    MainActivity.isSubmitted = false;
                    printDirect = false;
                    ListClass.printingList.clear();
                    PrintingObject printingObject = new PrintingObject();
                    printingObject.setDeviceType(ApplicationUtils.isHHU(context) ? 2 : 1);
//                    printingObject.setDeviceType(Integer.parseInt(DeviceTypeID));
                    printingObject.setDataType(1);
                    printingObject.setData(Constants.TestData);
                    printingObject.setBold(false);
                    printingObject.setBeep(false);
                    printingObject.setFontSize(22);
                    printingObject.setDelayInMilli(0);
                    printingObject.setTextAlignment(2);
                    ListClass.printingList.add(printingObject);
                    printingList = (ListClass.printingList);


                    SpannableStringBuilder builder2 = new SpannableStringBuilder();

                    for (PrintingObject item : printingList) {
                        builder2.append(item.getData() + "\n");
                    }

                    subTitle.setText(builder2);

                    btn1 = view.findViewById(R.id.btn1);
                    btn2 = view.findViewById(R.id.btn2);


                    btn1.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
//                            ((MainActivity) context).loadFragment(AppConstants.FragmentNames.te, Constants.empty, new OfflineModel());
                            appController.clearAndNavigate(getActivity());

                        }

                    });
                    btn2.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            selectPrinter();
                        }
                    });
                    backButton = view.findViewById(R.id.iv_back_icon);
                    imageviewMenu = view.findViewById(R.id.imageviewMenu);
                    backButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            getActivity().getSupportFragmentManager().popBackStack();

                        }
                    });
                    imageviewMenu.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if (!MainActivity.drawer.isDrawerOpen(GravityCompat.END)) {
                                ((MainActivity) getActivity()).updateSwitch();
                                MainActivity.drawer.openDrawer(GravityCompat.END);
                            }

                        }
                    });

                }
                break;


                case Constants.printWebView: {

                    view = inflater.inflate(R.layout.fragment_web_view, container, false);
                    mTitle = view.findViewById(R.id.title);
                    MainActivity.webView = view.findViewById(R.id.webView);
                    MainActivity.isWebView = true;

                    progressBar = view.findViewById(R.id.progressBar);


//                    String t1 = "<html><style type='text/css'>@font-face { font-family: spqr; src: url('fonts/nr.ttf'); } body p {font-family: spqr;}</style>"
//                            + "<body >" + "<p align=\"justify\" style=\"font-size: 22px; font-family: spqr;\">" + "آپکا خیر مقدم ہے" + "</p> " + "</body></html>";
//                    MainActivity.webView.loadDataWithBaseURL("file:///android_asset/", t1, "text/html", "utf-8", null);


                    MainActivity.webView.loadUrl(Constants.isDemo ? Constants.webViewUrlDemo : Constants.webViewUrlLive);
                    MainActivity.webView.getSettings().setJavaScriptEnabled(true);
                    String AuthUserArray = new SP().loadPreferences(getActivity(), "AuthUserArray");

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
                    progressBar.setVisibility(ProgressBar.VISIBLE);

                    MainActivity.isSubmitted = false;
                    printDirect = false;
                    btn2 = view.findViewById(R.id.btnPrint);
                    btn2.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            selectPrinter();
//                            try {
//                                new printerConnect(getActivity()).execute();
//                            } catch (Exception e) {
//                                Toast.makeText(getActivity(), "" + e.getMessage(), Toast.LENGTH_LONG).show();
//                            }

                        }
                    });
                    btn2.setVisibility(View.GONE);
                    backButton = view.findViewById(R.id.iv_back_icon);
                    imageviewMenu = view.findViewById(R.id.imageviewMenu);
                    backButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            MainActivity.isWebView = false;
                            getActivity().getSupportFragmentManager().popBackStack();
                        }
                    });
                    imageviewMenu.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if (!MainActivity.drawer.isDrawerOpen(GravityCompat.END)) {
                                ((MainActivity) getActivity()).updateSwitch();
                                MainActivity.drawer.openDrawer(GravityCompat.END);
                            }

                        }
                    });

                    String deviceSerial = Constants.getDeviceId(getActivity());

                    MainActivity.webView.setWebViewClient(new WebViewClient() {

                        @Override
                        public void onPageStarted(WebView view, String url, Bitmap favicon) {
                            progressBar.setVisibility(ProgressBar.VISIBLE);
                            super.onPageStarted(view, url, favicon);
                        }

                        @Override
                        public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                            MyLogger.error("onReceivedError00 : ", "onReceivedError: " + error);
                            super.onReceivedError(view, request, error);
                        }

                        @Override
                        public void onPageFinished(WebView view, String url) {
                            JSONObject authenticationObject = new JSONObject();
                            JSONObject jsonObject = new JSONObject();
//                            Typeface customFont = Typeface.createFromAsset(getActivity().getAssets(), "fonts/nastaliq.ttf");
//                            Typeface nastaliqFont = Typeface.createFromAsset(getAssets(), "nastaliq.ttf");

//                            String pish = "<html><head><style type=\"text/css\">@font-face {font-family: MyFont;src: url(\"file:///android_asset/font/nr.ttf\")}body {font-family: MyFont;font-size: medium;text-align: justify;}</style></head><body>";

//                            String fontStyles = "@font-face { font-family: 'NastaliqFont'; src: url('file:///android_asset/fonts/nastaliq.ttf'); }" +
//                                    "body { font-family: 'NastaliqFont', sans-serif; }";

                            try {
                                // Populate the nested JSONObject with the required fields
                                authenticationObject.put("UserName", userName);
                                authenticationObject.put("Password", password);
                                authenticationObject.put("TokenNumber", Constants.WEB_TOKEN_NUMBER);

                                authenticationObject.put("DeviceSerial", deviceSerial);
                                authenticationObject.put("ApplicationVersion", Constants.APPLICATION_VERSION);
                                authenticationObject.put("ApplicationName", context.getString(R.string.app_name));
                                authenticationObject.put("APIVersion", Constants.API_VERSION);
                                authenticationObject.put("UserTypeID", 1);

                                // Add the nested JSONObject to the main JSONObject
                                jsonObject.put("AuthenticationObject", authenticationObject);

                                // Print the JSON object
                                System.out.println(jsonObject);
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                            String jsonData = jsonObject.toString();
                            String javascriptFunctionCall = "AuthenticateUser('" + jsonData + "')";
                            MainActivity.webView.evaluateJavascript(javascriptFunctionCall, null);
                            progressBar.setVisibility(ProgressBar.GONE);

                            MainActivity.webView.evaluateJavascript("(function() { return document.getElementById('printSlip').innerText; })();", new ValueCallback<String>() {
                                @Override
                                public void onReceiveValue(String jsonString) {
                                    // 'text' contains the inner text of the 'printSlip' div
                                    MyLogger.error("MyWebViewActivity ", ":  Text from #printSlip div: " + jsonString);
                                    System.out.println("MyWebViewActivity : Text from #printSlip div: " + jsonString);
                                    if (Objects.equals(jsonString, "null")) {
                                        btn2.setVisibility(View.GONE);
                                    } else {
//                                        tv.setText(jsonString);
                                        jsonString = jsonString.substring(1, jsonString.length() - 1).replace("\\\"", "\"").replace("\\\\", "\\");

                                        try {
                                            JSONArray jsonArray = new JSONArray(jsonString);

                                            ListClass.printingWebView.clear();
                                            for (int i = 0; i < jsonArray.length(); i++) {
                                                JSONObject jsonObject = jsonArray.getJSONObject(i);

                                                // Access individual properties
                                                int DeviceType = jsonObject.getInt("DeviceType");
                                                int DataType = jsonObject.getInt("DataType");
                                                int FontSize = jsonObject.getInt("FontSize");
                                                boolean IsBold = jsonObject.getBoolean("IsBold");


                                                boolean Beep = jsonObject.getBoolean("Beep");
                                                String Data = jsonObject.getString("Data");
                                                int DelayInMilli = jsonObject.getInt("DelayInMilli");
                                                int TextAlignment = jsonObject.getInt("TextAlignment");


                                                PrintingObject printingObject = new PrintingObject();
                                                printingObject.setDeviceType(DeviceType);
                                                printingObject.setDataType(DataType);
                                                printingObject.setData(Data);
                                                printingObject.setBold(IsBold);
                                                printingObject.setBeep(Beep);
                                                printingObject.setFontSize(FontSize);
                                                printingObject.setDelayInMilli(DelayInMilli);
                                                printingObject.setTextAlignment(TextAlignment);
                                                ListClass.printingWebView.add(printingObject);
                                            }
                                            printingList = (ListClass.printingWebView);
//
                                        } catch (UnsupportedOperationException e) {
                                            e.printStackTrace();
                                            btn2.setVisibility(View.GONE);
                                        } catch (JSONException e) {
                                            Toast.makeText(getActivity(), "JSONException: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                            e.printStackTrace();
                                            btn2.setVisibility(View.GONE);
                                        }

                                        btn2.setVisibility(View.VISIBLE);
                                    }


                                }
                            });


                        }

                    });

                }
                break;


                default:
                    // Code for handling other cases or a default case
                    break;
            }
        } catch (Exception e) {
            MyLogger.error("Exception", "getMessage" + e.getMessage());

        }

        if (ApplicationUtils.isHHU(context)) {
            try {
                appController.startInitProcess(getActivity());
            } catch (Exception e) {
                Context newContext = context.getApplicationContext();  // Or re-create context if needed
                DevicesFactory.create(newContext, new ResultCallback<DeviceManager>() {
                    //            DevicesFactory.create(context, new ResultCallback<DeviceManager>() {
                    @Override
                    public void onFinish(DeviceManager deviceManager) {
                        Log.d(TAG, "onFinish: ");
                        appController.mPrinter = deviceManager.getPrintDevice();
                        if (appController.mPrinter.getPrinterState().getStateCode() == 32) {
                            Toast.makeText(context, appController.mPrinter.getPrinterState().getStateMsg(), Toast.LENGTH_SHORT).show();
                        }
                        Log.d(TAG, "onFinish: " + appController.mPrinter.getPrinterState().toString());
                        // Dismiss the ProgressDialog after the process completes
                        if (appController.progressDialog.isShowing()) {
                            appController.progressDialog.dismiss();
                        }
                    }

                    @Override
                    public void onError(int i, String s) {
                        Log.d(TAG, "onError: " + i + "," + s);

                        // Dismiss the ProgressDialog in case of error
                        if (appController.progressDialog.isShowing()) {
                            appController.progressDialog.dismiss();
                        }
                    }
                });
                MyLogger.error("ExceptionstartInitProcess", "getMessage" + e.getMessage());
                MyLogger.error("ExceptionstartInitProcess", "getMessage" + appController.mPrinter);
            }
        } else {
            try {
                if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.BLUETOOTH) != PackageManager.PERMISSION_GRANTED
                        || ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.BLUETOOTH_ADMIN) != PackageManager.PERMISSION_GRANTED
                        || ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.BLUETOOTH, Manifest.permission.BLUETOOTH_ADMIN,
                            Manifest.permission.ACCESS_COARSE_LOCATION}, 1);
                }
            } catch (Exception e) {
                Toast.makeText(getActivity(), "Exception in Permission", Toast.LENGTH_LONG).show();
                MyLogger.error("Exception", "getMessage" + e.getMessage());
            }
            try {
                appController.mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

                if (appController.mBluetoothAdapter == null) {
                    Toast.makeText(context, "Bluetooth is not supported on this device", Toast.LENGTH_LONG).show();
                    getActivity().finish();
                }
            } catch (Exception e) {
                MyLogger.error("Exception", "getMessage" + e.getMessage());
            }

        }


        return view;
    }

    public String getPrinterAddress() {
        SP sp = new SP();

        String AuthUserArray = sp.loadPreferences(context, "AuthUserArray");

        String ThermalPrinterSerialNumber = "";
        try {
            JSONArray jsonArray = new JSONArray(AuthUserArray);

            JSONObject tableObject = jsonArray.getJSONObject(0);

            ThermalPrinterSerialNumber = tableObject.getString("ThermalPrinterSerialNumber");
        } catch (JSONException e) {
            e.printStackTrace();
            MyLogger.error("", e.getMessage());
        }
        deviceAddress = ThermalPrinterSerialNumber;
        return ThermalPrinterSerialNumber;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_BLUETOOTH_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startBluetoothPairing();
            } else {
                Toast.makeText(getActivity(), "Bluetooth permission not granted", Toast.LENGTH_LONG).show();
            }
        }


    }

    private void requestBluetoothPermission() {
        if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.BLUETOOTH_ADMIN) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.BLUETOOTH_ADMIN}, REQUEST_BLUETOOTH_PERMISSION);
        } else {
            startBluetoothPairing();
        }
    }

    private void startBluetoothPairing() {
        appController.mDevice = appController.mBluetoothAdapter.getRemoteDevice(deviceAddress);

        try {
            UUID uuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

            appController.mSocket = appController.mDevice.createRfcommSocketToServiceRecord(uuid);
            appController.mSocket.connect();

            Toast.makeText(getActivity(), "Pairing successful " + appController.mDevice.getName(), Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            if (e.getMessage() != null) {
                MyLogger.error("IOException", "IOException  pairing failed " + e.getMessage());
                Toast.makeText(getActivity(), "Pairing failed " + e.getMessage(), Toast.LENGTH_LONG).show();
            }

        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        context = getActivity();
        MainActivity.isDashboard = false;
        MainActivity.isSubmitted = false;
        MainActivity.isWebView = false;

        progressDialog = new ProgressDialog(getActivity());
        progressDialog.setCancelable(false);


        MyLogger.error(TAG, "-1 ON CREATE -");
        getPrinterAddress();
    }


//    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
//        public void onReceive(Context context, Intent intent) {
//            String action = intent.getAction();
//            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
//                BluetoothDevice device = intent.getParcelableExtra(EXTRA_DEVICE);
//            }
//        }
//    };


    public class printerConnect extends AsyncTask<String, Void, String> {
        Context context;
        String str = Constants.empty;
        boolean isPrinterMatched = false;
        BluetoothDevice matchedDevice;

        public printerConnect(Context c) {
            context = c;
        }

        @Override
        protected String doInBackground(String... s) {

            try {
                Set<BluetoothDevice> pairedDevices = appController.mBluetoothAdapter.getBondedDevices();

                MyLogger.error(TAG, "pairedDevicesSize: " + pairedDevices.size());
                MyLogger.error(TAG, "pairedDevice: " + pairedDevices);
                if (pairedDevices.size() > 0) {
                    for (BluetoothDevice device : pairedDevices) {
                        if (device.getAddress().equals(deviceAddress)) {
                            matchedDevice = device;
                            isPrinterMatched = true;
                            break;
                        }
                    }
                    if (isPrinterMatched) {
                        Log.i("Device Address Matched", "yes");
                        Intent intent = new Intent();
                        intent.putExtra(EXTRA_DEVICE_ADDRESS, deviceAddress);
                        getActivity().setResult(RESULT_OK, intent);
                        if (BluetoothAdapter.checkBluetoothAddress(deviceAddress)) {
                            if (appController.mService == null)
                                KeyListenerInit();
                            appController.mService.connect(matchedDevice);
                        }
                    } else {
                        isPrinterMatched = false;
                        str = "Printer Address Mismatched";
                    }
                } else {
                    str = "No Pair Device Found";
                }

            } catch (Exception e) {
                MyLogger.error(TAG, "Ex: FrPrint: " + e.getMessage());
            }

            return "";
        }

        @Override
        protected void onPostExecute(String s) {
            if (str != Constants.empty) {
                if (str == "No Pair Device Found") {
                    requestBluetoothPermission();
                    Toast.makeText(context, str, Toast.LENGTH_LONG).show();
                }
                if (isPrinterMatched) {


                } else {
                    Toast.makeText(context, str, Toast.LENGTH_LONG).show();
                }
            }
            super.onPostExecute(s);
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        MyLogger.error(TAG, "-2 ON Start -");

        if (!ApplicationUtils.isHHU(context)) {

            // If Bluetooth is not on, request that it be enabled.
            // setupChat() will then be called during onActivityResult
            if (!appController.mBluetoothAdapter.isEnabled()) {
                Intent enableIntent = new Intent(
                        BluetoothAdapter.ACTION_REQUEST_ENABLE);
                startActivityForResult(enableIntent, REQUEST_ENABLE_BT);
                // Otherwise, setup the session
            } else {
                if (appController.mService == null)
                    KeyListenerInit();//监听
            }
        }

    }


    @Override
    public synchronized void onPause() {
        super.onPause();
        if (DEBUG)
            MyLogger.error(TAG, "-4 ON PAUSE -");
    }

    @Override
    public synchronized void onResume() {
        super.onResume();
        MyLogger.error(TAG, "-3 ON Resume -");
        if (!ApplicationUtils.isHHU(context)) {
            if (appController.mService != null) {

                if (appController.mService.getState() == BluetoothService.STATE_NONE) {
                    // Start the Bluetooth services
                    appController.mService.start();
                }
            }
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        if (DEBUG)
            MyLogger.error(TAG, "--5 ON STOP --");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (!ApplicationUtils.isHHU(context)) {
            if (DEBUG)
                MyLogger.error(TAG, "---6 ON DESTROY ---");
            // Stop the Bluetooth services
            if (appController.mService != null)
                appController.mService.stop();
            appController.mBluetoothAdapter.cancelDiscovery();
            if (appController.mSocket != null && appController.mIsConnected) {
                try {
                    appController.mSocket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } else {
            appController.releasePrinter();
        }


//        if (mReceiver != null) {
//            try {
//                getActivity().unregisterReceiver(mReceiver);
//            } catch (IllegalArgumentException e) {
//                MainActivity.isDashboard=true;
//                  MyLogger.error("IllegalException", "" + e.getMessage());
//                // Ignore exception if receiver was not registered
//            }
//        }

    }


    /*****************************************************************************************************/

    private void KeyListenerInit() {
        appController.mService = new BluetoothService(getActivity(), mHandler);
    }


    private void showProgressDialog() {
        if (!progressDialog.isShowing()) {
            progressDialog.show();
        }
    }

    private void dismissProgressDialog() {
        if (progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    /****************************************************************************************************/
    @SuppressLint("HandlerLeak")
    private final Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
//              MyLogger.error("handleMessageHandler", "" + msg);
            switch (msg.what) {

                case MESSAGE_STATE_CHANGE:
                    if (DEBUG)
                        Log.i(TAG, "MESSAGE_STATE_CHANGE: " + msg.arg1);
                    switch (msg.arg1) {
                        case BluetoothService.STATE_CONNECTED:
                            try {

                                progressDialog.setMessage(appController.mConnectedDeviceName);
                                showProgressDialog();
                                mTitle.setText(R.string.title_connected_to);
                                mTitle.append(appController.mConnectedDeviceName);

                                if (printingList.size() > 0) {
                                    MyLogger.error("printingList", "" + printingList);
                                    appController.ProcessPrinting(context, getActivity(), printingList);
                                }
                                dismissProgressDialog();
                            } catch (Exception e) {

                            }

                            break;
                        case BluetoothService.STATE_CONNECTING:
                            progressDialog.setMessage("Printer Connecting...");
                            showProgressDialog();
//                            mTitle.setText(R.string.title_connecting);
                            break;
                        case BluetoothService.STATE_LISTEN:
                        case BluetoothService.STATE_NONE:
                            progressDialog.setMessage("Printer not connected");
                            dismissProgressDialog();
//                            mTitle.setText(R.string.title_not_connected);
                            break;
                    }
                    break;
                case MESSAGE_READ:

                    break;
                case MESSAGE_WRITE:

                    break;

                case MESSAGE_DEVICE_NAME:
                    try {
                        appController.mConnectedDeviceName = msg.getData().getString(DEVICE_NAME);
                        appController.mIsConnected = true;
                    } catch (Exception e) {

                    }

                    break;
                case MESSAGE_TOAST:
                    try {
                        Toast.makeText(getActivity(), msg.getData().getString(TOAST), Toast.LENGTH_LONG).show();
                    } catch (Exception e) {

                    }

                    break;
                case MESSAGE_CONNECTION_LOST:
                    try {
                        Toast.makeText(getActivity(), "Device connection was lost", Toast.LENGTH_LONG).show();
                    } catch (Exception e) {

                    }

                    break;
                case MESSAGE_UNABLE_CONNECT:
                    try {
                        Toast.makeText(getActivity(), "Unable to connect device", Toast.LENGTH_LONG).show();
                    } catch (Exception e) {

                    }

                    break;
            }
        }
    };

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (DEBUG)
            Log.d(TAG, "onActivityResult " + resultCode);

        switch (requestCode) {
            case REQUEST_CONNECT_DEVICE: {
                // When DeviceListActivity returns with a device to connect
                if (resultCode == RESULT_OK) {
                    // Get the device MAC address
                    String address = data.getExtras().getString(
                            DeviceListActivity.EXTRA_DEVICE_ADDRESS);
                    // Get the BLuetoothDevice object
                    if (BluetoothAdapter.checkBluetoothAddress(address)) {
                        BluetoothDevice device = appController.mBluetoothAdapter
                                .getRemoteDevice(address);
                        // Attempt to connect to the device
                        appController.mService.connect(device);


                    }
                }
                break;
            }
            case REQUEST_ENABLE_BLUETOOTH: {
                if (resultCode == RESULT_OK) {
                    // Bluetooth is now enabled, so connect to the paired device
//                    connectToPairedDevice();
                } else {
                    // Bluetooth was not enabled, so show an error message
                    Toast.makeText(getActivity(), "Bluetooth must be enabled to use this app", Toast.LENGTH_LONG).show();
                }
                break;
            }
            case REQUEST_CHOSE_BMP: {
                if (resultCode == RESULT_OK) {
                    Uri selectedImage = data.getData();
                    String[] filePathColumn = {MediaStore.MediaColumns.DATA};

                    Cursor cursor = getActivity().getContentResolver().query(selectedImage,
                            filePathColumn, null, null, null);
                    cursor.moveToFirst();

                    int columnIndex = cursor.getColumnIndex(filePathColumn[0]);
                    String picturePath = cursor.getString(columnIndex);
                    cursor.close();

                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    opts.inJustDecodeBounds = true;
                    BitmapFactory.decodeFile(picturePath, opts);
                    opts.inJustDecodeBounds = false;
                    if (opts.outWidth > 1200) {
                        opts.inSampleSize = opts.outWidth / 1200;
                    }
                    Bitmap bitmap = BitmapFactory.decodeFile(picturePath, opts);
                    if (null != bitmap) {
//                        imageViewPicture.setImageBitmap(bitmap);
                    }
                } else {
                    Toast.makeText(getActivity(), getString(R.string.msg_statev1), Toast.LENGTH_LONG).show();
                }
                break;
            }
            case REQUEST_CAMER: {
                if (resultCode == RESULT_OK) {
//                    handleSmallCameraPhoto(data);
                } else {
                    Toast.makeText(getActivity(), getText(R.string.camer), Toast.LENGTH_LONG).show();
                }
                break;
            }
        }
    }

    /****************************************************************************************************/

}
