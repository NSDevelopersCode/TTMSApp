package com.a2z.ttms.views;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import com.a2z.ttms.R;


public class ViolationInfo extends Activity {
Button btn1;
Button btn2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.violation_info);
        btn1 = findViewById(R.id.btn1);
        btn2 = findViewById(R.id.btn2);

        btn1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(ViolationInfo.this,IssueChallanClass.class);
                startActivity(i);
            }
        });
        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(ViolationInfo.this,IssueChallanClass.class);
                startActivity(i);
//                Intent i = new Intent(ViolationInfo.this,VehicleInfo.class);
//                startActivity(i);
            }
        });


    }

}
