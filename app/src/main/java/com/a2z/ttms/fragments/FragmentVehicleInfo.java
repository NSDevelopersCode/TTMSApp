package com.a2z.ttms.fragments;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.Switch;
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
import com.a2z.ttms.db.DBHelper;
import com.a2z.ttms.location.GPSTracker;
import com.a2z.ttms.log.MyLogger;
import com.a2z.ttms.model.AuthenticationObject;
import com.a2z.ttms.model.BillModel;
import com.a2z.ttms.model.DocumentTypeModel;
import com.a2z.ttms.model.FragmentModel2;
import com.a2z.ttms.model.OffenderTypeModel;
import com.a2z.ttms.model.OfflineModel;
import com.a2z.ttms.model.ProductObject;
import com.a2z.ttms.model.TerminalModel;
import com.a2z.ttms.model.TicketObject;
import com.a2z.ttms.model.VehicleDistrictModel;
import com.a2z.ttms.model.request.RequestObjectTicketIssuance;
import com.a2z.ttms.sp.SP;
import com.a2z.ttms.views.VehicleInfo;
import com.a2z.ttms.views.VehicleType;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class FragmentVehicleInfo extends Fragment {
    View view;
    int districtId = 0;
    Context context;
    ImageView btn1;
    ImageView btn2;
    EditText et1;
    EditText et2;
    EditText et3;
    double latitude = 0;
    double longitude = 0;

    //    EditText et4;
   public static EditText etDocNo;
    private TextView tv1;
    ImageView backButton;
    ImageView imageviewMenu;
    private RelativeLayout rl1;
    private LinearLayout r22;
    private RadioGroup radioGroup;
    private RadioButton radioButtonCash;

    private RadioButton radioButtonDocument;
    private RadioButton radioButtonImpound;

    private RadioGroup radioGroupDocumentType;
    private RadioButton radioButtonLicense;
    private RadioButton radioButtonRoutePermit;
    private RadioButton radioButtonRegBook;


    public static int isDocumentIN = 0;
    public static int isOwner = 1;
    public static int isVehicleRegistered = 1;
    public static int docTypeId = 0;
    public static String docType = "";
    public static int ticketAction_ID = 1;// if 1 paid if 2 unpaid 3 //impound

    int terminalId = 0;
    public static String terminalName = "";

    int vehicleDistrictId = 0;
    String vehicleDistrictName = "";
    String strReg = "";
    String strReg1 = "";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MainActivity.isDashboard = false;
        MainActivity.isSubmitted = false;
        MainActivity.isWebView = false;
        new AppController().hideKeyboard(getActivity());

        context = getActivity();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
//        view = inflater.inflate(R.layout.vehicle_info, container, false);
        view = inflater.inflate(R.layout.activity_vehicle_js, container, false);
        rl1 = view.findViewById(R.id.switchimpoundrelativeLayouts);
        r22 = view.findViewById(R.id.r22);

        SP sp = new SP();
        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);
        btn1 = view.findViewById(R.id.btn1);
        btn2 = view.findViewById(R.id.btn2);
        tv1 = view.findViewById(R.id.tv_select_doc_type2);
        AutoCompleteTextView vehicleDistrictSpinner = view.findViewById(R.id.documentTypeSpinner);
        Spinner terminalSpinner = view.findViewById(R.id.spinnerviolation_h);
//        terminalSpinner.setPrompt(sp.loadPreferences(context,Constants.spTerminalName));


        et1 = view.findViewById(R.id.et_vehicle_reg_no);
        et2 = view.findViewById(R.id.et1);
        et3 = view.findViewById(R.id.et_vehicle_reg_no3);
        etDocNo = view.findViewById(R.id.et2);
//        et4 = (EditText) view.findViewById(R.id.et2);


        et1.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sp.savePreferences(getActivity(), Constants.et1, s.toString());
                strReg = s.toString();
            }


            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {


            }
        });
        et2.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sp.savePreferences(getActivity(), Constants.et2, s.toString());
                strReg1 = s.toString();
                etDocNo.setText(strReg + strReg1);
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {


            }
        });
        et3.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sp.savePreferences(getActivity(), Constants.et3, s.toString());
            }


            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {


            }
        });
        etDocNo.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
               
                if(getActivity()!=null){
                    new SP().savePreferences(getActivity(), Constants.et4, s.toString());

                }
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
//                sp.savePreferences(getActivity(), Constants.et4, st2);

            }
        });


        et3.setFilters(new InputFilter[]{
                new InputFilter() {
                    @Override
                    public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
                        String input = dest.toString() + source.toString();
                        if (new AppController().isValidYear(input, currentYear)) {
                            return source;
                        }
                        return "";
                    }
                }
        });


        radioGroup = view.findViewById(R.id.radio_select_document2);

        radioButtonCash = view.findViewById(R.id.rdo_btn_cash);
        radioButtonDocument = view.findViewById(R.id.rdo_btn_doc);
        radioButtonImpound = view.findViewById(R.id.rdo_btn_reg_Impound);


        isDocumentIN = 0;


