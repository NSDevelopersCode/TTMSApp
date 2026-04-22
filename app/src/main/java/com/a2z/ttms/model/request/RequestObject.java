package com.a2z.ttms.model.request;

import com.a2z.ttms.model.AuthenticationObject;
import com.a2z.ttms.model.ProductObject;

public class RequestObject {
    public com.a2z.ttms.model.AuthenticationObject AuthenticationObject;
    public com.a2z.ttms.model.ProductObject ProductObject;
    public int[] Input1;
    public int[] Input2;

    public RequestObject(AuthenticationObject AuthenticationObject, ProductObject ProductObject, int[] Input1, int[] Input2) {
        this.AuthenticationObject = AuthenticationObject;
        this.ProductObject = ProductObject;
        this.Input1 = Input1;
        this.Input2 = Input2;
    }
}
