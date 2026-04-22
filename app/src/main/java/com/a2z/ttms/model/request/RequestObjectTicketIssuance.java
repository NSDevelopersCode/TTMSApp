package com.a2z.ttms.model.request;

import com.a2z.ttms.model.AuthenticationObject;
import com.a2z.ttms.model.ProductObject;
import com.a2z.ttms.model.TicketObject;
import com.a2z.ttms.model.TicketViolationsObject;

import java.util.List;

public class RequestObjectTicketIssuance {
    public com.a2z.ttms.model.AuthenticationObject getAuthenticationObject() {
        return AuthenticationObject;
    }

    public void setAuthenticationObject(com.a2z.ttms.model.AuthenticationObject authenticationObject) {
        AuthenticationObject = authenticationObject;
    }

    public com.a2z.ttms.model.ProductObject getProductObject() {
        return ProductObject;
    }

    public void setProductObject(com.a2z.ttms.model.ProductObject productObject) {
        ProductObject = productObject;
    }

    public List<com.a2z.ttms.model.TicketObject> getTicketObject() {
        return TicketObject;
    }

    public void setTicketObject(List<com.a2z.ttms.model.TicketObject> ticketObject) {
        TicketObject = ticketObject;
    }

    public List<com.a2z.ttms.model.TicketViolationsObject> getTicketViolationsObject() {
        return TicketViolationsObject;
    }

    public void setTicketViolationsObject(List<com.a2z.ttms.model.TicketViolationsObject> ticketViolationsObject) {
        TicketViolationsObject = ticketViolationsObject;
    }

    public com.a2z.ttms.model.AuthenticationObject AuthenticationObject;
    public com.a2z.ttms.model.ProductObject ProductObject;
    public List<com.a2z.ttms.model.TicketObject> TicketObject;
    public List<com.a2z.ttms.model.TicketViolationsObject> TicketViolationsObject;

//    public RequestObjectTicketIssuance(AuthenticationObject AuthenticationObject, ProductObject ProductObject, List<TicketObject> TicketObject,
//                                       List<TicketViolationsObject> TicketViolationsObject) {
//        this.AuthenticationObject = AuthenticationObject;
//        this.ProductObject = ProductObject;
//        this.TicketObject = TicketObject;
//        this.TicketViolationsObject = TicketViolationsObject;
//    }
}
