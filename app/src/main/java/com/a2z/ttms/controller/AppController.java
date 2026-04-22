package com.a2z.ttms.controller;

import static android.Manifest.permission.BLUETOOTH;
import static android.Manifest.permission.BLUETOOTH_ADMIN;
import static android.Manifest.permission.READ_PHONE_STATE;
import static android.content.Context.LOCATION_SERVICE;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

import java.util.Calendar;
import java.util.Date;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.telephony.SmsManager;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;

import com.a2z.ttms.ApplicationUtils;
import com.google.firebase.messaging.RemoteMessage;
import com.a2z.ttms.ListClass;
import com.a2z.ttms.MainActivity;
import com.a2z.ttms.R;
import com.a2z.ttms.ReceiptValidator;
import com.a2z.ttms.SlipModelUtils;
import com.a2z.ttms.adapters.VehicleTypeAdapter;
import com.a2z.ttms.blue.BluetoothService;
import com.a2z.ttms.blue.Command;
import com.a2z.ttms.blue.PrintPicture;
import com.a2z.ttms.blue.PrinterCommand;
import com.a2z.ttms.db.DBHelper;
import com.a2z.ttms.fragments.FragmentDashboard;
import com.a2z.ttms.fragments.FragmentPrint;
import com.a2z.ttms.fragments.FragmentVehicleInfo;
import com.a2z.ttms.fragments.FragmentVehicleType;
import com.a2z.ttms.fragments.FragmentViolationInfo;
import com.a2z.ttms.log.MyLogger;
import com.a2z.ttms.model.BillModel;
import com.a2z.ttms.model.OfflineModel;
import com.a2z.ttms.model.PrintingObject;
import com.a2z.ttms.sp.SP;
import com.a2z.ttms.utils.DataUtil;
import com.pos.sdk.DeviceManager;
import com.pos.sdk.DevicesFactory;
import com.pos.sdk.callback.ResultCallback;
import com.pos.sdk.printer.PrinterDevice;
import com.pos.sdk.printer.PrinterState;
import com.pos.sdk.printer.param.BarCodePrintItemParam;
import com.pos.sdk.printer.param.BitmapPrintItemParam;
import com.pos.sdk.printer.param.PrintItemAlign;
import com.pos.sdk.printer.param.QrPrintItemParam;
import com.pos.sdk.printer.param.TextPrintItemParam;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import zj.com.customize.sdk.Other;

public class AppController {
    public static final String TAG = "Main_Activity";
    public BluetoothAdapter mBluetoothAdapter = null;
    public BluetoothSocket mSocket;
    public BluetoothDevice mDevice;
    public boolean mIsConnected;
    boolean SingleSim = true;
    public static int smsSendNo = 1;
    int SendingMessageID = 0;


    Context context;
    public static final String DEVICE_NAME = "device_name";
    public static final String TOAST = "toast";
    public PrinterDevice mPrinter;
    public String mConnectedDeviceName = null;
    public boolean isCallAgain = true;
    public BluetoothService mService = null;
    int fontThreshold36 = 36;
    int fontThreshold22 = 22;
    int fontThreshold18 = 18;
    int fontThreshold = 22;

    public boolean checkPermission(Context context) {
        int result2 = ContextCompat.checkSelfPermission(context, BLUETOOTH);
        return result2 == PackageManager.PERMISSION_GRANTED;
    }


    public void requestPermissions(Activity context) {
        ActivityCompat.requestPermissions(context, new
                String[]{BLUETOOTH, BLUETOOTH_ADMIN}, Constants.RequestPermissionCode);
    }

    public void turnOnLocation(Context context) {
        LocationManager locationManager = (LocationManager) context.getSystemService(LOCATION_SERVICE);
        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            context.startActivity(intent);
        }
    }

    public void abc(Context context){
        final Handler handler = new Handler();
        final int delay = 5000; // 5 seconds
        Context newContext = context.getApplicationContext();  // Or re-create context if needed

        handler.postDelayed(new Runnable() {
            public void run() {

                DevicesFactory.create(newContext, new ResultCallback<DeviceManager>() {
                    @Override
                    public void onFinish(DeviceManager deviceManager) {
                        Log.d(TAG, "onFinish: ");
                        mPrinter = deviceManager.getPrintDevice();


                    }

                    @Override
                    public void onError(int i, String s) {
                        Log.d(TAG, "onError: " + i + "," + s);

                    }
                });
                handler.postDelayed(this, delay); // Repeat every 5 seconds
            }
        }, delay);
    }



        public ProgressDialog progressDialog;

        public void startInitProcess(Context context) {
            // Show the ProgressDialog when the process starts
            progressDialog = new ProgressDialog(context);
            progressDialog.setMessage("Initializing...");
            progressDialog.setCancelable(false);
            if (!progressDialog.isShowing()) {
                progressDialog.show();
            }

            Context newContext = context.getApplicationContext();  // Or re-create context if needed

            DevicesFactory.create(newContext, new ResultCallback<DeviceManager>() {
//            DevicesFactory.create(context, new ResultCallback<DeviceManager>() {
                @Override
                public void onFinish(DeviceManager deviceManager) {
                    Log.d(TAG, "onFinish: ");
                    mPrinter = deviceManager.getPrintDevice();
                    if( mPrinter.getPrinterState().getStateCode()==32){
                        Toast.makeText(context, mPrinter.getPrinterState().getStateMsg(), Toast.LENGTH_SHORT).show();

                    }
//                    Toast.makeText(context, mPrinter.getPrinterState().getStateMsg(), Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "ExceptionstartInitProcess: "+mPrinter.getPrinterState().toString());
                    // Dismiss the ProgressDialog after the process completes
                    if (progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }
                }

                @Override
                public void onError(int i, String s) {
                    Log.d(TAG, "onError: " + i + "," + s);

                    // Dismiss the ProgressDialog in case of error
                    if (progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }
                }
            });
        }


