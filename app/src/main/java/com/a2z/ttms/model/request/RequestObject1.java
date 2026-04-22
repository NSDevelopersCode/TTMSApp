package com.a2z.ttms.model.request;

import com.a2z.ttms.model.AuthenticationObject;
import com.a2z.ttms.model.ProductObject;

public class RequestObject1 {
    public com.a2z.ttms.model.AuthenticationObject AuthenticationObject;
    public com.a2z.ttms.model.ProductObject ProductObject;


    public RequestObject1(AuthenticationObject AuthenticationObject, ProductObject ProductObject) {
        this.AuthenticationObject = AuthenticationObject;
        this.ProductObject = ProductObject;

    }
}
