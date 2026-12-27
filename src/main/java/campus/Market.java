package campus;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootApplication
public class Market {
    public static void main(String[] args) {
        SpringApplication.run(Market.class, args);
    }

    @Bean
    CommandLineRunner loadData(ProductRepository repository, JdbcTemplate sql,
                               @Value("${market.demo}") boolean demo) {
        return args -> {
            sql.execute("create table if not exists market_init (version integer primary key)");
            if (sql.queryForObject("select count(*) from market_init", Integer.class) != 0) return;
            if (repository.count() == 0) {
                repository.saveAll(demo ? List.of(
                    item("Pocket notebook", "Paper", "Dotted pages, A6", "14.50", 28),
                    item("Brass ruler", "Tools", "15 cm with metric markings", "32.00", 10),
                    item("Canvas pencil case", "Storage", "Natural cotton with zip", "26.90", 0)
                ) : List.of(
                    item("Studio sketchbook", "Paper", "A4, 80 sheets of heavyweight paper", "39.90", 16),
                    item("Graphite set", "Drawing", "Six pencils from 2H to 6B", "24.00", 8),
                    item("Desk lamp", "Lighting", "Adjustable arm, warm white LED", "119.00", 4),
                    item("Cutting mat", "Tools", "Self-healing surface, A3", "48.50", 12)
                ));
            }
            sql.update("insert into market_init values (1)");
        };
    }

    private Product item(String name, String category, String description, String price, int stock) {
        return new Product(new ProductInput(name, description, category, new BigDecimal(price), "PLN", stock));
    }
}
