package campus;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public record ProductInput(
    @NotBlank @Size(max=100) String name,
    @Size(max=1000) String description,
    @Size(max=50) String category,
    @NotNull @PositiveOrZero @Digits(integer=10, fraction=2) BigDecimal price,
    @NotNull @Pattern(regexp="[A-Z]{3}") String currency,
    @NotNull @PositiveOrZero Integer stock
) {}
