package dev.karavadir.ecomm;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
    private static final Logger log = LoggerFactory.getLogger(ProductService.class);
    private final ProductRepository products;

    public ProductService(ProductRepository products) {
        this.products = products;
    }

    public List<ProductView> list() {
        return products.findAll().stream().map(ProductView::of).toList();
    }

    /** Cache-aside: Redis first; the database only on a miss. */
    @Cacheable("products")
    public ProductView get(Long id) {
        log.info("cache miss product={}, loading from database", id);
        return products.findById(id).map(ProductView::of)
                .orElseThrow(() -> new NotFoundException("No product " + id));
    }
}
