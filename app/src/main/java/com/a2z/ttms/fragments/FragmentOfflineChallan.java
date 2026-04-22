package com.a2z.ttms.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;

import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;

import com.a2z.ttms.ListClass;
import com.a2z.ttms.MainActivity;
import com.a2z.ttms.R;
import com.a2z.ttms.adapters.OfflineChallanAdapter;
import com.a2z.ttms.controller.ApiController;
import com.a2z.ttms.controller.AppConstants;
import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.db.DBHelper;
import com.a2z.ttms.log.MyLogger;
import com.a2z.ttms.model.OfflineModel;

public class FragmentOfflineChallan extends Fragment {
    View view;
    public static ListView detailList;
    public static int lineNo=0;
    ImageView backButton;
    Button btnUpload;
    ImageView imageviewMenu;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MainActivity.isDashboard = false;
        MainActivity.isSubmitted = false;
        MainActivity.isWebView = false;
//        new ApiController().uploadChallan(getActivity());

    }

    public static OfflineChallanAdapter myAdapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.frag_offloine_tickets, container, false);
        MainActivity.isSubmitted = false;
        detailList = view.findViewById(R.id.detailList);
        ListClass.depositSlipList.clear();
        DBHelper dbHelper = new DBHelper(getActivity());
        dbHelper.getTable6(1000, 0);

        try {
//            ListClass.totalListOffline

            myAdapter = new OfflineChallanAdapter(getActivity(), ListClass.depositSlipList);
            detailList.setAdapter(myAdapter);
        } catch (Exception e) {
              MyLogger.error("Exception", e.getMessage());
        }

        detailList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                lineNo=i;
                ((MainActivity) getActivity()).loadFragment(AppConstants.FragmentNames.printAll, Constants.printOfflineQR, new OfflineModel());
//                Log.e("print00112",ListClass.depositSlipList.get(i).getTicketNo()+"");
//                Log.e("print00112",ListClass.depositSlipList.get(i).getOfflineChallan()+"");
            }
        });
        btnUpload = view.findViewById(R.id.btn2);

        btnUpload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ApiController apiController = new ApiController();
                apiController.uploadChallan(getActivity());
            }

        });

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


        return view;
    }
}
