package com.a2z.ttms.model;

import android.util.Log;

public class TicketViolationsObject {
    public String getViolationName() {
        return violationName;
    }

    public void setViolationName(String violationName) {
        this.violationName = violationName;
    }

    public boolean isChecked() {
        return isChecked;
    }

    public void setChecked(boolean checked) {
        isChecked = checked;
    }

    public String violationName;
    public boolean isChecked;
    public long TicketNo;
    public int ViolationMapping_ID;
    public String offlineChallan;
    public int Violation_ID;
    public int SubViolation_ID;

    public String getSubViolationCode() {
        return SubViolationCode;
    }

    public void setSubViolationCode(String subViolationCode) {
        SubViolationCode = subViolationCode;
    }

    public String SubViolationCode;
    public String ViolationAmount;

    public String getOfflineChallan() {
        return offlineChallan;
    }

    public void setOfflineChallan(String offlineChallan) {
        this.offlineChallan = offlineChallan;
    }


    public long getTicketNo() {
        return TicketNo;
    }

    public void setTicketNo(long ticketNo) {
        TicketNo = ticketNo;
    }

    public int getViolationMapping_ID() {
        return ViolationMapping_ID;
    }

    public void setViolationMapping_ID(int violationMapping_ID) {
        ViolationMapping_ID = violationMapping_ID;
    }

    public int getViolation_ID() {
        return Violation_ID;
    }

    public void setViolation_ID(int violation_ID) {
        Violation_ID = violation_ID;
    }

    public int getSubViolation_ID() {
        return SubViolation_ID;
    }

    public void setSubViolation_ID(int subViolation_ID) {
        SubViolation_ID = subViolation_ID;
    }

    public String getViolationAmount() {
        return ViolationAmount;
    }

    public void setViolationAmount(String violationAmount) {
        ViolationAmount = violationAmount;
    }



    public TicketViolationsObject(long ticketNo, int violationMapping_ID, int violation_ID, int subViolation_ID, String violationAmount,String subViolationCode) {

        Log.e("subViolation_Code",""+subViolation_ID);
        TicketNo = ticketNo;
        ViolationMapping_ID = violationMapping_ID;
        Violation_ID = violation_ID;
        SubViolation_ID = subViolation_ID;
        ViolationAmount = violationAmount;
        SubViolationCode = subViolationCode;
    }
    // getters and setters
}