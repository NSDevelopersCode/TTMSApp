package com.a2z.ttms.views;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.a2z.ttms.MainActivity;
import com.a2z.ttms.R;
import com.a2z.ttms.blue.BluetoothService;
import com.a2z.ttms.blue.DeviceListActivity;
import com.a2z.ttms.controller.AppController;
import com.a2z.ttms.controller.Constants;

import java.util.ArrayList;


public class IssueChallanClass extends Activity {
    AppController appController;
    TextView tvMainHead;
    ImageView right;
    ImageView left;
    Button btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.issue_challan);

        ArrayList<String> str = new ArrayList<>();
        str.add("asd");
        str.add("dsa");
        str.add("xyz");

        appController = new AppController();
        if (appController.checkPermission(this)) {
        } else {
            appController.requestPermissions(this);
        }

//        appController.startInitProcess(this);
        appController.mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (appController.mBluetoothAdapter == null) {
            Toast.makeText(getApplicationContext(), "Bluetooth is not available", Toast.LENGTH_LONG).show();
            finish();
        }
        Intent serverIntent = new Intent(this, DeviceListActivity.class);
        startActivityForResult(serverIntent, Constants.REQUEST_CONNECT_DEVICE);
        btn = findViewById(R.id.btn);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(IssueChallanClass.this, MainActivity.class);
                startActivity(i);

            }
        });
        tvMainHead = findViewById(R.id.tvMainHead);
        left = findViewById(R.id.left);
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
        right = findViewById(R.id.right);
        right.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent serverIntent = new Intent(getApplicationContext(), DeviceListActivity.class);
                startActivityForResult(serverIntent, Constants.REQUEST_CONNECT_DEVICE);
            }
        });
    }


    @Override
    public void onStart() {
        super.onStart();
        if (!appController.mBluetoothAdapter.isEnabled()) {
            Intent enableIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivityForResult(enableIntent, Constants.REQUEST_ENABLE_BT);
        } else {
            if (appController.mService == null) {
                appController.KeyListenerInit(this);
            }
        }
    }

    @Override
    public synchronized void onResume() {
        super.onResume();
        if (appController.mService != null) {
            if (appController.mService.getState() == BluetoothService.STATE_NONE) {
                appController.mService.start();
            }
        }
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
        if (appController.mService != null)
            appController.mService.stop();

    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case Constants.REQUEST_CONNECT_DEVICE: {
                if (resultCode == Activity.RESULT_OK) {
                    String address = data.getExtras().getString(DeviceListActivity.EXTRA_DEVICE_ADDRESS);
                    if (BluetoothAdapter.checkBluetoothAddress(address)) {
                        BluetoothDevice device = appController.mBluetoothAdapter.getRemoteDevice(address);
                        appController.mService.connect(device);
                        //   MainActivity.FrameLayout.setVisibility(View.VISIBLE);
                    }
                }
                break;
            }
            case Constants.REQUEST_ENABLE_BT: {
                if (resultCode == Activity.RESULT_OK) {
                    appController.KeyListenerInit(this);
                } else {
                    Log.d(AppController.TAG, "BT not enabled");
                    //  Toast.makeText(getApplication(), R.string.bt_not_enabled_leaving, Toast.LENGTH_LONG).show();
                    right.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.red)));

                    finish();
                }
                break;
            }

        }
    }

}
