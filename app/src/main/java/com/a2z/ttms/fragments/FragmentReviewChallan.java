package com.a2z.ttms.fragments;

import static com.a2z.ttms.fragments.FragmentViolationInfo.model;
import static com.a2z.ttms.fragments.FragmentViolationInfo.ticketViolationsObject;
import static com.a2z.ttms.fragments.FragmentViolationInfo.violationModelList;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.ActionMode;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;

import com.a2z.ttms.ListClass;
import com.a2z.ttms.MainActivity;
import com.a2z.ttms.MyDialogue;
import com.a2z.ttms.R;
import com.a2z.ttms.adapters.ReviewAdapter;
import com.a2z.ttms.controller.ApiController;
import com.a2z.ttms.controller.AppConstants;
import com.a2z.ttms.controller.AppController;
import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.db.DBHelper;
import com.a2z.ttms.location.GPSTracker;
import com.a2z.ttms.log.MyLogger;
import com.a2z.ttms.model.AuthenticationObject;
import com.a2z.ttms.model.OfflineModel;
import com.a2z.ttms.model.ProductObject;
import com.a2z.ttms.model.TicketObject;
import com.a2z.ttms.model.TicketViolationsObject;
import com.a2z.ttms.model.ViolationModel;
import com.a2z.ttms.model.request.RequestObjectTicketIssuance;
import com.a2z.ttms.sp.SP;
import com.a2z.ttms.utils.NetworkUtils;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class FragmentReviewChallan extends Fragment {
    ImageView backButton;
    ImageView imageviewMenu;
    View view;
    Context context;
    ActionMode actionMode;
    public long ticket = 0;
//    public static ArrayList<ViolationModel> violationModelList;
//    public static ViolationModel model = new ViolationModel();
//    public static TicketViolationsObject ticketViolationsObject = null;


    ImageView btn1, btn3;
    public static Button btn2;
    AppController appController;
    ApiController apiController;
    TextView tv1, tv2, tv3, tv4, tv5, tv6, tv7, tv8, tv9;
    ListView lv;
    double latitude = 0;
    double longitude = 0;
    public static int total = 0;
    public static ArrayList<TicketViolationsObject> list = new ArrayList<>();

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        MainActivity.isDashboard = false;
        MainActivity.isSubmitted = false;
        MainActivity.isWebView = false;
        new AppController().hideKeyboard(getActivity());

        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_review_challan_info_js, container, false);
        SP sp = new SP();

        appController = new AppController();
        apiController = new ApiController();
        context = getActivity();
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
        btn1 = view.findViewById(R.id.btn1);
        btn3 = view.findViewById(R.id.btn3);
        btn2 = view.findViewById(R.id.btn2);


        tv1 = view.findViewById(R.id.tv05);


        tv2 = view.findViewById(R.id.txt_violator_name);
        tv3 = view.findViewById(R.id.txt_violator_cnic);
        tv4 = view.findViewById(R.id.txt_mobile);
        tv5 = view.findViewById(R.id.txt_reg);
        tv6 = view.findViewById(R.id.txt_zone);
        tv7 = view.findViewById(R.id.txt_total_payable);
        tv8 = view.findViewById(R.id.txt_documentType);
        tv9 = view.findViewById(R.id.document_type);
        lv = view.findViewById(R.id.list_review_challan_info);
        list.clear();

        list.addAll(ListClass.violationsObjectsList);

        ReviewAdapter adapter = new ReviewAdapter(getActivity(), ListClass.violationsObjectsList);
        lv.setAdapter(adapter);


        String violationCode = "";
        total = 0;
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


            tv8.setText(ListClass.fragment2.get(0).getDocumentType() + " (" + (ListClass.fragment2.get(0).getDocNo()) + ")");

            if (ListClass.fragment2.get(0).getTicketActionID() == 1) {
                tv8.setVisibility(View.GONE);
                tv9.setVisibility(View.GONE);
            } else if (ListClass.fragment2.get(0).getTicketActionID() == 2) {
                tv9.setText("Document Name: ");
            } else if (ListClass.fragment2.get(0).getTicketActionID() == 3) {
                tv8.setText(ListClass.fragment2.get(0).getTerminalName());
                tv9.setText("Terminal Name: ");
            }
        } catch (Exception e) {
              MyLogger.error("Exception a ", e.getMessage());

        }

        GPSTracker gps = new GPSTracker(getActivity());
        if (gps.canGetLocation()) {
            latitude = gps.getLatitude();
            longitude = gps.getLongitude();
//            Toast.makeText(getActivity(), "Your Location is - \nLat: " + latitude + "\nLong: " + longitude, Toast.LENGTH_LONG).show();
        } else {
            gps.showSettingsAlert();
        }


        btn1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                OfflineModel cancelModel = new OfflineModel();
                Date date = new Date(); // get the current date

                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss"); // specify the date format you want
                String dateString = dateFormat.format(date); // convert the date to a string in the specified format
                MyLogger.error("date", dateString);

                ProductObject product= new ProductObject(Constants.PRODUCT_CODE_ONE, Constants.cancelTicket);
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

                Calendar calendar = Calendar.getInstance();
                SimpleDateFormat dateFormat1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String currentDateTime = dateFormat1.format(calendar.getTime());

                GPSTracker gps = new GPSTracker(getActivity());

                if (gps.canGetLocation()) {
                    latitude = gps.getLatitude();
                    longitude = gps.getLongitude();

                    sp.savePreferences(context, Constants.latitude, "" + latitude);
                    sp.savePreferences(context, Constants.longitude, "" + longitude);

                    latitude = Double.parseDouble(sp.loadPreferences(context, Constants.latitude));
                    longitude = Double.parseDouble(sp.loadPreferences(context, Constants.longitude));
                } else {
                    gps.showSettingsAlert();
                }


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
                        "5",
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


                actionMode = null;
                AppController.getOfflineTicketNo(context);
                ticket = Long.parseLong(ListClass.offlineTicketNoList.get(0));
                ListClass.violationsObjectsList.clear();
                for (int k = 0; k < violationModelList.size(); k++) {

                    model = violationModelList.get(k);
                    if (model.isChecked) {
                        ticketViolationsObject = new TicketViolationsObject(ticket, model.ViolationMappingID, Integer.parseInt(model.ViolationID), Integer.parseInt(model.SubViolation_ID), model.Amount,FragmentViolationInfo.model.SubViolationCode);
                        ticketViolationsObject.isChecked = true;
                        ticketViolationsObject.violationName = model.ViolationDetailsUrdu;
                        ListClass.violationsObjectsList.add(ticketViolationsObject);
                    }

                }
                if (ListClass.violationsObjectsList.size() == 0) {
//                    Toast.makeText(getActivity(), "Select Violation", Toast.LENGTH_LONG).show();
//                    return;

                }
                if (ListClass.violationsObjectsList.size() > 5) {
//                    Toast.makeText(getActivity(), "Can Only Select 5 Violations", Toast.LENGTH_LONG).show();
//                    return;
                }




                RequestObjectTicketIssuance request = new RequestObjectTicketIssuance();

                request.setAuthenticationObject(auth);
                request.setProductObject(product);
                request.setTicketObject(ListClass.ticketObjectList);
                request.setTicketViolationsObject(ListClass.violationsObjectsList);
                Gson gson = new Gson();

                String jsonString2 = gson.toJson(request);
                cancelModel.setOfflineDataArray(jsonString2);

