package com.a2z.ttms.fragments;

import static android.app.Activity.RESULT_OK;
import static android.bluetooth.BluetoothDevice.EXTRA_DEVICE;

import android.Manifest;
import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.provider.MediaStore;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.StyleSpan;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;

import com.a2z.ttms.ListClass;
import com.a2z.ttms.MainActivity;
import com.a2z.ttms.R;
import com.a2z.ttms.adapters.ReviewAdapter;
import com.a2z.ttms.blue.BluetoothService;
import com.a2z.ttms.blue.DeviceListActivity;
import com.a2z.ttms.blue.PrinterCommand;
import com.a2z.ttms.controller.ApiController;
import com.a2z.ttms.controller.AppController;
import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.controller.InternetCheck;
import com.a2z.ttms.db.DBHelper;
import com.a2z.ttms.log.MyLogger;
import com.a2z.ttms.model.OfflineModel;
import com.a2z.ttms.model.PrintingObject;
import com.a2z.ttms.sp.SP;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;

public class FragmentPrintFinal extends Fragment {

    String screenName;
    OfflineModel model;

    public FragmentPrintFinal(String ScreenName, OfflineModel Model) {
        screenName = ScreenName;
        model = Model;
    }

    private TextView mTitle;

    //    private static final String deviceAddress  = "66:22:03:97:3E:E1";
//    private   String deviceAddress = "C8:47:4B:A3:02:46";
    private String deviceAddress = "";
//    private static final String deviceAddress = "C4:6E:33:03:9B:49";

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

    //QRcode
    private static final int QR_WIDTH = 350;
    private static final int QR_HEIGHT = 350;
    /*******************************************************************************************************/
    private static final String CHINESE = "GBK";
    private static final String THAI = "CP874";
    private static final String KOREAN = "EUC-KR";
    private static final String BIG5 = "BIG5";

    /*********************************************************************************/


    private TextView subTitle;
//    private Button btnScanButton = null;
//    private Button btnClose = null;
//    private Button sendButton = null;


    /******************************************************************************************************/

    public static String EXTRA_DEVICE_ADDRESS = "device_address";
    boolean isPrintHit = false;
    ImageView backButton;
    ImageView imageviewMenu;
    View view;
    Context context;
    Button btn1;
    Button btn2;
    Button btn3;
    AppController appController;
    ApiController apiController;
    TextView tv1, tv2, tv3, tv4, tv5, tv6, tv7, tv8, tv9;
    ListView lv;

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
        MainActivity.isWebView = false;


          MyLogger.error(TAG, "-1 ON CREATE -");
        getPrinterAddress();
    }


    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                BluetoothDevice device = intent.getParcelableExtra(EXTRA_DEVICE);
            }
        }
    };

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
          MyLogger.error(TAG, "On Create View");
//        view = inflater.inflate(R.layout.frag_print, container, false);
        view = inflater.inflate(R.layout.fragment_final, container, false);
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

        try {
            if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.BLUETOOTH) != PackageManager.PERMISSION_GRANTED
                    || ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.BLUETOOTH_ADMIN) != PackageManager.PERMISSION_GRANTED
                    || ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.BLUETOOTH, Manifest.permission.BLUETOOTH_ADMIN,
                        Manifest.permission.ACCESS_COARSE_LOCATION}, 1);
            }
        } catch (Exception e) {
            Toast.makeText(getActivity(), "Exception in Permission", Toast.LENGTH_LONG).show();

        }


//        mTitle = (TextView) view.findViewById(R.id.tv05);

        getActivity().getWindow().setFeatureInt(Window.FEATURE_CUSTOM_TITLE,
                R.layout.custom_title);

        subTitle = view.findViewById(R.id.sub_title);
        appController = new AppController();
        apiController = new ApiController();

        subTitle.setText("eTICKET ID : " + ApiController.eTicketNo);


