/*
package com.a2z.ttms.fragments;

import static android.content.Context.INPUT_METHOD_SERVICE;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;

import com.a2z.ttms.ListClass;
import com.a2z.ttms.MainActivity;
import com.a2z.ttms.R;
import com.a2z.ttms.controller.ApiController;
import com.a2z.ttms.controller.AppConstants;
import com.a2z.ttms.controller.AppController;
import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.controller.InternetCheck;
import com.a2z.ttms.model.BillModel;
import com.a2z.ttms.model.TicketDetailObject;

import org.w3c.dom.Text;

public class FragmentToTicketPayment extends Fragment {
    public static boolean isPrint = false;
    View view;
    Context context;
    ImageView btn;
    ImageView btn1;
 public static    ImageView btn2;
    public static TableLayout table;
   public static EditText etTicketNo;
   public static String strTicketNo;
    ImageView backButton;
    ImageView imageviewMenu;
    public static TextView t;
    public static TextView text;
    public static TextView text1;
    public static TextView text2;
    public static TextView tv1;
    public static TextView tv2;
    public static TextView tv3;
    public static TextView tv4;
    public static TextView tv5;
    public static TextView tv6;
    public static TextView tv7;
    public static TextView tv8;
    public static TextView tv9;
    public static TextView tv10;
    public static TextView tv11;
    public static TextView tv12;
    public static TextView tv13;



    AppController appController;
    ApiController apiController;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        isPrint = true;
        MainActivity.isDashboard = false;
        MainActivity.isSubmitted = false;
        context = getActivity();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_fragment_payment_js, container, false);
//        view = inflater.inflate(R.layout.to_ticket_payment, container, false);


        table = (TableLayout) view.findViewById(R.id.table);
        text1 = (TextView) view.findViewById(R.id.txt_SargentName3431);
        text = (TextView) view.findViewById(R.id.txt_status_payment);
        text2 = (TextView) view.findViewById(R.id.txt_handoverstatus);
        tv1 = (TextView) view.findViewById(R.id.txt_SargentName343);
        tv2 = (TextView) view.findViewById(R.id.txt_ViolatorName);
        tv3 = (TextView) view.findViewById(R.id.txt_ViolatorMobile);
        tv4 = (TextView) view.findViewById(R.id.txt_RegNo343);
        tv5 = (TextView) view.findViewById(R.id.amount353);
        tv6 = (TextView) view.findViewById(R.id.txt_DocNo343);
        tv7 = (TextView) view.findViewById(R.id.txt_DocType343);
        tv8 = (TextView) view.findViewById(R.id.txt_pStation3434);
        tv9 = (TextView) view.findViewById(R.id.txt_hnd_V);
        tv10 = (TextView) view.findViewById(R.id.datee);
        tv11 = (TextView) view.findViewById(R.id.DocNo343);
        tv12 = (TextView) view.findViewById(R.id.DocType343);
        tv13 = (TextView) view.findViewById(R.id.docStatus);


//        Drawable borderDrawable = getResources().getDrawable(R.drawable.table_border); // Replace with your custom border drawable
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
//            table.setBackground(borderDrawable);
//        } else {
//            table.setBackgroundDrawable(borderDrawable);
//        }
        btn = (ImageView) view.findViewById(R.id.btn);
//        btn1 = (ImageView) view.findViewById(R.id.btn1);
        btn2 = (ImageView) view.findViewById(R.id.btn2);
//          MyLogger.error("onCreateView123  ",""+b.toString());
        apiController = new ApiController();
        appController = new AppController();
//        appController.startInitProcess(context);
//        appController.mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        backButton = (ImageView) view.findViewById(R.id.iv_back_icon);
        imageviewMenu = (ImageView) view.findViewById(R.id.imageviewMenu);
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
                    MainActivity.drawer.openDrawer(GravityCompat.END);
                }

            }
        });
        table.setVisibility(View.GONE);
        btn2.setVisibility(View.GONE);

        etTicketNo = (EditText) view.findViewById(R.id.eticketSearch);


//
//        etAmount = (EditText) view.findViewById(R.id.et2);

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String ticketNo = etTicketNo.getText().toString();

                if (ticketNo.isEmpty()) {
                    Toast.makeText(getActivity(), "Enter Ticket No", Toast.LENGTH_LONG).show();
                } else {
                    if (InternetCheck.isInternetAvailable(context)) {
                        apiController.ticketDetails(context, ticketNo, getActivity(), appController);
//                        new ApiController().ticketDetails(context, etTicketNo.getText().toString(),getActivity(),appController);

                    } else {
                        Toast.makeText(context, "No Internet", Toast.LENGTH_LONG).show();
                    }


                }
            }
        });

        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


                if (strTicketNo.isEmpty()) {
                    Toast.makeText(getActivity(), "", Toast.LENGTH_LONG).show();
                } else {
                    if (InternetCheck.isInternetAvailable(context)) {
                        if (apiController.TO_ID == apiController.LoggedInTO_ID) {
//                            apiController.ticketPayment(context,strTicketNo, getActivity(), appController, Constants.printPayNow);
                        } else {
                            Toast.makeText(getActivity(), "You Can Only Pay Your Own Ticket", Toast.LENGTH_LONG).show();
                        }


                    } else {
                        Toast.makeText(context, "No Internet", Toast.LENGTH_LONG).show();
//                         internet is not available
                    }


                }
            }
        });

        return view;
    }
}
*/
