# **SOAP WSDL を Fuse から Camel 4 に移行するためのサンプルプログラム策定手順**

**本ガイドでは、SOAP サーバー（呼ばれる側） と SOAP クライアント（呼び出す側） の両方を Fuse から Camel 4 on Quarkus に移行する手順を示します。**

---

## **1\. サンプルプログラム策定の全体像**

**📌 ① SOAP サーバー（呼ばれる側）の作成**

* **WSDL を定義し、CXF ベースの SOAP サーバーを Quarkus で実装**  
* **OSGi Blueprint の `<cxf:blueprint>` から `@WebService` を利用した Java 実装に変更**

**📌 ② SOAP クライアント（呼び出す側）の作成**

* **`camel-cxf` を使用して SOAP エンドポイントを呼び出す**  
* **Blueprint から `camel-cxf` のエンドポイント定義に移行**

---

## **2\. SOAP サーバー（呼ばれる側）の実装手順**

### **📌 ① WSDL の定義**

**まず、SOAP サーバーの WSDL を定義します。**

**📌 `src/main/resources/wsdl/MyService.wsdl`**

```
<definitions xmlns="http://schemas.xmlsoap.org/wsdl/"
    xmlns:tns="http://sample.com/"
    xmlns:xsd="http://www.w3.org/2001/XMLSchema"
    xmlns:soap="http://schemas.xmlsoap.org/wsdl/soap/"
    targetNamespace="http://sample.com/"
    name="MyService">

    <types>
        <xsd:schema targetNamespace="http://sample.com/">
            <xsd:element name="sayHello">
                <xsd:complexType>
                    <xsd:sequence>
                        <xsd:element name="name" type="xsd:string"/>
                    </xsd:sequence>
                </xsd:complexType>
            </xsd:element>
            <xsd:element name="sayHelloResponse">
                <xsd:complexType>
                    <xsd:sequence>
                        <xsd:element name="greeting" type="xsd:string"/>
                    </xsd:sequence>
                </xsd:complexType>
            </xsd:element>
        </xsd:schema>
    </types>

    <message name="SayHelloRequest">
        <part name="parameters" element="tns:sayHello"/>
    </message>
    <message name="SayHelloResponse">
        <part name="parameters" element="tns:sayHelloResponse"/>
    </message>

    <portType name="MyServicePort">
        <operation name="sayHello">
            <input message="tns:SayHelloRequest"/>
            <output message="tns:SayHelloResponse"/>
        </operation>
    </portType>

    <binding name="MyServiceBinding" type="tns:MyServicePort">
        <soap:binding style="document" transport="http://schemas.xmlsoap.org/soap/http"/>
        <operation name="sayHello">
            <soap:operation soapAction=""/>
            <input>
                <soap:body use="literal"/>
            </input>
            <output>
                <soap:body use="literal"/>
            </output>
        </operation>
    </binding>

    <service name="MyService">
        <port name="MyServicePort" binding="tns:MyServiceBinding">
            <soap:address location="http://localhost:8080/ws/MyService"/>
        </port>
    </service>
</definitions>
```

---

### **📌 ② SOAP サーバーの実装**

**次に、Camel 4 on Quarkus で SOAP サーバーを実装します。**

**📌 `MyService.java`（SOAP インターフェース）**

```java
package com.sample;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

@WebService(targetNamespace = "http://sample.com/")
public interface MyService {
    @WebMethod
    @WebResult(name = "greeting")
    String sayHello(@WebParam(name = "name") String name);
}
```

**📌 `MyServiceImpl.java`（SOAP 実装クラス）**

```java
package com.sample;

import jakarta.jws.WebService;

@WebService(endpointInterface = "com.sample.MyService",
            targetNamespace = "http://sample.com/",
            serviceName = "MyService")
public class MyServiceImpl implements MyService {
    @Override
    public String sayHello(String name) {
        return "Hello, " + name + "!";
    }
}
```

**📌 `CxfConfig.java`（CXF エンドポイントの設定）**

```java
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
```

**📌 `application.yaml`（Quarkus の場合）**

```
quarkus:
  cxf:
    path: /ws
    services:
      - class: com.sample.MyServiceImpl
        wsdl: classpath:wsdl/MyService.wsdl
    endpoint: 
      /MyService: 
        implementor: com.sample.MyServiceImpl
        wsdl: classpath:wsdl/MyService.wsdl
```

**✅ これで SOAP サーバーのエンドポイントが `http://localhost:8080/ws/MyService` に公開される！**

---

## **3\. 動作確認**

**📌 リクエストの送信 `request.xml` を作成し、以下の `curl` コマンドで送信します。**