//                DBHelper dbHelper = new DBHelper(context);
//                dbHelper.insertTable15(context,cancelModel);

                Log.e("CancelOutput5",""+jsonString2);

                new AppController().clearAndNavigate(getActivity());
//                new AppController().clearAndNavigate(getActivity());
            }
        });

        btn3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                ((MainActivity) getActivity()).loadFragment(AppConstants.FragmentNames.dashboard, Constants.empty, new OfflineModel());
                getActivity().getSupportFragmentManager().popBackStack();
            }
        });
        btn2.setVisibility(View.VISIBLE);
        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SP sp = new SP();
                try {
                    GPSTracker gps = new GPSTracker(getActivity());
                    if (gps.canGetLocation()) {
                        latitude = gps.getLatitude();
                        longitude = gps.getLongitude();

                        sp.savePreferences(context, Constants.latitude, "" + latitude);
                        sp.savePreferences(context, Constants.longitude, "" + longitude);

                        latitude = Double.parseDouble(sp.loadPreferences(context, Constants.latitude));
                        longitude = Double.parseDouble(sp.loadPreferences(context, Constants.longitude));
                    } else {
                        gps.showSettingsAlert();
                    }
//                    if (latitude != 0 && longitude != 0) {
                    String isLogout = sp.loadPreferences(context, Constants.isLogoutRequired);
                      MyLogger.error("isLogoutRequired0022", isLogout);
                    if(!isLogout.equals(Constants.empty)){
                        if(isLogout.equals("true")){
                            new MyDialogue().showCustomDialog(getActivity(), getActivity(), "Your account is blocked. Contact focal person.", 0, true, false);
                        }else{
                            apiController.ElectronicTicketIssuance(context, getActivity(), appController, latitude, longitude);
                            apiController.uploadChallan(context);
                        }
                    }else{
                        Toast.makeText(getActivity(), "isLogout empty" , Toast.LENGTH_LONG).show();
                    }
//                    boolean isLog = !(isLogout.equals(Constants.empty)) || isLogout.equals("true");
//
//                    if (isLog) {
//
//                    } else {
////                        Toast.makeText(getActivity(), "Your account is blocked. Contact focal person.", Toast.LENGTH_SHORT).show();
//                    }

//                    } else {
//                       new GPSTracker(getActivity()).canGetLocation();
//                        Toast.makeText(getActivity(), "Enable Location Service", Toast.LENGTH_SHORT).show();
//                    }
                } catch (Exception e) {
                    Toast.makeText(getActivity(), e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });
        return view;
    }


    /*****************************************************************************************************/


}
