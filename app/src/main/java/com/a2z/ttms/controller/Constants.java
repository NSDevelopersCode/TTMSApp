package com.a2z.ttms.controller;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.util.Log;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.a2z.ttms.BuildConfig;
import com.a2z.ttms.ListClass;
import com.a2z.ttms.fragments.FragmentVehicleType;
import com.a2z.ttms.log.MyLogger;

public class Constants {

    public static final int offlineUploadLimit = 10;

    public static final String ticketStatusPaid = "Paid";
    public static final String ticketStatusUnPaid = "UnPaid";
    public static final String ticketStatusImpound = "Impound";
    public static final String DocStatusHandOver = "Documents Already Handover";
    public static final String DocStatusDocTaken = "Document Taken";
    public static final String DocStatusImpound = "Vehicle with Warden";
    public static final String printTest = "TestPrint";
    public static final String printWebView = "printWebView";
    public static final String printPayNow = "PayNow";
    public static final String offlinePrintChallan = "offlinePrintChallan";
    public static final String printGenerateChallan = "GenerateChallan";
    public static final String printDepositSlip = "DepositSlip";
    public static final String printTodaySummary = "TodaySummary";
    public static final String printOfflineQR = "OfflineQR";


    public static String payChallan = "payChallan";
    public static String payChallan2 = "payChallan2";
    public static String modelAvailable = "modelAvailable";
    public static String TestPrint = "TestPrint";
    public static String DepositSlipPrint = "DepositSlipPrint";
    public static String IssueChallanPrintPayNow = "IssueChallanPrintPayNow";
    public static String TestData = "TestPrint";
    public static String SummaryPrint = "SummaryPrint";


    public static final String underAge = "underAge";
    public static final String isPakistani = "isPakistani";
    public static final String isMale = "isMale";
    public static final String isDriver = "isDriver";
    public static final String etCNIC = "etCNIC";
    public static final String etNAME = "etNAME";
    public static final String etLic = "etLic";
    public static final String etMbl = "etMbl";
    public static final String etComments = "etComments";
    public static final String spinnerId = "spinnerId";
    public static final String spinnerName = "spinnerName";


    public static String TAG = "TAG001: ";

    public static final String empty = "empty";
    public static final String isOfflineMode = "isOfflineMode";

    public static final String code = "کوڈ";
    public static final String money = "رقم";
    public static final String jurm = "جرم";

    public static final String cashPaid = "cashPaid";
    public static final String documentTaken = "documentTaken";
    public static final String impound = "impound";

    public static final String sp = "sp";
    public static final String MessageId = "MessageId";

    //    public static final String HasOfflineMode = "HasOfflineMode";
    public static final String getOfflineAmountLimit = "offlineAmountLimit";
    public static final String isLogoutRequired = "isLogoutRequired";
    public static final String NoOfDays = "NoOfDays";
    public static final String NoOfChallans = "NoOfChallans";
    public static final String isVehicleRegistered = "isVehicleRegistered";

    public static final String spIP1 = "IP1";
    public static final String spIP2 = "IP2";
    public static final String spIP3 = "IP3";


    public static final String lastVehicleType_ID = "lastVehicleType_ID";
    public static final String lastMobileNo = "lastMobileNo";
    public static final String lastOffenderName = "lastOffenderName";
    public static final String lastVehicleNo = "lastVehicleNo";
    public static final String lastTicketAmount = "lastTicketAmount";


    public static final String latitude = "latitude";
    public static final String longitude = "longitude";


    public static final String spCash = "spCash";
    public static final String spDoc = "spDoc";
    public static final String spImpound = "spImpound";
    public static final String spTicketAction_ID = "spTicketAction_ID";
    public static final String spDocTypeId = "spDocTypeId";
    public static final String spIsVehicleRegistered = "spIsVehicleRegistered";
    public static final String spDocType = "spDocType";
    public static final String spVehicleDistrictName = "spVehicleDistrictName";
    public static final String spVehicleDistrictId = "spVehicleDistrictId";
    public static final String spRadioButtonRegBook = "spRadioButtonRegBook";
    public static final String spRadioButtonRoutePermit = "spRadioButtonRoutePermit";
    public static final String spLicense = "spLicense";
    public static final String spTerminalName = "spTerminalName";
    public static final String spTerminalId = "spTerminalId";

    public static final String totalLimit = "totalLimit";


    public static final int SP_GET = 10;
    public static final int SP_Save = 20;
    public static final int SP_CLEAR = 30;

    public static final int DB_SELECT = 1;
    public static final int DB_INSERT = 2;
    public static final int DB_DELETE = 3;
    public static final int DB_UPDATE = 4;


    public static final String et1 = "et1";
    public static final String et2 = "et2";
    public static final String et3 = "et3";
    public static final String et4 = "et4";


    public static final boolean isDemo = true;
//    public static final boolean isDemo = false;
//



    public static final String webViewUrlLive = "https://ttmswebview.a2z.care/";
    public static final String base_url_live = "https://kpservice.a2z.care/";


    public static final String base_url_demo = "https://demokpservice.a2z.care/";
    public static final String webViewUrlDemo = "https://demowebview.a2z.care/";


    public static final int RequestPermissionCode = 1;

    public static final int REQUEST_CONNECT_DEVICE = 1;
    public static final int REQUEST_ENABLE_BT = 2;
    public static final int REQUEST_CHOSE_BMP = 3;
    public static final int REQUEST_CAMERA = 4;
    public static final int MESSAGE_STATE_CHANGE = 1;

