package com.a2z.ttms.model;

public class OfflineModel {
    public String id = "";
    public String OfflineDataArray = "";

    public String getTicketNo() {
        return ticketNo;
    }

    public void setTicketNo(String ticketNo) {
        this.ticketNo = ticketNo;
    }

    public String ticketNo = "";
    public String OfflineDataArrayDateTime = "";

    public String getViolationCodes() {
        return violationCodes;
    }

    public void setViolationCodes(String violationCodes) {
        this.violationCodes = violationCodes;
    }

    public String getSmsBody() {
        return smsBody;
    }

    public void setSmsBody(String smsBody) {
        this.smsBody = smsBody;
    }

    public String violationCodes = "";
    public String smsBody = "";

    public String getTokenNumber() {
        return TokenNumber;
    }

    public void setTokenNumber(String tokenNumber) {
        TokenNumber = tokenNumber;
    }

    public String TokenNumber = "";
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }



    public String getOfflineDataArray() {
        return OfflineDataArray;
    }

    public void setOfflineDataArray(String offlineDataArray) {
        OfflineDataArray = offlineDataArray;
    }

    public String getOfflineDataArrayDateTime() {
        return OfflineDataArrayDateTime;
    }

    public void setOfflineDataArrayDateTime(String offlineDataArrayDateTime) {
        OfflineDataArrayDateTime = offlineDataArrayDateTime;
    }

}