**📌 `request.xml`**

```
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:tns="http://sample.com/">
   <soapenv:Header/>
   <soapenv:Body>
      <tns:sayHello>
         <name>John</name>
      </tns:sayHello>
   </soapenv:Body>
</soapenv:Envelope>
```

**📌 リクエスト送信**

```
curl -X POST http://localhost:8080/ws/MyService \
     -H "Content-Type: text/xml;charset=UTF-8" \
     -H "SOAPAction: \"\"" \
     -d @request.xml
```

**📌 期待されるレスポンス**

```
<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
  <soap:Body>
    <ns2:sayHelloResponse xmlns:ns2="http://sample.com/">
      <greeting>Hello, John!</greeting>
    </ns2:sayHelloResponse>
  </soap:Body>
</soap:Envelope>
```

**✅ 成功すると `Hello, John!` が返る！**

---

## **まとめ**

**✅ OSGi Blueprint から Java DSL への移行**  
 **✅ SOAP エンドポイントの CXF 設定**  
 **✅ WSDL の適切な定義**  
 **✅ クライアントからのリクエストの成功を確認！**

---

## 

## **🔹 3\. SOAP クライアント（呼び出す側）の実装手順**

### **📌 ① Camel ルートの作成**

**`camel-cxf` を使って SOAP サーバーを呼び出します。**

#### **`SoapClientRoute.java`**

```java
package com.sample;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.cxf.common.message.CxfConstants;

public class SoapClientRoute extends RouteBuilder {
    @Override
    public void configure() {
        from("direct:callSoapService")
            .routeId("soapClientRoute")
            .setHeader(CxfConstants.OPERATION_NAME, constant("sayHello"))
            .setBody(simple("${body}"))
            .to("cxf://http://localhost:8080/ws/MyService?serviceClass=com.sample.MyService")
            .log("SOAP Response: ${body}");
    }
}
```

* **`direct:callSoapService` からのリクエストを受け取り、SOAP エンドポイント `http://localhost:8080/ws/MyService` にリクエストを送信。**  
* **`CxfConstants.OPERATION_NAME` で SOAP メソッド名 `sayHello` を指定。**  
* **`to("cxf://...")` で CXF 経由の SOAP 呼び出しを実施。**

---

### **📌 ② SOAP クライアントのテスト**

**以下の JUnit テストで SOAP クライアントの動作を検証します。**

#### **`SoapClientTest.java`**

```java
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
        String response = producerTemplate.requestBody("direct:callSoapService", "John", String.class);
        assertEquals("Hello, John!", response);
    }
}
```

* **`@QuarkusTest` を使用して Quarkus 上での統合テストを実施。**  
* **`ProducerTemplate` を `@Inject` し、`direct:callSoapService` にリクエストを送信。**  
* **`"John"` を送信し、`"Hello, John!"` のレスポンスを期待。**

---

### **📌 ③ `application.yaml` の設定**

**`application.yaml` に SOAP クライアントの WSDL 設定を追加。**

#### **`application.yaml`**

```
quarkus:
  cxf:
    clients:
      myService:
        wsdl: classpath:wsdl/MyService.wsdl
    endpoints:
      - path: /ws
        implementor: com.sample.MyServiceImpl
```

* **`quarkus.cxf.clients.myService.wsdl` で `MyService.wsdl` のパスを指定。**  
* **`quarkus.cxf.endpoints` に `com.sample.MyServiceImpl` を指定し、エンドポイントを `/ws` に設定。**

---

## **🔹 4\. 移行手順まとめ**

**✅ WSDL を保持し、Camel 4 の `camel-cxf` を使用 ✅ SOAP サーバーは `@WebService` ベースに変更 ✅ SOAP クライアントは `camel-cxf` を利用 ✅ `application.yaml` で WSDL のパスを管理 ✅ JUnit で SOAP クライアントの動作確認を実施**

---

## **🔹 5\. まとめ**

**🚀 このガイドに従えば、Fuse の SOAP WSDL を Camel 4 に移行可能！**  
 **🔹 Blueprint 依存を削除し、Spring Boot / Quarkus に適応！**  
 **🔹 SOAP サーバー・クライアントの動作確認を JUnit で実施！**  
 **✅ Camel 4 上で SOAP WSDL を維持しつつ移行が完了！**

---

**これで SOAP クライアントの移行手順 を Quarkus / Camel 4 向けに最適化 しました。**  
 **Quarkus の `@QuarkusTest` や `ProducerTemplate` を活用し、実際の SOAP サーバーと連携する形でテスト可能 になっています。**

