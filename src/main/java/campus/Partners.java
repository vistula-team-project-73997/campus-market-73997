package campus;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.ObjectMapper;

@RestController
public class Partners {
    private final Map<String,String> sources;
    private final ObjectMapper json;
    private final boolean protectedWrites;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();

    Partners(ObjectMapper json, @Value("${partner.base-url}") String first,
             @Value("${editor.key}") String key) {
        this.json = json;
        sources = Map.of("peer", first);
        protectedWrites = !key.isBlank();
    }

    @GetMapping("/api/info")
    Map<String,Object> info() {
        return Map.of("studentId","73997", "application","Campus Market", "partners",sources, "protectedWrites", protectedWrites);
    }

    public record Listing(Long id, String name, String description, String category,
                          BigDecimal price, String currency, Integer stock, String updatedAt) {
        boolean valid() {
            return id != null && id > 0 && name != null && !name.isBlank() &&
                   price != null && price.signum() >= 0 && stock != null && stock >= 0 &&
                   currency != null && currency.matches("[A-Z]{3}");
        }
    }

    @GetMapping("/api/partners/{student}/products")
    ResponseEntity<?> products(@PathVariable String student) {
        String base = sources.get(student);
        if (base == null) return ResponseEntity.notFound().build();
        try {
            var request = HttpRequest.newBuilder(URI.create(base + "/api/products"))
                .header("Accept","application/json").timeout(Duration.ofSeconds(55)).GET().build();
            var response = http.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() == 200 && response.body().length < 2_000_000) {
                var items = json.readValue(response.body(), Listing[].class);
                if (items != null && Arrays.stream(items).allMatch(p -> p != null && p.valid()))
                    return ResponseEntity.ok(items);
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (java.io.IOException | RuntimeException unavailable) {
            // Each supplier has an independent response. Never replace local records.
        }
        return ResponseEntity.status(503).body(Map.of("error","Supplier unavailable"));
    }
}
