package com.a2z.ttms.model;

public class ViolationModel {
    public String ViolationID;
    public int ViolationMappingID=0;
    public String ViolationDetails;
    public String ViolationDetailsUrdu;
    public String SubViolation_ID;
    public String SubViolationUrdu;
    public String SubViolation;

    public boolean isChecked;

    public boolean isChecked() {
        return isChecked;
    }

    public void SetChecked(boolean selected) {
        this.isChecked = selected;
    }

    public String getSubViolationCode() {
        return SubViolationCode;
    }

    public void setSubViolationCode(String subViolationCode) {
        SubViolationCode = subViolationCode;
    }

    public String SubViolationCode;
    public String Amount;


    public String getSubViolationUrdu() {
        return SubViolationUrdu;
    }

    public void setSubViolationUrdu(String subViolationUrdu) {
        SubViolationUrdu = subViolationUrdu;
    }

    public String getSubViolation() {
        return SubViolation;
    }

    public void setSubViolation(String subViolation) {
        SubViolation = subViolation;
    }


    public int getViolationMappingID() {
        return ViolationMappingID;
    }

    public void setViolationMappingID(int violationMappingID) {
        ViolationMappingID = violationMappingID;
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


    public String getViolationID() {
        return ViolationID;
    }

    public void setViolationID(String violationID) {
        ViolationID = violationID;
    }

    public String getViolationDetails() {
        return ViolationDetails;
    }

    public void setViolationDetails(String violationDetails) {
        ViolationDetails = violationDetails;
    }

    public String getViolationDetailsUrdu() {
        return ViolationDetailsUrdu;
    }

    public void setViolationDetailsUrdu(String violationDetailsUrdu) {
        ViolationDetailsUrdu = violationDetailsUrdu;
    }


}
