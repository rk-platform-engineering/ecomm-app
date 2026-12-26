package dev.karavadir.ecomm;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Adds a few products on first start. */
@Component
public class SampleData implements CommandLineRunner {
    private final ProductRepository products;

    public SampleData(ProductRepository products) {
        this.products = products;
    }

    @Override
    public void run(String... args) {
        if (products.count() == 0) {
            products.saveAll(List.of(
                    new Product("Laptop", new BigDecimal("899.00"), 1_000_000),
                    new Product("Headphones", new BigDecimal("59.90"), 1_000_000),
                    new Product("Keyboard", new BigDecimal("34.50"), 1_000_000)));
        }
    }
}
