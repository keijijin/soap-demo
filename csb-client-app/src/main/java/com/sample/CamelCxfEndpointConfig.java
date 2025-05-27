package com.sample;

import org.apache.camel.component.cxf.common.DataFormat;
import org.apache.camel.component.cxf.jaxws.CxfEndpoint;
import org.apache.cxf.Bus;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CamelCxfEndpointConfig {

    @Bean(name = "dispatchEndpoint")
    public CxfEndpoint dispatchEndpoint(@Qualifier("customizeBus") Bus bus) {
        CxfEndpoint endpoint = new CxfEndpoint();
        endpoint.setAddress("http://localhost:9000/SoapContext/SoapAnyPort");
        endpoint.setDataFormat(DataFormat.PAYLOAD);
        endpoint.setBus(bus);
        return endpoint;
    }
}