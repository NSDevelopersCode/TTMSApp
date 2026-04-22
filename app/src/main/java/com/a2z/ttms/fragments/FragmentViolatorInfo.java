package com.a2z.ttms.fragments;

import android.content.Context;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.Spanned;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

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
import com.a2z.ttms.model.FragmentModel1;
import com.a2z.ttms.model.OffenderTypeModel;
import com.a2z.ttms.model.OfflineModel;
import com.a2z.ttms.model.ProductObject;
import com.a2z.ttms.model.TicketObject;
import com.a2z.ttms.model.request.RequestObjectTicketIssuance;
import com.a2z.ttms.sp.SP;
import com.a2z.ttms.views.VehicleInfo;
import com.a2z.ttms.views.ViolatorInfo;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class FragmentViolatorInfo extends Fragment {
    View view;
    Context context;
    ImageView btn1;
    ImageView btn2;
    ImageView backButton;
    ImageView imageviewMenu;
    ImageView male;
    ImageView female;
    double latitude = 0;
    double longitude = 0;
    ImageView pak;
    ImageView afg;
    ImageView driver_self;
    ImageView driver_other;
    EditText etViolatorName;
    EditText etViolatorMobileNo;
    EditText etDesc;
    EditText etViolatorCNIC;
    public static EditText etLicenseNo;
    //    EditText etViolatorComments;
    private static final int MAX_LENGTH = 11;
    private static final int MAX_LENGTH_NAME = 40;
    String str = "";
    private static final String PREFIX = "03";


    public static int isUnderAge = 0;
    public static int isMale = 1;
    public static int isDriverSelf = 1;
    public static int isPakistani = 1;
    public static int isDriverArrested = 0;
    public static int offenderTypeId = 0;
    public static String offenderTypeName = "";
    public static String strName = "";
    public static String strMobile = "";
    public static String strComments = "";
    public static String strLicense = "";
    public static String strCNIC = "";


//    private RadioGroup radioGroup;
//    private RadioButton radioButton3;
//    private RadioButton radioButton4;
//
//    private CheckBox checkBox;
//    private CheckBox checkBox2;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MainActivity.isDashboard = false;
        MainActivity.isSubmitted = false;
        new AppController().hideKeyboard(getActivity());
        context = getActivity();
    }

    @Override
    public void onResume() {

        MainActivity.isDashboard = false;
        MainActivity.isWebView = false;

        super.onResume();
    }

    @Override
    public void onPause() {
        MainActivity.isDashboard = false;
        MainActivity.isWebView = false;

        super.onPause();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
//        view = inflater.inflate(R.layout.violator_info, container, false);
        view = inflater.inflate(R.layout.activity_generate_challan_js, container, false);
        SP sp = new SP();


        String underAge = sp.loadPreferences(getActivity(), Constants.underAge);
        String SpIsDriver = sp.loadPreferences(getActivity(), Constants.isDriver);
        String spIsPakistani = sp.loadPreferences(getActivity(), Constants.isPakistani);
        String spIsMale = sp.loadPreferences(getActivity(), Constants.isMale);
        String etCNIC = sp.loadPreferences(getActivity(), Constants.etCNIC);
        String etNAME = sp.loadPreferences(getActivity(), Constants.etNAME);
        String etLic = sp.loadPreferences(getActivity(), Constants.etLic);
        String etMbl = sp.loadPreferences(getActivity(), Constants.etMbl);
        String etComments = sp.loadPreferences(getActivity(), Constants.etComments);
        String spinnerId = sp.loadPreferences(getActivity(), Constants.spinnerId);
        String spinnerName = sp.loadPreferences(getActivity(), Constants.spinnerName);


        ArrayList<OffenderTypeModel> offenderList = new DBHelper(context).getTable7();

        String[] stringArray = new String[offenderList.size()];
        for (int i = 0; i < offenderList.size(); i++) {
            stringArray[i] = offenderList.get(i).getOffenderType();
        }

        Switch simpleSwitch = view.findViewById(R.id.switch_underage);

        btn1 = view.findViewById(R.id.btn1);
        btn2 = view.findViewById(R.id.btn2);

        btn2 = view.findViewById(R.id.btn2);
        btn2 = view.findViewById(R.id.btn2);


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

        male = view.findViewById(R.id.male);
        female = view.findViewById(R.id.female);
        driver_other = view.findViewById(R.id.driver_other);
        driver_self = view.findViewById(R.id.driver_self);
        pak = view.findViewById(R.id.pak);
        afg = view.findViewById(R.id.afg);
        etViolatorName = view.findViewById(R.id.et1);
        etViolatorMobileNo = view.findViewById(R.id.et2);
        etLicenseNo = view.findViewById(R.id.ett);
        etViolatorCNIC = view.findViewById(R.id.et3);
        etDesc = view.findViewById(R.id.et_desc);

        etViolatorMobileNo.setFilters(new InputFilter[]{
                new InputFilter.LengthFilter(MAX_LENGTH),
                new InputFilter() {
                    @Override
                    public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
                        String regex = "[0-9]+";

                        StringBuilder updatedTextBuilder = new StringBuilder(dest.toString());
                        updatedTextBuilder.replace(dstart, dend, source.subSequence(start, end).toString());
                        String updatedText = updatedTextBuilder.toString();

                        // Check if the updated text matches the pattern "03" followed by any number of digits from 0 to 9
                        if (updatedText.matches(PREFIX + regex) || updatedText.equals(PREFIX)) {
                            // Allow the input if the pattern matches or if the updated text is equal to "03"
                            return source;
                        }
                        return "";

//                        String regex = "[0-9]+";
//                        String updatedText = dest.toString().substring(0, dstart) + source.subSequence(start, end) + dest.toString().substring(dend);
//
//                        // Check if the updated text matches the pattern "03" followed by any number of digits from 0 to 9
//                        if (updatedText.matches(PREFIX + regex) || updatedText.equals(PREFIX)) {
//                            // Allow the input if the pattern matches or if the updated text is equal to "03"
//                            return source;
//                        }
//                        return "";
                    }
                }
        });

        etViolatorMobileNo.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // No implementation needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // No implementation needed
            }

            @Override
            public void afterTextChanged(Editable s) {
                String text = s.toString();
                if (!text.startsWith(PREFIX)) {
                    // Check if the text is empty or cleared
                    if (text.isEmpty() || text.equals("0")) {
                        // Clear the text field and set the prefix "03"
                        etViolatorMobileNo.setText(PREFIX);
                        etViolatorMobileNo.setSelection(etViolatorMobileNo.getText().length()); // Move the cursor to the end
                    } else {
                        // Add the prefix "03" at the beginning if not already present
                        etViolatorMobileNo.setText(PREFIX + text);
                        etViolatorMobileNo.setSelection(etViolatorMobileNo.getText().length()); // Move the cursor to the end
                    }
                }
            }
        });

