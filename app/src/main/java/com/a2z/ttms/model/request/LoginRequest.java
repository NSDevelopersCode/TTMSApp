package com.a2z.ttms.model.request;


import com.a2z.ttms.model.AuthenticationObject;
import com.a2z.ttms.model.ProductObject;

import java.util.List;

 public class LoginRequest {
    private final com.a2z.ttms.model.AuthenticationObject AuthenticationObject;
    private final com.a2z.ttms.model.ProductObject ProductObject;
    private final List<Object> Input1;
    private final List<Object> Input2;

    public LoginRequest(AuthenticationObject AuthenticationObject, ProductObject ProductObject,
                        List<Object> Input1, List<Object> Input2) {
        this.AuthenticationObject = AuthenticationObject;
        this.ProductObject = ProductObject;
        this.Input1 = Input1;
        this.Input2 = Input2;
    }/*    public LoginRequest(AuthenticationObject AuthenticationObject, ProductObject ProductObject,
                        List<Object> Input1, List<Object> Input2) {
        this.AuthenticationObject = AuthenticationObject;
        this.ProductObject = ProductObject;
        this.Input1 = Input1;
        this.Input2 = Input2;
    }*/

//    public AuthenticationObject getAuthenticationObject() {
//        return AuthenticationObject;
//    }
//
//    public ProductObject getProductObject() {
//        return ProductObject;
//    }
//
//    public List<Object> getInput1() {
//        return Input1;
//    }
//
//    public List<Object> getInput2() {
//        return Input2;
//    }
}





