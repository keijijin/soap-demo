package com.sample;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

@ApplicationScoped
public class CxfConfig {

    @Produces
    public Class<MyService> myServiceClass() {
        return MyService.class;
    }
}
