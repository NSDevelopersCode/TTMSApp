package com.a2z.ttms.model;

public class VehicleViolationMappingModel {

    public  String id ;

    public String getViolationMappingID() {
        return ViolationMappingID;
    }

    public void setViolationMappingID(String violationMappingID) {
        ViolationMappingID = violationMappingID;
    }

    public  String ViolationMappingID ;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getViolationCategoryID() {
        return ViolationCategoryID;
    }

    public void setViolationCategoryID(String violationCategoryID) {
        ViolationCategoryID = violationCategoryID;
    }

    public String getVehicleCategory_ID_Table5() {
        return VehicleCategory_ID_Table5;
    }

    public void setVehicleCategory_ID_Table5(String vehicleCategory_ID_Table5) {
        VehicleCategory_ID_Table5 = vehicleCategory_ID_Table5;
    }

    public String getViolation_ID_Table5() {
        return Violation_ID_Table5;
    }

    public void setViolation_ID_Table5(String violation_ID_Table5) {
        Violation_ID_Table5 = violation_ID_Table5;
    }

    public String getSubViolation_ID() {
        return SubViolation_ID;
    }

    public void setSubViolation_ID(String subViolation_ID) {
        SubViolation_ID = subViolation_ID;
    }

    public String getAmount() {
        return Amount;
    }

    public void setAmount(String amount) {
        Amount = amount;
    }

    public String getEffectedDatetime() {
        return EffectedDatetime;
    }

    public void setEffectedDatetime(String effectedDatetime) {
        EffectedDatetime = effectedDatetime;
    }

    public String getIsActive() {
        return IsActive;
    }

    public void setIsActive(String isActive) {
        IsActive = isActive;
    }

    public  String ViolationCategoryID ;
    public  String VehicleCategory_ID_Table5 ;
    public  String Violation_ID_Table5 ;
    public  String SubViolation_ID;
    public  String Amount;
    public  String EffectedDatetime;
    public  String IsActive;
}
