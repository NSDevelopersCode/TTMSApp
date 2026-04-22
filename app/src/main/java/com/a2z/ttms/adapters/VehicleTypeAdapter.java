package com.a2z.ttms.adapters;


import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.a2z.ttms.ListClass;
import com.a2z.ttms.R;
import com.a2z.ttms.fragments.FragmentVehicleType;
import com.a2z.ttms.fragments.FragmentViolationInfo;
import com.a2z.ttms.log.MyLogger;
import com.a2z.ttms.model.VehicleTypeModel;

import java.util.ArrayList;

public class VehicleTypeAdapter extends ArrayAdapter<VehicleTypeModel> {
    public static int selectedVehicleType = -1;
    private final Context context;

    public VehicleTypeAdapter(@NonNull Context context, ArrayList<VehicleTypeModel> courseModelArrayList) {
        super(context, 0, courseModelArrayList);
        this.context = context;


    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {

        View listitemView = convertView;
        if (listitemView == null) {
            // Layout Inflater inflates each item to be displayed in GridView.
            listitemView = LayoutInflater.from(getContext()).inflate(R.layout.card_item_vehicle_type, parent, false);
        }

        VehicleTypeModel courseModel = getItem(position);
//        TextView courseTV = listitemView.findViewById(R.id.idTVCourse);
        ImageView courseIV = listitemView.findViewById(R.id.idIVcourse);
          MyLogger.error("", "" + selectedVehicleType);
          MyLogger.error("", "" + position);
//        if(selectedVehicleType!=){}
        if (selectedVehicleType == position) {
            listitemView.setBackgroundColor(context.getResources().getColor(R.color.primary_color));
        } else {
            listitemView.setBackgroundColor(context.getResources().getColor(R.color.white));
        }
//        courseTV.setText(courseModel.getCourse_name());
        listitemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedVehicleType = position;
                FragmentVehicleType.VehicleCategory_ID = Integer.parseInt(ListClass.vehicleList.get(position).getVehicleCategory_ID());
                FragmentVehicleType.VehicleType_ID = Integer.parseInt(ListClass.vehicleList.get(position).getVehicleTypeID());
                if( FragmentVehicleType.VehicleType_ID>0){

                    ListClass.vehicleList.get(position);
                    FragmentVehicleType.pos = position;
                    if (FragmentVehicleType.VehicleType_ID != FragmentVehicleType.VehicleType_Old) {
                        FragmentVehicleType.VehicleType_Old = FragmentVehicleType.VehicleType_ID;
                        ListClass.violationsObjectsList.clear();
                        if (FragmentViolationInfo.violationModelList != null) {
                            FragmentViolationInfo.violationModelList = null;
                        }

//                    ListClass.ticketObjectList.clear();
                    }
                }else{
                    Toast.makeText(context, "Please select Vehicle Type", Toast.LENGTH_SHORT).show();

                }


                  MyLogger.error("VehicleCategory_ID", "" + FragmentVehicleType.VehicleCategory_ID);
                  MyLogger.error("VehicleType_ID", "" + FragmentVehicleType.VehicleType_ID);

                notifyDataSetChanged();
            }
        });
        courseIV.setImageResource(courseModel.getImgid());


        return listitemView;
    }

    public void notifyDataS() {
        notifyDataSetChanged();
    }
}