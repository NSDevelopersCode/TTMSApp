package com.a2z.ttms.model;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

public class OfflineRequestModel {
    AuthenticationObject  authenticationObject;
    ProductObject productObject;
    List<TicketObject> ticketObjectArray;
    List<TicketViolationsObject> ticketViolationsObjectArray;

    public OfflineRequestModel(AuthenticationObject authenticationObject, ProductObject productObject,
                               List<TicketObject>l1, List<TicketViolationsObject> l2) {
        this.authenticationObject = authenticationObject;
        this.productObject = productObject;
        this.ticketObjectArray = l1;
        this.ticketViolationsObjectArray = l2;

    }

}
