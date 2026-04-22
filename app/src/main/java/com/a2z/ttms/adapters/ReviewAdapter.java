package com.a2z.ttms.adapters;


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
import com.a2z.ttms.fragments.FragmentViolationInfo;
import com.a2z.ttms.model.TicketViolationsObject;
import com.a2z.ttms.model.ViolationModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ReviewAdapter extends BaseAdapter {
    Context mContext;
    LayoutInflater inflater;
    TicketViolationsObject ticketViolationsObject = null;
    public ArrayList<TicketViolationsObject> violationDetailsList = null;
    private final ArrayList<TicketViolationsObject> arraylist;

    public ReviewAdapter(Context context, ArrayList<TicketViolationsObject> violationDetailsList) {

        mContext = context;
        this.violationDetailsList = violationDetailsList;
        this.arraylist = new ArrayList<TicketViolationsObject>();
        this.arraylist.addAll(violationDetailsList);
        inflater = LayoutInflater.from(mContext);
    }

    static class ViewHolder {
        protected TextView tv1;
        protected TextView tv2;
        protected TextView tv3;
    }

    @Override
    public int getCount() {
        return violationDetailsList.size();
    }

    @Override
    public TicketViolationsObject getItem(int position) {
        return violationDetailsList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public View getView(final int position, View view, ViewGroup parent) {
        final ViewHolder holder;
        if (view == null) {
            holder = new ViewHolder();
            view = inflater.inflate(R.layout.item, null);
            holder.tv1 = view.findViewById(R.id.tv1);
            holder.tv2 = view.findViewById(R.id.tv2);
            holder.tv3 = view.findViewById(R.id.tv3);
            view.setTag(holder);
            view.setTag(R.id.tv1, holder.tv1);
            view.setTag(R.id.tv2, holder.tv2);
            view.setTag(R.id.tv3, holder.tv3);

        } else {

            holder = (ViewHolder) view.getTag();
        }

        ticketViolationsObject = ListClass.violationsObjectsList.get(position);
        if (ticketViolationsObject.SubViolation_ID == 0) {
            holder.tv1.setText("" + ticketViolationsObject.Violation_ID);
        } else {
//            holder.tv1.setText(ticketViolationsObject.Violation_ID + "." + ticketViolationsObject.SubViolationCode);
            holder.tv1.setText( ticketViolationsObject.SubViolationCode);
//            holder.tv1.setText(""+ ticketViolationsObject.SubViolation_ID);
        }

        holder.tv2.setText(ticketViolationsObject.violationName);
        holder.tv3.setText(ticketViolationsObject.ViolationAmount);
        return view;
    }

}