//        radioButtonCash.setChecked(true);
//        ticketAction_ID = Constants.PAID;
//        docTypeId = 0;

//        isVehicleRegistered = 1;
//        docType = "";
//        etDocNo.setText("");


        tv1.setVisibility(View.INVISIBLE);
        rl1.setVisibility(View.INVISIBLE);
        etDocNo.setVisibility(View.INVISIBLE);
        terminalSpinner.setVisibility(View.INVISIBLE);
        vehicleDistrictSpinner.setVisibility(View.VISIBLE);
        r22.setVisibility(View.VISIBLE);


        radioGroupDocumentType = view.findViewById(R.id.radio_select_document);

        radioButtonLicense = view.findViewById(R.id.rdo_btn_license);
        radioButtonRoutePermit = view.findViewById(R.id.rdo_btn_route_permit);
        radioButtonRegBook = view.findViewById(R.id.rdo_btn_reg_book);

        Switch simpleSwitch = view.findViewById(R.id.switch_vehicle_registration);
///// to load data from shared preferences
        String b = sp.loadPreferences(getActivity(), Constants.isVehicleRegistered);
        String strEt1 = sp.loadPreferences(getActivity(), Constants.et1);
        String strEt2 = sp.loadPreferences(getActivity(), Constants.et2);
        String strEt3 = sp.loadPreferences(getActivity(), Constants.et3);
        String strEt4 = sp.loadPreferences(getActivity(), Constants.et4);


        if (b == Constants.empty) {
            simpleSwitch.setChecked(true);
            r22.setVisibility(View.VISIBLE);
            isVehicleRegistered = 1;
            vehicleDistrictSpinner.setVisibility(View.VISIBLE);
            strReg = et1.getText().toString() + et2.getText().toString();
            strReg1 = et2.getText().toString() + et2.getText().toString();


        } else {
            if (Boolean.parseBoolean(b)) {
                r22.setVisibility(View.VISIBLE);
                isVehicleRegistered = 1;
                vehicleDistrictSpinner.setVisibility(View.VISIBLE);
                strReg = et1.getText().toString() + et2.getText().toString();
                strReg1 = et2.getText().toString() + et2.getText().toString();

                etDocNo.setText(strReg + strReg1);

            } else {
                r22.setVisibility(View.GONE);
                isVehicleRegistered = 0;
                vehicleDistrictSpinner.setVisibility(View.GONE);
                strReg = "";
                strReg1 = "";
                et1.setText("");
                et2.setText("");
                etDocNo.setText("");


            }
            simpleSwitch.setChecked(Boolean.parseBoolean(b));

        }

        String spTicketAction_ID = sp.loadPreferences(getActivity(), Constants.spTicketAction_ID);

        if (spTicketAction_ID == Constants.empty) {
            ticketAction_ID = Constants.PAID;
        } else {
            ticketAction_ID = Integer.parseInt(spTicketAction_ID);
        }

        String spDocTypeId = sp.loadPreferences(getActivity(), Constants.spDocTypeId);

        if (spDocTypeId == Constants.empty) {
            docTypeId = 0;
        } else {
            docTypeId = Integer.parseInt(spDocTypeId);
        }
        isDocumentIN = 0;

