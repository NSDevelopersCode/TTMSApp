package com.a2z.ttms.model.request;

import com.a2z.ttms.model.AuthenticationObject;
import com.a2z.ttms.model.ProductObject;
import com.a2z.ttms.model.TicketObject;
import com.a2z.ttms.model.TicketViolationsObject;

import java.util.List;

public class Req4 {
    private AuthenticationObject AuthenticationObject;
    private ProductObject ProductObject;
    private List<TicketObject> ticketObject;
    private List<TicketViolationsObject>  ticketViolationsObject;

    public int[] getInput1() {
        return Input1;
    }

    public void setInput1(int[] input1) {
        Input1 = input1;
    }

    public int[] Input1;



    public List<com.a2z.ttms.model.TicketObject> getTicketObject() {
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
