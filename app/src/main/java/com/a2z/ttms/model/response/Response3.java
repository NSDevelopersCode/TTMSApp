package com.a2z.ttms.model.response;

import java.util.ArrayList;

public class Response3 {
    private ResponseObject ResponseObject;
    public String Output;
    public int ActionType;


    public int getActionType() {
        return ActionType;
    }

    public void setActionType(int actionType) {
        ActionType = actionType;
    }


    public String getOutput() {
        return Output;
    }

    public void setOutput(String output) {
        Output = output;
    }

    public ResponseObject getResponseObject() {
        return ResponseObject;
    }

    public void setResponseObject(ResponseObject ResponseObject) {
        this.ResponseObject = ResponseObject;
    }

    public static class ResponseObject {
        private boolean Status;
        private String StatusDetails;

        private String getOfflineSMSMobileNo;
        private boolean IsUpdateAvailable;
        private boolean HasOfflineMode;
        private boolean IsLogoutRequired;
        private boolean IsToast;
        private int OfflineAmountLimit;
        private int DeviceTypeID;
        private ArrayList<TableItem> Table; // Use a typed ArrayList

        // Getters and setters (as in your original code)
        public ArrayList<TableItem> getTable() {
            return Table;
        }

        public void setTable(ArrayList<TableItem> table) {
            Table = table;
        }


        public static class TableItem {
            private int Box_ID;

            public int getBox_ID() {
                return Box_ID;
            }

            public void setBox_ID(int box_ID) {
                Box_ID = box_ID;
            }
        }



        public String getGetOfflineSMSMobileNo() {
            return getOfflineSMSMobileNo;
        }

        public void setGetOfflineSMSMobileNo(String getOfflineSMSMobileNo) {
            this.getOfflineSMSMobileNo = getOfflineSMSMobileNo;
        }




        public boolean IsToast() {
            return IsToast;
        }

        public void setToast(boolean toast) {
            IsToast = toast;
        }




        public boolean isLogoutRequired() {
            return IsLogoutRequired;
        }

        public void setLogoutRequired(boolean logoutRequired) {
            IsLogoutRequired = logoutRequired;
        }


        public boolean hasOfflineMode() {
            return HasOfflineMode;
        }

        public void setHasOfflineMode(boolean hasOfflineMode) {
            HasOfflineMode = hasOfflineMode;
        }

        public int getOfflineAmountLimit() {
            return OfflineAmountLimit;
        }

        public void setOfflineAmountLimit(int offlineAmountLimit) {
            OfflineAmountLimit = offlineAmountLimit;
        }


        public boolean isStatus() {
            return Status;
        }

        public void setStatus(boolean Status) {
            this.Status = Status;
        }

        public String getStatusDetails() {
            return StatusDetails;
        }

        public void setStatusDetails(String StatusDetails) {
            this.StatusDetails = StatusDetails;
        }

        public boolean isIsUpdateAvailable() {
            return IsUpdateAvailable;
        }

        public void setIsUpdateAvailable(boolean IsUpdateAvailable) {
            this.IsUpdateAvailable = IsUpdateAvailable;
        }

        public int getDeviceTypeID() {
            return DeviceTypeID;
        }

        public void setDeviceTypeID(int DeviceTypeID) {
            this.DeviceTypeID = DeviceTypeID;
        }
    }
}
