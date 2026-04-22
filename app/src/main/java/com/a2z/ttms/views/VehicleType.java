package com.a2z.ttms.views;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.GridView;

import com.a2z.ttms.R;
import com.a2z.ttms.adapters.DashboardAdapter;
import com.a2z.ttms.model.DashoardModel;

import java.util.ArrayList;


public class VehicleType extends Activity {
    Button btn1;
    Button btn2;
    GridView gv;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.vehicle_type);
        btn1 = findViewById(R.id.btn1);
        btn2 = findViewById(R.id.btn2);
        btn1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                Intent i = new Intent(VehicleType.this,VehicleInfo.class);
//                startActivity(i);
            }
        });
        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                Intent i = new Intent(VehicleType.this,VehicleInfo.class);
//                startActivity(i);
            }
        });

       /* gv = findViewById(R.id.gv);
        ArrayList<DashoardModel> courseModelArrayList = new ArrayList<DashoardModel>();

        courseModelArrayList.add(new DashoardModel(getResources().getString(R.string.text11), R.drawable.ic_launcher_background));
        courseModelArrayList.add(new DashoardModel(getResources().getString(R.string.text12), R.drawable.ic_launcher_background));
        courseModelArrayList.add(new DashoardModel(getResources().getString(R.string.text13), R.drawable.ic_launcher_background));
        courseModelArrayList.add(new DashoardModel(getResources().getString(R.string.text14), R.drawable.ic_launcher_background));
        courseModelArrayList.add(new DashoardModel(getResources().getString(R.string.text14), R.drawable.ic_launcher_background));
        courseModelArrayList.add(new DashoardModel(getResources().getString(R.string.text14), R.drawable.ic_launcher_background));
        courseModelArrayList.add(new DashoardModel(getResources().getString(R.string.text14), R.drawable.ic_launcher_background));
        courseModelArrayList.add(new DashoardModel(getResources().getString(R.string.text14), R.drawable.ic_launcher_background));


        DashboardAdapter adapter = new DashboardAdapter(this, courseModelArrayList);
        gv.setAdapter(adapter);
        gv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
//                  MyLogger.error("aasd",i+"");

//                    Intent intent = new Intent(VehicleType.this, ViolationInfo.class);
//                    startActivity(intent);
//                }
            }
        });*/

    }

}
