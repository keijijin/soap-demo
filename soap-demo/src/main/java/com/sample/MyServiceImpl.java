package com.sample;

import io.quarkus.logging.Log;
import jakarta.jws.WebService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@WebService(endpointInterface = "com.sample.MyService",
            targetNamespace = "http://sample.com/",
            serviceName = "MyService")
public class MyServiceImpl implements MyService {

    @Override
    public String sayHello(String name) {
        Log.info("Saying hello to " + name);
        return "Hello, " + name + "!";
    }
}
