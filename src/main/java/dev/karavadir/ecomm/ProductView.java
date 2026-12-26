package dev.karavadir.ecomm;

import java.io.Serializable;
import java.math.BigDecimal;

/** What the API returns for a product, and what is stored in Redis. */
public record ProductView(Long id, String name, BigDecimal price, int stock) implements Serializable {
    static ProductView of(Product p) {
        return new ProductView(p.getId(), p.getName(), p.getPrice(), p.getStock());
    }
}
