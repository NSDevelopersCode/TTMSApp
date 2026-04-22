package com.a2z.ttms.fragments;

import static com.a2z.ttms.controller.AppController.TAG;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.a2z.ttms.ListClass;
import com.a2z.ttms.MainActivity;
import com.a2z.ttms.R;
import com.a2z.ttms.adapters.ContactsAdapter;
import com.a2z.ttms.adapters.DetailAdapter;
import com.a2z.ttms.adapters.MyAdapter;
import com.a2z.ttms.blue.BluetoothService;
import com.a2z.ttms.blue.DeviceListActivity;
import com.a2z.ttms.controller.ApiController;
import com.a2z.ttms.controller.AppConstants;
import com.a2z.ttms.controller.AppController;
import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.controller.InternetCheck;
import com.a2z.ttms.db.DBHelper;
import com.a2z.ttms.log.MyLogger;
import com.a2z.ttms.model.OfflineModel;
import com.a2z.ttms.model.PrintingObject;
import com.a2z.ttms.model.TicketDetailObject;
import com.a2z.ttms.model.TicketViolationsObject;
import com.a2z.ttms.model.request.RequestObjectTicketIssuance;
import com.a2z.ttms.sp.SP;
import com.a2z.ttms.utils.NetworkUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

public class FragmentDetailSummary extends Fragment {
    View view;
    Context context;
    FragmentActivity getActivity;