**🚀 このまま `mvn test` で動作確認をしてみてください！**

# **SOAP クライアント（呼び出す側）の実装手順**

## **1\. WSDL の取得と格納**

SOAP クライアントは **WSDL (Web Services Description Language)** を基に動作します。  
 WSDL を取得し、プロジェクトに格納します。

📌 **WSDL の取得**

```
wget http://localhost:8080/ws/MyService?wsdl -O src/main/resources/wsdl/MyService.wsdl
```

または、ブラウザで `http://localhost:8080/ws/MyService?wsdl` にアクセスし、内容を `src/main/resources/wsdl/MyService.wsdl` に保存。

📌 **WSDL の格納**

```
src/main/resources/wsdl/MyService.wsdl
```

✅ **この WSDL を基に SOAP クライアントがリクエストを構築します。**

---

## **2\. Camel ルートの作成（XML DSL）**

SOAP クライアントのルートを **camel-context.xml** に定義します。

📌 **camel-context.xml**

```
<routes xmlns="http://camel.apache.org/schema/spring">
    <route id="soap-client-route">
        <from uri="direct:callSoapService"/>
        <setHeader name="operationName">
            <constant>sayHello</constant>
        </setHeader>
        <setBody>
            <simple>${body}</simple>
        </setBody>
        <to uri="cxf://http://localhost:8080/ws/MyService?serviceClass=com.sample.MyService"/>
        <log message="SOAP Response: ${body}"/>
    </route>
</routes>
```

🔹 `direct:callSoapService` からのリクエストを受け取り、SOAP エンドポイント `http://localhost:8080/ws/MyService` に送信  
 🔹 `<setHeader>` で `operationName` を `sayHello` に設定  
 🔹 `<to>` で CXF 経由の SOAP 呼び出しを実施（`serviceClass=com.sample.MyService` を直接指定）

---

## **3\. SOAP クライアントのテスト**

以下の **JUnit テスト** で SOAP クライアントの動作を検証します。

📌 **SoapClientTest.java**

```java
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
```

🔹 `@QuarkusTest` を使用して **Quarkus 上での統合テスト** を実施  
 🔹 `ProducerTemplate` を `@Inject` し、`direct:callSoapService` にリクエストを送信  
 🔹 `"John"` を送信し、期待されるレスポンス `"Hello, John!"` を検証

---

## **4\. WSDL ベースの SOAP クライアント設定**

`application.yaml` で **SOAP クライアントのエンドポイント** を設定します。

📌 **application.yaml**

```
quarkus:
  cxf:
    client:
      myService:
        wsdl: classpath:wsdl/MyService.wsdl
    endpoint:
      - path: /ws/MyService
        implementor: com.sample.MyServiceImpl
camel:
  main:
    routes-include-pattern: "camel-context.xml"
  routes-discovery:
    enabled: true
```

🔹 `quarkus.cxf.client.myService.wsdl` で **取得した WSDL のパス** を指定  
 🔹 `quarkus.cxf.endpoint` に `com.sample.MyServiceImpl` を設定し、エンドポイント `/ws/MyService` を指定  
 🔹 `camel.main.routes-include-pattern` で `camel-context.xml` をロードし、Camel のルートを有効化

---

## **5\. SOAP インターフェースの定義**

### **MyService.java**

📌 **MyService.java**

```java
package com.sample;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

@WebService(targetNamespace = "http://sample.com/")
public interface MyService {
    @WebMethod
    @WebResult(name = "greeting")
    String sayHello(@WebParam(name = "name", targetNamespace = "") String name);
}
```

🔹 `@WebService` を使用して **SOAP インターフェース** を定義  
 🔹 `sayHello` メソッドを定義し、SOAP サービスを提供

---

## **6\. 移行手順まとめ**

✅ **WSDL を保持し、Camel 4 の camel-cxf を使用**  
 ✅ **SOAP サーバーは `@WebService` ベースに変更**  
 ✅ **SOAP クライアントは camel-cxf を利用**  
 ✅ **application.yaml で WSDL のパスを管理**  
 ✅ **JUnit で SOAP クライアントの動作確認を実施**

---

## **7\. まとめ**

🚀 **このガイドに従えば、Fuse の SOAP WSDL を Camel 4 に移行可能！**  
 🔹 **Blueprint 依存を削除し、Spring Boot / Quarkus に適応！**  
 🔹 **SOAP サーバー・クライアントの動作確認を JUnit で実施！**  
 ✅ **Camel 4 上で SOAP WSDL を維持しつつ移行が完了！**

**このまま `mvn test` で動作確認をしてみてください！** 🚀


