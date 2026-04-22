package com.a2z.ttms;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.content.Intent;
import android.os.Bundle;

import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.GridView;

import com.a2z.ttms.R;
import com.a2z.ttms.adapters.DashboardAdapter;
import com.a2z.ttms.model.DashoardModel;
import com.a2z.ttms.views.ViolatorInfo;

import java.util.ArrayList;

public class Dashboard extends AppCompatActivity {
    Toolbar toolbar;
    GridView coursesGV;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

       /* coursesGV = findViewById(R.id.gv);
        ArrayList<DashoardModel> courseModelArrayList = new ArrayList<DashoardModel>();

        courseModelArrayList.add(new DashoardModel(getResources().getString(R.string.text11), R.drawable.ic_launcher_background));
        courseModelArrayList.add(new DashoardModel(getResources().getString(R.string.text12), R.drawable.ic_launcher_background));
        courseModelArrayList.add(new DashoardModel(getResources().getString(R.string.text13), R.drawable.ic_launcher_background));
        courseModelArrayList.add(new DashoardModel(getResources().getString(R.string.text14), R.drawable.ic_launcher_background));


        DashboardAdapter adapter = new DashboardAdapter(this, courseModelArrayList);
        coursesGV.setAdapter(adapter);
        coursesGV.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                  MyLogger.error("aasd",i+"");
                if(i==0){
                    Intent intent = new Intent(Dashboard.this, ViolatorInfo.class);
                    startActivity(intent);
                }
            }
        });
*/

    }
}