    ImageView backButton;
    ImageView imageviewMenu;
    public static ListView listView;
    public static  String ticketNo;
    List<Boolean> isPrint;
    public static String TicketNo;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MainActivity.isDashboard = false;
        MainActivity.isSubmitted = false;
        MainActivity.isWebView = false;
        isPrint = new ArrayList<>();
        context = getActivity();
        getActivity = getActivity();
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_detail_summary, container, false);

        DBHelper dbHelper = new DBHelper(getActivity);
        Date currentTime = new Date();
        listView = view.findViewById(R.id.listViewSummary);

        if (InternetCheck.isInternetAvailable(getActivity())) {
            boolean isPingSuccess = NetworkUtils.ping(getActivity());
            if (isPingSuccess) {
                new ApiController().summaryDetailReport(getActivity(), getActivity());
            }

        } else {
            ArrayList<OfflineModel> getData = new DBHelper(getActivity()).todaySummary();
            if (getData.size() > 0) {
                SimpleDateFormat formatter = new SimpleDateFormat("dd MMM yyyy hh:mm:ss aa");
                String AuthUserArray = new SP().loadPreferences(context, "AuthUserArray");
                String _TOName_ = "";
                try {
                    JSONArray jsonArray = new JSONArray(AuthUserArray);
                    JSONObject tableObject = jsonArray.getJSONObject(0);
                    _TOName_ = tableObject.getString("TOName");
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                ListClass.ticketDetailObject.clear();
//                Toast.makeText(context, "" + getData.size(), Toast.LENGTH_SHORT).show();

                for (int j = 0; j < getData.size(); j++) {
                    int TicketAmount = 0;
                    TicketDetailObject object = new TicketDetailObject();
                    RequestObjectTicketIssuance c = new Gson().fromJson(getData.get(j).getOfflineDataArray(), RequestObjectTicketIssuance.class);

                    int TicketAction_ID = c.getTicketObject().get(0).TicketAction_ID;
                    int OffenderType_ID = c.getTicketObject().get(0).OffenderType_ID;
                    String DocumentNumber = c.getTicketObject().get(0).DocumentNumber;
                    String TicketNo = c.getTicketObject().get(0).TicketNo;
                    String OffenderName = c.getTicketObject().get(0).OffenderName;
                    String MobileNumber = c.getTicketObject().get(0).MobileNumber;
                    String VehicleNumber = c.getTicketObject().get(0).VehicleNumber;
                    String DocumentName = c.getTicketObject().get(0).DocumentName;
                    String TerminalName = c.getTicketObject().get(0).TerminalName;
                    boolean isReprint = c.getTicketObject().get(0).isReprint;
                    object.setTicketNo(TicketNo);
                    object.setIsPrintable(OffenderType_ID + "");
                    String ticketStatus = "";
                    String infoMessage = "";
                    if (TicketAction_ID == 1) {
                        object.setStr1("License No");
                        object.setStr2("");
                        object.setDocumentName("");
                        ticketStatus = Constants.ticketStatusPaid;
                        infoMessage = Constants.DocStatusHandOver;
                    }


                    if (TicketAction_ID == 2) {
//                        DocumentName = "DocumentName";
                        object.setDocumentName(DocumentName);
                        object.setStr1("Document No");
                        object.setStr2("Document Type");
                        ticketStatus = Constants.ticketStatusUnPaid;
                        infoMessage = Constants.DocStatusDocTaken;
                    }


                    if (TicketAction_ID == 3) {
//                        TerminalName = "TerminalName";
                        DocumentNumber = TerminalName;
                        object.setDocumentNumber(TerminalName);
                        object.setStr1("Terminal Name");
                        object.setStr2("");
                        ticketStatus = Constants.ticketStatusImpound;
                        infoMessage = Constants.DocStatusImpound;
                    }


                    object.setDocumentNumber(DocumentNumber);
                    SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
                    Date date = null;
                    try {
                        date = dateFormat.parse(getData.get(j).getOfflineDataArrayDateTime());

                    } catch (ParseException e) {
                        e.printStackTrace();
                    }

                    object.setIssuanceDateTime(formatter.format(date));
//                    object.setIssuanceDateTime(getData.get(j).getOfflineDataArrayDateTime());
                    object.setTOName(_TOName_);
                    object.setDistrictName("");
                    object.setCNIC("");
                    object.setTicketNo(TicketNo);
                    object.setLicenseNo("");
                    object.setMobileNumber(MobileNumber);
                    object.setIsUnderAge("");
                    object.setOffenderType("");
                    object.setOffenderName(OffenderName);
                    object.setVehicleType("");
                    object.setVehicleNumber(VehicleNumber);
                    object.setDocumentName(DocumentName);
                    object.setTerminalName(TerminalName);
                    object.setTicketAction_ID(TicketAction_ID + "");
                    object.setTicketStatus(ticketStatus);
                    object.setInfoMessage(infoMessage);

                    long timeDifference = currentTime.getTime() - date.getTime();
                    SP sp = new SP();
                    int reprintMinutes = 0;
                    try {
                        reprintMinutes = Integer.parseInt(sp.loadPreferences(context, "reprintMinutes"));
                    } catch (Exception e) {
                        reprintMinutes = 0;
                    }
                    long l = (long) reprintMinutes * 60 * 1000;
                    boolean b = timeDifference > l;
                    Log.e("reprintMinutes001122", "reprintMinutes0: " + date);
                    Log.e("reprintMinutes001122", "reprintMinutes0: " + currentTime.getTime());
                    Log.e("reprintMinutes001122", "reprintMinutes02: " + date.getTime());
                    Log.e("reprintMinutes001122", "reprintMinutes2: " + l);
                    Log.e("reprintMinutes001122", "reprintMinutes2: " + reprintMinutes);
                    Log.e("reprintMinutes001122", "reprintMinutes: " + timeDifference);
                    Log.e("reprintMinutes001122", "reprintMinutes: " + b);
                    Log.e("reprintMinutes001122", "reprintMinutes: " + isReprint);
                    AppController    appController = new AppController();
                    boolean isOfflineMode = appController.isOfflineMode(getActivity());
                    if (isOfflineMode) {
                    if (b) {
                        isPrint.add(false);
                        object.setIsPrintable(0 + "");
                    } else {
                        isPrint.add(true);
                        object.setIsPrintable(1 + "");
                    }
                }else{
                    if (isReprint) {
                        object.setIsPrintable(0 + "");
                    } else {
                        object.setIsPrintable(1 + "");
                    }
                }



                    for (int k = 0; k < c.getTicketViolationsObject().size(); k++) {
                        TicketViolationsObject t = c.getTicketViolationsObject().get(k);
                        TicketAmount += Integer.parseInt(t.getViolationAmount());
                    }
                    object.setTicketAmount(TicketAmount + "");
                    ListClass.ticketDetailObject.add(object);
                }

                DetailAdapter adapter = new DetailAdapter(getActivity, getActivity, ListClass.ticketDetailObject);
                listView.setAdapter(adapter);
            }


        }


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


        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int pos, long l) {
                 ticketNo = ListClass.ticketDetailObject.get(pos).getTicketNo();
                String isPrintable = ListClass.ticketDetailObject.get(pos).getIsPrintable();

//                    Toast.makeText(getActivity, "" + isPrintable, Toast.LENGTH_SHORT).show();
                try {
                    if (InternetCheck.isInternetAvailable(context)) {
                        if (Integer.parseInt(isPrintable) == 1) {
                            boolean isPingSuccess = NetworkUtils.ping(context);
                            if (isPingSuccess) {
                                new ApiController().rePrint(context, getActivity, ticketNo);
                            }

                        }
                    } else {
                        if (isPrintable == "1") {
//                            Toast.makeText(getActivity, "" + ticketNo, Toast.LENGTH_SHORT).show();
                            ArrayList<OfflineModel> getOfflineData = dbHelper.getOfflineData(ticketNo);
                            SimpleDateFormat formatter = new SimpleDateFormat("dd MMM yyyy hh:mm aa");
                            String AuthUserArray = new SP().loadPreferences(context, "AuthUserArray");
                            String _TOName_ = "";
                            String eTicketNo = "";
                            int _TO_ID_ = 0;
                            String posUserId = "";
                            String DistrictName = "";
                            String _ServiceCharges_ = "17";
                            try {
                                JSONArray jsonArray = new JSONArray(AuthUserArray);
                                JSONObject tableObject = jsonArray.getJSONObject(0);
                                _TO_ID_ = tableObject.getInt("TOID");
                                _TOName_ = tableObject.getString("TOName");
                                posUserId = tableObject.getString("POSUserID");
                                DistrictName = tableObject.getString("DistrictName");
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                            if (getOfflineData.size() > 0) {
                                ListClass.ticketDetailObject.clear();
                                ListClass.printingListRePrint.clear();
                                for (int j = 0; j < getOfflineData.size(); j++) {
                                    int TicketAmount = 0;
                                    TicketDetailObject object = new TicketDetailObject();
                                    RequestObjectTicketIssuance c = new Gson().fromJson(getOfflineData.get(j).getOfflineDataArray(), RequestObjectTicketIssuance.class);

                                    int TicketAction_ID = c.getTicketObject().get(0).TicketAction_ID;
                                    int VehicleDistrict_ID = c.getTicketObject().get(0).VehicleDistrict_ID;
                                    String LicenseNo = c.getTicketObject().get(0).LicenseNo;
                                    int DistrictTerminal_ID = c.getTicketObject().get(0).DistrictTerminal_ID;
                                    int OffenderType_ID = c.getTicketObject().get(0).OffenderType_ID;
                                    String DocumentNumber = c.getTicketObject().get(0).DocumentNumber;
                                    String TerminalName = c.getTicketObject().get(0).TerminalName;
                                    String DocumentName = c.getTicketObject().get(0).DocumentName;
                                    int DocumentType_ID = c.getTicketObject().get(0).DocumentType_ID;
                                    int VehicleType_ID = c.getTicketObject().get(0).VehicleType_ID;
                                    int VehicleCategory_ID = c.getTicketObject().get(0).VehicleCategory_ID;
                                    int DutyPoint_ID = c.getTicketObject().get(0).DutyPoint_ID;
                                    int District_ID = c.getTicketObject().get(0).District_ID;
                                    int documentCellId = c.getTicketObject().get(0).DocumentCell_ID;
                                    int boxId = c.getTicketObject().get(0).Box_ID;
                                    TicketNo = c.getTicketObject().get(0).TicketNo;
                                    String OffenderName = c.getTicketObject().get(0).OffenderName;
                                    String MobileNumber = c.getTicketObject().get(0).MobileNumber;
                                    String VehicleNumber = c.getTicketObject().get(0).VehicleNumber;


                                    object.setTicketNo(TicketNo);
                                    object.setIsPrintable(OffenderType_ID + "");
                                    String ticketStatus = "";
                                    String infoMessage = "";
                                    if (TicketAction_ID == Constants.PAID) {
                                        object.setStr1("License No");
                                        object.setStr2("");
                                        object.setDocumentName("");
                                        ticketStatus = Constants.ticketStatusPaid;
                                        infoMessage = Constants.DocStatusHandOver;
                                    }


                                    if (TicketAction_ID == Constants.UNPAID) {
//                                DocumentName = "DocumentName";
                                        object.setDocumentName(DocumentName);
                                        object.setStr1("Document No");
                                        object.setStr2("Document Type");
                                        ticketStatus = Constants.ticketStatusUnPaid;
                                        infoMessage = Constants.DocStatusDocTaken;
                                    }


                                    if (TicketAction_ID == Constants.ImPound) {
//                                TerminalName = "TerminalName";
                                        DocumentNumber = TerminalName;
                                        object.setDocumentNumber(TerminalName);
                                        object.setStr1("Terminal Name");
                                        object.setStr2("");
                                        ticketStatus = Constants.ticketStatusImpound;
                                        infoMessage = Constants.DocStatusImpound;
                                    }


                                    object.setDocumentNumber(DocumentNumber);
                                    SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
                                    Date date = null;
                                    try {
                                        date = dateFormat.parse(getOfflineData.get(j).getOfflineDataArrayDateTime());
                                    } catch (ParseException e) {
                                        e.printStackTrace();
                                    }

                                    object.setIssuanceDateTime(formatter.format(date));
                                    object.setTOName(_TOName_);
                                    object.setDistrictName("");
                                    object.setCNIC("");
                                    object.setTicketNo(TicketNo);
                                    object.setLicenseNo("");
                                    object.setMobileNumber(MobileNumber);
                                    object.setIsUnderAge("");
                                    object.setOffenderType("");
                                    object.setOffenderName(OffenderName);
                                    object.setVehicleType("");
                                    object.setVehicleNumber(VehicleNumber);
                                    object.setDocumentName(DocumentName);
                                    object.setTerminalName(TerminalName);
                                    object.setTicketAction_ID(TicketAction_ID + "");
                                    object.setTicketStatus(ticketStatus);
                                    object.setInfoMessage(infoMessage);
                                    for (int k = 0; k < c.getTicketViolationsObject().size(); k++) {
                                        TicketViolationsObject t = c.getTicketViolationsObject().get(k);
                                        TicketAmount += Integer.parseInt(t.getViolationAmount());
                                    }
                                    object.setTicketAmount(TicketAmount + "");

                                    ListClass.ticketDetailObject.add(object);
                                    try {


                                        if (TicketAction_ID == Constants.PAID) {
                                            String receiptDataOffline = new SP().loadPreferences(context, Constants.cashPaid);
                                            JSONArray jsonArray = new JSONArray(receiptDataOffline);
                                            // Iterate over the elements
                                            ListClass.printingListOffline.clear();
                                            eTicketNo = TicketNo;


                                            String dateString = dateFormat.format(date); // convert the date to a string in the specified format
                                            MyLogger.error("date", dateString);
                                            for (int z = 0; z < jsonArray.length(); z++) {
                                                JSONObject jsonObject = jsonArray.getJSONObject(z);
                                                int DeviceType = jsonObject.getInt("DeviceType");
                                                int dataType = jsonObject.getInt("DataType");
                                                int fontSize = jsonObject.getInt("FontSize");
                                                boolean isBold = jsonObject.getBoolean("IsBold");
                                                int textAlignment = jsonObject.getInt("TextAlignment");
                                                int delayInMilli = jsonObject.getInt("DelayInMilli");
                                                boolean beep = jsonObject.getBoolean("Beep");
                                                int t = 0;

                                                int total = 0;
                                                for (int k = 0; k < c.getTicketViolationsObject().size(); k++) {
                                                    MyLogger.error("AMount ", c.getTicketViolationsObject().get(k).getViolationAmount());
                                                    total += Integer.parseInt(c.getTicketViolationsObject().get(k).getViolationAmount());
                                                }
                                                t = total + Integer.parseInt(_ServiceCharges_);
                                                String data = "";
                                                if (dataType == 2) {
                                                    data = jsonObject.getString("Data")
                                                            .replace("_DistrictName_", DistrictName)
                                                            .replace("_TicketNo_", TicketNo)
                                                            .replace("_OffenderName_", OffenderName)
                                                            .replace("_VehicleNumber_", VehicleNumber)
                                                            .replace("_ViolationsCodes_", getOfflineData.get(j).getViolationCodes())
                                                            .replace("_TicketAmount_", total + "")
                                                            .replace("_ServiceCharges_", _ServiceCharges_)
                                                            .replace("_TOName_", _TOName_)
                                                            .replace("_UserID_", posUserId)
                                                            .replace("_TotalAmount_", t + "")
                                                            .replace("_TempPaid_", "1")
                                                            .replace("_DocumentNumber_", DocumentNumber)

                                                            .replace("_POSIssuanceDateTime_", getOfflineData.get(j).getOfflineDataArrayDateTime())
                                                            .replace("_TO_ID_", String.valueOf(_TO_ID_))
                                                            .replace("_DutyPoint_ID_", String.valueOf(DutyPoint_ID))
                                                            .replace("_District_ID_", String.valueOf(District_ID))
                                                            .replace("_TicketAction_ID_", TicketAction_ID + "")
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
                                                            .replace("_ViolationsCodes_", getOfflineData.get(j).getViolationCodes())
                                                            .replace("_TicketAmount_", total + "")
                                                            .replace("_ServiceCharges_", _ServiceCharges_)
                                                            .replace("_TOName_", _TOName_)
                                                            .replace("_UserID_", posUserId)
                                                            .replace("_TotalAmount_", t + "")
                                                            .replace("_TempPaid_", "1")
                                                            .replace("_DocumentNumber_", DocumentNumber)

                                                            .replace("_POSIssuanceDateTime_", getOfflineData.get(j).getOfflineDataArrayDateTime())
                                                            .replace("_TO_ID_", String.valueOf(_TO_ID_))
                                                            .replace("_DutyPoint_ID_", String.valueOf(DutyPoint_ID))
                                                            .replace("_District_ID_", String.valueOf(District_ID))
                                                            .replace("_TicketAction_ID_", TicketAction_ID + "")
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

                                                data = addString(DistrictName, data);

                                                PrintingObject printingObject = new PrintingObject();
                                                printingObject.setDeviceType(DeviceType);
                                                printingObject.setDataType(dataType);

                                                printingObject.setData(data);
                                                printingObject.setBold(isBold);
                                                printingObject.setBeep(beep);
                                                printingObject.setFontSize(fontSize);
                                                printingObject.setDelayInMilli(delayInMilli);
                                                printingObject.setTextAlignment(textAlignment);

                                                ListClass.printingListRePrint.add(printingObject);
                                            }
                                        } else if (TicketAction_ID == Constants.UNPAID) {
                                            //long string
                                            String receiptDataOffline = new SP().loadPreferences(context, Constants.documentTaken);

                                            JSONArray jsonArray = new JSONArray(receiptDataOffline);
                                            // Iterate over the elements
                                            ListClass.printingListRePrint.clear();
                                            eTicketNo = TicketNo;
                                            for (int z = 0; z < jsonArray.length(); z++) {
                                                JSONObject jsonObject = jsonArray.getJSONObject(z);
                                                int DeviceType = jsonObject.getInt("DeviceType");
                                                int dataType = jsonObject.getInt("DataType");
                                                int fontSize = jsonObject.getInt("FontSize");
                                                boolean isBold = jsonObject.getBoolean("IsBold");
                                                int textAlignment = jsonObject.getInt("TextAlignment");
                                                int delayInMilli = jsonObject.getInt("DelayInMilli");
                                                boolean beep = jsonObject.getBoolean("Beep");
                                                int t = 0;
                                                int total = 0;
                                                for (int k = 0; k < c.getTicketViolationsObject().size(); k++) {
                                                    MyLogger.error("AMount ", c.getTicketViolationsObject().get(k).getViolationAmount());
                                                    total += Integer.parseInt(c.getTicketViolationsObject().get(k).getViolationAmount());
                                                }
                                                String dateString = dateFormat.format(date); // convert the date to a string in the specified format

                                                t = total + Integer.parseInt(_ServiceCharges_);
                                                String data = "";
                                                if (dataType == 2) {
                                                    data = jsonObject.getString("Data")
                                                            .replace("_DistrictName_", DistrictName)
                                                            .replace("_TicketNo_", TicketNo)
                                                            .replace("_OffenderName_", OffenderName)
                                                            .replace("_VehicleNumber_", VehicleNumber)
                                                            .replace("_TicketAmount_", total + "")
                                                            .replace("_ServiceCharges_", _ServiceCharges_)
                                                            .replace("_TempPaid_", "0")
                                                            .replace("_TOName_", _TOName_)
                                                            .replace("_DocumentName_", DocumentName)
                                                            .replace("_DocumentNumber_", DocumentNumber)
                                                            .replace("_UserID_", posUserId)
                                                            .replace("_TotalAmount_", t + "")
                                                            .replace("_ViolationsCodes_", getOfflineData.get(j).getViolationCodes())

                                                            .replace("_POSIssuanceDateTime_", getOfflineData.get(j).getOfflineDataArrayDateTime())
                                                            .replace("_TO_ID_", String.valueOf(_TO_ID_))
                                                            .replace("_DutyPoint_ID_", String.valueOf(DutyPoint_ID))
                                                            .replace("_District_ID_", String.valueOf(District_ID))
                                                            .replace("_TicketAction_ID_", String.valueOf(TicketAction_ID))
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
                                                            .replace("_TicketAmount_", total + "")
                                                            .replace("_ServiceCharges_", _ServiceCharges_)
                                                            .replace("_TempPaid_", "0")
                                                            .replace("_TOName_", _TOName_)
                                                            .replace("_DocumentName_", DocumentName)
                                                            .replace("_DocumentNumber_", DocumentNumber)
                                                            .replace("_UserID_", posUserId)
                                                            .replace("_TotalAmount_", t + "")
                                                            .replace("_ViolationsCodes_", getOfflineData.get(j).getViolationCodes())

                                                            .replace("_POSIssuanceDateTime_", getOfflineData.get(j).getOfflineDataArrayDateTime())
                                                            .replace("_TO_ID_", String.valueOf(_TO_ID_))
                                                            .replace("_DutyPoint_ID_", String.valueOf(DutyPoint_ID))
                                                            .replace("_District_ID_", String.valueOf(District_ID))
                                                            .replace("_TicketAction_ID_", String.valueOf(TicketAction_ID))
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
                                                data = addString(DistrictName, data);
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

                                                ListClass.printingListRePrint.add(printingObject);
                                            }
                                        } else if (TicketAction_ID == Constants.ImPound) {
                                            //long string
                                            String receiptDataOffline = new SP().loadPreferences(context, Constants.impound);

                                            JSONArray jsonArray = new JSONArray(receiptDataOffline);
                                            // Iterate over the elements
                                            ListClass.printingListRePrint.clear();
                                            eTicketNo = TicketNo;
                                            for (int z = 0; z < jsonArray.length(); z++) {
                                                JSONObject jsonObject = jsonArray.getJSONObject(z);
                                                int DeviceType = jsonObject.getInt("DeviceType");
                                                int dataType = jsonObject.getInt("DataType");
                                                int fontSize = jsonObject.getInt("FontSize");
                                                boolean isBold = jsonObject.getBoolean("IsBold");
                                                int textAlignment = jsonObject.getInt("TextAlignment");
                                                int delayInMilli = jsonObject.getInt("DelayInMilli");
                                                boolean beep = jsonObject.getBoolean("Beep");
                                                int t = 0;
                                                int total = 0;
                                                for (int k = 0; k < c.getTicketViolationsObject().size(); k++) {
                                                    MyLogger.error("AMount ", c.getTicketViolationsObject().get(k).getViolationAmount());
                                                    total += Integer.parseInt(c.getTicketViolationsObject().get(k).getViolationAmount());
                                                }
                                                t = total + Integer.parseInt(_ServiceCharges_);
                                                String data = "";
                                                String dateString = dateFormat.format(date); // convert the date to a string in the specified format

                                                if (dataType == 2) {
                                                    data = jsonObject.getString("Data")
                                                            .replace("_DistrictName_", DistrictName)
                                                            .replace("_TicketNo_", TicketNo)
                                                            .replace("_OffenderName_", OffenderName)
                                                            .replace("_VehicleNumber_", VehicleNumber)
                                                            .replace("_TerminalName_", TerminalName)
                                                            .replace("_ViolationsCodes_", getOfflineData.get(j).getViolationCodes())
                                                            .replace("_TicketAmount_", total + "")
                                                            .replace("_ServiceCharges_", _ServiceCharges_)
                                                            .replace("_TOName_", _TOName_)
//                                                    .replace("_DocumentName_", ListClass.fragment2.get(0).getDocNo())
                                                            .replace("_UserID_", posUserId)
                                                            .replace("_TotalAmount_", t + "")
                                                            .replace("_DocumentNumber_", "")

                                                            .replace("_ViolationsCodes_", getOfflineData.get(j).getViolationCodes())
                                                            .replace("_TempPaid_", "0")
                                                            .replace("_POSIssuanceDateTime_", getOfflineData.get(j).getOfflineDataArrayDateTime())
                                                            .replace("_TO_ID_", String.valueOf(_TO_ID_))
                                                            .replace("_DutyPoint_ID_", String.valueOf(DutyPoint_ID))
                                                            .replace("_District_ID_", String.valueOf(District_ID))
                                                            .replace("_TicketAction_ID_", String.valueOf(TicketAction_ID))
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
                                                            .replace("_TerminalName_", TerminalName)
                                                            .replace("_ViolationsCodes_", getOfflineData.get(j).getViolationCodes())
                                                            .replace("_TicketAmount_", total + "")
                                                            .replace("_ServiceCharges_", _ServiceCharges_)
                                                            .replace("_TOName_", _TOName_)
//                                                        .replace("_DocumentName_", ListClass.fragment2.get(0).getDocNo())
                                                            .replace("_UserID_", posUserId)
                                                            .replace("_TotalAmount_", t + "")
                                                            .replace("_DocumentNumber_", "")

                                                            .replace("_ViolationsCodes_", getOfflineData.get(j).getViolationCodes())
                                                            .replace("_TempPaid_", "0")
                                                            .replace("_POSIssuanceDateTime_", getOfflineData.get(j).getOfflineDataArrayDateTime())
                                                            .replace("_TO_ID_", String.valueOf(_TO_ID_))
                                                            .replace("_DutyPoint_ID_", String.valueOf(DutyPoint_ID))
                                                            .replace("_District_ID_", String.valueOf(District_ID))
                                                            .replace("_TicketAction_ID_", String.valueOf(TicketAction_ID))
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
                                                data = addString(DistrictName, data);
                                                PrintingObject printingObject = new PrintingObject();
                                                printingObject.setDeviceType(DeviceType);
                                                printingObject.setDataType(dataType);

                                                printingObject.setData(data);
                                                printingObject.setBold(isBold);
                                                printingObject.setBeep(beep);
                                                printingObject.setFontSize(fontSize);
                                                printingObject.setDelayInMilli(delayInMilli);
                                                printingObject.setTextAlignment(textAlignment);

                                                ListClass.printingListRePrint.add(printingObject);
                                            }
                                        }


                                    } catch (JSONException e) {
                                        Toast.makeText(context, "Exception : " + e.getMessage(), Toast.LENGTH_LONG).show();
//                                  MyLogger.error(TAG, "Exception: " + e.getMessage());
                                    }
                                }
//                          MyLogger.error("isPrint001",""+isPrint);
//                          MyLogger.error("isPrint001",""+isPrint.get(pos));

//                            boolean b= Objects.equals(isPrint.get(pos), true);
//                              MyLogger.error("isPrint001",""+b);

//                        Toast.makeText(getActivity, ""+isPrint, Toast.LENGTH_SHORT).show();
//                                if (false) {
                                if (isPrintable == "1") {
                                    ((MainActivity) context).loadFragment(AppConstants.FragmentNames.printAll, Constants.printTodaySummary, new OfflineModel());
                                }

                            }

                        }
                    }

                } catch (Exception e) {
                    Toast.makeText(getActivity, e.getMessage(), Toast.LENGTH_SHORT).show();
                }


            }


        });

        return view;
    }

    public String addString(String searchString, String data) {
//    String searchString = DistrictName;
        int index = data.indexOf(searchString);
//                                            searchString =searchString+"\n";

        if (index != -1) {
            StringBuilder modifiedString = new StringBuilder(data);
            modifiedString.insert(index + searchString.length(), "\nDuplicate");
            String result = modifiedString.toString();
            data = result;
            System.out.println(result);
        } else {
            System.out.println("Search string not found in the original string.");
        }
        return data;
    }

}

