package com.sample;

import static org.assertj.core.api.Assertions.assertThat;

import org.apache.camel.CamelContext;
import org.apache.camel.component.cxf.common.DataFormat;
import org.apache.camel.component.cxf.jaxws.CxfEndpoint;
import org.apache.camel.test.spring.junit5.CamelSpringBootTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@CamelSpringBootTest
@SpringBootTest
public class CxfEndpointConfigTest {

    @Autowired
    CamelContext camelContext;

    @Test
    void testCxfEndpointDataFormatIsPayload() {
        // レジストリから cxf:bean:dispatchEndpoint を解決
        CxfEndpoint endpoint = camelContext.getEndpoint("cxf:bean:dispatchEndpoint", CxfEndpoint.class);

        assertThat(endpoint).isNotNull();
        assertThat(endpoint.getDataFormat()).isEqualTo(DataFormat.PAYLOAD);
    }
}
