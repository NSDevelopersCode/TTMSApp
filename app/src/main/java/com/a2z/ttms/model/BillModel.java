package com.a2z.ttms.model;

public class BillModel {
    public String trafficSection;
    public String ticketingOfficer;

    public String violatorCNIC;
    public String violatorComments;
    public String offenderName;
    public String bookNo;
    public String ticketNo;
    public String vehicleType;
    public String vehicleNo;
    public String documentType;
    public String documentNo;

    public boolean isPakistani() {
        return isPakistani;
    }

    public void setPakistani(boolean pakistani) {
        isPakistani = pakistani;
    }

    public boolean isPakistani;

    public String getDocumentName() {
        return documentName;
    }

    public void setDocumentName(String documentName) {
        this.documentName = documentName;
    }

    public String documentName;
    public String mobileNo;
    public String primaryChallanAmount;
    public String secondaryChallanAmount;
    public String secondaryChallanTicket;
    public String serviceCharges;
    public String totalAmount;
    public String violation;
    public String ViolationID;

    int ticketAction_ID=1;
    int isDocumentIN=0;
    int isOwner=0;
    int documentTypeId=1;
    int offenderTypeId=1;
    public int getOffenderTypeId() {
        return offenderTypeId;
    }

    public void setOffenderTypeId(int offenderTypeId) {
        this.offenderTypeId = offenderTypeId;
    }




    public int getDocumentTypeId() {
        return documentTypeId;
    }

    public void setDocumentTypeId(int documentTypeId) {
        this.documentTypeId = documentTypeId;
    }



    public int getIsVehicleRegistered() {
        return isVehicleRegistered;
    }

    public void setIsVehicleRegistered(int isVehicleRegistered) {
        this.isVehicleRegistered = isVehicleRegistered;
    }

    int isVehicleRegistered=0;



    public int getTicketAction_ID() {
        return ticketAction_ID;
    }

    public void setTicketAction_ID(int ticketAction_ID) {
        this.ticketAction_ID = ticketAction_ID;
    }

    public int getIsDocumentIN() {
        return isDocumentIN;
    }

    public void setIsDocumentIN(int isDocumentIN) {
        this.isDocumentIN = isDocumentIN;
    }

    public int getIsOwner() {
        return isOwner;
    }

    public void setIsOwner(int isOwner) {
        this.isOwner = isOwner;
    }




    public int getIsUnderAge() {
        return isUnderAge;
    }

    public void setIsUnderAge(int isUnderAge) {
        this.isUnderAge = isUnderAge;
    }

    public int getIsMale() {
        return isMale;
    }

    public void setIsMale(int isMale) {
        this.isMale = isMale;
    }

    public int getIsDriverArrested() {
        return isDriverArrested;
    }

    public void setIsDriverArrested(int isDriverArrested) {
        this.isDriverArrested = isDriverArrested;
    }

    int isUnderAge=0;
    int isMale=0;
    int isDriverArrested=0;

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

    public String ViolationDetails;
    public String ViolationDetailsUrdu;

    public String getViolatorCNIC() {
        return violatorCNIC;
    }

    public void setViolatorCNIC(String violatorCNIC) {
        this.violatorCNIC = violatorCNIC;
    }

    public String getViolatorComments() {
        return violatorComments;
    }

    public void setViolatorComments(String violatorComments) {
        this.violatorComments = violatorComments;
    }


    public String getViolation() {
        return violation;
    }

    public void setViolation(String violation) {
        this.violation = violation;
    }

    public String getTrafficSection() {
        return trafficSection;
    }

    public void setTrafficSection(String trafficSection) {
        this.trafficSection = trafficSection;
    }

    public String getTicketingOfficer() {
        return ticketingOfficer;
    }

    public void setTicketingOfficer(String ticketingOfficer) {
        this.ticketingOfficer = ticketingOfficer;
    }

    public String getOffenderName() {
        return offenderName;
    }

    public void setOffenderName(String offenderName) {
        this.offenderName = offenderName;
    }

    public String getBookNo() {
        return bookNo;
    }

    public void setBookNo(String bookNo) {
        this.bookNo = bookNo;
    }

    public String getTicketNo() {
        return ticketNo;
    }

    public void setTicketNo(String ticketNo) {
        this.ticketNo = ticketNo;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getVehicleNo() {
        return vehicleNo;
    }

    public void setVehicleNo(String vehicleNo) {
        this.vehicleNo = vehicleNo;
    }

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(String documentType) {
        this.documentType = documentType;
    }

    public String getDocumentNo() {
        return documentNo;
    }

    public void setDocumentNo(String documentNo) {
        this.documentNo = documentNo;
    }

    public String getMobileNo() {
        return mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public String getPrimaryChallanAmount() {
        return primaryChallanAmount;
    }

    public void setPrimaryChallanAmount(String primaryChallanAmount) {
        this.primaryChallanAmount = primaryChallanAmount;
    }

    public String getSecondaryChallanAmount() {
        return secondaryChallanAmount;
    }

    public void setSecondaryChallanAmount(String secondaryChallanAmount) {
        this.secondaryChallanAmount = secondaryChallanAmount;
    }

    public String getSecondaryChallanTicket() {
        return secondaryChallanTicket;
    }

    public void setSecondaryChallanTicket(String secondaryChallanTicket) {
        this.secondaryChallanTicket = secondaryChallanTicket;
    }

    public String getServiceCharges() {
        return serviceCharges;
    }

    public void setServiceCharges(String serviceCharges) {
        this.serviceCharges = serviceCharges;
    }

    public String getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(String totalAmount) {
        this.totalAmount = totalAmount;
    }


}
