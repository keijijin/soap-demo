package com.sample;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.cxf.common.message.CxfConstants;

import io.quarkus.runtime.Startup;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
@Startup
public class SoapClientRoute extends RouteBuilder {
    @Override
    public void configure() {
        from("direct:callSoapService")
            .setHeader(CxfConstants.OPERATION_NAME, constant("sayHello"))
            .setBody(simple("${body}"))
            .to("cxf://http://localhost:8080/ws/MyService?serviceClass=com.sample.MyService")
            .log("SOAP Response: ${body}");
    }
}
