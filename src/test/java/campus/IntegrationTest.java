package campus;

import java.net.URI;
import java.net.http.*;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.server.context.ConfigurableWebServerApplicationContext;
import static org.junit.jupiter.api.Assertions.*;

class IntegrationTest {
    private final HttpClient client = HttpClient.newHttpClient();
    private final String body = """
        {"name":"Unique marker","price":3.10,"stock":7,"currency":"PLN"}
        """;

    private ConfigurableWebServerApplicationContext start(String partner, boolean demo) {
        return (ConfigurableWebServerApplicationContext) new SpringApplicationBuilder(Market.class)
            .run("--server.port=0", "--spring.datasource.url=jdbc:h2:mem:" + UUID.randomUUID(),
                 "--partner.base-url=" + partner,
                 "--market.demo=" + demo, "--editor.key=");
    }

    private String url(ConfigurableWebServerApplicationContext app) {
        return "http://127.0.0.1:" + app.getWebServer().getPort();
    }

    private HttpResponse<String> send(String method, String url, String data) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create(url))
            .header("Content-Type","application/json")
            .method(method,HttpRequest.BodyPublishers.ofString(data)).build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void localCrudAndExternalIsolation() throws Exception {
        try (var supplier = start("http://127.0.0.1:1",true);
             var shop = start(url(supplier),false)) {
            String own = url(shop) + "/api/products";
            String remote = url(shop) + "/api/partners/peer/products";
            assertEquals(404,send("GET",url(shop)+"/api/partners/unknown/products","").statusCode());
            assertEquals(400,send("POST",own,body.replace("3.10","-1")).statusCode());
            var created = send("POST",url(supplier)+"/api/products",body);
            assertEquals(201,created.statusCode());
            assertTrue(send("GET",remote,"").body().contains("Unique marker"));
            assertFalse(send("GET",own,"").body().contains("Unique marker"));
            supplier.close();
            assertEquals(503,send("GET",remote,"").statusCode());
            var response = send("POST",own,body);
            assertEquals(201,response.statusCode());
            String item = url(shop) + response.headers().firstValue("location").orElseThrow();
            assertEquals(200,send("PUT",item,body.replace("Unique","Red")).statusCode());
            assertTrue(send("GET",item,"").body().contains("Red marker"));
            assertEquals(204,send("DELETE",item,"").statusCode());
            assertEquals(404,send("GET",item,"").statusCode());
        }
    }
}
