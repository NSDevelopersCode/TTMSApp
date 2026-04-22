package com.a2z.ttms.model;

import java.util.List;

public class GroupModel {
    private String amount;
    private String violation;
    private String code;
    private List<ChildModel> childList;

    public
    GroupModel(String amount,String violation,String code, List<ChildModel> childList) {
        this.amount = amount;
        this.violation = violation;
        this.code = code;
        this.childList = childList;
    }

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

    public List<ChildModel> getChildList() {
        return childList;
    }

    public void setChildList(List<ChildModel> childList) {
        this.childList = childList;
    }
}/*

package com.a2z.ttms.model;

public class GroupModel {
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



    public ChildModel(String amount, String violation,String code) {
        this.amount = amount;
        this.violation = violation;
        this.code = code;
    }



}
*/