//        String spIsVehicleRegistered = sp.loadPreferences(getActivity(), Constants.spIsVehicleRegistered);
//
//        if (spIsVehicleRegistered == Constants.empty) {
//            isVehicleRegistered = 1;
//        } else {
//            isVehicleRegistered = Integer.parseInt(spIsVehicleRegistered);
//        }


        String spDocType = sp.loadPreferences(getActivity(), Constants.spDocType);

        if (spDocType == Constants.empty) {
            docType = "";
        } else {
            docType = (spDocType);
        }


        String spVehicleDistrictName = sp.loadPreferences(getActivity(), Constants.spVehicleDistrictName);

        if (spVehicleDistrictName == Constants.empty) {
            vehicleDistrictName = "";
        } else {
            vehicleDistrictName = (spVehicleDistrictName);
        }

        String spVehicleDistrictId = sp.loadPreferences(getActivity(), Constants.spVehicleDistrictId);

        if (spVehicleDistrictId == Constants.empty) {
            vehicleDistrictId = 0;
        } else {
            vehicleDistrictId = Integer.parseInt(spVehicleDistrictId);
        }

        String spCash = sp.loadPreferences(getActivity(), Constants.spCash);

        if (spCash == Constants.empty) {
            radioButtonCash.setChecked(true);

        } else {
            if (Boolean.parseBoolean(spCash)) {
                ticketAction_ID = Constants.PAID;
                isDocumentIN = 0;
                tv1.setVisibility(View.INVISIBLE);
                rl1.setVisibility(View.INVISIBLE);
                etDocNo.setVisibility(View.INVISIBLE);
                terminalSpinner.setVisibility(View.INVISIBLE);
                docTypeId = 0;
                docType = "";
                etDocNo.setText("");

            }
            radioButtonCash.setChecked(Boolean.parseBoolean(spCash));
        }

        String spDoc = sp.loadPreferences(getActivity(), Constants.spDoc);

        if (spDoc == Constants.empty) {
            radioButtonDocument.setChecked(false);

        } else {
            if (Boolean.parseBoolean(spDoc)) {
                ticketAction_ID = Constants.UNPAID;
                isDocumentIN = 0;
                tv1.setVisibility(View.VISIBLE);
                rl1.setVisibility(View.VISIBLE);
                etDocNo.setVisibility(View.VISIBLE);
                terminalSpinner.setVisibility(View.INVISIBLE);
                docTypeId = 1;
                docType = "Reg. Book";
//
//                sp.savePreferences(context, Constants.spRadioButtonRegBook,"true");
//                sp.savePreferences(context, Constants.spLicense,"false");
//                sp.savePreferences(context, Constants.spRadioButtonRoutePermit,"false");
//
//                if (sp.loadPreferences(context, Constants.spRadioButtonRegBook) == Constants.empty) {
//                    radioButtonRegBook.setChecked(true);
//                } else {
//                    radioButtonRegBook.setChecked(Boolean.parseBoolean(sp.loadPreferences(context, Constants.spRadioButtonRegBook)));
//                }
            }


            radioButtonDocument.setChecked(Boolean.parseBoolean(spDoc));
        }

        if (sp.loadPreferences(context, Constants.spRadioButtonRegBook) == Constants.empty) {
            radioButtonRegBook.setChecked(false);

        } else {
            radioButtonRegBook.setChecked(Boolean.parseBoolean(sp.loadPreferences(context, Constants.spRadioButtonRegBook)));
        }

        if (sp.loadPreferences(context, Constants.spRadioButtonRoutePermit) == Constants.empty) {
            radioButtonRoutePermit.setChecked(false);
        } else {
            radioButtonRoutePermit.setChecked(Boolean.parseBoolean(sp.loadPreferences(context, Constants.spRadioButtonRoutePermit)));
        }


        if (sp.loadPreferences(context, Constants.spLicense) == Constants.empty) {
            radioButtonLicense.setChecked(false);
        } else {
            if (Boolean.parseBoolean(sp.loadPreferences(context, Constants.spLicense))) {
                etDocNo.setText(FragmentViolatorInfo.strLicense);
            }
            radioButtonLicense.setChecked(Boolean.parseBoolean(sp.loadPreferences(context, Constants.spLicense)));


        }


        String spImpound = sp.loadPreferences(getActivity(), Constants.spImpound);

        if (spImpound == Constants.empty) {
            radioButtonImpound.setChecked(false);

        } else {
            if (Boolean.parseBoolean(spImpound)) {
                ticketAction_ID = Constants.ImPound;
                isDocumentIN = 0;
                tv1.setVisibility(View.GONE);
                etDocNo.setVisibility(View.GONE);
                rl1.setVisibility(View.GONE);
                terminalSpinner.setVisibility(View.VISIBLE);
                docTypeId = 0;
                docType = "";
                etDocNo.setText("");

            }
            radioButtonImpound.setChecked(Boolean.parseBoolean(spImpound));
        }


        if (strEt1 == Constants.empty) {
            et1.getText().clear();
        } else {
            et1.setText(sp.loadPreferences(getActivity(), Constants.et1));
        }
        if (strEt2 != Constants.empty) {
            et2.setText(sp.loadPreferences(getActivity(), Constants.et2));
        } else {
            et2.getText().clear();
        }
        if (strEt3 != Constants.empty) {
            et3.setText(sp.loadPreferences(getActivity(), Constants.et3));
        } else {
            et3.getText().clear();
        }


//        et2.setText(sp.loadPreferences(getActivity(), strEt2));
//        et3.setText(sp.loadPreferences(getActivity(), strEt3));


        /////////////////////////


        simpleSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                et1.setEnabled(isChecked);
                et2.setEnabled(isChecked);
                et3.setEnabled(isChecked);

                et1.setEnabled(isChecked);
                et1.setClickable(isChecked);
                et1.setFocusable(isChecked);
                et1.setFocusableInTouchMode(isChecked);
                et1.requestFocus();


                et2.setEnabled(isChecked);
                et2.setClickable(isChecked);
                et2.setFocusable(isChecked);
                et2.setFocusableInTouchMode(isChecked);
