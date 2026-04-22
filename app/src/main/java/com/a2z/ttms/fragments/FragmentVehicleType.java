package com.a2z.ttms.fragments;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;

import com.a2z.ttms.ListClass;
import com.a2z.ttms.MainActivity;
import com.a2z.ttms.R;
import com.a2z.ttms.adapters.DashboardAdapter;
import com.a2z.ttms.adapters.VehicleTypeAdapter;
import com.a2z.ttms.adapters.ViolationAdapter;
import com.a2z.ttms.controller.ApiController;
import com.a2z.ttms.controller.AppConstants;
import com.a2z.ttms.controller.AppController;
import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.db.DBHelper;
import com.a2z.ttms.location.GPSTracker;
import com.a2z.ttms.log.MyLogger;
import com.a2z.ttms.model.AuthenticationObject;
import com.a2z.ttms.model.DashoardModel;
import com.a2z.ttms.model.OfflineModel;
import com.a2z.ttms.model.ProductObject;
import com.a2z.ttms.model.TicketObject;
import com.a2z.ttms.model.VehicleModel;
import com.a2z.ttms.model.VehicleTypeModel;
import com.a2z.ttms.model.request.RequestObjectTicketIssuance;
import com.a2z.ttms.sp.SP;
import com.a2z.ttms.views.ViolationInfo;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class FragmentVehicleType extends Fragment {
    View view;
    Context context;
    GridView gridView;
    double latitude = 0;
    double longitude = 0;
    VehicleTypeAdapter adapter;
    public static int VehicleCategory_ID = 0;
    public static int VehicleType_ID = 0;
    public static int VehicleType_Old = 0;
    public static int pos = -1;
    public ArrayList<VehicleTypeModel> VehicleTypeList = null;
    //    private ImageView scrollIcon;
    ImageView backButton;
    ImageView imageviewMenu;

    ImageView btn1;
    ImageView btn2;
    Button btnRetry;
    DBHelper dbHelper;

    @Override
    public void onResume() {
          MyLogger.error("onresume44331111", "onresume");
//

        super.onResume();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MainActivity.isDashboard = false;
        MainActivity.isSubmitted = false;
        MainActivity.isWebView = false;
        new AppController().hideKeyboard(getActivity());

        context = getActivity();
    }


    int[] a = {R.drawable.one, R.drawable.two, R.drawable.three, R.drawable.four, R.drawable.five, R.drawable.six,
            R.drawable.seven,
            R.drawable.eight,
            R.drawable.nine,
            R.drawable.ten, R.drawable.eleven,
            R.drawable.twelve, R.drawable.thrteen,
            R.drawable.forteen,
            R.drawable.fifteen, R.drawable.sixteen,
            R.drawable.seventten, R.drawable.eighteen, R.drawable.ninteen, R.drawable.twenty,};

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.vehicle_type, container, false);
        gridView = view.findViewById(R.id.gv);
        btn1 = view.findViewById(R.id.btn1);
        btn2 = view.findViewById(R.id.btn2);
        SP sp = new SP();

//        VehicleTypeList.clear();
        dbHelper = new DBHelper(context);
        ArrayList<VehicleModel> tableData = dbHelper.getTable2();
          MyLogger.error("Vehicle DB Size", "" + tableData.size());

        if (VehicleTypeList == null) {
            VehicleTypeList = new ArrayList<VehicleTypeModel>();
            for (int i = 0; i < tableData.size(); i++) {
                VehicleTypeList.add(new VehicleTypeModel(
                        tableData.get(i).getVehicleType() +
                                "\n" + tableData.get(i).getVehicleTypeUrdu(), a[i]));
            }
        }

        adapter = new VehicleTypeAdapter(context, VehicleTypeList);
        gridView.setAdapter(adapter);
        gridView.setNumColumns(3);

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
                        "3",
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
                Gson gson = new Gson();

                String jsonString2 = gson.toJson(request);
                cancelModel.setOfflineDataArray(jsonString2);

//                DBHelper dbHelper = new DBHelper(context);
//                dbHelper.insertTable15(context,cancelModel);

                Log.e("CancelOutput3",""+jsonString2);

                new AppController().clearAndNavigate(getActivity());

            }
        });
        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (VehicleCategory_ID != 0 || VehicleType_ID != 0) {
                      MyLogger.error("VehicleType_ID", "" + FragmentVehicleType.VehicleCategory_ID);
                      MyLogger.error("VehicleType_ID", "" + FragmentVehicleType.VehicleType_ID);
                    ((MainActivity) getActivity()).loadFragment(
                            AppConstants.FragmentNames.violationInfo, Constants.empty, new OfflineModel()
                    );

                } else {
                    Toast.makeText(getActivity(), "Select one", Toast.LENGTH_LONG).show();
                }
            }
        });

        return view;
    }
}