    public static final int MESSAGE_READ = 2;
    public static final int MESSAGE_WRITE = 3;
    public static final int MESSAGE_DEVICE_NAME = 4;
    public static final int MESSAGE_TOAST = 5;
    public static final int MESSAGE_CONNECTION_LOST = 6;
    public static final int MESSAGE_UNABLE_CONNECT = 7;

    public static final int ALIGN_LEFT = 1;
    public static final int ALIGN_CENTER = 2;
    public static final int ALIGN_RIGHT = 3;

    public static final int USER_TYPE_ID = 1;

    public static final int DATA_TYPE_TEXT = 1;
    public static final int DATA_TYPE_BARCODE = 2;
    public static final int DATA_TYPE_IMAGE = 3;

    public static final int DEVICE_TYPE_HHU = 2;
    public static final int DEVICE_TYPE_MOBILE = 1;

    public static final int PAID = 1;
    public static final int UNPAID = 2;
    public static final int ImPound = 3;


    public static final String WEB_TOKEN_NUMBER = "0D927509-31BB-4D83-9568-06AE4214ACCD";
    public static final String TOKEN_NUMBER = "38BB1880-30DB-435F-A413-3D2DCA62EEB5";
    public static final double APPLICATION_VERSION = Double.parseDouble(BuildConfig.VERSION_NAME);
    public static final double API_VERSION = 1.3;
    public static final int PRODUCT_CODE_ONE = 1;

    public static final int GetSoftwareUpdate = 1;
    public static final int GetVehicleCategories = 2;
    public static final int GetVehicles = 3;
    public static final int GetViolations = 4;
    public static final int GetSubViolations = 5;
    public static final int GetVehicleViolationsMapping = 6;
    public static final int GetTicketTemplateForOfflineReceiptPrinting = 7;   //means docTaken
    public static final int GetPaymentTicketTemplateForOfflineReceiptPrinting = 8;  //means paid
    public static final int GetPaymentTicketTemplateForOfflineReceiptPrintingImpound = 14;//means impound case
    public static final int GetShowMessageToTrafficOfficer = 9;
    public static final int GetOffenderType = 10;
    public static final int GetDocumentType = 11;
    public static final int GetTerminal = 12;
    public static final int GetVehicleDistrict = 13;


    public static final int GetExecuteBoolQuery = 15;
    public static final int GetExecuteDataTableQuery = 16;
    public static final int GetSharedPreference = 17;
    public static final int SetSharedPreference = 18;
    public static final int GetInvalidViolations = 21;

    public static final int GetOfflineMode = 19;


    public static final int Authentication = 0;
    public static final int ElectronicTicket = 1;
    public static final int OfflineTicket = 2;
    public static final int TOTicketPayment = 3;
    public static final int CheckUpdates = 4;
    //    public static final int CheckUpdates44 = 44;
    public static final int DownloadUpdates = 5;
    //    public static final int DownloadUpdates55 = 55;
    public static final int AckUpdate = 6;
    public static final int GenerateDepositSlip = 7;
    public static final int TicketDetails = 8;
    public static final int TodaySummaryReport = 9;
    public static final int GenerateDeposit = 10;
    public static final int TodaySummaryDetailReport = 11;
    public static final int RePrint = 12;
    public static final int forgotPass = 16;
    public static final int reprintCount = 17;
    public static final int cancelTicket = 18;


    public static String getSerial(Context context) {

        String serialNumber;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // For Android 10 and higher, use TelephonyManager.getSerial()
                TelephonyManager telephonyManager = context.getSystemService(TelephonyManager.class);

                serialNumber = telephonyManager.getSimSerialNumber();
            } else {
                // For Android versions prior to 10, use Build.SERIAL
                serialNumber = Build.SERIAL;
            }
        } catch (Exception e) {
            serialNumber = e.getMessage();
        }

        MyLogger.error("serialNumber", serialNumber);
        return serialNumber;
    }

    public static String getDeviceId(Context context) {
        int READ_PHONE_STATE_PERMISSION_REQUEST = 1;
        String deviceId = "";
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE)
                != PackageManager.PERMISSION_GRANTED) {
            // Permission is not granted, request it
            ActivityCompat.requestPermissions((Activity) context,
                    new String[]{Manifest.permission.READ_PHONE_STATE},
                    READ_PHONE_STATE_PERMISSION_REQUEST);
        } else {
            try {
                if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    deviceId = Settings.Secure.getString(
                            context.getContentResolver(),
                            Settings.Secure.ANDROID_ID);
                } else {
                    final TelephonyManager mTelephony = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
                    if (mTelephony.getDeviceId() != null) {
                        deviceId = mTelephony.getDeviceId();
                    } else {

                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                            String serialNumber = Build.getSerial();
                            MyLogger.error("", serialNumber);
                        } else {
                            MyLogger.error("", "dsadasd");
                        }


                        deviceId = Settings.Secure.getString(
                                context.getContentResolver(),
                                Settings.Secure.ANDROID_ID);
                    }
                }
            } catch (Exception e) {
                deviceId = e.getMessage();
                MyLogger.error("", deviceId);
            }
            MyLogger.error("serialNumber", deviceId);
        }
        // Check if deviceId is empty and assign a default value if necessary
        if (deviceId.trim().isEmpty()) {
            deviceId = Constants.empty;
        }
        return deviceId;
    }

    public static int getVersionNumber(Context context) {
        int versionCode = 0;
        try {
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            String versionName = packageInfo.versionName;
            versionCode = packageInfo.versionCode;
            // Do something with the versionName and versionCode
        } catch (PackageManager.NameNotFoundException e) {
            MyLogger.error("", e.getMessage());

            // Handle exception
        }
        return versionCode;
    }


}