/*//        ListClass.printingList.clear();

        SP sp = new SP();

        String AuthUserArray = sp.loadPreferences(context, "AuthUserArray");
        int grandTotal = 0;
        int _TO_ID_ = 0;
        int District_ID = 0;
        String _TOName_ = "";
        String DistrictName = "";
        String _VehicleNumber_ = "";
        String _OffenderName_ = "";
        String _ServiceCharges_ = "17";
        String _TicketAmount_ = "";
        String _TotalAmount_ = "";
        try {
            JSONArray jsonArray = new JSONArray(AuthUserArray);

            JSONObject tableObject = jsonArray.getJSONObject(0);

            _TO_ID_ = tableObject.getInt("TOID");
            District_ID = tableObject.getInt("District_ID");
            _TOName_ = tableObject.getString("TOName");
            DistrictName = tableObject.getString("DistrictName");
//                        cnicNumber = tableObject.getString("CNICNumber");
//                        mobileNumber = tableObject.getString("MobileNumber");
            _VehicleNumber_ = "afz 123";
            _OffenderName_ = "shakeel";


            int sum = 0;

            for (int i = 0; i < ListClass.GrandTotal.size(); i++) {
                sum += ListClass.GrandTotal.get(i);
            }
            _TicketAmount_ = String.valueOf(sum);
            grandTotal = sum + Integer.parseInt(_ServiceCharges_);
        } catch (JSONException e) {
            e.printStackTrace();
        }*/
//        String tic = "";
//        if (!InternetCheck.isInternetAvailable(context)) {
//            tic = FragmentViolationInfo.ticket + "\n";
//        }
//        String[] offlineDataList = {
//                "KP Traffic Police\n",
//                DistrictName + "\n",
//                tic,
////                            "PAID\n",
//                "Violator : " + _OffenderName_ + "\nV.Reg# :" + _VehicleNumber_ + "\n................................\n",
//                "Fine Amount     : PKR. " + _TicketAmount_ + "\nService Charges : PKR.  " + _ServiceCharges_ + "\n................................\n" +
//                        "Total Amount    : PKR. " + grandTotal + "\n",
//                "Received By :" + _TOName_ + "(" + _TO_ID_ + ")\n\n"
//        };
//
//
//        boolean[] isBoldList = {true, false, true, true, true, true, true};
//        int[] FontSizeList = {36, 22, 22, 22, 18, 18, 18};
//
//        ListClass.printingList.clear();
//        for (int i = 0; i < offlineDataList.length; i++) {
//
//
//            PrintingObject printingObject = new PrintingObject();
//            printingObject.setDeviceType(2);
//            printingObject.setDataType(1);
//
//            printingObject.setData(offlineDataList[i]);
//            printingObject.setBold(isBoldList[i]);
//            printingObject.setBeep(false);
//            printingObject.setFontSize(FontSizeList[i]);
//            printingObject.setDelayInMilli(0);
//            printingObject.setTextAlignment(2);
//
//            ListClass.printingList.add(printingObject);
//        }


/*        if (appController.checkPermission(context)) {
        } else {
            appController.requestPermissions(getActivity());
        }
        appController.turnOnLocation(getActivity());
        if (ContextCompat.checkSelfPermission(getActivity(),
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(getActivity(),
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQUEST_LOCATION_PERMISSION);
        }*/


//        appController.startInitProcess(context);
        appController.mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
//
        if (appController.mBluetoothAdapter == null) {
            Toast.makeText(context, "Bluetooth is not supported on this device", Toast.LENGTH_LONG).show();
            getActivity().finish();
        }/*else if (!appController.mBluetoothAdapter.isEnabled()) {
            Intent enableBluetoothIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivityForResult(enableBluetoothIntent, REQUEST_ENABLE_BLUETOOTH);

        }else{
            // Bluetooth is enabled, so connect to the paired device
            connectToPairedDevice();
        }*/
        btn1 = view.findViewById(R.id.btn1);
        btn2 = view.findViewById(R.id.btn2);
        btn3 = view.findViewById(R.id.btn3);
        isPrintHit = false;

        btn1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isPrintHit = false;
                appController.clearAndNavigate(getActivity());
//                connectPrinter();

            }

        });
        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isPrintHit = true;
                  MyLogger.error("", "" + ListClass.printingList2);

                try {
                    new printerConnect(getActivity()).execute();
                } catch (Exception e) {
                    Toast.makeText(getActivity(), e.getMessage(), Toast.LENGTH_LONG).show();
                }
