package com.a2z.ttms.fragments;


import android.content.Context;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.SparseBooleanArray;
import android.view.ActionMode;
import android.view.LayoutInflater;

import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;

import com.a2z.ttms.ListClass;
import com.a2z.ttms.MainActivity;
import com.a2z.ttms.R;
import com.a2z.ttms.adapters.ContactsAdapter;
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
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class FragmentViolationInfo extends Fragment {
    public static boolean isPrint = false;
    View view;
    Context context;
    ImageView btn1;
    double latitude = 0;
    double longitude = 0;
    ImageView btn2;
    public static TextView total;
    public static TextView count;
    ListView expandableListView;
    public static EditText etSearch;
    ActionMode actionMode;
    public long ticket = 0;
    public static ArrayList<ViolationModel> violationModelList;
    AppController appController;
    ApiController apiController;
    ImageView backButton;
    ImageView imageviewMenu;
    public static ViolationModel model = new ViolationModel();
    public static TicketViolationsObject ticketViolationsObject = null;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        isPrint = true;
        MainActivity.isDashboard = false;
        MainActivity.isSubmitted = false;
        MainActivity.isWebView = false;
        new AppController().hideKeyboard(getActivity());

        context = getActivity();
    }

    @Override
    public void onResume() {
          MyLogger.error("onresume4433", "onresume");
          MyLogger.error("onresume4433", "onresume Object " + violationModelList.size());
          MyLogger.error("onresume4433", "onresume:Model " + ListClass.violationsObjectsList.size());
        for (int z = 0; z < ListClass.violationsObjectsList.size(); z++) {
            ticketViolationsObject = ListClass.violationsObjectsList.get(z);
            if (ticketViolationsObject.isChecked) {
                for (int m = 0; m < violationModelList.size(); m++) {
                    model = violationModelList.get(m);
                    if (model.ViolationMappingID == ticketViolationsObject.ViolationMapping_ID) {
                        model.isChecked = true;
                        violationModelList.set(m, model);
                    }
                }
            }
        }
        super.onResume();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.activity_violation_js, container, false);

        appController = new AppController();
        apiController = new ApiController();
        SP sp = new SP();

        btn1 = view.findViewById(R.id.btn1);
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

        total = view.findViewById(R.id.total);
        count = view.findViewById(R.id.count);
        expandableListView = view.findViewById(R.id.lv);

        SparseBooleanArray sparseBooleanArray = new SparseBooleanArray();
        sparseBooleanArray.put(0, false);

        for (int i = 0; i < sparseBooleanArray.size(); i++) {
            int key = sparseBooleanArray.keyAt(i);
            boolean value = sparseBooleanArray.get(key);
            System.out.println("Key: " + key + ", Value: " + value);
        }

        boolean b = ListClass.violationsObjectsList.isEmpty();
        String s = ListClass.violationsObjectsList.size() + "";
        int sum = 0;
        int grandTotal = 0;
//
        for (int i = 0; i < ListClass.GrandTotal.size(); i++) {
            sum += ListClass.GrandTotal.get(i);
        }

        etSearch = view.findViewById(R.id.etSearch);
        btn2 = view.findViewById(R.id.btn2);
        new DBHelper(context).getTable3();

        ListClass.violationsObjectsList.clear();

        btn1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                getActivity().getSupportFragmentManager().popBackStack();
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
                        "4",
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

                Log.e("CancelOutput4",""+jsonString2);

                new AppController().clearAndNavigate(getActivity());

            }
        });
        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                actionMode = null;
                AppController.getOfflineTicketNo(context);
                ticket = Long.parseLong(ListClass.offlineTicketNoList.get(0));
                ListClass.violationsObjectsList.clear();
                for (int k = 0; k < violationModelList.size(); k++) {

                    model = violationModelList.get(k);
                    if (model.isChecked) {
                        ticketViolationsObject = new TicketViolationsObject(ticket, model.ViolationMappingID, Integer.parseInt(model.ViolationID),Integer.parseInt(model.SubViolation_ID), model.Amount,FragmentViolationInfo.model.SubViolationCode);
                        ticketViolationsObject.isChecked = true;
                        ticketViolationsObject.violationName = model.ViolationDetailsUrdu;
                        ListClass.violationsObjectsList.add(ticketViolationsObject);
                    }

                }
                if (ListClass.violationsObjectsList.size() == 0) {
                    Toast.makeText(getActivity(), "Select Violation", Toast.LENGTH_LONG).show();
                    return;

                }
                if (ListClass.violationsObjectsList.size() > 5) {
                    Toast.makeText(getActivity(), "Can Only Select 5 Violations", Toast.LENGTH_LONG).show();
                    return;
                }


                ((MainActivity) context).loadFragment(AppConstants.FragmentNames.print, Constants.empty, new OfflineModel());

            }
        });


        String str = "999";
        if (violationModelList == null) {
            violationModelList = new ArrayList<ViolationModel>();
            for (int i = 0; i < ListClass.violationList.size(); i++) {
                ViolationModel violationModel = new ViolationModel();
                violationModel.setViolationMappingID(ListClass.violationList.get(i).getViolationMappingID());
                violationModel.setViolationID(ListClass.violationList.get(i).getViolationID());
                violationModel.setViolationDetails(ListClass.violationList.get(i).getViolationDetails());

                violationModel.setSubViolation_ID(ListClass.violationList.get(i).getSubViolation_ID());
                violationModel.setSubViolationCode(ListClass.violationList.get(i).getSubViolationCode());


                String violationTitle = "";
                String violationAmount = "";
                String violationCode = "";
                str = ListClass.violationList.get(i).getSubViolationUrdu();
                if (str != null) {
                    violationTitle = ListClass.violationList.get(i).getSubViolationUrdu();
                    violationCode = ListClass.violationList.get(i).getViolationID() + "." + ListClass.violationList.get(i).getSubViolationCode();
                    violationAmount = ListClass.violationList.get(i).getAmount();

                } else {

                    violationTitle = ListClass.violationList.get(i).getViolationDetailsUrdu();
                    violationAmount = ListClass.violationList.get(i).getAmount();
                    violationCode = ListClass.violationList.get(i).getViolationID();

                }

                violationModel.setViolationDetailsUrdu(violationTitle);
                violationModel.setSubViolationCode(violationCode);
                violationModel.setAmount(violationAmount);
                violationModelList.add(violationModel);
            }
        }

        ContactsAdapter adapter = new ContactsAdapter(getActivity(), violationModelList, ticket);

        expandableListView.setAdapter(adapter);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                  MyLogger.error("TextWatcherTest", "afterTextChanged:\t" + s.toString());
            }
        });

        return view;
    }

}
