package com.a2z.ttms.model;

public class FragmentModel2 {

    public int getTicketActionID() {
        return TicketActionID;
    }

    public void setTicketActionID(int ticketActionID) {
        TicketActionID = ticketActionID;
    }

    int TicketActionID;
    public int getIsDocumentIN() {
        return IsDocumentIN;
    }

    public void setIsDocumentIN(int isDocumentIN) {
        IsDocumentIN = isDocumentIN;
    }

    int IsDocumentIN;
    int isVehicleRegistered;
    int documentTypeId;

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(String documentType) {
        this.documentType = documentType;
    }

    String documentType;

    String vehicleNo;

    public String getTerminalName() {
        return terminalName;
    }

    public void setTerminalName(String terminalName) {
        this.terminalName = terminalName;
    }

    String terminalName;
    String zone;
    String docNo;

    public String getDocName() {
        return docName;
    }

    public void setDocName(String docName) {
        this.docName = docName;
    }

    String docName;

    int districtTerminalId;
    int vehicleDistrictId;


    public int getIsVehicleRegistered() {
        return isVehicleRegistered;
    }

    public void setIsVehicleRegistered(int isVehicleRegistered) {
        this.isVehicleRegistered = isVehicleRegistered;
    }



    public int getDistrictTerminalId() {
        return districtTerminalId;
    }

    public void setDistrictTerminalId(int districtTerminalId) {
        this.districtTerminalId = districtTerminalId;
    }

    public int getVehicleDistrictId() {
        return vehicleDistrictId;
    }

    public void setVehicleDistrictId(int vehicleDistrictId) {
        this.vehicleDistrictId = vehicleDistrictId;
    }




    public int isVehicleRegistered() {
        return isVehicleRegistered;
    }

    public void setVehicleRegistered(int vehicleRegistered) {
        isVehicleRegistered = vehicleRegistered;
    }



    public int getDocumentTypeId() {
        return documentTypeId;
    }

    public void setDocumentTypeId(int documentTypeId) {
        this.documentTypeId = documentTypeId;
    }

    public String getVehicleNo() {
        return vehicleNo;
    }

    public void setVehicleNo(String vehicleNo) {
        this.vehicleNo = vehicleNo;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public String getDocNo() {
        return docNo;
    }

    public void setDocNo(String docNo) {
        this.docNo = docNo;
    }


}