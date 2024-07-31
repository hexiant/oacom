package com.webservice;

import javax.jws.WebMethod;

public interface CreateRequestService {

    @WebMethod(operationName = "CreateRequest",action = "urn:com.hucais.webservice.CreateRequest")
    String getData(String var1);
}
