package com.sample;

import org.apache.cxf.Bus;
import org.apache.cxf.transport.http.HTTPConduit;
import org.apache.cxf.transports.http.configuration.HTTPClientPolicy;
import org.apache.cxf.transport.http.HTTPConduitConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CxfClientConfig {

    @Bean
    public HTTPConduitConfigurer myHttpConduitConfigurer() {
        return new HTTPConduitConfigurer() {
            @Override
            public void configure(String name, String address, HTTPConduit conduit) {
                HTTPClientPolicy policy = new HTTPClientPolicy();
                policy.setConnectionTimeout(5000);
                policy.setReceiveTimeout(20000);
                conduit.setClient(policy);
            }
        };
    }

    @Bean
    public Bus customizeBus(Bus bus, HTTPConduitConfigurer configurer) {
        bus.setExtension(configurer, HTTPConduitConfigurer.class);
        return bus;
    }
}