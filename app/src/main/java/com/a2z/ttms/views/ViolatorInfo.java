package com.a2z.ttms.views;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.a2z.ttms.MainActivity;
import com.a2z.ttms.R;
import com.a2z.ttms.controller.AppConstants;


public class ViolatorInfo extends Activity {
    Button btn1;
    Button btn2;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.violator_info);
        btn1 = findViewById(R.id.btn1);
        btn2 = findViewById(R.id.btn2);


        btn1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                Intent i = new Intent(ViolatorInfo.this, VehicleInfo.class);
//                startActivity(i);
            }
        });
        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                  MyLogger.error("etViolatorName",etViolatorName.getText().toString().isEmpty()+"");
//                if (etViolatorName.getText().toString().isEmpty() && etViolatorMobileNo.getText().toString().isEmpty() &&
//                        etViolatorCNIC.getText().toString().isEmpty() && etViolatorComments.getText().toString().isEmpty()) {
//                    Toast.makeText(getApplicationContext(), "Fill the Required Fields", Toast.LENGTH_LONG).show();
//                } else {
//                    Intent i = new Intent(ViolatorInfo.this, VehicleInfo.class);
//                    startActivity(i);
//                }

            }
        });


    }

}