//                appController.ProcessPrinting(context, getActivity(), ListClass.printingList, model, false);


            }
        });
        btn3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isPrintHit = false;
                try {
                    new printerConnect(getActivity()).execute();
                } catch (Exception e) {
                    Toast.makeText(getActivity(), e.getMessage(), Toast.LENGTH_LONG).show();
                }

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
//        ListClass.fragment4.get(0).getAmount()+""
//        ArrayAdapter    adapter = new ArrayAdapter<String>(getActivity(), R.layout.device_name);
        ReviewAdapter adapter = new ReviewAdapter(getActivity(), ListClass.violationsObjectsList);
        lv.setAdapter(adapter);
//        BillModel billModel = new BillModel();
//        billModel.setPakistani(isPakistani);
//        billModel.setIsUnderAge(isUnderAge);
//        billModel.setViolatorCNIC(strCNIC);
//        billModel.setOffenderName(strName);
//        billModel.setOffenderTypeId(offenderTypeId);
//        billModel.setIsOwner(isDriverSelf);
//        billModel.setIsMale(isMale);
//        billModel.setMobileNo(strMobile);
//        billModel.setViolatorComments(strComments);
//        ListClass.fragment1.add(billModel);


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

            tv7.setText(total + "");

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


            btn3.setEnabled(ListClass.fragment2.get(0).getTicketActionID() != 1);
        } catch (Exception e) {
              MyLogger.error("", e.getMessage());

        }


        SpannableStringBuilder builder = new SpannableStringBuilder();

        for (PrintingObject item : ListClass.printingList) {
            builder.append(item.getData());
            int start = builder.length() - item.getData().length();
            int end = builder.length();
            int fontSize = item.getFontSize();
            int dpToPx = dpToPx(fontSize, context);
            builder.setSpan(new AbsoluteSizeSpan(dpToPx), start, end, Spannable.SPAN_COMPOSING);
            if (item.isBold()) {
                builder.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            }


        }

