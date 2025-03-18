package com.sample;

import org.apache.cxf.jaxws.EndpointImpl;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.xml.ws.Endpoint;


@ApplicationScoped
public class CxfConfig {

    @Inject
    MyServiceImpl service;

    @Produces
    public Endpoint myServiceEndpoint() {
        EndpointImpl endpoint = new EndpointImpl(service);
        endpoint.publish("/MyService");
        return endpoint;
    }
}
