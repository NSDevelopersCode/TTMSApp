package com.a2z.ttms.model;

public class FragmentModel1 {
    int isPakistani;
    int isUnderAge;
    int offenderTypeId;
    int isDriverSelf;
    int isMale;

    String strCNIC;
    String strName;
    String strMobile;
    String strComments;
    String LicenseNo;

    public String getLicenseNo() {
        return LicenseNo;
    }

    public void setLicenseNo(String licenseNo) {
        LicenseNo = licenseNo;
    }


    public int getIsPakistani() {
        return isPakistani;
    }

    public void setIsPakistani(int isPakistani) {
        this.isPakistani = isPakistani;
    }

    public int getIsUnderAge() {
        return isUnderAge;
    }

    public void setIsUnderAge(int isUnderAge) {
        this.isUnderAge = isUnderAge;
    }

    public int getOffenderTypeId() {
        return offenderTypeId;
    }

    public void setOffenderTypeId(int offenderTypeId) {
        this.offenderTypeId = offenderTypeId;
    }

    public int getIsDriverSelf() {
        return isDriverSelf;
    }

    public void setIsDriverSelf(int isDriverSelf) {
        this.isDriverSelf = isDriverSelf;
    }

    public int getIsMale() {
        return isMale;
    }

    public void setIsMale(int isMale) {
        this.isMale = isMale;
    }

    public String getStrCNIC() {
        return strCNIC;
    }

    public void setStrCNIC(String strCNIC) {
        this.strCNIC = strCNIC;
    }

    public String getStrName() {
        return strName;
    }

    public void setStrName(String strName) {
        this.strName = strName;
    }

    public String getStrMobile() {
        return strMobile;
    }

    public void setStrMobile(String strMobile) {
        this.strMobile = strMobile;
    }

    public String getStrComments() {
        return strComments;
    }

    public void setStrComments(String strComments) {
        this.strComments = strComments;
    }


}