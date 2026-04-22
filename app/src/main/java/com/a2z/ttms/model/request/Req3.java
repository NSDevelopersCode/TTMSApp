package com.a2z.ttms.model.request;

import com.a2z.ttms.model.AuthenticationObject;
import com.a2z.ttms.model.ProductObject;

public class Req3 {
    private com.a2z.ttms.model.AuthenticationObject AuthenticationObject;
    private com.a2z.ttms.model.ProductObject ProductObject;
    public String[] strInput1;
    public String[] Input1;
    public String[] Input2;



    public String[] getStrInput1() {
        return strInput1;
    }

    public void setStrInput1(String[] strInput1) {
        this.strInput1 = strInput1;
    }


    public String[] getInput1() {
        return Input1;
    }

    public void setInput1(String[] input1) {
        Input1 = input1;
    }

    public String[] getInput2() {
        return Input2;
    }

    public void setInput2(String[] input2) {
        Input2 = input2;
    }


    public AuthenticationObject getAuthenticationObject() {
        return AuthenticationObject;
    }

    public void setAuthenticationObject(AuthenticationObject AuthenticationObject) {
        this.AuthenticationObject = AuthenticationObject;
    }

    public ProductObject getProductObject() {
        return ProductObject;
    }

    public void setProductObject(ProductObject ProductObject) {
        this.ProductObject = ProductObject;
    }

/*    public static class AuthenticationObject {
        private int UserTypeID;
        private String UserName;
        private String Password;
        private String TokenNumber;
        private String DeviceSerial;
        private double ApplicationVersion;
        private String ApplicationName;
        private double APIVersion;

        public int getUserTypeID() {
            return UserTypeID;
        }

        public void setUserTypeID(int UserTypeID) {
            this.UserTypeID = UserTypeID;
        }

        public String getUserName() {
            return UserName;
        }

        public void setUserName(String UserName) {
            this.UserName = UserName;
        }

        public String getPassword() {
            return Password;
        }

        public void setPassword(String Password) {
            this.Password = Password;
        }

        public String getTokenNumber() {
            return TokenNumber;
        }

        public void setTokenNumber(String TokenNumber) {
            this.TokenNumber = TokenNumber;
        }

        public String getDeviceSerial() {
            return DeviceSerial;
        }

        public void setDeviceSerial(String DeviceSerial) {
            this.DeviceSerial = DeviceSerial;
        }

        public double getApplicationVersion() {
            return ApplicationVersion;
        }

        public void setApplicationVersion(double ApplicationVersion) {
            this.ApplicationVersion = ApplicationVersion;
        }

        public String getApplicationName() {
            return ApplicationName;
        }

        public void setApplicationName(String ApplicationName) {
            this.ApplicationName = ApplicationName;
        }

        public double getAPIVersion() {
            return APIVersion;
        }

        public void setAPIVersion(double APIVersion) {
            this.APIVersion = APIVersion;
        }
    }

    public static class ProductObject {
        private int ProductCode;
        private int ActionType;

        public int getProductCode() {
            return ProductCode;
        }

        public void setProductCode(int ProductCode) {
            this.ProductCode = ProductCode;
        }

        public int getActionType() {
            return ActionType;
        }

        public void setActionType(int ActionType) {
            this.ActionType = ActionType;
        }
    }*/
}
