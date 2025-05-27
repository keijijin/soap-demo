package com.sample;

import static org.assertj.core.api.Assertions.assertThat;

import org.apache.camel.ProducerTemplate;
import org.apache.camel.test.spring.junit5.CamelSpringBootTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@CamelSpringBootTest
@SpringBootTest
public class SoapClientXmlRouteTest {

    @Autowired
    private ProducerTemplate producerTemplate;

    @Test
    void testCallSoapService() {
        // 入力データ（必要に応じてWSDLに合わせて変更）
        String request = "Keiji";

        // direct エンドポイントを呼び出す
        String response = producerTemplate.requestBody("direct:callSoapService", request, String.class);

        // レスポンス検証（モックされていなければ本物のSOAPを叩くことになります）
        assertThat(response).isNotNull();
        assertThat(response).contains("Hello"); // 期待される応答に応じて修正
    }
}