//                et2.requestFocus();

                et3.setEnabled(isChecked);
                et3.setClickable(isChecked);
                et3.setFocusable(isChecked);
                et3.setFocusableInTouchMode(isChecked);

//                et3.requestFocus();

                sp.savePreferences(getActivity(), "isVehicleRegistered", "" + isChecked);

                if (isChecked) {

                    isVehicleRegistered = 1;
                    r22.setVisibility(View.VISIBLE);
//                    vehicleDistrictSpinner.setText(sp.loadPreferences(context, Constants.spVehicleDistrictName));
//
                    vehicleDistrictSpinner.setText("");
                    vehicleDistrictSpinner.setVisibility(View.VISIBLE);


                } else {
                    r22.setVisibility(View.GONE);
                    vehicleDistrictSpinner.setVisibility(View.GONE);
                    isVehicleRegistered = 0;
                    vehicleDistrictId = 0;
                    vehicleDistrictName = "";
                    vehicleDistrictSpinner.setText("");
                    sp.clearPreference(getActivity(), Constants.spVehicleDistrictName);
                    et1.getText().clear();
                    et2.getText().clear();
                    et3.getText().clear();

                    sp.savePreferences(context, Constants.spVehicleDistrictId, vehicleDistrictId + "");
                    sp.savePreferences(context, Constants.spVehicleDistrictName, vehicleDistrictName);
                }

            }
        });


        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                switch (checkedId) {
                    //when TicketAction_ID =2 then IsDocumentIN=1 else IsDocumentIN=0
//                    1 : Cash Paid
//                    2 : DOCUMENT TaKEN

                    case R.id.rdo_btn_cash:


//                        radioButtonRegBook.setChecked(false);
                        ticketAction_ID = Constants.PAID;
                        isDocumentIN = 0;
                        tv1.setVisibility(View.INVISIBLE);
                        rl1.setVisibility(View.INVISIBLE);
                        etDocNo.setVisibility(View.INVISIBLE);
                        terminalSpinner.setVisibility(View.INVISIBLE);
                        docTypeId = 0;
                        docType = "";
                        etDocNo.setText("");


                        sp.savePreferences(context, Constants.spTicketAction_ID, ticketAction_ID + "");
                        sp.savePreferences(context, Constants.spDocTypeId, docTypeId + "");
                        sp.savePreferences(context, Constants.spDocType, docType);

                        sp.savePreferences(context, Constants.spCash, "true");
                        sp.savePreferences(context, Constants.spDoc, "false");
                        sp.savePreferences(context, Constants.spImpound, "false");

                        sp.savePreferences(getActivity(), Constants.spTerminalId, "0");
                        sp.savePreferences(getActivity(), Constants.spTerminalName, "Select Terminal");

                        terminalId = 0;
                        terminalName = "";


//                        if (sp.loadPreferences(context, Constants.spRadioButtonRegBook) == Constants.empty) {
//                            radioButtonRegBook.setChecked(false);
//                        } else {
//                            radioButtonRegBook.setChecked(Boolean.parseBoolean(sp.loadPreferences(context, Constants.spRadioButtonRegBook)));
//                        }


//                        etDocName.setVisibility(View.GONE);
                        break;
                    case R.id.rdo_btn_doc:

//                        radioButtonRegBook.setChecked(true);

                        ticketAction_ID = Constants.UNPAID;
                        isDocumentIN = 0;
                        tv1.setVisibility(View.VISIBLE);
                        rl1.setVisibility(View.VISIBLE);
                        etDocNo.setVisibility(View.VISIBLE);
                        terminalSpinner.setVisibility(View.INVISIBLE);
                        docTypeId = 1;
                        docType = "Reg. Book";


                        sp.savePreferences(context, Constants.spTicketAction_ID, ticketAction_ID + "");
                        sp.savePreferences(context, Constants.spDocTypeId, docTypeId + "");
                        sp.savePreferences(context, Constants.spDocType, docType);
//                        sp.savePreferences(context, Constants.spRadioButtonRegBook, "true");


                        sp.savePreferences(context, Constants.spCash, "false");
                        sp.savePreferences(context, Constants.spDoc, "true");
                        sp.savePreferences(context, Constants.spImpound, "false");


                        sp.savePreferences(context, Constants.spRadioButtonRegBook, "true");
                        sp.savePreferences(context, Constants.spLicense, "false");
                        sp.savePreferences(context, Constants.spRadioButtonRoutePermit, "false");

                        radioButtonRegBook.setChecked(Boolean.parseBoolean(sp.loadPreferences(context, Constants.spRadioButtonRegBook)));

                        sp.savePreferences(getActivity(), Constants.spTerminalId, "0");
                        sp.savePreferences(getActivity(), Constants.spTerminalName, "Select Terminal");
                        terminalId = 0;
                        terminalName = "";


//                        if (sp.loadPreferences(context, Constants.spRadioButtonRegBook) == Constants.empty) {
//                            radioButtonRegBook.setChecked(true);
//                        } else {
//                            radioButtonRegBook.setChecked(Boolean.parseBoolean(sp.loadPreferences(context, Constants.spRadioButtonRegBook)));
//                        }

                        break;

                    case R.id.rdo_btn_reg_Impound:
                        ticketAction_ID = Constants.ImPound;
//                        radioButtonRegBook.setChecked(false);
                        isDocumentIN = 0;
                        tv1.setVisibility(View.GONE);
                        etDocNo.setVisibility(View.GONE);
                        rl1.setVisibility(View.GONE);
                        terminalSpinner.setVisibility(View.VISIBLE);
                        docTypeId = 0;
                        docType = "";
                        etDocNo.setText("");
                        terminalId = 0;
                        terminalName = "";
                        sp.savePreferences(context, Constants.spTicketAction_ID, ticketAction_ID + "");
                        sp.savePreferences(context, Constants.spDocTypeId, docTypeId + "");
                        sp.savePreferences(context, Constants.spDocType, docType);
//                        sp.savePreferences(context, Constants.spRadioButtonRegBook, "false");


                        sp.savePreferences(context, Constants.spCash, "false");
                        sp.savePreferences(context, Constants.spDoc, "false");
                        sp.savePreferences(context, Constants.spImpound, "true");


                        sp.loadPreferences(getActivity(), Constants.spTerminalId);
                        sp.loadPreferences(getActivity(), Constants.spTerminalName);


                        ArrayList<TerminalModel> terminalList = new DBHelper(context).getTable9(districtId + "");
                        String[] terminalArray = new String[terminalList.size()];

//        terminalId=
                        for (int i = 0; i < terminalList.size(); i++) {
                            terminalArray[i] = terminalList.get(i).getTerminalName();
                        }
                        ArrayAdapter<String> terminalAdapter = new ArrayAdapter<String>(getActivity(), R.layout.custom_spinner_item, R.id.spinner_text, terminalArray);
                        terminalAdapter.setDropDownViewResource(R.layout.custom_spinner_item);
                        terminalSpinner.setAdapter(terminalAdapter);


//                        if (sp.loadPreferences(context, Constants.spRadioButtonRegBook) == Constants.empty) {
//                            radioButtonRegBook.setChecked(false);
//                        } else {
//                            radioButtonRegBook.setChecked(Boolean.parseBoolean(sp.loadPreferences(context, Constants.spRadioButtonRegBook)));
//                        }


//                        etDocName.setVisibility(View.VISIBLE);
                        break;
                }
            }
        });

        radioGroupDocumentType.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                switch (checkedId) {

                    case R.id.rdo_btn_license:
                        docTypeId = 3;
                        docType = "License";
//                        if(radioButtonRegBook.isChecked()){
                        etDocNo.setText(FragmentViolatorInfo.strLicense);
                        sp.savePreferences(context, Constants.spRadioButtonRegBook, "false");
                        sp.savePreferences(context, Constants.spLicense, "true");
                        sp.savePreferences(context, Constants.spRadioButtonRoutePermit, "false");
//                        }else{
//                            etDocNo.setText("");
//                        }
                        break;
                    case R.id.rdo_btn_route_permit:
                        docTypeId = 2;
                        etDocNo.setText("");
                        docType = "Route Permit";
                        sp.savePreferences(context, Constants.spRadioButtonRegBook, "false");
                        sp.savePreferences(context, Constants.spLicense, "false");
                        sp.savePreferences(context, Constants.spRadioButtonRoutePermit, "true");
                        break;

                    case R.id.rdo_btn_reg_book:
                        docTypeId = 1;
                        etDocNo.setText(strReg + strReg1);
                        docType = "Reg.Book";
                        sp.savePreferences(context, Constants.spRadioButtonRegBook, "true");
                        sp.savePreferences(context, Constants.spLicense, "false");
                        sp.savePreferences(context, Constants.spRadioButtonRoutePermit, "false");

                        break;
                }
            }
        });


        ArrayList<VehicleDistrictModel> vehicleDistrictArrayList = new DBHelper(context).getTable10();
        String[] vehicleDistrictList = new String[vehicleDistrictArrayList.size()];
        for (int i = 0; i < vehicleDistrictArrayList.size(); i++) {
            vehicleDistrictList[i] = vehicleDistrictArrayList.get(i).getTerminalName();
        }

        ArrayAdapter<String> vehAdapter = new ArrayAdapter<String>(getActivity(), R.layout.custom_spinner_item, R.id.spinner_text, vehicleDistrictList);
        vehAdapter.setDropDownViewResource(R.layout.custom_spinner_item);

        if ((sp.loadPreferences(context, Constants.spVehicleDistrictName).equals(Constants.empty))) {


        } else {
            vehicleDistrictSpinner.setText(sp.loadPreferences(context, Constants.spVehicleDistrictName));
        }

        vehicleDistrictSpinner.setAdapter(vehAdapter);
        vehicleDistrictSpinner.setThreshold(1);
