package com.a2z.ttms.model.request;

import com.a2z.ttms.model.AuthenticationObject;
import com.a2z.ttms.model.ProductObject;
import com.a2z.ttms.model.TicketObject;
import com.a2z.ttms.model.TicketViolationsObject;

import java.util.List;

public class Req5 {
    private com.a2z.ttms.model.AuthenticationObject AuthenticationObject;
    private com.a2z.ttms.model.ProductObject ProductObject;
    private List<TicketObject> ticketObject;
    private List<TicketViolationsObject>  ticketViolationsObject;

    public String[] getInput1() {
        return Input1;
    }

    public void setInput1(String[] input1) {
        Input1 = input1;
    }

    public String[] Input1;

    public List<TicketObject> getTicketObject() {
        return ticketObject;
    }

    public void setTicketObject(List<TicketObject> ticketObject) {
        this.ticketObject = ticketObject;
    }

    public List<TicketViolationsObject> getTicketViolationsObject() {
        return ticketViolationsObject;
    }

    public void setTicketViolationsObject(List<TicketViolationsObject> ticketViolationsObject) {
        this.ticketViolationsObject = ticketViolationsObject;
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
}
