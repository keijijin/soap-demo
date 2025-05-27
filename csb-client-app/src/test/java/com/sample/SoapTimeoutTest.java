package com.sample;

import org.apache.camel.CamelExecutionException;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.test.spring.junit5.CamelSpringBootTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@CamelSpringBootTest
@SpringBootTest
public class SoapTimeoutTest {

    @Autowired
    ProducerTemplate producerTemplate;

    @Test
    public void testReceiveTimeoutTriggeredTest() {
        long start = System.currentTimeMillis();

        Exception ex = assertThrows(Exception.class, () -> {
            Object response = producerTemplate.requestBody("direct:callTestService", "Keiji");
            System.out.println("Response: " + response);
        });

        Throwable root = ex.getCause();
        while (root.getCause() != null)
            root = root.getCause();

        assertTrue(root instanceof java.net.SocketTimeoutException,
                "Expected SocketTimeoutException, but got: " + root.getClass().getName());
    }

}
