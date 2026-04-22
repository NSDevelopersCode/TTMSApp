package com.a2z.ttms.model;

public class AuthenticationObject {
    public int UserTypeID;
    public String UserName;
    public String Password;
    public String TokenNumber;
    public String DeviceSerial;
    public double ApplicationVersion;
    public String ApplicationName;
    public String FcmToken;
    public double APIVersion;

    public AuthenticationObject(int UserTypeID, String UserName, String Password, String TokenNumber,
                                String DeviceSerial, double ApplicationVersion, String ApplicationName,
                                double APIVersion, String fcmToken) {
        this.UserTypeID = UserTypeID;
        this.UserName = UserName;
        this.Password = Password;
        this.TokenNumber = TokenNumber;
        this.DeviceSerial = DeviceSerial;
        this.ApplicationVersion = ApplicationVersion;
        this.ApplicationName = ApplicationName;
        this.APIVersion = APIVersion;
        this.FcmToken = fcmToken;
    }
}