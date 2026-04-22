package com.a2z.ttms.model.request;

import org.json.JSONObject;

public class RequestObject2 {
    public JSONObject AuthenticationObject;
    public JSONObject ProductObject;
//    public int[] Input1;
//    public int[] Input2;

    public RequestObject2(JSONObject AuthenticationObject, JSONObject ProductObject) {
        this.AuthenticationObject = AuthenticationObject;
        this.ProductObject = ProductObject;
//        this.Input1 = Input1;
//        this.Input2 = Input2;
    }
}