//        vehicleDistrictName= vehicleDistrictSpinner.getText().toString();

        vehicleDistrictSpinner.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {
                try {
                    vehicleDistrictName = vehicleDistrictSpinner.getText().toString();
                    vehicleDistrictId = new DBHelper(context).getTable11(vehicleDistrictSpinner.getText().toString());
                      MyLogger.error("", "" + vehicleDistrictId);
                      MyLogger.error("", vehicleDistrictName);
//                    Toast.makeText(getActivity(), ""+vehicleDistrictId, Toast.LENGTH_LONG).show();

                    sp.savePreferences(context, Constants.spVehicleDistrictId, vehicleDistrictId + "");
                    sp.savePreferences(context, Constants.spVehicleDistrictName, vehicleDistrictName);
                } catch (Exception e) {
                      MyLogger.error("", e.getMessage());
//                    Toast.makeText(getActivity(), "", Toast.LENGTH_LONG).show();
                }


            }
        });


        String jsonString = sp.loadPreferences(context, "AuthUserArray");


        try {
            JSONArray jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject tableObject = jsonArray.getJSONObject(i);

                districtId = tableObject.getInt("District_ID");
            }
        } catch (JSONException e) {
            Toast.makeText(context, "Exception Offline No : " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }

        ArrayList<TerminalModel> terminalList = new DBHelper(context).getTable9(districtId + "");
        String[] terminalArray = new String[terminalList.size()];

//        terminalId=
        for (int i = 0; i < terminalList.size(); i++) {
            terminalArray[i] = terminalList.get(i).getTerminalName();
        }


        ArrayAdapter<String> terminalAdapter = new ArrayAdapter<String>(getActivity(), R.layout.custom_spinner_item, R.id.spinner_text, terminalArray);
        terminalAdapter.setDropDownViewResource(R.layout.custom_spinner_item);
        terminalSpinner.setAdapter(terminalAdapter);
//        terminalSpinner.setPrompt(sp.loadPreferences(context,Constants.spTerminalName));
        terminalSpinner.setSelection(terminalAdapter.getPosition(sp.loadPreferences(context, Constants.spTerminalName)));
        terminalSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                terminalId = Integer.parseInt(terminalList.get(position).getDistrictTerminalId());
                terminalName = (terminalList.get(position).getTerminalName());
//                Toast.makeText(getActivity(), ""+terminalName, Toast.LENGTH_LONG).show();

                sp.savePreferences(getActivity(), Constants.spTerminalId, terminalId + "");
                sp.savePreferences(getActivity(), Constants.spTerminalName, terminalName);


            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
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
        btn1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ListClass.fragment2.clear();
                String st1 = et1.getText().toString();
                String st2 = et2.getText().toString();
                String st3 = et3.getText().toString();
                String st4 = etDocNo.getText().toString();
                String st5 = st1 + st2 + "-" + st3;


                if (isVehicleRegistered == 1 && st5.equals("-")) {
//                    Toast.makeText(getActivity(), "Vehicle No Required", Toast.LENGTH_LONG).show();
//                    et1.requestFocus();
//                    return;

                }
                if (ticketAction_ID == 1) {
                    docTypeId = 0;
                    docType = "";
                }
//                Toast.makeText(getActivity(), ""+docType, Toast.LENGTH_LONG).show();
                if (ticketAction_ID == 2) {
                    if (docTypeId == 0) {
//                        Toast.makeText(getActivity(), "Select Document Type", Toast.LENGTH_LONG).show();
//                        return;

                    }

                    if (st4.isEmpty()) {
//                        Toast.makeText(getActivity(), "Document No Required", Toast.LENGTH_LONG).show();
//                        return;

                    }
                }

                if (ticketAction_ID == 3) {
                    if (terminalId == 0) {
//                        Toast.makeText(getActivity(), "Select Terminal", Toast.LENGTH_LONG).show();
//                        return;
                    }
                }
                MyLogger.error("", "isDocumentIN " + isDocumentIN);
                MyLogger.error("", "isOwner " + isOwner);
                MyLogger.error("", "isVehicleRegistered " + isVehicleRegistered);
                MyLogger.error("", "ticketAction_ID " + ticketAction_ID);
                MyLogger.error("", "vehicleDistrictId " + vehicleDistrictId);
                MyLogger.error("", "terminalId " + terminalId);
                MyLogger.error("", "isVehicleRegistered " + isVehicleRegistered);
                MyLogger.error("", "docTypeId " + docTypeId);
                MyLogger.error("", "docType " + docType);


                MyLogger.error("", "st1 " + st1);
                MyLogger.error("", "st2 " + st2);
                MyLogger.error("", "st3 " + st3);
                MyLogger.error("", "st4 " + st4);
                MyLogger.error("", "st5 " + st5);

                FragmentModel2 model = new FragmentModel2();
                model.setVehicleNo(st5);
                model.setVehicleRegistered(isVehicleRegistered);
                model.setDocNo(st4);
                model.setDocName(docType);
                model.setDistrictTerminalId(terminalId);
                model.setTerminalName(terminalName);
                model.setVehicleDistrictId(vehicleDistrictId);
                model.setTicketActionID(ticketAction_ID);
                model.setDocumentType(docType);
                model.setDocumentTypeId(docTypeId);
                model.setIsDocumentIN(isDocumentIN);

                ListClass.fragment2.add(model);

                OfflineModel cancelModel = new OfflineModel();
                Date date = new Date(); // get the current date

                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss"); // specify the date format you want
                String dateString = dateFormat.format(date); // convert the date to a string in the specified format
                MyLogger.error("date", dateString);

                ProductObject product= new ProductObject(Constants.PRODUCT_CODE_ONE, Constants.cancelTicket);
                String jsonString = sp.loadPreferences(context, "AuthUserArray");
                String posUserId = "";
                String posPassword = "";
                int toid = 0;
                int districtId = 0;
                int boxId = 0;
                int documentCellId = 0;
                int dutyPointId = 0;

                try {
                    JSONArray jsonArray = new JSONArray(jsonString);
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject tableObject = jsonArray.getJSONObject(i);

                        toid = tableObject.getInt("TOID");
                        districtId = tableObject.getInt("District_ID");
                        dutyPointId = tableObject.getInt("DutyPoint_ID");
                        documentCellId = tableObject.getInt("DocumentCell_ID");
                        boxId = tableObject.getInt("Box_ID");
                        posUserId = tableObject.getString("POSUserID");
                        posPassword = tableObject.getString("POSPassword");
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }

                AuthenticationObject auth = new AuthenticationObject(
                        Constants.USER_TYPE_ID,
                        posUserId,
                        posPassword,
                        Constants.TOKEN_NUMBER,
                        Constants.getDeviceId(context),
                        Constants.APPLICATION_VERSION,
                        context.getString(R.string.app_name),
                        Constants.API_VERSION, MainActivity.fcmToken);
                ListClass.ticketObjectList.clear();

                Calendar calendar = Calendar.getInstance();
                SimpleDateFormat dateFormat1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String currentDateTime = dateFormat1.format(calendar.getTime());

                GPSTracker gps = new GPSTracker(getActivity());
                if (gps.canGetLocation()) {
                    latitude = gps.getLatitude();
                    longitude = gps.getLongitude();

                    sp.savePreferences(context, Constants.latitude, "" + latitude);
                    sp.savePreferences(context, Constants.longitude, "" + longitude);

                    latitude = Double.parseDouble(sp.loadPreferences(context, Constants.latitude));
                    longitude = Double.parseDouble(sp.loadPreferences(context, Constants.longitude));
                } else {
                    gps.showSettingsAlert();
                }



                TicketObject ticketObject = new TicketObject(
                        districtId,
                        toid,
                        dutyPointId,
                        boxId,
                        documentCellId,
                        ListClass.fragment2.get(0).getTicketActionID(),
                        ListClass.fragment2.get(0).getDocumentTypeId(),
                        FragmentVehicleType.VehicleType_ID,
                        FragmentVehicleType.VehicleCategory_ID,
                        currentDateTime,
                        0,
                        0,
                        ListClass.fragment1.get(0).getStrName(),
                        ListClass.fragment1.get(0).getIsMale(),
                        ListClass.fragment1.get(0).getIsDriverSelf(),
                        ListClass.fragment1.get(0).getIsUnderAge(),
                        ListClass.fragment1.get(0).getStrCNIC(),
                        ListClass.fragment1.get(0).getStrMobile(),
                        ListClass.fragment1.get(0).getOffenderTypeId(),
                        ListClass.fragment2.get(0).getIsVehicleRegistered(),
                        ListClass.fragment2.get(0).getVehicleNo(),
                        ListClass.fragment2.get(0).getDocNo(),
                        "2",
                        ListClass.fragment1.get(0).getIsPakistani(),
                        ListClass.fragment1.get(0).getStrComments(),
                        ListClass.fragment2.get(0).getVehicleDistrictId(),
                        ListClass.fragment2.get(0).getDistrictTerminalId(),
                        ListClass.fragment1.get(0).getLicenseNo(),
                        String.valueOf(latitude),
                        String.valueOf(longitude),
                        sp.loadPreferences(context, Constants.spTerminalName),
                        "",
                        ListClass.fragment2.get(0).getDocName(),
                        false
                );





                ListClass.ticketObjectList.add(ticketObject);

                RequestObjectTicketIssuance request = new RequestObjectTicketIssuance();

                request.setAuthenticationObject(auth);
                request.setProductObject(product);
                request.setTicketObject(ListClass.ticketObjectList);
                request.setTicketViolationsObject(ListClass.violationsObjectsList);
                Gson gson = new Gson();

                String jsonString2 = gson.toJson(request);
                cancelModel.setOfflineDataArray(jsonString2);

//                DBHelper dbHelper = new DBHelper(context);
//                dbHelper.insertTable15(context,cancelModel);

                Log.e("CancelOutput2",""+jsonString2);

                new AppController().clearAndNavigate(getActivity());

            }
        });
        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ListClass.fragment2.clear();
                String st1 = et1.getText().toString();
                String st2 = et2.getText().toString();
                String st3 = et3.getText().toString();
                String st4 = etDocNo.getText().toString();
                String st5 = st1 + st2 + "-" + st3;


                if (isVehicleRegistered == 1 && st5.equals("-")) {
                    Toast.makeText(getActivity(), "Vehicle No Required", Toast.LENGTH_LONG).show();
                    et1.requestFocus();
                    return;

                }
                if (ticketAction_ID == 1) {
                    docTypeId = 0;
                    docType = "";
                }
