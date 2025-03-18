package com.sample;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

@WebService(targetNamespace = "http://sample.com/")
public interface MyService {
    @WebMethod
    @WebResult(name = "greeting")
    String sayHello(@WebParam(name = "name", targetNamespace = "") String name);
}