/*


        etViolatorName.setFilters(new InputFilter[]{

                new InputFilter() {
                    @Override
                    public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
                        // Iterate over the characters in the input

                        for (int i = start; i < end; i++) {

                            char currentChar = source.charAt(i);
                            // Check if the character is not alphabetic
                            if (!Character.isLetter(currentChar)&& source.toString()!="") {
                                String str="";
                                // Display a message indicating that numeric data is not allowed
                                Toast.makeText(context, "Only Alphabetic data is allowed", Toast.LENGTH_LONG).show();
                                // Return an empty string to filter out the input
//                                str="";
                                str=etViolatorName.getText().toString();
                                return str;
                            }
                        }
                        // Return the input as it is (only alphabetic characters)
                        return null;
//                    }


//                        String regex = "[a-zA-Z]+";
//                        String updatedText = dest.toString().substring(0, dstart) + source.subSequence(start, end) + dest.toString().substring(dend);
//
//                        // Check if the updated text matches the pattern of alphabetic characters only
//                        if (updatedText.matches(regex) || updatedText.isEmpty()) {
//                            // Allow the input if the pattern matches or if the updated text is empty
//                            return source;
//                        }
//                        return "";


//                        StringBuilder filteredStringBuilder = new StringBuilder();
//                        for (int i = start; i < end; i++) {
//                            char currentChar = source.charAt(i);
//                            if (Character.isLetter(currentChar)) {
//                                filteredStringBuilder.append(currentChar);
//                            }
//                        }
//                        return filteredStringBuilder.toString();
                    }
                },
                new InputFilter.LengthFilter(MAX_LENGTH_NAME)
        });

*/

        isUnderAge = 0;

        etViolatorCNIC.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sp.savePreferences(getActivity(), Constants.etCNIC, s.toString());
            }


            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {


            }
        });
        etViolatorName.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sp.savePreferences(getActivity(), Constants.etNAME, s.toString());
            }


            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {


            }
        });
        etLicenseNo.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sp.savePreferences(getActivity(), Constants.etLic, s.toString());
            }


            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {


            }
        });
        etViolatorMobileNo.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sp.savePreferences(getActivity(), Constants.etMbl, s.toString());
            }


            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {


            }
        });
        etDesc.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sp.savePreferences(getActivity(), Constants.etComments, s.toString());
            }


            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {


            }
        });


        if (underAge == Constants.empty) {
            isUnderAge = 0;
            etViolatorCNIC.setVisibility(View.VISIBLE);
//            etViolatorCNIC.setText("");
        } else {
            if (Boolean.parseBoolean(underAge)) {
                isUnderAge = 1;
                etViolatorCNIC.setVisibility(View.GONE);
//                etViolatorCNIC.setText("");

            } else {
                isUnderAge = 0;
                etViolatorCNIC.setVisibility(View.VISIBLE);
//                etViolatorCNIC.setText("");

            }
            simpleSwitch.setChecked(Boolean.parseBoolean(underAge));

        }


        if (etCNIC == Constants.empty) {
            etViolatorCNIC.getText().clear();
        } else {
            etViolatorCNIC.setText(sp.loadPreferences(getActivity(), Constants.etCNIC));
        }


        if (etNAME == Constants.empty) {
            etViolatorName.getText().clear();
        } else {
            etViolatorName.setText(sp.loadPreferences(getActivity(), Constants.etNAME));
        }

        if (etLic == Constants.empty) {
            etLicenseNo.getText().clear();
        } else {
            etLicenseNo.setText(sp.loadPreferences(getActivity(), Constants.etLic));
        }

        if (etMbl == Constants.empty) {
            etViolatorMobileNo.setText("03");
        } else {
            etViolatorMobileNo.setText(sp.loadPreferences(getActivity(), Constants.etMbl));
        }

        if (etComments == Constants.empty) {
            etDesc.getText().clear();
        } else {
            etDesc.setText(sp.loadPreferences(getActivity(), Constants.etComments));
        }


        if (spIsMale == Constants.empty) {
            isMale = 1;
            male.setImageDrawable(getActivity().getDrawable(R.drawable.mred));
            female.setImageDrawable(getActivity().getDrawable(R.drawable.f));
        } else {
            if (Integer.parseInt(spIsMale) == 1) {
                isMale = 1;
                male.setImageDrawable(getActivity().getDrawable(R.drawable.mred));
                female.setImageDrawable(getActivity().getDrawable(R.drawable.f));
            } else {
                isMale = 0;
                male.setImageDrawable(getActivity().getDrawable(R.drawable.m));
                female.setImageDrawable(getActivity().getDrawable(R.drawable.fred));
            }
        }

        if (SpIsDriver == Constants.empty) {
            isDriverSelf = 1;
            driver_self.setImageDrawable(getActivity().getDrawable(R.drawable.sred));
            driver_other.setImageDrawable(getActivity().getDrawable(R.drawable.o));

        } else {
            if (Integer.parseInt(SpIsDriver) == 1) {
                isDriverSelf = 1;
                driver_self.setImageDrawable(getActivity().getDrawable(R.drawable.sred));
                driver_other.setImageDrawable(getActivity().getDrawable(R.drawable.o));
            } else {
                isDriverSelf = 0;
                driver_self.setImageDrawable(getActivity().getDrawable(R.drawable.s));
                driver_other.setImageDrawable(getActivity().getDrawable(R.drawable.ored));
            }
        }

        if (spIsPakistani == Constants.empty) {
            isPakistani = 1;
            etViolatorCNIC.setInputType(InputType.TYPE_CLASS_NUMBER);
            pak.setImageDrawable(getActivity().getDrawable(R.drawable.p1));
            afg.setImageDrawable(getActivity().getDrawable(R.drawable.np1));
        } else {
            if (Integer.parseInt(spIsPakistani) == 1) {
                isPakistani = 1;
                etViolatorCNIC.setInputType(InputType.TYPE_CLASS_NUMBER);
                pak.setImageDrawable(getActivity().getDrawable(R.drawable.p1));
                afg.setImageDrawable(getActivity().getDrawable(R.drawable.np1));
            } else {
                isPakistani = 0;
                etViolatorCNIC.setInputType(InputType.TYPE_CLASS_TEXT);
                pak.setImageDrawable(getActivity().getDrawable(R.drawable.p2));
                afg.setImageDrawable(getActivity().getDrawable(R.drawable.np2));
            }

        }

        driver_self.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isDriverSelf = 1;
                driver_self.setImageDrawable(getActivity().getDrawable(R.drawable.sred));
                driver_other.setImageDrawable(getActivity().getDrawable(R.drawable.o));

                sp.savePreferences(getActivity(), Constants.isDriver, isDriverSelf + "");

            }
        });
        driver_other.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isDriverSelf = 0;
                driver_self.setImageDrawable(getActivity().getDrawable(R.drawable.s));
                driver_other.setImageDrawable(getActivity().getDrawable(R.drawable.ored));

                sp.savePreferences(getActivity(), Constants.isDriver, isDriverSelf + "");

            }
        });


        male.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isMale = 1;
                male.setImageDrawable(getActivity().getDrawable(R.drawable.mred));
                female.setImageDrawable(getActivity().getDrawable(R.drawable.f));

                sp.savePreferences(getActivity(), Constants.isMale, isMale + "");

            }
        });
        female.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isMale = 0;
                male.setImageDrawable(getActivity().getDrawable(R.drawable.m));
                female.setImageDrawable(getActivity().getDrawable(R.drawable.fred));

                sp.savePreferences(getActivity(), Constants.isMale, isMale + "");
            }
        });


        pak.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isPakistani = 1;
                etViolatorCNIC.setInputType(InputType.TYPE_CLASS_NUMBER);
                pak.setImageDrawable(getActivity().getDrawable(R.drawable.p1));
                afg.setImageDrawable(getActivity().getDrawable(R.drawable.np1));
                sp.savePreferences(getActivity(), Constants.isPakistani, isPakistani + "");
            }
        });
        afg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isPakistani = 0;
                etViolatorCNIC.setInputType(InputType.TYPE_CLASS_TEXT);

                pak.setImageDrawable(getActivity().getDrawable(R.drawable.p2));
                afg.setImageDrawable(getActivity().getDrawable(R.drawable.np2));
                sp.savePreferences(getActivity(), Constants.isPakistani, isPakistani + "");

            }
        });


        Spinner offenderTypeSpinner = view.findViewById(R.id.offenderTypeSpinner);

        ArrayAdapter<String> adapter2 = new ArrayAdapter<String>(getActivity(), R.layout.custom_spinner_item, R.id.spinner_text,
                stringArray);

        adapter2.setDropDownViewResource(R.layout.custom_spinner_item);
        offenderTypeSpinner.setAdapter(adapter2);
        offenderTypeSpinner.setSelection(adapter2.getPosition(sp.loadPreferences(context, Constants.spinnerName)));

        offenderTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                offenderTypeName = (offenderList.get(position).getOffenderType());
                offenderTypeId = Integer.parseInt(offenderList.get(position).getOffenderTypeId());

