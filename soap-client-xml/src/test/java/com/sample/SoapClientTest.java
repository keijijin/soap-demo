package com.sample;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.apache.camel.ProducerTemplate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
public class SoapClientTest {

    @Inject
    ProducerTemplate producerTemplate;

    @Test
    public void testSoapCall() {
        String result = producerTemplate.requestBody("direct:callSoapService", "John", String.class);
        assertEquals("Hello, John!", result);
    }
}
