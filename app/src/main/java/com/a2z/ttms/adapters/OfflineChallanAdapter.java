package com.a2z.ttms.adapters;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.a2z.ttms.R;
import com.a2z.ttms.model.DepositSlipModel;
import com.a2z.ttms.model.ViolationModel;

import java.util.List;

public class OfflineChallanAdapter extends ArrayAdapter<DepositSlipModel> {

    public static List<DepositSlipModel> list;
    private final Activity context;

    public OfflineChallanAdapter(Activity context, List<DepositSlipModel> list) {
        super(context, R.layout.item_offline_challan, list);
        this.context = context;
        OfflineChallanAdapter.list = list;
    }
    public void updateData(List<DepositSlipModel> newData) {
        list.clear();
        list = newData;
        notifyDataSetChanged();
    }
    static class ViewHolder {
        protected TextView tv1;
        protected TextView tv3;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {

        final ViewHolder viewHolder;
        if (convertView == null) {
            final LayoutInflater inflator = context.getLayoutInflater();
            convertView = inflator.inflate(R.layout.item_offline_challan, null);
            viewHolder = new ViewHolder();
            viewHolder.tv1 = convertView.findViewById(R.id.tv1);
            viewHolder.tv3 = convertView.findViewById(R.id.tv3);

//            if (position % 2 == 0) {
//                convertView.setBackgroundColor(ContextCompat.getColor(context, R.color.white));
//            } else {
//                convertView.setBackgroundColor(ContextCompat.getColor(context, R.color.Grey));
//            }
            convertView.setTag(viewHolder);
            convertView.setTag(R.id.tv1, viewHolder.tv1);
            convertView.setTag(R.id.tv3, viewHolder.tv3);
        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }
        viewHolder.tv1.setText(list.get(position).getTicketNo()+"");
        viewHolder.tv3.setText(list.get(position).getTotalAmount()+"");
        return convertView;
    }
}