//        tv3.setText(builder);


        return view;
    }

    public class printerConnect extends AsyncTask<String, Void, String> {

        Context context;

        public printerConnect(Context c) {

            context = c;
        }

        @Override
        protected String doInBackground(String... s) {
            connectPrinter();

            return "";
        }
    }

    public void connectPrinter() {

        try {
            Set<BluetoothDevice> pairedDevices = appController.mBluetoothAdapter.getBondedDevices();

              MyLogger.error(TAG, "pairedDevicesSize: " + pairedDevices.size());
              MyLogger.error(TAG, "pairedDevice: " + pairedDevices);
            if (pairedDevices.size() > 0) {
                for (BluetoothDevice device : pairedDevices) {
                    if (device.getAddress().equals(deviceAddress)) {
                        Log.i("Device Address Matched", "yes");
                        Intent intent = new Intent();
                        intent.putExtra(EXTRA_DEVICE_ADDRESS, deviceAddress);
                        getActivity().setResult(RESULT_OK, intent);

//                        IntentFilter filter = new IntentFilter(BluetoothDevice.ACTION_FOUND);
//                        getActivity().registerReceiver(mReceiver, filter);
                        if (BluetoothAdapter.checkBluetoothAddress(deviceAddress)) {
                            if (appController.mService == null)
                                KeyListenerInit();
                            appController.mService.connect(device);
                        } else {
                            Toast.makeText(context, "Other Device Paired", Toast.LENGTH_LONG).show();
                        }
                    } else {
                        mTitle.setText("Device not Paired : " + deviceAddress);

//                        Toast.makeText(context, "Bluetooth Device not matched", Toast.LENGTH_LONG).show();
//                        Log.i("123123123", "not found  here ");
//                        requestBluetoothPermission();

                    }


                }
            } else {
//                Toast.makeText(context, "No Paired Device Found", Toast.LENGTH_LONG).show();
                requestBluetoothPermission();
            }


        } catch (Exception e) {
              MyLogger.error(TAG, "Ex: FrPrint: " + e.getMessage());
//            Toast.makeText(getActivity(), "" + e.getMessage(), Toast.LENGTH_LONG).show();
        }

    }

    @Override
    public void onStart() {
        super.onStart();
          MyLogger.error(TAG, "-2 ON Start -");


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
        if (appController.mService != null) {

            if (appController.mService.getState() == BluetoothService.STATE_NONE) {
                // Start the Bluetooth services
                appController.mService.start();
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
        if (DEBUG)
              MyLogger.error(TAG, "---6 ON DESTROY ---");
        // Stop the Bluetooth services
        if (appController.mService != null)
            appController.mService.stop();

//        if (appController.mBluetoothAdapter != null) {
//            if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
//                // TODO: Consider calling
//                //    ActivityCompat#requestPermissions
//                // here to request the missing permissions, and then overriding
//                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
//                //                                          int[] grantResults)
//                // to handle the case where the user grants the permission. See the documentation
//                // for ActivityCompat#requestPermissions for more details.
//                return;
//            }
//            appController.mBluetoothAdapter.cancelDiscovery();
//        }
        appController.mBluetoothAdapter.cancelDiscovery();
        if (appController.mSocket != null && appController.mIsConnected) {
            try {
                appController.mSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }


        if (mReceiver != null) {
            try {
                getActivity().unregisterReceiver(mReceiver);
            } catch (IllegalArgumentException e) {
                  MyLogger.error("", e.getMessage());
                // Ignore exception if receiver was not registered
            }
        }

    }


    /*****************************************************************************************************/

    private void KeyListenerInit() {
        appController.mService = new BluetoothService(getActivity(), mHandler);
    }

    private void SendDataByte(byte[] data) {

        if (appController.mService.getState() != BluetoothService.STATE_CONNECTED) {
            Toast.makeText(getActivity(), R.string.not_connected, Toast.LENGTH_LONG)
                    .show();
            return;
        }
        appController.mService.write(data);
    }

    private void Print_Test() {
        String lang = getString(R.string.strLang);
        if ((lang.compareTo("en")) == 0) {
            String msg = "Congratulations!\n\n";
//            String data = "You have sucessfully created communications between your device and our bluetooth printer.\n"
//                    + "  the company is a high-tech enterprise which specializes" +
//                    " in R&D,manufacturing,marketing of thermal printers and barcode scanners.\n\n";
            SendDataByte(PrinterCommand.POS_Print_Text(msg, CHINESE, 0, 1, 1, 0));
//            SendDataByte(Printe/rCommand.POS_Print_Text(data, CHINESE, 0, 0, 0, 0));
            SendDataByte(PrinterCommand.POS_Set_Cut(1));
            SendDataByte(PrinterCommand.POS_Set_PrtInit());
        }
    }

    /****************************************************************************************************/
    @SuppressLint("HandlerLeak")
    private final Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case MESSAGE_STATE_CHANGE:
                    if (DEBUG)
                        Log.i(TAG, "MESSAGE_STATE_CHANGE: " + msg.arg1);
                    switch (msg.arg1) {
                        case BluetoothService.STATE_CONNECTED:
                            mTitle.setText(R.string.title_connected_to);
                            mTitle.append(appController.mConnectedDeviceName);

//                            if (screenName == Constants.DepositSlipPrint) {
//                                if (InternetCheck.isInternetAvailable(context)) {
//                                    apiController.DepositSlip(context, true, appController, getActivity());
//                                } else {
//                                    Toast.makeText(context, "No Internet", Toast.LENGTH_LONG).show();
//                                }
//
//                                OfflineModel model = new OfflineModel();
//                                appController.ProcessPrinting(context, getActivity(), ListClass.printingList, model, false);
//                                return;
//
//                            }
//                            if (screenName == Constants.IssueChallanPrint) {
//                                if (InternetCheck.isInternetAvailable(context)) {
//                                    apiController.ticketPayment(context, apiController.eTicketNo, getActivity(), appController);
//                                } else {
//                                    Toast.makeText(context, "No Internet", Toast.LENGTH_LONG).show();
//                                }
//                                return;
//                            }


//                            if (screenName == Constants.TestPrint) {
//                                //TestData
//                                ListClass.printingList.clear();
//                                PrintingObject printingObject = new PrintingObject();
//                                printingObject.setDeviceType(1);
//                                printingObject.setDataType(1);
//                                printingObject.setData(Constants.TestData);
//                                printingObject.setBold(false);
//                                printingObject.setBeep(false);
//                                printingObject.setFontSize(36);
//                                printingObject.setDelayInMilli(0);
//                                printingObject.setTextAlignment(2);
//                                ListClass.printingList.add(printingObject);
//                                OfflineModel model = new OfflineModel();
//                                appController.ProcessPrinting(context, getActivity(), ListClass.printingList, model, false);
//                                return;
//                            }


//                            if (screenName == Constants.payChallan) {
//                                OfflineModel model = new OfflineModel();
//                                appController.ProcessPrinting(context, getActivity(), ListClass.printingList, model, false);
//                                return;
//                            }
//                            if (screenName == Constants.modelAvailable) {
//                                Toast.makeText(context, "Internet is not available", Toast.LENGTH_LONG).show();
//
//                                // imp code ,,not delete
////                                if (ListClass.printingList2.size() > 0) {
////
////                                    // true means data save in local db ,,,,now we are not saving offline data
//////                                    appController.ProcessPrinting(context, getActivity(), ListClass.printingList2, model, true);
////                                    appController.ProcessPrinting(context, getActivity(), ListClass.printingList2, model, false);
////                                } else {
////                                    Toast.makeText(context, "Print error Size of PrintingList is " + ListClass.printingList2, Toast.LENGTH_LONG).show();
////                                }
////                                return;
//                            }
                            if (screenName == Constants.payChallan2) {
                                if (!isPrintHit) {
                                    /// pay now Button call api and print the response
                                    if (InternetCheck.isInternetAvailable(context)) {
//                                        apiController.ticketPayment(context, apiController.eTicketNo, getActivity(), appController,Constants.IssueChallanPrintPayNow);

//                                        if (l.size() > 0) {
//                                            OfflineModel model = new OfflineModel();
//                                            appController.ProcessPrinting(context, getActivity(), l, model, false);
//                                        } else {
//                                            Toast.makeText(context, "Print error Size of PrintingList is " + l, Toast.LENGTH_LONG).show();
//                                        }

                                    } else {
                                        Toast.makeText(context, "No Internet", Toast.LENGTH_LONG).show();
                                    }


                                } else {

                                    /// print Button only print the response
                                    if (ListClass.printingList2.size() > 0) {
                                        OfflineModel model = new OfflineModel();
//                                        appController.ProcessPrinting(context, getActivity(), ListClass.printingList2, model, false);
                                    } else {
                                        Toast.makeText(context, "Print error Size of PrintingList is " + ListClass.printingList2, Toast.LENGTH_LONG).show();
                                    }
                                }
                                return;

                            }

                            break;
                        case BluetoothService.STATE_CONNECTING:
                            mTitle.setText(R.string.title_connecting);
                            break;
                        case BluetoothService.STATE_LISTEN:
                        case BluetoothService.STATE_NONE:
                            mTitle.setText(R.string.title_not_connected);
                            break;
                    }
                    break;
                case MESSAGE_WRITE:

                    break;
                case MESSAGE_READ:

                    break;
                case MESSAGE_DEVICE_NAME:
                    // save the connected device's name
                    appController.mConnectedDeviceName = msg.getData().getString(DEVICE_NAME);
//                    Toast.makeText(getActivity(), "Connected to " + appController.mConnectedDeviceName,
//                            Toast.LENGTH_LONG).show();
                    appController.mIsConnected = true;
                    break;
                case MESSAGE_TOAST:
                      MyLogger.error(TAG, TOAST);
//                    Toast.makeText(getActivity(), msg.getData().getString(TOAST), Toast.LENGTH_LONG).show();
                    break;
                case MESSAGE_CONNECTION_LOST:    //蓝牙已断开连接
                    Toast.makeText(getActivity(), "Device connection was lost",
                            Toast.LENGTH_LONG).show();

//                    sendButton.setEnabled(false);
//                    btnClose.setEnabled(false);

                    break;
                case MESSAGE_UNABLE_CONNECT:     //无法连接设备
                    Toast.makeText(getActivity(), "Unable to connect device",
                            Toast.LENGTH_LONG).show();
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



                /*REQUEST_ENABLE_BT: {
                // When the request to enable Bluetooth returns
                if (resultCode == RESULT_OK) {
                    // Bluetooth is now enabled, so set up a session
                    KeyListenerInit();
                } else {
                    // User did not enable Bluetooth or an error occured
                    Log.d(TAG, "BT not enabled");
                    Toast.makeText(getActivity(), R.string.bt_not_enabled_leaving,
                            Toast.LENGTH_LONG).show();
                    getActivity().finish();
                }
                break;
            */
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


    public static int dpToPx(float dp, Context context) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, context.getResources().getDisplayMetrics());
    }

    public static float pixelsToSp(Context context, float px) {
        float scaledDensity = context.getResources().getDisplayMetrics().scaledDensity;
        return px / scaledDensity;
    }

}