//                Toast.makeText(getActivity(), offenderTypeId+" : "+offenderTypeName, Toast.LENGTH_LONG).show();

                sp.savePreferences(context, Constants.spinnerName, offenderTypeName);
                sp.savePreferences(context, Constants.spinnerId, offenderTypeId + "");
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });


        etViolatorCNIC.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Do nothing
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Validate the input as the user types
//                if (isUnderAge == 0) {
//                    String mobileNumber = s.toString();
//                    if (mobileNumber.length() == 0) {
//                        etViolatorCNIC.setError("CNIC is required");
//                    } else if (mobileNumber.length() == 13) {
//                        etViolatorCNIC.setError(null);
//                    }
//                }

            }

            @Override
            public void afterTextChanged(Editable editable) {
//                String cnicString = editable.toString().trim();
//
//                if (!cnicString.isEmpty() && cnicString.length() >= 13) {
//                    // Extract the last digit from CNIC number
//                    char lastDigit = cnicString.charAt(cnicString.length() - 1);
//                    int lastDigitInt = Character.getNumericValue(lastDigit);
//
//                    // Determine the gender based on the last digit
//                    boolean isMaleBool = lastDigitInt % 2 != 0;
//                    if (isMaleBool) {
//                        isMale = 1;
//                        male.setImageDrawable(getActivity().getDrawable(R.drawable.mred));
//                        female.setImageDrawable(getActivity().getDrawable(R.drawable.f));
//                    } else {
//                        isMale = 0;
//                        male.setImageDrawable(getActivity().getDrawable(R.drawable.m));
//                        female.setImageDrawable(getActivity().getDrawable(R.drawable.fred));
//                    }
//                }

            }
        });


        simpleSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {

                    isUnderAge = 1;
                    etViolatorCNIC.setVisibility(View.GONE);
                    sp.savePreferences(context, Constants.etCNIC, "");
//                    etViolatorCNIC.setText("");

                } else {
                    isUnderAge = 0;
                    etViolatorCNIC.setVisibility(View.VISIBLE);
                    if (sp.loadPreferences(context, Constants.etCNIC) == Constants.empty) {
                        etViolatorCNIC.setText("");
                    } else {
                        etViolatorCNIC.setText(sp.loadPreferences(context, Constants.etCNIC));
                    }


                }
                sp.savePreferences(context, Constants.underAge, isChecked + "");

            }
        });


        btn1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


                if (isUnderAge == 0) {

                    if (isPakistani == 1) {
                        if (etViolatorCNIC.getText().toString().length() < 13) {
//                            Toast.makeText(getActivity(), "Valid CNIC required", Toast.LENGTH_LONG).show();
//                            etViolatorCNIC.requestFocus();
//                            return;
                        }
                    } else {
                        if (etViolatorCNIC.getText().toString().length() < 5) {
//                            Toast.makeText(getActivity(), "min 5 characters required in CNIC", Toast.LENGTH_LONG).show();
//                            etViolatorCNIC.requestFocus();
//                            return;
                        }
                    }

                }


                if (etViolatorName.getText().toString().length() < 3) {
//                    Toast.makeText(getActivity(), "Type at least 3 characters in Name", Toast.LENGTH_LONG).show();
//                    etViolatorName.requestFocus();
//                    return;
                }

                if (etViolatorMobileNo.getText().toString().length() < 11) {
//                    Toast.makeText(getActivity(), "Valid Mobile No is required", Toast.LENGTH_LONG).show();
//                    etViolatorMobileNo.requestFocus();

//                    return;
                }


                strName = etViolatorName.getText().toString();
                strMobile = etViolatorMobileNo.getText().toString();
                strComments = etDesc.getText().toString();
                strCNIC = etViolatorCNIC.getText().toString();
                strLicense = etLicenseNo.getText().toString();


                MyLogger.error("abc", "isPakistani " + isPakistani);
                MyLogger.error("abc", "isUnderAge " + isUnderAge);
                MyLogger.error("abc", "isMale " + isMale);
                MyLogger.error("abc", "isDriverSelf " + isDriverSelf);
                MyLogger.error("abc", "strName " + strName);
                MyLogger.error("abc", "strMobile " + strMobile);
                MyLogger.error("abc", "strComments " + strComments);
                MyLogger.error("abc", "strCNIC " + strCNIC);
                MyLogger.error("abc", "offenderTypeId " + offenderTypeId);

                ListClass.fragment1.clear();


                FragmentModel1 model = new FragmentModel1();
                model.setIsPakistani(isPakistani);
                model.setIsUnderAge(isUnderAge);
                model.setStrCNIC(strCNIC);
                model.setStrName(strName);
                model.setOffenderTypeId(offenderTypeId);
                model.setIsDriverSelf(isDriverSelf);
                model.setIsMale(isMale);
                model.setStrMobile(strMobile);
                model.setStrComments(strComments);
                model.setLicenseNo(strLicense);
                ListClass.fragment1.add(model);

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

                        0,
                        0,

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
                       0,"0","0",
                        "1",
                        ListClass.fragment1.get(0).getIsPakistani(),
                        ListClass.fragment1.get(0).getStrComments(),
                       0,
                        0,
                        ListClass.fragment1.get(0).getLicenseNo(),
                        String.valueOf(latitude),
                        String.valueOf(longitude),
                        sp.loadPreferences(context, Constants.spTerminalName),
                        "",
                        "0",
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

                if (offenderTypeId > 0) {
//                    DBHelper dbHelper = new DBHelper(context);
//                    dbHelper.insertTable15(context,cancelModel);

                    Log.e("CancelOutput1",""+jsonString2);

                    new AppController().clearAndNavigate(getActivity());
                    getActivity().getSupportFragmentManager().popBackStack();

                } else {
                    Toast.makeText(getActivity(), "Offender Type missing", Toast.LENGTH_SHORT).show();
                }
            }
        });
        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isUnderAge == 0) {

                    if (isPakistani == 1) {
                        if (etViolatorCNIC.getText().toString().length() < 13) {
                            Toast.makeText(getActivity(), "Valid CNIC required", Toast.LENGTH_LONG).show();
                            etViolatorCNIC.requestFocus();
                            return;
                        }
                    } else {
                        if (etViolatorCNIC.getText().toString().length() < 5) {
                            Toast.makeText(getActivity(), "min 5 characters required in CNIC", Toast.LENGTH_LONG).show();
                            etViolatorCNIC.requestFocus();
                            return;
                        }
                    }

                }


                if (etViolatorName.getText().toString().length() < 3) {
                    Toast.makeText(getActivity(), "Type at least 3 characters in Name", Toast.LENGTH_LONG).show();
                    etViolatorName.requestFocus();
                    return;
                }

                if (etViolatorMobileNo.getText().toString().length() < 11) {
                    Toast.makeText(getActivity(), "Valid Mobile No is required", Toast.LENGTH_LONG).show();
                    etViolatorMobileNo.requestFocus();

                    return;
                }


                strName = etViolatorName.getText().toString();
                strMobile = etViolatorMobileNo.getText().toString();
                strComments = etDesc.getText().toString();
                strCNIC = etViolatorCNIC.getText().toString();
                strLicense = etLicenseNo.getText().toString();


                  MyLogger.error("abc", "isPakistani " + isPakistani);
                  MyLogger.error("abc", "isUnderAge " + isUnderAge);
                  MyLogger.error("abc", "isMale " + isMale);
                  MyLogger.error("abc", "isDriverSelf " + isDriverSelf);
                  MyLogger.error("abc", "strName " + strName);
                  MyLogger.error("abc", "strMobile " + strMobile);
                  MyLogger.error("abc", "strComments " + strComments);
                  MyLogger.error("abc", "strCNIC " + strCNIC);
                  MyLogger.error("abc", "offenderTypeId " + offenderTypeId);

                ListClass.fragment1.clear();


                FragmentModel1 model = new FragmentModel1();
                model.setIsPakistani(isPakistani);
                model.setIsUnderAge(isUnderAge);
                model.setStrCNIC(strCNIC);
                model.setStrName(strName);
                model.setOffenderTypeId(offenderTypeId);
                model.setIsDriverSelf(isDriverSelf);
                model.setIsMale(isMale);
                model.setStrMobile(strMobile);
                model.setStrComments(strComments);
                model.setLicenseNo(strLicense);
                ListClass.fragment1.add(model);

                if (offenderTypeId > 0) {
                    ((MainActivity) getActivity()).loadFragment(
                            AppConstants.FragmentNames.vehicleInfo, Constants.empty, new OfflineModel()
                    );
                } else {
                    Toast.makeText(getActivity(), "Offender Type missing", Toast.LENGTH_SHORT).show();
                }


            }
        });
        return view;
    }
}
