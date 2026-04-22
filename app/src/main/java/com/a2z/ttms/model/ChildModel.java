package com.a2z.ttms.model;

public class ChildModel {
    private String amount;
    private String violation;
    private String code;

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getViolation() {
        return violation;
    }

    public void setViolation(String violation) {
        this.violation = violation;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }



    public ChildModel(String violation,String amount, String code) {
        this.amount = amount;
        this.violation = violation;
        this.code = code;
    }



}
