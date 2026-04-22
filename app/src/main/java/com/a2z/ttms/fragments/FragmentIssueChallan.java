package com.a2z.ttms.fragments;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.a2z.ttms.MainActivity;
import com.a2z.ttms.R;
import com.a2z.ttms.blue.DeviceListActivity;
import com.a2z.ttms.controller.AppController;
import com.a2z.ttms.controller.Constants;

import java.util.ArrayList;

public class FragmentIssueChallan extends Fragment {
    View view;
    Context context;
    AppController appController;
    TextView tvMainHead;
    ImageView right;
    ImageView left;
    Button btn;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MainActivity.isDashboard = false;
        MainActivity.isWebView = false;

        context = getActivity();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.issue_challan, container, false);
        ArrayList<String> str = new ArrayList<>();
        str.add("asd");
        str.add("dsa");
        str.add("xyz");

        appController = new AppController();
        if (appController.checkPermission(context)) {
        } else {
            appController.requestPermissions(getActivity());
        }

//        appController.startInitProcess(context);
        appController.mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (appController.mBluetoothAdapter == null) {
            Toast.makeText(context, "Bluetooth is not available", Toast.LENGTH_LONG).show();
            getActivity().finish();
        }
        Intent serverIntent = new Intent(context, DeviceListActivity.class);
        startActivityForResult(serverIntent, Constants.REQUEST_CONNECT_DEVICE);
        btn = view. findViewById(R.id.btn);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(context, MainActivity.class);
                startActivity(i);

            }
        });
        tvMainHead = view. findViewById(R.id.tvMainHead);
        left = view. findViewById(R.id.left);
        tvMainHead.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                appController.PrintSalesSummary(" bName", "From", "To", " Balance",
                        str, str, str, str);
            }
        });
        left.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

//                appController.mPrinter = DevicesFactory.getDeviceManager().getPrintDevice();
//                appController.printSync();
            }
        });
        right = view.findViewById(R.id.right);
        right.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent serverIntent = new Intent(context, DeviceListActivity.class);
                startActivityForResult(serverIntent, Constants.REQUEST_CONNECT_DEVICE);
            }
        });

        return view;
    }
}
