package com.a2z.ttms.model;

public class InvalidViolationModel {


    public String getInvalidViolationID() {
        return InvalidViolationID;
    }

    public void setInvalidViolationID(String invalidViolationID) {
        InvalidViolationID = invalidViolationID;
    }

    public String getVehicleType_ID() {
        return VehicleType_ID;
    }

    public void setVehicleType_ID(String vehicleType_ID) {
        VehicleType_ID = vehicleType_ID;
    }

    public String getViolation_ID() {
        return Violation_ID;
    }

    public void setViolation_ID(String violation_ID) {
        Violation_ID = violation_ID;
    }

    public String getSubViolation_ID() {
        return SubViolation_ID;
    }

    public void setSubViolation_ID(String subViolation_ID) {
        SubViolation_ID = subViolation_ID;
    }

    public String InvalidViolationID = "";
    public  String VehicleType_ID = "";
    public  String Violation_ID = "";
    public  String SubViolation_ID = "";
}

