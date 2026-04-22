package com.a2z.ttms.fragments;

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
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;

import com.google.gson.Gson;
import com.a2z.ttms.ListClass;
import com.a2z.ttms.MainActivity;
import com.a2z.ttms.R;
import com.a2z.ttms.blue.BluetoothService;
import com.a2z.ttms.blue.DeviceListActivity;
import com.a2z.ttms.controller.ApiController;
import com.a2z.ttms.controller.AppConstants;
import com.a2z.ttms.controller.AppController;
import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.controller.InternetCheck;
import com.a2z.ttms.db.DBHelper;
import com.a2z.ttms.model.OfflineModel;
import com.a2z.ttms.model.TicketViolationsObject;
import com.a2z.ttms.model.request.RequestObjectTicketIssuance;
import com.a2z.ttms.sp.SP;
import com.a2z.ttms.utils.NetworkUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;

public class FragmentTodaySummary extends Fragment {
    View view;
    ImageView backButton;
    ImageView imageviewMenu;
    Button btn1;
    public static TextView date, tv1, tv2, tv3, tv4, tv5, tv6, tv7, tv8;
    public static int todayChallans = 0;
    public static int totalAmount = 0;
    public static int paidChallans = 0;
    public static int totalPaidAmount = 0;
    public static int unPaidChallans = 0;
    public static int impounded = 0;
    public static int underAge = 0;
    public static int VIPTickets = 0;
//    boolean isOfflineMode;
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        MainActivity.isDashboard = false;
        MainActivity.isSubmitted = false;
        MainActivity.isWebView = false;
        SP sp = new SP();
//         isOfflineMode = Boolean.parseBoolean(sp.loadPreferences(getActivity(), Constants.isOfflineMode));
//        if (!isOfflineMode) {
        if (InternetCheck.isInternetAvailable(getActivity())) {
            boolean isPingSuccess = NetworkUtils.ping(getActivity());
            if (isPingSuccess) {
                new ApiController().summaryReport(getActivity(), getActivity());
            }

        } else {
            ArrayList<OfflineModel> getData = new DBHelper(getActivity()).todaySummary();
            if (getData.size() > 0) {
                paidChallans = 0;
                totalPaidAmount = 0;
                unPaidChallans = 0;
                totalAmount = 0;
                impounded = 0;
                underAge = 0;
                VIPTickets = 0;
                for (int j = 0; j < getData.size(); j++) {
                    todayChallans = getData.size();
                    RequestObjectTicketIssuance c = new Gson().fromJson(getData.get(j).getOfflineDataArray(), RequestObjectTicketIssuance.class);

                    for (int k = 0; k < c.getTicketViolationsObject().size(); k++) {
                        TicketViolationsObject t = c.getTicketViolationsObject().get(k);
                        totalAmount += Integer.parseInt(t.getViolationAmount());
                    }
                    int OffenderType_ID = c.getTicketObject().get(0).OffenderType_ID;
                    int TicketActionID = c.getTicketObject().get(0).TicketAction_ID;
                    int IsUnderAge = c.getTicketObject().get(0).IsUnderAge;
                    if (OffenderType_ID > 1) {
                        VIPTickets += 1;
                    }
                    if (IsUnderAge == 1) {
                        underAge += 1;
                    }

                    if (TicketActionID == Constants.PAID) {
                        paidChallans = paidChallans + 1;
                        for (int k = 0; k < c.getTicketViolationsObject().size(); k++) {
                            TicketViolationsObject t = c.getTicketViolationsObject().get(k);
                            totalPaidAmount += Integer.parseInt(t.getViolationAmount());
                        }
                    }
                    if (TicketActionID == Constants.UNPAID) {
                        unPaidChallans = unPaidChallans + 1;
                    }
                    if (TicketActionID == Constants.ImPound) {
                        impounded = impounded + 1;
                    }
                }

            } else {
//                Toast.makeText(getActivity(), "No Record Found", Toast.LENGTH_SHORT).show();
            }
        }
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.todays_summary, container, false);

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat1 = new SimpleDateFormat("dd-MMM-yyyy");
        String currentDateTime = dateFormat1.format(calendar.getTime());


        backButton = view.findViewById(R.id.iv_back_icon);
        imageviewMenu = view.findViewById(R.id.imageviewMenu);
        date = view.findViewById(R.id.date_today_Sumary);
        date.setText(currentDateTime);
        tv1 = view.findViewById(R.id.tvCount);
        tv2 = view.findViewById(R.id.tvAmount);
        tv3 = view.findViewById(R.id.textView21);
        tv4 = view.findViewById(R.id.textView23);
        tv5 = view.findViewById(R.id.textView27);
        tv6 = view.findViewById(R.id.textView34);
        tv7 = view.findViewById(R.id.textView36);
        tv8 = view.findViewById(R.id.textView41);

        ApiController apiController = new ApiController();


        btn1 = view.findViewById(R.id.btn_ViewDetails);
//        if (!isOfflineMode) {
        if (InternetCheck.isInternetAvailable(getActivity())) {
            FragmentTodaySummary.tv1.setText(ApiController.todayChallans + "");
            FragmentTodaySummary.tv2.setText(ApiController.paidChallans + "");
            FragmentTodaySummary.tv3.setText(ApiController.unPaidChallans + "");
            FragmentTodaySummary.tv4.setText(ApiController.totalAmount + "");
            FragmentTodaySummary.tv5.setText(ApiController.totalPaidAmount + "");
            FragmentTodaySummary.tv6.setText(ApiController.impounded + "");
            FragmentTodaySummary.tv7.setText(ApiController.underAge + "");
            FragmentTodaySummary.tv8.setText(ApiController.VIPTickets + "");
        } else {
            FragmentTodaySummary.tv1.setText(todayChallans + "");
            FragmentTodaySummary.tv2.setText(paidChallans + "");
            FragmentTodaySummary.tv3.setText(unPaidChallans + "");
            FragmentTodaySummary.tv4.setText(totalAmount + "");
            FragmentTodaySummary.tv5.setText(totalPaidAmount + "");
            FragmentTodaySummary.tv6.setText(impounded + "");
            FragmentTodaySummary.tv7.setText(underAge + "");
            FragmentTodaySummary.tv8.setText(VIPTickets + "");
        }

        btn1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ((MainActivity) getActivity()).loadFragment(AppConstants.FragmentNames.detail, Constants.empty, new OfflineModel());
            }
        });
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


        return view;
    }
}
