package com.a2z.ttms.fragments;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.a2z.ttms.MainActivity;
import com.a2z.ttms.R;
import com.a2z.ttms.controller.ApiController;

public class FragmentForgotPass extends Fragment {
    View view;
    public static Context context;
    public static FragmentActivity getActivity;
    EditText etMobileNo, etCNIC;
    Button btnSave;


    @Override

    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MainActivity.isDashboard = false;
        MainActivity.isSubmitted = true;
        context = getActivity();
        getActivity = getActivity();
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_forgot_pass, container, false);
        btnSave = view.findViewById(R.id.login);
        etCNIC = view.findViewById(R.id.cnic);
        etMobileNo = view.findViewById(R.id.mob);
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!(etMobileNo.getText().toString().isEmpty() || etCNIC.getText().toString().isEmpty())) {
                    new ApiController().forgotPassword(context,etCNIC.getText().toString(),etMobileNo.getText().toString(),getActivity);
                }else {
                    Toast.makeText(getActivity(), "Enter CNIC and Mobile No", Toast.LENGTH_LONG).show();
                }

            }
        });
        return view;
    }

}