//                Toast.makeText(getActivity(), ""+docType, Toast.LENGTH_LONG).show();
                if (ticketAction_ID == 2) {
                    if (docTypeId == 0) {
                        Toast.makeText(getActivity(), "Select Document Type", Toast.LENGTH_LONG).show();
                        return;

                    }

                    if (st4.isEmpty()) {
                        Toast.makeText(getActivity(), "Document No Required", Toast.LENGTH_LONG).show();
                        return;

                    }
                }

                if (ticketAction_ID == 3) {
                    if (terminalId == 0) {
                        Toast.makeText(getActivity(), "Select Terminal", Toast.LENGTH_LONG).show();
                        return;
                    }
                }
                  MyLogger.error("", "isDocumentIN " + isDocumentIN);
                  MyLogger.error("", "isOwner " + isOwner);
                  MyLogger.error("", "isVehicleRegistered " + isVehicleRegistered);
                  MyLogger.error("", "ticketAction_ID " + ticketAction_ID);
                  MyLogger.error("", "vehicleDistrictId " + vehicleDistrictId);
                  MyLogger.error("", "terminalId " + terminalId);
                  MyLogger.error("", "isVehicleRegistered " + isVehicleRegistered);
                  MyLogger.error("", "docTypeId " + docTypeId);
                  MyLogger.error("", "docType " + docType);


                  MyLogger.error("", "st1 " + st1);
                  MyLogger.error("", "st2 " + st2);
                  MyLogger.error("", "st3 " + st3);
                  MyLogger.error("", "st4 " + st4);
                  MyLogger.error("", "st5 " + st5);

                FragmentModel2 model = new FragmentModel2();
                model.setVehicleNo(st5);
                model.setVehicleRegistered(isVehicleRegistered);
                model.setDocNo(st4);
                model.setDocName(docType);
                model.setDistrictTerminalId(terminalId);
                model.setTerminalName(terminalName);
                model.setVehicleDistrictId(vehicleDistrictId);
                model.setTicketActionID(ticketAction_ID);
                model.setDocumentType(docType);
                model.setDocumentTypeId(docTypeId);
                model.setIsDocumentIN(isDocumentIN);

                ListClass.fragment2.add(model);


                /////////////////download Data////////////////////
//                ApiController apiController = new ApiController();
//                try{
//                    apiController.downloadAllRecord(context);
//                }catch (ArrayIndexOutOfBoundsException e){
//                    Toast.makeText(getActivity(), ""+e.getMessage(), Toast.LENGTH_LONG).show();
//                      MyLogger.error("",""+e.getMessage());
//                }

                ///////////////////////////////


                ((MainActivity) getActivity()).loadFragment(
                        AppConstants.FragmentNames.vehicleType, Constants.empty, new OfflineModel()
                );
            }


        });


        if (strEt4 == Constants.empty) {
            etDocNo.getText().clear();
        } else {
            etDocNo.setText(sp.loadPreferences(getActivity(), Constants.et4));

        }
        return view;
    }
}
