package com.a2z.ttms.model;

public class VehicleModel {
    int color;
    public String getVehicleTypeID() {
        return VehicleTypeID;
    }

    public void setVehicleTypeID(String vehicleTypeID) {
        VehicleTypeID = vehicleTypeID;
    }

    public String getVehicleCategory_ID() {
        return VehicleCategory_ID;
    }

    public void setVehicleCategory_ID(String vehicleCategory_ID) {
        VehicleCategory_ID = vehicleCategory_ID;
    }

    public String getVehicleType() {
        return VehicleType;
    }

    public void setVehicleType(String vehicleType) {
        VehicleType = vehicleType;
    }

    public String getVehicleTypeUrdu() {
        return VehicleTypeUrdu;
    }

    public void setVehicleTypeUrdu(String vehicleTypeUrdu) {
        VehicleTypeUrdu = vehicleTypeUrdu;
    }

    public  String VehicleTypeID ;
    public  String VehicleCategory_ID;
    public  String VehicleType ;
    public  String VehicleTypeUrdu;
}
