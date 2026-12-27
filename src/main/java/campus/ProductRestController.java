package campus;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductRestController {

    private final ProductRepository repository;

    public ProductRestController(ProductRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Product> listProducts(@RequestParam(defaultValue = "") String name) {
        String filter = name.strip();
        if (filter.isEmpty()) {
            return repository.findAll();
        }
        return repository.findByNameContainingIgnoreCase(filter);
    }

    @GetMapping("/{id}")
    public Product getProduct(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> productNotFound(id));
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(@Valid @RequestBody ProductInput request) {
        Product product = repository.save(new Product(request));
        return ResponseEntity.created(URI.create("/api/products/" + product.getId())).body(product);
    }

    @PutMapping("/{id}")
    @Transactional
    public Product updateProduct(@PathVariable Long id, @Valid @RequestBody ProductInput request) {
        Product product = repository.findForUpdate(id).orElseThrow(() -> productNotFound(id));
        product.update(request);
        return product;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void deleteProduct(@PathVariable Long id) {
        Product product = repository.findForUpdate(id).orElseThrow(() -> productNotFound(id));
        repository.delete(product);
    }

    private ResponseStatusException productNotFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Product " + id + " was not found");
    }

}
