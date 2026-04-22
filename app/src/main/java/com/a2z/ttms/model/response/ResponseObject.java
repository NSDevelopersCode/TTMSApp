package com.a2z.ttms.model.response;

public class ResponseObject {
    public boolean Status;
    public String StatusDetails;
    public boolean IsUpdateAvailable;
    public int DeviceTypeID;
//    public String Output;

    public ResponseObject(boolean Status, String StatusDetails, boolean IsUpdateAvailable, int DeviceTypeID/*, String Output*/) {
        this.Status = Status;
        this.StatusDetails = StatusDetails;
        this.IsUpdateAvailable = IsUpdateAvailable;
        this.DeviceTypeID = DeviceTypeID;
//        this.Output = Output;
    }
}

//class Output {
//    public Table[] Table;
//
//    public Output(Table[] Table) {
//        this.Table = Table;
//    }
//}
//
//class Table {
//    public int TOID;
//    public int District_ID;
//    public int Sector_ID;
//    public int DutyPoint_ID;
//    public int Rank_ID;
//    public int DocumentCell_ID;
//    public int Box_ID;
//    public String JoinDate;
//    public String TOName;
//    public String CNICNumber;
//    public String MobileNumber;
//    public String Address;
//    public String BeltNumber;
//    public int POSUserID;
//    public String POSPassword;
//    public boolean IsActive;
//    public int LastOnlineTicketNo;
//    public int LastOfflineTicketNo;
//    public int CreatedBy;
//    public String CreatedDateTime;
//    public Object UpdatedBy;
//    public Object UpdatedDateTime;
//
//    public Table(int TOID, int District_ID, int Sector_ID, int DutyPoint_ID, int Rank_ID, int DocumentCell_ID, int Box_ID, String JoinDate, String TOName, String CNICNumber, String MobileNumber, String Address, String BeltNumber, int POSUserID, String POSPassword, boolean IsActive, int LastOnlineTicketNo, int LastOfflineTicketNo, int CreatedBy, String CreatedDateTime, Object UpdatedBy, Object UpdatedDateTime) {
//        this.TOID = TOID;
//        this.District_ID = District_ID;
//        this.Sector_ID = Sector_ID;
//        this.DutyPoint_ID = DutyPoint_ID;
//        this.Rank_ID = Rank_ID;
//        this.DocumentCell_ID = DocumentCell_ID;
//        this.Box_ID = Box_ID;
//        this.JoinDate = JoinDate;
//        this.TOName = TOName;
//        this.CNICNumber = CNICNumber;
//        this.MobileNumber = MobileNumber;
//        this.Address = Address;
//        this.BeltNumber = BeltNumber;
//        this.POSUserID = POSUserID;
//        this.POSPassword = POSPassword;
//        this.IsActive = IsActive;
//        this.LastOnlineTicketNo = LastOnlineTicketNo;
//        this.LastOfflineTicketNo = LastOfflineTicketNo;
//        this.CreatedBy = CreatedBy;
//        this.CreatedDateTime = CreatedDateTime;
//        this.UpdatedBy = UpdatedBy;
//        this.UpdatedDateTime = UpdatedDateTime;
//    }
//}
