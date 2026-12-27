package campus;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name="campus_products")
public class Product {
    @Id @GeneratedValue
    private Long id;
    private String name;
    @Column(length=1000)
    private String description;
    private String category;
    @Column(precision=12, scale=2)
    private BigDecimal price;
    private String currency;
    private int stock;
    private Instant updatedAt;

    protected Product() {}
    Product(ProductInput input) { update(input); }

    void update(ProductInput input) {
        name = input.name().strip();
        description = input.description();
        category = input.category();
        price = input.price();
        currency = input.currency();
        stock = input.stock();
        updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public BigDecimal getPrice() { return price; }
    public String getCurrency() { return currency; }
    public int getStock() { return stock; }
    public Instant getUpdatedAt() { return updatedAt; }
}
