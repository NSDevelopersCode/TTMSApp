package com.a2z.ttms.adapters;


import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.util.Log;
import android.util.SparseBooleanArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.a2z.ttms.R;
import com.a2z.ttms.log.MyLogger;
import com.a2z.ttms.model.ViolationModel;

import java.util.ArrayList;

public class ViolationAdapter extends ArrayAdapter<ViolationModel> {
    private final SparseBooleanArray mSparseBooleanArray;
    private final ArrayList<ViolationModel> originalData;
    private final ArrayList<ViolationModel> filteredData;
    private boolean hasHeader;


    private static final int VIEW_TYPE_HEADER = 0;
    private static final int VIEW_TYPE_ITEM = 1;

//    private CustomFilter filter;

    public ViolationAdapter(@NonNull Context context, ArrayList<ViolationModel> courseModelArrayList, SparseBooleanArray checkedItems) {
        super(context, 0, courseModelArrayList);
        this.mSparseBooleanArray = checkedItems;
        this.hasHeader = false;

        this.originalData = new ArrayList<>(courseModelArrayList);
        this.filteredData = new ArrayList<>(courseModelArrayList);
//        this.filteredData = courseModelArrayList;
//        this.filter = new CustomFilter();

    }
//
//    @Override
//    public int getViewTypeCount() {
//        return 2;
//    }

    @Override
    public int getItemViewType(int position) {
        if (hasHeader && position == 2 || position == 11) {
            return VIEW_TYPE_HEADER;
        } else {
            return VIEW_TYPE_ITEM;
        }
    }

//    @Override
//    public int getItemViewType(int position) {
//        // Determine the view type based on the position
//        if (isHeaderPosition(position)) {
//            return VIEW_TYPE_HEADER;
//        } else {
//            return VIEW_TYPE_ITEM;
//        }
//    }
    private boolean isHeaderPosition(int position) {
        // Implement your logic to determine if the position is a header position
        // For example, if you want headers at positions 2 and 5:
        return position == 2 || position == 5;
    }
    @Override
    public int getCount()
    {
        return filteredData.size() + (0);

//        return filteredData.size();
    }

    @Override
    public long getItemId(int position) {
        return position;
    }
    @Override
    public int getViewTypeCount() {
        return 2;
    }

    @Override
    public ViolationModel getItem(int position) {
        if (hasHeader && position == 0) {
            return null; // Return null for header item
        } else {
            int dataIndex = hasHeader ? position - 1 : position;
            return filteredData.get(dataIndex);
        }
    }
    @SuppressLint("SetTextI18n")
    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {

        View listitemView = convertView;

//        int viewType = getItemViewType(position);

//        if (viewType == VIEW_TYPE_HEADER) {
//            if (listitemView == null) {
//                // Layout Inflater inflates each item to be displayed in GridView.
//                listitemView = LayoutInflater.from(getContext()).inflate(R.layout.card_violation, parent, false);
//            }
//
//            ViolationModel courseModel = getItem(position);
//            TextView sno = listitemView.findViewById(R.id.sno);
//            TextView courseTV = listitemView.findViewById(R.id.idTVCourse);
//            TextView fine = listitemView.findViewById(R.id.fine);
//
////        courseTV.setText(filteredData.get(position).getViolationDetails().toString());
//
//
////        int pos = position + 1;
//            sno.setText(filteredData.get(position).getSubViolationCode());
//
////        courseTV.setText(filteredData.get(position).getViolationDetails().toString());
////        courseTV.setText( courseModel.getViolationDetailsUrdu()+"");
//            courseTV.setText(filteredData.get(position).getViolationDetailsUrdu() + "");
//            fine.setText(filteredData.get(position).getAmount() + "");
////        fine.setText( courseModel.getAmount()+"");
//
//            if (mSparseBooleanArray.get(position)) {
//                listitemView.setBackgroundColor(Color.GRAY);
//            } else {
//                listitemView.setBackgroundColor(Color.WHITE);
//            }
//            // Handle header view
////            if (listitemView == null) {
////                listitemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.card_violation, parent, false);
////            }
////
////            // Populate header content
////            TextView headerTextView = listitemView.findViewById(R.id.idTVCourse);
////            headerTextView.setText(filteredData.get(position).getViolationDetailsUrdu() + "");
//        } else if (viewType == VIEW_TYPE_ITEM) {
            if (listitemView == null) {
                // Layout Inflater inflates each item to be displayed in GridView.
                listitemView = LayoutInflater.from(getContext()).inflate(R.layout.card_violation, parent, false);
            }

            ViolationModel courseModel = getItem(position);
            TextView sno = listitemView.findViewById(R.id.sno);
            TextView courseTV = listitemView.findViewById(R.id.idTVCourse);
            TextView fine = listitemView.findViewById(R.id.fine);

            sno.setText(filteredData.get(position).getSubViolationCode());
            courseTV.setText(filteredData.get(position).getViolationDetailsUrdu());
            fine.setText(filteredData.get(position).getAmount());

            if (mSparseBooleanArray.get(position)) {
                listitemView.setBackgroundColor(Color.GRAY);
            } else {
                listitemView.setBackgroundColor(Color.WHITE);
            }
//        }


        return listitemView;
    }

    public void filter(String charText) {
//          MyLogger.error("filter", "length: " + originalData.size());


        filteredData.clear();
        if (charText.isEmpty()) {
            filteredData.addAll(originalData);
            notifyDataSetChanged();
        } else {

            for (ViolationModel wp : originalData) {
                  MyLogger.error("filter", "originalData: " + wp.getAmount());

                if (wp.getSubViolationCode().toLowerCase()
                        .contains(charText.toLowerCase()
                        )) {
                    filteredData.add(wp);
                }
            }
        }
        notifyDataSetChanged();
    }
    public void addHeader() {
        if (!hasHeader) {
            hasHeader = true;
            notifyDataSetChanged();
        }
    }

}
