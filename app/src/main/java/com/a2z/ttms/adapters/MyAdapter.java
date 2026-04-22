package com.a2z.ttms.adapters;

import android.app.Activity;
import android.content.Context;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.a2z.ttms.R;
import com.a2z.ttms.model.DepositSlipModel;
import com.a2z.ttms.model.ViolationModel;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class MyAdapter extends ArrayAdapter<DepositSlipModel> {

    public static List<DepositSlipModel> list;
    private final Activity context;

    public MyAdapter(Activity context, List<DepositSlipModel> list) {
        super(context, R.layout.item_deposit_slip, list);
        this.context = context;
        MyAdapter.list = list;
    }

    static class ViewHolder {
        protected TextView tv1;
        protected TextView tv2;
        protected TextView tv3;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {

        final ViewHolder viewHolder;
        if (convertView == null) {
            final LayoutInflater inflator = context.getLayoutInflater();
            convertView = inflator.inflate(R.layout.item_deposit_slip, null);
            viewHolder = new ViewHolder();
            viewHolder.tv1 = convertView.findViewById(R.id.tv1);
            viewHolder.tv2 = convertView.findViewById(R.id.tv2);
            viewHolder.tv3 = convertView.findViewById(R.id.tv3);

//            if (position % 2 == 0) {
//                convertView.setBackgroundColor(ContextCompat.getColor(context, R.color.white));
//            } else {
//                convertView.setBackgroundColor(ContextCompat.getColor(context, R.color.Grey));
//            }
            convertView.setTag(viewHolder);
            convertView.setTag(R.id.tv1, viewHolder.tv1);
            convertView.setTag(R.id.tv2, viewHolder.tv2);
            convertView.setTag(R.id.tv3, viewHolder.tv3);
        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }
        viewHolder.tv1.setText(list.get(position).getTicketNo()+"");
        viewHolder.tv2.setText(list.get(position).getAmount()+"");
        viewHolder.tv3.setText(list.get(position).getServiceCharges()+"");
        return convertView;
    }
}