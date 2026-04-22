package com.a2z.ttms.adapters;


import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;

import com.a2z.ttms.ListClass;
import com.a2z.ttms.R;
import com.a2z.ttms.controller.InternetCheck;
import com.a2z.ttms.fragments.FragmentViolationInfo;
import com.a2z.ttms.fragments.FragmentViolatorInfo;
import com.a2z.ttms.model.TicketViolationsObject;
import com.a2z.ttms.model.ViolationModel;

public class ContactsAdapter extends BaseAdapter {
    Context mContext;
    LayoutInflater inflater;
    public static String QrCode="";
    public List<ViolationModel> mainDataList = null;
    //    public List<Boolean>  checkList= new ArrayList<>();
//    int count=0;
    private final ArrayList<ViolationModel> arraylist;
    long ticket;
    public static boolean isFilter = false;

    int sum = 0;

    public ContactsAdapter(Context context, List<ViolationModel> mainDataList, long ticket) {

        this.ticket = ticket;
        mContext = context;
        this.mainDataList = mainDataList;
        this.arraylist = new ArrayList<ViolationModel>();
        this.arraylist.addAll(mainDataList);
        inflater = LayoutInflater.from(mContext);
    }

    static class ViewHolder {
        protected TextView sno;
        protected TextView name;
        protected TextView fine;
        protected CheckBox checkBox;
    }

    @Override
    public int getCount() {
        return mainDataList.size();
    }

    @Override
    public ViolationModel getItem(int position) {
        return mainDataList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public View getView(final int position, View view, ViewGroup parent) {
        final ViewHolder holder;
        if (view == null) {
            holder = new ViewHolder();
            view = inflater.inflate(R.layout.card_violation, null);
            holder.sno = view.findViewById(R.id.sno);
            holder.name = view.findViewById(R.id.name);
            holder.checkBox = view.findViewById(R.id.chk);
            holder.fine = view.findViewById(R.id.fine);
            view.setTag(holder);
            view.setTag(R.id.name, holder.name);
            view.setTag(R.id.sno, holder.sno);
            view.setTag(R.id.fine, holder.fine);
            view.setTag(R.id.chk, holder.checkBox);
            holder.checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton vw, boolean isChecked) {
                    if (isFilter) {
                        return;
                    }

                    int getPosition = (Integer) vw.getTag();
                    mainDataList.get(getPosition).SetChecked(isChecked);


//                    if (FragmentViolationInfo.etSearch != null && FragmentViolationInfo.etSearch.getText().length() > 1) {
//                        FragmentViolationInfo.etSearch.getText().clear();
//                    }
//                    ******************************************************

                    ListClass.violationsObjectsList.clear();
                    ListClass.GrandTotal.clear();
                    sum = 0;
                    QrCode="";
                    for (int k = 0; k < FragmentViolationInfo.violationModelList.size(); k++) {

                        FragmentViolationInfo.model = FragmentViolationInfo.violationModelList.get(k);
                        if (FragmentViolationInfo.model.isChecked) {

                            if(QrCode==""){
                                QrCode+=FragmentViolationInfo.model.ViolationMappingID;
                            }else{
                                QrCode+="|"+FragmentViolationInfo.model.ViolationMappingID;
                            }

                            Log.e("SubViolationCode001 1",""+FragmentViolationInfo.model.ViolationID);
                            Log.e("SubViolationCode001 2",""+FragmentViolationInfo.model.SubViolation_ID);
                            Log.e("SubViolationCode001 3",""+FragmentViolationInfo.model.SubViolationCode);


                            FragmentViolationInfo.ticketViolationsObject = new TicketViolationsObject(ticket, FragmentViolationInfo.model.ViolationMappingID, Integer.parseInt(FragmentViolationInfo.model.ViolationID), Integer.parseInt(FragmentViolationInfo.model.SubViolation_ID), FragmentViolationInfo.model.Amount,FragmentViolationInfo.model.SubViolationCode);
                            FragmentViolationInfo.ticketViolationsObject.SubViolationCode = FragmentViolationInfo.model.SubViolationCode;
                            FragmentViolationInfo.ticketViolationsObject.isChecked = true;
                            FragmentViolationInfo.ticketViolationsObject.violationName = FragmentViolationInfo.model.ViolationDetailsUrdu;
                            ListClass.violationsObjectsList.add(FragmentViolationInfo.ticketViolationsObject);
                            ListClass.GrandTotal.add(Float.parseFloat(FragmentViolationInfo.model.Amount));

                            sum = 0;
                            for (int i = 0; i < ListClass.GrandTotal.size(); i++) {
                                sum += ListClass.GrandTotal.get(i);
                            }
//                            if (FragmentViolationInfo.etSearch != null) {
                                FragmentViolationInfo.etSearch.getText().clear();
//                            }
                        }


                    }
                    QrCode+="";
                    if (ListClass.violationsObjectsList.size() > 5) {
                        Toast.makeText(mContext, "Can Only Select 5 Violations", Toast.LENGTH_LONG).show();
                        return;
                    }

                    FragmentViolationInfo.total.setText("کل : " + ListClass.violationsObjectsList.size());
                    FragmentViolationInfo.count.setText("کل رقم : " + sum);
                    if (ListClass.violationsObjectsList.size() == 0) {
                        ListClass.violationsObjectsList.clear();
                        Toast.makeText(mContext, "Select Violation", Toast.LENGTH_LONG).show();

                    }
//                    ******************************************************
                }
            });

        } else {

            holder = (ViewHolder) view.getTag();
        }

        holder.checkBox.setTag(position);
        holder.sno.setText(mainDataList.get(position).getSubViolationCode());
        holder.name.setText(mainDataList.get(position).getViolationDetailsUrdu());
        holder.fine.setText(mainDataList.get(position).getAmount());

        holder.checkBox.setChecked(mainDataList.get((int) holder.checkBox.getTag()).isChecked());
        return view;
    }

    public void filter(String charText) {
        isFilter = true;
//        Toast.makeText(mContext, ""+sum, Toast.LENGTH_LONG).show();
        charText = charText.toLowerCase(Locale.getDefault());
        mainDataList.clear();
        if (charText.length() == 0) {
            mainDataList.addAll(arraylist);
        } else {
            for (ViolationModel wp : arraylist) {
                if (wp.getSubViolationCode().toLowerCase(Locale.getDefault()).contains(charText)) {
                    mainDataList.add(wp);

                }
            }
        }
        notifyDataSetChanged();
        isFilter = false;
    }
}