//    public void startInitProcess(Context context) {
//        DevicesFactory.create(context, new ResultCallback<DeviceManager>() {
//            @Override
//            public void onFinish(DeviceManager deviceManager) {
//                Log.d(TAG, "onFinish: ");
////                Log.d(TAG, deviceManager.getPrintDevice().toString());
//                mPrinter = deviceManager.getPrintDevice();
//            }
//
//            @Override
//            public void onError(int i, String s) {
//                Log.d(TAG, "onError: " + i + "," + s);
//            }
//        });
//    }

    public void releasePrinter() {
        if (mPrinter != null) {
//            DevicesFactory.release();
        }
    }

    public void KeyListenerInit(Context context) {
        mService = new BluetoothService(context, mHandler);
    }

    public void ProcessPrinting(Context context, FragmentActivity getActivity, ArrayList<PrintingObject> PrintingList) {
        //init printer.

        try {
            for (PrintingObject printingObject : PrintingList) {
                if (printingObject.getDeviceType() == Constants.DEVICE_TYPE_HHU) {
                    PrintDataType1(context, printingObject);
                } else if (printingObject.getDeviceType() == Constants.DEVICE_TYPE_MOBILE) {
                    PrintDataType2(context, printingObject);
                }
            }
            if(ApplicationUtils.isHHU(getActivity)){
                if( mPrinter.getPrinterState().getStateCode()==32){
                    Toast.makeText(context, "Lack of Paper", Toast.LENGTH_SHORT).show();
                }
            }
                clearAndNavigate(getActivity);

        } catch (Exception e) {
            Toast.makeText(context, e.getMessage(), Toast.LENGTH_SHORT).show();
            MyLogger.error("Exception", "getMessage : " + e.getMessage());
        }
    }


    public void clearSP(Context getActivity) {
        try {

            SP sp = new SP();
            //screen 2 start
            sp.clearPreference(getActivity, Constants.isVehicleRegistered);
            sp.clearPreference(getActivity, Constants.spCash);
            sp.clearPreference(getActivity, Constants.spDoc);
            sp.clearPreference(getActivity, Constants.spImpound);
            sp.clearPreference(getActivity, Constants.spTicketAction_ID);
            sp.clearPreference(getActivity, Constants.spIsVehicleRegistered);
            sp.clearPreference(getActivity, Constants.spDocTypeId);
            sp.clearPreference(getActivity, Constants.spDocType);
            sp.clearPreference(getActivity, Constants.spVehicleDistrictName);
            sp.clearPreference(getActivity, Constants.spVehicleDistrictId);
            sp.clearPreference(getActivity, Constants.spRadioButtonRegBook);
            sp.clearPreference(getActivity, Constants.spRadioButtonRoutePermit);
            sp.clearPreference(getActivity, Constants.spLicense);
            sp.clearPreference(getActivity, Constants.spTerminalName);
            sp.clearPreference(getActivity, Constants.spTerminalId);
            sp.clearPreference(getActivity, Constants.et1);
            sp.clearPreference(getActivity, Constants.et2);
            sp.clearPreference(getActivity, Constants.et3);
            //screen 2 end


            //screen 1 start
            sp.clearPreference(getActivity, Constants.underAge);
            sp.clearPreference(getActivity, Constants.isPakistani);
            sp.clearPreference(getActivity, Constants.isMale);
            sp.clearPreference(getActivity, Constants.isDriver);
            sp.clearPreference(getActivity, Constants.etCNIC);
            sp.clearPreference(getActivity, Constants.etNAME);
            sp.clearPreference(getActivity, Constants.etLic);
            sp.clearPreference(getActivity, Constants.etMbl);
            sp.clearPreference(getActivity, Constants.etComments);
            sp.clearPreference(getActivity, Constants.spinnerId);
            sp.clearPreference(getActivity, Constants.spinnerName);
////Screen 1 End

        } catch (Exception e) {


        }
    }

    public void clearAndNavigate(FragmentActivity getActivity) {

        if (mService != null) {
            mService.stop();
        }

        FragmentManager fragmentManager = getActivity.getSupportFragmentManager();
        fragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);

        clearAllLists();
        FragmentPrint.strTicketNo = "";
        MainActivity.isDashboard = false;
        MainActivity.isWebView = false;
        getActivity.finish();
        Intent intent = new Intent(getActivity, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        getActivity.startActivity(intent); // Start the launcher activity to reopen the app
        clearSP(getActivity);
    }

    public void clearAllLists() {
        ListClass.violationsObjectsList.clear();
        ListClass.printingList.clear();
        ListClass.GrandTotal.clear();
        ListClass.ticketObjectList.clear();
        ListClass.OfflineModelList.clear();
        ListClass.mappingList.clear();
        ListClass.violationList.clear();
        ListClass.categoryList.clear();
        ListClass.billList.clear();
        ListClass.testList.clear();
        ListClass.vehicleList.clear();
        ListClass.subViolationList.clear();
        if (FragmentVehicleInfo.etDocNo != null) {
            FragmentVehicleInfo.etDocNo.setText("");
        }
        VehicleTypeAdapter.selectedVehicleType = -1;
        FragmentViolationInfo.violationModelList = null;
        FragmentVehicleType.VehicleCategory_ID = 0;
        FragmentVehicleType.VehicleType_ID = 0;


    }

    public boolean hideKeyboard(FragmentActivity getActivity) {
        View view1 = getActivity.getCurrentFocus();
        boolean isHide = false;
        if (view1 != null) {
            InputMethodManager imm = (InputMethodManager) getActivity.getSystemService(Context.INPUT_METHOD_SERVICE);
            isHide = imm.hideSoftInputFromWindow(view1.getWindowToken(), 0);
        }
        return isHide;
    }

    private void reconnectToDevice() {
        try {
            // Code to reinitialize or reconnect the device
            mPrinter = DevicesFactory.getDeviceManager().getPrintDevice();
            Toast.makeText(context, "Reconnected to the device successfully", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(context, "Failed to reconnect: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    public void PrintDataType1(Context context, PrintingObject printingObject) {
        SlipModelUtils slip = new SlipModelUtils();
        Bundle bundle = new Bundle();
        if (mPrinter == null) {
            try {
                mPrinter = DevicesFactory.getDeviceManager().getPrintDevice();
            } catch (Exception e) {
//                abc(context);

//                mPrinter = null;
//                mPrinter = DevicesFactory.getDeviceManager().getPrintDevice();

//                startInitProcess(context);
//                reconnectToDevice();

                // Log the exception details
                Toast.makeText(context, "An error occurred: " + e.getMessage(), Toast.LENGTH_LONG).show();
                Log.e("PrinterError", "Exception: " + e.getMessage(), e);

                // Check if DeadObjectException is the cause of this exception
                Throwable cause = e.getCause();
                while (cause != null) {
                    if (cause instanceof android.os.DeadObjectException) {
                        mPrinter=null;
                        mPrinter.clearBufferArea();
//                        if (mPrinter != null) {
////                            mPrinter.close();  // Or any method to release resources
//                            mPrinter = null;
//                        }
                        DevicesFactory.release();
//                        DeviceManager D= new DeviceManager();
//                        if (deviceManager != null) {
//                            deviceManager.close();  // Close or reset DeviceManager
//                        }
//
                        // Handle DeadObjectException
                        Toast.makeText(context, "Device connection lost, attempting to reconnect...", Toast.LENGTH_LONG).show();
                        Context newContext = context.getApplicationContext();  // Or re-create context if needed
                        DevicesFactory.create(newContext, new ResultCallback<DeviceManager>() {
                            @Override
                            public void onFinish(DeviceManager deviceManager) {
                                mPrinter = deviceManager.getPrintDevice();
                            }

                            @Override
                            public void onError(int i, String s) {
                                Log.e("DeviceManager", "Error: " + s);
                            }
                        });

//                        DevicesFactory.create(context, new ResultCallback<DeviceManager>() {
//                            @Override
//                            public void onFinish(DeviceManager deviceManager) {
//                                mPrinter = deviceManager.getPrintDevice();
//                            }
//
//                            @Override
//                            public void onError(int i, String s) {
//                            }
//                        });

                        //                        reconnectToDevice();
//                        abc(context);
//                        startInitProcess2(context);

                        break; // Break out of the loop once handled
                    }
                    cause = cause.getCause(); // Move to the next cause in the chain
                }
            }

//            try {
//
//                mPrinter = DevicesFactory.getDeviceManager().getPrintDevice();
//            } catch (Exception e) {
//                mPrinter = null;
//                startInitProcess(context);
//                reconnectToDevice();
//                // Handle all exceptions here, including DeadObjectException
//                Toast.makeText(context, "An error occurred: " + e.getMessage(), Toast.LENGTH_LONG).show();
//                Log.e("PrinterError", "Exception: " + e.getMessage(), e);
//
//                if (e instanceof android.os.DeadObjectException) {
//                    // Additional handling for DeadObjectException if necessary
//                    Toast.makeText(context, "Device connection lost, attempting to reconnect...", Toast.LENGTH_LONG).show();
//                    reconnectToDevice();
//                }
//            }
//            try {
//                mPrinter = DevicesFactory.getDeviceManager().getPrintDevice();
//            } catch (Exception e) {
//                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
//            }
        }
        try {
            switch (printingObject.getDataType()) {
                case Constants.DATA_TYPE_TEXT: //Text Handling
                    switch (printingObject.getTextAlignment()) {
                        case Constants.ALIGN_LEFT:
                            mPrinter.addTextPrintItem(slip.addTextOnePrint(printingObject.getData(), printingObject.isBold(), printingObject.getFontSize(), PrintItemAlign.LEFT));
                            break;
                        case Constants.ALIGN_CENTER:
                            mPrinter.addTextPrintItem(slip.addTextOnePrint(printingObject.getData(), printingObject.isBold(), printingObject.getFontSize(), PrintItemAlign.CENTER));
                            break;
                        case Constants.ALIGN_RIGHT:
                            mPrinter.addTextPrintItem(slip.addTextOnePrint(printingObject.getData(), printingObject.isBold(), printingObject.getFontSize(), PrintItemAlign.RIGHT));
                            break;

                    }
                    break;
                case Constants.DATA_TYPE_BARCODE: //Bar Code.
                    Log.e("", ReceiptValidator.md5(printingObject.getData()) + " : " + printingObject.getBarCodeWidth());
                    switch (printingObject.getTextAlignment()) {

                        case Constants.ALIGN_LEFT:
                            addQRCode(ReceiptValidator.md5(printingObject.getData()), printingObject.getFontSize(), PrintItemAlign.LEFT);
//                            addBarCode(printingObject.getBarCodeWidth(), printingObject.getBarCodeHeight(), printingObject.getData(), PrintItemAlign.LEFT);
                            break;
                        case Constants.ALIGN_CENTER:
                            addQRCode(ReceiptValidator.md5(printingObject.getData()), printingObject.getFontSize(), PrintItemAlign.CENTER);
//                            addBarCode(printingObject.getBarCodeWidth(), printingObject.getBarCodeHeight(), printingObject.getData(), PrintItemAlign.CENTER);
                            break;
                        case Constants.ALIGN_RIGHT:
                            addQRCode(ReceiptValidator.md5(printingObject.getData()), printingObject.getFontSize(), PrintItemAlign.RIGHT);
//                            addBarCode(printingObject.getBarCodeWidth(), printingObject.getBarCodeHeight(), printingObject.getData(), PrintItemAlign.RIGHT);
                            break;

                    }
                    break;
                case Constants.DATA_TYPE_IMAGE: //Image
                    switch (printingObject.getTextAlignment()) {
                        case Constants.ALIGN_LEFT:
                            addBitmap(context, printingObject.getBitmapWidth(), printingObject.getBitmapHeight(), PrintItemAlign.LEFT, "image/" + printingObject.getData() + ".bmp");

//                            addBitmap(context, printingObject.getBitmapWidth(), printingObject.getBitmapHeight(), PrintItemAlign.LEFT, "image/test.jpg");
                            break;
                        case Constants.ALIGN_CENTER:
                            addBitmap(context, printingObject.getBitmapWidth(), printingObject.getBitmapHeight(), PrintItemAlign.CENTER, "image/" + printingObject.getData() + ".bmp");
//                            addBitmap(context, printingObject.getBitmapWidth(), printingObject.getBitmapHeight(), PrintItemAlign.CENTER, "image/test.jpg");
                            break;
                        case Constants.ALIGN_RIGHT:
                            addBitmap(context, printingObject.getBitmapWidth(), printingObject.getBitmapHeight(), PrintItemAlign.RIGHT, "image/" + printingObject.getData() + ".bmp");

//                            addBitmap(context, printingObject.getBitmapWidth(), printingObject.getBitmapHeight(), PrintItemAlign.RIGHT, "image/test.jpg");
                            break;
                    }
                    break;
            }
            int gray = 0x10;//10 16
            String density = new SP().loadPreferences(context, "density");

            if (density.equals(Constants.empty) || density.equals("10")) {
                gray = 0x10;//10 16
            } else if (density.equals("20")) {
                gray += 0x10;//20 32
            } else if (density.equals("30")) {
                gray += 0x10;//20 32
                gray += 0x10;//30 48
            } else if (density.equals("40")) {
                gray += 0x10;//20 32
                gray += 0x10;//30 48
                gray += 0x10;//40 64
            }

            Log.e("mPrintergray", "" + gray);
            mPrinter.setPrinterGray(gray);


            if (printingObject.getDelayInMilli() > 0) {
                try {
                    Thread.sleep(printingObject.getDelayInMilli());
                    mPrinter.printSync(bundle);
                } catch (InterruptedException e) {
                    MyLogger.error("Exception : ", "InterruptedException: " + e.getMessage());

                    e.printStackTrace();
                }
            } else {
                mPrinter.printSync(bundle);
            }

            if (printingObject.isBeep()) {
                DevicesFactory.getDeviceManager().getBeepDevice().beep(0);
            }


        } catch (Exception e) {
            Toast.makeText(context, ""+e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }

    }


    public void PrintDataType2(Context context, PrintingObject printingObject) {
        int fontType = 0;
        int fontSizeHeight = 0;
        int fontSizeWidth = 0;
        if (mService == null) {
            try {
                mService = new BluetoothService(context, mHandler);
                mService.start();
            } catch (Exception e) {
                Toast.makeText(context, "Ex in PrintDataType2" + e.getMessage(), Toast.LENGTH_LONG).show();

            }
        }


        switch (printingObject.getDataType()) {
            case Constants.DATA_TYPE_TEXT: //Text Handling
                switch (printingObject.getTextAlignment()) {
                    case Constants.ALIGN_LEFT:
                        if (printingObject.getFontSize() == fontThreshold36) {
                            Command.ESC_Align[2] = 0x00;// left align
                            SendDataByte(Command.ESC_Align);
                            fontSizeHeight = 2;
                            fontSizeWidth = 1;
                            fontType = 1;

                        } else if (printingObject.getFontSize() == fontThreshold22) {
                            Command.ESC_Align[2] = 0x00;
                            SendDataByte(Command.ESC_Align);
                            fontSizeHeight = 0;
                            fontSizeWidth = 0;
                            fontType = 0;
                        } else if (printingObject.getFontSize() == fontThreshold18) {
                            Command.ESC_Align[2] = 0x00; //left align
                            SendDataByte(Command.ESC_Align);
                            fontSizeHeight = 0;
                            fontSizeWidth = 0;
                            fontType = 0;

                        }

                        if (printingObject.getDelayInMilli() > 0) {
                            try {
                                Thread.sleep(printingObject.getDelayInMilli());
                                SendDataByte(PrinterCommand.POS_Print_Text(printingObject.getData(), "GBK", 0, fontSizeWidth, fontSizeHeight, fontType));
                                SendDataByte(Command.LF);
                            } catch (InterruptedException e) {
                                MyLogger.error("Exception : ", "InterruptedException: " + e.getMessage());
                                e.printStackTrace();
                            }
                        } else {
                            SendDataByte(PrinterCommand.POS_Print_Text(printingObject.getData(), "GBK", 0, fontSizeWidth, fontSizeHeight, fontType));
                            SendDataByte(Command.LF);
                        }
                        break;
                    case Constants.ALIGN_CENTER:

                        if (printingObject.getFontSize() == fontThreshold36) {
                            Command.ESC_Align[2] = 0x01;// center align
                            SendDataByte(Command.ESC_Align);
                            fontSizeHeight = 2;
                            fontSizeWidth = 1;
                            fontType = 1;

                        } else if (printingObject.getFontSize() == fontThreshold22) {
                            Command.ESC_Align[2] = 0x01;
                            SendDataByte(Command.ESC_Align);
                            fontSizeHeight = 0;
                            fontSizeWidth = 1;
                            fontType = 1;
                        } else if (printingObject.getFontSize() == fontThreshold18) {
                            Command.ESC_Align[2] = 0x01; //center align
                            SendDataByte(Command.ESC_Align);
                            fontSizeHeight = 0;
                            fontSizeWidth = 0;
                            fontType = 0;

                        }

                        if (printingObject.getDelayInMilli() > 0) {
                            try {
                                Thread.sleep(printingObject.getDelayInMilli());
                                MyLogger.error("Delay If", printingObject.getData());
                                SendDataByte(PrinterCommand.POS_Print_Text(printingObject.getData(), "GBK", 0, fontSizeWidth, fontSizeHeight, fontType));
                                SendDataByte(Command.LF);
                            } catch (InterruptedException e) {
                                MyLogger.error("Exception : ", "InterruptedException: " + e.getMessage());

                                e.printStackTrace();
                            }
                        } else {
                            MyLogger.error("printingObject.getData", printingObject.getData());
                            SendDataByte(PrinterCommand.POS_Print_Text(printingObject.getData(), "GBK", 0, fontSizeWidth, fontSizeHeight, fontType));
                            SendDataByte(Command.LF);
                        }

                        break;
                    case Constants.ALIGN_RIGHT:

                        if (printingObject.getFontSize() == fontThreshold36) {
                            Command.ESC_Align[2] = 0x02;//right align
                            SendDataByte(Command.ESC_Align);
                            fontSizeHeight = 2;
                            fontSizeWidth = 1;
                            fontType = 1;

                        } else if (printingObject.getFontSize() == fontThreshold22) {
                            Command.ESC_Align[2] = 0x02;//right align
                            SendDataByte(Command.ESC_Align);
                            fontSizeHeight = 0;
                            fontSizeWidth = 1;
                            fontType = 1;
                        } else if (printingObject.getFontSize() == fontThreshold18) {
                            Command.ESC_Align[2] = 0x02;//right align
                            SendDataByte(Command.ESC_Align);
                            fontSizeHeight = 0;
                            fontSizeWidth = 0;
                            fontType = 0;

                        }


                        if (printingObject.getDelayInMilli() > 0) {
                            try {
                                Thread.sleep(printingObject.getDelayInMilli());
                                SendDataByte(PrinterCommand.POS_Print_Text(printingObject.getData(), "GBK", 0, fontSizeWidth, fontSizeHeight, fontType));
                                SendDataByte(Command.LF);
                            } catch (InterruptedException e) {
                                MyLogger.error("Exception : ", "InterruptedException: " + e.getMessage());

                                e.printStackTrace();
                            }
                        } else {
                            SendDataByte(PrinterCommand.POS_Print_Text(printingObject.getData(), "GBK", 0, fontSizeWidth, fontSizeHeight, fontType));
                            SendDataByte(Command.LF);
                        }
                }
                break;
            case Constants.DATA_TYPE_BARCODE: //Bar Code./QRCODE

                int qrCodeMagnify = 0;
                if (printingObject.getFontSize() > 50) {
                    qrCodeMagnify = 8;
                } else {
                    qrCodeMagnify = 4;
                }
                byte[] code = PrinterCommand.getBarCommand(ReceiptValidator.md5(printingObject.getData()), 1,
                        1, qrCodeMagnify);
                SendDataByte(new byte[]{0x1b, 0x61, 0x01});
                SendDataByte(code);
                break;
            case Constants.DATA_TYPE_IMAGE: //Image
                if (printingObject.getFontSize() > 384) {
                    printingObject.setFontSize(384);
                }
                switch (printingObject.getTextAlignment()) {
                    case Constants.ALIGN_LEFT:
//                        Print_BMP(context);
                        printImage(context, printingObject.getData(), printingObject.getFontSize());
//                        printImage(context, "kp", printingObject.getFontSize());
                        break;
                    case Constants.ALIGN_CENTER:
//                        printImage(context, "kp", printingObject.getFontSize());
                        printImage(context, printingObject.getData(), printingObject.getFontSize());
//                        Print_BMP(context);
                        break;
                    case Constants.ALIGN_RIGHT:
//                        printImage(context,"kp", printingObject.getFontSize());
                        printImage(context, printingObject.getData(), printingObject.getFontSize());
//                        Print_BMP(context);
                        break;
                }
                //Set Below line for Image printing, Data column contains the image name.
//                mPrinter.addTextPrintItem(slip.addTextOnePrint(PrintnigObject.Data, PrintnigObject.IsBold, PrintnigObject.FontSize, PrintItemAlign.CENTER));
                break;
        }


    }

    public void addBarCode(int width, int height, String content, PrintItemAlign itemAlign) {
        BarCodePrintItemParam barCodePrintItemParam = new BarCodePrintItemParam();
        barCodePrintItemParam.setBarcodeContent(content);
        barCodePrintItemParam.setHeight(height);
        barCodePrintItemParam.setWidth(width);
        barCodePrintItemParam.setItemAlign(itemAlign);
        try {
            mPrinter.addBarCodePrintItem(barCodePrintItemParam);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addBitmap(Context requireActivity, int bitmapWidth, int bitmapHeight, PrintItemAlign bitmapAlign, String fileName) {
        Log.e("fileName", fileName);
        try {
            BitmapPrintItemParam printItemParam = new BitmapPrintItemParam();
            printItemParam.setBitmap(DataUtil.inputStream2byte(requireActivity.getAssets().open(fileName)));
//            printItemParam.setHeight(bitmapHeight);
//            printItemParam.setWidth(bitmapWidth);
            printItemParam.setItemAlign(bitmapAlign);
            mPrinter.addBitmapPrintItem(printItemParam);
        } catch (Exception e) {
            e.printStackTrace();
        }
//        showNormalMessage("add bitmap finish");
    }

    private TextPrintItemParam addLines(int lines) {
        StringBuffer sb = new StringBuffer();
        TextPrintItemParam t1 = new TextPrintItemParam();
        for (int i = 0; i < lines; i++) {
            sb.append("\n");
        }
        t1.setContent(sb.toString());
        return t1;
    }

    public void addQRCode(String data, int width, PrintItemAlign itemAlign) {
        Log.e("addQRCodeWidth", "" + width);
        Log.e("addQRCodeWidth", "" + itemAlign);
        QrPrintItemParam qrPrintItemParam = new QrPrintItemParam();
        qrPrintItemParam.setQRCode(data);
        qrPrintItemParam.setItemAlign(itemAlign);
        qrPrintItemParam.setQrWidth(width);

        try {
            mPrinter.addQrPrintItemParam(qrPrintItemParam);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void printSync(String str) {
        try {
            long begin = System.currentTimeMillis();
            SlipModelUtils slip = new SlipModelUtils();
            try {
                mPrinter.addTextPrintItem(slip.addTextOnePrint(str, true, 32, PrintItemAlign.CENTER));
                Bundle bundle = new Bundle();
                //you can also set grayscale here
                //bundle.putInt(PrinterParamTag.TAG_PRINT_GRAY, 0x18);
                PrinterState printerState = mPrinter.printSync(bundle);
            } catch (Exception e) {
                e.printStackTrace();
            }

//            showNormalMessage(String.format("result is %d,msg is %s", printerState.getStateCode(), printerState.getStateMsg()));
//            showNormalMessage("spend time:" + (System.currentTimeMillis() - begin));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void addTestData(String str) {
        long begin = System.currentTimeMillis();
        SlipModelUtils slip = new SlipModelUtils();
        try {
            mPrinter.addTextPrintItem(slip.addTextOnePrint(str, true, 32, PrintItemAlign.CENTER));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addTestData(List<BillModel> billModel) {
        long begin = System.currentTimeMillis();
        SlipModelUtils slip = new SlipModelUtils();
        try {


            String violation = "Violator Name :" + billModel.get(0).violation + "\n";
            String ticketingOfficer = "Ticketing Officer : Admin" + "\n";
            String ticketNo = "Ticket No : 12345" + "\n";
            String vehicleType = "Vehicle Type :" + billModel.get(0).getVehicleType() + "\n";
            String vehicleNo = "Vehicle No :" + billModel.get(1).getVehicleNo() + "\n";
            String documentType = "Document Type :" + billModel.get(1).getDocumentType() + "\n";
            String primaryChallanAmount = "Challan Amount :" + billModel.get(0).getTotalAmount() + "\n";
            String totalAmount = "Total Amount :" + billModel.get(0).getTotalAmount() + "\n";

//            mPrinter.addBitmapPrintItem(slip.addBitmapItem(requireContext(), "logo.png"));
            SimpleDateFormat formatter = new SimpleDateFormat("dd-MMM-yy hh:mmaa");
            Date curDate = new Date(System.currentTimeMillis());
            String str = formatter.format(curDate);
//            String printedDate = "Printed Date  :" + str ;
            String issuanceDate = "Issuance Date :" + str;
//            String violation = "Violation :" + billModel.violation ;
//            String trafficSection = "Traffic Section :" + billModel.trafficSection ;
//            String ticketingOfficer = "Ticketing Officer :" + billModel.ticketingOfficer ;
//            String offenderName = "Offender Name :" + billModel.offenderName ;
//            String bookNo = "Book No :" + billModel.bookNo ;
//            String ticketNo = "Ticket No :" + billModel.ticketNo ;
//            String vehicleType = "Vehicle Type :" + billModel.vehicleType ;
//            String vehicleNo = "Vehicle No :" + billModel.vehicleNo;
//            String documentType = "Document Type :" + billModel.documentType ;
//            String documentNo = "Document No :" + billModel.documentNo ;
//            String mobileNo = "Mobile No :" + billModel.mobileNo ;
//            String primaryChallanAmount = "Primary Challan Amount :" + billModel.primaryChallanAmount ;
//            String secondaryChallanAmount = "Secondary Challan Amount :" + billModel.secondaryChallanAmount ;
//            String secondaryChallanTicket = "Secondary Challan Ticket :" + billModel.secondaryChallanTicket ;
//            String serviceCharges = "Service Charges:" + billModel.serviceCharges;
//            String totalAmount = "Total Amount :" + billModel.totalAmount ;


            mPrinter.addTextPrintItem(slip.addTextOnePrint(" Traffic Ticket", true, 32, PrintItemAlign.CENTER));
            mPrinter.addTextPrintItem(slip.addTextOnePrint("   Management   ", true, 32, PrintItemAlign.CENTER));
            mPrinter.addTextPrintItem(slip.addTextOnePrint("    System KP   ", true, 32, PrintItemAlign.CENTER));
            mPrinter.addTextPrintItem(slip.addTextOnePrint("    E-Challan  ", true, 32, PrintItemAlign.CENTER));
//            addLineHa(slip);
//            mPrinter.addTextPrintItem(slip.addTextOnePrint(printedDate, false, -1, PrintItemAlign.LEFT));
            mPrinter.addTextPrintItem(slip.addTextOnePrint(issuanceDate, false, -1, PrintItemAlign.LEFT));
            mPrinter.addTextPrintItem(slip.addTextOnePrint(violation, false, -1, PrintItemAlign.LEFT));

//            mPrinter.addTextPrintItem(slip.addTextOnePrint(trafficSection, false, -1, PrintItemAlign.LEFT));
            mPrinter.addTextPrintItem(slip.addTextOnePrint(ticketingOfficer, false, -1, PrintItemAlign.LEFT));
//            mPrinter.addTextPrintItem(slip.addTextOnePrint(offenderName, false, -1, PrintItemAlign.LEFT));
//            mPrinter.addTextPrintItem(slip.addTextOnePrint(bookNo, false, -1, PrintItemAlign.LEFT));
            mPrinter.addTextPrintItem(slip.addTextOnePrint(ticketNo, false, -1, PrintItemAlign.LEFT));
            mPrinter.addTextPrintItem(slip.addTextOnePrint(vehicleType, false, -1, PrintItemAlign.LEFT));
            mPrinter.addTextPrintItem(slip.addTextOnePrint(vehicleNo, false, -1, PrintItemAlign.LEFT));
            mPrinter.addTextPrintItem(slip.addTextOnePrint(documentType, false, -1, PrintItemAlign.LEFT));
//            mPrinter.addTextPrintItem(slip.addTextOnePrint(documentNo, false, -1, PrintItemAlign.LEFT));
//            mPrinter.addTextPrintItem(slip.addTextOnePrint(mobileNo, false, -1, PrintItemAlign.LEFT));
            mPrinter.addTextPrintItem(slip.addTextOnePrint(primaryChallanAmount, false, -1, PrintItemAlign.LEFT));
//            mPrinter.addTextPrintItem(slip.addTextOnePrint(secondaryChallanAmount, false, -1, PrintItemAlign.LEFT));
//            mPrinter.addTextPrintItem(slip.addTextOnePrint(secondaryChallanTicket, false, -1, PrintItemAlign.LEFT));
//            mPrinter.addTextPrintItem(slip.addTextOnePrint(serviceCharges, false, -1, PrintItemAlign.LEFT));
            mPrinter.addTextPrintItem(slip.addTextOnePrint(totalAmount, false, -1, PrintItemAlign.LEFT));


//            mPrinter.addMultipleTextPrintItem(slip.addLeftAndRightItem("TRAIH：01.07.2013", "SAAT:12：30", null));
//            mPrinter.addMultipleTextPrintItem(slip.addLeftAndRightItem("TERMINAL NO.", "00020004", null));
//            mPrinter.addMultipleTextPrintItem(slip.addLeftAndRightItem("OPERATOR NO.", "01", null));
//            mPrinter.addMultipleTextPrintItem(slip.addLeftAndRightItem("ACQUIRER:", "25350344", null));
//            mPrinter.addMultipleTextPrintItem(slip.addLeftAndRightItem("ISSUER:", "90880060", null));
//            mPrinter.addMultipleTextPrintItem(slip.addLeftAndRightItem("CARD NO.", "6214094******0008", -1, 32, new float[]{1, 3}));
//            mPrinter.addMultipleTextPrintItem(slip.addLeftAndRightItem("EXP DATE:", "3010", null));
//            mPrinter.addTextPrintItem(slip.addTextOnePrint("TRANS TYPE:", false, -1, PrintItemAlign.LEFT));
//            mPrinter.addTextPrintItem(slip.addTextOnePrint("SALE", true, 36, PrintItemAlign.RIGHT));
//            mPrinter.addMultipleTextPrintItem(slip.addLeftAndRightItem("BATCH NO.:", "000114", null));
//            mPrinter.addMultipleTextPrintItem(slip.addLeftAndRightItem("VOUCHER NO.", "000060", -1, 32, new float[]{1, 1}));
//            mPrinter.addMultipleTextPrintItem(slip.addLeftAndRightItem("REF NO.", "200507443660", -1, 32, new float[]{1, 1}));
//            mPrinter.addMultipleTextPrintItem(slip.addLeftAndRightItem("TRANS TIME.", "2020/05/07 16:27:55", null));
//            mPrinter.addMultipleTextPrintItem(slip.addLeftAndRightItem("AMOUNT", "HKD 150.00", 32, 32, null));
//            mPrinter.addTextPrintItem(slip.addTextOnePrint("SIGNATURE:", false, 16, PrintItemAlign.LEFT));
//            mPrinter.addBitmapPrintItem(slip.addBitmapItem(requireContext(), "sign.png"));
            mPrinter.addTextPrintItem(slip.addTextOnePrint("I ACKNOWLEDGE SATISFACTORY RECEIPT OF RELATIVE GOODS/SERVICES", false, 16, PrintItemAlign.CENTER));
            mPrinter.addTextPrintItem(slip.addTextOnePrint("", false, 16, PrintItemAlign.CENTER));
            mPrinter.addTextPrintItem(slip.addTextOnePrint("", false, 16, PrintItemAlign.CENTER));
            mPrinter.addTextPrintItem(slip.addTextOnePrint("", false, 16, PrintItemAlign.CENTER));
//            mPrinter.addTextPrintItem(addLines(2));
            long end = System.currentTimeMillis();
//            showNormalMessage("add addTestData slip finish : " + (end - begin) + "ms");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addTestData2(List<BillModel> billModel) {
        long begin = System.currentTimeMillis();
        SlipModelUtils slip = new SlipModelUtils();
        try {


            String violation = "Violator Name :" + billModel.get(0).violation + "\n";
            String ticketingOfficer = "Ticketing Officer : Admin" + "\n";
            String ticketNo = "Ticket No : 12345" + "\n";
            String vehicleType = "Vehicle Type :" + billModel.get(0).getVehicleType() + "\n";
            String vehicleNo = "Vehicle No :" + billModel.get(1).getVehicleNo() + "\n";
            String documentType = "Document Type :" + billModel.get(1).getDocumentType() + "\n";
            String amount = "Challan Amount :" + billModel.get(0).getTotalAmount() + "\n";
            String totalAmount = "Total Amount :" + billModel.get(0).getTotalAmount() + "\n";

            SimpleDateFormat formatter = new SimpleDateFormat("dd-MMM-yy hh:mmaa");
            Date curDate = new Date(System.currentTimeMillis());
            String str = formatter.format(curDate);
            String issuanceDate = "Issuance Date :" + str;
            mPrinter.addTextPrintItem(slip.addTextOnePrint(" Traffic Ticket", true, 32, PrintItemAlign.CENTER));
            mPrinter.addTextPrintItem(slip.addTextOnePrint("   Management   ", true, 32, PrintItemAlign.CENTER));
            mPrinter.addTextPrintItem(slip.addTextOnePrint("    System KP   ", true, 32, PrintItemAlign.CENTER));
            mPrinter.addTextPrintItem(slip.addTextOnePrint("    E-Challan  ", true, 32, PrintItemAlign.CENTER));
            mPrinter.addTextPrintItem(slip.addTextOnePrint(issuanceDate, false, -1, PrintItemAlign.LEFT));
            mPrinter.addTextPrintItem(slip.addTextOnePrint(violation, false, -1, PrintItemAlign.LEFT));
            mPrinter.addTextPrintItem(slip.addTextOnePrint(ticketingOfficer, false, -1, PrintItemAlign.LEFT));
            mPrinter.addTextPrintItem(slip.addTextOnePrint(ticketNo, false, -1, PrintItemAlign.LEFT));
            mPrinter.addTextPrintItem(slip.addTextOnePrint(vehicleType, false, -1, PrintItemAlign.LEFT));
            mPrinter.addTextPrintItem(slip.addTextOnePrint(vehicleNo, false, -1, PrintItemAlign.LEFT));
            mPrinter.addTextPrintItem(slip.addTextOnePrint(documentType, false, -1, PrintItemAlign.LEFT));
            mPrinter.addTextPrintItem(slip.addTextOnePrint(amount, false, -1, PrintItemAlign.LEFT));
            mPrinter.addTextPrintItem(slip.addTextOnePrint(totalAmount, false, -1, PrintItemAlign.LEFT));
            mPrinter.addTextPrintItem(slip.addTextOnePrint("", false, 16, PrintItemAlign.CENTER));
            mPrinter.addTextPrintItem(slip.addTextOnePrint("", false, 16, PrintItemAlign.CENTER));
            mPrinter.addTextPrintItem(slip.addTextOnePrint("", false, 16, PrintItemAlign.CENTER));
        } catch (Exception e) {
            MyLogger.error("", e.getMessage());
            e.printStackTrace();
        }
    }

    @SuppressLint("HandlerLeak")
    private final Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case Constants.MESSAGE_STATE_CHANGE:
//                      MyLogger.error("TAG00123", "Connected to " + msg.what);
//                      MyLogger.error("TAG00123", "Connected to " + msg.arg1);
//                      MyLogger.error("TAG00123", "Connected to " + msg.arg2);
                    switch (msg.arg1) {

                        case BluetoothService.STATE_CONNECTED:

//                            Toast.makeText(context, "Connected", Toast.LENGTH_LONG).show();
                            MyLogger.error("TAG001", "Connected to 123 : " + mConnectedDeviceName);

//                            ((MainActivity) context).loadFragment(
//                                    AppConstants.FragmentNames.print
//                            );

                            break;
                        case BluetoothService.STATE_CONNECTING:
//                            Toast.makeText(context, "Connecting...", Toast.LENGTH_LONG).show();
                            MyLogger.error("TAG001", "Connected to " + R.string.title_connecting);
                            break;
                        case BluetoothService.STATE_LISTEN:
                            MyLogger.error("TAG001", "Listening");
//                            Toast.makeText(context, "Listening...", Toast.LENGTH_LONG).show();
                            break;
                        case BluetoothService.STATE_NONE:
//                            Toast.makeText(context, "State none...", Toast.LENGTH_LONG).show();
                            MyLogger.error("TAG001", "Connected to " + R.string.title_not_connected);
                            break;
                    }
                    break;
                case Constants.MESSAGE_WRITE:

                    break;
                case Constants.MESSAGE_READ:

                    break;
                case Constants.MESSAGE_DEVICE_NAME:
                    // save the connected device's name
                    mConnectedDeviceName = msg.getData().getString(DEVICE_NAME);
                    isCallAgain = false;
                    MyLogger.error("TAG001", "Connected to 1 " + mConnectedDeviceName);
                    break;
                case Constants.MESSAGE_TOAST:
//
                    if (TOAST == "Device connection was lost" || TOAST == "Unable to connect device" || TOAST == "toast") {
                        MyLogger.error("TAG001", TOAST);
//                        Toast.makeText(context, TOAST, Toast.LENGTH_LONG).show();
//                        right.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.red)));
                    } else {
                        MyLogger.error("TAG001", TOAST);
//                        Toast.makeText(context, TOAST, Toast.LENGTH_LONG).show();
//                        right.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.green)));
                    }
                    break;
                case Constants.MESSAGE_CONNECTION_LOST:    //蓝牙已断开连接
                    MyLogger.error("TAG001", "Device connection was lost");
                    MyLogger.error("TAG001", TOAST);
//                      Toast.makeText(context, "Device connection was lost", Toast.LENGTH_LONG).show();
//                    right.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.red)));

                    //  btnAdd.setEnabled(false);
                    // MainActivity.bluetoth.setEnabled(true);

                    break;
                case Constants.MESSAGE_UNABLE_CONNECT:     //无法连接设备
                    MyLogger.error("TAG001", "Unable to connect device");
                    MyLogger.error("TAG001", TOAST);
//                      Toast.makeText(context, "Unable to connect device", Toast.LENGTH_LONG).show();
//                    right.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.red)));

                    break;
            }
        }
    };

    private void SendDataByte(byte[] data) {

        if (mService.getState() != BluetoothService.STATE_CONNECTED) {
            Toast.makeText(context, R.string.not_connected, Toast.LENGTH_LONG)
                    .show();
            return;
        }
        mService.write(data);
    }
/*    private void SendDataByte(byte[] data) {
//  MyLogger.error("IsConnected","mService.getState() "+mService.getState());
        if (mService.getState() != BluetoothService.STATE_CONNECTED) {
//            Toast.makeText(context, "not connected", Toast.LENGTH_LONG).show();
            return;
        }
        mService.write(data);
    }*/

    private void SendDataString(Context context, String data) {

        if (mService.getState() != BluetoothService.STATE_CONNECTED) {
//            right.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.red)));
            Toast.makeText(context, R.string.not_connected, Toast.LENGTH_LONG).show();
            return;
        }
        if (data.length() > 0) {
            try {
                mService.write(data.getBytes("GBK"));
            } catch (UnsupportedEncodingException e) {
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
    }

    public void PrintSalesSummary(String bName, String From, String To, String Balance,
                                  ArrayList<String> arrformatedDate, ArrayList<String> arrTotalTransactions, ArrayList<String> arrTotalAmount,
                                  ArrayList<String> arrGovernmentRevenueAmount) {

        SimpleDateFormat formatter = new SimpleDateFormat("dd-MMM-yy hh:mmaa");
        Date curDate = new Date(System.currentTimeMillis());
        String str = formatter.format(curDate);
        String date = "Print Time  : " + str + "\n\n"; //+ "\n\n\n\n\n\n";
        String RepFrom = "Report From : " + From + "\n"; //+ "\n\n\n\n\n\n";
        String REpTo = "Report To   : " + To + "\n"; //+ "\n\n\n\n\n\n";
        if (true) {

            try {

                SendDataByte(Command.ESC_Align);
                Command.GS_ExclamationMark[2] = 0x11;
                SendDataByte(Command.GS_ExclamationMark);
                SendDataByte("  Sales Summary \n\n".getBytes("GBK"));

                //SendDataByte("================================\n".getBytes("GBK"));
                Command.ESC_Align[2] = 0x00;
                SendDataByte(Command.ESC_Align);
                Command.GS_ExclamationMark[2] = 0x00;
                SendDataByte(Command.GS_ExclamationMark);
                String BName = bName + " \n";
                SendDataByte(BName.getBytes("GBK"));
                SendDataByte(RepFrom.getBytes("GBK"));
                SendDataByte(REpTo.getBytes("GBK"));
                SendDataByte(date.getBytes("GBK"));

                SendDataByte("--------------------------------\n".getBytes("GBK"));
                SendDataByte("Date    Txs    KPRA   Total Cash\n".getBytes("GBK"));
                SendDataByte("--------------------------------\n".getBytes("GBK"));

                String strDate = null;
                String strTotal = null;
                String strTxs = null;
                String strKPRA = null;

                for (int i = 0; i < arrformatedDate.size() - 1; i++) {
                    MyLogger.error("dates", "" + arrformatedDate.size());
                    strDate = arrformatedDate.get(i);//.replace(null,"30-Apr");
                    MyLogger.error("strDate", strDate);
                    strTxs = arrTotalTransactions.get(i);
                    strKPRA = arrGovernmentRevenueAmount.get(i);
                    strTotal = arrTotalAmount.get(i);
                    MyLogger.error("abc", "" + strDate.length());
                    for (int j = 0; j < 8 - arrformatedDate.get(i).length(); j++) {
                        strDate = strDate + " ";
                        MyLogger.error("loop1", "" + j);

                    }
                    MyLogger.error("strDate", strDate);
                    MyLogger.error("strTxsLLl", "" + strTxs.length());

                    for (int j = 0; j < 7 - arrTotalTransactions.get(i).length(); j++) {
                        strTxs = strTxs + " ";
                        MyLogger.error("loop2", "" + j);
                    }
                    MyLogger.error("strTxs", strTxs);

                    for (int j = 0; j < 7 - arrGovernmentRevenueAmount.get(i).length(); j++) {
                        strKPRA = strKPRA + " ";
                        MyLogger.error("loop3", "" + j);

                    }

                    for (int j = 0; j < 10 - arrTotalAmount.get(i).length(); j++) {
                        strTotal = strTotal + " ";
                        MyLogger.error("loop4", "" + j);

                    }


                    strDate = strDate + strTxs + strKPRA + strTotal + "\n";
                    SendDataByte(strDate.getBytes("GBK"));
                }

                SendDataByte("--------------------------------\n".getBytes("GBK"));
                String strTotal1 = arrTotalAmount.get(arrTotalAmount.size() - 1);
                String strTxs1 = arrTotalTransactions.get(arrTotalAmount.size() - 1);
                String strKPRA1 = arrGovernmentRevenueAmount.get(arrTotalAmount.size() - 1);
                for (int j = 0; j < 7 - arrTotalTransactions.get(arrTotalAmount.size() - 1).length(); j++) {
                    strTxs1 = strTxs1 + " ";
                    MyLogger.error("loop2", "" + j);

                }
                MyLogger.error("strTxs", strTxs);

                for (int j = 0; j < 7 - arrGovernmentRevenueAmount.get(arrTotalAmount.size() - 1).length(); j++) {
                    strKPRA1 = strKPRA1 + " ";
                    MyLogger.error("loop3", "" + j);

                }

                for (int j = 0; j < 10 - arrTotalAmount.get(arrTotalAmount.size() - 1).length(); j++) {
                    strTotal1 = strTotal1 + " ";
                    MyLogger.error("loop4", "" + j);

                }

//                SendDataString("Total   " + "" + strTxs1 + "" + strKPRA1 + "" + strTotal1 + "\n");
                SendDataByte("--------------------------------\n".getBytes("GBK"));
//                SendDataString("Current Balance  : " + Balance + "\n\n\n");

            } catch (UnsupportedEncodingException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }

    }

    //    protected Context mContext = this;
    protected Toast mToast;

    protected void toast(final String s, FragmentActivity mContext) {
        mContext.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (mToast == null) {
                    mToast = Toast.makeText(mContext, s, Toast.LENGTH_LONG);
                    mToast.show();
                } else {
                    mToast.setText(s);
                    mToast.show();
                }
            }
        });
    }

    public void printBill(List<BillModel> billModel) {

        SimpleDateFormat formatter = new SimpleDateFormat("dd-MMM-yy hh:mmaa");
        Date curDate = new Date(System.currentTimeMillis());
        String str = formatter.format(curDate);
        String issuanceDate = "Issuance Date :" + str + "\n";
        String violation = "Violator Name :" + billModel.get(0).violation + "\n";
        String ticketingOfficer = "Ticketing Officer : Admin" + "\n";
        String ticketNo = "Ticket No : 12345" + "\n";
        String vehicleType = "Vehicle Type :" + billModel.get(0).getVehicleType() + "\n";
        String vehicleNo = "Vehicle No :" + billModel.get(1).getVehicleNo() + "\n";
        String documentType = "Document Type :" + billModel.get(1).getDocumentType() + "\n";
        String primaryChallanAmount = "Challan Amount :" + billModel.get(0).getTotalAmount() + "\n";
        String totalAmount = "Total Amount :" + billModel.get(0).getTotalAmount() + "\n";


        try {

            SendDataByte(Command.ESC_Align);
            Command.GS_ExclamationMark[2] = 0x11;
            SendDataByte(Command.GS_ExclamationMark);
            SendDataByte(" Traffic Ticket\n".getBytes("GBK"));
            SendDataByte("   Management   \n".getBytes("GBK"));
            SendDataByte("    System KP   \n".getBytes("GBK"));
            SendDataByte("    E-Challan  \n".getBytes("GBK"));

            Command.ESC_Align[2] = 0x00;
            SendDataByte(Command.ESC_Align);
            Command.GS_ExclamationMark[2] = 0x00;
            SendDataByte(Command.GS_ExclamationMark);
            SendDataByte(issuanceDate.getBytes("GBK"));
            SendDataByte(violation.getBytes("GBK"));
            SendDataByte(ticketingOfficer.getBytes("GBK"));
            SendDataByte(ticketNo.getBytes("GBK"));
            SendDataByte(vehicleType.getBytes("GBK"));
            SendDataByte(vehicleNo.getBytes("GBK"));
            SendDataByte(documentType.getBytes("GBK"));
            SendDataByte(primaryChallanAmount.getBytes("GBK"));
            SendDataByte(Command.ESC_Align);
            Command.GS_ExclamationMark[2] = 0x00;
            SendDataByte(Command.GS_ExclamationMark);
            Command.ESC_Align[2] = 0x00;
            SendDataByte(Command.ESC_Align);
            Command.GS_ExclamationMark[2] = 0x00;
            SendDataByte(Command.GS_ExclamationMark);
            SendDataByte(totalAmount.getBytes("GBK"));
            SendDataByte("\n".getBytes("GBK"));
            SendDataByte("\n".getBytes("GBK"));

        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();

        }

    }

    public BitmapPrintItemParam addBitmapItem(Context context, String nameInAssets) {
        BitmapPrintItemParam printItemParam = new BitmapPrintItemParam();
        try {
            printItemParam.setBitmap(DataUtil.inputStream2byte(context.getAssets().open("image/" + nameInAssets)));
            printItemParam.setHeight(100);
            printItemParam.setWidth(300);
            printItemParam.setItemAlign(PrintItemAlign.CENTER);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return printItemParam;
    }

    final String[] codebar = {"UPC_A", "UPC_E", "JAN13(EAN13)", "JAN8(EAN8)",
            "CODE39", "ITF", "CODABAR", "CODE93", "CODE128", "QR Code"};
    final byte[][] byteCodebar = {
            {0x1b, 0x40},// 复位打印机
            {0x1b, 0x40},// 复位打印机
            {0x1b, 0x40},// 复位打印机
            {0x1b, 0x40},// 复位打印机
            {0x1b, 0x40},// 复位打印机
            {0x1b, 0x40},// 复位打印机
            {0x1b, 0x40},// 复位打印机
            {0x1b, 0x40},// 复位打印机
            {0x1b, 0x40},// 复位打印机
            {0x1b, 0x40},// 复位打印机
    };

    private void printImage(Context context, String imageName, int width) {
//        Bitmap mBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.eleven);

//        String imageName = "eleven";  // Replace with the desired image name

// Get the resource identifier for the image
        int resourceId = context.getResources().getIdentifier(imageName, "drawable", context.getPackageName());
        Bitmap mBitmap = null;
// Check if the resource identifier is valid
        if (resourceId != 0) {
            // Decode the image using the resource identifier
            mBitmap = BitmapFactory.decodeResource(context.getResources(), resourceId);
            // Use the bitmap as needed
        } else {
            // Image resource not found
            // Handle the error or provide a fallback image
        }


        int nMode = 0;
        int nPaperWidth = width;
        if (mBitmap != null) {
            /**
             * Parameters:
             * mBitmap  要打印的图片
             * nWidth   打印宽度（58和80）
             * nMode    打印模式
             * Returns: byte[]
             */
            byte[] data = PrintPicture.POS_PrintBMP(mBitmap, nPaperWidth, nMode);
//            SendDataByte(Command.ESC_Init);
            SendDataByte(new byte[]{0x1b, 0x61, 0x01});
            SendDataByte(Command.LF);
            SendDataByte(data);
            SendDataByte(PrinterCommand.POS_Set_PrtAndFeedPaper(30));
            SendDataByte(PrinterCommand.POS_Set_Cut(1));
            SendDataByte(PrinterCommand.POS_Set_PrtInit());
        }
    }

    public static byte[] POS_Set_Beep(int m, int t) {

        if ((m < 1 || m > 9) | (t < 1 || t > 9))
            return null;

        Command.ESC_B_m_n[2] = (byte) m;
        Command.ESC_B_m_n[3] = (byte) t;

        byte[] data = Other.byteArraysToBytes(new byte[][]{
                Command.ESC_B_m_n
        });
        return data;
    }

    private void printBarCode(Context context) {

        new AlertDialog.Builder(context).setTitle("Title")
                .setItems(codebar, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        SendDataByte(byteCodebar[which]);
                        String str = "ABC";
                        if (which == 0) {
                            if (str.length() == 11 || str.length() == 12) {
                                byte[] code = PrinterCommand.getCodeBarCommand(str, 65, 3, 168, 0, 2);
                                SendDataByte(new byte[]{0x1b, 0x61, 0x00});
                                SendDataString(context, "UPC_A \n");
                                SendDataByte(code);
                            } else {
                                Toast.makeText(context, context.getText(R.string.msg_error), Toast.LENGTH_LONG).show();
                            }
                        } else if (which == 1) {
                            if (str.length() == 6 || str.length() == 7) {
                                byte[] code = PrinterCommand.getCodeBarCommand(str, 66, 3, 168, 0, 2);
                                SendDataByte(new byte[]{0x1b, 0x61, 0x00});
                                SendDataString(context, "UPC_E \n");
                                SendDataByte(code);
                            } else {
                                Toast.makeText(context, context.getText(R.string.msg_error), Toast.LENGTH_LONG).show();
                            }
                        } else if (which == 2) {
                            if (str.length() == 12 || str.length() == 13) {
                                byte[] code = PrinterCommand.getCodeBarCommand(str, 67, 3, 168, 0, 2);
                                SendDataByte(new byte[]{0x1b, 0x61, 0x00});
                                SendDataString(context, "JAN13(EAN13)\n");
                                SendDataByte(code);
                            } else {
                                Toast.makeText(context, context.getText(R.string.msg_error), Toast.LENGTH_LONG).show();
                            }
                        } else if (which == 3) {
                            if (str.length() > 0) {
                                byte[] code = PrinterCommand.getCodeBarCommand(str, 68, 3, 168, 0, 2);
                                SendDataByte(new byte[]{0x1b, 0x61, 0x00});
                                SendDataString(context, "JAN8(EAN8)\n");
                                SendDataByte(code);
                            } else {
                                Toast.makeText(context, context.getText(R.string.msg_error), Toast.LENGTH_LONG).show();
                            }
                        } else if (which == 4) {
                            if (str.length() == 0) {
                                Toast.makeText(context, context.getText(R.string.msg_error), Toast.LENGTH_LONG).show();
                            } else {
                                byte[] code = PrinterCommand.getCodeBarCommand(str, 69, 3, 168, 1, 2);
                                SendDataString(context, "CODE39\n");
                                SendDataByte(new byte[]{0x1b, 0x61, 0x00});
                                SendDataByte(code);
                            }
                        } else if (which == 5) {
                            if (str.length() == 0) {
                                Toast.makeText(context, context.getText(R.string.msg_error), Toast.LENGTH_LONG).show();
                            } else {
                                byte[] code = PrinterCommand.getCodeBarCommand(str, 70, 3, 168, 1, 2);
                                SendDataString(context, "ITF\n");
                                SendDataByte(new byte[]{0x1b, 0x61, 0x00});
                                SendDataByte(code);
                            }
                        } else if (which == 6) {
                            if (str.length() == 0) {
                                Toast.makeText(context, context.getText(R.string.msg_error), Toast.LENGTH_LONG).show();
                            } else {
                                byte[] code = PrinterCommand.getCodeBarCommand(str, 71, 3, 168, 1, 2);
                                SendDataString(context, "CODABAR\n");
                                SendDataByte(new byte[]{0x1b, 0x61, 0x00});
                                SendDataByte(code);
                            }
                        } else if (which == 7) {
                            if (str.length() == 0) {
                                Toast.makeText(context, context.getText(R.string.msg_error), Toast.LENGTH_LONG).show();
                            } else {
                                byte[] code = PrinterCommand.getCodeBarCommand(str, 72, 3, 168, 1, 2);
                                SendDataString(context, "CODE93\n");
                                SendDataByte(new byte[]{0x1b, 0x61, 0x00});
                                SendDataByte(code);
                            }
                        } else if (which == 8) {
                            if (str.length() == 0) {
                                Toast.makeText(context, context.getText(R.string.msg_error), Toast.LENGTH_LONG).show();
                            } else {
                                byte[] code = PrinterCommand.getCodeBarCommand(str, 73, 3, 168, 1, 2);
                                SendDataString(context, "CODE128\n");
                                SendDataByte(new byte[]{0x1b, 0x61, 0x00});
                                SendDataByte(code);
                            }
                        } else if (which == 9) {
                            if (str.length() == 0) {
                                Toast.makeText(context, context.getText(R.string.empty1), Toast.LENGTH_LONG).show();
                            } else {
                                byte[] code = PrinterCommand.getBarCommand(str, 1, 3, 8);
                                SendDataString(context, "QR Code\n");
                                SendDataByte(new byte[]{0x1b, 0x61, 0x00});
                                SendDataByte(code);
                            }
                        }
                    }
                }).create().show();
    }

    public static String getOfflineTicketNo(Context context) {
        ListClass.offlineTicketNoList.clear();
        SP sp = new SP();
        String jsonString = sp.loadPreferences(context, "AuthUserArray");

        String ticketNo = "0";
        int toid = 0;
        int districtId = 0;
        int lastOfflineTicketNo = 0;
        try {
            JSONArray jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject tableObject = jsonArray.getJSONObject(i);

                toid = tableObject.getInt("TOID");
                districtId = tableObject.getInt("District_ID");
                lastOfflineTicketNo = tableObject.getInt("LastOfflineTicketNo");
            }
        } catch (JSONException e) {
            Toast.makeText(context, "Exception Offline No : " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
        int no = 0;
        try {
            String offlineNo = sp.loadPreferences(context, "offlineNo");
            no = Integer.parseInt(offlineNo) + 1;
            ticketNo = String.valueOf(2) + districtId + toid + no;
        } catch (Exception e) {

            ticketNo = e.getMessage();
            Toast.makeText(context, "Exception: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }


        MyLogger.error("ticketNo", ticketNo);
        ListClass.offlineTicketNoList.add(ticketNo);
        ListClass.offlineTicketNoList.add(no + "");
        return ticketNo;
    }

    // Validate if the input year is not greater than the current year
    public boolean isValidYear(String input, int currentYear) {
        try {
            int year = Integer.parseInt(input);
            return year <= currentYear;
        } catch (NumberFormatException e) {
            return false;
        }
    }



 /*   public static String getOfflineTicketNoOld(Context context, boolean isOffline) {
        ListClass.offlineTicketNoList.clear();
        SP sp = new SP();
        String jsonString = sp.loadPreferences(context, "AuthUserArray");

        String ticketNo = "0";
        int toid = 0;
        int districtId = 0;
        int lastOfflineTicketNo = 0;
        int lastOnlineTicketNo = 0;
        try {
            JSONArray jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject tableObject = jsonArray.getJSONObject(i);

                toid = tableObject.getInt("TOID");
                districtId = tableObject.getInt("District_ID");
//                lastOnlineTicketNo = tableObject.getInt("LastOnlineTicketNo");
                lastOfflineTicketNo = tableObject.getInt("LastOfflineTicketNo");
            }
        } catch (JSONException e) {
            Toast.makeText(context, "Exception Offline No : " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }

        if (isOffline) {
            try {

                String offlineNo = sp.loadPreferences(context, "offlineNo");
                if (offlineNo == Constants.empty) {
                    ticketNo = String.valueOf(2) + districtId + toid + (lastOfflineTicketNo + 1);
                } else {
                    int no = Integer.parseInt(offlineNo) + 1;
                    ticketNo = String.valueOf(2) + districtId + toid + no;
                    sp.savePreferences(context, "offlineNo", no + "");
                    sp.savePreferences(context, "offlineNoTicket", ticketNo + "");
                }
            } catch (Exception e) {

                ticketNo = "" + e.getMessage();
                Toast.makeText(context, "Exception: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        } else {
            ticketNo = String.valueOf(1) + districtId + toid + (lastOnlineTicketNo + 1);
        }

          MyLogger.error("ticketNo", "" + ticketNo);
        ListClass.offlineTicketNoList.add(ticketNo);
        return ticketNo;
    }*/


/*
    public void getNotification(Context context, String ActionType, String notificationTitle, String notificationBody, RemoteMessage... remoteMessage) {
          MyLogger.error("getNotification001", "ActionType : " + ActionType);


        if (Integer.parseInt(ActionType) == 1) {//checkupdate
            try {
                if (InternetCheck.isInternetAvailable(context)) {
                    ApiController apiController = new ApiController();
                    apiController.checkUpdate(context, true);
                } else {
                    Toast.makeText(context, "No Internet Available", Toast.LENGTH_LONG).show();
                }
            } catch (Exception e) {
                Toast.makeText(context, "Exception : checkUpdate " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        } else if (Integer.parseInt(ActionType) == 2) {//online
            new SP().savePreferences(context, Constants.isOfflineMode, "false");
        } else if (Integer.parseInt(ActionType) == 3) {//offline
            new SP().savePreferences(context, Constants.isOfflineMode, "true");
        } else if (Integer.parseInt(ActionType) == 4) {//sp

            String SPActionType = remoteMessage[0].getData().get("SPActionType");
            String key = remoteMessage[0].getData().get("key");
            String Value = remoteMessage[0].getData().get("value");

            updateSPValues(context, Integer.parseInt(SPActionType), key, Value);
        } else if (Integer.parseInt(ActionType) == 5) {//db
            String DBActionType = remoteMessage[0].getData().get("DBActionType");
            String sqlQuery = remoteMessage[0].getData().get("sqlQuery");
            String[] s = {sqlQuery};
            updateDBValues(context, Integer.parseInt(DBActionType), s);
        } else if (Integer.parseInt(ActionType) == 6) {// offline mode timer
//            long startMillis = System.currentTimeMillis() + 1000; // Start time after 5 seconds
//            long endMillis = System.currentTimeMillis() + 2000; // End time after 10 seconds
            String offlineStartDateTime = remoteMessage[0].getData().get("offlineStartDateTime");
            String offlineEndDateTime = remoteMessage[0].getData().get("offlineEndDateTime");
//            String givenDateTimeStat = "2023-08-08 10:16:00";
//            String givenDateTimeEnd = "2023-08-08 10:17:00";
            long startMillis = convertDateStringToMillis(offlineStartDateTime);
            long endMillis = convertDateStringToMillis(offlineEndDateTime);
            if (startMillis != 0) {

                String ACTION_SET_OFFLINE = "ACTION_SET_OFFLINE";
                String ACTION_SET_ONLINE = "ACTION_SET_ONLINE";
                int REQUEST_CODE_OFFLINE = 100;
                int REQUEST_CODE_ONLINE = 101;
                scheduleTask(context, startMillis, ACTION_SET_OFFLINE, REQUEST_CODE_OFFLINE);
                scheduleTask(context, endMillis, ACTION_SET_ONLINE, REQUEST_CODE_ONLINE);

            } else {
                // Handle the error when parsing the date string
                Toast.makeText(context, "Error parsing the date string.", Toast.LENGTH_SHORT).show();
            }

        } else {
            showNotification(context, notificationTitle, notificationBody);
        }
    }

*/

    public void getMinutes() {
        SP sp = new SP();
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat1 = new SimpleDateFormat("mm");
        String minutesNow = dateFormat1.format(calendar.getTime());

        int d = Integer.parseInt(minutesNow) % 7;
//        int d = Integer.parseInt(minutesNow) % Integer.parseInt(sp.loadPreferences(context, "BatchNo"));
        if (d == 7) {
            MyLogger.error("getMinutesNow00223", "call APi");
//                         conditionMet=true;
        } else {
            MyLogger.error("getMinutesNow00223", "not call ");
//                         conditionMet=false;
        }


        MyLogger.error("getMinutesNow00223", minutesNow);
//          MyLogger.error("getMinutesNow00223", "" + sp.loadPreferences(context, "BatchNo"));
        MyLogger.error("getMinutesNow00223", "" + d);


    }

    public long convertDateStringToMillis(String dateString) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
        if (dateFormat != null) {
            try {
                dateString = dateString.replace("T", " ");
                Date date = dateFormat.parse(dateString);
                return date.getTime();
            } catch (ParseException | NullPointerException e) {
                MyLogger.error("NullPointerException", e.getMessage());
            }
        }

        return 0; // Return 0 or handle the error as needed
    }

    public String updateSPValues(Context context, int SPActionType, String key, String value) {

        SP sp = new SP();
        String str = "";
        boolean isSaved = false;
        boolean isClear = false;
        if (SPActionType == Constants.SP_GET) {
            str = sp.loadPreferences(context, key);
        }
        if (SPActionType == Constants.SP_Save) {
            isSaved = sp.savePreferences(context, key, value);
        }
        if (SPActionType == Constants.SP_CLEAR) {
            isClear = sp.clearPreference(context, key);
        }

        MyLogger.error("SPCrud001", "SPActionType: " + SPActionType + " Key : " + key + " Value : " + value);
        return str;
    }

    public boolean isOfflineMode(Context context) {
        boolean isOfflineMode;
        SP sp = new SP();

        String offlineStartDateTime = sp.loadPreferences(context, "offlineStartDateTime");
        String offlineEndDateTime = sp.loadPreferences(context, "offlineEndDateTime");
//
//        String offlineStartDateTime = "2022-09-08 08:48:30";
//        String offlineEndDateTime = "2022-08-12 00:06:00";


        long currentTimeMillis = System.currentTimeMillis();
        long startMillis = new AppController().convertDateStringToMillis(offlineStartDateTime);
        long endMillis = new AppController().convertDateStringToMillis(offlineEndDateTime);

        if (currentTimeMillis >= startMillis && currentTimeMillis <= endMillis) {
            MyLogger.error("AppController : IsOfflineMode", "true");
            isOfflineMode = true; //means offline mode
        } else {
            MyLogger.error("AppController : IsOfflineMode", "false");
            isOfflineMode = false; //means online mode
        }
        return isOfflineMode;
    }


//    public boolean getExecuteBoolQuery(Context context, String sqlQuery) {
//        boolean isInserted = false;
//        DBHelper dbHelper = new DBHelper(context);
////        isInserted = dbHelper.executeQuery(sqlQuery);
//        return isInserted;
//    }

//    public String getExecuteDataTableQuery(Context context, String[] sqlQuery) {
//        DBHelper dbHelper = new DBHelper(context);
//        JSONArray DbSelect = dbHelper.getJsonDataFromQueries(sqlQuery);
//        return DbSelect.toString();
//    }

    public void updateDBValues(Context context, int DBActionType, String[] sqlQuery) {
        DBHelper dbHelper = new DBHelper(context);

        if (DBActionType == Constants.DB_SELECT) {

//            String[] quries = {"SELECT * FROM Generic1"};
//            JSONArray DbSelect = dbHelper.getJsonDataFromQueries(sqlQuery);
//            //pass this value to api
//            DbSelect.toString();
//            Toast.makeText(context, DbSelect.toString(), Toast.LENGTH_SHORT).show();
        }

//        if (DBActionType == Constants.DB_INSERT) {
//            String[] str = {"testEntry", "testEntry 2"};
//            boolean isInserted = dbHelper.insertData("INSERT INTO Generic1 (column1, column2) VALUES (?, ?);", str);
//            if (isInserted) {
//                Toast.makeText(context, "Inserted ", Toast.LENGTH_SHORT).show();
//            }
//        }
//
//        if (DBActionType == Constants.DB_DELETE) {
//            String[] str = {"1"};
//
//            boolean isInserted = dbHelper.deleteData("DELETE FROM Generic1 WHERE id = ?;", str);
//            if (isInserted) {
//                Toast.makeText(context, "Deleted ", Toast.LENGTH_SHORT).show();
//            }
//        }
//
//        if (DBActionType == Constants.DB_UPDATE) {
//            String str = "testEntry9";
//            boolean isInserted = dbHelper.updateData("UPDATE Generic1 SET column1 = ? WHERE id = ?;", 1, str);
//            if (isInserted) {
//                Toast.makeText(context, "Updated ", Toast.LENGTH_SHORT).show();
//            }
//        }


//          MyLogger.error("SPCrud001", "SPActionType: " + SPActionType+" Key : " +key+" Value : "+value);
//        return str;
    }


    public void showNotification(Context context, String title, String message) {
        String CHANNEL_ID = "KPTTMS"; // Notification channel ID for Android Oreo and above

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence channelName = "My Notifications";
            String channelDescription = "General notifications";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;

            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, channelName, importance);
            channel.setDescription(channelDescription);

            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }

        // Build the notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.itp_logo)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                // Uncomment the following line if you want to open an activity when the notification is clicked
                // .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        // Show the notification
        NotificationManagerCompat notificationManagerCompat = NotificationManagerCompat.from(context);
        notificationManagerCompat.notify(/*notificationId*/ 1, builder.build());
    }


//    public void scheduleTask(Context context, long startTimeMillis, long endTimeMillis) {
//        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
//
//        // Create an intent for the BroadcastReceiver
//        Intent intent = new Intent(context, TaskBroadcastReceiver.class);
//        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, 0, intent, 0);
//
//        // Schedule the start time of the task
//        alarmManager.set(AlarmManager.RTC_WAKEUP, startTimeMillis, pendingIntent);
//
//        // Schedule the end time of the task
//        alarmManager.set(AlarmManager.RTC_WAKEUP, endTimeMillis, pendingIntent);
//    }

//    public void scheduleTask(Context context, long triggerTimeMillis, String action, int requestCode) {
////        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
//
//        // Create an intent for the BroadcastReceiver
////        Intent intent = new Intent(context, TaskBroadcastReceiver.class);
////        intent.setAction(action);
////        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, requestCode, intent, 0);
//
//        // Schedule the task at the specified trigger time
////        alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTimeMillis, pendingIntent);
//    }


    public void SendSMS(Context context, String MessageID, String ToMobileNo, String MessageBody, String ticketNo, int EncodingID, String deleteId) {
//         boolean isSmsSent;
        String SENT = "SMS_SENT" + MessageID;
        String DELIVERED = "SMS_DELIVERED" + MessageID;
        SP sp = new SP();
// Intent for Sending SMS
        Intent SendIntent = new Intent(SENT);
        PendingIntent sentPI = PendingIntent.getBroadcast(context, 0, SendIntent, PendingIntent.FLAG_MUTABLE);

        // Intent for Delivery SMS
        Intent DeliveryIntent = new Intent(DELIVERED);
        DeliveryIntent.putExtra("MessageID", MessageID);
        PendingIntent deliveredPI = PendingIntent.getBroadcast(context, 0, DeliveryIntent, PendingIntent.FLAG_MUTABLE);

        // ---when the SMS has been sent---
        context.registerReceiver(new BroadcastReceiver() {
            @Override
            public void onReceive(Context arg0, Intent arg1) {
                if (SendingMessageID > 0) {
                    MyLogger.error("getResultCode", "" + getResultCode());

//                    switch (-1) {
                    switch (getResultCode()) {

                        case Activity.RESULT_OK:
                            Toast.makeText(context, SendingMessageID + " Message Sent ", Toast.LENGTH_SHORT).show();
//delete sms here

//                            new DBMethods.SendSMSSuccess(context).execute(String.valueOf(SendingMessageID));
                            break;
                        // following will call if message failed
                        case SmsManager.RESULT_ERROR_GENERIC_FAILURE:
                            Toast.makeText(context, SendingMessageID + " Message Send Failed : RESULT_ERROR_GENERIC_FAILURE ", Toast.LENGTH_SHORT).show();
//                            new DBMethods.SendSMSFailed(context).execute(String.valueOf(SendingMessageID), String.valueOf(2));
                            break;
                        case SmsManager.RESULT_ERROR_NO_SERVICE:
                            Toast.makeText(context, SendingMessageID + " Message Send Failed : RESULT_ERROR_NO_SERVICE ", Toast.LENGTH_SHORT).show();
//                            new DBMethods.SendSMSFailed(context).execute(String.valueOf(SendingMessageID), String.valueOf(1));
                            break;
                        case SmsManager.RESULT_ERROR_NULL_PDU:
                            Toast.makeText(context, SendingMessageID + " Message Send Failed : RESULT_ERROR_NULL_PDU ", Toast.LENGTH_SHORT).show();
//                            new DBMethods.SendSMSFailed(context).execute(String.valueOf(SendingMessageID), String.valueOf(2));
                            break;
                        case SmsManager.RESULT_ERROR_RADIO_OFF:
                            Toast.makeText(context, SendingMessageID + " Message Send Failed : RESULT_ERROR_RADIO_OFF ", Toast.LENGTH_SHORT).show();
//                            new DBMethods.SendSMSFailed(context).execute(String.valueOf(SendingMessageID), String.valueOf(1));
                            break;
                    }
                }
            }
        }, new IntentFilter(SENT));

        // ---when the SMS has been delivered---
        context.registerReceiver(new BroadcastReceiver() {
            @Override
            public void onReceive(Context arg0, Intent arg1) {
                String MessageID = arg1.getStringExtra("MessageID");

//                Toast.makeText(context, MessageID+"", Toast.LENGTH_SHORT).show();

                switch (getResultCode()) {
                    case Activity.RESULT_OK:
                        Toast.makeText(arg0, "SMS Delivered", Toast.LENGTH_SHORT).show();
                        sp.savePreferences(context, Constants.MessageId, MessageID);

                        if (sp.loadPreferences(context, Constants.MessageId) != MessageID) {
                            new DBHelper(context).deleteSMS(context, MessageBody, ticketNo, deleteId);

                        }
//                        if (MessageBody.length() > 70) {
//                            isSmsSent = true;
//                            if (isSmsSent) {

//                            }
//                        }
//                        new DBMethods.SMSDeliverySuccess(context).execute(String.valueOf(MessageID));
                        break;
                    case Activity.RESULT_CANCELED:
                        Toast.makeText(context, MessageID + " Message Delivery Failed : RESULT_CANCELED ", Toast.LENGTH_SHORT).show();
                        break;
                }
            }
        }, new IntentFilter(DELIVERED));

        SmsManager smsManager = SmsManager.getDefault();
        // Encoding English = 0 , Unicode = 2
        if (EncodingID == 0) {
            // 160 chars of single Message.
            if (MessageBody.length() > 160) {
                ArrayList<String> MessageList = smsManager.divideMessage(MessageBody);

                int MessageParts = MessageList.size();
                ArrayList<PendingIntent> PendingSendIntentList = new ArrayList<PendingIntent>();
                ArrayList<PendingIntent> PendingDeliveryIntentList = new ArrayList<PendingIntent>();

                for (int i = 0; i < MessageParts; i++) {
                    PendingSendIntentList.add(sentPI);
                    PendingDeliveryIntentList.add(deliveredPI);
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                    SubscriptionManager localSubscriptionManager = SubscriptionManager.from(context);
                    if (ActivityCompat.checkSelfPermission(context, READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
                        return;
                    }
                    if (localSubscriptionManager.getActiveSubscriptionInfoCount() > 1) {
                        SingleSim = false;
                        List localList = localSubscriptionManager.getActiveSubscriptionInfoList();

                        SubscriptionInfo simInfo1 = (SubscriptionInfo) localList.get(0);
                        SubscriptionInfo simInfo2 = (SubscriptionInfo) localList.get(1);
                        //    MyLogger.error("simInfo1", "" + simInfo1);
                        //    MyLogger.error("simInfo1202", "" + simInfo1.getNumber());

                        //SendSMS From SIM One
                        if (smsSendNo == 1) {
//                            Toast.makeText(context, "SMS SENT FROM SIM1 ", Toast.LENGTH_SHORT).show();
                            SmsManager.getSmsManagerForSubscriptionId(simInfo1.getSubscriptionId()).sendMultipartTextMessage(ToMobileNo, null, MessageList, PendingSendIntentList, PendingDeliveryIntentList);
                        } else {
//                            Toast.makeText(context, "SMS SENT FROM SIM2 ", Toast.LENGTH_SHORT).show();
                            SmsManager.getSmsManagerForSubscriptionId(simInfo2.getSubscriptionId()).
                                    sendMultipartTextMessage(ToMobileNo, null, MessageList, PendingSendIntentList, PendingDeliveryIntentList);

                        }

                        //SendSMS From SIM Two
                    } else {
                        //  Toast.makeText(this, "Single Sim", Toast.LENGTH_SHORT).show();
                        SingleSim = true;
//                        Toast.makeText(context, "SMS SENT FROM SINGLE SIM ", Toast.LENGTH_SHORT).show();
                        smsManager.sendMultipartTextMessage(ToMobileNo, null, MessageList, PendingSendIntentList, PendingDeliveryIntentList);

                    }
                } else {
                    Toast.makeText(context, "below Lollipop Sent fail", Toast.LENGTH_SHORT).show();
                }
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                    SubscriptionManager localSubscriptionManager = SubscriptionManager.from(context);
                    if (ActivityCompat.checkSelfPermission(context, READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
                        return;
                    }
                    if (localSubscriptionManager.getActiveSubscriptionInfoCount() > 1) {
                        List localList = localSubscriptionManager.getActiveSubscriptionInfoList();
                        SingleSim = false;
                        SubscriptionInfo simInfo1 = (SubscriptionInfo) localList.get(0);
                        SubscriptionInfo simInfo2 = (SubscriptionInfo) localList.get(1);
                        if (smsSendNo == 1) {
//                            Toast.makeText(context, " Sim 1", Toast.LENGTH_SHORT).show();
//
                            SmsManager.getSmsManagerForSubscriptionId(simInfo1.getSubscriptionId()).sendTextMessage(ToMobileNo, null, MessageBody, sentPI, deliveredPI);
                        } else {
//                            Toast.makeText(context, " Sim 2", Toast.LENGTH_SHORT).show();
//
                            SmsManager.getSmsManagerForSubscriptionId(simInfo2.getSubscriptionId()).sendTextMessage(ToMobileNo, null, MessageBody, sentPI, deliveredPI);
                        }

                        //SendSMS From SIM Two

                    } else {
                        SingleSim = true;
//                          Toast.makeText(context, "Single Sim", Toast.LENGTH_SHORT).show();
                        smsManager.sendTextMessage(ToMobileNo, null, MessageBody, sentPI, deliveredPI);
                    }
                } else {
                    Toast.makeText(context, "below Lollipop Sent fail", Toast.LENGTH_SHORT).show();
                }

            }
        } else {
            // converting to bit code UTF-16
            String UniCodeSMStry = null;
            byte[] utf16 = MessageBody.getBytes(StandardCharsets.UTF_16);
            UniCodeSMStry = new String(utf16, StandardCharsets.UTF_16);

            String UniCodeSMS = UniCodeSMStry;

            // Sending Long SMS
            if (UniCodeSMS.length() > 70) {
                ArrayList<String> MessageList = smsManager.divideMessage(UniCodeSMS);
//                  MyLogger.error("MessageList","0"+MessageList.get(0));
//                  MyLogger.error("MessageList","1"+MessageList.get(1));

                int MessageParts = MessageList.size();
                ArrayList<PendingIntent> PendingSendIntentList = new ArrayList<PendingIntent>();
                ArrayList<PendingIntent> PendingDeliveryIntentList = new ArrayList<PendingIntent>();

                for (int i = 0; i < MessageParts; i++) {
                    PendingSendIntentList.add(sentPI);
                    PendingDeliveryIntentList.add(deliveredPI);
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                    SubscriptionManager localSubscriptionManager = SubscriptionManager.from(context);
                    if (ActivityCompat.checkSelfPermission(context, READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
                        return;
                    }
                    if (localSubscriptionManager.getActiveSubscriptionInfoCount() > 1) {
                        List localList = localSubscriptionManager.getActiveSubscriptionInfoList();
                        SingleSim = false;
                        SubscriptionInfo simInfo1 = (SubscriptionInfo) localList.get(0);
                        SubscriptionInfo simInfo2 = (SubscriptionInfo) localList.get(1);
                        //SendSMS From SIM One
                        if (smsSendNo == 1) {
//                            Toast.makeText(context, " Simm 1", Toast.LENGTH_SHORT).show();

                            SmsManager.getSmsManagerForSubscriptionId(simInfo1.getSubscriptionId()).
                                    sendMultipartTextMessage(ToMobileNo, null, MessageList, PendingSendIntentList, PendingDeliveryIntentList);

                        } else {
//                            Toast.makeText(context, " Simm 2", Toast.LENGTH_SHORT).show();

                            SmsManager.getSmsManagerForSubscriptionId(simInfo2.getSubscriptionId()).
                                    sendMultipartTextMessage(ToMobileNo, null, MessageList, PendingSendIntentList, PendingDeliveryIntentList);

                        }

                        //SendSMS From SIM Two
                    } else {
                        SingleSim = true;
//                        Toast.makeText(context, " Single Simm", Toast.LENGTH_SHORT).show();
//
                        smsManager.sendMultipartTextMessage(ToMobileNo, null, MessageList, PendingSendIntentList, PendingDeliveryIntentList);
                    }
                } else {
                    Toast.makeText(context, "below Lollipop Sent fail", Toast.LENGTH_SHORT).show();
                }
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                    SubscriptionManager localSubscriptionManager = SubscriptionManager.from(context);
                    if (ActivityCompat.checkSelfPermission(context, READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
                        return;
                    }
                    if (localSubscriptionManager.getActiveSubscriptionInfoCount() > 1) {
                        List localList = localSubscriptionManager.getActiveSubscriptionInfoList();
                        SingleSim = false;
                        SubscriptionInfo simInfo1 = (SubscriptionInfo) localList.get(0);
                        SubscriptionInfo simInfo2 = (SubscriptionInfo) localList.get(1);
                        //SendSMS From SIM One
                        if (smsSendNo == 1) {
//                            Toast.makeText(context, "Single Sim1", Toast.LENGTH_SHORT).show();

                            SmsManager.getSmsManagerForSubscriptionId(simInfo1.getSubscriptionId()).
                                    sendTextMessage(ToMobileNo, null, MessageBody, sentPI, deliveredPI);
                        } else {
                            Toast.makeText(context, "Single Sim2", Toast.LENGTH_SHORT).show();

                            SmsManager.getSmsManagerForSubscriptionId(simInfo2.getSubscriptionId()).
                                    sendTextMessage(ToMobileNo, null, UniCodeSMS, sentPI, deliveredPI);
                        }
                        //SendSMS From SIM Two

                    } else {
                        SingleSim = true;
//                         Toast.makeText(context, "Single Sim", Toast.LENGTH_SHORT).show();
                        smsManager.sendTextMessage(ToMobileNo, null, UniCodeSMS, sentPI, deliveredPI);
                    }
                } else {
                    Toast.makeText(context, "below Lollipop Sent fail", Toast.LENGTH_SHORT).show();

                }
            }
        }

    }

    public int dateDifference2(String lastConnectivityDate, String currentDate) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-mm-dd");
        Date date1 = null;
        try {
            date1 = simpleDateFormat.parse("2024-07-20");
            Date date2 = simpleDateFormat.parse("2024-07-29");
            Log.e("lastConnectivityDate001", "" + date1.compareTo(date2));
            System.out.println(date2.compareTo(date1));
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }


        return 0;
    }

    public int dateDifference(Context context) {
        SP sp = new SP();
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().getTime());

        String lastConnectivityDate = sp.loadPreferences(context, "lastConnectivityDate");
        if (lastConnectivityDate.equals(Constants.empty)) {
            lastConnectivityDate = currentDate;
        }

        Log.e("DateDifference", "lastConnectivityDate " + lastConnectivityDate);
        Log.e("DateDifference", "currentDate " + currentDate);
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Date date1 = simpleDateFormat.parse(currentDate);
            Date date2 = simpleDateFormat.parse(lastConnectivityDate);
            long diffInMillis = Math.abs(date2.getTime() - date1.getTime());
            long diffInDays = TimeUnit.DAYS.convert(diffInMillis, TimeUnit.MILLISECONDS);

            Log.e("DateDifference", "Difference in days: " + diffInDays);
            return (int) diffInDays;
        } catch (ParseException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    public String saveLastConnectivityDate(Context context) {
        SP sp = new SP();
        Date c = Calendar.getInstance().getTime();
        System.out.println("DateDifference => " + c);

        SimpleDateFormat dfC = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String lastConnectivityDate = dfC.format(c);
        sp.savePreferences(context, "lastConnectivityDate", lastConnectivityDate);
        Log.e("DateDifference", lastConnectivityDate);
        return lastConnectivityDate;
    }
}
