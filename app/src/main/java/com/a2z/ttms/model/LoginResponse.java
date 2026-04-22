package com.a2z.ttms.model;

public class LoginResponse {

    public String Status;

    public String getStatus() {
        return Status;
    }

    public void setStatus(String status) {
        Status = status;
    }

    public String getStatusDetails() {
        return StatusDetails;
    }

    public void setStatusDetails(String statusDetails) {
        StatusDetails = statusDetails;
    }

    public String getIsUpdateAvailable() {
        return IsUpdateAvailable;
    }

    public void setIsUpdateAvailable(String isUpdateAvailable) {
        IsUpdateAvailable = isUpdateAvailable;
    }

    public String StatusDetails="no";
    public String IsUpdateAvailable;





//    String ResponseObjectObject;
//     String Output;


    // Getter Methods

//    public String getResponseObject() {
//        return ResponseObjectObject;
//    }
//
//    public String getOutput() {
//        return Output;
//    }
//
//    // Setter Methods
//
//    public void setResponseObject(String ResponseObjectObject) {
//        this.ResponseObjectObject = ResponseObjectObject;
//    }
//
//    public void setOutput(String Output) {
//        this.Output = Output;
//    }
}


/*package com.a2z.ttms.model;

import java.util.List;

public class LoginResponse {

    private ResponseObject responseObject;
    private List<Output> output;

    public ResponseObject getResponseObject() {
        return responseObject;
    }

    public List<Output> getOutput() {
        return output;
    }

    public static class ResponseObject {
        private boolean status;
        private String statusDetails;
        private boolean isUpdateAvailable;

        public boolean isStatus() {
            return status;
        }

        public String getStatusDetails() {
            return statusDetails;
        }

        public boolean isUpdateAvailable() {
            return isUpdateAvailable;
        }
    }

    public static class Output {
        private int toid;
        private int districtId;
        private int sectorId;
        private int dutyPointId;
        private int rankId;
        private int documentCellId;
        private int boxId;
        private String joinDate;
        private String toName;
        private String cnicNumber;
        private String mobileNumber;
        private String address;
        private String beltNumber;
        private int posUserId;
        private String posPassword;
        private boolean isActive;
        private int lastOnlineTicketNo;
        private int lastOfflineTicketNo;
        private int createdBy;
        private String createdDateTime;
        private int updatedBy;
        private String updatedDateTime;
        private Object a2ZMerchantId;
        private Object a2ZUserName;

        // getters for all fields
    }
}
*/