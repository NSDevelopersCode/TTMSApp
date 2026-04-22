package com.a2z.ttms.adapters;

import static com.a2z.ttms.controller.AppController.TAG;

import android.app.Activity;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.FragmentActivity;

import com.google.gson.Gson;
import com.a2z.ttms.ListClass;
import com.a2z.ttms.MainActivity;
import com.a2z.ttms.R;
import com.a2z.ttms.controller.ApiController;
import com.a2z.ttms.controller.AppConstants;
import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.controller.InternetCheck;
import com.a2z.ttms.db.DBHelper;
import com.a2z.ttms.fragments.FragmentDetailSummary;
import com.a2z.ttms.fragments.FragmentPrint;
import com.a2z.ttms.log.MyLogger;
import com.a2z.ttms.model.DepositSlipModel;
import com.a2z.ttms.model.OfflineModel;
import com.a2z.ttms.model.PrintingObject;
import com.a2z.ttms.model.TicketDetailObject;
import com.a2z.ttms.model.TicketViolationsObject;
import com.a2z.ttms.model.request.RequestObjectTicketIssuance;
import com.a2z.ttms.sp.SP;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DetailAdapter extends ArrayAdapter<TicketDetailObject> {

    public static List<TicketDetailObject> list;
    private final Activity context;
    private final FragmentActivity getActivity;

    public DetailAdapter(Activity context, FragmentActivity getactivity, List<TicketDetailObject> list) {
        super(context, R.layout.detail_item, list);
        this.context = context;
        this.getActivity = getactivity;
        DetailAdapter.list = list;
    }

    static class ViewHolder {
        protected TextView tv1;
        protected TextView tv2;
        protected TextView tv3;
        protected TextView tv4;
        protected TextView tv5;
        protected TextView tv6;
        protected TextView tv7;
        protected TextView tv8;
        protected TextView tv9;
        protected TextView tv10;
        protected TextView tv11;
        protected TextView tv12;
        protected TextView tv13;
        protected TextView btn;

    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {

        final ViewHolder viewHolder;
        if (convertView == null) {
            final LayoutInflater inflator = context.getLayoutInflater();
            convertView = inflator.inflate(R.layout.detail_item, null);
            viewHolder = new ViewHolder();
            viewHolder.tv1 = convertView.findViewById(R.id.txt_dateSumary);
            viewHolder.tv2 = convertView.findViewById(R.id.Txt_amount);
            viewHolder.tv3 = convertView.findViewById(R.id.txt_SargentName);
            viewHolder.tv4 = convertView.findViewById(R.id.txt_violatorName);

            viewHolder.tv5 = convertView.findViewById(R.id.txt_ViolatorMobile);
            viewHolder.tv6 = convertView.findViewById(R.id.txt_RegNo343);
            viewHolder.tv7 = convertView.findViewById(R.id.txt_DocNo343);

            viewHolder.tv8 = convertView.findViewById(R.id.txt_DocType343);
            viewHolder.tv9 = convertView.findViewById(R.id.DocNo343);
            viewHolder.tv10 = convertView.findViewById(R.id.DocType343);
            viewHolder.tv11 = convertView.findViewById(R.id.txt_challan);
            viewHolder.tv12 = convertView.findViewById(R.id.txt_status_payment343);
            viewHolder.tv13 = convertView.findViewById(R.id.txt_handoverstatus);
            viewHolder.btn = convertView.findViewById(R.id.summary_print);


            convertView.setTag(viewHolder);
            convertView.setTag(R.id.txt_dateSumary, viewHolder.tv1);
            convertView.setTag(R.id.Txt_amount, viewHolder.tv2);
            convertView.setTag(R.id.txt_SargentName, viewHolder.tv3);
            convertView.setTag(R.id.txt_violatorName, viewHolder.tv4);
            convertView.setTag(R.id.txt_ViolatorMobile, viewHolder.tv5);
            convertView.setTag(R.id.txt_RegNo343, viewHolder.tv6);
            convertView.setTag(R.id.txt_DocNo343, viewHolder.tv7);
            convertView.setTag(R.id.txt_DocType343, viewHolder.tv8);
//            convertView.setTag(R.id.txt_Zone545, viewHolder.tv9);
//            convertView.setTag(R.id.txt_PS545, viewHolder.tv10);
            convertView.setTag(R.id.txt_challan, viewHolder.tv11);
            convertView.setTag(R.id.txt_status_payment343, viewHolder.tv12);
            convertView.setTag(R.id.txt_handoverstatus, viewHolder.tv13);
        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }
//

        viewHolder.tv1.setText(list.get(position).getIssuanceDateTime());
        viewHolder.tv2.setText(list.get(position).getTicketAmount());
        viewHolder.tv3.setText(list.get(position).getTOName());
        viewHolder.tv4.setText(list.get(position).getOffenderName());
        viewHolder.tv5.setText(list.get(position).getMobileNumber());
        viewHolder.tv6.setText(list.get(position).getVehicleNumber());
        viewHolder.tv7.setText(list.get(position).getDocumentNumber());
        viewHolder.tv8.setText(list.get(position).getDocumentName());
        viewHolder.tv11.setText("e-Challan ID: " + list.get(position).getTicketNo());
        viewHolder.tv12.setText(list.get(position).getTicketStatus());
        viewHolder.tv13.setText(list.get(position).getInfoMessage());

        viewHolder.tv9.setText(list.get(position).getStr1());
        viewHolder.tv10.setText(list.get(position).getStr2());

        if (Integer.parseInt(list.get(position).getIsPrintable()) == 1) {
            viewHolder.btn.setVisibility(View.VISIBLE);
        } else if (Integer.parseInt(list.get(position).getIsPrintable()) == 0) {
            viewHolder.btn.setVisibility(View.GONE);
        }

        if ((list.get(position).getTicketStatus() == Constants.ticketStatusPaid)) {
            viewHolder.tv13.setTextColor(context.getColor(R.color.green));
            viewHolder.tv12.setTextColor(context.getColor(R.color.green));
        } else {
            viewHolder.tv13.setTextColor(context.getColor(R.color.red));
            viewHolder.tv12.setTextColor(context.getColor(R.color.red));
        }

        if (Integer.parseInt(list.get(position).getIsPrintable()) == 1) {
            viewHolder.btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                   FragmentDetailSummary. ticketNo =  list.get(position).getTicketNo();

                    if (InternetCheck.isInternetAvailable(context)) {
                        if (Integer.parseInt(list.get(position).getIsPrintable()) == 1) {
                            new ApiController().rePrint(context, getActivity, list.get(position).getTicketNo());
                        }
                    } else {
                        if (Integer.parseInt(list.get(position).getIsPrintable()) == 1) {
//                            Toast.makeText(getActivity, "" + ticketNo, Toast.LENGTH_SHORT).show();
                            ArrayList<OfflineModel> getOfflineData = new DBHelper(context).getOfflineData(list.get(position).getTicketNo());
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
                                    String TicketNo = c.getTicketObject().get(0).TicketNo;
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
//                                if (Integer.parseInt(list.get(position).getIsPrintable()) == 1) {
                                    ((MainActivity) context).loadFragment(AppConstants.FragmentNames.printAll, Constants.printTodaySummary, new OfflineModel());
//                                }

                            }

                        }

//                        Toast.makeText(context, "No Internet", Toast.LENGTH_LONG).show();
                    }

//                Toast.makeText(context, ""+position, Toast.LENGTH_LONG).show();

                }
            });
        }


        return convertView;
    }    public String addString(String searchString, String data) {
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