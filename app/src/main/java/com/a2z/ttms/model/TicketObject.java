package com.a2z.ttms.model;


public class TicketObject {
    public int District_ID;
    public int TO_ID;
    public int DutyPoint_ID;
    public int Box_ID;
    public int DocumentCell_ID;
    public int TicketAction_ID;
    public int DocumentType_ID;
    public int VehicleType_ID;
    public int VehicleCategory_ID;
    public boolean isReprint;

    public String POSIssuanceDateTime;
    public String OffenderName;
    public String CNIC;
    public String MobileNumber;
    public String VehicleNumber;
    public String DocumentNumber;
    public String TicketNo;
    public int IsDriverArrested;
    public int IsDocumentIN;

    public int Gender;
    public int IsOwner;
    public int IsUnderAge;

    public int OffenderType_ID;
    public int IsVehicleRegistered;
    public int IsPakistani;
    public String Comments;
    public String LicenseNo;
    public int VehicleDistrict_ID;
    public int DistrictTerminal_ID;
    public String Latitude;
    public String Longitude;

    public String TerminalName;
    public String ViolationsCodes;
    public String DocumentName;

    public TicketObject(int district_ID, int TO_ID, int dutyPoint_ID, int box_ID, int documentCell_ID, int ticketAction_ID, int documentType_ID,
                        int vehicleType_ID, int vehicleCategory_ID, String POSIssuanceDateTime, int isDriverArrested, int isDocumentIN,
                        String offenderName, int gender, int isOwner, int isUnderAge, String CNIC, String mobileNumber,
                        int offenderType_ID, int isVehicleRegistered, String vehicleNumber, String documentNumber, String ticketNo,
                        int IsPakistani, String Comments, int VehicleDistrict_ID,
                        int DistrictTerminal_ID, String licenseNo, String latitude, String longitude, String terminalName, String violationsCodes, String documentName, boolean IsReprint) {
        TerminalName = terminalName;
        isReprint = IsReprint;
        ViolationsCodes = violationsCodes;
        DocumentName = documentName;
        Latitude = latitude;
        Longitude = longitude;
        District_ID = district_ID;
        this.TO_ID = TO_ID;
        DutyPoint_ID = dutyPoint_ID;
        Box_ID = box_ID;
        DocumentCell_ID = documentCell_ID;
        TicketAction_ID = ticketAction_ID;
        DocumentType_ID = documentType_ID;
        VehicleType_ID = vehicleType_ID;
        VehicleCategory_ID = vehicleCategory_ID;
        this.POSIssuanceDateTime = POSIssuanceDateTime;
        IsDriverArrested = isDriverArrested;
        IsDocumentIN = isDocumentIN;
        OffenderName = offenderName;
        Gender = gender;
        IsOwner = isOwner;
        IsUnderAge = isUnderAge;
        this.CNIC = CNIC;
        MobileNumber = mobileNumber;
        OffenderType_ID = offenderType_ID;
        IsVehicleRegistered = isVehicleRegistered;
        VehicleNumber = vehicleNumber;
        DocumentNumber = documentNumber;
        TicketNo = ticketNo;
        this.IsPakistani = IsPakistani;
        this.Comments = Comments;
        this.VehicleDistrict_ID = VehicleDistrict_ID;
        this.DistrictTerminal_ID = DistrictTerminal_ID;
        this.LicenseNo = licenseNo;
    }


}